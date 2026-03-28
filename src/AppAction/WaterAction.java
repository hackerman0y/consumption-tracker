package AppAction;

/**
 * Represents water consumption actions.
 * Calculates rewards based on water amount consumed.
 */
public class WaterAction extends Action {
    private double amount;        // Amount of water in liters
    private int familySize;       // Family size for per-person calculation
    private boolean isEfficient;  // Whether the usage is efficient
    
    // Threshold constants
    private static final double LOW_USAGE_THRESHOLD = 60.0;   // liters per person
    private static final double HIGH_USAGE_THRESHOLD = 150.0; // liters per person
    
    /**
     * Constructor for WaterAction.
     * 
     * @param name        name of the action
     * @param basePoints  base points
     * @param description description
     * @param amount      water amount in liters
     * @param familySize  number of family members
     */
    public WaterAction(String name, int basePoints, String description, 
                      double amount, int familySize) {
        super(name, basePoints, description, "WATER");
        this.amount = Math.max(amount, 0);
        this.familySize = Math.max(familySize, 1);
        this.isEfficient = calculateEfficiency();
    }
    
    /**
     * Calculates if water usage is efficient.
     * 
     * @return true if usage is efficient
     */
    private boolean calculateEfficiency() {
        double perPerson = amount / familySize;
        return perPerson <= LOW_USAGE_THRESHOLD;
    }
    
    @Override
    public int calculateReward() {
        double perPerson = amount / familySize;
        
        // Bonus for very low usage
        if (perPerson < LOW_USAGE_THRESHOLD * 0.5) {
            return (int)(basePoints * 2.5); // 150% bonus
        }
        
        // Bonus for low usage
        if (perPerson < LOW_USAGE_THRESHOLD) {
            return (int)(basePoints * 2.0); // 100% bonus
        }
        
        // Normal usage - full points
        if (perPerson <= HIGH_USAGE_THRESHOLD) {
            return basePoints;
        }
        
        // High usage - reduced points
        if (perPerson <= HIGH_USAGE_THRESHOLD * 1.5) {
            return basePoints / 2;
        }
        
        // Very high usage - minimal points
        return basePoints / 4;
    }
    
    /**
     * Gets water saving tips based on usage.
     * 
     * @return water saving tips
     */
    public String getWaterSavingTips() {
        double perPerson = amount / familySize;
        
        if (perPerson > HIGH_USAGE_THRESHOLD) {
            return """
                   💧 Water Saving Tips:
                   1. Fix leaking faucets immediately
                   2. Take 5-minute showers instead of baths
                   3. Turn off tap while brushing teeth
                   4. Use a bucket instead of hose for washing
                   5. Collect rainwater for plants
                   """;
        } else if (perPerson > LOW_USAGE_THRESHOLD) {
            return """
                   💧 Good job! Some tips to improve:
                   1. Install low-flow showerheads
                   2. Only run full loads in washing machine
                   3. Water plants early morning or evening
                   """;
        } else {
            return """
                   💧 Excellent water efficiency!
                   You're a water conservation champion!
                   Share your tips with friends and family.
                   """;
        }
    }
    
    /**
     * Calculates water saved compared to average.
     * 
     * @return liters of water saved
     */
    public double calculateWaterSaved() {
        double averageUsage = 120.0; // Average liters per person per day
        double perPerson = amount / familySize;
        return (averageUsage - perPerson) * familySize;
    }
    
    /**
     * Calculates approximate cost savings.
     * 
     * @param pricePerLiter price of water per liter
     * @return cost savings
     */
    public double calculateCostSavings(double pricePerLiter) {
        double waterSaved = calculateWaterSaved();
        return waterSaved * pricePerLiter;
    }
    
    // Getters
    public double getAmount() {
        return amount;
    }
    
    public int getFamilySize() {
        return familySize;
    }
    
    public boolean isEfficient() {
        return isEfficient;
    }
    
    public double getPerPersonUsage() {
        return amount / familySize;
    }
    
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("💧 Water Amount: " + amount + " liters");
        System.out.println("👥 Family Size: " + familySize);
        System.out.println("🧮 Per Person: " + String.format("%.1f", getPerPersonUsage()) + " liters");
        System.out.println("✅ Efficient: " + (isEfficient ? "Yes 🌟" : "Can Improve 📈"));
        System.out.println("💵 Water Saved: " + String.format("%.1f", calculateWaterSaved()) + " liters");
        System.out.println(getWaterSavingTips());
    }
}
