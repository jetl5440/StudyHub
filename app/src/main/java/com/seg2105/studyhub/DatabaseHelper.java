package com.seg2105.studyhub;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studyhub.db";
    private static final int DATABASE_VERSION = 4;
    private static final String TABLE_USERS = "users";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_COURSES = "courses";
    private static final String TABLE_TASKS = "tasks";
    private static final String TABLE_GROUPS = "study_groups";
    private static final String TABLE_REQUESTS = "membership_requests";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "firstName TEXT, "
                + "lastName TEXT, "
                + "email TEXT, "
                + "username TEXT UNIQUE COLLATE NOCASE, "
                + "password TEXT, "
                + "role TEXT, "
                + "studentNumber TEXT, "
                + "disabled INTEGER DEFAULT 0)");

        createCategoriesTable(db);
        createCoursesAndTasksTables(db);
        createGroupTables(db);

        // The single admin account is created when the database is first made
        ContentValues admin = new ContentValues();
        admin.put("firstName", "Admin");
        admin.put("lastName", "StudyHub");
        admin.put("email", "admin@studyhub.com");
        admin.put("username", "admin");
        admin.put("password", "XPI76SZUqyCjVxgnUjm0");
        admin.put("role", "Admin");
        db.insert(TABLE_USERS, null, admin);
    }

    private void createCategoriesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT UNIQUE COLLATE NOCASE, "
                + "description TEXT)");
    }

    private void createCoursesAndTasksTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_COURSES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "owner TEXT, "
                + "code TEXT, "
                + "title TEXT, "
                + "categoryId INTEGER, "
                + "term TEXT, "
                + "location TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_TASKS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "courseId INTEGER, "
                + "owner TEXT, "
                + "title TEXT, "
                + "description TEXT, "
                + "dueDate TEXT, "
                + "status TEXT)");
    }

    private void createGroupTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_GROUPS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "leader TEXT, "
                + "courseId INTEGER, "
                + "name TEXT, "
                + "description TEXT, "
                + "meetingDetails TEXT, "
                + "capacity INTEGER, "
                + "active INTEGER DEFAULT 1)");

        db.execSQL("CREATE TABLE " + TABLE_REQUESTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "groupId INTEGER, "
                + "student TEXT, "
                + "status TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 2 (Deliverable 2) added disabled accounts and course categories.
        // Upgrade without deleting the accounts that already exist.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN disabled INTEGER DEFAULT 0");
            createCategoriesTable(db);
        }
        // Version 3 (Deliverable 3) added students' courses and tasks
        if (oldVersion < 3) {
            createCoursesAndTasksTables(db);
        }
        // Version 4 (Deliverable 4) added study groups and membership requests
        if (oldVersion < 4) {
            createGroupTables(db);
        }
    }

    // Adds a student or study group leader. Returns false if it could not be saved.
    public boolean addUser(Student user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("firstName", user.getFirstName());
        values.put("lastName", user.getLastName());
        values.put("email", user.getEmail());
        values.put("username", user.getUsername());
        values.put("password", user.getPassword());
        values.put("role", user.getRole());
        values.put("studentNumber", user.getStudentNumber());
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // Usernames are compared without caring about upper/lower case
    public boolean usernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_USERS
                + " WHERE username = ? COLLATE NOCASE", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Returns the user if the username and password match, otherwise null
    public User login(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS
                + " WHERE username = ? COLLATE NOCASE AND password = ?", new String[]{username, password});
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public User getUser(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS
                + " WHERE username = ? COLLATE NOCASE", new String[]{username});
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS, null);
        while (cursor.moveToNext()) {
            users.add(cursorToUser(cursor));
        }
        cursor.close();
        return users;
    }

    // Turns a database row back into the right kind of User object
    private User cursorToUser(Cursor cursor) {
        String firstName = cursor.getString(cursor.getColumnIndexOrThrow("firstName"));
        String lastName = cursor.getString(cursor.getColumnIndexOrThrow("lastName"));
        String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
        String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
        String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
        String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
        String studentNumber = cursor.getString(cursor.getColumnIndexOrThrow("studentNumber"));
        boolean disabled = cursor.getInt(cursor.getColumnIndexOrThrow("disabled")) == 1;

        User user;
        if (role.equals("Admin")) {
            user = new Admin(firstName, lastName, email, username, password);
        } else if (role.equals("Study Group Leader")) {
            user = new StudyGroupLeader(firstName, lastName, email, username, password, studentNumber);
        } else {
            user = new Student(firstName, lastName, email, username, password, studentNumber);
        }
        user.setDisabled(disabled);
        return user;
    }

    // ---------- Admin: managing user accounts ----------

    public void setUserDisabled(String username, boolean disabled) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("disabled", disabled ? 1 : 0);
        // The admin account can never be disabled
        db.update(TABLE_USERS, values, "username = ? AND role != 'Admin'", new String[]{username});
    }

    public void deleteUser(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        // The admin account can never be deleted
        int deleted = db.delete(TABLE_USERS, "username = ? AND role != 'Admin'", new String[]{username});
        if (deleted > 0) {
            // Also remove the student's courses and tasks so nothing is left behind
            db.delete(TABLE_TASKS, "owner = ? COLLATE NOCASE", new String[]{username});
            db.delete(TABLE_COURSES, "owner = ? COLLATE NOCASE", new String[]{username});
            // ...and their study groups (with all requests to them) and their own requests
            for (StudyGroup group : getGroupsForLeader(username)) {
                db.delete(TABLE_REQUESTS, "groupId = ?", new String[]{String.valueOf(group.getId())});
            }
            db.delete(TABLE_GROUPS, "leader = ? COLLATE NOCASE", new String[]{username});
            db.delete(TABLE_REQUESTS, "student = ? COLLATE NOCASE", new String[]{username});
        }
    }

    // ---------- Admin: managing course categories ----------

    public boolean addCategory(String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        return db.insert(TABLE_CATEGORIES, null, values) != -1;
    }

    public boolean updateCategory(int id, String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        return db.update(TABLE_CATEGORIES, values, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public void deleteCategory(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CATEGORIES, "id = ?", new String[]{String.valueOf(id)});
    }

    // Checks if another category already uses this name (ignoring the one being edited)
    public boolean categoryNameExists(String name, int ignoreId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_CATEGORIES
                + " WHERE name = ? COLLATE NOCASE AND id != ?",
                new String[]{name, String.valueOf(ignoreId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Category getCategory(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES + " WHERE id = ?",
                new String[]{String.valueOf(id)});
        Category category = null;
        if (cursor.moveToFirst()) {
            category = new Category(cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")));
        }
        cursor.close();
        return category;
    }

    public ArrayList<Category> getAllCategories() {
        ArrayList<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES + " ORDER BY name", null);
        while (cursor.moveToNext()) {
            categories.add(new Category(cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description"))));
        }
        cursor.close();
        return categories;
    }

    // ---------- Student: managing their own courses ----------

    private ContentValues courseValues(Course course) {
        ContentValues values = new ContentValues();
        values.put("owner", course.getOwnerUsername());
        values.put("code", course.getCode());
        values.put("title", course.getTitle());
        values.put("categoryId", course.getCategoryId());
        values.put("term", course.getTerm());
        values.put("location", course.getLocation());
        return values;
    }

    public boolean addCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.insert(TABLE_COURSES, null, courseValues(course)) != -1;
    }

    // Only updates the course if it belongs to the same student
    public boolean updateCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.update(TABLE_COURSES, courseValues(course), "id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(course.getId()), course.getOwnerUsername()}) > 0;
    }

    // Rule: deleting a course always deletes all of the tasks that belong to it
    public void deleteCourse(int courseId, String owner) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deleted = db.delete(TABLE_COURSES, "id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(courseId), owner});
        if (deleted > 0) {
            db.delete(TABLE_TASKS, "courseId = ?", new String[]{String.valueOf(courseId)});
            // Study groups linked to the course are deleted too, with their requests
            db.execSQL("DELETE FROM " + TABLE_REQUESTS + " WHERE groupId IN (SELECT id FROM "
                    + TABLE_GROUPS + " WHERE courseId = ?)", new Object[]{courseId});
            db.delete(TABLE_GROUPS, "courseId = ?", new String[]{String.valueOf(courseId)});
        }
    }

    // A student can't have the same course code twice in the same term
    public boolean courseExists(String owner, String code, String term, int ignoreId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_COURSES
                        + " WHERE owner = ? COLLATE NOCASE AND code = ? COLLATE NOCASE"
                        + " AND term = ? COLLATE NOCASE AND id != ?",
                new String[]{owner, code, term, String.valueOf(ignoreId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    private Course cursorToCourse(Cursor cursor) {
        return new Course(cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("owner")),
                cursor.getString(cursor.getColumnIndexOrThrow("code")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getInt(cursor.getColumnIndexOrThrow("categoryId")),
                cursor.getString(cursor.getColumnIndexOrThrow("term")),
                cursor.getString(cursor.getColumnIndexOrThrow("location")));
    }

    // Returns the course only if it belongs to this student, otherwise null
    public Course getCourse(int courseId, String owner) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COURSES
                        + " WHERE id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(courseId), owner});
        Course course = null;
        if (cursor.moveToFirst()) {
            course = cursorToCourse(cursor);
        }
        cursor.close();
        return course;
    }

    public ArrayList<Course> getCoursesForStudent(String owner) {
        ArrayList<Course> courses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COURSES
                + " WHERE owner = ? COLLATE NOCASE ORDER BY code", new String[]{owner});
        while (cursor.moveToNext()) {
            courses.add(cursorToCourse(cursor));
        }
        cursor.close();
        return courses;
    }

    // ---------- Student: managing the tasks of a course ----------

    private ContentValues taskValues(Task task) {
        ContentValues values = new ContentValues();
        values.put("courseId", task.getCourseId());
        values.put("owner", task.getOwnerUsername());
        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("dueDate", task.getDueDate());
        values.put("status", task.getStatus());
        return values;
    }

    public boolean addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.insert(TABLE_TASKS, null, taskValues(task)) != -1;
    }

    public boolean updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.update(TABLE_TASKS, taskValues(task), "id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(task.getId()), task.getOwnerUsername()}) > 0;
    }

    public void setTaskStatus(int taskId, String owner, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", status);
        db.update(TABLE_TASKS, values, "id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(taskId), owner});
    }

    public void deleteTask(int taskId, String owner) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, "id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(taskId), owner});
    }

    private Task cursorToTask(Cursor cursor) {
        return new Task(cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getInt(cursor.getColumnIndexOrThrow("courseId")),
                cursor.getString(cursor.getColumnIndexOrThrow("owner")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getString(cursor.getColumnIndexOrThrow("dueDate")),
                cursor.getString(cursor.getColumnIndexOrThrow("status")));
    }

    // Returns the task only if it belongs to this student, otherwise null
    public Task getTask(int taskId, String owner) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS
                        + " WHERE id = ? AND owner = ? COLLATE NOCASE",
                new String[]{String.valueOf(taskId), owner});
        Task task = null;
        if (cursor.moveToFirst()) {
            task = cursorToTask(cursor);
        }
        cursor.close();
        return task;
    }

    // Tasks of one course, the ones due first at the top
    public ArrayList<Task> getTasksForCourse(int courseId, String owner) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS
                        + " WHERE courseId = ? AND owner = ? COLLATE NOCASE ORDER BY dueDate",
                new String[]{String.valueOf(courseId), owner});
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor));
        }
        cursor.close();
        return tasks;
    }

    public int countTasksForCourse(int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_TASKS + " WHERE courseId = ?",
                new String[]{String.valueOf(courseId)});
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    public int countGroupsForCourse(int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_GROUPS + " WHERE courseId = ?",
                new String[]{String.valueOf(courseId)});
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    // ---------- Study group leader: managing their study groups ----------

    // Every group query joins the course and category so we can show and search them
    private static final String GROUP_QUERY = "SELECT g.*, c.code AS courseCode, "
            + "c.title AS courseTitle, cat.name AS categoryName FROM " + TABLE_GROUPS + " g "
            + "LEFT JOIN " + TABLE_COURSES + " c ON g.courseId = c.id "
            + "LEFT JOIN " + TABLE_CATEGORIES + " cat ON c.categoryId = cat.id ";

    private ContentValues groupValues(StudyGroup group) {
        ContentValues values = new ContentValues();
        values.put("leader", group.getLeaderUsername());
        values.put("courseId", group.getCourseId());
        values.put("name", group.getName());
        values.put("description", group.getDescription());
        values.put("meetingDetails", group.getMeetingDetails());
        values.put("capacity", group.getCapacity());
        values.put("active", group.isActive() ? 1 : 0);
        return values;
    }

    public boolean addGroup(StudyGroup group) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.insert(TABLE_GROUPS, null, groupValues(group)) != -1;
    }

    // Authorization: only the leader who owns the group can change it
    public boolean updateGroup(StudyGroup group) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.update(TABLE_GROUPS, groupValues(group), "id = ? AND leader = ? COLLATE NOCASE",
                new String[]{String.valueOf(group.getId()), group.getLeaderUsername()}) > 0;
    }

    public void setGroupActive(int groupId, String leader, boolean active) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("active", active ? 1 : 0);
        db.update(TABLE_GROUPS, values, "id = ? AND leader = ? COLLATE NOCASE",
                new String[]{String.valueOf(groupId), leader});
    }

    // Rule: deleting a group also deletes every membership request for it
    public void deleteGroup(int groupId, String leader) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deleted = db.delete(TABLE_GROUPS, "id = ? AND leader = ? COLLATE NOCASE",
                new String[]{String.valueOf(groupId), leader});
        if (deleted > 0) {
            db.delete(TABLE_REQUESTS, "groupId = ?", new String[]{String.valueOf(groupId)});
        }
    }

    // A leader can't have two groups with the same name
    public boolean groupNameExists(String leader, String name, int ignoreId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_GROUPS
                        + " WHERE leader = ? COLLATE NOCASE AND name = ? COLLATE NOCASE AND id != ?",
                new String[]{leader, name, String.valueOf(ignoreId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    private StudyGroup cursorToGroup(Cursor cursor) {
        StudyGroup group = new StudyGroup(cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("leader")),
                cursor.getInt(cursor.getColumnIndexOrThrow("courseId")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getString(cursor.getColumnIndexOrThrow("meetingDetails")),
                cursor.getInt(cursor.getColumnIndexOrThrow("capacity")),
                cursor.getInt(cursor.getColumnIndexOrThrow("active")) == 1);
        group.setCourseInfo(cursor.getString(cursor.getColumnIndexOrThrow("courseCode")),
                cursor.getString(cursor.getColumnIndexOrThrow("courseTitle")),
                cursor.getString(cursor.getColumnIndexOrThrow("categoryName")));
        return group;
    }

    private ArrayList<StudyGroup> queryGroups(String sql, String[] args) {
        ArrayList<StudyGroup> groups = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args);
        while (cursor.moveToNext()) {
            groups.add(cursorToGroup(cursor));
        }
        cursor.close();
        return groups;
    }

    // Any signed-in student can look at a group, so this does not check the owner
    public StudyGroup getGroup(int groupId) {
        ArrayList<StudyGroup> groups = queryGroups(GROUP_QUERY + "WHERE g.id = ?",
                new String[]{String.valueOf(groupId)});
        return groups.isEmpty() ? null : groups.get(0);
    }

    public ArrayList<StudyGroup> getGroupsForLeader(String leader) {
        return queryGroups(GROUP_QUERY + "WHERE g.leader = ? COLLATE NOCASE ORDER BY g.name",
                new String[]{leader});
    }

    public static final String SEARCH_COURSE_CODE = "Course code";
    public static final String SEARCH_COURSE_TITLE = "Course title";
    public static final String SEARCH_CATEGORY = "Category";

    // Students only discover ACTIVE groups. An empty search shows all of them.
    public ArrayList<StudyGroup> searchActiveGroups(String searchBy, String text) {
        String column;
        if (SEARCH_COURSE_TITLE.equals(searchBy)) {
            column = "c.title";
        } else if (SEARCH_CATEGORY.equals(searchBy)) {
            column = "cat.name";
        } else {
            column = "c.code";
        }
        return queryGroups(GROUP_QUERY + "WHERE g.active = 1 AND " + column
                        + " LIKE ? COLLATE NOCASE ORDER BY c.code, g.name",
                new String[]{"%" + text + "%"});
    }

    // ---------- Membership requests ----------

    // Returns this student's request for the group, or null if they haven't asked yet
    public MembershipRequest getRequest(int groupId, String student) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_REQUESTS
                        + " WHERE groupId = ? AND student = ? COLLATE NOCASE",
                new String[]{String.valueOf(groupId), student});
        MembershipRequest request = null;
        if (cursor.moveToFirst()) {
            request = cursorToRequest(cursor);
        }
        cursor.close();
        return request;
    }

    // Rule: one request per student per group, only for active groups,
    // and a leader can't ask to join their own group
    public boolean addRequest(int groupId, String student) {
        StudyGroup group = getGroup(groupId);
        if (group == null || !group.isActive()
                || group.getLeaderUsername().equalsIgnoreCase(student)
                || getRequest(groupId, student) != null) {
            return false;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("groupId", groupId);
        values.put("student", student);
        values.put("status", MembershipRequest.STATUS_PENDING);
        return db.insert(TABLE_REQUESTS, null, values) != -1;
    }

    private MembershipRequest cursorToRequest(Cursor cursor) {
        return new MembershipRequest(cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getInt(cursor.getColumnIndexOrThrow("groupId")),
                cursor.getString(cursor.getColumnIndexOrThrow("student")),
                cursor.getString(cursor.getColumnIndexOrThrow("status")));
    }

    // All the requests a student has made, with the group names
    public ArrayList<MembershipRequest> getRequestsForStudent(String student) {
        ArrayList<MembershipRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT r.*, g.name AS groupName FROM " + TABLE_REQUESTS
                + " r JOIN " + TABLE_GROUPS + " g ON r.groupId = g.id"
                + " WHERE r.student = ? COLLATE NOCASE ORDER BY g.name", new String[]{student});
        while (cursor.moveToNext()) {
            MembershipRequest request = cursorToRequest(cursor);
            request.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow("groupName")));
            requests.add(request);
        }
        cursor.close();
        return requests;
    }

    // Requests for a group with a given status, with the students' names
    public ArrayList<MembershipRequest> getRequestsForGroup(int groupId, String status) {
        ArrayList<MembershipRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT r.*, u.firstName, u.lastName FROM " + TABLE_REQUESTS
                        + " r LEFT JOIN " + TABLE_USERS + " u ON r.student = u.username COLLATE NOCASE"
                        + " WHERE r.groupId = ? AND r.status = ? ORDER BY r.id",
                new String[]{String.valueOf(groupId), status});
        while (cursor.moveToNext()) {
            MembershipRequest request = cursorToRequest(cursor);
            String first = cursor.getString(cursor.getColumnIndexOrThrow("firstName"));
            String last = cursor.getString(cursor.getColumnIndexOrThrow("lastName"));
            request.setStudentName(first == null ? "(deleted user)" : first + " " + last);
            requests.add(request);
        }
        cursor.close();
        return requests;
    }

    public int countMembers(int groupId) {
        return getRequestsForGroup(groupId, MembershipRequest.STATUS_ACCEPTED).size();
    }

    public boolean isMember(int groupId, String student) {
        MembershipRequest request = getRequest(groupId, student);
        return request != null && MembershipRequest.STATUS_ACCEPTED.equals(request.getStatus());
    }

    public static final int RESULT_OK = 0;
    public static final int RESULT_NOT_ALLOWED = 1;
    public static final int RESULT_GROUP_FULL = 2;

    // Accepts or rejects a pending request.
    // Authorization: only the leader who owns the group can do this.
    // Capacity: a request can't be accepted once the group is full.
    public int answerRequest(int requestId, String leader, boolean accept) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT r.groupId, g.capacity FROM " + TABLE_REQUESTS
                        + " r JOIN " + TABLE_GROUPS + " g ON r.groupId = g.id"
                        + " WHERE r.id = ? AND r.status = ? AND g.leader = ? COLLATE NOCASE",
                new String[]{String.valueOf(requestId), MembershipRequest.STATUS_PENDING, leader});
        if (!cursor.moveToFirst()) {
            cursor.close();
            return RESULT_NOT_ALLOWED;
        }
        int groupId = cursor.getInt(0);
        int capacity = cursor.getInt(1);
        cursor.close();

        if (accept && countMembers(groupId) >= capacity) {
            return RESULT_GROUP_FULL;
        }

        ContentValues values = new ContentValues();
        values.put("status", accept ? MembershipRequest.STATUS_ACCEPTED : MembershipRequest.STATUS_REJECTED);
        db.update(TABLE_REQUESTS, values, "id = ?", new String[]{String.valueOf(requestId)});
        return RESULT_OK;
    }
}
