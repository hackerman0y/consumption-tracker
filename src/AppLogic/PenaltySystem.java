package AppLogic;

import AppData.User;
import AppData.ConsumptionRecord;
import java.time.LocalDate;
import java.util.List;

/**
 * PenaltySystem analyzes user consumption and flags high/low usage.
 * It works in conjunction with RewardSystem to provide balanced feedback.
 */
public class PenaltySystem {
    
    // Default limits - can be customized per user
    private double defaultWaterHighLimit = 150.0;   // liters per person per day
    private double defaultWaterLowLimit = 60.0;     // liters per person per day
    private double defaultEnergyHighLimit = 10.0;   // kWh per person per day
    private double defaultEnergyLowLimit = 3.0;     // kWh per person per day
    
    /**
     * Analyzes today's consumption records and flags high/low usage.
     * This method should be called after adding a new consumption record.
     * 
     * @param user the user whose consumption to analyze
     */
    public void analyzeConsumption(User user) {
        if (user == null) {
            System.out.println("⚠️ Cannot analyze consumption: user is null");
            return;
        }
        
        int members = user.getFamilyMembers();
        if (members <= 0) {
            System.out.println("⚠️ Invalid family members count: " + members);
            members = 1; // Fallback to prevent division by zero
        }
        
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        if (records.isEmpty()) {
            System.out.println("ℹ️ No consumption records to analyze");
            return;
        }
        
        LocalDate today = LocalDate.now();
        boolean foundTodayRecord = false;
        
        // Use user's custom goals if available, otherwise use defaults
        double waterHighLimit = user.getDailyWaterGoal();
        double waterLowLimit = waterHighLimit * 0.4; // 40% of goal is considered low
        
        double energyHighLimit = user.getDailyEnergyGoal();
        double energyLowLimit = energyHighLimit * 0.3; // 30% of goal is considered low
        
        System.out.println("\n🔍 Analyzing consumption for " + user.getName() + "...");
        System.out.println("Water limits: High > " + waterHighLimit + "L, Low < " + waterLowLimit + "L");
        System.out.println("Energy limits: High > " + energyHighLimit + "kWh, Low < " + energyLowLimit + "kWh");
        
        for (ConsumptionRecord record : records) {
            // Only analyze today's records
            if (!record.getDate().equals(today)) {
                continue;
            }
            
            foundTodayRecord = true;
            double perPerson = record.getAmount() / members;
            
            // Reset flags
            record.setHighUsage(false);
            record.setLowUsage(false);
            
            if (record.getType() == ConsumptionRecord.ConsumptionType.WATER) {
                if (perPerson > waterHighLimit) {
                    record.setHighUsage(true);
                    System.out.println("💧 Water usage HIGH: " + 
                            String.format("%.1f", perPerson) + "L/person (Limit: " + waterHighLimit + "L)");
                } else if (perPerson < waterLowLimit) {
                    record.setLowUsage(true);
                    System.out.println("💧 Water usage LOW: " + 
                            String.format("%.1f", perPerson) + "L/person (Good job!)");
                } else {
                    System.out.println("💧 Water usage NORMAL: " + 
                            String.format("%.1f", perPerson) + "L/person");
                }
                
            } else if (record.getType() == ConsumptionRecord.ConsumptionType.ENERGY) {
                if (perPerson > energyHighLimit) {
                    record.setHighUsage(true);
                    System.out.println("⚡ Energy usage HIGH: " + 
                            String.format("%.1f", perPerson) + "kWh/person (Limit: " + energyHighLimit + "kWh)");
                } else if (perPerson < energyLowLimit) {
                    record.setLowUsage(true);
                    System.out.println("⚡ Energy usage LOW: " + 
                            String.format("%.1f", perPerson) + "kWh/person (Good job!)");
                } else {
                    System.out.println("⚡ Energy usage NORMAL: " + 
                            String.format("%.1f", perPerson) + "kWh/person");
                }
            }
        }
        
        if (!foundTodayRecord) {
            System.out.println("ℹ️ No consumption records for today");
        }
    }
    
