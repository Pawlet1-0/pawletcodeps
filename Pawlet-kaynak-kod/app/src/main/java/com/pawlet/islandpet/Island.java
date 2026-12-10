package com.pawlet.islandpet;
import android.content.*;
/** Akıllı Ada olayları. Bir olay; yüzen adayı genişletir, uygun cihazda yerel canlı bildirim gösterir,
 *  ada kapalıysa uygulama içinde gösterilir. Kategoriler ve mod Ayarlar → Akıllı Ada'dan seçilir. */
public class Island {
  // kategoriler
  static final String[] CAT={"charge","battery","hunger","happy","goal","reward","remind","level","social"};
  static final String[] CAT_N={"Şarj","Düşük pil","Açlık ve ihtiyaçlar","Mutluluk","Günlük hedefler","Oyun ödülleri","Hatırlatmalar","Seviye atlama","Sosyal medya süresi"};
  // ada içi canlandırma türü
  static final int A_EAT=0,A_HUNGRY=1,A_HAPPY=2,A_COIN=3,A_STAR=4,A_BELL=5,A_SLEEPY=6,A_FULL=7;
  static final class Ev { String cat,title,sub; int anim,color; float progress=-1; long start,dur; String right; }
  static volatile Ev cur; static long lastBy[]=new long[CAT.length];
  static SharedPreferences sp(Context c){return c.getSharedPreferences("p",0);}
  static boolean on(Context c){return sp(c).getBoolean("isl_on",true);}
  static boolean catOn(Context c,String cat){return sp(c).getBoolean("isl_cat_"+cat,true);}
  /** 0 otomatik, 1 yüzen, 2 yerel, 3 ikisi */
  static int mode(Context c){return sp(c).getInt("isl_mode",0);}
  static int intensity(Context c){return sp(c).getInt("isl_anim",1);}
  static int idx(String cat){for(int i=0;i<CAT.length;i++)if(CAT[i].equals(cat))return i;return 0;}
  /** cooldownMs: aynı kategoride ne sıklıkla gösterilebilir (0 = her zaman, önizleme) */
  static boolean post(Context c,String cat,int anim,String title,String sub,String right,int color,float progress,long durMs,long cooldownMs){
    if(!on(c)||!catOn(c,cat))return false; long now=System.currentTimeMillis(); int i=idx(cat);
    if(cooldownMs>0&&now-lastBy[i]<cooldownMs)return false; lastBy[i]=now;
    Ev e=new Ev(); e.cat=cat;e.anim=anim;e.title=title;e.sub=sub;e.right=right;e.color=color;e.progress=progress;e.start=now;e.dur=durMs; 
    int m=mode(c); boolean floating=Hub.svc!=null&&m!=2, nat=NativeIsland.supported(c)&&(m==2||m==3||(m==0&&Hub.svc==null));
    if(nat)NativeIsland.show(c,e);
    if(floating||Hub.svc==null){ cur=e; PetAccessibility s=Hub.svc; if(s!=null)s.expand(); else if(InApp.listener!=null)InApp.listener.run(); }
    return true; }
  static boolean active(){Ev e=cur;return e!=null&&System.currentTimeMillis()-e.start<e.dur+600;}
  static void dismiss(){Ev e=cur;if(e!=null)e.dur=Math.max(0,System.currentTimeMillis()-e.start-100);}
  // hazır olaylar
  static void preview(Context c,int k){ int lv=battery(c); switch(k){
    case 0: post(c,"charge",A_EAT,"Şarja takıldı","Mama zamanı! Afiyetle yiyorum","%"+lv,0xFF8FD18A,lv/100f,6000,0);break;
    case 1: post(c,"battery",A_HUNGRY,"Pil %"+Math.min(lv,15),"Karnım guruldadı… şarja takar mısın?","%"+Math.min(lv,15),0xFFE57373,Math.min(lv,15)/100f,6000,0);break;
    case 2: post(c,"hunger",A_HUNGRY,"Acıktım!","Tokluk %"+Math.round(Needs.food)+" · beni besle","🍖",0xFFF0B45A,-1,5500,0);break;
    case 3: post(c,"happy",A_HAPPY,"Çok mutluyum","Sevgin için teşekkürler ♥","♥",0xFFF08AA8,-1,4500,0);break;
    case 4: post(c,"goal",A_STAR,"Günlük hedef tamam","3/3 görev · +60 altın","✓",0xFF8FD18A,1,5500,0);break;
    case 5: post(c,"reward",A_COIN,"Oyun ödülü","Balon Patlatma · +45 altın","+45",0xFFF2C14E,-1,5000,0);break;
    case 6: post(c,"remind",A_BELL,"Mola zamanı","Instagram sınırına 5 dk kaldı","⏰",0xFF9FB4E8,0.8f,5500,0);break;
    case 7: post(c,"level",A_STAR,"Seviye "+Needs.level+"!","Yeni animasyonlar seni bekliyor","★",0xFFF2C14E,-1,5000,0);break; } }
  static int battery(Context c){ try{ android.os.BatteryManager bm=(android.os.BatteryManager)c.getSystemService(Context.BATTERY_SERVICE); return bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);}catch(Throwable t){return 50;} }
}
/** Uygulama içi yedek ada için dinleyici */
class InApp { static Runnable listener; }
