package com.pawlet.islandpet;
import android.content.*;import java.util.*;
/** Kilitli içerik: Premium her şeyi açar; ödüllü reklamla tek tek açılabilir. */
public class Store {
  // kilitli anahtarlar: sp_<tür>, acc_<n>, it_<eşya>
  static final Set<String> LOCKED=new HashSet<>(Arrays.asList("sp_3","sp_4","sp_5","acc_2","acc_3","acc_4","it_aqua","it_tree","it_lamp","it_art","it_tv","it_fire","it_books"));
  static boolean premium(Context c){return c.getSharedPreferences("p",0).getBoolean("premium",false);}
  static void setPremium(Context c,boolean v){c.getSharedPreferences("p",0).edit().putBoolean("premium",v).apply();}
  static boolean has(Context c,String key){ if(!LOCKED.contains(key)||premium(c))return true; return c.getSharedPreferences("p",0).getBoolean("unl_"+key,false); }
  static void unlock(Context c,String key){c.getSharedPreferences("p",0).edit().putBoolean("unl_"+key,true).apply();}
  static int lockedLeft(Context c){int n=0;for(String k:LOCKED)if(!has(c,k))n++;return n;}
}
