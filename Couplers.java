/**
 * ==============================================================
 *                COUPLERS CHEATSHEET (Fowler)
 * ==============================================================
 *  Couplers adalah kategori code smells yang terjadi ketika
 *  class saling TERGANTUNG terlalu erat sehingga:
 *
 *    - perubahan di satu class memaksa perubahan di class lain
 *    - sulit dites (hard to unit test)
 *    - desain rapuh (fragile)
 *    - tidak mematuhi prinsip SOLID
 *
 *  Empat COUPLERS utama:
 *    1. Feature Envy
 *    2. Inappropriate Intimacy
 *    3. Message Chains
 *    4. Middle Man
 *
 *  File ini menjelaskan semuanya dengan:
 *    ✔ Kode buruk (BAD)
 *    ✔ Perbaikan (GOOD)
 *    ✔ Penjelasan pada setiap bagian
 * ==============================================================
 */
public class CouplersCheatsheet {
    public static void main(String[] args) {
        System.out.println("Couplers Cheatsheet Loaded.");
    }
}



/* ==============================================================
 * 1) FEATURE ENVY
 * --------------------------------------------------------------
 * DEFINISI:
 * - Sebuah method dalam class A terlalu sering mengakses data
 *   milik class B.
 *
 * TANDA-TANDA:
 * - getX(), getY(), getZ() dari class lain dipanggil berulang
 * - method lebih mencintai data milik class lain daripada data class sendiri
 *
 * DAMPAK:
 * - Class yang harusnya simpel menjadi sangat bergantung pada class lain
 *
 * SOLUSI:
 * - Move Method: pindahkan method ke class yang datanya digunakan
 * ==============================================================*/

// ❌ BAD: Feature Envy
class Order {
    public double price;
    public int quantity;
}

class OrderServiceBad {

    /**
     * Method ini menggunakan lebih banyak data Order daripada data internal.
     * Ini berarti "perilaku" seharusnya milik Order, bukan OrderService.
     */
    public double calculateTotal(Order o) {
        return o.price * o.quantity; // Envy: terlalu mengandalkan field Order
    }
}

// ✅ GOOD: Move Method → logika dipindahkan ke class yang tepat
class OrderGood {
    private double price;
    private int quantity;

    public OrderGood(double price, int quantity) {
        this.price = price;
        this.quantity = quantity;
    }

    public double calculateTotal() {
        return price * quantity; // Sekarang behavior ada pada datanya sendiri
    }
}



/* ==============================================================
 * 2) INAPPROPRIATE INTIMACY
 * --------------------------------------------------------------
 * DEFINISI:
 * - Dua class terlalu “mesra”; terlalu banyak tahu tentang detail internal
 *   satu sama lain.
 *
 * TANDA-TANDA:
 * - Banyak akses ke field private melalui getter/setter
 * - Banyak friend relationships
 *
 * SOLUSI:
 * - Move Method
 * - Hide Delegate
 * - Encapsulation
 * ==============================================================*/

// ❌ BAD: Inappropriate Intimacy
class PersonBad {
    String name;
    int age;
}

class InsuranceServiceBad {
    /**
     * InsuranceService tahu terlalu banyak tentang internal Person.
     * Ini coupling kuat dan sulit di-maintain.
     */
    public boolean isEligible(PersonBad p) {
        return p.age > 17 && p.name != null;
    }
}

// ✅ GOOD: Encapsulation + Move Method
class PersonGood {
    private String name;
    private int age;

    public PersonGood(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public boolean isEligibleForInsurance() {
        return this.age > 17 && this.name != null;
    }
}



/* ==============================================================
 * 3) MESSAGE CHAINS
 * --------------------------------------------------------------
 * DEFINISI:
 * - A memanggil B, B memanggil C, C memanggil D: "alat musik pipa"
 *
 * TANDA-TANDA:
 *  obj.getA().getB().getC().doSomething()
 *
 * DAMPAK:
 * - Ketergantungan mendalam (deep coupling)
 * - Rapuh jika struktur object berubah
 *
 * SOLUSI:
 * - Hide Delegate
 * - Move Method
 * ==============================================================*/

// ❌ BAD: Message Chain
class Engine {
    Piston getPiston() { return new Piston(); }
}

class Piston {
    void move() { System.out.println("Piston bergerak"); }
}

class CarBad {
    Engine getEngine() { return new Engine(); }
}

class MessageChainExampleBad {
    void run() {
        CarBad car = new CarBad();
        car.getEngine().getPiston().move(); // ❌ Message chain
    }
}

// ✅ GOOD: Hide Delegate / Provide a direct method
class CarGood {
    private Engine engine = new Engine();

    public void start() {
        engine.getPiston().move(); // internal & hidden
    }
}

class MessageChainExampleGood {
    void run() {
        CarGood car = new CarGood();
        car.start(); // ✔ bersih, tidak message chain
    }
}



/* ==============================================================
 * 4) MIDDLE MAN
 * --------------------------------------------------------------
 * DEFINISI:
 * - Suatu class hanya menjadi "perantara" dan tidak menambah behavior berarti.
 *
 * TANDA-TANDA:
 * - Class hanya berisi delegasi, tidak punya logika sendiri
 * - Method hanya memanggil method class lain
 *
 * SOLUSI:
 * - Remove Middle Man
 * ==============================================================*/

// ❌ BAD: Middle Man
class Account {
    public double getBalance() { return 200000; }
}

class AccountManagerBad {
    private Account account = new Account();

    public double getBalance() {
        return account.getBalance(); // tidak menambah nilai apa pun
    }
}

// ❌ Middle Man: Tidak menambah logika, hanya forward request

// ✅ GOOD: Hapus middle man
class AccountUserGood {
    public void printBalance() {
        Account account = new Account();
        System.out.println(account.getBalance());
    }
}



/* ==============================================================
 * RINGKASAN CHEATSHEET COUPLERS
 * --------------------------------------------------------------
 * 1. FEATURE ENVY
 *    - Method terlalu sering mengakses data class lain.
 *    - Solusi: Move Method.
 *
 * 2. INAPPROPRIATE INTIMACY
 *    - Dua class terlalu mesra, saling intip detail internal.
 *    - Solusi: Encapsulation, Move Method.
 *
 * 3. MESSAGE CHAINS
 *    - A.getB().getC().getD().method()
 *    - Solusi: Hide Delegate, Move Method.
 *
 * 4. MIDDLE MAN
 *    - Class hanya sebagai perantara tanpa logika.
 *    - Solusi: Remove Middle Man.
 *
 * PRINSIP YANG TERKAIT:
 *    - SRP (Single Responsibility)
 *    - Encapsulation
 *    - Law of Demeter
 *    - Reduce coupling untuk maintainability
 * ==============================================================
 */
