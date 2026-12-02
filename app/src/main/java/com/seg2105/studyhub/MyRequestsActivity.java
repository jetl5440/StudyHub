package com.seg2105.studyhub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

// Student screen: every membership request the student made and its status
public class MyRequestsActivity extends BackButtonActivity {

    private DatabaseHelper db;
    private String username;
    private ListView requestsList;
    private TextView emptyText;
    private ArrayList<MembershipRequest> requests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_requests);

        db = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");
        if (username == null) {
            finish();
            return;
        }

        requestsList = findViewById(R.id.requestsList);
        emptyText = findViewById(R.id.emptyText);

        requestsList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MyRequestsActivity.this, GroupDetailActivity.class);
                intent.putExtra("username", username);
                intent.putExtra("groupId", requests.get(position).getGroupId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        requests = db.getRequestsForStudent(username);
        ArrayList<String> rows = new ArrayList<>();
        for (MembershipRequest r : requests) {
            rows.add(r.getGroupName() + "\nStatus: " + r.getStatus());
        }
        requestsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        emptyText.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
