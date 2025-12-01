// no 1 couplers middle man

public class Employee {
    private String name;
    private boolean present;
 
    public Employee(String name) {
        this.name = name;
        this.present = false;
    }
 
    public void markPresent() {
        present = true;
    }
 
    public void showStatus() {
        System.out.println(name + " - Present: " + present);
    }
}
 
// AttendanceManager.java
// Middle Man → Hanya meneruskan perintah ke Employee
public class AttendanceManager {
    private Employee emp;
 
    public AttendanceManager(Employee emp) {
        this.emp = emp;
    }
 
    public void markEmployeePresent() {
        emp.markPresent(); // Forwarding only
    }
 
    public void printEmployeeStatus() {
        emp.showStatus(); // Forwarding only
    }
}
 
// AttendanceSystem.java
public class AttendanceSystem {
 
    public void process() {
        Employee e = new Employee("Ilham");
        AttendanceManager mgr = new AttendanceManager(e);
 
        // Semua pekerjaan dilakukan Employee, Manager hanya perantara → Smell
        mgr.markEmployeePresent();
        mgr.printEmployeeStatus();
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
        AttendanceSystem sys = new AttendanceSystem();
        sys.process();
    }
}
 

// perbaikan
public class Employee {
    private String name;
    private boolean present;

    public Employee(String name) {
        this.name = name;
        this.present = false;
    }

    public void markPresent() {
        present = true;
    }

    public void showStatus() {
        System.out.println(name + " - Present: " + present);
    }
}

public class AttendanceSystem {

    public void process() {
        Employee e = new Employee("Ilham");

        // Tidak ada lagi middle man
        e.markPresent();
        e.showStatus();
    }
}

public class App {
    public static void main(String[] args) {
        AttendanceSystem sys = new AttendanceSystem();
        sys.process();
    }
}

// no 2 couplers msg chain


// Mechanic.java
public class Mechanic {
    private String name;
    private String status;
 
    public Mechanic(String name, String status) {
        this.name = name;
        this.status = status;
    }
 
    public String getRepairStatus() { return status; }
}
 
// ServiceOrder.java
public class ServiceOrder {
    private Mechanic mechanic;
 
    public ServiceOrder(Mechanic mechanic) {
        this.mechanic = mechanic;
    }
 
    public Mechanic getMechanic() { return mechanic; }
}
 
// Vehicle.java
public class Vehicle {
    private String plate;
    private ServiceOrder order;

    public Vehicle(String plate, ServiceOrder order) {
        this.plate = plate;
        this.order = order;
    }


 
    public ServiceOrder getOrder() { return order; }
}
 
// Customer.java
public class Customer {
    private String name;
    private Vehicle vehicle;
 
    public Customer(String name, Vehicle vehicle) {
        this.name = name;
        this.vehicle = vehicle;
    }
 
    // MESSAGE CHAIN terjadi di sini
    public void checkRepairStatus() {
        String status = vehicle
                .getOrder()
                .getMechanic()
                .getRepairStatus(); // <- chain !
 
        System.out.println("Repair Status: " + status);
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
 
        Mechanic mc = new Mechanic("Budi", "Sedang Dikerjakan");
        ServiceOrder so = new ServiceOrder(mc);
        Vehicle vh = new Vehicle("N1234AB", so);
 
        Customer cs = new Customer("Arif", vh);
        cs.checkRepairStatus();
    }
}
 
// perbaikan

public class Mechanic {
    private String name;
    private String status;

    public Mechanic(String name, String status) {
        this.name = name;
        this.status = status;
    }

    public String getRepairStatus() { 
        return status; 
    }
}


public class ServiceOrder {
    private Mechanic mechanic;

    public ServiceOrder(Mechanic mechanic) {
        this.mechanic = mechanic;
    }

    public Mechanic getMechanic() { 
        return mechanic; 
    }
}

public class Vehicle {
    private String plate;
    private ServiceOrder order;

    public Vehicle(String plate, ServiceOrder order) {
        this.plate = plate;
        this.order = order;
    }

    // HIDE DELEGATION → Customer tidak perlu tahu detail internal
    public String getRepairStatus() {
        return order.getMechanic().getRepairStatus();
    }
}

public class Customer {
    private String name;
    private Vehicle vehicle;

    public Customer(String name, Vehicle vehicle) {
        this.name = name;
        this.vehicle = vehicle;
    }

    // Tidak ada message chain lagi
    public void checkRepairStatus() {
        String status = vehicle.getRepairStatus(); 
        System.out.println("Repair Status: " + status);
    }
}

