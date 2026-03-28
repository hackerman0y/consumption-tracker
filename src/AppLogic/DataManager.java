package AppLogic;

import AppData.User;
import AppData.ConsumptionRecord;
import AppData.ConsumptionRecord.ConsumptionType;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class DataManager {
    
    private static final String DATA_DIR = "user_data/";
    private static final String USERS_DIR = DATA_DIR + "users/";
    
    // متغير للتحكم في عرض رسائل التحميل
    private static boolean SHOW_LOAD_MESSAGES = false;
    private static String currentLoadingUser = null;
    
    // إنشاء مجلدات النظام
    static {
        new File(DATA_DIR).mkdirs();
        new File(USERS_DIR).mkdirs();
    }
    
    // ========== حفظ المستخدم ==========
    public static boolean saveUser(User user) {
        try {
            // نضمن أن اسم المستخدم ملف تخزين صالح
            String username = user.getName().toLowerCase().replace(" ", "_");
            String userDir = USERS_DIR + username + "/";
            new File(userDir).mkdirs();
            
            // 1. حفظ الملف الشخصي
            saveProfile(user, userDir + "profile.csv");
            
            // 2. حفظ السجل التاريخي
            saveHistory(user, userDir + "history.csv");
            
            // 3. حفظ البادجات
            saveBadges(user, userDir + "badges.csv");
            
            // 4. حفظ المشتريات
            savePurchases(user, userDir + "purchases.csv");
            
            // 5. تحديث الليدربورد
            updateLeaderboard(user);
            
            return true;
        } catch (Exception e) {
            System.out.println("❌ Error saving user: " + e.getMessage());
            return false;
        }
    }
    
    // ========== تحميل المستخدم ==========
    public static User loadUser(String username) {
        try {
            String userDir = USERS_DIR + username.toLowerCase().replace(" ", "_") + "/";
            
            // 1. تحميل الملف الشخصي
            User user = loadProfile(userDir + "profile.csv");
            if (user == null) return null;
            
            // 2. تحميل السجل التاريخي الخاص بهذا المستخدم فقط
            loadHistory(user, userDir + "history.csv");
            
            // 3. تحميل البادجات
            loadBadges(user, userDir + "badges.csv");
            
            // 4. تحميل المشتريات
            loadPurchases(user, userDir + "purchases.csv");
            
            // ✅ طباعة رسالة الترحيب فقط إذا كان هذا هو المستخدم الحالي
            if (isCurrentUser(username)) {
                System.out.println("✨ Welcome back, " + username + "!");
            } else if (SHOW_LOAD_MESSAGES) {
                System.out.println("   Loading: " + username);
            }
            
            return user;
        } catch (Exception e) {
            if (e instanceof FileNotFoundException) return null; 
            if (SHOW_LOAD_MESSAGES) {
                System.out.println("❌ Error loading user: " + username);
            }
            return null;
        }
    }
    
    // ========== حفظ الملف الشخصي ==========
    private static void saveProfile(User user, String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(filename)) {
            writer.println("name,family_members,points,level,water_goal,energy_goal");
            writer.printf("%s,%d,%d,%d,%.2f,%.2f%n",
                user.getName(),
                user.getFamilyMembers(),
                user.getPoints(),
                user.getLevel(),
                user.getDailyWaterGoal(),
                user.getDailyEnergyGoal()
            );
        }
    }
    
    private static User loadProfile(String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) return null;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            reader.readLine(); // تخطي العنوان
            
            String line = reader.readLine();
            if (line == null) return null;
            
            String[] parts = line.split(",");
            if (parts.length < 6) return null;
            
            String name = parts[0];
            int familyMembers = Integer.parseInt(parts[1]);
            
            User user = new User(name, familyMembers);
            user.setPoints(Integer.parseInt(parts[2]));
            user.setLevel(Integer.parseInt(parts[3]));
            user.setDailyWaterGoal(Double.parseDouble(parts[4]));
            user.setDailyEnergyGoal(Double.parseDouble(parts[5]));
            
            return user;
        }
    }
    
    // ========== حفظ السجل التاريخي ==========
    private static void saveHistory(User user, String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(filename)) {
            writer.println("date,type,amount,user_level_input");
            
            for (ConsumptionRecord record : user.getHistory().getAllRecords()) {
                writer.printf("%s,%s,%.2f,%s%n",
                    record.getDate(),
                    record.getType(),
                    record.getAmount(),
                    record.getUserLevelInput().toString()
                );
            }
        }
    }
    
    // ========== تحميل السجل التاريخي ==========
    private static void loadHistory(User user, String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String header = reader.readLine();
            boolean isNewFormat = header.contains("user_level_input"); 
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                
                if (parts.length < 3) continue; 
                
                LocalDate date = LocalDate.parse(parts[0]);
                ConsumptionType type = ConsumptionType.valueOf(parts[1]);
                double amount = Double.parseDouble(parts[2]);
                
                ConsumptionRecord record = new ConsumptionRecord(type, amount, date);
                
                if (isNewFormat && parts.length >= 4) {
                    try {
                        record.setUserLevelInput(ConsumptionRecord.UserLevel.valueOf(parts[3]));
                    } catch (IllegalArgumentException e) {
                        // إذا لم يتم التعرف على المستوى، نتركه UNKNOWN
                    }
                }
                
                user.getHistory().addRecord(record);
            }
        }
    }
    
    // ========== حفظ البادجات ==========
    private static void saveBadges(User user, String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(filename)) {
            writer.println("badge_name");
            for (String badge : user.getBadges()) {
                writer.println(badge);
            }
        }
    }
    
    private static void loadBadges(User user, String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            reader.readLine(); // تخطي العنوان
            
            String line;
            while ((line = reader.readLine()) != null) {
                user.addBadge(line);
            }
        }
    }
    
    // ========== حفظ المشتريات ==========
    private static void savePurchases(User user, String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(filename)) {
            writer.println("item_name");
            for (String item : user.getOwnedItems()) {
                writer.println(item);
            }
        }
    }
    
    private static void loadPurchases(User user, String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            reader.readLine(); // تخطي العنوان
            
            String line;
            while ((line = reader.readLine()) != null) {
                user.addOwnedItem(line);
            }
        }
    }
    
    // ========== تحديث الليدربورد ==========
    private static void updateLeaderboard(User user) throws IOException {
        String leaderboardFile = DATA_DIR + "leaderboard.csv";
        
        Map<String, User> leaderboardData = new HashMap<>();
        
        // تحميل الليدربورد الحالي
        File file = new File(leaderboardFile);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(leaderboardFile))) {
                reader.readLine(); // تخطي العنوان
                
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 3) {
                        String name = parts[0];
                        
                        User tempUser = new User(name, 0); 
                        
                        try {
                            tempUser.setLevel(Integer.parseInt(parts[1]));
                            tempUser.setPoints(Integer.parseInt(parts[2]));
                            leaderboardData.put(name, tempUser);
                        } catch (NumberFormatException e) {
                            // تجاهل السجلات الفاسدة
                        }
                    }
                }
            }
        }
        
        // تحديث/إضافة المستخدم الحالي
        leaderboardData.put(user.getName(), user);
        
        // حفظ الليدربورد الجديد
        try (PrintWriter writer = new PrintWriter(leaderboardFile)) {
            writer.println("username,level,points"); 
            
            leaderboardData.entrySet().stream()
                .map(Map.Entry::getValue)
                .sorted(Comparator
                    .comparingInt(User::getLevel).reversed() 
                    .thenComparingInt(User::getPoints).reversed()
                    .thenComparing(User::getName))
                .forEach(u -> writer.printf("%s,%d,%d%n", u.getName(), u.getLevel(), u.getPoints()));
        }
    }
    
    // ========== الحصول على جميع المستخدمين (أسماء) ==========
    public static List<String> getAllUsers() {
        List<String> users = new ArrayList<>();
        File usersDir = new File(USERS_DIR);
        
        if (usersDir.exists() && usersDir.isDirectory()) {
            File[] userDirs = usersDir.listFiles(File::isDirectory);
            if (userDirs != null) {
                for (File dir : userDirs) {
                    users.add(dir.getName().replace("_", " ")); 
                }
            }
        }
        
        return users;
    }

    // ========== تحميل جميع المستخدمين الحقيقيين ==========
    public static List<User> loadAllUsers() {
        List<User> users = new ArrayList<>();
        List<String> usernames = getAllUsers(); 
        
        // ✅ لا تطبع أي رسائل هنا
        
        for (String username : usernames) {
            setCurrentLoadingUser(null); // لا نريد رسائل ترحيب لمستخدمي الـ Leaderboard
            User user = loadUser(username); 
            if (user != null) {
                // ✅ إنشاء نسخة نظيفة للـ Leaderboard بدون تاريخ
                User cleanUser = new User(user.getName(), user.getFamilyMembers());
                cleanUser.setPoints(user.getPoints());
                cleanUser.setLevel(user.getLevel());
                
                // نسخ البادجات فقط (لا ننسخ التاريخ)
                if (user.getBadges() != null) {
                    for (String badge : user.getBadges()) {
                        cleanUser.addBadge(badge);
                    }
                }
                
                users.add(cleanUser);
            }
        }
        
        return users;
    }
    
    // ========== حذف مستخدم ==========
    public static boolean deleteUser(String username) {
        try {
            String userDir = USERS_DIR + username.toLowerCase().replace(" ", "_") + "/";
            File dir = new File(userDir);
            
            if (dir.exists()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        file.delete();
                    }
                }
                return dir.delete();
            }
            return false;
        } catch (Exception e) {
            System.out.println("❌ Error deleting user: " + e.getMessage());
            return false;
        }
    }
    
    // ========== نسخ احتياطي ==========
    public static void createBackup() throws IOException {
        String backupDir = DATA_DIR + "backups/backup_" + 
                          LocalDate.now().toString().replace("-", "_") + "/";
        new File(backupDir).mkdirs();
        
        copyDirectory(new File(USERS_DIR), new File(backupDir + "users/"));
        copyFile(new File(DATA_DIR + "leaderboard.csv"), 
                new File(backupDir + "leaderboard.csv"));
        
        System.out.println("✅ Backup created at: " + backupDir);
    }
    
    private static void copyDirectory(File source, File target) throws IOException {
        if (!target.exists()) {
            target.mkdirs();
        }
        
        File[] files = source.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    copyDirectory(file, new File(target, file.getName()));
                } else {
                    copyFile(file, new File(target, file.getName()));
                }
            }
        }
    }
    
    private static void copyFile(File source, File target) throws IOException {
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
    }
    
    // ========== إحصائيات النظام ==========
    public static String getSystemStats() {
        StringBuilder stats = new StringBuilder();
        
        File usersDir = new File(USERS_DIR);
        
        int userCount = 0;
        long totalSize = 0;
        
        if (usersDir.exists()) {
            File[] users = usersDir.listFiles(File::isDirectory);
            userCount = users != null ? users.length : 0;
            
            for (File userDir : users != null ? users : new File[0]) {
                totalSize += getFolderSize(userDir);
            }
        }
        
        stats.append("📊 SYSTEM STATISTICS\n");
        stats.append("═".repeat(30)).append("\n");
        stats.append("👥 Total Users: ").append(userCount).append("\n");
        stats.append("💾 Total Data Size: ").append(totalSize / 1024).append(" KB\n");
        stats.append("📅 Last Backup: ").append(getLastBackupDate()).append("\n");
        
        return stats.toString();
    }
    
    private static long getFolderSize(File folder) {
        long size = 0;
        File[] files = folder.listFiles();
        
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    size += file.length();
                } else if (file.isDirectory()) {
                    size += getFolderSize(file);
                }
            }
        }
        
        return size;
    }
    
    private static String getLastBackupDate() {
        File backupsDir = new File(DATA_DIR + "backups/");
        if (!backupsDir.exists()) return "Never";
        
        File[] backups = backupsDir.listFiles(File::isDirectory);
        if (backups == null || backups.length == 0) return "Never";
        
        Arrays.sort(backups, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
        return backups[0].getName().replace("backup_", "").replace("_", "-");
    }
    
    // ========== دوال التحكم بالرسائل ==========
    
    public static void setShowLoadMessages(boolean show) {
        SHOW_LOAD_MESSAGES = show;
    }
    
    public static void setCurrentLoadingUser(String username) {
        currentLoadingUser = username;
    }
    
    private static boolean isCurrentUser(String username) {
        return currentLoadingUser != null && 
               currentLoadingUser.equalsIgnoreCase(username);
    }
}