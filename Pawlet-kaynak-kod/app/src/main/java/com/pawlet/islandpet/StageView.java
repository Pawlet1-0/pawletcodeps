package com.pawlet.islandpet;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Büyük, canlı hayvan sahnesi (panel ve önizleme için). mode 0: durur, 1: yerinde yürür */
public class StageView extends View {
  final long t0=System.currentTimeMillis(); final Paint g=new Paint(Paint.ANTI_ALIAS_FLAG); int mode; float hop=-9; boolean floor=true;
  public StageView(Context c,int mode){super(c);this.mode=mode;setOnClickListener(v->{hop=sec();Needs.pet(getContext());performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);});}
  float sec(){return (System.currentTimeMillis()-t0)/1000f;}
  @Override protected void onDraw(Canvas c){ float t=sec(),W=getWidth(),H=getHeight(); Context ctx=getContext(); int st=Mood.get(ctx);
    if(floor){g.setColor(0x14FFFFFF);c.drawOval(W*0.18f,H*0.86f,W*0.82f,H*0.98f,g);}
    int eye=Mood.asleep(st)?1:st==5?2:(st==3||t-hop<1.2f)?3:((t%3.5f)<0.15f?1:0); int lk=((int)(t/1.6f)%4==1)?-1:((int)(t/1.6f)%4==3)?1:0;
    Pose ps=Toon.pose(t,eye,st==2&&((int)(t*5))%2==0||st==4?1:0,eye==1?0:lk); ps.lie=Mood.asleep(st);
    if(mode==1||st==3)ps.walk=t*2.4f; ps.face=1; float j=t-hop<0.6f?(float)Math.sin((t-hop)/0.6f*Math.PI)*H*0.12f:0;
    if(Pet.pixel(ctx)&&mode==0&&!ps.lie)ps.head=true;
    Pet.draw(ctx,c,W/2,H*0.93f-j,H*(Pet.pixel(ctx)?0.86f:0.8f),ps,this);
    if(t-hop<1.4f){g.setColor(0xFFD98C8C);float k=(t-hop)/1.4f;g.setAlpha((int)(255*(1-k)));g.setTextSize(H*0.12f);c.drawText("♥",W*0.62f,H*(0.35f-k*0.2f),g);c.drawText("♥",W*0.32f,H*(0.42f-k*0.25f),g);g.setAlpha(255);}
    if(ps.lie){g.setColor(0xFFA8B8D0);for(int i=0;i<3;i++){float k=((t*0.5f+i*0.33f)%1f);g.setAlpha((int)(255*(1-k)));g.setTextSize(H*(0.08f+k*0.06f));c.drawText("z",W*0.62f+k*W*0.08f,H*(0.45f-k*0.25f),g);}g.setAlpha(255);}
    postInvalidateOnAnimation(); }
}
