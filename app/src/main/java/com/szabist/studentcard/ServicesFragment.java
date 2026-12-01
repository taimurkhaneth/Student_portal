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
 * Displays campus facilities and student card access privileges using ServiceAdapter.
 */
public class ServicesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_services, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerServices);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<CampusService> services = Arrays.asList(
                new CampusService("Central Library Access",
                        "Borrow up to 5 textbooks and access IEEE & ACM digital journals.",
                        "ACTIVE", "Block A • Ground Floor"),
                new CampusService("AI & Robotics Lab",
                        "24/7 smart-card entry to GPU workstations and robotics kits.",
                        "ACTIVE", "Block B • 2nd Floor"),
                new CampusService("Campus Shuttle Pass",
                        "Valid for Islamabad & Rawalpindi morning and evening routes.",
                        "VALID", "Main Gate • Route 04"),
                new CampusService("Examination & ZABDESK Portal",
                        "Admit card verification for midterms and final examinations.",
                        "VERIFIED", "Online & Exam Cell"),
                new CampusService("Student Cafeteria & Print",
                        "Cashless student ID tap-to-pay for meals and printing.",
                        "ACTIVE", "Student Center")
        );

        recyclerView.setAdapter(new ServiceAdapter(services));
    }
}
