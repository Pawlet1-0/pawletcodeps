package com.pawlet.islandpet;
import android.app.*;import android.content.*;import android.os.Build;
/** Yerel ada: Android 16 "Canlı Güncellemeler" (öne çıkarılmış süregelen bildirim).
 *  Bunu destekleyen telefonlarda bildirim durum çubuğunda çip olarak, kilit ekranında ve üreticinin adasında
 *  (ör. Samsung Now Bar, HyperOS, ColorOS/realme UI) görünebilir. Desteklemeyen telefonda hiçbir şey taklit edilmez. */
public class NativeIsland {
  static final String CH="island_live"; static final int ID=4711;
  static boolean notifAllowed(Context c){ if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)return false;
    return ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).areNotificationsEnabled(); }
  /** Android 16+ ve kullanıcı uygulamanın canlı güncellemelerine izin veriyor mu */
  static boolean promotedApi(){return Build.VERSION.SDK_INT>=36;}
  static boolean canPromote(Context c){ if(!promotedApi())return false; try{ NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      return (Boolean)NotificationManager.class.getMethod("canPostPromotedNotifications").invoke(nm);}catch(Throwable t){return false;} }
  static boolean supported(Context c){return canPromote(c)&&notifAllowed(c);}
  static void channel(Context c){ NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    if(nm.getNotificationChannel(CH)==null){NotificationChannel ch=new NotificationChannel(CH,"Akıllı Ada",NotificationManager.IMPORTANCE_DEFAULT);ch.setDescription("Şarj, pil ve hayvanının durumu için canlı güncellemeler");ch.setSound(null,null);ch.enableVibration(false);ch.setShowBadge(false);nm.createNotificationChannel(ch);} }
  static void show(Context c,Island.Ev e){ try{ channel(c);
      Intent open=new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
      PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
      boolean ongoing=e.cat.equals("charge");
      Notification.Builder b=new Notification.Builder(c,CH).setSmallIcon(R.drawable.ic_stat_paw).setContentTitle(e.title).setContentText(e.sub)
        .setContentIntent(pi).setOnlyAlertOnce(true).setOngoing(true).setCategory(Notification.CATEGORY_STATUS).setVisibility(Notification.VISIBILITY_PUBLIC);
      if(!ongoing)b.setTimeoutAfter(Math.max(4000,e.dur+2000));
      if(e.progress>=0)b.setProgress(100,Math.round(e.progress*100),false);
      android.os.Bundle x=new android.os.Bundle(); x.putBoolean("android.requestPromotedOngoing",true); b.addExtras(x);
      if(e.right!=null)try{Notification.Builder.class.getMethod("setShortCriticalText",String.class).invoke(b,e.right);}catch(Throwable t){}
      ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(ID,b.build());
    }catch(Throwable t){Crash.log(c,"yerel ada",t);} }
  static void cancel(Context c){try{((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(ID);}catch(Throwable t){}}
  /** uygulamanın canlı güncelleme ayarını aç (Android 16), yoksa bildirim ayarları */
  static Intent settings(Context c){ Intent i=new Intent(promotedApi()?"android.settings.APP_NOTIFICATION_PROMOTION_SETTINGS":android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
    i.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,c.getPackageName()); return i; }
}
