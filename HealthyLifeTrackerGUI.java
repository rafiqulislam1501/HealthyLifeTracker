import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;

public class HealthyLifeTrackerGUI extends JFrame {
    private static final String DATA_DIR = "health_users";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Color COLOR_PRIMARY = new Color(22, 33, 62);
    private static final Color COLOR_SECONDARY = new Color(15, 52, 96);
    private static final Color COLOR_SUCCESS = new Color(42, 157, 143);
    private static final Color COLOR_WARNING = new Color(233, 196, 106);
    private static final Color COLOR_DANGER = new Color(231, 111, 81);
    private static final Color COLOR_BG = new Color(247, 249, 252);
    private static final Color COLOR_PANEL = Color.WHITE;

    private final Map<LocalDate, DailyEntry> records = new TreeMap<>();
    private String currentUser;
    private String dataFilePath;
    private String profileFilePath;
    private UserProfile userProfile = new UserProfile();

    private JTextField nameField;
    private JSpinner ageSpinner;
    private JComboBox<String> genderBox;
    private JTextField baselineHeightField;
    private JTextField baselineWeightField;
    private JSpinner goalWaterSpinner;
    private JSpinner goalCaloriesSpinner;
    private JSpinner goalExerciseSpinner;
    private JCheckBox autoGoalCheck;

    private JSpinner dateSpinner;
    private JTextField waterField;
    private JTextField caloriesField;
    private JTextField exerciseField;
    private JTextField heightField;
    private JTextField weightField;
    private JComboBox<String> exerciseTypeBox;

    private JLabel selectedDateLabel;
    private JLabel todayWaterValue;
    private JLabel todayCaloriesValue;
    private JLabel todayExerciseValue;
    private JLabel todayBmiValue;
    private JLabel saveStatusLabel;

    private JProgressBar waterBar;
    private JProgressBar caloriesBar;
    private JProgressBar exerciseBar;
    private JPanel weeklyChartPanel;
    private JPanel recentActivityPanel;
    private JTextArea recentActivityTextArea;

    private JTable historyTable;
    private DefaultTableModel historyModel;
    private JTextArea summaryArea;
    private JLabel suggestionLabel;
    private JLabel healthScoreLabel;
    private JLabel dashboardDateLabel;

