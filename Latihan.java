// No 1 Pelanggaran Encapsulation + SRP

public class Student {
    public String name;
    public int age;
    public String address;

    public void saveToDatabase() {
        System.out.println("Saving student to DB...");
    }

    public void printCard() {
        System.out.println("Name: " + name + ", Age: " + age);
    }
}

// Perbaikan 


public class Student {

    private String name;
    private int age;
    private String address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
        this.age = age;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Address cannot be empty");
        }
        this.address = address;
    }
}


class StudentRepository {
    public void save(Student student) {
        System.out.println("Saving student to DB...");
    }
}

class StudentCardPrinter {
    public void print(Student student) {
        System.out.println(
            "Name: " + student.getName() +
            ", Age: " + student.getAge()
        );
    }
}


// No 2 Pelanggaran Inheritance (LSP)

class Bird {
    void fly() {
        System.out.println("Bird is flying");
    }
}

class Penguin extends Bird {
    @Override
    void fly() {
        throw new UnsupportedOperationException("Penguins cannot fly!");
    }
}


// Perbaikan

interface Animal {
    void move();
}

class Bird implements Animal {
    @Override
    public void move() {
        System.out.println("Bird is flying");
    }
}

class Penguin implements Animal {
    @Override
    public void move() {
        System.out.println("Penguin is walking");
    }
}


// No 3 Pelanggaran Polymorphism + OCP

class PaymentProcessor {

    void process(Object paymentMethod) {
        if (paymentMethod instanceof CreditCard) {
            System.out.println("Processing credit card");
        } else if (paymentMethod instanceof PayPal) {
            System.out.println("Processing PayPal");
        } else if (paymentMethod instanceof BankTransfer) {
            System.out.println("Processing bank transfer");
        }
    }
}

class CreditCard {}
class PayPal {}
class BankTransfer {}


// Perbaikan


abstract class PaymentMethod{ 
    abstract void processPayment();
}

class CreditCard extends PaymentMethod {
    @Override
    void processPayment() {
        System.out.println("Processing credit card");
    }
}

class PayPal extends PaymentMethod {
    @Override
    void processPayment() {
        System.out.println("Processing PayPal");
    }
}

class BankTransfer extends PaymentMethod {
    @Override
    void processPayment() {
        System.out.println("Processing BankTransfer");
    }
}




// no 4  Pelanggaran Interface Segregation (ISP)

interface Worker {
    void work();
    void eat();
    void sleep();
}

class Robot implements Worker {
    public void work() {
        System.out.println("Robot working");
    }

    public void eat() {
        // ??? Robot tidak makan
    }

    public void sleep() {
        // ??? Robot tidak tidur
    }
}

// perbaikan

interface Workable(){ 
    void work()
}

interface Eatable(){ 
    void eat()
}

interface Sleepable(){ 
    void sleep()
}

class Robot implements Workable {
    public void work() {
        System.out.println("Robot working");
    }

}


// no 5 Pelanggaran Dependency Inversion (DIP)
class EmailSender {
    void sendEmail(String msg) {
        System.out.println("Sending email: " + msg);
    }
}

class Notification {
    private EmailSender sender = new EmailSender();

    void notifyUser(String message) {
        sender.sendEmail(message);
    }
}

// perbaikan

interface MessageSender {
    void sendMessage(String msg);
}

class EmailSender implements MessageSender {
    @Override
    public void sendMessage(String msg) {
        System.out.println("Sending Email: " + msg);
    }
}

class NotificationSender implements MessageSender {
    @Override
    public void sendMessage(String msg) {
        System.out.println("Sending Notification: " + msg);
    }
}

// Soal 

public class ShapeCalculator {
    
    public ShapeCalculator() {     
    }
    
    public double calculateAreaOrVolume(int dimension, String idShape, double factor1, double factor2, double factor3) {
        double result = 0;
        if (dimension == 2) { //will return area
            switch(idShape) {
                case "rectangle":
                    result = factor1 * factor2; //width * height
                    break;
                case "square":
                    result = factor1 * factor1; //side * side
                    break;
                case "circle":
                    result = 3.14 * factor1 * factor1; //PI * radius^2
                    break;
            }
        } else if (dimension == 3) { //will return volume
            switch(idShape) {
                case "cube":
                    result = factor1 * factor1 * factor1; //side * side * side
                    break;
                case "cuboid":
                    result = factor1 * factor2 * factor3; //length * width * height
                    break;
                case "cone":
                    result = 1/3 * factor1 * factor2; //(1/3) * base * height
                    break;
                case "sphere":
                    result = 4/3 * 3.14 * factor1 * factor1 * factor1; //(4/3) * PI * radius^3
                    break;
            }
        }
        return result;
    }
}

// perbaikan


interface Shape{ 
    double calculate();
}

class Rectangle implements Shape {
    private double width;
    private double height;

    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public double calculate() {
        return width * height;
    }

} // dst


// Pelanggaran terhadap DbC

public class MathCalculator {
    
    public double squareRoot(double number) {
        return Math.sqrt(number);
    }
    public double divide(double dividend, double divisor) {
        return dividend / divisor;
    }
}

// perbaikan

public class MathCalculator {
    
    public double squareRoot(double number) {
        if (number < 0) {
            throw new IllegalArgumentException("Number must be non-negative");
        }

        return Math.sqrt(number);
    }
    public double divide(double dividend, double divisor) {

        if (divisor == 0) {
            throw new IllegalArgumentException("Divisor cannot be zero");
        }

        return dividend / divisor;
    }
}

public class User {
    
    public void addEmail(String email) {
        
    }
    public void addFacebookAccountURL(String facebookAccountURL) {
        
    }
}

// perbaikan
public class User {

    private String email;
    private String facebookAccountUrl;

    public void addEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }

        this.email = email;
    }

    public void addFacebookAccountURL(String facebookAccountURL) {
        if (facebookAccountURL == null || facebookAccountURL.isBlank()) {
            throw new IllegalArgumentException("Facebook account URL cannot be empty");
        }

        if (!facebookAccountURL.startsWith("https://www.facebook.com/")) {
            throw new IllegalArgumentException("Invalid Facebook URL: " + facebookAccountURL);
        }

        this.facebookAccountUrl = facebookAccountURL;
    }

    public String getEmail() {
        return email;
    }

    public String getFacebookAccountUrl() {
        return facebookAccountUrl;
    }
}

// Law of Demeter_Car Engine

class Engine {
    public Piston getPiston() {
        return new Piston();
    }
}
 
class Piston {
    public void move() {
        System.out.println("Piston bergerak");
    }
}
 
class Car {
    private Engine engine = new Engine();
 
    public Engine getEngine() {
        return engine;
    }
}
 
public class Main {
    public static void main(String[] args) {
        Car car = new Car();
        // Melanggar LoD: kita “jalan-jalan” terlalu jauh ke dalam
        car.getEngine().getPiston().move();
    }
}

// perbaikan

class Engine {
    private Piston piston = new Piston();

    public void activate() {
        piston.move();
    }
}

class Piston {
    public void move() {
        System.out.println("Piston bergerak");
    }
}

class Car {
    private Engine engine = new Engine();

    // Car menyembunyikan struktur internal Engine + Piston
    public void startEngine() {
        engine.activate();
    }
}

public class Main {
    public static void main(String[] args) {
        Car car = new Car();
        car.startEngine();   // Tidak melanggar LoD
    }
}

