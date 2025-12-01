// no 1 change preventers
class Payment {
    String id;
    double amount;
    String currency;
    String userEmail;
}
 
public class OnlinePaymentService {
 
    public void processPayment(Payment p) {
        // 1) Validasi input (berubah jika aturan validasi berubah)
        if (p.amount <= 0) throw new IllegalArgumentException("Jumlah tidak valid");
        if (p.userEmail == null || !p.userEmail.contains("@")) throw new IllegalArgumentException("Email tidak valid");
 
        // 2) Konversi mata uang (berubah jika kurs berubah)
        if (!p.currency.equals("IDR")) {
            if (p.currency.equals("USD")) p.amount *= 16000;
            else if (p.currency.equals("EUR")) p.amount *= 17000;
        }
 
        // 3) Simpan transaksi (berubah jika sistem database berubah)
        System.out.println("Menyimpan transaksi: " + p.id + " sejumlah " + p.amount + " " + p.currency);
 
        // 4) Kirim email (berubah jika template atau provider email berubah)
        System.out.println("Mengirim email ke " + p.userEmail + " untuk transaksi " + p.id);
    }
 
    public static void main(String[] args) {
        Payment p = new Payment();
        p.id = "TX001";
        p.amount = 10;
        p.currency = "USD";
        p.userEmail = "user@example.com";
 
        new OnlinePaymentService().processPayment(p);
    }
}
 
// perbaikan

// Entity / Model
class Payment {
    private final String id;
    private final double amount;
    private final String currency;
    private final String userEmail;

    public Payment(String id, double amount, String currency, String userEmail) {
        this.id = id;
        this.amount = amount;
        this.currency = currency;
        this.userEmail = userEmail;
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Payment withAmountAndCurrency(double newAmount, String newCurrency) {
        return new Payment(this.id, newAmount, newCurrency, this.userEmail);
    }
}

// 1. Tanggung jawab: VALIDASI
class PaymentValidator {
    public void validate(Payment p) {
        if (p.getAmount() <= 0) {
            throw new IllegalArgumentException("Jumlah tidak valid");
        }
        String email = p.getUserEmail();
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email tidak valid");
        }
        if (p.getCurrency() == null || p.getCurrency().isBlank()) {
            throw new IllegalArgumentException("Mata uang tidak boleh kosong");
        }
    }
}

// 2. Tanggung jawab: KONVERSI MATA UANG
class CurrencyConverter {

    public double convertToIdr(double amount, String currency) {
        if ("IDR".equalsIgnoreCase(currency)) {
            return amount;
        }

        switch (currency.toUpperCase()) {
            case "USD":
                return amount * 16000;
            case "EUR":
                return amount * 17000;
            default:
                throw new IllegalArgumentException("Mata uang tidak didukung: " + currency);
        }
    }
}

// 3. Tanggung jawab: SIMPAN TRANSAKSI
class PaymentRepository {
    public void save(Payment payment) {
        System.out.println("Menyimpan transaksi: " +
                payment.getId() + " sejumlah " +
                payment.getAmount() + " " +
                payment.getCurrency());
    }
}

// 4. Tanggung jawab: KIRIM EMAIL
class EmailService {
    public void sendPaymentEmail(Payment payment) {
        System.out.println("Mengirim email ke " +
                payment.getUserEmail() +
                " untuk transaksi " + payment.getId());
    }
}

// SERVICE UTAMA: hanya orkestrasi
public class OnlinePaymentService {

    private final PaymentValidator validator = new PaymentValidator();
    private final CurrencyConverter currencyConverter = new CurrencyConverter();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final EmailService emailService = new EmailService();

    public void processPayment(Payment p) {
        // 1) Validasi
        validator.validate(p);

        // 2) Konversi ke IDR
        double amountInIdr = currencyConverter.convertToIdr(p.getAmount(), p.getCurrency());
        Payment converted = p.withAmountAndCurrency(amountInIdr, "IDR");

        // 3) Simpan
        paymentRepository.save(converted);

        // 4) Kirim email
        emailService.sendPaymentEmail(converted);
    }

    public static void main(String[] args) {
        Payment p = new Payment(
                "TX001",
                10,
                "USD",
                "user@example.com"
        );

        new OnlinePaymentService().processPayment(p);
    }
}


// no 2 

// Parallel Inheritance Hierarchies: setiap menambah jenis Vehicle,
// kita juga harus menambah Maintenance class baru.
 
abstract class Vehicle {
    abstract void drive();
}
class Car extends Vehicle { 
    void drive() { System.out.println("Mengemudi mobil"); } }
class Motorcycle extends Vehicle { 
    void drive() { System.out.println("Mengendarai motor"); } }
class Truck extends Vehicle { 
    void drive() { System.out.println("Mengemudi truk"); } }
 
