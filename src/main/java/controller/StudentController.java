package controller;

import dao.StudentDAO;
import model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller class — the bridge between the UI and the DAO layer.
 *
 * The UI (Main.java) talks ONLY to this class.
 * This class talks ONLY to StudentDAO.
 * This enforces MVC separation: View → Controller → DAO → Database.
 *
 * Responsibilities:
 *   - Validate user input before it reaches the database
 *   - Delegate database operations to StudentDAO
 *   - Return results or throw descriptive exceptions back to the UI
 */
public class StudentController {

    private final StudentDAO studentDAO;

    /**
     * Constructor — creates a new StudentDAO instance.
     */
    public StudentController() {
        this.studentDAO = new StudentDAO();
    }

    // ─── Read ─────────────────────────────────────────────────────────────────

    /**
     * Returns all students from the database.
     *
     * @return list of all Students
     * @throws SQLException on database error
     */
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    /**
     * Searches students by a keyword (first name, last name, or department).
     *
     * @param keyword the search term (must not be null or blank)
     * @return list of matching Students
     * @throws SQLException on database error
     * @throws IllegalArgumentException if keyword is null
     */
    public List<Student> searchStudents(String keyword) throws SQLException {
        if (keyword == null) {
            throw new IllegalArgumentException("Search keyword cannot be null.");
        }
        return studentDAO.searchStudents(keyword.trim());
    }

    // ─── Create ───────────────────────────────────────────────────────────────

    /**
     * Validates input and adds a new student.
     *
     * @param firstName  student's first name
     * @param lastName   student's last name
     * @param email      student's email
     * @param department student's department
     * @param ageText    student's age as a String (will be parsed and validated)
     * @throws IllegalArgumentException if any field is invalid
     * @throws SQLException on database error
     */
    public void addStudent(String firstName, String lastName,
                           String email, String department,
                           String ageText) throws IllegalArgumentException, SQLException {

        // Reuse shared validation
        int age = validateAndParse(firstName, lastName, email, department, ageText);

        Student student = new Student(
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                department.trim(),
                age
        );
        studentDAO.addStudent(student);
    }

    // ─── Update ───────────────────────────────────────────────────────────────

    /**
     * Validates input and updates an existing student.
     *
     * @param id         the id of the student to update
     * @param firstName  updated first name
     * @param lastName   updated last name
     * @param email      updated email
     * @param department updated department
     * @param ageText    updated age as a String
     * @throws IllegalArgumentException if any field is invalid or id is missing
     * @throws SQLException on database error
     */
    public void updateStudent(int id, String firstName, String lastName,
                              String email, String department,
                              String ageText) throws IllegalArgumentException, SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("Please select a student from the table to update.");
        }

        int age = validateAndParse(firstName, lastName, email, department, ageText);

        Student student = new Student(id,
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                department.trim(),
                age
        );
        studentDAO.updateStudent(student);
    }

    // ─── Delete ───────────────────────────────────────────────────────────────

    /**
     * Deletes a student by id.
     *
     * @param id the id of the student to delete
     * @throws IllegalArgumentException if no student is selected
     * @throws SQLException on database error
     */
    public void deleteStudent(int id) throws IllegalArgumentException, SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Please select a student from the table to delete.");
        }
        studentDAO.deleteStudent(id);
    }

    // ─── Validation Helper ────────────────────────────────────────────────────

    /**
     * Validates all form fields and parses the age.
     * Called by both addStudent() and updateStudent().
     *
     * @return parsed integer age
     * @throws IllegalArgumentException with a descriptive message if any field is invalid
     */
    private int validateAndParse(String firstName, String lastName,
                                 String email, String department,
                                 String ageText) throws IllegalArgumentException {

        if (isBlank(firstName))  throw new IllegalArgumentException("First Name cannot be empty.");
        if (isBlank(lastName))   throw new IllegalArgumentException("Last Name cannot be empty.");
        if (isBlank(email))      throw new IllegalArgumentException("Email cannot be empty.");
        if (isBlank(department)) throw new IllegalArgumentException("Department cannot be empty.");
        if (isBlank(ageText))    throw new IllegalArgumentException("Age cannot be empty.");

        if (!email.trim().contains("@")) {
            throw new IllegalArgumentException("Email must contain '@' (e.g., user@example.com).");
        }

        int age;
        try {
            age = Integer.parseInt(ageText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Age must be a valid integer (e.g., 20).");
        }

        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        }

        return age;
    }

    /**
     * Returns true if the string is null or contains only whitespace.
     */
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
