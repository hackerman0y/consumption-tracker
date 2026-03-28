package AppReward;

public class ShopItem {
    private String name;
    private String description;
    private int price;
    private String type; // DISCOUNT, TITLE, FEATURE, DONATION, BUNDLE
    private String icon;
    private int id;
    
    public ShopItem(String name, String description, int price, String type, String icon, int id) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.icon = icon;
        this.id = id;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getPrice() {
        return price;
    }
    
    public String getType() {
        return type;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public int getId() {
        return id;
    }
    
    // يمكن إضافة Setters إذا لزم الأمر
    public void setName(String name) {
        this.name = name;
    }
    
    public void setPrice(int price) {
        this.price = price;
    }
    
    // Method لتحويل البيانات لسطر
    public String toDisplayString() {
        return icon + " " + name + " - " + price + " coins";
    }
    
    // Method لـ CSV export
    public String toCSV() {
        return name + "," + description + "," + price + "," + type + "," + icon + "," + id;
    }
    
    public static String getCSVHeader() {
        return "Name,Description,Price,Type,Icon,ID";
    }
    
    @Override
    public String toString() {
        return "ShopItem{" +
                "name='" + name + '\'' +
                ", price=" + price +
                ", type='" + type + '\'' +
                ", icon='" + icon + '\'' +
                '}';
    }
}