package com.seg2105.studyhub;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

// Used by a study group leader to create a new group or edit one of their groups
public class GroupEditActivity extends BackButtonActivity {

    private DatabaseHelper db;
    private String username;
    private int groupId = -1; // -1 means we are creating a new group

    private EditText nameInput, descriptionInput, meetingInput, capacityInput;
    private Spinner courseSpinner;
    private CheckBox activeCheckBox;
    private ArrayList<Course> courses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_edit);

        db = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");

        // Authorization: only study group leaders can create or edit groups
        User user = username == null ? null : db.getUser(username);
        if (user == null || !(user instanceof StudyGroupLeader)) {
            finish();
            return;
        }

        nameInput = findViewById(R.id.groupNameInput);
        courseSpinner = findViewById(R.id.courseSpinner);
        TextView noCoursesText = findViewById(R.id.noCoursesText);
        descriptionInput = findViewById(R.id.groupDescriptionInput);
        meetingInput = findViewById(R.id.meetingInput);
        capacityInput = findViewById(R.id.capacityInput);
        activeCheckBox = findViewById(R.id.activeCheckBox);
        Button saveButton = findViewById(R.id.saveGroupButton);

        // A group is linked to one of the leader's own courses
        courses = db.getCoursesForStudent(username);
        ArrayList<String> courseNames = new ArrayList<>();
        for (Course c : courses) {
            courseNames.add(c.getCode() + " - " + c.getTitle() + " (" + c.getTerm() + ")");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, courseNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseSpinner.setAdapter(adapter);
        noCoursesText.setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);

        groupId = getIntent().getIntExtra("groupId", -1);
        if (groupId != -1) {
            setTitle("Edit Study Group");
            StudyGroup group = db.getGroup(groupId);
            // Authorization: a leader can only edit their own groups
            if (group == null || !group.getLeaderUsername().equalsIgnoreCase(username)) {
                finish();
                return;
            }
            nameInput.setText(group.getName());
            descriptionInput.setText(group.getDescription());
            meetingInput.setText(group.getMeetingDetails());
            capacityInput.setText(String.valueOf(group.getCapacity()));
            activeCheckBox.setChecked(group.isActive());
            for (int i = 0; i < courses.size(); i++) {
                if (courses.get(i).getId() == group.getCourseId()) {
                    courseSpinner.setSelection(i);
                }
            }
        } else {
            setTitle("Create Study Group");
            activeCheckBox.setChecked(true);
        }

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
    }

    private void save() {
        String name = nameInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String meeting = meetingInput.getText().toString().trim();
        String capacityText = capacityInput.getText().toString().trim();

        boolean valid = true;

        if (name.isEmpty()) {
            nameInput.setError("Group name is required");
            valid = false;
        } else if (name.length() > 50) {
            nameInput.setError("Group name must be 50 characters or less");
            valid = false;
        } else if (!name.matches("[a-zA-Z0-9&',:() -]+")) {
            nameInput.setError("Group name can only contain letters, numbers, spaces and & ' , : ( ) -");
            valid = false;
        } else if (db.groupNameExists(username, name, groupId)) {
            nameInput.setError("You already have a group with this name");
            valid = false;
        }

        if (courses.isEmpty()) {
            Toast.makeText(this, "Add a course in My Courses first, then create its group.",
                    Toast.LENGTH_LONG).show();
            valid = false;
        }

        if (description.isEmpty()) {
            descriptionInput.setError("Description is required");
            valid = false;
        } else if (description.length() > 300) {
            descriptionInput.setError("Description must be 300 characters or less");
            valid = false;
        }

        if (meeting.isEmpty()) {
            meetingInput.setError("Meeting details are required");
            valid = false;
        } else if (meeting.length() > 100) {
            meetingInput.setError("Meeting details must be 100 characters or less");
            valid = false;
        }

        int capacity = 0;
        if (capacityText.isEmpty()) {
            capacityInput.setError("Capacity is required");
            valid = false;
        } else if (!capacityText.matches("[0-9]{1,3}")) {
            capacityInput.setError("Capacity must be a whole number");
            valid = false;
        } else {
            capacity = Integer.parseInt(capacityText);
            int members = groupId == -1 ? 0 : db.countMembers(groupId);
            if (capacity < 2 || capacity > 100) {
                capacityInput.setError("Capacity must be between 2 and 100");
                valid = false;
            } else if (capacity < members) {
                capacityInput.setError("The group already has " + members + " members");
                valid = false;
            }
        }

        if (!valid) {
            return;
        }

        int courseId = courses.get(courseSpinner.getSelectedItemPosition()).getId();
        StudyGroup group = new StudyGroup(groupId, username, courseId, name, description,
                meeting, capacity, activeCheckBox.isChecked());

        boolean saved = groupId == -1 ? db.addGroup(group) : db.updateGroup(group);
        if (saved) {
            Toast.makeText(this, "Study group saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Could not save the study group", Toast.LENGTH_SHORT).show();
        }
    }
}
