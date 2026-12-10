package com.pawlet.islandpet;
import android.content.*;import android.content.pm.PackageManager;
/** Ana ekran simgesini seçilen hayvana göre değiştirir (6 hazır simge, activity-alias ile). */
public class Icons {
  static void apply(Context c){ try{ SharedPreferences sp=c.getSharedPreferences("p",0); int s=sp.getBoolean("iconPet",true)?sp.getInt("species",0):0;
      if(s<0||s>5||!Store.has(c,"sp_"+s))s=0; if(sp.getInt("iconCur",0)==s)return; PackageManager pm=c.getPackageManager(); String pk=c.getPackageName();
      pm.setComponentEnabledSetting(new ComponentName(pk,pk+".L"+s),PackageManager.COMPONENT_ENABLED_STATE_ENABLED,PackageManager.DONT_KILL_APP);
      for(int i=0;i<6;i++)if(i!=s)pm.setComponentEnabledSetting(new ComponentName(pk,pk+".L"+i),PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);
      sp.edit().putInt("iconCur",s).apply(); }catch(Throwable t){Crash.log(c,"simge",t);} }
}
