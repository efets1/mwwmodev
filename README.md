# Grup 1 — Kitap Okuma Listesi (MVVM)

Android ve Kotlin kullanılarak **MVVM (Model-View-ViewModel)** mimarisi ve **StateFlow** ile geliştirilmiş Kitap Okuma Listesi uygulaması.

---

## 🎯 Proje Amacı ve Özellikler
* **Kitap Yönetimi:** Başlık ve yazar adı girilerek yeni kitap ekleme.
* **Okuma Durumu:** Kitapları *Okundu* veya *Okunacak* olarak işaretleme.
* **Dinamik Sayaç:** Toplam kitap ve okunan kitap sayısının anlık takibi (*Örn: Toplam Okunan: 2 / 4 kitap*).
* **Filtreleme:** **Tümü**, **Okunanlar** ve **Okunacaklar** filtreleri ile listeyi dinamik süzme.
* **Giriş Doğrulaması:** Boş kitap başlığı girildiğinde kullanıcıya uyarı gösterimi.
* **Konfigürasyon Koruması:** Cihaz döndürüldüğünde (rotation) verilerin ve UI durumunun korunması.

---

## 🏗️ MVVM Mimarisi ve Sınıf Görevleri

```
[ View (MainActivity) ] <--- (StateFlow: BookUiState) --- [ ViewModel (BookViewModel) ] <---> [ Model (BookRepository) ]
```

### 1. Model Katmanı
* `Book.kt`: Kitap verilerini temsil eden data class (`id`, `title`, `author`, `isRead`).
* `BookFilter.kt`: Filtre durumları (`ALL`, `READ`, `UNREAD`).
* `BookRepository.kt`: Kitap verilerini bellek üzerinde (*in-memory*) yöneten repository sınıfı.

### 2. ViewModel Katmanı
* `BookUiState.kt`: Ekran durumunu temsil eden immutable veri sınıfı.
* `BookViewModel.kt`: Kullanıcı etkileşimlerini işler, repository ile veriyi yönetir ve `StateFlow<BookUiState>` yayınlar.

### 3. View Katmanı
* `MainActivity.kt`: StateFlow'u `repeatOnLifecycle` ile gözlemler, arayüz bileşenlerini günceller.
* `BookAdapter.kt`: RecyclerView için `ListAdapter` yapısı.

---

## 🧪 Testler
Projede `BookViewModelTest` altında 7 adet birim test (Unit Test) bulunmaktadır:
```bash
./gradlew test
```
**Test Özeti:** `7 passed, 0 failed`

---

## 💻 Çalıştırma Adımları
1. Projeyi Android Studio ile açın.
2. Gradle senkronizasyonunu tamamlayın.
3. Bir emülatör veya fiziksel cihaz seçerek `Run 'app'` (Shift + F10) butonuna basın.

---

## 📊 Sunum Dosyası
Proje kök dizininde yer alan `Kitap_Okuma_Listesi_MVVM_Sunumu.pptx` PowerPoint dosyası sunum için hazır durumdadır.
