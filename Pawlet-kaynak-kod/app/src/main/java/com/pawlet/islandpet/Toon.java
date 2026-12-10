package com.pawlet.islandpet;
import android.content.*;import android.graphics.*;
/** Hayvanları vektörle (yumuşak çizgi film) çizer: tüm vücut, nefes, kuyruk, kulak, yürüme. */
public class Toon {
  static final String[] SPECIES={"Kedi","Köpek","Tavşan","Tilki","Panda","Penguen","Benim hayvanım"};
  static final int[] DEF_PAL={0,5,3,1,-1,-1,4}; static final int[] DEF_EYE={0,3,3,1,3,3,1};
  static final int[][] PAL={{0xFF8A8D96,0xFF6C6F78,0xFFC9CBD0,0},{0xFFD9965E,0xFFB0703F,0xFFF3E1C8,0},{0xFF3A3A41,0xFF26262C,0xFF6A6A73,0},
    {0xFFEDEBE6,0xFFCFCCC6,0xFFFFFFFF,0},{0xFFE3C9A0,0xFFC4A77C,0xFFF7EBD7,0},{0xFF8C6448,0xFF6A4A35,0xFFC9AA8C,0},{0xFF7B879A,0xFF5F6A7C,0xFFB4BCC9,0}};
  static final int[] EYES={0xFF6FB0E0,0xFF8DBA6A,0xFFE0BC55,0xFF9A7552};
  static final String[] PAT_N={"Düz","Tekir","Benekli","Çoraplı"};
  static final String[] EAR_N={"Katlanmış","Sivri","Sarkık","Uzun","Yuvarlak"},TAIL_N={"İnce","Kısa","Ponpon","Gür"},MUZ_N={"Kedi","Köpek","Tavşan","Tilki"},ACC_N={"Yok","Fiyonk","Tasma","Bere","Gözlük"};
  static final int[] SP_EAR={0,2,3,1,4,-1},SP_TAIL={0,1,2,3,4,-1},SP_MUZ={0,1,2,3,0,4};
  static final int OUT=0xFF24222A,PINK=0xFFEBA3A6,NOSE=0xFF3A2E30,BEAK=0xFFEBA24A,WH=0xFFFFFFFF;
  static int species; static boolean dirty=true; static final Look cur=new Look();
  static void invalidate(){dirty=true;}
  static void ensure(Context c){ if(!dirty)return; int s=c.getSharedPreferences("p",0).getInt("species",0); load(c,s,cur,true); species=s; dirty=false; }
  static int cl(int v,int n){return Math.max(0,Math.min(n-1,v));}
  static void load(Context c,int spc,Look L,boolean pr){ SharedPreferences sp=c.getSharedPreferences("p",0); int dp=DEF_PAL[spc]<0?0:DEF_PAL[spc];
    int pal=pr?sp.getInt("pal",dp):dp, eye=pr?sp.getInt("eye",DEF_EYE[spc]):DEF_EYE[spc];
    L.pat=pr?sp.getInt("pattern",spc==0?1:0):(spc==0?1:0); L.acc=pr?sp.getInt("acc",0):0; L.spc=spc;
    int[] P=PAL[cl(pal,PAL.length)]; L.F=P[0];L.FD=P[1];L.BL=P[2];
    if(spc==4){L.F=0xFFF3F1EC;L.FD=0xFF2C2C33;L.BL=0xFFFBFAF7;} if(spc==5){L.F=0xFF30333D;L.FD=0xFF23252D;L.BL=0xFFF6F5F0;}
    L.EYE=EYES[cl(eye,4)];
    if(spc==6){L.ear=sp.getInt("c_ear",1);L.tail=sp.getInt("c_tail",0);L.muz=sp.getInt("c_muz",0);}else{L.ear=SP_EAR[spc];L.tail=SP_TAIL[spc];L.muz=SP_MUZ[spc];} }
  static Pose pose(float t,int eye,int mouth,float look){Pose p=new Pose();p.t=t;p.eye=eye;p.mouth=mouth;p.look=look;return p;}
  static Bitmap headFor(Context ctx,int spc){ Look l=new Look(); load(ctx,spc,l,spc==6); 
    Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888); Pose ps=pose(0,0,0,0); ps.shadow=false; drawWith(l,new Canvas(b),62,122,104,ps); return b; }
  // ---------- çizim
  static final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); static Canvas c; static Look L; static Pose S; static boolean ol; static boolean aa=true;
  static void draw(Context ctx,Canvas cv,float cx,float bot,float size,Pose ps){ensure(ctx);drawWith(cur,cv,cx,bot,size,ps);}
  static synchronized void drawWith(Look l,Canvas cv,float cx,float bot,float size,Pose ps){ c=cv;L=l;S=ps; p.setAntiAlias(aa); c.save(); c.translate(cx,bot); c.scale(size/100f,size/100f);
    if(S.face<0)c.scale(-1,1);
    if(S.shadow){p.setStyle(Paint.Style.FILL);p.setColor(0x38000000);c.drawOval(-30,-4,30,3,p);}
    ol=true; figure(); ol=false; figure(); c.restore(); c=null; }
  static void fillOrLine(int col){ if(ol){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(OUT);}else{p.setStyle(Paint.Style.FILL);p.setColor(col);} }
  static void ov(float x,float y,float rx,float ry,int col){fillOrLine(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);}
  static void pth(Path a,int col){fillOrLine(col);c.drawPath(a,p);}
  static void rr(float l,float t,float r,float b,float rad,int col){fillOrLine(col);c.drawRoundRect(l,t,r,b,rad,rad,p);}
  static void ln(Path a,float w,int col){p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(ol?w+5:w);p.setColor(ol?OUT:col);c.drawPath(a,p);}
  static void dov(float x,float y,float rx,float ry,int col){if(ol)return;p.setStyle(Paint.Style.FILL);p.setColor(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);}
  static void dln(Path a,float w,int col){if(ol)return;p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(w);p.setColor(col);c.drawPath(a,p);}
  static void dseg(float x0,float y0,float x1,float y1,float w,int col){Path a=new Path();a.moveTo(x0,y0);a.lineTo(x1,y1);dln(a,w,col);}
  static void dpth(Path a,int col){if(ol)return;p.setStyle(Paint.Style.FILL);p.setColor(col);c.drawPath(a,p);}
  static void shade(float x,float y,float rx,float ry){ if(ol)return; c.save(); Path a=new Path(); a.addOval(x-rx,y-ry,x+rx,y+ry,Path.Direction.CW); c.clipPath(a);
    p.setStyle(Paint.Style.FILL); p.setColor(0x14000000); c.drawOval(x-rx*1.4f,y+ry*0.55f,x+rx*1.4f,y+ry*2.4f,p);
    p.setColor(0x26FFFFFF); c.drawOval(x-rx*0.85f,y-ry*0.92f,x+rx*0.15f,y-ry*0.28f,p); c.restore(); }
  static int dark(int a,float k){return Color.rgb((int)(Color.red(a)*k),(int)(Color.green(a)*k),(int)(Color.blue(a)*k));}
  static float sn(double v){return (float)Math.sin(v);}
  static void figure(){ float t=S.t, br=sn(t*2.4f); boolean w=S.walk>=0, peng=L.spc==5;
    float bob=w?-Math.abs(sn(S.walk*Math.PI*2))*3.5f:br*0.8f;
    if(peng)penguin(br,w); else { if(L.tail>=0)tail(t,w); if(!S.lie)legs(w); body(br); }
    c.save(); c.translate(S.lie?4:0,bob+(S.lie?12:0)); c.rotate(S.tilt+(S.lie?8:0),0,-40); head(t); c.restore(); }
  static void legs(boolean w){ int back=L.spc==4?L.FD:dark(L.F,0.85f), front=L.spc==4?L.FD:L.F; float[] xs={-17,17,-7,7},ph={0,0.5f,0.5f,0};
    for(int i=0;i<4;i++){ float lift=w?Math.max(0,sn((S.walk+ph[i])*Math.PI*2))*5:0, x=xs[i]; rr(x-5.2f,-17-lift,x+5.2f,-lift,5,i<2?back:front);
      if(!ol&&L.pat==3&&L.spc!=4){p.setColor(L.BL);c.drawRoundRect(x-5.2f,-6.5f-lift,x+5.2f,-lift,4.5f,4.5f,p);}
      if(!ol&&i>=2){dseg(x-1.6f,-2.6f-lift,x-1.6f,-0.8f-lift,1.1f,0x55000000);dseg(x+1.6f,-2.6f-lift,x+1.6f,-0.8f-lift,1.1f,0x55000000);} } }
  static void body(float br){ float cy=S.lie?-13:-21, rx=S.lie?31:24, ry=(S.lie?13:16)*(1+br*0.025f);
    ov(0,cy,rx,ry,L.F); if(ol)return; dov(0,cy+3,rx*0.5f,ry*0.72f,L.BL);
    if(L.pat==1)for(int s=-1;s<=1;s+=2)for(int k=-1;k<=1;k++)dseg(s*(rx-1.5f),cy-4+k*6,s*(rx-8),cy-3+k*6,2.6f,L.FD);
    if(L.pat==2){dov(-13,cy-4,5.5f,4.2f,L.FD);dov(15,cy+3,4.2f,3.6f,L.FD);}
    shade(0,cy,rx,ry); }
  static void tail(float t,boolean w){ float spd=L.tail==1?11:4.5f, amp=L.tail==1?22:12; if(w)spd*=1.7f; float a=sn(t*spd)*amp, ox=15, oy=S.lie?-12:-23;
    c.save(); c.rotate(a,ox,oy); Path pa=new Path();
    switch(L.tail){
      case 0: pa.moveTo(ox,oy); pa.quadTo(ox+25,oy+3,ox+22,oy-23); ln(pa,7.5f,L.F); if(L.pat==1&&!ol){dseg(ox+17,oy-2,ox+22,oy-5,2.4f,L.FD);dseg(ox+21,oy-12,ox+25,oy-13,2.4f,L.FD);} break;
      case 1: pa.moveTo(ox,oy); pa.quadTo(ox+11,oy-3,ox+15,oy-17); ln(pa,8.5f,L.F); break;
      case 2: ov(ox+7,oy+5,8.5f,8.5f,L.BL); if(!ol)shade(ox+7,oy+5,8.5f,8.5f); break;
      case 3: pa.moveTo(ox-2,oy+3); pa.cubicTo(ox+15,oy+11,ox+36,oy-1,ox+31,oy-27); pa.cubicTo(ox+24,oy-14,ox+12,oy-7,ox-2,oy-6); pa.close(); pth(pa,L.F);
        if(!ol){c.save();c.clipPath(pa);p.setStyle(Paint.Style.FILL);p.setColor(L.BL);c.drawCircle(ox+32,oy-25,11,p);c.restore();} break;
      default: ov(ox+3,oy+3,6.5f,6.5f,L.FD); }
    c.restore(); }
  static void penguin(float br,boolean w){ float sw=w?sn(S.walk*Math.PI*2)*7:0; c.save(); c.rotate(sw,0,0);
    for(int s=-1;s<=1;s+=2){float lift=w?Math.max(0,sn((S.walk+(s>0?0.5f:0))*Math.PI*2))*4:0; ov(s*10,-3.5f-lift,8.5f,4.2f,BEAK);}
    for(int s=-1;s<=1;s+=2){c.save();c.rotate(s*(16+(w?sn(S.walk*Math.PI*4)*12:br*4)),s*25,-46);ov(s*29,-32,7,16,L.F);c.restore();}
    ov(0,-33,29,30*(1+br*0.02f),L.F); dov(0,-28,20,23,L.BL); shade(0,-33,29,30); c.restore(); }
  static float twitch(float t){float k=t%5f;return k<0.3f?sn(k/0.3f*Math.PI)*14:0;}
  static void head(float t){ boolean peng=L.spc==5; float hy=-56, rx=peng?30:36, ry=peng?27:31, tw=twitch(t);
    for(int s=-1;s<=1;s+=2){ Path a=new Path();
      switch(L.ear){
        case 0: a.moveTo(s*9,-80);a.quadTo(s*19,-96,s*32,-83);a.quadTo(s*35,-74,s*26,-73);a.quadTo(s*18,-74,s*9,-80);a.close();pth(a,L.F);
          Path f=new Path();f.moveTo(s*14,-82);f.quadTo(s*22,-87,s*28,-79);dln(f,2,dark(L.F,0.8f)); break;
        case 1: c.save();c.rotate(s*tw*0.6f,s*20,-78); a.moveTo(s*7,-78);a.lineTo(s*23,-104);a.quadTo(s*27,-107,s*30,-102);a.lineTo(s*36,-68);a.close();pth(a,L.F);
          if(!ol){Path in=new Path();in.moveTo(s*13,-80);in.lineTo(s*24,-98);in.lineTo(s*30,-75);in.close();dpth(in,L.spc==3?dark(L.F,0.7f):PINK);} c.restore(); break;
        case 3: c.save();c.rotate(s*(7+tw*0.5f+sn(t*1.3f)*2),s*12,-80); ov(s*14,-103,8.5f,25,L.F); dov(s*14,-101,4.2f,18,PINK); if(!ol)shade(s*14,-103,8.5f,25); c.restore(); break;
        case 4: ov(s*25,-82,10.5f,10.5f,L.spc==4?L.FD:L.F); dov(s*25,-81.5f,5.5f,5.5f,L.spc==4?0xFF45454E:PINK); break; } }
    ov(0,hy,rx,ry,L.F);
    if(L.muz==3){Path a=new Path();a.moveTo(-35,-62);a.quadTo(-46,-42,-18,-32);a.lineTo(18,-32);a.quadTo(46,-42,35,-62);a.close();pth(a,L.F);}
    if(L.ear==2)for(int s=-1;s<=1;s+=2){c.save();c.rotate(s*(-10+sn(t*3)*5),s*28,-78);ov(s*34,-60,9.5f,19,L.FD);if(!ol)shade(s*34,-60,9.5f,19);c.restore();}
    if(ol)return;
    // desen + yüz maskesi
    if(L.pat==1&&L.spc!=4&&!peng){dseg(0,-86,0,-78,2.8f,L.FD);dseg(-7,-85,-6,-79,2.6f,L.FD);dseg(7,-85,6,-79,2.6f,L.FD);}
    if(L.pat==2&&L.spc!=4&&!peng)dov(18,-73,8,6,L.FD);
    if(peng){dov(-10,-55,13,14,L.BL);dov(10,-55,13,14,L.BL);dov(0,-45,16,10,L.BL);}
    if(L.muz==3){Path a=new Path();a.moveTo(-40,-49);a.quadTo(-18,-47,0,-41);a.quadTo(18,-47,40,-49);a.quadTo(28,-31,0,-30);a.quadTo(-28,-31,-40,-49);a.close();
      c.save();Path cl=new Path();cl.addOval(-36,-87,36,-25,Path.Direction.CW);Path tf=new Path();tf.moveTo(-35,-62);tf.quadTo(-46,-42,-18,-32);tf.lineTo(18,-32);tf.quadTo(46,-42,35,-62);tf.close();cl.op(tf,Path.Op.UNION);c.clipPath(cl);dpth(a,L.BL);c.restore();}
    if(L.spc==4)for(int s=-1;s<=1;s+=2){c.save();c.rotate(s*-28,s*14,-55);dov(s*14,-55,8.5f,10.5f,L.FD);c.restore();}
    shade(0,hy,rx,ry);
    for(int s=-1;s<=1;s+=2)dov(s*23,-45,5.5f,3.2f,0x66F08A8A);
    // burun / ağız
    float my=-42;
    switch(L.muz){
      case 1: dov(0,-43,14,9.5f,L.BL); dov(0,-49,6,4.2f,NOSE); dov(-2,-50,1.7f,1.1f,0x88FFFFFF); my=-38;
        if(S.mouth==0){Path m=new Path();m.moveTo(0,-45);m.lineTo(0,-41);m.quadTo(-3,-38,-6,-40);m.moveTo(0,-41);m.quadTo(3,-38,6,-40);dln(m,1.7f,OUT);} break;
      case 2: dov(-3.6f,-43.5f,4.6f,4,L.BL);dov(3.6f,-43.5f,4.6f,4,L.BL);dov(0,-47.5f,2.8f,2,PINK);
        if(S.mouth==0){p.setStyle(Paint.Style.FILL);p.setColor(WH);c.drawRoundRect(-2.2f,-41,2.2f,-36.5f,1,1,p);dseg(0,-41,0,-37,0.8f,0x55000000);} my=-37; break;
      case 4: { Path b=new Path();b.moveTo(-6.5f,-49);b.lineTo(6.5f,-49);b.lineTo(0,-40);b.close();dpth(b,BEAK);dseg(-6.5f,-49,6.5f,-49,0.8f,0x55000000);} my=-37; break;
      default: { Path n=new Path();n.moveTo(-3.4f,-48.5f);n.lineTo(3.4f,-48.5f);n.lineTo(0,-45);n.close();dpth(n,L.spc==4||L.muz==3?NOSE:PINK);
        if(S.mouth==0){Path m=new Path();m.moveTo(0,-45);m.quadTo(-1,-41,-5,-42);m.moveTo(0,-45);m.quadTo(1,-41,5,-42);dln(m,1.7f,OUT);}
        if(L.muz==0)for(int s=-1;s<=1;s+=2){dseg(s*20,-47,s*34,-49.5f,1.1f,0x50000000);dseg(s*20,-44,s*34,-43,1.1f,0x50000000);} }
    }
    if(S.mouth==1){dov(0,my+1,4.8f,4.2f,0xFF5A2A30);dov(0,my+2.6f,3.2f,2,0xFFEA8C90);}
    // gözler
    float ex=peng?10:13, ey=-57, lx=S.look*2.3f;
    for(int s=-1;s<=1;s+=2){ float x=s*ex;
      switch(S.eye){
        case 1:{Path a=new Path();a.moveTo(x-5,ey);a.quadTo(x,ey+4.5f,x+5,ey);dln(a,2.3f,OUT);break;}
        case 3:{Path a=new Path();a.moveTo(x-5,ey+2);a.quadTo(x,ey-5,x+5,ey+2);dln(a,2.5f,OUT);break;}
        default:
          dov(x,ey,6.3f,7.5f,OUT); dov(x,ey+0.6f,5.1f,6.2f,L.EYE); dov(x+lx,ey+1,3.4f,4.6f,0xFF121216);
          dov(x-1.9f+lx*0.5f,ey-2.7f,2.1f,2.1f,WH); dov(x+2.1f+lx*0.5f,ey+2.5f,0.95f,0.95f,WH);
          if(S.eye==2){c.save();Path cl=new Path();cl.addOval(x-6.5f,ey-8,x+6.5f,ey+8,Path.Direction.CW);c.clipPath(cl);p.setStyle(Paint.Style.FILL);
            p.setColor(L.spc==4?L.FD:peng?L.BL:L.F);c.drawRect(x-7,ey-9,x+7,ey-0.5f,p);c.restore();dseg(x-6,ey-0.5f,x+6,ey-0.5f,1.9f,OUT);} } }
    // aksesuar
    p.setStrokeWidth(1.6f);
    switch(L.acc){
      case 1:{Path a=new Path();a.moveTo(21,-82);a.lineTo(10,-90);a.lineTo(11,-74);a.close();a.moveTo(21,-82);a.lineTo(32,-90);a.lineTo(31,-74);a.close();
        dpth(a,0xFFDB6F7B);dln(a,1.4f,OUT);dov(21,-82,3.4f,3.4f,0xFFC25664);break;}
      case 2:{p.setStyle(Paint.Style.FILL);p.setColor(0xFFC4524F);c.drawRoundRect(-17,-29,17,-24,2.5f,2.5f,p);dov(0,-22,4,4,0xFFE6B83F);dseg(-2.5f,-21,2.5f,-21,0.9f,0x88000000);break;}
      case 3:{Path a=new Path();a.moveTo(-31,-71);a.quadTo(0,-106,31,-71);a.close();dpth(a,0xFF5E7FA8);
        p.setStyle(Paint.Style.FILL);p.setColor(0xFF4A6890);c.drawRoundRect(-32,-76,32,-68,3.5f,3.5f,p);dov(0,-94,5.5f,5.5f,0xFFEDEDEF);break;}
      case 4:{p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.9f);p.setColor(OUT);c.drawCircle(-ex,ey,8.6f,p);c.drawCircle(ex,ey,8.6f,p);dseg(-ex+8.6f,ey-1,ex-8.6f,ey-1,1.9f,OUT);
        p.setStyle(Paint.Style.FILL);p.setColor(0x22FFFFFF);c.drawCircle(-ex,ey,8,p);c.drawCircle(ex,ey,8,p);break;}
    } }
}
