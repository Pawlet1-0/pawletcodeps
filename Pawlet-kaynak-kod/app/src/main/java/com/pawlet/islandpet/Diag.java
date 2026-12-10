package com.pawlet.islandpet;
import android.content.Context;import java.text.SimpleDateFormat;import java.util.*;
public class Diag {
  static synchronized void add(Context c,String m){ android.content.SharedPreferences sp=c.getSharedPreferences("p",0); String old=sp.getString("diag","");
    String line=new SimpleDateFormat("HH:mm:ss",Locale.US).format(new Date())+" "+m; String[] ls=old.isEmpty()?new String[0]:old.split("\n");
    StringBuilder b=new StringBuilder(); int from=Math.max(0,ls.length-39); for(int i=from;i<ls.length;i++)b.append(ls[i]).append('\n'); b.append(line);
    sp.edit().putString("diag",b.toString()).apply(); }
}
