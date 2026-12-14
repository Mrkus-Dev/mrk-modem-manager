"use strict";
const ramSamples = [];
let previous=null, previousTime=null;
const $ = id => document.getElementById(id);
const show = (v, suffix="") => v == null ? "—" : String(v)+suffix;
function graph(){
  const c=$("chart"),ctx=c.getContext("2d");
  ctx.clearRect(0,0,c.width,c.height);
  ctx.strokeStyle="#334e60";
  for(const p of [0,25,50,75,100]){const y=10+(100-p);ctx.beginPath();ctx.moveTo(0,y);ctx.lineTo(c.width,y);ctx.stroke();}
  ctx.strokeStyle="#5eead4";ctx.lineWidth=2;ctx.beginPath();let started=false;
  ramSamples.forEach((v,i)=>{if(v==null){started=false;return;}const x=i*c.width/59,y=110-v;if(started)ctx.lineTo(x,y);else{ctx.moveTo(x,y);started=true;}});
  ctx.stroke();
}
const formatRate=v=>v==null?"—":v.toFixed(3)+" Mbps";
async function refresh(){
  try{
    const r=await fetch("/api/health",{cache:"no-store"});
    if(!r.ok)throw Error("HTTP");
    const d=await r.json();
    const now=performance.now(),rates=sampleRates(previous,d,previousTime===null?0:(now-previousTime)/1000);
    previous=d;previousTime=now;
    const metrics=[["RAM",show(d.memory.used_percent,"%")],["Root storage",show(d.root_storage?.used_percent,"%")],["Load (1/5/15)",d.load_average?.map(x=>show(x)).join(" / ")||"—"],["CPU cores",show(d.cpu_count)],["CPU usage (sampled)",show(rates.cpu,"%")],["Uptime",d.uptime_seconds==null?"—":Math.floor(d.uptime_seconds/60)+" min"],["Thermal",Object.values(d.thermal_celsius).map(t=>show(t," °C")).join(" / ")||"—"]];
    $("metrics").replaceChildren();
    for(const [name,value] of metrics){const card=document.createElement("div"),label=document.createElement("span"),v=document.createElement("strong");card.className="metric";label.textContent=name;v.textContent=value;card.append(label,v);$("metrics").append(card);}
    $("network").textContent=Object.entries(d.network_counters).map(([n,v])=>n+"  RX "+v.rx_bytes+" B  TX "+v.tx_bytes+" B\n  Rate: "+formatRate(rates.interfaces[n]?.rx_mbps)+" down / "+formatRate(rates.interfaces[n]?.tx_mbps)+" up").join("\n")||"Tidak tersedia";
    ramSamples.push(d.memory.used_percent);if(ramSamples.length>60)ramSamples.shift();graph();
    $("status").textContent="Data lokal · "+new Date().toLocaleTimeString();
  }catch(e){previous=null;previousTime=null;$("status").textContent="Data tidak tersedia; periksa proses dashboard.";}
  setTimeout(refresh,5000);
}
refresh();
