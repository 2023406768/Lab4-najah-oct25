package com.example.lab4_najah_oct25;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTextName;
    Button buttonAddData;
    ListView listViewCourses;
    DatabaseReference databaseCourses;
    ArrayList<Course> courseList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseCourses = FirebaseDatabase.getInstance().getReference("courses");

        editTextName = findViewById(R.id.editTextName);
        buttonAddData = findViewById(R.id.buttonAddData);
        listViewCourses = findViewById(R.id.ListViewCourses);

        courseList = new ArrayList<>();

        buttonAddData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addCourse();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        databaseCourses.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                courseList.clear();

                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    Course course = postSnapshot.getValue(Course.class);
                    courseList.add(course);
                }

                CourseList courseAdapter = new CourseList(MainActivity.this, courseList);
                listViewCourses.setAdapter(courseAdapter);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }

    private void addCourse() {
        String name = editTextName.getText().toString().trim();

        if (!name.isEmpty()) {
            String id = databaseCourses.push().getKey();
            Course course = new Course(id, name);
            databaseCourses.child(id).setValue(course);
            editTextName.setText("");
        }
    }
}