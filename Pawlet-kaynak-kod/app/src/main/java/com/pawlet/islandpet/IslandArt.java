package com.pawlet.islandpet;
import android.content.Context;import android.graphics.*;
/** Akıllı Ada: genişlemiş adanın içi (hayvan tepkisi + başlık + sağda halka/değer) ve küçük süs çizimleri. */
public class IslandArt {
  static float cl(float v){return Math.max(0,Math.min(1,v));}
  static String fit(Paint p,String s,float max){ if(s==null)return ""; if(p.measureText(s)<=max)return s; while(s.length()>1&&p.measureText(s+"…")>max)s=s.substring(0,s.length()-1); return s+"…"; }
  static void expanded(Context ctx,Canvas c,Paint p,float l,float t,float w,float h,Island.Ev ev,float time,float alpha){
    if(alpha<=0.01f)return; int sc=c.saveLayerAlpha(l,t,l+w,t+h,(int)(255*alpha)); float slide=(1-alpha)*h*0.35f;
    // hayvan
    float hx=l+h*0.56f-slide, hs=h*0.74f, cy=t+h*0.52f; int eye=0,mouth=0; float rot=0,dy=0;
    switch(ev.anim){
      case Island.A_EAT: mouth=((int)(time*6))%2; eye=((int)(time/1.6f))%3==2?3:0; dy=mouth==1?h*0.012f:0;
        for(int i=0;i<3;i++){float q=(time*1.4f+i*0.33f)%1f; p.setColor(i%2==0?0xFFC9874A:0xFFA0643A); p.setAlpha((int)(255*(1-q)));
          float kx=hx+h*0.36f-q*h*0.3f, ky=cy+h*0.2f-(float)Math.sin(q*Math.PI)*h*0.22f; c.drawOval(kx-h*0.035f,ky-h*0.028f,kx+h*0.035f,ky+h*0.028f,p);} p.setAlpha(255);
        // mama kabı
        p.setColor(0xFF5A8AC0); c.drawRoundRect(hx-h*0.3f,cy+h*0.3f,hx+h*0.3f,cy+h*0.44f,h*0.05f,h*0.05f,p); p.setColor(0xFFC9874A); c.drawOval(hx-h*0.24f,cy+h*0.26f,hx+h*0.24f,cy+h*0.34f,p); break;
      case Island.A_HUNGRY: eye=2; rot=(float)Math.sin(time*18)*((time%1.5f)<0.4f?4:0); p.setColor(0xCCF0B45A); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(h*0.025f);
        for(int i=0;i<2;i++){float yy=cy-h*0.36f+i*h*0.09f, xx=hx+h*0.24f; Path z=new Path(); z.moveTo(xx,yy); for(int s=1;s<=4;s++)z.lineTo(xx+s*h*0.035f,yy+((s%2==0)?0:-h*0.04f)+(float)Math.sin(time*8+i)*h*0.01f); c.drawPath(z,p);} p.setStyle(Paint.Style.FILL); break;
      case Island.A_HAPPY: eye=3; mouth=1; dy=-Math.abs((float)Math.sin(time*5))*h*0.05f;
        for(int i=0;i<3;i++){float q=(time*0.7f+i*0.33f)%1f; p.setColor(0xFFF08AA8); p.setAlpha((int)(255*(1-q))); heart(c,p,hx+h*(0.2f+i*0.15f),cy-q*h*0.5f,h*0.09f);} p.setAlpha(255); break;
      case Island.A_COIN: eye=3; mouth=1; for(int i=0;i<4;i++){double a=time*2.5+i*Math.PI/2; float cx=hx+(float)Math.cos(a)*h*0.42f, yy=cy+(float)Math.sin(a)*h*0.16f-h*0.05f; coin(c,p,cx,yy,h*0.07f,(float)Math.abs(Math.cos(time*4+i)));} break;
      case Island.A_STAR: eye=3; mouth=1; p.setColor(0xFFFFE07A); for(int i=0;i<5;i++){double a=time*1.8+i*Math.PI*2/5; star(c,p,hx+(float)Math.cos(a)*h*0.42f,cy+(float)Math.sin(a)*h*0.3f,h*0.06f*(0.7f+0.3f*(float)Math.sin(time*6+i)));} break;
      case Island.A_BELL: { float sw=(float)Math.sin(time*9)*22*(float)Math.exp(-(time%2f)); c.save(); c.rotate(sw,hx+h*0.38f,cy-h*0.36f); p.setColor(0xFFF2C14E);
        Path b=new Path(); float bx=hx+h*0.38f,by=cy-h*0.36f; b.moveTo(bx-h*0.1f,by+h*0.16f); b.quadTo(bx-h*0.1f,by,bx,by); b.quadTo(bx+h*0.1f,by,bx+h*0.1f,by+h*0.16f); b.close(); c.drawPath(b,p); c.drawCircle(bx,by+h*0.19f,h*0.03f,p); c.restore(); break; }
      case Island.A_SLEEPY: eye=1; p.setColor(0xFFA8B8D0); p.setTextSize(h*0.18f); for(int i=0;i<2;i++){float q=(time*0.6f+i*0.5f)%1f;p.setAlpha((int)(255*(1-q)));c.drawText("z",hx+h*0.3f+q*h*0.2f,cy-h*0.1f-q*h*0.3f,p);} p.setAlpha(255); break;
      default: eye=3; }
    Pose ps=Toon.pose(time,eye,mouth,0); ps.head=true; ps.shadow=false; c.save(); c.rotate(rot,hx,cy+hs*0.4f); Pet.draw(ctx,c,hx,cy+hs*0.49f+dy,hs,ps,p); c.restore();
    // sağ blok
    float rx=l+w-h*0.52f+slide*0.3f; float right=l+w-h*1.0f;
    if(ev.progress>=0){ float r=h*0.27f; p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(h*0.07f); p.setColor(0x33FFFFFF); c.drawCircle(rx,t+h/2,r,p);
      p.setColor(ev.color); float sweep=360*cl(ev.progress)*cl(alpha*1.3f); c.drawArc(rx-r,t+h/2-r,rx+r,t+h/2+r,-90,sweep,false,p); p.setStyle(Paint.Style.FILL);
      if(ev.right!=null){p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(h*(ev.right.length()>3?0.14f:0.17f));p.setColor(0xFFFFFFFF);c.drawText(ev.right,rx,t+h/2-(p.ascent()+p.descent())/2,p);p.setTextAlign(Paint.Align.LEFT);p.setTypeface(Typeface.DEFAULT);}
      if(ev.cat.equals("charge")){ p.setColor(ev.color); float bx=rx-r-h*0.12f, by=t+h/2; Path z=new Path(); z.moveTo(bx+h*0.03f,by-h*0.13f); z.lineTo(bx-h*0.05f,by+h*0.02f); z.lineTo(bx,by+h*0.02f); z.lineTo(bx-h*0.03f,by+h*0.13f); z.lineTo(bx+h*0.05f,by-h*0.02f); z.lineTo(bx,by-h*0.02f); z.close(); c.drawPath(z,p); right-=h*0.12f; } }
    else if(ev.right!=null){ p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(h*0.27f); p.setColor(ev.color); c.drawText(ev.right,rx,t+h/2-(p.ascent()+p.descent())/2,p); p.setTextAlign(Paint.Align.LEFT); p.setTypeface(Typeface.DEFAULT); }
    // yazılar
    float x0=l+h*1.1f-slide, max=right-x0; p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(h*0.205f); p.setColor(0xFFFFFFFF); c.drawText(fit(p,ev.title,max),x0,t+h*0.45f,p);
    p.setTypeface(Typeface.DEFAULT); p.setTextSize(h*0.155f); p.setColor(0xFFB9BCC4); c.drawText(fit(p,ev.sub,max),x0,t+h*0.72f,p);
    // kategori rengi: küçük üst ışık
    p.setColor(ev.color); p.setAlpha(150); c.drawRoundRect(x0,t+h*0.13f,x0+h*0.32f,t+h*0.155f,h*0.02f,h*0.02f,p); p.setAlpha(255);
    c.restoreToCount(sc); }
  // ---- süsler
  static void heart(Canvas c,Paint p,float x,float y,float s){Path a=new Path();a.moveTo(x,y+s);a.cubicTo(x-s*1.2f,y+s*0.2f,x-s*0.7f,y-s*0.7f,x,y-s*0.15f);a.cubicTo(x+s*0.7f,y-s*0.7f,x+s*1.2f,y+s*0.2f,x,y+s);c.drawPath(a,p);}
  static void star(Canvas c,Paint p,float x,float y,float r){Path a=new Path();for(int i=0;i<10;i++){double an=-Math.PI/2+i*Math.PI/5;float rr=i%2==0?r:r*0.45f;float px=x+(float)Math.cos(an)*rr,py=y+(float)Math.sin(an)*rr;if(i==0)a.moveTo(px,py);else a.lineTo(px,py);}a.close();c.drawPath(a,p);}
  static void coin(Canvas c,Paint p,float x,float y,float r,float sq){ float rx=r*Math.max(0.15f,sq); p.setColor(0xFFC98E1E); c.drawOval(x-rx,y-r,x+rx,y+r,p); p.setColor(0xFFF2C14E); c.drawOval(x-rx*0.8f,y-r*0.8f,x+rx*0.8f,y+r*0.8f,p); }
  static void fish(Canvas c,Paint p,float x,float y,float s,float rot){ c.save(); c.rotate(rot,x,y); p.setColor(0xFF6FA8DC); c.drawOval(x-s,y-s*0.45f,x+s*0.6f,y+s*0.45f,p);
    Path tl=new Path(); tl.moveTo(x+s*0.5f,y); tl.lineTo(x+s*1.1f,y-s*0.45f); tl.lineTo(x+s*1.1f,y+s*0.45f); tl.close(); c.drawPath(tl,p); p.setColor(0xFF1E2A38); c.drawCircle(x-s*0.6f,y-s*0.08f,s*0.1f,p); c.restore(); }
  static void bone(Canvas c,Paint p,float x,float y,float s,float rot){ c.save(); c.rotate(rot,x,y); p.setColor(0xFFF3EEE2); c.drawRoundRect(x-s,y-s*0.18f,x+s,y+s*0.18f,s*0.1f,s*0.1f,p);
    for(int i=-1;i<=1;i+=2)for(int j=-1;j<=1;j+=2)c.drawCircle(x+i*s,y+j*s*0.2f,s*0.26f,p); c.restore(); }
  static void carrot(Canvas c,Paint p,float x,float y,float s,float k){ Path a=new Path(); a.moveTo(x-s*0.25f,y); a.lineTo(x+s*0.25f,y); a.lineTo(x,y+s*1.1f*k); a.close(); p.setColor(0xFFF08A2E); c.drawPath(a,p);
    p.setColor(0xFF5EA060); for(int i=-1;i<=1;i++){c.save();c.rotate(i*25,x,y);c.drawOval(x-s*0.08f,y-s*0.5f,x+s*0.08f,y,p);c.restore();} }
  static void bamboo(Canvas c,Paint p,float x,float y,float s,float rot){ c.save(); c.rotate(rot,x,y); p.setColor(0xFF7DB85A); c.drawRoundRect(x-s*0.09f,y-s,x+s*0.09f,y+s,s*0.05f,s*0.05f,p);
    p.setColor(0xFF5A9A40); for(int i=-1;i<=1;i++)c.drawRect(x-s*0.1f,y+i*s*0.6f,x+s*0.1f,y+i*s*0.6f+s*0.06f,p); p.setColor(0xFF8ED06A); c.drawOval(x+s*0.05f,y-s*0.9f,x+s*0.55f,y-s*0.72f,p); c.restore(); }
  static void butterfly(Canvas c,Paint p,float x,float y,float s,float flap){ c.save(); c.translate(x,y); p.setColor(0xFFF2B84B); c.drawOval(-s*flap,-s,0,s*0.2f,p); c.drawOval(0,-s,s*flap,s*0.2f,p);
    p.setColor(0xFFE88A3A); c.drawOval(-s*0.7f*flap,0,0,s*0.7f,p); c.drawOval(0,0,s*0.7f*flap,s*0.7f,p); p.setColor(0xFF3A2E2A); c.drawRoundRect(-s*0.13f,-s*0.7f,s*0.13f,s*0.7f,s*0.1f,s*0.1f,p); c.restore(); }
  static void ball(Canvas c,Paint p,float x,float y,float r,float spin){ p.setShader(new RadialGradient(x-r*0.3f,y-r*0.3f,r*1.2f,0xFFF2B0B0,0xFFB0585E,Shader.TileMode.CLAMP)); c.drawCircle(x,y,r,p); p.setShader(null);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(r*0.15f); p.setColor(0xFF8A3E44); c.save(); c.rotate(spin,x,y); c.drawArc(x-r*0.66f,y-r*0.66f,x+r*0.66f,y+r*0.66f,0,180,false,p); c.restore(); p.setStyle(Paint.Style.FILL); }
  static void puff(Canvas c,Paint p,float x,float y,float r,int alpha){ p.setColor(0xFFE8ECF2); p.setAlpha(alpha); c.drawCircle(x,y,r,p); c.drawCircle(x+r*0.8f,y+r*0.2f,r*0.7f,p); c.drawCircle(x-r*0.8f,y+r*0.25f,r*0.65f,p); p.setAlpha(255); }
}
