import java.sql.*;
import java.util.*;

public class CollegeAdmissionSystem {
    static final String URL = "jdbc:mysql://localhost:3306/CollegeAdmissionDB";
    static final String USER = "root";   // Replace with your DB username
    static final String PASS = "password"; // Replace with your DB password
    
    static Connection conn;

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
            Scanner sc = new Scanner(System.in);
            while(true) {
                System.out.println("\n--- College Admission System ---");
                System.out.println("1. Register Student");
                System.out.println("2. Process Applications (Admin)");
                System.out.println("3. View Selected Students");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                int ch = sc.nextInt();
                switch(ch) {
                    case 1: registerStudent(sc); break;
                    case 2: processApplications(); break;
                    case 3: viewSelectedStudents(); break;
                    case 4: conn.close(); System.exit(0);
                    default: System.out.println("Invalid choice!");
                }
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // 1. Student Registration
    static void registerStudent(Scanner sc) throws SQLException {
        System.out.print("Enter name: ");
        sc.nextLine(); // consume newline
        String name = sc.nextLine();
        System.out.print("Enter marks: ");
        float marks = sc.nextFloat();

        System.out.println("Available Courses:");
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM Courses");
        while(rs.next()) {
            System.out.println(rs.getInt("course_id") + ". " + rs.getString("course_name"));
        }

        System.out.print("Select course ID: ");
        int courseId = sc.nextInt();

        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO Students (name, marks, course_id) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, name);
        ps.setFloat(2, marks);
        ps.setInt(3, courseId);
        ps.executeUpdate();

        ResultSet keys = ps.getGeneratedKeys();
        if(keys.next()) {
            int studentId = keys.getInt(1);
            double merit = marks; // simple merit; could include weightage or normalization logic
            PreparedStatement appStmt = conn.prepareStatement(
                "INSERT INTO Applications (student_id, course_id, merit) VALUES (?, ?, ?)");
            appStmt.setInt(1, studentId);
            appStmt.setInt(2, courseId);
            appStmt.setDouble(3, merit);
            appStmt.executeUpdate();
        }

        System.out.println("Student registered successfully!");
    }

    // 2. Admin Processes Applications (Approve/Reject Based on Cutoff)
    static void processApplications() throws SQLException {
        String q = "SELECT a.app_id, s.name, s.marks, c.course_name, c.cutoff " +
                   "FROM Applications a JOIN Students s ON a.student_id=s.student_id " +
                   "JOIN Courses c ON a.course_id=c.course_id WHERE a.status='Pending'";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(q);

        while(rs.next()) {
            int appId = rs.getInt("app_id");
            String name = rs.getString("name");
            String course = rs.getString("course_name");
            float marks = rs.getFloat("marks");
            float cutoff = rs.getFloat("cutoff");
            String status = (marks >= cutoff) ? "Approved" : "Rejected";

            PreparedStatement ps = conn.prepareStatement("UPDATE Applications SET status=? WHERE app_id=?");
            ps.setString(1, status);
            ps.setInt(2, appId);
            ps.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement(
                "UPDATE Students SET status=? WHERE student_id=(SELECT student_id FROM Applications WHERE app_id=?)");
            ps2.setString(1, status);
            ps2.setInt(2, appId);
            ps2.executeUpdate();

            System.out.println("Application of " + name + " for " + course + " => " + status);
        }
    }

    // 3. Display Selected Students
    static void viewSelectedStudents() throws SQLException {
        String q = "SELECT s.name, c.course_name, s.marks FROM Students s " +
                   "JOIN Courses c ON s.course_id = c.course_id WHERE s.status='Approved'";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(q);
        System.out.println("\n--- Selected Students ---");
        while(rs.next()) {
            System.out.println(rs.getString("name") + " | " + rs.getString("course_name") + " | Marks: " + rs.getFloat("marks"));
        }
    }
}
