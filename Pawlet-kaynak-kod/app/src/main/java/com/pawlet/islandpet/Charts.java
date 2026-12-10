package com.pawlet.islandpet;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Basit, yumuşak sütun grafiği (kullanım istatistikleri) */
class BarChart extends View { final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); float[] v=new float[0]; String[] lab=new String[0]; int hi=-1; float grow;
  BarChart(Context c){super(c);}
  void set(float[] v,String[] lab,int hi){this.v=v;this.lab=lab;this.hi=hi;grow=0;invalidate();}
  @Override protected void onDraw(Canvas c){ float W=getWidth(),H=getHeight(),d=Ui.D,bot=H-22*d,top=8*d; float max=1; for(float x:v)max=Math.max(max,x); grow=Math.min(1,grow+0.06f);
    p.setColor(0x22A8723E); for(int i=0;i<=3;i++){float y=bot-(bot-top)*i/3f;c.drawRect(0,y,W,y+d,p);}
    int n=Math.max(1,v.length); float slot=W/n, bw=Math.min(slot*0.62f,26*d);
    for(int i=0;i<v.length;i++){ float x=slot*i+slot/2, h=(bot-top)*v[i]/max*(1-(float)Math.pow(1-grow,3));
      p.setShader(new LinearGradient(0,bot-h,0,bot,i==hi?0xFF9C7CF0:0xFFB9A4F0,i==hi?0xFF6B4CC8:0xFF8C74D8,Shader.TileMode.CLAMP)); c.drawRoundRect(x-bw/2,bot-Math.max(h,3*d),x+bw/2,bot,6*d,6*d,p); p.setShader(null);
      if(lab.length>i&&lab[i]!=null&&(n<=7||i%5==0||i==n-1)){p.setColor(i==hi?Ui.TEXT:Ui.SUB);p.setTextSize(11.5f*d);p.setTextAlign(Paint.Align.CENTER);c.drawText(lab[i],x,H-5*d,p);p.setTextAlign(Paint.Align.LEFT);} }
    if(grow<1)postInvalidateOnAnimation(); } }
/** Mini oyun kartının resmi */
class GameTile extends View { final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final int g; Bitmap head; final long t0=System.currentTimeMillis();
  GameTile(Context c,int g){super(c);this.g=g;head=Pet.icon(c,Pet.species(c));}
  @Override protected void onDraw(Canvas c){ float W=getWidth(),H=getHeight(),d=Ui.D,t=(System.currentTimeMillis()-t0)/1000f; int[][] sky={{0xFF9FD3F2,0xFFDDF1FB},{0xFFB8C8F5,0xFFF3E6FF},{0xFF7FA2E0,0xFFB9CFF5},{0xFFA8DDB5,0xFFE8F7DA}};
    Path clip=new Path();clip.addRoundRect(0,0,W,H,18*d,18*d,Path.Direction.CW);c.save();c.clipPath(clip);
    p.setShader(new LinearGradient(0,0,0,H,sky[g][0],sky[g][1],Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);
    if(g!=2){p.setColor(0xFF8BC77A);c.drawOval(-W*0.2f,H*0.72f,W*1.2f,H*1.3f,p);}
    float s=H*0.5f; switch(g){
      case 0: IslandArt.ball(c,p,W*0.72f,H*0.3f+(float)Math.abs(Math.sin(t*3))*H*0.08f,H*0.12f,t*200); IslandArt.coin(c,p,W*0.3f,H*0.22f,H*0.07f,(float)Math.abs(Math.cos(t*3))); break;
      case 1: { int[] cols={0xFFE57373,0xFF64B5F6,0xFFFFB74D,0xFF81C784}; for(int i=0;i<4;i++){float x=W*(0.15f+i*0.23f),y=H*(0.3f+(i%2)*0.12f)+(float)Math.sin(t*2+i)*H*0.04f; p.setColor(cols[i]); c.drawOval(x-H*0.08f,y-H*0.1f,x+H*0.08f,y+H*0.1f,p);} break; }
      case 2: for(int i=0;i<2;i++){c.save();c.rotate(i==0?-12:12,W*(0.32f+i*0.36f),H*0.45f);p.setColor(0xFFFFF8EC);c.drawRoundRect(W*(0.2f+i*0.36f),H*0.18f,W*(0.44f+i*0.36f),H*0.72f,8*d,8*d,p);p.setColor(0xFF7C5CD8);IslandArt.heart(c,p,W*(0.32f+i*0.36f),H*0.42f,H*0.08f);c.restore();} break;
      case 3: p.setColor(0xFF8A5A36);c.drawRoundRect(W*0.62f,H*0.55f,W*0.74f,H*0.82f,6*d,6*d,p); break; }
    if(head!=null&&g!=2){float hx=g==3?W*0.3f:W*0.5f,hy=H*0.62f-(g==3?(float)Math.abs(Math.sin(t*3))*H*0.15f:0);c.drawBitmap(head,null,new RectF(hx-s/2,hy-s/2,hx+s/2,hy+s/2),null);}
    c.restore(); postInvalidateDelayed(50); } }
