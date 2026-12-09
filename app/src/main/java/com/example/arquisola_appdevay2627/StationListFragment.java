package com.example.arquisola_appdevay2627;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StationListFragment extends Fragment {
    private final List<Workstation> allStations = new ArrayList<>();
    private final List<Workstation> visibleStations = new ArrayList<>();

    private StationAdapter adapter;
    private String currentFilter = "All";
    private TextView tvEmptyState;
    private Button btnAll;
    private Button btnNeedsCheck;
    private Button btnIssues;

    private final ActivityResultLauncher<Intent> detailLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == android.app.Activity.RESULT_OK
                                && result.getData() != null) {
                            Intent data = result.getData();
                            String id = data.getStringExtra(StationDetailActivity.EXTRA_STATION_ID);

                            for (Workstation station : allStations) {
                                if (station.getId().equals(id)) {
                                    station.setStatus(data.getStringExtra(
                                            StationDetailActivity.EXTRA_STATUS));
                                    station.setIssueNote(data.getStringExtra(
                                            StationDetailActivity.EXTRA_ISSUE_NOTE));
                                    break;
                                }
                            }

                            applyFilter();
                            Toast.makeText(requireContext(),
                                    "Workstation updated", Toast.LENGTH_SHORT).show();
                        }
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_station_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTitle = view.findViewById(R.id.tvListTitle);
        TextView tvSubtitle = view.findViewById(R.id.tvListSubtitle);
        RecyclerView recyclerView = view.findViewById(R.id.rvStations);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        btnAll = view.findViewById(R.id.btnFilterAll);
        btnNeedsCheck = view.findViewById(R.id.btnFilterNeedsCheck);
        btnIssues = view.findViewById(R.id.btnFilterIssues);

        Button btnShareReport = view.findViewById(R.id.btnShareReport);
        Button btnSupport = view.findViewById(R.id.btnSupport);

        tvTitle.setText("Workstation Readiness");
        tvSubtitle.setText("CompLab 2  •  Laboratory Stations");

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new StationAdapter(visibleStations, this::openStation);
        recyclerView.setAdapter(adapter);

        if (allStations.isEmpty()) {
            allStations.add(new Workstation(
                    "1", "PC-01", "CompLab 2", "Ready", "No issues reported"));
            allStations.add(new Workstation(
                    "2", "PC-02", "CompLab 2", "Needs Check",
                    "Keyboard needs inspection"));
            allStations.add(new Workstation(
                    "3", "PC-03", "CompLab 2", "Issue Logged",
                    "Emulator is slow to boot"));
        }

        btnAll.setOnClickListener(v -> selectFilter("All"));
        btnNeedsCheck.setOnClickListener(v -> selectFilter("Needs Check"));
        btnIssues.setOnClickListener(v -> selectFilter("Issue Logged"));

        btnShareReport.setOnClickListener(v -> shareReport());
        btnSupport.setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:0212345678"));
            startActivity(dialIntent);
        });

        applyFilter();
    }

    private void selectFilter(String filter) {
        currentFilter = filter;
        updateFilterButtons();
        applyFilter();
    }

    private void updateFilterButtons() {
        setFilterButtonState(btnAll, "All".equals(currentFilter));
        setFilterButtonState(btnNeedsCheck, "Needs Check".equals(currentFilter));
        setFilterButtonState(btnIssues, "Issue Logged".equals(currentFilter));
    }

    private void setFilterButtonState(Button button, boolean selected) {
        if (button == null) return;

        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                selected ? 0xFFD0B5FF : 0xFF3A3542));
        button.setTextColor(selected ? 0xFF211D2A : 0xFFE8E4EF);
    }

    private void applyFilter() {
        if (adapter == null) return;

        visibleStations.clear();

        for (Workstation station : allStations) {
            boolean matches = "All".equals(currentFilter)
                    || ("Needs Check".equals(currentFilter)
                    && "Needs Check".equals(station.getStatus()))
                    || ("Issue Logged".equals(currentFilter)
                    && "Issue Logged".equals(station.getStatus()));

            if (matches) {
                visibleStations.add(station);
            }
        }

        adapter.notifyDataSetChanged();

        if (tvEmptyState != null) {
            tvEmptyState.setVisibility(
                    visibleStations.isEmpty() ? View.VISIBLE : View.GONE);
        }

        updateFilterButtons();
    }

    private void openStation(Workstation station) {
        Intent intent = new Intent(requireContext(), StationDetailActivity.class);
        intent.putExtra(StationDetailActivity.EXTRA_STATION_ID, station.getId());
        intent.putExtra(StationDetailActivity.EXTRA_STATION_CODE, station.getStationCode());
        intent.putExtra(StationDetailActivity.EXTRA_LAB_ROOM, station.getLabRoom());
        intent.putExtra(StationDetailActivity.EXTRA_STATUS, station.getStatus());
        intent.putExtra(StationDetailActivity.EXTRA_ISSUE_NOTE, station.getIssueNote());
        detailLauncher.launch(intent);
    }

    private void shareReport() {
        StringBuilder report = new StringBuilder("CompLab 2 Workstation Readiness\n\n");

        for (Workstation station : allStations) {
            report.append(station.getStationCode())
                    .append(" - ").append(station.getLabRoom())
                    .append("\nStatus: ").append(station.getStatus())
                    .append("\nRemarks: ").append(station.getIssueNote())
                    .append("\n\n");
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "CompLab 2 Workstation Report");
        shareIntent.putExtra(Intent.EXTRA_TEXT, report.toString());
        startActivity(Intent.createChooser(shareIntent, "Share Workstation Report"));
    }
}
