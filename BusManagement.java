package busmanagement;

import java.util.Scanner;

// مجموعة ثوابت للوجهات
enum Destination {
    SANAA("صنعاء", 20000),
    TAIZ("تعز", 22000),
    ADEN("عدن", 15000),
    MUKALLA("المكلا", 10000),
    UNKNOWN("غير معروفة", 1500);

    private final String arabicName;
    private final double distancePrice;

    Destination(String arabicName, double distancePrice) {
        this.arabicName = arabicName;
        this.distancePrice = distancePrice;
    }

    public String getArabicName() {
        return arabicName;
    }

    public double getDistancePrice() {
        return distancePrice;
    }

    public static Destination fromChoice(int choice) {
        switch (choice) {
            case 1: return SANAA;
            case 2: return TAIZ;
            case 3: return ADEN;
            case 4: return MUKALLA;
            default: return UNKNOWN;
        }
    }
}

// مجموعة ثوابت لأوقات الرحلة
enum TimeSlot {
    MORNING("الصباح"),
    NOON("الظهر"),
    NIGHT("الليل");

    private final String arabicName;

    TimeSlot(String arabicName) {
        this.arabicName = arabicName;
    }

    public String getArabicName() {
        return arabicName;
    }
}

// الصنف الأساسي المجرد
abstract class Vehicle {
    private String type;
    private double basePrice;

    public Vehicle(String type, double basePrice) {
        this.type = type;
        this.basePrice = basePrice;
    }

    public String getType() {
        return type;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public abstract double calculatePrice(Destination destination);
}

// صنف الباص مع نسبة زيادة مرنة
class Bus extends Vehicle {
    private double surchargePercentage;

    public Bus(String type, double basePrice, double surchargePercentage) {
        super(type, basePrice);
        this.surchargePercentage = surchargePercentage;
    }

    @Override
    public double calculatePrice(Destination destination) {
        double baseTotal = getBasePrice() + destination.getDistancePrice();
        return baseTotal * (1 + surchargePercentage / 100);
    }
}

// نظام الحجز المنفصل
class BookingSystem {
    private Scanner scanner;

    public BookingSystem() {
        this.scanner = new Scanner(System.in);
    }

    public void startBooking() {
        try {
            System.out.println("===== نظام الحجز =====\n");
            
            Destination destination = selectDestination();
            if (destination == Destination.UNKNOWN) {
                System.out.println("❌ وجهة غير صالحة.");
                return;
            }

            Bus bus = selectBus();
            if (bus == null) {
                System.out.println("❌ اختيار باص غير صالح.");
                return;
            }

            TimeSlot timeSlot = selectTimeSlot();
            double finalPrice = bus.calculatePrice(destination);
            
            displaySummary(destination, bus, timeSlot, finalPrice);
            
            // إضافة سطر فارغ لاستهلاك أي بقايا
            scanner.nextLine(); // <--- هذا السطر مهم جداً
            
            if (confirmBooking()) {
                processBooking();
            } else {
                cancelBooking();
            }

        } finally {
            scanner.close();
        }
    }

    private Destination selectDestination() {
        System.out.println("اختر الوجهة:");
        System.out.println("1) صنعاء");
        System.out.println("2) تعز");
        System.out.println("3) عدن");
        System.out.println("4) المكلا");
        
        int choice = getIntInput("الرقم: ", 1, 4);
        return Destination.fromChoice(choice);
    }

    private Bus selectBus() {
        System.out.println("\nاختر نوع الباص:");
        System.out.println("1) باص قبة");
        System.out.println("2) باص بلكة");
        System.out.println("3) باص نوها");
        System.out.println("4) باص فهد");
        
        int choice = getIntInput("الرقم: ", 1, 4);
        
        // إنشاء الباص المناسب مباشرة
        switch (choice) {
            case 1:
                return new Bus("باص قبة", 500, 10);
            case 2:
                return new Bus("باص بلكة", 300, 5);
            case 3:
                return new Bus("باص نوها", 350, 8);
            case 4:
                return new Bus("باص فهد", 400, 7);
            default:
                return null;
        }
    }

    private TimeSlot selectTimeSlot() {
        System.out.println("\nاختر موعد الرحلة:");
        System.out.println("1) الصباح");
        System.out.println("2) الظهر");
        System.out.println("3) الليل");
        
        int choice = getIntInput("الرقم: ", 1, 3);
        return TimeSlot.values()[choice - 1];
    }

    private void displaySummary(Destination destination, Bus bus, 
                               TimeSlot timeSlot, double price) {
        System.out.println("\n====================================");
        System.out.println("ملخص الحجز:");
        System.out.println("الوجهة: " + destination.getArabicName());
        System.out.println("نوع الباص: " + bus.getType());
        System.out.println("موعد الرحلة: " + timeSlot.getArabicName());
        System.out.println("السعر النهائي: " + String.format("%.2f", price) + " ريال");
        System.out.println("====================================");
    }

    private boolean confirmBooking() {
        while (true) {
            System.out.print("\nهل أنت موافق على السعر؟ (نعم/لا): ");
            String response = scanner.nextLine().trim();
            
            // التحقق من الإدخال الفارغ
            if (response.isEmpty()) {
                System.out.println("❌ يرجى إدخال إجابة (نعم أو لا).");
                continue;
            }
            
            // التحقق من الإجابة الصحيحة
            if (response.equalsIgnoreCase("نعم") || response.equalsIgnoreCase("yes")) {
                return true;
            } else if (response.equalsIgnoreCase("لا") || response.equalsIgnoreCase("no")) {
                return false;
            } else {
                System.out.println("❌ إجابة غير صحيحة. يرجى إدخال 'نعم' أو 'لا' فقط.");
            }
        }
    }

    private void processBooking() {
        System.out.println("✅ تم تأكيد الحجز بنجاح!");
        System.out.println("🚌 رحلة سعيدة!");
    }

    private void cancelBooking() {
        System.out.println("❌ تم إلغاء الحجز.");
    }

    private int getIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("يرجى إدخال رقم بين " + min + " و " + max);
            } catch (NumberFormatException e) {
                System.out.println("❌ يرجى إدخال رقم صحيح.");
            }
        }
    }
}

// الصنف الرئيسي
 class BusSystem {
    public static void main(String[] args) {
        new BookingSystem().startBooking();
    }
}

