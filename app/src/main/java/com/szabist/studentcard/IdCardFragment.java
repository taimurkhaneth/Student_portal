package com.szabist.studentcard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

/**
 * Displays the student's digital SZABIST identity card and quick action buttons.
 */
public class IdCardFragment extends Fragment {

    public static final String STUDENT_NAME = "Taimur Sultan";
    public static final String FATHER_NAME = "Sultan Hussain Khan";
    public static final String PHONE_NO = "03206666886";
    public static final String UNI_NAME = "SZABIST ISLAMABAD";
    public static final String DEPARTMENT = "BS AI (Artificial Intelligence)";
    public static final String REG_NO = "SZABIST-2412-AI";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_id_card, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvUniName = view.findViewById(R.id.tvUniName);
        TextView tvStudentName = view.findViewById(R.id.tvStudentName);
        TextView tvProgram = view.findViewById(R.id.tvProgram);
        TextView tvRegNo = view.findViewById(R.id.tvRegNo);
        TextView tvFatherName = view.findViewById(R.id.tvFatherName);
        TextView tvPhone = view.findViewById(R.id.tvPhone);
        TextView tvBlood = view.findViewById(R.id.tvBlood);
        TextView tvValidity = view.findViewById(R.id.tvValidity);
        CardView cardView = view.findViewById(R.id.cardView);
        Button btnCall = view.findViewById(R.id.btnCall);
        Button btnShare = view.findViewById(R.id.btnShare);

        tvUniName.setText(UNI_NAME);
        tvStudentName.setText(STUDENT_NAME);
        tvProgram.setText(DEPARTMENT);
        tvRegNo.setText("REG NO: " + REG_NO);
        tvFatherName.setText(FATHER_NAME);
        tvPhone.setText(PHONE_NO);
        tvBlood.setText("B+");
        tvValidity.setText("09/2028");

        btnCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + PHONE_NO));
            startActivity(callIntent);
        });

        btnShare.setOnClickListener(v -> {
            String shareText = "\uD83C\uDF93 *SZABIST Digital Student Card*\n"
                    + "Name: " + STUDENT_NAME + "\n"
                    + "Father Name: " + FATHER_NAME + "\n"
                    + "Department: " + DEPARTMENT + "\n"
                    + "Reg No: " + REG_NO + "\n"
                    + "Phone: " + PHONE_NO;

            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            sendIntent.setType("text/plain");
            startActivity(Intent.createChooser(sendIntent, "Share Student ID Card"));
        });

        cardView.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Student Card Verified: " + STUDENT_NAME, Toast.LENGTH_SHORT).show()
        );
    }
}
