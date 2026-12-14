package id.mrkx.modemmanager;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;
public final class SignalGraph extends View {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private List<Double> samples=Collections.emptyList();
 public SignalGraph(Context c){super(c);setContentDescription("Grafik riwayat RSRP; angka terkini tersedia di dashboard.");}
 static Double parse(String value){
  if(value==null)return null;
  try{double n=Double.parseDouble(value.trim().replaceAll("(?i)\\s*dBm$",""));return Double.isFinite(n)&&n>=-150&&n<=-30?n:null;}catch(NumberFormatException e){return null;}
 }
 public void setSamples(List<Double> values){samples=new ArrayList<>(values);invalidate();}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float density=getResources().getDisplayMetrics().density;
  float left=48*density,right=getWidth()-12*density,top=12*density,bottom=getHeight()-24*density;
  if(right<=left||bottom<=top)return;
  paint.setTextSize(11*density);paint.setStrokeWidth(density);
  for(int db=-150;db<=-30;db+=30){
   float y=bottom-(db+150)*(bottom-top)/120;
   paint.setColor(0xff334155);c.drawLine(left,y,right,y,paint);
   paint.setColor(0xffb1bed0);c.drawText(String.valueOf(db),3*density,y,paint);
  }
  paint.setColor(0xff5eead4);paint.setStrokeWidth(2*density);float px=0,py=0;boolean prev=false;
  for(int i=0;i<samples.size();i++){
   Double v=samples.get(i);if(v==null){prev=false;continue;}
   float x=left+(right-left)*i/Math.max(1,samples.size()-1),y=bottom-(float)((v+150)*(bottom-top)/120);
   if(prev)c.drawLine(px,py,x,y,paint);
   c.drawCircle(x,y,2.5f*density,paint);px=x;py=y;prev=true;
  }
  if(samples.isEmpty()){paint.setColor(0xffb1bed0);c.drawText("Belum ada sampel",left,top+18*density,paint);}
 }
}
