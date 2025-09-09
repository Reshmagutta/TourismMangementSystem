import java.sql.*;
import java.util.Scanner;

public class TourismApp {

    static final String URL = "jdbc:mysql://localhost:3306/tourismdb";
    static final String USER = "root";
    static final String PASS = ""; // or your root password

    static Connection conn;
    static Scanner sc = new Scanner(System.in);
    static int loggedInUserId = -1; // to track the current user

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Connected to database!");

            // Step 1: User login or registration
            loginOrRegister();

            // Step 2: Show tourism system menu
            while (true) {
                System.out.println("\n--- Tourism Management System ---");
                System.out.println("1. View Packages");
                System.out.println("2. Book Package");
                System.out.println("3. View My Bookings");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        viewPackages();
                        break;
                    case 2:
                        bookPackage();
                        break;
                    case 3:
                        viewBookings();
                        break;
                    case 4:
                        System.out.println("Goodbye!");
                        conn.close();
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 Login or Register
    public static void loginOrRegister() throws SQLException {
        System.out.println("--- Welcome to Tourism App ---");
        System.out.println("1. New User (Register)");
        System.out.println("2. Existing User (Login)");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();
        sc.nextLine(); // consume newline

        if (choice == 1) {
            // Register new user
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Email: ");
            String email = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                loggedInUserId = rs.getInt(1); // store new user id
            }

            System.out.println("Registration successful! Logged in as " + name);

        } else if (choice == 2) {
            // Login existing user
            System.out.print("Enter Email: ");
            String email = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            String sql = "SELECT id, name FROM users WHERE email=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                loggedInUserId = rs.getInt("id");
                String name = rs.getString("name");
                System.out.println("Login successful! Welcome back, " + name);
            } else {
                System.out.println("Invalid credentials! Exiting...");
                System.exit(0);
            }
        } else {
            System.out.println("Invalid choice! Exiting...");
            System.exit(0);
        }
    }

    // 🔹 View all packages
    public static void viewPackages() throws SQLException {
        String sql = "SELECT * FROM packages";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " +
                    rs.getString("package_name") + " | " +
                    rs.getString("description") + " | " +
                    rs.getDouble("price") + " | " +
                    rs.getString("duration"));
        }
    }

    // 🔹 Book a package
    public static void bookPackage() throws SQLException {
        System.out.print("Enter Package ID: ");
        int packageId = sc.nextInt();

        String sql = "INSERT INTO bookings (user_id, package_id) VALUES (?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, loggedInUserId); // logged-in user
        ps.setInt(2, packageId);
        ps.executeUpdate();

        System.out.println("Booking successful!");
    }

    // 🔹 View bookings of the current user
    public static void viewBookings() throws SQLException {
        String sql = "SELECT b.id, p.package_name, p.price, p.duration " +
                     "FROM bookings b JOIN packages p ON b.package_id = p.id " +
                     "WHERE b.user_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, loggedInUserId);
        ResultSet rs = ps.executeQuery();

        System.out.println("Your Bookings:");
        while (rs.next()) {
            System.out.println("Booking ID: " + rs.getInt("id") +
                    " | " + rs.getString("package_name") +
                    " | " + rs.getDouble("price") +
                    " | " + rs.getString("duration"));
        }
    }
}
