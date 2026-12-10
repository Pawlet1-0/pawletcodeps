package com.pawlet.islandpet;
import android.content.*;import java.text.SimpleDateFormat;import java.util.*;
public class Usage {
  static final String IG="com.instagram.android"; static final String[] TT={"com.zhiliaoapp.musically","com.ss.android.ugc.trill","com.ss.android.ugc.aweme"};
  static String key(String pk){ if(pk==null)return null; if(pk.equals(IG))return "ig"; for(String t:TT)if(pk.equals(t))return "tt"; return null; }
  static String name(String k){return k.equals("ig")?"Instagram":"TikTok";}
  static final Map<String,long[]> m=new HashMap<>(); // [bugünSn, reels, oturumSn, sonGörülme(ms)]
  static String day=""; static int dirty;
  static synchronized long[] get(Context c,String k){ String d=new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date()); SharedPreferences sp=c.getSharedPreferences("p",0);
    if(!d.equals(day)){ day=d; m.clear(); }
    long[] v=m.get(k); if(v==null){ boolean same=d.equals(sp.getString("u_day",""));
      v=new long[]{same?sp.getLong("u_"+k+"_sec",0):0,same?sp.getLong("u_"+k+"_reels",0):0,sp.getLong("u_"+k+"_sess",0),sp.getLong("u_"+k+"_seen",0)}; m.put(k,v);}
    return v; }
  static synchronized void save(Context c){ SharedPreferences.Editor e=c.getSharedPreferences("p",0).edit().putString("u_day",day);
    for(Map.Entry<String,long[]> x:m.entrySet()){long[] v=x.getValue();String k=x.getKey();e.putLong("h_"+day+"_"+k+"_sec",v[0]).putLong("h_"+day+"_"+k+"_reels",v[1]).putLong("u_"+k+"_sec",v[0]).putLong("u_"+k+"_reels",v[1]).putLong("u_"+k+"_sess",v[2]).putLong("u_"+k+"_seen",v[3]);} e.apply(); }
  static long sess(Context c,String k){ long[] v=get(c,k); if(v[3]>0&&System.currentTimeMillis()-v[3]>3600_000L&&!k.equals(key(Hub.fgPkg)))return 0; return v[2]; }
  static long resetIn(Context c,String k){ long[] v=get(c,k); return Math.max(0,3600_000L-(System.currentTimeMillis()-v[3])); }
  static int limitMin(Context c,String k){return c.getSharedPreferences("p",0).getInt("lim_"+k,0);}
  /** her saniye çağrılır; süre dolduysa true döner */
  static synchronized boolean tick(Context c,String fg,boolean screenOn){ String k=key(fg); boolean over=false;
    if(k!=null&&screenOn){ long[] v=get(c,k); long now=System.currentTimeMillis();
      if(v[3]>0&&now-v[3]>3600_000L)v[2]=0; // 1 saat kapalı kaldıysa oturum sıfırlanır
      int lim=limitMin(c,k); if(lim>0&&v[2]>=lim*60L)over=true; else {v[0]++;v[2]++;} v[3]=now; }
    if(++dirty>=5){dirty=0;save(c);} return over; }
  static synchronized void reel(Context c,String k){ get(c,k)[1]++; }
  /** geçmiş: n gün önceki toplam saniye (ig+tt) ve video sayısı */
  static long[] dayTotal(Context c,int ago){ Calendar k=Calendar.getInstance(); k.add(Calendar.DAY_OF_YEAR,-ago); String d=new SimpleDateFormat("yyyyMMdd",Locale.US).format(k.getTime());
    SharedPreferences sp=c.getSharedPreferences("p",0); long s=0,r=0; for(String x:new String[]{"ig","tt"}){ if(ago==0){long[] v=get(c,x);s+=v[0];r+=v[1];} else {s+=sp.getLong("h_"+d+"_"+x+"_sec",0);r+=sp.getLong("h_"+d+"_"+x+"_reels",0);} } return new long[]{s,r}; }
  static String fmt(long sec){ long h=sec/3600,mi=sec/60%60; return h>0?h+" sa "+mi+" dk":mi+" dk"; }
}
