/* TECH KADAK — Kadak Store app logic. Sab features asal mein kaam karte hain, koi fake count nahi. */
const $=s=>document.querySelector(s), $$=s=>[...document.querySelectorAll(s)];
const apps=window.TK_APPS||[], news=window.TK_NEWS||[];
const esc=s=>String(s).replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
const store={
  get(k,d){try{const v=localStorage.getItem('tk-'+k);return v?JSON.parse(v):d}catch(e){return d}},
  set(k,v){try{localStorage.setItem('tk-'+k,JSON.stringify(v))}catch(e){}}
};
let favs=new Set(store.get('favs',[]));
let recent=store.get('recent',[]);
let activeCat='All Apps', query='', sortMode='trending', shown=12;

/* logo + favicon (Rohit ka diya hua logo) */
if(window.TK_LOGO) $$('[data-logo]').forEach(img=>img.src=window.TK_LOGO);
if(window.TK_FAVICON){const l=document.createElement('link');l.rel='icon';l.href=window.TK_FAVICON;document.head.appendChild(l);}

/* theme */
if(store.get('theme','dark')==='light') document.body.classList.add('light');
const syncThemeBtn=()=>{$('#themeBtn').textContent=document.body.classList.contains('light')?'☀️':'🌙'};
syncThemeBtn();
$('#themeBtn').onclick=()=>{document.body.classList.toggle('light');
  store.set('theme',document.body.classList.contains('light')?'light':'dark');syncThemeBtn();
  toast(document.body.classList.contains('light')?'☀️ Light mode on':'🌙 Dark mode on');};

/* toast */
let toastTimer;
function toast(msg){const t=$('#toast');t.textContent=msg;t.classList.add('on');
  clearTimeout(toastTimer);toastTimer=setTimeout(()=>t.classList.remove('on'),2600);}

/* ticker — asli app naam */
const tickNames=apps.map(a=>a.name).join(' ⚡ ')+' ⚡ ';
$('#ticker').textContent='🔥 ROZ NAYE FREE APPS ⚡ '+tickNames+'🔥 ROZ NAYE FREE APPS ⚡ '+tickNames;

/* categories: reference wale naam, asal filter ke saath */
const CATS=[
  {name:'All Apps',icon:'▦',match:()=>true},
  {name:'Android',icon:'🤖',match:()=>true},
  {name:'Open Source',icon:'</>',match:()=>true},
  {name:'Games',icon:'🎮',match:a=>a.cat==='Games'},
  {name:'Tools',icon:'🔧',match:a=>['Tools','Store','Sync','Sharing','Keyboard'].includes(a.cat)},
  {name:'Customization',icon:'🎨',match:a=>['Launcher','Keyboard','Gallery','Tech Kadak'].includes(a.cat)},
  {name:'Collections',icon:'🗂️',match:null,go:'#collections'},
  {name:'Articles',icon:'📰',match:null,go:'#articles'},
  {name:'Media',icon:'▶️',match:a=>['Video','Audio','Gallery','Reading'].includes(a.cat)},
  {name:'More',icon:'•••',match:null,go:'#apps'},
];
const catMatch=name=>{const c=CATS.find(x=>x.name===name);return c&&c.match?c.match:()=>true};
const catCount=name=>apps.filter(catMatch(name)).length;

function renderCats(){
  $('#catGrid').innerHTML=CATS.map(c=>
    `<button class="cat${activeCat===c.name?' on':''}" data-cat="${esc(c.name)}">
       <span class="c-ic">${c.icon}</span>${esc(c.name)}
       <small>${c.match?catCount(c.name)+' apps':'dekho →'}</small></button>`).join('');
  $$('#catGrid .cat').forEach(b=>b.onclick=()=>selectCat(b.dataset.cat,true));
}
function selectCat(name,scroll){
  const c=CATS.find(x=>x.name===name);
  if(c&&c.go){document.querySelector(c.go).scrollIntoView({behavior:'smooth'});return;}
  activeCat=name; shown=12; renderCats(); renderChips(); renderApps();
  if(scroll) $('#apps').scrollIntoView({behavior:'smooth'});
}
$$('[data-catlink]').forEach(a=>a.addEventListener('click',e=>{
  e.preventDefault(); selectCat(a.dataset.catlink,true);
}));

/* chips: data ki asli categories */
const dataCats=['All Apps',...new Set(apps.map(a=>a.cat))];
function renderChips(){
  $('#chips').innerHTML=dataCats.map(c=>
    `<button class="chip${activeCat===c?' on':''}" data-chip="${esc(c)}">${esc(c)}</button>`).join('');
  $$('#chips .chip').forEach(b=>b.onclick=()=>{activeCat=b.dataset.chip;shown=12;renderCats();renderChips();renderApps();});
}

