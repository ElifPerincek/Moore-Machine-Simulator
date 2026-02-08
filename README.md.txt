Moore Machine Simulator
Bu uygulama, sonlu durum makinelerinden (Finite State Machines) Moore Makinesi modelini simüle eder. Moore makinelerinde çıktılar, geçişlere değil doğrudan durumlara bağlıdır:
M = (Q, Sigma, Gamma, delta, lambda, q_0)
Teknik Özellikler
Dinamik Yapı: Durum geçişleri (GECISTABLOSU.TXT) ve çıktı tanımları (OUTPUT.TXT) harici dosyalardan yüklenir.

Hata Yönetimi: Tanımsız durum geçişleri veya alfabede bulunmayan girdi sembolleri için gelişmiş kontrol mekanizması.

Simülasyon Çıktısı: Adım adım durum değişimlerini ve nihai çıktı dizisini konsol üzerinde tablo olarak sunar.
Dosya Formatları
GECISTABLOSU.TXT: Sekme (tab) ile ayrılmış durum-girdi matrisi.

OUTPUT.TXT: Her durum için atanmış çıktı sembolleri.