package AppLogic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import AppData.ConsumptionRecord;
import AppData.ConsumptionRecord.ConsumptionType;
import AppData.History;
import AppData.User;

public class Analyzer {

    // PUBLIC: Calculates the average daily usage for any resource
    public static double analyzeDaily(User user, ConsumptionType type) {
        return calculateDailyAverage(user.getHistory(), type);
    }


    // PUBLIC: Prints weekly trend analysis
    public static void analyzeWeekly(User user) {

        System.out.println("\n    Weekly Consumption Trends Analysis    ");
        History history = user.getHistory();

        if (history.getRecordCount() < 2) {
            System.out.println("Not enough data to analyze weekly trends. Keep logging!");
            return;
        }

        analyzeTrendForType(history, ConsumptionType.WATER, "Water");
        analyzeTrendForType(history, ConsumptionType.ENERGY, "Energy");
    }


    // PUBLIC: Just calls the weekly comparison (cleaner API)
    public void compareWithPast(User user) {
        analyzeWeekly(user);
    }



    // PRIVATE: Trend analysis for one type
    private static void analyzeTrendForType(
            History history, 
            ConsumptionType type, 
            String typeName) {

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(7);
        LocalDate fourteenDaysAgo = today.minusDays(14);

        double currentWeekSum = 0;
        double previousWeekSum = 0;

        for (ConsumptionRecord record : history.getAllRecords()) {

            if (record.getType() == type) {
                LocalDate rDate = record.getDate();

                // Last 7 days
                if (!rDate.isBefore(sevenDaysAgo) && !rDate.isAfter(today)) {
                    currentWeekSum += record.getAmount();
                }

                // 7–14 days ago
                else if (!rDate.isBefore(fourteenDaysAgo) && rDate.isBefore(sevenDaysAgo)) {
                    previousWeekSum += record.getAmount();
                }
            }
        }

        // Print results
        System.out.println("\n" + typeName + " Analysis (Last 7 days):");

        if (previousWeekSum == 0) {
            System.out.println("  Not enough past data to compare trends.");
            return;
        }

        double difference = currentWeekSum - previousWeekSum;

        if (difference > 0) {
            System.out.println("  TREND UP: Usage increased by " 
                    + String.format("%.2f", difference));
        } else if (difference < 0) {
            System.out.println("  TREND DOWN: Usage decreased by " 
                    + String.format("%.2f", Math.abs(difference)));
        } else {
            System.out.println("  STABLE: No significant changes.");
        }
    }


    // PRIVATE: Average daily usage
    private static double calculateDailyAverage(History history, ConsumptionType type) {

        double totalAmount = 0;
        List<LocalDate> uniqueDates = new ArrayList<>();

        for (ConsumptionRecord record : history.getAllRecords()) {

            if (record.getType() == type) {
                totalAmount += record.getAmount();

                if (!uniqueDates.contains(record.getDate())) {
                    uniqueDates.add(record.getDate());
                }
            }
        }

        if (uniqueDates.isEmpty()) return 0;

        return totalAmount / uniqueDates.size();
    }
}

