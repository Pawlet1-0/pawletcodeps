package com.pawlet.islandpet;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.os.Bundle;import android.view.*;import android.widget.*;import java.util.*;
public class EditorActivity extends Activity {
  SharedPreferences sp; GridView grid; int color=1; int tool=0; boolean mirror=true; final ArrayList<String> undo=new ArrayList<>(); LinearLayout tools,pal; TextView mirrorB;
  static final String[] TOOLS={"Kalem","Silgi","Kova"};
  @Override protected void onCreate(Bundle b){super.onCreate(b);Ui.init(this);sp=getSharedPreferences("p",0);getWindow().setStatusBarColor(Ui.BG);getWindow().setNavigationBarColor(Ui.BG);
    LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);Ui.edge(root);Pix.loadPal(this);
    LinearLayout top=Ui.row(this);top.setPadding(Ui.dp(18),Ui.dp(14),Ui.dp(18),Ui.dp(8));TextView ttl=Ui.text(this,"Hayvanını çiz",20,Ui.TEXT,true);top.addView(ttl,new LinearLayout.LayoutParams(0,-2,1));
    top.addView(Ui.btn(this,"Kapat",this::finish));root.addView(top);
    TextView hint=Ui.text(this,"Gözleri sağdaki göz renkleri (12-15. kutular) ile boya → göz kırpar, uyur. Bir renk kutusuna uzun bas → kendi rengini seç.",12.5f,Ui.SUB,false);hint.setPadding(Ui.dp(18),0,Ui.dp(18),Ui.dp(10));root.addView(hint);
    String data=sp.getString("custom",null); if(data==null||data.length()!=Pix.EW*Pix.EH)data=Pix.template(this);
    grid=new GridView(this,data);LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-1,0,1);gl.setMargins(Ui.dp(12),0,Ui.dp(12),0);root.addView(grid,gl);
    tools=Ui.row(this);tools.setPadding(Ui.dp(12),Ui.dp(12),Ui.dp(12),0);root.addView(tools);
    pal=Ui.row(this);HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.setPadding(Ui.dp(12),Ui.dp(12),Ui.dp(12),0);hs.addView(pal);root.addView(hs);
    LinearLayout act=Ui.row(this);act.setPadding(Ui.dp(12),Ui.dp(14),Ui.dp(12),0);
    add(act,Ui.btn(this,"Geri al",()->{if(!undo.isEmpty()){grid.set(undo.remove(undo.size()-1));}}));
    add(act,Ui.btn(this,"Temizle",()->{push();grid.set(repeat('.',Pix.EW*Pix.EH));}));
    add(act,Ui.btn(this,"Şablon",()->{push();String c=sp.getString("custom",null);int s0=sp.getInt("species",0);sp.edit().putInt("species",s0==6?0:s0).commit();Pix.invalidate();grid.set(Pix.template(this));sp.edit().putInt("species",s0).commit();Pix.invalidate();}));
    TextView save=Ui.btn(this,"Kaydet",()->{String d=grid.data();if(Pix.decode(d)==null){Toast.makeText(this,"Önce bir şey çiz",Toast.LENGTH_SHORT).show();return;}
      sp.edit().putString("custom",d).putInt("species",6).putInt("style",1).apply();Pet.invalidate();CatWidget.refresh(this);Toast.makeText(this,"Hayvanın kaydedildi!",Toast.LENGTH_SHORT).show();Ads.maybeInter(this);finish();});
    save.setBackground(Ui.bg(Ui.ACC,0,10));save.setTextColor(Ui.ON_ACC);add(act,save);root.addView(act);
    setContentView(root);refreshTools();}
  static String repeat(char c,int n){char[] a=new char[n];Arrays.fill(a,c);return new String(a);}
  void add(LinearLayout r,View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(Ui.dp(4),0,Ui.dp(4),0);r.addView(v,lp);}
  void push(){undo.add(grid.data());if(undo.size()>40)undo.remove(0);}
  void refreshTools(){tools.removeAllViews();for(int i=0;i<3;i++){final int k=i;TextView b=Ui.btn(this,TOOLS[i],()->{tool=k;refreshTools();});if(k==tool){b.setBackground(Ui.bg(Ui.ACC,0,10));b.setTextColor(Ui.ON_ACC);}add(tools,b);}
    mirrorB=Ui.btn(this,mirror?"Ayna: açık":"Ayna: kapalı",()->{mirror=!mirror;refreshTools();});if(mirror){mirrorB.setTextColor(Ui.OK);}add(tools,mirrorB);
    pal.removeAllViews();for(int i=0;i<Pix.EDIT.length;i++){final int k=i;View v=new SwatchView(this,Pix.EDIT[i],Pix.EDIT[i],k==color&&tool!=1);v.setOnClickListener(x->{color=k;if(tool==1)tool=0;refreshTools();});v.setOnLongClickListener(x->{color=k;pickColor(k);return true;});
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(Ui.dp(38),Ui.dp(38));lp.setMargins(0,0,Ui.dp(6),0);pal.addView(v,lp);}}
  char cur(){return tool==1?'.':Character.forDigit(color,16);}
  void pickColor(int k){ HsvView hv=new HsvView(this,Pix.EDIT[k]); LinearLayout box=Ui.col(this); box.setPadding(Ui.dp(18),Ui.dp(8),Ui.dp(18),0); box.addView(hv,new LinearLayout.LayoutParams(-1,Ui.dp(240)));
    new android.app.AlertDialog.Builder(this,android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle("Renk seç").setView(box)
      .setPositiveButton("Tamam",(d,w)->{Pix.EDIT[k]=hv.color();Pix.savePal(this);Pix.invalidate();grid.invalidate();refreshTools();})
      .setNeutralButton("Varsayılan",(d,w)->{Pix.EDIT[k]=Pix.EDIT_DEF[k];Pix.savePal(this);Pix.invalidate();grid.invalidate();refreshTools();})
      .setNegativeButton("Vazgeç",null).show(); }
  /** piksel ızgarası */
  class GridView extends View{ char[] d; final Paint p=new Paint(); int lastX=-1,lastY=-1;
    GridView(Context c,String s){super(c);d=s.toCharArray();}
    void set(String s){d=s.toCharArray();invalidate();}
    String data(){return new String(d);}
    float cell(){return Math.min(getWidth()/(float)Pix.EW,getHeight()/(float)Pix.EH);}
    @Override protected void onDraw(Canvas c){float s=cell(),ox=(getWidth()-s*Pix.EW)/2,oy=(getHeight()-s*Pix.EH)/2;
      for(int y=0;y<Pix.EH;y++)for(int x=0;x<Pix.EW;x++){char ch=d[y*Pix.EW+x];int col=ch=='.'?(((x+y)%2==0)?0xFF17171B:0xFF1D1D22):Pix.EDIT[Character.digit(ch,16)];p.setColor(col);c.drawRect(ox+x*s,oy+y*s,ox+(x+1)*s,oy+(y+1)*s,p);}
      p.setColor(0x22FFFFFF);for(int x=0;x<=Pix.EW;x++)c.drawRect(ox+x*s,oy,ox+x*s+1,oy+Pix.EH*s,p);for(int y=0;y<=Pix.EH;y++)c.drawRect(ox,oy+y*s,ox+Pix.EW*s,oy+y*s+1,p);
      if(mirror){p.setColor(0x55C9CDD4);c.drawRect(ox+Pix.EW*s/2-1,oy,ox+Pix.EW*s/2+1,oy+Pix.EH*s,p);}}
    @Override public boolean onTouchEvent(MotionEvent e){float s=cell(),ox=(getWidth()-s*Pix.EW)/2,oy=(getHeight()-s*Pix.EH)/2;int x=(int)((e.getX()-ox)/s),y=(int)((e.getY()-oy)/s);
      if(e.getAction()==MotionEvent.ACTION_DOWN){push();lastX=lastY=-1;}
      if(x<0||y<0||x>=Pix.EW||y>=Pix.EH)return true; if(x==lastX&&y==lastY)return true; lastX=x;lastY=y;
      char ch=cur(); if(tool==2){fill(x,y,ch);if(mirror)fill(Pix.EW-1-x,y,ch);} else{d[y*Pix.EW+x]=ch;if(mirror)d[y*Pix.EW+(Pix.EW-1-x)]=ch;}
      invalidate();return true;}
    void fill(int x,int y,char ch){char from=d[y*Pix.EW+x];if(from==ch)return;ArrayDeque<int[]> q=new ArrayDeque<>();q.add(new int[]{x,y});
      while(!q.isEmpty()){int[] a=q.poll();int X=a[0],Y=a[1];if(X<0||Y<0||X>=Pix.EW||Y>=Pix.EH)continue;if(d[Y*Pix.EW+X]!=from)continue;d[Y*Pix.EW+X]=ch;
        q.add(new int[]{X+1,Y});q.add(new int[]{X-1,Y});q.add(new int[]{X,Y+1});q.add(new int[]{X,Y-1});}}
  }
}
/** HSV renk seçici: üstte doygunluk/parlaklık karesi, altta renk tonu şeridi, sağda önizleme */
class HsvView extends View{ final float[] hsv=new float[3]; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); int drag;
  HsvView(Context c,int col){super(c);Color.colorToHSV(col,hsv);}
  int color(){return Color.HSVToColor(hsv);}
  @Override protected void onDraw(Canvas c){ float W=getWidth(),H=getHeight(),d=Ui.D,bar=26*d,gap=12*d,sq=H-bar-gap,sw=W-70*d;
    p.setShader(new LinearGradient(0,0,sw,0,0xFFFFFFFF,Color.HSVToColor(new float[]{hsv[0],1,1}),Shader.TileMode.CLAMP));c.drawRoundRect(0,0,sw,sq,10*d,10*d,p);
    p.setShader(new LinearGradient(0,0,0,sq,0x00000000,0xFF000000,Shader.TileMode.CLAMP));c.drawRoundRect(0,0,sw,sq,10*d,10*d,p);
    int[] hues=new int[7];for(int i=0;i<7;i++)hues[i]=Color.HSVToColor(new float[]{i*60f,1,1});p.setShader(new LinearGradient(0,0,W,0,hues,null,Shader.TileMode.CLAMP));c.drawRoundRect(0,sq+gap,W,H,8*d,8*d,p);p.setShader(null);
    p.setColor(color());c.drawRoundRect(sw+14*d,0,W,sq,10*d,10*d,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*d);p.setColor(0xFFFFFFFF);c.drawCircle(hsv[1]*sw,(1-hsv[2])*sq,9*d,p);float hx=hsv[0]/360f*W;c.drawRoundRect(hx-4*d,sq+gap-3*d,hx+4*d,H+3*d,3*d,3*d,p);p.setStyle(Paint.Style.FILL);}
  @Override public boolean onTouchEvent(MotionEvent e){ float W=getWidth(),H=getHeight(),d=Ui.D,bar=26*d,gap=12*d,sq=H-bar-gap,sw=W-70*d; getParent().requestDisallowInterceptTouchEvent(true);
    if(e.getActionMasked()==MotionEvent.ACTION_DOWN)drag=e.getY()>sq+gap/2?2:1;
    if(drag==1){hsv[1]=Math.max(0,Math.min(1,e.getX()/sw));hsv[2]=1-Math.max(0,Math.min(1,e.getY()/sq));} else hsv[0]=Math.max(0,Math.min(359.9f,e.getX()/W*360));
    invalidate();return true;}
}
