public class HyperLogLog{
    private int bitSayisi;
    private int kovaSayisi; 
    private byte[] registers; //Kovadaki sıfır sayısı
    private double alphaM; 

    public HyperLogLog(int precision) {
        if (precision < 4 || precision > 16) {
            throw new IllegalArgumentException("bitSayisi değeri 4 ile 16 arasında olmalıdır.");
        }
        this.bitSayisi = precision;
        this.kovaSayisi = 1 << precision; //2 üzeri bit sayısı
        this.registers = new byte[kovaSayisi];
        this.alphaM = getAlphaM(kovaSayisi);
    }
    //alfa m değeri Düzeltme Sabiti
    private double getAlphaM(int kovaSayisiParam) {
        switch (kovaSayisiParam) {
            case 16: return 0.673;
            case 32: return 0.697;
            case 64: return 0.709;
            default: return 0.7213 / (1 + 1.079 / kovaSayisiParam);
        }
    }

    public void add(String element) {
        long hashDegeri = HashProvider.hash64(element);
        //İlk biti kova indeksi yapar
        int kovaIndeksi = (int) (hashDegeri >>> (64 - bitSayisi));
        // İndeks bitlerini temizle
        long kalanBitler = hashDegeri << bitSayisi;
        // kalan bitlerdeki sıfırları sayar
        int ardisikSifirSayisi = Long.numberOfLeadingZeros(kalanBitler) + 1;
        //Sınır Kontrolü
        if (ardisikSifirSayisi > 64 - bitSayisi) ardisikSifirSayisi = 64 - bitSayisi; 
        //Sadece daha büyük bir değer bulursak güncelle
        registers[kovaIndeksi] = (byte) Math.max(registers[kovaIndeksi], ardisikSifirSayisi);
    }

    public long estimate() {
        double harmonikToplam = 0;
        for (int kovaIndeksi = 0; kovaIndeksi < kovaSayisi; kovaIndeksi++) {
            harmonikToplam += Math.pow(2, -registers[kovaIndeksi]);
        }

        double tahminDegeri = alphaM * kovaSayisi * kovaSayisi * (1.0 / harmonikToplam);
        //Small Range Correction
        if (tahminDegeri <= 2.5 * kovaSayisi) {
            int bosKovaSayisi = 0;
            for (byte registerDegeri : registers) if (registerDegeri == 0) bosKovaSayisi++;
            if (bosKovaSayisi > 0) {
                tahminDegeri = kovaSayisi * Math.log((double) kovaSayisi / bosKovaSayisi);
            }
        }
        //Large Range Correction
        double ikiUstu32 = Math.pow(2, 32);
        if (tahminDegeri > ikiUstu32 / 30.0) {
            tahminDegeri = -ikiUstu32 * Math.log(1.0 - tahminDegeri / ikiUstu32);
        }
        
        return Math.round(tahminDegeri);
    }
    //Birleştirilebilir özellikleri
    public void merge(HyperLogLog other) {
        if (this.bitSayisi != other.bitSayisi) {
            throw new IllegalArgumentException("Farklı hassasiyetteki (bitSayisi) yapılar birleştirilemez!");
        }
        for (int i = 0; i < kovaSayisi; i++) {
            this.registers[i] = (byte) Math.max(this.registers[i], other.registers[i]);
        }
    }
    // ==================== TEORİK ANALİZ METODLARI ====================

    public double getTeorikHataOrani() {
        return 1.04 / Math.sqrt(kovaSayisi);
    }

    public double getGercekHataOrani(long gercekDeger) {
        long tahmin = estimate();
        return Math.abs((double)(tahmin - gercekDeger) / gercekDeger);
    }
    public static void kovaSayisiHataAnalizi() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║       KOVA SAYISININ TAHMİN HATASI ÜZERİNDEKİ ETKİSİ ANALİZİ         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════════╣");
        System.out.println("║  Teorik Formül: σ (Standart Hata) ≈ 1.04 / √m                        ║");
        System.out.println("║  m = kova sayısı = 2^p (p: precision/bit sayısı)                     ║");
        System.out.println("╠═══════╦═══════════════╦════════════════╦═════════════════════════════╣");
        System.out.println("║   p   ║   m (kova)    ║  Teorik Hata   ║   Bellek Kullanımı (byte)   ║");
        System.out.println("╠═══════╬═══════════════╬════════════════╬═════════════════════════════╣");
        
