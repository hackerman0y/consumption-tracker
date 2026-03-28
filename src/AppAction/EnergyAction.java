package AppAction;

/**
 * Represents energy consumption actions.
 * Calculates rewards based on energy amount consumed.
 */
public class EnergyAction extends Action {
    private double amount;        // Amount of energy in kWh
    private int familySize;       // Family size for per-person calculation
    private String timeOfDay;     // Morning, Afternoon, Evening, Night
    private boolean renewable;    // Whether from renewable source
    
    // Threshold constants
    private static final double LOW_USAGE_THRESHOLD = 3.0;   // kWh per person
    private static final double HIGH_USAGE_THRESHOLD = 10.0; // kWh per person
    
    // Time-based multipliers
    private static final double PEAK_HOUR_MULTIPLIER = 0.8;  // 20% reduction during peak
    private static final double OFF_PEAK_MULTIPLIER = 1.2;   // 20% bonus during off-peak
    
    /**
     * Constructor for EnergyAction.
     * 
     * @param name        name of the action
     * @param basePoints  base points
     * @param description description
     * @param amount      energy amount in kWh
     * @param familySize  number of family members
     * @param timeOfDay   time of consumption
     * @param renewable   if from renewable source
     */
    public EnergyAction(String name, int basePoints, String description,
                       double amount, int familySize, 
                       String timeOfDay, boolean renewable) {
        super(name, basePoints, description, "ENERGY");
        this.amount = Math.max(amount, 0);
        this.familySize = Math.max(familySize, 1);
        this.timeOfDay = timeOfDay;
        this.renewable = renewable;
    }
    
    /**
     * Gets time multiplier based on time of day.
     * 
     * @return time-based multiplier
     */
    private double getTimeMultiplier() {
        return switch (timeOfDay.toUpperCase()) {
            case "MORNING", "EVENING" -> PEAK_HOUR_MULTIPLIER; // Peak hours
            case "NIGHT", "AFTERNOON" -> OFF_PEAK_MULTIPLIER;  // Off-peak hours
            default -> 1.0; // Neutral multiplier
        };
    }
    
    /**
     * Gets renewable energy bonus multiplier.
     * 
     * @return renewable bonus multiplier
     */
    private double getRenewableMultiplier() {
        return renewable ? 1.5 : 1.0; // 50% bonus for renewable
    }
    
    @Override
    public int calculateReward() {
        double perPerson = amount / familySize;
        double baseReward = basePoints;
        
        // Apply usage-based adjustment
        if (perPerson < LOW_USAGE_THRESHOLD * 0.5) {
            baseReward *= 2.5; // 150% bonus for very low usage
        } else if (perPerson < LOW_USAGE_THRESHOLD) {
            baseReward *= 2.0; // 100% bonus for low usage
        } else if (perPerson <= HIGH_USAGE_THRESHOLD) {
            baseReward *= 1.0; // Normal usage
        } else if (perPerson <= HIGH_USAGE_THRESHOLD * 1.5) {
            baseReward *= 0.5; // High usage - 50% reduction
        } else {
            baseReward *= 0.25; // Very high usage - 75% reduction
        }
        
        // Apply time and renewable multipliers
        baseReward *= getTimeMultiplier();
        baseReward *= getRenewableMultiplier();
        
        return (int) Math.max(baseReward, 1); // Minimum 1 point
    }
    
    /**
     * Gets energy saving tips based on usage.
     * 
     * @return energy saving tips
     */
    public String getEnergySavingTips() {
        double perPerson = amount / familySize;
        
        if (perPerson > HIGH_USAGE_THRESHOLD) {
            return """
                   ⚡ Energy Saving Tips:
                   1. Turn off lights when leaving room
                   2. Unplug chargers when not in use
                   3. Use LED bulbs instead of incandescent
                   4. Set AC to 24°C instead of lower
                   5. Use natural light during day
                   """;
        } else if (perPerson > LOW_USAGE_THRESHOLD) {
            return """
                   ⚡ Good job! Some tips to improve:
                   1. Use smart power strips
                   2. Air dry clothes instead of dryer
                   3. Install solar water heater
                   """;
        } else {
            return """
                   ⚡ Excellent energy efficiency!
                   You're an energy conservation champion!
                   Consider investing in solar panels.
                   """;
        }
    }
    
    /**
     * Calculates energy saved compared to average.
     * 
     * @return kWh of energy saved
     */
    public double calculateEnergySaved() {
        double averageUsage = 6.5; // Average kWh per person per day
        double perPerson = amount / familySize;
        return (averageUsage - perPerson) * familySize;
    }
    
    /**
     * Calculates approximate cost savings.
     * 
     * @param pricePerKWh price of energy per kWh
     * @return cost savings
     */
    public double calculateCostSavings(double pricePerKWh) {
        double energySaved = calculateEnergySaved();
        return energySaved * pricePerKWh;
    }
    
    /**
     * Calculates CO2 emissions reduction.
     * Assumes 0.5 kg CO2 per kWh saved.
     * 
     * @return kg of CO2 emissions reduced
     */
    public double calculateCO2Reduction() {
        double energySaved = calculateEnergySaved();
        return energySaved * 0.5; // 0.5 kg CO2 per kWh
    }
    
    // Getters
    public double getAmount() {
        return amount;
    }
    
    public int getFamilySize() {
        return familySize;
    }
    
    public String getTimeOfDay() {
        return timeOfDay;
    }
    
    public boolean isRenewable() {
        return renewable;
    }
    
    public double getPerPersonUsage() {
        return amount / familySize;
    }
    
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("⚡ Energy Amount: " + amount + " kWh");
        System.out.println("👥 Family Size: " + familySize);
        System.out.println("🧮 Per Person: " + String.format("%.1f", getPerPersonUsage()) + " kWh");
        System.out.println("⏰ Time of Day: " + timeOfDay);
        System.out.println("🌱 Renewable: " + (renewable ? "Yes 🌿" : "No 🔌"));
        System.out.println("💵 Energy Saved: " + String.format("%.1f", calculateEnergySaved()) + " kWh");
        System.out.println("🌍 CO2 Reduced: " + String.format("%.1f", calculateCO2Reduction()) + " kg");
        System.out.println(getEnergySavingTips());
    }
}