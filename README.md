# StudyHub

StudyHub is an Android app that helps university students organize their courses and study together. Students keep track of their courses and tasks, and study group leaders create study groups that other students can find and ask to join. The app is written in Java and stores all of its data locally in an SQLite database.

**GitHub repository:** https://github.com/jetl5440/StudyHub

## Team members (Group 122)

| Name | Student number |
|------|----------------|
| Jet Lin | 300471562 |

## Users

- **Administrator**: manages user accounts (disable, enable or delete) and the course categories that students choose from. The admin account is created automatically:
  - username: `admin`
  - password: `XPI76SZUqyCjVxgnUjm0`
- **Student**: registers with **Create Account**, manages their own courses and tasks, searches for study groups and asks to join them.
- **Study Group Leader**: can do everything a student can, and can also create and manage study groups for their own courses.

## Features

### Accounts
- Students and study group leaders register with their name, email, username, student number and password. Every field is validated.
- After signing in, the welcome screen shows the user's name and role. **Log Out** returns to the login screen.
- A disabled account can't sign in.

### Courses and tasks
- **My Courses** lists the student's courses. Each course has a code (for example `SEG2105`), a title, a category chosen from the admin's list, a term and an optional location.
- Courses can be added, viewed, edited and deleted. Deleting a course also deletes its tasks and its study groups.
- Each course has its own task list. A task has a title, a description, a due date (picked from a calendar) and a status (To Do, In Progress or Completed). Tasks can be edited, marked as completed and deleted.

### Study groups
- **My Study Groups** (leaders): create a group for one of your courses with a name, description, meeting details, capacity and an active or inactive status. You can also view, edit, deactivate, reactivate or delete it. Deleting a group also removes its members and requests.
- **Find Study Groups** (all students): search active groups by course code, course title or category. An empty search shows every active group.
- **Request to Join**: a student can send one request per group. **My Join Requests** shows whether each request is pending, accepted or rejected.
- **Manage Requests** (the group's leader): accept or reject each pending request. A request can't be accepted once the group is full.
- **View Members**: shows the current members. Only the group's leader and its members can see it.
- Only the leader who owns a group can change it or answer its requests.

## Running the app

Open the project in Android Studio and run the `app` configuration on an emulator or an Android device.

## Resources

The SQLite database code (`DatabaseHelper`) was written with help from the Android Developers guide on saving data with SQLite: https://developer.android.com/training/data-storage/sqlite
