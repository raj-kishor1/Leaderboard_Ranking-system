package com.quiz;

import java.net.*;
import java.io.*;
import java.util.*;
import org.json.*;

public class QuizLeaderboard {

    static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static final String REG_NO = "RA2311003011505"; 

    public static void main(String[] args) throws Exception {

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        for (int poll = 0; poll < 10; poll++) {

            String urlStr = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            JSONObject json = new JSONObject(response.toString());
            JSONArray events = json.getJSONArray("events");

            for (int i = 0; i < events.length(); i++) {
                JSONObject e = events.getJSONObject(i);

                String roundId = e.getString("roundId");
                String participant = e.getString("participant");
                int score = e.getInt("score");

                String key = roundId + "_" + participant;

                if (!seen.contains(key)) {
                    seen.add(key);
                    scores.put(participant,
                            scores.getOrDefault(participant, 0) + score);
                }
            }

            System.out.println("Poll " + poll + " processed");
            Thread.sleep(5000); // wait 5 sec
        }

        System.out.println("RAW SCORES:");
System.out.println(scores);

        // Create leaderboard
        List<Map.Entry<String, Integer>> list =
                new ArrayList<>(scores.entrySet());

        list.sort((a, b) -> b.getValue() - a.getValue());

        JSONArray leaderboard = new JSONArray();
        int total = 0;

        for (Map.Entry<String, Integer> entry : list) {
            JSONObject obj = new JSONObject();
            obj.put("participant", entry.getKey());
            obj.put("totalScore", entry.getValue());

            leaderboard.put(obj);
            total += entry.getValue();
        }

        System.out.println("Total Score: " + total);

        // Submit result
        URL url = new URL(BASE_URL + "/quiz/submit");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        System.out.println("FINAL LEADERBOARD:");
System.out.println(leaderboard.toString(2));
        
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");

        JSONObject request = new JSONObject();
request.put("regNo", REG_NO);
request.put("leaderboard", leaderboard);
request.put("totalScore", total);   

        OutputStream os = conn.getOutputStream();
        os.write(request.toString().getBytes());
        os.flush();

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            response.append(line);
        }

        System.out.println("Response: " + response.toString());
    }
}