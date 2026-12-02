package com.seg2105.studyhub;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

// Study group leader screen: pending requests for one of their groups, to accept or reject
public class GroupRequestsActivity extends BackButtonActivity {

    private DatabaseHelper db;
    private String username;
    private int groupId;
    private ListView requestsList;
    private TextView emptyText, capacityText;
    private ArrayList<MembershipRequest> requests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_requests);

        db = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");
        groupId = getIntent().getIntExtra("groupId", -1);

        // Authorization: only the leader who owns the group can manage its requests
        StudyGroup group = db.getGroup(groupId);
        if (username == null || group == null || !group.getLeaderUsername().equalsIgnoreCase(username)) {
            finish();
            return;
        }
        setTitle(group.getName() + " Requests");

        requestsList = findViewById(R.id.requestsList);
        emptyText = findViewById(R.id.emptyText);
        capacityText = findViewById(R.id.capacityText);

        requestsList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                answer(requests.get(position));
            }
        });
        loadRequests();
    }

    private void loadRequests() {
        StudyGroup group = db.getGroup(groupId);
        int members = db.countMembers(groupId);
        capacityText.setText("Members: " + members + " / " + group.getCapacity()
                + (members >= group.getCapacity() ? " - the group is full" : ""));

        requests = db.getRequestsForGroup(groupId, MembershipRequest.STATUS_PENDING);
        ArrayList<String> rows = new ArrayList<>();
        for (MembershipRequest r : requests) {
            rows.add(r.getStudentName() + " (" + r.getStudentUsername() + ")");
        }
        requestsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        emptyText.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void answer(final MembershipRequest request) {
        new AlertDialog.Builder(this)
                .setTitle(request.getStudentName())
                .setMessage("Accept or reject this request to join?")
                .setPositiveButton("Accept", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        showResult(db.answerRequest(request.getId(), username, true), "accepted");
                    }
                })
                .setNegativeButton("Reject", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        showResult(db.answerRequest(request.getId(), username, false), "rejected");
                    }
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void showResult(int result, String action) {
        if (result == DatabaseHelper.RESULT_GROUP_FULL) {
            Toast.makeText(this, "The group is full. Increase its capacity to accept more members.",
                    Toast.LENGTH_LONG).show();
        } else if (result == DatabaseHelper.RESULT_NOT_ALLOWED) {
            Toast.makeText(this, "You can't manage this request", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Request " + action, Toast.LENGTH_SHORT).show();
        }
        loadRequests();
    }
}
