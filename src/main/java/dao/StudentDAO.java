package dao;

import database.DatabaseConnection;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the Student entity.
 *
 * Handles all database operations related to students:
 *   - getAllStudents()
 *   - addStudent()
 *   - updateStudent()
 *   - deleteStudent()
 *   - searchStudents()
 *
 * All queries use PreparedStatements to prevent SQL injection.
 * No SQL lives outside this class.
 */
public class StudentDAO {

    // ─── SQL Queries ─────────────────────────────────────────────────────────

    private static final String SQL_GET_ALL =
            "SELECT id, first_name, last_name, email, department, age " +
            "FROM students ORDER BY id ASC";

    private static final String SQL_INSERT =
            "INSERT INTO students (first_name, last_name, email, department, age) " +
            "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE students SET first_name=?, last_name=?, email=?, department=?, age=? " +
            "WHERE id=?";

    private static final String SQL_DELETE =
            "DELETE FROM students WHERE id=?";

    private static final String SQL_SEARCH =
            "SELECT id, first_name, last_name, email, department, age FROM students " +
            "WHERE LOWER(first_name) LIKE LOWER(?) " +
            "   OR LOWER(last_name)  LIKE LOWER(?) " +
            "   OR LOWER(department) LIKE LOWER(?) " +
            "ORDER BY id ASC";

    // ─── CRUD Methods ─────────────────────────────────────────────────────────

    /**
     * Fetches all students from the database.
     *
     * @return list of all Student objects
     * @throws SQLException on database error
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(SQL_GET_ALL)) {

            while (rs.next()) {
                students.add(mapRow(rs));
            }
        }
        return students;
    }

    /**
     * Inserts a new student record into the database.
     *
     * @param student the Student object to insert (id is ignored — DB auto-generates it)
     * @return true if the row was inserted successfully, false otherwise
     * @throws SQLException on database error
     */
    public boolean addStudent(Student student) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getDepartment());
            ps.setInt   (5, student.getAge());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Updates an existing student record identified by its id.
     *
     * @param student the Student object with updated values (must have a valid id)
     * @return true if the row was updated successfully, false otherwise
     * @throws SQLException on database error
     */
    public boolean updateStudent(Student student) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getDepartment());
            ps.setInt   (5, student.getAge());
            ps.setInt   (6, student.getId());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Deletes a student record by id.
     *
     * @param studentId the id of the student to delete
     * @return true if the row was deleted successfully, false otherwise
     * @throws SQLException on database error
     */
    public boolean deleteStudent(int studentId) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, studentId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Searches students by first name, last name, or department.
     * The search is case-insensitive and uses a partial match (LIKE %keyword%).
     *
     * @param keyword the search term
     * @return list of matching Student objects
     * @throws SQLException on database error
     */
    public List<Student> searchStudents(String keyword) throws SQLException {
        List<Student> students = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();

        // Wrap keyword with wildcards for partial matching
        String pattern = "%" + keyword + "%";

        try (PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        }
        return students;
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    /**
     * Maps a single ResultSet row to a Student object.
     * Centralizes column name references so they only need updating here.
     *
     * @param rs the ResultSet positioned at the current row
     * @return a populated Student object
     * @throws SQLException if a column cannot be read
     */
    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt   ("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getInt   ("age")
        );
    }
}
