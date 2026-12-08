const API='/api';
function toast(message,type='ok'){const el=document.getElementById('toast');if(el){el.textContent=message;el.style.background=type==='error'?'#b33e55':'#24203a';el.classList.add('show');setTimeout(()=>el.classList.remove('show'),3000)}}
async function api(path,options={}){const res=await fetch(API+path,{headers:{'Content-Type':'application/json',...(options.headers||{})},credentials:'same-origin',...options});const data=await res.json().catch(()=>({}));if(!res.ok)throw new Error(data.message||data.error||'Request failed');return data}
function money(value,currency='₹'){return currency+Number(value||0).toLocaleString('en-IN',{maximumFractionDigits:2})}
function shell(active=''){
document.body.insertAdjacentHTML('afterbegin',`<aside class="sidebar" id="sidebar"><div class="brand"><span class="brand-mark">S</span><span class="brand-name">SpendWise</span></div>
<nav>${[
['dashboard','grid','Dashboard'],['transactions','arrow-left-right','Transactions'],['budgets','wallet','Budgets'],['savings','piggy-bank','Savings'],
['analytics','bar-chart','Analytics'],['smart-coach','robot','Smart Coach'],['subscriptions','repeat','Subscriptions'],['split-expenses','people','Split Expenses'],
['reports','file-earmark-text','Reports'],['payments','phone','UPI Payments'],['tools','stars','Money Tools'],['settings','gear','Settings']].map(x=>`<a class="nav-link ${active===x[0]?'active':''}" href="${x[0]}.html"><span>◫</span><span class="nav-label">${x[3]||x[2]}</span></a>`).join('')}</nav></aside>
<header class="topbar" id="topbar"><button class="icon-btn mobile-menu" id="menuBtn">☰</button><input class="search" id="globalSearch" placeholder="Search transactions, categories..."><div class="top-actions"><button class="icon-btn" id="themeBtn" title="Toggle theme">◐</button><button class="icon-btn" title="Notifications">♢</button><button class="icon-btn" id="profileBtn" title="Profile">●</button></div></header>
<div id="toast" class="toast"></div>`);
const sb=document.getElementById('sidebar'),tb=document.getElementById('topbar');
document.getElementById('menuBtn').onclick=()=>sb.classList.toggle('open');
document.getElementById('themeBtn').onclick=()=>{document.body.classList.toggle('dark');localStorage.setItem('theme',document.body.classList.contains('dark')?'dark':'light')};
if(localStorage.getItem('theme')==='dark')document.body.classList.add('dark');
if(document.body.classList.contains('dark')){}
document.getElementById('globalSearch')?.addEventListener('keydown',e=>{if(e.key==='Enter'){location.href='transactions.html?q='+encodeURIComponent(e.target.value)}})
}
function modal(id,title,body,footer=''){return `<div class="modal-backdrop" id="${id}"><div class="modal"><div class="modal-head"><h3>${title}</h3><button class="icon-btn" onclick="closeModal('${id}')">×</button></div>${body}${footer?`<div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px">${footer}</div>`:''}</div></div>`}
function openModal(id){document.getElementById(id)?.classList.add('open')}function closeModal(id){document.getElementById(id)?.classList.remove('open')}
