package AppReward;

import AppData.User;
import java.util.ArrayList;
import java.util.List;

public class ShopSystem {
    private List<ShopItem> availableItems;
    
    public ShopSystem() {
        availableItems = new ArrayList<>();
        initializeShopItems();
    }
    
    private void initializeShopItems() {
        // فئة: الخصومات
        availableItems.add(new ShopItem(
            "10% Water Discount", 
            "Get 10% discount on your next water bill", 
            100, 
            "DISCOUNT", 
            "💧", 
            1
        ));
        
        availableItems.add(new ShopItem(
            "15% Energy Discount", 
            "Get 15% discount on your next electricity bill", 
            150, 
            "DISCOUNT", 
            "⚡", 
            2
        ));
        
        availableItems.add(new ShopItem(
            "20% Eco Bundle", 
            "20% discount on both water and energy", 
            200, 
            "DISCOUNT", 
            "💰", 
            3
        ));
        
        // فئة: الألقاب
        availableItems.add(new ShopItem(
            "Eco King Title", 
            "Special title displayed on leaderboard", 
            250, 
            "TITLE", 
            "👑", 
            4
        ));
        
        availableItems.add(new ShopItem(
            "Water Guardian", 
            "Title for water conservation champions", 
            180, 
            "TITLE", 
            "💧", 
            5
        ));
        
        availableItems.add(new ShopItem(
            "Energy Master", 
            "Title for energy saving experts", 
            200, 
            "TITLE", 
            "⚡", 
            6
        ));
        
        // فئة: الميزات
        availableItems.add(new ShopItem(
            "Gold Profile Border", 
            "Special gold border for your profile", 
            120, 
            "FEATURE", 
            "⭐", 
            7
        ));
        
        availableItems.add(new ShopItem(
            "VIP Badge", 
            "Exclusive VIP badge on your profile", 
            200, 
            "FEATURE", 
            "🏆", 
            8
        ));
        
        availableItems.add(new ShopItem(
            "Advanced Statistics", 
            "Access to detailed consumption statistics", 
            180, 
            "FEATURE", 
            "📊", 
            9
        ));
        
        // فئة: التبرعات البيئية
        availableItems.add(new ShopItem(
            "Plant a Tree", 
            "We'll plant a tree in your name", 
            300, 
            "DONATION", 
            "🌳", 
            10
        ));
        
        availableItems.add(new ShopItem(
            "Clean Ocean Initiative", 
            "Support ocean cleanup projects", 
            250, 
            "DONATION", 
            "🌊", 
            11
        ));
        
        availableItems.add(new ShopItem(
            "Wildlife Protection", 
            "Help protect endangered species", 
            400, 
            "DONATION", 
            "🐾", 
            12
        ));
        
        // فئة: الباقات
        availableItems.add(new ShopItem(
            "Starter Bundle", 
            "Water discount + Profile border", 
            200, 
            "BUNDLE", 
            "🎁", 
            13
        ));
        
        availableItems.add(new ShopItem(
            "Pro Bundle", 
            "All discounts + VIP badge", 
            500, 
            "BUNDLE", 
            "🚀", 
            14
        ));
        
        availableItems.add(new ShopItem(
            "Eco Master Bundle", 
            "Everything in the shop", 
            1000, 
            "BUNDLE", 
            "🌟", 
            15
        ));
    }
    
