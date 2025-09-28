import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.*;
import java.io.*;
import java.util.*;
import org.json.*;

public class SmartChatBotSwing {
    private static final String WEATHER_API_KEY = "YOUR_OPENWEATHERMAP_API_KEY";
    private static final String GOOGLE_API_KEY = "YOUR_GOOGLE_API_KEY";
    private static final String GOOGLE_CX = "YOUR_SEARCH_ENGINE_ID";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SmartChatBotSwing::createUI);
    }

    private static void createUI() {
        JFrame frame = new JFrame("Smart ChatBot");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 500);
        frame.setLayout(new BorderLayout());

        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(chatArea);

        JTextField inputField = new JTextField();
        JButton sendButton = new JButton("Ask");

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(inputPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> {
            String userInput = inputField.getText().trim();
            if (!userInput.isEmpty()) {
                chatArea.append("You: " + userInput + "\n");
                inputField.setText("");

                new Thread(() -> {
                    String reply = getBotReply(userInput);
                    SwingUtilities.invokeLater(() -> chatArea.append("Bot: " + reply + "\n\n"));
                }).start();
            }
        });

        frame.setVisible(true);
    }

    private static String getBotReply(String msg) {
        msg = msg.toLowerCase();

        // Mental health responses
        if (msg.contains("anxiety")) return "It's okay to feel anxious. Try deep breathing or journaling.";
        if (msg.contains("depression")) return "You're not alone. Talking to someone can help.";
        if (msg.contains("stress")) return "Try a short walk, music, or mindfulness.";
        if (msg.contains("therapy")) return "Therapy is a safe space to explore your thoughts.";
        if (msg.contains("lonely")) return "Feeling lonely is tough. Connecting with others can help.";
        if (msg.contains("hi") || msg.contains("hello")) return "Hi there! How can I assist you today?";
        if (msg.contains("bye")) return "Goodbye! Take care of yourself.";

        // Weather
        if (msg.contains("weather in")) {
            String city = msg.replace("weather in", "").trim();
            return fetchWeather(city);
        }

        // General knowledge fallback
        return fetchGoogleAnswer(msg);
    }

    private static String fetchWeather(String city) {
        try {
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + URLEncoder.encode(city, "UTF-8") +
                    "&appid=" + WEATHER_API_KEY + "&units=metric";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) json.append(line);
            reader.close();

            JSONObject obj = new JSONObject(json.toString());
            JSONObject main = obj.getJSONObject("main");
            JSONArray weather = obj.getJSONArray("weather");
            String temp = main.get("temp").toString();
            String desc = weather.getJSONObject(0).getString("description");

            return "Weather in " + city + ": " + desc + ", " + temp + "°C";
        } catch (Exception e) {
            return "Sorry, I couldn't fetch the weather for " + city;
        }
    }

    private static String fetchGoogleAnswer(String query) {
        try {
            String urlStr = "https://www.googleapis.com/customsearch/v1?key=" + GOOGLE_API_KEY +
                    "&cx=" + GOOGLE_CX + "&q=" + URLEncoder.encode(query, "UTF-8");
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) json.append(line);
            reader.close();

            JSONObject obj = new JSONObject(json.toString());
            if (!obj.has("items")) return "I searched online but couldn't find a clear answer.";

            JSONArray items = obj.getJSONArray("items");
            StringBuilder response = new StringBuilder();
            for (int i = 0; i < Math.min(3, items.length()); i++) {
                JSONObject item = items.getJSONObject(i);
                String title = item.optString("title", "No title");
                String snippet = item.optString("snippet", "No snippet");
                response.append("• ").append(title).append(": ").append(snippet).append("\n");
            }

            return response.toString().trim();
        } catch (Exception e) {
            return "Sorry, I couldn't fetch an answer from Google.";
        }
    }
}
