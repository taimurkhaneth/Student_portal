package com.szabist.studentcard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Displays the student's enrolled BS AI courses from SQLite using CourseAdapter.
 */
public class CoursesFragment extends Fragment implements CourseAdapter.CourseActionListener {

    private StudentDbHelper dbHelper;
    private List<Course> courses;
    private CourseAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new StudentDbHelper(requireContext());
        courses = dbHelper.getAllCourses();

        RecyclerView recyclerView = view.findViewById(R.id.recyclerCourses);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CourseAdapter(courses, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onToggleCourseStatus(Course course, int position) {
        String newStatus = "Completed".equals(course.getStatus()) ? "Enrolled" : "Completed";
        dbHelper.updateCourseStatus(course.getId(), newStatus);
        course.setStatus(newStatus);
        adapter.notifyItemChanged(position);
        Toast.makeText(requireContext(),
                course.getCode() + " marked as " + newStatus,
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteCourse(Course course, int position) {
        dbHelper.deleteCourse(course.getId());
        courses.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(requireContext(),
                "Dropped " + course.getCode() + " (" + course.getTitle() + ")",
                Toast.LENGTH_SHORT).show();
    }
}
