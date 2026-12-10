package com.pawlet.islandpet;
import android.content.*;
/** Tokluk, neşe, enerji (0-100). Zamanla azalır; uyurken enerji, şarjdayken tokluk dolar. */
public class Needs {
  static float food=85,fun=80,energy=90; static long at,saved,first,leveledAt; static boolean loaded; static long lastPet,lastPounce; static int xp,level=1;
  static synchronized void update(Context c){ long now=System.currentTimeMillis(); SharedPreferences sp=c.getSharedPreferences("p",0);
    if(!loaded){food=sp.getFloat("n_food",85);fun=sp.getFloat("n_fun",80);energy=sp.getFloat("n_en",90);at=sp.getLong("n_at",now);xp=sp.getInt("n_xp",0);level=sp.getInt("n_lv",1);first=sp.getLong("first",0);if(first==0){first=now;sp.edit().putLong("first",now).apply();}loaded=true;}
    float h=(now-at)/3600000f; if(h<0.0005f)return; at=now; h=Math.min(h,72);
    boolean sleep=Mood.sleepTime(c), ch=Mood.charging(c);
    food-=5.5f*h; if(ch)food+=18*h; fun-=6.5f*h; energy+=sleep?16*h:-4f*h; clamp();
    if(now-saved>60_000)save(c); }
  static void clamp(){food=Math.max(0,Math.min(100,food));fun=Math.max(0,Math.min(100,fun));energy=Math.max(0,Math.min(100,energy));}
  static void save(Context c){saved=System.currentTimeMillis();c.getSharedPreferences("p",0).edit().putFloat("n_food",food).putFloat("n_fun",fun).putFloat("n_en",energy).putLong("n_at",at).putInt("n_xp",xp).putInt("n_lv",level).apply();}
  static void feed(Context c){Quests.inc(c,"feed");update(c);food+=30;fun+=3;clamp();addXp(c,5);Mood.eatUntil=System.currentTimeMillis()+6000;save(c);}
  static void play(Context c){Quests.inc(c,"play");update(c);fun+=22;energy-=4;clamp();addXp(c,5);Mood.happyUntil=System.currentTimeMillis()+3500;save(c);}
  static void pet(Context c){update(c);long n=System.currentTimeMillis();if(n-lastPet>1500){Quests.inc(c,"pet");fun+=4;clamp();lastPet=n;addXp(c,1);}Mood.happyUntil=n+2500;save(c);}
  static int color(float v){return v>50?0xFF8FB38A:v>25?0xFFC9A45C:0xFFC97B6E;}
  static int need(int l){return 40+20*l;}
  static void addXp(Context c,int n){ if(!loaded)update(c); xp+=n; while(xp>=need(level)){xp-=need(level);level++;leveledAt=System.currentTimeMillis();Island.post(c,"level",Island.A_STAR,"Seviye "+level+"!","Harika bakıyorsun · +50 altın","★",0xFFF2C14E,-1,5000,0);Coins.add(c,50);} save(c); }
  static void rest(Context c){update(c);energy+=20;clamp();addXp(c,2);Mood.napUntil=System.currentTimeMillis()+45000;Mood.refresh();save(c);}
  static void groom(Context c){update(c);fun+=8;clamp();addXp(c,3);Mood.happyUntil=System.currentTimeMillis()+3000;save(c);}
  static void treat(Context c){update(c);food+=8;fun+=5;clamp();addXp(c,3);Mood.happyUntil=System.currentTimeMillis()+2500;}
  static void pounce(Context c){long n=System.currentTimeMillis();if(n-lastPounce<1500)return;lastPounce=n;update(c);fun+=3;energy-=1;clamp();addXp(c,1);}
  static int days(Context c){update(c);return (int)((System.currentTimeMillis()-first)/86400000L)+1;}
}
