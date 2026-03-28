package AppData;

import java.io.Serializable;
import java.time.LocalDate;

public class ConsumptionRecord implements Serializable {  // ⭐
    private static final long serialVersionUID = 1L;  // ⭐
    
    public enum ConsumptionType implements Serializable {  // ⭐ حتى الـenum!
        WATER, ENERGY
    }
    
    public enum UserLevel implements Serializable {  // ⭐
        LOW_USAGE, MODERATE_LOW, NORMAL, MODERATE_HIGH, HIGH_USAGE, UNKNOWN
    }
    
    
    private LocalDate date;
    private double amount;             // القيمة الرقمية المحسوبة أو المدخلة
    private ConsumptionType type;
    private UserLevel userLevelInput;  // المستوى الوصفي الذي اختاره المستخدم
    private boolean highUsage;
    private boolean lowUsage;

    // المُنشئ 1: للإدخال بالكمية المحددة (Amount)
    public ConsumptionRecord(ConsumptionType type, double amount, LocalDate date) {
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.userLevelInput = UserLevel.UNKNOWN; 
        this.highUsage = false;
        this.lowUsage = false;
    }
    
    // المُنشئ 2: للإدخال بالمستوى الوصفي (UserLevel)
    public ConsumptionRecord(ConsumptionType type, UserLevel level, LocalDate date) {
        this.type = type;
        this.date = date;
        this.userLevelInput = level; 
        this.amount = 0;             
        this.highUsage = false;
        this.lowUsage = false;
    }
    
    // Getters
    public LocalDate getDate() { return date; }
    public double getAmount() { return amount; }
    public ConsumptionType getType() { return type; }
    public UserLevel getUserLevelInput() { return userLevelInput; }
    public boolean isHighUsage() { return highUsage; }
    public boolean isLowUsage() { return lowUsage; }
    
    // Setters
    public void setHighUsage(boolean highUsage) { this.highUsage = highUsage; }
    public void setLowUsage(boolean lowUsage) { this.lowUsage = lowUsage; }
    
    // دالة ترجمة المستوى الوصفي إلى كمية رقمية (Amount)
    public void calculateAmountFromUserLevel(int familyMembers) {
        if (userLevelInput == UserLevel.UNKNOWN || familyMembers <= 0) {
            if (familyMembers <= 0) familyMembers = 1;
            return;
        }
        
        double baseTarget = (type == ConsumptionType.WATER) ? 100.0 : 6.0;
        double multiplier;

        switch (userLevelInput) {
            case LOW_USAGE: multiplier = 0.5; break;
            case MODERATE_LOW: multiplier = 0.8; break;
            case NORMAL: multiplier = 1.0; break;
            case MODERATE_HIGH: multiplier = 1.3; break;
            case HIGH_USAGE: multiplier = 1.8; break;
            default: multiplier = 1.0;
        }
        
        this.amount = (baseTarget * multiplier) * familyMembers;
        determineUsageLevel(familyMembers);
    }
    
    // دالة تحديد ما إذا كان الاستهلاك عالياً أو منخفضاً بناءً على الكمية (Amount)
    public void determineUsageLevel(int familyMembers) {
        if (familyMembers <= 0) familyMembers = 1;
        double perPerson = amount / familyMembers;
        
        if (type == ConsumptionType.WATER) {
            highUsage = perPerson > 150;
            lowUsage = perPerson < 60;
        } else { // ENERGY
            highUsage = perPerson > 10;
            lowUsage = perPerson < 3;
        }
    }
    public void setUserLevelInput(UserLevel userLevelInput) {
        this.userLevelInput = userLevelInput;
    }
    
    // CSV Export Support
    public String toCSV() {
        String levelStatus = userLevelInput != UserLevel.UNKNOWN ? 
            userLevelInput.toString() : (highUsage ? "HIGH" : (lowUsage ? "LOW" : "NORMAL"));
            
        return String.format("%s,%s,%.2f,%s,%s,%s",
            date.toString(),
            type.toString(),
            amount,
            userLevelInput.toString(),
            levelStatus,
            highUsage ? "Yes" : "No"
        );
    }

    public static String getCSVHeader() {
         return "Date,Type,Amount,UserLevelInput,UsageLevel,IsHighUsage";
    }

    public String toDetailedCSV(int familyMembers) {
        double perPerson = familyMembers > 0 ? amount / familyMembers : amount;
        return String.format("%s,%s,%.2f,%.2f,%s,%s,%s",
            date.toString(),
            type.toString(),
            amount,
            perPerson,
            userLevelInput.toString(),
            highUsage ? "Yes" : "No",
            lowUsage ? "Yes" : "No"
        );
    }

    public static String getDetailedCSVHeader() {
         return "Date,Type,Amount,PerPerson,UserLevelInput,IsHighUsage,IsLowUsage";
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %.2f (Input:%s, High:%s, Low:%s)", 
                           date, type, amount, userLevelInput, highUsage, lowUsage);
    }
}