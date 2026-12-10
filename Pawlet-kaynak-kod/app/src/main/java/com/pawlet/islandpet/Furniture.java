package com.pawlet.islandpet;
import android.content.*;import android.graphics.*;import java.util.*;
/** Oda eşyaları: 120x60 birimlik odada x konumuyla durur. Çizim RoomArt'ta. */
public class Furniture {
  static final String[] IDS={"house","bowl","window","clock","shelf","art","tv","rug","plant","cushion","lamp","tree","aqua","water","fire","books"};
  static final String[] NAMES={"Kedi evi","Mama kabı","Pencere","Saat","Raf","Tablo","Televizyon","Halı","Saksı","Minder","Lambader","Tırmalama ağacı","Akvaryum","Su kabı","Şömine","Kitaplık"};
  static final float[] W={24,10,24,8,20,14,20,42,8,14,8,16,18,7,22,14};
  static final int[] KIND={1,1,0,0,0,0,1,2,1,1,1,1,1,1,1,1}; // 0 duvar, 1 zemin, 2 halı
  static final String DEF="house:72,bowl:46,water:58,window:12,clock:53,rug:22,plant:108,shelf:86";
  static final int[] WALLS={0xFFE9DCC6,0xFFB9C9B0,0xFF9FB6CC,0xFFD4A58E,0xFFC2B3D6,0xFF3A3F55};
  static final String[] WALL_N={"Krem","Adaçayı","Gök","Kiremit","Lila","Gece"};
  static final int[] FLOORS={0xFFB07A4E,0xFFD8B184,0xFFA9ADB3,0xFF7E9A7A,0xFFC98E8E};
  static final String[] FLOOR_N={"Meşe","Açık ahşap","Taş","Yeşil","Pembe"};
  static int idx(String id){for(int i=0;i<IDS.length;i++)if(IDS[i].equals(id))return i;return -1;}
  static boolean required(String id){return id.equals("house")||id.equals("bowl");}
  static String key(String id){return "it_"+id;}
  static LinkedHashMap<String,Float> load(Context c){ LinkedHashMap<String,Float> m=new LinkedHashMap<>(); String s=c.getSharedPreferences("p",0).getString("room",DEF);
    for(String part:s.split(",")){String[] a=part.split(":");if(a.length==2&&idx(a[0])>=0)try{m.put(a[0],Float.parseFloat(a[1]));}catch(Exception e){}}
    if(!m.containsKey("house"))m.put("house",70f); if(!m.containsKey("bowl"))m.put("bowl",43f); return m; }
  static void save(Context c,Map<String,Float> m){StringBuilder b=new StringBuilder();for(Map.Entry<String,Float> e:m.entrySet()){if(b.length()>0)b.append(',');b.append(e.getKey()).append(':').append(Math.round(e.getValue()));}
    c.getSharedPreferences("p",0).edit().putString("room",b.toString()).apply();}
  static final String[] WPAT={"Düz","Çizgili","Puantiye","Tuğla","Lambri"};
  static final String[] FPAT={"Parke","Dama","Halıfleks"};
  static float top(String id){switch(id){case "window":return 2.5f;case "clock":return 5.4f;case "shelf":return 11.5f;case "art":return 6.6f;case "tv":return 15;case "rug":return 44.2f;case "plant":return 22.5f;case "cushion":return 35.6f;
    case "lamp":return 8.5f;case "tree":return 13.6f;case "aqua":return 19.8f;case "house":return 11.6f;case "bowl":return 36.3f;case "water":return 37;case "fire":return 17.8f;case "books":return 11.5f;default:return 34;}}
  static float bottom(String id){switch(id){case "window":return 27f;case "clock":return 20f;case "shelf":return 22.3f;case "art":return 20.5f;case "rug":return 56.2f;default:return 41.2f;}}
}
