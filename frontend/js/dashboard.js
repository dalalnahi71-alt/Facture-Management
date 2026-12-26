document.addEventListener("invoiceflow:ready", async e => {
  const user = e.detail.user; document.getElementById("greetingName").textContent = user.name ? `, ${user.name.split(" ")[0]}` : "";
  try {
    const [invoices,payments] = await Promise.all([apiRequest("/factures"),apiRequest("/paiements")]);
    const inv = Array.isArray(invoices) ? invoices : []; const pay = Array.isArray(payments) ? payments : [];
    const total = inv.reduce((s,x)=>s+Number(x.totalTTC||0),0), collected = pay.reduce((s,x)=>s+Number(x.montant||0),0);
    document.getElementById("statInvoiced").textContent = money(total);
    document.getElementById("statCollected").textContent = money(collected);
    document.getElementById("statOutstanding").textContent = money(Math.max(0,total-collected));
    document.getElementById("statCount").textContent = inv.length;
    document.getElementById("statOverdue").textContent = `${inv.filter(x=>String(x.statut).toUpperCase()==="EN_RETARD").length} overdue invoices`;
    const rows = inv.slice().sort((a,b)=>(b.id||0)-(a.id||0)).slice(0,6);
    document.getElementById("recentInvoices").innerHTML = rows.length ? rows.map(x=>`<tr><td class="primary-cell">${escapeHTML(x.numeroFacture||`#${x.id}`)}</td><td>${escapeHTML(x.clientIce)}</td><td>${dateText(x.dateEmission)}</td><td>${dateText(x.dateEcheance)}</td><td class="primary-cell">${money(x.totalTTC)}</td><td>${statusPill(x.statut)}</td></tr>`).join("") : '<tr><td colspan="6" class="empty-state"><strong>No invoices yet</strong>Create your first invoice to get started.</td></tr>';
    const recent = pay.slice().sort((a,b)=>String(b.datePaiement||"").localeCompare(String(a.datePaiement||""))).slice(0,5);
    document.getElementById("recentPayments").innerHTML = recent.length ? recent.map(x=>`<div class="activity-item"><div class="activity-bullet">↗</div><div class="activity-copy"><strong>Payment for invoice #${escapeHTML(x.idFacture)}</strong><small>${dateText(x.datePaiement)} · ${escapeHTML(x.mode)}</small></div><span class="activity-amount">${money(x.montant)}</span></div>`).join("") : '<div class="empty-state">No payments recorded yet.</div>';
    const buckets = Array(6).fill(0); const labels = [];
    for(let i=5;i>=0;i--){const d=new Date();d.setMonth(d.getMonth()-i);labels.push(d.toLocaleDateString("en",{month:"short"}));}
    inv.forEach(x=>{const d=new Date((x.dateEmission||"").slice(0,10)+"T00:00:00");if(!Number.isNaN(d.getTime())){const diff=(new Date().getFullYear()-d.getFullYear())*12+(new Date().getMonth()-d.getMonth());if(diff>=0&&diff<6)buckets[5-diff]+=Number(x.totalTTC||0);}});
    const max=Math.max(...buckets,1);
    document.getElementById("overviewChart").innerHTML=buckets.map((v,i)=>`<div class="bar-group"><div class="bar ${i===5?"current":""}" style="height:${Math.max(4,v/max*78)}%"></div><span class="bar-label">${labels[i]}</span></div>`).join("");
  } catch(err) { toast(err.message,true); }
});
document.getElementById("quickInvoice")?.addEventListener("click",()=>location.href="invoices.html?new=1");
