package tuitionclassenrollmentsystem;

import java.util.Scanner;
import model.Staff;
import model.Student;
import model.TuitionCentre;
import model.TuitionClass;
import report.EnrollmentReport;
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
            String user = input.nextLine();
            System.out.print("Password: ");
            String pass = input.nextLine();

            if (staff.login(user, pass)) {
                loggedIn = true;
                fileManage.loadAll(centre);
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
                choice = Integer.parseInt(input.nextLine());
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
                    String id = input.nextLine();
                    System.out.print("Name: ");
                    String name = input.nextLine();
                    System.out.print("Age: ");
                    int age = Integer.parseInt(input.nextLine());
                    System.out.print("Phone: ");
                    String phone = input.nextLine();
                    System.out.print("Address: ");
                    String address = input.nextLine();
                    if (centre.registerStudent(new Student(id, name, age, phone, address))) {
                        fileManage.saveAll(centre);
                        System.out.println("Student registered!");
                    }
                    pause(input);
                    break;
                }
                case 2: {
                    // Create new class
                    clearScreen();
                    System.out.println("=== Create Tuition Class ===");
                    System.out.print("Class ID: ");
                    String cid = input.nextLine();
                    System.out.print("Subject: ");
                    String subject = input.nextLine();
                    System.out.print("Level: ");
                    String level = input.nextLine();
                    System.out.print("Tutor Name: ");
                    String tutor = input.nextLine();
                    System.out.print("Schedule: ");
                    String schedule = input.nextLine();
                    System.out.print("Fee: ");
                    double fee = Double.parseDouble(input.nextLine());
                    System.out.print("Max Capacity: ");
                    int cap = Integer.parseInt(input.nextLine());
                    if (centre.createClass(new TuitionClass(cid, subject, level, tutor, schedule, fee, cap))) {
                        fileManage.saveAll(centre);
                        System.out.println("Class created!");
                    }
                    pause(input);
                    break;
                }
                case 3: {
                    // Enroll student in class
                    clearScreen();
                    System.out.println("=== Enroll Student in Class ===");
                    System.out.print("Student ID: ");
                    String sid = input.nextLine();
                    System.out.print("Class ID: ");
                    String cid = input.nextLine();
                    if (centre.enrollStudent(sid, cid)) {
                        fileManage.saveAll(centre);
                        System.out.println("Enrollment confirmed!");
                    }
                    pause(input);
                    break;
                }
                case 4: {
                    // Update student information
                    clearScreen();
                    System.out.println("=== Update Student Information ===");
                    System.out.print("Student ID to update: ");
                    String sid = input.nextLine();
                    System.out.print("New Name: ");
                    String name = input.nextLine();
                    System.out.print("New Age: ");
                    int age = Integer.parseInt(input.nextLine());
                    System.out.print("New Phone: ");
                    String phone = input.nextLine();
                    System.out.print("New Address: ");
                    String address = input.nextLine();
                    if (centre.updateStudent(sid, name, age, phone, address)) {
                        fileManage.saveAll(centre);
                        System.out.println("Student updated!");
                    }
                    pause(input);
                    break;
                }
                case 5: {
                    // Cancel student enrollment
                    clearScreen();
                    System.out.println("=== Cancel Enrollment ===");
                    System.out.print("Student ID: ");
                    String sid = input.nextLine();
                    System.out.print("Class ID: ");
                    String cid = input.nextLine();
                    System.out.print("Confirm cancellation (y/n)? ");
                    String confirm = input.nextLine();
                    if (confirm.equalsIgnoreCase("y") && centre.cancelEnrollment(sid, cid)) {
                        fileManage.saveAll(centre);
                        System.out.println("Enrollment cancelled!");
                    }
                    pause(input);
                    break;
                }
                case 6:
                    // Search for a student or class
                    clearScreen();
                    System.out.println("=== Search Student or Class ===");
                    System.out.print("Search (1 = Student, 2 = Class): ");
                    String type = input.nextLine();
                    System.out.print("Keyword: ");
                    String keyword = input.nextLine();
                    System.out.println();
                    if (type.equals("1")) {
                        new StudentSearch(centre).search(keyword);
                    } else if (type.equals("2")) {
                        new ClassSearch(centre).search(keyword);
                    } else {
                        System.out.println("Invalid search type.");
                    }
                    pause(input);
                    break;
                case 7:
                    // List all enrollments
                    clearScreen();
                    new EnrollmentReport(centre).displayReport();
                    pause(input);
                    break;
                case 0:
                    // Exit system
                    clearScreen();
                    fileManage.saveAll(centre);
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

    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
        for (int i = 0; i < 35; i++) {
            System.out.println();
        }
    }

    private static void pause(Scanner input) {
        System.out.print("\nPress Enter to continue...");
        input.nextLine();
    }

}
