import javax.swing.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.category.*;

import java.awt.*;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.awt.event.*;
import javax.swing.event.*;

public class GoalVisualizationPanel extends JPanel {
    private FitnessTrackerDatabase database;
    private FitnessTrackerGUI gui;
    private JList<String> goalList;
    private JPanel chartPanel;
    private DefaultCategoryDataset dataset;
    private String selectedGoal;

    public GoalVisualizationPanel(FitnessTrackerDatabase database, FitnessTrackerGUI gui) {
        this.database = database;
        this.gui = gui;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        List<String> goals = database.getAllGoals();

        goalList = new JList<>(goals.toArray(new String[0]));
        goalList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        goalList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                     selectedGoal = goalList.getSelectedValue();
                    updateChart(selectedGoal);
                }
            }
        });

        JScrollPane goalScrollPane = new JScrollPane(goalList);
        add(goalScrollPane, BorderLayout.WEST);

        dataset = new DefaultCategoryDataset();
        chartPanel = new JPanel();
        add(chartPanel, BorderLayout.CENTER);
    }
    private void updateChart(String goalName) {
        dataset.clear();

        String exerciseName = database.getExerciseNameFromGoal(selectedGoal);
        if (exerciseName != null) {
            Map<Date, Integer> goalProgress = database.getGoalProgress(exerciseName);

            List<Map.Entry<Date, Integer>> sortedList = new ArrayList<>(goalProgress.entrySet());

            sortedList.sort((entry1, entry2) -> entry1.getKey().compareTo(entry2.getKey()));

            for (Map.Entry<Date, Integer> entry : sortedList) {
                dataset.addValue(entry.getValue(), "Progress", entry.getKey());
            }

            JFreeChart chart = ChartFactory.createBarChart(
                    "Postępy w ćwiczeniu: " + goalName,
                    "Data",
                    "Progress",
                    dataset,
                    PlotOrientation.VERTICAL,
                    true,
                    true,
                    false
            );
            JButton backButton = new JButton("Powrót");
            backButton.addActionListener(e -> gui.showPanel("Menu"));
            add(backButton, BorderLayout.SOUTH);

            chartPanel.removeAll();
            chartPanel.setLayout(new BoxLayout(chartPanel, BoxLayout.Y_AXIS));
            chartPanel.add(new ChartPanel(chart));

            chartPanel.revalidate();
            chartPanel.repaint();
        }
    }

}