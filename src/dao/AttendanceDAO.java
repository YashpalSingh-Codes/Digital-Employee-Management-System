package dao;

import model.AttendanceReport;

import database.DBConnection;
import model.Attendance;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class AttendanceDAO {

    //=========================================
    // Mark Attendance
    //=========================================

    public boolean markAttendance(Attendance attendance) {

        String query = "INSERT INTO attendance(employee_id, attendance_date, status, leave_reason) VALUES(?,?,?,?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, attendance.getEmployeeId());
            ps.setDate(2, attendance.getAttendanceDate());
            ps.setString(3, attendance.getStatus());
            ps.setString(4, attendance.getLeaveReason());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            return false;

        }

    }

    //=========================================
    // View Attendance
    //=========================================

    public ArrayList<Attendance> getAllAttendance() {

        ArrayList<Attendance> list = new ArrayList<>();

        String query = "SELECT *\n" +
                "FROM attendance\n" +
                "ORDER BY attendance_date DESC, employee_id;";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Attendance attendance = new Attendance();

                attendance.setEmployeeId(
                        rs.getInt("employee_id")
                );

                attendance.setAttendanceDate(
                        rs.getDate("attendance_date")
                );

                attendance.setStatus(
                        rs.getString("status")
                );

                attendance.setLeaveReason(
                        rs.getString("leave_reason")
                );

                list.add(attendance);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return list;

    }

    //=========================================
    // Present Today
    //=========================================

    public int getPresentCountToday() {

        String query =
                "SELECT COUNT(*) FROM attendance WHERE attendance_date = CURDATE() AND status='Present'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return rs.getInt(1);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return 0;

    }

    //=========================================
    // Absent Today
    //=========================================

    public int getAbsentCountToday() {

        String query =
                "SELECT COUNT(*) FROM attendance WHERE attendance_date = CURDATE() AND status='Absent'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return rs.getInt(1);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return 0;

    }

    //=========================================
// Check Attendance Already Marked
//=========================================

    public boolean isAttendanceMarked(int employeeId, Date attendanceDate) {

        String query =
                "SELECT COUNT(*) FROM attendance WHERE employee_id = ? AND attendance_date = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, employeeId);

            ps.setDate(2, attendanceDate);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return rs.getInt(1) > 0;

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return false;

    }

    public int getLeavesTakenThisMonth(int employeeId) {

        String query =
                """
                SELECT COUNT(*)
                FROM attendance
                WHERE employee_id = ?
                AND status = 'Leave'
                AND MONTH(attendance_date) = MONTH(CURDATE())
                AND YEAR(attendance_date) = YEAR(CURDATE())
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, employeeId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    //=========================================
// Bulk Save Attendance
//=========================================

    public boolean markAttendanceList(ArrayList<Attendance> attendanceList) {

        String query =
                "INSERT INTO attendance(employee_id, attendance_date, status, leave_reason) VALUES(?,?,?,?)";

        Connection connection = null;

        try {

            connection = DBConnection.getConnection();

            connection.setAutoCommit(false);

            PreparedStatement ps = connection.prepareStatement(query);

            for (Attendance attendance : attendanceList) {

                ps.setInt(1, attendance.getEmployeeId());
                ps.setDate(2, attendance.getAttendanceDate());
                ps.setString(3, attendance.getStatus());
                ps.setString(4, attendance.getLeaveReason());

                ps.addBatch();
            }

            ps.executeBatch();

            connection.commit();

            return true;

        } catch (Exception e) {

            try {

                if (connection != null) {
                    connection.rollback();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();

            return false;

        } finally {

            try {

                if (connection != null) {

                    connection.setAutoCommit(true);

                    connection.close();

                }

            } catch (Exception e) {

                e.printStackTrace();

            }

        }

    }


//=========================================
// Get Attendance For A Particular Date
//=========================================

    public HashMap<Integer, Attendance> getAttendanceByDate(Date date) {

        HashMap<Integer, Attendance> attendanceMap = new HashMap<>();

        String query = """
            SELECT employee_id, attendance_date, status, leave_reason
            FROM attendance
            WHERE attendance_date = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setDate(1, date);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Attendance attendance = new Attendance();

                    attendance.setEmployeeId(rs.getInt("employee_id"));
                    attendance.setAttendanceDate(rs.getDate("attendance_date"));
                    attendance.setStatus(rs.getString("status"));
                    attendance.setLeaveReason(rs.getString("leave_reason"));

                    attendanceMap.put(
                            attendance.getEmployeeId(),
                            attendance
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return attendanceMap;
    }


    //=========================================
// Get Attendance Report
//=========================================

    public ArrayList<AttendanceReport> getAttendanceReport() {

        ArrayList<AttendanceReport> list = new ArrayList<>();

        String query = """
            SELECT
                a.employee_id,
                e.employee_name,
                a.attendance_date,
                a.status,
                a.leave_reason
            FROM attendance a
            INNER JOIN employee e
                    ON a.employee_id = e.employee_id
            ORDER BY a.attendance_date DESC,
                     a.employee_id ASC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                AttendanceReport report = new AttendanceReport();

                report.setEmployeeId(
                        rs.getInt("employee_id")
                );

                report.setEmployeeName(
                        rs.getString("employee_name")
                );

                report.setAttendanceDate(
                        rs.getDate("attendance_date")
                );

                report.setStatus(
                        rs.getString("status")
                );

                report.setLeaveReason(
                        rs.getString("leave_reason")
                );

                list.add(report);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return list;

    }

    //=========================================
// Filter Attendance Report
//=========================================

    public ArrayList<AttendanceReport> filterAttendanceReport(
            String fromDate,
            String toDate,
            Integer employeeId,
            String status) {

        ArrayList<AttendanceReport> list = new ArrayList<>();

        StringBuilder query = new StringBuilder("""
        SELECT
            a.employee_id,
            e.employee_name,
            a.attendance_date,
            a.status,
            a.leave_reason
        FROM attendance a
        INNER JOIN employee e
            ON a.employee_id = e.employee_id
        WHERE 1=1
        """);

        ArrayList<Object> parameters = new ArrayList<>();

        if (!fromDate.isBlank()) {

            query.append(" AND a.attendance_date >= ?");
            parameters.add(Date.valueOf(fromDate));

        }

        if (!toDate.isBlank()) {

            query.append(" AND a.attendance_date <= ?");
            parameters.add(Date.valueOf(toDate));

        }

        if (employeeId != null) {

            query.append(" AND a.employee_id = ?");
            parameters.add(employeeId);

        }

        if (!status.equals("All")) {

            query.append(" AND a.status = ?");
            parameters.add(status);

        }

        query.append(" ORDER BY a.attendance_date DESC, e.employee_name");

        System.out.println(query.toString());
        try (Connection connection = DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {

                ps.setObject(i + 1, parameters.get(i));

            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                AttendanceReport report =
                        new AttendanceReport();

                report.setEmployeeId(
                        rs.getInt("employee_id"));

                report.setEmployeeName(
                        rs.getString("employee_name"));

                report.setAttendanceDate(
                        rs.getDate("attendance_date"));

                report.setStatus(
                        rs.getString("status"));

                report.setLeaveReason(
                        rs.getString("leave_reason"));

                list.add(report);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return list;

    }

}