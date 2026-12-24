package dao;

import database.DBConnection;
import model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class EmployeeDAO {

    // Add Employee
    public boolean addEmployee(Employee employee) {

        String query =
                "INSERT INTO employee(" +
                        "employee_name, gender, phone, department, designation, salary," +
                        "father_name, mother_name, marital_status," +
                        "emergency_contact, emergency_relation," +
                        "joining_date, leaving_date, employment_status, exit_reason" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, employee.getEmployeeName());
            ps.setString(2, employee.getGender());
            ps.setString(3, employee.getPhone());
            ps.setString(4, employee.getDepartment());
            ps.setString(5, employee.getDesignation());
            ps.setDouble(6, employee.getSalary());

            ps.setString(7, employee.getFatherName());
            ps.setString(8, employee.getMotherName());
            ps.setString(9, employee.getMaritalStatus());
            ps.setString(10, employee.getEmergencyContact());
            ps.setString(11, employee.getEmergencyRelation());

            ps.setDate(12, employee.getJoiningDate());

            ps.setDate(13, employee.getLeavingDate());

            ps.setString(14, employee.getEmploymentStatus());

            ps.setString(15, employee.getExitReason());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // View All Employees
    public ArrayList<Employee> getAllEmployees() {

        ArrayList<Employee> employeeList = new ArrayList<>();

        String query =
                "SELECT * FROM employee " +
                        "ORDER BY employee_id ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setEmployeeName(rs.getString("employee_name"));
                employee.setGender(rs.getString("gender"));
                employee.setPhone(rs.getString("phone"));
                employee.setDepartment(rs.getString("department"));
                employee.setDesignation(rs.getString("designation"));
                employee.setSalary(rs.getDouble("salary"));
                employee.setFatherName(rs.getString("father_name"));
                employee.setMotherName(rs.getString("mother_name"));
                employee.setMaritalStatus(rs.getString("marital_status"));
                employee.setEmergencyContact(rs.getString("emergency_contact"));
                employee.setEmergencyRelation(rs.getString("emergency_relation"));
                employee.setMonthlyLeaveLimit(rs.getInt("monthly_leave_limit"));
                employee.setJoiningDate(rs.getDate("joining_date"));
                employee.setLeavingDate(rs.getDate("leaving_date"));
                employee.setEmploymentStatus(rs.getString("employment_status"));
                employee.setExitReason(rs.getString("exit_reason"));

                employeeList.add(employee);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return employeeList;
    }

    // Search Employee
    public Employee searchEmployee(int employeeId) {

        String query = "SELECT * FROM employee WHERE employee_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, employeeId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setEmployeeName(rs.getString("employee_name"));
                employee.setGender(rs.getString("gender"));
                employee.setPhone(rs.getString("phone"));
                employee.setDepartment(rs.getString("department"));
                employee.setDesignation(rs.getString("designation"));
                employee.setSalary(rs.getDouble("salary"));
                employee.setFatherName(rs.getString("father_name"));
                employee.setMotherName(rs.getString("mother_name"));
                employee.setMaritalStatus(rs.getString("marital_status"));
                employee.setEmergencyContact(rs.getString("emergency_contact"));
                employee.setEmergencyRelation(rs.getString("emergency_relation"));
                employee.setMonthlyLeaveLimit(rs.getInt("monthly_leave_limit"));
                employee.setJoiningDate(rs.getDate("joining_date"));
                employee.setLeavingDate(rs.getDate("leaving_date"));
                employee.setEmploymentStatus(rs.getString("employment_status"));
                employee.setExitReason(rs.getString("exit_reason"));

                return employee;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update Employee
    public boolean updateEmployee(Employee employee) {

        String query =
                "UPDATE employee SET " +
                        "employee_name=?, " +
                        "gender=?, " +
                        "phone=?, " +
                        "department=?, " +
                        "designation=?, " +
                        "salary=?, " +
                        "father_name=?, " +
                        "mother_name=?, " +
                        "marital_status=?, " +
                        "emergency_contact=?, " +
                        "emergency_relation=?, " +
                        "joining_date=?, " +
                        "leaving_date=?, " +
                        "employment_status=?, " +
                        "exit_reason=? " +
                        "WHERE employee_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, employee.getEmployeeName());
            ps.setString(2, employee.getGender());
            ps.setString(3, employee.getPhone());
            ps.setString(4, employee.getDepartment());
            ps.setString(5, employee.getDesignation());
            ps.setDouble(6, employee.getSalary());

            ps.setString(7, employee.getFatherName());
            ps.setString(8, employee.getMotherName());
            ps.setString(9, employee.getMaritalStatus());
            ps.setString(10, employee.getEmergencyContact());
            ps.setString(11, employee.getEmergencyRelation());

            ps.setDate(12, employee.getJoiningDate());
            ps.setDate(13, employee.getLeavingDate());
            ps.setString(14, employee.getEmploymentStatus());
            ps.setString(15, employee.getExitReason());
            ps.setInt(16, employee.getEmployeeId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //=========================================
// Deactivate Employee
//=========================================

    public boolean deactivateEmployee(int employeeId,
                                      java.sql.Date leavingDate,
                                      String exitReason) {

        String query = """
        UPDATE employee
        SET employment_status = ?,
            leaving_date = ?,
            exit_reason = ?
        WHERE employee_id = ?
        """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, "Inactive");

            ps.setDate(2, leavingDate);

            ps.setString(3, exitReason);

            ps.setInt(4, employeeId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            return false;

        }

    }

    public boolean reactivateEmployee(int employeeId) {

        String query = """
        UPDATE employee
        SET employment_status = ?,
            leaving_date = NULL,
            exit_reason = NULL
        WHERE employee_id = ?
        """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, "Active");
            ps.setInt(2, employeeId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
            return false;

        }
    }

    // Get Total Employee Count
    public int getEmployeeCount() {

        String query =
                "SELECT COUNT(*) " +
                        "FROM employee " +
                        "WHERE employment_status='Active'";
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

    // ======================================
    // Get Employee Names for Attendance
    // ======================================

    public ArrayList<Employee> getEmployeeList() {

        ArrayList<Employee> list = new ArrayList<>();

        String query =
                "SELECT employee_id, employee_name, department, " +
                        "monthly_leave_limit, joining_date " +
                        "FROM employee " +
                        "WHERE employment_status = 'Active' " +
                        "ORDER BY employee_id ASC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setEmployeeName(rs.getString("employee_name"));
                employee.setDepartment(rs.getString("department"));
                employee.setMonthlyLeaveLimit(rs.getInt("monthly_leave_limit"));
                employee.setJoiningDate(rs.getDate("joining_date"));

                list.add(employee);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return list;

    }

    public ArrayList<Employee> getAllEmployeeList() {        ArrayList<Employee> list = new ArrayList<>();

        String query =
                "SELECT employee_id, employee_name, department, " +
                        "monthly_leave_limit, employment_status " +
                        "FROM employee " +
                        "ORDER BY employee_id ASC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setEmployeeName(rs.getString("employee_name"));
                employee.setDepartment(rs.getString("department"));
                employee.setMonthlyLeaveLimit(rs.getInt("monthly_leave_limit"));
                employee.setEmploymentStatus(rs.getString("employment_status"));
                list.add(employee);

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return list;

    }

    public ArrayList<Employee> getActiveEmployeeList() {

        ArrayList<Employee> list = new ArrayList<>();

        String query =
                "SELECT * FROM employee " +
                        "WHERE employment_status='Active' " +
                        "ORDER BY employee_id ASC ";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setEmployeeName(rs.getString("employee_name"));
                employee.setDepartment(rs.getString("department"));
                employee.setDesignation(rs.getString("designation"));
                employee.setPhone(rs.getString("phone"));
                employee.setGender(rs.getString("gender"));
                employee.setSalary(rs.getDouble("salary"));
                employee.setEmploymentStatus(rs.getString("employment_status"));

                list.add(employee);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public ArrayList<Employee> getInactiveEmployeeList() {

        ArrayList<Employee> list = new ArrayList<>();

        String query =
                "SELECT * FROM employee " +
                        "WHERE employment_status='Inactive' " +
                        "ORDER BY employee_id ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setEmployeeName(rs.getString("employee_name"));
                employee.setDepartment(rs.getString("department"));
                employee.setDesignation(rs.getString("designation"));
                employee.setPhone(rs.getString("phone"));
                employee.setGender(rs.getString("gender"));
                employee.setSalary(rs.getDouble("salary"));
                employee.setEmploymentStatus(rs.getString("employment_status"));

                list.add(employee);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int getTotalEmployees() {

        String query = "SELECT COUNT(*) FROM employee";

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

    public int getActiveEmployees() {

        String query =
                "SELECT COUNT(*) FROM employee WHERE employment_status='Active'";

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

    public int getInactiveEmployees() {

        String query =
                "SELECT COUNT(*) FROM employee WHERE employment_status='Inactive'";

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


}