/* card */
function card(a){
  const fav=favs.has(a.slug);
  return `<article class="card" data-open="${a.slug}" tabindex="0" role="button" aria-label="${esc(a.name)} guide kholo">
    <span class="free-badge">FREE ✓</span>
    <button class="fav-btn${fav?' on':''}" data-fav="${a.slug}" aria-label="Favorite">${fav?'❤️':'🤍'}</button>
    <div class="ic">${a.emoji}</div>
    <h3>${esc(a.name)}</h3>
    <div class="tag">${esc(a.tag)}</div>
    <p>${esc(a.desc)}</p>
    <div class="tags"><span>Open Source</span><span>${esc(a.cat)}</span></div>
    <div class="card-foot"><small>📅 ${esc(a.date)} · Guide ready</small>
      <a class="dl-btn" href="${a.link}" target="_blank" rel="noopener" data-dl="${esc(a.name)}" aria-label="${esc(a.name)} download">⬇</a>
    </div></article>`;
}
function bindCards(root){
  root.querySelectorAll('[data-open]').forEach(el=>{
    el.addEventListener('click',e=>{
      if(e.target.closest('[data-fav]')||e.target.closest('[data-dl]'))return;
      openGuide(el.dataset.open);
    });
    el.addEventListener('keydown',e=>{if(e.key==='Enter')openGuide(el.dataset.open);});
  });
  root.querySelectorAll('[data-fav]').forEach(b=>b.onclick=e=>{e.stopPropagation();toggleFav(b.dataset.fav);});
  root.querySelectorAll('[data-dl]').forEach(a=>a.onclick=()=>toast('⬇ '+a.dataset.dl+' ka official page khul raha hai'));
}
function toggleFav(slug){
  const a=apps.find(x=>x.slug===slug);
  if(favs.has(slug)){favs.delete(slug);toast('🤍 '+a.name+' favorites se hataya');}
  else{favs.add(slug);toast('❤️ '+a.name+' favorites mein save ho gaya');}
  store.set('favs',[...favs]); renderAll();
}

/* daily apps: date se roz badalte hain */
function dailyApps(){
  const d=new Date(),seed=d.getFullYear()*372+(d.getMonth()+1)*31+d.getDate();
  const pool=apps.filter(a=>a.cat!=='Tech Kadak');const out=[];let s=seed;
  while(out.length<5&&out.length<pool.length){s=(s*1103515245+12345)%2147483648;
    const a=pool[s%pool.length];if(!out.includes(a))out.push(a);}
  return out;
}
$('#todayLine').textContent=new Date().toLocaleDateString('hi-IN',{weekday:'long',day:'numeric',month:'long'})
  +' — handpicked latest & useful apps for you';
const daily=dailyApps();
$('#dailyGrid').innerHTML=daily.map(card).join(''); bindCards($('#dailyGrid'));
$('#sideDaily').innerHTML='<div class="side-daily">'+daily.map(a=>
  `<button data-open="${a.slug}"><span class="s-ic">${a.emoji}</span><span><b>${esc(a.name)}</b><small>${esc(a.tag)}</small></span></button>`).join('')+'</div>';
bindCards($('#sideDaily'));

/* trending / popular: trending flag wale, bina fake count ke */
const trending=apps.filter(a=>a.trending);
const trendRow=(a,i)=>`<button class="trend" data-open="${a.slug}">
  <span class="rank">${i+1}</span><span class="t-ic">${a.emoji}</span>
  <span><b>${esc(a.name)}</b><small>${esc(a.tag)}</small></span>
  <span class="t-tag">🔥 ${esc(a.cat)}</span></button>`;
$('#trendList').innerHTML=trending.slice(0,5).map(trendRow).join(''); bindCards($('#trendList'));
$('#popularList').innerHTML=trending.slice(0,3).map(trendRow).join(''); bindCards($('#popularList'));

