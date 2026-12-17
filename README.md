# E-Ticaret ve Sipariş Yönetim Sistemi (PRJ-5)

**Kırklareli Üniversitesi — Mühendislik Fakültesi — Yazılım Mühendisliği Bölümü**
**Ders:** Yazılım Mimarisi ve Tasarımı — Dönem Projesi

> Müşterilerin ürünleri inceleyip sepete ekleyebildiği ve sipariş oluşturabildiği; yöneticilerin ürün, kategori, stok ve sipariş süreçlerini yönetebildiği Java masaüstü uygulaması.

## İçindekiler
1. [Ekip Üyeleri](#1-ekip-üyeleri)
2. [Projenin Amacı ve Kapsamı](#2-projenin-amacı-ve-kapsamı)
3. [Özellikler](#3-özellikler)
4. [Kullanıcı Rolleri ve Yetkiler](#4-kullanıcı-rolleri-ve-yetkiler)
5. [Kullanılan Teknolojiler](#5-kullanılan-teknolojiler)
6. [Uygulama Mimarisi](#6-uygulama-mimarisi)
7. [Tasarım Desenleri](#7-tasarım-desenleri)
8. [Abstract Class'lar](#8-abstract-classlar)
9. [UML Diyagramları](#9-uml-diyagramları)
10. [İş Kuralları](#10-iş-kuralları)
11. [Kurulum ve Çalıştırma](#11-kurulum-ve-çalıştırma)
12. [Proje Klasör Yapısı](#12-proje-klasör-yapısı)

---

## 1. Ekip Üyeleri

| Ad Soyad | Öğrenci No | GitHub | Sorumluluk Alanı |
|---|---|---|---|
|1210505902 - Tülay Tuncay | _..._ | [@kullanici1](https://github.com/tulaytuncay) | Veritabanı, DAO katmanı, Singleton, Factory, State, yönetici ekranları |
|5210505064 - Emre Çalışkan | _..._ | [@kullanici2](https://github.com/emrecalskan) | Servisler, Observer, Strategy, Facade, müşteri ekranları, UML |

---

## 2. Projenin Amacı ve Kapsamı

**Amaç:** Bir çevrim içi mağazanın temel süreçlerini (ürün kataloğu → sepet → sipariş → ödeme → sipariş takibi) uçtan uca yöneten, rol bazlı yetkilendirmeye sahip bir uygulama geliştirmek ve bu süreçte nesne yönelimli tasarım ilkeleri ile tasarım desenlerini **gerçek bir problemi çözecek şekilde** uygulamak.

**Kapsam:**
- Müşteri tarafı: kayıt/giriş, profil, ürün arama, sepet, sipariş, simüle ödeme, sipariş takibi ve iptali, bildirimler.
- Yönetici tarafı: ürün, kategori ve stok yönetimi; siparişleri filtreleme ve durum güncelleme; kritik stok bildirimleri.
- Kapsam dışı: gerçek ödeme altyapısı (ödeme **simüle** edilir), kargo entegrasyonu, ürün yorumları (opsiyonel).

---

## 3. Özellikler

### Müşteri
- ✅ Kayıt olma, giriş (kullanıcı adı **veya** e-posta), profil görüntüleme/güncelleme, şifre değiştirme
- ✅ Ürünleri **ad, kategori ve fiyat aralığına** göre arama
- ✅ Ürün detayı: açıklama, fiyat, stok durumu, kategori
- ✅ Sepete ekleme, sepetten çıkarma, adet güncelleme; **toplam sistem tarafından hesaplanır**
- ✅ Sepetten sipariş oluşturma (teslimat adresi zorunlu)
- ✅ Ödeme simülasyonu: Kredi Kartı / Kapıda Ödeme (+₺15) / Havale-EFT (%2 indirim)
- ✅ Siparişleri listeleme, detay, durum geçmişi ile takip, uygun durumlarda iptal
- ✅ Bildirimler (sipariş alındı, durum değişti)

### Yönetici
- ✅ Ürün CRUD (ad, açıklama, kategori, fiyat, stok), ad/kategoriye göre arama
- ✅ Ürünü aktif/pasif yapma (pasif ürün müşteriye görünmez)
- ✅ Stok görüntüleme ve güncelleme (kritik stoklar kırmızı gösterilir)
- ✅ Kategori CRUD
- ✅ Siparişleri **müşteri, tarih aralığı ve durum**a göre filtreleme
- ✅ Sipariş durumu güncelleme: Oluşturuldu → Onaylandı → Hazırlanıyor → Kargoya Verildi → Teslim Edildi / İptal Edildi
- ✅ Kritik stok bildirimleri

---

## 4. Kullanıcı Rolleri ve Yetkiler

| İşlem | Müşteri | Yönetici |
|---|:---:|:---:|
| Kayıt ol (yeni müşteri hesabı) | ✅ | — |
| Giriş, profil, şifre değiştir, bildirimler | ✅ (yalnızca kendisi) | ✅ (yalnızca kendisi) |
| Ürün ara / detay görüntüle | ✅ (yalnızca aktif ürünler) | ✅ (aktif + pasif) |
| Sepet işlemleri, sipariş oluşturma | ✅ | ❌ |
| Siparişlerini görüntüleme | ✅ (yalnızca **kendi** siparişleri) | ✅ (tüm siparişler) |
| Sipariş iptali | ✅ yalnızca *Oluşturuldu* / *Onaylandı* | ✅ *Oluşturuldu* / *Onaylandı* / *Hazırlanıyor* |
| Sipariş durum güncelleme | ❌ | ✅ |
| Ürün / kategori / stok yönetimi | ❌ | ✅ |

**Yetkilendirme iki katmanda yapılır:**
1. **Arayüz:** Giriş yapan kullanıcının rolüne göre farklı pencere açılır (`CustomerFrame` / `AdminFrame`). Müşteri penceresinde yönetim sekmeleri hiç yoktur.
2. **Servis katmanı:** `AuthorizationGuard` her işlemde rolü ve kayıt sahipliğini tekrar kontrol eder (`requireAdmin`, `requireCustomer`, `requireOwnerOrAdmin`). Böylece arayüz atlatılsa bile yetkisiz işlem yapılamaz.

**Demo hesaplar** (ilk çalıştırmada otomatik oluşturulur):

| Rol | Kullanıcı adı | Şifre |
|---|---|---|
| Yönetici | `admin` | `admin123` |
| Müşteri | `musteri` | `musteri123` |
| Müşteri2 | `musteri2` | `musteri2123` | 

Test kredi kartı: `4111 1111 1111 1111`, son kullanma: gelecekte herhangi bir tarih (ör. `12/29`), CVV: `123`.

---

## 5. Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Dil | Java 17+ |
| Arayüz | Java Swing (Nimbus görünümü) |
| Veritabanı | SQLite (ilişkisel, dosya tabanlı: `eticaret.db`) |
| Veri erişimi | JDBC (`org.xerial:sqlite-jdbc`) |
| Derleme | Apache Maven |
| Şifre güvenliği | SHA-256 + rastgele salt |
| UML | PlantUML kaynakları (`docs/diagrams/*.puml`) + bu README'deki Mermaid diyagramları |

**Neden SQLite?** Ayrı bir veritabanı sunucusu kurmayı gerektirmez. Veriler tek bir dosyada kalıcı olarak saklanır, yine de yabancı anahtarlar, CHECK kısıtları ve transaction'larla tam bir **ilişkisel** veritabanıdır.

---

## 6. Uygulama Mimarisi

Uygulama **katmanlı mimari** ile tasarlanmıştır. Her katman yalnızca bir alt katmanla konuşur:

```mermaid
flowchart TD
    UI["<b>Sunum Katmanı (ui)</b><br/>LoginFrame, CustomerFrame, AdminFrame,<br/>paneller ve diyaloglar (Swing)"]
    FAC["<b>Facade</b><br/>CheckoutFacade"]
    SRV["<b>Servis Katmanı (service)</b><br/>AuthService, ProductService, CartService,<br/>OrderService, CategoryService, AuthorizationGuard"]
    PAT["<b>Desenler (pattern)</b><br/>State, Observer, Strategy, Factory"]
    DAO["<b>Veri Erişim Katmanı (dao)</b><br/>BaseDao#lt;T#gt; → UserDao, ProductDao, OrderDao, ..."]
    DB[("<b>SQLite</b><br/>eticaret.db<br/>DatabaseConnection (Singleton)")]
    MODEL["<b>Model (model)</b><br/>User, Customer, Admin, Product,<br/>Order, OrderItem, CartItem ..."]

    UI --> FAC
    UI --> SRV
    FAC --> PAT
    SRV --> PAT
    FAC --> DAO
    SRV --> DAO
    DAO --> DB
    UI -.-> MODEL
    SRV -.-> MODEL
    DAO -.-> MODEL
```

- **ui:** Yalnızca görüntü ve kullanıcı etkileşimi. İş kuralı içermez, servisleri çağırır.
- **service / facade:** İş kuralları, doğrulama, yetkilendirme, transaction yönetimi.
- **dao:** SQL sorguları. Her tablo için bir DAO bulunur ve hepsi `BaseDao<T>`'den türer.
- **model:** Veri taşıyan sınıflar.
- **config:** `DatabaseConnection` (Singleton), şema kurulumu, `AppContext` (nesnelerin birbirine bağlandığı yer).

---

## 7. Tasarım Desenleri

Projede **6 farklı tasarım deseni** kullanılmıştır: 4 zorunlu ve 2 ek desen.

| # | Desen | Tür | Sınıflar | Çözdüğü problem |
|---|---|---|---|---|
| 1 | **Singleton** | Zorunlu | `DatabaseConnection` | Tek veritabanı bağlantısı, ortak transaction |
| 2 | **Factory** | Zorunlu | `UserFactory`, `OrderStateFactory` | Doğru türde nesne oluşturma |
| 3 | **Observer** | Zorunlu | `OrderEventPublisher`, `OrderObserver` + 5 gözlemci, `BaseMainFrame` | Sipariş olaylarına birden çok bileşenin tepki vermesi |
| 4 | **State** | Zorunlu | `OrderState` + 6 durum sınıfı, `Order` (context) | Duruma göre değişen sipariş davranışı ve geçerli geçişler |
| 5 | **Strategy** | Ek desen 1 | `PaymentStrategy` + 3 ödeme yöntemi | Değiştirilebilir ödeme yöntemleri |
| 6 | **Facade** | Ek desen 2 | `CheckoutFacade` | Çok adımlı sipariş sürecini tek metotla sunma |

### 7.1 Singleton — `config/DatabaseConnection`

**Problem:** DAO'lar, observer'lar ve facade aynı veritabanına erişiyor. Herkes kendi bağlantısını açarsa SQLite dosyası kilitlenebilir (`database is locked`). Daha önemlisi, bir sipariş işlemindeki *stok düşme + sipariş kaydı + sepet boşaltma* adımları **aynı transaction** içinde olmalıdır. Bu da hepsinin aynı bağlantıyı kullanmasını gerektirir.

**Uygulama:**
- Constructor `private`, yani dışarıdan `new DatabaseConnection()` yazılamaz.
- `private static volatile DatabaseConnection instance` tek örneği tutar.
- `getInstance()` *double-checked locking* ile tembel (lazy) ve thread-safe biçimde tek örneği oluşturur.
- `inTransaction(...)` metodu işi tek bağlantıda yürütür, hata olursa `rollback` yapar.

**Desen kullanılmasaydı:** Her sınıf ayrı bağlantı açardı, transaction bütünlüğü sağlanamazdı ve yarım kalan siparişler oluşabilirdi.

### 7.2 Factory — `pattern/factory/UserFactory`, `pattern/state/OrderStateFactory`

**Problem 1 (UserFactory):** `users` tablosunda müşteri ve yönetici aynı tabloda tutulur ve `role` sütunuyla ayrılır. Satır okunurken `Customer` mı `Admin` mı oluşturulacağına karar vermek gerekir. Bu karar DAO'ya, giriş ekranına ve kayıt servisine ayrı ayrı yazılırsa kod tekrarlanır. Yeni bir rol eklendiğinde de her yerin değişmesi gerekir.

**Problem 2 (OrderStateFactory):** Veritabanındaki `"SHIPPED"` gibi bir metnin doğru `OrderState` nesnesine (`ShippedState`) çevrilmesi gerekir.

**Uygulama:** İki fabrika da `if-else`/`switch` yerine `EnumMap<Rol/Durum, Supplier<...>>` ile bir **kayıt tablosu** kullanır. İstemci yalnızca soyut tipi (`User`, `OrderState`) görür. Yeni bir rol veya durum eklemek için haritaya bir satır eklemek yeterlidir.

```java
User user = UserFactory.fromResultSet(rs);   // Customer mı Admin mi? Fabrika bilir.
order.setState(OrderStateFactory.fromDatabase(rs.getString("status")));
```

**Desen kullanılmasaydı:** `new Customer()` / `new Admin()` kararları ve `switch(status)` blokları projenin birçok yerine dağılırdı.

### 7.3 Observer — `pattern/observer/*`

**Problem:** Bir siparişin durumu değiştiğinde birden çok iş yapılmalıdır: iptal edildiyse stok geri yüklenmeli, ödeme iade edilmeli, müşteriye bildirim gitmeli, durum geçmişine kayıt düşülmeli ve açık ekran yenilenmeli. Bunların hepsi `OrderService` içine yazılırsa servis her şeyi bilen dev bir sınıfa dönüşür.

**Uygulama:**
- **Subject:** `OrderEventPublisher` (`subscribe`, `unsubscribe`, `publish`)
- **Observer arayüzü:** `OrderObserver.onOrderEvent(OrderEvent)`
- **Somut gözlemciler:**

| Gözlemci | Tepki verdiği olay | Yaptığı iş |
|---|---|---|
| `StatusHistoryObserver` | Her olay | `order_status_history` tablosuna kayıt |
| `StockRestoreObserver` | İptal | Siparişteki ürünlerin stoğunu geri yükler |
| `PaymentRefundObserver` | İptal | Kartla ödenmişse ödemeyi "İade Edildi" yapar |
| `CustomerNotificationObserver` | Oluşturma + durum değişikliği | Müşteriye bildirim yazar |
| `LowStockAlertObserver` | Oluşturma | Stoğu kritik seviyenin altına düşen ürünler için yöneticilere bildirim gönderir |
| `BaseMainFrame` (arayüz) | Her olay | Açık sekmeyi ve bildirim sayacını otomatik yeniler (pencere kapanınca abonelikten çıkar) |

Abonelikler `AppContext` içinde yapılır. `OrderService` ve `CheckoutFacade` yalnızca `publisher.publish(event)` çağırır ve kimin dinlediğini bilmez.

**Desen kullanılmasaydı:** Yeni bir tepki eklemek (ör. e-posta gönderme) için `OrderService` değiştirilmek zorunda kalırdı. Bu da Open/Closed ilkesine aykırıdır.

### 7.4 State — `pattern/state/*`

**Problem:** Bir siparişin yapabileceği işlemler durumuna bağlıdır. Teslim edilmiş bir sipariş iptal edilemez, oluşturulmuş bir sipariş doğrudan kargoya verilemez. Bu kuralları `Order` içinde `if (status == ...)` ile yazmak her metotta durum kontrolünü tekrarlar.

**Uygulama:**
- **Context:** `Order`, mevcut durumunu bir `OrderState` alanında tutar. `confirm()`, `ship()`, `cancel()` gibi istekleri bu nesneye **devreder**.
- **Abstract State:** `OrderState` **bütün geçişleri varsayılan olarak yasaklar** (hata fırlatır).
- **Somut durumlar:** Her durum yalnızca kendisi için geçerli geçişleri override eder:

| Durum sınıfı | İzin verilen geçişler | Müşteri iptal edebilir mi? |
|---|---|---|
| `CreatedState` | `confirm`, `cancel` | ✅ |
| `ConfirmedState` | `prepare`, `cancel` | ✅ |
| `PreparingState` | `ship`, `cancel` | ❌ (yalnızca yönetici) |
| `ShippedState` | `deliver` | ❌ |
| `DeliveredState` | — (son durum) | ❌ |
| `CancelledState` | — (son durum) | ❌ |

"Teslim edilmiş sipariş iptal edilemez" kuralı ayrı bir `if` ile yazılmamıştır. `DeliveredState`'in `cancel()` metodunu **override etmemesiyle** kendiliğinden sağlanır. Arayüzdeki butonlar da `state.getAvailableActions()` sonucuna göre oluşturulur.

**Desen kullanılmasaydı:** Her işlem metodunda büyük `switch` blokları olurdu. Yeni bir durum (ör. "İade Talebi") eklemek bu blokların hepsini değiştirmeyi gerektirirdi.

### 7.5 Strategy (Ek desen 1) — `pattern/strategy/*`

**Problem:** Ödeme yöntemlerinin doğrulaması, ek ücreti ve ödeme sonrası durumu farklıdır:

| Strateji | `validate()` | `calculateFee()` | Ödeme durumu |
|---|---|---|---|
| `CreditCardPayment` | Kart no (Luhn algoritması), CVV, son kullanma tarihi | ₺0 | Ödendi |
| `CashOnDeliveryPayment` | — | +₺15 hizmet bedeli | Kapıda Ödenecek |
| `BankTransferPayment` | — | %2 indirim | Havale Bekleniyor |

**Uygulama:** `CheckoutFacade` hangi stratejinin geldiğini bilmez. Yalnızca `PaymentStrategy` arayüzünün metotlarını çağırır. Kullanıcı ödeme ekranında yöntem değiştirdikçe farklı bir strateji nesnesi oluşur ve tutar anında yeniden hesaplanır.

**Neden seçildi:** E-ticarette ödeme yöntemleri sık değişir (ör. dijital cüzdan eklemek). Yeni yöntem = yeni bir sınıf. Sipariş kodu değişmez.

### 7.6 Facade (Ek desen 2) — `pattern/facade/CheckoutFacade`

**Problem:** "Siparişi Onayla" butonunun arkasında birçok adım çalışır: sepeti okumak, ürünleri doğrulamak, ödeme ücretini hesaplamak, ödemeyi almak, siparişi ve kalemlerini kaydetmek, stokları düşmek, sepeti boşaltmak ve olay yayınlamak. Bu işlemler 6 farklı bileşene (CartDao, ProductDao, OrderDao, PaymentStrategy, OrderStateFactory, OrderEventPublisher) dağılmıştır.

**Uygulama:** Bu karmaşık alt sistemin tamamı tek bir basit metodun arkasına gizlenir:

```java
CheckoutResult r = checkoutFacade.placeOrder(customer, address, paymentStrategy);
```

Arayüz (`CheckoutDialog`) yalnızca facade'ı bilir. Facade tüm adımları **tek transaction** içinde yürütür, bir adım başarısız olursa hiçbiri kaydedilmez.

**Neden seçildi:** Arayüzün iş mantığıyla dolmasını engeller. İleride web arayüzü eklenirse aynı akış tekrar yazılmaz.

---

## 8. Abstract Class'lar

Yönerge en az 2 abstract class istemektedir. Projede **4 tane** vardır:

| Abstract class | Ortak davranış / özellik | Abstract metotlar | Somut alt sınıflar |
|---|---|---|---|
| `model.User` | Kimlik bilgileri, şifre özeti, `getDisplayName()` | `getRole()`, `canManageStore()`, `getHomeScreenTitle()` | `Customer`, `Admin` |
| `pattern.state.OrderState` | Tüm geçişleri varsayılan olarak yasaklama, `transition()`, hata mesajı üretme | `getStatus()`, `getAvailableActions()` | 6 durum sınıfı |
| `dao.BaseDao<T>` | Bağlantı alma, parametre bağlama, `findById`, `findAll`, `deleteById`, hata yönetimi | `getTableName()`, `mapRow(ResultSet)` | 6 DAO sınıfı |
| `ui.common.BaseMainFrame` | Üst bilgi çubuğu, çıkış, sekmeler, bildirim sayacı, Observer aboneliği | — (iskelet sınıf) | `CustomerFrame`, `AdminFrame` |

---

## 9. UML Diyagramları

> Aşağıdaki diyagramları GitHub doğrudan çizer (Mermaid). Klasik UML gösterimindeki PlantUML kaynakları `docs/diagrams/` klasöründedir (IntelliJ PlantUML eklentisi veya [plantuml.com](https://www.plantuml.com/plantuml) ile PNG'ye çevrilebilir).

### 9.1 Use-Case Diyagramı

```mermaid
flowchart LR
    Z(["👤 Ziyaretçi"])
    M(["👤 Müşteri"])
    Y(["👤 Yönetici"])

    subgraph SYS["E-Ticaret Sistemi"]
        direction TB
        UC1(["Kayıt Ol"])
        UC2(["Giriş Yap"])
        UC3(["Profil Görüntüle / Güncelle<br/>Şifre Değiştir"])
        UC4(["Bildirimleri Görüntüle"])
        UC5(["Ürün Ara<br/>(ad, kategori, fiyat)"])
        UC6(["Ürün Detayı"])
        UC7(["Sepet İşlemleri<br/>(ekle, çıkar, adet)"])
        UC8(["Sipariş Oluştur"])
        UC9(["Ödeme Yap (simülasyon)"])
        UC10(["Siparişlerini Takip Et"])
        UC11(["Siparişini İptal Et"])
        UC12(["Ürün CRUD<br/>Aktif / Pasif"])
        UC13(["Stok Yönetimi"])
        UC14(["Kategori CRUD"])
        UC15(["Siparişleri Listele / Filtrele"])
        UC16(["Sipariş Durumu Güncelle"])
    end

    Z --- UC1
    Z --- UC2
    M --- UC2 & UC3 & UC4 & UC5 & UC6 & UC7 & UC8 & UC10 & UC11
    Y --- UC2 & UC3 & UC4 & UC12 & UC13 & UC14 & UC15 & UC16
    UC8 -. "«include»" .-> UC9
    UC11 -. "«extend»" .-> UC10
    UC16 -. "«extend»" .-> UC15
```

### 9.2 ER Diyagramı

```mermaid
erDiagram
    USERS {
        INTEGER id PK
        TEXT username UK
        TEXT email UK
        TEXT password_hash
        TEXT salt
        TEXT full_name
        TEXT phone
        TEXT address
        TEXT role "CUSTOMER | ADMIN"
        TEXT created_at
    }
    CATEGORIES {
        INTEGER id PK
        TEXT name UK
        TEXT description
    }
    PRODUCTS {
        INTEGER id PK
        TEXT name
        TEXT description
        REAL price "CHECK > 0"
        INTEGER stock "CHECK >= 0"
        INTEGER category_id FK
        INTEGER active "0/1"
        TEXT created_at
    }
    CART_ITEMS {
        INTEGER id PK
        INTEGER customer_id FK
        INTEGER product_id FK
        INTEGER quantity "CHECK > 0"
    }
    ORDERS {
        INTEGER id PK
        INTEGER customer_id FK
        TEXT order_date
        TEXT status
        REAL subtotal
        REAL payment_fee
        REAL total_amount
        TEXT shipping_address
        TEXT payment_method
        TEXT payment_status
    }
    ORDER_ITEMS {
        INTEGER id PK
        INTEGER order_id FK
        INTEGER product_id FK
        TEXT product_name "siparis anindaki ad"
        REAL unit_price "siparis anindaki fiyat"
        INTEGER quantity
    }
    ORDER_STATUS_HISTORY {
        INTEGER id PK
        INTEGER order_id FK
        TEXT old_status
        TEXT new_status
        INTEGER changed_by FK
        TEXT changed_at
    }
    NOTIFICATIONS {
        INTEGER id PK
        INTEGER user_id FK
        TEXT message
        INTEGER is_read
        TEXT created_at
    }

    CATEGORIES ||--o{ PRODUCTS : "icerir"
    USERS ||--o{ CART_ITEMS : "sepetinde"
    PRODUCTS ||--o{ CART_ITEMS : "eklenir"
    USERS ||--o{ ORDERS : "verir"
    ORDERS ||--|{ ORDER_ITEMS : "kalemleri"
    PRODUCTS ||--o{ ORDER_ITEMS : "satilir"
    ORDERS ||--o{ ORDER_STATUS_HISTORY : "durum gecmisi"
    USERS |o--o{ ORDER_STATUS_HISTORY : "degistiren"
    USERS ||--o{ NOTIFICATIONS : "alir"
```

**Tasarım kararları:**
- `order_items` tablosu ürün adını ve birim fiyatı **sipariş anında kopyalar**. Yönetici sonradan fiyatı değiştirse bile eski siparişlerin tutarı değişmez.
- `cart_items` için `UNIQUE(customer_id, product_id)` vardır. Aynı ürün tekrar eklendiğinde yeni satır açılmaz, mevcut satırın adedi artar.
- Kategori silinirken ürünleri olup olmadığı, ürün silinirken siparişlerde geçip geçmediği kontrol edilir. Yabancı anahtar kontrolü `PRAGMA foreign_keys = ON` ile açılır.

### 9.3 Class Diyagramı (Abstract Class'lar ve Desenler)

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -int id
        -String username
        -String email
        -String passwordHash
        -String fullName
        +getRole() Role*
        +canManageStore() boolean*
        +getHomeScreenTitle() String*
        +getDisplayName() String
    }
    class Customer {
        -String address
        +getRole() Role
        +canManageStore() boolean
    }
    class Admin {
        +getRole() Role
        +canManageStore() boolean
    }
    class UserFactory {
        <<Factory>>
        -Map CREATORS$
        +create(Role) User$
        +createCustomer(...) Customer$
        +fromResultSet(ResultSet) User$
    }
    User <|-- Customer
    User <|-- Admin
    UserFactory ..> User : creates

    class Order {
        <<Context>>
        -OrderState state
        -List~OrderItem~ items
        +confirm()
        +prepare()
        +ship()
        +deliver()
        +cancel()
        +perform(OrderAction)
        +setState(OrderState)
    }
    class OrderState {
        <<abstract>>
        +getStatus() OrderStatus*
        +getAvailableActions() List~OrderAction~*
        +confirm(Order)
        +prepare(Order)
        +ship(Order)
        +deliver(Order)
        +cancel(Order)
        +isCancellableByCustomer() boolean
        #transition(Order, OrderStatus)
    }
    class CreatedState
    class ConfirmedState
    class PreparingState
    class ShippedState
    class DeliveredState
    class CancelledState
    class OrderStateFactory {
        <<Factory>>
        +create(OrderStatus) OrderState$
        +fromDatabase(String) OrderState$
        +initialState() OrderState$
    }
    Order o-- OrderState : mevcut durum
    OrderState <|-- CreatedState
    OrderState <|-- ConfirmedState
    OrderState <|-- PreparingState
    OrderState <|-- ShippedState
    OrderState <|-- DeliveredState
    OrderState <|-- CancelledState
    OrderStateFactory ..> OrderState : creates

    class BaseDao~T~ {
        <<abstract>>
        #getTableName() String*
        #mapRow(ResultSet) T*
        #getSelectClause() String
        +findById(int) Optional~T~
        +findAll() List~T~
        +deleteById(int) boolean
        #query(String, Object...) List~T~
        #insert(String, Object...) int
        #update(String, Object...) int
    }
    class UserDao
    class ProductDao
    class OrderDao
    class CartDao
    class CategoryDao
    class NotificationDao
    class DatabaseConnection {
        <<Singleton>>
        -DatabaseConnection instance$
        -Connection connection
        -DatabaseConnection()
        +getInstance() DatabaseConnection$
        +inTransaction(work) T
    }
    BaseDao <|-- UserDao
    BaseDao <|-- ProductDao
    BaseDao <|-- OrderDao
    BaseDao <|-- CartDao
    BaseDao <|-- CategoryDao
    BaseDao <|-- NotificationDao
    BaseDao ..> DatabaseConnection : getInstance()
    UserDao ..> UserFactory
    OrderDao ..> OrderStateFactory
```

```mermaid
classDiagram
    direction LR
    class OrderEventPublisher {
        <<Subject>>
        -List~OrderObserver~ observers
        +subscribe(OrderObserver)
        +unsubscribe(OrderObserver)
        +publish(OrderEvent)
    }
    class OrderObserver {
        <<interface>>
        +onOrderEvent(OrderEvent)
    }
    class StockRestoreObserver
    class StatusHistoryObserver
    class CustomerNotificationObserver
    class LowStockAlertObserver
    class PaymentRefundObserver
    OrderEventPublisher o-- "*" OrderObserver
    OrderObserver <|.. StockRestoreObserver
    OrderObserver <|.. StatusHistoryObserver
    OrderObserver <|.. CustomerNotificationObserver
    OrderObserver <|.. LowStockAlertObserver
    OrderObserver <|.. PaymentRefundObserver

    class PaymentStrategy {
        <<interface>>
        +getName() String
        +calculateFee(BigDecimal) BigDecimal
        +validate()
        +pay(BigDecimal) PaymentResult
    }
    class CreditCardPayment
    class CashOnDeliveryPayment
    class BankTransferPayment
    PaymentStrategy <|.. CreditCardPayment
    PaymentStrategy <|.. CashOnDeliveryPayment
    PaymentStrategy <|.. BankTransferPayment

    class CheckoutFacade {
        <<Facade>>
        +placeOrder(User, String, PaymentStrategy) CheckoutResult
        +previewTotals(User, PaymentStrategy) BigDecimal[]
    }
    class OrderService {
        +performAction(User, int, OrderAction) Order
    }
    CheckoutFacade ..> PaymentStrategy : kullanır
    CheckoutFacade --> OrderEventPublisher : publish
    OrderService --> OrderEventPublisher : publish
```

### 9.4 Sequence Diyagramı — Müşteri: Sepetten Sipariş Oluşturma

```mermaid
sequenceDiagram
    autonumber
    actor C as Müşteri
    participant UI as :CheckoutDialog
    participant PS as :CreditCardPayment<br/>«Strategy»
    participant F as :CheckoutFacade<br/>«Facade»
    participant DB as :DatabaseConnection<br/>«Singleton»
    participant CD as :CartDao
    participant PD as :ProductDao
    participant SF as OrderStateFactory<br/>«Factory»
    participant OD as :OrderDao
    participant PUB as :OrderEventPublisher<br/>«Subject»
    participant OBS as :Observer'lar

    C->>UI: "Siparişi Onayla"
    UI->>PS: new CreditCardPayment(kart bilgileri)
    UI->>F: placeOrder(müşteri, adres, payment)
    F->>F: yetki + adres kontrolü
    F->>PS: validate()
    F->>DB: inTransaction(...)
    activate DB
    DB->>CD: findByCustomer(id)
    CD-->>DB: sepet kalemleri
    loop her sepet kalemi
        DB->>PD: findById(ürünId)
        PD-->>DB: ürün
        alt ürün pasif veya stok yetersiz
            DB-->>UI: BusinessException (ROLLBACK)
            UI-->>C: uyarı mesajı
        end
    end
    DB->>PS: calculateFee(araToplam)
    DB->>PS: pay(toplam)
    PS-->>DB: PaymentResult("Ödendi")
    DB->>SF: initialState()
    SF-->>DB: CreatedState
    DB->>OD: insert(sipariş + kalemler)
    loop her kalem
        DB->>PD: decreaseStock(ürünId, adet)
    end
    DB->>CD: clear(müşteriId)
    DB->>PUB: publish(ORDER_CREATED)
    PUB->>OBS: onOrderEvent(e)
    Note over OBS: Geçmiş kaydı, müşteri bildirimi,<br/>kritik stok uyarısı
    DB->>DB: COMMIT
    deactivate DB
    F-->>UI: CheckoutResult(sipariş)
    UI-->>C: "Siparişiniz alındı! #No"
```

### 9.5 Sipariş Durum Diyagramı (State deseni)

```mermaid
stateDiagram-v2
    [*] --> Olusturuldu : sipariş verildi
    Olusturuldu : Oluşturuldu (CreatedState)
    Onaylandi : Onaylandı (ConfirmedState)
    Hazirlaniyor : Hazırlanıyor (PreparingState)
    Kargoda : Kargoya Verildi (ShippedState)
    Teslim : Teslim Edildi (DeliveredState)
    Iptal : İptal Edildi (CancelledState)

    Olusturuldu --> Onaylandi : confirm() [Yönetici]
    Onaylandi --> Hazirlaniyor : prepare() [Yönetici]
    Hazirlaniyor --> Kargoda : ship() [Yönetici]
    Kargoda --> Teslim : deliver() [Yönetici]
    Olusturuldu --> Iptal : cancel() [Müşteri/Yönetici]
    Onaylandi --> Iptal : cancel() [Müşteri/Yönetici]
    Hazirlaniyor --> Iptal : cancel() [Yalnız Yönetici]
    Teslim --> [*]
    Iptal --> [*] : stok iadesi (Observer)
```

---

## 10. İş Kuralları

| Kural | Nerede uygulanıyor |
|---|---|
| Stok yetersizse sepete ekleme ve sipariş engellenir | `CartService.addToCart`, `CheckoutFacade.placeOrder` |
| Sipariş oluşturulunca stok düşer, koşullu `UPDATE ... WHERE stock >= ?` ile stok asla eksiye inmez | `ProductDao.decreaseStock` |
| Sipariş iptalinde stok geri yüklenir | `StockRestoreObserver` |
| Teslim edilmiş / iptal edilmiş sipariş başka duruma geçirilemez | `DeliveredState`, `CancelledState` (State) |
| Durum adımları atlanamaz (ör. Oluşturuldu → Kargoda) | `OrderState` varsayılan davranışı |
| Müşteri yalnızca *Oluşturuldu / Onaylandı* siparişini iptal edebilir | `OrderState.isCancellableByCustomer()` + `OrderService` |
| Müşteri yalnızca kendi profil, sepet ve siparişlerine erişebilir | `AuthorizationGuard.requireOwnerOrAdmin`, DAO'larda `customer_id` koşulu |
| Pasif ürün müşteriye görünmez, sepete eklenemez, sipariş verilemez | `ProductService`, `CartService`, `CheckoutFacade` |
| İçinde ürün olan kategori silinemez | `CategoryService.delete` |
| Siparişlerde geçen ürün silinemez (pasif yapılması önerilir) | `ProductService.delete` |
| Fiyat > 0, stok ≥ 0, adet ≥ 1; kullanıcı adı ve e-posta benzersiz | `Validator`, servisler + veritabanı `CHECK`/`UNIQUE` |
| Sipariş adımlarından biri başarısız olursa hiçbiri kaydedilmez | `DatabaseConnection.inTransaction` |
| Şifreler açık metin saklanmaz | `PasswordHasher` (SHA-256 + salt) |

---

## 11. Kurulum ve Çalıştırma

### Gereksinimler
- **JDK 17 veya üzeri** (`java -version` ile kontrol edin)
- **Apache Maven 3.8+** (`mvn -version`). IntelliJ IDEA kullanıyorsanız Maven dahili olarak gelir.
- Ayrı bir veritabanı sunucusu **gerekmez**.

### Yöntem 1 — IntelliJ IDEA (önerilen)
1. `File → Open` ile proje klasöründeki `pom.xml` dosyasını seçin ve **Open as Project** deyin.
2. Maven bağımlılıkları otomatik indirilir (sağ alttaki ilerleme çubuğunu bekleyin).
3. `src/main/java/com/eticaret/Main.java` dosyasını açıp ▶ **Run** butonuna basın.

### Yöntem 2 — Komut satırı
```bash
git clone https://github.com/<kullanici>/eticaret-siparis-yonetim.git
cd eticaret-siparis-yonetim

# Doğrudan çalıştırma
mvn compile exec:java

# veya tek bir çalıştırılabilir jar üretip çalıştırma
mvn package
java -jar target/eticaret-siparis-yonetim-1.0.0.jar
```

### Veritabanı
- İlk çalıştırmada, uygulamanın çalıştırıldığı klasörde **`eticaret.db`** dosyası oluşur. Tablolar `src/main/resources/schema.sql` dosyasından kurulur ve demo veriler (2 kullanıcı, 4 kategori, 9 ürün) eklenir.
- Uygulama kapatılıp açıldığında veriler korunur.
- **Sıfırlamak için** uygulamayı kapatıp `eticaret.db` dosyasını silmeniz yeterlidir.
- Farklı bir veritabanı dosyası kullanmak için: `java -Deticaret.db.url=jdbc:sqlite:/yol/dosya.db -jar ...`

---

## 12. Proje Klasör Yapısı

```
eticaret-siparis-yonetim/
├── pom.xml
├── README.md
├── docs/diagrams/                  # PlantUML kaynakları (use-case, ER, class, sequence, state)
└── src/main/
    ├── resources/schema.sql        # Veritabanı şeması
    └── java/com/eticaret/
        ├── Main.java
        ├── config/                 # DatabaseConnection (Singleton), AppContext, AppConfig
        ├── model/                  # User (abstract), Customer, Admin, Product, Order, ...
        ├── dao/                    # BaseDao<T> (abstract) ve tablo DAO'ları
        ├── service/                # İş kuralları ve yetkilendirme
        ├── pattern/
        │   ├── factory/            # UserFactory
        │   ├── state/              # OrderState (abstract) + 6 durum, OrderStateFactory
        │   ├── observer/           # OrderEventPublisher + 5 gözlemci
        │   ├── strategy/           # PaymentStrategy + 3 ödeme yöntemi
        │   └── facade/             # CheckoutFacade
        ├── exception/              # BusinessException, AuthorizationException, ...
        ├── util/                   # Validator, PasswordHasher, DateUtil, MoneyUtil
        └── ui/                     # Swing ekranları (LoginFrame, customer/, admin/, common/)
```
