const fs=require('node:fs'),sharp=require('sharp'),{sizes}=require('./art.cjs'),path=require('node:path');
process.chdir(path.resolve(__dirname,'..'));
const load=(file,scale)=>sharp(fs.readFileSync(file),{density:72*scale}).ensureAlpha();
(async()=>{
let total=0;
for(let [name,[w,h,c]] of Object.entries(sizes)){
 let root='sheets/'+name+'.svg',src=load(root,4);
 const {data,info}=await src.clone().raw().toBuffer({resolveWithObject:true});
 if(info.width!==w*4||info.height!==h*c*4)throw Error('strip '+name);
 await src.clone().png().toFile('png-4x/'+name+'.png');
 let len=w*h*64, max=0, sums=[];
 for(let i=0;i<c;i++){
 let {data:a,info:b}=await load('frames/'+name+'/'+String(i).padStart(2,'0')+'.svg',4).raw().toBuffer({resolveWithObject:true});
 if(b.width!==4*w||b.height!==4*h||a.length!==len)throw Error('bounds');
 let sum=0,diff=0;for(let j=0;j<len;j+=4){
 sum+=a[j+3]; if(a[j+3]!==data[i*len+j+3])diff++;
 }
 if(!sum)throw Error(name+' empty '+i);
 sums.push(sum);total++;
 max=Math.max(max,diff/(len/4))
 }
 if(name==='boost'||name==='health_normal'||name==='clock'){
 let q=[];for(let j=0;j<c;j++){let t=0;for(let k=j*len;k<(j+1)*len;k+=4)t+=(data[k]+data[k+1]+data[k+2])*data[k+3]/255;q.push(t)}
 console.log(name,'nonmonotonic transitions',q.flatMap((v,i)=>i&&((v-q[i-1])*(name==='clock'?-1:1)<=0)?[i]:[]));
 }
 console.log(name,c,info.width,info.height,'alpha delta',max.toFixed(4))
}
console.log('Rendered '+total+' frames.');
})().catch(e=>{console.error(e);process.exit(1)});
