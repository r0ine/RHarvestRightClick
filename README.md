# RHarvestRightClick

Olgun ekinleri kırmadan toplamayı sağlar. Oyuncu ürüne sağ tıkladığında normal ganimet hesabı çalışır, ürün sıfırıncı büyüme aşamasına döner ve çıkan eşyalar envantere eklenir. Envanter doluysa artanlar tarlaya bırakılır.

## Kurulum

Java 21 ve Paper 1.21.x gerekir.

```bash
mvn package
```

`target/RHarvestRightClick-1.0.0.jar` dosyasını `plugins/` dizinine koyup sunucuyu yeniden başlat.

## Kullanım

Varsayılan izin `rharvest.use` bütün oyunculara açıktır. Eğilerek sağ tıklamak normal Minecraft etkileşimini kullanır; bu davranış `config.yml` içinden kapatılabilir.

Desteklenen varsayılan ürünler:

- Buğday
- Havuç
- Patates
- Pancar
- Nether wart
- Kakao
- Tatlı çilek çalısı

Oyuncunun elindeki alette Fortune büyüsü varsa hasat miktarı büyü seviyesine göre artar. `fortune-bonus: false` ile kapatılabilir.

`/rharvest reload` ayarları yeniden okur ve `rharvest.admin` izni ister. Kapalı dünyalar, etkin ürünler, yeniden ekim maliyeti, ses ve parçacık ayarları config içindedir.

## Diğer eklentilerle çalışma

Başka bir eklenti etkileşimi iptal ettiyse hasat yapılmaz. Böylece bölge/claim koruması olan sunucularda korunan tarlalar delinmez.
