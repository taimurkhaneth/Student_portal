package com.szabist.studentcard;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter for displaying enrolled BS AI courses and handling item/menu actions.
 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private final List<Course> courses;

    public CourseAdapter(List<Course> courses) {
        this.courses = courses;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courses.get(position);
        holder.tvCourseCode.setText(course.getCode());
        holder.tvCreditHours.setText(course.getCreditHours() + " Cr Hrs");
        holder.tvCourseTitle.setText(course.getTitle());
        holder.tvCourseInstructor.setText("Instructor: " + course.getInstructor());
        holder.tvCourseSchedule.setText(course.getSchedule());

        holder.itemView.setOnClickListener(v -> showCourseDetailsDialog(v.getContext(), course));

        holder.btnCourseMore.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(v.getContext(), holder.btnCourseMore);
            popupMenu.inflate(R.menu.course_item_menu);
            popupMenu.setOnMenuItemClickListener(item -> handleCourseMenuClick(v.getContext(), item, course));
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    private boolean handleCourseMenuClick(Context context, MenuItem item, Course course) {
        int id = item.getItemId();
        if (id == R.id.course_view_details) {
            showCourseDetailsDialog(context, course);
            return true;
        } else if (id == R.id.course_share) {
            String shareText = course.getCode() + " - " + course.getTitle() + "\n"
                    + "Instructor: " + course.getInstructor() + "\n"
                    + "Schedule: " + course.getSchedule() + "\n"
                    + "Credit Hours: " + course.getCreditHours();
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            context.startActivity(Intent.createChooser(sendIntent, "Share Course Info"));
            return true;
        }
        return false;
    }

    private void showCourseDetailsDialog(Context context, Course course) {
        new AlertDialog.Builder(context)
                .setTitle(course.getCode() + ": " + course.getTitle())
                .setMessage("Instructor: " + course.getInstructor()
                        + "\nCredit Hours: " + course.getCreditHours()
                        + "\nSchedule: " + course.getSchedule()
                        + "\nStatus: Enrolled (Fall Semester)")
                .setPositiveButton("OK", null)
                .show();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCourseCode;
        final TextView tvCreditHours;
        final TextView tvCourseTitle;
        final TextView tvCourseInstructor;
        final TextView tvCourseSchedule;
        final ImageButton btnCourseMore;

        CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseCode = itemView.findViewById(R.id.tvCourseCode);
            tvCreditHours = itemView.findViewById(R.id.tvCreditHours);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCourseInstructor = itemView.findViewById(R.id.tvCourseInstructor);
            tvCourseSchedule = itemView.findViewById(R.id.tvCourseSchedule);
            btnCourseMore = itemView.findViewById(R.id.btnCourseMore);
        }
    }
}
