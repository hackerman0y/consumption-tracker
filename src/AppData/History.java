package AppData;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class History implements Serializable {  // ⭐ أضف implements Serializable هنا
    private static final long serialVersionUID = 2L;  // ⭐ أضف هذا السطر
    
    private List<ConsumptionRecord> records;

    public History() { 
        this.records = new ArrayList<>(); 
    }
    public void addRecord(ConsumptionRecord record) {
        if (record != null) {
            records.add(record);
        }
    }

    public List<ConsumptionRecord> getAllRecords() { 
        return new ArrayList<>(records); // إرجاع نسخة لحماية البيانات
    }
    
    // طريقة مساعدة للحصول على سجلات نوع معين
    public List<ConsumptionRecord> getRecordsByType(ConsumptionRecord.ConsumptionType type) {
        List<ConsumptionRecord> result = new ArrayList<>();
        for (ConsumptionRecord record : records) {
            if (record.getType() == type) {
                result.add(record);
            }
        }
        return result;
    }

    // Average per person between dates
    public double getAveragePerPerson(ConsumptionRecord.ConsumptionType type, 
                                      int familyMembers, 
                                      LocalDate start, 
                                      LocalDate end) {
        if (familyMembers <= 0) {
            return 0;
        }
        
        double total = 0;
        int count = 0;
        
        for (ConsumptionRecord r : records) {
            if (r.getType() == type &&
                !r.getDate().isBefore(start) &&
                !r.getDate().isAfter(end)) {
                total += r.getAmount();
                count++;
            }
        }
        
        if (count == 0) {
            return 0;
        }
        
        return total / count / familyMembers;
    }

    public int getRecordCount() { 
        return records.size(); 
    }
    
    // طريقة جديدة: الحصول على إجمالي الاستهلاك لفترة
    public double getTotalConsumption(ConsumptionRecord.ConsumptionType type, 
                                     LocalDate start, 
                                     LocalDate end) {
        double total = 0;
        for (ConsumptionRecord r : records) {
            if (r.getType() == type &&
                !r.getDate().isBefore(start) &&
                !r.getDate().isAfter(end)) {
                total += r.getAmount();
            }
        }
        return total;
    }
    
    @Override
    public String toString() {
        return "History with " + records.size() + " records";
    }
}