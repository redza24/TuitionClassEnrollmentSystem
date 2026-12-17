package model;

public class TuitionCentre {

    private String centreName;
    private String centreAddress;
    private Student[] studentList;
    private TuitionClass[] classList;
    private EnrollmentRecord[] enrollmentList;
    private int studentCount;
    private int classCount;
    private int enrollmentCount;

    public TuitionCentre(String centreName, String centreAddress, int capacity) {
        this.centreName = centreName;
        this.centreAddress = centreAddress;
        this.studentList = new Student[capacity];
        this.classList = new TuitionClass[capacity];
        this.enrollmentList = new EnrollmentRecord[capacity];
        this.studentCount = 0;
        this.classCount = 0;
        this.enrollmentCount = 0;
    }

    public String getCentreName() {
        return centreName;
    }

    public String getCentreAddress() {
        return centreAddress;
    }

    public Student[] getStudentList() {
        return studentList;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public TuitionClass[] getClassList() {
        return classList;
    }

    public int getClassCount() {
        return classCount;
    }

    public void setClassCount(int classCount) {
        this.classCount = classCount;
    }

    public EnrollmentRecord[] getEnrollmentList() {
        return enrollmentList;
    }

    public int getEnrollmentCount() {
        return enrollmentCount;
    }

    public void setEnrollmentCount(int enrollmentCount) {
        this.enrollmentCount = enrollmentCount;
    }

    public void displayInfo() {
        System.out.println("=== " + centreName + " ===");
        System.out.println("Address: " + centreAddress);
    }

    public boolean registerStudent(Student student) {
        if (studentCount >= studentList.length) {
            System.out.println("Student array is full.");
            return false;
        }
        for (int i = 0; i < studentCount; i++) {
            if (studentList[i].getStudentID().equalsIgnoreCase(student.getStudentID())) {
                System.out.println("Student ID already exists.");
                return false;
            }
        }
        studentList[studentCount] = student;
        studentCount++;
        return true;
    }

    public boolean createClass(TuitionClass tuitionClass) {
        if (classCount >= classList.length) {
            System.out.println("Class array is full.");
            return false;
        }
        if (tuitionClass.getMaxCapacity() <= 0) {
            System.out.println("Capacity must be greater than 0.");
            return false;
        }
        for (int i = 0; i < classCount; i++) {
            if (classList[i].getClassID().equalsIgnoreCase(tuitionClass.getClassID())) {
                System.out.println("Class ID already exists.");
                return false;
            }
        }
        classList[classCount] = tuitionClass;
        classCount++;
        return true;
    }

    public boolean enrollStudent(String studentID, String classID) {
        if (enrollmentCount >= enrollmentList.length) {
            System.out.println("Enrollment array is full.");
            return false;
        }
        Student foundStudent = null;
        for (int i = 0; i < studentCount; i++) {
            if (studentList[i].getStudentID().equalsIgnoreCase(studentID)) {
                foundStudent = studentList[i];
                break;
            }
        }
        TuitionClass foundClass = null;
        for (int i = 0; i < classCount; i++) {
            if (classList[i].getClassID().equalsIgnoreCase(classID)) {
                foundClass = classList[i];
                break;
            }
        }
        if (foundStudent == null || foundClass == null) {
            System.out.println("Student or class not found.");
            return false;
        }
        for (int i = 0; i < enrollmentCount; i++) {
            if (enrollmentList[i].getStudent().getStudentID().equalsIgnoreCase(studentID)
                    && enrollmentList[i].getTuitionClass().getClassID().equalsIgnoreCase(classID)
                    && enrollmentList[i].getStatus().equalsIgnoreCase("Active")) {
                System.out.println("Student is already enrolled in this class.");
                return false;
            }
        }
        if (!foundClass.hasAvailableSeat()) {
            System.out.println("Class is full.");
            return false;
        }
        foundClass.addStudent();
        enrollmentList[enrollmentCount] = new EnrollmentRecord(foundStudent, foundClass);
        enrollmentCount++;
        return true;
    }

    public boolean updateStudent(String studentID, String name, int age, String phone, String address) {
        for (int i = 0; i < studentCount; i++) {
            if (studentList[i].getStudentID().equalsIgnoreCase(studentID)) {
                studentList[i].setStudentName(name);
                studentList[i].setAge(age);
                studentList[i].setPhoneNo(phone);
                studentList[i].setAddress(address);
                return true;
            }
        }
        System.out.println("Student not found.");
        return false;
    }

    public boolean cancelEnrollment(String studentID, String classID) {
        for (int i = 0; i < enrollmentCount; i++) {
            EnrollmentRecord rec = enrollmentList[i];
            if (rec.getStudent().getStudentID().equalsIgnoreCase(studentID)
                    && rec.getTuitionClass().getClassID().equalsIgnoreCase(classID)
                    && rec.getStatus().equalsIgnoreCase("Active")) {
                rec.setStatus("Cancelled");
                rec.getTuitionClass().removeStudent();
                return true;
            }
        }
        System.out.println("Active enrollment not found.");
        return false;
    }

    public void viewAllEnrollments() {
        if (enrollmentCount == 0) {
            System.out.println("No enrollment records available.");
            return;
        }
        for (int i = 0; i < enrollmentCount; i++) {
            System.out.print((i + 1) + ". ");
            enrollmentList[i].displayRecord();
        }
    }
}
