package com.example.studentperformanceapp; // Make sure this matches your app's package name

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class contains the simulated Random Forest Classification logic
 * and suggestion generation for student performance analysis.
 */
public class StudentPerformanceModel {

    // Mappings for categorical features to numerical values for the simulated model
    private final Map<String, Integer> platformMapping = new HashMap<>();
    private final Map<String, Integer> purposeMapping = new HashMap<>();
    private final Map<String, Integer> frequencyMapping = new HashMap<>();
    private final Map<String, Integer> genderMapping = new HashMap<>();

    public StudentPerformanceModel() {
        // Initialize mappings in the constructor
        platformMapping.put("Instagram", 0);
        platformMapping.put("Facebook", 1);
        platformMapping.put("TikTok", 2);
        platformMapping.put("YouTube", 3);
        platformMapping.put("Other", 4);

        purposeMapping.put("Entertainment", 0);
        purposeMapping.put("Education", 1);
        purposeMapping.put("Socializing", 2);
        purposeMapping.put("News", 3);
        purposeMapping.put("Other", 4);

        frequencyMapping.put("1-2 times/day", 0);
        frequencyMapping.put("3-5 times/day", 1);
        frequencyMapping.put("6-9 times/day", 2);
        frequencyMapping.put("10+ times/day", 3);

        genderMapping.put("Male", 0);
        genderMapping.put("Female", 1);
        genderMapping.put("Other", 2);
    }

    /**
     * A simple class to hold the prediction result and suggestions.
     */
    public static class PredictionResult {
        public String predictedPerformance;
        public int predictedConfidence;
        public List<String> suggestions;

        public PredictionResult(String predictedPerformance, int predictedConfidence, List<String> suggestions) {
            this.predictedPerformance = predictedPerformance;
            this.predictedConfidence = predictedConfidence;
            this.suggestions = suggestions;
        }
    }

    /**
     * Simulates a Random Forest Classification prediction based on input features.
     * This is a rule-based simulation, not an actual trained ML model.
     *
     * @param socialMediaTime Time spent on social media in hours.
     * @param studyTime       Study time in hours.
     * @param sleepTime       Sleep time in hours.
     * @param platformUsed    Primary social media platform used.
     * @param purpose         Primary purpose of social media use.
     * @param frequency       Frequency of social media use.
     * @param gender          User's gender.
     * @param age             User's age.
     * @return A PredictionResult object containing performance, confidence, and suggestions.
     */
    public PredictionResult simulatePrediction(
            double socialMediaTime, double studyTime, double sleepTime,
            String platformUsed, String purpose, String frequency,
            String gender, int age) {

        // Convert categorical inputs to numerical using mappings (for internal scoring)
        // Using getOrDefault to handle cases where a key might not be found (though it should be with defined inputs)
        int platformNum = platformMapping.getOrDefault(platformUsed, 0);
        int purposeNum = purposeMapping.getOrDefault(purpose, 0);
        int frequencyNum = frequencyMapping.getOrDefault(frequency, 0);
        int genderNum = genderMapping.getOrDefault(gender, 0);

        // --- Simple Scoring Logic for Simulation ---
        // Higher score indicates better performance likelihood
        double score = 0;

        // Positive impact of Study Time
        score += Math.min(studyTime * 2, 10); // Max 10 points for study time

        // Impact of Sleep Time (optimal 7-9 hours)
        if (sleepTime >= 7 && sleepTime <= 9) {
            score += 5;
        } else if (sleepTime >= 6 && sleepTime <= 10) {
            score += 2;
        } else {
            score += 0; // Less than 6 or more than 10 hours
        }

        // Negative impact of Social Media Time
        score -= Math.min(socialMediaTime * 1.5, 10); // Max 10 points negative for social media

        // Impact of Platform and Purpose (negative for entertainment/social, positive for education)
        if (platformUsed.equals("Instagram") || platformUsed.equals("TikTok")) {
            score -= 3;
        }
        if (purpose.equals("Entertainment") || purpose.equals("Socializing")) {
            score -= 4;
        } else if (purpose.equals("Education")) {
            score += 2;
        }

        // Impact of Frequency (negative for high frequency, especially with entertainment purpose)
        if (frequencyNum >= 2 && (purpose.equals("Entertainment") || purpose.equals("Socializing"))) { // 6-9 or 10+ times/day
            score -= 5;
        }

        // Age can have a minor impact (e.g., very young/old might be different, but keep it simple)
        if (age < 16 || age > 22) { // Assuming typical student age range for primary impact
            score -= 1; // Minor penalty for being outside core student age
        }

        // Define thresholds for performance classification
        final double goodPerformanceThreshold = 5; // Adjust this threshold to fine-tune the simulation

        String predictedPerformance;
        int predictedConfidence;

        if (score >= goodPerformanceThreshold) {
            predictedPerformance = "Good";
            // Confidence increases with score further above threshold
            predictedConfidence = (int) Math.min(95, 50 + (score - goodPerformanceThreshold) * 5);
        } else {
            predictedPerformance = "Poor";
            // Confidence increases with score further below threshold (further from good)
            predictedConfidence = (int) Math.min(95, 50 + (goodPerformanceThreshold - score) * 5);
        }

        // Ensure confidence is between 0 and 100
        predictedConfidence = Math.max(0, Math.min(100, predictedConfidence));

        // Generate suggestions based on the prediction and input features
        List<String> suggestions = generateSuggestions(predictedPerformance, socialMediaTime, studyTime, sleepTime, purpose, frequency);

        return new PredictionResult(predictedPerformance, predictedConfidence, suggestions);
    }

    /**
     * Generates smart suggestions based on the predicted performance and input features.
     *
     * @param performance     The predicted performance ("Good" or "Poor").
     * @param socialMediaTime Time spent on social media.
     * @param studyTime       Study time.
     * @param sleepTime       Sleep time.
     * @param purpose         Purpose of social media use.
     * @param frequency       Frequency of social media use.
     * @return A list of personalized suggestions.
     */
    private List<String> generateSuggestions(String performance, double socialMediaTime, double studyTime, double sleepTime, String purpose, String frequency) {
        List<String> suggestionsList = new ArrayList<>();

        if (performance.equals("Poor")) {
            if (socialMediaTime > 3) {
                suggestionsList.add("Reduce your screen time to below 2-3 hours daily.");
            }
            if (studyTime < 4) {
                suggestionsList.add("Try increasing study time by 1-2 hours daily.");
            }
            if (sleepTime < 7) {
                suggestionsList.add("Aim for 7-9 hours of sleep each night for better focus.");
            }
            // Check frequency mapping for numerical comparison
            if (frequencyMapping.getOrDefault(frequency, 0) >= 2 && (purpose.equals("Entertainment") || purpose.equals("Socializing"))) {
                suggestionsList.add("Consider limiting social media frequency, especially for entertainment purposes.");
            }
            suggestionsList.add("Use 'Do Not Disturb' mode during study sessions to avoid distractions.");
            suggestionsList.add("Break down study tasks into smaller, manageable chunks.");
        } else { // Good performance
            suggestionsList.add("Your habits are balanced. Keep up the great work!");
            if (studyTime < 6) {
                suggestionsList.add("You might still benefit from exploring new study techniques or structured routines.");
            }
            if (socialMediaTime > 1) {
                suggestionsList.add("Even good habits can be optimized; consider mindful screen time breaks.");
            }
            suggestionsList.add("Continue to prioritize consistent sleep and study schedules.");
        }
        return suggestionsList;
    }
}
