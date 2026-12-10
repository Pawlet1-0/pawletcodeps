package com.pawlet.islandpet;
import android.content.Context;import java.io.*;import java.text.SimpleDateFormat;import java.util.*;
public class Crash {
  static boolean done; static long last;
  static void install(Context c){ if(done)return; done=true; Context a=c.getApplicationContext(); Thread.UncaughtExceptionHandler prev=Thread.getDefaultUncaughtExceptionHandler();
    Thread.setDefaultUncaughtExceptionHandler((t,e)->{log(a,"çökme",e); if(prev!=null)prev.uncaughtException(t,e);}); }
  static void log(Context c,String where,Throwable e){ long now=System.currentTimeMillis(); if(now-last<5000&&!where.equals("çökme"))return; last=now;
    StringWriter w=new StringWriter(); e.printStackTrace(new PrintWriter(w)); String st=w.toString(); if(st.length()>1800)st=st.substring(0,1800);
    String msg=new SimpleDateFormat("dd.MM HH:mm:ss",Locale.US).format(new Date(now))+" · "+where+" · "+Hub.fgPkg+"\n"+st;
    c.getSharedPreferences("p",0).edit().putString("crash",msg).commit(); }
}
