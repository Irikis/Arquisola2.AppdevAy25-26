
package com.example.arquisola_appdevay2627;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_STATION_CODE = "extra_station_code";
    public static final String EXTRA_STATUS = "extra_status";
    public static final String EXTRA_ISSUE_NOTE = "extra_issue_note";

    private TextView tvStationCode;
    private TextView tvStationStatus;
    private TextView tvStationSpec;

    private final String[] stations = {"PC-07", "PC-08", "PC-09"};

    private int currentIndex = 0;
    private String currentCode = "PC-07";
    private String currentStatus = "Issue Logged";
    private String currentNote = "Emulator slow to boot";

    private final ActivityResultLauncher<Intent> detailLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            currentStatus = result.getData()
                                    .getStringExtra(EXTRA_STATUS);

                            currentNote = result.getData()
                                    .getStringExtra(EXTRA_ISSUE_NOTE);

                            updateStation();

                            Toast.makeText(this,
                                    "Updated " + currentCode,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStationCode = findViewById(R.id.tvStationCode);
        tvStationStatus = findViewById(R.id.tvStationStatus);
        tvStationSpec = findViewById(R.id.tvStationSpec);

        Button btnSwitchStation = findViewById(R.id.btnSwitchStation);
        Button btnInspectStation = findViewById(R.id.btnInspectStation);
        Button btnShareReport = findViewById(R.id.btnShareReport);
        Button btnSupport = findViewById(R.id.btnSupport);

        updateStation();

        btnSwitchStation.setOnClickListener(v -> {

            currentIndex = (currentIndex + 1) % stations.length;

            currentCode = stations[currentIndex];
            currentStatus = "Needs Check";
            currentNote = "No issue reported";

            updateStation();
        });

        btnInspectStation.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    StationDetailActivity.class);

            intent.putExtra(EXTRA_STATION_CODE, currentCode);
            intent.putExtra(EXTRA_STATUS, currentStatus);
            intent.putExtra(EXTRA_ISSUE_NOTE, currentNote);

            detailLauncher.launch(intent);
        });

        btnShareReport.setOnClickListener(v -> {

            Intent shareIntent = new Intent(Intent.ACTION_SEND);

            shareIntent.setType("text/plain");

            shareIntent.putExtra(
                    Intent.EXTRA_SUBJECT,
                    "LabCheck Report: " + currentCode);

            shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Station: " + currentCode +
                            "\nStatus: " + currentStatus +
                            "\nNote: " + currentNote);

            startActivity(Intent.createChooser(
                    shareIntent, "Share Station Status"));
        });

        btnSupport.setOnClickListener(v -> {

            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:0212345678"));

            startActivity(dialIntent);
        });
    }

    private void updateStation() {

        tvStationCode.setText(
                currentCode + " - Android Studio SDK");

        tvStationStatus.setText(currentStatus);

        tvStationSpec.setText(
                "Note: " + currentNote);
    }
}
