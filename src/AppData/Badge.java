package AppData;
import java.util.function.Predicate;

public class Badge {
    private String name;
    private String description;
    private Predicate<User> condition;

    public Badge(String name, String description, Predicate<User> condition) {
        this.name = name;
        this.description = description;
        this.condition = condition;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Predicate<User> getCondition() { return condition; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setCondition(Predicate<User> condition) { this.condition = condition; }

    public void tryUnlock(User user) {
        if (condition.test(user) && !user.getBadges().contains(this.name)) {
            user.addBadge(this.name);
            System.out.println("🎖️ Unlocked badge: " + this.name + " - " + this.description);
        }
    }
    
    public static Badge createWaterSaverBadge() {
        return new Badge(
            "Water Saver",
            "Save more than 50% of daily water goal for 3 consecutive days",
            user -> {
                History history = user.getHistory();
                int count = 0;
                for (ConsumptionRecord record : history.getAllRecords()) {
                    if (record.getType() == ConsumptionRecord.ConsumptionType.WATER && 
                        record.isLowUsage()) {
                        count++;
                    }
                }
                return count >= 3;
            }
        );
    }
    
    public static Badge createFirstRecordBadge() {
        return new Badge(
            "First Record",
            "Log your first consumption record",
            user -> user.getHistory().getRecordCount() >= 1
        );
    }
    
    public static Badge createConsistentLoggerBadge() {
        return new Badge(
            "Consistent Logger",
            "Log consumption for 7 consecutive days",
            user -> user.getHistory().getRecordCount() >= 7
        );
    }
}