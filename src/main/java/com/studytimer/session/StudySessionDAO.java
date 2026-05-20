    package com.studytimer.session;

    import com.studytimer.database.DatabaseConnection;

    import java.sql.*;
    import java.util.ArrayList;
    import java.util.List;


    public class StudySessionDAO {
        private Connection connection;

        public StudySessionDAO() {
            this.connection = DatabaseConnection.getInstance();
        }

        // Used for testing with in-memory database
        public StudySessionDAO(Connection connection) {
            this.connection = connection;
        }

        private Connection getConnection() {
            return connection;
        }

        public void createTable() {
            System.out.println("Creating study_sessions table...");
            String sql = """
            CREATE TABLE IF NOT EXISTS study_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                duration INTEGER NOT NULL,
                timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id)
            );
            """;

            try (Statement stmt = getConnection().createStatement()){
                stmt.execute(sql);
            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
        }
        public void insert(StudySession session){
            String sql = """
                    INSERT INTO study_sessions
                    (user_id, duration)
                    VALUES (?,?)
                    """;

            try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
                stmt.setInt(1, session.getUserId());
                stmt.setInt(2, session.getDuration());

                stmt.executeUpdate();
            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
        }
        public void update(StudySession session) {
            String sql = """
                    UPDATE study_sessions
                    SET user_id = ?, duration = ?
                    WHERE id = ?
                    """;
            try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
                stmt.setInt(1, session.getUserId());
                stmt.setInt(2, session.getDuration());
                stmt.setInt(3, session.getId());

                stmt.executeUpdate();
            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
        }
        public void delete(int id) {
            String sql = "DELETE FROM study_sessions WHERE id = ?";

            try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
        }

        public List<StudySession> getAll() {

            List<StudySession> sessions = new ArrayList<>();

            String sql = "SELECT * FROM study_sessions";

            try (Statement stmt = getConnection().createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    sessions.add(mapRowToStudySession(rs));
                }

            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }

            return sessions;
        }


        public StudySession getById(int id) {
            String sql = "SELECT * FROM study_sessions WHERE id = ?";

            try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
                stmt.setInt(1, id);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return mapRowToStudySession(rs);
                }

            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }

            return null;
        }

        private StudySession mapRowToStudySession(ResultSet rs) throws SQLException {
            return new StudySession(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("duration"),
                    rs.getString("timestamp")
            );

        }


    }