public class App {
    public static void main(String[] args) {

        Mechanic mc = new Mechanic("Budi", "Sedang Dikerjakan");
        ServiceOrder so = new ServiceOrder(mc);
        Vehicle vh = new Vehicle("N1234AB", so);

        Customer cs = new Customer("Arif", vh);
        cs.checkRepairStatus();
    }
}



// no 3 inapropriate intimacy

// Movie.java
public class Movie {
    private String title;
    private int duration;
    public Studio assignedStudio;  // Exposing too much (smell)
 
    public Movie(String title, int duration) {
        this.title = title;
        this.duration = duration;
    }
 
    // Inappropriate Intimacy → Biarkan Studio yang seharusnya mengatur ini
    public void changeStudioCapacity(int newCap) {
        if (assignedStudio != null) {
            assignedStudio.capacity = newCap; // akses langsung field private
        }
    }
 
    public String getTitle() { return title; }
}
 
// Studio.java
public class Studio {
    public int capacity; // Field terlalu terbuka
    private Movie currentMovie;
 
    public Studio(int capacity) {
        this.capacity = capacity;
    }
 
    public void assignMovie(Movie m) {
        this.currentMovie = m;
        m.assignedStudio = this; // hubungan terlalu intim
    }
 
    // Inappropriate Intimacy → Mengakses terlalu banyak detail Movie
    public void printMovieSchedule() {
        System.out.println("Studio Capacity: " + capacity);
        System.out.println("Now Playing: " + currentMovie.getTitle());
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
        Studio st = new Studio(80);
        Movie mv = new Movie("Avengers", 150);
 
        st.assignMovie(mv);
 
        // Studio dan Movie saling mengubah internal masing-masing → Smell jelas
        mv.changeStudioCapacity(120);
 
        st.printMovieSchedule();
    }
}

// perbaikan


public class Movie {
    private String title;
    private int duration;
 
    public Movie(String title, int duration) {
        this.title = title;
        this.duration = duration;
    }
 
  
    public int getDuration() {
        return duration;
    }
    public String getTitle() { return title; }
}

public class Studio {
    private int capacity; 
    private Movie currentMovie;
 
    public Studio(int capacity) {
        this.capacity = capacity;
    }

    public void changeStudioCapacity(int newCap) {
        this.capacity = newCap;
    }

    public void assignMovie(Movie m) {
        this.currentMovie = m;
    }
 
    public void printMovieSchedule() {
        System.out.println("Studio Capacity: " + capacity);
        System.out.println("Now Playing: " + currentMovie.getTitle());
    }
}

public class App {
    public static void main(String[] args) {
        Studio st = new Studio(80);
        Movie mv = new Movie("Avengers", 150);
 
        st.assignMovie(mv);

        st.changeStudioCapacity(120);
 
        st.printMovieSchedule();
    }
}


// no 4 couplers feature envy

// Member.java
public class Member {
    private String id;
    private String name;
    private String address;
    private int totalLoan;
 
    public Member(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.totalLoan = 0;
    }
 
    public void increaseLoan() {
        totalLoan++;
    }
 
    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public int getTotalLoan() { return totalLoan; }
}
 
// Book.java
public class Book {
    private String title;
    private String author;
    private boolean available = true;
 
    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }
 
    public void borrow() {
        available = false;
    }
 
    public boolean isAvailable() { return available; }
    public String getTitle() { return title; }
}
 
// LoanService.java (Mengandung Feature Envy)
public class LoanService {
 
    public void borrowBook(Member m, Book b) {
        if (!b.isAvailable()) {
            System.out.println("Book is already borrowed.");
        } else {
            m.increaseLoan();
            b.borrow();
            System.out.println("Borrow success!");
        }
    }
 
    // Feature Envy → Terlalu tertarik pada data Member
    public void printMemberLoanInfo(Member m) {
        System.out.println("===== MEMBER LOAN INFO =====");
        System.out.println("ID: " + m.getId());
        System.out.println("Name: " + m.getName());
        System.out.println("Address: " + m.getAddress());
        System.out.println("Total Loan: " + m.getTotalLoan());
        System.out.println("============================");
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
        Member mem = new Member("M001", "Adam", "Jl. Merpati");
        Book bk = new Book("Clean Code", "Robert Martin");
 
        LoanService ls = new LoanService();
        ls.borrowBook(mem, bk);
        ls.printMemberLoanInfo(mem);
    }
}

// perbaikan

public class Member {
    private String id;
    private String name;
    private String address;
    private int totalLoan;

    public Member(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.totalLoan = 0;
    }

