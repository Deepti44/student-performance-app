package com.example.studentperformanceapp; // Make sure this matches your app's package name

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.FieldValue; // Correct import for serverTimestamp

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList; // Added for ArrayList

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private EditText editTextSocialMediaTime, editTextStudyTime, editTextSleepTime, editTextAge;
    private Spinner spinnerPlatformUsed, spinnerPurpose, spinnerFrequency, spinnerGender;
    private Button buttonPredict;
    private TextView textViewPerformanceResult, textViewConfidenceValue;
    private ProgressBar progressBarConfidence;
    private LinearLayout layoutSuggestions;
    private CalendarView calendarView;
    private PieChart pieChart;
    private BarChart barChart;
    private TextView userIdTextView; // To display User ID

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String currentUserId;
    private String appId; // This would typically come from a build config or Firebase project ID

    // Model
    private StudentPerformanceModel performanceModel;

    // Data for charts
    private Map<String, Map<String, Object>> performanceHistory = new HashMap<>(); // Stores {date: {performance, confidence}}

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements with null checks and logging
        editTextSocialMediaTime = findViewById(R.id.editTextSocialMediaTime);
        if (editTextSocialMediaTime == null) Log.e("MainActivity", "editTextSocialMediaTime is null!");
        editTextStudyTime = findViewById(R.id.editTextStudyTime);
        if (editTextStudyTime == null) Log.e("MainActivity", "editTextStudyTime is null!");
        editTextSleepTime = findViewById(R.id.editTextSleepTime);
        if (editTextSleepTime == null) Log.e("MainActivity", "editTextSleepTime is null!");
        editTextAge = findViewById(R.id.editTextAge);
        if (editTextAge == null) Log.e("MainActivity", "editTextAge is null!");

        spinnerPlatformUsed = findViewById(R.id.spinnerPlatformUsed);
        if (spinnerPlatformUsed == null) Log.e("MainActivity", "spinnerPlatformUsed is null!");
        spinnerPurpose = findViewById(R.id.spinnerPurpose);
        if (spinnerPurpose == null) Log.e("MainActivity", "spinnerPurpose is null!");
        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        if (spinnerFrequency == null) Log.e("MainActivity", "spinnerFrequency is null!");
        spinnerGender = findViewById(R.id.spinnerGender);
        if (spinnerGender == null) Log.e("MainActivity", "spinnerGender is null!");

        buttonPredict = findViewById(R.id.buttonPredict);
        if (buttonPredict == null) Log.e("MainActivity", "buttonPredict is null!");
        textViewPerformanceResult = findViewById(R.id.textViewPerformanceResult);
        if (textViewPerformanceResult == null) Log.e("MainActivity", "textViewPerformanceResult is null!");
        textViewConfidenceValue = findViewById(R.id.textViewConfidenceValue);
        if (textViewConfidenceValue == null) Log.e("MainActivity", "textViewConfidenceValue is null!");
        progressBarConfidence = findViewById(R.id.progressBarConfidence);
        if (progressBarConfidence == null) Log.e("MainActivity", "progressBarConfidence is null!");
        layoutSuggestions = findViewById(R.id.layoutSuggestions);
        if (layoutSuggestions == null) Log.e("MainActivity", "layoutSuggestions is null!");
        calendarView = findViewById(R.id.calendarView);
        if (calendarView == null) Log.e("MainActivity", "calendarView is null!");
        pieChart = findViewById(R.id.pieChart);
        if (pieChart == null) Log.e("MainActivity", "pieChart is null!");
        barChart = findViewById(R.id.barChart);
        if (barChart == null) Log.e("MainActivity", "barChart is null!");
        userIdTextView = findViewById(R.id.userIdTextView); // Assuming you add this TextView in XML
        if (userIdTextView == null) Log.e("MainActivity", "userIdTextView is null!");


        // Initialize the model (ensure StudentPerformanceModel.java is a separate file)
        performanceModel = new StudentPerformanceModel();

        // Setup Spinners with ArrayAdapter - only if spinner objects are not null
        if (spinnerPlatformUsed != null) setupSpinner(spinnerPlatformUsed, new String[]{"Instagram", "Facebook", "TikTok", "YouTube", "Other"});
        if (spinnerPurpose != null) setupSpinner(spinnerPurpose, new String[]{"Entertainment", "Education", "Socializing", "News", "Other"});
        if (spinnerFrequency != null) setupSpinner(spinnerFrequency, new String[]{"1-2 times/day", "3-5 times/day", "6-9 times/day", "10+ times/day"});
        if (spinnerGender != null) setupSpinner(spinnerGender, new String[]{"Female", "Male", "Other"});

        // Set default values for EditTexts (matching React app's initial state) - only if EditText objects are not null
        if (editTextSocialMediaTime != null) editTextSocialMediaTime.setText("3.0");
        if (editTextStudyTime != null) editTextStudyTime.setText("4.0");
        if (editTextSleepTime != null) editTextSleepTime.setText("7.0");
        if (editTextAge != null) editTextAge.setText("19");

        // Firebase Initialization
        FirebaseApp.initializeApp(this);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        appId = "default-app-id"; // In a real app, get this from build config or Firebase project ID

        // Authenticate user anonymously
        authenticateUser();

        // Set click listener for the predict button - only if buttonPredict is not null
        if (buttonPredict != null) {
            buttonPredict.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    predictPerformance();
                }
            });
        }

        // CalendarView listener (optional, for custom day marking) - only if calendarView is not null
        if (calendarView != null) {
            calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
                @Override
                public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                    // You can add logic here to show details for the selected day
                    // For now, we'll rely on the background coloring
                }
            });
        }
    }

    /**
     * Helper method to set up ArrayAdapter for Spinners.
     */
    private void setupSpinner(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    /**
     * Authenticates the user anonymously with Firebase.
     * In a real app, you'd handle proper user sign-in.
     */
    private void authenticateUser() {
        mAuth.signInAnonymously()
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                currentUserId = user.getUid();
                                Log.d("MainActivity", "Anonymous sign-in successful: " + currentUserId);
                                // Check if userIdTextView is not null before setting text
                                if (userIdTextView != null) {
                                    userIdTextView.setText("Your User ID: " + currentUserId);
                                } else {
                                    Log.e("MainActivity", "userIdTextView not found in layout or is null!");
                                }
                                fetchPerformanceHistory(); // Fetch data once authenticated
                            }
                        } else {
                            Log.w("MainActivity", "Anonymous sign-in failed", task.getException());
                            Toast.makeText(MainActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    /**
     * Fetches performance history from Firestore for the current user.
     * Updates the calendar and charts.
     */
    private void fetchPerformanceHistory() {
        if (currentUserId == null || db == null) {
            Log.w("MainActivity", "Cannot fetch history: User not authenticated or Firestore not initialized.");
            return;
        }

        CollectionReference performanceCollectionRef = db.collection(
                String.format("artifacts/%s/users/%s/performance_history", appId, currentUserId)
        );

        // Order by timestamp to get the latest data first (for potential future use)
        performanceCollectionRef.orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Log.w("MainActivity", "Listen failed.", e);
                        return;
                    }

                    if (snapshots != null) {
                        performanceHistory.clear(); // Clear previous data
                        int goodCount = 0;
                        int poorCount = 0;
                        Map<String, Integer> monthlyGood = new HashMap<>();
                        Map<String, Integer> monthlyPoor = new HashMap<>();

                        for (QueryDocumentSnapshot doc : snapshots) {
                            String date = doc.getString("date");
                            String performance = doc.getString("performance");
                            Long confidenceLong = doc.getLong("confidence"); // Use Long for Firestore numbers
                            int confidence = confidenceLong != null ? confidenceLong.intValue() : 0;

                            if (date != null && performance != null) {
                                Map<String, Object> data = new HashMap<>();
                                data.put("performance", performance);
                                data.put("confidence", confidence);
                                performanceHistory.put(date, data);

                                if (performance.equals("Good")) {
                                    goodCount++;
                                } else {
                                    poorCount++;
                                }

                                // For monthly chart
                                com.google.firebase.Timestamp timestamp = doc.getTimestamp("timestamp");
                                if (timestamp != null) {
                                    Calendar cal = Calendar.getInstance();
                                    cal.setTimeInMillis(timestamp.toDate().getTime());
                                    String monthYear = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.getTime());

                                    monthlyGood.put(monthYear, monthlyGood.getOrDefault(monthYear, 0) + (performance.equals("Good") ? 1 : 0));
                                    monthlyPoor.put(monthYear, monthlyPoor.getOrDefault(monthYear, 0) + (performance.equals("Poor") ? 1 : 0));
                                }
                            }
                        }
                        updateCalendarColors(); // Update calendar after fetching
                        updateCharts(goodCount, poorCount, monthlyGood, monthlyPoor);
                    }
                });
    }

    /**
     * Updates the CalendarView to reflect good/poor performance days.
     * This is a simplified visual update. For more complex marking,
     * a custom calendar library or drawing on the CalendarView might be needed.
     */
    private void updateCalendarColors() {
        // Android's CalendarView is limited in custom cell coloring.
        // To truly color individual days, you usually need to:
        // 1. Use a custom calendar library (e.g., MaterialCalendarView).
        // 2. Or, iterate through the CalendarView's internal views (complex and not recommended).
        // For this example, we'll just log which days have data.
        Log.d("CalendarUpdate", "Days with performance data: " + performanceHistory.keySet());
        // A toast message or a list below the calendar could show daily performance
        // For a visual representation, a custom calendar library is highly recommended.
        Toast.makeText(this, "Calendar updated with " + performanceHistory.size() + " entries.", Toast.LENGTH_SHORT).show();
    }

    /**
     * Updates the Pie Chart and Bar Chart with the latest performance data.
     */
    private void updateCharts(int goodCount, int poorCount, Map<String, Integer> monthlyGood, Map<String, Integer> monthlyPoor) {
        // --- Update Pie Chart ---
        if (pieChart == null) {
            Log.e("MainActivity", "Pie Chart is null, cannot update.");
            return;
        }
        List<PieEntry> pieEntries = new ArrayList<>();
        if (goodCount > 0) {
            pieEntries.add(new PieEntry(goodCount, "Good Performance"));
        }
        if (poorCount > 0) {
            pieEntries.add(new PieEntry(poorCount, "Poor Performance"));
        }

        if (pieEntries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No overall performance data yet.");
        } else {
            PieDataSet pieDataSet = new PieDataSet(pieEntries, "");
            pieDataSet.setColors(Color.parseColor("#4CAF50"), Color.parseColor("#F44336")); // Green, Red
            pieDataSet.setValueTextSize(12f);
            pieDataSet.setValueTextColor(Color.BLACK);
            PieData pieData = new PieData(pieDataSet);
            pieChart.setData(pieData);
            pieChart.getDescription().setEnabled(false); // No description text
            pieChart.setDrawEntryLabels(true); // Show labels on slices
            pieChart.setUsePercentValues(true); // Show values as percentages
            pieChart.setCenterText("Overall Performance");
            pieChart.setCenterTextSize(14f);
            pieChart.getLegend().setEnabled(true);
            pieChart.invalidate(); // Refresh chart
        }

        // --- Update Bar Chart ---
        if (barChart == null) {
            Log.e("MainActivity", "Bar Chart is null, cannot update.");
            return;
        }
        List<BarEntry> barEntriesGood = new ArrayList<>();
        List<BarEntry> barEntriesPoor = new ArrayList<>();
        List<String> months = new ArrayList<>(monthlyGood.keySet());
        months.sort(String::compareTo); // Sort months chronologically

        for (int i = 0; i < months.size(); i++) {
            String month = months.get(i);
            barEntriesGood.add(new BarEntry(i, monthlyGood.getOrDefault(month, 0)));
            barEntriesPoor.add(new BarEntry(i, monthlyPoor.getOrDefault(month, 0)));
        }

        if (barEntriesGood.isEmpty() && barEntriesPoor.isEmpty()) {
            barChart.clear();
            barChart.setNoDataText("No monthly performance data yet.");
        } else {
            BarDataSet barDataSetGood = new BarDataSet(barEntriesGood, "Good Performance");
            barDataSetGood.setColor(Color.parseColor("#4CAF50"));
            barDataSetGood.setValueTextSize(10f);

            BarDataSet barDataSetPoor = new BarDataSet(barEntriesPoor, "Poor Performance");
            barDataSetPoor.setColor(Color.parseColor("#F44336"));
            barDataSetPoor.setValueTextSize(10f);

            BarData barData = new BarData(barDataSetGood, barDataSetPoor);
            barChart.setData(barData);
            barChart.getDescription().setEnabled(false);
            barChart.setFitBars(true); // Make bars fit the chart
            barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(months));
            barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
            barChart.getXAxis().setGranularity(1f); // Only show whole numbers on X-axis
            barChart.getXAxis().setLabelRotationAngle(-45); // Rotate labels for readability
            barChart.getAxisRight().setEnabled(false); // Disable right Y-axis
            barChart.getAxisLeft().setAxisMinimum(0f); // Start Y-axis from 0
            barChart.getLegend().setEnabled(true);

            // Grouped Bar Chart settings
            float groupSpace = 0.08f;
            float barSpace = 0.02f; // x2 dataset
            float barWidth = 0.45f; // x2 dataset
            // (barWidth + barSpace) * 2 + groupSpace = 1.00 -> interval per "group"
            barData.setBarWidth(barWidth);
            barData.groupBars(0f, groupSpace, barSpace); // This is important for grouping
            barChart.getXAxis().setAxisMinimum(0f);
            barChart.getXAxis().setAxisMaximum(0f + barData.getGroupWidth(groupSpace, barSpace) * months.size());
            barChart.groupBars(0f, groupSpace, barSpace); // Perform grouping

            barChart.invalidate(); // Refresh chart
        }
    }


    /**
     * Gathers input, calls the model, and updates the UI.
     */
    private void predictPerformance() {
        // Get input values from UI elements
        // Add null checks for EditTexts before parsing
        double socialMediaTime = 0.0;
        if (editTextSocialMediaTime != null && !editTextSocialMediaTime.getText().toString().isEmpty()) {
            socialMediaTime = Double.parseDouble(editTextSocialMediaTime.getText().toString());
        } else {
            Toast.makeText(this, "Please enter social media time.", Toast.LENGTH_SHORT).show();
            return;
        }

        double studyTime = 0.0;
        if (editTextStudyTime != null && !editTextStudyTime.getText().toString().isEmpty()) {
            studyTime = Double.parseDouble(editTextStudyTime.getText().toString());
        } else {
            Toast.makeText(this, "Please enter study time.", Toast.LENGTH_SHORT).show();
            return;
        }

        double sleepTime = 0.0;
        if (editTextSleepTime != null && !editTextSleepTime.getText().toString().isEmpty()) {
            sleepTime = Double.parseDouble(editTextSleepTime.getText().toString());
        } else {
            Toast.makeText(this, "Please enter sleep time.", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = 0;
        if (editTextAge != null && !editTextAge.getText().toString().isEmpty()) {
            age = Integer.parseInt(editTextAge.getText().toString());
        } else {
            Toast.makeText(this, "Please enter age.", Toast.LENGTH_SHORT).show();
            return;
        }

        String platformUsed = spinnerPlatformUsed != null ? spinnerPlatformUsed.getSelectedItem().toString() : "";
        String purpose = spinnerPurpose != null ? spinnerPurpose.getSelectedItem().toString() : "";
        String frequency = spinnerFrequency != null ? spinnerFrequency.getSelectedItem().toString() : "";
        String gender = spinnerGender != null ? spinnerGender.getSelectedItem().toString() : "";


        // Call the simulated model
        StudentPerformanceModel.PredictionResult result = performanceModel.simulatePrediction(
                socialMediaTime, studyTime, sleepTime, platformUsed, purpose, frequency, gender, age
        );

        // Update UI with prediction results
        if (textViewPerformanceResult != null) {
            textViewPerformanceResult.setText(result.predictedPerformance.equals("Good") ? "You're on track! Good" : "Poor");
            textViewPerformanceResult.setTextColor(result.predictedPerformance.equals("Good") ?
                    Color.parseColor("#4CAF50") : Color.parseColor("#F44336")); // Green or Red
        }

        if (progressBarConfidence != null) {
            progressBarConfidence.setProgress(result.predictedConfidence);
        }
        if (textViewConfidenceValue != null) {
            textViewConfidenceValue.setText(result.predictedConfidence + "% confidence");
        }

        // Display suggestions
        if (layoutSuggestions != null) {
            layoutSuggestions.removeAllViews(); // Clear previous suggestions
            if (result.suggestions != null && !result.suggestions.isEmpty()) {
                for (String suggestion : result.suggestions) {
                    TextView suggestionTextView = new TextView(this);
                    suggestionTextView.setText("• " + suggestion); // Add a bullet point
                    suggestionTextView.setTextSize(14f);
                    suggestionTextView.setTextColor(Color.parseColor("#333333"));
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, 8); // Add some bottom margin
                    suggestionTextView.setLayoutParams(params);
                    layoutSuggestions.addView(suggestionTextView);
                }
            } else {
                TextView noSuggestionsTextView = new TextView(this);
                noSuggestionsTextView.setText("No specific suggestions at this time.");
                noSuggestionsTextView.setTextSize(14f);
                noSuggestionsTextView.setTextColor(Color.parseColor("#666666"));
                layoutSuggestions.addView(noSuggestionsTextView);
            }
        }

        // Save prediction to Firestore
        savePerformanceToFirestore(result.predictedPerformance, result.predictedConfidence);
    }

    /**
     * Saves the current prediction to Firestore.
     */
    private void savePerformanceToFirestore(String performance, int confidence) {
        if (currentUserId == null || db == null) {
            Toast.makeText(this, "Cannot save: User not authenticated or Firestore not initialized.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String dateString = sdf.format(new Date());

        Map<String, Object> performanceData = new HashMap<>();
        performanceData.put("date", dateString);
        performanceData.put("performance", performance);
        performanceData.put("confidence", confidence);
        performanceData.put("timestamp", FieldValue.serverTimestamp()); // Use server timestamp

        // Document ID is the date string to ensure only one entry per day
        db.collection(String.format("artifacts/%s/users/%s/performance_history", appId, currentUserId))
                .document(dateString)
                .set(performanceData, SetOptions.merge()) // Use merge to update existing if needed
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Performance saved for " + dateString))
                .addOnFailureListener(e -> Log.w("Firestore", "Error writing document", e));
    }
}
