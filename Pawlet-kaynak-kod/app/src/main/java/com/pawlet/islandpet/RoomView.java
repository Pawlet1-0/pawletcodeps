package com.pawlet.islandpet;
import android.content.Context;import android.graphics.*;import android.view.*;import java.util.*;
/** Hayvanın odası. Dokun: sev / mama koy / yumak at / yürü. Düzenleme modunda eşyaları sürükle. Birim: 120x60 */
public class RoomView extends View {
  final Paint p=new Paint(); final Paint dash=new Paint(Paint.ANTI_ALIAS_FLAG); final Random rnd=new Random();
  float catX=40,targetX=40,ballX=60,ballV=0,heartT=-9,foodUntil=0,lastPlay=-9; long last=System.currentTimeMillis(); final long t0=last; float idleUntil=0,lookAt=0; boolean faceLeft;
  LinkedHashMap<String,Float> items; int wall,floor; boolean editing; String drag; float dragOff; Runnable onChange;
  final ArrayList<float[]> fx=new ArrayList<>(); // {tür,x,y,vx,vy,doğum,ömür}
  public RoomView(Context c){super(c);p.setAntiAlias(false);dash.setStyle(Paint.Style.STROKE);reload();}
  void reload(){items=Furniture.load(getContext());android.content.SharedPreferences sp=getContext().getSharedPreferences("p",0);wall=sp.getInt("wall",0);floor=sp.getInt("floor",0);wpat=sp.getInt("wallPat",0);fpat=sp.getInt("floorPat",0);invalidate();}
  float u;
  @Override protected void onMeasure(int w,int h){int W=MeasureSpec.getSize(w);setMeasuredDimension(W,W/2);}
  float house(){return items.get("house")+12;} float bowl(){return items.get("bowl")+5;}
  float sec(){return (System.currentTimeMillis()-t0)/1000f;}
  void burst(int type,float x,float y,int n){float t=sec();for(int i=0;i<n;i++)fx.add(new float[]{type,x+rnd.nextFloat()*4-2,y,(rnd.nextFloat()-0.5f)*6,-4-rnd.nextFloat()*4,t,1.2f+rnd.nextFloat()*0.6f});}
  String hit(float x,float y){ String best=null; for(String id:items.keySet()){int i=Furniture.idx(id);float ix=items.get(id);
      if(x>=ix-1&&x<=ix+Furniture.W[i]+1&&y>=Furniture.top(id)-1&&y<=Furniture.bottom(id)+1){ if(best==null||Furniture.KIND[i]!=2)best=id; }} return best; }
  @Override public boolean onTouchEvent(MotionEvent e){ float x=e.getX()/u,y=e.getY()/u; float t=sec();
    if(editing){ switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN: drag=hit(x,y); if(drag!=null){dragOff=x-items.get(drag);getParent().requestDisallowInterceptTouchEvent(true);performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);} return true;
        case MotionEvent.ACTION_MOVE: if(drag!=null){float w=Furniture.W[Furniture.idx(drag)];items.put(drag,Math.max(drag.equals("house")?3:0,Math.min(120-w,x-dragOff)));invalidate();} return true;
        default: if(drag!=null){Furniture.save(getContext(),items);drag=null;if(onChange!=null)onChange.run();} return true; } }
    if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;
    if(Math.abs(x-catX)<11&&y>24){Needs.pet(getContext());heartT=t;burst(0,catX,26,4);performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);}
    else if(Math.abs(x-ballX)<6&&y>32){ballV=(x<ballX?1:-1)*(55+rnd.nextInt(30));if(t-lastPlay>6){Needs.play(getContext());lastPlay=t;}burst(2,ballX,36,3);}
    else if(Math.abs(x-bowl())<7&&y>30&&y<42){foodUntil=t+25;targetX=bowl()+(catX<bowl()?-7:7);Needs.feed(getContext());Quests.inc(getContext(),"treat");burst(1,bowl(),35,6);}
    else if(y>40){targetX=Math.max(10,Math.min(110,x));idleUntil=0;}
    if(onChange!=null)onChange.run(); return true;}
  Bitmap stat,frame; Canvas statC,frameC; int statKey; final Paint bp=new Paint(); { bp.setFilterBitmap(false); }
  int wpat,fpat;
  @Override protected void onDraw(Canvas c){ u=getWidth()/120f; if(getWidth()==0)return; long now=System.currentTimeMillis(); float dt=Math.min(0.05f,(now-last)/1000f); last=now; float t=sec();
    Context ctx=getContext(); int st=Mood.get(ctx); boolean sleep=Mood.asleep(st); float h=RoomArt.hour(); boolean pix=Pet.pixel(ctx);
    int wc=Furniture.WALLS[Math.max(0,Math.min(Furniture.WALLS.length-1,wall))], fc=Furniture.FLOORS[Math.max(0,Math.min(Furniture.FLOORS.length-1,floor))];
    int bw=pix?240:getWidth(), bh=pix?120:getHeight(); float k=pix?2:u;
    // durağan katman: duvar, zemin, eşyalar (değişince ya da 5 dakikada bir yeniden çizilir)
    int key=Objects.hash(items.toString(),wall,floor,wpat,fpat,pix,bw,bh,(int)(h*12));
    if(stat==null||stat.getWidth()!=bw||stat.getHeight()!=bh){stat=Bitmap.createBitmap(bw,bh,Bitmap.Config.ARGB_8888);statC=new Canvas(stat);statKey=0;}
    if(key!=statKey){statKey=key; statC.drawColor(0,PorterDuff.Mode.CLEAR); statC.save();statC.scale(k,k); RoomArt.use(statC,!pix);
      RoomArt.background(wc,wpat,fc,fpat,h); if(items.containsKey("window"))RoomArt.windowLight(items.get("window"),h);
      for(int pass=0;pass<3;pass++)for(Map.Entry<String,Float> e:items.entrySet()){int kd=Furniture.KIND[Furniture.idx(e.getKey())];if((pass==0&&kd==0)||(pass==1&&kd==2)||(pass==2&&kd==1))RoomArt.item(e.getKey(),e.getValue(),h);}
      statC.restore(); }
    Canvas g; if(pix){ if(frame==null){frame=Bitmap.createBitmap(240,120,Bitmap.Config.ARGB_8888);frameC=new Canvas(frame);} g=frameC; g.drawBitmap(stat,0,0,null); }
    else { g=c; g.drawBitmap(stat,0,0,null); }
    g.save(); g.scale(k,k); RoomArt.use(g,!pix);
    RoomArt.food=t<foodUntil||st==2;
    for(Map.Entry<String,Float> e:items.entrySet())RoomArt.anim(e.getKey(),e.getValue(),t,h);
    // yumak
    ballX+=ballV*dt; ballV*=(float)Math.pow(0.25,dt); if(Math.abs(ballV)<1)ballV=0; if(ballX<4){ballX=4;ballV=-ballV*0.6f;} if(ballX>116){ballX=116;ballV=-ballV*0.6f;}
    p.setAntiAlias(!pix); p.setStyle(Paint.Style.FILL); p.setColor(0x40000000); g.drawOval(ballX-2.6f,48,ballX+2.6f,49.2f,p);
    p.setShader(new RadialGradient(ballX-0.8f,45,3,0xFFE2A2A2,0xFF9A5C5C,Shader.TileMode.CLAMP));g.drawCircle(ballX,46.2f,2.4f,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(0.3f);p.setColor(0xFF844C4C);
    g.save();g.rotate(ballX*25,ballX,46.2f);g.drawArc(ballX-1.6f,44.6f,ballX+1.6f,47.8f,0,180,false,p);g.drawLine(ballX-2,45.4f,ballX+2,46.8f,p);g.drawArc(ballX-2,45,ballX+1,48,200,120,false,p);g.restore();
    p.setStyle(Paint.Style.FILL);
    // davranış
    if(!editing){
      if(sleep)targetX=house(); else if(st==4||st==2||t<foodUntil)targetX=bowl()+(catX<bowl()?-7:7); else if(Math.abs(ballV)>3)targetX=ballX+(ballV>0?-5:5);
      else if(t>idleUntil&&Math.abs(catX-targetX)<1){ int r=rnd.nextInt(5);
        if(r==0){targetX=10+rnd.nextInt(100);}
        else if(r==1&&!items.isEmpty()){List<String> ks=new ArrayList<>(items.keySet());String id=ks.get(rnd.nextInt(ks.size()));if(Furniture.KIND[Furniture.idx(id)]==1){float ix=items.get(id)+Furniture.W[Furniture.idx(id)]/2;targetX=Math.max(10,Math.min(110,ix+(rnd.nextBoolean()?-9:9)));lookAt=ix;}}
        else idleUntil=t+2+rnd.nextInt(4);}
      if(st==7&&Math.abs(ballV)<1&&rnd.nextInt(240)==0)ballV=(rnd.nextBoolean()?1:-1)*40; }
    float sp=Math.abs(ballV)>3?40:16; float d=targetX-catX; boolean moving=!editing&&Math.abs(d)>0.8f; if(moving){catX+=Math.signum(d)*Math.min(Math.abs(d),sp*dt);faceLeft=d<0;}
    if(!moving&&!editing&&Math.abs(ballX-catX)<5&&Math.abs(ballV)<3&&!sleep&&rnd.nextInt(90)==0){ballV=(faceLeft?-1:1)*45;}
    boolean custom=pix&&Pet.species(ctx)==6; Pet.lowres=pix;
    if(sleep&&!moving&&!editing){ Pose ps=Toon.pose(t,1,0,0); ps.lie=true; Pet.draw(ctx,g,house(),40.6f,custom?20:18,ps);
      p.setColor(0xFF7E8EB0);p.setAntiAlias(!pix);for(int i=0;i<3;i++){float kk=((t*0.5f+i*0.33f)%1f);p.setAlpha((int)(255*(1-kk)));p.setTextSize(2.5f+kk*2);g.drawText("z",house()+6+kk*5,30-kk*9,p);}p.setAlpha(255);}
    else{ float jump=(t-heartT<0.6f)?-(float)Math.sin((t-heartT)/0.6f*Math.PI)*4:0; boolean eat=!moving&&(st==2||t<foodUntil)&&Math.abs(catX-bowl())<9;
      float look=0; if(!moving&&lookAt>0)look=Math.signum(lookAt-catX)*(faceLeft?-1:1);
      Pose ps=Toon.pose(t,t-heartT<1.6f||st==3?3:st==5?2:((t%4f)<0.15f?1:0),eat&&((int)(t*4))%2==0?1:0,look); ps.face=moving||eat?(faceLeft?-1:1):(lookAt>0?Math.signum(lookAt-catX):1); if(ps.face==0)ps.face=1;
      if(moving)ps.walk=t*(sp>20?3.6f:2.3f); else if(st==3)ps.walk=t*3;
      Pet.draw(ctx,g,catX,49.5f+jump,custom?28:24,ps);
      if(eat&&rnd.nextInt(14)==0)burst(1,catX+(faceLeft?-3:3),38,1); }
    Pet.lowres=false;
    // efektler
    p.setAntiAlias(!pix); for(Iterator<float[]> it=fx.iterator();it.hasNext();){ float[] f=it.next(); float a=(t-f[5])/f[6]; if(a>=1){it.remove();continue;}
      float x=f[1]+f[3]*a*f[6], y=f[2]+f[4]*a*f[6]+(f[0]==1?9*a*a:0); int al=(int)(255*(1-a));
      if(f[0]==0){p.setColor(0xFFE0647A);p.setAlpha(al);Path hp=new Path();hp.moveTo(x,y+2.6f);hp.cubicTo(x-3,y+0.6f,x-1.6f,y-1.4f,x,y);hp.cubicTo(x+1.6f,y-1.4f,x+3,y+0.6f,x,y+2.6f);g.drawPath(hp,p);}
      else if(f[0]==1){p.setColor(0xFFB8743E);p.setAlpha(al);g.drawOval(x,y,x+0.9f,y+0.8f,p);}
      else {p.setColor(0xFFFFE48A);p.setAlpha(al);float s2=(1-a)*1.2f;g.drawRect(x-s2/4,y-s2,x+s2/4,y+s2,p);g.drawRect(x-s2,y-s2/4,x+s2,y+s2/4,p);} }
    p.setAlpha(255);
    // gece/akşam ışığı, sonra parlayan şeyler üste
    RoomArt.use(g,!pix); RoomArt.tintAll(h);
    for(Map.Entry<String,Float> e:items.entrySet()){String id=e.getKey();if(id.equals("lamp")||id.equals("fire")||id.equals("tv"))RoomArt.anim(id,e.getValue(),t,h);}
    g.restore();
    if(pix)c.drawBitmap(frame,null,new Rect(0,0,getWidth(),getHeight()),bp);
    if(editing){ dash.setStrokeWidth(Math.max(2,0.35f*u)); dash.setPathEffect(new DashPathEffect(new float[]{1.2f*u,0.8f*u},(t*3*u)%(2*u)));
      for(String id:items.keySet()){int i=Furniture.idx(id);float ix=items.get(id);dash.setColor(id.equals(drag)?0xFFFFFFFF:0xCC5A6070);
        c.drawRoundRect((ix-0.8f)*u,(Furniture.top(id)-0.8f)*u,(ix+Furniture.W[i]+0.8f)*u,(Furniture.bottom(id)+0.8f)*u,u,u,dash);} }
    postInvalidateOnAnimation(); }
  static int lighten(int c,int d){return Color.rgb(Math.max(0,Math.min(255,Color.red(c)+d)),Math.max(0,Math.min(255,Color.green(c)+d)),Math.max(0,Math.min(255,Color.blue(c)+d)));}
}
