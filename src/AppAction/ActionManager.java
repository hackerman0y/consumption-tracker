package AppAction;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages all available actions in the system.
 * Provides factory methods and action recommendations.
 */
public class ActionManager {
    private List<Action> availableActions;
    
    public ActionManager() {
        availableActions = new ArrayList<>();
        initializeDefaultActions();
    }
    
    /**
     * Initializes default actions for the system.
     */
    private void initializeDefaultActions() {
        // Water Actions
        availableActions.add(new WaterAction(
            "Short Shower", 20, "Taking a 5-minute shower instead of bath",
            40, 3
        ));
        
        availableActions.add(new WaterAction(
            "Fix Leak", 30, "Fixing a leaking faucet",
            0, 4  // Zero consumption because leak is fixed
        ));
        
        availableActions.add(new WaterAction(
            "Rainwater Harvest", 25, "Collecting rainwater for gardening",
            50, 2
        ));
        
        // Energy Actions
        availableActions.add(new EnergyAction(
            "LED Upgrade", 15, "Replacing incandescent bulbs with LED",
            2, 4, "ANYTIME", true
        ));
        
        availableActions.add(new EnergyAction(
            "Solar Charging", 40, "Using solar charger for devices",
            1, 2, "DAYTIME", true
        ));
        
        availableActions.add(new EnergyAction(
            "Off-Peak Usage", 25, "Running appliances during off-peak hours",
            3, 3, "NIGHT", false
        ));
        
        // Eco Actions
        availableActions.add(new EcoAction(
            "Recycling", 10, "Recycling paper, plastic, and glass",
            3, 8.0, "EASY"
        ));
        
        availableActions.add(new EcoAction(
            "Composting", 20, "Composting food waste",
            7, 9.5, "MEDIUM"
        ));
        
        availableActions.add(new EcoAction(
            "Tree Planting", 50, "Planting a tree",
            1, 10.0, "HARD"
        ));
    }
    
    /**
     * Gets all available actions.
     * 
     * @return list of all actions
     */
    public List<Action> getAllActions() {
        return new ArrayList<>(availableActions);
    }
    
    /**
     * Gets actions by category.
     * 
     * @param category category to filter by
     * @return filtered list of actions
     */
    public List<Action> getActionsByCategory(String category) {
        List<Action> filtered = new ArrayList<>();
        for (Action action : availableActions) {
            if (action.isInCategory(category)) {
                filtered.add(action);
            }
        }
        return filtered;
    }
    
    /**
     * Gets recommended actions based on user's consumption patterns.
     * 
     * @param waterUsage average water usage per person
     * @param energyUsage average energy usage per person
     * @return list of recommended actions
     */
    public List<Action> getRecommendedActions(double waterUsage, double energyUsage) {
        List<Action> recommendations = new ArrayList<>();
        
        // Recommend water actions if usage is high
        if (waterUsage > 100) { // More than 100L per person
            recommendations.addAll(getActionsByCategory("WATER"));
        }
        
        // Recommend energy actions if usage is high
        if (energyUsage > 8) { // More than 8 kWh per person
            recommendations.addAll(getActionsByCategory("ENERGY"));
        }
        
        // Always include some eco actions
        if (recommendations.size() < 3) {
            recommendations.addAll(getActionsByCategory("ECO").subList(0, 
                Math.min(3, getActionsByCategory("ECO").size())));
        }
        
        return recommendations.subList(0, Math.min(5, recommendations.size()));
    }
    
    /**
     * Calculates total potential points from all actions.
     * 
     * @return total potential points
     */
    public int getTotalPotentialPoints() {
        int total = 0;
        for (Action action : availableActions) {
            total += action.calculateReward();
        }
        return total;
    }
    
    /**
     * Displays all available actions.
     */
    public void displayAllActions() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("           📋 AVAILABLE ECO ACTIONS");
        System.out.println("=".repeat(60));
        
        int actionNumber = 1;
        for (Action action : availableActions) {
            System.out.println("\n" + actionNumber + ". " + action.getName());
            System.out.println("   📝 " + action.getDescription());
            System.out.println("   🏷️  Category: " + action.getCategory());
            System.out.println("   🎯 Potential Points: " + action.calculateReward());
            System.out.println("   ".repeat(10) + "─".repeat(30));
            actionNumber++;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Total Potential Points: " + getTotalPotentialPoints());
        System.out.println("=".repeat(60));
    }
    
    /**
     * Gets action by name.
     * 
     * @param name action name to find
     * @return the action or null if not found
     */
    public Action getActionByName(String name) {
        for (Action action : availableActions) {
            if (action.getName().equalsIgnoreCase(name)) {
                return action;
            }
        }
        return null;
    }
    
    /**
     * Adds a custom action to the system.
     * 
     * @param action the action to add
     */
    public void addCustomAction(Action action) {
        if (action != null && getActionByName(action.getName()) == null) {
            availableActions.add(action);
            System.out.println("✅ Added custom action: " + action.getName());
        }
    }
    
    /**
     * Simulates completing an action and awards points.
     * 
     * @param actionName name of the action to complete
     * @param userPoints user's current points (will be updated)
     * @return awarded points
     */
    public int completeAction(String actionName, int[] userPoints) {
        Action action = getActionByName(actionName);
        if (action == null) {
            System.out.println("❌ Action not found: " + actionName);
            return 0;
        }
        
        int pointsAwarded = action.calculateReward();
        userPoints[0] += pointsAwarded;
        
        System.out.println("\n🎉 ACTION COMPLETED: " + action.getName());
        System.out.println("📈 Points Awarded: " + pointsAwarded);
        System.out.println("💰 Total Points: " + userPoints[0]);
        
        action.displayInfo();
        
        return pointsAwarded;
    }
}