    public HealthyLifeTrackerGUI() {
        applyGlobalStyle();
        initializeUserContext();
        setTitle("Healthy Life Tracker - Daily Edition | User: " + currentUser);
        setSize(1240, 840);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        getContentPane().setBackground(COLOR_BG);

        loadData();

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabs.addTab("Dashboard", createDashboardPanel());
        tabs.addTab("Daily Entry", createDailyEntryPanel());
        tabs.addTab("History", createHistoryPanel());
        tabs.addTab("Summary", createSummaryPanel());
        tabs.addTab("Profile & Goals", createProfilePanel());

        add(tabs, BorderLayout.CENTER);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveData();
            }
        });

        refreshAllViews();
        setVisible(true);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(16, 16));

        panel.add(createHeroPanel("Daily Health Dashboard", "Track one day at a time with overwrite checks, insights, and history."), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.setBackground(COLOR_BG);

        todayWaterValue = new JLabel("-");
        todayCaloriesValue = new JLabel("-");
        todayExerciseValue = new JLabel("-");
        todayBmiValue = new JLabel("-");

        JPanel metricGrid = new JPanel(new GridLayout(2, 2, 14, 14));
        metricGrid.setBackground(COLOR_BG);
        metricGrid.add(createMetricCard("Today's Water", todayWaterValue, "8 glasses/day", COLOR_SUCCESS));
        metricGrid.add(createMetricCard("Today's Calories", todayCaloriesValue, "Target: 2000 kcal", COLOR_WARNING));
        metricGrid.add(createMetricCard("Today's Exercise", todayExerciseValue, "30 minutes/day", COLOR_DANGER));
        metricGrid.add(createMetricCard("BMI Status", todayBmiValue, "Height / weight based", COLOR_PRIMARY));

        JPanel smartPanel = new RoundedPanel(12);
        smartPanel.setLayout(new GridLayout(3, 1, 6, 6));
        smartPanel.setBackground(COLOR_PANEL);
        smartPanel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(225, 232, 242), 1), new EmptyBorder(10, 10, 10, 10)));
        dashboardDateLabel = new JLabel("Date: -");
        dashboardDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dashboardDateLabel.setForeground(COLOR_PRIMARY);
        healthScoreLabel = new JLabel("Health Score: -");
        healthScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        healthScoreLabel.setForeground(COLOR_SECONDARY);
        suggestionLabel = new JLabel("Suggestion: Start logging data to get smart advice.");
        suggestionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        suggestionLabel.setForeground(new Color(72, 90, 114));
        smartPanel.add(dashboardDateLabel);
        smartPanel.add(healthScoreLabel);
        smartPanel.add(suggestionLabel);

        weeklyChartPanel = createWeeklyTrendPanel();
        recentActivityPanel = createRecentActivityPanel();

        JPanel midWrap = new JPanel(new BorderLayout(10, 10));
        midWrap.setBackground(COLOR_BG);
        midWrap.add(metricGrid, BorderLayout.CENTER);
        midWrap.add(smartPanel, BorderLayout.SOUTH);

        center.add(midWrap, BorderLayout.CENTER);
        center.add(weeklyChartPanel, BorderLayout.EAST);
        panel.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 10));
        footer.setBackground(COLOR_BG);

        JPanel progressWrap = new JPanel(new GridLayout(3, 1, 10, 10));
        progressWrap.setBackground(COLOR_BG);
        waterBar = createTargetBar("Water", 8, COLOR_SUCCESS);
        caloriesBar = createTargetBar("Calories", 2000, COLOR_WARNING);
        exerciseBar = createTargetBar("Exercise", 30, COLOR_DANGER);
        progressWrap.add(waterBar);
        progressWrap.add(caloriesBar);
        progressWrap.add(exerciseBar);

        footer.add(progressWrap, BorderLayout.CENTER);
        footer.add(recentActivityPanel, BorderLayout.EAST);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actionRow.setBackground(COLOR_BG);
        JButton refresh = styledButton("Refresh");
        refresh.addActionListener(e -> refreshAllViews());
        JButton prevDay = secondaryButton("Prev Day");
        prevDay.addActionListener(e -> shiftSelectedDate(-1));
        JButton nextDay = secondaryButton("Next Day");
        nextDay.addActionListener(e -> shiftSelectedDate(1));
        JButton save = styledButton("Save All");
        save.addActionListener(e -> {
            saveData();
            showStatus("All data saved.");
        });
        JButton reset = styledButton("Clear Selected Day");
        reset.addActionListener(e -> clearSelectedDay());
        actionRow.add(refresh);
        actionRow.add(prevDay);
        actionRow.add(nextDay);
        actionRow.add(save);
        actionRow.add(reset);
        footer.add(actionRow, BorderLayout.SOUTH);

        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDailyEntryPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(12, 12));
        panel.add(createHeroPanel("Daily Entry", "Step 1: Pick date  Step 2: Click Load Day  Step 3: Enter values  Step 4: Click Save [METRIC]"), BorderLayout.NORTH);

        // Date selection panel
        JPanel datePanel = new RoundedPanel(12);
        datePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 10));
        datePanel.setBackground(new Color(240, 248, 255));
        datePanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 130, 180), 2),
                new EmptyBorder(10, 14, 10, 14)));
        
        JLabel dateLabel = new JLabel("SELECT DATE:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dateLabel.setForeground(new Color(30, 80, 140));
        datePanel.add(dateLabel);
        
        dateSpinner = new JSpinner(new SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dateSpinner.setPreferredSize(new Dimension(140, 32));
        dateSpinner.addChangeListener(e -> refreshAllViews());
        datePanel.add(dateSpinner);
        
        selectedDateLabel = new JLabel();
        selectedDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        selectedDateLabel.setForeground(new Color(200, 50, 50));
        datePanel.add(selectedDateLabel);
        
        JButton refreshBtn = styledButton("Refresh Data");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.addActionListener(e -> refreshAllViews());
        datePanel.add(refreshBtn);
        
        JButton loadBtn = new JButton("Load Day");
        loadBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        loadBtn.setBackground(new Color(144, 238, 144));
        loadBtn.setForeground(Color.BLACK);
        loadBtn.setFocusPainted(false);
        loadBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        loadBtn.addActionListener(e -> loadSelectedDayIntoFields());
        datePanel.add(loadBtn);
        
        panel.add(datePanel, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 12, 12));
        form.setBackground(COLOR_BG);
        form.setBorder(new EmptyBorder(10, 10, 10, 10));

        form.add(createEntryCard("WATER INTAKE", createWaterEntryPanel()));
        form.add(createEntryCard("CALORIES", createCaloriesEntryPanel()));
        form.add(createEntryCard("EXERCISE", createExerciseEntryPanel()));
        form.add(createEntryCard("BMI", createBmiEntryPanel()));

        panel.add(form, BorderLayout.CENTER);

        saveStatusLabel = new JLabel("Ready. Select date above and click 'Load Day' to start");
        saveStatusLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        saveStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        saveStatusLabel.setForeground(new Color(50, 100, 150));
        panel.add(saveStatusLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createWaterEntryPanel() {
        JPanel panel = formPanel();
        waterField = new JTextField(10);
        JLabel label = new JLabel("Water (Number of Glasses)");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(label);
        JLabel example = new JLabel("Example: 8 means 8 glasses of water today");
        example.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        example.setForeground(new Color(100, 100, 100));
        panel.add(example);
        waterField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        waterField.setPreferredSize(new Dimension(120, 35));
        panel.add(waterField);
        JLabel goal = new JLabel("Your goal: " + userProfile.goalWater + " glasses/day (Range: 0-20)");
        goal.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        goal.setForeground(new Color(100, 150, 100));
        panel.add(goal);

        JButton save = styledButton("Save Water");
        save.setFont(new Font("Segoe UI", Font.BOLD, 12));
        save.addActionListener(e -> saveWater());
        JButton load = secondaryButton("Load");
        load.setFont(new Font("Segoe UI", Font.BOLD, 12));
        load.addActionListener(e -> loadSelectedDayIntoFields());
        panel.add(buttonRow(save, load));
        return panel;
    }

    private JPanel createCaloriesEntryPanel() {
        JPanel panel = formPanel();
        caloriesField = new JTextField(10);
        JLabel label = new JLabel("Calories (Total Eaten Today)");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(label);
        JLabel example = new JLabel("Example: 2000 means 2000 calories total");
        example.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        example.setForeground(new Color(100, 100, 100));
        panel.add(example);
        caloriesField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        caloriesField.setPreferredSize(new Dimension(120, 35));
        panel.add(caloriesField);
        JLabel goal = new JLabel("Your goal: " + userProfile.goalCalories + " kcal/day (Range: 0-5000)");
        goal.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        goal.setForeground(new Color(150, 120, 100));
        panel.add(goal);

        JButton save = styledButton("Save Calories");
        save.setFont(new Font("Segoe UI", Font.BOLD, 12));
        save.addActionListener(e -> saveCalories());
        JButton load = secondaryButton("Load");
        load.setFont(new Font("Segoe UI", Font.BOLD, 12));
        load.addActionListener(e -> loadSelectedDayIntoFields());
        panel.add(buttonRow(save, load));
        return panel;
    }

    private JPanel createExerciseEntryPanel() {
        JPanel panel = formPanel();
        exerciseField = new JTextField(10);
        JLabel label = new JLabel("Exercise (Minutes)");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(label);
        JLabel example = new JLabel("Example: 30 means 30 minutes exercise");
        example.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        example.setForeground(new Color(100, 100, 100));
        panel.add(example);
        exerciseField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        exerciseField.setPreferredSize(new Dimension(120, 35));
        panel.add(exerciseField);
        JLabel goal = new JLabel("Your goal: " + userProfile.goalExercise + " min/day (Range: 0-300)");
        goal.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        goal.setForeground(new Color(100, 120, 150));
        panel.add(goal);
        
        exerciseTypeBox = new JComboBox<>(new String[]{"Running", "Walking", "Cycling", "Gym", "Yoga", "Swimming", "Sports", "Other"});
        JLabel typeLabel = new JLabel("What type?");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(typeLabel);
        exerciseTypeBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        exerciseTypeBox.setPreferredSize(new Dimension(130, 30));
        panel.add(exerciseTypeBox);

        JButton save = styledButton("Save Exercise");
        save.setFont(new Font("Segoe UI", Font.BOLD, 12));
        save.addActionListener(e -> saveExercise());
        JButton load = secondaryButton("Load");
        load.setFont(new Font("Segoe UI", Font.BOLD, 12));
        load.addActionListener(e -> loadSelectedDayIntoFields());
        panel.add(buttonRow(save, load));
        return panel;
    }

    private JPanel createBmiEntryPanel() {
        JPanel panel = formPanel();
        heightField = new JTextField(10);
        weightField = new JTextField(10);
        JLabel label = new JLabel("Height & Weight BMI Calculator");
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(label);
        
        JLabel heightLabel = new JLabel("Height (meters or cm):");
        heightLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(heightLabel);
        heightField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        heightField.setPreferredSize(new Dimension(150, 40));
        panel.add(heightField);
        
        JLabel weightLabel = new JLabel("Weight (kg):");
        weightLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(weightLabel);
        weightField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        weightField.setPreferredSize(new Dimension(150, 40));
        panel.add(weightField);
        
        JLabel hint = new JLabel("ℹ️ Healthy BMI: 18.5-25 | System auto-calculates from height & weight");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hint.setForeground(new Color(150, 100, 100));
        panel.add(hint);

        JButton calc = styledButton("Calculate & Save BMI");
        calc.setFont(new Font("Segoe UI", Font.BOLD, 13));
        calc.addActionListener(e -> saveBmi());
        JButton load = secondaryButton("Load Day");
        load.setFont(new Font("Segoe UI", Font.BOLD, 13));
        load.addActionListener(e -> loadSelectedDayIntoFields());
        panel.add(buttonRow(calc, load));
        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(16, 16));
        panel.add(createHeroPanel("History", "View all dates, edit a day, or delete an incorrect record."), BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"Date", "Water", "Calories", "Exercise", "Type", "BMI"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(24);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setAutoCreateRowSorter(true);
        JScrollPane tableScroll = new JScrollPane(historyTable);
        panel.add(tableScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.setBackground(COLOR_BG);
        JButton refresh = styledButton("Refresh Table");
        refresh.addActionListener(e -> refreshHistoryTable());
        JButton edit = secondaryButton("Edit Selected Day");
        edit.addActionListener(e -> editSelectedHistoryRow());
        JButton delete = dangerButton("Delete Selected Day");
        delete.addActionListener(e -> deleteSelectedHistoryRow());
        actions.add(refresh);
        actions.add(edit);
        actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(16, 16));
        panel.add(createHeroPanel("Summary", "Daily, weekly, monthly, and all-time insights for the selected date."), BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(2, 2, 14, 14));
        stats.setBackground(COLOR_BG);

        stats.add(metricBox("Logged Days", () -> String.valueOf(getLoggedDaysCount()), COLOR_PRIMARY));
        stats.add(metricBox("Water Avg", () -> String.format("%.1f glasses/day", getAverageWaterPerLoggedDay()), COLOR_SUCCESS));
        stats.add(metricBox("Calories Avg", () -> String.format("%.0f kcal/day", getAverageCaloriesPerLoggedDay()), COLOR_WARNING));
        stats.add(metricBox("Exercise Avg", () -> String.format("%.1f min/day", getAverageExercisePerLoggedDay()), COLOR_DANGER));

        panel.add(stats, BorderLayout.NORTH);

        summaryArea = new JTextArea();
        summaryArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.setBackground(COLOR_BG);
        JButton refresh = styledButton("Refresh Summary");
        refresh.addActionListener(e -> refreshAllViews());
        JButton export = secondaryButton("Export Report");
        export.addActionListener(e -> exportReport());
        buttons.add(refresh);
        buttons.add(export);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(16, 16));
        panel.add(createHeroPanel("Profile & Goals", "Personalized settings drive smarter recommendations and alerts."), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 1, 12, 12));
        form.setBackground(COLOR_BG);

        JPanel profileCard = new RoundedPanel(12);
        profileCard.setLayout(new GridLayout(3, 2, 10, 10));
        profileCard.setBackground(COLOR_PANEL);
        profileCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(225, 232, 242), 1), new EmptyBorder(12, 12, 12, 12)));

        nameField = new JTextField(userProfile.name == null ? "" : userProfile.name, 15);
        ageSpinner = new JSpinner(new SpinnerNumberModel(Math.max(1, userProfile.age), 1, 120, 1));
        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        if (userProfile.gender != null) {
            genderBox.setSelectedItem(userProfile.gender);
        }
        baselineHeightField = new JTextField(userProfile.baselineHeight <= 0 ? "" : String.valueOf(userProfile.baselineHeight), 15);
        baselineWeightField = new JTextField(userProfile.baselineWeight <= 0 ? "" : String.valueOf(userProfile.baselineWeight), 15);

        profileCard.add(labeledRow("Name", nameField));
        profileCard.add(labeledRow("Age", ageSpinner));
        profileCard.add(labeledRow("Gender", genderBox));
        profileCard.add(labeledRow("Baseline Height (m)", baselineHeightField));
        profileCard.add(labeledRow("Baseline Weight (kg)", baselineWeightField));
        profileCard.add(new JLabel(""));

        JPanel goalsCard = new RoundedPanel(12);
        goalsCard.setLayout(new GridLayout(4, 2, 10, 10));
        goalsCard.setBackground(COLOR_PANEL);
        goalsCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(225, 232, 242), 1), new EmptyBorder(12, 12, 12, 12)));

        goalWaterSpinner = new JSpinner(new SpinnerNumberModel(Math.max(1, userProfile.goalWater), 1, 20, 1));
        goalCaloriesSpinner = new JSpinner(new SpinnerNumberModel(Math.max(500, userProfile.goalCalories), 500, 6000, 50));
        goalExerciseSpinner = new JSpinner(new SpinnerNumberModel(Math.max(5, userProfile.goalExercise), 5, 300, 5));
        autoGoalCheck = new JCheckBox("Auto-adjust goals from past data", userProfile.autoGoal);
        autoGoalCheck.setBackground(COLOR_PANEL);

        goalsCard.add(labeledRow("Water Goal (glasses/day)", goalWaterSpinner));
        goalsCard.add(labeledRow("Calories Goal (kcal/day)", goalCaloriesSpinner));
        goalsCard.add(labeledRow("Exercise Goal (min/day)", goalExerciseSpinner));
        goalsCard.add(autoGoalCheck);
        goalsCard.add(new JLabel(""));
        goalsCard.add(new JLabel(""));
        goalsCard.add(new JLabel(""));
        goalsCard.add(new JLabel(""));

        form.add(profileCard);
        form.add(goalsCard);
        panel.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.setBackground(COLOR_BG);
        JButton saveProfile = styledButton("Save Profile & Goals");
        saveProfile.addActionListener(e -> saveProfileFromForm());
        JButton applyAuto = secondaryButton("Apply Auto Goals Now");
        applyAuto.addActionListener(e -> {
            applyAutoGoals();
            goalWaterSpinner.setValue(userProfile.goalWater);
            goalCaloriesSpinner.setValue(userProfile.goalCalories);
            goalExerciseSpinner.setValue(userProfile.goalExercise);
            saveProfileFromForm();
        });
        actions.add(saveProfile);
        actions.add(applyAuto);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void initializeUserContext() {
        String input = JOptionPane.showInputDialog(null,
                "Enter username to continue:",
                "Healthy Life Tracker Login",
                JOptionPane.QUESTION_MESSAGE);

        if (input == null || input.trim().isEmpty()) {
            input = "default_user";
        }

        currentUser = sanitizeUserName(input.trim());
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        dataFilePath = DATA_DIR + File.separator + currentUser + "_data.jsonl";
        profileFilePath = DATA_DIR + File.separator + currentUser + "_profile.cfg";
        loadProfileData();
    }

    private String sanitizeUserName(String input) {
        return input.replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase(Locale.ROOT);
    }

    private void saveProfileFromForm() {
        userProfile.name = nameField.getText().trim();
        userProfile.age = (Integer) ageSpinner.getValue();
        userProfile.gender = (String) genderBox.getSelectedItem();
        userProfile.baselineHeight = parseDoubleSafe(baselineHeightField.getText());
        userProfile.baselineWeight = parseDoubleSafe(baselineWeightField.getText());
        userProfile.goalWater = (Integer) goalWaterSpinner.getValue();
        userProfile.goalCalories = (Integer) goalCaloriesSpinner.getValue();
        userProfile.goalExercise = (Integer) goalExerciseSpinner.getValue();
        userProfile.autoGoal = autoGoalCheck.isSelected();

        if (userProfile.autoGoal) {
            int recommendedCalories = recommendedCaloriesFromProfile();
            if (recommendedCalories > 0) {
                userProfile.goalCalories = recommendedCalories;
                goalCaloriesSpinner.setValue(recommendedCalories);
            }
        }

        saveProfileData();
        showStatus("Profile and goals saved for user: " + currentUser);
        refreshAllViews();
    }

    private void applyAutoGoals() {
        int averageWater = (int) Math.round(getAverageWaterPerLoggedDay());
        int averageCalories = (int) Math.round(getAverageCaloriesPerLoggedDay());
        int averageExercise = (int) Math.round(getAverageExercisePerLoggedDay());

        if (averageWater > 0) {
            userProfile.goalWater = Math.max(8, Math.min(12, averageWater + 1));
        }
        if (averageCalories > 0) {
            userProfile.goalCalories = Math.max(1500, Math.min(3000, averageCalories));
        }
        if (averageExercise > 0) {
            userProfile.goalExercise = Math.max(30, Math.min(90, averageExercise + 5));
        }
    }

    private void loadProfileData() {
        File file = new File(profileFilePath);
        if (!file.exists()) {
            userProfile = UserProfile.defaultProfile();
            return;
        }

        Properties props = new Properties();
        try (FileReader reader = new FileReader(file)) {
            props.load(reader);
            userProfile.name = props.getProperty("name", "");
            userProfile.age = Integer.parseInt(props.getProperty("age", "18"));
            userProfile.gender = props.getProperty("gender", "Other");
            userProfile.baselineHeight = Double.parseDouble(props.getProperty("baselineHeight", "0"));
            userProfile.baselineWeight = Double.parseDouble(props.getProperty("baselineWeight", "0"));
            userProfile.goalWater = Integer.parseInt(props.getProperty("goalWater", "8"));
            userProfile.goalCalories = Integer.parseInt(props.getProperty("goalCalories", "2000"));
            userProfile.goalExercise = Integer.parseInt(props.getProperty("goalExercise", "30"));
            userProfile.autoGoal = Boolean.parseBoolean(props.getProperty("autoGoal", "false"));
        } catch (Exception e) {
            userProfile = UserProfile.defaultProfile();
        }
    }

    private void saveProfileData() {
        Properties props = new Properties();
        props.setProperty("name", userProfile.name == null ? "" : userProfile.name);
        props.setProperty("age", String.valueOf(userProfile.age));
        props.setProperty("gender", userProfile.gender == null ? "Other" : userProfile.gender);
        props.setProperty("baselineHeight", String.valueOf(userProfile.baselineHeight));
        props.setProperty("baselineWeight", String.valueOf(userProfile.baselineWeight));
        props.setProperty("goalWater", String.valueOf(userProfile.goalWater));
        props.setProperty("goalCalories", String.valueOf(userProfile.goalCalories));
        props.setProperty("goalExercise", String.valueOf(userProfile.goalExercise));
        props.setProperty("autoGoal", String.valueOf(userProfile.autoGoal));

        try (FileWriter writer = new FileWriter(profileFilePath)) {
            props.store(writer, "Healthy Life Tracker Profile");
        } catch (IOException ignored) {
        }
    }

    private double parseDoubleSafe(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private JPanel createHeroPanel(String title, String subtitle) {
        JPanel panel = new RoundedPanel(16);
        panel.setLayout(new BorderLayout(6, 4));
        panel.setBackground(COLOR_SECONDARY);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        JLabel sub = new JLabel(subtitle);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(225, 232, 243));
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(sub, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMetricCard(String title, JLabel value, String target, Color accent) {
        JPanel card = new RoundedPanel(14);
        card.setLayout(new BorderLayout(8, 8));
        card.setBackground(COLOR_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(accent, 2), new EmptyBorder(14, 14, 14, 14)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(COLOR_PRIMARY);
        JLabel targetLabel = new JLabel(target);
        targetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        targetLabel.setForeground(new Color(110, 110, 110));
        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(targetLabel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createEntryCard(String title, JPanel body) {
        JPanel outer = new RoundedPanel(12);
        outer.setLayout(new BorderLayout());
        outer.setBackground(COLOR_BG);
        outer.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(228, 232, 240), 1), new EmptyBorder(0, 0, 0, 0)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        heading.setBorder(new EmptyBorder(6, 10, 6, 10));
        heading.setForeground(COLOR_PRIMARY);
        outer.add(heading, BorderLayout.NORTH);
        outer.add(body, BorderLayout.CENTER);
        return outer;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        return panel;
    }

    private JPanel labeledRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(8, 8));
        row.setBackground(COLOR_PANEL);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(72, 90, 114));

        if (field instanceof JTextField) {
            JTextField tf = (JTextField) field;
            tf.setPreferredSize(new Dimension(120, 34));
            tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            tf.setBorder(new CompoundBorder(new LineBorder(new Color(202, 210, 224), 1), new EmptyBorder(6, 8, 6, 8)));
            tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        if (field instanceof JComboBox) {
            field.setPreferredSize(new Dimension(120, 34));
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(lbl, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JPanel buttonRow(JButton primary, JButton secondary) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        row.setBackground(COLOR_PANEL);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(primary);
        row.add(secondary);
        return row;
    }

    private JProgressBar createTargetBar(String name, int target, Color color) {
        JProgressBar bar = new JProgressBar(0, target);
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(Color.WHITE);
        bar.setBorder(new TitledBorder(name + " target: " + target));
        return bar;
    }

    private JPanel basePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        return panel;
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(COLOR_SECONDARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        installHover(button, new Color(26, 73, 128), COLOR_SECONDARY);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(new Color(236, 240, 244));
        button.setForeground(COLOR_PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        installHover(button, new Color(222, 230, 240), new Color(236, 240, 244));
        return button;
    }

    private JButton dangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(COLOR_DANGER);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        installHover(button, new Color(205, 76, 56), COLOR_DANGER);
        return button;
    }

    private JPanel metricBox(String title, Supplier<String> supplier, Color accent) {
        JPanel box = new RoundedPanel(12);
        box.setLayout(new BorderLayout(4, 4));
        box.setBackground(COLOR_PANEL);
        box.setBorder(BorderFactory.createCompoundBorder(new LineBorder(accent, 2), new EmptyBorder(12, 12, 12, 12)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(accent);
        JLabel value = new JLabel(supplier.get());
        value.setFont(new Font("Segoe UI", Font.BOLD, 18));
        value.setForeground(COLOR_PRIMARY);
        box.add(heading, BorderLayout.NORTH);
        box.add(value, BorderLayout.CENTER);
        return box;
    }

    private JPanel createWeeklyTrendPanel() {
        JPanel panel = new RoundedPanel(12);
        panel.setLayout(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(330, 0));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(225, 230, 238), 1),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel title = new JLabel("Weekly Trend");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(COLOR_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(3, 1, 8, 8));
        charts.setBackground(COLOR_PANEL);
        charts.add(createMiniSparkBar("Water", getRecentValues(7, Metric.WATER), COLOR_SUCCESS));
        charts.add(createMiniSparkBar("Calories", getRecentValues(7, Metric.CALORIES), COLOR_WARNING));
        charts.add(createMiniSparkBar("Exercise", getRecentValues(7, Metric.EXERCISE), COLOR_DANGER));
        panel.add(charts, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRecentActivityPanel() {
        JPanel panel = new RoundedPanel(12);
        panel.setLayout(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(290, 0));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(225, 230, 238), 1),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel title = new JLabel("Recent Activity");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(COLOR_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        recentActivityTextArea = new JTextArea(buildRecentActivityText());
        recentActivityTextArea.setEditable(false);
        recentActivityTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        recentActivityTextArea.setLineWrap(true);
        recentActivityTextArea.setWrapStyleWord(true);
        recentActivityTextArea.setBackground(COLOR_PANEL);
        JScrollPane scrollPane = new JScrollPane(recentActivityTextArea);
        scrollPane.setBorder(new LineBorder(new Color(225, 232, 242), 1));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMiniSparkBar(String label, java.util.List<Integer> values, Color color) {
        JPanel wrap = new JPanel(new BorderLayout(4, 4));
        wrap.setBackground(COLOR_PANEL);

        JLabel top = new JLabel(label);
        top.setFont(new Font("Segoe UI", Font.BOLD, 11));
        top.setForeground(color);

        int max = 1;
        for (int value : values) {
            if (value > max) max = value;
        }

        JPanel bars = new JPanel(new GridLayout(1, values.size(), 2, 2));
        bars.setBackground(COLOR_PANEL);
        for (int value : values) {
            JProgressBar bar = new JProgressBar(0, max);
            bar.setValue(Math.max(0, value));
            bar.setStringPainted(true);
            bar.setString(value > 0 ? String.valueOf(value) : "-");
            bar.setForeground(color);
            bar.setBackground(new Color(240, 242, 246));
            bar.setBorder(null);
            bars.add(bar);
        }

        wrap.add(top, BorderLayout.NORTH);
        wrap.add(bars, BorderLayout.CENTER);
        return wrap;
    }

    private String buildRecentActivityText() {
        StringBuilder builder = new StringBuilder();
        int shown = 0;
        java.util.List<LocalDate> dates = new ArrayList<>(records.keySet());
        Collections.reverse(dates);
        for (LocalDate date : dates) {
            DailyEntry entry = records.get(date);
            builder.append(DATE_FORMAT.format(date)).append('\n');
            builder.append("W:").append(entry.water == null ? "-" : entry.water).append(" C:").append(entry.calories == null ? "-" : entry.calories)
                    .append(" E:").append(entry.exercise == null ? "-" : entry.exercise).append('\n');
            if (++shown >= 5) break;
        }
        if (shown == 0) {
            builder.append("No entries yet.\nUse Daily Entry to start logging.");
        }
        return builder.toString();
    }

    private enum Metric { WATER, CALORIES, EXERCISE }

    private java.util.List<Integer> getRecentValues(int count, Metric metric) {
        java.util.List<Integer> values = new ArrayList<>();
        java.util.List<LocalDate> dates = new ArrayList<>(records.keySet());
        Collections.sort(dates);
        int start = Math.max(0, dates.size() - count);
        for (int i = start; i < dates.size(); i++) {
            DailyEntry entry = records.get(dates.get(i));
            int value = 0;
            if (metric == Metric.WATER && entry.water != null) value = entry.water;
            if (metric == Metric.CALORIES && entry.calories != null) value = entry.calories;
            if (metric == Metric.EXERCISE && entry.exercise != null) value = entry.exercise;
            values.add(value);
        }
        while (values.size() < count) values.add(0);
        return values;
    }

    private void loadSelectedDayIntoFields() {
        LocalDate date = selectedDate();
        DailyEntry entry = records.get(date);

        if (entry == null) {
            resetFieldValues();
            if (exerciseTypeBox != null) {
                exerciseTypeBox.setSelectedIndex(0);
            }
            showStatus("No entry exists for " + DATE_FORMAT.format(date) + ". Enter values and save.");
            return;
        }

        waterField.setText(entry.water == null ? "" : entry.water.toString());
        caloriesField.setText(entry.calories == null ? "" : entry.calories.toString());
        exerciseField.setText(entry.exercise == null ? "" : entry.exercise.toString());
        if (entry.exerciseType != null) {
            exerciseTypeBox.setSelectedItem(entry.exerciseType);
        }
        if (entry.bmi != null) {
            weightField.setText(String.format("%.2f", entry.bmi));
        }

        showStatus("Loaded " + DATE_FORMAT.format(date) + " for editing.");
    }

    private void saveWater() {
        Integer value = parseIntegerField(waterField, 0, 20, "Water must be between 0 and 20 glasses.");
        if (value == null) return;
        saveMetricWithOverwriteCheck(selectedDate(), "Water", () -> {
            DailyEntry entry = getOrCreateEntry(selectedDate());
            entry.water = value;
        });
    }

    private void saveCalories() {
        Integer value = parseIntegerField(caloriesField, 0, 5000, "Calories must be between 0 and 5000.");
        if (value == null) return;
        saveMetricWithOverwriteCheck(selectedDate(), "Calories", () -> {
            DailyEntry entry = getOrCreateEntry(selectedDate());
            entry.calories = value;
        });
    }

    private void saveExercise() {
        Integer value = parseIntegerField(exerciseField, 0, 300, "Exercise must be between 0 and 300 minutes.");
        if (value == null) return;
        String type = (String) exerciseTypeBox.getSelectedItem();
        saveMetricWithOverwriteCheck(selectedDate(), "Exercise", () -> {
            DailyEntry entry = getOrCreateEntry(selectedDate());
            entry.exercise = value;
            entry.exerciseType = type;
        });
    }

    private void saveBmi() {
        try {
            double height = Double.parseDouble(heightField.getText().trim());
            double weight = Double.parseDouble(weightField.getText().trim());

            if (height > 3.0) {
                height = height / 100.0;
            }
            if (height < 0.5 || height > 2.5) {
                JOptionPane.showMessageDialog(this, "Height must be between 0.5m and 2.5m.");
                return;
            }
            if (weight < 10 || weight > 400) {
                JOptionPane.showMessageDialog(this, "Weight must be between 10kg and 400kg.");
                return;
            }

            double bmi = weight / (height * height);
            DailyEntry entry = getOrCreateEntry(selectedDate());
            if (entry.bmi != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "BMI already exists for this date. Overwrite it?",
                        "Confirm Overwrite", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
            }

            entry.bmi = bmi;
            showStatus("BMI saved for " + DATE_FORMAT.format(selectedDate()) + ".");
            checkRiskAlerts(selectedDate());
            persistAndReload();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid height and weight.");
        }
    }

    private void saveMetricWithOverwriteCheck(LocalDate date, String metricName, Runnable updater) {
        DailyEntry entry = getOrCreateEntry(date);
        boolean exists = switch (metricName) {
            case "Water" -> entry.water != null;
            case "Calories" -> entry.calories != null;
            case "Exercise" -> entry.exercise != null;
            default -> false;
        };

        if (exists) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    metricName + " already exists for this date. Overwrite it?",
                    "Confirm Overwrite", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        updater.run();
        showStatus(metricName + " saved for " + DATE_FORMAT.format(date) + ".");
        checkRiskAlerts(date);
        persistAndReload();
    }

    private void editSelectedHistoryRow() {
        int row = historyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }

        int modelRow = historyTable.convertRowIndexToModel(row);
        LocalDate date = LocalDate.parse((String) historyModel.getValueAt(modelRow, 0), DATE_FORMAT);
        setSelectedDate(date);
        loadSelectedDayIntoFields();
    }

    private void deleteSelectedHistoryRow() {
        int row = historyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }

        int modelRow = historyTable.convertRowIndexToModel(row);
        LocalDate date = LocalDate.parse((String) historyModel.getValueAt(modelRow, 0), DATE_FORMAT);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete all data for " + DATE_FORMAT.format(date) + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            records.remove(date);
            persistAndReload();
            showStatus("Deleted record for " + DATE_FORMAT.format(date) + ".");
        }
    }

    private void clearSelectedDay() {
        LocalDate date = selectedDate();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear all metrics for " + DATE_FORMAT.format(date) + "?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            records.remove(date);
            resetFieldValues();
            persistAndReload();
            showStatus("Cleared data for " + DATE_FORMAT.format(date) + ".");
        }
    }

    private void exportReport() {
        StringBuilder report = new StringBuilder();
        report.append("HEALTHY LIFE TRACKER - DAILY REPORT\n");
        report.append("===================================\n");
        report.append("User: ").append(currentUser).append("\n");
        report.append("Selected date: ").append(DATE_FORMAT.format(selectedDate())).append("\n\n");
        report.append(buildSummaryText());

        JTextArea area = new JTextArea(report.toString());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(640, 420));

        File dirFile = new File(DATA_DIR);
        if (!dirFile.exists()) {
            dirFile.mkdirs();
        }
        
        String reportPath = DATA_DIR + File.separator + currentUser + "_report_" +
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        try (FileWriter writer = new FileWriter(reportPath)) {
            writer.write(report.toString());
            writer.flush();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to save report file: " + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, scroll, "Export Report", JOptionPane.INFORMATION_MESSAGE);
        File savedFile = new File(reportPath);
        JOptionPane.showMessageDialog(this, "Report saved to:\n" + savedFile.getAbsolutePath() + "\nFile size: " + savedFile.length() + " bytes", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshAllViews() {
        if (userProfile.autoGoal) {
            applyAutoGoals();
        }
        if (dateSpinner != null && selectedDateLabel != null) {
            selectedDateLabel.setText("Editing: " + DATE_FORMAT.format(selectedDate()));
        }
        refreshDashboardValues();
        updateBars();
        if (summaryArea != null) {
            summaryArea.setText(buildSummaryText());
        }
        refreshHistoryTable();
        if (recentActivityTextArea != null) {
            recentActivityTextArea.setText(buildRecentActivityText());
        }
        if (dashboardDateLabel != null) {
            dashboardDateLabel.setText("Date: " + DATE_FORMAT.format(selectedDate()));
        }
        DailyEntry today = records.get(selectedDate());
        if (healthScoreLabel != null) {
            int score = computeHealthScore(today);
            healthScoreLabel.setText("Health Score: " + score + "/100 (" + scoreBand(score) + ")");
        }
        if (suggestionLabel != null) {
            suggestionLabel.setText("Suggestion: " + buildSmartSuggestion(today));
        }
    }

    private String buildSummaryText() {
        LocalDate date = selectedDate();
        LocalDate weekStart = date.with(java.time.DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        LocalDate monthStart = date.withDayOfMonth(1);
        LocalDate monthEnd = date.withDayOfMonth(date.lengthOfMonth());

        Metrics weekly = computeMetrics(weekStart, weekEnd);
        Metrics monthly = computeMetrics(monthStart, monthEnd);
        Metrics allTime = computeMetrics(records.isEmpty() ? date : records.keySet().iterator().next(),
                records.isEmpty() ? date : records.keySet().stream().reduce((a, b) -> b).orElse(date));

        StringBuilder sb = new StringBuilder();
        sb.append("Selected date: ").append(DATE_FORMAT.format(date)).append("\n");
        sb.append("Week range: ").append(DATE_FORMAT.format(weekStart)).append(" to ").append(DATE_FORMAT.format(weekEnd)).append("\n");
        sb.append("Month range: ").append(DATE_FORMAT.format(monthStart)).append(" to ").append(DATE_FORMAT.format(monthEnd)).append("\n\n");

        DailyEntry selected = records.get(date);
        sb.append("TODAY\n");
        sb.append("- Water: ").append(selected != null && selected.water != null ? selected.water + " glasses" : "Not logged").append("\n");
        sb.append("- Calories: ").append(selected != null && selected.calories != null ? selected.calories + " kcal" : "Not logged").append("\n");
        sb.append("- Exercise: ").append(selected != null && selected.exercise != null ? selected.exercise + " min" : "Not logged").append("\n");
        sb.append("- BMI: ").append(selected != null && selected.bmi != null ? String.format("%.2f", selected.bmi) : "Not calculated").append("\n\n");

        sb.append("THIS WEEK\n");
        sb.append("- Days logged: ").append(weekly.daysLogged).append("\n");
        sb.append("- Water total: ").append(weekly.water).append(" glasses | Avg/day: ").append(String.format("%.1f", weekly.avgWater())).append("\n");
        sb.append("- Calories total: ").append(weekly.calories).append(" kcal | Avg/day: ").append(String.format("%.0f", weekly.avgCalories())).append("\n");
        sb.append("- Exercise total: ").append(weekly.exercise).append(" min | Avg/day: ").append(String.format("%.1f", weekly.avgExercise())).append("\n\n");

        sb.append("THIS MONTH\n");
        sb.append("- Days logged: ").append(monthly.daysLogged).append("\n");
        sb.append("- Water total: ").append(monthly.water).append(" glasses\n");
        sb.append("- Calories total: ").append(monthly.calories).append(" kcal\n");
        sb.append("- Exercise total: ").append(monthly.exercise).append(" min\n\n");

        sb.append("ALL TIME\n");
        sb.append("- Total days logged: ").append(allTime.daysLogged).append("\n");
        sb.append("- Total water: ").append(allTime.water).append(" glasses\n");
        sb.append("- Total calories: ").append(allTime.calories).append(" kcal\n");
        sb.append("- Total exercise: ").append(allTime.exercise).append(" min\n");
        sb.append("- BMI entries: ").append(allTime.bmiEntries).append("\n");

        DailyEntry selectedEntry = records.get(date);
        int score = computeHealthScore(selectedEntry);
        sb.append("\nSMART ANALYSIS\n");
        sb.append("- Health score: ").append(score).append("/100 (").append(scoreBand(score)).append(")\n");
        sb.append("- Suggestion: ").append(buildSmartSuggestion(selectedEntry)).append("\n");
        sb.append("- Trend prediction: ").append(buildTrendPrediction()).append("\n");

        sb.append("\nGOALS\n");
        sb.append("- Water goal: ").append(userProfile.goalWater).append(" glasses/day\n");
        sb.append("- Calories goal: ").append(userProfile.goalCalories).append(" kcal/day\n");
        sb.append("- Exercise goal: ").append(userProfile.goalExercise).append(" min/day\n");

        return sb.toString();
    }

    private int computeHealthScore(DailyEntry entry) {
        if (entry == null) return 0;

        int score = 0;

        if (entry.water != null) {
            int waterScore = Math.min(25, (int) ((entry.water / (double) Math.max(1, userProfile.goalWater)) * 25));
            score += Math.max(0, waterScore);
        }

        if (entry.calories != null) {
            int delta = Math.abs(entry.calories - userProfile.goalCalories);
            int calScore = Math.max(0, 25 - (delta / 80));
            score += Math.min(25, calScore);
        }

        if (entry.exercise != null) {
            int exScore = Math.min(25, (int) ((entry.exercise / (double) Math.max(1, userProfile.goalExercise)) * 25));
            score += Math.max(0, exScore);
        }

        if (entry.bmi != null) {
            if (entry.bmi >= 18.5 && entry.bmi < 25.0) score += 25;
            else if (entry.bmi >= 17.0 && entry.bmi < 30.0) score += 18;
            else score += 10;
        }

        return Math.max(0, Math.min(100, score));
    }

    private String scoreBand(int score) {
        if (score >= 85) return "Excellent";
        if (score >= 70) return "Good";
        if (score >= 50) return "Average";
        return "Needs Improvement";
    }

    private String buildSmartSuggestion(DailyEntry entry) {
        if (entry == null) return "Log your day to receive personalized advice.";

        java.util.List<String> tips = new ArrayList<>();
        
        // BMI-related suggestions
        if (entry.bmi != null) {
            if (entry.bmi > 27) {
                tips.add("⚠️ High BMI (" + String.format("%.1f", entry.bmi) + "): aim for 40+ min daily exercise.");
            } else if (entry.bmi > 25) {
                tips.add("💪 BMI is overweight (" + String.format("%.1f", entry.bmi) + "): add 30+ min walking daily.");
            } else if (entry.bmi < 18.5) {
                tips.add("🥗 Low BMI (" + String.format("%.1f", entry.bmi) + "): increase nutrient-rich meals.");
            }
        }
        
        // Water suggestions
        if (entry.water == null || entry.water < userProfile.goalWater) {
            int needed = (entry.water == null ? userProfile.goalWater : userProfile.goalWater - entry.water);
            tips.add("💧 Increase water to " + needed + " more glasses for your goal of " + userProfile.goalWater + ".");
        }
        
        // Exercise suggestions
        if (entry.exercise == null || entry.exercise < userProfile.goalExercise) {
            int gap = (entry.exercise == null ? userProfile.goalExercise : userProfile.goalExercise - entry.exercise);
            String type = userProfile.baselineHeight > 0 && entry.bmi != null && entry.bmi > 25 ? "brisk walking" : "light exercise";
            tips.add("🏃 Add " + gap + " more minutes of " + type + " to reach your goal.");
        }
        
        // Calorie suggestions
        if (entry.calories != null) {
            if (entry.calories > userProfile.goalCalories + 600) {
                tips.add("🍽️ High intake (" + entry.calories + " kcal): balance with lighter meals tomorrow.");
            } else if (entry.calories < userProfile.goalCalories - 300) {
                tips.add("🥘 Low intake (" + entry.calories + " kcal): ensure you're eating enough nutrients.");
            }
        }
        
        if (tips.isEmpty()) {
            return "✨ Great job! Keep up your healthy routine.";
        }
        // Return first two tips if available
        return tips.get(0) + (tips.size() > 1 ? " | " + tips.get(1) : "");
    }

    private String buildTrendPrediction() {
        java.util.List<LocalDate> dates = new ArrayList<>(records.keySet());
        if (dates.size() < 8) {
            return "Not enough data yet. Keep logging daily for prediction.";
        }

        Collections.sort(dates);
        int split = Math.max(1, dates.size() - 7);
        double recentCalories = averageForRange(dates.subList(split, dates.size()), Metric.CALORIES);
        double previousCalories = averageForRange(dates.subList(0, split), Metric.CALORIES);

        double recentExercise = averageForRange(dates.subList(split, dates.size()), Metric.EXERCISE);
        double previousExercise = averageForRange(dates.subList(0, split), Metric.EXERCISE);

        if (recentExercise > previousExercise && recentCalories <= previousCalories + 150) {
            return "Good progress: activity is improving and calorie trend is stable.";
        }
        if (recentCalories > previousCalories + 200) {
            return "Calorie trend is increasing; adjust meals and keep active.";
        }
        if (recentExercise < previousExercise - 5) {
            return "Exercise trend is dropping; schedule short daily sessions.";
        }
        return "Your trend is stable; maintain consistency for better results.";
    }

    private double averageForRange(java.util.List<LocalDate> dates, Metric metric) {
        int total = 0;
        int count = 0;
        for (LocalDate date : dates) {
            DailyEntry entry = records.get(date);
            if (entry == null) continue;
            Integer value = null;
            if (metric == Metric.WATER) value = entry.water;
            if (metric == Metric.CALORIES) value = entry.calories;
            if (metric == Metric.EXERCISE) value = entry.exercise;
            if (value != null) {
                total += value;
                count++;
            }
        }
        return count > 0 ? (double) total / count : 0;
    }

    private void checkRiskAlerts(LocalDate date) {
        DailyEntry entry = records.get(date);
        if (entry == null) return;

        java.util.List<String> alerts = new ArrayList<>();
        if (getConsecutiveNoExerciseDays(3) >= 3) {
            alerts.add("You did not exercise for 3 consecutive logged days.");
        }
        if (entry.calories != null && entry.calories > userProfile.goalCalories + 600) {
            alerts.add("High calorie intake detected for selected day.");
        }
        if (entry.water != null && entry.water < Math.max(1, userProfile.goalWater - 2)) {
            alerts.add("Hydration is low for selected day.");
        }

        if (!alerts.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Risk Alert:\n- " + String.join("\n- ", alerts),
                    "Health Risk Alert",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private int recommendedCaloriesFromProfile() {
        if (userProfile.baselineHeight <= 0 || userProfile.baselineWeight <= 0) {
            return 0;
        }

        double bmi = userProfile.baselineWeight / (userProfile.baselineHeight * userProfile.baselineHeight);
        if (bmi > 27) return 1800;
        if (bmi < 18.5) return 2300;
        return 2000;
    }

    private void shiftSelectedDate(int deltaDays) {
        if (dateSpinner == null) {
            return;
        }
        LocalDate shifted = selectedDate().plusDays(deltaDays);
        setSelectedDate(shifted);
        loadSelectedDayIntoFields();
        refreshAllViews();
    }

    private int getConsecutiveNoExerciseDays(int limit) {
        java.util.List<LocalDate> dates = new ArrayList<>(records.keySet());
        Collections.sort(dates);
        int streak = 0;
        for (int i = dates.size() - 1; i >= 0 && streak < limit; i--) {
            DailyEntry entry = records.get(dates.get(i));
            if (entry == null || entry.exercise == null || entry.exercise == 0) streak++;
            else break;
        }
        return streak;
    }

    private Metrics computeMetrics(LocalDate start, LocalDate end) {
        Metrics metrics = new Metrics();
        for (Map.Entry<LocalDate, DailyEntry> item : records.entrySet()) {
            LocalDate date = item.getKey();
            if (date.isBefore(start) || date.isAfter(end)) continue;
            DailyEntry daily = item.getValue();
            if (daily.water != null) metrics.water += daily.water;
            if (daily.calories != null) metrics.calories += daily.calories;
            if (daily.exercise != null) metrics.exercise += daily.exercise;
            if (daily.bmi != null) metrics.bmiEntries++;
            if (daily.water != null || daily.calories != null || daily.exercise != null || daily.bmi != null) metrics.daysLogged++;
        }
        return metrics;
    }

    private void refreshHistoryTable() {
        if (historyModel == null) return;
        historyModel.setRowCount(0);
        for (Map.Entry<LocalDate, DailyEntry> item : records.entrySet()) {
            DailyEntry daily = item.getValue();
            historyModel.addRow(new Object[]{
                    DATE_FORMAT.format(item.getKey()),
                    daily.water == null ? "-" : daily.water,
                    daily.calories == null ? "-" : daily.calories,
                    daily.exercise == null ? "-" : daily.exercise,
                    daily.exerciseType == null ? "-" : daily.exerciseType,
                    daily.bmi == null ? "-" : String.format("%.2f", daily.bmi)
            });
        }

        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTable.setSelectionBackground(new Color(210, 226, 248));
        historyTable.setSelectionForeground(COLOR_PRIMARY);
        historyTable.setGridColor(new Color(231, 236, 244));
    }

    private void applyGlobalStyle() {
        UIManager.put("TabbedPane.selected", new Color(225, 236, 252));
        UIManager.put("TabbedPane.contentAreaColor", COLOR_BG);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
    }

    private void installHover(JButton button, Color hoverColor, Color baseColor) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
    }

    private void loadData() {
        File file = new File(dataFilePath);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (line.trim().startsWith("{")) {
                    DailyJsonRecord parsed = parseJsonLine(line);
                    if (parsed != null) {
                        records.put(parsed.date, parsed.entry);
                    }
                } else {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 6) continue;
                    LocalDate date = LocalDate.parse(parts[0], DATE_FORMAT);
                    DailyEntry entry = new DailyEntry();
                    entry.water = parseNullableInteger(parts[1]);
                    entry.calories = parseNullableInteger(parts[2]);
                    entry.exercise = parseNullableInteger(parts[3]);
                    entry.exerciseType = parts[4].isEmpty() ? null : parts[4];
                    entry.bmi = parseNullableDouble(parts[5]);
                    records.put(date, entry);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void saveData() {
        // Avoid creating a new file when there is no data to persist yet.
        File file = new File(dataFilePath);
        if (records.isEmpty() && !file.exists()) {
            return;
        }

        try (FileWriter fw = new FileWriter(dataFilePath)) {
            for (Map.Entry<LocalDate, DailyEntry> item : records.entrySet()) {
                DailyEntry daily = item.getValue();
                fw.write(toJsonLine(item.getKey(), daily));
                fw.write("\n");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage());
        }
    }

    private void persistAndReload() {
        saveData();
        refreshAllViews();
    }

    private DailyEntry getOrCreateEntry(LocalDate date) {
        return records.computeIfAbsent(date, d -> new DailyEntry());
    }

    private LocalDate selectedDate() {
        java.util.Date date = (java.util.Date) dateSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void setSelectedDate(LocalDate date) {
        java.util.Date utilDate = java.util.Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        dateSpinner.setValue(utilDate);
    }

    private Integer parseNullableInteger(String value) {
        if (value == null || value.isBlank()) return null;
        return Integer.parseInt(value);
    }

    private Double parseNullableDouble(String value) {
        if (value == null || value.isBlank()) return null;
        return Double.parseDouble(value);
    }

    private String nullable(Number value) {
        return value == null ? "null" : value.toString();
    }

    private void showStatus(String message) {
        if (saveStatusLabel != null) {
            saveStatusLabel.setText(message);
        }
    }

    private Integer parseIntegerField(JTextField field, int min, int max, String message) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value < min || value > max) {
                JOptionPane.showMessageDialog(this, message);
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            return null;
        }
    }

    private int getLoggedDaysCount() {
        int count = 0;
        for (DailyEntry entry : records.values()) {
            if (entry.water != null || entry.calories != null || entry.exercise != null || entry.bmi != null) {
                count++;
            }
        }
        return count;
    }

    private double getAverageWaterPerLoggedDay() {
        int total = 0;
        int count = 0;
        for (DailyEntry entry : records.values()) {
            if (entry.water != null) {
                total += entry.water;
                count++;
            }
        }
        return count > 0 ? (double) total / count : 0;
    }

    private double getAverageCaloriesPerLoggedDay() {
        int total = 0;
        int count = 0;
        for (DailyEntry entry : records.values()) {
            if (entry.calories != null) {
                total += entry.calories;
                count++;
            }
        }
        return count > 0 ? (double) total / count : 0;
    }

    private double getAverageExercisePerLoggedDay() {
        int total = 0;
        int count = 0;
        for (DailyEntry entry : records.values()) {
            if (entry.exercise != null) {
                total += entry.exercise;
                count++;
            }
        }
        return count > 0 ? (double) total / count : 0;
    }

    private void resetFieldValues() {
        waterField.setText("");
        caloriesField.setText("");
        exerciseField.setText("");
        heightField.setText("");
        weightField.setText("");
        exerciseTypeBox.setSelectedIndex(0);
    }

    private void refreshDashboardValues() {
        LocalDate selected = selectedDate();
        DailyEntry entry = records.get(selected);
        String dateStr = DATE_FORMAT.format(selected);
        
        if (entry == null) {
            todayWaterValue.setText("No log");
            todayCaloriesValue.setText("No log");
            todayExerciseValue.setText("No log");
            todayBmiValue.setText("No log");
            return;
        }
        todayWaterValue.setText(entry.water == null ? "No log" : entry.water + " glasses");
        todayCaloriesValue.setText(entry.calories == null ? "No log" : entry.calories + " kcal");
        todayExerciseValue.setText(entry.exercise == null ? "No log" : entry.exercise + " min");
        todayBmiValue.setText(entry.bmi == null ? "Not calculated" : String.format("%.2f", entry.bmi));
    }

    private void updateBars() {
        DailyEntry entry = records.get(selectedDate());
        int water = entry != null && entry.water != null ? entry.water : 0;
        int calories = entry != null && entry.calories != null ? entry.calories : 0;
        int exercise = entry != null && entry.exercise != null ? entry.exercise : 0;

        waterBar.setMaximum(Math.max(1, userProfile.goalWater));
        caloriesBar.setMaximum(Math.max(500, userProfile.goalCalories));
        exerciseBar.setMaximum(Math.max(5, userProfile.goalExercise));

        waterBar.setValue(Math.min(water, waterBar.getMaximum()));
        waterBar.setString(water + "/" + userProfile.goalWater + " glasses");
        caloriesBar.setValue(Math.min(calories, caloriesBar.getMaximum()));
        caloriesBar.setString(calories + "/" + userProfile.goalCalories + " kcal");
        exerciseBar.setValue(Math.min(exercise, exerciseBar.getMaximum()));
        exerciseBar.setString(exercise + "/" + userProfile.goalExercise + " min");
    }

    private String toJsonLine(LocalDate date, DailyEntry entry) {
        String water = entry.water == null ? "null" : entry.water.toString();
        String calories = entry.calories == null ? "null" : entry.calories.toString();
        String exercise = entry.exercise == null ? "null" : entry.exercise.toString();
        String bmi = entry.bmi == null ? "null" : String.format("%.2f", entry.bmi);
        return "{" +
                "\"date\":\"" + DATE_FORMAT.format(date) + "\"," +
                "\"water\":" + water + "," +
                "\"calories\":" + calories + "," +
                "\"exercise\":" + exercise + "," +
                "\"exerciseType\":\"" + escapeJson(entry.exerciseType == null ? "" : entry.exerciseType) + "\"," +
                "\"bmi\":" + bmi +
                "}";
    }

    private DailyJsonRecord parseJsonLine(String line) {
        try {
            String dateText = readJsonValue(line, "date");
            if (dateText == null || dateText.isEmpty()) return null;

            DailyEntry entry = new DailyEntry();
            entry.water = parseNullableInteger(readJsonValue(line, "water"));
            entry.calories = parseNullableInteger(readJsonValue(line, "calories"));
            entry.exercise = parseNullableInteger(readJsonValue(line, "exercise"));
            String exerciseType = readJsonValue(line, "exerciseType");
            entry.exerciseType = (exerciseType == null || exerciseType.isEmpty()) ? null : exerciseType;
            entry.bmi = parseNullableDouble(readJsonValue(line, "bmi"));
            return new DailyJsonRecord(LocalDate.parse(dateText, DATE_FORMAT), entry);
        } catch (Exception e) {
            return null;
        }
    }

    private String readJsonValue(String json, String key) {
        String token = "\"" + key + "\":";
        int idx = json.indexOf(token);
        if (idx < 0) return null;
        int start = idx + token.length();

        if (start < json.length() && json.charAt(start) == '"') {
            int end = json.indexOf('"', start + 1);
            if (end < 0) return null;
            return json.substring(start + 1, end);
        }

        int end = json.indexOf(',', start);
        if (end < 0) {
            end = json.indexOf('}', start);
        }
        if (end < 0) return null;
        String raw = json.substring(start, end).trim();
        return raw.isEmpty() ? null : raw;
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static class DailyEntry {
        Integer water;
        Integer calories;
        Integer exercise;
        String exerciseType;
        Double bmi;
    }

    private static class DailyJsonRecord {
        LocalDate date;
        DailyEntry entry;

        DailyJsonRecord(LocalDate date, DailyEntry entry) {
            this.date = date;
            this.entry = entry;
        }
    }

    private static class UserProfile {
        String name = "";
        int age = 18;
        String gender = "Other";
        double baselineHeight = 0;
        double baselineWeight = 0;
        int goalWater = 8;
        int goalCalories = 2000;
        int goalExercise = 30;
        boolean autoGoal = false;

        static UserProfile defaultProfile() {
            return new UserProfile();
        }
    }

    private static class Metrics {
        int water;
        int calories;
        int exercise;
        int daysLogged;
        int bmiEntries;

        double avgWater() { return daysLogged > 0 ? (double) water / daysLogged : 0; }
        double avgCalories() { return daysLogged > 0 ? (double) calories / daysLogged : 0; }
        double avgExercise() { return daysLogged > 0 ? (double) exercise / daysLogged : 0; }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;

        RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HealthyLifeTrackerGUI::new);
    }
}

