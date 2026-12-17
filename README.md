# Restful-Booker Otomatik Servis Regresyon Testi Projesi

**Yazılım Test Mühendisliği Proje Ödevi** kapsamında **Java 17**, **Maven**, **JUnit 5** ve **Rest Assured** kullanılarak hazırlanmış otomatik REST API regresyon testi projesi ve **Yapay Zeka Destekli Yazılım Test Mühendisliği** sunumu.

---

## Ödev Gereksinimleri Karşılama Tablosu

| Gereksinim | Projede Nasıl Karşılandı? |
|---|---|
| Java / Maven / JUnit / Rest Assured | Java 17, Maven 3.9+, JUnit 5 (`junit-jupiter`), Rest Assured `5.5.0`, Jackson `2.18.1` |
| En az 1 GET ve 1 POST isteği | `GET` (`/ping`, `/booking`, `/booking/{id}`, filtreleme), `POST` (`/auth`, `/booking`) + `PUT`, `PATCH`, `DELETE` |
| En az birinde Request Body olması | `POST /auth` (`AuthRequest` POJO) ve `POST /booking` (`Booking` POJO) JSON request body içerir |
| Status code kontrolü | Tüm testlerde `.statusCode(...)` doğrulaması (`200`, `201`, `403`, `404`) |
| Response body değer kontrolleri | JSON path + Hamcrest matcher'ları ve `BookingResponse` POJO deserialization doğrulaması |
| X süre altında cevap kontrolü | Tüm isteklerde `.time(withinSla())` (`< 5000 ms`, `config.properties` üzerinden ayarlanabilir) |
| İyi test geliştirme pratikleri | Katmanlı mimari (`config`, `models`, `testdata`, `clients`, `base`, `tests`), bağımsız & kendini temizleyen testler, `@Tag("smoke")` / `@Tag("regression")` |
| Sunum dosyası | [`presentation/Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pptx`](presentation/Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pptx) |

---

## Proje Mimarisi

```text
restful-booker-regression-tests/
├── pom.xml                                        # Maven bağımlılıkları ve Surefire yapılandırması
├── README.md
├── presentation/
│   ├── Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pptx   # Ana sunum dosyası
│   └── SUNUM_VE_DEMO_REHBERI.md                             # Slayt + canlı demo konuşma notları
└── src/test/
    ├── resources/
    │   └── config.properties                      # Base URL, SLA süresi ve test kimlik bilgileri
    └── java/com/testengineering/
        ├── base/
        │   └── BaseApiTest.java                   # Ortak RequestSpecification, SLA ve alan doğrulayıcılar
        ├── clients/
        │   └── BookingClient.java                 # API Object Pattern (HTTP istek katmanı)
        ├── config/
        │   └── ConfigManager.java                 # config.properties ve -D parametre yönetimi
        ├── models/
        │   ├── AuthRequest.java                   # POST /auth POJO
        │   ├── Booking.java                       # Booking POJO
        │   ├── BookingDates.java                  # Nested check-in / check-out POJO
        │   └── BookingResponse.java               # POST /booking yanıt POJO
        ├── testdata/
        │   └── BookingDataFactory.java            # Deterministik test verisi üreticisi
        └── tests/
            ├── HealthAndAuthRegressionTest.java   # GET /ping ve POST /auth (pozitif & negatif)
            ├── BookingGetRegressionTest.java      # GET /booking, /booking/{id}, filtreleme & 404
            └── BookingLifecycleRegressionTest.java# POST /booking, E2E CRUD akışı & 403 güvenlik testi
```

### Uygulanan Tasarım ve Test Mühendisliği Pratikleri
- **API Object Pattern (`BookingClient`):** Endpoint URL'leri, header'lar ve HTTP metotları test sınıflarından soyutlanmıştır.
- **POJO Serileştirme (`Jackson`):** JSON gövdeleri manuel string birleştirme yerine tip güvenli Java nesneleriyle gönderilir ve doğrulanır.
- **Bağımsız & Kendini Temizleyen Testler (`Self-Cleaning`):** Paylaşılan online API verisine bağımlı kalmamak için testler kendi kaydını `POST` ile oluşturur ve `finally` bloğunda `DELETE` ile temizler.
- **Türkçe Locale Koruması:** Rest Assured'un dahili `HTTPBuilder` bileşenindeki `tr_TR` locale kaynaklı durum kodu eşleme hatasını önlemek için `pom.xml` (`argLine`) ve `BaseApiTest` içinde `Locale.US` yapılandırması uygulanmıştır.
- **Fail-on-Error & İsteğe Bağlı Tam Loglama:** Varsayılan olarak sadece doğrulama başarısız olduğunda request/response loglanır; demo sırasında `-Dlog.all=true` ile tüm HTTP trafiği yazdırılabilir.

---

## Kurulum ve Çalıştırma

### Gereksinimler
- **Java 17** (veya üzeri)
- **Apache Maven 3.8+**
- İnternet erişimi (`https://restful-booker.herokuapp.com`)

### Komutlar

```bash
# 1. Tüm otomatik regresyon testlerini çalıştır (10 test)
mvn clean test

# 2. Sadece Smoke testlerini çalıştır (4 test)
mvn test -Dgroups=smoke

# 3. Canlı demo için tüm HTTP Request & Response loglarını yazdırarak çalıştır
mvn test -Dlog.all=true

# 4. SLA yanıt süresi eşiğini dinamik olarak değiştir (ör. 3000 ms)
mvn test -Dmax.response.time.ms=3000
```

> **PowerShell Notu:** PowerShell'de `-D` parametrelerini tırnak içine alarak çalıştırın: `mvn test "-Dgroups=smoke"` veya `mvn test "-Dlog.all=true"`.
