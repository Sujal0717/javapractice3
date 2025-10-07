import java.sql.*;  // Import JDBC package

public class FetchEmployeeData {
    public static void main(String[] args) {
        // Step 1: Define database connection details
        String url = "jdbc:mysql://localhost:3306/your_database_name";  // Replace with your DB name
        String user = "root";    // Replace with your MySQL username
        String password = "your_password";  // Replace with your MySQL password

        // Step 2: Define SQL query
        String query = "SELECT EmpID, Name, Salary FROM Employee";

        try {
            // Step 3: Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Step 4: Establish connection
            Connection con = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Database connected successfully!");

            // Step 5: Create statement object
            Statement stmt = con.createStatement();

            // Step 6: Execute query
            ResultSet rs = stmt.executeQuery(query);

            // Step 7: Display results
            System.out.println("\n🔹 Employee Table Data:");
            System.out.println("----------------------------------");
            System.out.printf("%-10s %-15s %-10s%n", "EmpID", "Name", "Salary");
            System.out.println("----------------------------------");

            while (rs.next()) {
                int empId = rs.getInt("EmpID");
                String name = rs.getString("Name");
                double salary = rs.getDouble("Salary");
                System.out.printf("%-10d %-15s %-10.2f%n", empId, name, salary);
            }

            // Step 8: Close connection
            rs.close();
            stmt.close();
            con.close();
            System.out.println("\n✅ Data fetched successfully!");

        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL JDBC Driver not found. Please add it to your classpath.");
        } catch (SQLException e) {
            System.out.println("❌ Database connection or query failed!");
            e.printStackTrace();
        }
    }
}



import java.sql.*;
import java.util.Scanner;

public class ProductCRUD {
    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/your_database_name"; // Change this
    private static final String USER = "root";  // Change this
    private static final String PASSWORD = "your_password";  // Change this

    // Menu-driven application
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con.setAutoCommit(false); // Disable auto-commit for transaction handling
            System.out.println("✅ Connected to Database Successfully!");

