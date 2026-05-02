package com.studytimer.session;

import com.studytimer.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class StudySessionDAO {
    private Connection connection;

    public StudySessionDAO() {
        connection = DatabaseConnection.getInstance();
    }

    public void createTable() {
        String sql = """
                """;

    }
}