/* saare apps: search + filter + sort + load more */
function filtered(){
  let list=apps.filter(a=>{
    const catOk=dataCats.includes(activeCat)
      ? (activeCat==='All Apps'||a.cat===activeCat)
      : catMatch(activeCat)(a);
    const qOk=!query||(a.name+' '+a.tag+' '+a.desc+' '+a.cat).toLowerCase().includes(query);
    return catOk&&qOk;
  });
  if(sortMode==='az') list.sort((x,y)=>x.name.localeCompare(y.name));
  else if(sortMode==='new') list.sort((x,y)=>y.date.localeCompare(x.date));
  else list.sort((x,y)=>(y.trending?1:0)-(x.trending?1:0)||y.date.localeCompare(x.date));
  return list;
}
function renderApps(){
  const list=filtered();
  $('#appGrid').innerHTML=list.slice(0,shown).map(card).join(''); bindCards($('#appGrid'));
  $('#empty').style.display=list.length?'none':'block';
  $('#countLine').textContent=list.length+' apps — har ek ka official download link aur poora guide yahi hai.';
  const more=$('#moreBtn');
  more.style.display=list.length>shown?'flex':'none';
  more.textContent='Aur Apps Dikhao ↓ ('+(list.length-shown)+' bache hain)';
}
$('#moreBtn').onclick=()=>{shown+=12;renderApps();};
$('#sortSel').onchange=e=>{sortMode=e.target.value;renderApps();};

/* search + suggestions */
const qInput=$('#q'), suggest=$('#suggest');
qInput.addEventListener('input',()=>{
  query=qInput.value.toLowerCase().trim(); shown=12; renderApps();
  if(!query){suggest.classList.remove('on');return;}
  const hits=apps.filter(a=>(a.name+' '+a.tag+' '+a.cat).toLowerCase().includes(query)).slice(0,6);
  suggest.innerHTML=hits.length?hits.map(a=>
    `<button data-open="${a.slug}"><span class="s-ic">${a.emoji}</span><span><b>${esc(a.name)}</b><small>${esc(a.tag)} · ${esc(a.cat)}</small></span></button>`).join('')
    :'<button disabled>😅 Kuch nahi mila — doosra naam try karo</button>';
  suggest.classList.add('on'); bindCards(suggest);
});
qInput.addEventListener('keydown',e=>{
  if(e.key==='Enter'){suggest.classList.remove('on');$('#apps').scrollIntoView({behavior:'smooth'});}
});
document.addEventListener('click',e=>{if(!e.target.closest('.searchbox'))suggest.classList.remove('on');});
$('#searchBtn').onclick=()=>{window.scrollTo({top:0,behavior:'smooth'});setTimeout(()=>qInput.focus(),450);};
document.addEventListener('keydown',e=>{
  if(e.key==='/'&&document.activeElement!==qInput&&!/INPUT|TEXTAREA/.test(document.activeElement.tagName)){
    e.preventDefault();window.scrollTo({top:0,behavior:'smooth'});setTimeout(()=>qInput.focus(),350);}
  if(e.key==='Escape'){closeGuide();closeDrawer();}
});

/* collections: asli packs, click = filter */
const COLLECTIONS=[
  {icon:'🤖',name:'Best Android Apps',sub:'Roz kaam aane wale',cls:'col-1',cats:['Tools','Productivity','Sharing','Store']},
  {icon:'🎨',name:'Customization Pack',sub:'Phone ko apna banao',cls:'col-2',cats:['Launcher','Keyboard','Gallery','Tech Kadak']},
  {icon:'</>',name:'Open Source Pack',sub:'Free, bina ads, bina tracking',cls:'col-3',cats:null},
  {icon:'✅',name:'Productivity Pack',sub:'Kaam tez, tension kam',cls:'col-4',cats:['Productivity','Notes','Email','Reading']},
];
$('#collectionGrid').innerHTML=COLLECTIONS.map((c,i)=>{
  const n=c.cats?apps.filter(a=>c.cats.includes(a.cat)).length:apps.length;
  return `<button class="collection ${c.cls}" data-col="${i}"><span class="col-ic">${c.icon}</span>
    <b>${c.name}</b><small>${c.sub} · ${n} apps</small></button>`;
}).join('');
$$('#collectionGrid .collection').forEach(b=>b.onclick=()=>{
  const c=COLLECTIONS[+b.dataset.col];
  activeCat='All Apps'; query=''; qInput.value='';
  const list=c.cats?apps.filter(a=>c.cats.includes(a.cat)):apps;
  $('#appGrid').innerHTML=list.map(card).join(''); bindCards($('#appGrid'));
  $('#countLine').textContent=c.name+' — '+list.length+' apps';
  $('#moreBtn').style.display='none'; $('#empty').style.display='none';
  renderCats(); renderChips();
  $('#apps').scrollIntoView({behavior:'smooth'});
  toast('📚 '+c.name+' khul gaya');
});

