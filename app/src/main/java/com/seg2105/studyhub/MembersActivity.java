package com.seg2105.studyhub;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

// The current members of a group. Only the group's leader and its members can see it.
public class MembersActivity extends BackButtonActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_members);

        DatabaseHelper db = new DatabaseHelper(this);
        String username = getIntent().getStringExtra("username");
        int groupId = getIntent().getIntExtra("groupId", -1);

        StudyGroup group = db.getGroup(groupId);
        boolean allowed = username != null && group != null
                && (group.getLeaderUsername().equalsIgnoreCase(username) || db.isMember(groupId, username));
        if (!allowed) {
            finish();
            return;
        }
        setTitle(group.getName() + " Members");

        ArrayList<MembershipRequest> members = db.getRequestsForGroup(groupId,
                MembershipRequest.STATUS_ACCEPTED);
        ArrayList<String> rows = new ArrayList<>();
        for (MembershipRequest m : members) {
            rows.add(m.getStudentName() + " (" + m.getStudentUsername() + ")");
        }

        TextView countText = findViewById(R.id.memberCountText);
        countText.setText(members.size() + " / " + group.getCapacity() + " members");
        ListView membersList = findViewById(R.id.membersList);
        membersList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        findViewById(R.id.emptyText).setVisibility(members.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
