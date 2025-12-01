/**
 * ==============================================================
 *  CHEATSHEET: CHANGE PREVENTERS (Refactoring / Clean Code)
 *  - Divergent Change
 *  - Shotgun Surgery
 *  - Parallel Inheritance Hierarchies
 *
 *  Semua contoh dalam satu file Java untuk bahan belajar.
 *  Bahasa: Indonesia
 * ==============================================================
 */
public class ChangePreventersCheatsheet {

    public static void main(String[] args) {
        System.out.println("Cheatsheet Change Preventers Loaded.");
        System.out.println("Buka file ini dan pelajari komentar di tiap bagian.");
    }
}

/* ==============================================================
 *  PENDAHULUAN: APA ITU CHANGE PREVENTERS?
 * --------------------------------------------------------------
 *  Change Preventers = Bau kode (code smell) yang membuat
 *  PERUBAHAN kode menjadi:
 *    - Susah
 *    - Mahal
 *    - Berisiko tinggi menyebabkan bug
 *
 *  Tiga jenis utama:
 *    1. Divergent Change
 *    2. Shotgun Surgery
 *    3. Parallel Inheritance Hierarchies
 *
 *  Fokus: bagaimana mengenali pola BAU-nya dan bagaimana
 *  melakukan REFACTOR menjadi desain yang lebih bersih.
 * ==============================================================*/



// =============================================================
//  1) DIVERGENT CHANGE
// -------------------------------------------------------------
//  DEFINISI:
//  Divergent Change terjadi ketika SATU CLASS harus diubah
//  berkali-kali karena BANYAK ALASAN BERBEDA.
//  → Pelanggaran Single Responsibility Principle (SRP).
//
//  TANDA-TANDA:
//  - Satu class punya banyak method yang tidak berkaitan.
//  - Ketika ada perubahan fitur A, class ini diubah.
//  - Ketika ada perubahan fitur B, class ini juga diubah.
//  - “Class serba bisa”: ambil data, format, kirim email,
//    simpan ke DB, logging, dsb.
//
//  SOLUSI UMUM:
//  - Extract Class: pisahkan tanggung jawab ke class berbeda.
//  - Extract Method: pisahkan method besar jadi method kecil.
//  - Pisahkan layer (fetch, format, send, log).
// =============================================================


// ❌ CONTOH BURUK: DIVERGENT CHANGE
class ReportServiceBad {

    /**
     * Class ini melanggar SRP dan mengandung bau
     * "Divergent Change" karena:
     *
     * - Mengambil data laporan
     * - Meng-generate PDF
     * - Mengirim email
     * - Melakukan logging ke database
     *
     * Jika:
     * - Format PDF diubah → ubah class ini
     * - Cara fetch data diubah → ubah class ini
     * - Cara kirim email diubah → ubah class ini
     *
     * Satu class, banyak alasan berubah.
     */
    public void fetchData() {
        System.out.println("Mengambil data laporan dari database...");
    }

    public void generatePdf() {
        System.out.println("Meng-generate laporan dalam format PDF...");
    }

    public void sendEmail() {
        System.out.println("Mengirim laporan via email...");
    }

    public void logToDatabase() {
        System.out.println("Menyimpan log laporan ke database...");
    }
}


// ✅ CONTOH PERBAIKAN: DIVERGENT CHANGE
//    Setiap class punya SATU tanggung jawab (SRP)

/**
 * Bertanggung jawab hanya untuk pengambilan data.
 */
class ReportFetcher {
    public void fetch() {
        System.out.println("Fetch data laporan dari database...");
    }
}

/**
 * Bertanggung jawab hanya untuk generate PDF.
 */
class ReportPdfGenerator {
    public void generate() {
        System.out.println("Generate laporan dalam bentuk PDF...");
    }
}

/**
 * Bertanggung jawab hanya untuk mengirim email.
 */
class ReportEmailSender {
    public void send() {
        System.out.println("Kirim laporan ke email penerima...");
    }
}

/**
 * Bertanggung jawab hanya untuk logging.
 */
class ReportLogger {
    public void log() {
        System.out.println("Simpan log laporan ke database...");
    }
}

/**
 * Orkestrator (opsional) untuk menggabungkan beberapa langkah.
 * Ini tetap SRP: Tanggung jawabnya adalah "mengatur alur generate & kirim laporan".
 */
class ReportCoordinator {

