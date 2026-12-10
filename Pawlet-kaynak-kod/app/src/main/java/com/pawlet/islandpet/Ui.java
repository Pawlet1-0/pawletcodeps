package com.pawlet.islandpet;
import android.content.Context;import android.content.res.ColorStateList;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
public class Ui {
  // sıcak, "cozy" tema: krem kartlar, ahşap şeritler, mor vurgu
  static final int BG=0xFFF7EBD7,CARD=0xFFFFF8EC,LINE=0xFFEAD3AC,TILE=0xFFFBEBD0,TEXT=0xFF4A3424,SUB=0xFF8A6E55,MUTED=0xFFB89F82,
    OK=0xFF5DB35A,WARN=0xFFE0A030,BAD=0xFFE06B5E,ACC=0xFF7C5CD8,ACC_D=0xFF5B3FB4,ON_ACC=0xFFFFFFFF,BTN=0xFFF8E4C2,BTNLINE=0xFFD9B98A,BTN_D=0xFFD4AE78,
    WOOD=0xFFD9A066,WOOD_D=0xFFA8723E,GOLD=0xFFF2C14E,CLAUDE=0xFFD49A7E;
  static float D=1; static void init(Context c){D=c.getResources().getDisplayMetrics().density;}
  static int dp(float v){return Math.round(v*D);}
  static GradientDrawable bg(int fill,int stroke,float r){GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(r));if(stroke!=0)g.setStroke(dp(1),stroke);return g;}
  static TextView text(Context c,String s,float sp,int col,boolean medium){TextView t=new TextView(c);t.setText(s);t.setTextSize(sp);t.setTextColor(col);
    t.setTypeface(Typeface.create(medium?"sans-serif-medium":"sans-serif",Typeface.NORMAL));return t;}
  static LinearLayout col(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
  static LinearLayout row(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  static GradientDrawable bg2(int fill,int stroke,float r,float sw){GradientDrawable g=bg(fill,0,r);if(stroke!=0)g.setStroke(dp(sw),stroke);return g;}
  /** kabarık (3B) arka plan: altta koyu gölge, üstte yüz, üst kenarda ışık */
  static android.graphics.drawable.Drawable raised(int face,int shade,float r){
    GradientDrawable sh=bg(shade,0,r); GradientDrawable fc=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{RoomArt.sh(face,0.12f),face}); fc.setCornerRadius(dp(r));
    android.graphics.drawable.LayerDrawable l=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{sh,fc}); l.setLayerInset(1,0,0,0,dp(3)); return l; }
  static LinearLayout card(Context c,String label){LinearLayout l=col(c);l.setBackground(bg2(CARD,LINE,22,2));l.setPadding(dp(16),dp(14),dp(16),dp(16));l.setElevation(dp(2));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(14),dp(8),dp(14),dp(8));l.setLayoutParams(lp);
    if(label!=null){TextView t=ribbon(c,label);LinearLayout.LayoutParams tl=new LinearLayout.LayoutParams(-2,-2);tl.bottomMargin=dp(10);l.addView(t,tl);}return l;}
  /** ahşap etiket */
  static TextView ribbon(Context c,String s){TextView t=text(c,s,13f,0xFFFFFFFF,true);t.setBackground(raised(WOOD,WOOD_D,12));t.setPadding(dp(12),dp(4),dp(12),dp(7));t.setShadowLayer(dp(1),0,dp(1),0x55000000);return t;}
  static TextView btn(Context c,String s,Runnable r){TextView b=text(c,s,13.5f,TEXT,true);b.setBackground(raised(BTN,BTN_D,14));b.setPadding(dp(14),dp(9),dp(14),dp(12));b.setGravity(Gravity.CENTER);
    b.setOnClickListener(v->r.run());b.setOnTouchListener(PRESS);return b;}
  static TextView primary(Context c,String s,Runnable r){TextView b=btn(c,s,r);b.setBackground(raised(ACC,ACC_D,16));b.setTextColor(ON_ACC);b.setTextSize(15);b.setPadding(dp(16),dp(11),dp(16),dp(14));return b;}
  static void sel(TextView b,boolean on){if(on){b.setBackground(raised(ACC,ACC_D,14));b.setTextColor(ON_ACC);}}
  static View dot(Context c,int col){View v=new View(c);v.setBackground(bg(col,0,4));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(8),dp(8));lp.setMargins(0,0,dp(12),0);v.setLayoutParams(lp);return v;}
  static View sep(Context c){View v=new View(c);v.setBackgroundColor(0xFFEFDDBF);v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(1)));return v;}
  static void tint(SeekBar s){s.setProgressTintList(ColorStateList.valueOf(ACC));s.setThumbTintList(ColorStateList.valueOf(ACC));s.setProgressBackgroundTintList(ColorStateList.valueOf(0xFFE6D3B3));}
  static void tint(Switch s){int[][] st={{android.R.attr.state_checked},{}};s.setThumbTintList(new ColorStateList(st,new int[]{0xFFFFFFFF,0xFFFFFFFF}));s.setTrackTintList(new ColorStateList(st,new int[]{ACC,0xFFD9C4A3}));}
  static final View.OnTouchListener PRESS=new Press();
  /** hedef sürümde (Android 15) ekran kenardan kenara: sistem çubukları için boşluk bırak */
  static void edge(View root){ root.setOnApplyWindowInsetsListener((v,ins)->{ int t,b,l,r;
      if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets i=ins.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());t=i.top;b=i.bottom;l=i.left;r=i.right;}
      else{t=ins.getSystemWindowInsetTop();b=ins.getSystemWindowInsetBottom();l=ins.getSystemWindowInsetLeft();r=ins.getSystemWindowInsetRight();}
      v.setPadding(l,t,r,b); return ins; }); }
  /** sayfa açılışı: kartlar sırayla yumuşakça belirir */
  static void enter(ViewGroup g){ for(int i=0;i<g.getChildCount();i++){View v=g.getChildAt(i);v.setAlpha(0f);v.setTranslationY(dp(14));
      v.animate().alpha(1f).translationY(0).setStartDelay(Math.min(i,8)*45L).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();} }
  static void pop(View v){v.setScaleX(0.85f);v.setScaleY(0.85f);v.animate().scaleX(1).scaleY(1).setDuration(320).setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start();}
}
class Press implements View.OnTouchListener{ public boolean onTouch(View v,MotionEvent e){ int a=e.getActionMasked();
    if(a==MotionEvent.ACTION_DOWN)v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(70).start();
    else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)v.animate().scaleX(1f).scaleY(1f).setDuration(160).setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start();
    return false; } }
