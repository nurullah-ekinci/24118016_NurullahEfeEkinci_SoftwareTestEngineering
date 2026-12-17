# Sunum ve Canlı Demo Rehberi

Bu rehber, hocanın istediği **sunum + canlı kod çalıştırma** bölümünü akıcı ve kendinden emin bir şekilde sunabilmen için hazırlanmıştır.

---

## 1. Sunum Akışı (Yaklaşık 6-8 Dakika)

1. **Slayt 1 (Kapak):** Projenin amacını ve kullanılan teknoloji yığınını (Java 17, Maven, JUnit 5, Rest Assured) kısaca tanıt.
2. **Slayt 2-3 (Yazılım Test Mühendisliği & Regresyon):** Test piramidinde API katmanının neden en hızlı ve güvenilir katman olduğunu, otomatik regresyon testinin CI/CD içindeki önemini vurgula.
3. **Slayt 4-5 (Yapay Zeka Destekli Test Mühendisliği):**
   - Geleneksel otomasyon ile AI destekli yaklaşım farklarını (test senaryosu üretimi, self-healing, sentetik veri, log/kök neden analizi) tablo üzerinden anlat.
   - **Kritik vurgu:** AI test mühendisinin yerini almaz; insan denetimi (*Human-in-the-Loop*) ile mimari kararlar ve assertion kalitesi mühendisin sorumluluğundadır.
4. **Slayt 6-8 (Proje Mimarisi & 3'lü Assertion):**
   - Katmanlı yapıyı (`config`, `models`, `testdata`, `clients`, `base`, `tests`) göster.
   - Ödevdeki her zorunlu kriteri (GET, POST, JSON Request Body, Status Code, Response Body, X süre altı SLA kontrolü) nasıl karşıladığını açıkla.
5. **Slayt 9 (Canlı Demo):** IDE ve terminali açıp kodu göster ve çalıştır.
6. **Slayt 10 (Sonuç & Sorular):** Özetle ve soruları yanıtla.

---

## 2. Canlı Demo Adımları (Ekranda Gösterilecekler)

### Adım 1: Proje Yapısını Göster
- `pom.xml`: Rest Assured `5.5.0`, JUnit 5 `5.11.3`, Jackson `2.18.1` bağımlılıklarını göster.
- `ConfigManager.java` & `config.properties`: Base URL ve `5000 ms` SLA sınırının tek yerden yönetildiğini göster.
- `BookingClient.java`: Endpoint ve HTTP metotlarının test kodundan ayrı tutulduğunu (*API Object Pattern*) anlat.

### Adım 2: GET ve POST Testlerini Açıkla
- `BookingGetRegressionTest.java`:
  - `GET /booking` liste kontrolü
  - `GET /booking/{id}` dinamik oluşturulan kaydın alan doğrulaması
  - `GET /booking/999999999` negatif `404 Not Found` kontrolü
- `BookingLifecycleRegressionTest.java`:
  - `POST /booking` ile `Booking` POJO'sunun JSON Request Body olarak gönderilmesi
  - Dönen `bookingid`, tüm nested `bookingdates` alanları, status code (`200`) ve süre (`withinSla()`) kontrolleri
  - `POST -> GET -> PUT -> PATCH -> DELETE -> GET(404)` uçtan uca regresyon akışı
  - Token olmadan `PUT` denemesinde `403 Forbidden` güvenlik kontrolü

### Adım 3: Terminalde Canlı Çalıştır
PowerShell veya terminalde proje klasörüne girip şu komutları sırayla çalıştır:

```powershell
# Tüm 10 regresyon testini çalıştır:
mvn clean test

# İstersen HTTP Request/Response JSON gövdelerini canlı göstermek için tek bir POST testini log açık çalıştır:
mvn test "-Dtest=BookingLifecycleRegressionTest#shouldCreateBookingWithJsonRequestBody" "-Dlog.all=true"
```

---

## 3. GitHub'a Yükleme Adımları

Proje yerel Git deposu olarak hazırlanmıştır. GitHub'da **Public** bir repo oluşturduktan sonra proje klasöründe şu komutları çalıştırman yeterlidir:

```powershell
git branch -M main
git remote add origin https://github.com/<KULLANICI_ADIN>/<REPO_ADIN>.git
git push -u origin main
```

Ardından oluşan `https://github.com/<KULLANICI_ADIN>/<REPO_ADIN>` URL'sini hocanla paylaşabilirsin.
