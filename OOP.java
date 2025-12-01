/**
 * ==============================================================
 *   CHEATSHEET LENGKAP — PELANGGARAN OO PRINCIPLES (Java)
 *   (Bad Example + Good Example + Penjelasan Lengkap)
 *   Semua dalam 1 file untuk pembelajaran clean code
 * ==============================================================
 */

public class OOPViolationsCheatsheet {
    public static void main(String[] args) {
        System.out.println("Cheatsheet Pelanggaran OOP Principles Loaded");
    }
}



/* ==============================================================
 * 1. PELANGGARAN ENCAPSULATION
 * --------------------------------------------------------------
 * Encapsulation: Menyembunyikan data internal agar aman.
 * Pelanggaran terjadi ketika:
 *   - Field dibuat public
 *   - Tidak ada kontrol validasi
 *   - State bisa berubah sembarangan
 * ==============================================================*/

// ❌ BAD: Field public → siapapun bisa mengubah
class UserBad {
    /**
     * Pelanggaran:
     * - name dan age PUBLIC → tidak ada validasi sama sekali.
     * - Bisa age = -100 → data tidak valid.
     * - Melanggar prinsip “data harus dilindungi”.
     */
    public String name;
    public int age;
}

// ✅ GOOD: Field private + getter/setter terkontrol
class UserGood {
    private String name;
    private int age;

    /**
     * Perbaikan:
     * - Field dibuat private agar tidak dirusak dari luar.
     * - Setter memiliki validasi → data tetap konsisten.
     */
    public void setAge(int age) {
        if (age < 0) throw new IllegalArgumentException("Age must be positive");
        this.age = age;
    }

    public int getAge() { return age; }
}



/* ==============================================================
 * 2. PELANGGARAN INHERITANCE (LSP — Liskov Substitution Principle)
 * --------------------------------------------------------------
 * LSP: Subclass harus bisa menggantikan superclass tanpa error.
 * Pelanggaran terjadi jika:
 *   - Subclass mengubah perilaku fundamental
 *   - Subclass melempar exception karena parent tidak cocok
 * ==============================================================*/

// ❌ BAD: Boat mewarisi Car padahal tidak punya perilaku “drive”
class CarBad {
    void drive() { System.out.println("Car is driving"); }
}

class BoatBad extends CarBad {
    /**
     * Pelanggaran:
     * - Boat adalah kendaraan air, tidak bisa drive().
     * - Memaksa override method yang bertentangan.
     * - Hasilnya: UnsupportedOperationException → rusak.
     * - Melanggar LSP karena Boat tidak bisa menggantikan Car.
     */
    @Override
    void drive() {
        throw new UnsupportedOperationException("Boats cannot drive!");
    }
}

// ✅ GOOD: Gunakan interface untuk menyatukan behavior
interface Vehicle {
    void move();
}

class CarGood implements Vehicle {
    public void move() { System.out.println("Car moving on land"); }
}

class BoatGood implements Vehicle {
    public void move() { System.out.println("Boat moving on water"); }
}



/* ==============================================================
 * 3. PELANGGARAN POLYMORPHISM
 * --------------------------------------------------------------
 * Polymorphism = Objek memilih perilakunya sendiri (override).
 * Pelanggaran terjadi jika:
 *   - Menggunakan banyak instanceof
 *   - Menggunakan banyak if/else tipe objek
 *   - Tidak memanfaatkan overriding
 * ==============================================================*/

// ❌ BAD: instanceof hell → bertentangan dengan polymorphism
class AnimalBad {}
class CatBad extends AnimalBad {}
class DogBad extends AnimalBad {}

class AnimalSoundBad {
    /**
     * Pelanggaran:
     * - Perlu if/else setiap jenis animal.
     * - Tidak scalable → tambah hewan harus ubah kode lama.
     * - Melanggar OCP (Open/Closed) & Polymorphism.
     */
    void makeSound(AnimalBad a) {
        if (a instanceof CatBad) System.out.println("Meow!");
        else if (a instanceof DogBad) System.out.println("Bark!");
    }
}

// ✅ GOOD: Polymorphism asli via method overriding
abstract class AnimalGood {
    abstract void sound();
}

class CatGood extends AnimalGood {
    void sound() { System.out.println("Meow!"); }
}

class DogGood extends AnimalGood {
    void sound() { System.out.println("Bark!"); }
}



/* ==============================================================
 * 4. PELANGGARAN ABSTRACTION
 * --------------------------------------------------------------
 * Abstraction: Menyembunyikan detail implementasi.
 * Pelanggaran terjadi jika:
 *   - Class terlalu konkret
 *   - Tidak ada interface
 *   - High-level code bergantung pada low-level code
 * ==============================================================*/

