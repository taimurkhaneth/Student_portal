package com.szabist.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Dashboard fragment providing direct access to all Assignment 4 mandatory and optional modules.
 */
public class ModulesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_modules, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.cardOfflineSync).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OfflineSyncActivity.class)));
        view.findViewById(R.id.cardRestApi).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RestApiActivity.class)));
        view.findViewById(R.id.cardWebView).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WebViewActivity.class)));
        view.findViewById(R.id.cardMaps).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), MapActivity.class)));
        view.findViewById(R.id.cardNotifications).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));
        view.findViewById(R.id.cardOcr).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OcrActivity.class)));
    }
}
