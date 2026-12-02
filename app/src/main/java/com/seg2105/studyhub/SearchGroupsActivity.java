package com.seg2105.studyhub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;

// Student screen: find active study groups by course code, course title or category
public class SearchGroupsActivity extends BackButtonActivity {

    private static final String[] SEARCH_OPTIONS = {DatabaseHelper.SEARCH_COURSE_CODE,
            DatabaseHelper.SEARCH_COURSE_TITLE, DatabaseHelper.SEARCH_CATEGORY};

    private DatabaseHelper db;
    private String username;
    private EditText searchInput;
    private Spinner searchBySpinner;
    private ListView resultsList;
    private TextView emptyText;
    private ArrayList<StudyGroup> results = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_groups);

        db = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");
        if (username == null) {
            finish();
            return;
        }

        searchInput = findViewById(R.id.searchInput);
        searchBySpinner = findViewById(R.id.searchBySpinner);
        resultsList = findViewById(R.id.resultsList);
        emptyText = findViewById(R.id.emptyText);
        Button searchButton = findViewById(R.id.searchButton);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, SEARCH_OPTIONS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        searchBySpinner.setAdapter(adapter);

        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                search();
            }
        });

        resultsList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(SearchGroupsActivity.this, GroupDetailActivity.class);
                intent.putExtra("username", username);
                intent.putExtra("groupId", results.get(position).getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        search(); // refresh, e.g. after sending a request
    }

    private void search() {
        String text = searchInput.getText().toString().trim();

        // An empty search shows every active group
        if (text.length() > 50) {
            searchInput.setError("Search must be 50 characters or less");
            return;
        }
        if (!text.isEmpty() && !text.matches("[a-zA-Z0-9&',:() -]+")) {
            searchInput.setError("Search can only contain letters, numbers, spaces and & ' , : ( ) -");
            return;
        }

        String searchBy = SEARCH_OPTIONS[searchBySpinner.getSelectedItemPosition()];
        results = db.searchActiveGroups(searchBy, text);

        ArrayList<String> rows = new ArrayList<>();
        for (StudyGroup g : results) {
            int members = db.countMembers(g.getId());
            rows.add(g.getName() + "\n" + g.getCourseCode() + " - " + g.getCourseTitle()
                    + "\n" + g.getCategoryName() + " - " + members + "/" + g.getCapacity()
                    + " members" + (members >= g.getCapacity() ? " (full)" : ""));
        }
        resultsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        emptyText.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