// ❌ BAD: Hard-coded ke MySQL → tidak bisa diganti database lain
class MySQLBad {
    void connectMySQL() { System.out.println("Connecting MySQL..."); }
}

class RepositoryBad {
    /**
     * Pelanggaran:
     * - High-level (Repository) langsung membuat MySQLBad.
     * - Tidak bisa diganti ke PostgreSQL tanpa ubah class ini.
     * - Melanggar DIP (Dependency Inversion Principle).
     */
    MySQLBad db = new MySQLBad();

    void save() {
        db.connectMySQL();
        System.out.println("Saving to MySQL");
    }
}

// ✅ GOOD: Gunakan interface agar lebih fleksibel
interface Database {
    void connect();
}

class MySQLGood implements Database {
    public void connect() { System.out.println("Connect MySQL"); }
}

class PostgreSQLGood implements Database {
    public void connect() { System.out.println("Connect PostgreSQL"); }
}

class RepositoryGood {
    /**
     * Perbaikan:
     * - Bergantung pada abstraction (Database), bukan konkretnya.
     * - Bisa menerima MySQLGood, PostgreSQLGood, MockDatabase, dst.
     * - SOLID: Mematuhi DIP & OCP.
     */
    private final Database db;

    RepositoryGood(Database db) {
        this.db = db;
    }

    void save() { db.connect(); }
}



/* ==============================================================
 * 5. PELANGGARAN SRP (Single Responsibility Principle)
 * --------------------------------------------------------------
 * SRP: 1 class = 1 alasan untuk berubah.
 * Pelanggaran terjadi jika 1 class mengurus banyak tugas.
 * ==============================================================*/

// ❌ BAD: 1 class mengerjakan semuanya
class InvoiceBad {
    /**
     * Pelanggaran:
     * - Hitung total
     * - Cetak invoice
     * - Kirim email
     * → Tiga tanggung jawab dalam 1 class.
     */
    void calculateTotal() {}
    void printInvoice() {}
    void sendEmail() {}
}

// ✅ GOOD: Pecah berdasarkan tanggung jawab
class InvoiceCalculator {
    void calculateTotal() {}
}

class InvoicePrinter {
    void printInvoice() {}
}

class InvoiceEmailer {
    void sendEmail() {}
}



/* ==============================================================
 * 6. PELANGGARAN ISP (Interface Segregation Principle)
 * --------------------------------------------------------------
 * ISP: Interface harus spesifik, bukan "god interface".
 * Pelanggaran terjadi jika:
 *   - Interface terlalu besar
 *   - Class dipaksa implementasi method yang tidak dipakai
 * ==============================================================*/

// ❌ BAD: Interface besar → robot tidak perlu makan
interface WorkerBad {
    void work();
    void eat();
}

class RobotBad implements WorkerBad {
    /**
     * Pelanggaran:
     * - Robot tidak perlu eat(), namun dipaksa implement.
     * - Melanggar ISP karena interface tidak dipisah.
     */
    public void work() {}
    public void eat() {}
}

// ✅ GOOD: Interface dipisah sesuai kebutuhan
interface Workable {
    void work();
}

interface Eatable {
    void eat();
}

class HumanGood implements Workable, Eatable {
    public void work() {}
    public void eat() {}
}

class RobotGood implements Workable {
    public void work() {}
}



/* ==============================================================
 * 7. PELANGGARAN DIP (Dependency Inversion Principle)
 * --------------------------------------------------------------
 * DIP: High-level module tidak boleh bergantung pada low-level,
 *      keduanya harus bergantung pada interface/abstraction.
 * ==============================================================*/

// ❌ BAD: Notification bergantung pada EmailSender konkret
class EmailSenderBad {
    void sendEmail() {}
}

class NotificationBad {
    /**
     * Pelanggaran:
     * - Notification hanya bisa pakai EmailSender.
     * - Menambah SMS/WhatsApp harus ubah class ini.
     */
    EmailSenderBad sender = new EmailSenderBad();

    void send() { sender.sendEmail(); }
}

// ✅ GOOD: Abstraction di atas, implementasi di bawah
interface MessageSender {
    void send();
}

class EmailSenderGood implements MessageSender {
    public void send() { System.out.println("Send Email"); }
}

class SmsSenderGood implements MessageSender {
    public void send() { System.out.println("Send SMS"); }
}

class NotificationGood {
    /**
     * Perbaikan:
     * - High-level (Notification) bergantung pada interface.
     * - Bisa menerima berbagai jenis sender.
     * - Mematuhi DIP & OCP.
     */
    private final MessageSender sender;

    public NotificationGood(MessageSender sender) {
        this.sender = sender;
    }

    void notifyUser() { sender.send(); }
}



/* ==============================================================
 * END OF CHEATSHEET
 * ==============================================================*/
