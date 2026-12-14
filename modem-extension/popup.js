"use strict";
const out=document.getElementById("output"),button=document.getElementById("read");
function isLocalUrl(value){
  try{
    const u=new URL(value),p=u.hostname.split(".");
    if(!["http:","https:"].includes(u.protocol)||u.username||u.password||p.length!==4||p.some(x=>!/^\d{1,3}$/.test(x)||Number(x)>255))return false;
    const [a,b]=p.map(Number);
    return a===10||(a===192&&b===168)||(a===172&&b>=16&&b<=31);
  }catch(e){return false;}
}
async function readSignal(expectedOrigin){
  if(location.origin!==expectedOrigin)throw Error("origin changed");
  const controller=new AbortController(),timeout=setTimeout(()=>controller.abort(),3500);
  try{
    const r=await fetch(location.origin+"/api/device/signal",{credentials:"omit",redirect:"error",cache:"no-store",signal:controller.signal});
    if(!r.ok)throw Error("API unavailable");
    const reader=r.body?.getReader();if(!reader)throw Error("No body");
    const decoder=new TextDecoder();let xml="",bytes=0;
    while(true){const {done,value}=await reader.read();if(done)break;bytes+=value.byteLength;if(bytes>131072){await reader.cancel();throw Error("Too large");}xml+=decoder.decode(value,{stream:true});}
    xml+=decoder.decode();
    if(/<!DOCTYPE|<!ENTITY/i.test(xml))throw Error("Invalid XML");
    const d=new DOMParser().parseFromString(xml,"application/xml");
    if(d.documentElement.nodeName!=="response"||d.querySelector("parsererror"))throw Error("Unsupported or login required");
    const result={};
    for(const key of ["rsrp","rsrq","sinr","rssi","band"]){const val=d.getElementsByTagName(key)[0]?.textContent?.trim();if(val&&val.length<=100)result[key]=val;}
    return result;
  }finally{clearTimeout(timeout);}
}
button.addEventListener("click",async()=>{
  button.disabled=true;
  try{
    const [tab]=await chrome.tabs.query({active:true,currentWindow:true});
    if(!tab?.id||!isLocalUrl(tab.url))throw Error("Buka IPv4 privat modem terlebih dahulu.");
    const [reply]=await chrome.scripting.executeScript({target:{tabId:tab.id},func:readSignal,args:[new URL(tab.url).origin]});
    const data=reply?.result;
    out.textContent=data&&Object.keys(data).length?Object.entries(data).map(([k,v])=>k.toUpperCase()+": "+v).join("\n"):"Tidak ada data sinyal.";
  }catch(e){out.textContent="API tidak tersedia, butuh login, atau bukan modem lokal. Tidak ada bypass autentikasi.";}
  finally{button.disabled=false;}
});
