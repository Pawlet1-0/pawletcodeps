package com.pawlet.islandpet;
import android.graphics.*;import java.util.*;
/** Odanın detaylı çizimi. Birim: 120x60 (duvar 0-40, zemin 40-60). Tuval önceden birim ölçeğine getirilir.
 *  Aynı çizim çizgi film modunda yumuşak, piksel modunda düşük çözünürlükte (kenar yumuşatmasız) çizilir. */
public class RoomArt {
  static final Paint p=new Paint(); static Canvas c; static final Random R=new Random(); static boolean food;
  static final int OL=0xFF241E22;
  static void use(Canvas cv,boolean aa){c=cv;p.setAntiAlias(aa);p.setShader(null);p.setStyle(Paint.Style.FILL);}
  // ---- yardımcılar
  static void rect(float l,float t,float r,float b,int col){p.setShader(null);p.setColor(col);c.drawRect(l,t,r,b,p);}
  static void rr(float l,float t,float r,float b,float rad,int col){p.setShader(null);p.setColor(col);c.drawRoundRect(l,t,r,b,rad,rad,p);}
  static void ov(float l,float t,float r,float b,int col){p.setShader(null);p.setColor(col);c.drawOval(l,t,r,b,p);}
  static void vg(float l,float t,float r,float b,int top,int bot){p.setColor(0xFF000000);p.setShader(new LinearGradient(0,t,0,b,top,bot,Shader.TileMode.CLAMP));c.drawRect(l,t,r,b,p);p.setShader(null);}
  static void hg(float l,float t,float r,float b,int a,int z){p.setColor(0xFF000000);p.setShader(new LinearGradient(l,0,r,0,a,z,Shader.TileMode.CLAMP));c.drawRect(l,t,r,b,p);p.setShader(null);}
  static void vgr(float l,float t,float r,float b,float rad,int top,int bot){p.setColor(0xFF000000);p.setShader(new LinearGradient(0,t,0,b,top,bot,Shader.TileMode.CLAMP));c.drawRoundRect(l,t,r,b,rad,rad,p);p.setShader(null);}
  static void vgo(float l,float t,float r,float b,int top,int bot){p.setColor(0xFF000000);p.setShader(new LinearGradient(0,t,0,b,top,bot,Shader.TileMode.CLAMP));c.drawOval(l,t,r,b,p);p.setShader(null);}
  static void glow(float x,float y,float r,int col){p.setColor(0xFF000000);p.setShader(new RadialGradient(x,y,r,col,col&0x00FFFFFF,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);}
  static void line(float x0,float y0,float x1,float y1,float w,int col){p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(col);c.drawLine(x0,y0,x1,y1,p);p.setStyle(Paint.Style.FILL);}
  static void stroke(RectF r,float rad,float w,int col){p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);p.setColor(col);c.drawRoundRect(r,rad,rad,p);p.setStyle(Paint.Style.FILL);}
  static void poly(int col,float... xy){Path a=new Path();a.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)a.lineTo(xy[i],xy[i+1]);a.close();p.setShader(null);p.setColor(col);c.drawPath(a,p);}
  static void shadow(float cx,float w){p.setColor(0xFF000000);p.setShader(new RadialGradient(cx,41,w/2,0x66000000,0x00000000,Shader.TileMode.CLAMP));c.save();c.scale(1,0.22f,cx,41);c.drawCircle(cx,41,w/2,p);c.restore();p.setShader(null);}
  static int mix(int a,int b,float k){return Color.argb((int)(Color.alpha(a)+(Color.alpha(b)-Color.alpha(a))*k),(int)(Color.red(a)+(Color.red(b)-Color.red(a))*k),(int)(Color.green(a)+(Color.green(b)-Color.green(a))*k),(int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*k));}
  static int sh(int a,float k){return k>=0?mix(a,0xFFFFFFFF,k):mix(a,0xFF000000,-k);}
  // ---- zaman
  static float hour(){Calendar k=Calendar.getInstance();return k.get(Calendar.HOUR_OF_DAY)+k.get(Calendar.MINUTE)/60f;}
  static boolean night(float h){return h<6||h>=20.5f;}
  static int[] sky(float h){ if(h<5.5f||h>=20.5f)return new int[]{0xFF0B1230,0xFF1D2A52}; if(h<7.5f)return new int[]{0xFF4F64A0,0xFFF5B98E}; if(h<17.5f)return new int[]{0xFF5E9BD8,0xFFC4E4F7}; return new int[]{0xFF34407A,0xFFF4875A}; }
  static int tint(float h){ if(night(h))return 0x70060C24; if(h<7.5f)return 0x1CFF9A60; if(h>=17.5f)return 0x2AFF7840; return 0; }
  static int weather(){Calendar k=Calendar.getInstance();int m=k.get(Calendar.MONTH);if(m==11||m<=1)return 2;return (k.get(Calendar.DAY_OF_YEAR)*7)%5==0?1:0;} // 0 açık,1 yağmur,2 kar
  // ---- arka plan (duvar + zemin)
  static void background(int wall,int wpat,int floor,int fpat,float h){
    vg(0,0,120,40,sh(wall,0.10f),sh(wall,-0.12f));
    R.setSeed(7);
    switch(wpat){
      case 1: for(float x=0;x<120;x+=8){rect(x,0,x+3.2f,38,sh(wall,0.06f));rect(x+3.2f,0,x+3.6f,38,sh(wall,-0.05f));} break;
      case 2: for(int y=3,i=0;y<37;y+=5,i++)for(float x=(i%2)*4;x<120;x+=8){ov(x+1.2f,y,x+2.6f,y+1.4f,sh(wall,0.12f));} break;
      case 3: for(int y=0,i=0;y<38;y+=4,i++){for(float x=(i%2)*5-5;x<120;x+=10){rr(x+0.3f,y+0.3f,x+9.7f,y+3.7f,0.6f,sh(wall,(R.nextFloat()-0.5f)*0.12f));}} break;
      case 4: vg(0,22,120,38,sh(wall,-0.18f),sh(wall,-0.28f)); for(float x=0;x<120;x+=6)rect(x,22,x+0.35f,38,sh(wall,-0.36f)); rect(0,21.4f,120,22.4f,sh(wall,0.05f)); break;
      default: for(int i=0;i<160;i++){float x=R.nextFloat()*120,y=R.nextFloat()*37;rect(x,y,x+0.5f,y+0.5f,sh(wall,(R.nextFloat()-0.5f)*0.08f));}
    }
    // tavan gölgesi ve süpürgelik
    vg(0,0,120,5,0x33000000,0x00000000);
    vg(0,37.2f,120,40.2f,0xFFE9E3D8,0xFFB9B2A6); rect(0,37.2f,120,37.6f,0xFFFFFFFF); rect(0,40,120,40.6f,0x55000000);
    // zemin
    int f0=floor; vg(0,40.4f,120,60,sh(f0,-0.15f),sh(f0,0.06f));
    R.setSeed(11);
    switch(fpat){
      case 1: for(int y=0;y<4;y++)for(int x=0;x<20;x++){ if((x+y)%2==0){float yy=40.6f+y*5;rect(x*6,yy,x*6+6,yy+5,0x18FFFFFF);} } for(int y=0;y<4;y++)rect(0,45.6f+y*5,120,45.8f+y*5,0x22000000); break;
      case 2: for(int i=0;i<500;i++){float x=R.nextFloat()*120,y=40.6f+R.nextFloat()*19.4f;rect(x,y,x+0.4f,y+0.4f,R.nextBoolean()?0x14FFFFFF:0x16000000);} break;
      default: for(int row=0;row<5;row++){ float y=40.6f+row*4; float off=(row%2)*9; for(float x=-18+off;x<120;x+=18){ int col=sh(f0,(R.nextFloat()-0.5f)*0.14f); rect(x,y,x+18,y+4,col);
            for(int g=0;g<2;g++){float gy=y+1+R.nextFloat()*2.4f;rect(x+2+R.nextFloat()*6,gy,x+8+R.nextFloat()*8,gy+0.25f,sh(col,-0.12f));}
            rect(x+17.7f,y,x+18,y+4,0x44000000); } rect(0,y+3.8f,120,y+4,0x33000000); }
    }
    vg(0,40.4f,120,43.5f,0x55000000,0x00000000); // duvar dibi gölgesi
  }
  /** pencereden düşen ışık */
  static void windowLight(float wx,float h){ if(night(h)){p.setColor(0x123C5AAA);} else p.setColor(h>=17.5f||h<7.5f?0x22FFB070:0x1EFFF4D0);
    Path a=new Path(); a.moveTo(wx+1,26.5f);a.lineTo(wx+23,26.5f);a.lineTo(wx+33,56);a.lineTo(wx+9,56);a.close(); p.setShader(null); c.drawPath(a,p); }
  static void tintAll(float h){int t=tint(h);if(t!=0){p.setShader(null);p.setColor(t);c.drawRect(0,0,120,60,p);}}
  // ---- eşyalar (durağan kısım)
  static void item(String id,float x,float h){ boolean n=night(h);
    switch(id){
      case "window":{ int[] s=sky(h); vg(x+1.5f,6,x+22.5f,24.5f,s[0],s[1]);
        if(n){ R.setSeed(3);for(int i=0;i<14;i++){float sx=x+2+R.nextFloat()*20,sy=7+R.nextFloat()*12;rect(sx,sy,sx+0.45f,sy+0.45f,0xCCFFFFFF);} ov(x+15,8.5f,x+19.5f,13,0xFFF0EBD8); ov(x+16.4f,8,x+20.4f,12.4f,s[0]); }
        else { float sy=h<7.5f||h>=17.5f?18:9; glow(x+17,sy+2,6,0x66FFF0C0); ov(x+15,sy,x+19,sy+4,0xFFFFE9A8); }
        // uzak tepeler / şehir
        poly(n?0xFF141A33:0xFF7FA58A, x+1.5f,24.5f, x+1.5f,20, x+6,17.5f, x+11,19.5f, x+16,16.5f, x+22.5f,19, x+22.5f,24.5f);
        poly(n?0xFF0F1428:0xFF5F8A6E, x+1.5f,24.5f, x+1.5f,22, x+8,20.5f, x+14,22.5f, x+22.5f,21, x+22.5f,24.5f);
        if(n){R.setSeed(5);for(int i=0;i<5;i++){float wx=x+3+i*4;rect(wx,21.5f,wx+0.6f,22.2f,0xFFF2D49A);}}
        // çerçeve
        p.setColor(0xFFF1ECE4);RectF fr=new RectF(x+0.8f,5.3f,x+23.2f,25.2f);stroke(fr,0.4f,1.4f,0xFFEDE7DD);
        rect(x+11.5f,6,x+12.5f,24.5f,0xFFE5DED2);rect(x+1.5f,14.6f,x+22.5f,15.5f,0xFFE5DED2);
        rect(x+0.1f,4.6f,x+23.9f,5.4f,0xFFD8D0C2);
        vgr(x-1.2f,24.6f,x+25.2f,26.6f,0.4f,0xFFF4EFE8,0xFFC7BFB2); rect(x-1.2f,26.4f,x+25.2f,26.9f,0x33000000);
        // perdeler
        for(int si=0;si<2;si++){ float cx=si==0?x-2:x+20; for(int k=0;k<3;k++){float sx=cx+k*1.6f; vg(sx,3,sx+1.6f,27.5f,k%2==0?0xFFB7646E:0xFF9C4F5A,k%2==0?0xFF8E4652:0xFF7A3C47);} }
        rect(x-3,2.6f,x+27,3.4f,0xFF6B4A3A); ov(x-3.6f,2.3f,x-2.2f,3.7f,0xFF8A6A50); ov(x+26.2f,2.3f,x+27.6f,3.7f,0xFF8A6A50); break; }
      case "clock":{ ov(x-0.6f,5.4f,x+8.6f,14.6f,0xFF5A3E2E); vgo(x,6,x+8,14,0xFF7A5640,0xFF4E3526); ov(x+0.9f,6.9f,x+7.1f,13.1f,0xFFF3EEE2);
        for(int i=0;i<12;i++){double a=i/12.0*Math.PI*2;float r1=2.6f,r2=i%3==0?2.0f:2.3f;line(x+4+(float)Math.sin(a)*r1,10-(float)Math.cos(a)*r1,x+4+(float)Math.sin(a)*r2,10-(float)Math.cos(a)*r2,0.25f,0xFF3A3236);} break; }
      case "shelf":{ shadowWall(x,20.6f,20); vgr(x,19,x+20,20.8f,0.3f,0xFF9A6E4E,0xFF6B4A33); rect(x+2,20.8f,x+3,22.3f,0xFF5A3E2C); rect(x+17,20.8f,x+18,22.3f,0xFF5A3E2C);
        int[] bc={0xFF8C4A4A,0xFF3E6A8C,0xFFC9A45C,0xFF5E8C5A,0xFF7A5A8C}; float bx=x+1;
        for(int i=0;i<5;i++){float bh=5+(i*7%3),bw=1.5f+(i%2)*0.5f; vg(bx,19-bh,bx+bw,19,sh(bc[i],0.12f),sh(bc[i],-0.15f)); rect(bx,19-bh+1,bx+bw,19-bh+1.4f,0x66FFFFFF); bx+=bw+0.25f;}
        c.save();c.rotate(-14,bx+1,19);vg(bx,14.5f,bx+1.6f,19,0xFF4E7A9A,0xFF34566E);c.restore();
        vgr(x+13.5f,15.5f,x+18,19,0.6f,0xFFC67B55,0xFF8E4E34); rect(x+13.2f,15.2f,x+18.3f,16.2f,0xFFD48A62);
        for(int i=0;i<5;i++){float lx=x+14+i*0.9f;ov(lx-1,11.5f+(i%2)*1.2f,lx+1.2f,15.8f,i%2==0?0xFF5E9B5E:0xFF4A8350);} break; }
      case "art":{ shadowWall(x,20.5f,14); vgr(x-0.4f,6.6f,x+14.4f,20.4f,0.5f,0xFFC9A45C,0xFF8C6A30); int[] s=sky(12); vg(x+1,7.6f,x+13,19.4f,0xFFF2C79A,0xFF8EC2E0);
        poly(0xFF6E8CA8,x+1,15,x+4.5f,10,x+7,13,x+9.5f,9.5f,x+13,14,x+13,15); poly(0xFFEFF3F7,x+4.5f,10,x+3.6f,11.3f,x+5.4f,11.3f);
        vg(x+1,15,x+13,19.4f,0xFF5E8EAE,0xFF3E6A8C); rect(x+3,16.2f,x+7,16.5f,0x55FFFFFF); rect(x+8,17.4f,x+11,17.7f,0x44FFFFFF); ov(x+9.6f,8.4f,x+11.6f,10.4f,0xFFFFE9A8); break; }
      case "tv":{ shadow(x+10,22); vgr(x+2,32.5f,x+18,41,0.6f,0xFF7A5640,0xFF4E3526); rect(x+3,36.2f,x+17,36.6f,0x55000000); rect(x+4,40.6f,x+5.5f,41.4f,0xFF2E2620); rect(x+14.5f,40.6f,x+16,41.4f,0xFF2E2620);
        ov(x+8.5f,34,x+11.5f,35.4f,0xFF3A2E28); vgr(x-0.3f,18.4f,x+20.3f,32.4f,1.2f,0xFF2C2C33,0xFF15151A); rr(x+1,19.6f,x+19,31.2f,0.8f,0xFF0A0A0C);
        line(x+6,18.4f,x+4,15,0.3f,0xFF55555E); line(x+14,18.4f,x+16,15,0.3f,0xFF55555E); break; }
      case "rug":{ vgo(x,44.2f,x+42,56.2f,0xFF6E3E4A,0xFF4E2A36); ov(x+2,45.4f,x+40,55,0xFF8A5462); ov(x+4.5f,46.3f,x+37.5f,54.1f,0xFF6E3E4A);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(0.4f);p.setColor(0xFFD9B06A);c.drawOval(x+7,47.2f,x+35,53.2f,p);p.setStyle(Paint.Style.FILL);
        ov(x+17,48.8f,x+25,51.6f,0xFFD9B06A); ov(x+18.5f,49.4f,x+23.5f,51,0xFF8A5462);
        for(float fx=x+1;fx<x+41;fx+=1.3f){float k=(fx-x-21)/21f,yy=(float)Math.sqrt(Math.max(0,1-k*k));line(fx,50.2f+yy*6,fx,50.9f+yy*6,0.3f,0xFFE5D2B0);} break; }
      case "plant":{ shadow(x+4,10); vgr(x+0.8f,33,x+7.2f,41,0.8f,0xFFD38556,0xFF9A5233); rect(x+0.3f,32.3f,x+7.7f,34,0xFFDE9566); rect(x+0.3f,33.6f,x+7.7f,34,0x33000000); rect(x+1.5f,34.5f,x+2.2f,40,0x22FFFFFF); break; }
      case "cushion":{ shadow(x+7,15); vgr(x,35.6f,x+14,41.2f,2.4f,0xFF9E7CB4,0xFF5E4278); vgr(x+0.8f,35.8f,x+13.2f,38.6f,2f,0x55FFFFFF,0x00FFFFFF);
        ov(x+3.2f,37.6f,x+4.2f,38.6f,0xFF4E3466); ov(x+9.8f,37.6f,x+10.8f,38.6f,0xFF4E3466); break; }
      case "lamp":{ shadow(x+4,9); vgr(x+1,39.6f,x+7,41.2f,0.6f,0xFF5A5A62,0xFF2E2E34); hg(x+3.6f,15,x+4.4f,39.6f,0xFF8A8A93,0xFF3A3A42);
        Path s=new Path();s.moveTo(x+1.4f,8.5f);s.lineTo(x+6.6f,8.5f);s.lineTo(x+8.3f,15.2f);s.lineTo(x-0.3f,15.2f);s.close(); p.setColor(0xFF000000);p.setShader(new LinearGradient(x,0,x+8,0,n?0xFFFFE6B0:0xFFE8D6B8,n?0xFFF2C879:0xFFB8A27E,Shader.TileMode.CLAMP));c.drawPath(s,p);p.setShader(null);
        rect(x-0.3f,14.8f,x+8.3f,15.3f,0x33000000); break; }
      case "tree":{ shadow(x+8,18); vgr(x-0.5f,38.2f,x+16.5f,41.3f,0.8f,0xFFB7A68C,0xFF8A7A66);
        for(float[] pp:new float[][]{{x+3,22,x+5.6f,38.2f},{x+11,30,x+13.6f,38.2f}}){hg(pp[0],pp[1],pp[2],pp[3],0xFFD9C49A,0xFFA8946C);for(float y=pp[1]+0.6f;y<pp[3];y+=1.1f)line(pp[0],y,pp[2],y+0.5f,0.25f,0x55705A3A);}
        vgr(x-0.5f,19.6f,x+9.5f,22.6f,0.8f,0xFFB7A68C,0xFF8A7A66); vgr(x+7.5f,27.6f,x+16.5f,30.6f,0.8f,0xFFB7A68C,0xFF8A7A66);
        vgr(x+0.5f,13.6f,x+8.5f,20,1.2f,0xFFB7A68C,0xFF8A7A66); ov(x+2,15.4f,x+7,20.4f,0xFF3A3028); break; }
      case "aqua":{ shadow(x+9,20); vgr(x+0.6f,33.8f,x+17.4f,41.2f,0.6f,0xFF6B4A36,0xFF3E2A1E); rect(x+1.2f,36.8f,x+16.8f,37.1f,0x44000000);
        rr(x-0.3f,20.4f,x+18.3f,34.2f,0.6f,0xFF9AB2C2); vg(x+0.4f,21.6f,x+17.6f,33.6f,0xFF4E8FB8,0xFF1E4E6E);
        R.setSeed(9);for(int i=0;i<40;i++){float gx=x+0.4f+R.nextFloat()*17.2f;ov(gx,32.2f+R.nextFloat()*1.2f,gx+0.7f,32.9f+R.nextFloat()*1.2f,R.nextBoolean()?0xFFD8C49A:0xFFB89E76);}
        for(int i=0;i<3;i++){float px=x+2.5f+i*0.9f;line(px,32.5f,px+(i-1)*0.8f,25.5f+i,0.7f,i%2==0?0xFF4E9B5E:0xFF3E7F4C);}
        ov(x+12,30.5f,x+15.5f,33,0xFF8E8A84); rect(x+0.4f,21.6f,x+17.6f,22.2f,0x66C9E8F8); rect(x-0.6f,19.8f,x+18.6f,20.6f,0xFF2E2E34); break; }
      case "house":{ shadow(x+12,32); vgr(x,23,x+24,40.8f,0.6f,0xFFB58A62,0xFF8A6244); for(float y=25.5f;y<40;y+=2.6f){rect(x,y,x+24,y+0.3f,0x33000000);rect(x,y+0.3f,x+24,y+0.6f,0x22FFFFFF);}
        Path roof=new Path();roof.moveTo(x-3,23.6f);roof.lineTo(x+12,11.6f);roof.lineTo(x+27,23.6f);roof.close(); p.setColor(0xFF000000);p.setShader(new LinearGradient(0,11.6f,0,23.6f,0xFFB4524C,0xFF7E3430,Shader.TileMode.CLAMP));c.drawPath(roof,p);p.setShader(null);
        for(int r=0;r<4;r++){float yy=14.5f+r*2.4f;float hw=(yy-11.6f)*1.25f;for(float sx=x+12-hw;sx<x+12+hw;sx+=2.2f)ov(sx,yy,sx+2.4f,yy+2,0x22000000);}
        line(x-3,23.6f,x+12,11.6f,0.6f,0xFF5E2420); line(x+27,23.6f,x+12,11.6f,0.6f,0xFF5E2420);
        p.setColor(0xFF000000);p.setShader(new RadialGradient(x+12,40,8,0xFF050507,0xFF26201C,Shader.TileMode.CLAMP));c.drawRoundRect(x+6.5f,28,x+17.5f,40.8f,5.5f,5.5f,p);p.setShader(null);
        vgr(x+7.2f,37.6f,x+16.8f,40.6f,1.2f,0xFF7A6EA8,0xFF4E4478);
        rr(x+8.6f,24.4f,x+15.4f,26.6f,0.5f,0xFFE8C77A); rect(x+9.6f,25.2f,x+14.4f,25.6f,0xFF8A6A30); break; }
      case "bowl":{ shadow(x+5,12); Path b=new Path();b.moveTo(x-0.3f,37);b.lineTo(x+10.3f,37);b.lineTo(x+9,40.8f);b.lineTo(x+1,40.8f);b.close(); p.setColor(0xFF000000);p.setShader(new LinearGradient(x,0,x+10,0,0xFFC4CDD6,0xFF6E7A86,Shader.TileMode.CLAMP));c.drawPath(b,p);p.setShader(null);
        ov(x-0.3f,36.3f,x+10.3f,37.8f,0xFF8E9AA6); rect(x+1.6f,38.2f,x+2.4f,40,0x66FFFFFF); ov(x+1,36.6f,x+9,37.6f,0xFF4A525C); break; }
      case "water":{ shadow(x+3.5f,8); vgr(x,37.6f,x+7,40.8f,1,0xFF5A8AC0,0xFF2E5A8C); ov(x+0.4f,37,x+6.6f,38.4f,0xFF9ED0EE); rect(x+1.2f,37.4f,x+3,37.7f,0xCCFFFFFF); break; }
      case "fire":{ shadow(x+11,26); vgr(x,19.5f,x+22,41,0.4f,0xFFB8A496,0xFF7E6A5E); R.setSeed(4); for(int y=0;y<5;y++)for(float bx=x+(y%2)*2.2f;bx<x+22;bx+=4.4f)rr(bx+0.2f,20.6f+y*4,bx+4.2f,24.2f+y*4,0.3f,sh(0xFFA08070,(R.nextFloat()-0.5f)*0.2f));
        vgr(x-1.2f,17.8f,x+23.2f,20.2f,0.5f,0xFF8A6A50,0xFF5A4232); rr(x+5,26,x+17,41,3,0xFF140E0C); vg(x+5.5f,34,x+16.5f,41,0x00000000,0x66000000);
        rr(x+6.5f,38.6f,x+15.5f,40.2f,0.6f,0xFF5A3A26); c.save();c.rotate(-8,x+11,39);rr(x+7,37.4f,x+15,38.8f,0.6f,0xFF6E4A30);c.restore(); break; }
      case "books":{ shadow(x+7,16); vgr(x,11.5f,x+14,41.2f,0.4f,0xFF7A5640,0xFF4E3526); rect(x+0.8f,12.3f,x+13.2f,40.4f,0xFF2E2018);
        int[] bc={0xFF8C4A4A,0xFF3E6A8C,0xFFC9A45C,0xFF5E8C5A,0xFF7A5A8C,0xFFB86E4A,0xFFE0D6C0}; R.setSeed(2);
        for(int s=0;s<4;s++){float sy=12.3f+s*7.1f, bot=sy+6.6f; float bx=x+1; while(bx<x+12.4f){float bw=0.9f+R.nextFloat()*0.8f,bh=4+R.nextFloat()*2.2f;int col=bc[R.nextInt(bc.length)];if(bx+bw>x+13.2f)break;
            vg(bx,bot-bh,bx+bw,bot,sh(col,0.1f),sh(col,-0.2f));rect(bx,bot-bh+0.6f,bx+bw,bot-bh+0.9f,0x55FFFFFF);bx+=bw+0.1f;} rect(x+0.8f,bot,x+13.2f,bot+0.5f,0xFF6B4A33);} break; }
      case "mouse": break; // hareketli, RoomView çizer
    } }
  static void shadowWall(float x,float y,float w){p.setColor(0xFF000000);p.setShader(new LinearGradient(0,y,0,y+2.5f,0x44000000,0x00000000,Shader.TileMode.CLAMP));c.drawRect(x+0.5f,y,x+w-0.5f,y+2.5f,p);p.setShader(null);}
  // ---- eşyaların hareketli kısımları (her karede)
  static void anim(String id,float x,float t,float h){ boolean n=night(h);
    switch(id){
      case "window":{ c.save(); c.clipRect(x+1.5f,6,x+22.5f,24.5f);
        if(!n)for(int i=0;i<2;i++){float cx=x+((t*0.6f+i*13)%30)-4,cy=9+i*4;ov(cx,cy,cx+5,cy+1.8f,0xCCFFFFFF);ov(cx+1.2f,cy-0.9f,cx+3.8f,cy+1.2f,0xCCFFFFFF);}
        else {float tw=(float)Math.sin(t*2)*0.5f+0.5f;rect(x+5,9,x+5.5f,9.5f,mix(0x44FFFFFF,0xFFFFFFFF,tw));}
        int w=weather(); if(w==2){R.setSeed(1);for(int i=0;i<26;i++){float sp=2+R.nextFloat()*2,sx=x+1.5f+((R.nextFloat()*21+(float)Math.sin(t+i)*1.2f)%21),sy=6+((R.nextFloat()*18.5f+t*sp)%18.5f);ov(sx,sy,sx+0.6f,sy+0.6f,0xEEFFFFFF);}}
        else if(w==1){R.setSeed(1);for(int i=0;i<30;i++){float sx=x+1.5f+R.nextFloat()*21,sy=6+((R.nextFloat()*18.5f+t*22)%18.5f);line(sx,sy,sx-0.4f,sy+1.6f,0.2f,0x99C8DDF0);}}
        c.restore(); rect(x+1.5f,6,x+5,24.5f,0x10FFFFFF); break; }
      case "clock":{ Calendar k=Calendar.getInstance();double mi=(k.get(Calendar.MINUTE)+k.get(Calendar.SECOND)/60.0)/60*Math.PI*2,hr=(k.get(Calendar.HOUR)+k.get(Calendar.MINUTE)/60.0)/12*Math.PI*2,se=k.get(Calendar.SECOND)/60.0*Math.PI*2;
        line(x+4,10,x+4+(float)Math.sin(hr)*1.6f,10-(float)Math.cos(hr)*1.6f,0.5f,0xFF2A2428); line(x+4,10,x+4+(float)Math.sin(mi)*2.4f,10-(float)Math.cos(mi)*2.4f,0.35f,0xFF2A2428);
        line(x+4,10,x+4+(float)Math.sin(se)*2.5f,10-(float)Math.cos(se)*2.5f,0.15f,0xFFC0504D); ov(x+3.6f,9.6f,x+4.4f,10.4f,0xFF2A2428);
        float sw=(float)Math.sin(t*Math.PI)*14; c.save();c.rotate(sw,x+4,14.4f);line(x+4,14.4f,x+4,18.5f,0.3f,0xFF8A6A40);ov(x+3,18,x+5,20,0xFFD9B06A);c.restore(); break; }
      case "tv":{ int[][] sc={{0xFF5EA0D8,0xFF8ED07A},{0xFFF2A65A,0xFFE8607A},{0xFF7A6ED8,0xFF5EC8C8}}; int k=(int)(t/5)%3; c.save();c.clipRect(x+1,19.6f,x+19,31.2f);
        vg(x+1,19.6f,x+19,31.2f,sc[k][0],sc[k][1]); float bx=x+2+((t*5)%18); ov(bx,24,bx+3.5f,27.5f,0xFFFFFFFF); ov(bx+0.8f,25,bx+1.6f,25.8f,0xFF222222); ov(bx+2,25,bx+2.8f,25.8f,0xFF222222);
        for(float y=19.6f;y<31.2f;y+=0.8f)rect(x+1,y,x+19,y+0.25f,0x14000000); rect(x+1,19.6f,x+8,31.2f,0x14FFFFFF); c.restore(); glow(x+10,25,14,n?0x445EA0D8:0x18FFFFFF); break; }
      case "plant":{ float sw=(float)Math.sin(t*1.1f)*0.6f; int[] lc={0xFF4E8F54,0xFF3F7A48,0xFF5EA060};
        float[][] L={{4,32,-3,24},{4,32,0,22.5f},{4,32,3,23.5f},{4,32,6,26},{4,32,-1.5f,27},{4,32,8,29}};
        for(int i=0;i<L.length;i++){float tx=x+L[i][2]+sw*(1+i*0.2f),ty=L[i][3]; line(x+L[i][0],L[i][1],tx,ty+1.5f,0.35f,0xFF3A6A3E); c.save();c.rotate((tx-x-4)*6,tx,ty+1.5f);vgo(tx-1.6f,ty-1.2f,tx+1.6f,ty+2.8f,lc[i%3],sh(lc[i%3],-0.25f));line(tx,ty-0.8f,tx,ty+2.4f,0.15f,0x55FFFFFF);c.restore();} break; }
      case "bowl":{ if(food){R.setSeed(8);for(int i=0;i<9;i++){float bx=x+1.6f+R.nextFloat()*6.4f;ov(bx,35.9f+R.nextFloat()*0.9f,bx+1.1f,36.9f+R.nextFloat()*0.9f,i%2==0?0xFFB8743E:0xFF9A5A2E);}} break; }
      case "lamp":{ if(n)glow(x+4,14,22,0x66FFD9A0); break; }
      case "fire":{ glow(x+11,34,n?20:10,n?0x88FF9A40:0x44FF9A40); c.save();c.clipRect(x+5,26,x+17,39);
        for(int i=0;i<5;i++){float fx=x+7+i*2,ph=t*8+i*1.7f,fh=5+(float)Math.sin(ph)*1.5f+(i==2?2.5f:0);
          Path f=new Path();f.moveTo(fx-1.6f,39);f.quadTo(fx-1.8f,39-fh*0.6f,fx+(float)Math.sin(ph*0.7f)*0.6f,39-fh);f.quadTo(fx+1.8f,39-fh*0.6f,fx+1.6f,39);f.close();
          p.setColor(0xFF000000);p.setShader(new LinearGradient(0,39-fh,0,39,0xFFFFE07A,0xFFE8602A,Shader.TileMode.CLAMP));c.drawPath(f,p);p.setShader(null);}
        c.restore(); break; }
      case "aqua":{ c.save();c.clipRect(x+0.4f,21.6f,x+17.6f,33.6f);
        for(int i=0;i<6;i++){float lx=x+((t*1.5f+i*3.1f)%20)-1;poly(0x10FFFFFF,lx,21.6f,lx+1.4f,21.6f,lx+3,33.6f,lx+1.6f,33.6f);}
        for(int i=0;i<3;i++){float ph=(t*(0.16f+i*0.05f)+i*0.33f)%2f;boolean back=ph>1;float fx=x+2+(back?2-ph:ph)*12.5f,fy=24+i*2.6f+(float)Math.sin(t*1.7f+i)*0.6f;int col=i==0?0xFFF09A3E:i==1?0xFFE9D28A:0xFFE86A6A;
          c.save(); if(back)c.scale(-1,1,fx+1.2f,0); vgo(fx,fy,fx+2.6f,fy+1.5f,sh(col,0.2f),sh(col,-0.2f)); poly(col,fx,fy+0.75f,fx-1.1f,fy,fx-1.1f,fy+1.5f); ov(fx+1.8f,fy+0.4f,fx+2.2f,fy+0.8f,0xFF111111); c.restore();}
        for(int i=0;i<4;i++){float by=33-((t*3.5f+i*2.9f)%11.5f);ov(x+13.4f+(i%2)*0.9f,by,x+14+(i%2)*0.9f,by+0.6f,0xAAE0F4FF);}
        c.restore(); rect(x+0.4f,21.6f,x+3,33.6f,0x14FFFFFF); break; }
      case "tree":{ float sw=(float)Math.sin(t*2.6f)*10; c.save();c.rotate(sw,x+15,30.6f);line(x+15,30.6f,x+15,34,0.25f,0xFFE5DDD0);ov(x+14,33.6f,x+16,35.6f,0xFFE06A7A);c.restore(); break; }
    } }
  /** oyuncak fare */
  static void mouse(float x,float t,boolean run,boolean left){ c.save(); if(left)c.scale(-1,1,x,0); float b=run?(float)Math.abs(Math.sin(t*20))*0.4f:0;
    shadow(x,5); line(x-2.2f,40.2f,x-4.2f,39.2f+(float)Math.sin(t*10)*0.6f,0.25f,0xFFD69696); vgo(x-2.4f,37.8f-b,x+2.2f,40.8f-b,0xFFB7B9C2,0xFF7E818C); ov(x+0.4f,37.2f-b,x+1.8f,38.6f-b,0xFFE8A6A8); ov(x+1.6f,38.8f-b,x+2.1f,39.3f-b,0xFF222222); ov(x+2,39.4f-b,x+2.6f,40-b,0xFFE07A80); c.restore(); }
}
