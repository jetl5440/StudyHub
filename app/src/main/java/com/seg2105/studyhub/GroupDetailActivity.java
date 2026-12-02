package com.seg2105.studyhub;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

// Shows one study group. The leader who owns it gets buttons to manage it;
// other students get a button to ask to join.
public class GroupDetailActivity extends BackButtonActivity {

    private DatabaseHelper db;
    private String username;
    private int groupId;
    private StudyGroup group;

    private TextView nameText, courseText, categoryText, leaderText, descriptionText,
            meetingText, statusText, membersText, requestStatusText;
    private Button editButton, activeButton, requestsButton, membersButton, deleteButton,
            joinButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_detail);

        db = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");
        groupId = getIntent().getIntExtra("groupId", -1);

        nameText = findViewById(R.id.groupNameText);
        courseText = findViewById(R.id.groupCourseText);
        categoryText = findViewById(R.id.groupCategoryText);
        leaderText = findViewById(R.id.groupLeaderText);
        descriptionText = findViewById(R.id.groupDescriptionText);
        meetingText = findViewById(R.id.groupMeetingText);
        statusText = findViewById(R.id.groupStatusText);
        membersText = findViewById(R.id.groupMembersText);
        requestStatusText = findViewById(R.id.requestStatusText);
        editButton = findViewById(R.id.editGroupButton);
        activeButton = findViewById(R.id.activeGroupButton);
        requestsButton = findViewById(R.id.manageRequestsButton);
        membersButton = findViewById(R.id.viewMembersButton);
        deleteButton = findViewById(R.id.deleteGroupButton);
        joinButton = findViewById(R.id.joinGroupButton);

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openScreen(GroupEditActivity.class);
            }
        });
        requestsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openScreen(GroupRequestsActivity.class);
            }
        });
        membersButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openScreen(MembersActivity.class);
            }
        });
        activeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.setGroupActive(groupId, username, !group.isActive());
                Toast.makeText(GroupDetailActivity.this, group.isActive()
                        ? "Group deactivated" : "Group activated", Toast.LENGTH_SHORT).show();
                showGroup();
            }
        });
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });
        joinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (db.addRequest(groupId, username)) {
                    Toast.makeText(GroupDetailActivity.this, "Request sent", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(GroupDetailActivity.this, "You can't send a request to this group",
                            Toast.LENGTH_SHORT).show();
                }
                showGroup();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showGroup();
    }

    private void openScreen(Class<?> screen) {
        Intent intent = new Intent(this, screen);
        intent.putExtra("username", username);
        intent.putExtra("groupId", groupId);
        startActivity(intent);
    }

    private void showGroup() {
        group = db.getGroup(groupId);
        User user = username == null ? null : db.getUser(username);
        if (group == null || user == null) {
            finish();
            return;
        }

        boolean isOwner = group.getLeaderUsername().equalsIgnoreCase(username);
        // Inactive groups can only be seen by their leader
        if (!group.isActive() && !isOwner) {
            Toast.makeText(this, "This group is not active", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        User leader = db.getUser(group.getLeaderUsername());
        String leaderName = leader == null ? group.getLeaderUsername()
                : leader.getFirstName() + " " + leader.getLastName();
        int members = db.countMembers(groupId);

        nameText.setText(group.getName());
        courseText.setText("Course: " + group.getCourseCode() + " - " + group.getCourseTitle());
        categoryText.setText("Category: " + group.getCategoryName());
        leaderText.setText("Leader: " + leaderName);
        descriptionText.setText("Description: " + group.getDescription());
        meetingText.setText("Meeting: " + group.getMeetingDetails());
        statusText.setText("Status: " + (group.isActive() ? "Active" : "Inactive"));
        membersText.setText("Members: " + members + " / " + group.getCapacity()
                + (members >= group.getCapacity() ? " (full)" : ""));

        // The leader's buttons
        int ownerVisibility = isOwner ? View.VISIBLE : View.GONE;
        editButton.setVisibility(ownerVisibility);
        activeButton.setVisibility(ownerVisibility);
        requestsButton.setVisibility(ownerVisibility);
        deleteButton.setVisibility(ownerVisibility);
        activeButton.setText(group.isActive() ? "Deactivate Group" : "Activate Group");
        int pending = db.getRequestsForGroup(groupId, MembershipRequest.STATUS_PENDING).size();
        requestsButton.setText("Manage Requests (" + pending + " pending)");

        // Only the leader and accepted members can see who is in the group
        boolean isMember = db.isMember(groupId, username);
        membersButton.setVisibility(isOwner || isMember ? View.VISIBLE : View.GONE);

        // Students (who don't own the group) can ask to join once
        if (isOwner) {
            joinButton.setVisibility(View.GONE);
            requestStatusText.setVisibility(View.GONE);
        } else {
            MembershipRequest request = db.getRequest(groupId, username);
            if (request == null) {
                joinButton.setVisibility(View.VISIBLE);
                requestStatusText.setVisibility(View.GONE);
            } else {
                joinButton.setVisibility(View.GONE);
                requestStatusText.setVisibility(View.VISIBLE);
                requestStatusText.setText("Your request: " + request.getStatus());
            }
        }
    }

    // Rule: deleting a group also deletes all of its membership requests and members
    private void confirmDelete() {
        int requests = db.getRequestsForGroup(groupId, MembershipRequest.STATUS_PENDING).size()
                + db.countMembers(groupId);
        String message = "Are you sure you want to delete " + group.getName() + "?";
        if (requests > 0) {
            message += "\n\nIts members and pending requests will also be removed.";
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete study group")
                .setMessage(message)
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.deleteGroup(groupId, username);
                        Toast.makeText(GroupDetailActivity.this, "Study group deleted",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
