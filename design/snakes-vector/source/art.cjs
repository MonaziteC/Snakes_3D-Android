// Snakes S60v3 UI. Geometry in the source frame coordinate system.
// No font, raster data or external link is used by the sprite files.
const sizes={mainlogo:[167,65,1],mastlogo:[167,65,1],splashn:[105,18,1],life:[56,17,1],health_normal:[43,9,65],health_bold:[45,11,1],boost:[46,14,52],clock:[22,22,9],'evolver_bar-empty':[93,4,1],'evolver_bar-full':[93,4,1],bigfatnumbers:[15,14,10],fatnumbers:[10,9,10],numbers:[6,5,10],window:[22,22,13],shield:[18,18,12],tunnel:[18,18,12],tele:[18,18,12]};
const W='#fff',K='#000',O='none',M='#bbffbb',Z='#557755',D='#224422';
const group=(v,t='',attr='')=>'<g '+(t?'transform="'+t+'" ':'')+attr+'>'+v+'</g>';
const path=(d,c=W,s=O,w=0,attr='')=>'<path fill="'+c+'" stroke="'+s+'" stroke-width="'+w+'" d="'+d+'" '+attr+'/>';
const line=(d,s=W,w=1)=>path(d,O,s,w,'stroke-linejoin="round" stroke-linecap="round"');
const rect=(x,y,w,h,c,r=0)=>'<rect x="'+x+'" y="'+y+'" width="'+w+'" height="'+h+'" rx="'+r+'" fill="'+c+'"/>';
const ellipse=(x,y,w,h,c)=>'<ellipse cx="'+x+'" cy="'+y+'" rx="'+w+'" ry="'+h+'" fill="'+c+'"/>';
const circle=(x,y,r,c)=>ellipse(x,y,r,r,c);
const url=id=>'url(#'+id+')';
const stops=a=>a.map(([p,c,o=1])=>'<stop offset="'+p+'" stop-color="'+c+'" stop-opacity="'+o+'"/>').join('');
const linear=(id,a,x=0,y=0,X=0,Y=1)=>'<linearGradient id="'+id+'" x1="'+x+'" y1="'+y+'" x2="'+X+'" y2="'+Y+'">'+stops(a)+'</linearGradient>';
const radial=(id,a)=>'<radialGradient id="'+id+'">'+stops(a)+'</radialGradient>';
const clip=(id,el,inside)=>'<defs><clipPath id="'+id+'">'+el+'</clipPath></defs><g clip-path="'+url(id)+'">'+inside+'</g>';
const svg=(w,h,v,scale=1)=>'<svg xmlns="http://www.w3.org/2000/svg" width="'+w*scale+'" height="'+h*scale+'" viewBox="0 0 '+w+' '+h+'">'+v+'</svg>';
const round=x=>+x.toFixed(4);
function wordmark(master){
 const snake=master?['#ff1100','#ff3622','#c00000','#780000','#350000']:['#00edff','#78f7ff','#14a4bd','#00618b','#001625'];
 const red=master?['#0195ff','#0077e7','#003967','#002148','#00092d','#68d5ff']:['#ff3b36','#ff0300','#ac0000','#790000','#430000','#ffbbb5'];
 const edge=master?'#d9f4f6':'#fff6f4';
 let out='<defs>'+linear('rim',[[0,edge],[.18,W],[.35,master?'#a6bac5':'#d6c3c0'],[.64,W],[.8,edge],[1,master?'#a8d7e0':'#dfd4d2']])+linear('ink',[[0,red[0]],[.18,red[1]],[.36,red[1]],[.42,red[3]],[.52,red[2]],[.6,red[1]],[.83,red[3]],[1,red[4]]])+linear('metal',[[0,snake[1]],[.24,snake[2]],[.67,snake[3]],[1,snake[4]]],0,0,1,.3)+linear('tail',[[0,snake[3]],[.45,snake[2]],[.64,snake[0]],[1,snake[4]]])+linear('sheen',[[0,W,.74],[.12,W,.08],[.46,W,0],[.57,W,.18],[.76,W,0],[1,W,0]])+'</defs>';
 const arc='M62 30 Q85 .8 96.8 .7 C104.8 .2 104.5 9.3 101.4 15.6 L96 12 C98.5 7.4 97.7 4.3 95.3 4.1 Q89.1 3.6 66.4 30.5 Z';
 const tip='M87.7 15 L94.5 9.4 Q100.1 8.4 101.7 14.1 L101.4 21.7 91.5 26.6 Z';
 const tail='M58.5 36.5 Q48.4 58 53 63.1 Q58.9 68.2 71.4 53.8 C62.4 57.6 58.1 56.7 58.6 53.7 Q59.3 49 64 40.2 Z';
 out+=group(path(arc,url('metal'),snake[0],.94)+path('M65 27 Q89 -1.2 96 2 Q93 2.2 90 5.8 Q82 9.3 65 27',snake[1])+path('M95 .9 Q103 1 100.4 12 L97.9 11 Q99.6 2 92.1 2.1Z',snake[3])+line('M72.5 23.4 Q86.6 8.8 93.4 8.3',snake[2],.72)+line('M75 23.6 Q87.2 11.1 91.4 10.8',snake[0],.77)+path(tip,url('metal'),snake[0],.93)+path('M90.9 23.4 L91.6 15 95 11.5 Q99 10.9 100.2 14 L97.3 13.5Z',snake[2])+path('M92.1 24.4 L100.6 15.6 100.5 21.1Z',snake[4])+line('M89.4 15.8 L94.5 11.3',snake[1],.8)+path(tail,url('tail'),snake[0],.95)+path('M54 54 Q54 56 58.6 57.4 Q61 58.1 66.6 56.8 Q61.5 60.8 54.1 58.7Z',snake[2])+path('M52 58.8 Q55.5 64.8 66.2 58.1 Q54.4 69.4 52 58.8',snake[4])+line('M56 45 Q51 55 52.5 58.2',snake[1],.75),'','id="orbit"');
 const letters=[
 'M27.5 29 H9.4 Q7.3 29 7.3 30.5 Q7.3 32 9.4 32 H22.7 Q27.8 32 27.8 36.8 V44 H15 V39.7 H21.4 Q23.5 39.7 23.5 38.2 Q23.5 36.7 21.4 36.7 H7.1 Q2 36.7 2 31.8 V29.1 Q2 24 7.1 24 H27.5 Z',
 'M30.7 44 V24 H46 Q55.8 24 55.8 34.1 V44 H50.5 V34.3 Q50.5 29 45.4 29 H36 V44Z',
 'M59 24 H79 Q84.1 24 84.1 28.6 V39.3 Q84.1 44 79 44 H64.3 Q59 44 59 39.4 V36.6 Q59 32 64.3 32 H77.1 Q79 32 79 30.5 Q79 29 77.1 29 H59Z M66.3 36 Q64 36 64 37.9 Q64 39.8 66.3 39.8 H76.7 Q79 39.8 79 37.9 Q79 36 76.7 36Z',
 'M86.9 32 H98 Q101.1 32 101.1 29.4 V24 H106.1 V29.5 Q106.1 32.2 103.6 34.1 Q106.1 35.8 106.1 38.6 V44 H101.1 V39.4 Q101.1 36.8 98 36.8 H86.9Z',
 'M124 44 H114 Q109.1 44 109.1 39.3 V28.6 Q109.1 24 114 24 H129.8 Q134.8 24 134.8 28.6 V36.7 H116 Q114.2 36.7 114.2 38.2 Q114.2 39.7 116 39.7 H124 Z M116.1 29 Q114.1 29 114.1 30.6 Q114.1 32.1 116.1 32.1 H129.8 V30.8 Q129.8 29 127.8 29 Z',
 'M151.2 29 H144.5 Q142.6 29 142.6 30.5 Q142.6 32 144.5 32 H158.1 Q163.3 32 163.3 36.6 V39.3 Q163.3 44 158.1 44 H138 V39.7 H155.1 Q157.4 39.7 157.4 38.2 Q157.4 36.7 155.1 36.7 H143 Q137.5 36.7 137.5 32 V28.8 Q137.5 24 143 24 H151.2Z'];
 const shape=letters.join(' '), ink=path(shape,url('ink'),red[3],.36,'fill-rule="evenodd" stroke-linejoin="round"');
 out+=group(path(shape,K,K,3.3,'fill-rule="evenodd" stroke-linejoin="round"')+path(shape,url('rim'),url('rim'),1.95,'fill-rule="evenodd" stroke-linejoin="round"')+ink,'','id="lettering"');
 let detail=path(shape,url('sheen'),O,0,'fill-rule="evenodd"')+path('M0 32 H28 V36 H0Z M60 31.3 H78.4 V34 H60Z M137 30.6 H165 V35.4 H137Z',red[4],O,0,'opacity=".40"')+path('M109 24 H118.5 L122 27 H133 V26.5 H120 L118.1 24.8 H115 Q110 25.4 110.3 30.2 V35 H109Z',red[3])+path('M72 43 L74 41 H85 V44 H72Z M20 40 H24 L26 44 H20Z M101.6 25 H104 L103.9 30 L101 32Z M109 37 H115 V40 H127 V43 H109Z',red[4],O,0,'opacity=".42"');
 detail+=line('M3 30 Q3.6 25 8 25 H12 L13.2 26.7 H21.2 V24 M21.2 27.2 V29 M25.9 43.6 V41.9 L24.2 40.9 H20.9 V39 M31 33.5 H36 M45.8 24.8 Q50.8 24.7 53.9 29 M60 25.6 H70.4 V28.7 M73.5 24 V29 M73 44 V42.1 H84 M87.7 33 V36.1 M95.6 32 V36.6 M119 24 V25.9 H133 M110 35 H120 V32 M123.3 32 V36.8 M138.2 27.3 H146.5 V29 M151.3 39.6 V44 M154.5 40 V44',red[5],.79);
 detail+=line('M13.1 24 V26.1 L14.3 27 H15.2 M21.3 23.8 V25 M73.5 24 V27.2 M64 26.6 H69.7 M114 34.9 H120 V32.1 M120 26.2 H128 M139 27.3 H146.1 M154.5 40.5 V44',W,.47);
 out+=clip('face',path(shape,W,O,0,'clip-rule="evenodd"'),detail);
 out+=path('M158 23 H161.2 V24 H160.1 V27 H159.1 V24 H158Z M162 27 V23 H162.95 L164.5 24.7 166 23 H167 V27 H166 V24.6 L164.5 26.1 163 24.6 V27Z',W);
 return out;
}
function nokia(){
 return path('M1 17V1H9L19.7 12.8V1H24V17H16L5.2 5.1V17Z M31.8 1H42.4Q48 1 48 6.1V11.9Q48 17 42.4 17H31.8Q26.5 17 26.5 11.9V6.1Q26.5 1 31.8 1ZM32 5V13H42.6V5Z M50.5 1H55.7V17H50.5Z M55.7 9L63.9 1H71L62.1 8.7 72.1 17H64.2Z M73 1H78V17H73Z M79.3 17L88.6 1H94.9L104.3 17H98.4L96.9 14.1H86.4L84.9 17Z M88.4 10.7H95L91.7 4.8Z',W,O,0,'fill-rule="evenodd"')
}
const digits=[
'M3.5 .5H9.5L12.5 3.5V10.5L9.5 13.5H3.5L.5 10.5V3.5Z M3.5 3.5H9.5V10.5H3.5Z',
'M3.5 .5H6.5L9.5 3.5V13.5H6.5V3.5H3.5Z',
'M.5 .5H9.5L12.5 3.5V5.5L9.5 8.5H3.5V10.5H12.5V13.5H.5V8.5L3.5 5.5H9.5V3.5H.5Z',
'M3.5 .5H9.5L12.5 3.5V5.5L11 7L12.5 8.5V10.5L9.5 13.5H3.5L.5 10.5H9.5V8.5H3.5V5.5H9.5V3.5H.5Z',
'M.5 .5H3.5V7.5H9.5V.5H12.5V13.5H9.5V10.5H3.5L.5 7.5Z',
'M.5 .5H12.5V3.5H3.5V5.5H9.5L12.5 8.5V10.5L9.5 13.5H.5V10.5H9.5V8.5H3.5L.5 5.5Z',
'M3.5 .5H8.5L11.5 3.5H3.5V5.5H9.5L12.5 8.5V10.5L9.5 13.5H3.5L.5 10.5V3.5Z M3.5 8.5H9.5V10.5H3.5Z',
'M2.5 .5H10.5L12.5 2.5V13.5H9.5V3.5H3.5V5.5H.5V2.5Z',
'M2.5 .5H10.5L12.5 2.5V5.5L11.1 7L12.5 8.5V11.5L10.5 13.5H2.5L.5 11.5V8.5L1.9 7 .5 5.5V2.5Z M3.5 3.5H9.5V5.5H3.5Z M3.5 8.5H9.5V10.5H3.5Z',
'M3.5 .5H9.5L12.5 3.5V10.5L9.5 13.5H3.5L.5 10.5H9.5V8.5H3.5L.5 5.5V3.5Z M3.5 3.5H9.5V5.5H3.5Z'];
const mini=['M0 0H6V5H0ZM2 1H4V4H2Z','M2 0H5V5H3V1H2Z','M0 0H6V3H2V4H6V5H0V2H4V1H0Z','M0 0H6V5H0V4H4V3H0V2H4V1H0Z','M0 0H2V2H4V0H6V5H4V3H0Z','M0 0H6V1H2V2H6V5H0V4H4V3H0Z','M0 0H6V1H2V2H6V5H0ZM2 3H4V4H2Z','M0 0H6V5H4V1H0Z','M0 0H6V5H0ZM2 1H4V2H2ZM2 3H4V4H2Z','M0 0H6V5H0V4H4V3H0ZM2 1H4V2H2Z'];
function numeral(kind,i){
 if(kind==='numbers')return path(mini[i],W,O,0,'fill-rule="evenodd"');
 if(kind==='bigfatnumbers')return path(digits[i],O,W,.97,'stroke-linejoin="round"');
 // The medium font has a square footprint with a wider outline.
 return group(path(digits[i],O,W,1.37,'stroke-linejoin="round"'),'translate(.18 .215) scale(.664 .612)');
}
function life(){
 let d='M.6 8.5L15 4.6H36.8L40.5 .55H42L55.4 8V9L42 16.45H40.5L36.8 12.4H15Z';
 return path(d,'#666',W,1,'stroke-linejoin="round"')+path('M4.7 8.5L15.4 6.1H37.4L41.1 2H41.8L53.9 8.5 41.8 15H41.1L37.4 10.9H15.4Z',K)+path('M21.5 5V12 M31.5 5V12',O,'#666',3)+path('M21.5 5V12 M31.5 5V12',O,W,1);
}
function health(i,bold=false){
 if(bold)return path('M6.5 1H42L44 3V5L39 10H2L1 9V6.5Z',O,M,1.96,'stroke-linejoin="round"')+path('M16.5 2L9.5 9M25.5 2L18.5 9M34.5 2L27.5 9',O,M,.82);
 let out='<defs>'+linear('energy',[[0,'#00f'],[.24,'#3838ff'],[.53,'#8478ff'],[.81,'#d6caff'],[1,'#fff1ff']],0,.5,1,.5)+'</defs>';
 out+=path('M5.6 .5H41.5L42.5 1.5V3.4L37.4 8.5H1.5L.5 7.5V5.6Z',K,M,1,'stroke-linejoin="round"');
 const seg='M6.7 2H14.7L9.7 7H1.7Z M15.7 2H23.7L18.7 7H10.7Z M24.7 2H32.7L27.7 7H19.7Z M33.7 2H41.7L36.7 7H28.7Z';
 out+=path(seg,'#000055');
 if(i){let x=6.7+9*Math.floor((i-1)/16)+.5*((i-1)%16+1);out+=clip('charged',path('M0 1H'+(x+1)+'L'+(x-6)+' 8H0Z'),rect(1.6,2,40.2,5,url('energy')));out=out.replace(/<defs><clipPath id="charged"[\s\S]*$/,v=>clip('slots',path(seg),v))}
 return out;
}
function boost(i){
 let out='<defs>'+linear('thrust',[[0,'#b72200'],[.32,'#c74400'],[.6,'#db6100'],[.86,'#ef8b00'],[1,'#ffab00']],0,.6,1,.4)+'</defs>';
 let d='M1.55 9.5H38.5L43.5 4.5V1.55H44.4L45.5 2.6V7.6L39.55 13.5H4.45L1.55 10.6Z';
 if(i){
 const edge=i<48?i-8.5:i-8.6;
 out+=clip("fuel",path(d),path("M-10 0H"+edge+"l14 14H-10Z",url("thrust")));
 }
 return out+path(d,O,M,1,'stroke-linejoin="round"');
}
function clock(i){
 const colors=['#777','#888','#999','#aaa','#ccc','#ddd','#eee','#fff'];
 let out=path('M6.4 .5H15.6L21.5 6.4V15.6L15.6 21.5H6.4L.5 15.6V6.4Z',K,M,1,'stroke-linejoin="round"');
 const point=idx=>{let a=Math.PI*idx/4;return round(11+14*Math.sin(a))+' '+round(11-14*Math.cos(a))};
 let s='';for(let j=i;j<8;j++)s+=path('M11 11L'+point(j)+' '+point(j+1)+'Z',colors[j],colors[j],.055);
 return out+clip('ticks',path('M7 2H15L20 7V15L15 20H7L2 15V7Z'),s)+path('M9.5 8H12.5L14 9.5V12.5L12.5 14H9.5L8 12.5V9.5Z',K);
}
function windowFrame(i){
 if(i>=10||i===0){
 const len=i===10?16:i===11?12:8;
 return [D,Z,M,W].map((c,j)=>rect(11-len/2+j,10,len-2*j,2,c)).join('');
 }
 const box=(w,h,c)=>path('M'+(11.5-w/2)+' '+(11.5-h/2)+'h'+(w-1)+'v'+(h-1)+'h-'+(w-1)+'Z',O,c,1);
 if(i===1||i===9)return box(12,10,Z)+box(22,6,M)+rect(8,8,6,1,W)+rect(8,13,6,1,W)+rect(10,10,2,2,D);
 if(i===2||i===8)return box(22,8,D)+box(16,12,Z)+box(6,18,M)+path('M8.5 6V16M13.5 6V16',O,W,1);
 if(i===3||i===7)return box(20,10,D)+box(18,18,Z)+box(22,14,M)+path('M.5 17.5V4.5H11M11 17.5H21.5V9',O,W,1);
 let checker='';
 if(i!==5)for(let j=0;j<18;j++)checker+=path('M2 '+(2.5+j)+'H20',O,K,1,'stroke-dasharray="1 1" stroke-dashoffset="'+(j%2)+'"');
 return checker+box(20,20,Z)+box(22,22,M)+rect(0,0,22,1,'#dfd');
}
function fx(n,i){
 if(n==='shield'){
 let s='<defs>'+radial('glow',[[0,W],[.19,'#fff4ff'],[.37,'#f6d2fe',.98],[.53,'#dcb2ed',.85],[.76,'#b993c0',.43],[1,'#9567a2',0]])+'</defs>';
 const xyz=[0,1,2].map(j=>{let a=(j*120+i*20-90)*Math.PI/180;return [9+5.42*Math.cos(a),8.74+2.71*Math.sin(a),Math.sin(a)]}).sort((a,b)=>a[2]-b[2]);
 for(let [x,y,z] of xyz)s+=circle(round(x),round(y),round(5.4+z*.76),url('glow'));
 return s;
 }
 if(n==='tele'){
 const angles=[45,37.5,30,22.5,15,7.5,0,-7.5,-15,-22.5,-30,-37.5];
 let s='';
 const radii=[4.15,5.65,8,11.75,2.25,3.125,4.15,5.65,8,11.75,2.25,3.125];
 function ring(r,o){
 const d='M'+(9-r)+' '+(9-r)+'h'+(2*r)+'v'+(2*r)+'h-'+(2*r)+'Z';
 return group(path(d,O,'#fc8500',r*.62+.8,'opacity=".18"')+path(d,O,'#ff9700',r*.46+.48)+path(d,O,'#ffb400',.35,'opacity=".48"'),'rotate('+angles[i]+' 9 9)','opacity="'+o+'"');
 }
 const r=radii[i];
 if(r>5)s+=ring(.8+r*.06,.42);
 
 s+=ring(r,1);
 return s;
 }
 const k=i%6;
 const x=[8.8,9.2,9.05,8.9,8.65,8.5][k],y=[5.1,5,4.9,4.85,4.85,5][k];
 let out='<defs>'+radial('star',[[0,W],[.36,W],[.53,'#d6eeff',.97],[.71,'#91baff',.61],[1,'#678aff',0]])+linear('shaft',[[0,'#42509c'],[1,'#1b2f6b']])+'</defs>';
 out+=path('M.6 5L'+x+' 1.1 17.4 5 9 17.6Z',url('shaft'))+path('M.8 5L9 8.8V17.4Z','#363986');
 out+=group(ellipse(x,y,10.2,2.8,url('star'))+ellipse(x,y,5.25,5.4,url('star'))+path('M'+x+' 1.7l5.2 3.75 -5.2 3.9 -5.1 -3.9Z',W,O,0,'opacity=".83"'),'rotate('+[0,-9,-12,0,12,9][k]+' '+x+' '+y+')');
 return out;
}
function draw(n,i=0){
 switch(n){
 case 'mainlogo':case 'mastlogo':return wordmark(n==='mastlogo');
 case 'splashn':return nokia();
 case 'health_normal':case 'health_bold':return health(i,n==='health_bold');
 case 'life':return life();
 case 'clock':return clock(i);
 case 'window':return windowFrame(i);
 case 'boost':return boost(i);
 case 'evolver_bar-empty':case 'evolver_bar-full':return path('M1 0H92V1H93V3H92V4H1V3H0V1H1Z',n.endsWith('empty')?'none':'#3355cc')+path('M1 .5H92M1 3.5H92M.5 1V3M92.5 1V3',O,'#002288',1)+(n.endsWith('full')?rect(1,1,91,1,'#7788cc'):'');
 case 'numbers':case 'bigfatnumbers':case 'fatnumbers':return numeral(n,i);
 default:return fx(n,i);
 }
}
function panel(n,i,prefix){
 let [w,h]=sizes[n];
 let v=clip('bounds',rect(0,0,w,h,W),draw(n,i));
 return v.replaceAll('id="','id="'+prefix).replaceAll('url(#','url(#'+prefix);
}
function sheet(n,s=1){
 let [w,h,c]=sizes[n];
 let arr=Array.from({length:c},(_,i)=>group(panel(n,i,'f'+i+'-'),'translate(0 '+i*h+')','id="frame-'+i+'"'));
 return svg(w,h*c,arr.join('\n'),s);
}
module.exports={wordmark,nokia,svg,group,draw,sheet,panel,sizes,path,rect,ellipse,circle,linear,radial,line,url};
