package model;

import java.sql.Date;

public class Attendance {

    private int attendanceId;
    private int employeeId;
    private Date attendanceDate;
    private String status;
    private String leaveReason;

    // Default Constructor
    public Attendance() {
    }

    // Parameterized Constructor
    public Attendance(int attendanceId,
                      int employeeId,
                      Date attendanceDate,
                      String status) {

        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.attendanceDate = attendanceDate;
        this.status = status;

    }

    // Getters & Setters

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public Date getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(Date attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLeaveReason() {
        return leaveReason;
    }

    public void setLeaveReason(String leaveReason) {
        this.leaveReason = leaveReason;
    }

}