abstract class Maintenance {
    abstract void performMaintenance();
}
class CarMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis mobil"); } }
class MotorcycleMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis motor"); } }
class TruckMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis truk"); } }
 
public class ParallelVehicle {
    public static void main(String[] args) {
        Vehicle v = new Car();
        Maintenance m = new CarMaintenance();
 
        v.drive();
        m.performMaintenance();
    }
}

// perbaikan

interface MaintenanceStrategy {
    void performMaintenance();
}

class CarMaintenance implements MaintenanceStrategy {
    public void performMaintenance() {
        System.out.println("Servis mobil");
    }
}

class MotorcycleMaintenance implements MaintenanceStrategy {
    public void performMaintenance() {
        System.out.println("Servis motor");
    }
}

class TruckMaintenance implements MaintenanceStrategy {
    public void performMaintenance() {
        System.out.println("Servis truk");
    }
}

abstract class Vehicle {
    protected MaintenanceStrategy maintenanceStrategy;

    public Vehicle(MaintenanceStrategy maintenanceStrategy) {
        this.maintenanceStrategy = maintenanceStrategy;
    }

    abstract void drive();

    public void maintain() {
        maintenanceStrategy.performMaintenance();
    }
}

class Car extends Vehicle {
    public Car() {
        super(new CarMaintenance()); // Inject behavior
    }
    void drive() { 
        System.out.println("Mengemudi mobil"); 
    }
}

class Motorcycle extends Vehicle {
    public Motorcycle() {
        super(new MotorcycleMaintenance());
    }
    void drive() { 
        System.out.println("Mengendarai motor"); 
    }
}

class Truck extends Vehicle {
    public Truck() {
        super(new TruckMaintenance());
    }
    void drive() { 
        System.out.println("Mengemudi truk"); 
    }
}

public class ParallelVehicle {
    public static void main(String[] args) {

        Vehicle car = new Car();
        car.drive();
        car.maintain();

        Vehicle moto = new Motorcycle();
        moto.drive();
        moto.maintain();

        Vehicle truck = new Truck();
        truck.drive();
        truck.maintain();
    }
}


// no 3 shotgun problem

// Aturan diskon tersebar di banyak class → Shotgun Surgery.
// Jika kebijakan diskon berubah, semua class harus diubah.
 
class CartService {
    double calculateDiscount(double price) {
        return price * 0.10; // 10% discount
    }
}
 
class InvoiceService {
    double calculateDiscount(double price) {
        return price * 0.10; // sama ditulis ulang
    }
}
 
class PromotionService {
    double calculateDiscount(double price) {
        return price * 0.10; // duplikasi juga
    }
}
 
public class DiscountRule {
    public static void main(String[] args) {
        double price = 100000;
        System.out.println("Cart Discount: " + new CartService().calculateDiscount(price));
        System.out.println("Invoice Discount: " + new InvoiceService().calculateDiscount(price));
        System.out.println("Promo Discount: " + new PromotionService().calculateDiscount(price));
    }
}
 

// perbaikan

class DiscountCalculator {
    private static final double DISCOUNT_RATE = 0.10; // cukup ubah di sini

    public double calculate(double price) {
        return price * DISCOUNT_RATE;
    }
}


class CartService {
    private final DiscountCalculator discountCalculator = new DiscountCalculator();

    double calculateDiscount(double price) {
        return discountCalculator.calculate(price);
    }
}

class InvoiceService {
    private final DiscountCalculator discountCalculator = new DiscountCalculator();

    double calculateDiscount(double price) {
        return discountCalculator.calculate(price);
    }
}

class PromotionService {
    private final DiscountCalculator discountCalculator = new DiscountCalculator();

    double calculateDiscount(double price) {
        return discountCalculator.calculate(price);
    }
}

public class DiscountRule {
    public static void main(String[] args) {
        double price = 100000;

        System.out.println("Cart Discount: " + new CartService().calculateDiscount(price));
        System.out.println("Invoice Discount: " + new InvoiceService().calculateDiscount(price));
        System.out.println("Promo Discount: " + new PromotionService().calculateDiscount(price));
    }
}

// OO Abusers
// no 1

class Invoice_Bad {
    private double tax;   // hanya digunakan di 1 method
    private double total; // hanya digunakan di 1 method
 
    void printInvoice(double price) {
        tax = price * 0.1;
        total = price + tax;
        System.out.println("Total invoice: " + total);
    }
 
    public static void main(String[] args) {
        Invoice_Bad invoice = new Invoice_Bad();
        invoice.printInvoice(200000);
    }
}
 

 // perbaikan

 class Invoice_Good {

    void printInvoice(double price) {
        double tax = price * 0.1;     // local variable
        double total = price + tax;   // local variable

        System.out.println("Total invoice: " + total);
    }

    public static void main(String[] args) {
        Invoice_Good invoice = new Invoice_Good();
        invoice.printInvoice(200000);
    }
}


