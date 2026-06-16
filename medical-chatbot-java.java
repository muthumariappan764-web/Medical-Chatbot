import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;
import javafx.animation.*;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;
import java.nio.file.*;

public class MedicalChatbot extends Application {

    private Stage stage;
    private Map<String, UserProfile> userDatabase = new HashMap<>();
    private UserProfile currentUser;
    private List<ChatHistory> chatHistories = new ArrayList<>();
    
    private static final String DATA_DIR = "MedicalChatbotData";
    private static final String USERS_FILE = DATA_DIR + "/users.txt";
    private static final String HISTORY_FILE = DATA_DIR + "/history.txt";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        createDataDirectory();
        loadDataFromFiles();
        initializeDefaultUsers();
        showLoginScreen();
    }

    @Override
    public void stop() {
        saveDataToFiles();
    }

    class UserProfile {
        String username;
        String password;
        String fullName;
        int age;
        String gender;
        List<String> medicalHistory;
        List<String> allergies;

        UserProfile(String username, String password) {
            this.username = username;
            this.password = password;
            this.medicalHistory = new ArrayList<>();
            this.allergies = new ArrayList<>();
        }

        String toFileString() {
            return username + "|" + password + "|" + fullName + "|" + age + "|" + gender + "|" 
                   + String.join(",", allergies) + "|" + String.join(",", medicalHistory);
        }

        static UserProfile fromFileString(String line) {
            String[] parts = line.split("\\|");
            UserProfile user = new UserProfile(parts[0], parts[1]);
            user.fullName = parts[2];
            user.age = Integer.parseInt(parts[3]);
            user.gender = parts[4];
            if (!parts[5].isEmpty()) {
                user.allergies = new ArrayList<>(Arrays.asList(parts[5].split(",")));
            }
            if (parts.length > 6 && !parts[6].isEmpty()) {
                user.medicalHistory = new ArrayList<>(Arrays.asList(parts[6].split(",")));
            }
            return user;
        }
    }

    class ChatHistory {
        String username;
        String timestamp;
        String symptom;
        String diagnosis;
        String advice;

        ChatHistory(String username, String symptom, String diagnosis, String advice) {
            this.username = username;
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            this.symptom = symptom;
            this.diagnosis = diagnosis;
            this.advice = advice;
        }

        String toFileString() {
            return username + "|" + timestamp + "|" + symptom + "|" + diagnosis + "|" + advice;
        }

        static ChatHistory fromFileString(String line) {
            String[] parts = line.split("\\|");
            ChatHistory history = new ChatHistory(parts[0], parts[2], parts[3], parts[4]);
            history.timestamp = parts[1];
            return history;
        }
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            showAlert("Error", "Could not create data directory: " + e.getMessage());
        }
    }

    private void loadDataFromFiles() {
        loadUsers();
        loadHistory();
    }

    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    UserProfile user = UserProfile.fromFileString(line);
                    userDatabase.put(user.username, user);
                }
            }
        } catch (IOException e) {
            showAlert("Error", "Could not load users: " + e.getMessage());
        }
    }

    private void loadHistory() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    ChatHistory history = ChatHistory.fromFileString(line);
                    chatHistories.add(history);
                }
            }
        } catch (IOException e) {
            showAlert("Error", "Could not load history: " + e.getMessage());
        }
    }

    private void saveDataToFiles() {
        saveUsers();
        saveHistory();
    }

    private void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (UserProfile user : userDatabase.values()) {
                writer.write(user.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            showAlert("Error", "Could not save users: " + e.getMessage());
        }
    }

    private void saveHistory() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE))) {
            for (ChatHistory history : chatHistories) {
                writer.write(history.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            showAlert("Error", "Could not save history: " + e.getMessage());
        }
    }

    private void initializeDefaultUsers() {
        if (!userDatabase.containsKey("Muthu")) {
            UserProfile user1 = new UserProfile("Muthu", "Muthu2006");
            user1.fullName = "Muthu Kumar";
            user1.age = 18;
            user1.gender = "Male";
            userDatabase.put("Muthu", user1);
        }

        if (!userDatabase.containsKey("admin")) {
            UserProfile user2 = new UserProfile("admin", "admin123");
            user2.fullName = "Administrator";
            user2.age = 25;
            user2.gender = "Other";
            userDatabase.put("admin", user2);
        }
        saveUsers();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showLoginScreen() {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");

        Label titleLabel = new Label("Medical Chatbot");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.3));
        titleLabel.setEffect(shadow);

        VBox loginBox = new VBox(15);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(30));
        loginBox.setMaxWidth(400);
        loginBox.setStyle("-fx-background-color: white; -fx-background-radius: 15;");

        Label loginTitle = new Label("Login to Your Account");
        loginTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        loginTitle.setTextFill(Color.rgb(51, 51, 51));

        Label userLabel = new Label("Username:");
        userLabel.setFont(Font.font("Arial", 14));
        TextField userField = new TextField();
        userField.setPromptText("Enter username");
        userField.setStyle("-fx-padding: 10; -fx-background-radius: 5;");

        Label passLabel = new Label("Password:");
        passLabel.setFont(Font.font("Arial", 14));
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter password");
        passField.setStyle("-fx-padding: 10; -fx-background-radius: 5;");

        Label messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", 12));

        Button loginButton = new Button("Login");
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        loginButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 12 40; -fx-background-radius: 5;");
        loginButton.setPrefWidth(200);

        Button registerButton = new Button("Create New Account");
        registerButton.setFont(Font.font("Arial", 12));
        registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea;");

        userField.setOnAction(e -> passField.requestFocus());
        passField.setOnAction(e -> loginButton.fire());

        loginButton.setOnAction(e -> {
            String username = userField.getText().trim();
            String password = passField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill all fields");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            UserProfile user = userDatabase.get(username);
            if (user != null && user.password.equals(password)) {
                currentUser = user;
                messageLabel.setText("Login successful!");
                messageLabel.setTextFill(Color.GREEN);
                showMainMenu();
            } else {
                messageLabel.setText("Invalid credentials");
                messageLabel.setTextFill(Color.RED);
            }
        });

        registerButton.setOnAction(e -> showRegistrationScreen());

        loginBox.getChildren().addAll(loginTitle, userLabel, userField, passLabel, passField, loginButton, registerButton, messageLabel);
        mainLayout.getChildren().addAll(titleLabel, loginBox);

        Scene scene = new Scene(mainLayout, 600, 500);
        stage.setScene(scene);
        stage.setTitle("Medical Chatbot - Login");
        stage.show();
    }

    private void showRegistrationScreen() {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");

        VBox regBox = new VBox(12);
        regBox.setAlignment(Pos.CENTER);
        regBox.setPadding(new Insets(25));
        regBox.setMaxWidth(450);
        regBox.setStyle("-fx-background-color: white; -fx-background-radius: 15;");

        Label regTitle = new Label("Create New Account");
        regTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");
        TextField ageField = new TextField();
        ageField.setPromptText("Age");
        
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setPromptText("Select Gender");
        genderBox.setPrefWidth(200);

        Label messageLabel = new Label();

        Button createButton = new Button("Create Account");
        createButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        Button backButton = new Button("Back to Login");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea;");

        createButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String fullName = fullNameField.getText().trim();
            String ageText = ageField.getText().trim();
            String gender = genderBox.getValue();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || ageText.isEmpty() || gender == null) {
                messageLabel.setText("Please fill all fields");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            if (userDatabase.containsKey(username)) {
                messageLabel.setText("Username already exists");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                UserProfile newUser = new UserProfile(username, password);
                newUser.fullName = fullName;
                newUser.age = age;
                newUser.gender = gender;
                userDatabase.put(username, newUser);
                saveUsers();

                messageLabel.setText("Account created and saved successfully!");
                messageLabel.setTextFill(Color.GREEN);
                
                PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
                pause.setOnFinished(ev -> showLoginScreen());
                pause.play();
            } catch (NumberFormatException ex) {
                messageLabel.setText("Please enter a valid age");
                messageLabel.setTextFill(Color.RED);
            }
        });

        backButton.setOnAction(e -> showLoginScreen());

        regBox.getChildren().addAll(regTitle, fullNameField, ageField, genderBox, usernameField, passwordField, createButton, backButton, messageLabel);
        mainLayout.getChildren().add(regBox);

        Scene scene = new Scene(mainLayout, 600, 550);
        stage.setScene(scene);
        stage.setTitle("Create Account");
    }

    private void showMainMenu() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f5f5f5;");

        VBox topBar = new VBox(10);
        topBar.setPadding(new Insets(20));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #667eea 0%, #764ba2 100%);");

        Label welcomeLabel = new Label("Welcome, " + currentUser.fullName + "!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        welcomeLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Your Health Assistant");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.rgb(255, 255, 255, 0.9));

        topBar.getChildren().addAll(welcomeLabel, subtitleLabel);

        VBox menuBox = new VBox(20);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(40));

        Button chatButton = createMenuButton("Start Chat Consultation", "#667eea");
        Button historyButton = createMenuButton("View Chat History", "#48bb78");
        Button profileButton = createMenuButton("My Profile", "#ed8936");
        Button emergencyButton = createMenuButton("Emergency Info", "#f56565");
        Button logoutButton = createMenuButton("Logout", "#718096");

        chatButton.setOnAction(e -> showChatbotScreen());
        historyButton.setOnAction(e -> showHistoryScreen());
        profileButton.setOnAction(e -> showProfileScreen());
        emergencyButton.setOnAction(e -> showEmergencyScreen());
        logoutButton.setOnAction(e -> {
            saveDataToFiles();
            currentUser = null;
            showLoginScreen();
        });

        menuBox.getChildren().addAll(chatButton, historyButton, profileButton, emergencyButton, logoutButton);

        mainLayout.setTop(topBar);
        mainLayout.setCenter(menuBox);

        Scene scene = new Scene(mainLayout, 650, 600);
        stage.setScene(scene);
        stage.setTitle("Medical Chatbot - Main Menu");
    }

    private void showChatbotScreen() {
        BorderPane chatLayout = new BorderPane();
        chatLayout.setStyle("-fx-background-color: #f5f5f5;");

        VBox topBar = new VBox(5);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #667eea;");

        Label titleLabel = new Label("Medical Chatbot");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.WHITE);

        Button backButton = new Button("Back to Menu");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white;");
        backButton.setOnAction(e -> showMainMenu());

        HBox topBox = new HBox(20);
        topBox.setAlignment(Pos.CENTER_LEFT);
        topBox.getChildren().addAll(backButton, titleLabel);
        topBar.getChildren().add(topBox);

        TextArea chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setFont(Font.font("Arial", 14));
        chatArea.setStyle("-fx-control-inner-background: white; -fx-padding: 15;");
        chatArea.appendText("Bot: Hello " + currentUser.fullName + "! I am your medical assistant.\n\n");
        chatArea.appendText("Bot: What symptoms are you experiencing today?\n");
        chatArea.appendText("(Examples: fever, headache, cough, stomach pain)\n\n");

        TextField inputField = new TextField();
        inputField.setPromptText("Type your message here...");
        inputField.setStyle("-fx-padding: 12; -fx-font-size: 14;");
        
        Button sendButton = new Button("Send");
        sendButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 12 25;");

        int[] conversationStage = {0};
        String[] currentSymptom = {""};
        String[] currentDiagnosis = {""};

        sendButton.setOnAction(e -> {
            String input = inputField.getText().trim();
            if (input.isEmpty()) return;

            chatArea.appendText("You: " + input + "\n");
            inputField.clear();

            String response = getBotResponse(input.toLowerCase(), conversationStage, currentSymptom, currentDiagnosis);
            chatArea.appendText("Bot: " + response + "\n\n");
            chatArea.positionCaret(chatArea.getLength());
        });

        inputField.setOnAction(e -> sendButton.fire());

        HBox inputBox = new HBox(10);
        inputBox.setPadding(new Insets(15));
        inputBox.setStyle("-fx-background-color: white;");
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputBox.getChildren().addAll(inputField, sendButton);

        chatLayout.setTop(topBar);
        chatLayout.setCenter(chatArea);
        chatLayout.setBottom(inputBox);

        Scene scene = new Scene(chatLayout, 700, 650);
        this.stage.setScene(scene);
        this.stage.setTitle("Chat Consultation");
    }

    private String getBotResponse(String input, int[] convStage, String[] symptom, String[] diagnosis) {
        switch (convStage[0]) {
            case 0:
                symptom[0] = input;
                convStage[0] = 1;
                String response = analyzeSymptom(input, diagnosis);
                return response + "\n\nOn a scale of 1-10, how severe is your symptom?";

            case 1:
                try {
                    int severity = Integer.parseInt(input);
                    convStage[0] = 2;
                    
                    if (severity >= 8) {
                        return "HIGH SEVERITY! I strongly recommend visiting an emergency room immediately.\nDo you have any allergies? (yes/no)";
                    } else if (severity >= 5) {
                        return "Moderate severity. I recommend consulting a doctor within 24 hours.\nDo you have any allergies? (yes/no)";
                    } else {
                        return "Mild symptoms. Monitor your condition.\nDo you have any allergies? (yes/no)";
                    }
                } catch (NumberFormatException e) {
                    return "Please enter a number between 1 and 10.";
                }

            case 2:
                convStage[0] = 3;
                if (input.contains("yes")) {
                    return "Please list your allergies:";
                } else {
                    return "How long have you had these symptoms? (hours/days/weeks)";
                }

            case 3:
                if (!input.contains("hour") && !input.contains("day") && !input.contains("week")) {
                    currentUser.allergies.add(input);
                    saveUsers();
                    convStage[0] = 4;
                    return "Noted and saved. How long have you had these symptoms?";
                } else {
                    convStage[0] = 4;
                    return "Would you like health tips? (yes/no)";
                }

            case 4:
                convStage[0] = 5;
                if (input.contains("yes")) {
                    return getHealthTips() + "\n\nType 'menu' to return to main menu.";
                } else {
                    saveChatHistory(symptom[0], diagnosis[0]);
                    return "Your consultation has been saved to file. Take care!\nType 'menu' to return.";
                }

            default:
                if (input.equals("menu")) {
                    showMainMenu();
                    return "";
                }
                return "Type 'menu' to return to main menu.";
        }
    }

    private String analyzeSymptom(String input, String[] diagnosis) {
        String result;
        
        if (input.contains("fever")) {
            result = "Fever detected. Possible viral or bacterial infection.\nRecommendations: Rest, stay hydrated, take paracetamol if needed.";
        } else if (input.contains("headache")) {
            result = "Headache detected. Could be tension, migraine, or dehydration.\nRecommendations: Rest in a quiet place, stay hydrated.";
        } else if (input.contains("cough")) {
            result = "Cough detected. Possible cold, bronchitis, or allergies.\nRecommendations: Stay hydrated, use honey, avoid cold drinks.";
        } else if (input.contains("stomach")) {
            result = "Stomach pain detected. Could be indigestion or infection.\nRecommendations: Avoid solid food temporarily, drink clear liquids.";
        } else if (input.contains("chest")) {
            result = "ALERT: Chest pain can be serious!\nIf severe with shortness of breath, call emergency immediately!";
        } else {
            result = "I understand you have: " + input + "\nGeneral advice: Rest, stay hydrated, monitor symptoms.";
        }
        
        diagnosis[0] = result;
        return result;
    }

    private String getHealthTips() {
        return "\nHealth Tips:\n" +
               "- Drink 8-10 glasses of water daily\n" +
               "- Exercise 30 minutes per day\n" +
               "- Eat fruits and vegetables\n" +
               "- Get 7-8 hours of sleep\n" +
               "- Wash hands regularly\n" +
               "- Manage stress with meditation\n" +
               "- Avoid smoking and limit alcohol";
    }

    private void showHistoryScreen() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label titleLabel = new Label("Your Chat History");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Button backButton = new Button("Back to Menu");
        backButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20;");
        backButton.setOnAction(e -> showMainMenu());

        TextArea historyArea = new TextArea();
        historyArea.setEditable(false);
        historyArea.setWrapText(true);

        List<ChatHistory> userHistory = new ArrayList<>();
        for (ChatHistory ch : chatHistories) {
            if (ch.username.equals(currentUser.username)) {
                userHistory.add(ch);
            }
        }

        if (userHistory.isEmpty()) {
            historyArea.setText("No consultation history found.\n\nYour consultations will be saved here automatically.");
        } else {
            StringBuilder history = new StringBuilder();
            for (int i = 0; i < userHistory.size(); i++) {
                ChatHistory ch = userHistory.get(i);
                history.append("===== Consultation #").append(i + 1).append(" =====\n");
                history.append("Date: ").append(ch.timestamp).append("\n");
                history.append("Symptom: ").append(ch.symptom).append("\n");
                history.append("Diagnosis: ").append(ch.diagnosis.substring(0, Math.min(80, ch.diagnosis.length()))).append("...\n");
                history.append("================================\n\n");
            }
            historyArea.setText(history.toString());
        }

        VBox.setVgrow(historyArea, Priority.ALWAYS);
        layout.getChildren().addAll(titleLabel, backButton, historyArea);

        Scene scene = new Scene(layout, 650, 550);
        this.stage.setScene(scene);
        this.stage.setTitle("Chat History");
    }

    private void showProfileScreen() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("My Profile");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox profileBox = new VBox(15);
        profileBox.setPadding(new Insets(25));
        profileBox.setMaxWidth(500);
        profileBox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label nameLabel = new Label("Name: " + currentUser.fullName);
        Label usernameLabel = new Label("Username: " + currentUser.username);
        Label ageLabel = new Label("Age: " + (currentUser.age > 0 ? currentUser.age : "Not set"));
        Label genderLabel = new Label("Gender: " + (currentUser.gender != null ? currentUser.gender : "Not set"));
        Label allergiesLabel = new Label("Allergies: " + (currentUser.allergies.isEmpty() ? "None" : String.join(", ", currentUser.allergies)));

        profileBox.getChildren().addAll(nameLabel, usernameLabel, ageLabel, genderLabel, allergiesLabel);

        Label dataLabel = new Label("All your data is saved in: " + new File(DATA_DIR).getAbsolutePath());
        dataLabel.setFont(Font.font("Arial", 11));
        dataLabel.setTextFill(Color.GRAY);
        dataLabel.setWrapText(true);

        Button backButton = new Button("Back to Menu");
        backButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 12 30;");
        backButton.setOnAction(e -> showMainMenu());

        layout.getChildren().addAll(titleLabel, profileBox, dataLabel, backButton);

        Scene scene = new Scene(layout, 650, 500);
        this.stage.setScene(scene);
        this.stage.setTitle("My Profile");
    }

    private void showEmergencyScreen() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));

        Label titleLabel = new Label("Emergency Information");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.RED);

        TextArea emergencyInfo = new TextArea();
        emergencyInfo.setEditable(false);
        emergencyInfo.setWrapText(true);
        
        String info = "EMERGENCY CONTACTS:\n\n" +
                "Ambulance: 108 (India) / 911 (USA)\n" +
                "Police: 100 (India) / 911 (USA)\n" +
                "Fire: 101 (India) / 911 (USA)\n\n" +
                "WHEN TO SEEK EMERGENCY HELP:\n\n" +
                "- Chest pain or pressure\n" +
                "- Difficulty breathing\n" +
                "- Severe bleeding\n" +
                "- Loss of consciousness\n" +
                "- Severe allergic reaction\n" +
                "- Stroke symptoms\n\n" +
                "Stay calm and call for help immediately!";
        
        emergencyInfo.setText(info);

        Button backButton = new Button("Back to Menu");
        backButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 12 30;");
        backButton.setOnAction(e -> showMainMenu());

        VBox.setVgrow(emergencyInfo, Priority.ALWAYS);
        layout.getChildren().addAll(titleLabel, emergencyInfo, backButton);

        Scene scene = new Scene(layout, 650, 600);
        this.stage.setScene(scene);
        this.stage.setTitle("Emergency Information");
    }

    private void saveChatHistory(String symptom, String diagnosis) {
        ChatHistory history = new ChatHistory(currentUser.username, symptom, diagnosis, "Follow medical advice");
        chatHistories.add(history);
        saveHistory();
    }

    private Button createMenuButton(String text, String color) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        button.setPrefWidth(400);
        button.setPrefHeight(60);
        button.setStyle("-fx-background-color: " + color + "; -