/* favorites + recent */
function renderFavs(){
  const list=apps.filter(a=>favs.has(a.slug));
  $('#favGrid').innerHTML=list.map(card).join(''); bindCards($('#favGrid'));
  $('#favEmpty').style.display=list.length?'none':'block';
  const rec=recent.map(s=>apps.find(a=>a.slug===s)).filter(Boolean);
  $('#recentWrap').style.display=rec.length?'block':'none';
  $('#recentRow').innerHTML=rec.map(a=>
    `<button data-open="${a.slug}"><span>${a.emoji}</span>${esc(a.name)}</button>`).join('');
  bindCards($('#recentRow'));
}

/* articles */
$('#newsGrid').innerHTML=news.map((n,i)=>`<article class="card article" data-news="${i}" tabindex="0" role="button">
  <div class="a-cat">${esc(n.cat)} · ${esc(n.date)}</div><h3>${esc(n.title)}</h3><p>${esc(n.body)}</p>
  <span class="read-more">Poora Padho →</span></article>`).join('');
$$('#newsGrid .article').forEach(el=>{
  const open=()=>openArticle(+el.dataset.news);
  el.onclick=open; el.onkeydown=e=>{if(e.key==='Enter')open();};
});

/* apne apps */
const own=apps.filter(a=>a.cat==='Tech Kadak');
$('#ownGrid').innerHTML=own.map(card).join(''); bindCards($('#ownGrid'));

/* guide modal */
const STEP_TITLES=['Download','Install','Pehli Baar Kholo','Set Karo'];
const STEP_ICONS=['⬇️','📲','🚀','⚙️'];
function openGuide(slug){
  const a=apps.find(x=>x.slug===slug); if(!a)return;
  recent=[slug,...recent.filter(s=>s!==slug)].slice(0,8); store.set('recent',recent); renderFavs();
  const related=apps.filter(x=>x.cat===a.cat&&x.slug!==slug).slice(0,3);
  const fav=favs.has(slug);
  $('#sheet').innerHTML=`
    <button class="close" onclick="closeGuide()">✕ Band Karo</button>
    <div class="m-ic">${a.emoji}</div>
    <h2>${esc(a.name)}</h2>
    <p class="m-sub"><b>${esc(a.tag)}</b> · ${esc(a.cat)} · FREE ✓ · 📅 ${esc(a.date)}</p>
    <p>${esc(a.desc)}</p>
    <h3 style="margin-top:22px">📸 Screenshot-wise Guide — step by step</h3>
    <div class="steps">${a.guide.map((g,i)=>`<div class="step">
      <div class="phone-frame"><div class="n">${i+1}</div><div class="e">${STEP_ICONS[i]}</div><b>${STEP_TITLES[i]}</b></div>
      <p>${esc(g)}</p></div>`).join('')}</div>
    <div class="limit"><b>Sach wali limit:</b> ${esc(a.limit)}</div>
    <div class="m-actions">
      <a class="btn" href="${a.link}" target="_blank" rel="noopener">⬇ Official Link Se Download Karo</a>
      <button class="btn ghost" id="mFav">${fav?'❤️ Favorite Hai':'🤍 Favorite Karo'}</button>
      <button class="btn ghost" id="mShare">🔗 Share Karo</button>
    </div>
    <p style="color:var(--faint);font-size:13px;margin-top:14px">Guide by Tech Kadak (Rohit Saini). Screenshot steps samjhane ke liye hain; asli app screen version ke hisaab se thodi alag ho sakti hai.</p>
    ${related.length?`<div class="related"><h3>🔥 Isi Type Ke Aur Apps</h3>
      <div class="cards-grid">${related.map(card).join('')}</div></div>`:''}`;
  bindCards($('#sheet'));
  $('#mFav').onclick=()=>{toggleFav(slug);openGuide(slug);};
  $('#mShare').onclick=async()=>{
    const url=location.origin+location.pathname+'#app-'+slug;
    const data={title:a.name+' — Tech Kadak',text:a.name+': '+a.tag+' — free download aur guide',url};
    if(navigator.share){try{await navigator.share(data);}catch(e){}}
    else{try{await navigator.clipboard.writeText(url);toast('🔗 Link copy ho gaya');}
      catch(e){toast('Link: '+url);}}
  };
  $('#modal').classList.add('open'); document.body.style.overflow='hidden';
  history.replaceState(null,'','#app-'+slug);
  $('#sheet').scrollTop=0;
}
function openArticle(i){
  const n=news[i]; if(!n)return;
  $('#sheet').innerHTML=`
    <button class="close" onclick="closeGuide()">✕ Band Karo</button>
    <div class="a-cat" style="color:var(--lime);font-weight:900">${esc(n.cat)} · ${esc(n.date)}</div>
    <h2 style="margin-top:8px">${esc(n.title)}</h2>
    <p class="article-body">${esc(n.body)}</p>
    <p style="color:var(--faint);margin-top:18px">— Tech Kadak · Rohit Saini</p>
    <div class="m-actions" style="margin-top:18px">
      <a class="btn" href="#apps" onclick="closeGuide()">📱 Apps Dekho</a>
      <a class="btn ghost" href="https://t.me/techkadak" target="_blank" rel="noopener">Telegram Join Karo</a>
    </div>`;
  $('#modal').classList.add('open'); document.body.style.overflow='hidden'; $('#sheet').scrollTop=0;
}
window.closeGuide=function(){
  $('#modal').classList.remove('open'); document.body.style.overflow='';
  history.replaceState(null,'',location.pathname);
};
$('#modal').addEventListener('click',e=>{if(e.target.id==='modal')closeGuide();});

