package id.mrkx.modemmanager;
public final class PortalOriginTest{
 public static void main(String[] args){
  PortalOrigin o=new PortalOrigin("192.168.8.1",true);
  if(!o.allows("https://192.168.8.1/html/index.html")||!o.allows("https://192.168.8.1:443/"))throw new AssertionError("valid origin rejected");
  for(String bad:new String[]{"http://192.168.8.1/","https://192.168.8.2/","https://192.168.8.1:444/","https://192.168.8.1@example.org/","file:///etc/passwd","javascript:alert(1)","https://192.168.8.1.example.org/"})if(o.allows(bad))throw new AssertionError("accepted invalid origin");
  System.out.println("PASS: portal origin restrictions");
 }
}