            while (true) {
                System.out.println("\n======= PRODUCT MANAGEMENT MENU =======");
                System.out.println("1. Insert New Product");
                System.out.println("2. Display All Products");
                System.out.println("3. Update Product Details");
                System.out.println("4. Delete Product");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        insertProduct(con, sc);
                        break;
                    case 2:
                        readProducts(con);
                        break;
                    case 3:
                        updateProduct(con, sc);
                        break;
                    case 4:
                        deleteProduct(con, sc);
                        break;
                    case 5:
                        System.out.println("👋 Exiting program...");
                        sc.close();
                        con.close();
                        return;
                    default:
                        System.out.println("❌ Invalid choice. Please try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------
    // CREATE (Insert Operation)
    // -------------------------
    private static void insertProduct(Connection con, Scanner sc) {
        try {
            System.out.print("Enter Product Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();

            String sql = "INSERT INTO Product (ProductName, Price, Quantity) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setDouble(2, price);
            pst.setInt(3, qty);

            int rows = pst.executeUpdate();
            con.commit();
            System.out.println("✅ " + rows + " product(s) inserted successfully!");
        } catch (SQLException e) {
            try {
                con.rollback();
                System.out.println("❌ Insert failed! Transaction rolled back.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    // -------------------------
    // READ (Display Operation)
    // -------------------------
    private static void readProducts(Connection con) {
        try {
            String sql = "SELECT * FROM Product";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n🔹 Product Table Data:");
            System.out.println("------------------------------------------------");
            System.out.printf("%-10s %-20s %-10s %-10s%n", "ProductID", "ProductName", "Price", "Quantity");
            System.out.println("------------------------------------------------");

            while (rs.next()) {
                int id = rs.getInt("ProductID");
                String name = rs.getString("ProductName");
                double price = rs.getDouble("Price");
                int qty = rs.getInt("Quantity");

                System.out.printf("%-10d %-20s %-10.2f %-10d%n", id, name, price, qty);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // -------------------------
    // UPDATE (Modify Operation)
    // -------------------------
    private static void updateProduct(Connection con, Scanner sc) {
        try {
            System.out.print("Enter Product ID to Update: ");
            int id = sc.nextInt();
            sc.nextLine(); // consume newline

            System.out.print("Enter New Product Name: ");
            String name = sc.nextLine();
            System.out.print("Enter New Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter New Quantity: ");
            int qty = sc.nextInt();

            String sql = "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setDouble(2, price);
            pst.setInt(3, qty);
            pst.setInt(4, id);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                con.commit();
                System.out.println("✅ Product updated successfully!");
            } else {
                System.out.println("⚠️ No product found with ID: " + id);
            }
        } catch (SQLException e) {
            try {
                con.rollback();
                System.out.println("❌ Update failed! Transaction rolled back.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    // -------------------------
    // DELETE (Remove Operation)
    // -------------------------
    private static void deleteProduct(Connection con, Scanner sc) {
        try {
            System.out.print("Enter Product ID to Delete: ");
            int id = sc.nextInt();

            String sql = "DELETE FROM Product WHERE ProductID=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, id);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                con.commit();
                System.out.println("✅ Product deleted successfully!");
            } else {
                System.out.println("⚠️ No product found with ID: " + id);
            }
        } catch (SQLException e) {
            try {
                con.rollback();
                System.out.println("❌ Delete failed! Transaction rolled back.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}




CREATE DATABASE studentdb;
USE studentdb;

CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    marks DOUBLE
);



public class Student {
    private int studentId;
    private String name;
    private String department;
    private double marks;

    // Constructor
    public Student(int studentId, String name, String department, double marks) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    // Overloaded constructor for insert
    public Student(String name, String department, double marks) {
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    // Getters
    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getMarks() { return marks; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "StudentID: " + studentId + ", Name: " + name +
               ", Department: " + department + ", Marks: " + marks;
    }
}




import java.sql.*;
import java.util.*;

public class StudentDAO {
    private Connection conn;

    // Establish connection
    public StudentDAO() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/studentdb", "root", "your_password");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // CREATE
    public void addStudent(Student s) {
        String sql = "INSERT INTO students (name, department, marks) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getDepartment());
            ps.setDouble(3, s.getMarks());
            ps.executeUpdate();
            System.out.println("✅ Student added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // READ
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getDouble("marks")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // UPDATE
    public void updateStudent(int id, double marks) {
        String sql = "UPDATE students SET marks = ? WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, marks);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("✅ Student updated successfully!");
            else System.out.println("❌ Student not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("✅ Student deleted successfully!");
            else System.out.println("❌ Student not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}





import java.util.*;

public class StudentManagementApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentDAO dao = new StudentDAO();
        int choice;

        do {
            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Update Student Marks");
            System.out.println("4. Delete Student");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine(); // consume newline
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Department: ");
                    String dept = sc.nextLine();
                    System.out.print("Enter Marks: ");
                    double marks = sc.nextDouble();
                    dao.addStudent(new Student(name, dept, marks));
                    break;

                case 2:
                    List<Student> list = dao.getAllStudents();
                    list.forEach(System.out::println);
                    break;

                case 3:
                    System.out.print("Enter Student ID to Update: ");
                    int idU = sc.nextInt();
                    System.out.print("Enter New Marks: ");
                    double newMarks = sc.nextDouble();
                    dao.updateStudent(idU, newMarks);
                    break;

                case 4:
                    System.out.print("Enter Student ID to Delete: ");
                    int idD = sc.nextInt();
                    dao.deleteStudent(idD);
                    break;

                case 5:
                    System.out.println("👋 Exiting...");
                    break;

                default:
                    System.out.println("❌ Invalid choice! Try again.");
            }

        } while (choice != 5);

        sc.close();
    }
}

