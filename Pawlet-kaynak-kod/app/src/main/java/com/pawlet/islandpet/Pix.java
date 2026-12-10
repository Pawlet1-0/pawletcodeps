package com.pawlet.islandpet;
import android.content.*;import android.graphics.*;import java.util.*;
/** Hayvanları çalışma anında piksel piksel çizer: kafa (şerit/widget) + 6 kareli koşu (oda/yükleme). */
public class Pix {
  static final String[] SPECIES={"Kedi","Köpek","Tavşan","Tilki","Panda","Penguen","Benim çizimim"};
  static final int[] DEF_PAL={0,5,3,1,-1,-1,0}; static final int[] DEF_EYE={0,3,3,1,3,3,0};
  static final String[] PAL_N={"Gri","Turuncu","Siyah","Beyaz","Krem","Kahve","Mavi gri"};
  static final int[][] PAL={{0xFF80838C,0xFF686B74,0xFFB6B8BE,0xFFA0A3AB},{0xFFC48C5C,0xFFA06C44,0xFFE8D2B4,0xFFD6A87E},{0xFF34343A,0xFF242429,0xFF5A5A62,0xFF46464E},
    {0xFFE2E0DC,0xFFC4C2BE,0xFFF5F4F0,0xFFEDEBE7},{0xFFD6BE96,0xFFB89E76,0xFFF0E2C8,0xFFE3CFAF},{0xFF7A5A42,0xFF604432,0xFFB09274,0xFF94735A},{0xFF6E7888,0xFF58616F,0xFFA2AAB6,0xFF8A93A1}};
  static final String[] EYE_N={"Mavi","Yeşil","Sarı","Kahve"}; static final int[] EYES={0xFF78B0D6,0xFF8CAA6E,0xFFCEB460,0xFF96785A};
  static final String[] PAT_N={"Düz","Tekir","Benekli","Çoraplı"};
  static final int OUT=0xFF1E1E24,PUP=0xFF1C2C40,SHINE=0xFFF5F5F8,PINK=0xFFD69696,BEAK=0xFFE0A050;
  static final int FW=44,FH=52,HB=34; // kare boyutu; kafa tuvali
  // editör paleti (özel çizim) – '.' şeffaf, 0-f
  static final int[] EDIT_DEF={OUT,0xFF80838C,0xFF686B74,0xFFB6B8BE,0xFFC48C5C,0xFFE8D2B4,0xFF34343A,0xFFF5F4F0,0xFF7A5A42,0xFFD6BE96,PINK,0xFF78B0D6,0xFF8CAA6E,PUP,SHINE,BEAK};
  static final int[] EDIT=EDIT_DEF.clone();
  static void loadPal(Context c){ String v=c.getSharedPreferences("p",0).getString("epal",null); System.arraycopy(EDIT_DEF,0,EDIT,0,16);
    if(v!=null){String[] a=v.split(",");if(a.length==16)for(int i=0;i<16;i++)try{EDIT[i]=(int)Long.parseLong(a[i],16);}catch(Exception e){}} }
  static void savePal(Context c){StringBuilder b=new StringBuilder();for(int i=0;i<16;i++){if(i>0)b.append(',');b.append(Integer.toHexString(EDIT[i]));}c.getSharedPreferences("p",0).edit().putString("epal",b.toString()).apply();}
  static final int EW=24,EH=22;
  // sonuç
  static Bitmap head,sheet; static int hw,hh,fur,furD; static int mouthX=-1,mouthY; static final List<int[]> eyes=new ArrayList<>(); static boolean[] eyeMask; static int species; static boolean dirty=true;
  static void invalidate(){dirty=true;}
  // çizim durumu
  static Canvas cv; static final Paint pp=new Paint(); static int F,FD,BL,FL,EYE,PAT; static Bitmap custom;
  static void ensure(Context c){ if(!dirty&&head!=null)return; synchronized(Pix.class){ if(!dirty&&head!=null)return; build(c); dirty=false; } }
  /** önizleme: global durumu bozmadan bir türün kafasını üretir */
  static synchronized Bitmap headFor(Context c,int spc){ Bitmap h0=head,s0=sheet;int w0=hw,h1=hh,f0=fur,fd0=furD,mx=mouthX,my=mouthY,sp0=species;boolean[] m0=eyeMask;List<int[]> e0=new ArrayList<>(eyes);boolean d0=dirty;
    SharedPreferences sp=c.getSharedPreferences("p",0); make(spc,DEF_PAL[spc]<0?0:DEF_PAL[spc],DEF_EYE[spc],spc==0?1:0,spc==6?sp.getString("custom",null):null,true); Bitmap out=head;
    head=h0;sheet=s0;hw=w0;hh=h1;fur=f0;furD=fd0;mouthX=mx;mouthY=my;species=sp0;eyeMask=m0;eyes.clear();eyes.addAll(e0);dirty=d0; return out; }
  static void build(Context c){ loadPal(c); SharedPreferences sp=c.getSharedPreferences("p",0); int spc=sp.getInt("species",0);
    make(spc,sp.getInt("pal",DEF_PAL[spc]<0?0:DEF_PAL[spc]),sp.getInt("eye",DEF_EYE[spc]),sp.getInt("pattern",spc==0?1:0),sp.getString("custom",null),false); }
  static void make(int spc,int pal,int eye,int pat,String cust,boolean headOnly){ species=spc;
    EYE=EYES[Math.max(0,Math.min(3,eye))]; PAT=pat; int[] P=PAL[Math.max(0,Math.min(PAL.length-1,pal))];
    F=P[0];FD=P[1];BL=P[2];FL=P[3];
    if(species==4){F=0xFFEDEBE6;FD=0xFF26262B;BL=0xFFF7F6F2;FL=0xFFE2E0DA;} if(species==5){F=0xFF2A2C34;FD=0xFF1F2128;BL=0xFFF2F1EC;FL=0xFF3A3C44;}
    custom=null; if(species==6){custom=decode(cust); if(custom==null){species=0;}else{int[] d=dominant(custom);F=d[0];FD=darker(F);BL=lighter(F);FL=BL;}}
    pp.setAntiAlias(false);pp.setStyle(Paint.Style.FILL);
    // kafa
    Bitmap hb=Bitmap.createBitmap(HB,HB,Bitmap.Config.ARGB_8888); cv=new Canvas(hb); mouthX=-1; drawHead(HB/2f,HB-12);
    outline(hb); int[] bb=bbox(hb); head=Bitmap.createBitmap(hb,bb[0],bb[1],bb[2]-bb[0]+1,bb[3]-bb[1]+1); hw=head.getWidth();hh=head.getHeight();
    if(mouthX>=0){mouthX-=bb[0];mouthY-=bb[1];}
    fur=F;furD=FD; findEyes();
    if(headOnly){cv=null;return;}
    // koşu
    sheet=Bitmap.createBitmap(FW*6,FH,Bitmap.Config.ARGB_8888);
    for(int i=0;i<6;i++){Bitmap f=Bitmap.createBitmap(FW,FH,Bitmap.Config.ARGB_8888);cv=new Canvas(f);frame(i);outline(f);new Canvas(sheet).drawBitmap(f,i*FW,0,null);}
    cv=null; }
  // ---------- çizim yardımcıları (PIL ile aynı: uçlar dahil)
  static void E(float x0,float y0,float x1,float y1,int col){pp.setColor(col);cv.drawOval(x0,y0,x1+1,y1+1,pp);}
  static void R(float x0,float y0,float x1,float y1,int col){pp.setColor(col);cv.drawRect(x0,y0,x1+1,y1+1,pp);}
  static void P(float x,float y,int col){R(x,y,x,y,col);}
  static void L(float[] pts,float w,int col){pp.setColor(col);pp.setStrokeWidth(w);pp.setStrokeCap(Paint.Cap.ROUND);pp.setStyle(Paint.Style.STROKE);
    Path pa=new Path();pa.moveTo(pts[0]+.5f,pts[1]+.5f);for(int i=2;i<pts.length;i+=2)pa.lineTo(pts[i]+.5f,pts[i+1]+.5f);cv.drawPath(pa,pp);pp.setStyle(Paint.Style.FILL);}
  static void G(float[] pts,int col){pp.setColor(col);Path pa=new Path();pa.moveTo(pts[0],pts[1]);for(int i=2;i<pts.length;i+=2)pa.lineTo(pts[i],pts[i+1]);pa.close();cv.drawPath(pa,pp);}
  static void eyesAt(float hx,float hy){for(float ex:new float[]{hx-6,hx+2}){R(ex,hy-2,ex+3,hy+1,EYE);R(ex+1,hy-1,ex+2,hy+1,PUP);P(ex,hy-2,SHINE);}}
  // ---------- kafalar
  static void drawHead(float hx,float hy){
    if(custom!=null){ cv.drawBitmap(custom,Math.round(hx-EW/2f),Math.round(hy-EH/2f),null); return; }
    switch(species){
      case 0: // kedi (kıvrık kulak)
        E(hx-11,hy-9,hx-4,hy-3,FD);E(hx+3,hy-10,hx+10,hy-4,FD);E(hx-10,hy-9,hx+10,hy+9,F);E(hx-8,hy+1,hx+8,hy+9,FL);E(hx-3,hy+2,hx+3,hy+7,BL);
        eyesAt(hx,hy);R(hx-1,hy+2,hx,hy+3,PINK);P(hx-2,hy+5,OUT);P(hx+1,hy+5,OUT);R(hx-1,hy+4,hx,hy+4,FD);P(hx-7,hy+3,PINK);P(hx+6,hy+3,PINK);
        if(PAT==1)for(float x:new float[]{hx-3,hx,hx+3})R(x,hy-7+(x==hx?0:1),x,hy-5,FD); if(PAT==2){E(hx+3,hy-7,hx+6,hy-5,FD);}
        mouthX=(int)(hx-1);mouthY=(int)(hy+5);break;
      case 1: // köpek (sarkık kulak)
        E(hx-9,hy-8,hx+9,hy+9,F);E(hx-6,hy+1,hx+6,hy+9,BL);eyesAt(hx,hy);R(hx-2,hy+2,hx+1,hy+3,OUT);P(hx-1,hy+2,0xFF4A4A52);R(hx-1,hy+5,hx,hy+5,OUT);
        E(hx-13,hy-8,hx-7,hy+5,FD);E(hx+6,hy-8,hx+12,hy+5,FD);
        if(PAT==2){E(hx+2,hy-7,hx+7,hy-3,FD);} if(PAT==1)R(hx-1,hy-8,hx,hy-4,BL);
        mouthX=(int)(hx-1);mouthY=(int)(hy+6);break;
      case 2: // tavşan (uzun kulak)
        E(hx-7,hy-22,hx-2,hy-5,F);E(hx+2,hy-22,hx+7,hy-5,F);E(hx-6,hy-19,hx-3,hy-8,PINK);E(hx+3,hy-19,hx+6,hy-8,PINK);
        E(hx-9,hy-8,hx+9,hy+9,F);E(hx-5,hy+2,hx+5,hy+8,BL);eyesAt(hx,hy);R(hx-1,hy+2,hx,hy+3,PINK);R(hx-1,hy+5,hx,hy+6,SHINE);P(hx-7,hy+3,PINK);P(hx+6,hy+3,PINK);
        if(PAT==2)E(hx+2,hy-7,hx+6,hy-4,FD);
        mouthX=(int)(hx-1);mouthY=(int)(hy+7);break;
      case 3: // tilki (sivri kulak)
        G(new float[]{hx-10,hy-3,hx-8,hy-17,hx-2,hy-7},F);G(new float[]{hx+10,hy-3,hx+8,hy-17,hx+2,hy-7},F);
        G(new float[]{hx-9,hy-13,hx-8,hy-17,hx-6,hy-14},OUT);G(new float[]{hx+9,hy-13,hx+8,hy-17,hx+6,hy-14},OUT);G(new float[]{hx-8,hy-6,hx-8,hy-12,hx-5,hy-8},PINK);G(new float[]{hx+8,hy-6,hx+8,hy-12,hx+5,hy-8},PINK);
        E(hx-10,hy-8,hx+10,hy+8,F);G(new float[]{hx-11,hy,hx,hy+10,hx+11,hy},BL);eyesAt(hx,hy);R(hx-1,hy+4,hx,hy+5,OUT);
        mouthX=(int)(hx-1);mouthY=(int)(hy+7);break;
      case 4: // panda
        E(hx-12,hy-11,hx-4,hy-3,FD);E(hx+4,hy-11,hx+12,hy-3,FD);E(hx-10,hy-9,hx+10,hy+9,F);E(hx-9,hy-5,hx-1,hy+3,FD);E(hx+1,hy-5,hx+9,hy+3,FD);
        eyesAt(hx,hy);E(hx-4,hy+3,hx+4,hy+8,BL);R(hx-1,hy+3,hx,hy+4,OUT);P(hx-2,hy+6,OUT);P(hx+1,hy+6,OUT);
        mouthX=(int)(hx-1);mouthY=(int)(hy+6);break;
      case 5: // penguen
        E(hx-10,hy-10,hx+10,hy+9,F);E(hx-8,hy-5,hx,hy+8,BL);E(hx,hy-5,hx+8,hy+8,BL);eyesAt(hx,hy);G(new float[]{hx-3,hy+3,hx+3,hy+3,hx,hy+7},BEAK);P(hx-7,hy+3,PINK);P(hx+6,hy+3,PINK);
        mouthX=(int)(hx-1);mouthY=(int)(hy+7);break; }
  }
  // ---------- koşu kareleri
  static final int[] FR={45,15,-25,-45,-5,30},BK={-50,-30,10,40,15,-20},BOB={-2,-1,0,0,-1,-2},HOP={0,-3,-6,-6,-3,0},WAD={-8,-4,4,8,4,-4};
  static void leg(float x,float y,float a,float l,int col,boolean sock){double r=Math.toRadians(a);float px=(float)(x+l*Math.sin(r)),py=(float)(y+l*Math.cos(r));
    L(new float[]{x,y,px,py},4,col);E(px-2,py-1.5f,px+2,py+1.5f,sock?BL:col);}
  static void frame(int i){ float t=i/6f; int legC=species==4?FD:F, legD=species==4?FD:FD; boolean sock=PAT==3;
    if(species==5){ cv.save();cv.rotate(WAD[i],22,48); float by=28; E(13,by-4,31,by+18,F);E(16,by,28,by+17,BL);E(10,by+4,15,by+13,FD);E(29,by+4,34,by+13,FD);
      R(15+(i%3==0?-1:0),by+18,19,by+19,BEAK);R(25,by+18,29+(i%3==1?1:0),by+19,BEAK); cv.restore(); cv.save();cv.rotate(WAD[i],22,48);drawHead(22,by-9);cv.restore(); return; }
    boolean hop=species==2; int bob=hop?HOP[i]:BOB[i]; float by=33+bob,bx0=9,bx1=27;
    int fi=hop?(i<3?0:3):i, fi2=hop?fi:(i+2)%6;
    leg(bx0+4,by+6,BK[fi2]*(hop?0.6f:1),7,legD,sock);leg(bx1-3,by+6,FR[fi2]*(hop?0.6f:1),7,legD,sock);
    // kuyruk
    switch(species){
      case 0:{float[] pts=new float[18];for(int k=0;k<9;k++){float u=k/8f;pts[2*k]=bx0+1-u*7;pts[2*k+1]=(float)(by+3-u*8+2*Math.sin(2*Math.PI*(t+u*0.5))*u);}L(pts,4,FD);break;}
      case 1:{float w=(float)Math.sin(t*4*Math.PI)*3;L(new float[]{bx0+1,by+3,bx0-3,by-2+w,bx0-5,by-5+w},3,F);break;}
      case 2:E(bx0-3,by+1,bx0+3,by+7,BL);break;
      case 3:{float w=(float)Math.sin(2*Math.PI*t)*2;L(new float[]{bx0+2,by+4,bx0-4,by+2+w,bx0-9,by-1+w},7,F);L(new float[]{bx0-8,by+w,bx0-11,by-2+w},5,BL);break;}
      case 4:E(bx0-2,by+2,bx0+2,by+6,FD);break;
      default:{float[] pts=new float[18];for(int k=0;k<9;k++){float u=k/8f;pts[2*k]=bx0+1-u*7;pts[2*k+1]=(float)(by+3-u*8+2*Math.sin(2*Math.PI*(t+u*0.5))*u);}L(pts,4,FD);}
    }
    E(bx0,by,bx1,by+11,species==4?BL:F);E(bx0+4,by+6,bx1-3,by+11,BL);
    if(species==4){E(bx0+8,by-1,bx1-2,by+6,FD);}
    if(PAT==1)for(float x=bx0+5;x<bx1-3;x+=4)R(x,by+1,x,by+3,FD); if(PAT==2){E(bx0+4,by+1,bx0+8,by+4,FD);E(bx0+11,by+2,bx0+14,by+5,FD);}
    leg(bx0+5,by+7,BK[fi]*(hop?0.6f:1),7,legC,sock);leg(bx1-4,by+7,FR[fi]*(hop?0.6f:1),7,legC,sock);
    drawHead(31,by-4); }
  // ---------- son işlemler
  static void outline(Bitmap b){int w=b.getWidth(),h=b.getHeight();int[] px=new int[w*h];b.getPixels(px,0,w,0,0,w,h);int[] o=px.clone();
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){if((px[y*w+x]>>>24)!=0)continue;
      if((x>0&&(px[y*w+x-1]>>>24)!=0)||(x<w-1&&(px[y*w+x+1]>>>24)!=0)||(y>0&&(px[(y-1)*w+x]>>>24)!=0)||(y<h-1&&(px[(y+1)*w+x]>>>24)!=0))o[y*w+x]=OUT;}
    // yarı saydamları temizle
    for(int i=0;i<o.length;i++)if((o[i]>>>24)!=0)o[i]|=0xFF000000; b.setPixels(o,0,w,0,0,w,h);}
  static int[] bbox(Bitmap b){int w=b.getWidth(),h=b.getHeight();int x0=w,y0=h,x1=0,y1=0;for(int y=0;y<h;y++)for(int x=0;x<w;x++)if((b.getPixel(x,y)>>>24)!=0){x0=Math.min(x0,x);y0=Math.min(y0,y);x1=Math.max(x1,x);y1=Math.max(y1,y);}
    if(x1<x0)return new int[]{0,0,w-1,h-1};return new int[]{x0,y0,x1,y1};}
  static boolean isEye(int c){if(c==PUP||c==SHINE||c==EDIT[11]||c==EDIT[12]||c==EDIT[13]||c==EDIT[14])return true;for(int e:EYES)if(c==e)return true;return false;}
  static void findEyes(){ eyes.clear(); eyeMask=new boolean[hw*hh]; int[] l={hw,hh,-1,-1},r={hw,hh,-1,-1};
    for(int y=0;y<hh;y++)for(int x=0;x<hw;x++)if(isEye(head.getPixel(x,y))){eyeMask[y*hw+x]=true;int[] e=x<hw/2?l:r;e[0]=Math.min(e[0],x);e[1]=Math.min(e[1],y);e[2]=Math.max(e[2],x);e[3]=Math.max(e[3],y);}
    if(l[2]>=0)eyes.add(l); if(r[2]>=0)eyes.add(r); }
  static int[] dominant(Bitmap b){Map<Integer,Integer> m=new HashMap<>();for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++){int c=b.getPixel(x,y);if((c>>>24)==0||c==OUT||isEye(c))continue;m.merge(c,1,Integer::sum);}
    int best=0xFF80838C,n=0;for(Map.Entry<Integer,Integer> e:m.entrySet())if(e.getValue()>n){n=e.getValue();best=e.getKey();}return new int[]{best};}
  static int darker(int c){return Color.rgb((int)(Color.red(c)*.8),(int)(Color.green(c)*.8),(int)(Color.blue(c)*.8));}
  static int lighter(int c){return Color.rgb(Math.min(255,(int)(Color.red(c)*1.25+20)),Math.min(255,(int)(Color.green(c)*1.25+20)),Math.min(255,(int)(Color.blue(c)*1.25+20)));}
  static Bitmap decode(String s){ if(s==null||s.length()!=EW*EH)return null; Bitmap b=Bitmap.createBitmap(EW,EH,Bitmap.Config.ARGB_8888); boolean any=false;
    for(int i=0;i<s.length();i++){char ch=s.charAt(i);if(ch=='.')continue;int k=Character.digit(ch,16);if(k<0)continue;b.setPixel(i%EW,i/EW,EDIT[k]);any=true;} return any?b:null; }
  /** şablon: mevcut hayvanın kafası editör paletine en yakın renklerle */
  static String template(Context c){ ensure(c); StringBuilder sb=new StringBuilder(); int ox=(hw-EW)/2,oy=(hh-EH)/2;
    for(int y=0;y<EH;y++)for(int x=0;x<EW;x++){int sx=x+ox,sy=y+oy;int col=(sx>=0&&sy>=0&&sx<hw&&sy<hh)?head.getPixel(sx,sy):0; if((col>>>24)==0){sb.append('.');continue;}
      int bi=0;long bd=Long.MAX_VALUE;for(int k=0;k<EDIT.length;k++){long dr=Color.red(col)-Color.red(EDIT[k]),dg=Color.green(col)-Color.green(EDIT[k]),db=Color.blue(col)-Color.blue(EDIT[k]);long dd=dr*dr+dg*dg+db*db;if(dd<bd){bd=dd;bi=k;}}
      sb.append(Integer.toHexString(bi));} return sb.toString(); }
  // ---------- şeritte/widget'ta kafa çizimi: eye 0 açık,1 kapalı,2 yarı,3 mutlu; mouth 1 açık; look -1/0/1
  static void drawHead(Context ctx,Canvas c,Paint p,float left,float top,float s,int eye,int mouth,int look){ ensure(ctx);
    p.setFilterBitmap(false);boolean aa=p.isAntiAlias();p.setAntiAlias(false); c.drawBitmap(head,null,new RectF(left,top,left+hw*s,top+hh*s),p);
    for(int[] e:eyes){ int x0=e[0],y0=e[1],x1=e[2],y1=e[3],h=y1-y0+1,w=x1-x0+1;
      if(eye!=0||look!=0){ for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++)if(eyeMask[y*hw+x]){int col=eye==2&&y<y0+h/2?furD:eye==0?EYE:fur; if(eye==2&&y>=y0+h/2)continue; px(c,p,left,top,s,x,y,col);} }
      if(eye==1){int yy=y0+Math.max(1,h*2/3);for(int x=x0;x<=x1;x++)px(c,p,left,top,s,x,yy,OUT);}
      else if(eye==3){int yy=y0+h/2;px(c,p,left,top,s,x0,yy+1,OUT);for(int x=x0+1;x<x1;x++)px(c,p,left,top,s,x,yy,OUT);px(c,p,left,top,s,x1,yy+1,OUT);}
      else if(eye==0&&look!=0){int pw=Math.max(1,w/2);int px0=look<0?x0:x1-pw+1;for(int y=y0+1;y<=y1;y++)for(int x=px0;x<px0+pw;x++)if(eyeMask[y*hw+x])px(c,p,left,top,s,x,y,PUP);
        px(c,p,left,top,s,look<0?x1:x0,y0,SHINE);} }
    if(mouth==1&&mouthX>=0){px(c,p,left,top,s,mouthX,mouthY,OUT);px(c,p,left,top,s,mouthX+1,mouthY,OUT);px(c,p,left,top,s,mouthX,mouthY+1,PINK);px(c,p,left,top,s,mouthX+1,mouthY+1,PINK);}
    p.setAntiAlias(aa); }
  static void px(Canvas c,Paint p,float l,float t,float s,int x,int y,int col){p.setColor(col);c.drawRect(l+x*s,t+y*s,l+(x+1)*s,t+(y+1)*s,p);}
}