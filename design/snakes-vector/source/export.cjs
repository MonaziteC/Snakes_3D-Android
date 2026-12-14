const a=require('./art.cjs'),extras=require('./extras.cjs'),fs=require('node:fs'),path=require('node:path');
const write=(name,t)=>{let dest=path.join(__dirname,'..',name);fs.mkdirSync(path.dirname(dest),{recursive:true});fs.writeFileSync(dest,t)};
let report=['asset,frame_width,frame_height,frames,strip_width,strip_height,source_background'];
for(let [n,[w,h,count]] of Object.entries(a.sizes)){
 let black=['mainlogo','mastlogo','splashn','tele','shield','tunnel'].includes(n);
 report.push([n,w,h,count,w,h*count,black?'black':'transparent'].join(','));
 write('sheets/'+n+'.svg',a.sheet(n));
 for(let i=0;i<count;i++)write('frames/'+n+'/'+String(i).padStart(2,'0')+'.svg',a.svg(w,h,a.panel(n,i,n+'-')));
}
write('extras/mobile-mbm.svg',extras.mobile());write('extras/java-powered-mbm.svg',extras.java());
write('manifest.csv',report.join('\n')+'\n');
