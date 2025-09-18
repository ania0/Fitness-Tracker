import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;

public class ExercisePanel extends JPanel {
    private FitnessTrackerGUI gui;
    private FitnessTrackerDatabase database;

    private DefaultListModel<String> exerciseListModel;
    private JList<String> exerciseList;

    private JTextField txtExerciseName;
    private JTextArea txtExerciseDescription;

    private JTextArea detailsTextArea;

    public ExercisePanel(FitnessTrackerDatabase database, FitnessTrackerGUI gui) {
        this.gui = gui;
        this.database = database;
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Zarządzaj ćwiczeniami", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(0, 2));

        exerciseListModel = new DefaultListModel<>();
        exerciseList = new JList<>(exerciseListModel);
        JScrollPane scrollPane = new JScrollPane(exerciseList);
        centerPanel.add(scrollPane);

        JPanel controlPanel = new JPanel(new GridLayout(0, 1));
        txtExerciseName = new JTextField();
        txtExerciseDescription = new JTextArea(3, 20);
        txtExerciseDescription.setLineWrap(true);
        txtExerciseDescription.setWrapStyleWord(true);

        JButton btnAdd = new JButton("Dodaj ćwiczenie");
        btnAdd.addActionListener(this::handleAddExercise);

        JButton btnEdit = new JButton("Edytuj ćwiczenie");
        btnEdit.addActionListener(this::handleEditExercise);

        JButton btnRemove = new JButton("Usuń ćwiczenie");
        btnRemove.addActionListener(this::handleRemoveExercise);

        detailsTextArea = new JTextArea(10, 30);
        detailsTextArea.setEditable(false);
        JScrollPane detailsScrollPane = new JScrollPane(detailsTextArea);

        controlPanel.add(new JLabel("Nazwa ćwiczenia:"));
        controlPanel.add(txtExerciseName);
        controlPanel.add(new JLabel("Opis ćwiczenia:"));
        controlPanel.add(new JScrollPane(txtExerciseDescription));
        controlPanel.add(btnAdd);
        controlPanel.add(btnEdit);
        controlPanel.add(btnRemove);
        controlPanel.add(new JLabel("Szczegóły ćwiczenia:"));
        controlPanel.add(detailsScrollPane);

        centerPanel.add(controlPanel);
        add(centerPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Powrót");
        backButton.addActionListener(e -> gui.showPanel("Menu"));
        add(backButton, BorderLayout.SOUTH);

        exerciseList.addListSelectionListener(this::handleExerciseSelection);
    }

    public void refreshExerciseList() {
        exerciseListModel.clear();
        for (String exerciseName : database.getAllExercises()) {
            exerciseListModel.addElement(exerciseName);
        }
    }

    public void onPanelShown() {
        refreshExerciseList();
    }

    private void handleAddExercise(ActionEvent e) {
        String exerciseName = txtExerciseName.getText().trim();
        String exerciseDescription = txtExerciseDescription.getText().trim();

        if (!exerciseName.isEmpty() && !exerciseDescription.isEmpty()) {
            int exerciseId = database.addExercise(exerciseName, exerciseDescription);
            if (exerciseId != -1) {
                JOptionPane.showMessageDialog(this, "Dodano ćwiczenie");
                refreshExerciseList();
                clearInputFields();
            } else {
                JOptionPane.showMessageDialog(this, "Nie udało się dodać ćwiczenia");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Uzupełnij wszystkie dane");
        }
    }

    private void handleEditExercise(ActionEvent e) {
        String selectedExercise = exerciseList.getSelectedValue();
        String newName = txtExerciseName.getText().trim();
        String newDescription = txtExerciseDescription.getText().trim();

        if (selectedExercise != null && !newName.isEmpty() && !newDescription.isEmpty()) {
            boolean updated = database.updateExercise(selectedExercise, newName, newDescription);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Zaktualizowano ćwiczenie");
                refreshExerciseList();
                clearInputFields();
            } else {
                JOptionPane.showMessageDialog(this, "Nie udało się zaktualizować ćwiczenia");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Proszę uzupełnić wszystkie pola");
        }
    }

    private void handleRemoveExercise(ActionEvent e) {
        String selectedExercise = exerciseList.getSelectedValue();
        if (selectedExercise != null) {
            boolean removed = database.removeExercise(selectedExercise);
            if (removed) {
                JOptionPane.showMessageDialog(this, "Usunięto ćwiczenie");
                refreshExerciseList();
            } else {
                JOptionPane.showMessageDialog(this, "Nie można usunąć ćwiczenia. Może być częścią treningu lub celu.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Nie wybrano ćwiczenia do usunięcia");
        }
    }

    private void handleExerciseSelection(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            String selectedExercise = exerciseList.getSelectedValue();
            if (selectedExercise != null) {
                txtExerciseName.setText(selectedExercise);
                String exerciseDetails = database.getExerciseDetails(selectedExercise);
                txtExerciseDescription.setText(database.getExerciseDescription(selectedExercise));
                detailsTextArea.setText(exerciseDetails);
            } else {
                clearInputFields();
            }
        }
    }

    private void clearInputFields() {
        txtExerciseName.setText("");
        txtExerciseDescription.setText("");
        detailsTextArea.setText("");
    }
}
