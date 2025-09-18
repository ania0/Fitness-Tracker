import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class TrainingSessionPanel extends JPanel {
    private FitnessTrackerDatabase database;
    private FitnessTrackerGUI gui;
    private DefaultListModel<String> sessionListModel;
    private JList<String> sessionList;
    private JList<String> workoutList;

    private JTextField txtSessionName;
    private JTextArea detailsTextArea;

    public TrainingSessionPanel(FitnessTrackerDatabase database, FitnessTrackerGUI gui) {
        this.database = database;
        this.gui = gui;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Stwórz i zarządzaj sesjami ćwiczeniowymi", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new GridLayout(0, 1));
        txtSessionName = new JTextField();
        controlPanel.add(new JLabel("Nazwa sesji:"));
        controlPanel.add(txtSessionName);

        JButton btnRemoveTrainingSession = new JButton("Usuń sesję");
        btnRemoveTrainingSession.addActionListener(this::handleRemoveTrainingSession);

        workoutList = new JList<>();
        workoutList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane workoutScrollPane = new JScrollPane(workoutList);
        controlPanel.add(new JLabel("Wybierz treningi:"));
        controlPanel.add(workoutScrollPane);

        JButton btnAddSession = new JButton("Dodaj sesję");
        btnAddSession.addActionListener(this::handleAddSession);

        JButton btnUpdateSession = new JButton("Zaktualizuj sesję");
        btnUpdateSession.addActionListener(this::handleUpdateSession);

        controlPanel.add(btnAddSession);
        controlPanel.add(btnUpdateSession);
        controlPanel.add(btnRemoveTrainingSession);

        add(controlPanel, BorderLayout.CENTER);

        sessionListModel = new DefaultListModel<>();
        sessionList = new JList<>(sessionListModel);
        add(new JScrollPane(sessionList), BorderLayout.EAST);

        detailsTextArea = new JTextArea(10, 30);
        JScrollPane detailsScrollPane = new JScrollPane(detailsTextArea);
        detailsTextArea.setEditable(false);
        controlPanel.add(detailsScrollPane);

        sessionList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    String selectedSession = sessionList.getSelectedValue();
                    if (selectedSession != null) {
                        String sessionDetails = database.getSessionDetails(selectedSession);
                        detailsTextArea.setText(sessionDetails);
                        txtSessionName.setText(selectedSession);
                    }
                }
            }
        });

        JButton backButton = new JButton("Powrót");
        backButton.addActionListener(e -> gui.showPanel("Menu"));
        add(backButton, BorderLayout.SOUTH);

        refreshWorkoutList();
        refreshTrainingSessionList();
    }

    private void handleAddSession(ActionEvent e) {
        String sessionName = txtSessionName.getText().trim();
        if (sessionName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj nazwę sesji");
            return;
        }

        List<String> selectedWorkouts = workoutList.getSelectedValuesList();
        if (selectedWorkouts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wybierz co najmniej jeden trening");
            return;
        }

        List<Integer> weightsOrTimes = new ArrayList<>();
        for (String workout : selectedWorkouts) {
            String input = JOptionPane.showInputDialog(this, "Podaj obciążenie/czas dla: " + workout);
            try {
                weightsOrTimes.add(Integer.parseInt(input));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nieprawidłowy format");
                return;
            }
        }

        int sessionId = database.addTrainingSession(sessionName, selectedWorkouts, weightsOrTimes);
        if (sessionId != -1) {
            JOptionPane.showMessageDialog(this, "Dodano sesję");
            refreshTrainingSessionList();
        } else {
            JOptionPane.showMessageDialog(this, "Nie udało się dodać sesji");
        }
    }

    private void handleUpdateSession(ActionEvent e) {
        String selectedSession = sessionList.getSelectedValue();
        if (selectedSession == null) {
            JOptionPane.showMessageDialog(this, "Wybierz sesję do aktualizacji");
            return;
        }

        String newName = txtSessionName.getText().trim();
        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj nową nazwę sesji");
            return;
        }

        List<String> selectedWorkouts = workoutList.getSelectedValuesList();
        if (selectedWorkouts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wybierz co najmniej jeden trening");
            return;
        }

        List<Integer> weightsOrTimes = new ArrayList<>();
        for (String workout : selectedWorkouts) {
            String input = JOptionPane.showInputDialog(this, "Podaj obciążenie/czas dla: " + workout);
            try {
                weightsOrTimes.add(Integer.parseInt(input));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nieprawidłowy format");
                return;
            }
        }

        boolean updated = database.updateTrainingSession(selectedSession, newName, selectedWorkouts, weightsOrTimes);
        if (updated) {
            JOptionPane.showMessageDialog(this, "Zaktualizowano sesję");
            refreshTrainingSessionList();
        } else {
            JOptionPane.showMessageDialog(this, "Nie udało się zaktualizować sesji");
        }
    }

    private void handleRemoveTrainingSession(ActionEvent e) {
        String selectedSession = sessionList.getSelectedValue();
        if (selectedSession == null) {
            JOptionPane.showMessageDialog(this, "Wybierz sesję do usunięcia");
            return;
        }

        boolean removed = database.removeTrainingSession(selectedSession);
        if (removed) {
            JOptionPane.showMessageDialog(this, "Usunięto sesję");
            refreshTrainingSessionList();
        } else {
            JOptionPane.showMessageDialog(this, "Nie udało się usunąć sesji");
        }
    }

    public void refreshWorkoutList() {
        List<String> workouts = database.getAllWorkouts();
        workoutList.setListData(workouts.toArray(new String[0]));
    }

    public void refreshTrainingSessionList() {
        List<String> sessions = database.getAllTrainingSessions();
        sessionListModel.clear();
        for (String session : sessions) {
            sessionListModel.addElement(session);
        }
    }

    public void onPanelShown() {
        refreshWorkoutList();
        refreshTrainingSessionList();
    }
}
