package com.pawlet.islandpet;
import android.accessibilityservice.AccessibilityService;import android.content.res.Configuration;import android.widget.*;import android.content.*;import android.graphics.PixelFormat;import android.os.Build;import android.view.*;import android.view.accessibility.*;import android.view.inputmethod.*;import java.util.*;
/** Ekranın üstünde (kameranın yanında) hayvanı gösterir; Instagram/TikTok süre sınırını uygular.
 *  Hiçbir ekran içeriği kaydedilmez veya cihaz dışına gönderilmez. */
public class PetAccessibility extends AccessibilityService implements SharedPreferences.OnSharedPreferenceChangeListener {
  WindowManager wm; PetView v; View panel; WindowManager.LayoutParams lp; SharedPreferences sp; final Set<String> imes=new HashSet<>(); float d;
  @Override protected void onServiceConnected(){ Crash.install(this); Hub.svc=this; Diag.add(this,"servis başladı"); d=getResources().getDisplayMetrics().density; sp=getSharedPreferences("p",0); sp.registerOnSharedPreferenceChangeListener(this);
    wm=(WindowManager)getSystemService(WINDOW_SERVICE); Ui.init(this); v=new PetView(this); v.setOnClickListener(x->{if(Hub.editing)return; if(Island.active())Island.dismiss(); else togglePanel();}); v.onCollapsed=this::collapsed;
    v.setOnLongClickListener(x->{if(!Hub.editing){x.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);startEdit();}return true;});
    v.setOnTouchListener(this::drag); lp=params(); apply(); wm.addView(v,lp);
    try{for(InputMethodInfo i:((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).getInputMethodList())imes.add(i.getPackageName());}catch(Throwable t){}
    h.post(sec);
    IntentFilter bf=new IntentFilter(Intent.ACTION_BATTERY_CHANGED); bf.addAction(Intent.ACTION_POWER_CONNECTED); bf.addAction(Intent.ACTION_POWER_DISCONNECTED);
    if(Build.VERSION.SDK_INT>=33)registerReceiver(batt,bf,Context.RECEIVER_NOT_EXPORTED); else registerReceiver(batt,bf); }
  // ---- Akıllı Ada: pil ve şarj
  int lastLevel=-1; boolean wasCharging, fullShown, lowShown;
  final BroadcastReceiver batt=new BroadcastReceiver(){ public void onReceive(Context c,Intent i){ try{ battery(i);}catch(Throwable t){Crash.log(c,"pil",t);} } };
  void battery(Intent i){ String a=i.getAction(); int lv=Island.battery(this);
    if(Intent.ACTION_POWER_CONNECTED.equals(a)){ fullShown=false; lowShown=false; Mood.eatUntil=System.currentTimeMillis()+6000;
      Island.post(this,"charge",Island.A_EAT,"Şarja takıldı","Mama zamanı! Afiyetle yiyorum","%"+lv,0xFF8FD18A,lv/100f,6000,15000); return; }
    if(Intent.ACTION_POWER_DISCONNECTED.equals(a)){ NativeIsland.cancel(this); wasCharging=false; return; }
    int st=i.getIntExtra(android.os.BatteryManager.EXTRA_STATUS,-1); boolean ch=st==android.os.BatteryManager.BATTERY_STATUS_CHARGING||st==android.os.BatteryManager.BATTERY_STATUS_FULL;
    int l=i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL,-1),sc=i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE,100); if(l>=0)lv=Math.round(l*100f/sc);
    if(ch&&lv!=lastLevel&&Island.on(this)&&Island.catOn(this,"charge")&&NativeIsland.supported(this)&&(Island.mode(this)==2||Island.mode(this)==3)){ Island.Ev e=new Island.Ev(); e.cat="charge";e.title="Şarj oluyor · %"+lv;e.sub=lv>=100?"Doydum!":"Hayvanın mama yiyor";e.right="%"+lv;e.progress=lv/100f;e.dur=0; NativeIsland.show(this,e);}
    if(ch&&lv>=100&&!fullShown){fullShown=true;Island.post(this,"charge",Island.A_FULL,"Şarj tamam","Karnım tıka basa doydu!","%100",0xFF8FD18A,1f,5000,0);}
    if(!ch&&lv<=15&&lastLevel>15&&!lowShown){lowShown=true;Island.post(this,"battery",Island.A_HUNGRY,"Pil %"+lv,"Karnım guruldadı… şarja takar mısın?","%"+lv,0xFFE57373,lv/100f,6000,30*60000L);}
    if(lv>20)lowShown=false; lastLevel=lv; wasCharging=ch; }
  // ---- Akıllı Ada: genişle / küçül
  boolean expanded;
  void expand(){ h.post(()->{ try{ if(v==null||Hub.editing||panel!=null||land()||!sp.getBoolean("on",true)){ if(!land()&&panel!=null){} Island.cur=null; return; }
      int[] sc=screen(); int cwid=expanded?(int)v.cw:lp.width, chei=expanded?(int)v.ch:lp.height; int pillCx=expanded?pillCenter:sc[0]/2+lp.x;
      int ew=Math.min(sc[0]-(int)(16*d),(int)(360*d)), eh=Math.max((int)(chei*2.2f),(int)(72*d)); eh=Math.min(eh,(int)(96*d));
      if(!expanded){pillCenter=pillCx;}
      lp.width=ew; lp.height=eh; int mx=(sc[0]-ew)/2; lp.x=Math.max(-mx,Math.min(mx,pillCx-sc[0]/2)); int left=mx+lp.x;
      v.geometry(cwid,chei,pillCx-left); expanded=true; wm.updateViewLayout(v,lp); v.invalidate(); }catch(Throwable t){Crash.log(this,"genişle",t);} }); }
  int pillCenter;
  void collapsed(){ if(!expanded)return; expanded=false; v.geometry(0,0,0); apply(); }
  /** kamera deliğine göre varsayılan konum (kullanıcı elle taşımadıysa) */
  void cutout(){ if(Build.VERSION.SDK_INT<29||land()||!sp.getBoolean("isl_cut",true)||sp.contains("x")||sp.contains("y"))return;
    try{ android.view.DisplayCutout dc=wm.getDefaultDisplay().getCutout(); if(dc==null)return; int[] sc=screen();
      for(android.graphics.Rect r:dc.getBoundingRects()){ if(r.top>(int)(10*d)||r.width()>sc[0]/2)continue;
        int cxr=r.centerX(), ch2=r.height(); lp.height=Math.max(lp.height,Math.min((int)(44*d),ch2+(int)(8*d)));
        lp.width=Math.max(lp.width,r.width()+lp.height*3);
        if(Math.abs(cxr-sc[0]/2)<sc[0]*0.08f)lp.x=cxr-sc[0]/2; else if(cxr<sc[0]/2)lp.x=(cxr-lp.height/2+lp.width/2)-sc[0]/2; else lp.x=(cxr+lp.height/2-lp.width/2)-sc[0]/2;
        lp.y=Math.max(0,r.centerY()-lp.height/2); Hub.cutout=Math.abs(cxr-sc[0]/2)<sc[0]*0.08f?"Ortada delik kamera":cxr<sc[0]/2?"Solda delik kamera":"Sağda delik kamera"; clamp(); return; }
      Hub.cutout="Çentik yok";
    }catch(Throwable t){Crash.log(this,"kesim",t);} }
  final android.os.Handler h=new android.os.Handler(android.os.Looper.getMainLooper()); long lastKick; int secN;
  final Runnable sec=this::second;
  void second(){ try{ boolean on=((android.os.PowerManager)getSystemService(POWER_SERVICE)).isInteractive(); String fg=Hub.fgPkg; String k=Usage.key(fg);
      if(Usage.tick(this,fg,on)&&k!=null&&System.currentTimeMillis()-lastKick>2500){ lastKick=System.currentTimeMillis(); performGlobalAction(GLOBAL_ACTION_HOME);
        String msg=Usage.name(k)+" süren doldu! "+(Usage.resetIn(this,k)/60000+1)+" dk ara ver";
        Hub.note(msg,0xFFD9A08A); Toast.makeText(this,"🐾 "+msg,Toast.LENGTH_LONG).show(); }
      if(++secN%60==1)CatWidget.refresh(this);
      if(secN%30==5)watch(fg,k);
    }catch(Throwable t){Crash.log(this,"saniye",t);} h.postDelayed(sec,1000); }
  /** ihtiyaç ve süre hatırlatmaları */
  void watch(String fg,String k){ Needs.update(this);
    if(Needs.food<25)Island.post(this,"hunger",Island.A_HUNGRY,"Acıktım!","Tokluk %"+Math.round(Needs.food)+" · beni besler misin?","🍖",0xFFF0B45A,-1,5500,2*3600000L);
    else if(Needs.fun<20)Island.post(this,"hunger",Island.A_SLEEPY,"Sıkıldım…","Biraz oynayalım mı?","🧶",0xFF9FB4E8,-1,5500,2*3600000L);
    else if(Needs.food>85&&Needs.fun>85&&Needs.energy>60)Island.post(this,"happy",Island.A_HAPPY,"Çok mutluyum","İyi bakıyorsun bana ♥","♥",0xFFF08AA8,-1,4500,4*3600000L);
    if(k!=null){ int lim=Usage.limitMin(this,k); long ss=Usage.sess(this,k); if(lim>0&&ss>=lim*60L*0.8f&&ss<lim*60L){ long left=(lim*60L-ss)/60+1;
        Island.post(this,"social",Island.A_BELL,"Mola zamanı yaklaşıyor",Usage.name(k)+" sınırına "+left+" dk kaldı","⏰",0xFF9FB4E8,ss/(lim*60f),5500,15*60000L);} }
    Quests.check(this); }
  final Map<String,Integer> lastIdx=new HashMap<>(); final Map<String,Integer> lastSy=new HashMap<>(); long lastReel, lastDiag, lastTt; int ttAcc;
  /** Reels / TikTok videosu geçişini sayar. Instagram: Reels listesindeki konum değişimi. TikTok: tam ekran kaydırma (konum, kaydırma miktarı ya da sıra değişimi). */
  void scrolled(AccessibilityEvent e){ String pk=e.getPackageName()==null?null:e.getPackageName().toString(); String k=Usage.key(pk); if(k==null)return;
    int[] sc=screen(); long now=System.currentTimeMillis(); AccessibilityNodeInfo n=e.getSource(); String id=null; int h=-1;
    try{ if(n!=null){id=n.getViewIdResourceName(); android.graphics.Rect b=new android.graphics.Rect(); n.getBoundsInScreen(b); h=b.height();} }catch(Throwable t){} finally{ try{if(n!=null)n.recycle();}catch(Throwable t){} }
    CharSequence cl=e.getClassName(); String cls=cl==null?"":cl.toString(); int idx=e.getFromIndex(), sy=e.getScrollY(), dy=Build.VERSION.SDK_INT>=28?e.getScrollDeltaY():0;
    if(k.equals("tt")&&now-lastDiag>1500&&sp.getBoolean("ttDiag",false)){lastDiag=now;Diag.add(this,"TT "+cls.replaceAll(".*\\.","")+" id="+(id==null?"-":id.replaceAll(".*/",""))+" h="+h+" idx="+idx+" sy="+sy+" dy="+dy+" n="+e.getItemCount());}
    boolean step=false;
    if(k.equals("ig")){ if(id==null||!(id.contains("clips")||id.contains("reel")))return; Integer last=lastIdx.get(pk); if(idx>=0&&last!=null&&idx!=last)step=true; if(idx>=0)lastIdx.put(pk,idx); }
    else { if(now-lastTt>800)ttAcc=0; lastTt=now; if(h>=0&&h<sc[1]*0.5f)return; // yorumlar, profil ızgarası gibi küçük listeleri sayma
      Integer last=lastIdx.get(pk), lsy=lastSy.get(pk);
      if(idx>=0&&last!=null&&idx!=last)step=true;
      else if(Math.abs(dy)>sc[1]*0.25f)step=true;
      else if(sy>0&&lsy!=null&&lsy>0&&Math.abs(sy-lsy)>sc[1]*0.4f)step=true;
      else if(dy!=0){ttAcc+=dy;if(Math.abs(ttAcc)>sc[1]*0.5f){step=true;}}
      if(idx>=0)lastIdx.put(pk,idx); if(sy>0)lastSy.put(pk,sy); }
    if(step&&now-lastReel>650){Usage.reel(this,k);lastReel=now;ttAcc=0;} }
  WindowManager.LayoutParams params(){ WindowManager.LayoutParams p=new WindowManager.LayoutParams(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT);
    p.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL; if(Build.VERSION.SDK_INT>=28)p.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; return p;}
  boolean land(){return getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;}
  String k(String key){return land()?key+"_l":key;}
  int g(String key,int def){if(land()){int ld=key.equals("y")?4:key.equals("x")?0:sp.getInt(key,def);return sp.getInt(k(key),ld);}return sp.getInt(key,def);}
  @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);try{if(v!=null){if(Hub.editing)endEdit();moved=false;if(panel!=null)togglePanel();apply();}}catch(Throwable t){Crash.log(this,"döndürme",t);}}
  // ---- düzenleme modu (adaya basılı tut)
  View tools; float downX,downY; int startX,startY; boolean moved;
  boolean drag(View view,MotionEvent e){ if(!Hub.editing)return false;
    switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:downX=e.getRawX();downY=e.getRawY();startX=lp.x;startY=lp.y;moved=false;return true;
      case MotionEvent.ACTION_MOVE:lp.x=startX+(int)(e.getRawX()-downX);lp.y=startY+(int)(e.getRawY()-downY);moved=true;clamp();wm.updateViewLayout(v,lp);return true;
      case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:save();return true;}return true;}
  int[] screen(){ if(Build.VERSION.SDK_INT>=30){android.graphics.Rect b=wm.getCurrentWindowMetrics().getBounds();return new int[]{b.width(),b.height()};}
    android.util.DisplayMetrics m=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(m);return new int[]{m.widthPixels,m.heightPixels};}
  boolean clamp(){ int[] sc=screen(); int ox=lp.x,oy=lp.y; lp.width=Math.min(lp.width,sc[0]); lp.height=Math.min(lp.height,sc[1]);
    int mx=Math.max(0,(sc[0]-lp.width)/2); lp.x=Math.max(-mx,Math.min(mx,lp.x)); lp.y=Math.max(0,Math.min(sc[1]-lp.height,lp.y)); return ox!=lp.x||oy!=lp.y; }
  void save(){sp.edit().putInt(k("x"),Math.round(lp.x/d)).putInt(k("y"),Math.round(lp.y/d)).putInt(k("w"),Math.round(lp.width/d)).putInt(k("h"),Math.round(lp.height/d)).apply();}
  void size(int dw,int dh){lp.width=Math.max((int)(80*d),Math.min((int)(360*d),lp.width+(int)(dw*d)));lp.height=Math.max((int)(20*d),Math.min((int)(64*d),lp.height+(int)(dh*d)));clamp();wm.updateViewLayout(v,lp);save();}
  void startEdit(){ if(panel!=null)togglePanel(); Hub.editing=true;
    LinearLayout c=Ui.col(this);c.setBackground(Ui.bg(0xF7FFF8EC,Ui.LINE,18));c.setPadding((int)(16*d),(int)(14*d),(int)(16*d),(int)(14*d));
    c.addView(Ui.text(this,"Adayı düzenle",17,Ui.TEXT,true));TextView hnt=Ui.text(this,"Adayı parmağınla sürükleyip kameranın üstüne taşı."+(land()?"\nYatay ekran için ayrı kaydedilir.":""),12.5f,Ui.SUB,false);hnt.setPadding(0,(int)(4*d),0,(int)(8*d));c.addView(hnt);
    c.addView(sizeRow("Genişlik",()->size(-10,0),()->size(10,0)));c.addView(sizeRow("Yükseklik",()->size(0,-2),()->size(0,2)));
    LinearLayout r=Ui.row(this);r.setPadding(0,(int)(12*d),0,0);
    r.addView(Ui.btn(this,"Sıfırla",()->{sp.edit().remove(k("x")).remove(k("y")).remove(k("w")).remove(k("h")).apply();moved=false;apply();}),new LinearLayout.LayoutParams(0,-2,1));
    r.addView(new View(this),new LinearLayout.LayoutParams((int)(10*d),1));
    TextView done=Ui.btn(this,"Bitti",this::endEdit);done.setBackground(Ui.bg(Ui.ACC,0,10));done.setTextColor(Ui.ON_ACC);r.addView(done,new LinearLayout.LayoutParams(0,-2,1));c.addView(r);
    WindowManager.LayoutParams p=params();p.gravity=Gravity.CENTER;p.width=(int)(280*d);p.height=WindowManager.LayoutParams.WRAP_CONTENT;tools=c;wm.addView(c,p);Ui.pop(c);}
  LinearLayout sizeRow(String name,Runnable minus,Runnable plus){LinearLayout r=Ui.row(this);r.setPadding(0,(int)(6*d),0,(int)(6*d));
    r.addView(Ui.text(this,name,14.5f,Ui.TEXT,false),new LinearLayout.LayoutParams(0,-2,1));
    TextView m=Ui.btn(this,"−",minus);m.setTextSize(18);r.addView(m,new LinearLayout.LayoutParams((int)(52*d),(int)(40*d)));
    r.addView(new View(this),new LinearLayout.LayoutParams((int)(8*d),1));
    TextView pl=Ui.btn(this,"+",plus);pl.setTextSize(18);r.addView(pl,new LinearLayout.LayoutParams((int)(52*d),(int)(40*d)));return r;}
  void endEdit(){Hub.editing=false;if(tools!=null){try{wm.removeView(tools);}catch(Throwable t){}tools=null;}save();}
  void apply(){ if(expanded)return; lp.width=(int)(g("w",170)*d);lp.height=(int)(g("h",34)*d);lp.y=(int)(g("y",6)*d);lp.x=(int)(g("x",0)*d); cutout(); clamp();
    v.setVisibility(sp.getBoolean("on",true)?View.VISIBLE:View.GONE);
    if(v.isAttachedToWindow()&&!(Hub.editing&&moved))wm.updateViewLayout(v,lp); if(panel!=null&&!sp.getBoolean("on",true))togglePanel(); }
  public void onSharedPreferenceChanged(SharedPreferences s,String key){ if(key==null||key.startsWith("n_")||key.startsWith("u_")||key.startsWith("h_")||key.startsWith("q")||key.startsWith("hs_")||key.startsWith("unl_")||key.equals("coins")||key.equals("diag")||key.equals("crash"))return;
    if(key.equals("species")||key.equals("style")||key.equals("pal")||key.equals("eye")||key.equals("pattern")||key.equals("acc")||key.startsWith("c_")||key.equals("custom")||key.equals("epal"))Pet.invalidate(); if(!Hub.editing)apply();}
  /** adaya dokununca açılan hayvan paneli */
  void togglePanel(){ v.poke(); if(panel!=null){View pn=panel;panel=null;pn.animate().alpha(0).scaleX(0.92f).scaleY(0.92f).setDuration(140).withEndAction(()->{try{wm.removeView(pn);}catch(Throwable t){}}).start();return;}
    int[] sc=screen(); LinearLayout c=Ui.col(this); c.setBackground(Ui.bg(0xF7FFF8EC,Ui.LINE,26)); c.setPadding((int)(18*d),(int)(14*d),(int)(18*d),(int)(16*d));
    c.addView(new StageView(this,0),new LinearLayout.LayoutParams(-1,(int)(130*d)));
    int st=Mood.get(this); TextView m=Ui.text(this,Mood.TXT[st],18,Mood.COL[st],true); m.setGravity(Gravity.CENTER); c.addView(m);
    String u=Mood.until(this,st); if(!u.isEmpty()){TextView ut=Ui.text(this,u,12.5f,Ui.SUB,false);ut.setGravity(Gravity.CENTER);c.addView(ut);}
    String[] nm={"Tokluk","Neşe","Enerji"}; for(int i=0;i<3;i++){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,(int)(30*d));l.topMargin=(int)(8*d);c.addView(new NeedBar(this,i,nm[i]),l);}
    LinearLayout r=Ui.row(this); r.setPadding(0,(int)(14*d),0,0);
    String[] an={"🍖 Besle","🧶 Oyna","🤍 Sev"}; Runnable[] ar={()->{Needs.feed(this);Hub.note("Afiyet olsun!",0xFFA9C4A0);},()->{Needs.play(this);Hub.note("Yaşasın, oyun!",0xFFD9C08A);},()->Needs.pet(this)};
    for(int i=0;i<3;i++){TextView b=Ui.btn(this,an[i],ar[i]);LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-2,1);if(i>0)l.leftMargin=(int)(8*d);r.addView(b,l);} c.addView(r);
    String sk=Usage.key(Hub.fgPkg); if(sk!=null){long[] uv=Usage.get(this,sk);TextView so=Ui.text(this,Usage.name(sk)+" bugün: "+uv[1]+(sk.equals("ig")?" Reels":" video")+" · "+Usage.fmt(uv[0]),12.5f,Ui.SUB,false);so.setGravity(Gravity.CENTER);so.setPadding(0,(int)(12*d),0,0);c.addView(so);}
    TextView close=Ui.text(this,"kapatmak için adaya dokun",11,Ui.MUTED,false);close.setGravity(Gravity.CENTER);close.setPadding(0,(int)(10*d),0,0);c.addView(close);
    c.setOnClickListener(x->togglePanel());
    WindowManager.LayoutParams p=params(); p.width=Math.min(sc[0]-(int)(24*d),(int)(320*d)); p.height=WindowManager.LayoutParams.WRAP_CONTENT;
    p.y=Math.max((int)(8*d),lp.y+lp.height+(int)(8*d)); p.x=0; panel=c; wm.addView(c,p);
    c.setPivotY(0); c.setAlpha(0); c.setScaleX(0.9f); c.setScaleY(0.6f); c.animate().alpha(1).scaleX(1).scaleY(1).setDuration(300).setInterpolator(new android.view.animation.OvershootInterpolator(1.2f)).start(); }
  @Override public void onAccessibilityEvent(AccessibilityEvent e){ try{ ev(e);}catch(Throwable t){Crash.log(this,"olay",t);} }
  void ev(AccessibilityEvent e){ if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_SCROLLED){scrolled(e);return;} if(e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||e.getPackageName()==null)return;
    String pk=e.getPackageName().toString();
    if(pk.equals(getPackageName())||pk.equals("com.android.systemui")||pk.equals("android")||imes.contains(pk))return;
    if(pk.equals(Hub.fgPkg))return; Hub.fgPkg=pk; }
  @Override public void onInterrupt(){}
  @Override public void onDestroy(){ h.removeCallbacks(sec); try{unregisterReceiver(batt);}catch(Throwable t){} NativeIsland.cancel(this); Usage.save(this); Needs.save(this); Hub.svc=null; Hub.editing=false;try{if(tools!=null)wm.removeView(tools);if(panel!=null)wm.removeView(panel);if(v!=null)wm.removeView(v);}catch(Throwable t){} super.onDestroy(); }
}
