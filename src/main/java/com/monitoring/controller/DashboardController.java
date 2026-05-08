package com.monitoring.controller;

import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.TaskDAO;
import com.monitoring.dao.SessionDAO;
import com.monitoring.model.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;

import java.util.List;

public class DashboardController {

    @FXML private Label totalTasksLabel;
    @FXML private Label completedTasksLabel;
    @FXML private Label totalTimeEstLabel;
    @FXML private Label totalTimeRealLabel;
    @FXML private Label productivityScoreLabel;
    
    @FXML private Label totalObjectivesLabel;
    @FXML private Label achievedObjectivesLabel;
    @FXML private Label pendingObjectivesLabel;

    @FXML private ScatterChart<Number, Number> eisenhowerChart;

    private TaskDAO taskDAO = new TaskDAO();
    private ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private SessionDAO sessionDAO = new SessionDAO();

    @FXML
    public void initialize() {
        try {
            loadStats();
            loadCharts();
        } catch (Exception e) {
            System.err.println("CRITICAL: Error in DashboardController.initialize()");
            e.printStackTrace();
        }
    }

    private void loadCharts() {
        loadEisenhowerChart();
    }

    private void loadStats() {
        List<Task> tasks = taskDAO.getAllTasks();
        int total = tasks.size();
        int completedCount = 0;
        int timeEstSum = 0; // in minutes
        int timeRealSum = 0; // in seconds

        long completedTimeEst = 0; // for completed tasks only

        for (Task t : tasks) {
            timeEstSum += t.getDurationEst();
            timeRealSum += t.getDurationReal();
            if ("DONE".equals(t.getStatus())) {
                completedCount++;
                completedTimeEst += t.getDurationEst();
            }
        }

        totalTasksLabel.setText(String.valueOf(total));
        completedTasksLabel.setText(String.valueOf(completedCount));
        totalTimeEstLabel.setText(timeEstSum + " min");
        totalTimeRealLabel.setText((timeRealSum / 60) + " min");

        // Objective Stats
        List<com.monitoring.model.Objective> objectives = objectiveDAO.getAllObjectives();
        int totalObj = objectives.size();
        int achievedObj = 0;
        for (com.monitoring.model.Objective obj : objectives) {
            if (obj.getProgress() >= 1.0) achievedObj++;
        }
        totalObjectivesLabel.setText(String.valueOf(totalObj));
        achievedObjectivesLabel.setText(String.valueOf(achievedObj));
        pendingObjectivesLabel.setText(String.valueOf(totalObj - achievedObj));

        // Productivity score calculation
        double score = 0;
        if (total > 0) {
            // 40% Completion Rate
            double completionRate = (double) completedCount / total;
            
            // 60% Efficiency (Estimated Time vs Actual Time used)
            double efficiency = 0;
            long completedRealSecs = 0;
            for (Task t : tasks) {
                if ("DONE".equals(t.getStatus())) completedRealSecs += t.getDurationReal();
            }
            
            if (completedRealSecs > 0) {
                efficiency = (completedTimeEst * 60.0) / completedRealSecs;
                if (efficiency > 1.5) efficiency = 1.5; // Cap at 150%
            } else {
                efficiency = completionRate;
            }
            
            score = (completionRate * 0.4 + efficiency * 0.6) * 100;
        }
        productivityScoreLabel.setText(String.format("%.1f %%", score));
    }

    private void loadEisenhowerChart() {
        eisenhowerChart.getData().clear();
        
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Tâches (Urgence vs Importance)");

        List<Task> tasks = taskDAO.getAllTasks();
        for (Task t : tasks) {
            if (!"DONE".equals(t.getStatus())) {
                XYChart.Data<Number, Number> data = new XYChart.Data<>(t.getUrgency(), t.getImportance());
                series.getData().add(data);
                
                data.nodeProperty().addListener((ov, oldNode, newNode) -> {
                    if (newNode != null) {
                        Tooltip tooltip = new Tooltip(t.getTitle() + "\n(Urg: " + t.getUrgency() + ", Imp: " + t.getImportance() + ")");
                        tooltip.setShowDelay(javafx.util.Duration.ZERO);
                        Tooltip.install(newNode, tooltip);
                    }
                });
            }
        }

        eisenhowerChart.getData().add(series);
    }
}
