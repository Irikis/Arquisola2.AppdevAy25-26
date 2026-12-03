
package com.example.arquisola_appdevay2627;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StationDetailActivity extends AppCompatActivity {

    private Spinner spStatus;
    private EditText etIssueNote;

    private final String[] statuses = {
            "Needs Check",
            "Issue Logged",
            "Under Maintenance",
            "Operational"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_station_detail);

        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        spStatus = findViewById(R.id.spStatus);
        etIssueNote = findViewById(R.id.etIssueNote);
        Button btnSaveInspection = findViewById(R.id.btnSaveInspection);

        String stationCode = getIntent().getStringExtra(
                MainActivity.EXTRA_STATION_CODE);

        String currentStatus = getIntent().getStringExtra(
                MainActivity.EXTRA_STATUS);

        String currentNote = getIntent().getStringExtra(
                MainActivity.EXTRA_ISSUE_NOTE);

        tvDetailTitle.setText("Inspect Station: " + stationCode);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spStatus.setAdapter(adapter);

        int selectedPosition = 0;

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(currentStatus)) {
                selectedPosition = i;
                break;
            }
        }

        spStatus.setSelection(selectedPosition);

        if (currentNote != null) {
            etIssueNote.setText(currentNote);
        }

        btnSaveInspection.setOnClickListener(v -> {

            String selectedStatus = spStatus.getSelectedItem().toString();
            String issueNote = etIssueNote.getText().toString().trim();

            Intent resultIntent = new Intent();

            resultIntent.putExtra(
                    MainActivity.EXTRA_STATUS,
                    selectedStatus);

            resultIntent.putExtra(
                    MainActivity.EXTRA_ISSUE_NOTE,
                    issueNote);

            setResult(RESULT_OK, resultIntent);

            Toast.makeText(
                    this,
                    "Inspection Saved",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        });
    }
}
