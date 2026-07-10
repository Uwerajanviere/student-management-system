package model;

/**
 * Model class representing a Student entity.
 * Maps directly to the 'students' table in the database.
 * Follows OOP encapsulation — all fields are private with getters/setters.
 */
public class Student {

    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private int age;

    // ─── Constructors ────────────────────────────────────────────────────────

    /**
     * Default no-arg constructor (used when building a new student from the form).
     */
    public Student() {}

    /**
     * Full constructor (used when loading students from the database).
     */
    public Student(int id, String firstName, String lastName,
                   String email, String department, int age) {
        this.id         = id;
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.department = department;
        this.age        = age;
    }

    /**
     * Constructor without ID (used when inserting a new student — DB generates the ID).
     */
    public Student(String firstName, String lastName,
                   String email, String department, int age) {
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.department = department;
        this.age        = age;
    }

    // ─── Getters ─────────────────────────────────────────────────────────────

    public int getId()           { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getEmail()     { return email; }
    public String getDepartment(){ return department; }
    public int getAge()          { return age; }

    // ─── Setters ─────────────────────────────────────────────────────────────

    public void setId(int id)                  { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }
    public void setEmail(String email)         { this.email = email; }
    public void setDepartment(String department){ this.department = department; }
    public void setAge(int age)                { this.age = age; }

    // ─── Utility ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Student{id=" + id
                + ", firstName='" + firstName + '\''
                + ", lastName='"  + lastName  + '\''
                + ", email='"     + email     + '\''
                + ", department='"+ department+ '\''
                + ", age="        + age       + '}';
    }
}
