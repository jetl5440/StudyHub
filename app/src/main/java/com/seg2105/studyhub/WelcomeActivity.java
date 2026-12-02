package com.seg2105.studyhub;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class WelcomeActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        DatabaseHelper db = new DatabaseHelper(this);
        String username = getIntent().getStringExtra("username");
        User user = null;
        if (username != null) {
            user = db.getUser(username);
        }

        // Should not happen, but if the account can't be found go back to the login screen
        if (user == null) {
            logout();
            return;
        }

        TextView welcomeText = findViewById(R.id.welcomeText);
        welcomeText.setText("Welcome " + user.getFirstName() + "! You are logged in as \""
                + user.getRole() + "\".");

        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        // Only the admin can manage users and categories.
        // Students and study group leaders manage their own courses and tasks instead.
        if (user.getRole().equals("Admin")) {
            Button manageUsersButton = findViewById(R.id.manageUsersButton);
            Button manageCategoriesButton = findViewById(R.id.manageCategoriesButton);
            manageUsersButton.setVisibility(View.VISIBLE);
            manageCategoriesButton.setVisibility(View.VISIBLE);

            manageUsersButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(WelcomeActivity.this, ManageUsersActivity.class));
                }
            });

            manageCategoriesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(WelcomeActivity.this, CategoriesActivity.class));
                }
            });
        } else {
            final String signedInUsername = user.getUsername();
            Button myCoursesButton = findViewById(R.id.myCoursesButton);
            myCoursesButton.setVisibility(View.VISIBLE);
            myCoursesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(WelcomeActivity.this, CoursesActivity.class);
                    intent.putExtra("username", signedInUsername);
                    startActivity(intent);
                }
            });

            // Every student (including leaders) can find groups and see their join requests
            Button findGroupsButton = findViewById(R.id.findGroupsButton);
            findGroupsButton.setVisibility(View.VISIBLE);
            findGroupsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openScreen(SearchGroupsActivity.class, signedInUsername);
                }
            });

            Button myRequestsButton = findViewById(R.id.myRequestsButton);
            myRequestsButton.setVisibility(View.VISIBLE);
            myRequestsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openScreen(MyRequestsActivity.class, signedInUsername);
                }
            });

            // Only study group leaders create and manage study groups
            if (user instanceof StudyGroupLeader) {
                Button myGroupsButton = findViewById(R.id.myGroupsButton);
                myGroupsButton.setVisibility(View.VISIBLE);
                myGroupsButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openScreen(MyGroupsActivity.class, signedInUsername);
                    }
                });
            }
        }
    }

    private void openScreen(Class<?> screen, String username) {
        Intent intent = new Intent(this, screen);
        intent.putExtra("username", username);
        startActivity(intent);
    }

    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        // Clear the back stack so the user can't press back to return here
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
