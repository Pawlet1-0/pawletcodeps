package com.pawlet.islandpet;
import android.app.*;import android.content.*;import android.graphics.*;import android.os.*;import android.view.*;import java.util.*;
/** Mini oyunlar: 0 Top Yakalama, 1 Balon Patlatma, 2 Bellek, 3 Zıplama */
public class GameActivity extends Activity {
  static final String[] NAME={"Top Yakalama","Balon Patlatma","Bellek Oyunu","Zıplama"};
  static final String[] DESC={"Düşen altın ve yıldızları yakala, dikenli toplardan kaç","Balonları patlat, altın balon 3 kat puan","Aynı kartları eşleştir, az hamle çok puan","Dokun ve engellerin üstünden zıpla"};
  @Override protected void onCreate(Bundle b){super.onCreate(b);Ui.init(this);Crash.install(this);int g=getIntent().getIntExtra("g",0);
    GameView v=new GameView(this,g);Ui.edge(v);setContentView(v);}
  static int best(Context c,int g){return c.getSharedPreferences("p",0).getInt("hs_"+g,0);}
  static int bestAll(Context c){int m=0;for(int i=0;i<4;i++)m=Math.max(m,best(c,i));return m;}
}
class GameView extends View {
  final int g; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final Random R=new Random(); long last; float T; int score,lives=3; boolean started,over; float petX=-1,petY,vy; float left=45;
  final ArrayList<float[]> obj=new ArrayList<>(); float spawn; int reward;
  // bellek
  int[] cards; boolean[] open,matched; int first=-1,second=-1,moves,pairs; float flipBack; Bitmap[] faces;
  GameView(Context c,int g){super(c);this.g=g;last=System.currentTimeMillis(); if(g==2)deal(); if(g==2)left=999;}
  void deal(){ cards=new int[16];for(int i=0;i<16;i++)cards[i]=i/2; for(int i=15;i>0;i--){int j=R.nextInt(i+1),t=cards[i];cards[i]=cards[j];cards[j]=t;} open=new boolean[16];matched=new boolean[16];
    faces=new Bitmap[8]; for(int i=0;i<6;i++)faces[i]=Toon.headFor(getContext(),i); }
  float d(){return Ui.D;}
  @Override protected void onDraw(Canvas c){ long now=System.currentTimeMillis(); float dt=Math.min(0.05f,(now-last)/1000f); last=now; if(started){T+=dt;if(!over)if(g!=2){left-=dt;if(left<=0)end();}}
    float W=getWidth(),H=getHeight(); bg(c,W,H);
    try{ switch(g){case 0:catchG(c,W,H,dt);break;case 1:balloon(c,W,H,dt);break;case 2:memory(c,W,H,dt);break;default:jump(c,W,H,dt);} }catch(Throwable e){Crash.log(getContext(),"oyun",e);}
    hud(c,W,H); if(!started)banner(c,W,H,GameActivity.NAME[g],GameActivity.DESC[g]+"\n\nBaşlamak için dokun"); else if(over)banner(c,W,H,"Skor "+score,"+"+reward+" altın · En iyi "+GameActivity.best(getContext(),g)+"\n\nTekrar için dokun · Çıkmak için geri");
    postInvalidateOnAnimation(); }
  void bg(Canvas c,float W,float H){ p.setShader(new LinearGradient(0,0,0,H,0xFF9FD3F2,0xFFFFF1D6,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);
    p.setColor(0xFFFFFFFF);p.setAlpha(200);for(int i=0;i<3;i++){float x=((T*12+i*W/2.5f)%(W+200))-100,y=H*(0.12f+i*0.08f);c.drawOval(x,y,x+120*d(),y+34*d(),p);c.drawOval(x+30*d(),y-16*d(),x+90*d(),y+20*d(),p);}p.setAlpha(255);
    p.setColor(0xFF8BC77A);c.drawOval(-W*0.3f,H*0.86f,W*0.7f,H*1.2f,p);p.setColor(0xFF7AB86A);c.drawOval(W*0.3f,H*0.88f,W*1.3f,H*1.25f,p); }
  void hud(Canvas c,float W,float H){ float y=24*d(); p.setColor(0xEEFFF8EC);c.drawRoundRect(12*d(),12*d(),W-12*d(),y+34*d(),20*d(),20*d(),p);
    p.setColor(0xFF4A3424);p.setTextSize(17*d());p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("Skor "+score,28*d(),y+18*d(),p);
    p.setTextAlign(Paint.Align.RIGHT); String r=g==2?("Hamle "+moves):(Math.max(0,(int)Math.ceil(left))+" sn"); c.drawText(r,W-28*d(),y+18*d(),p); p.setTextAlign(Paint.Align.LEFT);
    if(g==0){p.setColor(0xFFE0647A);for(int i=0;i<lives;i++)IslandArt.heart(c,p,W/2+(i-1)*24*d(),y+10*d(),8*d());} p.setTypeface(Typeface.DEFAULT); }
  void banner(Canvas c,float W,float H,String t,String s){ p.setColor(0x88000000);c.drawRect(0,0,W,H,p); float bw=W*0.82f,bh=210*d(),l=(W-bw)/2,tp=H*0.32f;
    p.setColor(0xFFFFF8EC);c.drawRoundRect(l,tp,l+bw,tp+bh,26*d(),26*d(),p);p.setColor(0xFFE3CBA4);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*d());c.drawRoundRect(l,tp,l+bw,tp+bh,26*d(),26*d(),p);p.setStyle(Paint.Style.FILL);
    p.setTextAlign(Paint.Align.CENTER);p.setColor(0xFF4A3424);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(26*d());c.drawText(t,W/2,tp+52*d(),p);p.setTypeface(Typeface.DEFAULT);p.setTextSize(15*d());p.setColor(0xFF8A6E55);
    float yy=tp+90*d(); for(String line:s.split("\n")){c.drawText(line,W/2,yy,p);yy+=22*d();} p.setTextAlign(Paint.Align.LEFT); }
  void pet(Canvas c,float x,float bot,float size,float face,boolean walk,int eye){ Pose ps=Toon.pose(T,eye,eye==3?1:0,0); ps.face=face; if(walk)ps.walk=T*4; Pet.draw(getContext(),c,x,bot,size,ps,this); }
  // ---- 0: top yakalama
  void catchG(Canvas c,float W,float H,float dt){ float bot=H*0.9f, size=Math.min(W*0.28f,150*d()); if(petX<0)petX=W/2;
    if(started&&!over){ spawn-=dt; if(spawn<=0){spawn=Math.max(0.35f,1.0f-T*0.012f); float k=R.nextFloat(); obj.add(new float[]{k<0.18f?3:k<0.3f?2:k<0.45f?1:0,24*d()+R.nextFloat()*(W-48*d()),-30*d(),(160+T*4+R.nextFloat()*80)*d()});} }
    for(Iterator<float[]> it=obj.iterator();it.hasNext();){float[] o=it.next(); if(started&&!over)o[2]+=o[3]*dt; float r=16*d();
      if(o[2]>bot-size*0.9f&&o[2]<bot-size*0.3f&&Math.abs(o[1]-petX)<size*0.45f){ it.remove(); if(o[0]==3){lives--;burst=T;if(lives<=0)end();} else score+=o[0]==2?30:o[0]==1?20:10; continue; }
      if(o[2]>H){it.remove();continue;}
      if(o[0]==0)IslandArt.coin(c,p,o[1],o[2],r,(float)Math.abs(Math.cos(T*4+o[1])));else if(o[0]==1){p.setColor(0xFFFFD24A);IslandArt.star(c,p,o[1],o[2],r*1.2f);}else if(o[0]==2){p.setColor(0xFFF08AA8);IslandArt.heart(c,p,o[1],o[2],r);}
      else {p.setColor(0xFF4A4A55);c.drawCircle(o[1],o[2],r,p);for(int s=0;s<8;s++){double a=s*Math.PI/4+T;c.drawCircle(o[1]+(float)Math.cos(a)*r*1.1f,o[2]+(float)Math.sin(a)*r*1.1f,r*0.3f,p);}} }
    pet(c,petX,bot,size,tx>petX?1:-1,Math.abs(tx-petX)>4,T-burst<0.6f?2:0); if(started&&!over&&tx>=0)petX+=(tx-petX)*Math.min(1,dt*12); }
  float tx=-1,burst=-9;
  // ---- 1: balon
  void balloon(Canvas c,float W,float H,float dt){ int[] cols={0xFFE57373,0xFF64B5F6,0xFF81C784,0xFFFFB74D,0xFFBA68C8};
    if(started&&!over){spawn-=dt;if(spawn<=0){spawn=Math.max(0.3f,0.8f-T*0.01f);boolean gold=R.nextFloat()<0.12f;obj.add(new float[]{gold?-1:R.nextInt(5),30*d()+R.nextFloat()*(W-60*d()),H+40*d(),(110+T*3+R.nextFloat()*60)*d(),R.nextFloat()*6,0});}}
    for(Iterator<float[]> it=obj.iterator();it.hasNext();){float[] o=it.next(); if(o[5]>0){o[5]+=dt; if(o[5]>0.35f){it.remove();continue;} p.setColor(0xFFFFFFFF);p.setAlpha((int)(255*(1-o[5]/0.35f)));for(int s=0;s<6;s++){double a=s*Math.PI/3;c.drawCircle(o[1]+(float)Math.cos(a)*o[5]*120*d(),o[2]+(float)Math.sin(a)*o[5]*120*d(),4*d(),p);}p.setAlpha(255);continue;}
      if(started&&!over)o[2]-=o[3]*dt; if(o[2]<-60*d()){it.remove();continue;} float x=o[1]+(float)Math.sin(T*2+o[4])*8*d(),y=o[2],r=26*d();
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f*d());p.setColor(0x99665544);c.drawLine(x,y+r*1.2f,x+(float)Math.sin(T*3+o[4])*6*d(),y+r*2.6f,p);p.setStyle(Paint.Style.FILL);
      int col=o[0]<0?0xFFF2C14E:cols[(int)o[0]]; p.setShader(new RadialGradient(x-r*0.35f,y-r*0.4f,r*1.4f,RoomArt.sh(col,0.4f),RoomArt.sh(col,-0.2f),Shader.TileMode.CLAMP));c.drawOval(x-r,y-r*1.2f,x+r,y+r*1.2f,p);p.setShader(null);
      p.setColor(RoomArt.sh(col,-0.25f));Path k=new Path();k.moveTo(x-5*d(),y+r*1.28f);k.lineTo(x+5*d(),y+r*1.28f);k.lineTo(x,y+r*1.15f);k.close();c.drawPath(k,p);o[1+5-5]=o[1]; }
    pet(c,W/2,H*0.93f,Math.min(W*0.24f,130*d()),1,false,T-burst<0.5f?3:0); }
  // ---- 2: bellek
  void memory(Canvas c,float W,float H,float dt){ float top=90*d(), gap=10*d(), cw=(W-gap*5)/4, chh=Math.min(cw*1.25f,(H-top-40*d()-gap*5)/4);
    if(flipBack>0){flipBack-=dt;if(flipBack<=0){open[first]=false;open[second]=false;first=-1;second=-1;}}
    for(int i=0;i<16;i++){ float x=gap+(i%4)*(cw+gap), y=top+(i/4)*(chh+gap); boolean up=open[i]||matched[i];
      p.setColor(up?0xFFFFF8EC:0xFF8C6ED8);c.drawRoundRect(x,y,x+cw,y+chh,14*d(),14*d(),p); p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.5f*d());p.setColor(up?(matched[i]?0xFF8FD18A:0xFFE3CBA4):0xFF6B50B8);c.drawRoundRect(x,y,x+cw,y+chh,14*d(),14*d(),p);p.setStyle(Paint.Style.FILL);
      float mx=x+cw/2,my=y+chh/2,s=Math.min(cw,chh)*0.36f;
      if(!up){p.setColor(0x55FFFFFF);IslandArt.heart(c,p,mx,my-s*0.2f,s*0.5f);continue;}
      int f=cards[i]; if(f<6){c.drawBitmap(faces[f],null,new RectF(mx-s*1.1f,my-s*1.1f,mx+s*1.1f,my+s*1.1f),null);} else if(f==6){p.setColor(0xFFE0647A);IslandArt.heart(c,p,mx,my-s*0.2f,s*0.8f);} else {p.setColor(0xFFF2C14E);IslandArt.star(c,p,mx,my,s);} } }
  void tapMemory(float x,float y){ float W=getWidth(),H=getHeight(),top=90*d(),gap=10*d(),cw=(W-gap*5)/4,chh=Math.min(cw*1.25f,(H-top-40*d()-gap*5)/4);
    int col=(int)((x-gap)/(cw+gap)),row=(int)((y-top)/(chh+gap)); if(col<0||col>3||row<0||row>3||flipBack>0)return; int i=row*4+col; if(open[i]||matched[i])return;
    open[i]=true; if(first<0){first=i;return;} second=i; moves++;
    if(cards[first]==cards[second]){matched[first]=matched[second]=true;first=-1;second=-1;pairs++;score+=100;if(pairs==8){score+=Math.max(0,400-moves*15-(int)T*3);end();}} else flipBack=0.7f; }
  // ---- 3: zıplama
  float py,pvy; boolean ground=true;
  void jump(Canvas c,float W,float H,float dt){ float gy=H*0.86f, size=Math.min(W*0.22f,120*d()), px=W*0.22f, spd=(260+T*6)*d();
    if(started&&!over){ pvy+=2400*d()*dt; py+=pvy*dt; if(py>=0){py=0;pvy=0;ground=true;} score=(int)(T*10)+bonus;
      spawn-=dt; if(spawn<=0){spawn=0.9f+R.nextFloat()*0.9f-Math.min(0.5f,T*0.01f); if(R.nextFloat()<0.3f)obj.add(new float[]{1,W+30*d(),gy-size*(1.1f+R.nextFloat()*0.4f)}); else obj.add(new float[]{0,W+30*d(),gy,(28+R.nextInt(18))*d()});} }
    p.setColor(0xFFB58A62);c.drawRect(0,gy,W,gy+6*d(),p); p.setColor(0x33000000);for(float x=-(T*spd)%(40*d());x<W;x+=40*d())c.drawRect(x,gy+6*d(),x+20*d(),gy+9*d(),p);
    for(Iterator<float[]> it=obj.iterator();it.hasNext();){float[] o=it.next(); if(started&&!over)o[1]-=spd*dt; if(o[1]<-60*d()){it.remove();continue;}
      if(o[0]==0){ float h=o[3]; p.setShader(new LinearGradient(0,gy-h,0,gy,0xFF9A6A44,0xFF6B4A30,Shader.TileMode.CLAMP));c.drawRoundRect(o[1]-14*d(),gy-h,o[1]+14*d(),gy,6*d(),6*d(),p);p.setShader(null);p.setColor(0xFFC9A27A);c.drawOval(o[1]-12*d(),gy-h-4*d(),o[1]+12*d(),gy-h+6*d(),p);
        if(started&&!over&&Math.abs(o[1]-px)<size*0.32f&&-py<h-6*d()){end();} }
      else { IslandArt.coin(c,p,o[1],o[2],13*d(),(float)Math.abs(Math.cos(T*5+o[1]))); if(Math.abs(o[1]-px)<size*0.4f&&Math.abs(gy+py-size*0.5f-o[2])<size*0.6f){it.remove();bonus+=25;} } }
    pet(c,px,gy+py,size,1,ground&&started&&!over,over?2:0); }
  int bonus;
  float overAt; void end(){ if(over)return; over=true; overAt=T; Context c=getContext(); SharedPreferences sp=c.getSharedPreferences("p",0); if(score>sp.getInt("hs_"+g,0))sp.edit().putInt("hs_"+g,score).apply();
    reward=Math.min(150,score/10); Coins.add(c,reward); Needs.addXp(c,8); Needs.play(c); Quests.add(c,"game",1,false); Quests.add(c,"score",score,true);
    Island.post(c,"reward",Island.A_COIN,"Oyun ödülü",GameActivity.NAME[g]+" · "+score+" puan","+"+reward,0xFFF2C14E,-1,5000,0); }
  void restart(){ obj.clear();score=0;lives=3;T=0;over=false;started=true;left=g==2?999:45;bonus=0;py=0;pvy=0;moves=0;pairs=0;first=-1;second=-1;flipBack=0;burst=-9; if(g==2)deal(); }
  @Override public boolean onTouchEvent(MotionEvent e){ int a=e.getActionMasked(); float x=e.getX(),y=e.getY();
    if(a==MotionEvent.ACTION_DOWN){ if(!started){restart();return true;} if(over){ if(T-overAt>0.8f||g==2)restart(); return true; }
      if(g==1){ for(int i=obj.size()-1;i>=0;i--){float[] o=obj.get(i); if(o[5]==0&&Math.hypot(x-o[1],y-o[2])<36*d()){o[5]=0.001f;score+=o[0]<0?30:10;burst=T;break;}} }
      else if(g==2)tapMemory(x,y); else if(g==3){ if(py>-2*d()){pvy=-900*d();ground=false;} } }
    if(g==0)tx=x; return true; }
}