    private final ReportFetcher fetcher = new ReportFetcher();
    private final ReportPdfGenerator pdfGenerator = new ReportPdfGenerator();
    private final ReportEmailSender emailSender = new ReportEmailSender();
    private final ReportLogger logger = new ReportLogger();

    public void processReport() {
        fetcher.fetch();
        pdfGenerator.generate();
        emailSender.send();
        logger.log();
    }
}



/* ==============================================================
 *  2) SHOTGUN SURGERY
 * --------------------------------------------------------------
 *  DEFINISI:
 *  Shotgun Surgery terjadi ketika SATU PERUBAHAN KECIL
 *  memaksa kita mengubah BANYAK CLASS/METHOD.
 *
 *  Lawan dari Divergent Change:
 *    - Divergent: satu class → banyak alasan berubah
 *    - Shotgun: satu alasan → banyak class berubah
 *
 *  TANDA-TANDA:
 *  - Satu logic (misal: perhitungan pajak) tersebar
 *    di banyak class.
 *  - Ubah rumus pajak → harus ubah 5+ class.
 *  - Rawan ketidakkonsistenan (satu ter-update, yang lain tidak).
 *
 *  SOLUSI:
 *  - Move Method: pindahkan logic ke satu tempat.
 *  - Extract Class: buat class khusus untuk logic tersebut.
 *  - "Single Source of Truth": satu class menjadi pusat logika.
 * ==============================================================*/


// ❌ CONTOH BURUK: SHOTGUN SURGERY
class OrderServiceBad {
    public double calculateTax(double amount) {
        // Logika pajak tersebar di banyak class
        return amount * 0.1; // 10% pajak
    }
}

class InvoiceServiceBad {
    public double calculateTax(double amount) {
        // Duplikasi logika pajak
        return amount * 0.1;
    }
}

class PaymentServiceBad {
    public double calculateTax(double amount) {
        // Duplikasi lagi
        return amount * 0.1;
    }
}

/*
 * MASALAH:
 * Jika pajak berubah jadi 11%, developer harus:
 * - Mengubah OrderServiceBad
 * - Mengubah InvoiceServiceBad
 * - Mengubah PaymentServiceBad
 *
 * Jika lupa satu tempat → bug.
 */


// ✅ CONTOH PERBAIKAN: SHOTGUN SURGERY
//    Buat SATU class sebagai sumber kebenaran pajak.

class TaxCalculator {

    /**
     * Sekarang semua logika pajak berada DI SINI.
     * Jika rumus pajak berubah, cukup ubah SATU METHOD ini.
     */
    public double calculate(double amount) {
        return amount * 0.11; // misal pajak jadi 11%
    }
}

class OrderServiceGood {
    private final TaxCalculator taxCalculator = new TaxCalculator();

    public double calculateTotal(double amount) {
        double tax = taxCalculator.calculate(amount);
        return amount + tax;
    }
}

class InvoiceServiceGood {
    private final TaxCalculator taxCalculator = new TaxCalculator();

    public double calculateTotal(double amount) {
        double tax = taxCalculator.calculate(amount);
        return amount + tax;
    }
}

class PaymentServiceGood {
    private final TaxCalculator taxCalculator = new TaxCalculator();

    public double calculateTotal(double amount) {
        double tax = taxCalculator.calculate(amount);
        return amount + tax;
    }
}

/*
 * KEUNTUNGAN:
 * - Perubahan pajak → cukup ubah TaxCalculator.
 * - Mengurangi duplikasi.
 * - Mengurangi risiko bug karena lupa update salah satu class.
 */



/* ==============================================================
 *  3) PARALLEL INHERITANCE HIERARCHIES
 * --------------------------------------------------------------
 *  DEFINISI:
 *  Parallel Inheritance Hierarchies terjadi ketika:
 *
 *  "Setiap kali kamu membuat subclass baru di satu hierarki,
 *   kamu TERPAKSA membuat subclass baru di hierarki lain."
 *
 *  Contoh umum:
 *    - Hierarki Employee dan hierarki EmployeeTaxCalculator.
 *
 *  TANDA-TANDA:
 *  - Menambah Manager → harus menambah ManagerTaxCalculator.
 *  - Menambah Developer → harus menambah DeveloperTaxCalculator.
 *  - Dua pohon inheritance tumbuh paralel, saling bergantung.
 *
 *  SOLUSI:
 *  - Move Method: pindahkan logika ke satu hierarki saja.
 *  - Strategy Pattern: perilaku dipindahkan ke objek strategi.
 *  - Composition over Inheritance.
 * ==============================================================*/


