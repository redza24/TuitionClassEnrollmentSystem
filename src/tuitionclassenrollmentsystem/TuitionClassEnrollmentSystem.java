package tuitionclassenrollmentsystem;

import java.util.Scanner;
import model.Staff;
import model.Student;
import model.TuitionCentre;
import model.TuitionClass;
import report.EnrollmentReport;
import report.Report;
import search.Searchable;
import search.ClassSearch;
import search.StudentSearch;
import storage.FileManage;

public class TuitionClassEnrollmentSystem {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        TuitionCentre centre = new TuitionCentre("UMPSA Tuition Centre", "Pekan, Pahang", 50);
        Staff staff = new Staff("admin", "1234", "ST01", "Coordinator");
        FileManage fileManage = new FileManage();

        boolean loggedIn = false;
        while (!loggedIn) {
            clearScreen();
            System.out.println("=== Staff Login ===");
            System.out.print("Username: ");
            String user = input.nextLine().trim();
            System.out.print("Password: ");
            String pass = input.nextLine();

            if (staff.login(user, pass)) {
                loggedIn = true;
                if (!fileManage.loadAll(centre)) {
                    System.out.println("Cannot load data. " + fileManage.getLastError());
                    return;
                }
                System.out.println("Login successful! Welcome, " + staff.getUsername() + ".");
                pause(input);
            } else {
                System.out.println("Invalid username or password. Try again.");
                pause(input);
            }
        }

        // Menu Screen
        int choice = -1;
        while (choice != 0) {
            clearScreen();
            System.out.println("=== Tuition Class Enrollment System ===");
            System.out.println("1. Register New Student");
            System.out.println("2. Create Tuition Class");
            System.out.println("3. Enroll Student in Class");
            System.out.println("4. Update Student Information");
            System.out.println("5. Cancel Enrollment");
            System.out.println("6. Search Student or Class");
            System.out.println("7. View All Enrollments");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            try {
                choice = Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                pause(input);
                continue;
            }

            switch (choice) {
                case 1: {
                    // Register new student
                    clearScreen();
                    System.out.println("=== Register New Student ===");
                    System.out.print("Student ID: ");
                    String id = input.nextLine().trim();
                    System.out.print("Name: ");
                    String name = input.nextLine().trim();
                    System.out.print("Age: ");
                    int age = readInt(input, "");
                    System.out.print("Phone: ");
                    String phone = input.nextLine().trim();
                    System.out.print("Address: ");
                    String address = input.nextLine().trim();
                    finish(centre.registerStudent(new Student(id, name, age, phone, address)), centre, fileManage, "Student registered!");
                    pause(input);
                    break;
                }
                case 2: {
                    // Create new class
                    clearScreen();
                    System.out.println("=== Create Tuition Class ===");
                    System.out.print("Class ID: ");
                    String cid = input.nextLine().trim();
                    System.out.print("Subject: ");
                    String subject = input.nextLine().trim();
                    System.out.print("Level: ");
                    String level = input.nextLine().trim();
                    System.out.print("Tutor Name: ");
                    String tutor = input.nextLine().trim();
                    System.out.print("Schedule: ");
                    String schedule = input.nextLine().trim();
                    System.out.print("Fee: ");
                    double fee = readDouble(input, "");
                    System.out.print("Max Capacity: ");
                    int cap = readInt(input, "");
                    finish(centre.createClass(new TuitionClass(cid, subject, level, tutor, schedule, fee, cap)), centre, fileManage, "Class created!");
                    pause(input);
                    break;
                }
                case 3: {
                    // Enroll student in class
                    clearScreen();
                    System.out.println("=== Enroll Student in Class ===");
                    System.out.print("Student ID: ");
                    String sid = input.nextLine().trim();
                    System.out.print("Class ID: ");
                    String cid = input.nextLine().trim();
                    finish(centre.enrollStudent(sid, cid), centre, fileManage, "Enrollment confirmed!");
                    pause(input);
                    break;
                }
                case 4: {
                    // Update student information
                    clearScreen();
                    System.out.println("=== Update Student Information ===");
                    System.out.print("Student ID to update: ");
                    String sid = input.nextLine().trim();
                    Student current = centre.findStudent(sid);
                    if (current == null) {
                        System.out.println("Student not found.");
                        pause(input);
                        break;
                    }
                    current.displayInfo();
                    System.out.print("New Name: ");
                    String name = input.nextLine().trim();
                    System.out.print("New Age: ");
                    int age = readInt(input, "");
                    System.out.print("New Phone: ");
                    String phone = input.nextLine().trim();
                    System.out.print("New Address: ");
                    String address = input.nextLine().trim();
                    finish(centre.updateStudent(sid, name, age, phone, address), centre, fileManage, "Student updated!");
                    pause(input);
                    break;
                }
                case 5: {
                    // Cancel student enrollment
                    clearScreen();
                    System.out.println("=== Cancel Enrollment ===");
                    System.out.print("Student ID: ");
                    String sid = input.nextLine().trim();
                    System.out.print("Class ID: ");
                    String cid = input.nextLine().trim();
                    System.out.print("Any unpaid fees must be settled first. Confirm cancellation (y/n)? ");
                    String confirm = input.nextLine().trim();
                    if (confirm.equalsIgnoreCase("y")) {
                        finish(centre.cancelEnrollment(sid, cid), centre, fileManage, "Enrollment cancelled!");
                    } else {
                        System.out.println("Enrollment unchanged.");
                    }
                    pause(input);
                    break;
                }
                case 6:
                    // Search for a student or class
                    clearScreen();
                    System.out.println("=== Search Student or Class ===");
                    System.out.print("Search (1 = Student, 2 = Class): ");
                    String type = input.nextLine().trim();
                    System.out.print("Keyword: ");
                    String keyword = input.nextLine().trim();
                    System.out.println();
                    Searchable search;
                    if (type.equals("1")) {
                        search = new StudentSearch(centre);
                    } else if (type.equals("2")) {
                        search = new ClassSearch(centre);
                    } else {
                        System.out.println("Invalid search type.");
                        pause(input);
                        break;
                    }
                    if (keyword.isEmpty()) {
                        System.out.println("Enter a search keyword.");
                    } else {
                        search.search(keyword);
                    }
                    pause(input);
                    break;
                case 7:
                    // List all enrollments
                    clearScreen();
                    Report report = new EnrollmentReport(centre);
                    report.displayReport();
                    pause(input);
                    break;
                case 0:
                    // Exit system
                    clearScreen();
                    System.out.println("Exiting system. Bye!");
                    break;
                default:
                    System.out.println("Invalid choice.");
                    pause(input);
                    break;
            }
        }

        input.close();
    }

    private static void finish(boolean accepted, TuitionCentre centre, FileManage files, String success) {
        if (!accepted) {
            System.out.println(centre.getLastError());
        } else if (!files.saveAll(centre)) {
            System.out.println(files.getLastError());
        } else {
            System.out.println(success);
        }
    }

    // Asks again until a whole number is typed
    private static int readInt(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a whole number: ");
            }
        }
    }

    // Asks again until a number is typed
    private static double readDouble(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a number: ");
            }
        }
    }

    private static void clearScreen() {
        System.out.println();
    }

    private static void pause(Scanner input) {
        System.out.print("\nPress Enter to continue...");
        input.nextLine();
    }

}
