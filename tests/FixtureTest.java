package id.mrkx.modemmanager;
import java.nio.file.*;
import java.util.Map;
import java.io.IOException;
public final class FixtureTest {
 static byte[] fixture(String name)throws IOException{return Files.readAllBytes(Paths.get("tests","fixtures",name+".xml"));}
 static void expect(String actual,String expected){if(!expected.equals(actual))throw new AssertionError("Unexpected fixture value");}
 public static void main(String[] args)throws Exception{
  Map<String,String> signal=ModemClient.parse(fixture("signal"),ModemClient.FIELDS[0]);expect(signal.get("rsrp"),"-92dBm");expect(signal.get("band"),"3");
  Map<String,String> status=ModemClient.parse(fixture("status"),ModemClient.FIELDS[1]);expect(status.get("CurrentWifiUser"),"2");
  Map<String,String> traffic=ModemClient.parse(fixture("traffic"),ModemClient.FIELDS[2]);expect(traffic.get("CurrentDownloadRate"),"1048576");
  Map<String,String> partial=ModemClient.parse(fixture("partial"),ModemClient.FIELDS[0]);if(partial.containsKey("sinr"))throw new AssertionError("Missing field fabricated");
  try{ModemClient.parse(fixture("login-required"),ModemClient.FIELDS[0]);throw new AssertionError("Error treated as success");}catch(IOException expected){}
  System.out.println("PASS: 5 synthetic modem XML fixtures");
 }
}
