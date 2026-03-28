package Main;

import java.time.LocalDate;
import java.util.Scanner;
import java.util.List;

import AppData.User;
import AppData.ConsumptionRecord;
import AppAction.ConsumptionService; 
import AppData.History;
import AppLogic.RewardSystem;
import AppLogic.Leaderboard;
import AppLogic.DataManager;
import AppReward.ShopSystem;
import AppReward.ShopItem;

public class Mainprog {
    
    private static User currentUser;
    private static RewardSystem rewardSystem;
    private static Leaderboard leaderboard;
    private static ShopSystem shopSystem;
    private static ConsumptionService consumptionService; 
    private static Scanner scanner;
    
    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        System.out.println("🚀 Starting Eco Tracker Game...");
        
        showWelcomeScreen();
        
        if (currentUser != null) {
            runMainMenu();
        }
        
        shutdownApplication();
    }
    
    private static void showWelcomeScreen() {
        clearScreen();
        System.out.println("\n" + "=".repeat(50));
        System.out.println("        🌿 ECO TRACKER GAME");
        System.out.println("=".repeat(50));
        
        while (true) {
            System.out.println("\n1. 🎮 Play Now (New Player)");
            System.out.println("2. 🔄 Load Saved Game");
            System.out.println("3. 🚪 Exit");
            
            System.out.print("\n👉 Select: ");
            int choice = getIntInput();
            
            switch (choice) {
                case 1:
                    if (createNewPlayer()) return;
                    break;
                case 2:
                    if (loadPlayer()) return;
                    break;
                case 3:
                    System.out.println("\n👋 Goodbye!");
                    System.exit(0);
                default:
                    System.out.println("❌ Invalid choice");
            }
        }
    }
    
 // داخل كلاس Mainprog.java

    private static boolean createNewPlayer() {
        clearScreen();
        System.out.println("\n" + "✨".repeat(20));
        System.out.println("    CREATE NEW PLAYER");
        System.out.println("✨".repeat(20));
        
        System.out.print("\n🎮 Player name: ");
        String name = scanner.nextLine();
        
        // التحقق من وجود اللاعب (لا تغيير)
        if (DataManager.loadUser(name) != null) {
            System.out.println("🎯 Player exists! Loading instead...");
            currentUser = DataManager.loadUser(name);
        } else {
            // 1. إدخال عدد أفراد العائلة
            System.out.print("👥 Family members: ");
            int members = getIntInput();
            if (members < 1) members = 1;
            
            // 2. *** إدخال وتثبيت الأهداف اليومية الجديدة ***
            System.out.println("\n🎯 Please set your initial daily goals (per person):");
            
            System.out.print("   💧 Water goal (Liters/person, e.g., 100): ");
            double waterGoal = getDoubleInput();
            // ضمان قيمة منطقية، إذا كانت غير صالحة نستخدم 100 كهدف افتراضي.
            if (waterGoal <= 0) waterGoal = 100.0; 
            
            System.out.print("   ⚡ Energy goal (kWh/person, e.g., 6): ");
            double energyGoal = getDoubleInput();
            // ضمان قيمة منطقية، إذا كانت غير صالحة نستخدم 6 كهدف افتراضي.
            if (energyGoal <= 0) energyGoal = 6.0; 
            
            // 3. إنشاء كائن المستخدم وتعيين الأهداف
            currentUser = new User(name, members);
            currentUser.setDailyWaterGoal(waterGoal);
            currentUser.setDailyEnergyGoal(energyGoal);
            
            // 4. رسالة الترحيب والمكافأة الأولية
            currentUser.addPoints(100);
            System.out.println("\n🎉 Welcome, " + name + "!");
            System.out.println("💰 Starting coins: 100");
            System.out.println("✅ Initial Goals set: Water " + waterGoal + " L | Energy " + energyGoal + " kWh");
        }
        
        initializeSystems();
        pressEnterToContinue();
        return true;
    }
    private static boolean loadPlayer() {
        List<String> players = DataManager.getAllUsers();
        
        if (players.isEmpty()) {
            System.out.println("\n📭 No saved games found!");
            System.out.println("🎮 Create a new player instead!");
            pressEnterToContinue();
            return false;
        }
        
        clearScreen();
        System.out.println("\n" + "📂".repeat(20));
        System.out.println("    LOAD GAME");
        System.out.println("📂".repeat(20));
        
        System.out.println("\n🎮 Saved Players:");
        for (int i = 0; i < players.size(); i++) {
            System.out.println((i+1) + ". " + players.get(i));
        }
        
        System.out.print("\n👉 Select player: ");
        int choice = getIntInput();
        
        if (choice > 0 && choice <= players.size()) {
            currentUser = DataManager.loadUser(players.get(choice-1));
            System.out.println("\n✨ Welcome back, " + currentUser.getName() + "!");
            System.out.println("💰 Your coins: " + currentUser.getPoints());
            
            initializeSystems();
            pressEnterToContinue();
            return true;
        }
        
        System.out.println("❌ Invalid choice");
        return false;
    }
    
 // داخل دالة initializeSystems() في Mainprog.java

    private static void initializeSystems() {
        rewardSystem = new RewardSystem();
        shopSystem = new ShopSystem();
        consumptionService = new ConsumptionService(currentUser);
        
        // 1. جلب قائمة بجميع كائنات المستخدمين الحقيقيين من مدير البيانات
        List<User> allRegisteredUsers = DataManager.loadAllUsers(); 
        
        // 2. تهيئة الليدربورد بتمرير القائمة 
        // (Leaderboard سيضيف المستخدمين الافتراضيين تلقائياً إن لم يوجدوا)
        leaderboard = new Leaderboard(allRegisteredUsers);
        
        // 3. تحديث الليدربورد ببيانات المستخدم الحالي للتأكد من تصنيفه الصحيح
        leaderboard.update(currentUser);
    }
    
    private static void runMainMenu() {
        boolean playing = true;
        
        while (playing) {
            clearScreen();
            showMainMenu();
            
            int choice = getIntInput();
            
            switch (choice) {
                case 1: addConsumption(); break;
                case 2: viewHistory(); break;
                case 3: viewProfile(); break;
                case 4: viewLeaderboard(); break;
                case 5: showRewards(); break;
                case 6: visitShop(); break;
                case 7: dailyChallenge(); break;
                case 8: settingsMenu(); break;
                case 9: saveAndExit(); playing = false; break;
                case 0: quickExit(); playing = false; break;
                default: System.out.println("❌ Invalid choice"); pressEnterToContinue();
            }
        }
    }
    
    private static void showMainMenu() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("          🌿 ECO TRACKER GAME 🌿");
        System.out.println("=".repeat(60));
        
        System.out.println("👤 Player: " + currentUser.getName());
        System.out.println("💰 Coins: " + currentUser.getPoints());
        System.out.println("🏆 Level: " + currentUser.getLevel());
        System.out.println("📅 Records: " + currentUser.getHistory().getRecordCount());
        
        System.out.println("\n📊 CONSUMPTION TRACKING");
        System.out.println("   1. 💧 Add Water/Energy Record");
        System.out.println("   2. 📜 View History & Stats");
        
        System.out.println("\n🎮 GAME FEATURES");
        System.out.println("   3. 👤 View Profile");
        System.out.println("   4. 🏆 Leaderboard");
        System.out.println("   5. 🏅 Rewards & Badges");
        System.out.println("   6. 🛒 Shop (" + shopSystem.getTotalItemsCount() + " items)");
        System.out.println("   7. 🎯 Daily Challenge");
        
        System.out.println("\n⚙ SETTINGS & EXIT");
        System.out.println("   8. ⚙ Settings");
        System.out.println("   9. 💾 Save & Exit");
        System.out.println("   0. 🏃 Quick Exit");
        
        System.out.print("\n🎯 Your choice: ");
    }
    
    private static void addConsumption() {
        clearScreen();
        System.out.println("\n" + "📝".repeat(20));
        System.out.println("    ADD CONSUMPTION");
        System.out.println("📝".repeat(20));
        
        // 1. اختيار النوع
        System.out.println("\nSelect type:");
        System.out.println("1. 💧 Water (Liters)");
        System.out.println("2. ⚡ Energy (kWh)");
        System.out.print("👉 Select: ");
        
        int typeChoice = getIntInput();
        if (typeChoice < 1 || typeChoice > 2) {
            System.out.println("❌ Invalid choice");
            pressEnterToContinue();
            return;
        }
        
        ConsumptionRecord.ConsumptionType type = (typeChoice == 1) 
            ? ConsumptionRecord.ConsumptionType.WATER 
            : ConsumptionRecord.ConsumptionType.ENERGY;
            
        // 2. اختيار طريقة الإدخال
        System.out.println("\nSelect input method for " + type + ":");
        System.out.println("1. 🔢 Enter precise amount");
        System.out.println("2. ⭐ Select usage level (High/Normal/Low)");
        System.out.print("👉 Select: ");
        
        int inputMethod = getIntInput();
        
        Object inputData = null; 
        
        if (inputMethod == 1) {
            // الإدخال بالكمية الرقمية
            System.out.print("Enter amount: ");
            double amount = getDoubleInput();
            if (amount <= 0) {
                System.out.println("❌ Amount must be positive");
                pressEnterToContinue();
                return;
            }
            inputData = amount;
            
        } else if (inputMethod == 2) {
            // الإدخال بالمستوى الوصفي
            displayLevelGuide(type);
            inputData = promptForUserLevel();
            if (inputData == null) {
                System.out.println("❌ Invalid level choice");
                pressEnterToContinue();
                return;
            }
            
        } else {
            System.out.println("❌ Invalid input method choice");
            pressEnterToContinue();
            return;
        }
        
        // 🔥 🔥 🔥 **الحل: إنشاء خدمة جديدة كل مرة** 🔥 🔥 🔥
        LocalDate today = LocalDate.now();
        
        // ✅ 1. إنشاء consumptionService جديد
        consumptionService = new ConsumptionService(currentUser);
        
        // ✅ 2. معالجة السجل
        ConsumptionRecord newRecord = consumptionService.processNewConsumption(type, inputData, today);
        
        if (newRecord == null) {
            System.out.println("❌ Failed to add consumption record");
            pressEnterToContinue();
            return;
        }
        
        System.out.println("\n✅ Record added successfully!");
        System.out.println("📊 Type: " + type);
        System.out.println("📈 Amount recorded: " + newRecord.getAmount() + " (Calculated)");
        System.out.println("💰 Your current coins: " + currentUser.getPoints());
        
        leaderboard.update(currentUser);
        
        pressEnterToContinue();
    }
    
    // =====================================================================
    // *** دالة جديدة لعرض جدول الإرشاد ***
    // =====================================================================
 // داخل كلاس Mainprog.java

 // داخل كلاس Mainprog.java

       private static void displayLevelGuide(ConsumptionRecord.ConsumptionType type) {
        int members = currentUser.getFamilyMembers();
        String unit = (type == ConsumptionRecord.ConsumptionType.WATER) ? "Liters" : "kWh"; 
        
        // استخدام هدف المستخدم الحالي (لجعل الجدول ديناميكياً)
        double userDailyGoalPerPerson;
        if (type == ConsumptionRecord.ConsumptionType.WATER) {
            userDailyGoalPerPerson = currentUser.getDailyWaterGoal();
        } else {
            userDailyGoalPerPerson = currentUser.getDailyEnergyGoal();
        }
        
        double totalGoalForFamily = userDailyGoalPerPerson * members;
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("⭐ USAGE LEVEL INPUT GUIDE (for a family of " + members + " members)");
        System.out.println("=".repeat(60));
        System.out.printf("| %-20s | %-15s | %-17s |\n", "Descriptive Level", "Multiplier", "Total Estimated Amount (" + unit + ")"); 
        System.out.println("|" + "-".repeat(60) + "|");
        
        // الآن، جميع الحسابات ستعتمد على totalGoalForFamily
        
        // LOW_USAGE (0.5)
        double low = 0.5 * totalGoalForFamily;
        System.out.printf("| %-20s | %-15s | %-17.1f |\n", 
            ConsumptionRecord.UserLevel.LOW_USAGE.toString(), "0.5x", low);
        
        // MODERATE_LOW (0.8)
        double modLow = 0.8 * totalGoalForFamily;
        System.out.printf("| %-20s | %-15s | %-17.1f |\n", 
            ConsumptionRecord.UserLevel.MODERATE_LOW.toString(), "0.8x", modLow);
        
        // NORMAL (1.0)
        double normal = 1.0 * totalGoalForFamily;
        System.out.printf("| %-20s | %-15s | %-17.1f |\n", 
            ConsumptionRecord.UserLevel.NORMAL.toString(), "1.0x (Target)", normal);
            
        // MODERATE_HIGH (1.3)
        double modHigh = 1.3 * totalGoalForFamily;
        System.out.printf("| %-20s | %-15s | %-17.1f |\n", 
            ConsumptionRecord.UserLevel.MODERATE_HIGH.toString(), "1.3x", modHigh);
            
        // HIGH_USAGE (1.8)
        double high = 1.8 * totalGoalForFamily;
        System.out.printf("| %-20s | %-15s | %-17.1f |\n", 
            ConsumptionRecord.UserLevel.HIGH_USAGE.toString(), "1.8x", high);
        
        System.out.println("=" + "=".repeat(58) + "=");
        System.out.println("Note: Values are estimated based on your current Goal: " + userDailyGoalPerPerson + " " + unit + "/person.");
        System.out.println("".repeat(60) + "\n");
    }
    // --------------------------------------------------------------------------
    // التعديل على الدالة promptForUserLevel() لتعرض القائمة بالعربية/الإنجليزية
    private static ConsumptionRecord.UserLevel promptForUserLevel() {
        System.out.println("⭐ Select Usage Level:");
        System.out.println("1. " + ConsumptionRecord.UserLevel.LOW_USAGE + " (Very Low)");
        System.out.println("2. " + ConsumptionRecord.UserLevel.MODERATE_LOW + " (Below Average)");
        System.out.println("3. " + ConsumptionRecord.UserLevel.NORMAL + " (Normal/Ideal)");
        System.out.println("4. " + ConsumptionRecord.UserLevel.MODERATE_HIGH + " (Above Average)");
        System.out.println("5. " + ConsumptionRecord.UserLevel.HIGH_USAGE + " (Very High)");
        // ... بقية الكود كما هو
    
        
        System.out.print("\n👉 Select Level: ");
        int levelChoice = getIntInput();
        
        switch (levelChoice) {
            case 1: return ConsumptionRecord.UserLevel.LOW_USAGE;
            case 2: return ConsumptionRecord.UserLevel.MODERATE_LOW;
            case 3: return ConsumptionRecord.UserLevel.NORMAL;
            case 4: return ConsumptionRecord.UserLevel.MODERATE_HIGH;
            case 5: return ConsumptionRecord.UserLevel.HIGH_USAGE;
            default: return null; 
        }
    }
    
    private static void viewHistory() {
        clearScreen();
        System.out.println("\n" + "📊".repeat(20));
        System.out.println("    CONSUMPTION HISTORY");
        System.out.println("📊".repeat(20));
        	
        History history = currentUser.getHistory();
        List<ConsumptionRecord> records = history.getAllRecords();
        
        if (records.isEmpty()) {
            System.out.println("\n📭 No consumption records yet.");
            System.out.println("🎮 Add your first record to start tracking!");
        } else {
            System.out.println("\n📅 All Records (" + records.size() + " total):");
            System.out.println("-".repeat(75));
            
            // ** تم تغيير رؤوس الأعمدة إلى الإنجليزية **
            System.out.printf("| %-10s | %-8s | %-12s | %-16s | %-15s |\n", 
                "Date", "Type", "Total Amount", "Amount Per Person", "Input Source");
            System.out.println("|" + "-".repeat(75) + "|");
         
            double totalWater = 0;
            double totalEnergy = 0;
            int waterCount = 0;
            int energyCount = 0;
            
            for (ConsumptionRecord record : records) {
                double perPerson = record.getAmount() / currentUser.getFamilyMembers(); 
                
                String inputSource = (record.getUserLevelInput() == ConsumptionRecord.UserLevel.UNKNOWN) ? 
                                      "Manual (Amount)" : record.getUserLevelInput().toString();
                
                System.out.printf("| %-10s | %-8s | %-12.1f | %-16.1f | %-15s |\n",
                    record.getDate().toString(), 
                    record.getType().toString(), 
                    record.getAmount(), 
                    perPerson, 
                    inputSource);

                if (record.getType() == ConsumptionRecord.ConsumptionType.WATER) {
                    totalWater += record.getAmount();
                    waterCount++;
                } else {
                    totalEnergy += record.getAmount();
                    energyCount++;
                }
            }
            
            System.out.println("-".repeat(70));
            System.out.println("\n📈 Statistics:");
            if (waterCount > 0) {
                System.out.printf("💧 Average water: %.1f L/person%n", 
                    totalWater / waterCount / currentUser.getFamilyMembers());
            }
            if (energyCount > 0) {
                System.out.printf("⚡ Average energy: %.1f kWh/person%n",
                    totalEnergy / energyCount / currentUser.getFamilyMembers());
            }
            
            System.out.println("\n🎯 Compared to your goals:");
            System.out.printf("💧 Water goal: %.1f L/person%n", currentUser.getDailyWaterGoal());
            System.out.printf("⚡ Energy goal: %.1f kWh/person%n", currentUser.getDailyEnergyGoal());
        }
        
        pressEnterToContinue();
    }
    
    private static void viewProfile() {
        clearScreen();
        System.out.println("\n" + "👤".repeat(20));
        System.out.println("    PLAYER PROFILE");
        System.out.println("👤".repeat(20));
        
        System.out.println("\n📋 Basic Info:");
        System.out.println("   Name: " + currentUser.getName());
        System.out.println("   Family: " + currentUser.getFamilyMembers() + " members");
        
        System.out.println("\n💰 Economy:");
        System.out.println("   Coins: " + currentUser.getPoints());
        System.out.println("   Level: " + currentUser.getLevel());
        
        System.out.println("\n📊 Stats:");
        System.out.println("   Total records: " + currentUser.getHistory().getRecordCount());
        
        List<String> badges = currentUser.getBadges();
        if (!badges.isEmpty()) {
            System.out.println("\n🏅 Badges (" + badges.size() + "):");
            for (String badge : badges) {
                System.out.println("   ✨ " + badge);
            }
        }
        
        List<String> items = currentUser.getOwnedItems();
        if (!items.isEmpty()) {
            System.out.println("\n🛒 Purchased items (" + items.size() + "):");
            for (String item : items) {
                System.out.println("   ✅ " + item);
            }
        }
        
        // تقدم المستوى
        int nextLevel = currentUser.getLevel() + 1;
        int pointsNeeded = nextLevel * 100 - currentUser.getPoints();
        if (pointsNeeded > 0) {
            System.out.println("\n📈 Progress to Level " + nextLevel + ":");
            System.out.println("   Need " + pointsNeeded + " more coins");
        }
        
        pressEnterToContinue();
    }
    
    private static void viewLeaderboard() {
        clearScreen();
        
        // 🚨 الخطوة الإضافية الحاسمة:
        // نضمن إعادة تحميل بيانات جميع المستخدمين والفرز بالبيانات الأحدث قبل العرض.
        leaderboard.update(currentUser);
        
        leaderboard.show(currentUser);
        pressEnterToContinue();
    }
    
    private static void showRewards() {
        clearScreen();
        rewardSystem.showRewardSummary(currentUser);
        pressEnterToContinue();
    }
    
    private static void visitShop() {
        clearScreen();
        System.out.println("\n" + "🛒".repeat(25));
        System.out.println("     ECO GAME SHOP");
        System.out.println("🛒".repeat(25));
        
        shopSystem.displayShop(currentUser);
        
        System.out.println("\n1. 🎁 Buy item by number");
        System.out.println("2. 💰 View affordable items");
        System.out.println("3. 📦 My purchases");
        System.out.println("4. 📊 Shop stats");
        System.out.println("5. ↩ Back to main menu");
        
        System.out.print("\n👉 Select: ");
        int choice = getIntInput();
        
        switch (choice) {
            case 1: buyItem(); break;
            case 2: showAffordableItems(); break;
            case 3: showMyPurchases(); break;
            case 4: showShopStats(); break;
            case 5: return;
            default: System.out.println("❌ Invalid choice");
        }
        
        pressEnterToContinue();
    }
    
    private static void buyItem() {
        System.out.print("\n🎁 Enter item number to buy: ");
        int itemNumber = getIntInput();
        
        if (itemNumber < 1 || itemNumber > shopSystem.getTotalItemsCount()) {
            System.out.println("❌ Invalid item number!");
            return;
        }
        
        boolean success = shopSystem.purchaseItem(currentUser, itemNumber);
        
        if (success) {
            // حفظ بعد الشراء الناجح
            DataManager.saveUser(currentUser);
            leaderboard.update(currentUser);
        }
    }
    
    private static void showAffordableItems() {
        clearScreen();
        System.out.println("\n" + "💰".repeat(20));
        System.out.println("    AFFORDABLE ITEMS");
        System.out.println("💰".repeat(20));
        
        List<ShopItem> affordable = shopSystem.getAffordableItems(currentUser);
        
        if (affordable.isEmpty()) {
            System.out.println("\n💸 You can't afford any items yet!");
            System.out.println("🎮 Complete challenges to earn more coins!");
        } else {
            System.out.println("\n🎯 You can afford " + affordable.size() + " items:");
            System.out.println("-".repeat(40));
            
            for (int i = 0; i < affordable.size(); i++) {
                ShopItem item = affordable.get(i);
                System.out.println((i+1) + ". " + item.getIcon() + " " + item.getName());
                System.out.println("   Price: " + item.getPrice() + " coins");
                System.out.println("   " + item.getDescription());
                System.out.println();
            }
        }
    }
    
    private static void showMyPurchases() {
        List<String> items = currentUser.getOwnedItems();
        
        System.out.println("\n📦 MY PURCHASES:");
        if (items.isEmpty()) {
            System.out.println("🛍 No purchases yet!");
            System.out.println("🎁 Visit the shop to buy your first item!");
        } else {
            System.out.println("Total items: " + items.size());
            System.out.println("-".repeat(30));
            
            for (String item : items) {
                System.out.println("✨ " + item);
            }
        }
    }
    
    private static void showShopStats() {
        shopSystem.displayShopStats(currentUser);
    }
    
    private static void dailyChallenge() {
        clearScreen();
        System.out.println("\n" + "🎯".repeat(20));
        System.out.println("    DAILY CHALLENGE");
        System.out.println("🎯".repeat(20));
        
        LocalDate today = LocalDate.now();
        System.out.println("\n📅 Today: " + today);
        System.out.println("💰 Potential reward: 10-100 coins");
        
        System.out.println("\n🎮 Choose challenge:");
        System.out.println("1. 💧 Save 100L of water today");
        System.out.println("2. ⚡ Use less than 5 kWh energy");
        System.out.println("3. 🌟 Complete both challenges");
        System.out.println("4. 🎰 Random mini-game");
        System.out.println("5. ↩ Back");
        
        System.out.print("\n👉 Select: ");
        int choice = getIntInput();
        
        if (choice == 5) return;
        
        int coinsWon = 0;
        
        switch (choice) {
            case 1:
                coinsWon = 30;
                System.out.println("\n💧 Challenge: Use less than 100L water!");
                System.out.println("✅ Simulating water usage: 85L");
                break;
            case 2:
                coinsWon = 40;
                System.out.println("\n⚡ Challenge: Use less than 5 kWh energy!");
                System.out.println("✅ Simulating energy usage: 4.2 kWh");
                break;
            case 3:
                coinsWon = 80;
                System.out.println("\n🌟 Ultimate eco challenge!");
                System.out.println("✅ Water: 90L | Energy: 4.5 kWh");
                break;
            case 4:
                coinsWon = 10 + (int)(Math.random() * 40);
                System.out.println("\n🎰 Random game!");
                System.out.println("💰 You won: " + coinsWon + " coins!");
                break;
            default:
                System.out.println("❌ Invalid choice");
                pressEnterToContinue();
                return;
        }
        
        if (choice != 4) {
            // ✅ نعطي النقاط بس من غير ما نضيف records وهمية للـ history
            System.out.println("📊 Challenge completed! Coins awarded without affecting your history.");
        }
        
        currentUser.addPoints(coinsWon);
        System.out.println("\n🎉 Challenge completed!");
        System.out.println("💰 Coins won: " + coinsWon);
        System.out.println("💳 Total coins: " + currentUser.getPoints());
        
        // فرصة لمكافأة إضافية
        if (Math.random() > 0.6) {
            int bonus = 15;
            currentUser.addPoints(bonus);
            System.out.println("✨ BONUS! +" + bonus + " extra coins!");
        }
        
        leaderboard.update(currentUser);
        pressEnterToContinue();
    }
    
    private static void settingsMenu() {
        boolean inSettings = true;
        
        while (inSettings) {
            clearScreen();
            System.out.println("\n" + "⚙".repeat(20));
            System.out.println("    SETTINGS");
            System.out.println("⚙".repeat(20));
            
            System.out.println("\n1. 👤 Change player name");
            System.out.println("2. 👥 Update family members");
            System.out.println("3. 🎯 Update daily goals");
            System.out.println("4. 💰 Add coins (for testing)");
            System.out.println("5. 🏅 View upcoming badges");
            System.out.println("6. 💾 Save game now");
            System.out.println("7. 📊 Game information");
            System.out.println("8. ↩ Back to main menu");
            
            System.out.print("\n👉 Select: ");
            int choice = getIntInput();
            
            switch (choice) {
                case 1: changeName(); break;
                case 2: updateFamily(); break;
                case 3: updateGoals(); break;
                case 4: addCoins(); break;
                case 5: showUpcomingBadges(); break;
                case 6: saveGameNow(); break;
                case 7: gameInfo(); break;
                case 8: inSettings = false; break;
                default: System.out.println("❌ Invalid choice"); pressEnterToContinue();
            }
        }
    }
    
    private static void changeName() {
        System.out.print("\n✨ New name: ");
        String newName = scanner.nextLine();
        
        if (!newName.isEmpty()) {
            currentUser.setName(newName);
            System.out.println("✅ Name changed to: " + newName);
        }
        pressEnterToContinue();
    }
    
    private static void updateFamily() {
        System.out.print("\n👥 New family size: ");
        int size = getIntInput();
        
        if (size > 0) {
            currentUser.setFamilyMembers(size);
            System.out.println("✅ Family updated to " + size + " members");
        } else {
            System.out.println("❌ Must be at least 1");
        }
        pressEnterToContinue();
    }
    
    private static void updateGoals() {
        System.out.print("\n🎯 New water goal (L/person): ");
        double waterGoal = getDoubleInput();
        
        System.out.print("🎯 New energy goal (kWh/person): ");
        double energyGoal = getDoubleInput();
        
        if (waterGoal > 0 && energyGoal > 0) {
            currentUser.setDailyWaterGoal(waterGoal);
            currentUser.setDailyEnergyGoal(energyGoal);
            System.out.println("✅ Goals updated!");
            System.out.println("💧 Water: " + waterGoal + " L/person");
            System.out.println("⚡ Energy: " + energyGoal + " kWh/person");
        } else {
            System.out.println("❌ Goals must be positive");
        }
        pressEnterToContinue();
    }
    
    private static void addCoins() {
        System.out.print("\n💰 Coins to add: ");
        int coins = getIntInput();
        
        if (coins > 0) {
            currentUser.addPoints(coins);
            System.out.println("✨ +" + coins + " coins added!");
            System.out.println("💳 Total: " + currentUser.getPoints());
        }
        pressEnterToContinue();
    }
    
    private static void showUpcomingBadges() {
        rewardSystem.showUpcomingBadges(currentUser);
        pressEnterToContinue();
    }
    
    private static void saveGameNow() {
        System.out.print("\n💾 Saving game... ");
        
        if (DataManager.saveUser(currentUser)) {
            System.out.println("✅ Game saved!");
            leaderboard.update(currentUser);
        } else {
            System.out.println("❌ Save failed!");
        }
        
        pressEnterToContinue();
    }
    
    private static void gameInfo() {
        System.out.println("\n🎮 ECO TRACKER GAME");
        System.out.println("=".repeat(30));
        System.out.println("Version: 2.0");
        System.out.println("Shop items: " + shopSystem.getTotalItemsCount());
        System.out.println("Total badges: 12");
        System.out.println("Leaderboard players: " + DataManager.getAllUsers().size());
        System.out.println("\n💡 Tips:");
        System.out.println("- Log daily for bonus coins");
        System.out.println("- Complete challenges for rewards");
        System.out.println("- Buy items from shop to customize");
        pressEnterToContinue();
    }
    
    private static void saveAndExit() {
        System.out.print("\n💾 Save before exiting? (yes/no): ");
        String choice = scanner.nextLine();
        
        if (choice.equalsIgnoreCase("yes")) {
            DataManager.saveUser(currentUser);
            System.out.println("✅ Game saved!");
        }
        
        System.out.println("\n👋 See you soon, " + currentUser.getName() + "!");
    }
    
    private static void quickExit() {
        System.out.println("\n🏃 Quick exit... Progress not saved!");
    }
    
    // Helper methods
    private static int getIntInput() {
        try {
            int input = scanner.nextInt();
            scanner.nextLine();
            return input;
        } catch (Exception e) {
            scanner.nextLine();
            return -1;
        }
    }
    
    private static double getDoubleInput() {
        try {
            double input = scanner.nextDouble();
            scanner.nextLine();
            return input;
        } catch (Exception e) {
            scanner.nextLine();
            return -1;
        }
    }
    
    private static void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("\n".repeat(50));
        }
    }
    
    private static void pressEnterToContinue() {
        System.out.print("\n↵ Press Enter to continue...");
        scanner.nextLine();
    }
    
    private static void shutdownApplication() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("        GAME OVER");
        System.out.println("=".repeat(50));
        
        if (currentUser != null) {
            System.out.println("\n👤 Player: " + currentUser.getName());
            System.out.println("💰 Final coins: " + currentUser.getPoints());
            System.out.println("🏆 Level: " + currentUser.getLevel());
            System.out.println("📊 Records: " + currentUser.getHistory().getRecordCount());
            System.out.println("🎮 Thanks for playing Eco Tracker!");
        }
        
        scanner.close();
        System.out.println("\n🌍 Make every day an eco-day!");
        System.out.println("=".repeat(50));
    }
}