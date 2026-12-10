package com.pawlet.islandpet;
/** Servis ile ekranlar arasında paylaşılan anlık durum */
public class Hub {
  static volatile String fgPkg=""; static volatile boolean editing;
  static volatile String noteText=""; static volatile long noteAt=0; static volatile int noteColor=0xFFD9A08A;
  static void note(String t,int col){noteText=t;noteColor=col;noteAt=System.currentTimeMillis();}
  static volatile PetAccessibility svc; static volatile String cutout="Bilinmiyor";
}
