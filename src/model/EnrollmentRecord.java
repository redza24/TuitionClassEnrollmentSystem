package model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.time.LocalDate;

public class EnrollmentRecord extends Record {
    private Student student;
    private TuitionClass tuitionClass;
    private String status;
    private boolean changed = true;

    public EnrollmentRecord(String recordID, String recordDate, Student student, TuitionClass tuitionClass) {
        super(recordID, recordDate);
        this.student = student;
        this.tuitionClass = tuitionClass;
        this.status = "Active";
    }

    public Student getStudent() {
        return student;
    }

    public TuitionClass getTuitionClass() {
        return tuitionClass;
    }

    public String getStatus() {
        return status;
    }

    void cancel() {
        status = "Cancelled";
        changed = true;
    }

    public boolean hasChanged() {
        return changed;
    }

    public void markSaved() {
        changed = false;
    }

    // The file manager supplies a temporary copy of the history file.
    @Override
    public void saveRecord(BufferedWriter out) throws IOException {
        out.write(LocalDate.now() + "|" + recordID + "|" + student.getStudentID()
                + "|" + tuitionClass.getClassID() + "|" + status);
        out.newLine();
    }

    @Override
    public void displayRecord() {
        super.displayRecord();
        System.out.println("Student: " + student.getStudentName() + " (" + student.getStudentID() + ")"
                + " | Class: " + tuitionClass.getSubject() + " (" + tuitionClass.getClassID() + ")"
                + " | Status: " + status);
    }
}
