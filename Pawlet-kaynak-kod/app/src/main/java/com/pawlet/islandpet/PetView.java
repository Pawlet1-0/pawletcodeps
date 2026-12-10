package com.pawlet.islandpet;
import android.content.*;import android.graphics.*;import android.view.View;
/** Kameranın yanındaki ada: hayvan + durum yazısı. Akıllı Ada olayında yaylı bir animasyonla genişler. */
public class PetView extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final long t0=System.currentTimeMillis();
  /** kapalı adanın boyu ve merkezi (görünüm içinde). 0 ise görünümün tamamı adadır ve genişlemez */
  float cw,ch,ccx; Runnable onCollapsed; boolean screenOn=true; long screenAt;
  float forceAt=-99; int forceAnim=-1; int[] acts={0,1,2,3,4}; long actsAt; int actsSp=-1;
  public PetView(Context c){super(c);}
  void geometry(float w,float h,float cx){cw=w;ch=h;ccx=cx;invalidate();}
  float sec(){return (System.currentTimeMillis()-t0)/1000f;}
  public void poke(){Mood.happyUntil=System.currentTimeMillis()+3000;Needs.pet(getContext());play(2);}
  /** bir animasyonu hemen oynat (önizleme) */
  void play(int anim){forceAnim=anim;forceAt=sec();invalidate();}
  static float ease(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
  static float cl(float x){return Math.max(0,Math.min(1,x));}
  static float lerp(float a,float b,float k){return a+(b-a)*k;}
  float spring(float x,int in){ if(in==0){float q=cl(x/0.35f);return 1-(1-q)*(1-q)*(1-q);} double z=in==1?0.5:0.3, w=15; return (float)(1-Math.exp(-z*w*x)*Math.cos(w*Math.sqrt(1-z*z)*x)); }
  @Override protected void onDraw(Canvas c){ try{ draw2(c);}catch(Throwable e){Crash.log(getContext(),"çizim",e);postInvalidateDelayed(500);} }
  void draw2(Canvas c){ Context ctx=getContext(); float VW=getWidth(),VH=getHeight(); if(VW<=0)return; float t=sec(); long now=System.currentTimeMillis();
    if(now-screenAt>1000){screenAt=now;try{screenOn=((android.os.PowerManager)ctx.getSystemService(Context.POWER_SERVICE)).isInteractive();}catch(Throwable e){}}
    boolean expandable=cw>0; float CW=expandable?cw:VW, CH=expandable?ch:VH, CX=expandable?ccx:VW/2;
    Island.Ev ev=expandable?Island.cur:null; float e=0;
    if(ev!=null){ float el=(now-ev.start)/1000f, total=ev.dur/1000f; int in=Island.intensity(ctx);
      if(el<total)e=spring(el,in); else { float q=(el-total)/0.32f; e=1-ease(q); if(q>=1){ if(Island.cur==ev)Island.cur=null; ev=null; e=0; if(onCollapsed!=null)post(onCollapsed);} } }
    if(ev==null||e<=0.002f){ int frame=drawPill(c,CX-CW/2,0,CW,CH,t,1f); postInvalidateDelayed(screenOn?frame:1000); return; }
    // genişleyen ada: yaylı, esneyerek büyür / küçülür
    float k=cl(e); float w=Math.min(VW,lerp(CW,VW,e)), h=Math.min(VH,lerp(CH,VH,e)); float cx=lerp(CX,VW/2,k); float l=Math.max(0,Math.min(VW-w,cx-w/2));
    float r=Math.min(h/2,lerp(CH/2,VH*0.42f,k)); p.setColor(0xFF000000); c.drawRoundRect(l,0,l+w,h,r,r,p);
    if(e<0.35f){ int sc=c.save(); Path clip=new Path(); clip.addRoundRect(l,0,l+w,h,r,r,Path.Direction.CW); c.clipPath(clip); drawPill(c,cx-CW/2,(h-CH)/2,CW,CH,t,1-e/0.35f); c.restoreToCount(sc); }
    IslandArt.expanded(ctx,c,p,l,0,w,h,ev,t,cl((e-0.45f)/0.4f));
    postInvalidateOnAnimation(); }

  // ---------------- kapalı ada ----------------
  float bx,jump,rot,tilt,face,walk,dx,dy,pivot; int eye,mouth,look; boolean body,hide,lie; String say;
  /** kapalı adayı çizer; bir sonraki kare için ms döner */
  int drawPill(Canvas c,float L0,float T0,float W,float H,float t,float alpha){ Context ctx=getContext(); int st=Mood.get(ctx);
    int sc=alpha<1?c.saveLayerAlpha(L0,T0,L0+W,T0+H,(int)(255*alpha)):c.save(); c.translate(L0,T0);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF000000);c.drawRoundRect(0,0,W,H,H/2,H/2,p);
    int sp=Pet.species(ctx); boolean pix=Pet.pixel(ctx);
    float sz=H*0.94f, px=H/26f, r=sz*0.4f, cx=Math.max(H*0.7f,r+H*0.25f), cy=H/2;
    boolean sl=Mood.asleep(st);
    body=false;hide=false;lie=false;bx=cx;jump=0;rot=0;tilt=0;face=0;walk=-1;dx=0;dy=0;pivot=0;eye=-1;mouth=0;look=0;say=null;
    switch(st){case 0:case 6:dy=(t%2f<1f)?0:px;break; case 1:dy=(t%1.4f<0.7f)?0:-px;break; case 3:dy=-Math.abs((float)Math.sin(t*9))*H*0.12f;break;
      case 4:dx=((int)(t*10)%2==0)?px:-px;break; case 5:dy=px;break; case 2:dy=((int)(t*5)%2==0)?0:px;break; case 7:look=((int)(t/1.2f)%2==0)?-1:1;break;}
    // ---- animasyon seçimi
    boolean running=false; c.save(); Path clip=new Path(); clip.addRoundRect(0,0,W,H,H/2,H/2,Path.Direction.CW); c.clipPath(clip);
    boolean forced=forceAnim>=0&&t-forceAt<Anims.DUR[forceAnim]+0.2f;
    if(forced||(!Hub.editing&&!sl&&st!=2)){
      long nw=System.currentTimeMillis(); if(nw-actsAt>3000||actsSp!=sp){acts=Anims.active(ctx,sp);actsAt=nw;actsSp=sp;}
      int in=Island.intensity(ctx); float slot=(in==0?16:in==1?9:6)*((st==4||st==5)?2:1); int n=(int)(t/slot); float k=t%slot; int a=acts[n%acts.length];
      if(!forced&&(st==4||st==5)){String id=Anims.ID[a]; if(!(id.equals("yawn")||id.equals("nod")||id.equals("look")||id.equals("stroll")||id.equals("peek")))a=st==5?Anims.idx("nod"):Anims.idx("look");}
      if(forced){a=forceAnim;k=t-forceAt;}
      if(k<Anims.DUR[a]){running=true; anim(c,Anims.ID[a],k,t,W,H,cx,cy,r,px,sp);} }
    if(st==3&&!body)walk=t*3f;
    if(eye<0){ if(sl)eye=1; else if(st==5)eye=2; else if(st==3)eye=3; else if((t%4f)<0.15f&&look==0)eye=0+1; else eye=0; }
    Pose ps=Toon.pose(t,eye,(mouth==1||st==4||(st==2&&(int)(t*5)%2==0))?1:0,look); ps.walk=walk; ps.lie=lie; ps.shadow=false; ps.tilt=tilt;
    if(body){ float bs=H*0.88f, bot=H*0.985f+jump; ps.head=false; ps.face=face==0?1:face; c.save(); c.rotate(rot,bx,bot-bs*(pivot>0?pivot:0.4f)); Pet.draw(ctx,c,bx,bot,bs,ps,this); c.restore(); }
    else { ps.head=true; ps.face=walk>=0&&face!=0?face:0; c.save(); c.rotate(rot,cx+dx,rot>=20&&rot<=340?cy+dy:cy+dy+sz/2); Pet.draw(ctx,c,cx+dx,cy+sz*0.49f+dy,pix?sz*1.05f:sz,ps,this); c.restore(); }
    over(c,t,W,H); c.restore();
    float tx=cx+r*1.05f;
    if(sl){p.setColor(0xFFA8B8D0);for(int i=0;i<2;i++){float k=((t*0.6f+i*0.5f)%1f);p.setAlpha((int)(255*(1-k)));p.setTextSize(H*(0.22f+k*0.15f));c.drawText("z",tx+k*r*0.5f,cy-r*0.1f-k*r*0.8f,p);}p.setAlpha(255);}
    if(st==3&&!running){p.setColor(0xFFF08AA8);float k=(t*0.9f)%1f;p.setAlpha((int)(255*(1-k)));IslandArt.heart(c,p,tx,cy-k*r,H*0.1f);p.setAlpha(255);}
    if(st==5&&!running){p.setColor(0xFF8FA9C4);float k=(t*0.7f)%1f;c.drawRect(cx+r*0.8f,cy-r*0.5f+k*r*0.6f,cx+r*0.8f+px,cy-r*0.5f+k*r*0.6f+px*1.5f,p);}
    // ---- sağdaki yazı
    float L=cx+r*1.3f,Rr=W-H*0.45f; long now=System.currentTimeMillis();
    c.save();c.clipRect(L,0,Rr,H);p.setTextSize(H*0.40f);float base=H/2-(p.ascent()+p.descent())/2;
    String sk=Usage.key(Hub.fgPkg);
    if(say!=null){p.setColor(0xFFFFE9A8);p.setTextAlign(Paint.Align.RIGHT);c.drawText(say,Rr,base,p);}
    else if(now-Hub.noteAt<7000){ String m=Hub.noteText; p.setColor(Hub.noteColor); float w=p.measureText(m),k=(now-Hub.noteAt)/1000f;
      if(w<=Rr-L){p.setTextAlign(Paint.Align.RIGHT);c.drawText(m,Rr,base,p);}
      else{float off=Math.max(0,k-1)*H*1.6f%(w+H);c.drawText(m,L-off,base,p);c.drawText(m,L-off+w+H,base,p);} }
    else if(hide){}
    else if(sk!=null&&ctx.getSharedPreferences("p",0).getBoolean("pillSocial",true)){ long[] v=Usage.get(ctx,sk); int lim=Usage.limitMin(ctx,sk); long ss=Usage.sess(ctx,sk);
      String a=v[1]+(sk.equals("ig")?" Reels":" video"), b=lim>0?(ss/60)+"/"+lim+" dk":Usage.fmt(v[0]); int slot=(int)(t/3)%2; float k=Math.min(1,(t%3)/0.35f);
      p.setTextAlign(Paint.Align.RIGHT); int col=lim>0&&ss>=lim*60L*0.8f?0xFFD9A08A:0xFFC9CDD4;
      String cur=slot==0?a:b, prev=slot==0?b:a; if(k<1){p.setColor(col);p.setAlpha((int)(255*(1-k)));c.drawText(prev,Rr,base-k*H*0.8f,p);}
      p.setColor(col);p.setAlpha((int)(255*k));c.drawText(cur,Rr,base+(1-k)*H*0.8f,p);p.setAlpha(255); }
    else{p.setColor(Mood.COL[st]);p.setTextAlign(Paint.Align.RIGHT);c.drawText(Mood.TXT[st],Rr,base,p);}
    p.setTextAlign(Paint.Align.LEFT);c.restore();
    float low=Math.min(Needs.food,Math.min(Needs.fun,Needs.energy)); if(low<25){p.setColor(Needs.color(low));float a=0.5f+0.5f*(float)Math.sin(t*4);p.setAlpha((int)(120+135*a));c.drawCircle(W-H*0.25f,H/2,H*0.07f,p);p.setAlpha(255);}
    int frame=sl?120:running?33:66;
    if(Hub.editing){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2,H*0.05f));p.setColor(0xFFC9CDD4);p.setPathEffect(new DashPathEffect(new float[]{H*0.18f,H*0.12f},(t*H)%(H*0.3f)));
      c.drawRoundRect(p.getStrokeWidth()/2,p.getStrokeWidth()/2,W-p.getStrokeWidth()/2,H-p.getStrokeWidth()/2,H/2,H/2,p);p.setPathEffect(null);p.setStyle(Paint.Style.FILL);frame=33;}
    c.restoreToCount(sc); return frame; }

  // önde çizilecek süsler (hayvandan sonra)
  int ovKind=-1; float ovX,ovY,ovS,ovR,ovK;
  void over(Canvas c,float t,float W,float H){ switch(ovKind){
      case 1: IslandArt.fish(c,p,ovX,ovY,ovS,ovR);break; case 2: IslandArt.bone(c,p,ovX,ovY,ovS,ovR);break; case 3: IslandArt.carrot(c,p,ovX,ovY,ovS,ovK);break; case 4: IslandArt.bamboo(c,p,ovX,ovY,ovS,ovR);break; }
    ovKind=-1; }
  void dust(Canvas c,float x,float H,float dir,float t){p.setColor(0x55C9CDD4);for(int i=0;i<3;i++){float q=((t*4+i*0.33f)%1f);c.drawCircle(x-dir*(H*0.28f+q*H*0.3f),H*0.9f-q*H*0.1f,H*0.05f*(1-q),p);}}
  void notes(Canvas c,float x,float H,float k){p.setTextSize(H*0.3f);for(int i=0;i<2;i++){float q=((k*0.8f+i*0.5f)%1f);p.setColor(i==0?0xFFC9B6F2:0xFF9FD8F2);p.setAlpha((int)(255*(1-q)));c.drawText(i==0?"♪":"♫",x+H*i*0.2f,H*0.75f-q*H*0.55f,p);}p.setAlpha(255);}

  /** tek bir animasyonun bu karedeki durumu. k: animasyon başından beri geçen sn */
  void anim(Canvas c,String id,float k,float t,float W,float H,float cx,float cy,float r,float px,int sp){
    float end=W-H*0.95f, half=Math.max(H*0.5f,end-cx);
    switch(id){
      case "run": body=true; hide=true; walk=t*5.5f;
        if(k<2f){bx=cx+half*ease(k/2f);face=1;} else if(k<2.4f){bx=cx+half;face=k<2.2f?1:-1;walk=-1;jump=-(float)Math.sin((k-2f)/0.4f*Math.PI)*H*0.08f;} else if(k<4.4f){bx=cx+half*(1-ease((k-2.4f)/2f));face=-1;} else {bx=cx;face=1;walk=-1;}
        if(walk>=0)dust(c,bx,H,face,t); break;
      case "zoom": { body=true; hide=true; float q=(k/1.5f)%1f; boolean back=((int)(k/1.5f))%2==1; bx=cx+half*(back?1-ease(q):ease(q)); face=back?-1:1; walk=t*9; dust(c,bx,H,face,t); dust(c,bx,H,face,t+0.15f);
        if(k>4.2f){walk=-1;eye=3;} break; }
      case "ball": { body=true; hide=true; float bp=(float)Math.abs(Math.sin(k*Math.PI/1.25f)); float ballX=cx+H*0.45f+bp*half*0.8f, ballY=H*0.86f-(float)Math.abs(Math.sin(k*Math.PI*2/1.25f))*H*0.25f*bp;
        bx=cx+(ballX-cx-H*0.45f)*0.45f; face=1; walk=bp>0.2f&&bp<0.9f?t*4:-1; if(bp<0.2f){jump=-(1-bp/0.2f)*H*0.1f;mouth=1;}
        IslandArt.ball(c,p,ballX,ballY,H*0.09f,k*400); break; }
      case "hop": dy=-Math.abs((float)Math.sin(k*Math.PI/0.45f))*H*(sp==2?0.22f:0.15f); if(k>1.35f)dy=0; eye=3; break;
      case "superhop": { body=true; float q=cl(k/1.6f); jump=-(float)Math.sin(q*Math.PI)*H*0.55f; if(k<0.25f){jump=H*0.04f;} eye=3; mouth=q>0&&q<1?1:0; if(q>=1&&k<2f){p.setColor(0x66FFFFFF);float d=(k-1.6f)/0.4f;for(int i=-1;i<=1;i+=2)c.drawCircle(bx+i*H*(0.2f+d*0.3f),H*0.92f,H*0.05f*(1-d),p);} break; }
      case "peek": { float hide2=-(cx+r*1.2f);
        if(k<0.5f)dx=hide2*(k/0.5f); else if(k<1.1f)dx=hide2; else if(k<1.5f)dx=hide2+(hide2*-0.55f)*((k-1.1f)/0.4f); else if(k<3.4f){dx=hide2*0.45f;rot=14;look=((int)((k-1.5f)/0.6f)%2==0)?1:-1;} else dx=hide2*0.45f*(1-Math.min(1,(k-3.4f)/0.6f));
        if(k>=3.4f)rot=14*(1-Math.min(1,(k-3.4f)/0.6f)); dy=0; break; }
      case "peekb": if(k<0.4f)dy=H*(k/0.4f); else if(k<0.9f)dy=H; else if(k<1.2f)dy=H-H*0.55f*((k-0.9f)/0.3f); else if(k<3.0f){dy=H*0.45f;look=((int)((k-1.2f)/0.5f)%2==0)?-1:1;} else dy=H*0.45f*(1-(k-3.0f)/0.6f); break;
      case "look": look=((int)(k/0.75f)%2==0)?-1:1; break;
      case "yawn": rot=(float)Math.sin(k*Math.PI*3)*8*(k<1.8f?1:0); mouth=k>0.6f&&k<1.6f?1:0; eye=k>0.6f&&k<1.6f?1:-1; break;
      case "stroll": { body=true; double a=k/6f*Math.PI*2; bx=cx+(float)Math.sin(a)*H*0.7f; walk=k*2.2f; face=Math.cos(a)>=0?1:-1; break; }
      case "fly": { body=true; hide=true; float fx=cx+H*0.5f+(0.5f+0.5f*(float)Math.sin(k*1.4f-1.5f))*half*0.9f, fy=H*0.28f+(float)Math.sin(k*4)*H*0.1f;
        bx=cx+(fx-H*0.45f-cx)*0.8f; face=1; walk=t*3; float j=(k%1.8f); if(j>1.3f){jump=-(float)Math.sin((j-1.3f)/0.5f*Math.PI)*H*0.16f;walk=-1;mouth=1;}
        IslandArt.butterfly(c,p,fx,fy,H*0.09f,(float)Math.abs(Math.sin(t*18))); break; }
      case "flip": { body=true; float q=Math.min(1,k/1.1f); jump=-(float)Math.sin(q*Math.PI)*H*0.22f; rot=q<1?360*ease(q):0; eye=3;
        if(k>1.0f){float e=(k-1f)/1.2f;p.setColor(0xFFFFE07A);p.setAlpha((int)(255*(1-e)));for(int i=0;i<5;i++){double an=i/5.0*Math.PI*2;IslandArt.star(c,p,cx+(float)Math.cos(an)*H*(0.3f+e*0.35f),H*0.55f+(float)Math.sin(an)*H*(0.2f+e*0.25f),H*0.06f);}p.setAlpha(255);} break; }
      case "roll": rot=360*ease(k/1.4f); break;
      case "dance": body=true; tilt=(float)Math.sin(k*7)*12; jump=-(float)Math.abs(Math.sin(k*7))*H*0.07f; face=((int)(k/1.05f))%2==0?1:-1; eye=3; mouth=1; notes(c,cx+H*0.35f,H,k); break;
      case "sing": tilt=(float)Math.sin(k*3)*8; mouth=((int)(k*3))%2; eye=3; notes(c,cx+r*0.9f,H,k); break;
      case "tail": { body=true; face=Math.sin(k*9)>0?1:-1; bx=cx+(float)Math.sin(k*9)*H*0.12f; walk=t*6; if(k>2.6f){walk=-1;rot=(float)Math.sin(k*20)*6;eye=1;}
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(H*0.02f);p.setColor(0x66FFFFFF);c.drawArc(cx-H*0.5f,H*0.6f,cx+H*0.5f,H*1.1f,k*300,200,false,p);p.setStyle(Paint.Style.FILL); break; }
      case "nod": eye=k<3f?1:0; dy=k<3f?(float)Math.max(0,Math.sin(k*2.2f))*px*3:-px*2; rot=k<3f?(float)Math.sin(k*2.2f)*5:0;
        if(k<3f){p.setColor(0xFFA8B8D0);p.setTextSize(H*0.24f);float q=(k*0.7f)%1f;p.setAlpha((int)(255*(1-q)));c.drawText("z",cx+r*0.9f+q*r*0.4f,cy-q*r*0.7f,p);p.setAlpha(255);} break;
      case "wave": body=true; tilt=k<1.8f?(float)Math.sin(k*12)*10:0; jump=k<0.4f?-(float)Math.sin(k/0.4f*Math.PI)*H*0.1f:0; eye=3; mouth=1; say="Selam!"; break;
      case "sneeze": if(k<1.1f){rot=-10*ease(k/1.1f);mouth=1;eye=k>0.6f?1:0;} else if(k<1.5f){rot=14;dx=(float)Math.sin(k*90)*px*1.5f;eye=1;IslandArt.puff(c,p,cx+r*1.1f+(k-1.1f)*H,cy,H*0.1f*(1+(k-1.1f)*3),(int)(220*(1-(k-1.1f)/0.4f)));} else {look=1;say="Hapşu!";} break;
      case "hearts": eye=3; mouth=1; for(int i=0;i<4;i++){float q=(k*0.6f+i*0.25f)%1f;p.setColor(i%2==0?0xFFF08AA8:0xFFE0647A);p.setAlpha((int)(255*(1-q)));IslandArt.heart(c,p,cx+r*(0.6f+i*0.4f),H*0.85f-q*H*0.8f,H*0.08f);}p.setAlpha(255); hide=true; break;
      case "stars": { body=true; hide=true; float[] xs={0.25f,0.7f,0.45f}; int i=Math.min(2,(int)(k/1.5f)); float q=(k%1.5f)/1.5f; float sx=cx+half*xs[i]; float sy=-H*0.1f+q*H*0.7f;
        bx=cx+(sx-cx)*ease(q*1.4f); face=sx>=cx?1:-1; walk=q<0.65f?t*4:-1; if(q>0.7f){jump=-(float)Math.sin((q-0.7f)/0.3f*Math.PI)*H*0.18f;mouth=1;eye=3;}
        p.setColor(0xFFFFE07A); if(q<0.85f)IslandArt.star(c,p,sx,sy,H*0.08f); else {p.setAlpha((int)(255*(1-q)/0.15f));for(int s=0;s<4;s++)IslandArt.star(c,p,sx+(float)Math.cos(s*1.57)*H*0.15f,sy+(float)Math.sin(s*1.57)*H*0.15f,H*0.04f);p.setAlpha(255);} break; }
      case "fish": { body=true; hide=true; float fx=cx+H*1.1f; if(k<1.4f){float q=k/1.4f;ovKind=1;ovX=fx;ovY=H*0.95f-(float)Math.sin(q*Math.PI)*H*0.7f;ovS=H*0.1f;ovR=-60+q*120;jump=H*0.04f;eye=0;look=1;}
        else if(k<2.2f){float q=(k-1.4f)/0.8f;bx=cx+(fx-H*0.3f-cx)*ease(q);jump=-(float)Math.sin(q*Math.PI)*H*0.25f;face=1;mouth=1;}
        else {bx=fx-H*0.3f;face=1;eye=3;ovKind=1;ovX=bx+H*0.28f;ovY=H*0.62f;ovS=H*0.09f;ovR=(float)Math.sin(t*12)*15;} break; }
      case "bone": { body=true; hide=true; float bxx=cx+half*0.7f; if(k<0.8f){ovKind=2;ovX=bxx;ovY=-H*0.1f+ease(k/0.8f)*H*0.95f;ovS=H*0.1f;ovR=k*200;}
        else if(k<2.3f){float q=(k-0.8f)/1.5f;bx=cx+(bxx-H*0.3f-cx)*ease(q);walk=t*5;face=1;ovKind=2;ovX=bxx;ovY=H*0.85f;ovS=H*0.1f;ovR=0;}
        else {bx=bxx-H*0.3f;face=1;eye=3;jump=-(float)Math.abs(Math.sin(k*8))*H*0.06f;ovKind=2;ovX=bx+H*0.3f;ovY=H*0.62f+jump;ovS=H*0.1f;ovR=10;} break; }
      case "pant": mouth=((int)(k/0.18f)%2==0)?1:0; dy=mouth==1?0:-px; eye=3; break;
      case "carrot": { mouth=((int)(k*5))%2; eye=k>2.5f?3:0; float rem=1-cl(k/3.5f); if(rem>0.05f){ovKind=3;ovX=cx+r*0.55f;ovY=cy+r*0.35f;ovS=H*0.18f;ovK=rem;} break; }
      case "bamboo": { mouth=((int)(k*4))%2; eye=k>3f?3:0; ovKind=4;ovX=cx+r*0.6f;ovY=cy+r*0.3f;ovS=H*0.25f*(1-cl(k/4f)*0.6f);ovR=-35; break; }
      case "dive": { body=true; hide=true; float dxx=cx+H*0.9f; if(k<1.1f){float q=k/1.1f;bx=cx+(dxx-cx)*q;jump=-(float)Math.sin(q*Math.PI*0.75f)*H*0.35f+(q>0.6f?(q-0.6f)*H*1.4f:0);rot=q>0.5f?(q-0.5f)*180:0;pivot=0.5f;face=1;}
        else if(k<2.2f){bx=dxx;jump=H;float d=(k-1.1f)/1.1f;for(int i=0;i<5;i++){p.setColor(0xFFE8ECF2);p.setAlpha((int)(255*(1-d)));c.drawCircle(dxx+(i-2)*H*0.12f*(1+d),H*0.9f-(float)Math.sin(d*Math.PI)*H*(0.2f+0.1f*(i%2)),H*0.05f,p);}p.setAlpha(255);}
        else {float q=(k-2.2f)/1f;bx=dxx;jump=H*0.5f*(1-ease(q));face=-1;eye=3;IslandArt.puff(c,p,dxx,H*0.95f,H*0.1f,200);} break; }
      case "waddle": body=true; tilt=(float)Math.sin(k*9)*12; bx=cx+(float)Math.sin(k*1.25f)*H*0.6f; face=Math.cos(k*1.25f)>=0?1:-1; break;
      case "slide": { body=true; hide=true; if(k<0.4f){jump=-(float)Math.sin(k/0.4f*Math.PI)*H*0.08f;} else if(k<3f){lie=true;float q=(k-0.4f)/2.6f;bx=cx+half*(float)Math.sin(q*Math.PI);face=q<0.5f?1:-1;
          p.setColor(0x55FFFFFF);for(int i=0;i<3;i++){float lx=bx-face*H*(0.45f+i*0.15f);c.drawRect(lx-H*0.08f,H*0.7f+i*H*0.07f,lx+H*0.08f,H*0.7f+i*H*0.07f+H*0.02f,p);}} eye=3; break; }
    } }
}