// ❌ CONTOH BURUK: PARALLEL INHERITANCE HIERARCHIES
abstract class EmployeeBad {
    protected String name;
    public EmployeeBad(String name) { this.name = name; }
}

class ManagerBad extends EmployeeBad {
    public ManagerBad(String name) { super(name); }
}

class DeveloperBad extends EmployeeBad {
    public DeveloperBad(String name) { super(name); }
}

// Hierarki kedua khusus kalkulasi pajak
abstract class EmployeeTaxCalculatorBad {
    public abstract double calculateTax(double grossSalary);
}

class ManagerTaxCalculatorBad extends EmployeeTaxCalculatorBad {
    @Override
    public double calculateTax(double grossSalary) {
        return grossSalary * 0.2; // 20%
    }
}

class DeveloperTaxCalculatorBad extends EmployeeTaxCalculatorBad {
    @Override
    public double calculateTax(double grossSalary) {
        return grossSalary * 0.18; // 18%
    }
}

/*
 * MASALAH:
 * - Jika kita tambahkan Employee baru: InternBad,
 *   maka kita "dipaksa" membuat InternTaxCalculatorBad.
 * - Dua hierarki tumbuh paralel.
 * - Strong coupling antara EmployeeBad dan EmployeeTaxCalculatorBad.
 */



// ✅ CONTOH PERBAIKAN: GUNAKAN STRATEGY / COMPOSITION
//    Tidak perlu dua hierarki paralel lagi.

/**
 * Strategy untuk perhitungan pajak.
 * Setiap tipe employee bisa memilih strategi pajak yang tepat.
 */
interface TaxStrategy {
    double calculateTax(double grossSalary);
}

class ManagerTaxStrategy implements TaxStrategy {
    @Override
    public double calculateTax(double grossSalary) {
        return grossSalary * 0.2; // 20%
    }
}

class DeveloperTaxStrategy implements TaxStrategy {
    @Override
    public double calculateTax(double grossSalary) {
        return grossSalary * 0.18; // 18%
    }
}

/**
 * EmployeeGood sekarang menggunakan COMPOSITION:
 * - Tidak ada hierarki terpisah untuk kalkulator pajak.
 * - Setiap EmployeeGood memiliki TaxStrategy.
 */
class EmployeeGood {
    private final String name;
    private final TaxStrategy taxStrategy;

    public EmployeeGood(String name, TaxStrategy taxStrategy) {
        this.name = name;
        this.taxStrategy = taxStrategy;
    }

    public double calculateNetSalary(double grossSalary) {
        double tax = taxStrategy.calculateTax(grossSalary);
        return grossSalary - tax;
    }

    public String getName() {
        return name;
    }
}

/**
 * Contoh penggunaan:
 *
 * EmployeeGood manager = new EmployeeGood(
 *     "Budi",
 *     new ManagerTaxStrategy()
 * );
 *
 * EmployeeGood developer = new EmployeeGood(
 *     "Sari",
 *     new DeveloperTaxStrategy()
 * );
 *
 * Sekarang jika kita menambah tipe baru (Intern, Freelancer, dsb),
 * kita TIDAK perlu membuat subclass baru di hierarki lain.
 * Cukup buat TaxStrategy baru jika rumus pajaknya berbeda.
 */


/* ==============================================================
 *  RINGKASAN AKHIR CHEATSHEET
 * --------------------------------------------------------------
 *
 *  1) DIVERGENT CHANGE
 *     - Satu class berubah karena banyak alasan.
 *     - Biasanya: SRP dilanggar.
 *     - Solusi: Extract Class, Extract Method, bagi per tanggung jawab.
 *
 *  2) SHOTGUN SURGERY
 *     - Satu perubahan kecil → banyak class diubah.
 *     - Logic tersebar dan duplikatif.
 *     - Solusi: Move Method, Extract Class, Single Source of Truth.
 *
 *  3) PARALLEL INHERITANCE HIERARCHIES
 *     - Menambah subclass di satu hierarki → terpaksa menambah subclass di hierarki lain.
 *     - Strong coupling antara dua pohon inheritance.
 *     - Solusi: Strategy Pattern, Composition over Inheritance, Move Method.
 *
 *  Dengan memahami tiga "Change Preventers" ini, kita bisa:
 *     - Mendesain sistem yang lebih mudah di-maintain.
 *     - Mengurangi resiko bug saat ada perubahan requirement.
 *     - Menerapkan prinsip SOLID (SRP, OCP, DIP, dll).
 * ==============================================================*/
