package com.pawlet.islandpet;
import android.content.*;import java.util.*;
/** Adadaki hayvan animasyonları. 5 tanesi ücretsiz; diğerleri reklamla (ya da Premium ile) açılır. Aynı anda en fazla 5 tanesi seçili olur. */
public class Anims {
  static final int ALL=-1, MAX=5;
  // id, ad, tür (-1 hepsi; 0 kedi,1 köpek,2 tavşan,3 tilki,4 panda,5 penguen), süre (sn), simge
  static final String[] ID ={"run","ball","hop","peek","yawn", "fly","flip","dance","peekb","look","stroll","tail","nod","wave","sneeze","hearts","zoom","sing","stars", "fish","bone","pant","carrot","superhop","dive","bamboo","roll","waddle","slide"};
  static final String[] NAME={"Koşu","Yumak","Zıplama","Gözetleme","Esneme", "Kelebek kovalama","Takla","Dans","Aşağıdan bakış","Etrafa bakınma","Gezinti","Kuyruk kovalama","Uyuklama","Selam","Hapşırma","Kalp yağmuru","Çılgın koşu","Şarkı","Yıldız yakalama", "Balık avı","Kemik","Dil çıkarma","Havuç","Süper zıplama","Kar dalışı","Bambu","Yuvarlanma","Paytak yürüyüş","Göbek kayması"};
  static final String[] ICON={"🏃","🧶","⬆","👀","🥱", "🦋","🤸","💃","🙈","🔍","🚶","🌀","😴","👋","🤧","💕","⚡","🎵","⭐", "🐟","🦴","👅","🥕","🚀","❄","🎋","🐼","🐧","🛷"};
  static final int[] SP={ALL,ALL,ALL,ALL,ALL, ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL,ALL, 0,1,1,2,2,3,4,4,5,5};
  static final float[] DUR={4.6f,5f,1.8f,4.2f,2.4f, 5.5f,2.2f,4.2f,3.6f,3f,6f,3.2f,3.5f,2.6f,2.6f,3.5f,4.5f,4f,4.5f, 4.5f,4.5f,3f,4f,2.2f,3.2f,4f,1.6f,5f,3.6f};
  static final String DEF="run,ball,hop,peek,yawn";
  static int idx(String id){for(int i=0;i<ID.length;i++)if(ID[i].equals(id))return i;return -1;}
  static boolean free(int i){return i<5;}
  static boolean has(Context c,int i){return free(i)||Store.premium(c)||c.getSharedPreferences("p",0).getBoolean("unl_an_"+ID[i],false);}
  static void unlock(Context c,int i){c.getSharedPreferences("p",0).edit().putBoolean("unl_an_"+ID[i],true).apply();}
  static boolean fits(int i,int species){return SP[i]==ALL||SP[i]==species;}
  static List<String> selected(Context c){ List<String> r=new ArrayList<>(); for(String s:c.getSharedPreferences("p",0).getString("anims",DEF).split(","))if(idx(s)>=0)r.add(s); return r; }
  static void save(Context c,List<String> l){c.getSharedPreferences("p",0).edit().putString("anims",String.join(",",l)).apply();}
  /** seçili ve bu türe uyan animasyonlar (boşsa ücretsizler) */
  static int[] active(Context c,int species){ List<Integer> r=new ArrayList<>(); for(String s:selected(c)){int i=idx(s);if(i>=0&&has(c,i)&&fits(i,species))r.add(i);}
    if(r.isEmpty())for(int i=0;i<5;i++)r.add(i); int[] a=new int[r.size()]; for(int i=0;i<a.length;i++)a[i]=r.get(i); return a; }
  static int unlockedCount(Context c){int n=0;for(int i=0;i<ID.length;i++)if(has(c,i))n++;return n;}
}
