import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class OpenAIClient {
    private static final String API_KEY = "token key";  // Your real key here
    private static final String ENDPOINT = "https://api.openai.com/v1/chat/completions";

    public static String getMedicineAdvice(String symptoms) throws IOException {
        String prompt = "Suggest a possible diagnosis and suitable over-the-counter medicine for the following symptoms: " + symptoms;

        String jsonInputString = "{"
            + "\"model\": \"gpt-3.5-turbo\","
            + "\"messages\": [{\"role\": \"user\", \"content\": \"" + prompt + "\"}]"
            + "}";

        int attempts = 0;
        while (attempts < 3) {
            try {
                URL url = new URL(ENDPOINT);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line.trim());
                    }
                    return response.toString();
                }

            } catch (IOException ex) {
                if (ex.getMessage().contains("429")) {
                    System.out.println("Rate limit hit. Waiting and retrying...");
                    try {
                        Thread.sleep(3000); // Wait 3 seconds before retry
                    } catch (InterruptedException ignored) {}
                    attempts++;
                } else {
                    throw ex;
                }
            }
        }

        throw new IOException("Failed after 3 attempts due to rate limiting.");
    }
} // ✅ This was missing
