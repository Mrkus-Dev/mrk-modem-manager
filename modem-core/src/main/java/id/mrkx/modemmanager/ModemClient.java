package id.mrkx.modemmanager;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.xml.parsers.*;
import java.nio.charset.StandardCharsets;
import org.xml.sax.InputSource;
import org.w3c.dom.*;

public final class ModemClient {
    static final String[] PATHS = {"/api/device/signal", "/api/monitoring/status", "/api/monitoring/traffic-statistics"};
    static final String[][] FIELDS = {{"rsrp","rsrq","sinr","rssi","band","cell_id"}, {"ConnectionStatus","CurrentNetworkType","SignalIcon","CurrentWifiUser"}, {"CurrentDownloadRate","CurrentUploadRate","CurrentDownload","CurrentUpload","TotalDownload","TotalUpload"}};
    public static String validate(String ip) {
        if(ip==null)throw new IllegalArgumentException("Alamat wajib diisi.");
        String[] a=ip.trim().split("\\.",-1);
        if(a.length!=4)throw new IllegalArgumentException("Masukkan IPv4 lokal.");
        int[] n=new int[4];
        for(int i=0;i<4;i++){if(!a[i].matches("0|[1-9][0-9]{0,2}"))throw new IllegalArgumentException("IPv4 tidak valid.");n[i]=Integer.parseInt(a[i]);if(n[i]>255)throw new IllegalArgumentException("IPv4 tidak valid.");}
        if(!(n[0]==10 || n[0]==192 && n[1]==168 || n[0]==172 && n[1]>=16 && n[1]<=31))throw new IllegalArgumentException("Hanya IPv4 privat.");
        return ip.trim();
    }
    public static Map<String,String> parse(byte[] data,String[] fields)throws Exception{
        if(data==null || data.length>131072)throw new IOException("Invalid response size");
        String xml=new String(data,StandardCharsets.UTF_8);
        if(xml.startsWith("\uFEFF"))xml=xml.substring(1);
        if(xml.contains("<!DOCTYPE")||xml.contains("<!ENTITY")||xml.indexOf(0)>=0)throw new IOException("Forbidden XML declaration");
        DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();
        f.setExpandEntityReferences(false);
        DocumentBuilder b=f.newDocumentBuilder();
        b.setEntityResolver((p,s)->{throw new org.xml.sax.SAXException("External entity forbidden");});
        Document d=b.parse(new InputSource(new StringReader(xml)));
        if(!"response".equals(d.getDocumentElement().getNodeName()))throw new IOException("API error or login required");
        Map<String,String> result=new LinkedHashMap<>();
        for(String k:fields){NodeList nodes=d.getElementsByTagName(k);if(nodes.getLength()>0){String val=nodes.item(0).getTextContent().trim();if(val.length()<=100)result.put(k,val);}}
        return result;
    }
    private static byte[] fetch(String ip,String path)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL("http://"+ip+path).openConnection(Proxy.NO_PROXY);
        c.setInstanceFollowRedirects(false);c.setConnectTimeout(2500);c.setReadTimeout(2500);c.setRequestMethod("GET");
        try{if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
            try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>131072)throw new IOException("Response too large");out.write(buf,0,n);}return out.toByteArray();}
        }finally{c.disconnect();}
    }
    public static Snapshot read(String ip){
        ip=validate(ip);Map<String,String> data=new LinkedHashMap<>();List<String> errors=new ArrayList<>();
        for(int i=0;i<PATHS.length;i++)try{data.putAll(parse(fetch(ip,PATHS[i]),FIELDS[i]));}catch(Exception e){errors.add(PATHS[i]+": tidak tersedia / perlu login / koneksi gagal");}
        return new Snapshot(System.currentTimeMillis(),ip,data,errors,false);
    }
    public static Snapshot demo(){Map<String,String> m=new LinkedHashMap<>();m.put("rsrp","-92dBm");m.put("rsrq","-10dB");m.put("sinr","15dB");m.put("rssi","-65dBm");m.put("band","3");m.put("CurrentDownloadRate","1048576");m.put("CurrentUploadRate","131072");return new Snapshot(System.currentTimeMillis(),"DEMO",m,Collections.emptyList(),true);}
    public static final class Snapshot{
        public final long time;public final String ip;public final Map<String,String> data;public final List<String> errors;public final boolean demo;
        Snapshot(long t,String i,Map<String,String> d,List<String> e,boolean demo){time=t;ip=i;data=Collections.unmodifiableMap(new LinkedHashMap<>(d));errors=Collections.unmodifiableList(new ArrayList<>(e));this.demo=demo;}
        public String value(String k){return data.getOrDefault(k,"—");}
    }
}
