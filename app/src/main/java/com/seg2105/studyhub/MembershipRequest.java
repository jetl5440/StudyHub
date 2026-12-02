package com.seg2105.studyhub;

// A student's request to join a study group
public class MembershipRequest {

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_ACCEPTED = "Accepted";
    public static final String STATUS_REJECTED = "Rejected";

    private int id;
    private int groupId;
    private String studentUsername;
    private String status;

    // Filled in from the other tables, only used for display
    private String groupName = "";
    private String studentName = "";

    public MembershipRequest(int id, int groupId, String studentUsername, String status) {
        this.id = id;
        this.groupId = groupId;
        this.studentUsername = studentUsername;
        this.status = status;
    }

    public int getId() { return id; }
    public int getGroupId() { return groupId; }
    public String getStudentUsername() { return studentUsername; }
    public String getStatus() { return status; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}
