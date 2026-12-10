package com.pawlet.islandpet;
import android.content.*;import java.text.SimpleDateFormat;import java.util.*;
/** Günlük görevler: her gün 3 görev, tamamlanınca altın ve XP. Üçü bitince Akıllı Ada kutlar. */
public class Quests {
  static final String[] ID={"feed","play","pet","game","score","anim","treat"};
  static final String[] TITLE={"Hayvanını 3 kez besle","2 kez oyun oyna","5 kez sev","Bir mini oyun oyna","Mini oyunda 300 puan yap","Bir animasyonu önizle","Odada 3 kez mama kabına dokun"};
  static final int[] TARGET={3,2,5,1,300,1,3}; static final int[] REWARD={30,30,20,40,60,20,25};
  static String day(){return new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date());}
  static SharedPreferences sp(Context c){return c.getSharedPreferences("p",0);}
  /** bugünün 3 görevi (tarihten belirlenir) */
  static int[] today(){ int seed=Integer.parseInt(day()); Random r=new Random(seed); List<Integer> l=new ArrayList<>(); for(int i=0;i<ID.length;i++)l.add(i); Collections.shuffle(l,r); return new int[]{l.get(0),l.get(1),l.get(2)}; }
  static int prog(Context c,int i){return sp(c).getInt("q_"+day()+"_"+ID[i],0);}
  static boolean done(Context c,int i){return prog(c,i)>=TARGET[i];}
  static boolean claimed(Context c,int i){return sp(c).getBoolean("qc_"+day()+"_"+ID[i],false);}
  static boolean isToday(int i){for(int q:today())if(q==i)return true;return false;}
  static void inc(Context c,String id){add(c,id,1,false);}
  /** max=true: ilerlemeyi en yüksek değere ayarla (puan) */
  static void add(Context c,String id,int n,boolean max){ int i=Arrays.asList(ID).indexOf(id); if(i<0||!isToday(i))return; boolean was=done(c,i);
    int v=max?Math.max(prog(c,i),n):prog(c,i)+n; sp(c).edit().putInt("q_"+day()+"_"+ID[i],v).apply();
    if(!was&&done(c,i))Island.post(c,"goal",Island.A_STAR,"Görev tamam!",TITLE[i]+" · +"+REWARD[i]+" altın","✓",0xFF8FD18A,1f,4500,0);
    check(c); }
  static boolean claim(Context c,int i){ if(!done(c,i)||claimed(c,i))return false; sp(c).edit().putBoolean("qc_"+day()+"_"+ID[i],true).apply(); Coins.add(c,REWARD[i]); Needs.addXp(c,10); return true; }
  static int doneCount(Context c){int n=0;for(int q:today())if(done(c,q))n++;return n;}
  static void check(Context c){ if(doneCount(c)==3&&!sp(c).getBoolean("qa_"+day(),false)){ sp(c).edit().putBoolean("qa_"+day(),true).apply(); Coins.add(c,60);
      Island.post(c,"goal",Island.A_COIN,"Günlük hedef tamam","3/3 görev · +60 altın bonus","+60",0xFFF2C14E,1f,5500,0);} }
}
