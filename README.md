# HyperLogLog Sayma Algoritması (Java)

[Bu proje, büyük veri setlerinde "kaç tane benzersiz (unique) eleman var?" sorusuna (Cardinality Estimation) inanılmaz derecede az bellek kullanarak yanıt veren olasılıksal (probabilistic) bir algoritma olan HyperLogLog'un (HLL) Java üzerindeki modern bir uygulamasıdır . 

## 📖 Algoritma Mantığı

Milyonlarca IP adresi gibi büyük verilerde benzersiz olanları bulmak için tüm veriyi bir `Set` içinde tutmak devasa ölçeklerde sürdürülebilir değildir ve bellek kapasitesini hızla tüketir. HyperLogLog ise tüm veriyi tutmak yerine verinin çok küçük bir özetini (sketch) tutarak sonuca ulaşır.

Çalışma mantığı yazı-tura istatistiğine benzemektedir. Üst üste çok sayıda "yazı" gelmesi, paranın çok fazla kez atıldığının sezgisel bir göstergesi olduğu gibi, HLL de bu mantığı ikili (binary) sisteme uygular. Gelen her veri bir hash fonksiyonundan geçirilip ikili formata çevrilir ve baştaki ardışık sıfırların sayısına bakılır. Dizideki ardışık sıfır serisi ne kadar uzunsa, veri kümesinin de o kadar büyük olduğu tahmin edilir.

## ✨ Temel Özellikler ve Avantajlar

* **Düşük Bellek Tüketimi:** 16 bit ile sadece 64 KB bellek kullanılarak milyarlarca veri %0.4 hata payıyla sayılabilmektedir.
* **Hızlı İşlem (Zaman Karmaşıklığı):** Ekleme (Add) işleminde eleman hash'lenip kova güncellenir ve $O(1)$ sürede tamamlanır. Sayma (Count) işleminde ise kovaların harmonik ortalaması alınır ve yine $O(1)$ sürede sonuç verir.
* **Uç Değerlere (Outliers) Direnç:** Şans eseri oluşan devasa sıfır serilerinin tahmini bozmasını engellemek için aritmetik ortalama yerine uç değerlerin etkisini törpüleyen harmonik ortalama kullanılır.
* **Birleştirilebilirlik (Mergeable):** Dağıtık sistemlerde birden fazla HLL özeti, orijinal verilere tekrar ihtiyaç duyulmadan tek bir yapıda birleştirilebilir. Bu işlem, her iki kümedeki aynı indeksli kovaların karşılaştırılıp sadece büyük olan değerin yeni kümeye yazılmasıyla gerçekleşir.

## 📊 Karmaşıklık Karşılaştırması

| Özellik | Geleneksel Yöntem (HashSet) | HyperLogLog (HLL) |
| :--- | :--- | :--- |
| **Alan (Bellek) Karmaşıklığı** | $O(n)$  | $O(\log(\log(n)))$ ] |
| **Zaman Karmaşıklığı** | $O(1)$ | $O(1)$  |
| **Doğruluk Payı** | %100 Doğruluk| %1-2 Hata Oranı] |

## 🧮 Matematiksel Temel ve Hata Oranı

### Tahmin Formülü
Algoritmanın kardinalite tahmini yaparken kullandığı temel formül şudur:

$$E = \alpha_m \cdot m^2 \cdot \left(\sum_{j=1}^m 2^{-M[j]}\right)^{-1}$$

* $E$: Tahmin edilen benzersiz eleman sayısıdır.
* $\alpha_m$: Algoritmadaki sistematik hataları (olasılıksal sapmaları) gideren kalibrasyon faktörü (düzeltme katsayısı).
* $m$: Kullanılan kova (register) sayısıdır ve belleği belirler ($2^p$ şeklinde seçilir).
* $M[j]$: $j$ numaralı kovaya düşen en uzun ardışık sıfır serisidir.
* $Toplam$: Her bir kovanın verdiği tahminin terslerinin toplamını, yani harmonik ortalamayı ifade eder.

### Hata Payı Kontrolü
Hata payı algoritma için ayrılan kova sayısı ile doğrudan ilişkilidir; ne kadar çok kova kullanılırsa hata payı o kadar düşer. Standart (teorik) hata payı şu şekilde hesaplanır:

$$\text{Standart Hata} \approx \frac{1.04}{\sqrt{m}}$$

Formüldeki 1.04 katsayısı HLL algoritmasının teorik analizinden gelen sabit bir sayıdır.
