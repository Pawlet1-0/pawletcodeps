# Play Console → Uygulama içeriği → Veri güvenliği formu (önerilen yanıtlar)

> Kendi uygulamanın gerçek davranışına göre son kontrolü sen yap. Aşağıdakiler bu sürümün koduna göredir.

**Uygulamanız gerekli kullanıcı veri türlerinden herhangi birini topluyor veya paylaşıyor mu?** Evet (AdMob nedeniyle)

**Aktarım sırasında şifreleniyor mu?** Evet  •  **Kullanıcılar veri silmeyi isteyebilir mi?** Hayır (Pawlet sunucuda veri tutmaz; uygulamayı kaldırmak cihazdaki verileri siler)

| Veri türü | Toplanıyor | Paylaşılıyor | Amaç | Kaynak |
|---|---|---|---|---|
| Cihaz veya diğer kimlikler (Reklam kimliği) | Evet | Evet | Reklam veya pazarlama, Analiz, Dolandırıcılığı önleme | Google AdMob SDK |
| Uygulama etkileşimleri (reklam tıklamaları/gösterimleri) | Evet | Evet | Reklam, Analiz | Google AdMob SDK |
| Kilitlenme günlükleri / Teşhis | Evet | Hayır | Analiz | Google AdMob SDK |
| Satın alma geçmişi | Evet | Hayır | Uygulama işlevselliği | Google Play Faturalandırma |

Pawlet'in kendisi hiçbir veriyi cihaz dışına göndermez. Erişilebilirlik ile alınan bilgiler (ön plandaki uygulama, kaydırma sayısı) cihazda kalır, bu yüzden "toplanan veri" sayılmaz.

**Diğer formlar**
- **Reklam içeriyor mu?** Evet
- **Hedef kitle:** 13–15, 16–17, 18+ (13 yaş altını SEÇME → Aile politikası ve ek kısıtlamalar gelir)
- **Reklam kimliği beyanı:** Evet, reklam için kullanılıyor
- **Erişilebilirlik API beyanı:** "Uygulamam Erişilebilirlik API'sini kullanıyor" → Amaç: *Dijital denge / ekran süresi yönetimi* + *diğer uygulamaların üstünde içerik gösterme*. İstenen video için: uygulamayı aç → açılan bilgilendirme penceresini göster → "Kabul et ve aç" → Erişilebilirlik ayarında Pawlet'i aç → adanın göründüğünü ve Instagram süre sınırının çalıştığını gösteren 30–60 sn ekran kaydı.
