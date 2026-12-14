"use strict";
function sampleRates(previous,current,seconds){
  const result={cpu:null,interfaces:Object.create(null)};
  if(!previous||!current||!Number.isFinite(seconds)||seconds<=0||seconds>60)return result;
  const delta=(a,b)=>Number.isSafeInteger(a)&&Number.isSafeInteger(b)&&a>=0&&b>=a?b-a:null;
  const a=previous.cpu_counters,b=current.cpu_counters;
  if(a&&b){
    const total=delta(a.total,b.total),idle=delta(a.idle,b.idle);
    if(total>0&&idle!==null&&idle<=total)result.cpu=Math.round(1000*(total-idle)/total)/10;
  }
  for(const [name,v] of Object.entries(current.network_counters||{})){
    const old=previous.network_counters?.[name];if(!old)continue;
    const rx=delta(old.rx_bytes,v.rx_bytes),tx=delta(old.tx_bytes,v.tx_bytes);
    result.interfaces[name]={rx_mbps:rx===null?null:rx*8/seconds/1e6,tx_mbps:tx===null?null:tx*8/seconds/1e6};
  }
  return result;
}
if(typeof module!=="undefined")module.exports={sampleRates};
