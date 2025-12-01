/**
 * ==============================================================
 *              DISPENSABLES CHEATSHEET (FOWLER)
 * ==============================================================
 * DISPENSABLES = elemen kode yang SEBENARNYA TIDAK DIPERLUKAN.
 *
 * Mereka membuat kode:
 *   - lebih rumit dari yang diperlukan
 *   - membingungkan
 *   - panjang
 *   - sulit di-maintain
 *
 * 6 Jenis DISPENSABLES:
 *   1. Comments (komentar berlebihan)
 *   2. Duplicate Code
 *   3. Lazy Class (Class tidak berguna)
 *   4. Data Class (hanya data tanpa behavior)
 *   5. Dead Code (kode yang tidak pernah dipakai)
 *   6. Speculative Generality (dirancang untuk masa depan yang tidak pasti)
 *
 * File ini berisi:
 *   - Contoh kode buruk
 *   - Perbaikan kode
 *   - Penjelasan lengkap
 * ==============================================================
 */
public class DispensablesCheatsheet {
    public static void main(String[] args) {
        System.out.println("Dispensables Cheatsheet Loaded!");
    }
}



/* ==============================================================
 * 1) COMMENTS (Komentar Berlebihan)
 * --------------------------------------------------------------
 * DEFINISI:
 * - Komentar yang menjelaskan hal yang sudah jelas.
 * - Komentar yang menutupi kode buruk.
 *
 * KAPAN KOMENTAR ITU BAU?
 * - Menjelaskan hal yang jelas → bukan alasan ada komentar.
 * - "Explain this ugly code" = seharusnya refactor, bukan komentar.
 *
 * SOLUSI:
 * - Rename variable/method agar jelas.
 * - Extract Method agar kode mudah dibaca.
 * ==============================================================*/

// ❌ BAD: Komentar tidak diperlukan
class CommentBad {
    // method ini menambah dua angka
    public int tambah(int a, int b) {
        return a + b; // menambah dua angka
    }
}

// ✅ GOOD: Nama method sudah menjelaskan behavior
class CommentGood {
    public int add(int a, int b) {
        return a + b;
    }
}



/* ==============================================================
 * 2) DUPLICATE CODE
 * --------------------------------------------------------------
 * DEFINISI:
 * - Dua atau lebih tempat memiliki kode yang sama.
 *
 * DAMPAK:
 * - 1 perubahan kecil → harus mengubah banyak tempat (Shotgun Surgery)
 * - Risiko bug tinggi
 *
 * SOLUSI:
 * - Extract Method
 * - Extract Class
 * ==============================================================*/

// ❌ BAD: Duplikasi perhitungan diskon di banyak service
class ProductServiceBad {
    double discount(double price) { return price * 0.10; }
}

class InvoiceServiceBad {
    double discount(double price) { return price * 0.10; }
}

// ✅ GOOD: Satu sumber kebenaran
class DiscountCalculator {
    double discount(double price) { return price * 0.10; }
}

class ProductServiceGood {
    private DiscountCalculator calc = new DiscountCalculator();
    double discount(double price) { return calc.discount(price); }
}



/* ==============================================================
 * 3) LAZY CLASS (Class terlalu kecil / tidak berguna)
 * --------------------------------------------------------------
 * DEFINISI:
 * - Class hanya punya 1–2 method kecil.
 * - Tidak ada alasan untuk berdiri sebagai sebuah class.
 *
 * SOLUSI:
 * - Inline Class → pindahkan method ke class lain.
 * ==============================================================*/

// ❌ BAD: Class ini tidak punya alasan untuk ada
class HelperBad {
    void print(String msg) {
        System.out.println(msg);
    }
}

// Class lain tidak butuh HelperBad, langsung saja
class LazyClassExampleGood {
    void printMessage(String msg) {
        System.out.println(msg); // langsung saja
    }
}



/* ==============================================================
 * 4) DATA CLASS (Hanya penyimpanan data, tidak punya behavior)
 * --------------------------------------------------------------
 * DEFINISI:
 * - Class hanya punya getter/setter
 * - Tidak punya behavior yang bermakna
 *
 * SOLUSI:
 * - Tambahkan behavior terkait
 * ==============================================================*/

// ❌ BAD: Data class murni
class UserBad {
    public String name;
    public int age;
}

// ❗ USER seharusnya punya behavior terkait data dirinya
//    misal: cek apakah user dewasa
class UserGood {
    private String name;
    private int age;

    public UserGood(String name, int age) {
        this.name = name;
        this.age = age;
    }

    // Behavior milik data User
    public boolean isAdult() { return age >= 18; }
}



/* ==============================================================
 * 5) DEAD CODE (Kode yang tidak dipakai lagi)
 * --------------------------------------------------------------
 * DEFINISI:
 * - Method tidak pernah dipanggil
 * - Variable tidak pernah digunakan
 * - Logic sisa refactoring
 *
 * SOLUSI:
 * - Hapus! (Remove Dead Code)
 * ==============================================================*/

// ❌ BAD: Method tidak pernah dipakai
class DeadCodeBad {
    void unusedMethod() { // tidak pernah dipanggil
        System.out.println("Tidak terpakai");
    }

    void run() {
        System.out.println("Running...");
    }
}

// ✅ GOOD: Hapus dead code
class DeadCodeGood {
    void run() {
        System.out.println("Running...");
    }
}



/* ==============================================================
 * 6) SPECULATIVE GENERALITY
 * --------------------------------------------------------------
 * DEFINISI:
 * - Kode dibuat “untuk masa depan”, tetapi tidak ada kebutuhan nyata.
 * - Banyak interface, class abstrak, dan parameter yang tidak digunakan.
 *
 * DAMPAK:
 * - Membuat sistem kompleks tanpa alasan
 *
 * SOLUSI:
 * - Inline Class
 * - Remove Parameter
 * - Simplify
 * ==============================================================*/

// ❌ BAD: Interface tidak perlu
interface PaymentStrategy {  // belum ada kebutuhan nyata
    void pay(double amount);
}

class CashPaymentBad implements PaymentStrategy {
    public void pay(double amount) {
        System.out.println("Bayar cash: " + amount);
    }
}

// ❗ tapi sistem cuma butuh 1 jenis pembayaran → Overengineering

// ✅ GOOD: Buang abstraksi tidak perlu
class CashPaymentGood {
    public void pay(double amount) {
        System.out.println("Bayar cash: " + amount);
    }
}



/* ==============================================================
 * RINGKASAN AKHIR CHEATSHEET DISPENSABLES
 * --------------------------------------------------------------
 * 1. COMMENTS
 *    ✔ Komentar berlebihan → refactor kode, bukan tambah komentar
 *
 * 2. DUPLICATE CODE
 *    ✔ Duplikasi → Extract Method / Class
 *
 * 3. LAZY CLASS
 *    ✔ Class tidak berguna → Inline Class
 *
 * 4. DATA CLASS
 *    ✔ Tambahkan behavior yang relevan
 *
 * 5. DEAD CODE
 *    ✔ Hapus kode tidak terpakai
 *
 * 6. SPECULATIVE GENERALITY
 *    ✔ Jangan desain untuk masa depan yang tidak jelas
 *
 * Tujuan:
 *    - Kurangi kompleksitas
 *    - Tingkatkan maintainability
 *    - Ikuti prinsip KISS, YAGNI, dan SOLID
 * ==============================================================*/
