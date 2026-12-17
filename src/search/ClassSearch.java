package search;

import model.TuitionClass;
import model.TuitionCentre;

public class ClassSearch implements Searchable {

    private TuitionCentre centre;

    public ClassSearch(TuitionCentre centre) {
        this.centre = centre;
    }

    @Override
    public void search(String keyword) {
        boolean found = false;
        int count = 0;
        TuitionClass[] classes = centre.getClassList();
        for (int i = 0; i < centre.getClassCount(); i++) {
            if (classes[i].getClassID().equalsIgnoreCase(keyword) || classes[i].getSubject().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.print((++count) + ". ");
                classes[i].displayInfo();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching class found.");
        }
    }
}
