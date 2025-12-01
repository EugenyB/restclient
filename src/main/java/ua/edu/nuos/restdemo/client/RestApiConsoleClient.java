package ua.edu.nuos.restdemo.client;

import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public class RestApiConsoleClient {
    private static final String BASE_URL = "http://localhost:8080/rest";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== REST API Console Client ===");

        while (true) {
            printMenu();
            int choice = getUserChoice();

            try {
                switch (choice) {
                    case 1 -> getAllGroups();
                    case 2 -> createGroup();
                    case 3 -> updateGroup();
                    case 4 -> deleteGroup();
                    case 0 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Get all groups");
        System.out.println("2. Create new group");
        System.out.println("3. Update group");
        System.out.println("4. Delete group");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static int getUserChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void getAllGroups() throws Exception {
        URL url = new URI(BASE_URL + "/groups").toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            System.out.println("\n=== All Groups ===");
            System.out.println("ID | Name | Major");
            System.out.println("--- | ---- | -----");
            List<AcademGroup> groups = objectMapper.readValue(response.toString(), objectMapper.getTypeFactory().constructCollectionType(List.class, AcademGroup.class));
            //System.out.println(formatJson(response.toString()));
            groups.forEach(g->{
                System.out.println(g.getId() + " | " + g.getName() + " | " + g.getMajor());
            });
        } else {
            System.out.println("Failed to get groups. Response code: " + responseCode);
        }
    }

    private static void createGroup() throws Exception {
        System.out.print("Enter group name: ");
        String name = scanner.nextLine();

        System.out.print("Enter major: ");
        String major = scanner.nextLine();

        String jsonInputString = String.format("{\"name\":\"%s\",\"major\":\"%s\"}", name, major);

        URL url = new URL(BASE_URL + "/add");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            System.out.println("\n=== Group Created ===");
            System.out.println(formatJson(response.toString()));
        } else {
            System.out.println("Failed to create group. Response code: " + responseCode);
        }
    }

    private static void updateGroup() throws Exception {
        System.out.print("Enter group ID to update: ");
        String id = scanner.nextLine();

        System.out.print("Enter new group name: ");
        String name = scanner.nextLine();

        System.out.print("Enter new major: ");
        String major = scanner.nextLine();

        String jsonInputString = String.format("{\"name\":\"%s\",\"major\":\"%s\"}", name, major);

        URL url = new URL(BASE_URL + "/groups/update/" + id);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("PUT");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            System.out.println("\n=== Group Updated ===");
            System.out.println(formatJson(response.toString()));
        } else {
            System.out.println("Failed to update group. Response code: " + responseCode);
        }
    }

    private static void deleteGroup() throws Exception {
        System.out.print("Enter group ID to delete: ");
        String id = scanner.nextLine();

        URL url = new URL(BASE_URL + "/groups/delete/" + id);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");

        int responseCode = conn.getResponseCode();
        if (responseCode == 204) {
            System.out.println("\n=== Group Deleted Successfully ===");
        } else {
            System.out.println("Failed to delete group. Response code: " + responseCode);
        }
    }

    private static String formatJson(String json) {
        try {
            Object jsonObject = objectMapper.readValue(json, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);
        } catch (Exception e) {
            return json;
        }
    }
}