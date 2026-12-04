package labguard.report;

import labguard.model.*;
import labguard.service.CheckoutService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;

public class ReportGenerator {

    private CheckoutService service;

    public ReportGenerator(CheckoutService service) {
        this.service = service;
    }


    public void equipmentUsageReport() {
        System.out.println("\n========================================");
        System.out.println("   EQUIPMENT USAGE REPORT");
        System.out.println("========================================");

        ArrayList<CheckoutRecord> records = service.getCheckoutRecords();
        HashMap<String, Equipment> eqMap  = service.getEquipmentMap();

        if (records.isEmpty()) {
            System.out.println("  No checkout records available.");
            return;
        }

        records.stream()
            .collect(Collectors.groupingBy(
                CheckoutRecord::getEquipmentId,
                Collectors.counting()
            ))
            .forEach((eqId, count) -> {
                Equipment eq = eqMap.get(eqId);
                String name = (eq != null) ? eq.getName() : eqId;
                System.out.printf("  %-22s -> %d checkout(s)%n", name, count);
            });

        long totalCheckouts = records.stream().count();
        System.out.println("  --------------------------");
        System.out.println("  Total checkouts: " + totalCheckouts);
    }


    public void overdueReport() {
        System.out.println("\n========================================");
        System.out.println("   OVERDUE ITEMS REPORT");
        System.out.println("========================================");

        ArrayList<CheckoutRecord> records = service.getCheckoutRecords();
        HashMap<String, Student> stMap    = service.getStudentMap();
        HashMap<String, Equipment> eqMap  = service.getEquipmentMap();

        ArrayList<CheckoutRecord> overdueList = records.stream()
            .filter(r -> r.isOverdue())               
            .collect(Collectors.toCollection(ArrayList::new));

        if (overdueList.isEmpty()) {
            System.out.println("  No overdue items. All good!");
            return;
        }

        System.out.println("  Found " + overdueList.size() + " overdue item(s):\n");

        overdueList.stream().forEach(r -> {
            Equipment eq = eqMap.get(r.getEquipmentId());
            Student st   = stMap.get(r.getStudentId());
            System.out.printf("  Record #%-4d | %-18s | Student: %-15s | Due: %s%n",
                r.getRecordId(),
                eq != null ? eq.getName() : r.getEquipmentId(),
                st != null ? st.getName() : r.getStudentId(),
                r.getDueDate());
        });
    }


    public void maintenanceReport() {
        System.out.println("\n========================================");
        System.out.println("   MAINTENANCE REQUIRED REPORT");
        System.out.println("========================================");

        HashMap<String, Equipment> eqMap = service.getEquipmentMap();

        ArrayList<Equipment> needMaintenance = eqMap.values().stream()
            .filter(eq -> eq.getCondition().equals("DAMAGED") ||
                          eq.getCondition().equals("UNDER_MAINTENANCE"))
            .collect(Collectors.toCollection(ArrayList::new));

        if (needMaintenance.isEmpty()) {
            System.out.println("  All equipment is in GOOD condition!");
            return;
        }

        System.out.println("  Found " + needMaintenance.size() + " item(s) needing attention:\n");

        needMaintenance.stream().forEach(eq -> {
            System.out.printf("  %-8s | %-22s | Condition: %s%n",
                eq.getEquipmentId(), eq.getName(), eq.getCondition());
        });
    }


    public void currentlyCheckedOutReport() {
        System.out.println("\n========================================");
        System.out.println("   CURRENTLY CHECKED-OUT ITEMS");
        System.out.println("========================================");

        ArrayList<CheckoutRecord> records = service.getCheckoutRecords();
        HashMap<String, Student> stMap    = service.getStudentMap();
        HashMap<String, Equipment> eqMap  = service.getEquipmentMap();

        ArrayList<CheckoutRecord> activeList = records.stream()
            .filter(r -> !r.isReturned())
            .collect(Collectors.toCollection(ArrayList::new));

        if (activeList.isEmpty()) {
            System.out.println("  No items currently checked out.");
            return;
        }

        System.out.println("  " + activeList.size() + " item(s) currently out:\n");

        activeList.stream()
            .sorted((a, b) -> a.getDueDate().compareTo(b.getDueDate()))  
            .forEach(r -> {
                Equipment eq = eqMap.get(r.getEquipmentId());
                Student st   = stMap.get(r.getStudentId());
                String status = r.isOverdue() ? " ** OVERDUE **" : "";
                System.out.printf("  Record #%-4d | %-18s | %-15s | Due: %s%s%n",
                    r.getRecordId(),
                    eq != null ? eq.getName() : r.getEquipmentId(),
                    st != null ? st.getName() : r.getStudentId(),
                    r.getDueDate(), status);
            });
    }
}
