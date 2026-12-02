# Iris Veri Seti Üzerinde PCA ve AOP Tabanlı İzleme Sistemi

Bu proje, makine öğrenmesinde sıklıkla kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA)** uygulayarak boyut indirgeme gerçekleştirmeyi ve tüm sürecin **Aspect Oriented Programming (AOP)** yaklaşımıyla izlenmesini, loglanmasını ve performans analizinin yapılmasını amaçlar.

---

## Proje Mimarisi ve Kullanılan Teknolojiler

* **Dil:** Java 17
* **Bağımlılık Yönetimi:** Maven
* **AOP Altyapısı:** Spring AOP & AspectJ (`spring-context`, `aspectjweaver`)
* **Matematik / PCA:** Apache Commons Math 3
* **Görselleştirme:** XChart

### Proje Dosya Yapısı

```text
iris-pca-basit/
├── pom.xml
├── README.md
├── iris_pca.png          # Program çalıştırıldığında oluşan 2D PCA grafiği
├── log.txt               # AOP tarafından üretilen işlem ve hata logları
└── src/main/
    ├── java/com/pca/
    │   ├── Main.java             # Uygulama başlangıç noktası ve Spring konfigürasyonu
    │   ├── IrisPcaService.java   # Veri yükleme, ön işleme, PCA ve görselleştirme
    │   └── PcaAspect.java        # Zamanlama, doğrulama, loglama, hata ve performans metrikleri
    └── resources/
        └── iris.csv              # UCI Iris veri seti (150 örnek, 4 özellik, 3 sınıf)
```

---

## Gerçekleştirilen İşlemler

### 1. Iris Veri Seti ve PCA İşlemleri (`IrisPcaService.java`)
* **Veri Yükleme:** `iris.csv` dosyasındaki 150 örnek, 4 sayısal özellik (*Sepal Length, Sepal Width, Petal Length, Petal Width*) ve 3 çiçek türü (*Setosa, Versicolor, Virginica*) okunur.
* **Ön İşleme (Standardizasyon):** Özelliklerin ölçek farklarından etkilenmemesi için Z-score standardizasyonu (ortalama = 0, standart sapma = 1) uygulanır.
* **PCA Analizi:** Kovaryans matrisi oluşturularak özdeğer (eigenvalue) ve özvektör (eigenvector) ayrıştırması yapılır; 4 boyutlu veri, en yüksek varyansı açıklayan 2 temel bileşene (`PC1`, `PC2`) indirgenir.
* **Görselleştirme:** Elde edilen `PC1` ve `PC2` koordinatları türlere göre renklendirilmiş 2D Scatter Plot olarak `iris_pca.png` dosyasına kaydedilir.

### 2. AOP İşlemleri (`PcaAspect.java`)
İş mantığına müdahale edilmeden tüm servis metodları dışarıdan şu mekanizmalarla yönetilir:
* **Veri Doğrulama (`@Before`):** Metodlara gelen parametrelerin `null` veya boş matris olup olmadığı kontrol edilir.
* **Zamanlama ve Performans Metrikleri (`@Around`):** Her metodun çalışma süresi (ms) ve bellek değişimi (KB) ölçülerek özet rapor üretilir.
* **Loglama (`@Before`, `@AfterReturning`):** Metod başlangıç ve bitiş adımları zaman damgasıyla hem konsola hem `log.txt` dosyasına kaydedilir.
* **Hata Yönetimi (`@AfterThrowing`):** Çalışma sırasında oluşan istisnalar yakalanır ve detaylı hata kaydı oluşturulur.

---

## Kurulum ve Çalıştırma

1. Repoyu bilgisayarınıza klonlayın:
```bash
git clone [https://github.com/MuratTunaAksu/iris-pca-aop.git](https://github.com/MuratTunaAksu/iris-pca-aop.git)
```
2. Projeyi IntelliJ IDEA ile Maven projesi olarak açın ve bağımlılıkların (`pom.xml`) yüklenmesini bekleyin.
3. `src/main/java/com/pca/Main.java` dosyasını çalıştırın.
4. Çıktılar:
    * Konsolda veri özeti, açıklanan varyans oranları ve performans metrikleri tablosu görüntülenir.
    * Proje kök dizininde `iris_pca.png` grafiği ve `log.txt` kayıt dosyası oluşur.

---

## PCA Görselleştirme Çıktısı

![Iris PCA Sonucu](iris_pca.png)

---

## Hazırlayan(lar)
* **Murat Tuna Aksu** - 1250505041