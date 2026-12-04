package labguard;

import labguard.exception.*;
import labguard.report.ReportGenerator;
import labguard.service.CheckoutService;

import java.util.Scanner;


public class Main {
    private Main main = new Main();
    private static Scanner scanner = new Scanner(System.in);
    private static CheckoutService service = new CheckoutService();
    private static ReportGenerator reportGen = new ReportGenerator(service);

    public static void main(String[] args) {

        System.out.println("=============================================");
        System.out.println("   LAB EQUIPMENT CHECKOUT GUARD  (JAVA-P008)");
        System.out.println("=============================================\n");

        
        service.loadAllData();

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":  viewEquipment();          break;
                case "2":  viewStudents();            break;
                case "3":  addEquipment();            break;
                case "4":  addStudent();              break;
                case "5":  checkoutEquipment();       break;
                case "6":  returnEquipment();         break;
                case "7":  viewRecords();             break;
                case "8":  reportGen.equipmentUsageReport();      break;
                case "9":  reportGen.overdueReport();             break;
                case "10": reportGen.maintenanceReport();         break;
                case "11": reportGen.currentlyCheckedOutReport(); break;
                case "0":
                    running = false;
                    System.out.println("\nGoodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("-------------- MENU ---------------");
        System.out.println(" 1.  View All Equipment");
        System.out.println(" 2.  View All Students");
        System.out.println(" 3.  Add New Equipment");
        System.out.println(" 4.  Add New Student");
        System.out.println(" 5.  Checkout Equipment");
        System.out.println(" 6.  Return Equipment");
        System.out.println(" 7.  View All Checkout Records");
        System.out.println(" 8.  Report: Equipment Usage");
        System.out.println(" 9.  Report: Overdue Items");
        System.out.println("10.  Report: Maintenance Required");
        System.out.println("11.  Report: Currently Checked Out");
        System.out.println(" 0.  Exit");
        System.out.println("-----------------------------------");
    }



    private static void viewEquipment() {
        service.viewAllEquipment();
    }

    private static void viewStudents() {
        service.viewAllStudents();
    }

    private static void addEquipment() {
        System.out.print("Enter Equipment ID (e.g., EQ006): ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Equipment Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Quantity: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        service.addEquipment(id, name, qty, "GOOD");
    }

    private static void addStudent() {
        System.out.print("Enter Student ID (e.g., STU006): ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Department: ");
        String dept = scanner.nextLine().trim();
        service.addStudent(id, name, dept);
    }

    private static void checkoutEquipment() {
        System.out.print("Enter Equipment ID: ");
        String eqId = scanner.nextLine().trim();
        System.out.print("Enter Student ID: ");
        String stId = scanner.nextLine().trim();
        System.out.print("Enter checkout period (days, max 30): ");
        int days = Integer.parseInt(scanner.nextLine().trim());

        try {
            service.checkoutEquipment(eqId, stId, days);
        } catch (InvalidRequestException e) {
            System.out.println("INVALID REQUEST: " + e.getMessage());
        } catch (EquipmentNotAvailableException e) {
            System.out.println("NOT AVAILABLE: " + e.getMessage());
        }
    }

    private static void returnEquipment() {
        System.out.print("Enter Record ID to return: ");
        int recordId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Return condition (GOOD / DAMAGED): ");
        String condition = scanner.nextLine().trim().toUpperCase();

        try {
            service.returnEquipment(recordId, condition);
        } catch (InvalidRequestException e) {
            System.out.println("INVALID REQUEST: " + e.getMessage());
        } catch (OverdueException e) {
            System.out.println("OVERDUE WARNING: " + e.getMessage());
        }
    }

    private static void viewRecords() {
        service.viewAllRecords();
    }
}
