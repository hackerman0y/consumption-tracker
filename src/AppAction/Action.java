package AppAction;

/**
 * Abstract base class for all actions in the system.
 * Represents a consumable action that can be performed by users.
 */
public abstract class Action {
    protected String name;        // Name of the action
    protected int basePoints;     // Base points for this action
    protected String description; // Description of the action
    protected String category;    // Category: WATER, ENERGY, or GENERAL
    
    /**
     * Constructor for Action.
     * 
     * @param name        the name of the action
     * @param basePoints  the base points awarded
     * @param description description of what the action represents
     * @param category    category of the action
     */
    public Action(String name, int basePoints, String description, String category) {
        this.name = name;
        this.basePoints = basePoints;
        this.description = description;
        this.category = category;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getBasePoints() {
        return basePoints;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getCategory() {
        return category;
    }
    
    /**
     * Calculates the actual reward points based on specific conditions.
     * This is the template method that subclasses must implement.
     * 
     * @return calculated reward points
     */
    public abstract int calculateReward();
    
    /**
     * Displays information about this action.
     */
    public void displayInfo() {
        System.out.println("\n" + "─".repeat(40));
        System.out.println("🏷️  Action: " + name);
        System.out.println("📝 Description: " + description);
        System.out.println("📊 Base Points: " + basePoints);
        System.out.println("📁 Category: " + category);
        System.out.println("🎯 Calculated Reward: " + calculateReward() + " points");
        System.out.println("─".repeat(40));
    }
    
    /**
     * Checks if this action is in a specific category.
     * 
     * @param category the category to check
     * @return true if action belongs to the category
     */
    public boolean isInCategory(String category) {
        return this.category.equalsIgnoreCase(category);
    }
}