/* bell: daily updates panel */
$('#bellBtn').onclick=()=>{
  $('#sheet').innerHTML=`
    <button class="close" onclick="closeGuide()">✕ Band Karo</button>
    <h2>🔔 Daily Updates</h2>
    <p class="m-sub">Aaj ke 5 apps aur latest news — roz yahi milega</p>
    <div class="side-daily">${daily.map(a=>
      `<button data-open="${a.slug}"><span class="s-ic">${a.emoji}</span><span><b>${esc(a.name)}</b><small>${esc(a.tag)}</small></span></button>`).join('')}</div>
    <h3 style="margin:22px 0 10px">📰 Latest News</h3>
    ${news.slice(0,3).map((n,i)=>`<p style="margin-bottom:10px"><b>${esc(n.title)}</b><br>
      <small style="color:var(--faint)">${esc(n.cat)} · ${esc(n.date)}</small></p>`).join('')}
    <div class="m-actions"><a class="btn" href="https://t.me/techkadak" target="_blank" rel="noopener">🔔 Telegram Par Roz Paao</a></div>`;
  bindCards($('#sheet'));
  $('#modal').classList.add('open'); document.body.style.overflow='hidden';
};

/* drawer */
const drawer=$('#drawer'), scrim=$('#scrim');
function openDrawer(){drawer.classList.add('open');scrim.classList.add('on');drawer.setAttribute('aria-hidden','false');}
function closeDrawer(){drawer.classList.remove('open');scrim.classList.remove('on');drawer.setAttribute('aria-hidden','true');}
$('#menuBtn').onclick=openDrawer;
$('#drawerClose').onclick=closeDrawer;
scrim.onclick=closeDrawer;
$$('#drawer a[href^="#"]').forEach(a=>a.onclick=closeDrawer);

/* counters (asli numbers) */
function animateCount(el,target){
  let n=0;const step=Math.max(1,Math.round(target/28));
  const t=setInterval(()=>{n+=step;if(n>=target){n=target;clearInterval(t);}el.textContent=n;},34);
}
animateCount(document.querySelector('[data-count="apps"]'),apps.length);
animateCount(document.querySelector('[data-count="cats"]'),new Set(apps.map(a=>a.cat)).size);

/* reveal on scroll */
const io=new IntersectionObserver(es=>es.forEach(e=>{
  if(e.isIntersecting){e.target.classList.add('in');io.unobserve(e.target);}
}),{threshold:.08});
$$('.reveal').forEach(el=>io.observe(el));

/* bottom nav active + toTop */
const sections=['top','apps','categories','collections','about'];
window.addEventListener('scroll',()=>{
  $('#toTop').classList.toggle('on',scrollY>700);
  let cur='top';
  sections.forEach(id=>{const el=document.getElementById(id);
    if(el&&el.getBoundingClientRect().top<innerHeight*.45)cur=id;});
  $$('.bottombar a').forEach(a=>a.classList.toggle('on',a.getAttribute('href')==='#'+cur));
},{passive:true});
$('#toTop').onclick=()=>window.scrollTo({top:0,behavior:'smooth'});

$('#year').textContent=new Date().getFullYear();

function renderAll(){renderCats();renderChips();renderApps();renderFavs();
  $('#dailyGrid').innerHTML=daily.map(card).join('');bindCards($('#dailyGrid'));}
renderAll();

/* deep link: #app-slug */
if(location.hash.startsWith('#app-')) openGuide(location.hash.slice(5));

/* PWA service worker (https par hi chalega) */
if('serviceWorker' in navigator&&location.protocol==='https:'){
  navigator.serviceWorker.register('sw.js').catch(()=>{});
}
