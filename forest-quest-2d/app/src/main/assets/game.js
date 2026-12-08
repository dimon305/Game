(()=>{'use strict';
const canvas=document.querySelector('#world'),ctx=canvas.getContext('2d',{alpha:false}),$=id=>document.getElementById(id);
const LOW={w:384,h:216},T=16,MAP_W=72,MAP_H=54;let scale=1,viewW=LOW.w,viewH=LOW.h,world=[],decor=[],houses=[],npcs=[],crops=[],tilled=[],rocks=[],active=false,paused=false,dialogue=null,keys={},held={},last=0,clock=480,day=1,coins=20,health=5,energy=100,tool=0,inventory={Семена:8,Репа:0,Древесина:0,Камень:0,Ягоды:0},player={x:18*T,y:25*T,dir:'down',walk:0},camera={x:0,y:0},quest=0,saveKey='quiet-valley-save-v2';
const palette={grass:['#557c4b','#5f874e','#4d7447'],path:['#b79a68','#c5a777','#aa8d60'],water:['#477f91','#5798a5','#3e7186'],soil:['#76533a','#896044','#674a36'],wall:'#8e674b'};
function resize(){const d=Math.min(devicePixelRatio||1,2);canvas.width=Math.floor(innerWidth*d);canvas.height=Math.floor(innerHeight*d);ctx.imageSmoothingEnabled=false;scale=Math.min(canvas.width/LOW.w,canvas.height/LOW.h);viewW=canvas.width/scale;viewH=canvas.height/scale;ctx.setTransform(d,0,0,d,0,0)}addEventListener('resize',resize);resize();
function tile(x,y,v){if(x>=0&&y>=0&&x<MAP_W&&y<MAP_H)world[y*MAP_W+x]=v}function at(x,y){return world[y*MAP_W+x]??1}
function buildWorld(){world=Array(MAP_W*MAP_H).fill(0);decor=[];houses=[];npcs=[];crops=[];tilled=[];rocks=[];
for(let y=0;y<MAP_H;y++)for(let x=0;x<MAP_W;x++){let v=0;if(x<2||y<2||x>MAP_W-3||y>MAP_H-3)v=1;if((x*13+y*7)%41===0&&v===0)v=2;tile(x,y,v)}
// river winding through eastern woods
for(let y=2;y<MAP_H-2;y++){let x=48+Math.floor(Math.sin(y*.19)*3);for(let dx=-1;dx<=1;dx++)tile(x+dx,y,3)}
// bridge to the old mine
for(let x=47;x<53;x++)tile(x,17,2);for(let x=52;x<61;x++)tile(x,17,2);for(let y=14;y<18;y++)tile(60,y,2);tile(60,14,5);
// village paths
for(let x=8;x<49;x++)for(let dy=0;dy<2;dy++)tile(x,17+dy,2);
for(let y=17;y<39;y++)for(let dx=0;dx<2;dx++)tile(26+dx,y,2);
for(let x=7;x<25;x++)for(let y=29;y<40;y++)tile(x,y,0);
// farm clearing, soil beds
for(let y=29;y<43;y++)for(let x=7;x<25;x++)tile(x,y,0);
for(let y=33;y<39;y++)for(let x=10;x<18;x++)tile(x,y,4);
for(let y=30;y<43;y++)for(let x=4;x<7;x++)tile(x,y,1);
for(let y=5;y<15;y++)for(let x=56;x<67;x++)tile(x,y,5);
// trees in outer areas, clear paths
for(let y=3;y<MAP_H-3;y++)for(let x=3;x<MAP_W-3;x++){if(at(x,y)===0&&((x*31+y*17)%19===0)&&!(x>6&&x<30&&y>15&&y<44)&&!(x>50&&y>14&&y<38))decor.push({x,y,type:'tree',v:(x+y)%3})}
for(let i=0;i<36;i++){let x=rand(4,MAP_W-5)|0,y=rand(4,MAP_H-5)|0;if(at(x,y)===0)decor.push({x,y,type:'flower',v:i%4})}
npcs=[{name:'Мара',x:22*T,y:17*T,shirt:'#d88b68',hair:'#513b32',talk:'Привет! Ты новый хозяин старой фермы? Я Мара. Давай начнём с простого: расчисти грядку, посади семена и полей их. Семена уже лежат в твоём рюкзаке.'},{name:'Том',x:37*T,y:18*T,shirt:'#7199a0',hair:'#554637',talk:'Я чиню мост на востоке. Если найдёшь древесину в лесу, принеси её мне. Только не ходи в старую шахту без меча.'},{name:'Элли',x:13*T,y:24*T,shirt:'#b78ab7',hair:'#79513c',talk:'Утром у реки часто можно найти ягоды. Заглядывай ко мне, если захочешь обменять урожай.'}];
rocks=[{x:60*T,y:9*T,hp:3},{x:63*T,y:11*T,hp:3},{x:58*T,y:13*T,hp:3}];
}
function rand(a,b){return a+Math.random()*(b-a)}function save(){try{localStorage.setItem(saveKey,JSON.stringify({player,day,clock,coins,health,energy,inventory,crops,tilled,quest}))}catch(e){}}
function load(){try{let s=JSON.parse(localStorage.getItem(saveKey)||'null');if(s){Object.assign({},{ });player=s.player||player;day=s.day||1;clock=s.clock||480;coins=s.coins??20;health=s.health??5;energy=s.energy??100;inventory=s.inventory||inventory;crops=s.crops||[];tilled=s.tilled||[];quest=s.quest||0}}catch(e){}}
function hud(){$('day').textContent=day;$('clock').textContent=String(Math.floor(clock/60)).padStart(2,'0')+':'+String(clock%60).padStart(2,'0');$('health').textContent=health;$('energy').textContent=energy;$('coins').textContent=coins;$('quest').textContent=['Познакомься с Марой у колодца','Подготовь грядку: выбери мотыгу и нажми «Действие»','Посади семена на вспаханную землю','Полей посаженные семена','Поговори с Марой снова','Исследуй долину и развивай ферму'][Math.min(quest,5)]||'Исследуй долину и живи своей историей'}
function toast(s){$('hint').textContent=s}
function openDialog(name,text,callback){dialogue={name,text,callback};$('speaker').textContent=name;$('dialogText').textContent=text;$('dialog').classList.remove('hidden');}
function closeDialog(){if(!dialogue)return;let cb=dialogue.callback;dialogue=null;$('dialog').classList.add('hidden');if(cb)cb()}
$('dialogNext').onclick=closeDialog;
function start(){buildWorld();load();active=true;paused=false;$('start').classList.add('hidden');hud();toast('Подойди к Маре. Для разговора нажми «ДЕЙСТВИЕ».');last=performance.now();requestAnimationFrame(loop)}
$('begin').onclick=start;$('resume').onclick=()=>{$('pause').classList.add('hidden');paused=false;last=performance.now();requestAnimationFrame(loop)};
$('bag').onclick=()=>toggleInventory();$('closeInv').onclick=()=>toggleInventory(false);
function toggleInventory(force){let el=$('inventory');if(force===false||!el.classList.contains('hidden'))el.classList.add('hidden');else{renderInventory();el.classList.remove('hidden')}}
function renderInventory(){$('items').innerHTML='';for(const [name,count] of Object.entries(inventory)){let el=document.createElement('div');el.className='slot';el.innerHTML='<b>'+({Семена:'🌱',Репа:'🥕',Древесина:'🪵',Камень:'🪨',Ягоды:'🫐'}[name]||'•')+'</b>'+name+'<br><span>×'+count+'</span>';$('items').appendChild(el)}}
const toolNames=['Рука','Мотыга','Лейка','Топор','Кирка'];$('tool').onclick=()=>{tool=(tool+1)%toolNames.length;$('tool').innerHTML=['✋','⛏','💧','🪓','🔨'][tool]+'<small>'+toolNames[tool].toUpperCase()+'</small>';toast('Выбран инструмент: '+toolNames[tool])};
function nearest(){let list=npcs.map(n=>({o:n,d:Math.hypot(n.x-player.x,n.y-player.y),kind:'npc'}));return list.filter(a=>a.d<28).sort((a,b)=>a.d-b.d)[0]}
function interact(){if(dialogue){closeDialog();return}let n=nearest();if(n){openDialog(n.o.name,n.o.talk,()=>{if(n.o.name==='Мара'&&quest===0){quest=1;toast('Мара ждёт, когда ты подготовишь грядку.');hud();save()}else if(n.o.name==='Мара'&&quest===4){quest=5;hud();save();openDialog('Мара','Отличная работа! Ты посадил первые семена. Теперь поливай их каждый день, и через пару дней появится урожай. Долина в твоём распоряжении!')}});return}
let x=Math.round((player.x+Math.cos(angle())*19)/T),y=Math.round((player.y+Math.sin(angle())*19)/T),c=crops.find(c=>c.x===x&&c.y===y);
if(c&&c.grown){inventory.Репа++;crops=crops.filter(v=>v!==c);toast('Собрано: репа +1');save();renderInventory();return}if(tool===0&&tilled.some(p=>p.x===x&&p.y===y)&&!c){if(inventory.Семена>0){inventory.Семена--;crops.push({x,y,water:false,grown:false,age:0});toast('Семена посажены! Теперь выбери лейку и полей грядку.');if(quest===2)quest=3;hud();save();return}else{toast('В рюкзаке закончились семена.');return}}
if(at(x,y)===5){openDialog('Старая шахта','Внутри темно. На двери выцарапано: «Вернись, когда будешь готов». Пока шахта закрыта.');return}
if(at(x,y)===3){toast('Река глубокая. Позже здесь можно будет рыбачить.');return}
toast('Здесь пока нечего делать. Попробуй поговорить с жителями или поработать на грядке.')}
function angle(){return ({up:-Math.PI/2,down:Math.PI/2,left:Math.PI,right:0})[player.dir]||0}
function useTool(){if(energy<=0){toast('Ты устал. Отдохни до следующего утра.');return}let x=Math.round((player.x+Math.cos(angle())*19)/T),y=Math.round((player.y+Math.sin(angle())*19)/T),v=at(x,y);if(tool===1&&v===4&&!tilled.some(p=>p.x===x&&p.y===y)){tilled.push({x,y});energy-=2;toast('Земля вспахана! Выбери руку (✋) и нажми «ДЕЙСТВИЕ», чтобы посадить семена.');if(quest===1)quest=2}
else if(tool===2){let c=crops.find(c=>c.x===x&&c.y===y);if(c){c.water=true;energy-=1;toast('Семена политы. Урожай созреет через несколько игровых дней.');if(quest===3)quest=4}else toast('Поливать можно только посаженные семена.')}
else if(tool===3&&decor.some(d=>d.x===x&&d.y===y&&d.type==='tree')){inventory.Древесина+=2;energy-=3;toast('Получено 2 древесины');decor=decor.filter(d=>!(d.x===x&&d.y===y))}
else if(tool===4&&rocks.some(r=>Math.floor(r.x/T)===x&&Math.floor(r.y/T)===y)){let r=rocks.find(r=>Math.floor(r.x/T)===x&&Math.floor(r.y/T)===y);r.hp--;energy-=3;if(r.hp<=0){rocks=rocks.filter(a=>a!==r);inventory.Камень+=2;toast('Получено 2 камня')}else toast('Камень раскалывается...')}
else toast('Неподходящий инструмент. Попробуй мотыгой обработать коричневую грядку.');hud();save()}
function action(){if(!active||paused)return;if(dialogue){closeDialog();return}if(tool===1||tool===2||tool===3||tool===4){useTool();return}interact()}
function move(dt){let dx=(held.right?1:0)-(held.left?1:0),dy=(held.down?1:0)-(held.up?1:0);if(!dx&&!dy)return;let l=Math.hypot(dx,dy);dx/=l;dy/=l;player.x+=dx*65*dt;player.y+=dy*65*dt;player.dir=Math.abs(dx)>Math.abs(dy)?(dx>0?'right':'left'):(dy>0?'down':'up');player.walk+=dt*9;player.x=Math.max(T*3,Math.min((MAP_W-3)*T,player.x));player.y=Math.max(T*3,Math.min((MAP_H-3)*T,player.y));if(blocked(player.x,player.y)){player.x-=dx*65*dt;player.y-=dy*65*dt}}
function blocked(x,y){let tx=Math.floor(x/T),ty=Math.floor(y/T);if([at(tx,ty),at(tx+1,ty),at(tx,ty+1),at(tx+1,ty+1)].some(v=>v===1||v===3||v===5))return true;if(decor.some(d=>d.type==='tree'&&Math.abs(d.x*T+8-x)<12&&Math.abs(d.y*T+8-y)<12))return true;if(houses.some(h=>x>h.x*T-8&&x<(h.x+h.w)*T+8&&y>h.y*T-3&&y<(h.y+h.h)*T+8))return true;return false}
function tick(dt){move(dt);clock+=dt*3;if(clock>=1200){clock=360;day++;energy=100;health=Math.min(5,health+1);for(let c of crops){if(c.water){c.age++;c.water=false;if(c.age>=2)c.grown=true}}toast('Наступило утро. Энергия восстановлена.');save()}for(let n of npcs)n.phase=(n.phase||0)+dt;camera.x=player.x-viewW/2;camera.y=player.y-viewH/2;camera.x=Math.max(0,Math.min(MAP_W*T-viewW,camera.x));camera.y=Math.max(0,Math.min(MAP_H*T-viewH,camera.y));hud()}
function rect(x,y,w,h,c){ctx.fillStyle=c;ctx.fillRect(Math.round(x),Math.round(y),w,h)}
function drawTile(x,y,v){let px=x*T-camera.x,py=y*T-camera.y;if(v===0){let a=palette.grass[(x*17+y*7)%3];rect(px,py,T,T,a);if((x*5+y*3)%7===0)rect(px+4,py+5,2,2,'#83a45d');if((x*9+y)%11===0)rect(px+11,py+12,2,2,'#3d6841')}else if(v===1){rect(px,py,T,T,'#34543b');rect(px+2,py+3,12,10,'#294632')}else if(v===2){rect(px,py,T,T,palette.path[(x+y)%3]);rect(px+3,py+5,2,2,'#947a54');rect(px+11,py+12,3,2,'#d1b987')}else if(v===3){rect(px,py,T,T,palette.water[(x+y)%3]);rect(px+(x+y)%10,py+4,5,1,'#9bc7ba');rect(px+3,py+11,3,1,'#78b3ac')}else if(v===4){rect(px,py,T,T,palette.soil[(x+y)%3]);rect(px+2,py+3,12,1,'#a67a52')}else if(v===5){rect(px,py,T,T,'#4b4037');rect(px+2,py+2,12,12,'#78614a');rect(px+5,py+4,6,8,'#211f1b')}}
function drawHouse(h){let x=h.x*T-camera.x,y=h.y*T-camera.y,w=h.w*T,hh=h.h*T;rect(x-3,y+10,w+6,hh-8,'#47382f');rect(x,y+13,w,hh-13,'#c7a77b');rect(x-5,y,w+10,18,h.roof);for(let i=0;i<h.w;i++){rect(x+i*T,y+3,14,4,h.roof);if(i%2===0)rect(x+i*T+2,y+7,10,3,'#493c39')}rect(x+w/2-5,y+hh-20,10,20,'#64452f');rect(x+5,y+20,8,7,'#8dc1bd');rect(x+w-13,y+20,8,7,'#8dc1bd');rect(x+7,y+20,1,7,'#e5d7a8');rect(x+w-12,y+20,1,7,'#e5d7a8')}
function tree(d){let x=d.x*T-camera.x,y=d.y*T-camera.y;rect(x+5,y+8,7,9,'#694631');rect(x+1,y+2,15,9,['#2d593b','#376b42','#315f3c'][d.v]);rect(x+3,y,10,9,'#477b48');rect(x+4,y+2,3,2,'#79a45b')}
function sprite(x,y,color,hair,dir,frame){let bob=frame?1:0;rect(x+4,y+11+bob,8,3,'#263328');rect(x+5,y+6+bob,6,7,color);rect(x+5,y+2+bob,6,5,'#e5b98b');rect(x+4,y+1+bob,8,3,hair);rect(x+4,y+4+bob,2,3,hair);if(dir==='left')rect(x+5,y+4+bob,1,1,'#263328');else if(dir==='right')rect(x+10,y+4+bob,1,1,'#263328');else{rect(x+6,y+4+bob,1,1,'#263328');rect(x+9,y+4+bob,1,1,'#263328')}}
function draw(){ctx.setTransform(1,0,0,1,0,0);ctx.fillStyle='#243a2c';ctx.fillRect(0,0,canvas.width,canvas.height);ctx.setTransform(canvas.width/LOW.w,0,0,canvas.height/LOW.h,0,0);ctx.imageSmoothingEnabled=false;let cw=viewW,ch=viewH;for(let y=Math.floor(camera.y/T);y<Math.ceil((camera.y+ch)/T)+1;y++)for(let x=Math.floor(camera.x/T);x<Math.ceil((camera.x+cw)/T)+1;x++)drawTile(x,y,at(x,y));for(let h of houses)drawHouse(h);for(let d of decor)if(d.type==='tree')tree(d);for(let p of tilled){let x=p.x*T-camera.x,y=p.y*T-camera.y;rect(x+2,y+3,12,10,'#76533a');rect(x+3,y+6,10,1,'#a67a52')}for(let c of crops){let x=c.x*T-camera.x,y=c.y*T-camera.y;rect(x+4,y+5,8,7,'#6d4a36');if(c.grown){rect(x+6,y+1,4,8,'#d2a84e');rect(x+4,y+4,8,5,'#e2bf63')}else if(c.age){rect(x+7,y+3,2,6,'#6ba34f');rect(x+4,y+4,8,2,'#78b65a')}else{rect(x+7,y+4,2,4,'#a6c66a');rect(x+5,y+5,6,2,'#80aa54')}if(c.water)rect(x+2,y+12,2,2,'#76b8ce')}
for(let r of rocks){let x=r.x-camera.x,y=r.y-camera.y;rect(x,y+5,12,8,'#777c78');rect(x+3,y+2,7,7,'#a4aaa0')}
for(let n of npcs){let x=n.x-camera.x,y=n.y-camera.y;sprite(x,y,n.shirt,n.hair,'down',Math.floor(n.phase*2)%2);rect(x-5,y-9,n.name.length*4+10,8,'#eee4c6');ctx.fillStyle='#34402f';ctx.font='5px monospace';ctx.fillText(n.name,x-2,y-3)}
sprite(player.x-camera.x-8,player.y-camera.y-8,'#5d8eb1','#694a35',player.dir,Math.floor(player.walk)%2);
}
function loop(now){if(!active||paused)return;let dt=Math.min(.05,(now-last)/1000);last=now;tick(dt);draw();requestAnimationFrame(loop)}
for(let b of document.querySelectorAll('[data-dir]')){let dir=b.dataset.dir;b.addEventListener('pointerdown',e=>{e.preventDefault();held[dir]=true;b.classList.add('pressed');b.setPointerCapture(e.pointerId)});for(let ev of ['pointerup','pointercancel','lostpointercapture'])b.addEventListener(ev,()=>{held[dir]=false;b.classList.remove('pressed')})}
addEventListener('keydown',e=>{let map={ArrowUp:'up',w:'up',ArrowDown:'down',s:'down',ArrowLeft:'left',a:'left',ArrowRight:'right',d:'right'};if(map[e.key]){held[map[e.key]]=true;e.preventDefault()}if(e.key===' '||e.key==='Enter')action();if(e.key==='i')toggleInventory()});
addEventListener('keyup',e=>{let map={ArrowUp:'up',w:'up',ArrowDown:'down',s:'down',ArrowLeft:'left',a:'left',ArrowRight:'right',d:'right'};if(map[e.key])held[map[e.key]]=false});
$('act').onclick=action;draw();})();