    /**
     * Notifies the user about their consumption patterns.
     * Shows warnings for high usage and praise for low usage.
     * 
     * @param user the user to notify
     */
    public void notifyUser(User user) {
        if (user == null) {
            return;
        }
        
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        LocalDate today = LocalDate.now();
        
        boolean hasHighUsage = false;
        boolean hasLowUsage = false;
        boolean hasTodayRecord = false;
        
        System.out.println("\n📢 Consumption Notification for " + user.getName() + ":");
        
        for (ConsumptionRecord record : records) {
            // Only show notifications for today's records
            if (!record.getDate().equals(today)) {
                continue;
            }
            
            hasTodayRecord = true;
            
            if (record.isHighUsage()) {
                hasHighUsage = true;
                String resource = (record.getType() == ConsumptionRecord.ConsumptionType.WATER) ? "water" : "energy";
                System.out.println("   ⚠️  HIGH " + resource.toUpperCase() + 
                                 " USAGE detected today!");
                System.out.println("      Amount: " + String.format("%.1f", record.getAmount()));
                
                // Provide specific tips based on resource type
                if (record.getType() == ConsumptionRecord.ConsumptionType.WATER) {
                    System.out.println("      💡 Tip: Check for leaks, take shorter showers");
                } else {
                    System.out.println("      💡 Tip: Turn off unused lights and appliances");
                }
            }
            
            if (record.isLowUsage()) {
                hasLowUsage = true;
                String resource = (record.getType() == ConsumptionRecord.ConsumptionType.WATER) ? "water" : "energy";
                System.out.println("   ✅  Excellent! LOW " + resource.toUpperCase() + 
                                 " consumption today!");
                System.out.println("      Keep up the good work!");
            }
        }
        
        if (!hasTodayRecord) {
            System.out.println("   📝 No consumption recorded today. Add a record to get feedback!");
        } else if (!hasHighUsage && !hasLowUsage) {
            System.out.println("   👍 All consumption within normal ranges today.");
        }
        
        // Weekly summary (optional - can be expanded)
        provideWeeklySummary(user);
    }
    
    /**
     * Provides a brief weekly consumption summary.
     * 
     * @param user the user to analyze
     */
    private void provideWeeklySummary(User user) {
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        if (records.size() < 2) {
            return; // Not enough data for weekly summary
        }
        
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        
        double weeklyWater = 0;
        double weeklyEnergy = 0;
        int waterDays = 0;
        int energyDays = 0;
        
        for (ConsumptionRecord record : records) {
            if (!record.getDate().isBefore(weekAgo) && !record.getDate().isAfter(today)) {
                if (record.getType() == ConsumptionRecord.ConsumptionType.WATER) {
                    weeklyWater += record.getAmount();
                    waterDays++;
                } else {
                    weeklyEnergy += record.getAmount();
                    energyDays++;
                }
            }
        }
        
        if (waterDays > 0 || energyDays > 0) {
            System.out.println("\n   📊 WEEKLY SUMMARY (Last 7 days):");
            
            if (waterDays > 0) {
                double avgWaterPerPerson = weeklyWater / waterDays / user.getFamilyMembers();
                System.out.println("      💧 Average water: " + 
                        String.format("%.1f", avgWaterPerPerson) + "L/person/day");
            }
            
            if (energyDays > 0) {
                double avgEnergyPerPerson = weeklyEnergy / energyDays / user.getFamilyMembers();
                System.out.println("      ⚡ Average energy: " + 
                        String.format("%.1f", avgEnergyPerPerson) + "kWh/person/day");
            }
        }
    }
    
    /**
     * Checks if user has any high usage records today.
     * Useful for other systems that need to react to high consumption.
     * 
     * @param user the user to check
     * @return true if any high usage detected today
     */
    public boolean hasHighUsageToday(User user) {
        if (user == null) return false;
        
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        LocalDate today = LocalDate.now();
        
        for (ConsumptionRecord record : records) {
            if (record.getDate().equals(today) && record.isHighUsage()) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Gets the count of high usage days in the last week.
     * 
     * @param user the user to analyze
     * @return number of high usage days (0-7)
     */
    public int getHighUsageDaysThisWeek(User user) {
        if (user == null) return 0;
        
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        
        int highUsageDays = 0;
        boolean[] dayHasHighUsage = new boolean[7];
        
        for (ConsumptionRecord record : records) {
            if (!record.getDate().isBefore(weekAgo) && !record.getDate().isBefore(today.minusDays(6))) {
                if (record.isHighUsage()) {
                    int daysAgo = (int) record.getDate().until(today).getDays();
                    if (daysAgo >= 0 && daysAgo < 7) {
                        dayHasHighUsage[daysAgo] = true;
                    }
                }
            }
        }
        
        for (boolean hasHigh : dayHasHighUsage) {
            if (hasHigh) highUsageDays++;
        }
        
        return highUsageDays;
    }
    
    // Getters and setters for custom limits (optional)
    public double getDefaultWaterHighLimit() {
        return defaultWaterHighLimit;
    }
    
    public void setDefaultWaterHighLimit(double limit) {
        if (limit > 0) {
            this.defaultWaterHighLimit = limit;
        }
    }
    
    public double getDefaultWaterLowLimit() {
        return defaultWaterLowLimit;
    }
    
    public void setDefaultWaterLowLimit(double limit) {
        if (limit > 0 && limit < defaultWaterHighLimit) {
            this.defaultWaterLowLimit = limit;
        }
    }
    
    public double getDefaultEnergyHighLimit() {
        return defaultEnergyHighLimit;
    }
    
    public void setDefaultEnergyHighLimit(double limit) {
        if (limit > 0) {
            this.defaultEnergyHighLimit = limit;
        }
    }
    
    public double getDefaultEnergyLowLimit() {
        return defaultEnergyLowLimit;
    }
    
    public void setDefaultEnergyLowLimit(double limit) {
        if (limit > 0 && limit < defaultEnergyHighLimit) {
            this.defaultEnergyLowLimit = limit;
        }
    }
}