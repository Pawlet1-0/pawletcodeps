package com.pawlet.islandpet;
import android.app.Activity;import android.content.Context;import android.util.DisplayMetrics;import android.view.*;import android.widget.FrameLayout;
import com.google.android.gms.ads.*;import com.google.android.gms.ads.interstitial.*;import com.google.android.gms.ads.rewarded.*;
import com.google.android.ump.*;import java.util.concurrent.atomic.AtomicBoolean;
/** AdMob + kullanıcı izni (UMP). Premium'da hiç reklam yüklenmez. Reklam sadece uygulama içinde gösterilir, ada/şeritte asla. */
public class Ads {
  static final AtomicBoolean started=new AtomicBoolean(false); static boolean ready; static InterstitialAd inter; static RewardedAd reward; static long lastInter;
  static ConsentInformation ci;
  static void start(Activity a){ if(Store.premium(a))return;
    ci=UserMessagingPlatform.getConsentInformation(a);
    ci.requestConsentInfoUpdate(a,new ConsentRequestParameters.Builder().build(),
      ()->UserMessagingPlatform.loadAndShowConsentFormIfRequired(a,err->{ if(ci.canRequestAds())init(a); }),
      err->{ if(ci.canRequestAds())init(a); });
    if(ci.canRequestAds())init(a); }
  static boolean privacyOptions(){return ci!=null&&ci.getPrivacyOptionsRequirementStatus()==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;}
  static void showPrivacy(Activity a){UserMessagingPlatform.showPrivacyOptionsForm(a,e->{});}
  static void init(Activity a){ if(started.getAndSet(true))return; MobileAds.initialize(a.getApplicationContext(),s->{ready=true;loadInter(a);loadReward(a);}); }
  static void loadInter(Context c){ if(Store.premium(c)||!ready)return; InterstitialAd.load(c,BuildConfig.AD_INTER,new AdRequest.Builder().build(),new InterCb(c)); }
  static void loadReward(Context c){ if(Store.premium(c)||!ready)return; RewardedAd.load(c,BuildConfig.AD_REWARD,new AdRequest.Builder().build(),new RewardCb(c)); }
  /** doğal bir mola anında (kaydetme, düzenlemeyi bitirme) çağrılır; en fazla 3 dakikada bir */
  static void maybeInter(Activity a){ if(Store.premium(a)||inter==null)return; long now=System.currentTimeMillis(); if(now-lastInter<180_000)return; lastInter=now;
    InterstitialAd ad=inter; inter=null; ad.show(a); loadInter(a.getApplicationContext()); }
  static boolean rewardReady(){return reward!=null;}
  /** ödül kazanılırsa onReward çalışır */
  static void showReward(Activity a,Runnable onReward){ if(reward==null){loadReward(a);return;} RewardedAd ad=reward; reward=null;
    ad.show(a,item->a.runOnUiThread(onReward)); loadReward(a.getApplicationContext()); }
  static View banner(Activity a){ if(Store.premium(a)||!ready)return null; AdView v=new AdView(a); v.setAdUnitId(BuildConfig.AD_BANNER);
    DisplayMetrics m=a.getResources().getDisplayMetrics(); int w=(int)(m.widthPixels/m.density);
    v.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(a,w)); v.loadAd(new AdRequest.Builder().build()); return v; }
}
class InterCb extends InterstitialAdLoadCallback{ final Context c; InterCb(Context c){this.c=c.getApplicationContext();}
  @Override public void onAdLoaded(InterstitialAd ad){Ads.inter=ad;} @Override public void onAdFailedToLoad(LoadAdError e){Ads.inter=null;} }
class RewardCb extends RewardedAdLoadCallback{ final Context c; RewardCb(Context c){this.c=c.getApplicationContext();}
  @Override public void onAdLoaded(RewardedAd ad){Ads.reward=ad;} @Override public void onAdFailedToLoad(LoadAdError e){Ads.reward=null;} }
