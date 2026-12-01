package com.szabist.studentcard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

/**
 * Displays the student's enrolled BS AI courses using a RecyclerView and CourseAdapter.
 */
public class CoursesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerCourses);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<Course> courses = Arrays.asList(
                new Course("AI-301", "Machine Learning", "Dr. Ayesha Khan", "Mon / Wed • 10:00 AM • Room 204", 3),
                new Course("AI-305", "Deep Learning & Neural Nets", "Dr. Kamran Malik", "Tue / Thu • 11:30 AM • AI Lab 2", 3),
                new Course("CS-210", "Data Structures & Algorithms", "Prof. Bilal Ahmed", "Mon / Wed • 01:30 PM • Room 108", 4),
                new Course("AI-312", "Natural Language Processing", "Ms. Sana Tariq", "Fri • 09:00 AM • Room 302", 3),
                new Course("MT-204", "Linear Algebra & Probability", "Dr. Usman Raza", "Tue / Thu • 02:30 PM • Room 115", 3)
        );

        recyclerView.setAdapter(new CourseAdapter(courses));
    }
}
