package AppData;
import java.io.Serializable;  // ⭐ أضف هذا import
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {  
    private static final long serialVersionUID = 3L;  
    private String name;
    private int familyMembers;
    private int points;
    private int level;
    private List<String> badges;
    private List<String> ownedItems;
    private History history;
    
    private double dailyWaterGoal = 150;
    private double dailyEnergyGoal = 10;

    public User(String name, int familyMembers) {
        this.name = name;
        this.familyMembers = Math.max(familyMembers, 1);
        this.points = 0;
        this.level = 1;
        this.badges = new ArrayList<>();
        this.ownedItems = new ArrayList<>();
        this.history = new History();
    }
    
    // Getters
    public String getName() { return name; }
    public int getFamilyMembers() { return familyMembers; }
    public int getPoints() { return points; }
    public int getLevel() { return level; }
    public History getHistory() { return history; }
    public double getDailyWaterGoal() { return dailyWaterGoal; }
    public double getDailyEnergyGoal() { return dailyEnergyGoal; }
    
    // Setters
    public void setName(String name) { this.name = name; }
    public void setFamilyMembers(int familyMembers) { 
        this.familyMembers = Math.max(familyMembers, 1); 
    }
    public void setPoints(int points) { 
        this.points = points;
        updateLevel();
    }
    
    public void addPoints(int points) {
        this.points += points;
        updateLevel();
    }
    
    public void setLevel(int level) { this.level = level; }
    
    public void setDailyWaterGoal(double goal) {
        if (goal > 0) {
            this.dailyWaterGoal = goal;
        }
    }
    
    public void setDailyEnergyGoal(double goal) {
        if (goal > 0) {
            this.dailyEnergyGoal = goal;
        }
    }
    
    // Badges
    public void addBadge(String badge) {
        if (!badges.contains(badge)) {
            badges.add(badge);
        }
    }
    
    public List<String> getBadges() {
        return new ArrayList<>(badges);
    }
    
    // Owned Items
    public void addOwnedItem(String itemName) {
        if (!ownedItems.contains(itemName)) {
            ownedItems.add(itemName);
        }
    }
    
    public List<String> getOwnedItems() {
        return new ArrayList<>(ownedItems);
    }
    
    public boolean hasItem(String itemName) {
        return ownedItems.contains(itemName);
    }
    
    public boolean deductPoints(int amount) {
        if (points >= amount) {
            points -= amount;
            return true;
        }
        return false;
    }
    
    // Level management
    public void updateLevel() {
        this.level = (points / 150) + 1;
        if (this.level < 1) this.level = 1;
        if (this.level > 10) this.level = 10;
    }
    
    // Clear badges (for reset)
    public void clearBadges() {
        badges.clear();
    }
    
    // Clear owned items (for reset)
    public void clearOwnedItems() {
        ownedItems.clear();
    }
    
     // CSV Export Support
     public String toCSV() {
         return String.format("%s,%d,%d,%d,%.2f,%.2f,%d,%d,%d",
             escapeCSV(name),
             familyMembers,
             points,
             level,
             dailyWaterGoal,
             dailyEnergyGoal,
             badges.size(),
             ownedItems.size(),
             history.getRecordCount()
         );
     }

     public static String getCSVHeader() {
         return "Name,FamilyMembers,Points,Level,DailyWaterGoal,DailyEnergyGoal,BadgesCount,ItemsCount,RecordsCount";
     }

     private String escapeCSV(String text) {
         if (text == null) return "";
         if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
             return "\"" + text.replace("\"", "\"\"") + "\"";
         }
         return text;
     }

     public String badgesToCSV() {
         StringBuilder sb = new StringBuilder();
         sb.append("BadgeName,UnlockOrder\n");
         for (int i = 0; i < badges.size(); i++) {
             sb.append(escapeCSV(badges.get(i))).append(",").append(i + 1).append("\n");
         }
         return sb.toString();
     }

     public String purchasesToCSV() {
         StringBuilder sb = new StringBuilder();
         sb.append("ItemName,PurchaseOrder\n");
         for (int i = 0; i < ownedItems.size(); i++) {
             sb.append(escapeCSV(ownedItems.get(i))).append(",").append(i + 1).append("\n");
         }
         return sb.toString();
     }
        @Override
        public String toString() {
            return name + " | Points: " + points + " | Level: " + level + 
                   " | Badges: " + badges.size() + " | Owned Items: " + ownedItems.size() + 
                   " | Family: " + familyMembers;
        }
}