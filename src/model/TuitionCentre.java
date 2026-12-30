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
    private String lastError = "";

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
        return studentList.clone();
    }

    public int getStudentCount() {
        return studentCount;
    }

    public TuitionClass[] getClassList() {
        return classList.clone();
    }

    public int getClassCount() {
        return classCount;
    }

    public EnrollmentRecord[] getEnrollmentList() {
        return enrollmentList.clone();
    }

    public int getEnrollmentCount() {
        return enrollmentCount;
    }

    public int getCapacity() {
        return studentList.length;
    }

    // Replace the live arrays only after all three data files pass validation.
    public void replaceData(TuitionCentre loaded) {
        studentList = loaded.getStudentList();
        classList = loaded.getClassList();
        enrollmentList = loaded.getEnrollmentList();
        studentCount = loaded.studentCount;
        classCount = loaded.classCount;
        enrollmentCount = loaded.enrollmentCount;
        lastError = "";
    }

    public String getLastError() {
        return lastError;
    }

    private boolean fail(String message) {
        lastError = message;
        return false;
    }

    // "|" separates the fields in the text files, so it cannot be typed into a field
    private boolean isValidText(String... values) {
        for (String value : values) {
            if (value == null || value.trim().isEmpty() || value.contains("|")
                    || value.contains("\n") || value.contains("\r")) {
                return false;
            }
        }
        return true;
    }

    public void displayInfo() {
        System.out.println("=== " + centreName + " ===");
        System.out.println("Address: " + centreAddress);
    }

    public boolean registerStudent(Student student) {
        if (studentCount >= studentList.length) {
            return fail("Student array is full.");
        }
        if (!isValidText(student.getStudentID(), student.getStudentName(), student.getPhoneNo(), student.getAddress())) {
            return fail("All fields are required and cannot contain '|'.");
        }
        if (student.getAge() <= 0) {
            return fail("Age must be greater than 0.");
        }
        for (int i = 0; i < studentCount; i++) {
            if (studentList[i].getStudentID().equalsIgnoreCase(student.getStudentID())) {
                return fail("Student ID already exists.");
            }
        }
        studentList[studentCount] = student;
        studentCount++;
        return true;
    }

    public boolean createClass(TuitionClass tuitionClass) {
        if (classCount >= classList.length) {
            return fail("Class array is full.");
        }
        if (!isValidText(tuitionClass.getClassID(), tuitionClass.getSubject(), tuitionClass.getLevel(),
                tuitionClass.getTutorName(), tuitionClass.getSchedule())) {
            return fail("All fields are required and cannot contain '|'.");
        }
        if (!Double.isFinite(tuitionClass.getFee()) || tuitionClass.getFee() < 0) {
            return fail("Enter a finite, non-negative fee.");
        }
        if (tuitionClass.getMaxCapacity() <= 0) {
            return fail("Capacity must be greater than 0.");
        }
        for (int i = 0; i < classCount; i++) {
            if (classList[i].getClassID().equalsIgnoreCase(tuitionClass.getClassID())) {
                return fail("Class ID already exists.");
            }
        }
        classList[classCount] = tuitionClass;
        classCount++;
        return true;
    }

    public Student findStudent(String id) {
        for (int i = 0; i < studentCount; i++) {
            if (studentList[i].getStudentID().equalsIgnoreCase(id)) {
                return studentList[i];
            }
        }
        return null;
    }

    public TuitionClass findClass(String id) {
        for (int i = 0; i < classCount; i++) {
            if (classList[i].getClassID().equalsIgnoreCase(id)) {
                return classList[i];
            }
        }
        return null;
    }

    private boolean recordExists(String id) {
        for (int i = 0; i < enrollmentCount; i++) {
            if (enrollmentList[i].getRecordID().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    public boolean enrollStudent(String studentID, String classID) {
        int number = enrollmentCount + 1;
        String id;
        do {
            id = String.format(java.util.Locale.ROOT, "E%03d", number++);
        } while (recordExists(id));
        return addRecord(studentID, classID, "Active", id, java.time.LocalDate.now().toString());
    }

    public boolean restoreEnrollment(String sid, String cid, String status, String id, String date) {
        if (!addRecord(sid, cid, status, id, date)) {
            return false;
        }
        // Loading an existing row is not a new enrollment.
        enrollmentList[enrollmentCount - 1].markSaved();
        return true;
    }

    private boolean addRecord(String sid, String cid, String status, String id, String date) {
        if (enrollmentCount >= enrollmentList.length) {
            return fail("Enrollment array is full.");
        }
        Student foundStudent = findStudent(sid);
        TuitionClass foundClass = findClass(cid);
        if (foundStudent == null || foundClass == null) {
            return fail("Student or class not found.");
        }
        if (!isValidText(id, date) || recordExists(id)) {
            return fail("Invalid or repeated record ID or missing date.");
        }
        EnrollmentRecord record = new EnrollmentRecord(id, date, foundStudent, foundClass);
        if ("Active".equalsIgnoreCase(status)) {
            for (int i = 0; i < enrollmentCount; i++) {
                EnrollmentRecord other = enrollmentList[i];
                if (other.getStudent() == foundStudent && other.getTuitionClass() == foundClass
                        && other.getStatus().equals("Active")) {
                    return fail("Student is already enrolled in this class.");
                }
            }
            if (!foundClass.addStudent()) {
                return fail("Class is full.");
            }
        } else if ("Cancelled".equalsIgnoreCase(status)) {
            record.cancel();
        } else {
            return fail("Unknown enrollment status.");
        }
        enrollmentList[enrollmentCount++] = record;
        return true;
    }

    public boolean updateStudent(String studentID, String name, int age, String phone, String address) {
        if (!isValidText(name, phone, address)) {
            return fail("All fields are required and cannot contain '|'.");
        }
        if (age <= 0) {
            return fail("Age must be greater than 0.");
        }
        for (int i = 0; i < studentCount; i++) {
            if (studentList[i].getStudentID().equalsIgnoreCase(studentID)) {
                studentList[i].setStudentName(name);
                studentList[i].setAge(age);
                studentList[i].setPhoneNo(phone);
                studentList[i].setAddress(address);
                return true;
            }
        }
        return fail("Student not found.");
    }

    public boolean cancelEnrollment(String studentID, String classID) {
        for (int i = 0; i < enrollmentCount; i++) {
            EnrollmentRecord rec = enrollmentList[i];
            if (rec.getStudent().getStudentID().equalsIgnoreCase(studentID)
                    && rec.getTuitionClass().getClassID().equalsIgnoreCase(classID)
                    && rec.getStatus().equalsIgnoreCase("Active")) {
                if (!rec.getTuitionClass().removeStudent()) {
                    return fail("Seat count is inconsistent.");
                }
                rec.cancel();
                return true;
            }
        }
        return fail("Active enrollment not found.");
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
