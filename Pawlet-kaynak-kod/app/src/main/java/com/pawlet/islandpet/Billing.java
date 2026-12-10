package com.pawlet.islandpet;
import android.app.Activity;import android.content.Context;import android.os.*;import android.widget.Toast;
import com.android.billingclient.api.*;import java.util.*;
/** Google Play tek seferlik "Premium" satın alımı. Ürün kimliği: BuildConfig.PREMIUM_ID */
public class Billing implements PurchasesUpdatedListener, BillingClientStateListener {
  static Billing I; final Context c; BillingClient bc; ProductDetails pd; String price; Runnable onChange; final Handler h=new Handler(Looper.getMainLooper());
  static Billing get(Context c){ if(I==null)I=new Billing(c.getApplicationContext()); return I; }
  Billing(Context c){ this.c=c; bc=BillingClient.newBuilder(c).setListener(this).enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()).build(); bc.startConnection(this); }
  @Override public void onBillingSetupFinished(BillingResult r){ if(r.getResponseCode()!=BillingClient.BillingResponseCode.OK)return; query(); restore(); }
  @Override public void onBillingServiceDisconnected(){ h.postDelayed(()->{try{bc.startConnection(this);}catch(Throwable t){}},5000); }
  void query(){ QueryProductDetailsParams q=QueryProductDetailsParams.newBuilder().setProductList(Collections.singletonList(QueryProductDetailsParams.Product.newBuilder().setProductId(BuildConfig.PREMIUM_ID).setProductType(BillingClient.ProductType.INAPP).build())).build();
    bc.queryProductDetailsAsync(q,(r,list)->{ if(list!=null&&!list.isEmpty()){pd=list.get(0); ProductDetails.OneTimePurchaseOfferDetails o=pd.getOneTimePurchaseOfferDetails(); if(o!=null)price=o.getFormattedPrice();} changed(); }); }
  void restore(){ if(!bc.isReady())return; bc.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),(r,list)->{
      boolean has=false; for(Purchase p:list)if(p.getProducts().contains(BuildConfig.PREMIUM_ID)&&p.getPurchaseState()==Purchase.PurchaseState.PURCHASED){has=true;ack(p);}
      if(r.getResponseCode()==BillingClient.BillingResponseCode.OK)Store.setPremium(c,has); changed(); }); }
  void buy(Activity a){ if(pd==null){Toast.makeText(a,"Mağazaya bağlanılamadı. İnternetini kontrol edip tekrar dene.",Toast.LENGTH_LONG).show();query();return;}
    BillingFlowParams f=BillingFlowParams.newBuilder().setProductDetailsParamsList(Collections.singletonList(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(pd).build())).build();
    bc.launchBillingFlow(a,f); }
  @Override public void onPurchasesUpdated(BillingResult r,List<Purchase> list){ if(r.getResponseCode()==BillingClient.BillingResponseCode.OK&&list!=null)for(Purchase p:list){
      if(p.getProducts().contains(BuildConfig.PREMIUM_ID)&&p.getPurchaseState()==Purchase.PurchaseState.PURCHASED){Store.setPremium(c,true);ack(p);h.post(()->Toast.makeText(c,"Teşekkürler! Premium açıldı 🐾",Toast.LENGTH_LONG).show());}
      else if(p.getPurchaseState()==Purchase.PurchaseState.PENDING)h.post(()->Toast.makeText(c,"Ödeme bekleniyor; tamamlanınca Premium açılır.",Toast.LENGTH_LONG).show()); }
    changed(); }
  void ack(Purchase p){ if(p.isAcknowledged())return; bc.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build(),r->{}); }
  void changed(){ Runnable r=onChange; if(r!=null)h.post(r); }
}
