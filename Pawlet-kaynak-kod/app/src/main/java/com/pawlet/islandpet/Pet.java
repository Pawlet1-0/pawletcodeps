package com.pawlet.islandpet;
import android.content.*;import android.graphics.*;
/** Seçilen tarza göre (çizgi film / piksel) hayvanı çizer. */
public class Pet {
  static final Paint q=new Paint(); static { q.setFilterBitmap(false); }
  static boolean lowres;
  static final Paint sh=new Paint(Paint.ANTI_ALIAS_FLAG);
  static boolean pixel(Context c){return c.getSharedPreferences("p",0).getInt("style",0)==1;}
  static int species(Context c){return c.getSharedPreferences("p",0).getInt("species",0);}
  static void invalidate(){Toon.invalidate();Pix.invalidate();Mood.refresh();}
  static void draw(Context ctx,Canvas c,float cx,float bot,float size,Pose ps){draw(ctx,c,cx,bot,size,ps,null);}
  static final java.util.WeakHashMap<Object,Bitmap> bufs=new java.util.WeakHashMap<>();
  /** owner: her görünüm kendi ara bitmap'ini kullanır (aynı bitmap bir karede birden çok yerde değişirse görüntü bozulur ve takılır) */
  static void draw(Context ctx,Canvas c,float cx,float bot,float size,Pose ps,Object owner){
    if(!pixel(ctx)){Toon.draw(ctx,c,cx,bot,size,ps);return;}
    if(species(ctx)!=6){ // hazır hayvanlar: aynı çizim, düşük çözünürlükte keskin piksel
      if(lowres){Toon.aa=false;Toon.draw(ctx,c,cx,bot,size,ps);Toon.aa=true;return;}
      Bitmap b=owner==null?null:bufs.get(owner); if(b==null){b=Bitmap.createBitmap(112,96,Bitmap.Config.ARGB_8888);if(owner!=null)bufs.put(owner,b);}
      b.eraseColor(0); Toon.aa=false; try{Toon.draw(ctx,new Canvas(b),56,86,44,ps);}finally{Toon.aa=true;} float k=size/44f;
      c.drawBitmap(b,null,new RectF(cx-56*k,bot-86*k,cx+56*k,bot+10*k),q); return; }
    Pix.ensure(ctx);
    if(ps.head||ps.lie){ float s=Math.min(size*0.78f/Pix.hh,size*1.05f/Pix.hw); if(ps.lie)s*=0.8f; float w=Pix.hw*s,h=Pix.hh*s;
      if(ps.shadow){sh.setColor(0x38000000);c.drawOval(cx-w*0.42f,bot-h*0.06f,cx+w*0.42f,bot+h*0.05f,sh);}
      Pix.drawHead(ctx,c,q,cx-w/2,bot-h,s,ps.eye,ps.mouth,(int)Math.signum(ps.look)); return; }
    int f=ps.walk>=0?((int)(ps.walk*6))%6:0; float s=size/Pix.FH, w=Pix.FW*s;
    if(ps.shadow){sh.setColor(0x38000000);c.drawOval(cx-w*0.32f,bot-size*0.05f,cx+w*0.32f,bot+size*0.03f,sh);}
    c.save(); if(ps.face<0)c.scale(-1,1,cx,0); c.drawBitmap(Pix.sheet,new Rect(f*Pix.FW,0,f*Pix.FW+Pix.FW,Pix.FH),new RectF(cx-w/2,bot-size,cx+w/2,bot),q); c.restore(); }
  static Bitmap icon(Context c,int spc){ if(!pixel(c))return Toon.headFor(c,spc); if(spc==6||(spc<0&&species(c)==6))return Pix.headFor(c,spc);
    Bitmap b=Toon.headFor(c,spc); int w=Math.max(8,b.getWidth()/5),h=Math.max(8,b.getHeight()/5); Bitmap s=Bitmap.createScaledBitmap(b,w,h,false); return Bitmap.createScaledBitmap(s,w*5,h*5,false); }
}
