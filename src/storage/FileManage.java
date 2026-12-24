package storage;

import java.io.*;
import model.*;

public class FileManage {

    public void saveAll(TuitionCentre centre) {
        // Save students data
        try (PrintWriter out = new PrintWriter(new FileWriter("students.txt"))) {
            Student[] list = centre.getStudentList();
            for (int i = 0; i < centre.getStudentCount(); i++) {
                Student s = list[i];
                out.println(s.getStudentID() + "|" + s.getStudentName() + "|" + s.getAge() + "|" + s.getPhoneNo() + "|" + s.getAddress());
            }
        } catch (IOException e) {
            System.out.println("Save students failed: " + e.getMessage());
        }
        // Save classes data
        try (PrintWriter out = new PrintWriter(new FileWriter("classes.txt"))) {
            TuitionClass[] list = centre.getClassList();
            for (int i = 0; i < centre.getClassCount(); i++) {
                TuitionClass c = list[i];
                out.println(c.getClassID() + "|" + c.getSubject() + "|" + c.getLevel() + "|" + c.getTutorName() + "|" + c.getSchedule() + "|" + c.getFee() + "|" + c.getMaxCapacity() + "|" + c.getEnrolledCount());
            }
        } catch (IOException e) {
            System.out.println("Save classes failed: " + e.getMessage());
        }
        // Save enrollments data
        try (PrintWriter out = new PrintWriter(new FileWriter("enrollments.txt"))) {
            EnrollmentRecord[] list = centre.getEnrollmentList();
            for (int i = 0; i < centre.getEnrollmentCount(); i++) {
                EnrollmentRecord r = list[i];
                out.println(r.getStudent().getStudentID() + "|" + r.getTuitionClass().getClassID() + "|" + r.getStatus());
            }
        } catch (IOException e) {
            System.out.println("Save enrollments failed: " + e.getMessage());
        }
    }

    public void loadAll(TuitionCentre centre) {
        // Load students data
        File sf = new File("students.txt");
        if (sf.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(sf))) {
                Student[] list = centre.getStudentList();
                int count = 0;
                String line;
                while ((line = br.readLine()) != null && count < list.length) {
                    String[] p = line.split("\\|");
                    list[count++] = new Student(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4]);
                }
                centre.setStudentCount(count);
            } catch (IOException e) {
                System.out.println("Load students failed: " + e.getMessage());
            }
        }
        // Load classes data
        File cf = new File("classes.txt");
        if (cf.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(cf))) {
                TuitionClass[] list = centre.getClassList();
                int count = 0;
                String line;
                while ((line = br.readLine()) != null && count < list.length) {
                    String[] p = line.split("\\|");
                    TuitionClass c = new TuitionClass(p[0], p[1], p[2], p[3], p[4], Double.parseDouble(p[5]), Integer.parseInt(p[6]));
                    for (int i = 0; i < Integer.parseInt(p[7]) && c.hasAvailableSeat(); i++) {
                        c.addStudent();
                    }
                    list[count++] = c;
                }
                centre.setClassCount(count);
            } catch (IOException e) {
                System.out.println("Load classes failed: " + e.getMessage());
            }
        }
        // Load enrollments data
        File ef = new File("enrollments.txt");
        if (ef.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(ef))) {
                EnrollmentRecord[] list = centre.getEnrollmentList();
                Student[] students = centre.getStudentList();
                TuitionClass[] classes = centre.getClassList();
                int count = 0;
                String line;
                while ((line = br.readLine()) != null && count < list.length) {
                    String[] p = line.split("\\|");
                    Student s = null;
                    TuitionClass c = null;
                    for (int i = 0; i < centre.getStudentCount(); i++) {
                        if (students[i].getStudentID().equals(p[0])) {
                            s = students[i];
                        }
                    }
                    for (int i = 0; i < centre.getClassCount(); i++) {
                        if (classes[i].getClassID().equals(p[1])) {
                            c = classes[i];
                        }
                    }
                    if (s != null && c != null) {
                        EnrollmentRecord r = new EnrollmentRecord(s, c);
                        r.setStatus(p[2]);
                        list[count++] = r;
                    }
                }
                centre.setEnrollmentCount(count);
            } catch (IOException e) {
                System.out.println("Load enrollments failed: " + e.getMessage());
            }
        }
    }
}
