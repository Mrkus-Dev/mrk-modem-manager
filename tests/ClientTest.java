package id.mrkx.modemmanager;
import java.nio.charset.StandardCharsets;
public class ClientTest {
 public static void main(String[] args)throws Exception{
  if(!ModemClient.validate("192.168.8.1").equals("192.168.8.1"))throw new AssertionError();
  for(String s:new String[]{"8.8.8.8","127.0.0.1","192.168.8.999","http://192.168.8.1","192.168.8.1@evil.example","172.32.0.1"}){
    try{ModemClient.validate(s);throw new AssertionError("Accepted "+s);}catch(IllegalArgumentException expected){}
  }
  String good="<response><rsrp>-92dBm</rsrp></response>";
  if(!"-92dBm".equals(ModemClient.parse(good.getBytes(StandardCharsets.UTF_8),new String[]{"rsrp"}).get("rsrp")))throw new AssertionError();
  for(String bad:new String[]{"<error><code>100003</code></error>","<!DOCTYPE response [<!ENTITY x SYSTEM 'file:///etc/passwd'>]><response><rsrp>&x;</rsrp></response>"}){
    try{ModemClient.parse(bad.getBytes(StandardCharsets.UTF_8),new String[]{"rsrp"});throw new AssertionError("Accepted invalid XML");}catch(Exception expected){}
  }
  try{ModemClient.validate(null);throw new AssertionError("Accepted missing address");}catch(IllegalArgumentException expected){}
  try{ModemClient.parse(new byte[131073],new String[]{"rsrp"});throw new AssertionError("Accepted oversized XML");}catch(java.io.IOException expected){}
  if(!ModemClient.demo().demo)throw new AssertionError();
  System.out.println("PASS: local IP, public IP rejection, XML, API errors, XXE rejection, demo.");
 }
}
