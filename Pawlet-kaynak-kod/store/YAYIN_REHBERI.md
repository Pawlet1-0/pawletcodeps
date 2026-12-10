# Pawlet – Play Store'a yükleme rehberi

## 0. Elindeki dosyalar
| Dosya | Ne işe yarar |
|---|---|
| `cikti/Pawlet-1.0.1.aab` | Play Console'a yüklenecek paket |
| `cikti/Pawlet-test.apk` | Telefona kurup denemek için (aynı kod) |
| `keystore/pawlet-upload.jks` + `keystore.properties` | **Yükleme anahtarın. Kaybedersen güncelleme yükleyemezsin.** İkisini de Google Drive / USB gibi 2 ayrı yere yedekle, kimseyle paylaşma. |
| `store/icon-512.png`, `store/feature-1024x500.png` | Mağaza simgesi ve tanıtım görseli |
| `store/magaza-metni.md` | Başlık, kısa ve tam açıklama |
| `store/gizlilik-politikasi.html` | Gizlilik politikası (internette yayınlanmalı) |
| `store/veri-guvenligi.md` | Veri güvenliği ve diğer formların yanıtları |

## 1. Yayından ÖNCE kodda değiştirmen gerekenler (`app/build.gradle`)
Şu anki reklam kimlikleri Google'ın **test** kimlikleri; gerçek para kazandırmaz.
1. **AdMob** (admob.google.com) → Uygulama ekle → "Pawlet" → Uygulama kimliğini kopyala → `admobAppId` yerine yaz.
2. AdMob'da 3 reklam birimi oluştur: **Banner (uyarlanabilir)**, **Geçiş (Interstitial)**, **Ödüllü (Rewarded)** → kimlikleri `AD_BANNER`, `AD_INTER`, `AD_REWARD` yerine yaz.
3. AdMob → Gizlilik ve mesajlaşma → **GDPR mesajı** oluştur (Avrupa kullanıcıları için zorunlu).
4. Gizlilik politikasını internette yayınla (ücretsiz: Google Sites veya GitHub Pages). `[e-posta adresin]` kısmını doldur. Linki `PRIVACY_URL` yerine yaz.
5. Her yeni sürümde `versionCode`'u 1 artır (1 → 2 → 3…).
6. Değişikliklerden sonra bana "yeniden derle" de, ya da Android Studio'da: Build → Generate Signed Bundle.

## 2. Google Play Console
1. play.google.com/console → geliştirici hesabı aç (tek seferlik 25 $). Kimlik doğrulaması birkaç gün sürebilir.
2. **Uygulama oluştur** → Ad: *Pawlet: Ekran Dostum* · Dil: Türkçe · Uygulama · Ücretsiz.
3. **Play Uygulama İmzalama**: varsayılanı kabul et (Google imzalar, sen yükleme anahtarıyla yüklersin).
4. **Para kazanma → Ürünler → Uygulama içi ürünler** → Ürün oluştur:
   - Ürün kimliği: `pawlet_premium` (birebir aynı olmalı)
   - Ad: Pawlet Premium · Fiyat: örn. 49,99 ₺ · Etkinleştir.
   - (Bunun için önce Ödeme profili oluşturman ve uygulamayı bir test kanalına yüklemiş olman gerekir.)
5. **Uygulama içeriği** bölümündeki tüm formlar → `store/veri-guvenligi.md` yanıtları.
   - **Erişilebilirlik API beyanı** zorunlu ve en kritik kısım. Video linki iste­nir (YouTube "liste dışı" yükleme olur).
6. **Mağaza girişi**: `magaza-metni.md` metinleri, `icon-512.png`, `feature-1024x500.png`, en az 2 telefon ekran görüntüsü (uygulamayı kurup Ev, Hayvan, Mağaza ekranlarının ve adanın görüntüsünü al).

## 3. Test → Yayın
- **Önemli:** Kasım 2023'ten sonra açılan *kişisel* geliştirici hesaplarında, üretime çıkmadan önce **kapalı test** zorunlu: **en az 12 test kullanıcısı 14 gün boyunca** uygulamayı yüklü tutmalı. Arkadaşlarının Gmail adreslerini test listesine ekle.
- Sıra: Dahili test (hızlı deneme) → Kapalı test (12 kişi, 14 gün) → Üretim için başvur → İnceleme (genelde 1–7 gün).

## 4. Reddedilme riskleri ve çözümleri
| Risk | Uygulamadaki önlem |
|---|---|
| Erişilebilirlik API'sinin amaç dışı kullanımı | Açılışta açık bilgilendirme penceresi var; açıklama metni ve `isAccessibilityTool=false` eklendi. Beyan formunu ve videoyu eksiksiz doldur. |
| "Dynamic Island" marka adı | Hiçbir yerde kullanılmıyor; "ada" deniyor. |
| Çocuklara yönelik görünüm | Hedef kitleyi 13+ seç, mağaza metninde çocuklara hitap etme. |
| Reklam politikası | Reklamlar sadece uygulama içinde; adada/diğer uygulamaların üstünde asla gösterilmiyor. Geçiş reklamı en fazla 3 dakikada bir ve sadece doğal molalarda (kaydet / düzenlemeyi bitir). |
