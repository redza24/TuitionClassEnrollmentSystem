package model;

public class TuitionClass {

    private String classID;
    private String subject;
    private String level;
    private String tutorName;
    private String schedule;
    private double fee;
    private int maxCapacity;
    private int enrolledCount;

    public TuitionClass(String classID, String subject, String level, String tutorName,
            String schedule, double fee, int maxCapacity) {
        this.classID = classID.trim().toUpperCase();
        this.subject = subject;
        this.level = level;
        this.tutorName = tutorName;
        this.schedule = schedule;
        this.fee = fee;
        this.maxCapacity = maxCapacity;
        this.enrolledCount = 0;
    }

    public boolean hasAvailableSeat() {
        return enrolledCount < maxCapacity;
    }

    public boolean addStudent() {
        if (hasAvailableSeat()) {
            enrolledCount++;
            return true;
        }
        return false;
    }

    public boolean removeStudent() {
        if (enrolledCount > 0) {
            enrolledCount--;
            return true;
        }
        return false;
    }

    public String getClassID() {
        return classID;
    }

    public void setClassID(String classID) {
        this.classID = classID;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getTutorName() {
        return tutorName;
    }

    public void setTutorName(String tutorName) {
        this.tutorName = tutorName;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void displayInfo() {
        System.out.println("Class ID: " + classID + " | Subject: " + subject
                + " | Level: " + level + " | Tutor: " + tutorName
                + " | Schedule: " + schedule + " | Fee: " + fee
                + " | Seats: " + enrolledCount + "/" + maxCapacity);
    }
}