        for (int p = 4; p <= 16; p++) {
            int m = 1 << p; 
            double hata = 1.04 / Math.sqrt(m);
            int bellek = m; 
            
            System.out.printf("║  %2d   ║  %,11d  ║    %%%6.2f     ║       %,15d       ║%n", 
                    p, m, hata * 100, bellek);
        }
        
        System.out.println("╚═══════╩═══════════════╩════════════════╩═════════════════════════════╝");
        System.out.println("\n📊 Matematiksel Analiz:");
        System.out.println("   • m 4 kat artırıldığında → hata √4 = 2 kat azalır");
        System.out.println("   • p değeri 1 artırılırsa → m 2 kat artar, hata √2 ≈ 1.41 kat azalır");
        System.out.println("   • Trade-off: Daha düşük hata = Daha fazla bellek kullanımı");
    }

    
    public static void deneyselHataAnalizi(int testElemanSayisi) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.printf("║     DENEYSEL HATA ANALİZİ (Gerçek Değer: %,d benzersiz eleman)           ║%n", testElemanSayisi);
        System.out.println("╠═══════╦═══════════════╦════════════════╦═════════════════╦══════════════════╣");
        System.out.println("║   p   ║   Tahmin      ║  Teorik Hata   ║   Gerçek Hata   ║  Doğruluk (%)    ║");
        System.out.println("╠═══════╬═══════════════╬════════════════╬═════════════════╬══════════════════╣");
        
        for (int p = 4; p <= 14; p++) {
            HyperLogLog hll = new HyperLogLog(p);
            
            for (int i = 0; i < testElemanSayisi; i++) {
                hll.add("test_element_" + i);
            }
            
            long tahmin = hll.estimate();
            double teorikHata = hll.getTeorikHataOrani();
            double gercekHata = hll.getGercekHataOrani(testElemanSayisi);
            double dogruluk = (1 - gercekHata) * 100;
            
            System.out.printf("║  %2d   ║  %,11d  ║    %%%6.2f     ║    %%%7.2f     ║     %%%7.2f      ║%n", 
                    p, tahmin, teorikHata * 100, gercekHata * 100, dogruluk);
        }
        
        System.out.println("╚═══════╩═══════════════╩════════════════╩═════════════════╩══════════════════╝");
    }

    public void analizRaporuYazdir(long gercekDeger) {
        long tahmin = estimate();
        double teorikHata = getTeorikHataOrani();
        double gercekHata = getGercekHataOrani(gercekDeger);
        
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│              HyperLogLog Analiz Raporu                      │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.printf("│  Bit Sayısı (p):              %d                             │%n", bitSayisi);
        System.out.printf("│  Kova Sayısı (m):             %,d                          │%n", kovaSayisi);
        System.out.printf("│  Bellek Kullanımı:            %,d byte                      │%n", kovaSayisi);
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.printf("│  Tahmin Edilen Değer:         %,d                          │%n", tahmin);
        System.out.printf("│  Gerçek Değer:                %,d                          │%n", gercekDeger);
        System.out.printf("│  Fark:                        %,d                          │%n", Math.abs(tahmin - gercekDeger));
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.printf("│  Teorik Hata Oranı:           %.2f%% (1.04/√m)              │%n", teorikHata * 100);
        System.out.printf("│  Gerçek Hata Oranı:           %.2f%%                        │%n", gercekHata * 100);
        System.out.printf("│  Doğruluk:                    %.2f%%                        │%n", (1 - gercekHata) * 100);
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    
        System.out.println("\n📐 Matematiksel Formül Açıklaması:");
        System.out.printf("   σ = 1.04 / √%d = 1.04 / %.4f = %.4f (%.2f%%)%n", 
                kovaSayisi, Math.sqrt(kovaSayisi), teorikHata, teorikHata * 100);
    }
}