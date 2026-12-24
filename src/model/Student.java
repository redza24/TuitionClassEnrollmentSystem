package model;

public class Student {

    private String studentID;
    private String studentName;
    private int age;
    private String phoneNo;
    private String address;

    public Student(String studentID, String studentName, int age, String phoneNo, String address) {
        this.studentID = studentID.trim().toUpperCase();
        this.studentName = studentName;
        this.age = age;
        this.phoneNo = phoneNo;
        this.address = address;
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void displayInfo() {
        System.out.println("ID: " + studentID + " | Name: " + studentName
                + " | Age: " + age + " | Phone: " + phoneNo + " | Address: " + address);
    }
}
