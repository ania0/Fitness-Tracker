import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GoalPanel extends JPanel {
    private FitnessTrackerDatabase database;
    private FitnessTrackerGUI gui;
    private JComboBox<String> exerciseComboBox;
    private JTextField txtGoalName;
    private JTextField txtTargetReps;
    private JTextField txtTargetDate;
    private DefaultListModel<String> goalListModel;
    private JList<String> goalList;

    public GoalPanel(FitnessTrackerDatabase database, FitnessTrackerGUI gui) {
        this.database = database;
        this.gui = gui;
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Zarządzaj celami ćwiczeniowymi", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel goalFormPanel = new JPanel(new GridLayout(0, 2));

        goalListModel = new DefaultListModel<>();
        goalList = new JList<>(goalListModel);
        goalList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        goalList.addListSelectionListener(this::handleGoalSelection);
        JScrollPane scrollPane = new JScrollPane(goalList);
        goalFormPanel.add(new JLabel("Cele:"));
        goalFormPanel.add(scrollPane);

        exerciseComboBox = new JComboBox<>(database.getAllExercises().toArray(new String[0]));
        goalFormPanel.add(new JLabel("Wybierz ćwiczenie:"));
        goalFormPanel.add(exerciseComboBox);

        txtGoalName = new JTextField();
        goalFormPanel.add(new JLabel("Nazwa celu:"));
        goalFormPanel.add(txtGoalName);

        txtTargetReps = new JTextField();
        goalFormPanel.add(new JLabel("Liczba powtórzeń:"));
        goalFormPanel.add(txtTargetReps);

        txtTargetDate = new JTextField();
        goalFormPanel.add(new JLabel("Data docelowa (YYYY-MM-DD):"));
        goalFormPanel.add(txtTargetDate);

        JButton btnAddGoal = new JButton("Dodaj cel");
        btnAddGoal.addActionListener(this::handleAddGoal);
        goalFormPanel.add(btnAddGoal);

        JButton btnSaveChanges = new JButton("Zapisz zmiany");
        btnSaveChanges.addActionListener(this::handleSaveChanges);
        goalFormPanel.add(btnSaveChanges);

        JButton btnRemoveGoal = new JButton("Usuń cel");
        btnRemoveGoal.addActionListener(this::handleRemoveGoal);
        goalFormPanel.add(btnRemoveGoal);

        add(goalFormPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Powrót");
        backButton.addActionListener(e -> gui.showPanel("Menu"));
        add(backButton, BorderLayout.SOUTH);

        refreshGoalList();
    }

    private void handleAddGoal(ActionEvent e) {
        String selectedExercise = (String) exerciseComboBox.getSelectedItem();
        String goalName = txtGoalName.getText().trim();
        String targetRepsText = txtTargetReps.getText().trim();
        String targetDate = txtTargetDate.getText().trim();

        if (validateGoalInput(goalName, targetRepsText, targetDate)) {
            try {
                int targetReps = Integer.parseInt(targetRepsText);

                boolean success = database.addGoal(selectedExercise, goalName, targetReps, targetDate);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Dodano cel.");
                    refreshGoalList();
                    resetFormFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Wprowadzono błędne dane.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Błędny format liczby powtórzeń.");
            }
        }
    }

    private void handleSaveChanges(ActionEvent e) {
        String selectedGoal = goalList.getSelectedValue();
        if (selectedGoal != null) {
            String newGoalName = txtGoalName.getText().trim();
            String newTargetRepsText = txtTargetReps.getText().trim();
            String newTargetDate = txtTargetDate.getText().trim();

            if (validateGoalInput(newGoalName, newTargetRepsText, newTargetDate)) {
                try {
                    int newTargetReps = Integer.parseInt(newTargetRepsText);

                    boolean updated = database.updateGoal(selectedGoal, newGoalName, newTargetReps, newTargetDate);
                    if (updated) {
                        JOptionPane.showMessageDialog(this, "Zapisano zmiany.");
                        refreshGoalList();
                        resetFormFields();
                    } else {
                        JOptionPane.showMessageDialog(this, "Nie udało się zapisać zmian.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Błędny format liczby powtórzeń.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Nie wybrano celu.");
        }
    }

    private void handleRemoveGoal(ActionEvent e) {
        String selectedGoal = goalList.getSelectedValue();
        if (selectedGoal != null) {
            if (database.removeGoal(selectedGoal)) {
                JOptionPane.showMessageDialog(this, "Usunięto cel.");
                refreshGoalList();
                resetFormFields();
            } else {
                JOptionPane.showMessageDialog(this, "Nie udało się usunąć celu.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Nie wybrano celu.");
        }
    }

    private void handleGoalSelection(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            String selectedGoal = goalList.getSelectedValue();
            if (selectedGoal != null) {
                String goalDetails = database.getGoalDetails(selectedGoal);
                populateFormFields(goalDetails);
            }
        }
    }

    public void refreshGoalList() {
        goalListModel.clear();
        for (String goalName : database.getAllGoals()) {
            goalListModel.addElement(goalName);
        }
    }

    private void populateFormFields(String goalDetails) {
        Pattern pattern = Pattern.compile(
                "Cel: (.+)\\nData: (.+)\\nćwiczenie: (.+)\\nliczba powtórzeń: (\\d+)");
        Matcher matcher = pattern.matcher(goalDetails);

        if (matcher.find()) {
            txtGoalName.setText(matcher.group(1));
            txtTargetDate.setText(matcher.group(2));
            exerciseComboBox.setSelectedItem(matcher.group(3));
            txtTargetReps.setText(matcher.group(4));
        } else {
            JOptionPane.showMessageDialog(this, "Nie można załadować szczegółów celu.");
        }
    }

    private void resetFormFields() {
        txtGoalName.setText("");
        txtTargetReps.setText("");
        txtTargetDate.setText("");
        exerciseComboBox.setSelectedIndex(0);
        goalList.clearSelection();
    }

    private boolean validateGoalInput(String name, String reps, String date) {
        if (name.isEmpty() || reps.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wypełnij wszystkie pola.");
            return false;
        }
        return true;
    }

    public void onPanelShown() {
        refreshGoalList();
    }
}
