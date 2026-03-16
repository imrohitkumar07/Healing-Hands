import javax.swing.*;
import javax.swing.text.html.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SymptomsAndMedicineSection extends JFrame {

    private JTextArea symptomsInput;
    private JEditorPane resultArea;
    private JButton analyzeButton;

    // 🔑 Gemini API key
    private static final String GEMINI_API_KEY = "AIzaSyBPRQxN4xuONP21tNiu3GxtIKH0Gzzomn8";

    public SymptomsAndMedicineSection() {
        setTitle("Symptoms & Medicine Advisor");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(70, 130, 180));

        // Title
        JLabel titleLabel = new JLabel("Symptoms & Medicine Advisor", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(70, 130, 180));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Symptoms input panel (top portion)
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBackground(new Color(70, 130, 180));
        inputPanel.setPreferredSize(new Dimension(0, 120));
        JLabel inputLabel = new JLabel("Enter your symptoms:");
        inputLabel.setForeground(Color.WHITE);
        inputLabel.setFont(new Font("Arial", Font.BOLD, 14));
        inputPanel.add(inputLabel, BorderLayout.NORTH);
        symptomsInput = new JTextArea(3, 40);
        symptomsInput.setLineWrap(true);
        symptomsInput.setWrapStyleWord(true);
        symptomsInput.setFont(new Font("Arial", Font.PLAIN, 14));
        inputPanel.add(new JScrollPane(symptomsInput), BorderLayout.CENTER);
        centerPanel.add(inputPanel, BorderLayout.NORTH);

        // Result area (main portion) — HTML rendered
        JPanel resultPanel = new JPanel(new BorderLayout(5, 5));
        resultPanel.setBackground(new Color(70, 130, 180));
        JLabel resultLabel = new JLabel("AI Suggestion:");
        resultLabel.setForeground(Color.WHITE);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 14));
        resultPanel.add(resultLabel, BorderLayout.NORTH);

        resultArea = new JEditorPane();
        resultArea.setContentType("text/html");
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Arial", Font.PLAIN, 14));
        resultArea.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);

        // Set base HTML styling
        HTMLEditorKit kit = new HTMLEditorKit();
        StyleSheet css = kit.getStyleSheet();
        css.addRule("body { font-family: Arial, sans-serif; font-size: 13px; padding: 10px; color: #222; line-height: 1.6; }");
        css.addRule("h2 { color: #1a73e8; margin-top: 10px; margin-bottom: 5px; font-size: 16px; }");
        css.addRule("h3 { color: #1a5276; margin-top: 8px; margin-bottom: 4px; font-size: 14px; }");
        css.addRule("ul { margin-left: 15px; margin-top: 3px; margin-bottom: 8px; }");
        css.addRule("li { margin-bottom: 4px; }");
        css.addRule(".disclaimer { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 8px 12px; margin-top: 12px; font-size: 12px; color: #856404; }");
        css.addRule(".disease { background-color: #f0f7ff; border-left: 4px solid #1a73e8; padding: 8px 12px; margin-bottom: 8px; }");
        css.addRule(".medicine { background-color: #f0fff0; border-left: 4px solid #28a745; padding: 8px 12px; margin-bottom: 8px; }");
        resultArea.setEditorKit(kit);

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultPanel.add(resultScroll, BorderLayout.CENTER);
        centerPanel.add(resultPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(new Color(70, 130, 180));

        analyzeButton = new JButton("Analyze Symptoms");
        styleButton(analyzeButton);
        analyzeButton.setPreferredSize(new Dimension(200, 40));

        JButton clearButton = new JButton("Clear");
        styleButton(clearButton);
        clearButton.setPreferredSize(new Dimension(120, 40));

        bottomPanel.add(analyzeButton);
        bottomPanel.add(clearButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Analyze button action — calls Gemini API
        analyzeButton.addActionListener(e -> {
            String symptoms = symptomsInput.getText().trim();
            if (symptoms.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your symptoms first.");
                return;
            }
            analyzeButton.setEnabled(false);
            resultArea.setText("<html><body><p style='color:#666; font-style:italic;'>🔍 Analyzing symptoms... Please wait...</p></body></html>");

            new Thread(() -> {
                try {
                    String response = callGeminiAPI(symptoms);
                    String htmlResponse = convertToHTML(response);
                    SwingUtilities.invokeLater(() -> {
                        resultArea.setText(htmlResponse);
                        resultArea.setCaretPosition(0); // scroll to top
                        analyzeButton.setEnabled(true);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        resultArea.setText("<html><body><p style='color:red;'>❌ Error: " + ex.getMessage() + "</p></body></html>");
                        analyzeButton.setEnabled(true);
                    });
                }
            }).start();
        });

        clearButton.addActionListener(e -> {
            symptomsInput.setText("");
            resultArea.setText("");
        });

        setLocationRelativeTo(null);
    }

    // Converts Gemini markdown-style text to styled HTML
    private String convertToHTML(String text) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>");

        String[] lines = text.split("\n");
        boolean inList = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                if (inList) { html.append("</ul>"); inList = false; }
                continue;
            }

            // Headers: **Text:** or ## Text
            if (trimmed.startsWith("## ")) {
                if (inList) { html.append("</ul>"); inList = false; }
                html.append("<h2>").append(trimmed.substring(3)).append("</h2>");
            }
            // Bullet points: * or -
            else if (trimmed.startsWith("* ") || trimmed.startsWith("- ")) {
                if (!inList) { html.append("<ul>"); inList = true; }
                String item = trimmed.substring(2);
                item = formatBoldAndItalic(item);
                html.append("<li>").append(item).append("</li>");
            }
            // Disclaimer detection
            else if (trimmed.toLowerCase().contains("disclaimer") || trimmed.toLowerCase().contains("not a medical diagnosis")) {
                if (inList) { html.append("</ul>"); inList = false; }
                String formatted = formatBoldAndItalic(trimmed);
                html.append("<div class='disclaimer'>⚠️ ").append(formatted).append("</div>");
            }
            // Bold headers like **Possible Diseases:**
            else if (trimmed.startsWith("**") && trimmed.contains(":")) {
                if (inList) { html.append("</ul>"); inList = false; }
                String formatted = formatBoldAndItalic(trimmed);
                // Check if it's about diseases or medicine for colored boxes
                if (trimmed.toLowerCase().contains("disease") || trimmed.toLowerCase().contains("diagnosis") || trimmed.toLowerCase().contains("condition")) {
                    html.append("<div class='disease'>").append(formatted).append("</div>");
                } else if (trimmed.toLowerCase().contains("medicine") || trimmed.toLowerCase().contains("treatment") || trimmed.toLowerCase().contains("medication")) {
                    html.append("<div class='medicine'>").append(formatted).append("</div>");
                } else {
                    html.append("<h3>").append(formatted).append("</h3>");
                }
            }
            // Regular text
            else {
                if (inList) { html.append("</ul>"); inList = false; }
                String formatted = formatBoldAndItalic(trimmed);
                html.append("<p>").append(formatted).append("</p>");
            }
        }

        if (inList) html.append("</ul>");
        html.append("</body></html>");
        return html.toString();
    }

    // Convert **bold** and *italic* markdown to HTML
    private String formatBoldAndItalic(String text) {
        // Handle **bold**
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (i + 1 < text.length() && text.charAt(i) == '*' && text.charAt(i + 1) == '*') {
                int end = text.indexOf("**", i + 2);
                if (end != -1) {
                    result.append("<b>").append(text, i + 2, end).append("</b>");
                    i = end + 2;
                } else {
                    result.append(text.charAt(i));
                    i++;
                }
            } else if (text.charAt(i) == '*') {
                int end = text.indexOf("*", i + 1);
                if (end != -1) {
                    result.append("<i>").append(text, i + 1, end).append("</i>");
                    i = end + 1;
                } else {
                    result.append(text.charAt(i));
                    i++;
                }
            } else {
                result.append(text.charAt(i));
                i++;
            }
        }
        return result.toString();
    }

    // Calls Google Gemini API with retry logic for rate limits
    private String callGeminiAPI(String symptoms) throws IOException {
        String prompt = "A patient reports these symptoms: " + symptoms
                + ". Provide a clear, well-structured response with: "
                + "1) **Possible Diseases:** list the likely conditions "
                + "2) **Recommended Over-the-Counter Medicine:** list medicines with brand names "
                + "3) **When to See a Doctor:** brief advice "
                + "4) **Disclaimer:** This is not a medical diagnosis. "
                + "Use markdown formatting with ** for bold and * for bullet points. Keep it concise.";

        // Escape special characters for JSON
        String escapedPrompt = prompt.replace("\\", "\\\\")
                                     .replace("\"", "\\\"")
                                     .replace("\n", "\\n")
                                     .replace("\r", "\\r")
                                     .replace("\t", "\\t");

        String jsonInput = "{\"contents\":[{\"parts\":[{\"text\":\"" + escapedPrompt + "\"}]}]}";

        // Use Gemini 2.5 Flash (latest model)
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);

            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();

            // Read response
            InputStream stream = (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();
            conn.disconnect();

            if (responseCode == 200) {
                return parseGeminiResponse(response.toString());
            }

            // If rate limited (429), wait and retry
            if (responseCode == 429 && attempt < maxRetries) {
                final int retryAttempt = attempt;
                SwingUtilities.invokeLater(() ->
                    resultArea.setText("<html><body><p style='color:#856404;'>⏳ Rate limited. Retrying in 20 seconds... (attempt " + retryAttempt + "/" + maxRetries + ")</p></body></html>")
                );
                try {
                    Thread.sleep(20000);
                } catch (InterruptedException ignored) {}
                continue;
            }

            throw new IOException("Gemini API error (HTTP " + responseCode + "): " + response.toString());
        }

        throw new IOException("Failed after " + maxRetries + " attempts due to rate limiting. Please wait a minute and try again.");
    }

    // Manual JSON parser to extract "text" from Gemini response
    private String parseGeminiResponse(String json) {
        try {
            String marker = "\"text\":\"";
            int idx = json.indexOf(marker);
            if (idx == -1) {
                marker = "\"text\": \"";
                idx = json.indexOf(marker);
            }
            if (idx != -1) {
                int start = idx + marker.length();
                StringBuilder sb = new StringBuilder();
                for (int i = start; i < json.length(); i++) {
                    char c = json.charAt(i);
                    if (c == '\\' && i + 1 < json.length()) {
                        char next = json.charAt(i + 1);
                        switch (next) {
                            case 'n': sb.append('\n'); i++; break;
                            case '"': sb.append('"'); i++; break;
                            case '\\': sb.append('\\'); i++; break;
                            case 't': sb.append('\t'); i++; break;
                            case 'r': sb.append('\r'); i++; break;
                            default: sb.append(c); break;
                        }
                    } else if (c == '"') {
                        break;
                    } else {
                        sb.append(c);
                    }
                }
                return sb.toString();
            }
            return "Could not parse response:\n" + json;
        } catch (Exception e) {
            return "Parse error: " + e.getMessage() + "\nRaw: " + json;
        }
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBackground(new Color(30, 144, 255));
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
    }
}