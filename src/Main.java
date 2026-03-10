public class Main {
    public static void main(String[] args) {
        int precision = 10; 
        HyperLogLog hll1 = new HyperLogLog(precision);
        HyperLogLog hll2 = new HyperLogLog(precision);

        for (int i = 0; i < 10_000; i++) {
            hll1.add("user_A_" + i);
        }
        for (int i = 0; i < 5_000; i++) {
            hll2.add("user_B_" + i);
        }

        System.out.println("HLL 1 Tahmini: " + hll1.estimate());
        System.out.println("HLL 2 Tahmini: " + hll2.estimate());

        hll1.merge(hll2);
        System.out.println("Birleştirilmiş HLL Tahmini (Beklenen ~15000): " + hll1.estimate());
        
        // ==================== TEORİK ANALİZ DEMOLARİ ====================
        System.out.println("\n" + "=".repeat(80));
        System.out.println("                    TEORİK ANALİZ BÖLÜMÜ");
        System.out.println("=".repeat(80));
        
        HyperLogLog.kovaSayisiHataAnalizi();

        HyperLogLog.deneyselHataAnalizi(100_000);
        
        HyperLogLog hllAnaliz = new HyperLogLog(12);
        int gercekDeger = 50_000;
        for (int i = 0; i < gercekDeger; i++) {
            hllAnaliz.add("analiz_element_" + i);
        }
        hllAnaliz.analizRaporuYazdir(gercekDeger);
    }
}