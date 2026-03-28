package AppLogic;

import AppData.User;
import AppData.ConsumptionRecord;
import AppData.ConsumptionRecord.ConsumptionType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

/**
 * RewardSystem handles all point calculations and badge awards.
 * Integrates with PenaltySystem for balanced feedback.
 */
public class RewardSystem {
    
    // Point values
    private static final int BASE_POINTS = 10;
    private static final int LOW_USAGE_BONUS = 20;
    private static final int CONSISTENCY_BONUS = 15;
    private static final int WEEKLY_STREAK_BONUS = 50;
    private static final int GOAL_ACHIEVEMENT_BONUS = 30;
    private static final int BADGE_BONUS = 25;
    private static final int HIGH_USAGE_PENALTY = 15;
    
    // Badge names
    public static final String BADGE_FIRST_RECORD = "First Steps";
    public static final String BADGE_CONSISTENT_LOGGER = "Consistent Logger";
    public static final String BADGE_WATER_SAVER = "Water Guardian";
    public static final String BADGE_ENERGY_SAVER = "Energy Master";
    public static final String BADGE_WEEKLY_CHAMPION = "Weekly Champion";
    public static final String BADGE_MONTHLY_MASTER = "Monthly Master";
    public static final String BADGE_ECO_WARRIOR = "Eco Warrior";
    public static final String BADGE_STREAK_KEEPER = "Streak Keeper";
    public static final String BADGE_SHOPPER = "Smart Shopper";
    public static final String BADGE_ECO_CHAMPION = "Eco Champion";
    public static final String BADGE_RESOURCE_GURU = "Resource Guru";
    
    // Tracking variables
    private Set<String> awardedBadgesToday;
    
    public RewardSystem() {
        awardedBadgesToday = new HashSet<>();
    }
    
    /**
     * Main method to award points for a new consumption record.
     */
    public void awardForRecord(User user, ConsumptionRecord record) {
    	
        if (user == null || record == null) return;
        
        System.out.println("\n💰 REWARD CALCULATION for " + user.getName());
        
        int totalPoints = 0;
        
        // 1. Base points for logging
        totalPoints += awardBasePoints();
        
        // 2. Efficiency & Goal bonus (مدمج الآن)
        totalPoints += awardEfficiencyBonus(user, record);
        
        // 3. Consistency bonus
        totalPoints += awardConsistencyBonus(user);
        
        // 4. Apply all positive points
        if (totalPoints > 0) {
            user.addPoints(totalPoints);
            System.out.println("🎯 POINTS ADDED: " + totalPoints + " points");
        }
        
        // 5. Penalty for high usage (إذا كان عالياً)
        if (record.isHighUsage()) {
            double perPerson = record.getAmount() / user.getFamilyMembers();
            applyPenalty(user, record, perPerson);
        }
        
        System.out.println("📊 New total: " + user.getPoints() + " points");
        
        // 6. Badges
        checkAndAwardBadges(user, record);
    
        
        System.out.println("-".repeat(40));
        
        // Reset daily tracking at midnight
        checkAndResetDailyTracking();
    }

    
    /**
     * Awards base points for logging any consumption.
     */
    private int awardBasePoints() {
        System.out.println("📝 +" + BASE_POINTS + " points for logging consumption");
        return BASE_POINTS;
    }
    
    // -----------------------------------------------------------------------
    // دوال المكافأة والعقوبة الرئيسية
    // -----------------------------------------------------------------------
    
    /**
     * Awards bonus points based on usage efficiency.
     */
    private int awardEfficiencyBonus(User user, ConsumptionRecord record) {
        int bonus = 0;
        int members = Math.max(user.getFamilyMembers(), 1);
        double perPerson = record.getAmount() / members;
        
        if (record.isHighUsage()) { 
            return 0; // العقوبة تطبق لاحقاً
        } 
        
        double goal;
        String unit;
        if (record.getType() == ConsumptionType.WATER) {
            goal = user.getDailyWaterGoal();
            unit = "L";
        } else {
            goal = user.getDailyEnergyGoal();
            unit = "kWh";
        }
        
        // إذا كان منخفضاً
        if (record.isLowUsage()) { 
            bonus = LOW_USAGE_BONUS;
            System.out.println("💧/⚡ +" + bonus + " points for LOW " + record.getType() + " usage");
            
        } else if (perPerson <= goal) { 
            // ✅ إذا حقق الهدف (وليس منخفضاً جداً)
            bonus = GOAL_ACHIEVEMENT_BONUS; // 30 نقطة بدلاً من 10
            System.out.println("🎯 +" + bonus + " points for meeting " + record.getType() + " goal!");
            
        } else {
            // استهلاك عادي (فوق الهدف لكن ليس عالياً)
            bonus = BASE_POINTS; // 10 نقاط فقط
            System.out.println("📊 +" + bonus + " points for normal " + record.getType() + " usage");
        }
        
        return bonus;
    }
    
