package report;

import model.EnrollmentRecord;
import model.TuitionCentre;

public class EnrollmentReport extends Report {

    private TuitionCentre centre;

    public EnrollmentReport(TuitionCentre centre) {
        this.centre = centre;
    }

    @Override
    public void displayReport() {
        displayReport("All Enrollment Records");
        if (centre.getEnrollmentCount() == 0) {
            System.out.println("No enrollment records available.");
            return;
        }
        EnrollmentRecord[] records = centre.getEnrollmentList();
        for (int i = 0; i < centre.getEnrollmentCount(); i++) {
            System.out.print((i + 1) + ". ");
            records[i].displayRecord();
        }
    }
}
