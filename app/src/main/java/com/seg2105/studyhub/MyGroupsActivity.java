package com.seg2105.studyhub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

// Study group leader screen: the groups the signed-in leader owns
public class MyGroupsActivity extends BackButtonActivity {

    private DatabaseHelper db;
    private String username;
    private ListView groupsList;
    private TextView emptyText;
    private ArrayList<StudyGroup> groups = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_groups);

        db = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");

        // Authorization: only study group leaders can manage study groups
        User user = username == null ? null : db.getUser(username);
        if (user == null || !(user instanceof StudyGroupLeader)) {
            finish();
            return;
        }

        groupsList = findViewById(R.id.groupsList);
        emptyText = findViewById(R.id.emptyText);
        Button addButton = findViewById(R.id.addGroupButton);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MyGroupsActivity.this, GroupEditActivity.class);
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });

        groupsList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MyGroupsActivity.this, GroupDetailActivity.class);
                intent.putExtra("username", username);
                intent.putExtra("groupId", groups.get(position).getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGroups();
    }

    private void loadGroups() {
        groups = db.getGroupsForLeader(username);
        ArrayList<String> rows = new ArrayList<>();
        for (StudyGroup g : groups) {
            rows.add(g.getName() + " (" + g.getCourseCode() + ")\n"
                    + (g.isActive() ? "Active" : "Inactive")
                    + " - " + db.countMembers(g.getId()) + "/" + g.getCapacity() + " members");
        }
        groupsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        emptyText.setVisibility(groups.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
