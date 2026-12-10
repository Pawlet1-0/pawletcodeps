package com.pawlet.islandpet;
import android.app.*;import android.content.*;import android.graphics.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;import java.util.*;
public class MainActivity extends Activity {
  SharedPreferences sp; LinearLayout page; ScrollView scroll; int tab=0,stab=0,qtab=0,range=1; final Handler h=new Handler(Looper.getMainLooper()); final List<Runnable> live=new ArrayList<>();
  final TextView[] navT=new TextView[5],navI=new TextView[5]; final LinearLayout[] navB=new LinearLayout[5]; FrameLayout adBox; RoomView room; boolean roomEdit; View banner; int adTries;
  TextView lvT,coinT; PetView inApp,animPrev; int pendSp=-1; boolean pinOk;
  final Runnable tick=new Tick(this);
  @Override protected void onCreate(Bundle b){super.onCreate(b);Ui.init(this);Crash.install(this);sp=getSharedPreferences("p",0);
    FrameLayout outer=new FrameLayout(this);
    LinearLayout root=Ui.col(this);root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xFFCFE6F2,0xFFF7EBD7,0xFFF3E2C6}));
    root.addView(topBar(),new LinearLayout.LayoutParams(-1,-2));
    scroll=new ScrollView(this);scroll.setFillViewport(true);page=Ui.col(this);page.setPadding(0,0,0,Ui.dp(20));scroll.addView(page);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    adBox=new FrameLayout(this);root.addView(adBox,new LinearLayout.LayoutParams(-1,-2));
    LinearLayout nav=Ui.row(this);nav.setBackground(Ui.raised(0xFFE9C38E,Ui.WOOD_D,0));nav.setPadding(Ui.dp(6),Ui.dp(8),Ui.dp(6),Ui.dp(10));
    String[] ic={"🏠","🐾","🎮","📋","🛍"},nm={"Ev","Hayvan","Oyunlar","Görevler","Mağaza"};
    for(int i=0;i<5;i++){final int k=i;LinearLayout it=Ui.col(this);it.setGravity(Gravity.CENTER);it.setPadding(0,Ui.dp(6),0,Ui.dp(8));navI[i]=Ui.text(this,ic[i],20,Ui.TEXT,false);navT[i]=Ui.text(this,nm[i],11.5f,Ui.TEXT,true);
      navI[i].setGravity(Gravity.CENTER);it.addView(navI[i]);it.addView(navT[i]);it.setOnClickListener(v->go(k));it.setOnTouchListener(Ui.PRESS);navB[i]=it;
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(Ui.dp(3),0,Ui.dp(3),0);nav.addView(it,lp);}
    root.addView(nav,new LinearLayout.LayoutParams(-1,-2));
    Ui.edge(root); outer.addView(root);
    // ada kapalıyken Akıllı Ada olaylarını uygulama içinde göster
    inApp=new PetView(this); inApp.setVisibility(View.GONE); FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(-1,Ui.dp(92),Gravity.TOP|Gravity.CENTER_HORIZONTAL); il.topMargin=Ui.dp(34); il.leftMargin=Ui.dp(8); il.rightMargin=Ui.dp(8); outer.addView(inApp,il);
    inApp.onCollapsed=()->inApp.setVisibility(View.GONE);
    InApp.listener=()->h.post(()->{ if(svcOn())return; inApp.setVisibility(View.VISIBLE); inApp.post(()->{inApp.geometry(Ui.dp(170),Ui.dp(34),inApp.getWidth()/2f);}); });
    setContentView(outer);
    Billing.get(this).onChange=()->{ if(Store.premium(this)&&banner!=null){adBox.removeAllViews();banner=null;} if(tab==4||tab==1)render(); };
    Ads.start(this); h.postDelayed(this::tryBanner,1200); render();}
  View topBar(){ LinearLayout r=Ui.row(this); r.setPadding(Ui.dp(14),Ui.dp(10),Ui.dp(14),Ui.dp(6));
    lvT=pill("★ 1",0xFFFFE9A8,0xFFE0B040); r.addView(lvT); r.addView(new View(this),new LinearLayout.LayoutParams(Ui.dp(8),1));
    coinT=pill("🪙 0",0xFFFFF3C4,0xFFE0B040); r.addView(coinT); coinT.setOnClickListener(v->{tab=3;qtab=0;render();});
    r.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
    TextView st=pill("📊",0xFFFFF8EC,Ui.BTN_D); st.setOnClickListener(v->{tab=3;qtab=1;render();}); r.addView(st); r.addView(new View(this),new LinearLayout.LayoutParams(Ui.dp(8),1));
    TextView gear=pill("⚙",0xFFFFF8EC,Ui.BTN_D); gear.setOnClickListener(v->{if(roomEdit)endRoomEdit();tab=5;render();scroll.scrollTo(0,0);}); r.addView(gear); return r; }
  TextView pill(String s,int face,int shade){TextView t=Ui.text(this,s,15,Ui.TEXT,true);t.setBackground(Ui.raised(face,shade,18));t.setPadding(Ui.dp(12),Ui.dp(5),Ui.dp(12),Ui.dp(8));t.setGravity(Gravity.CENTER);t.setOnTouchListener(Ui.PRESS);return t;}
  void tryBanner(){ if(isFinishing()||banner!=null||Store.premium(this))return; View v=Ads.banner(this); if(v!=null){banner=v;adBox.addView(v);} else if(++adTries<15)h.postDelayed(this::tryBanner,2000); }
  @Override protected void onResume(){super.onResume();Pet.invalidate();Billing.get(this).restore();if(room!=null)room.reload();render();h.removeCallbacks(tick);h.post(tick);}
  @Override protected void onPause(){super.onPause();h.removeCallbacks(tick);Needs.save(this);}
  @Override protected void onStop(){super.onStop();Icons.apply(this);}
  @Override protected void onDestroy(){InApp.listener=null;super.onDestroy();}
  @Override public void onBackPressed(){ if(tab!=0){go(0);return;} super.onBackPressed(); }
  void go(int k){ if(roomEdit)endRoomEdit(); tab=k;render();scroll.scrollTo(0,0); if(k<5)Ui.pop(navB[k]); }
  void render(){ live.clear();page.removeAllViews(); animPrev=null;
    for(int i=0;i<5;i++){boolean on=i==tab;navB[i].setBackground(on?Ui.raised(0xFFFFF8EC,Ui.BTN_D,16):null);navT[i].setTextColor(on?Ui.ACC:Ui.TEXT);}
    if(tab==0)home();else if(tab==1)pet();else if(tab==2)games();else if(tab==3)quests();else if(tab==4)shop();else settings();
    live.add(()->{Needs.update(this);lvT.setText("★ "+Needs.level);coinT.setText("🪙 "+String.format(new Locale("tr"),"%,d",Coins.get(this)));});
    for(Runnable r:live)r.run(); Ui.enter(page); }
  // ---------- ortak
  void header(String title,String sub){LinearLayout r=Ui.col(this);r.setGravity(Gravity.CENTER);r.setPadding(Ui.dp(20),Ui.dp(8),Ui.dp(20),Ui.dp(6));
    TextView t=Ui.text(this,title,21,0xFFFFFFFF,true);t.setBackground(Ui.raised(Ui.WOOD,Ui.WOOD_D,18));t.setPadding(Ui.dp(26),Ui.dp(7),Ui.dp(26),Ui.dp(11));t.setShadowLayer(Ui.dp(1.5f),0,Ui.dp(1),0x66000000);r.addView(t);
    if(sub!=null&&!sub.isEmpty()){TextView s=Ui.text(this,sub,13,Ui.SUB,false);s.setPadding(0,Ui.dp(6),0,0);s.setGravity(Gravity.CENTER);r.addView(s);}
    if(Store.premium(this)){TextView pr=Ui.text(this,"PREMIUM",10.5f,0xFF5A4210,true);pr.setBackground(Ui.bg(0xFFF2D27A,0,8));pr.setPadding(Ui.dp(8),Ui.dp(3),Ui.dp(8),Ui.dp(3));LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-2,-2);l.topMargin=Ui.dp(6);r.addView(pr,l);}
    page.addView(r);}
  TextView info(String s){TextView t=Ui.text(this,s,12.5f,Ui.SUB,false);t.setPadding(0,Ui.dp(8),0,0);t.setLineSpacing(0,1.25f);return t;}
  void open(Intent i){try{startActivity(i);}catch(Throwable t){toast("Bu ekran açılamadı");}}
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  boolean svcOn(){return Hub.svc!=null;}
  AlertDialog.Builder dlg(){return new AlertDialog.Builder(this,android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);}
  /** Google Play kuralı: erişilebilirlik izninden önce açık bilgilendirme */
  void accessibility(){ dlg().setTitle("Erişilebilirlik izni neden gerekli?")
      .setMessage("Pawlet bu izni yalnızca şunlar için kullanır:\n\n• Hayvanını ve Akıllı Ada'yı ekranın üstünde, kameranın yanında göstermek (diğer uygulamaların üstünde).\n• İsteğe bağlı: Instagram ve TikTok'ta kaç Reels/video izlediğini ve süreni saymak, koyduğun süre sınırı dolunca seni ana ekrana döndürmek.\n\nEkran içeriğin, yazdıkların, mesajların veya şifrelerin okunmaz. Hiçbir veri kaydedilip cihaz dışına gönderilmez; sayaçlar yalnızca telefonunda tutulur. İzni istediğin zaman Ayarlar'dan kapatabilirsin.")
      .setPositiveButton("Kabul et ve aç",(d,w)->{sp.edit().putBoolean("acc_ok",true).apply();toast("Yüklü uygulamalar → Pawlet → Aç");open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));})
      .setNegativeButton("Şimdi değil",null).show(); }
  void appInfo(){open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}
  void autostart(){Intent i=new Intent();i.setComponent(new ComponentName("com.miui.securitycenter","com.miui.permcenter.autostart.AutoStartManagementActivity"));
    try{startActivity(i);toast("Listede Pawlet'i aç");}catch(Throwable t){appInfo();}}
  LinearLayout.LayoutParams wlp(int i){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(i>0)lp.leftMargin=Ui.dp(8);return lp;}
  TextView primary(String s,Runnable r){return Ui.primary(this,s,r);}
  /** kilitli içerik: reklam izle, altınla aç ya da Premium */
  void locked(String key,String name){ int price=key.startsWith("sp_")?600:key.startsWith("an_")?250:350;
    dlg().setTitle("🔒 "+name).setMessage(name+" kilitli.\n\n▶ Kısa bir reklam izleyerek ücretsiz,\n🪙 "+price+" altınla (sende "+Coins.get(this)+" var)\nya da Premium ile hepsini bir kerede açabilirsin.")
      .setPositiveButton("▶ Reklam izle",(d,w)->watch(key,name)).setNeutralButton("🪙 "+price,(d,w)->{ if(Coins.spend(this,price)){unlockKey(key);toast(name+" açıldı! 🎉");render();} else toast("Yeterli altının yok. Görev ve oyunlarla kazanabilirsin."); })
      .setNegativeButton("Vazgeç",null).show(); }
  void unlockKey(String key){ if(key.startsWith("an_"))Anims.unlock(this,Anims.idx(key.substring(3))); else Store.unlock(this,key); }
  void watch(String key,String name){ if(!Ads.rewardReady()){Ads.loadReward(this);toast("Reklam hazırlanıyor, birkaç saniye sonra tekrar dene.");return;}
    Ads.showReward(this,()->{unlockKey(key);toast(name+" açıldı! 🎉");render();}); }
  // ---------- EV
  static final String[] SAY={"Zzz…","Bugün harika bir gün! ^.^","Nam nam, çok lezzetli!","Seni seviyorum ♥","Karnım acıktı… 🍖","Biraz dinlensem mi?","Kısa bir şekerleme…","Oyun oynamak istiyorum!"};
  void home(){ int st=Mood.get(this);
    if(!svcOn()){LinearLayout ob=Ui.card(this,"Başlarken");ob.addView(Ui.text(this,"Dostunu ekranının üstüne çıkar",16,Ui.TEXT,true));
      ob.addView(info("Akıllı Ada kameranın yanında durur: şarj, pil, açlık ve ödüllerde genişler. Dokununca hayvanın paneli açılır, basılı tutunca yerini ayarlarsın."));
      LinearLayout br=Ui.row(this);br.setPadding(0,Ui.dp(12),0,0);br.addView(primary("Adayı aç",this::accessibility));ob.addView(br);page.addView(ob);}
    LinearLayout rc=Ui.card(this,null); rc.setPadding(Ui.dp(10),Ui.dp(10),Ui.dp(10),Ui.dp(14));
    FrameLayout rf=new FrameLayout(this); rf.setBackground(Ui.bg(0xFF000000,0,16)); rf.setClipToOutline(true); room=new RoomView(this); room.editing=roomEdit; rf.addView(room);
    if(!roomEdit){
      TextView bub=Ui.text(this,SAY[st],12.5f,Ui.TEXT,true); bub.setBackground(Ui.bg2(0xF7FFFFFF,0xFFE6D3B3,14,1.5f)); bub.setPadding(Ui.dp(10),Ui.dp(5),Ui.dp(10),Ui.dp(6));
      FrameLayout.LayoutParams bl=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.START); bl.setMargins(Ui.dp(8),Ui.dp(8),Ui.dp(60),0); rf.addView(bub,bl);
      live.add(()->{int s=Mood.get(this);bub.setText(SAY[s]);});
      LinearLayout side=Ui.col(this); String[] si={"👕","🎮","😊"}; Runnable[] sr={()->go(1),()->go(2),()->{room.heartT=room.sec();Needs.pet(this);room.burst(0,room.catX,26,6);}};
      for(int i=0;i<3;i++){TextView b=Ui.text(this,si[i],17,Ui.TEXT,false);b.setGravity(Gravity.CENTER);b.setBackground(Ui.raised(i==0?0xFF7FA8E8:i==1?0xFF9C7CF0:0xFFF2C14E,i==0?0xFF5A82C4:i==1?Ui.ACC_D:0xFFC9962A,13));
        b.setOnTouchListener(Ui.PRESS);final int k=i;b.setOnClickListener(v->sr[k].run());LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(Ui.dp(38),Ui.dp(40));l.bottomMargin=Ui.dp(5);side.addView(b,l);}
      FrameLayout.LayoutParams sl=new FrameLayout.LayoutParams(-2,-2,Gravity.END|Gravity.CENTER_VERTICAL); sl.rightMargin=Ui.dp(6); rf.addView(side,sl);
    }
    rc.addView(rf);
    if(!roomEdit){
      LinearLayout cap=Ui.row(this); cap.setPadding(Ui.dp(6),Ui.dp(12),Ui.dp(6),0); TextView mood=Ui.text(this,"",16,Ui.TEXT,true); cap.addView(mood,new LinearLayout.LayoutParams(0,-2,1));
      TextView ed=Ui.btn(this,"✎ Odayı düzenle",this::startRoomEdit); ed.setTextSize(12.5f); cap.addView(ed); rc.addView(cap);
      live.add(()->{int s=Mood.get(this);mood.setText(Mood.TXT[s]+(Mood.until(this,s).isEmpty()?"":" · "+Mood.until(this,s)));mood.setTextColor(RoomArt.sh(Mood.COL[s],-0.35f));});
      String[] nm={"🍖 Tokluk","😊 Neşe","⚡ Enerji"}; LinearLayout nb=Ui.row(this); nb.setPadding(Ui.dp(6),Ui.dp(8),Ui.dp(6),0);
      for(int i=0;i<3;i++)nb.addView(new NeedBar(this,i,nm[i]),new LinearLayout.LayoutParams(0,Ui.dp(34),1){{if(nb.getChildCount()>0)leftMargin=Ui.dp(12);}});
      rc.addView(nb);
      LinearLayout ac=Ui.row(this); ac.setPadding(Ui.dp(2),Ui.dp(14),Ui.dp(2),0);
      ac.addView(action("🍖","Besle",()->{room.foodUntil=room.sec()+25;room.targetX=room.bowl()-7;Needs.feed(this);room.burst(1,room.bowl(),35,6);}),wlp(0));
      ac.addView(action("🧶","Oyun",()->{room.ballV=(room.ballX<60?1:-1)*80;Needs.play(this);room.burst(2,room.ballX,40,4);}),wlp(1));
      ac.addView(action("🌙","Uyut",()->{Needs.rest(this);toast("Kısa bir şekerleme yapıyor… 😴");}),wlp(2));
      ac.addView(action("🪮","Bakım",()->{Needs.groom(this);room.heartT=room.sec();room.burst(2,room.catX,30,8);room.burst(0,room.catX,26,3);}),wlp(3));
      rc.addView(ac); page.addView(rc);
    } else { page.addView(rc); roomEditor(); return; }
    // seviye
    LinearLayout lc=Ui.card(this,null); LinearLayout lr=Ui.row(this); TextView star=Ui.text(this,"★",26,0xFFE0A020,true); lr.addView(star);
    LinearLayout lcc=Ui.col(this); lcc.setPadding(Ui.dp(10),0,0,0); TextView lt=Ui.text(this,"",15.5f,Ui.TEXT,true); lcc.addView(lt);
    ProgressBar xb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); xb.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.ACC)); xb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE6D3B3)); lcc.addView(xb,new LinearLayout.LayoutParams(-1,Ui.dp(10)));
    TextView ls=Ui.text(this,"",12,Ui.SUB,false); lcc.addView(ls); lr.addView(lcc,new LinearLayout.LayoutParams(0,-2,1)); lc.addView(lr); page.addView(lc);
    live.add(()->{lt.setText("Seviye "+Needs.level+" · "+Needs.days(this)+". gün");xb.setMax(Needs.need(Needs.level));xb.setProgress(Needs.xp);ls.setText(Needs.xp+" / "+Needs.need(Needs.level)+" XP · Görevler: "+Quests.doneCount(this)+"/3");});
    lc.setOnClickListener(v->go(3));
    // sosyal medya
    LinearLayout soc=Ui.card(this,"Bugün · sosyal medya");
    for(String key:new String[]{"ig","tt"}){ if(soc.getChildCount()>1)soc.addView(Ui.sep(this));
      LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(10),0,Ui.dp(10));r.addView(Ui.dot(this,key.equals("ig")?0xFFE1306C:0xFF25C2C8));
      LinearLayout cc=Ui.col(this);cc.addView(Ui.text(this,Usage.name(key),15.5f,Ui.TEXT,true));TextView sub=Ui.text(this,"",12.5f,Ui.SUB,false);cc.addView(sub);r.addView(cc,new LinearLayout.LayoutParams(0,-2,1));
      LinearLayout rr=Ui.col(this);rr.setGravity(Gravity.END);TextView big=Ui.text(this,"",19,Ui.TEXT,true);big.setGravity(Gravity.END);rr.addView(big);TextView sm=Ui.text(this,"",12,Ui.SUB,false);sm.setGravity(Gravity.END);rr.addView(sm);r.addView(rr);soc.addView(r);
      live.add(()->{long[] v=Usage.get(this,key);int lim=Usage.limitMin(this,key);long ss=Usage.sess(this,key);
        big.setText(v[1]+(key.equals("ig")?" Reels":" video"));sm.setText("toplam "+Usage.fmt(v[0]));
        sub.setText(lim<=0?"Sınır yok · oturum "+Usage.fmt(ss):("Oturum "+Usage.fmt(ss)+" / "+lim+" dk"+(ss>=lim*60L?" · "+(Usage.resetIn(this,key)/60000+1)+" dk sonra açılır":"")));
        sub.setTextColor(lim>0&&ss>=lim*60L?Ui.BAD:Ui.SUB);});}
    LinearLayout sb=Ui.row(this);sb.setPadding(0,Ui.dp(8),0,0);sb.addView(Ui.btn(this,"Süre sınırı koy",()->{tab=5;stab=2;render();}),wlp(0));sb.addView(Ui.btn(this,"📊 İstatistik",()->{tab=3;qtab=1;render();}),wlp(1));soc.addView(sb);
    if(!svcOn())soc.addView(info("Sayım için ada açık olmalı."));
    page.addView(soc);
    LinearLayout pv=Ui.card(this,"Akıllı Ada");FrameLayout box=new FrameLayout(this);box.setBackground(Ui.bg(0xFF2A2430,0,16));
    PetView pet=new PetView(this);box.addView(pet,new FrameLayout.LayoutParams(Ui.dp(sp.getInt("w",170)),Ui.dp(sp.getInt("h",34)),Gravity.CENTER));pv.addView(box,new LinearLayout.LayoutParams(-1,Ui.dp(72)));
    pv.addView(info(svcOn()?"Ada açık. Şarja takınca, pil azalınca, acıkınca ve ödül kazanınca genişler.":"Ada kapalı. Açana kadar bildirimler uygulama içinde görünür."));
    LinearLayout pb=Ui.row(this);pb.setPadding(0,Ui.dp(10),0,0);pb.addView(Ui.btn(this,"▶ Önizle",()->Island.preview(this,0)),wlp(0));pb.addView(Ui.btn(this,"⚙ Ada ayarları",()->{tab=5;stab=1;render();scroll.scrollTo(0,0);}),wlp(1));pv.addView(pb);
    page.addView(pv);}
  LinearLayout action(String icon,String label,Runnable r){ LinearLayout b=Ui.col(this); b.setGravity(Gravity.CENTER); b.setBackground(Ui.raised(Ui.BTN,Ui.BTN_D,16)); b.setPadding(0,Ui.dp(8),0,Ui.dp(11));
    TextView i=Ui.text(this,icon,22,Ui.TEXT,false); i.setGravity(Gravity.CENTER); b.addView(i); TextView t=Ui.text(this,label,12.5f,Ui.TEXT,true); t.setGravity(Gravity.CENTER); b.addView(t);
    b.setOnClickListener(v->{r.run();Ui.pop(i);}); b.setOnTouchListener(Ui.PRESS); return b; }
  void startRoomEdit(){roomEdit=true;render();}
  void endRoomEdit(){roomEdit=false;Ads.maybeInter(this);}
  void roomEditor(){ room.onChange=null;
    LinearLayout e=Ui.card(this,"Odayı düzenle"); e.addView(info("Eşyaları odada parmağınla sağa sola sürükle. Aşağıdan eşya ekle ya da kaldır."));
    TextView it=Ui.text(this,"Eşyalar",13.5f,Ui.TEXT,false);it.setPadding(0,Ui.dp(12),0,Ui.dp(6));e.addView(it);
    LinearLayout row=null; for(int i=0;i<Furniture.IDS.length;i++){ String id=Furniture.IDS[i]; if(row==null||row.getChildCount()==3){row=Ui.row(this);row.setPadding(0,0,0,Ui.dp(6));e.addView(row);}
      boolean on=room.items.containsKey(id), has=Store.has(this,Furniture.key(id)); String nm=Furniture.NAMES[i];
      TextView ch=Ui.btn(this,(has?"":"🔒 ")+nm,()->{ if(!has){locked(Furniture.key(id),nm);return;} if(Furniture.required(id)){toast(nm+" odada kalmalı, sadece yerini değiştirebilirsin.");return;}
          if(room.items.containsKey(id))room.items.remove(id); else room.items.put(id,Math.max(0,60-Furniture.W[Furniture.idx(id)]/2)); Furniture.save(this,room.items); render(); });
      ch.setTextSize(12.5f); if(on){Ui.sel(ch,true);} row.addView(ch,wlp(row.getChildCount())); }
    while(row!=null&&row.getChildCount()<3)row.addView(new View(this),wlp(1));
    TextView wt=Ui.text(this,"Duvar",13.5f,Ui.TEXT,false);wt.setPadding(0,Ui.dp(12),0,0);e.addView(wt);
    e.addView(swatches("wall",Furniture.WALLS.length,i->Furniture.WALLS[i],i->RoomView.lighten(Furniture.WALLS[i],20),sp.getInt("wall",0)));
    e.addView(patRow("wallPat",Furniture.WPAT));
    TextView ft=Ui.text(this,"Zemin",13.5f,Ui.TEXT,false);ft.setPadding(0,Ui.dp(12),0,0);e.addView(ft);
    e.addView(swatches("floor",Furniture.FLOORS.length,i->Furniture.FLOORS[i],i->RoomView.lighten(Furniture.FLOORS[i],20),sp.getInt("floor",0)));
    e.addView(patRow("floorPat",Furniture.FPAT));
    LinearLayout br=Ui.row(this);br.setPadding(0,Ui.dp(14),0,0);
    br.addView(Ui.btn(this,"Varsayılana dön",()->{sp.edit().remove("room").remove("wall").remove("floor").remove("wallPat").remove("floorPat").apply();if(room!=null)room.reload();render();}),wlp(0));
    br.addView(primary("Bitti",()->{endRoomEdit();render();}),wlp(1)); e.addView(br); page.addView(e); }
  LinearLayout patRow(String key,String[] names){ LinearLayout r=Ui.row(this); r.setPadding(0,Ui.dp(8),0,0); int cur=sp.getInt(key,0);
    for(int i=0;i<names.length;i++){final int v=i; TextView ch=Ui.btn(this,names[i],()->pick(key,v)); ch.setTextSize(12f);
      if(i==cur){Ui.sel(ch,true);} r.addView(ch,wlp(i)); } return r; }
  // ---------- HAYVAN
  void pick(String key,int v){SharedPreferences.Editor e=sp.edit().putInt(key,v);
    if(key.equals("species")&&v!=6){e.putInt("pal",Toon.DEF_PAL[v]<0?0:Toon.DEF_PAL[v]).putInt("eye",Toon.DEF_EYE[v]).putInt("pattern",v==0?1:0);}
    e.apply();Pet.invalidate();CatWidget.refresh(this);if(key.startsWith("wall")||key.startsWith("floor")){if(room!=null)room.reload();}render();}

  static final String[] SP_DESC={"Meraklı, sevecen ve oyun oynamayı çok sever.","Sadık ve enerjik; top görünce yerinde duramaz.","Yumuşacık ve utangaç; havuca bayılır.","Kurnaz ve oyuncu; karda dalış yapar.","Sakin ve tatlı; bambu yerken çok mutlu.","Paytak paytak yürür, buzda kaymayı sever.","Kendi çizdiğin, sana özel dostun."};
  void pet(){ header("Hayvanım","Seç, boya, giydir ve adada oynat"); boolean pix=Pet.pixel(this); int cur=sp.getInt("species",0); if(pendSp<0)pendSp=cur;
    LinearLayout pv=Ui.card(this,null);LinearLayout stage=Ui.row(this);stage.setBackground(Ui.bg(0xFFFBEBD0,0,16));
    stage.addView(new StageView(this,1),new LinearLayout.LayoutParams(0,Ui.dp(150),1));stage.addView(new StageView(this,0),new LinearLayout.LayoutParams(0,Ui.dp(150),1));pv.addView(stage);
    LinearLayout sr=Ui.row(this);sr.setPadding(0,Ui.dp(12),0,0);String[] sn={"Çizgi film","Piksel"};
    for(int i=0;i<2;i++){final int k=i;TextView b=Ui.btn(this,sn[i],()->pick("style",k));Ui.sel(b,(pix?1:0)==k);sr.addView(b,wlp(i));}
    pv.addView(sr);page.addView(pv);
    LinearLayout gc=Ui.card(this,"Hayvan seçimi");LinearLayout row=null;
    for(int i=0;i<Toon.SPECIES.length;i++){ if(row==null||row.getChildCount()==3){row=Ui.row(this);gc.addView(row);}
      final int k=i; boolean has=Store.has(this,"sp_"+k); LinearLayout t=Ui.col(this);t.setGravity(Gravity.CENTER);t.setPadding(0,Ui.dp(10),0,Ui.dp(10));
      t.setBackground(k==pendSp?Ui.bg2(0xFFF1EAFF,Ui.ACC,16,2.5f):Ui.raised(0xFFFFF1DA,Ui.BTN_D,16));
      FrameLayout fr=new FrameLayout(this);ImageView iv=new ImageView(this);android.graphics.drawable.BitmapDrawable bd=new android.graphics.drawable.BitmapDrawable(getResources(),Pet.icon(this,k));bd.setFilterBitmap(!pix);iv.setImageDrawable(bd);
      if(!has)iv.setAlpha(0.45f); fr.addView(iv,new FrameLayout.LayoutParams(Ui.dp(60),Ui.dp(60)));
      if(!has){TextView lk=Ui.text(this,"🔒",14,Ui.TEXT,false);fr.addView(lk,new FrameLayout.LayoutParams(-2,-2,Gravity.END|Gravity.BOTTOM));}
      if(k==cur){TextView ok=Ui.text(this,"✓",12,0xFFFFFFFF,true);ok.setGravity(Gravity.CENTER);ok.setBackground(Ui.bg(Ui.OK,0,10));fr.addView(ok,new FrameLayout.LayoutParams(Ui.dp(20),Ui.dp(20),Gravity.END|Gravity.TOP));}
      t.addView(fr);TextView nm=Ui.text(this,Toon.SPECIES[k],12.5f,Ui.TEXT,k==pendSp);nm.setGravity(Gravity.CENTER);nm.setPadding(0,Ui.dp(6),0,0);t.addView(nm);
      t.setOnClickListener(v->{pendSp=k;render();});t.setOnTouchListener(Ui.PRESS);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(Ui.dp(4),Ui.dp(4),Ui.dp(4),Ui.dp(4));row.addView(t,lp);}
    while(row!=null&&row.getChildCount()<3){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,1,1);lp.setMargins(Ui.dp(4),0,Ui.dp(4),0);row.addView(new View(this),lp);}
    LinearLayout inf=Ui.row(this);inf.setBackground(Ui.bg2(0xFFFFFDF7,Ui.LINE,16,1.5f));inf.setPadding(Ui.dp(12),Ui.dp(10),Ui.dp(12),Ui.dp(10));
    ImageView ii=new ImageView(this);ii.setImageBitmap(Pet.icon(this,pendSp));inf.addView(ii,new LinearLayout.LayoutParams(Ui.dp(52),Ui.dp(52)));
    LinearLayout ic=Ui.col(this);ic.setPadding(Ui.dp(10),0,0,0);ic.addView(Ui.text(this,Toon.SPECIES[pendSp],16,Ui.TEXT,true));TextView ds=Ui.text(this,SP_DESC[pendSp],12.5f,Ui.SUB,false);ic.addView(ds);inf.addView(ic,new LinearLayout.LayoutParams(0,-2,1));
    LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(-1,-2);il.topMargin=Ui.dp(10);gc.addView(inf,il);
    boolean hasP=Store.has(this,"sp_"+pendSp); final int ps=pendSp;
    TextView sel=primary(pendSp==cur?"Seçili ✓":hasP?"Seç":"🔒 Kilidi aç",()->{if(!Store.has(this,"sp_"+ps))locked("sp_"+ps,Toon.SPECIES[ps]);else pick("species",ps);});
    LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-1,-2);sl.topMargin=Ui.dp(12);gc.addView(sel,sl);
    page.addView(gc);
    animsCard(cur);
    LinearLayout pc=Ui.card(this,"Boya");
    if(cur==4||cur==5)pc.addView(info(Toon.SPECIES[cur]+" kendi renklerini kullanır; göz rengini değiştirebilirsin."));
    else if(!(pix&&cur==6)){pc.addView(Ui.text(this,"Tüy rengi",13.5f,Ui.TEXT,false));pc.addView(swatches("pal",Toon.PAL.length,i->Toon.PAL[i][0],i->Toon.PAL[i][2],sp.getInt("pal",Toon.DEF_PAL[cur]<0?0:Toon.DEF_PAL[cur])));}
    if(!(pix&&cur==6)){TextView et=Ui.text(this,"Göz rengi",13.5f,Ui.TEXT,false);et.setPadding(0,Ui.dp(12),0,0);pc.addView(et);pc.addView(swatches("eye",4,i->Toon.EYES[i],i->Toon.EYES[i],sp.getInt("eye",Toon.DEF_EYE[cur])));}
    if((cur<4||cur==6)&&!(pix&&cur==6))chips(pc,"Desen","pattern",Toon.PAT_N,sp.getInt("pattern",cur==0?1:0),null);
    if(pix&&cur==6)pc.addView(info("Piksel çizimindeki renkleri çizim ekranından seçersin."));
    page.addView(pc);
    LinearLayout dc=Ui.card(this,"Kendi hayvanını yap");
    if(pix){dc.addView(info("24×22 piksellik tuvalde hayvanını kare kare çiz. Renk kutularına uzun basarak kendi rengini seç. Gözleri göz renkleriyle boyarsan göz kırpar ve uyur."));
      LinearLayout dr=Ui.row(this);dr.setPadding(0,Ui.dp(10),0,0);dr.addView(primary(sp.getString("custom",null)!=null?"Çizimi düzenle":"Çizmeye başla",()->startActivity(new Intent(this,EditorActivity.class))));dc.addView(dr);}
    else if(cur==6){dc.addView(info("Parçaları seç, sonra yukarıdan boya. Animasyonlar her seçimle çalışır."));
      chips(dc,"Kulak","c_ear",Toon.EAR_N,sp.getInt("c_ear",1),null);chips(dc,"Kuyruk","c_tail",Toon.TAIL_N,sp.getInt("c_tail",0),null);chips(dc,"Burun","c_muz",Toon.MUZ_N,sp.getInt("c_muz",0),null);}
    else {dc.addView(info("\"Benim hayvanım\"ı seç: çizgi film tarzında parçalardan oluştur, piksel tarzında kare kare çiz."));LinearLayout dr=Ui.row(this);dr.setPadding(0,Ui.dp(10),0,0);dr.addView(Ui.btn(this,"Benim hayvanım",()->pick("species",6)));dc.addView(dr);}
    page.addView(dc);
    if(!pix){LinearLayout ac=Ui.card(this,"Aksesuar");chips(ac,null,"acc",Toon.ACC_N,sp.getInt("acc",0),"acc_");page.addView(ac);} }

  /** adadaki animasyonlar: en fazla 5 seçili; kilitliler reklamla açılır */
  void animsCard(int cur){ LinearLayout ac=Ui.card(this,"Ada animasyonları"); List<String> sel=Anims.selected(this);
    ac.addView(info("En fazla "+Anims.MAX+" animasyon seç; ada bunları sırayla oynatır. Kilitliler kısa bir reklamla açılır. Seçili: "+sel.size()+"/"+Anims.MAX+" · Açık: "+Anims.unlockedCount(this)+"/"+Anims.ID.length));
    FrameLayout box=new FrameLayout(this);box.setBackground(Ui.bg(0xFF2A2430,0,16)); animPrev=new PetView(this); box.addView(animPrev,new FrameLayout.LayoutParams(-1,Ui.dp(40),Gravity.CENTER));
    LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-1,Ui.dp(64));bl.topMargin=Ui.dp(10);ac.addView(box,bl);
    for(int i=0;i<Anims.ID.length;i++){ final int k=i; boolean fits=Anims.fits(i,cur), has=Anims.has(this,i), on=sel.contains(Anims.ID[i]);
      LinearLayout r=Ui.row(this); r.setPadding(Ui.dp(10),Ui.dp(8),Ui.dp(8),Ui.dp(8)); r.setBackground(on?Ui.bg2(0xFFF1EAFF,Ui.ACC,14,2):Ui.bg2(0xFFFFFDF7,0xFFF0E0C4,14,1));
      TextView ic=Ui.text(this,Anims.ICON[i],20,Ui.TEXT,false); r.addView(ic,new LinearLayout.LayoutParams(Ui.dp(34),-2));
      LinearLayout cc=Ui.col(this); cc.addView(Ui.text(this,Anims.NAME[i],14.5f,fits?Ui.TEXT:Ui.MUTED,true));
      cc.addView(Ui.text(this,(Anims.SP[i]<0?"Tüm hayvanlar":"Sadece "+Toon.SPECIES[Anims.SP[i]])+(Anims.free(i)?" · ücretsiz":""),11.5f,Ui.SUB,false)); r.addView(cc,new LinearLayout.LayoutParams(0,-2,1));
      TextView pv=Ui.btn(this,"▶",()->{ if(animPrev!=null){animPrev.play(k);Quests.inc(this,"anim");} }); pv.setTextSize(12); r.addView(pv,new LinearLayout.LayoutParams(Ui.dp(40),Ui.dp(38)));
      r.addView(new View(this),new LinearLayout.LayoutParams(Ui.dp(6),1));
      TextView act; if(!has){act=Ui.btn(this,"🔒 Aç",()->locked("an_"+Anims.ID[k],Anims.NAME[k]));act.setTextSize(12);}
      else {act=Ui.btn(this,on?"✓ Seçili":"Seç",()->{List<String> l=Anims.selected(this); if(l.contains(Anims.ID[k]))l.remove(Anims.ID[k]); else { if(l.size()>=Anims.MAX){toast("En fazla "+Anims.MAX+" animasyon seçebilirsin. Önce birini kaldır.");return;} l.add(Anims.ID[k]);} Anims.save(this,l); int y=scroll.getScrollY(); render(); scroll.post(()->scroll.scrollTo(0,y)); });
        act.setTextSize(12); Ui.sel(act,on);}
      r.addView(act,new LinearLayout.LayoutParams(Ui.dp(92),Ui.dp(38)));
      LinearLayout.LayoutParams rl=new LinearLayout.LayoutParams(-1,-2); rl.topMargin=Ui.dp(8); ac.addView(r,rl); }
    page.addView(ac); }
  void chips(LinearLayout parent,String title,String key,String[] names,int sel,String lockPrefix){ if(title!=null){TextView tt=Ui.text(this,title,13.5f,Ui.TEXT,false);tt.setPadding(0,Ui.dp(12),0,Ui.dp(6));parent.addView(tt);}
    LinearLayout r=null;for(int i=0;i<names.length;i++){final int k=i;if(r==null||r.getChildCount()==3){r=Ui.row(this);r.setPadding(0,0,0,Ui.dp(6));parent.addView(r);}
      boolean has=lockPrefix==null||Store.has(this,lockPrefix+k);
      TextView ch=Ui.btn(this,(has?"":"🔒 ")+names[i],()->{if(!has)locked(lockPrefix+k,names[k]);else pick(key,k);});if(k==sel){Ui.sel(ch,true);}
      r.addView(ch,wlp(r.getChildCount()));}
    while(r!=null&&r.getChildCount()<3){r.addView(new View(this),wlp(1));}}
  interface ColorOf{int get(int i);}
  HorizontalScrollView swatches(String key,int n,ColorOf a,ColorOf b,int sel){HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(8),0,0);
    for(int i=0;i<n;i++){final int k=i;View v=new SwatchView(this,a.get(i),b.get(i),i==sel);v.setOnClickListener(x->pick(key,k));v.setOnTouchListener(Ui.PRESS);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(Ui.dp(40),Ui.dp(40));lp.setMargins(0,0,Ui.dp(10),0);r.addView(v,lp);}
    hs.addView(r);return hs;}

  // ---------- OYUNLAR
  void games(){ header("Mini Oyunlar","Oyna, altın ve XP kazan"); LinearLayout gc=Ui.card(this,null); LinearLayout row=null;
    for(int g=0;g<4;g++){ if(row==null||row.getChildCount()==2){row=Ui.row(this);gc.addView(row);} final int k=g;
      FrameLayout t=new FrameLayout(this); t.setBackground(Ui.raised(0xFFFFF1DA,Ui.BTN_D,20)); t.setPadding(Ui.dp(5),Ui.dp(5),Ui.dp(5),Ui.dp(8));
      t.addView(new GameTile(this,g),new FrameLayout.LayoutParams(-1,Ui.dp(118)));
      TextView nm=Ui.text(this,GameActivity.NAME[g],14,0xFFFFFFFF,true); nm.setShadowLayer(Ui.dp(2),0,Ui.dp(1),0xAA000000); nm.setPadding(Ui.dp(10),0,0,Ui.dp(6));
      t.addView(nm,new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.START));
      TextView hs=Ui.text(this,"★ "+GameActivity.best(this,g),11.5f,Ui.TEXT,true); hs.setBackground(Ui.bg(0xEEFFF8EC,0,10)); hs.setPadding(Ui.dp(7),Ui.dp(2),Ui.dp(7),Ui.dp(2));
      FrameLayout.LayoutParams hl=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END); hl.setMargins(0,Ui.dp(6),Ui.dp(6),0); t.addView(hs,hl);
      t.setOnClickListener(v->startActivity(new Intent(this,GameActivity.class).putExtra("g",k))); t.setOnTouchListener(Ui.PRESS);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(Ui.dp(4),Ui.dp(4),Ui.dp(4),Ui.dp(6));row.addView(t,lp);}
    page.addView(gc);
    TextView best=primary("🏆 En yüksek skor: "+GameActivity.bestAll(this)+" ⭐",()->{}); LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-1,-2); bl.setMargins(Ui.dp(18),Ui.dp(4),Ui.dp(18),Ui.dp(8)); page.addView(best,bl);
    LinearLayout ic=Ui.card(this,"Ödüller"); ic.addView(info("Her oyunda puanının onda biri kadar altın (en fazla 150) ve XP kazanırsın. Ödülün Akıllı Ada'da kutlanır. Altınla kilitli hayvan, eşya ve animasyonları açabilirsin.")); page.addView(ic); }
  // ---------- GÖREVLER + İSTATİSTİK
  LinearLayout seg(String[] names,int sel,java.util.function.IntConsumer on){ LinearLayout r=Ui.row(this); r.setBackground(Ui.bg2(0xFFF3E3C6,0,16,0)); r.setPadding(Ui.dp(4),Ui.dp(4),Ui.dp(4),Ui.dp(4));
    for(int i=0;i<names.length;i++){final int k=i;TextView b=Ui.text(this,names[i],13.5f,i==sel?Ui.ON_ACC:Ui.TEXT,true);b.setGravity(Gravity.CENTER);b.setPadding(0,Ui.dp(8),0,Ui.dp(10));
      if(i==sel)b.setBackground(Ui.raised(Ui.ACC,Ui.ACC_D,13)); b.setOnClickListener(v->on.accept(k)); b.setOnTouchListener(Ui.PRESS); r.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
    LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2); l.setMargins(Ui.dp(14),Ui.dp(6),Ui.dp(14),Ui.dp(4)); r.setLayoutParams(l); return r; }
  void quests(){ header(qtab==0?"Görevler":"Kullanım İstatistikleri",qtab==0?"Her gün 3 yeni görev":"Instagram + TikTok");
    page.addView(seg(new String[]{"Görevler","İstatistik"},qtab,k->{qtab=k;render();}));
    if(qtab==1){stats();return;}
    LinearLayout c=Ui.card(this,"Bugün"); int[] q=Quests.today();
    for(int n=0;n<3;n++){ int i=q[n]; int pr=Math.min(Quests.prog(this,i),Quests.TARGET[i]); boolean done=Quests.done(this,i),cl=Quests.claimed(this,i);
      LinearLayout r=Ui.row(this); r.setPadding(Ui.dp(10),Ui.dp(10),Ui.dp(10),Ui.dp(10)); r.setBackground(Ui.bg2(done?0xFFEFFBEA:0xFFFFFDF7,done?0xFFB7E0AE:0xFFF0E0C4,14,1.5f));
      LinearLayout cc=Ui.col(this); cc.addView(Ui.text(this,Quests.TITLE[i],14.5f,Ui.TEXT,true));
      ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); pb.setMax(Quests.TARGET[i]); pb.setProgress(pr); pb.setProgressTintList(android.content.res.ColorStateList.valueOf(done?Ui.OK:Ui.ACC)); pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE6D3B3));
      LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-1,Ui.dp(10)); pl.topMargin=Ui.dp(6); cc.addView(pb,pl); cc.addView(Ui.text(this,pr+" / "+Quests.TARGET[i]+" · 🪙 "+Quests.REWARD[i],12,Ui.SUB,false));
      r.addView(cc,new LinearLayout.LayoutParams(0,-2,1)); r.addView(new View(this),new LinearLayout.LayoutParams(Ui.dp(10),1));
      TextView b; if(cl){b=Ui.text(this,"✓ Alındı",13,Ui.OK,true);} else if(done){b=primary("Al",()->{if(Quests.claim(this,i)){toast("+"+Quests.REWARD[i]+" altın 🪙");render();}});} else {b=Ui.text(this,"🎁",22,Ui.TEXT,false);}
      r.addView(b); LinearLayout.LayoutParams rl=new LinearLayout.LayoutParams(-1,-2); rl.topMargin=Ui.dp(8); c.addView(r,rl); }
    c.addView(info("Üç görevi de bitirince +60 altın bonus ve Akıllı Ada'da kutlama. Görevler gece yarısı yenilenir."));
    page.addView(c);
    LinearLayout w=Ui.card(this,"Cüzdan"); w.addView(Ui.text(this,"🪙 "+Coins.get(this)+" altın",20,Ui.TEXT,true)); w.addView(info("Altın kazan: görevler, mini oyunlar, seviye atlama (+50). Harca: Mağaza'da ve kilitli içeriklerde.")); page.addView(w); }
  void stats(){ page.addView(seg(new String[]{"Günlük","Haftalık","Aylık"},range,k->{range=k;render();}));
    LinearLayout c=Ui.card(this,null); long[] td=Usage.dayTotal(this,0), yd=Usage.dayTotal(this,1);
    TextView l1=Ui.text(this,range==0?"Bugünkü süren":range==1?"Son 7 gün":"Son 30 gün",14,Ui.SUB,true); l1.setGravity(Gravity.CENTER); c.addView(l1);
    int n=range==0?2:range==1?7:30; long sum=0,reels=0; float[] v=new float[n]; String[] lab=new String[n]; String[] dn={"Paz","Pzt","Sal","Çar","Per","Cum","Cmt"};
    for(int i=0;i<n;i++){int ago=n-1-i; long[] x=Usage.dayTotal(this,ago); v[i]=x[0]/60f; sum+=x[0]; reels+=x[1]; Calendar k=Calendar.getInstance(); k.add(Calendar.DAY_OF_YEAR,-ago);
      lab[i]=range==0?(ago==0?"Bugün":"Dün"):range==1?dn[k.get(Calendar.DAY_OF_WEEK)-1]:String.valueOf(k.get(Calendar.DAY_OF_MONTH));}
    long show=range==0?td[0]:sum; TextView big=Ui.text(this,Usage.fmt(show),34,Ui.TEXT,true); big.setGravity(Gravity.CENTER); c.addView(big);
    if(range==0&&yd[0]>0){ long pct=Math.round((td[0]-yd[0])*100.0/yd[0]); TextView ch=Ui.text(this,(pct>0?"▲ %":"▼ %")+Math.abs(pct)+" dünden",13.5f,pct>0?Ui.BAD:Ui.OK,true); ch.setGravity(Gravity.CENTER); c.addView(ch);}
    else if(range>0){TextView av=Ui.text(this,"Günlük ortalama "+Usage.fmt(sum/n),13,Ui.SUB,false);av.setGravity(Gravity.CENTER);c.addView(av);}
    BarChart bc=new BarChart(this); bc.set(v,lab,n-1); LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-1,Ui.dp(170)); bl.topMargin=Ui.dp(12); c.addView(bc,bl);
    c.addView(info((range==0?td[1]:reels)+" Reels/video · "+(range==0?"bugün":"bu dönemde"))); page.addView(c);
    LinearLayout gl=Ui.card(this,"🎯 Hedeflerin"); int goal=sp.getInt("goal_min",60); long tm=td[0]/60; int pc=(int)Math.min(999,tm*100/Math.max(1,goal));
    gl.addView(Ui.text(this,"Günlük sosyal medya hedefi: en fazla "+goal+" dk",14,Ui.TEXT,true));
    ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); pb.setMax(100); pb.setProgress(Math.min(100,pc)); pb.setProgressTintList(android.content.res.ColorStateList.valueOf(pc>=100?Ui.BAD:Ui.OK)); pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE6D3B3));
    LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-1,Ui.dp(14)); pl.topMargin=Ui.dp(8); gl.addView(pb,pl); gl.addView(info(tm+" dk kullandın · %"+pc+(pc>=100?" · hedefi aştın":" · harika gidiyorsun!")));
    slider(gl,"Hedef","goal_min",15,240,60," dk"); page.addView(gl); }
  // ---------- MAĞAZA
  void shop(){ header("Mağaza",Store.premium(this)?"Premium aktif · teşekkürler!":"Premium, reklam ya da altınla aç");
    Billing bl=Billing.get(this);
    LinearLayout pc=Ui.card(this,"Pawlet Premium"); pc.setBackground(Ui.bg2(0xFFFFF3D2,0xFFE8C66A,22,2));
    pc.addView(Ui.text(this,Store.premium(this)?"Premium aktif ✓":"Tek seferlik, ömür boyu",18,0xFFA8761E,true));
    for(String f:new String[]{"Reklamsız kullanım","Tilki, Panda ve Penguen","Tüm aksesuarlar ve oda eşyaları","Tüm ada animasyonları ("+Anims.ID.length+" adet)","Gelecek güncellemelerdeki yeni içerikler"}){
      TextView t=Ui.text(this,"✓  "+f,13.5f,Ui.TEXT,false);t.setPadding(0,Ui.dp(8),0,0);pc.addView(t);}
    LinearLayout br=Ui.row(this);br.setPadding(0,Ui.dp(16),0,0);
    if(!Store.premium(this)){TextView buy=primary(bl.price!=null?"Premium al · "+bl.price:"Premium al",()->bl.buy(this));br.addView(buy,wlp(0));}
    br.addView(Ui.btn(this,"Geri yükle",()->{bl.restore();toast("Satın alımlar kontrol ediliyor…");}),wlp(1));pc.addView(br);page.addView(pc);
    if(Store.premium(this))return;
    LinearLayout rc=Ui.card(this,"Ücretsiz aç"); rc.addView(info("Kısa bir reklam izle ya da altınla aç. Sende 🪙 "+Coins.get(this)+" altın var."));
    String[][] all={{"sp_3","Tilki"},{"sp_4","Panda"},{"sp_5","Penguen"},{"acc_2","Tasma"},{"acc_3","Bere"},{"acc_4","Gözlük"},{"it_aqua","Akvaryum"},{"it_tree","Tırmalama ağacı"},{"it_lamp","Lambader"},{"it_art","Tablo"},{"it_tv","Televizyon"},{"it_fire","Şömine"},{"it_books","Kitaplık"}};
    int n=0; for(String[] a:all){ if(Store.has(this,a[0]))continue; n++; LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(10),0,Ui.dp(4));
      r.addView(Ui.text(this,"🔒  "+a[1],14.5f,Ui.TEXT,false),new LinearLayout.LayoutParams(0,-2,1)); TextView w=Ui.btn(this,"Aç",()->locked(a[0],a[1])); r.addView(w); rc.addView(r);}
    if(n==0)rc.addView(info("Hepsini açtın! 🎉")); page.addView(rc);
    LinearLayout an=Ui.card(this,"Ada animasyonları"); an.addView(info(Anims.unlockedCount(this)+"/"+Anims.ID.length+" animasyon açık. Hayvan sekmesinden önizle, aç ve 5 tanesini seç."));
    LinearLayout ar=Ui.row(this);ar.setPadding(0,Ui.dp(10),0,0);ar.addView(Ui.btn(this,"Animasyonlara git",()->go(1)));an.addView(ar);page.addView(an); }
  // ---------- AYARLAR
  void settings(){ header("Ayarlar",null);
    page.addView(seg(new String[]{"Genel","Ada","Ebeveyn","Gizlilik","Yardım"},stab,k->{stab=k;render();}));
    if(stab==1){island();return;} if(stab==2){parental();return;} if(stab==3){privacy();return;} if(stab==4){help();return;}
    LinearLayout g=Ui.card(this,"Genel"); toggle(g,"Simge hayvanımı göstersin","Ana ekrandaki uygulama simgesi seçtiğin hayvana dönüşür (uygulamadan çıkınca değişir)","iconPet",true); toggle(g,"Sosyal medya sayacı","Instagram/TikTok açıkken adada Reels sayısı ve süre görünür","pillSocial",true); page.addView(g);
    LinearLayout u=Ui.card(this,"Uyku ve ihtiyaçlar"); toggle(u,"Saatlik şekerleme","Her saatin :30–:59 arası kısa bir uyku","nap",true);slider(u,"Uyku saati","sleep",0,23,23,":00");slider(u,"Uyanma saati","wake",0,23,8,":00");
    u.addView(info("Tokluk, neşe ve enerji zamanla azalır. Besle, oyna ve uyumasına izin ver. Şarja takınca mama yer; şarj azalınca yorulur."));page.addView(u);
    LinearLayout a=Ui.card(this,"Hakkında");a.addView(info("Pawlet "+BuildConfig.VERSION_NAME+" · Island Pet"));page.addView(a);}
  /** Akıllı Ada ayarları */
  void island(){ LinearLayout st=Ui.card(this,"Durum");
    boolean acc=svcOn(), notif=NativeIsland.notifAllowed(this), prom=NativeIsland.canPromote(this);
    statusRow(st,"Yüzen ada (Erişilebilirlik)",acc?"Açık":"Kapalı",acc,acc?null:"Aç",this::accessibility);
    statusRow(st,"Bildirim izni",notif?"Verildi":"Verilmedi",notif,notif?null:"İzin ver",()->{ if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7); else open(NativeIsland.settings(this)); });
    statusRow(st,"Yerel ada (Canlı Güncellemeler)",NativeIsland.promotedApi()?(prom?"Destekleniyor":"İzin kapalı"):"Bu telefonda yok (Android 16 gerekir)",prom,NativeIsland.promotedApi()&&!prom?"Ayarlar":null,()->open(NativeIsland.settings(this)));
    statusRow(st,"Kamera kesimi",Hub.cutout,true,null,null);
    st.addView(info("Yüzen ada, Erişilebilirlik izniyle çizilir; ayrıca \"diğer uygulamaların üstünde göster\" izni istenmez. Yerel ada yalnızca Android 16'nın Canlı Güncellemelerini destekleyen telefonlarda (ör. güncel Samsung, Xiaomi HyperOS, OPPO/realme/OnePlus, vivo, HONOR) çalışır; desteklenmeyen telefonda taklit edilmez."));
    page.addView(st);
    LinearLayout g=Ui.card(this,"Akıllı Ada"); toggle(g,"Akıllı Ada","Olaylarda ada genişlesin ve bildirim göstersin","isl_on",true); toggle(g,"Adayı göster","Kapatınca hayvan adası gizlenir","on",true);
    TextView mt=Ui.text(this,"Görünüm modu",14,Ui.TEXT,true);mt.setPadding(0,Ui.dp(10),0,Ui.dp(6));g.addView(mt);
    String[] mn={"Otomatik","Yüzen","Yerel","İkisi"}; int m=sp.getInt("isl_mode",0); LinearLayout mr=Ui.row(this);
    for(int i=0;i<4;i++){final int k=i;TextView b=Ui.btn(this,mn[i],()->{if((k==2||k==3)&&!NativeIsland.supported(this))toast("Bu telefonda yerel ada desteklenmiyor; yüzen ada kullanılacak.");sp.edit().putInt("isl_mode",k).apply();render();});b.setTextSize(12.5f);Ui.sel(b,m==k);mr.addView(b,wlp(i));}
    g.addView(mr); g.addView(info("Otomatik: ada açıksa yüzen ada, kapalıysa (destekleniyorsa) yerel canlı bildirim, o da yoksa uygulama içi ada."));
    TextView it=Ui.text(this,"Animasyon yoğunluğu",14,Ui.TEXT,true);it.setPadding(0,Ui.dp(12),0,Ui.dp(6));g.addView(it);
    String[] inn={"Sakin","Normal","Canlı"}; int in=Island.intensity(this); LinearLayout ir=Ui.row(this);
    for(int i=0;i<3;i++){final int k=i;TextView b=Ui.btn(this,inn[i],()->{sp.edit().putInt("isl_anim",k).apply();render();});Ui.sel(b,in==k);ir.addView(b,wlp(i));}
    g.addView(ir); g.addView(info("Sakin: yaysız geçiş ve daha seyrek oyun (pil dostu). Canlı: zıplayan yay ve sık animasyon.")); page.addView(g);
    LinearLayout pv=Ui.card(this,"Önizleme"); pv.addView(info(acc?"Dokun: ekranın üstündeki ada genişler.":"Ada kapalı: önizleme bu ekranın üstünde görünür."));
    String[] pn={"🔌 Şarj","🪫 Düşük pil","🍖 Açlık","♥ Mutlu","✓ Hedef","🪙 Ödül","⏰ Hatırlatma","★ Seviye"}; LinearLayout pr=null;
    for(int i=0;i<pn.length;i++){ if(pr==null||pr.getChildCount()==2){pr=Ui.row(this);pr.setPadding(0,Ui.dp(8),0,0);pv.addView(pr);} final int k=i; TextView b=Ui.btn(this,pn[i],()->Island.preview(this,k)); pr.addView(b,wlp(pr.getChildCount())); }
    page.addView(pv);
    LinearLayout ct=Ui.card(this,"Bildirim türleri"); for(int i=0;i<Island.CAT.length;i++)toggle(ct,Island.CAT_N[i],null,"isl_cat_"+Island.CAT[i],true); page.addView(ct);
    LinearLayout ps=Ui.card(this,"Konum ve boyut"); toggle(ps,"Kameraya otomatik hizala","Elle taşımadıysan ada kamera deliğine göre yerleşir","isl_cut",true);
    ps.addView(info("İpucu: Ekrandaki adaya basılı tut → sürükleyerek taşı, −/+ ile boyutu ayarla. Yatay ekranda ada genişlemez, video ve oyunları bölmez."));
    slider(ps,"Dikey konum","y",0,80,6,"dp");slider(ps,"Yatay konum","x",-150,150,0,"dp");slider(ps,"Genişlik","w",80,300,170,"dp");slider(ps,"Yükseklik","h",20,60,34,"dp");
    LinearLayout rr=Ui.row(this);rr.setPadding(0,Ui.dp(10),0,0);rr.addView(Ui.btn(this,"Konumu sıfırla",()->{sp.edit().remove("x").remove("y").remove("w").remove("h").apply();toast("Ada varsayılan konuma döndü");render();}));ps.addView(rr);
    page.addView(ps); }
  void statusRow(LinearLayout p,String name,String val,boolean ok,String act,Runnable r){ LinearLayout row=Ui.row(this); row.setPadding(0,Ui.dp(8),0,Ui.dp(8)); row.addView(Ui.dot(this,ok?Ui.OK:Ui.BAD));
    LinearLayout c=Ui.col(this); c.addView(Ui.text(this,name,14,Ui.TEXT,true)); c.addView(Ui.text(this,val,12.5f,Ui.SUB,false)); row.addView(c,new LinearLayout.LayoutParams(0,-2,1));
    if(act!=null){TextView b=Ui.btn(this,act,r);b.setTextSize(12.5f);row.addView(b);} p.addView(row); }
  @Override public void onRequestPermissionsResult(int rc,String[] p,int[] g){super.onRequestPermissionsResult(rc,p,g);render();}
  /** ebeveyn kontrolleri: süre sınırları, isteğe bağlı PIN kilidi */
  void parental(){ String pin=sp.getString("pin",null);
    if(pin!=null&&!pinOk){ LinearLayout c=Ui.card(this,"Kilitli"); c.addView(info("Bu bölüm PIN ile kilitli."));
      EditText e=new EditText(this);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);e.setHint("PIN");e.setTextColor(Ui.TEXT);c.addView(e);
      LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(10),0,0);r.addView(primary("Aç",()->{if(pin.equals(e.getText().toString())){pinOk=true;render();}else toast("PIN yanlış");}));c.addView(r);page.addView(c);return;}
    LinearLayout lim=Ui.card(this,"Sosyal medya süre sınırı");
    lim.addView(info("Süre dolunca uygulamadan ana ekrana döndürülürsün. Uygulamaya 1 saat girmezsen süre sıfırlanır. 0 = sınır yok. %80'e gelince Akıllı Ada hatırlatır."));
    slider(lim,"Instagram","lim_ig",0,180,0," dk");slider(lim,"TikTok","lim_tt",0,180,0," dk");page.addView(lim);
    LinearLayout gl=Ui.card(this,"Günlük hedef"); slider(gl,"En fazla","goal_min",15,240,60," dk"); page.addView(gl);
    LinearLayout pc=Ui.card(this,"PIN kilidi"); pc.addView(info(pin==null?"Süre sınırlarını değiştirmek için PIN iste (çocuklar için).":"PIN açık. Sınırları değiştirmek için PIN gerekir."));
    LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(10),0,0);
    if(pin==null)r.addView(Ui.btn(this,"PIN belirle",()->{EditText e=new EditText(this);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
      dlg().setTitle("4 haneli PIN").setView(e).setPositiveButton("Kaydet",(d,w)->{String v=e.getText().toString();if(v.length()>=4){sp.edit().putString("pin",v).apply();pinOk=true;render();}else toast("En az 4 hane");}).setNegativeButton("Vazgeç",null).show();}));
    else r.addView(Ui.btn(this,"PIN'i kaldır",()->{sp.edit().remove("pin").apply();render();}));
    pc.addView(r); page.addView(pc); }
  void privacy(){ LinearLayout pr=Ui.card(this,"Gizlilik"); pr.addView(info("Pawlet hesap istemez. Sayaçlar, görevler ve ayarlar yalnızca telefonunda tutulur. Ücretsiz sürümde Google AdMob reklam gösterir."));
    LinearLayout prr=Ui.row(this);prr.setPadding(0,Ui.dp(10),0,0);prr.addView(Ui.btn(this,"Gizlilik politikası",()->open(new Intent(Intent.ACTION_VIEW,Uri.parse(BuildConfig.PRIVACY_URL)))),wlp(0));
    if(Ads.privacyOptions())prr.addView(Ui.btn(this,"Reklam izinleri",()->Ads.showPrivacy(this)),wlp(1)); pr.addView(prr);
    pr.addView(info("Erişilebilirlik iznini kapatmak için:"));LinearLayout ar=Ui.row(this);ar.setPadding(0,Ui.dp(8),0,0);ar.addView(Ui.btn(this,"Erişilebilirlik ayarları",()->open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));pr.addView(ar);
    page.addView(pr); }
  void toggle(LinearLayout parent,String title,String sub,String key,boolean def){LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(6),0,Ui.dp(8));
    LinearLayout c=Ui.col(this);c.addView(Ui.text(this,title,15,Ui.TEXT,true));if(sub!=null)c.addView(Ui.text(this,sub,12.5f,Ui.SUB,false));r.addView(c,new LinearLayout.LayoutParams(0,-2,1));
    Switch s=new Switch(this);Ui.tint(s);s.setChecked(sp.getBoolean(key,def));s.setOnCheckedChangeListener((x,v)->sp.edit().putBoolean(key,v).apply());r.addView(s);parent.addView(r);}
  void slider(LinearLayout parent,String name,String key,int min,int max,int def,String unit){LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(10),0,0);
    TextView t=Ui.text(this,name,14,Ui.TEXT,false);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));TextView v=Ui.text(this,"",13,Ui.SUB,false);r.addView(v);parent.addView(r);
    SeekBar s=new SeekBar(this);Ui.tint(s);s.setMax(max-min);int cur=sp.getInt(key,def);s.setProgress(cur-min);v.setText(cur+unit);parent.addView(s);s.setOnSeekBarChangeListener(new L(sp,v,key,min,unit));}
  // ---------- YARDIM
  void help(){
    step(1,"Adayı aç","Erişilebilirlik → Yüklü uygulamalar → Pawlet → Aç. Hayvan kameranın yanında belirir.","Adayı aç",this::accessibility,this::svcOn);
    step(2,"Arka planda açık kalsın","Xiaomi/Redmi/POCO, Oppo, Vivo gibi telefonlarda: Otomatik başlatma AÇ, Pil tasarrufu \"Kısıtlama yok\". Yoksa sistem adayı kapatabilir.","Otomatik başlatma",this::autostart,null);
    LinearLayout c=Ui.card(this,"Sık sorulanlar");
    String[][] q={
     {"Ada hiç görünmüyor","1) Erişilebilirlik'te Pawlet açık mı?\n2) Ayarlar → \"Adayı göster\" açık mı?\n3) Dikey konum çok büyükse ada kameranın altında kalır; 6 yap.","Adayı aç"},
     {"Erişilebilirlik seçeneği gri, açılmıyor","Uygulama bilgisi → sağ üst ⋮ → \"Kısıtlı ayarlara izin ver\" → sonra tekrar dene.","Uygulama bilgisi"},
     {"Ada bir süre sonra kayboluyor","Telefon arka planı kapatıyor. Otomatik başlatmayı aç, pil tasarrufunu \"Kısıtlama yok\" yap, son uygulamalarda Pawlet'i kilitle.","Otomatik başlatma"},
     {"Ada kameraya denk gelmiyor","Adaya basılı tut → sürükleyerek kameranın üstüne taşı, −/+ ile boyutunu ayarla, Bitti'ye bas. Yatay ekran konumu ayrı kaydedilir.",null},
     {"Hayvanım neden üzgün / aç?","Tokluk, neşe ve enerji zamanla azalır. Ev sekmesinden ya da adaya dokunup panelden besle, oyna, sev. Şarj %15'in altına düşünce de acıkır.",null},
     {"Odayı nasıl değiştiririm?","Ev → \"Odayı düzenle\". Eşyaları sürükle, aşağıdan ekle/kaldır, duvar ve zemin rengini seç.",null},
     {"Kendi hayvanımı nasıl yaparım?","Hayvan → \"Benim hayvanım\". Çizgi film tarzında kulak/kuyruk/burun seçersin; Piksel tarzında kare kare çizersin.",null},
     {"Kilitli içerikleri nasıl açarım?","Mağaza'dan kısa bir reklam izleyerek tek tek ya da Premium ile hepsini açabilirsin.",null},
     {"Premium'u başka telefonda nasıl açarım?","Aynı Google hesabıyla giriş yap, Mağaza → Geri yükle.",null},
     {"Reels / video sayısı yanlış","Sayım ekrandaki kaydırmalardan yapılır; yaklaşık bir değerdir. Instagram'da sadece Reels ekranı sayılır.",null},
     {"Süre dolunca atmıyor","Ayarlar → süre sınırı 0'dan büyük olmalı ve ada açık olmalı. Süre yalnızca ekran açıkken ve uygulama öndeyken sayılır.",null},
     {"Simge değişince ana ekrandan kayboldu","Bazı telefonlarda simge değişince kısayol ana ekrandan kalkar; uygulama çekmecesinden tekrar sürükle. İstemezsen Ayarlar → \"Simge hayvanımı göstersin\"i kapat.",null},
     {"Widget nasıl eklenir?","Ana ekranda boş yere basılı tut → Widget'lar → Pawlet → sürükle bırak.",null}};
    for(int i=0;i<q.length;i++){ if(i>0)c.addView(Ui.sep(this)); String[] it=q[i];
      LinearLayout box=Ui.col(this);LinearLayout r=Ui.row(this);r.setPadding(0,Ui.dp(13),0,Ui.dp(13));
      TextView t=Ui.text(this,it[0],14.5f,Ui.TEXT,false);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));TextView pl=Ui.text(this,"+",18,Ui.SUB,false);r.addView(pl);box.addView(r);
      LinearLayout ans=Ui.col(this);ans.setVisibility(View.GONE);ans.setPadding(0,0,0,Ui.dp(14));TextView a=Ui.text(this,it[1],13,Ui.SUB,false);a.setLineSpacing(0,1.3f);ans.addView(a);
      if(it[2]!=null){LinearLayout br=Ui.row(this);br.setPadding(0,Ui.dp(10),0,0);br.addView(Ui.btn(this,it[2],it[2].equals("Adayı aç")?this::accessibility:it[2].equals("Uygulama bilgisi")?this::appInfo:this::autostart));ans.addView(br);}
      box.addView(ans);r.setOnClickListener(v->{boolean o=ans.getVisibility()==View.VISIBLE;ans.setVisibility(o?View.GONE:View.VISIBLE);pl.setText(o?"+":"−");t.setTextColor(o?Ui.TEXT:Ui.ACC);if(!o){ans.setAlpha(0);ans.animate().alpha(1).setDuration(200).start();}});c.addView(box);}
    page.addView(c);
    String cr=sp.getString("crash",null); if(cr!=null){LinearLayout ec=Ui.card(this,"Son hata kaydı");TextView t=Ui.text(this,cr,11,Ui.BAD,false);t.setTypeface(Typeface.MONOSPACE);t.setMaxLines(12);ec.addView(t);
      LinearLayout br=Ui.row(this);br.setPadding(0,Ui.dp(10),0,0);
      br.addView(Ui.btn(this,"Kopyala",()->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("hata",cr));toast("Kopyalandı");}),wlp(0));
      br.addView(Ui.btn(this,"Temizle",()->{sp.edit().remove("crash").apply();render();}),wlp(1));ec.addView(br);page.addView(ec);} }
  interface Check{boolean ok();}
  void step(int no,String title,String body,String act,Runnable r,Check ok){LinearLayout c=Ui.card(this,null);LinearLayout top=Ui.row(this);
    TextView num=Ui.text(this,""+no,13,Ui.TEXT,true);num.setGravity(Gravity.CENTER);num.setBackground(Ui.bg(Ui.BTN,Ui.BTNLINE,13));top.addView(num,new LinearLayout.LayoutParams(Ui.dp(26),Ui.dp(26)));
    TextView t=Ui.text(this,title,15.5f,Ui.TEXT,true);t.setPadding(Ui.dp(12),0,0,0);top.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    if(ok!=null){TextView s=Ui.text(this,"",12.5f,Ui.SUB,false);top.addView(s);live.add(()->{boolean o=ok.ok();s.setText(o?"tamam":"yapılmadı");s.setTextColor(o?Ui.OK:Ui.BAD);});}
    c.addView(top);TextView b=Ui.text(this,body,13,Ui.SUB,false);b.setLineSpacing(0,1.25f);b.setPadding(0,Ui.dp(10),0,Ui.dp(12));c.addView(b);
    LinearLayout br=Ui.row(this);br.addView(Ui.btn(this,act,r));c.addView(br);page.addView(c);}
}
class SwatchView extends View{final int a,b;final boolean sel;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  SwatchView(Context c,int a,int b,boolean sel){super(c);this.a=a;this.b=b;this.sel=sel;}
  @Override protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),r=Math.min(w,h)/2-Ui.dp(3);p.setStyle(Paint.Style.FILL);p.setColor(a);c.drawCircle(w/2,h/2,r,p);
    p.setColor(b);c.drawArc(w/2-r,h/2-r,w/2+r,h/2+r,20,140,true,p);if(sel){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Ui.dp(2));p.setColor(Ui.TEXT);c.drawCircle(w/2,h/2,r+Ui.dp(2),p);}}}
class Tick implements Runnable{final MainActivity a;Tick(MainActivity a){this.a=a;}public void run(){for(Runnable r:a.live)r.run();a.h.postDelayed(this,1000);}}
class L implements SeekBar.OnSeekBarChangeListener{SharedPreferences sp;TextView t;String key,unit;int min;
  L(SharedPreferences sp,TextView t,String k,int m,String u){this.sp=sp;this.t=t;key=k;min=m;unit=u;}
  public void onProgressChanged(SeekBar x,int p,boolean u){int v=p+min;t.setText(v+unit);sp.edit().putInt(key,v).apply();}
  public void onStartTrackingTouch(SeekBar x){} public void onStopTrackingTouch(SeekBar x){}}

