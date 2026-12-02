package com.seg2105.studyhub;

// A study group created by a study group leader for one of their courses
public class StudyGroup {

    private int id;
    private String leaderUsername; // the study group leader who owns the group
    private int courseId;
    private String name;
    private String description;
    private String meetingDetails; // e.g. "Tuesdays 6pm, Library room 201"
    private int capacity;          // maximum number of members
    private boolean active;        // inactive groups don't show up in searches

    // Filled in from the course and category tables, only used for display
    private String courseCode = "";
    private String courseTitle = "";
    private String categoryName = "";

    public StudyGroup(int id, String leaderUsername, int courseId, String name, String description,
                      String meetingDetails, int capacity, boolean active) {
        this.id = id;
        this.leaderUsername = leaderUsername;
        this.courseId = courseId;
        this.name = name;
        this.description = description;
        this.meetingDetails = meetingDetails;
        this.capacity = capacity;
        this.active = active;
    }

    public int getId() { return id; }
    public String getLeaderUsername() { return leaderUsername; }
    public int getCourseId() { return courseId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getMeetingDetails() { return meetingDetails; }
    public int getCapacity() { return capacity; }
    public boolean isActive() { return active; }

    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public String getCategoryName() { return categoryName; }

    public void setCourseInfo(String courseCode, String courseTitle, String categoryName) {
        this.courseCode = courseCode == null ? "" : courseCode;
        this.courseTitle = courseTitle == null ? "" : courseTitle;
        this.categoryName = categoryName == null ? "(category removed)" : categoryName;
    }
}
