package AppData;

import java.time.LocalDate;
import AppData.ConsumptionRecord.ConsumptionType;

public class Goal {
    private ConsumptionType type;
    private double weeklyGoalLimit;
    private double monthlyGoalLimit;
    private double currentWeeklyProgress;
    private double currentMonthlyProgress;
    private LocalDate lastUpdated;

    public Goal(ConsumptionType type, double weeklyGoalLimit, double monthlyGoalLimit) {
        this.type = type;
        this.weeklyGoalLimit = weeklyGoalLimit;
        this.monthlyGoalLimit = monthlyGoalLimit;
        this.currentWeeklyProgress = 0;
        this.currentMonthlyProgress = 0;
        this.lastUpdated = LocalDate.now();
    }

    public void updateProgress(User user) {
        double weekSum = 0;
        double monthSum = 0;

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(7);
        LocalDate thirtyDaysAgo = today.minusDays(30);

        if (user != null && user.getHistory() != null) {
            for (ConsumptionRecord record : user.getHistory().getAllRecords()) {
                if (record.getType() == this.type) {
                    LocalDate d = record.getDate();

                    // WEEKLY range (inclusive)
                    if (!d.isBefore(sevenDaysAgo) && !d.isAfter(today)) {
                        weekSum += record.getAmount();
                    }

                    // MONTHLY range (inclusive)
                    if (!d.isBefore(thirtyDaysAgo) && !d.isAfter(today)) {
                        monthSum += record.getAmount();
                    }
                }
            }
        }

        this.currentWeeklyProgress = weekSum;
        this.currentMonthlyProgress = monthSum;
        this.lastUpdated = today;
    }

    public boolean checkGoal() {
        boolean weekSuccess = currentWeeklyProgress <= weeklyGoalLimit;
        boolean monthSuccess = currentMonthlyProgress <= monthlyGoalLimit;

        if (!weekSuccess) {
            System.out.println("⚠ You exceeded your WEEKLY " + type + " limit!");
            System.out.println("Used: " + String.format("%.2f", currentWeeklyProgress) + 
                             " / Limit: " + weeklyGoalLimit);
        }

        if (!monthSuccess) {
            System.out.println("⚠ You exceeded your MONTHLY " + type + " limit!");
            System.out.println("Used: " + String.format("%.2f", currentMonthlyProgress) + 
                             " / Limit: " + monthlyGoalLimit);
        }

        if (weekSuccess && monthSuccess) {
            System.out.println("🎉 Great job! You are within your " + type + " goals.");
        }

        return weekSuccess && monthSuccess;
    }

    // إصلاح دالة getType()
    public ConsumptionType getType() {
        return type; // إرجاع القيمة الفعلية
    }
    
    // Getters إضافية
    public double getWeeklyGoalLimit() {
        return weeklyGoalLimit;
    }
    
    public double getMonthlyGoalLimit() {
        return monthlyGoalLimit;
    }
    
    public double getCurrentWeeklyProgress() {
        return currentWeeklyProgress;
    }
    
    public double getCurrentMonthlyProgress() {
        return currentMonthlyProgress;
    }
    
    public LocalDate getLastUpdated() {
        return lastUpdated;
    }
    
    // حساب نسبة الإنجاز
    public double getWeeklyCompletionPercentage() {
        if (weeklyGoalLimit == 0) return 100;
        return Math.min(100, (currentWeeklyProgress / weeklyGoalLimit) * 100);
    }
    
    public double getMonthlyCompletionPercentage() {
        if (monthlyGoalLimit == 0) return 100;
        return Math.min(100, (currentMonthlyProgress / monthlyGoalLimit) * 100);
    }
    
    // CSV Export Support
    public String toCSV() {
        return String.format("%s,%.2f,%.2f,%.2f,%.2f,%.1f%%,%.1f%%,%s",
            type.toString(),
            weeklyGoalLimit,
            monthlyGoalLimit,
            currentWeeklyProgress,
            currentMonthlyProgress,
            getWeeklyCompletionPercentage(),
            getMonthlyCompletionPercentage(),
            lastUpdated.toString()
        );
    }
    
    public static String getCSVHeader() {
        return "Type,Weekly Goal,Monthly Goal,Current Weekly,Current Monthly,Weekly %,Monthly %,Last Updated";
    }

    @Override
    public String toString() {
        return "Goal {" +
                "Type=" + type +
                ", Weekly: " + String.format("%.2f", currentWeeklyProgress) + 
                "/" + weeklyGoalLimit + " (" + String.format("%.1f", getWeeklyCompletionPercentage()) + "%)" +
                ", Monthly: " + String.format("%.2f", currentMonthlyProgress) + 
                "/" + monthlyGoalLimit + " (" + String.format("%.1f", getMonthlyCompletionPercentage()) + "%)" +
                '}';
    }
}