    public void increaseLoan() {
        totalLoan++;
    }

    public void printLoanInfo() {
        System.out.println("===== MEMBER LOAN INFO =====");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Address: " + address);
        System.out.println("Total Loan: " + totalLoan);
        System.out.println("============================");
    }
}

public class Book {
    private String title;
    private String author;
    private boolean available = true;

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }

    public void borrow() {
        available = false;
    }

    public boolean isAvailable() { 
        return available; 
    }

    public String getTitle() { 
        return title; 
    }
}

public class LoanService {

    public void borrowBook(Member member, Book book) {
        if (!book.isAvailable()) {
            System.out.println("Book is already borrowed.");
            return;
        }

        member.increaseLoan();
        book.borrow();
        System.out.println("Borrow success! Book: " + book.getTitle());
    }
}

public class App {
    public static void main(String[] args) {
        Member mem = new Member("M001", "Adam", "Jl. Merpati");
        Book bk = new Book("Clean Code", "Robert Martin");

        LoanService ls = new LoanService();
        ls.borrowBook(mem, bk);

        // Cetak info pinjaman → dilakukan oleh Member, bukan LoanService
        mem.printLoanInfo();
    }
}

// no 5 dispensables data class

public class MenuItem {
    public String name;
    public double price;
 
    public MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }
}
 
// OrderService.java
public class OrderService {
 
    // Perilaku ini seharusnya ada di MenuItem (Code Smell: Data Class)
    public double calculateSubtotal(MenuItem item, int qty) {
        return item.price * qty;
    }
 
    // Perilaku ini juga seharusnya di MenuItem
    public boolean isPremium(MenuItem item) {
        return item.price > 50000;
    }
 
    public void printOrder(MenuItem item, int qty) {
        System.out.println("===== ORDER INFO =====");
        System.out.println("Item: " + item.name);
        System.out.println("Harga: " + item.price);
        System.out.println("Qty: " + qty);
        System.out.println("Subtotal: " + calculateSubtotal(item, qty));
        System.out.println("Premium Item: " + isPremium(item));
        System.out.println("======================");
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
        MenuItem m1 = new MenuItem("Chicken Teriyaki", 35000);
        MenuItem m2 = new MenuItem("Wagyu Steak", 120000);
 
        OrderService service = new OrderService();
 
        service.printOrder(m1, 3);
        System.out.println();
        service.printOrder(m2, 1);
    }
}
 

// perbaikan

public class MenuItem {
    private String name;
    private double price;

    public MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Behavior dipindahkan dari OrderService
    public double subtotal(int qty) {
        return price * qty;
    }

    public boolean isPremium() {
        return price > 50000;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}

 
// OrderService.java
public class OrderService {

    public void printOrder(MenuItem item, int qty) {
        System.out.println("===== ORDER INFO =====");
        System.out.println("Item: " + item.getName());
        System.out.println("Harga: " + item.getPrice());
        System.out.println("Qty: " + qty);
        System.out.println("Subtotal: " + item.subtotal(qty));
        System.out.println("Premium Item: " + item.isPremium());
        System.out.println("======================");
    }
}

 
// App.java
public class App {
    public static void main(String[] args) {
        MenuItem m1 = new MenuItem("Chicken Teriyaki", 35000);
        MenuItem m2 = new MenuItem("Wagyu Steak", 120000);

        OrderService service = new OrderService();

        service.printOrder(m1, 3);
        System.out.println();
        service.printOrder(m2, 1);
    }
}


// no 2 dispensables duplicate code

// VehicleRentalService.java
public class VehicleRentalService {
 
    public double calculateCarRental(int days) {
        double dailyRate = 350000;
        double total = days * dailyRate;
 
        // Duplikasi logika diskon
        if (days > 7) {
            total = total - (total * 0.1);
        }
 
        System.out.println("[CAR] Days: " + days);
        System.out.println("[CAR] Daily Rate: " + dailyRate);
        System.out.println("[CAR] Total: " + total);
        return total;
    }
 
    public double calculateMotorRental(int days) {
        double dailyRate = 150000;
        double total = days * dailyRate;
 
        // Duplikasi logika diskon
        if (days > 7) {
            total = total - (total * 0.1);
        }
 
        System.out.println("[MOTOR] Days: " + days);
        System.out.println("[MOTOR] Daily Rate: " + dailyRate);
        System.out.println("[MOTOR] Total: " + total);
        return total;
    }
 
