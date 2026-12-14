#!/usr/bin/env python3
"""Opt-in local health notifications. No background scheduling or SMS access."""
import argparse
import json
import math
import os
import re
import sys
from urllib import request
from pathlib import Path

sys.path.insert(0,str(Path(__file__).resolve().parent.parent/"network-monitor"))
from monitor import collect

def alerts(report, ram=90, disk=90, temp=80):
    messages=[]
    def check(label,value,threshold,unit):
        if isinstance(value,(int,float)) and not isinstance(value,bool) and math.isfinite(value) and value>=threshold:
            messages.append(f"{label}: {value:.1f}{unit} (threshold {threshold}{unit})")
    check("RAM",(report.get("memory") or {}).get("used_percent"),ram,"%")
    check("Root storage",(report.get("root_storage") or {}).get("used_percent"),disk,"%")
    temps=[v for v in (report.get("thermal_celsius") or {}).values() if isinstance(v,(int,float)) and not isinstance(v,bool) and math.isfinite(v)]
    if temps: check("Highest reported temperature",max(temps),temp," °C")
    return messages

class NoRedirect(request.HTTPRedirectHandler):
    def redirect_request(self,*args,**kwargs):
        return None

def send_telegram(text,token,chat_id):
    if not re.fullmatch(r"\d+:[A-Za-z0-9_-]{15,}",token or "") or not re.fullmatch(r"-?\d+",chat_id or ""):
        raise ValueError("Set valid MRK_TELEGRAM_TOKEN and MRK_TELEGRAM_CHAT_ID")
    body=json.dumps({"chat_id":chat_id,"text":text,"disable_web_page_preview":True}).encode()
    req=request.Request("https://api.telegram.org/bot"+token+"/sendMessage",data=body,headers={"Content-Type":"application/json"},method="POST")
    opener=request.build_opener(request.ProxyHandler({}),NoRedirect())
    with opener.open(req,timeout=10) as response:
        result=json.loads(response.read(65536))
        if result.get("ok") is not True: raise RuntimeError("Telegram rejected request")

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--ram",type=int,default=90)
    p.add_argument("--disk",type=int,default=90)
    p.add_argument("--temp",type=int,default=80)
    p.add_argument("--send-telegram",action="store_true",help="explicitly send current threshold alerts")
    a=p.parse_args()
    if not(1<=a.ram<=100 and 1<=a.disk<=100 and 1<=a.temp<=120):p.error("threshold out of range")
    messages=alerts(collect(),a.ram,a.disk,a.temp)
    text="MRK health check\n"+"\n".join(messages) if messages else "MRK health check: no available metric exceeds its threshold."
    print(text)
    if a.send_telegram and messages:
        try: send_telegram(text,os.getenv("MRK_TELEGRAM_TOKEN"),os.getenv("MRK_TELEGRAM_CHAT_ID"))
        except Exception:
            print("Delivery failed; verify configuration privately.",file=sys.stderr)
            return 1
    return 0

if __name__=="__main__":
    sys.exit(main())
