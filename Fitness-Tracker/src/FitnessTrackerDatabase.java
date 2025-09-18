import java.sql.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.*;

public class FitnessTrackerDatabase {
    private static Connection connection;

    public static Connection getConnection() {
        Connection conn = null;
        try {
            if (connection == null || connection.isClosed()) {
                String url = "jdbc:mysql://127.0.0.1:3306/fitness_tracker";
                String user = "root";
                String password = "mysqlpassword";
                conn = DriverManager.getConnection(url, user, password);
                connection = conn;
            } else {
                conn = connection;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }

    public boolean loginUser(String username, String email) {
        String sql = "SELECT * FROM users WHERE username = ? OR email = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public static boolean createUser(String username, String email) {
        String sql = "INSERT INTO users (username, email) VALUES (?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.executeUpdate();
            System.out.println("Zarejestrowano " + username);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int addExercise(String name, String description) {
        String sql = "INSERT INTO exercises (exercise_name, exercise_description) VALUES (?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    public List<String> getAllExercises() {
        List<String> exercises = new ArrayList<>();
        String sql = "SELECT exercise_name FROM exercises";
        try (Statement stmt = getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                exercises.add(rs.getString("exercise_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exercises;
    }
    public int addWorkout(String workoutName, List<String> exercises, List<Integer> repetitions) {
        try (PreparedStatement ps = getConnection().prepareStatement("INSERT INTO workouts (workout_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, workoutName);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int workoutId = rs.getInt(1);
                for (int i = 0; i < exercises.size(); i++) {
                    String exerciseName = exercises.get(i);
                    int reps = repetitions.get(i);
                    addExerciseToWorkout(workoutId, exerciseName, reps);
                }
                return workoutId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    private void addExerciseToWorkout(int workoutId, String exerciseName, int reps) {
        String sql = "INSERT INTO workout_exercises (workout_id, exercise_id, reps) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            int exerciseId = getExerciseID(exerciseName);
            if (exerciseId != -1) {
                ps.setInt(1, workoutId);
                ps.setInt(2, exerciseId);
                ps.setInt(3, reps);
                ps.executeUpdate();
            } else {
                System.out.println("Nie znaleziono ćwiczenia: " + exerciseName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public int getExerciseID(String exerciseName) {
        String sql = "SELECT exercise_id FROM exercises WHERE exercise_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, exerciseName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("exercise_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    public int getSessionID(String sessionName) {
        String sql = "SELECT session_id FROM training_sessions WHERE session_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, sessionName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("session_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    public List<String> getAllWorkouts() {
        List<String> workouts = new ArrayList<>();
        String sql = "SELECT workout_name FROM workouts";
        try (Statement stmt = getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                workouts.add(rs.getString("workout_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return workouts;
    }

    public boolean removeTrainingSession(String sessionName) {
       String sql = "DELETE FROM training_sessions WHERE session_name = ?";
       try (PreparedStatement ps = getConnection().prepareStatement(sql)){
           ps.setString(1,sessionName);
           return true;
       }
       catch (SQLException e){
           return false;
       }
    }

    public int addTrainingSession(String sessionName, List<String> workouts, List<Integer> weightOrTime) {
        try (PreparedStatement ps = getConnection().prepareStatement("INSERT INTO training_sessions (session_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sessionName);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int sessionId = rs.getInt(1);
                for (int i = 0; i < workouts.size(); i++) {
                    String workoutName = workouts.get(i);
                    int timeOrWeight = weightOrTime.get(i);
                    addWorkoutToSession(sessionId, workoutName, timeOrWeight);
                }
                return sessionId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void addWorkoutToSession(int sessionId, String workoutName, int weightOrTime) {
        String sql = "INSERT INTO session_workouts (session_id, workout_id, value) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            int workoutId = getWorkoutID(workoutName);
            if (workoutId != -1) {
                ps.setInt(1, sessionId);
                ps.setInt(2, workoutId);
                ps.setInt(3, weightOrTime);
                ps.executeUpdate();
            } else {
                System.out.println("Nie znaleziono treningu " + workoutName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getWorkoutID(String workoutName) {
        String sql = "SELECT workout_id FROM workouts WHERE workout_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, workoutName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("workout_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean addGoal(String exerciseName, String goalName, int targetReps, String targetDate) {
        String sql = "INSERT INTO goals (exercise_id, goal_name, target_reps, target_date) " +
                "VALUES ((SELECT exercise_id FROM exercises WHERE exercise_name = ?), ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, exerciseName);
            ps.setString(2, goalName);
            ps.setInt(3, targetReps);
            ps.setString(4, targetDate);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean removeExercise(String exerciseName) {
        String sql = "DELETE FROM exercises WHERE exercise_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, exerciseName);
            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                removeGoalIfExerciseIsLast(exerciseName);
                removeSessionIfTrainingIsEmpty(exerciseName);
                return true;
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    private void removeGoalIfExerciseIsLast(String exerciseName) {
        String checkSql = "SELECT COUNT(*) FROM goals WHERE exercise_id = (SELECT exercise_id FROM exercises WHERE exercise_name = ?)";
        String deleteGoalSql = "DELETE FROM goals WHERE exercise_id = (SELECT exercise_id FROM exercises WHERE exercise_name = ?)";

        try (Connection connection = getConnection()) {
            try (PreparedStatement psCheck = connection.prepareStatement(checkSql)) {
                psCheck.setString(1, exerciseName);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt(1) == 1) {
                    try (PreparedStatement psDeleteGoal = connection.prepareStatement(deleteGoalSql)) {
                        psDeleteGoal.setString(1, exerciseName);
                        psDeleteGoal.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void removeSessionIfTrainingIsEmpty(String exerciseName) {
        String checkSql = "SELECT COUNT(*) FROM session_workouts WHERE workout_id IN (SELECT workout_id FROM workouts WHERE workout_name = ?)";
        String deleteSessionSql = "DELETE FROM training_sessions WHERE session_id NOT IN (SELECT session_id FROM session_workouts)";

        try (Connection connection = getConnection()) {
            try (PreparedStatement psCheck = connection.prepareStatement(checkSql)) {
                psCheck.setString(1, exerciseName);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement psDeleteSession = connection.prepareStatement(deleteSessionSql)) {
                        psDeleteSession.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean removeTraining(String workoutName) {
        String sql = "DELETE FROM workouts WHERE workout_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, workoutName);
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean removeGoal(String goalName) {
        String sql = "DELETE FROM goals WHERE goal_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, goalName);
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<String> getAllTrainingSessions() {
        List<String> sessions = new ArrayList<>();
        String sql = "SELECT session_name FROM training_sessions";
        try (Statement stmt = getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                sessions.add(rs.getString("session_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sessions;
    }

    public List<String> getAllGoals() {
        List<String> goals = new ArrayList<>();
        String sql = "SELECT goal_name FROM goals";
        try (Statement stmt = getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                goals.add(rs.getString("goal_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return goals;
    }

    public Map<Date, Integer> getGoalProgress(String exerciseName) {
        Map<Date, Integer> goalProgress = new HashMap<>();

        String exerciseIdQuery = "SELECT exercise_id FROM exercises WHERE exercise_name = ?";
        int exerciseId = -1;
        try (PreparedStatement stmt = getConnection().prepareStatement(exerciseIdQuery)) {
            stmt.setString(1, exerciseName);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    exerciseId = rs.getInt("exercise_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (exerciseId != -1) {
            String query = "SELECT ts.session_date, SUM(we.reps) AS total_reps " +
                    "FROM training_sessions ts " +
                    "JOIN session_workouts sw ON ts.session_id = sw.session_id " +
                    "JOIN workouts w ON sw.workout_id = w.workout_id " +
                    "JOIN workout_exercises we ON w.workout_id = we.workout_id " +
                    "JOIN exercises e ON we.exercise_id = e.exercise_id " +
                    "WHERE e.exercise_id = ? " +
                    "GROUP BY ts.session_date " +
                    "ORDER BY ts.session_date";

            try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
                stmt.setInt(1, exerciseId);

                try (ResultSet rs = stmt.executeQuery()) {
                    int cumulativeReps = 0;
                    while (rs.next()) {
                        Date sessionDate = rs.getDate("session_date");
                        int reps = rs.getInt("total_reps");

                        cumulativeReps += reps;

                        goalProgress.put(sessionDate, cumulativeReps);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return goalProgress;
    }

    public String getExerciseDetails(String exerciseName) {
        String sql = "SELECT exercise_name, exercise_description FROM exercises WHERE exercise_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, exerciseName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("exercise_name");
                    String type = rs.getString("exercise_description");
                    return "ćwiczenie: " + name + "\nTyp: " + type;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Nie znaleziono ćwiczenia";
    }

    public String getTrainingDetails(String workoutName) {
        String sql = "SELECT w.workout_name, e.exercise_name, we.reps " +
                "FROM workouts w " +
                "JOIN workout_exercises we ON w.workout_id = we.workout_id " +
                "JOIN exercises e ON we.exercise_id = e.exercise_id " +
                "WHERE w.workout_name = ?";

        StringBuilder details = new StringBuilder();
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, workoutName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "Nie znaleziono ćwiczeń w treningu: " + workoutName;
                }
                do {
                    String exerciseName = rs.getString("exercise_name");
                    int reps = rs.getInt("reps");
                    details.append("Ćwiczenie: ").append(exerciseName)
                            .append("\nPowtórzenia: ").append(reps)
                            .append("\n");
                } while (rs.next());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details.length() > 0 ? details.toString() : "Nie znaleziono danych dla treningu:  " + workoutName;
    }

    public String getSessionDetails(String sessionName) {
        String sql = "SELECT ts.session_name, ts.session_date, w.workout_name, e.exercise_name, we.reps, sw.value AS weight " +
                "FROM training_sessions ts " +
                "JOIN session_workouts sw ON ts.session_id = sw.session_id " +
                "JOIN workouts w ON sw.workout_id = w.workout_id " +
                "JOIN workout_exercises we ON w.workout_id = we.workout_id " +
                "JOIN exercises e ON we.exercise_id = e.exercise_id " +
                "WHERE ts.session_name = ? " +
                "ORDER BY ts.session_date";

        StringBuilder details = new StringBuilder();
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, sessionName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.isBeforeFirst()) {
                    details.append("Nie znaleziono danych dla sesji: ").append(sessionName).append("\n");
                } else {
                    while (rs.next()) {
                        String sessionNameResult = rs.getString("session_name");
                        Date sessionDate = rs.getDate("session_date");
                        String workoutName = rs.getString("workout_name");
                        String exerciseName = rs.getString("exercise_name");
                        int reps = rs.getInt("reps");
                        int weight = rs.getInt("weight");

                        details.append("Sesja: ").append(sessionNameResult)
                                .append("\nData: ").append(sessionDate)
                                .append("\nTrening: ").append(workoutName)
                                .append("\nĆwiczenie: ").append(exerciseName)
                                .append("\nPowtórzenia: ").append(reps)
                                .append("\nObciążenie: ").append(weight)
                                .append("\n\n");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details.length() > 0 ? details.toString() : "Nie znaleziono szczegółów.";
    }

    public String getGoalDetails(String goalName) {
        String sql = "SELECT goal_name, target_date, exercise_id, target_reps FROM goals WHERE goal_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, goalName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String goal = rs.getString("goal_name");
                    Date goalDate = rs.getDate("target_date");
                    String exerciseName = getGoalNameByID(rs.getInt("exercise_id"));
                    int repetitions = rs.getInt("target_reps");

                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    String formattedDate = dateFormat.format(goalDate);

                    return "Cel: " + goal + "\nData: " + formattedDate + "\nćwiczenie: " + exerciseName +
                            "\nliczba powtórzeń: " + repetitions;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Nie znaleziono szczegółów.";
    }

    private String getGoalNameByID(int exerciseId) {
        String sql = "SELECT exercise_name FROM exercises WHERE exercise_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, exerciseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("exercise_name");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;

    }
    public boolean updateGoal(String oldGoalName, String newGoalName, int targetReps, String targetDate) {
        String sql = "UPDATE goals SET goal_name = ?, target_reps = ?, target_date = ? WHERE goal_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, newGoalName);
            ps.setInt(2, targetReps);
            ps.setString(3, targetDate);
            ps.setString(4, oldGoalName);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean updateExercise(String oldName, String newName, String newDescription) {
        String sql = "UPDATE exercises SET exercise_name = ?, exercise_description = ? WHERE exercise_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setString(2, newDescription);
            ps.setString(3, oldName);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }
    public String getExerciseNameFromGoal(String goalName) {
        String exerciseName = null;
        String query = "SELECT e.exercise_name " +
                "FROM goals g " +
                "JOIN exercises e ON g.exercise_id = e.exercise_id " +
                "WHERE g.goal_name = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
            stmt.setString(1, goalName);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    exerciseName = rs.getString("exercise_name");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exerciseName;
    }
    public List<String> getExercisesForWorkout(String workoutName) {
        List<String> exercises = new ArrayList<>();
        String sql = """
        SELECT e.exercise_name, we.reps 
        FROM workout_exercises we
        JOIN exercises e ON we.exercise_id = e.exercise_id
        JOIN workouts w ON we.workout_id = w.workout_id
        WHERE w.workout_name = ?
    """;

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, workoutName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String exercise = rs.getString("exercise_name");
                    int reps = rs.getInt("reps");
                    exercises.add(exercise + " (" + reps + " reps)");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exercises;
    }
    public boolean updateWorkout(String originalWorkoutName, String updatedName, List<String> exercises, List<Integer> repetitions) {
        String updateWorkoutSQL = "UPDATE workouts SET workout_name = ? WHERE workout_name = ?";
        String deleteExercisesSQL = "DELETE FROM workout_exercises WHERE workout_id = ?";
        int workoutId = -1;

        try (Connection conn = getConnection();
             PreparedStatement updateWorkoutStmt = conn.prepareStatement(updateWorkoutSQL);
             PreparedStatement deleteExercisesStmt = conn.prepareStatement(deleteExercisesSQL)) {

            conn.setAutoCommit(false);

            workoutId = getWorkoutID(originalWorkoutName);
            if (workoutId == -1) {
                System.out.println("Workout not found: " + originalWorkoutName);
                conn.rollback();
                return false;
            }

            updateWorkoutStmt.setString(1, updatedName);
            updateWorkoutStmt.setString(2, originalWorkoutName);
            updateWorkoutStmt.executeUpdate();

            deleteExercisesStmt.setInt(1, workoutId);
            deleteExercisesStmt.executeUpdate();
            for (int i = 0; i < exercises.size(); i++) {
                String exerciseName = exercises.get(i);
                int reps = repetitions.get(i);
                addExerciseToWorkout(workoutId, exerciseName, reps);
            }
            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (workoutId != -1) {
                    System.out.println("Rolling back updates for workout: " + originalWorkoutName);
                    getConnection().rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
        }
        return false;
    }
    public String getExerciseDescription(String name) {
        String sql = "SELECT exercise_description FROM exercises WHERE exercise_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("exercise_description");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public boolean updateTrainingSession(String oldSessionName, String newSessionName, List<String> workouts, List<Integer> weightOrTime) {
        try {
            int sessionId = getSessionID(oldSessionName);
            if (sessionId == -1) {
                return false;
            }

            String updateSessionNameSql = "UPDATE training_sessions SET session_name = ? WHERE session_id = ?";
            try (PreparedStatement updatePs = getConnection().prepareStatement(updateSessionNameSql)) {
                updatePs.setString(1, newSessionName);
                updatePs.setInt(2, sessionId);
                updatePs.executeUpdate();
            }
            String deleteWorkoutsSql = "DELETE FROM session_workouts WHERE session_id = ?";
            try (PreparedStatement deletePs = getConnection().prepareStatement(deleteWorkoutsSql)) {
                deletePs.setInt(1, sessionId);
                deletePs.executeUpdate();
            }

            for (int i = 0; i < workouts.size(); i++) {
                String workoutName = workouts.get(i);
                int timeOrWeight = weightOrTime.get(i);
                addWorkoutToSession(sessionId, workoutName, timeOrWeight);
            }

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


}
