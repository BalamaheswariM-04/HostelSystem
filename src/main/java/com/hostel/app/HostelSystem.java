package com.hostel.app;

import java.sql.*;
import java.util.Scanner;

public class HostelSystem {
    private static final String URL = "jdbc:mysql://localhost:3306/hosteldb";
    private static final String USER = "root";      // Replace with your MySQL username
    private static final String PASSWORD = "141204";  // Replace with your MySQL password

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Scanner sc = new Scanner(System.in);
            int choice = 0;

            do {
                System.out.println("===== HOSTEL ROOM ALLOCATION SYSTEM =====");
                System.out.println("1. Add Student");
                System.out.println("2. View Students");
                System.out.println("3. Add Room");
                System.out.println("4. Allocate Room");
                System.out.println("5. View Allocations");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        addStudent(conn, sc);
                        break;
                    case 2:
                        viewStudents(conn);
                        break;
                    case 3:
                        addRoom(conn, sc);
                        break;
                    case 4:
                        allocateRoom(conn, sc);
                        break;
                    case 5:
                        viewAllocations(conn);
                        break;
                    case 6:
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println("Invalid choice!");
                        break;
                }

            } while (choice != 6);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add Student
    private static void addStudent(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Department: ");
            String dept = sc.nextLine();

            String sql = "INSERT INTO students (name, department) VALUES (?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, dept);
            pst.executeUpdate();

            System.out.println("Student added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View Students
    private static void viewStudents(Connection conn) {
        try {
            String sql = "SELECT * FROM students";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            System.out.println("SID\tName\tDepartment");
            while (rs.next()) {
                System.out.println(rs.getInt("sid") + "\t" +
                                   rs.getString("name") + "\t" +
                                   rs.getString("department"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add Room
    private static void addRoom(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Room Number: ");
            String roomNo = sc.nextLine();
            System.out.print("Enter Capacity: ");
            int capacity = Integer.parseInt(sc.nextLine());

            String sql = "INSERT INTO rooms (room_no, capacity) VALUES (?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, roomNo);
            pst.setInt(2, capacity);
            pst.executeUpdate();

            System.out.println("Room added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Allocate Room
    private static void allocateRoom(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Student ID to allocate: ");
            int sid = Integer.parseInt(sc.nextLine());
            System.out.print("Enter Room ID to allocate: ");
            int rid = Integer.parseInt(sc.nextLine());

            // Check room capacity
            String checkSql = "SELECT capacity, occupied FROM rooms WHERE rid = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, rid);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                int capacity = rs.getInt("capacity");
                int occupied = rs.getInt("occupied");
                if (occupied < capacity) {
                    // Allocate room
                    String allocSql = "INSERT INTO allocation (sid, rid) VALUES (?, ?)";
                    PreparedStatement allocStmt = conn.prepareStatement(allocSql);
                    allocStmt.setInt(1, sid);
                    allocStmt.setInt(2, rid);
                    allocStmt.executeUpdate();

                    // Update room occupied count
                    String updateSql = "UPDATE rooms SET occupied = occupied + 1 WHERE rid = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setInt(1, rid);
                    updateStmt.executeUpdate();

                    System.out.println("Room allocated successfully!");
                } else {
                    System.out.println("Room is full!");
                }
            } else {
                System.out.println("Room ID not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View Allocations
    private static void viewAllocations(Connection conn) {
        try {
            String sql = "SELECT a.aid, s.name, s.department, r.room_no " +
                         "FROM allocation a " +
                         "JOIN students s ON a.sid = s.sid " +
                         "JOIN rooms r ON a.rid = r.rid";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            System.out.println("Aid\tStudent\tDepartment\tRoom");
            while (rs.next()) {
                System.out.println(rs.getInt("aid") + "\t" +
                                   rs.getString("name") + "\t" +
                                   rs.getString("department") + "\t" +
                                   rs.getString("room_no"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
