# Bütçe Programı

Aylık gelir, ödeme, kredi kartı taksidi ve ek hesap borcunu takip eden Türkçe bütçe programı.
Bilgiler yalnızca kullanılan cihazda saklanır, internete gönderilmez.

## Kullanım
- **Tarayıcıdan:** https://uzanulu80-create.github.io/butce/
- **Android uygulaması (Android 8 ve üstü):** [Butce.apk](https://github.com/uzanulu80-create/butce/raw/main/Butce.apk) dosyasını telefona indirip açın. Uygulamanın internet izni yoktur.

Cihazlar kendiliğinden eşitlenmez. Bilgileri taşımak için **Ayarlar > Yedek al** ve **Yedekten geri yükle** kullanılır.

## Android uygulamasını derleme
Android Studio, SDK (platform 37, build-tools 36) ve Node.js kurulu Windows'ta, Git Bash ile:

```
bash android/derle.sh
```

İlk derlemede `android/imza/` içinde yeni bir imza anahtarı oluşur. Bu klasör paylaşılmamalıdır.
