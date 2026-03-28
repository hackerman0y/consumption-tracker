package AppAction; 

import AppData.User;
import AppLogic.RewardSystem;
import AppData.ConsumptionRecord;
import AppData.ConsumptionRecord.ConsumptionType;
import java.time.LocalDate;

public class ConsumptionService {

    private User currentUser;
    private RewardSystem rewardSystem; 
    private boolean recordAdded = false; // ✅ لمنع الإضافة المزدوجة

    public ConsumptionService(User user) {
        this.currentUser = user;
        this.rewardSystem = new RewardSystem(); 
        this.recordAdded = false;
    }

    /**
     * معالجة سجل الاستهلاك الجديد.
     */
    public ConsumptionRecord processNewConsumption(
        ConsumptionRecord.ConsumptionType type, 
        Object inputData, 
        LocalDate date
    ) {
    
        // ✅ منع معالجة سجل جديد إذا كان قد تمت معالجته بالفعل في هذه الجلسة
        if (recordAdded) {
            return null;
        }
        
        double finalAmount = 0;
        ConsumptionRecord.UserLevel levelInput = ConsumptionRecord.UserLevel.UNKNOWN;
        double userGoalPerPerson;

        // الحصول على الهدف الديناميكي من المستخدم
        if (type == ConsumptionRecord.ConsumptionType.WATER) {
            userGoalPerPerson = currentUser.getDailyWaterGoal();
        } else {
            userGoalPerPerson = currentUser.getDailyEnergyGoal();
        }
        
        // 1. تحديد قيمة finalAmount
        if (inputData instanceof ConsumptionRecord.UserLevel) {
            levelInput = (ConsumptionRecord.UserLevel) inputData;
            finalAmount = calculateAmountFromUserLevel(levelInput, type, currentUser, userGoalPerPerson);
            
        } else if (inputData instanceof Double) {
            finalAmount = (Double) inputData;
            levelInput = determineUsageLevel(finalAmount, type, currentUser, userGoalPerPerson);
        } else {
            return null;
        }
        
        // 2. إنشاء السجل
        ConsumptionRecord record = new ConsumptionRecord(type, finalAmount, date);
        record.setUserLevelInput(levelInput);
        
        // 3. تحديد الأعلام isHigh/isLow
        determineHighLowFlags(record, userGoalPerPerson, currentUser.getFamilyMembers());

        // 4. إضافة السجل
        currentUser.getHistory().addRecord(record);
        
        // 5. استدعاء نظام المكافآت
        rewardSystem.awardForRecord(currentUser, record); 
        
        // ✅ تعيين علامة لمنع الإضافة المزدوجة
        recordAdded = true;
  
        return record;
    }
    
    // --------------------------------------------------------------------------
    // دوال المساعدة (Helper Methods)
    // --------------------------------------------------------------------------
    
    private double calculateAmountFromUserLevel(
        ConsumptionRecord.UserLevel level, 
        ConsumptionRecord.ConsumptionType type, 
        User user,
        double userGoalPerPerson
    ) {
        double multiplier;
        switch (level) {
            case LOW_USAGE: multiplier = 0.5; break;
            case MODERATE_LOW: multiplier = 0.8; break;
            case NORMAL: multiplier = 1.0; break;
            case MODERATE_HIGH: multiplier = 1.3; break;
            case HIGH_USAGE: multiplier = 1.8; break;
            default: multiplier = 1.0;
        }
        return multiplier * userGoalPerPerson * user.getFamilyMembers();
    }
    
    private ConsumptionRecord.UserLevel determineUsageLevel(
        double amount, 
        ConsumptionRecord.ConsumptionType type, 
        User user,
        double userGoalPerPerson
    ) {
        double amountPerPerson = amount / user.getFamilyMembers();

        if (amountPerPerson >= userGoalPerPerson * 1.8) return ConsumptionRecord.UserLevel.HIGH_USAGE;
        if (amountPerPerson >= userGoalPerPerson * 1.3) return ConsumptionRecord.UserLevel.MODERATE_HIGH;
        if (amountPerPerson <= userGoalPerPerson * 0.5) return ConsumptionRecord.UserLevel.LOW_USAGE;
        if (amountPerPerson <= userGoalPerPerson * 0.8) return ConsumptionRecord.UserLevel.MODERATE_LOW;
        return ConsumptionRecord.UserLevel.NORMAL;
    }

    /**
     * تضبط الأعلام isHigh و isLow بشكل حصري بناءً على الهدف الديناميكي.
     */
    private void determineHighLowFlags(ConsumptionRecord record, double userGoalPerPerson, int familyMembers) {
        if (familyMembers <= 0) familyMembers = 1;
        double perPerson = record.getAmount() / familyMembers;

        // الاستخدام العالي (إذا تجاوز الهدف بـ 30%)
        if (perPerson > userGoalPerPerson * 1.3) {
            record.setHighUsage(true);
            record.setLowUsage(false); 
        } 
        
        // الاستخدام المنخفض (إذا كان أقل من الهدف بـ 40%)
        else if (perPerson < userGoalPerPerson * 0.6) {
            record.setLowUsage(true);
            record.setHighUsage(false); 
        } 
        
        // الاستخدام العادي
        else {
            record.setHighUsage(false);
            record.setLowUsage(false);
        }
    }
    
    /**
     * ✅ دالة للتحقق إذا كان تمت إضافة سجل في هذه الجلسة
     */
    public boolean hasRecordAdded() {
        return recordAdded;
    }
    
    /**
     * ✅ إعادة تعيين حالة الخدمة لاستخدام جديد
     */
    public void reset() {
        recordAdded = false;
    }
}