    public void displayShop(User user) {
        System.out.println("\n" + "🛒".repeat(30));
        System.out.println("          🌿 ECO TRACKER SHOP 🌿");
        System.out.println("🛒".repeat(30));
        
        System.out.println("👤 Player: " + user.getName());
        System.out.println("💰 Your Coins: " + user.getPoints());
        System.out.println("=".repeat(60));
        
        String currentCategory = "";
        int itemNumber = 1;
        
        for (ShopItem item : availableItems) {
            // عرض اسم الفئة إذا تغيرت
            if (!item.getType().equals(currentCategory)) {
                currentCategory = item.getType();
                System.out.println("\n" + getCategoryDisplayName(currentCategory) + ":");
                System.out.println("-".repeat(40));
            }
            
            // التحقق من حالة الشراء
            boolean canAfford = user.getPoints() >= item.getPrice();
            boolean alreadyOwned = user.getOwnedItems().contains(item.getName());
            
            String status = "";
            if (alreadyOwned) {
                status = "✅ OWNED";
            } else if (canAfford) {
                status = "💰 BUY NOW";
            } else {
                status = "💸 Need " + (item.getPrice() - user.getPoints()) + " more";
            }
            
            System.out.printf("%2d. %s %-25s %-6d coins %s%n",
                itemNumber,
                item.getIcon(),
                item.getName(),
                item.getPrice(),
                status);
            
            if (!alreadyOwned) {
                System.out.println("     📝 " + item.getDescription());
            }
            
            itemNumber++;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("💡 How to buy: Enter item number (1-" + availableItems.size() + ")");
        System.out.println("=".repeat(60));
    }
    
    public boolean purchaseItem(User user, int itemNumber) {
        // التحقق من الرقم
        if (itemNumber < 1 || itemNumber > availableItems.size()) {
            System.out.println("❌ Invalid item number! Choose 1-" + availableItems.size());
            return false;
        }
        
        ShopItem item = availableItems.get(itemNumber - 1);
        
        // التحقق إذا كان مملوكاً مسبقاً
        if (user.getOwnedItems().contains(item.getName())) {
            System.out.println("❌ You already own: " + item.getName());
            System.out.println("   Check your inventory!");
            return false;
        }
        
        // التحقق من الرصيد
        if (user.getPoints() < item.getPrice()) {
            System.out.println("❌ Not enough coins!");
            System.out.println("   Item price: " + item.getPrice() + " coins");
            System.out.println("   Your coins: " + user.getPoints() + " coins");
            System.out.println("   You need: " + (item.getPrice() - user.getPoints()) + " more coins");
            return false;
        }
        
        // عملية الشراء
        int oldCoins = user.getPoints();
        user.setPoints(oldCoins - item.getPrice());
        user.addOwnedItem(item.getName());
        
        System.out.println("\n" + "🎉".repeat(20));
        System.out.println("          PURCHASE SUCCESSFUL!");
        System.out.println("🎉".repeat(20));
        System.out.println("✅ Item: " + item.getIcon() + " " + item.getName());
        System.out.println("💰 Price: " + item.getPrice() + " coins");
        System.out.println("💳 Coins before: " + oldCoins);
        System.out.println("💳 Coins after: " + user.getPoints());
        
        // تطبيق ميزة العنصر
        applyItemFeature(user, item);
        
        return true;
    }
    
    private void applyItemFeature(User user, ShopItem item) {
        System.out.println("\n✨ APPLYING ITEM FEATURE:");
        
        switch (item.getType()) {
            case "TITLE":
                user.addBadge(item.getName());
                System.out.println("   🏷️ Title added to your profile!");
                break;
                
            case "DISCOUNT":
                String code = generateDiscountCode(item.getName());
                System.out.println("   🎫 Discount code: " + code);
                System.out.println("   📅 Valid for 30 days");
                break;
                
            case "FEATURE":
                System.out.println("   ⭐ Feature unlocked!");
                System.out.println("   Check your profile to see it!");
                break;
                
            case "DONATION":
                System.out.println("   🌍 Thank you for your donation!");
                System.out.println("   Certificate: ECO-" + item.getId() + "-" + user.getName());
                break;
                
            case "BUNDLE":
                System.out.println("   🎁 Bundle features activated!");
                break;
        }
    }
    
    private String generateDiscountCode(String itemName) {
        String prefix = "ECO";
        
        // تنظيف الاسم أولاً
        String cleanedName = itemName.replaceAll("[^A-Za-z]", ""); // السماح بحروف كبيرة وصغيرة
        
        // إذا كان الاسم فارغاً بعد التنظيف
        if (cleanedName.isEmpty()) {
            cleanedName = "DSC"; // قيمة افتراضية
        }
        
        // أخذ أول 3 حروف من الاسم المنظف
        String nameCode = cleanedName.substring(0, Math.min(3, cleanedName.length())).toUpperCase();
        
        // توليد رقم عشوائي مكون من 4 أرقام
        int randomNum = 1000 + (int)(Math.random() * 9000); // رقم بين 1000 و 9999
        
        return prefix + nameCode + randomNum;
    }
    
    public List<ShopItem> getAffordableItems(User user) {
        List<ShopItem> affordable = new ArrayList<>();
        for (ShopItem item : availableItems) {
            if (user.getPoints() >= item.getPrice() && 
                !user.getOwnedItems().contains(item.getName())) {
                affordable.add(item);
            }
        }
        return affordable;
    }
    
    public List<ShopItem> getItemsByCategory(String category) {
        List<ShopItem> categoryItems = new ArrayList<>();
        for (ShopItem item : availableItems) {
            if (item.getType().equals(category)) {
                categoryItems.add(item);
            }
        }
        return categoryItems;
    }
    
    public ShopItem getItemById(int id) {
        for (ShopItem item : availableItems) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }
    
    public ShopItem getItemByName(String name) {
        for (ShopItem item : availableItems) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }
    
    public int getTotalItemsCount() {
        return availableItems.size();
    }
    
    public int getCategoryItemsCount(String category) {
        int count = 0;
        for (ShopItem item : availableItems) {
            if (item.getType().equals(category)) {
                count++;
            }
        }
        return count;
    }
    
    public void displayShopStats(User user) {
        System.out.println("\n" + "📊".repeat(20));
        System.out.println("     SHOP STATISTICS");
        System.out.println("📊".repeat(20));
        
        System.out.println("👤 Player: " + user.getName());
        System.out.println("💰 Coins: " + user.getPoints());
        System.out.println("=".repeat(40));
        
        System.out.println("🏪 Shop Overview:");
        System.out.println("   Total items: " + getTotalItemsCount());
        System.out.println("   💧 Discounts: " + getCategoryItemsCount("DISCOUNT"));
        System.out.println("   👑 Titles: " + getCategoryItemsCount("TITLE"));
        System.out.println("   ⭐ Features: " + getCategoryItemsCount("FEATURE"));
        System.out.println("   🌍 Donations: " + getCategoryItemsCount("DONATION"));
        System.out.println("   🎁 Bundles: " + getCategoryItemsCount("BUNDLE"));
        
        System.out.println("\n🎯 Your Status:");
        System.out.println("   Items owned: " + user.getOwnedItems().size());
        System.out.println("   Can afford: " + getAffordableItems(user).size() + " items");
        
        List<ShopItem> affordable = getAffordableItems(user);
        if (!affordable.isEmpty()) {
            System.out.println("\n💰 Affordable items:");
            for (ShopItem item : affordable) {
                System.out.println("   • " + item.getIcon() + " " + item.getName() + 
                                 " (" + item.getPrice() + " coins)");
            }
        }
    }
    
    private String getCategoryDisplayName(String category) {
        switch (category) {
            case "DISCOUNT": return "💧 DISCOUNTS & VOUCHERS";
            case "TITLE": return "👑 TITLES & BADGES";
            case "FEATURE": return "⭐ SPECIAL FEATURES";
            case "DONATION": return "🌍 ENVIRONMENTAL DONATIONS";
            case "BUNDLE": return "🎁 VALUE BUNDLES";
            default: return category;
        }
    }
    
    public void closeScanner() {
        // لا يوجد Scanner هنا
    }
    
    public int getTotalSpentByUser(String username) {
        // هذه دالة بسيطة، يمكن تطويرها لاحقاً
        // لحساب إجمالي ما أنفقه مستخدم معين
        return 0;
    }
}