// no 2

class Employee_Bad {
    void calculateSalary() {
        System.out.println("Full-time salary calculated");
    }
 
    void applyLeave() {
        System.out.println("Leave applied");
    }
}
 
class Intern_Bad extends Employee_Bad {
    @Override
    void calculateSalary() {
        System.out.println("Intern salary calculated");
    }
 
    @Override
    void applyLeave() {
        // Intern tidak berhak cuti
        throw new UnsupportedOperationException("Interns cannot apply leave");
    }
 
    public static void main(String[] args) {
        Employee_Bad emp = new Employee_Bad();
        emp.calculateSalary();
        emp.applyLeave();
 
        Intern_Bad intern = new Intern_Bad();
        intern.calculateSalary();
        try {
            intern.applyLeave(); // Akan melempar exception
        } catch (UnsupportedOperationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
 

// perbaikan

// --------------------------
// BEHAVIOR: SALARY STRATEGY
// --------------------------
interface SalaryPolicy {
    void calculateSalary();
}

class FullTimeSalary implements SalaryPolicy {
    public void calculateSalary() {
        System.out.println("Full-time salary calculated");
    }
}

class InternSalary implements SalaryPolicy {
    public void calculateSalary() {
        System.out.println("Intern salary calculated");
    }
}


// ------------------------------
// BEHAVIOR: LEAVE STRATEGY
// ------------------------------
interface LeavePolicy {
    void applyLeave();
}

class StandardLeave implements LeavePolicy {
    public void applyLeave() {
        System.out.println("Leave applied");
    }
}

class NoLeave implements LeavePolicy {
    public void applyLeave() {
        System.out.println("Interns cannot apply leave");
    }
}


// -------------------------------
// CLASS EMPLOYEE (Composition)
// -------------------------------
class Employee {

    private final SalaryPolicy salaryPolicy;
    private final LeavePolicy leavePolicy;

    public Employee(SalaryPolicy salaryPolicy, LeavePolicy leavePolicy) {
        this.salaryPolicy = salaryPolicy;
        this.leavePolicy = leavePolicy;
    }

    public void calculateSalary() {
        salaryPolicy.calculateSalary();
    }

    public void applyLeave() {
        leavePolicy.applyLeave();
    }
}


// -----------------------------
// MAIN PROGRAM
// -----------------------------
public class Employee_Good {
    public static void main(String[] args) {

        // FULL-TIME EMPLOYEE
        Employee fulltime = new Employee(
                new FullTimeSalary(),
                new StandardLeave()
        );

        fulltime.calculateSalary();
        fulltime.applyLeave();

        // INTERN
        Employee intern = new Employee(
                new InternSalary(),
                new NoLeave()
        );

        intern.calculateSalary();
        intern.applyLeave(); // tidak error lagi → LSP OK
    }
}


// no 3

class PaymentProcessor_Bad {
    void processPayment(String type, double amount) {
        switch (type) {
            case "CASH":
                System.out.println("Processing cash: " + amount);
                break;
            case "CARD":
                System.out.println("Processing credit card: " + amount);
                break;
            case "EWALLET":
                System.out.println("Processing e-wallet: " + amount);
                break;
            default:
                System.out.println("Unknown payment type");
        }
    }
 
    public static void main(String[] args) {
        PaymentProcessor_Bad processor = new PaymentProcessor_Bad();
        processor.processPayment("CASH", 100000);
        processor.processPayment("CARD", 200000);
        processor.processPayment("EWALLET", 50000);
    }
}

// perbaikan
// ---------------------------------------
// PAYMENT STRATEGY INTERFACE
// ---------------------------------------
interface PaymentMethod {
    void pay(double amount);
}


// ---------------------------------------
// IMPLEMENTASI METODE PEMBAYARAN
// ---------------------------------------
class CashPayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        System.out.println("Processing cash: " + amount);
    }
}

class CardPayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        System.out.println("Processing credit card: " + amount);
    }
}

class EWalletPayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        System.out.println("Processing e-wallet: " + amount);
    }
}


// ---------------------------------------
// PAYMENT PROCESSOR (OCP COMPLIANT)
// ---------------------------------------
class PaymentProcessor_Good {

    public void process(PaymentMethod method, double amount) {
        method.pay(amount);  // Polymorphism → tidak perlu switch
    }

    public static void main(String[] args) {

        PaymentProcessor_Good processor = new PaymentProcessor_Good();

        processor.process(new CashPayment(), 100000);
        processor.process(new CardPayment(), 200000);
        processor.process(new EWalletPayment(), 50000);
    }
}
