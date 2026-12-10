package com.pawlet.islandpet;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Yumuşak dolan ihtiyaç çubuğu */
public class NeedBar extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); float shown=-1; int which; String label;
  public NeedBar(Context c,int which,String label){super(c);this.which=which;this.label=label;}
  float val(){return which==0?Needs.food:which==1?Needs.fun:Needs.energy;}
  @Override protected void onDraw(Canvas c){ float v=val(); if(shown<0)shown=0; shown+=(v-shown)*0.12f; float W=getWidth(),H=getHeight(),d=Ui.D;
    p.setTextSize(12.5f*d);p.setColor(Ui.SUB);c.drawText(label,0,13*d,p);p.setTextAlign(Paint.Align.RIGHT);p.setColor(Ui.TEXT);c.drawText(Math.round(v)+"%",W,13*d,p);p.setTextAlign(Paint.Align.LEFT);
    float y=H-8*d; p.setColor(0x22000000);c.drawRoundRect(0,y,W,y+6*d,3*d,3*d,p); p.setColor(Needs.color(v));c.drawRoundRect(0,y,Math.max(6*d,W*shown/100f),y+6*d,3*d,3*d,p);
    if(Math.abs(v-shown)>0.2f)postInvalidateOnAnimation(); else postInvalidateDelayed(1000); }
}