    /**
     * Applies penalty points for high usage.
     */
    private void applyPenalty(User user, ConsumptionRecord record, double perPerson) {
        if (record.isHighUsage()) {
            // استخدام user.subtractPoints() أو user.addPoints(-value) إذا كانت subtractPoints غير موجودة
            user.addPoints(-HIGH_USAGE_PENALTY); 
            System.out.println("🛑 -" + HIGH_USAGE_PENALTY + " points PENALTY for HIGH " + record.getType() + " usage!");
            
            double goal;
            String unit;
            if (record.getType() == ConsumptionType.WATER) {
                goal = user.getDailyWaterGoal();
                unit = "L";
            } else {
                goal = user.getDailyEnergyGoal();
                unit = "kWh";
            }
            
            System.out.println("   (" + String.format("%.1f", perPerson) + unit + "/person vs " + String.format("%.1f", goal) + unit + " goal)");
        }
    }
    
    /**
     * Awards points for consistent logging.
     */
    private int awardConsistencyBonus(User user) {
        int totalRecords = user.getHistory().getRecordCount();
        
        if (totalRecords <= 1) {
            return 0; // No consistency bonus for first record
        }
        
        // Check for daily streak
        long streakDays = calculateCurrentStreak(user); 
        
        if (streakDays >= 7) {
            System.out.println("🔥 +" + CONSISTENCY_BONUS + " points for " + streakDays + "-day streak!");
            return CONSISTENCY_BONUS;
        }
        
        return 0;
    }
    
    // -----------------------------------------------------------------------
    // دوال الشارات (Badges)
    // -----------------------------------------------------------------------
    
    /**
     * Checks and awards all possible badges.
     */
    private void checkAndAwardBadges(User user, ConsumptionRecord record) {
        System.out.println("\n🏅 BADGE CHECK:");
        
        checkFirstRecordBadge(user);
        checkConsistentLoggerBadge(user);
        checkResourceSaverBadges(user, record);
        checkWeeklyBadges(user);
        checkStreakBadges(user);
        checkMilestoneBadges(user);
        checkShoppingBadges(user);
        checkResourceGuruBadge(user);
    }
    
    /**
     * Awards resource-specific saver badges.
     */
    private void checkResourceSaverBadges(User user, ConsumptionRecord record) {
        if (record.isLowUsage()) { // تم تصحيح: استخدام isLow()
            if (record.getType() == ConsumptionType.WATER && 
                !user.getBadges().contains(BADGE_WATER_SAVER)) {
                user.addBadge(BADGE_WATER_SAVER);
                System.out.println("💧 Unlocked: " + BADGE_WATER_SAVER);
                awardBadgeBonus(user, BADGE_WATER_SAVER);
            } else if (record.getType() == ConsumptionType.ENERGY && 
                       !user.getBadges().contains(BADGE_ENERGY_SAVER)) {
                user.addBadge(BADGE_ENERGY_SAVER);
                System.out.println("⚡ Unlocked: " + BADGE_ENERGY_SAVER);
                awardBadgeBonus(user, BADGE_ENERGY_SAVER);
            }
        }
    }
    
    // ... (بقية الدوال المساعدة الأخرى مثل checkFirstRecordBadge، checkStreakBadges، إلخ.)
    
    private void checkFirstRecordBadge(User user) {
        if (user.getHistory().getRecordCount() == 1 && 
            !user.getBadges().contains(BADGE_FIRST_RECORD)) {
            user.addBadge(BADGE_FIRST_RECORD);
            System.out.println("🆕 Unlocked: " + BADGE_FIRST_RECORD);
            awardBadgeBonus(user, BADGE_FIRST_RECORD);
        }
    }
    
    private void checkConsistentLoggerBadge(User user) {
        if (user.getHistory().getRecordCount() >= 7 && 
            !user.getBadges().contains(BADGE_CONSISTENT_LOGGER)) {
            user.addBadge(BADGE_CONSISTENT_LOGGER);
            System.out.println("📅 Unlocked: " + BADGE_CONSISTENT_LOGGER);
            awardBadgeBonus(user, BADGE_CONSISTENT_LOGGER);
        }
    }
    
