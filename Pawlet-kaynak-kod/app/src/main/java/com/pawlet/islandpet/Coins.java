package com.pawlet.islandpet;
import android.content.Context;
/** Altın: görevler, mini oyunlar ve seviye atlamayla kazanılır; mağazada içerik açmaya harcanır. */
public class Coins {
  static int get(Context c){return c.getSharedPreferences("p",0).getInt("coins",100);}
  static void add(Context c,int n){c.getSharedPreferences("p",0).edit().putInt("coins",get(c)+n).apply();}
  static boolean spend(Context c,int n){int v=get(c);if(v<n)return false;c.getSharedPreferences("p",0).edit().putInt("coins",v-n).apply();return true;}
}
