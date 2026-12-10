package com.pawlet.islandpet;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.os.Bundle;import android.view.View;
public class SplashActivity extends Activity {
  @Override protected void onCreate(Bundle b){super.onCreate(b);Ui.init(this);View v=new LoadView(this);Ui.edge(v);setContentView(v);}
}
class LoadView extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final long t0=System.currentTimeMillis(); boolean done;
  static final String[] TIPS={"Adaya dokun → hayvanının paneli açılır","Adaya basılı tut → yerini ayarla","Odayı düzenle, eşyaları sürükle","Benim hayvanım: kendin çiz ya da parçalardan yap"};
  final int tip=(int)(System.currentTimeMillis()/1000%TIPS.length);
  LoadView(Context c){super(c);setBackgroundColor(Ui.BG);}
  @Override protected void onDraw(Canvas c){ float W=getWidth(),H=getHeight(),d=Ui.D; float t=(System.currentTimeMillis()-t0)/1000f, prog=Math.min(1,t/1.9f); prog=1-(1-prog)*(1-prog);
    float a=Math.min(1,t/0.4f); p.setAlpha((int)(255*a));
    p.setTextAlign(Paint.Align.CENTER);p.setColor(Ui.TEXT);p.setAlpha((int)(255*a));p.setTextSize(30*d);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));c.drawText("Pawlet",W/2,H*0.30f,p);
    p.setTypeface(Typeface.DEFAULT);p.setColor(Ui.SUB);p.setAlpha((int)(255*a));p.setTextSize(14*d);c.drawText("ekranındaki minik dost",W/2,H*0.30f+26*d,p);
    float bw=W*0.72f,bx=(W-bw)/2,by=H*0.58f,tip2=bx+bw*prog;
    p.setColor(0xFFE6D3B3);c.drawRoundRect(bx,by,bx+bw,by+6*d,3*d,3*d,p);p.setColor(Ui.ACC);c.drawRoundRect(bx,by,Math.max(bx+6*d,tip2),by+6*d,3*d,3*d,p);
    float s=bw*0.28f, cx=Math.max(bx+s*0.4f,tip2-s*0.3f); Pose ps=Toon.pose(t,0,0,0); ps.walk=t*2.6f; ps.face=1; ps.shadow=false;
    p.setColor(0x99000000);c.drawOval(cx-s*0.28f,by-3*d,cx+s*0.28f,by+2*d,p); Pet.draw(getContext(),c,cx,by+1*d,s,ps);
    p.setColor(Ui.SUB);p.setTextSize(13*d);c.drawText(TIPS[tip],W/2,by+48*d,p); p.setTextAlign(Paint.Align.LEFT);
    if(t>2.2f&&!done){done=true;getContext().startActivity(new Intent(getContext(),MainActivity.class));((Activity)getContext()).finish();((Activity)getContext()).overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);return;}
    postInvalidateOnAnimation();}
}
