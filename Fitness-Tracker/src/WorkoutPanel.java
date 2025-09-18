import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class WorkoutPanel extends JPanel {
    private FitnessTrackerDatabase database;
    private FitnessTrackerGUI gui;
    private DefaultListModel<String> workoutListModel;
    private JList<String> workoutList;

    private JTextField txtWorkoutName;
    private JTextArea detailsTextArea;
    private JList<String> exerciseList;
    private JScrollPane exerciseScrollPane;

    public WorkoutPanel(FitnessTrackerDatabase database, FitnessTrackerGUI gui) {
        this.database = database;
        this.gui = gui;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        JLabel title = new JLabel("Zarządzaj treningami", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        workoutListModel = new DefaultListModel<>();
        workoutList = new JList<>(workoutListModel);
        JScrollPane workoutScrollPane = new JScrollPane(workoutList);
        add(workoutScrollPane, BorderLayout.WEST);

        JPanel centerPanel = new JPanel(new GridLayout(0, 1));
        txtWorkoutName = new JTextField();
        detailsTextArea = new JTextArea(10, 30);
        detailsTextArea.setEditable(false);

        List<String> exercises = database.getAllExercises();
        exerciseList = new JList<>(exercises.toArray(new String[0]));
        exerciseList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        exerciseScrollPane = new JScrollPane(exerciseList);

        centerPanel.add(new JLabel("Nazwa treningu:"));
        centerPanel.add(txtWorkoutName);
        centerPanel.add(new JLabel("Ćwiczenia:"));
        centerPanel.add(exerciseScrollPane);
        centerPanel.add(new JLabel("Szczegóły treningu:"));
        centerPanel.add(new JScrollPane(detailsTextArea));

        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnAddWorkout = new JButton("Dodaj trening");
        btnAddWorkout.addActionListener(this::handleAddWorkout);

        JButton btnUpdateWorkout = new JButton("Zaktualizuj trening");
        btnUpdateWorkout.addActionListener(this::handleUpdateWorkout);

        JButton btnRemoveTraining = new JButton("Usuń trening");
        btnRemoveTraining.addActionListener(this::handleRemoveTraining);

        JButton backButton = new JButton("Powrót");
        backButton.addActionListener(e -> gui.showPanel("Menu"));

        buttonPanel.add(btnAddWorkout);
        buttonPanel.add(btnUpdateWorkout);
        buttonPanel.add(btnRemoveTraining);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        workoutList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedWorkoutDetails();
                }
            }
        });

        refreshWorkoutList();
    }

    private void handleAddWorkout(ActionEvent e) {
        String workoutName = txtWorkoutName.getText().trim();
        if (workoutName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj nazwę treningu");
            return;
        }

        List<String> selectedExercises = exerciseList.getSelectedValuesList();
        if (selectedExercises.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wybierz przynajmniej jedno ćwiczenie");
            return;
        }

        List<Integer> repetitions = new ArrayList<>();
        for (String exerciseName : selectedExercises) {
            String repsInput = JOptionPane.showInputDialog("Podaj liczbę powtórzeń dla ćwiczenia: " + exerciseName);
            try {
                int reps = Integer.parseInt(repsInput);
                repetitions.add(reps);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nieprawidłowa liczba powtórzeń");
                return;
            }
        }

        int workoutId = database.addWorkout(workoutName, selectedExercises, repetitions);
        if (workoutId != -1) {
            JOptionPane.showMessageDialog(this, "Dodano trening");
            refreshWorkoutList();
            clearInputFields();
        } else {
            JOptionPane.showMessageDialog(this, "Nie udało się dodać treningu");
        }
    }

    private void handleUpdateWorkout(ActionEvent e) {
        String selectedWorkout = workoutList.getSelectedValue();
        if (selectedWorkout == null) {
            JOptionPane.showMessageDialog(this, "Wybierz trening do zaktualizowania");
            return;
        }

        String updatedName = txtWorkoutName.getText().trim();
        List<String> selectedExercises = exerciseList.getSelectedValuesList();
        if (updatedName.isEmpty() || selectedExercises.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uzupełnij wszystkie pola");
            return;
        }

        List<Integer> repetitions = new ArrayList<>();
        for (String exerciseName : selectedExercises) {
            String repsInput = JOptionPane.showInputDialog("Podaj liczbę powtórzeń dla ćwiczenia: " + exerciseName);
            try {
                int reps = Integer.parseInt(repsInput);
                repetitions.add(reps);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nieprawidłowa liczba powtórzeń");
                return;
            }
        }

        boolean updated = database.updateWorkout(selectedWorkout, updatedName, selectedExercises, repetitions);
        if (updated) {
            JOptionPane.showMessageDialog(this, "Zaktualizowano trening");
            refreshWorkoutList();
        } else {
            JOptionPane.showMessageDialog(this, "Nie udało się zaktualizować treningu");
        }
    }

    private void handleRemoveTraining(ActionEvent e) {
        String selectedTraining = workoutList.getSelectedValue();
        if (selectedTraining != null) {
            if (database.removeTraining(selectedTraining)) {
                JOptionPane.showMessageDialog(this, "Usunięto trening");
                refreshWorkoutList();
            } else {
                JOptionPane.showMessageDialog(this, "Trening jest częścią sesji treningowej. Nie można usunąć.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Nie wybrano treningu");
        }
    }

    private void loadSelectedWorkoutDetails() {
        String selectedWorkout = workoutList.getSelectedValue();
        if (selectedWorkout == null) return;

        String workoutDetails = database.getTrainingDetails(selectedWorkout);
        detailsTextArea.setText(workoutDetails);

        txtWorkoutName.setText(selectedWorkout);

        List<String> exercisesInWorkout = database.getExercisesForWorkout(selectedWorkout);
        exerciseList.clearSelection();
        for (int i = 0; i < exerciseList.getModel().getSize(); i++) {
            if (exercisesInWorkout.contains(exerciseList.getModel().getElementAt(i))) {
                exerciseList.addSelectionInterval(i, i);
            }
        }
    }

    public void refreshWorkoutList() {
        List<String> workouts = database.getAllWorkouts();
        workoutListModel.clear();
        for (String workout : workouts) {
            workoutListModel.addElement(workout);
        }
    }

    private void clearInputFields() {
        txtWorkoutName.setText("");
        exerciseList.clearSelection();
        detailsTextArea.setText("");
    }

    public void onPanelShown() {
        refreshWorkoutList();
    }
}
