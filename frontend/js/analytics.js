let analyticsInvoices=[],analyticsPayments=[];
const statusNames={BROUILLON:'Draft',EMISE:'Issued',PAYEE:'Paid',EN_RETARD:'Overdue'};
const statusColors={BROUILLON:'#aeb8b1',EMISE:'#6e9bc7',PAYEE:'#279565',EN_RETARD:'#d96d62'};
const methodNames={VIREMENT:'Bank transfer',CHEQUE:'Cheque',ESPECES:'Cash'};
const fmt=(n)=>Number(n||0).toLocaleString('en-US',{minimumFractionDigits:2,maximumFractionDigits:2});
function drawRevenue(invoices,payments){
 const now=new Date(),months=[];for(let i=5;i>=0;i--){const d=new Date(now.getFullYear(),now.getMonth()-i,1);months.push({key:`${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}`,label:d.toLocaleDateString('en-US',{month:'short'}),invoice:0,payment:0});}
 const index=Object.fromEntries(months.map((m,i)=>[m.key,i]));
 invoices.forEach(x=>{if(!x.dateEmission)return;const key=String(x.dateEmission).slice(0,7);if(index[key]!==undefined)months[index[key]].invoice+=Number(x.totalTTC||0);});
 payments.forEach(x=>{if(!x.datePaiement)return;const key=String(x.datePaiement).slice(0,7);if(index[key]!==undefined)months[index[key]].payment+=Number(x.montant||0);});
 const max=Math.max(1,...months.flatMap(m=>[m.invoice,m.payment]));const w=720,h=240,left=54,right=18,top=18,bottom=38,plotW=w-left-right,plotH=h-top-bottom;
 const y=v=>top+plotH-(v/max)*plotH, x=i=>left+(plotW/(months.length-1))*i;
 const path=key=>months.map((m,i)=>`${i?'L':'M'} ${x(i).toFixed(1)} ${y(m[key]).toFixed(1)}`).join(' ');
 const grid=[0,.25,.5,.75,1].map(t=>{const val=max*t,yy=y(val);return `<line x1="${left}" y1="${yy}" x2="${w-right}" y2="${yy}" stroke="#edf1ee"/><text x="${left-9}" y="${yy+4}" text-anchor="end" fill="#98a49c" font-size="10">${val>=1000?(val/1000).toFixed(0)+'k':Math.round(val)}</text>`}).join('');
 const dots=key=>months.map((m,i)=>`<circle cx="${x(i)}" cy="${y(m[key])}" r="4" fill="${key==='invoice'?'#176b52':'#d7a34a'}"><title>${m.label}: ${fmt(m[key])} MAD</title></circle>`).join('');
 document.getElementById('revenueChart').innerHTML=`<svg viewBox="0 0 ${w} ${h}" role="img" aria-label="Monthly invoice and payment totals">${grid}<path d="${path('invoice')}" fill="none" stroke="#176b52" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/><path d="${path('payment')}" fill="none" stroke="#d7a34a" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>${dots('invoice')}${dots('payment')}${months.map((m,i)=>`<text x="${x(i)}" y="${h-10}" text-anchor="middle" fill="#89958e" font-size="11">${m.label}</text>`).join('')}</svg>`;
}
function drawStatuses(invoices){
 const statuses=['BROUILLON','EMISE','PAYEE','EN_RETARD'];const counts=statuses.map(s=>invoices.filter(x=>String(x.statut||'').toUpperCase()===s).length);const total=counts.reduce((a,b)=>a+b,0);document.getElementById('statusTotal').textContent=total;
 let acc=0;const segments=statuses.map((s,i)=>{const start=acc;acc+=total?counts[i]/total*100:0;return `${statusColors[s]} ${start}% ${acc}%`;});
 const donut=document.getElementById('statusDonut');donut.style.background=total?`conic-gradient(${segments.join(',')})`:'#edf1ee';
 document.getElementById('statusBreakdown').innerHTML=statuses.map((s,i)=>`<div class="donut-legend-row"><span class="legend-swatch" style="background:${statusColors[s]}"></span><span>${statusNames[s]}</span><strong>${counts[i]}</strong><small>${total?Math.round(counts[i]/total*100):0}%</small></div>`).join('');
}
function drawMethods(payments){
 const methods=['VIREMENT','CHEQUE','ESPECES'];const values=methods.map(m=>payments.filter(p=>String(p.mode||'').toUpperCase()===m).reduce((sum,p)=>sum+Number(p.montant||0),0));const max=Math.max(1,...values);
 document.getElementById('methodBreakdown').innerHTML=methods.map((m,i)=>`<div class="method-row"><div class="method-row-head"><span>${methodNames[m]}</span><strong>${fmt(values[i])} MAD</strong></div><div class="method-track"><span style="width:${values[i]/max*100}%"></span></div><small>${payments.filter(p=>String(p.mode||'').toUpperCase()===m).length} payment(s)</small></div>`).join('');
}
async function loadAnalytics(){const refresh=document.getElementById('refreshAnalytics');if(refresh)refresh.disabled=true;try{
 const [i,p]=await Promise.all([apiRequest('/factures'),apiRequest('/paiements')]);analyticsInvoices=Array.isArray(i)?i:[];analyticsPayments=Array.isArray(p)?p:[];
 const paidByInvoice={};analyticsPayments.forEach(x=>{const id=String(x.idFacture);paidByInvoice[id]=(paidByInvoice[id]||0)+Number(x.montant||0);});
 const invoiceValue=analyticsInvoices.filter(x=>['EMISE','PAYEE','EN_RETARD'].includes(String(x.statut||'').toUpperCase())).reduce((s,x)=>s+Number(x.totalTTC||0),0),collected=analyticsPayments.reduce((s,x)=>s+Number(x.montant||0),0);
 const outstanding=analyticsInvoices.filter(x=>['EMISE','EN_RETARD'].includes(String(x.statut||'').toUpperCase())).reduce((s,x)=>s+Math.max(0,Number(x.totalTTC||0)-(paidByInvoice[String(x.id)]||0)),0);
 document.getElementById('aInvoiceTotal').textContent=`${fmt(invoiceValue)} MAD`;document.getElementById('aPaidTotal').textContent=`${fmt(collected)} MAD`;document.getElementById('aOutstanding').textContent=`${fmt(outstanding)} MAD`;document.getElementById('aOverdue').textContent=analyticsInvoices.filter(x=>String(x.statut||'').toUpperCase()==='EN_RETARD').length;
 drawRevenue(analyticsInvoices,analyticsPayments);drawStatuses(analyticsInvoices);drawMethods(analyticsPayments);
 }catch(e){toast(e.message,true);document.getElementById('revenueChart').innerHTML=`<div class="empty-state">${escapeHTML(e.message)}</div>`;}finally{if(refresh)refresh.disabled=false;}}
document.getElementById('refreshAnalytics')?.addEventListener('click',loadAnalytics);document.addEventListener('invoiceflow:ready',loadAnalytics);
