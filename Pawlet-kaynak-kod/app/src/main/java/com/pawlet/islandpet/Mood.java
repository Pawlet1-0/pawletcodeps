package com.pawlet.islandpet;
import android.content.*;import android.os.BatteryManager;import java.util.Calendar;
public class Mood {
  // 0 uyuyor,1 uyanık,2 yemek,3 mutlu,4 acıktı,5 yorgun,6 şekerleme,7 sıkıldı
  static final String[] TXT={"Uyuyor","Uyanık","Yemek yiyor","Mutlu!","Acıktı","Yorgun","Şekerleme","Sıkıldı"};
  static final int[] COL={0xFFA8B8D0,0xFFC9CDD4,0xFFA9C4A0,0xFFD9C08A,0xFFD9A08A,0xFFA0A3AA,0xFFA8B8D0,0xFFB9A3D0};
  static volatile long happyUntil,eatUntil;
  static int bat(Context c){ Intent b=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    if(b==null)return 100; int l=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),s=b.getIntExtra(BatteryManager.EXTRA_SCALE,100); return l<0?100:l*100/s; }
  static boolean charging(Context c){ Intent b=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)); return b!=null&&b.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0; }
  static boolean sleepTime(Context c){ SharedPreferences sp=c.getSharedPreferences("p",0); int h=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    int s=sp.getInt("sleep",23),w=sp.getInt("wake",8); return s>w?(h>=s||h<w):(h>=s&&h<w); }
  static long cacheAt; static int cache;
  static int get(Context c){ long now=System.currentTimeMillis(); if(now<happyUntil)return 3; if(now<eatUntil)return 2;
    if(now-cacheAt<1000)return cache; cacheAt=now; Needs.update(c); return cache=calc(c); }
  static long napUntil; static int calc(Context c){ if(charging(c))return 2; if(System.currentTimeMillis()<napUntil)return 6; int lvl=bat(c); if(lvl<=15||Needs.food<15)return 4;
    if(sleepTime(c))return 0; if(lvl<30||Needs.energy<15)return 5; if(Needs.fun<15)return 7;
    SharedPreferences sp=c.getSharedPreferences("p",0); if(sp.getBoolean("nap",true)&&Calendar.getInstance().get(Calendar.MINUTE)>=30)return 6;
    return 1; }
  static void refresh(){cacheAt=0;}
  static boolean asleep(int st){return st==0||st==6;}
  static String until(Context c,int st){ Calendar k=Calendar.getInstance(); if(st==6)return "uyanmasına "+(60-k.get(Calendar.MINUTE))+" dk";
    if(st==0)return "sabah "+c.getSharedPreferences("p",0).getInt("wake",8)+":00'de uyanır"; if(st==4)return "mama ister"; if(st==7)return "oyun ister"; if(st==5)return "dinlenmeli";
    if(st==1&&c.getSharedPreferences("p",0).getBoolean("nap",true))return "şekerlemeye "+(30-k.get(Calendar.MINUTE))+" dk"; return ""; }
}
