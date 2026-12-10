package com.pawlet.islandpet;
import android.app.PendingIntent;import android.appwidget.*;import android.content.*;import android.graphics.*;import android.widget.RemoteViews;
public class CatWidget extends AppWidgetProvider {
  @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){refresh(c);}
  static void refresh(Context c){ try{ AppWidgetManager m=AppWidgetManager.getInstance(c); int[] ids=m.getAppWidgetIds(new ComponentName(c,CatWidget.class)); if(ids==null||ids.length==0)return;
      RemoteViews rv=new RemoteViews(c.getPackageName(),R.layout.widget); rv.setImageViewBitmap(R.id.img,art(c,720,330));
      rv.setOnClickPendingIntent(R.id.img,PendingIntent.getActivity(c,0,new Intent(c,SplashActivity.class),PendingIntent.FLAG_IMMUTABLE));
      m.updateAppWidget(ids,rv);}catch(Throwable t){Crash.log(c,"widget",t);} }
  static Bitmap art(Context c,int W,int H){ Bitmap b=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888); Canvas k=new Canvas(b); Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setColor(0xF2151518);k.drawRoundRect(0,0,W,H,44,44,p); p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0xFF26262B);k.drawRoundRect(1,1,W-1,H-1,44,44,p);p.setStyle(Paint.Style.FILL);
    int st=Mood.get(c); Pose ps=Toon.pose(1.2f,Mood.asleep(st)?1:st==5?2:st==3?3:0,st==4?1:0,0); ps.lie=Mood.asleep(st); ps.shadow=false;
    p.setColor(0xFF0F0F12);k.drawCircle(146,H/2f+6,124,p);
    Pet.draw(c,k,146,H/2f+102,Pet.pixel(c)?220:212,ps);
    if(Mood.asleep(st)){p.setColor(0xFFA8B8D0);p.setTextSize(30);k.drawText("z",236,H/2f-60,p);p.setTextSize(22);k.drawText("z",258,H/2f-88,p);}
    p.setTextSize(22);p.setColor(0xFF8A8A93);p.setTypeface(Typeface.DEFAULT);float x=300; k.drawText("PAWLET",x,58,p);
    p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(44);p.setColor(Mood.COL[st]);k.drawText(Mood.TXT[st],x,108,p);
    p.setTypeface(Typeface.DEFAULT);p.setTextSize(22);p.setColor(0xFF8A8A93);String u=Mood.until(c,st);k.drawText((u.isEmpty()?"":u+" · ")+"pil %"+Mood.bat(c),x,142,p);
    String[] nm={"Tokluk","Neşe","Enerji"}; float[] v={Needs.food,Needs.fun,Needs.energy}; float y=184;
    for(int i=0;i<3;i++){p.setColor(0xFF8A8A93);p.setTextSize(20);k.drawText(nm[i],x,y,p);float bx=x+90,bw=W-36-bx;p.setColor(0xFF24242A);k.drawRoundRect(bx,y-12,bx+bw,y-2,5,5,p);
      p.setColor(Needs.color(v[i]));k.drawRoundRect(bx,y-12,bx+Math.max(10,bw*v[i]/100f),y-2,5,5,p);y+=32;}
    long[] ig=Usage.get(c,"ig"),tt=Usage.get(c,"tt"); p.setColor(0xFF8A8A93);p.setTextSize(20);
    k.drawText("Instagram "+ig[1]+" Reels · TikTok "+tt[1]+" video",x,y+8,p);
    return b; }
}
