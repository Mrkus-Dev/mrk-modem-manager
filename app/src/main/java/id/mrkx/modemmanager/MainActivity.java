package id.mrkx.modemmanager;
import android.app.Activity;
import android.os.*;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {
    private EditText ip;private TextView status,metrics,historyView;private Button refresh;private Switch auto;private SignalGraph graph;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ArrayList<ModemClient.Snapshot> history=new ArrayList<>();
    private boolean busy=false,active=false;
    private final Runnable tick=new Runnable(){public void run(){if(active&&auto.isChecked()){load();handler.postDelayed(this,30000);}}};
    @Override public void onCreate(Bundle saved){super.onCreate(saved);
        ScrollView scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(20),dp(32),dp(20),dp(32));root.setBackgroundColor(0xff0c131e);scroll.addView(root);setContentView(scroll);
        text(root,"SIGNALDESK",25,0xff5eead4);text(root,"v0.3.0 • Network intelligence",14,0xffb1bed0);
        text(root,"Alamat modem (IPv4 privat)",16,Color.WHITE);ip=new EditText(this);ip.setSingleLine(true);ip.setTextColor(Color.WHITE);ip.setHintTextColor(0xffb1bed0);ip.setText(getPreferences(0).getString("ip","192.168.8.1"));root.addView(ip);
        button(root,"Simpan alamat modem",v->saveProfile());button(root,"Pilih / hapus profil modem",v->chooseProfile());
        refresh=button(root,"Periksa modem",v->load());button(root,"Mode demo (tanpa modem)",v->{if(!busy){auto.setChecked(false);show(ModemClient.demo());}});
        auto=new Switch(this);auto.setText("Refresh otomatis setiap 30 detik");auto.setTextColor(Color.WHITE);root.addView(auto);auto.setOnCheckedChangeListener((v,on)->{handler.removeCallbacks(tick);if(on&&active)handler.post(tick);});
        status=text(root,"Hubungkan WiFi modem milik Anda. Read-only.",15,0xffb1bed0);
        text(root,"Dashboard sinyal & traffic",20,0xff5eead4);metrics=text(root,"Belum ada data.",17,Color.WHITE);
        text(root,"Grafik RSRP (dBm) • sumber aktif",16,0xff5eead4);graph=new SignalGraph(this);root.addView(graph,new LinearLayout.LayoutParams(-1,dp(180)));
        button(root,"Buka halaman admin modem",v->openModemPortal());
        text(root,"SMS & administrasi modem",20,0xff5eead4);
        button(root,"Buka SMS modem (panel resmi)",v->openModemPortal());
        text(root,"Login dengan akun admin modem sendiri. Pilih menu SMS/Inbox bila tersedia. Bukan SMS dari HP.",13,0xffb1bed0);
        button(root,"Tentang developer",v->about());
        text(root,"Riwayat lokal (maks. 120 sampel per sesi)",16,0xff5eead4);historyView=text(root,"—",14,Color.WHITE);
        button(root,"Bagikan CSV (teks)",v->share());button(root,"Hapus riwayat",v->{history.clear();renderHistory();graph.setSamples(Collections.emptyList());});
        text(root,"Data demo adalah simulasi. Tidak ada login otomatis atau iklan. Monitoring utama hanya baca; panel admin resmi dapat mengubah pengaturan.",13,0xffb1bed0);
    }
    void openModemPortal(){
        try{
            String host=ModemClient.validate(ip.getText().toString());
            new android.app.AlertDialog.Builder(this).setTitle("Panel resmi modem "+host)
                .setMessage("Hanya untuk modem yang Anda miliki atau kelola dengan izin. Login manual, kemudian pilih SMS/Inbox. HTTPS lebih aman; HTTP lama tidak mengenkripsi lalu lintas. Gunakan WiFi lokal tepercaya.")
                .setPositiveButton("HTTPS",(d,w)->launchPortal(host,true))
                .setNeutralButton("HTTP lokal",(d,w)->new android.app.AlertDialog.Builder(this).setTitle("HTTP tidak terenkripsi").setMessage("Lalu lintas panel dapat terbaca di jaringan. Lanjut hanya jika modem tidak mendukung HTTPS dan jaringan lokal tepercaya.").setPositiveButton("Buka panel",(a,b)->launchPortal(host,false)).setNegativeButton("Batal",null).show())
                .setNegativeButton("Batal",null).show();
        }catch(IllegalArgumentException e){status.setText(e.getMessage());}
    }
    void launchPortal(String host,boolean secure){
        Intent i=new Intent(this,ModemPortalActivity.class);i.putExtra("host",host);i.putExtra("https",secure);startActivity(i);
    }
    void about(){
        new android.app.AlertDialog.Builder(this).setTitle("SignalDesk")
            .setMessage("v0.3.0 Alpha\n\nDeveloper: Kusnadi Ya (MRKX / MrkusDevv)\nIndependent Developer • Network Technology • AI Automation\n\nMembangun aplikasi jaringan lokal yang ringan, transparan, dan menghormati privasi.\n\nGitHub: Mrkus-Dev\nLisensi MIT. Proyek independen, terinspirasi Huawei Manager Mobile; tidak berafiliasi dengan Huawei atau pengembang aslinya.")
            .setPositiveButton("GitHub",(d,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/Mrkus-Dev")));}catch(Exception e){status.setText("Browser tidak tersedia.");}})
            .setNegativeButton("Tutup",null).show();
    }
    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    TextView text(LinearLayout p,String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(9),0,dp(9));p.addView(t);return t;}
    Button button(LinearLayout p,String s,View.OnClickListener l){Button b=new Button(this);b.setText(s);b.setOnClickListener(l);p.addView(b);return b;}
    void load(){if(busy)return;final String host;try{host=ModemClient.validate(ip.getText().toString());}catch(Exception e){status.setText(e.getMessage());return;}
        getPreferences(0).edit().putString("ip",host).apply();busy=true;refresh.setEnabled(false);status.setText("Memeriksa API lokal…");
        worker.execute(()->{ModemClient.Snapshot s=ModemClient.read(host);handler.post(()->{if(isDestroyed())return;busy=false;refresh.setEnabled(true);show(s);});});}
    String time(long t){return new SimpleDateFormat("HH:mm:ss",Locale.ROOT).format(new Date(t));}
    String rate(String v){try{long n=Long.parseLong(v);return n<0?"—":String.format(Locale.ROOT,"%.2f Mbps",n*8.0/1000000);}catch(Exception e){return "—";}}
    void show(ModemClient.Snapshot s){status.setText((s.demo?"DEMO — data simulasi":s.ip+" • "+(s.data.isEmpty()?"Tidak ada data":"Data diterima"))+" • "+time(s.time)+(s.errors.isEmpty()?"":"\n"+android.text.TextUtils.join("\n",s.errors)));
        metrics.setText("RSRP   "+s.value("rsrp")+"\nRSRQ   "+s.value("rsrq")+"\nSINR   "+s.value("sinr")+"\nRSSI   "+s.value("rssi")+"\nBand   "+s.value("band")+"\nDownload   "+rate(s.value("CurrentDownloadRate"))+"\nUpload   "+rate(s.value("CurrentUploadRate"))+"\nPerangkat WiFi   "+s.value("CurrentWifiUser")+"\nStatus (kode modem)   "+s.value("ConnectionStatus"));
        if(!s.data.isEmpty()){history.add(s);if(history.size()>120)history.remove(0);}renderHistory();ArrayList<Double> samples=new ArrayList<>();for(ModemClient.Snapshot item:history)if(item.ip.equals(s.ip)&&item.demo==s.demo)samples.add(SignalGraph.parse(item.value("rsrp")));graph.setSamples(samples);}
    java.util.TreeSet<String> profiles(){java.util.TreeSet<String> result=new java.util.TreeSet<>();for(String address:getPreferences(0).getStringSet("profiles",Collections.emptySet()))try{result.add(ModemClient.validate(address));}catch(IllegalArgumentException ignored){}return result;}
    void saveProfile(){try{String address=ModemClient.validate(ip.getText().toString());java.util.TreeSet<String> set=profiles();if(!set.contains(address)&&set.size()>=20){status.setText("Maksimal 20 profil.");return;}set.add(address);getPreferences(0).edit().putStringSet("profiles",new java.util.HashSet<>(set)).apply();status.setText("Profil lokal disimpan.");}catch(IllegalArgumentException e){status.setText(e.getMessage());}}
    void chooseProfile(){if(busy){status.setText("Pemeriksaan sedang berjalan.");return;}String[] addresses=profiles().toArray(new String[0]);if(addresses.length==0){status.setText("Belum ada profil tersimpan.");return;}new android.app.AlertDialog.Builder(this).setTitle("Profil modem lokal").setItems(addresses,(dialog,index)->new android.app.AlertDialog.Builder(this).setTitle(addresses[index]).setPositiveButton("Pilih",(d,w)->{auto.setChecked(false);ip.setText(addresses[index]);metrics.setText("Belum diperiksa.");graph.setSamples(Collections.emptyList());status.setText("Profil dipilih. Tekan Periksa modem.");}).setNeutralButton("Hapus",(d,w)->{java.util.TreeSet<String> set=profiles();set.remove(addresses[index]);getPreferences(0).edit().putStringSet("profiles",new java.util.HashSet<>(set)).apply();status.setText("Profil dihapus.");}).setNegativeButton("Batal",null).show()).setNegativeButton("Tutup",null).show();}
    void renderHistory(){StringBuilder b=new StringBuilder();for(int i=history.size()-1;i>=Math.max(0,history.size()-8);i--){ModemClient.Snapshot s=history.get(i);b.append(time(s.time)).append("  ").append(s.ip).append("  RSRP ").append(s.value("rsrp")).append('\n');}historyView.setText(b.length()==0?"—":b.toString());}
    String cell(String s){if(s.startsWith("=")||s.startsWith("+")||s.startsWith("-")||s.startsWith("@")||s.startsWith("\t")||s.startsWith("\r"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
    void share(){if(history.isEmpty()){status.setText("Belum ada riwayat.");return;}StringBuilder b=new StringBuilder("timestamp_ms,source,rsrp,rsrq,sinr,download_bytes_per_sec,upload_bytes_per_sec\n");
        for(ModemClient.Snapshot s:history){b.append(s.time).append(',').append(cell(s.ip));for(String k:new String[]{"rsrp","rsrq","sinr","CurrentDownloadRate","CurrentUploadRate"})b.append(',').append(cell(s.value(k)));b.append('\n');}
        Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,b.toString());startActivity(Intent.createChooser(i,"Bagikan CSV"));}
    @Override protected void onStart(){super.onStart();active=true;if(auto.isChecked())handler.post(tick);}
    @Override protected void onStop(){active=false;handler.removeCallbacks(tick);super.onStop();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);worker.shutdownNow();super.onDestroy();}
}
