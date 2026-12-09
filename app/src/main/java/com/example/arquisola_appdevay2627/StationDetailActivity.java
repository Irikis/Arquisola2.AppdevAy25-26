package com.example.arquisola_appdevay2627;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class StationDetailActivity extends AppCompatActivity {
    public static final String EXTRA_STATION_ID = "extra_station_id";
    public static final String EXTRA_STATION_CODE = "extra_station_code";
    public static final String EXTRA_LAB_ROOM = "extra_lab_room";
    public static final String EXTRA_STATUS = "extra_status";
    public static final String EXTRA_ISSUE_NOTE = "extra_issue_note";

    private final String[] statuses = {"Ready", "Needs Check", "Issue Logged"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_station_detail);

        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        Spinner spStatus = findViewById(R.id.spStatus);
        EditText etIssueNote = findViewById(R.id.etIssueNote);
        Button btnSaveInspection = findViewById(R.id.btnSaveInspection);

        Intent incoming = getIntent();
        String stationId = incoming.getStringExtra(EXTRA_STATION_ID);
        String stationCode = incoming.getStringExtra(EXTRA_STATION_CODE);
        String labRoom = incoming.getStringExtra(EXTRA_LAB_ROOM);
        String currentStatus = incoming.getStringExtra(EXTRA_STATUS);
        String currentNote = incoming.getStringExtra(EXTRA_ISSUE_NOTE);

        if (stationCode == null) stationCode = "PC-01";
        if (labRoom == null) labRoom = "CompLab 1";
        if (currentStatus == null) currentStatus = "Ready";
        if (currentNote == null) currentNote = "";

        tvDetailTitle.setText("Inspect: " + stationCode + " (" + labRoom + ")");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equalsIgnoreCase(currentStatus)) {
                spStatus.setSelection(i);
                break;
            }
        }
        etIssueNote.setText(currentNote);

        final String resultStationId = stationId;
        final String resultStationCode = stationCode;
        final String resultLabRoom = labRoom;

        btnSaveInspection.setOnClickListener(v -> {
            String updatedStatus = spStatus.getSelectedItem().toString();
            String updatedNote = etIssueNote.getText().toString().trim();

            if ("Issue Logged".equals(updatedStatus) && updatedNote.isEmpty()) {
                Toast.makeText(this, "Enter an issue note before saving.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String finalNote = updatedNote.isEmpty() ? "No issues reported" : updatedNote;
            Intent result = new Intent();
            result.putExtra(EXTRA_STATION_ID, resultStationId);
            result.putExtra(EXTRA_STATION_CODE, resultStationCode);
            result.putExtra(EXTRA_LAB_ROOM, resultLabRoom);
            result.putExtra(EXTRA_STATUS, updatedStatus);
            result.putExtra(EXTRA_ISSUE_NOTE, finalNote);
            setResult(RESULT_OK, result);

            Toast.makeText(this, "Inspection saved", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
