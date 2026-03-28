package AppAction;

/**
 * Represents general eco-friendly actions beyond water and energy.
 * These are bonus actions that promote sustainability.
 */
public class EcoAction extends Action {
    private int frequency;        // How often performed (times per week)
    private double impactScore;   // Environmental impact score 1-10
    private String difficulty;    // EASY, MEDIUM, HARD
    
    /**
     * Constructor for EcoAction.
     * 
     * @param name        name of the action
     * @param basePoints  base points
     * @param description description
     * @param frequency   times performed per week
     * @param impactScore environmental impact 1-10
     * @param difficulty  difficulty level
     */
    public EcoAction(String name, int basePoints, String description,
                    int frequency, double impactScore, String difficulty) {
        super(name, basePoints, description, "ECO");
        this.frequency = Math.max(frequency, 0);
        this.impactScore = Math.max(1, Math.min(impactScore, 10));
        this.difficulty = difficulty.toUpperCase();
    }
    
    /**
     * Gets difficulty multiplier.
     * 
     * @return difficulty-based multiplier
     */
    private double getDifficultyMultiplier() {
        return switch (difficulty) {
            case "HARD" -> 2.0;
            case "MEDIUM" -> 1.5;
            case "EASY" -> 1.0;
            default -> 1.0;
        };
    }
    
    /**
     * Gets frequency multiplier.
     * 
     * @return frequency-based multiplier
     */
    private double getFrequencyMultiplier() {
        if (frequency >= 7) return 2.0;    // Daily
        if (frequency >= 3) return 1.5;    // Several times a week
        if (frequency >= 1) return 1.0;    // Once a week
        return 0.5;                         // Less than once a week
    }
    
    @Override
    public int calculateReward() {
        double baseReward = basePoints;
        
        // Apply multipliers
        baseReward *= getDifficultyMultiplier();
        baseReward *= getFrequencyMultiplier();
        baseReward *= (impactScore / 5.0); // Impact score adjustment
        
        return (int) Math.max(baseReward, 1);
    }
    
    /**
     * Calculates total environmental impact.
     * 
     * @return total impact score
     */
    public double calculateTotalImpact() {
        return impactScore * frequency * getDifficultyMultiplier();
    }
    
    /**
     * Gets environmental benefits description.
     * 
     * @return benefits description
     */
    public String getEnvironmentalBenefits() {
        return switch (name.toUpperCase()) {
            case "RECYCLING" -> """
                                ♻️ Recycling Benefits:
                                • Reduces landfill waste
                                • Conserves natural resources
                                • Saves energy in production
                                • Reduces pollution
                                """;
            case "COMPOSTING" -> """
                                 🍂 Composting Benefits:
                                 • Reduces methane emissions
                                 • Creates natural fertilizer
                                 • Improves soil health
                                 • Reduces chemical fertilizer use
                                 """;
            case "PLANTING" -> """
                               🌳 Planting Benefits:
                               • Absorbs CO2 from atmosphere
                               • Provides oxygen
                               • Supports biodiversity
                               • Reduces soil erosion
                               """;
            default -> """
                       🌍 Environmental Benefits:
                       • Reduces carbon footprint
                       • Promotes sustainability
                       • Protects ecosystems
                       • Creates healthier environment
                       """;
        };
    }
    
    // Getters
    public int getFrequency() {
        return frequency;
    }
    
    public double getImpactScore() {
        return impactScore;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("📅 Frequency: " + frequency + " times/week");
        System.out.println("⭐ Impact Score: " + impactScore + "/10");
        System.out.println("⚖️ Difficulty: " + difficulty);
        System.out.println("🌍 Total Impact: " + String.format("%.1f", calculateTotalImpact()));
        System.out.println(getEnvironmentalBenefits());
    }
}
