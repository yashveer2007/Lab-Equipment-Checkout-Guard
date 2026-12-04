package labguard.service;

import labguard.dao.DatabaseManager;
import labguard.exception.*;
import labguard.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;


public class CheckoutService {

    private HashMap<String, Equipment> equipmentMap   = new HashMap<>();
    private HashMap<String, Student>   studentMap     = new HashMap<>();
    private ArrayList<CheckoutRecord>  checkoutRecords = new ArrayList<>();

    public void loadEquipment() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseManager.getConnection();
            ps = conn.prepareStatement("SELECT * FROM equipment");
            rs = ps.executeQuery();
            equipmentMap.clear();
            while (rs.next()) {
                Equipment eq = new Equipment(
                    rs.getString("equipment_id"),
                    rs.getString("name"),
                    rs.getInt("total_qty"),
                    rs.getInt("available_qty"),
                    rs.getString("condition_status")
                );
                equipmentMap.put(eq.getEquipmentId(), eq);
            }
            System.out.println("  Loaded " + equipmentMap.size() + " equipment items.");
        } catch (SQLException e) {
            System.out.println("Error loading equipment: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps, rs);
        }
    }

    public void loadStudents() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseManager.getConnection();
            ps = conn.prepareStatement("SELECT * FROM student");
            rs = ps.executeQuery();
            studentMap.clear();
            while (rs.next()) {
                Student st = new Student(
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("department")
                );
                studentMap.put(st.getStudentId(), st);
            }
            System.out.println("  Loaded " + studentMap.size() + " students.");
        } catch (SQLException e) {
            System.out.println("Error loading students: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps, rs);
        }
    }

    public void loadCheckoutRecords() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseManager.getConnection();
            ps = conn.prepareStatement("SELECT * FROM checkout_record");
            rs = ps.executeQuery();
            checkoutRecords.clear();
            while (rs.next()) {
                Date rd = rs.getDate("return_date");
                CheckoutRecord rec = new CheckoutRecord(
                    rs.getInt("record_id"),
                    rs.getString("equipment_id"),
                    rs.getString("student_id"),
                    rs.getDate("checkout_date").toLocalDate(),
                    rs.getDate("due_date").toLocalDate(),
                    rd != null ? rd.toLocalDate() : null,
                    rs.getString("return_condition")
                );
                checkoutRecords.add(rec);
            }
            System.out.println("  Loaded " + checkoutRecords.size() + " checkout records.");
        } catch (SQLException e) {
            System.out.println("Error loading records: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps, rs);
        }
    }

    public void loadAllData() {
        System.out.println("Loading data from database...");
        loadEquipment();
        loadStudents();
        loadCheckoutRecords();
        System.out.println("Done!\n");
    }

    public void addEquipment(String id, String name, int qty, String condition) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseManager.getConnection();
            ps = conn.prepareStatement(
                "INSERT INTO equipment VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setInt(3, qty);
            ps.setInt(4, qty);        
            ps.setString(5, condition);
            ps.executeUpdate();

            equipmentMap.put(id, new Equipment(id, name, qty, qty, condition));
            System.out.println("Equipment added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding equipment: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps);
        }
    }


    public void addStudent(String id, String name, String dept) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseManager.getConnection();
            ps = conn.prepareStatement(
                "INSERT INTO student VALUES (?, ?, ?)");
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, dept);
            ps.executeUpdate();

            studentMap.put(id, new Student(id, name, dept));
            System.out.println("Student added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding student: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps);
        }
    }


    public void checkoutEquipment(String equipmentId, String studentId, int days)
            throws InvalidRequestException, EquipmentNotAvailableException {

        Equipment eq = equipmentMap.get(equipmentId);
        if (eq == null) {
            throw new InvalidRequestException("Equipment '" + equipmentId + "' does not exist!");
        }

        Student st = studentMap.get(studentId);
        if (st == null) {
            throw new InvalidRequestException("Student '" + studentId + "' does not exist!");
        }

        if (days <= 0 || days > 30) {
            throw new InvalidRequestException("Checkout period must be between 1 and 30 days!");
        }

        if (eq.getAvailableQuantity() <= 0) {
            throw new EquipmentNotAvailableException(
                "'" + eq.getName() + "' is not available! All units are checked out.");
        }

        if (!eq.getCondition().equals("GOOD")) {
            throw new EquipmentNotAvailableException(
                "'" + eq.getName() + "' is currently " + eq.getCondition() + "!");
        }

        LocalDate today = LocalDate.now();
        LocalDate due   = today.plusDays(days);

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseManager.getConnection();
            ps = conn.prepareStatement(
                "INSERT INTO checkout_record (equipment_id, student_id, checkout_date, due_date) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, equipmentId);
            ps.setString(2, studentId);
            ps.setDate(3, Date.valueOf(today));
            ps.setDate(4, Date.valueOf(due));
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            int recordId = 0;
            if (rs.next()) {
                recordId = rs.getInt(1);
            }

            PreparedStatement ps2 = conn.prepareStatement(
                "UPDATE equipment SET available_qty = available_qty - 1 WHERE equipment_id = ?");
            ps2.setString(1, equipmentId);
            ps2.executeUpdate();
            ps2.close();

            eq.setAvailableQuantity(eq.getAvailableQuantity() - 1);
            checkoutRecords.add(new CheckoutRecord(recordId, equipmentId, studentId, today, due));

            System.out.println("\n Checkout successful!");
            System.out.println("  Record #" + recordId + " | " + eq.getName() +
                             " -> " + st.getName() + " | Due: " + due);

        } catch (SQLException e) {
            System.out.println("Database error during checkout: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps, rs);
        }
    }


    public void returnEquipment(int recordId, String returnCondition)
            throws InvalidRequestException, OverdueException {

        CheckoutRecord record = null;
        for (CheckoutRecord r : checkoutRecords) {
            if (r.getRecordId() == recordId) {
                record = r;
                break;
            }
        }

        if (record == null) {
            throw new InvalidRequestException("Record #" + recordId + " not found!");
        }
        if (record.isReturned()) {
            throw new InvalidRequestException("Record #" + recordId + " is already returned!");
        }

        if (!returnCondition.equals("GOOD") && !returnCondition.equals("DAMAGED")) {
            throw new InvalidRequestException("Return condition must be 'GOOD' or 'DAMAGED'!");
        }

        LocalDate today = LocalDate.now();
        boolean isOverdue = today.isAfter(record.getDueDate());

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseManager.getConnection();

            ps = conn.prepareStatement(
                "UPDATE checkout_record SET return_date = ?, return_condition = ? WHERE record_id = ?");
            ps.setDate(1, Date.valueOf(today));
            ps.setString(2, returnCondition);
            ps.setInt(3, recordId);
            ps.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement(
                "UPDATE equipment SET available_qty = available_qty + 1 WHERE equipment_id = ?");
            ps2.setString(1, record.getEquipmentId());
            ps2.executeUpdate();
            ps2.close();

            if (returnCondition.equals("DAMAGED")) {
                PreparedStatement ps3 = conn.prepareStatement(
                    "UPDATE equipment SET condition_status = 'DAMAGED' WHERE equipment_id = ?");
                ps3.setString(1, record.getEquipmentId());
                ps3.executeUpdate();
                ps3.close();

                Equipment eq = equipmentMap.get(record.getEquipmentId());
                if (eq != null) eq.setCondition("DAMAGED");
            }

            record.setReturnDate(today);
            record.setReturnCondition(returnCondition);
            Equipment eq = equipmentMap.get(record.getEquipmentId());
            if (eq != null) eq.setAvailableQuantity(eq.getAvailableQuantity() + 1);

            System.out.println("\n Return processed successfully!");

            if (returnCondition.equals("DAMAGED")) {
                System.out.println("  WARNING: Item returned DAMAGED. Equipment flagged for maintenance.");
            }

            if (isOverdue) {
                throw new OverdueException(
                    "Item was OVERDUE! Due date was " + record.getDueDate() +
                    ", returned on " + today);
            }

        } catch (SQLException e) {
            System.out.println("Database error during return: " + e.getMessage());
        } finally {
            DatabaseManager.close(conn, ps);
        }
    }


    public void viewAllEquipment() {
        System.out.println("\n===== ALL EQUIPMENT =====");
        if (equipmentMap.isEmpty()) {
            System.out.println("  No equipment found.");
            return;
        }
        for (Equipment eq : equipmentMap.values()) {
            System.out.println(eq);
        }
    }

    public void viewAllStudents() {
        System.out.println("\n===== ALL STUDENTS =====");
        if (studentMap.isEmpty()) {
            System.out.println("  No students found.");
            return;
        }
        for (Student st : studentMap.values()) {
            System.out.println(st);
        }
    }

    public void viewAllRecords() {
        System.out.println("\n===== ALL CHECKOUT RECORDS =====");
        if (checkoutRecords.isEmpty()) {
            System.out.println("  No records found.");
            return;
        }
        for (CheckoutRecord rec : checkoutRecords) {
            System.out.println(rec);
        }
    }


    public HashMap<String, Equipment> getEquipmentMap()      { return equipmentMap; }
    public HashMap<String, Student>   getStudentMap()        { return studentMap; }
    public ArrayList<CheckoutRecord>  getCheckoutRecords()   { return checkoutRecords; }
}
