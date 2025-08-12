package com.example.shakeshake;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import androidx.constraintlayout.widget.ConstraintLayout;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    SensorManager sm;
    Sensor accelerometer;
    ConstraintLayout rl;
    private float lastx, lasty, lastz;
    private int threshold = 1000;
    private long lasttime;
    private TextView sensorDetailsTextView;
    private Button showSensorDetailsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        rl = findViewById(R.id.main);
        sensorDetailsTextView = findViewById(R.id.sensor_details_textview);
        showSensorDetailsButton = findViewById(R.id.show_sensor_details_button);

        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sm != null) {
            accelerometer = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer != null) {
                sm.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }

        showSensorDetailsButton.setOnClickListener(v -> displaySensorDetails());
    }

    private void displaySensorDetails() {
        if (sm == null) {
            sensorDetailsTextView.setText("SensorManager not available.");
            return;
        }
        List<Sensor> sensors = sm.getSensorList(Sensor.TYPE_ALL);
        StringBuilder sensorDetails = new StringBuilder();
        if (sensors.isEmpty()) {
            sensorDetails.append("No sensors found on this device.");
        } else {
            sensorDetails.append("Available Sensors:\n\n");
            for (Sensor sensor : sensors) {
                sensorDetails.append("Name: ").append(sensor.getName()).append("\n");
                sensorDetails.append("Type: ").append(sensor.getType()).append("\n");
                sensorDetails.append("Vendor: ").append(sensor.getVendor()).append("\n");
                sensorDetails.append("Version: ").append(sensor.getVersion()).append("\n");
                sensorDetails.append("Power: ").append(sensor.getPower()).append(" mA\n");
                sensorDetails.append("Resolution: ").append(sensor.getResolution()).append("\n");
                sensorDetails.append("Max Range: ").append(sensor.getMaximumRange()).append("\n");
                sensorDetails.append("--------------------------------------\n");
            }
        }
        sensorDetailsTextView.setText(sensorDetails.toString());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null && sm != null) {
            sm.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sm != null) {
            sm.unregisterListener(this);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (sensorEvent.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            long currentTime = System.currentTimeMillis();
            if ((currentTime - lasttime) > 100) {
                long diffTime = currentTime - lasttime;
                lasttime = currentTime;

                float x = sensorEvent.values[0];
                float y = sensorEvent.values[1];
                float z = sensorEvent.values[2];

                float deltaX = x - lastx;
                float deltaY = y - lasty;
                float deltaZ = z - lastz;

                lastx = x;
                lasty = y;
                lastz = z;

                float speed = Math.abs(deltaX + deltaY + deltaZ) / diffTime * 10000;

                if (speed > threshold) {
                    Random rnd = new Random();
                    int color = Color.rgb(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));
                    rl.setBackgroundColor(color);
                }
            }
        }
    }
}