public class HashProvider {
    //Murmur Hash 3  benzeri bir hash üretme algoritması
    public static long hash64(String input) {
        long hashDegeri = 0x123456789ABCDEF0L; 
        byte[] baytDizisi = input.getBytes();

        for (byte karakter : baytDizisi) {
            hashDegeri ^= (karakter & 0xFF);
            hashDegeri *= 0xbf58476d1ce4e5b9L;
            hashDegeri ^= hashDegeri >>> 33;
            hashDegeri *= 0x94d049bb133111ebL;
            hashDegeri ^= hashDegeri >>> 33;
        }
        return hashDegeri;
    }
}