    private void checkWeeklyBadges(User user) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);
        
        int weeklyRecords = countRecordsInPeriod(user, weekStart, today);
        
        if (weeklyRecords >= 7 && !user.getBadges().contains(BADGE_WEEKLY_CHAMPION)) {
            user.addBadge(BADGE_WEEKLY_CHAMPION);
            System.out.println("🏆 Unlocked: " + BADGE_WEEKLY_CHAMPION);
            awardBadgeBonus(user, BADGE_WEEKLY_CHAMPION);
        }
    }
    
    private void checkStreakBadges(User user) {
        long streak = calculateCurrentStreak(user);
        
        if (streak >= 30 && !user.getBadges().contains(BADGE_MONTHLY_MASTER)) {
            user.addBadge(BADGE_MONTHLY_MASTER);
            System.out.println("📊 Unlocked: " + BADGE_MONTHLY_MASTER);
            awardBadgeBonus(user, BADGE_MONTHLY_MASTER);
        }
        
        if (streak >= 14 && !user.getBadges().contains(BADGE_STREAK_KEEPER)) {
            user.addBadge(BADGE_STREAK_KEEPER);
            System.out.println("🔥 Unlocked: " + BADGE_STREAK_KEEPER);
            awardBadgeBonus(user, BADGE_STREAK_KEEPER);
        }
    }
    
    private void checkMilestoneBadges(User user) {
        int points = user.getPoints();
        
        if (points >= 500 && !user.getBadges().contains(BADGE_ECO_WARRIOR)) {
            user.addBadge(BADGE_ECO_WARRIOR);
            System.out.println("🌍 Unlocked: " + BADGE_ECO_WARRIOR + " (500+ points!)");
            awardBadgeBonus(user, BADGE_ECO_WARRIOR);
        }
        
        if (points >= 1000 && !user.getBadges().contains(BADGE_ECO_CHAMPION)) {
            user.addBadge(BADGE_ECO_CHAMPION);
            System.out.println("🏅 Unlocked: " + BADGE_ECO_CHAMPION + " (1000+ points!)");
            awardBadgeBonus(user, BADGE_ECO_CHAMPION);
        }
    }
    
    private void checkShoppingBadges(User user) {
        int purchasedItems = user.getOwnedItems().size();
        
        if (purchasedItems >= 1 && !user.getBadges().contains(BADGE_SHOPPER)) {
            user.addBadge(BADGE_SHOPPER);
            System.out.println("🛒 Unlocked: " + BADGE_SHOPPER + " (First purchase!)");
            awardBadgeBonus(user, BADGE_SHOPPER);
        }
        
        if (purchasedItems >= 5 && !user.getBadges().contains("VIP Shopper")) {
            user.addBadge("VIP Shopper");
            System.out.println("👑 Unlocked: VIP Shopper (5+ purchases!)");
            awardBadgeBonus(user, "VIP Shopper");
        }
    }
    
    private void checkResourceGuruBadge(User user) {
        boolean hasWaterSaver = user.getBadges().contains(BADGE_WATER_SAVER);
        boolean hasEnergySaver = user.getBadges().contains(BADGE_ENERGY_SAVER);
        
        if (hasWaterSaver && hasEnergySaver && !user.getBadges().contains(BADGE_RESOURCE_GURU)) {
            user.addBadge(BADGE_RESOURCE_GURU);
            System.out.println("🌟 Unlocked: " + BADGE_RESOURCE_GURU + " (Master of both resources!)");
            awardBadgeBonus(user, BADGE_RESOURCE_GURU);
        }
    }
    
    private void awardBadgeBonus(User user, String badgeName) {
        user.addPoints(BADGE_BONUS);
        System.out.println("   🎉 +" + BADGE_BONUS + " bonus points for badge!");
    }
    
    private long calculateCurrentStreak(User user) {
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        if (records.isEmpty()) return 0;
        
        // Use a set to track logged dates for better accuracy
        Set<LocalDate> loggedDates = new HashSet<>();
        for (ConsumptionRecord record : records) {
            loggedDates.add(record.getDate());
        }

        LocalDate currentDate = LocalDate.now();
        long streak = 0;
        LocalDate checkDate = currentDate;
        
        // Include today's date if logged
        if (loggedDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }

        // Check past days
        while (loggedDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }
        
        return streak;
    }
    
    private int countRecordsInPeriod(User user, LocalDate start, LocalDate end) {
        int count = 0;
        for (ConsumptionRecord record : user.getHistory().getAllRecords()) {
            LocalDate date = record.getDate();
            if (!date.isBefore(start) && !date.isAfter(end)) {
                count++;
            }
        }
        return count;
    }
    
    private void checkAndResetDailyTracking() {
        awardedBadgesToday.clear();
    }
    
    // ... (بقية الدوال العامة مثل awardSpecialBonus، showRewardSummary، إلخ.)
    
    public void awardSpecialBonus(User user, String reason, int points) {
        if (user != null && points > 0) {
            user.addPoints(points);
            System.out.println("🌟 SPECIAL BONUS: +" + points + 
                             " points for " + reason);
        }
    }
    
    public void awardForAction(User user, String actionName, int points) {
        if (user != null && points > 0) {
            user.addPoints(points);
            System.out.println("🌍 ACTION COMPLETED: +" + points + 
                             " points for " + actionName);
        }
    }
    
    public void awardForPurchase(User user, String itemName, int pointsSpent) {
        if (user != null) {
            int bonus = pointsSpent / 10; 
            if (bonus > 0) {
                user.addPoints(bonus);
                System.out.println("🛒 SHOPPING BONUS: +" + bonus + 
                                 " points for purchasing " + itemName);
            }
            checkShoppingBadges(user);
        }
    }
    
    public void showRewardSummary(User user) {
        System.out.println("\n📈 REWARD SUMMARY for " + user.getName());
        System.out.println("-".repeat(40));
        System.out.println("💰 Total Points: " + user.getPoints());
        System.out.println("🎯 Current Level: " + user.getLevel());
        System.out.println("🏅 Badges Earned: " + user.getBadges().size());
        System.out.println("🔥 Current Streak: " + calculateCurrentStreak(user) + " days");
        System.out.println("📝 Total Records: " + user.getHistory().getRecordCount());
        System.out.println("🛍️ Purchased Items: " + user.getOwnedItems().size());
        System.out.println("-".repeat(40));
        
        List<String> badges = user.getBadges();
        if (!badges.isEmpty()) {
            System.out.println("\n🎖️ YOUR BADGES:");
            for (String badge : badges) {
                System.out.println("   ✅ " + badge);
            }
        }
        
        showNextMilestone(user);
        showStreakInfo(user);
    }
    
    private void showNextMilestone(User user) {
        int points = user.getPoints();
        int nextMilestone = ((points / 100) + 1) * 100;
        int pointsNeeded = nextMilestone - points;
        
        System.out.println("\n🎯 NEXT MILESTONE:");
        System.out.println("   Target: " + nextMilestone + " points");
        System.out.println("   Needed: " + pointsNeeded + " points");
        
        if (pointsNeeded <= 50) {
            System.out.println("   ⚡ You're almost there!");
        }
        
        int currentLevel = user.getLevel();
        int pointsInLevel = points % 100;
        int levelProgress = (pointsInLevel * 100) / 100;
        
        System.out.println("   📊 Level " + currentLevel + " Progress: " + levelProgress + "%");
        System.out.print("   [");
        int bars = levelProgress / 10;
        for (int i = 0; i < 10; i++) {
            if (i < bars) {
                System.out.print("█");
            } else {
                System.out.print("░");
            }
        }
        System.out.println("]");
    }
    
    private void showStreakInfo(User user) {
        long streak = calculateCurrentStreak(user);
        
        System.out.println("\n🔥 STREAK INFORMATION:");
        System.out.println("   Current Streak: " + streak + " days");
        
        if (streak == 0) {
            System.out.println("   💡 Start logging daily to build a streak!");
        } else if (streak < 7) {
            System.out.println("   📈 Keep going! " + (7 - streak) + " days to weekly badge!");
        } else if (streak < 14) {
            System.out.println("   ⭐ Great! " + (14 - streak) + " days to Streak Keeper badge!");
        } else if (streak < 30) {
            System.out.println("   🌟 Amazing! " + (30 - streak) + " days to Monthly Master badge!");
        } else {
            System.out.println("   🏆 Legendary streak! Keep it up!");
        }
    }
    
    public void showDailyPoints(User user) {
        LocalDate today = LocalDate.now();
        int dailyPoints = 0;
        
        System.out.println("\n📅 TODAY'S POINTS BREAKDOWN:");
        System.out.println("-".repeat(40));
        
        System.out.println("💡 Points are awarded for:");
        System.out.println("   • Logging consumption: " + BASE_POINTS + " points");
        System.out.println("   • Low usage: " + LOW_USAGE_BONUS + " points");
        System.out.println("   • Meeting goals: " + GOAL_ACHIEVEMENT_BONUS + " points");
        System.out.println("   • 7+ day streak: " + CONSISTENCY_BONUS + " points");
        System.out.println("   • Badges: " + BADGE_BONUS + " points each");
        
        System.out.println("\n📈 Maximum daily points: " + 
                         (BASE_POINTS + LOW_USAGE_BONUS + GOAL_ACHIEVEMENT_BONUS + 
                          CONSISTENCY_BONUS + BADGE_BONUS) + " points");
    }
    
    public void showPointsForecast(User user) {
        int currentPoints = user.getPoints();
        int daysForNextLevel = 0;
        int daysForMilestone = 0;
        
        System.out.println("\n🔮 POINTS FORECAST:");
        System.out.println("-".repeat(40));
        
        int avgDailyPoints = 30; 
        
        int pointsForNextLevel = ((user.getLevel() * 100) - currentPoints);
        daysForNextLevel = (int) Math.ceil((double) pointsForNextLevel / avgDailyPoints);
        
        int nextMilestone = ((currentPoints / 100) + 1) * 100;
        int pointsForMilestone = nextMilestone - currentPoints;
        daysForMilestone = (int) Math.ceil((double) pointsForMilestone / avgDailyPoints);
        
        System.out.println("📊 Based on average of " + avgDailyPoints + " points/day:");
        System.out.println("   Next level in: " + daysForNextLevel + " days");
        System.out.println("   Next milestone in: " + daysForMilestone + " days");
        
        if (daysForNextLevel <= 3) {
            System.out.println("   ⚡ You're close to leveling up!");
        }
        
        System.out.println("\n💡 Tips to earn more points:");
        System.out.println("   • Log consumption daily");
        System.out.println("   • Maintain low usage");
        System.out.println("   • Complete eco actions");
        System.out.println("   • Keep your streak alive");
    }
    
    public void resetUserRewards(User user) {
        if (user != null) {
            user.setPoints(0);
            user.setLevel(1);
            user.clearBadges();
            user.clearOwnedItems();
            System.out.println("🔄 All rewards reset for " + user.getName());
        }
    }
    
    public List<String> getAllBadgeNames() {
        List<String> badges = new ArrayList<>();
        badges.add(BADGE_FIRST_RECORD);
        badges.add(BADGE_CONSISTENT_LOGGER);
        badges.add(BADGE_WATER_SAVER);
        badges.add(BADGE_ENERGY_SAVER);
        badges.add(BADGE_WEEKLY_CHAMPION);
        badges.add(BADGE_MONTHLY_MASTER);
        badges.add(BADGE_ECO_WARRIOR);
        badges.add(BADGE_STREAK_KEEPER);
        badges.add(BADGE_SHOPPER);
        badges.add(BADGE_ECO_CHAMPION);
        badges.add(BADGE_RESOURCE_GURU);
        badges.add("VIP Shopper");
        return badges;
    }
    
    public void showUpcomingBadges(User user) {
        List<String> allBadges = getAllBadgeNames();
        List<String> userBadges = user.getBadges();
        List<String> upcomingBadges = new ArrayList<>();
        
        System.out.println("\n🎯 UPCOMING BADGES:");
        System.out.println("-".repeat(40));
        
        for (String badge : allBadges) {
            if (!userBadges.contains(badge)) {
                switch (badge) {
                    case BADGE_FIRST_RECORD:
                        if (user.getHistory().getRecordCount() == 0) {
                            System.out.println("   📝 " + badge + " - Log your first record");
                            upcomingBadges.add(badge);
                        }
                        break;
                    case BADGE_CONSISTENT_LOGGER:
                        int records = user.getHistory().getRecordCount();
                        if (records < 7) {
                            System.out.println("   📅 " + badge + " - " + (7 - records) + " more records needed");
                            upcomingBadges.add(badge);
                        }
                        break;
                    case BADGE_WATER_SAVER:
                        if (!userBadges.contains(badge)) {
                            System.out.println("   💧 " + badge + " - Achieve low water usage");
                            upcomingBadges.add(badge);
                        }
                        break;
                    case BADGE_ENERGY_SAVER:
                        if (!userBadges.contains(badge)) {
                            System.out.println("   ⚡ " + badge + " - Achieve low energy usage");
                            upcomingBadges.add(badge);
                        }
                        break;
                    case BADGE_SHOPPER:
                        if (user.getOwnedItems().size() == 0) {
                            System.out.println("   🛒 " + badge + " - Make your first purchase");
                            upcomingBadges.add(badge);
                        }
                        break;
                }
            }
        }
        
        if (upcomingBadges.isEmpty()) {
            System.out.println("   🎉 You're close to earning all available badges!");
        }
    }
}