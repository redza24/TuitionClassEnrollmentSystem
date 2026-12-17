package model;

public class EnrollmentRecord {
    private Student student;
    private TuitionClass tuitionClass;
    private String status;

    public EnrollmentRecord(Student student, TuitionClass tuitionClass) {
        this.student = student;
        this.tuitionClass = tuitionClass;
        this.status = "Active";
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public TuitionClass getTuitionClass() {
        return tuitionClass;
    }

    public void setTuitionClass(TuitionClass tuitionClass) {
        this.tuitionClass = tuitionClass;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void saveRecord() {
        // Placeholder 
    }

    public void displayRecord() {
        System.out.println("Student: " + student.getStudentName() + " (" + student.getStudentID() + ")"
                + " | Class: " + tuitionClass.getSubject() + " (" + tuitionClass.getClassID() + ")"
                + " | Status: " + status);
    }
}