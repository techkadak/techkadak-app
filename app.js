const $=s=>document.querySelector(s),apps=window.TK_APPS||[],news=window.TK_NEWS||[];
let cat='Sab',query='';
const esc=s=>s.replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
function card(a){return `<article class="card"><div class="ic">${a.emoji}</div><h3>${esc(a.name)}</h3><div class="tag">${esc(a.tag)}</div><p>${esc(a.desc)}</p><div class="meta">${esc(a.cat)} · ${a.date} · FREE ✓</div><a class="dl" href="${a.link}" target="_blank" rel="noopener">⬇️ Download Karo</a><button class="guide-btn" onclick="openGuide('${a.slug}')">📖 Poora Guide</button></article>`}
function dailyApps(){const d=new Date(),seed=d.getFullYear()*372+(d.getMonth()+1)*31+d.getDate();const pool=apps.filter(a=>a.cat!=='Tech Kadak');const out=[];let s=seed;while(out.length<5&&out.length<pool.length){s=(s*1103515245+12345)%2147483648;const a=pool[s%pool.length];if(!out.includes(a))out.push(a)}return out}
$('#todayLine').textContent=new Date().toLocaleDateString('hi-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'})+' — aaj ke 5 chune hue apps, roz badalte hain.';
$('#dailyGrid').innerHTML=dailyApps().map(card).join('');
$('#trendGrid').innerHTML=apps.filter(a=>a.trending).map(card).join('');
const cats=['Sab',...new Set(apps.map(a=>a.cat))];
$('#chips').innerHTML=cats.map(c=>`<button class="chip${c===cat?' on':''}" data-cat="${esc(c)}">${esc(c)}</button>`).join('');
function render(){const list=apps.filter(a=>(cat==='Sab'||a.cat===cat)&&(a.name+' '+a.tag+' '+a.desc+' '+a.cat).toLowerCase().includes(query));
$('#appGrid').innerHTML=list.map(card).join('');$('#empty').style.display=list.length?'none':'block';
$('#countLine').textContent=list.length+' apps — har ek ka official download link aur guide yahi hai.';
document.querySelectorAll('.chip').forEach(ch=>ch.classList.toggle('on',ch.dataset.cat===cat))}
document.querySelectorAll('.chip').forEach(ch=>ch.onclick=()=>{cat=ch.dataset.cat;render()});
$('#q').addEventListener('input',e=>{query=e.target.value.toLowerCase().trim();render();if(query)document.querySelector('#apps').scrollIntoView({behavior:'smooth'})});
render();
$('#newsGrid').innerHTML=news.map(n=>`<article class="card"><div class="meta">${esc(n.cat)} · ${n.date}</div><h3>${esc(n.title)}</h3><p>${esc(n.body)}</p></article>`).join('');
window.openGuide=function(slug){const a=apps.find(x=>x.slug===slug);if(!a)return;
const icons=['⬇️','📲','🚀','⚙️'];
$('#sheet').innerHTML=`<button class="close" onclick="closeGuide()">✕ Band Karo</button>
<div style="font-size:52px">${a.emoji}</div><h2>${esc(a.name)}</h2><p class="sub"><b style="color:var(--lime)">${esc(a.tag)}</b> · ${esc(a.cat)} · FREE ✓</p>
<p>${esc(a.desc)}</p>
<h3 style="margin-top:20px">📸 Screenshot-wise Guide — step by step</h3>
<div class="steps">${a.guide.map((g,i)=>`<div class="step"><div class="phone"><div class="n">${i+1}</div><div class="e">${icons[i]}</div><b>${['Download','Install','Pehli Baar Kholo','Set Karo'][i]}</b></div><p>${esc(g)}</p></div>`).join('')}</div>
<div class="limit"><b>Sach wali limit:</b> ${esc(a.limit)}</div>
<a class="dl" style="display:block" href="${a.link}" target="_blank" rel="noopener">⬇️ Official Link Se Download Karo</a>
<p class="sub" style="margin-top:12px">Guide by Tech Kadak (Rohit Saini). Screenshot steps samjhane ke liye hain; asli app screen version ke hisaab se thodi alag ho sakti hai.</p>`;
$('#modal').classList.add('open');document.body.style.overflow='hidden';location.hash='app-'+slug};
window.closeGuide=function(){$('#modal').classList.remove('open');document.body.style.overflow='';history.replaceState(null,'',' ')};
$('#modal').addEventListener('click',e=>{if(e.target.id==='modal')closeGuide()});
if(location.hash.startsWith('#app-'))openGuide(location.hash.slice(5));
