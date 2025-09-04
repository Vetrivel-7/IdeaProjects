import java.sql.*;
import java.util.*;

public class StudentManagement {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Connection conn = connectToDB();
            int choice;

            do {
                System.out.println("\n--- Student Management System ---");
                System.out.println("1. Add Student");
                System.out.println("2. View Students");
                System.out.println("3. Update Student");
                System.out.println("4. Delete Student");
                System.out.println("5. Pay Bill");
                System.out.println("6. Exit");
                System.out.println("            ");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1 -> addStudent(conn);
                    case 2 -> viewStudents(conn);
                    case 3 -> updateStudent(conn);
                    case 4 -> deleteStudent(conn);
                    case 5 -> payBill(conn);
                    case 6 -> System.out.println("Exiting...");
                    default -> System.out.println("Invalid choice.");
                }
            } while (choice != 6);

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static Connection connectToDB() throws Exception {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root"; 
        String pass = "root";
        return DriverManager.getConnection(url, user, pass);
    }

    static void addStudent(Connection conn) throws SQLException {
        System.out.print("Enter roll number: ");
        int roll = sc.nextInt(); sc.nextLine();

        if (getStudent(conn, roll) != null) {
            System.out.println("Student already exists.");
            return;
        }

        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter bill amount: ");
        double bill = sc.nextDouble();

        String sql = "INSERT INTO students (roll_number, name, bill_amount) VALUES (?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, roll);
        ps.setString(2, name);
        ps.setDouble(3, bill);
        ps.executeUpdate();

        System.out.println("Student added.");
    }

    static void viewStudents(Connection conn) throws SQLException {
        String sql = "SELECT * FROM students";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Student List ---");
        while (rs.next()) {
            int roll = rs.getInt("roll_number");
            String name = rs.getString("name");
            double bill = rs.getDouble("bill_amount");
            System.out.println("Roll: " + roll + ", Name: " + name + ", Bill: ₹" + bill);
        }
    }

    static void updateStudent(Connection conn) throws SQLException {
        System.out.print("Enter roll number: ");
        int roll = sc.nextInt(); sc.nextLine();

        if (getStudent(conn, roll) == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Enter new name: ");
        String name = sc.nextLine();
        System.out.print("Enter new bill amount: ");
        double bill = sc.nextDouble();

        String sql = "UPDATE students SET name=?, bill_amount=? WHERE roll_number=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, name);
        ps.setDouble(2, bill);
        ps.setInt(3, roll);
        ps.executeUpdate();

        System.out.println("Student updated.");
    }

    static void deleteStudent(Connection conn) throws SQLException {
        System.out.print("Enter roll number: ");
        int roll = sc.nextInt();

        if (getStudent(conn, roll) == null) {
            System.out.println("Student not found.");
            return;
        }

        String sql = "DELETE FROM students WHERE roll_number=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, roll);
        ps.executeUpdate();

        System.out.println("Student deleted.");
    }

    static void payBill(Connection conn) throws SQLException {
        System.out.print("Enter roll number: ");
        int roll = sc.nextInt();

        Student s = getStudent(conn, roll);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Current Bill: ₹" + s.billAmount);
        System.out.print("Enter amount to pay: ₹");
        double amount = sc.nextDouble();

        if (amount <= 0 || amount > s.billAmount) {
            System.out.println("Invalid amount.");
            return;
        }

        double newBill = s.billAmount - amount;

        String sql = "UPDATE students SET bill_amount=? WHERE roll_number=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setDouble(1, newBill);
        ps.setInt(2, roll);
        ps.executeUpdate();

        System.out.println("Payment successful. Remaining Bill: ₹" + newBill);
    }

    static Student getStudent(Connection conn, int roll) throws SQLException {
        String sql = "SELECT * FROM students WHERE roll_number=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, roll);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Student(
                    rs.getInt("roll_number"),
                    rs.getString("name"),
                    rs.getDouble("bill_amount")
            );
        }
        return null;
    }

    static class Student {
        int rollNumber;
        String name;
        double billAmount;

        Student(int rollNumber, String name, double billAmount) {
            this.rollNumber = rollNumber;
            this.name = name;
            this.billAmount = billAmount;
        }
    }
}