    public void printSummary() {
        System.out.println("===== RENTAL SUMMARY =====");
        calculateCarRental(10);
        System.out.println();
        calculateMotorRental(5);
        System.out.println("==========================");
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
        VehicleRentalService service = new VehicleRentalService();
        service.printSummary();
    }
}

//perbaikan

// VehicleRentalService.java

interface RentalStrategy {
    double calculateTotal(int days);
    String getType();
}


class CarRental implements RentalStrategy {

    private static final double DAILY_RATE = 350000;

    @Override
    public double calculateTotal(int days) {
        double total = days * DAILY_RATE;

        // Promo sama untuk semua kendaraan → satu aturan
        if (days > 7) {
            total -= total * 0.10; // 10% discount
        }

        System.out.println("[CAR] Days: " + days);
        System.out.println("[CAR] Daily Rate: " + DAILY_RATE);
        System.out.println("[CAR] Total: " + total);

        return total;
    }

    @Override
    public String getType() {
        return "CAR";
    }
}


class MotorRental implements RentalStrategy {

    private static final double DAILY_RATE = 150000;

    @Override
    public double calculateTotal(int days) {
        double total = days * DAILY_RATE;

        // Promo global → tidak duplikasi
        if (days > 7) {
            total -= total * 0.10;
        }

        System.out.println("[MOTOR] Days: " + days);
        System.out.println("[MOTOR] Daily Rate: " + DAILY_RATE);
        System.out.println("[MOTOR] Total: " + total);

        return total;
    }

    @Override
    public String getType() {
        return "MOTOR";
    }
}


public class VehicleRentalService {

    public void processRental(RentalStrategy strategy, int days) {
        strategy.calculateTotal(days);
    }

    public void printSummary() {
        System.out.println("===== RENTAL SUMMARY =====");

        processRental(new CarRental(), 10);
        System.out.println();

        processRental(new MotorRental(), 5);

        System.out.println("==========================");
    }
}

 
// App.java
public class App {
    public static void main(String[] args) {
        VehicleRentalService service = new VehicleRentalService();
        service.printSummary();
    }
}



// no 3 dispensables lazy class

// Lazy Class: RoomHelper.java
public class RoomHelper {
    private int roomNumber;
 
    public RoomHelper(int roomNumber) {
        this.roomNumber = roomNumber;
    }
 
    // Fungsi sangat sederhana → Tanda Lazy Class
    public void printRoomNumber() {
        System.out.println("Room Number: " + roomNumber);
    }
}
 
// Room.java
public class Room {
    private RoomHelper helper;
    private String type;
    private boolean occupied;
    private double price;
 
    public Room(int roomNumber, String type, double price) {
        this.helper = new RoomHelper(roomNumber);
        this.type = type;
        this.price = price;
        this.occupied = false;
    }
 
    public void showDetail() {
        System.out.println("===== ROOM DETAIL =====");
        helper.printRoomNumber();
        System.out.println("Type: " + type);
        System.out.println("Price: " + price);
        System.out.println("Occupied: " + occupied);
        System.out.println("=======================");
    }
 
    public void reserve() {
        if (!occupied) {
            occupied = true;
            System.out.println("Room successfully reserved!");
        } else {
            System.out.println("Room is already occupied!");
        }
    }
}
 
// App.java
public class App {
    public static void main(String[] args) {
        Room r1 = new Room(203, "Deluxe", 450000);
        Room r2 = new Room(501, "Suite", 1200000);
 
        r1.showDetail();
        r1.reserve();
 
        System.out.println();
        r2.showDetail();
        r2.reserve();
    }
}
 

// perbaikan

public class Room {
    private int roomNumber;
    private String type;
    private boolean occupied;
    private double price;

    public Room(int roomNumber, String type, double price) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
        this.occupied = false;
    }

    // Memindahkan behavior dari RoomHelper
    public void printRoomNumber() {
        System.out.println("Room Number: " + roomNumber);
    }

    public void showDetail() {
        System.out.println("===== ROOM DETAIL =====");
        printRoomNumber();
        System.out.println("Type: " + type);
        System.out.println("Price: " + price);
        System.out.println("Occupied: " + occupied);
        System.out.println("=======================");
    }

    public void reserve() {
        if (!occupied) {
            occupied = true;
            System.out.println("Room successfully reserved!");
        } else {
            System.out.println("Room is already occupied!");
        }
    }
}

public class App {
    public static void main(String[] args) {
        Room r1 = new Room(203, "Deluxe", 450000);
        Room r2 = new Room(501, "Suite", 1200000);
 
        r1.showDetail();
        r1.reserve();
 
        System.out.println();
        r2.showDetail();
        r2.reserve();
    }
}