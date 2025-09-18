import javax.swing.*;
import java.awt.*;

public class FitnessTrackerGUI {
    private JFrame frame;
    private JPanel mainPanel;
    private FitnessTrackerDatabase database;
    private String loggedInUser;

    private ExercisePanel exercisePanel;
    private WorkoutPanel workoutPanel;
    private TrainingSessionPanel sessionPanel;
    private GoalPanel goalPanel;
    private GoalVisualizationPanel goalVisualizationPanel;

    public FitnessTrackerGUI() {
        database = new FitnessTrackerDatabase();
        initialize();
    }

    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1));

        JButton btnManageExercises = new JButton("Zarządzaj ćwiczeniami");
        btnManageExercises.addActionListener(e -> showPanel("Zarządzaj ćwiczeniami"));

        JButton btnManageWorkouts = new JButton("Zarządzaj treningami");
        btnManageWorkouts.addActionListener(e -> showPanel("Zarządzaj treningami"));

        JButton btnManageTrainingSessions = new JButton("Zarządzaj sesjami treningowymi");
        btnManageTrainingSessions.addActionListener(e -> showPanel("Zarządzaj sesjami treningowymi"));

        JButton btnManageGoals = new JButton("Zarządzaj celami");
        btnManageGoals.addActionListener(e -> showPanel("Zarządzaj celami"));

        JButton btnVisualizeGoals = new JButton("Wyswietl postępy");
        btnVisualizeGoals.addActionListener(e -> showPanel("Wyswietl postępy"));
        JButton btnExit = new JButton("Wyjscie");
        btnExit.addActionListener(e ->System.exit(0));

        panel.add(btnManageExercises);
        panel.add(btnManageWorkouts);
        panel.add(btnManageTrainingSessions);
        panel.add(btnManageGoals);
        panel.add(btnVisualizeGoals);
        panel.add(btnExit);

        return panel;
    }

    public void showPanel(String name) {
        CardLayout layout = (CardLayout) mainPanel.getLayout();
        exercisePanel.refreshExerciseList();
        workoutPanel.refreshWorkoutList();
        sessionPanel.refreshTrainingSessionList();
        goalPanel.refreshGoalList();
        database.getAllExercises();
        database.getAllTrainingSessions();
        database.getAllGoals();
        database.getAllWorkouts();

        if ("Zarządzaj ćwiczeniami".equals(name)) {
            exercisePanel.onPanelShown();
        } else if ("Zarządzaj treningami".equals(name)) {
            workoutPanel.onPanelShown();
        } else if ("Zarządzaj sesjami treningowymi".equals(name)) {
            sessionPanel.onPanelShown();
        } else if ("Zarządzaj celami".equals(name)) {
            goalPanel.onPanelShown();
        }

        layout.show(mainPanel, name);
    }

    public void setLoggedInUser(String user) {
        this.loggedInUser = user;
        showPanel("Menu");
    }

    private void initialize() {
        frame = new JFrame("Fitness Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        mainPanel = new JPanel(new CardLayout());
        frame.add(mainPanel);

        LoginPanel loginPanel = new LoginPanel(database, this);
        mainPanel.add(loginPanel, "Logowanie");

        JPanel navigationPanel = createNavigationPanel();
        mainPanel.add(navigationPanel, "Menu");

        exercisePanel = new ExercisePanel(database, this);
        mainPanel.add(exercisePanel, "Zarządzaj ćwiczeniami");

        workoutPanel = new WorkoutPanel(database, this);
        mainPanel.add(workoutPanel, "Zarządzaj treningami");

        sessionPanel = new TrainingSessionPanel(database, this);
        mainPanel.add(sessionPanel, "Zarządzaj sesjami treningowymi");

        goalPanel = new GoalPanel(database, this);
        mainPanel.add(goalPanel, "Zarządzaj celami");

        goalVisualizationPanel = new GoalVisualizationPanel(database, this);
        mainPanel.add(goalVisualizationPanel, "Wyswietl postępy");

        showPanel("Logowanie");
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new FitnessTrackerGUI();
    }
}
