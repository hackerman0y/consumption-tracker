package AppData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Smartanalyzer {
    
    // تم إصلاح المقارنات
    public List<String> generateGoalFeedback(User user) {
        List<String> feedback = new ArrayList<>();
        
        if (user == null) {
            feedback.add("No user data available.");
            return feedback;
        }
        
        History history = user.getHistory();
        int members = user.getFamilyMembers();
        
        if (members <= 0) {
            feedback.add("Please set a valid number of family members.");
            return feedback;
        }
        
        LocalDate today = LocalDate.now();
        
        // حساب المتوسط للشخص الواحد خلال الأسبوع الماضي
        double waterAvg = history.getAveragePerPerson(
            ConsumptionRecord.ConsumptionType.WATER, 
            members, 
            today.minusDays(6), 
            today
        );
        
        double energyAvg = history.getAveragePerPerson(
            ConsumptionRecord.ConsumptionType.ENERGY, 
            members, 
            today.minusDays(6), 
            today
        );
        
        feedback.add("===== Weekly Feedback =====");
        
        // إصلاح: استخدام getDailyWaterGoal() فقط للماء
        if (waterAvg > user.getDailyWaterGoal()) {
            feedback.add("💧 Water usage high: " + 
                String.format("%.1f", waterAvg) + 
                "L/person/day (Goal: " + user.getDailyWaterGoal() + "L). Try reducing shower time!"
            );
        } else if (waterAvg <= user.getDailyWaterGoal() * 0.6) {
            feedback.add("💧 Water usage excellent: " + 
                String.format("%.1f", waterAvg) + 
                "L/person/day (Goal: " + user.getDailyWaterGoal() + "L). Keep it up!"
            );
        } else {
            feedback.add("💧 Water usage good: " + 
                String.format("%.1f", waterAvg) + 
                "L/person/day (Goal: " + user.getDailyWaterGoal() + "L)."
            );
        }
        
        // إصلاح: استخدام getDailyEnergyGoal() فقط للطاقة
        if (energyAvg > user.getDailyEnergyGoal()) {
            feedback.add("⚡ Energy usage high: " + 
                String.format("%.1f", energyAvg) + 
                "kWh/person/day (Goal: " + user.getDailyEnergyGoal() + "kWh). Turn off unused devices!"
            );
        } else if (energyAvg <= user.getDailyEnergyGoal() * 0.6) {
            feedback.add("⚡ Energy usage excellent: " + 
                String.format("%.1f", energyAvg) + 
                "kWh/person/day (Goal: " + user.getDailyEnergyGoal() + "kWh). Well done!"
            );
        } else {
            feedback.add("⚡ Energy usage good: " + 
                String.format("%.1f", energyAvg) + 
                "kWh/person/day (Goal: " + user.getDailyEnergyGoal() + "kWh)."
            );
        }
        
        return feedback;
    }
    
    // إضافة طريقة جديدة للتحليل المتقدم
    public List<String> generateDetailedAnalysis(User user) {
        List<String> analysis = new ArrayList<>();
        
        analysis.add("===== Detailed Analysis =====");
        analysis.addAll(generateGoalFeedback(user));
        
        // تحليل التوجهات
        analysis.addAll(analyzeTrends(user));
        
        // نصائح مخصصة
        analysis.addAll(generateCustomTips(user));
        
        return analysis;
    }
    
    // تحليل التوجهات
    private List<String> analyzeTrends(User user) {
        List<String> trends = new ArrayList<>();
        History history = user.getHistory();
        LocalDate today = LocalDate.now();
        
        // تحليل الأسبوع الحالي مقابل الأسبوع الماضي
        double currentWeekWater = history.getTotalConsumption(
            ConsumptionRecord.ConsumptionType.WATER,
            today.minusDays(6),
            today
        );
        
        double previousWeekWater = history.getTotalConsumption(
            ConsumptionRecord.ConsumptionType.WATER,
            today.minusDays(13),
            today.minusDays(7)
        );
        
        double currentWeekEnergy = history.getTotalConsumption(
            ConsumptionRecord.ConsumptionType.ENERGY,
            today.minusDays(6),
            today
        );
        
        double previousWeekEnergy = history.getTotalConsumption(
            ConsumptionRecord.ConsumptionType.ENERGY,
            today.minusDays(13),
            today.minusDays(7)
        );
        
        trends.add("\n===== Trend Analysis =====");
        
        if (previousWeekWater > 0) {
            double waterChange = ((currentWeekWater - previousWeekWater) / previousWeekWater) * 100;
            if (waterChange > 10) {
                trends.add("📈 Water usage increased by " + String.format("%.1f", waterChange) + "% compared to last week.");
            } else if (waterChange < -10) {
                trends.add("📉 Water usage decreased by " + String.format("%.1f", Math.abs(waterChange)) + "% compared to last week. Great!");
            } else {
                trends.add("📊 Water usage is stable compared to last week.");
            }
        }
        
        if (previousWeekEnergy > 0) {
            double energyChange = ((currentWeekEnergy - previousWeekEnergy) / previousWeekEnergy) * 100;
            if (energyChange > 10) {
                trends.add("📈 Energy usage increased by " + String.format("%.1f", energyChange) + "% compared to last week.");
            } else if (energyChange < -10) {
                trends.add("📉 Energy usage decreased by " + String.format("%.1f", Math.abs(energyChange)) + "% compared to last week. Excellent!");
            } else {
                trends.add("📊 Energy usage is stable compared to last week.");
            }
        }
        
        return trends;
    }
    
    // توليد نصائح مخصصة
    private List<String> generateCustomTips(User user) {
        List<String> tips = new ArrayList<>();
        History history = user.getHistory();
        LocalDate today = LocalDate.now();
        
        double weeklyWater = history.getTotalConsumption(
            ConsumptionRecord.ConsumptionType.WATER,
            today.minusDays(6),
            today
        );
        
        double weeklyEnergy = history.getTotalConsumption(
            ConsumptionRecord.ConsumptionType.ENERGY,
            today.minusDays(6),
            today
        );
        
        double avgDailyWater = weeklyWater / 7 / user.getFamilyMembers();
        double avgDailyEnergy = weeklyEnergy / 7 / user.getFamilyMembers();
        
        tips.add("\n===== Customized Tips =====");
        
        if (avgDailyWater > user.getDailyWaterGoal()) {
            tips.add("💡 Water Saving Tips:");
            tips.add("   • Take 5-minute showers instead of baths");
            tips.add("   • Fix dripping faucets immediately");
            tips.add("   • Use a broom instead of hose to clean outdoor areas");
            tips.add("   • Collect rainwater for gardening");
        }
        
        if (avgDailyEnergy > user.getDailyEnergyGoal()) {
            tips.add("💡 Energy Saving Tips:");
            tips.add("   • Turn off lights when leaving rooms");
            tips.add("   • Unplug chargers when not in use");
            tips.add("   • Use LED bulbs instead of incandescent");
            tips.add("   • Set AC temperature to 24°C");
        }
        
        if (avgDailyWater <= user.getDailyWaterGoal() * 0.8 && 
            avgDailyEnergy <= user.getDailyEnergyGoal() * 0.8) {
            tips.add("🌟 You're doing excellent! Consider:");
            tips.add("   • Sharing your tips with friends");
            tips.add("   • Joining eco-communities");
            tips.add("   • Setting more ambitious goals");
        }
        
        return tips;
    }
    
    // تحليل فعالية الأهداف
    public String analyzeGoalEffectiveness(User user) {
        History history = user.getHistory();
        LocalDate today = LocalDate.now();
        int members = user.getFamilyMembers();
        
        // حساب نسبة تحقيق الأهداف
        int waterGoalDays = 0;
        int energyGoalDays = 0;
        int totalDays = 0;
        
        LocalDate startDate = today.minusDays(29); // آخر 30 يوم
        for (int i = 0; i < 30; i++) {
            LocalDate date = startDate.plusDays(i);
            if (date.isAfter(today)) break;
            
            List<ConsumptionRecord> dayRecords = new ArrayList<>();
            for (ConsumptionRecord record : history.getAllRecords()) {
                if (record.getDate().equals(date)) {
                    dayRecords.add(record);
                }
            }
            
            if (!dayRecords.isEmpty()) {
                totalDays++;
                double dayWater = 0;
                double dayEnergy = 0;
                
                for (ConsumptionRecord record : dayRecords) {
                    if (record.getType() == ConsumptionRecord.ConsumptionType.WATER) {
                        dayWater += record.getAmount();
                    } else {
                        dayEnergy += record.getAmount();
                    }
                }
                
                if (dayWater > 0 && (dayWater / members) <= user.getDailyWaterGoal()) {
                    waterGoalDays++;
                }
                
                if (dayEnergy > 0 && (dayEnergy / members) <= user.getDailyEnergyGoal()) {
                    energyGoalDays++;
                }
            }
        }
        
        if (totalDays == 0) {
            return "Not enough data to analyze goal effectiveness.";
        }
        
        double waterGoalRate = (waterGoalDays * 100.0) / totalDays;
        double energyGoalRate = (energyGoalDays * 100.0) / totalDays;
        
        StringBuilder analysis = new StringBuilder();
        analysis.append("\n===== Goal Effectiveness Analysis =====\n");
        analysis.append("Period: Last ").append(totalDays).append(" days\n");
        analysis.append("Water goal achieved: ").append(String.format("%.1f", waterGoalRate)).append("% of days\n");
        analysis.append("Energy goal achieved: ").append(String.format("%.1f", energyGoalRate)).append("% of days\n");
        
        if (waterGoalRate >= 80 && energyGoalRate >= 80) {
            analysis.append("🌟 Excellent! You're consistently meeting your goals!");
        } else if (waterGoalRate >= 60 && energyGoalRate >= 60) {
            analysis.append("👍 Good job! You're on the right track.");
        } else {
            analysis.append("💡 There's room for improvement. Try to be more consistent.");
        }
        
        return analysis.toString();
    }
}