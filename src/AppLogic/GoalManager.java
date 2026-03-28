package AppLogic;

import AppData.User;
import AppData.Goal;
import AppData.ConsumptionRecord.ConsumptionType;
import java.util.ArrayList;
import java.util.List;

public class GoalManager {
    private List<Goal> userGoals;
    
    public GoalManager() {
        userGoals = new ArrayList<>();
    }
    
    public void initializeDefaultGoals(User user) {
        // أهداف افتراضية بناءً على حجم الأسرة
        int members = user.getFamilyMembers();
        
        // أهداف أسبوعية وشهرية للماء
        double weeklyWaterGoal = members * 150 * 7;  // 150 لتر/فرد/يوم
        double monthlyWaterGoal = members * 150 * 30;
        
        // أهداف أسبوعية وشهرية للطاقة
        double weeklyEnergyGoal = members * 10 * 7;   // 10 ك.و.س/فرد/يوم
        double monthlyEnergyGoal = members * 10 * 30;
        
        userGoals.add(new Goal(ConsumptionType.WATER, weeklyWaterGoal, monthlyWaterGoal));
        userGoals.add(new Goal(ConsumptionType.ENERGY, weeklyEnergyGoal, monthlyEnergyGoal));
    }
    
    public void checkAllGoals(User user) {
        System.out.println("\n🎯 Checking Goals:");
        for (Goal goal : userGoals) {
            goal.updateProgress(user);
            goal.checkGoal();
        }
    }
    
    public List<Goal> getGoals() {
        return userGoals;
    }
    
    // CSV Export Support
    public String exportGoalsToCSV(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append("Goal Analysis Report\n");
        sb.append("Generated on: ").append(java.time.LocalDate.now()).append("\n");
        sb.append("User: ").append(user.getName()).append("\n");
        sb.append("Family Members: ").append(user.getFamilyMembers()).append("\n\n");
        
        sb.append(Goal.getCSVHeader()).append("\n");
        for (Goal goal : userGoals) {
            goal.updateProgress(user);
            sb.append(goal.toCSV()).append("\n");
        }
        
        // إضافة ملخص
        sb.append("\nGoal Summary:\n");
        for (Goal goal : userGoals) {
            sb.append(String.format("%s: Weekly %.1f%%, Monthly %.1f%%\n",
                goal.getType(),
                goal.getWeeklyCompletionPercentage(),
                goal.getMonthlyCompletionPercentage()
            ));
        }
        
        return sb.toString();
    }
    
    // تصدير الأهداف إلى ملف
    public void exportGoalsToFile(User user, String filename) {
        try (java.io.FileWriter writer = new java.io.FileWriter(filename)) {
            writer.write(exportGoalsToCSV(user));
            System.out.println("✅ Goals exported to: " + filename);
        } catch (java.io.IOException e) {
            System.out.println("❌ Error exporting goals: " + e.getMessage());
        }
    }
}