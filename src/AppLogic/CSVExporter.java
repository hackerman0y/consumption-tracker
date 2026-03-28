package AppLogic;

import AppData.User;
import AppData.ConsumptionRecord;
import AppData.ConsumptionRecord.ConsumptionType;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CSVExporter {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String CSV_SEPARATOR = ",";
    
    /**
     * يصدر جميع بيانات المستخدم إلى ملفات CSV منظمة
     */
    public static void exportUserData(User user, String baseFilename) throws IOException {
        if (user == null) {
            System.out.println("❌ Cannot export: user is null");
            return;
        }
        
        // 1. تصدير بيانات المستخدم الأساسية
        exportUserProfile(user, baseFilename + "_profile.csv");
        
        // 2. تصدير سجلات الاستهلاك
        exportConsumptionRecords(user, baseFilename + "_consumption.csv");
        
        // 3. تصدير البادجات
        exportBadges(user, baseFilename + "_badges.csv");
        
        // 4. تصدير المشتريات
        exportPurchases(user, baseFilename + "_purchases.csv");
        
        // 5. تصدير تقرير شامل
        exportSummaryReport(user, baseFilename + "_summary.csv");
        
        System.out.println("✅ All data exported successfully to " + baseFilename + "_*.csv");
    }
    
    /**
     * تصدير الملف الشخصي للمستخدم
     */
    private static void exportUserProfile(User user, String filename) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            // كتابة العنوان
            writer.append("User Profile Export\n");
            writer.append("Export Date,").append(LocalDate.now().toString()).append("\n");
            writer.append("\n");
            
            // كتابة العناوين
            writer.append("Field,Value\n");
            
            // كتابة البيانات
            writer.append("Name").append(CSV_SEPARATOR).append(escapeCsv(user.getName())).append("\n");
            writer.append("Family Members").append(CSV_SEPARATOR).append(String.valueOf(user.getFamilyMembers())).append("\n");
            writer.append("Points").append(CSV_SEPARATOR).append(String.valueOf(user.getPoints())).append("\n");
            writer.append("Level").append(CSV_SEPARATOR).append(String.valueOf(user.getLevel())).append("\n");
            writer.append("Daily Water Goal (L/person)").append(CSV_SEPARATOR).append(String.format("%.2f", user.getDailyWaterGoal())).append("\n");
            writer.append("Daily Energy Goal (kWh/person)").append(CSV_SEPARATOR).append(String.format("%.2f", user.getDailyEnergyGoal())).append("\n");
            writer.append("Total Records").append(CSV_SEPARATOR).append(String.valueOf(user.getHistory().getRecordCount())).append("\n");
            writer.append("Badges Count").append(CSV_SEPARATOR).append(String.valueOf(user.getBadges().size())).append("\n");
            writer.append("Purchased Items Count").append(CSV_SEPARATOR).append(String.valueOf(user.getOwnedItems().size())).append("\n");
        }
    }
    
    /**
     * تصدير سجلات الاستهلاك
     */
    private static void exportConsumptionRecords(User user, String filename) throws IOException {
        List<ConsumptionRecord> records = user.getHistory().getAllRecords();
        
        try (FileWriter writer = new FileWriter(filename)) {
            // كتابة العنوان
            writer.append("Consumption Records Export\n");
            writer.append("Export Date,").append(LocalDate.now().toString()).append("\n");
            writer.append("Total Records,").append(String.valueOf(records.size())).append("\n");
            writer.append("\n");
            
            // كتابة العناوين
            writer.append("Date,Type,Amount,Per Person,High Usage,Low Usage\n");
            
            // كتابة البيانات
            for (ConsumptionRecord record : records) {
                double perPerson = record.getAmount() / user.getFamilyMembers();
                
                writer.append(record.getDate().format(DATE_FORMATTER)).append(CSV_SEPARATOR);
                writer.append(record.getType().toString()).append(CSV_SEPARATOR);
                writer.append(String.format("%.2f", record.getAmount())).append(CSV_SEPARATOR);
                writer.append(String.format("%.2f", perPerson)).append(CSV_SEPARATOR);
                writer.append(record.isHighUsage() ? "Yes" : "No").append(CSV_SEPARATOR);
                writer.append(record.isLowUsage() ? "Yes" : "No").append("\n");
            }
            
            // إضافة ملخص
            writer.append("\n");
            writer.append("Summary\n");
            
            long waterRecords = records.stream()
                .filter(r -> r.getType() == ConsumptionType.WATER)
                .count();
            long energyRecords = records.stream()
                .filter(r -> r.getType() == ConsumptionType.ENERGY)
                .count();
            
            double totalWater = records.stream()
                .filter(r -> r.getType() == ConsumptionType.WATER)
                .mapToDouble(ConsumptionRecord::getAmount)
                .sum();
            double totalEnergy = records.stream()
                .filter(r -> r.getType() == ConsumptionType.ENERGY)
                .mapToDouble(ConsumptionRecord::getAmount)
                .sum();
            
            writer.append("Total Water Records,").append(String.valueOf(waterRecords)).append("\n");
            writer.append("Total Energy Records,").append(String.valueOf(energyRecords)).append("\n");
            writer.append("Total Water Consumption (L),").append(String.format("%.2f", totalWater)).append("\n");
            writer.append("Total Energy Consumption (kWh),").append(String.format("%.2f", totalEnergy)).append("\n");
            if (waterRecords > 0) {
                writer.append("Average Daily Water (L/person),").append(String.format("%.2f", totalWater / waterRecords / user.getFamilyMembers())).append("\n");
            } else {
                writer.append("Average Daily Water (L/person),N/A\n");
            }
            if (energyRecords > 0) {
                writer.append("Average Daily Energy (kWh/person),").append(String.format("%.2f", totalEnergy / energyRecords / user.getFamilyMembers())).append("\n");
            } else {
                writer.append("Average Daily Energy (kWh/person),N/A\n");
            }
        }
    }
    
    /**
     * تصدير البادجات
     */
    private static void exportBadges(User user, String filename) throws IOException {
        List<String> badges = user.getBadges();
        
        try (FileWriter writer = new FileWriter(filename)) {
            // كتابة العنوان
            writer.append("Badges Export\n");
            writer.append("Export Date,").append(LocalDate.now().toString()).append("\n");
            writer.append("Total Badges,").append(String.valueOf(badges.size())).append("\n");
            writer.append("\n");
            
            // كتابة العناوين
            writer.append("Badge Name,Unlock Order\n");
            
            // كتابة البيانات
            for (int i = 0; i < badges.size(); i++) {
                writer.append(escapeCsv(badges.get(i))).append(CSV_SEPARATOR);
                writer.append(String.valueOf(i + 1)).append("\n");
            }
        }
    }
    
    /**
     * تصدير المشتريات
     */
    private static void exportPurchases(User user, String filename) throws IOException {
        List<String> purchases = user.getOwnedItems();
        
        try (FileWriter writer = new FileWriter(filename)) {
            // كتابة العنوان
            writer.append("Purchases Export\n");
            writer.append("Export Date,").append(LocalDate.now().toString()).append("\n");
            writer.append("Total Purchases,").append(String.valueOf(purchases.size())).append("\n");
            writer.append("\n");
            
            // كتابة العناوين
            writer.append("Item Name,Purchase Order\n");
            
            // كتابة البيانات
            for (int i = 0; i < purchases.size(); i++) {
                writer.append(escapeCsv(purchases.get(i))).append(CSV_SEPARATOR);
                writer.append(String.valueOf(i + 1)).append("\n");
            }
        }
    }
    
    /**
     * تصدير تقرير شامل
     */
    private static void exportSummaryReport(User user, String filename) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            // كتابة العنوان
            writer.append("Comprehensive Summary Report\n");
            writer.append("Export Date,").append(LocalDate.now().toString()).append("\n");
            writer.append("\n");
            
            // قسم: الإنجازات
            writer.append("ACHIEVEMENTS\n");
            writer.append("Points,").append(String.valueOf(user.getPoints())).append("\n");
            writer.append("Level,").append(String.valueOf(user.getLevel())).append("\n");
            writer.append("Badges Earned,").append(String.valueOf(user.getBadges().size())).append("\n");
            writer.append("Items Purchased,").append(String.valueOf(user.getOwnedItems().size())).append("\n");
            writer.append("Consumption Records,").append(String.valueOf(user.getHistory().getRecordCount())).append("\n");
            writer.append("\n");
            
            // قسم: الأهداف
            writer.append("GOALS\n");
            writer.append("Daily Water Goal (L/person),").append(String.format("%.2f", user.getDailyWaterGoal())).append("\n");
            writer.append("Daily Energy Goal (kWh/person),").append(String.format("%.2f", user.getDailyEnergyGoal())).append("\n");
            writer.append("\n");
            
            // قسم: إحصائيات الاستهلاك
            List<ConsumptionRecord> records = user.getHistory().getAllRecords();
            LocalDate today = LocalDate.now();
            
            double weeklyWater = records.stream()
                .filter(r -> r.getType() == ConsumptionType.WATER && 
                           !r.getDate().isBefore(today.minusDays(6)))
                .mapToDouble(ConsumptionRecord::getAmount)
                .sum();
            
            double weeklyEnergy = records.stream()
                .filter(r -> r.getType() == ConsumptionType.ENERGY && 
                           !r.getDate().isBefore(today.minusDays(6)))
                .mapToDouble(ConsumptionRecord::getAmount)
                .sum();
            
            writer.append("WEEKLY CONSUMPTION (Last 7 Days)\n");
            writer.append("Total Water (L),").append(String.format("%.2f", weeklyWater)).append("\n");
            writer.append("Total Energy (kWh),").append(String.format("%.2f", weeklyEnergy)).append("\n");
            writer.append("Avg Daily Water (L/person),").append(String.format("%.2f", weeklyWater / 7 / user.getFamilyMembers())).append("\n");
            writer.append("Avg Daily Energy (kWh/person),").append(String.format("%.2f", weeklyEnergy / 7 / user.getFamilyMembers())).append("\n");
            writer.append("\n");
            
            // قسم: التوصيات
            writer.append("RECOMMENDATIONS\n");
            
            double avgDailyWater = weeklyWater / 7 / user.getFamilyMembers();
            double avgDailyEnergy = weeklyEnergy / 7 / user.getFamilyMembers();
            
            if (avgDailyWater > user.getDailyWaterGoal()) {
                writer.append("Water Usage,").append("Above goal. Consider reducing usage.").append("\n");
            } else {
                writer.append("Water Usage,").append("Within goal. Good job!").append("\n");
            }
            
            if (avgDailyEnergy > user.getDailyEnergyGoal()) {
                writer.append("Energy Usage,").append("Above goal. Consider reducing usage.").append("\n");
            } else {
                writer.append("Energy Usage,").append("Within goal. Good job!").append("\n");
            }
        }
    }
    
    /**
     * تصدير بيانات الليدربورد
     */
    public static void exportLeaderboard(Leaderboard leaderboard, String filename) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.append("Leaderboard Export\n");
            writer.append("Export Date,").append(LocalDate.now().toString()).append("\n");
            writer.append("Total Users,").append(String.valueOf(leaderboard.getUserCount())).append("\n");
            writer.append("\n");
            
            writer.append("Rank,Name,Points,Level,Family Members\n");
            
            for (int i = 0; i < leaderboard.getUserCount(); i++) {
                var user = leaderboard.getUserByRank(i + 1);
                if (user != null) {
                    writer.append(String.valueOf(i + 1)).append(CSV_SEPARATOR);
                    writer.append(escapeCsv(user.getName())).append(CSV_SEPARATOR);
                    writer.append(String.valueOf(user.getPoints())).append(CSV_SEPARATOR);
                    writer.append(String.valueOf(user.getLevel())).append(CSV_SEPARATOR);
                    writer.append(String.valueOf(user.getFamilyMembers())).append("\n");
                }
            }
        }
    }
    
    /**
     * تهيئة النصوص للـ CSV
     */
    private static String escapeCsv(String text) {
        if (text == null) return "";
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
    
    /**
     * دالة سريعة للتصدير من Mainprog
     */
    public static void quickExport(User user) {
        try {
            String timestamp = LocalDate.now().toString().replace("-", "");
            String baseFilename = "eco_tracker_" + user.getName().replace(" ", "_") + "_" + timestamp;
            exportUserData(user, baseFilename);
            System.out.println("✅ Data exported to: " + baseFilename + "_*.csv");
        } catch (IOException e) {
            System.out.println("❌ Error exporting data: " + e.getMessage());
        }
    }
}
