package search;

import model.Student;
import model.TuitionCentre;

public class StudentSearch implements Searchable {

    private TuitionCentre centre;

    public StudentSearch(TuitionCentre centre) {
        this.centre = centre;
    }

    @Override
    public void search(String keyword) {
        boolean found = false;
        int count = 0;
        Student[] students = centre.getStudentList();
        for (int i = 0; i < centre.getStudentCount(); i++) {
            if (students[i].getStudentID().equalsIgnoreCase(keyword) || students[i].getStudentName().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.print((++count) + ". ");
                students[i].displayInfo();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching student found.");
        }
    }
}
