# TudyMenus

Paper yerel Dialog API kullanarak sunucu kuralları, yardım, Discord, VIP rütbeler ve mağaza bağlantı menüleri sunan eklenti.

## Öne Çıkan Özellikler

- Sandık GUI yerine modern Paper yerel Dialog pencereleri
- Her menü için ayrı ayrı düzenlenebilir YAML dosyaları (`rules.yml`, `help.yml`, `ranks.yml`, `discord.yml`, `website.yml`)
- Doğrudan tıklanabilir web sitesi ve Discord yönlendirme butonları
- Tek komutla canlı yenileme (`/tudymenus reload`)

## Komutlar

| Komut | Türkçe Alias | Açıklama |
| :--- | :--- | :--- |
| `/rules` | `/kurallar` | Sunucu kuralları penceresini açar |
| `/help` | `/yardim, /yardım` | Sunucu ve oynanış yardım menüsünü açar |
| `/discord` | `—` | Discord sunucu davet penceresini açar |
| `/ranks` | `/vip, /vipbilgi, /rutbe` | VIP rütbe özelliklerini ve mağaza linkini açar |
| `/website` | `/magaza, /store` | Web sitesi ve mağaza bağlantısını açar |
| `/tudymenus reload` | `—` | Tüm menü YAML dosyalarını yeniler |

## Yetkiler (Permissions)

| Yetki | Varsayılan | Açıklama |
| :--- | :---: | :--- |
| `tudymenus.admin` | `op` | Menü yapılandırmalarını yenileme yetkisi |

## Kurulum

### Gereksinimler
- Paper 26.4.1+ & Java 25

### Adımlar
1. En güncel `TudyMenus-1.0.jar` dosyasını [Releases](https://github.com/TudyProjects/TudyMenus/releases/latest) sayfasından indirin.
2. İndirdiğiniz `.jar` dosyasını sunucunuzun `plugins/` klasörüne atın.
3. Sunucuyu başlatın; `plugins/TudyMenus/` altında yapılandırma ve veri dosyaları otomatik oluşturulur.
4. `config.yml` üzerinden ayarları ve isteğe bağlı `auto-update: true` otomatik güncelleme seçeneğini düzenleyin.

---
**Geliştirici:** `tudy314` · **Seri:** [TudyProjects](https://github.com/TudyProjects)
