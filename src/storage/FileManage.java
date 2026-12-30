package storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import model.EnrollmentRecord;
import model.Student;
import model.TuitionCentre;
import model.TuitionClass;

public class FileManage {
    private final String[] names = {"students.txt", "classes.txt", "enrollments.txt", "enrollment_log.txt"};
    private final Path folder;
    private boolean loadFailed;
    private String lastError = "";

    public FileManage() {
        this(Path.of("."));
    }

    public FileManage(Path folder) {
        this.folder = folder;
    }

    public String getLastError() {
        return lastError;
    }

    // Read into a separate centre. A bad row must never replace the current data.
    public boolean loadAll(TuitionCentre centre) {
        loadFailed = true;
        lastError = "";
        TuitionCentre next = new TuitionCentre(centre.getCentreName(), centre.getCentreAddress(),
                centre.getCapacity());
        int[] expected = new int[next.getCapacity()];
        int present = 0;
        for (int i = 0; i < 3; i++) {
            if (Files.exists(folder.resolve(names[i]))) {
                present++;
            }
        }
        if (present == 0 && !Files.exists(folder.resolve(names[3]))) {
            centre.replaceData(next);
            loadFailed = false;
            return true;
        }
        if (present != 3) {
            lastError = "Restore students.txt, classes.txt and enrollments.txt together.";
            return false;
        }
        for (int file = 0; file < 3; file++) {
            int row = 0;
            try (BufferedReader in = Files.newBufferedReader(folder.resolve(names[file]))) {
                String line;
                while ((line = in.readLine()) != null) {
                    row++;
                    String[] p = line.split("\\|", -1);
                    boolean ok;
                    if (file == 0 && p.length == 5) {
                        ok = next.registerStudent(new Student(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4]));
                    } else if (file == 1 && p.length == 8) {
                        TuitionClass c = new TuitionClass(p[0], p[1], p[2], p[3], p[4],
                                Double.parseDouble(p[5]), Integer.parseInt(p[6]));
                        ok = next.createClass(c);
                        if (ok) {
                            expected[next.getClassCount() - 1] = Integer.parseInt(p[7]);
                        }
                    } else if (file == 2 && (p.length == 3 || p.length == 5)) {
                        // The original demo files have no record ID or enrollment date.
                        String id = p.length == 5 ? p[3] : String.format(java.util.Locale.ROOT, "E%03d", row);
                        String date = p.length == 5 ? p[4] : "-";
                        if (!date.equals("-")) {
                            LocalDate.parse(date);
                        }
                        ok = next.restoreEnrollment(p[0], p[1], p[2], id, date);
                    } else {
                        throw new IOException("Wrong number of fields.");
                    }
                    if (!ok) {
                        throw new IOException(next.getLastError());
                    }
                }
            } catch (IOException | RuntimeException ex) {
                lastError = names[file] + " (row " + row + "): " + ex.getMessage();
                return false;
            }
        }
        TuitionClass[] classes = next.getClassList();
        for (int i = 0; i < next.getClassCount(); i++) {
            if (classes[i].getEnrolledCount() != expected[i]) {
                lastError = "Seat total does not match active enrollments for " + classes[i].getClassID() + ".";
                return false;
            }
        }
        centre.replaceData(next);
        loadFailed = false;
        return true;
    }

    private void writeData(TuitionCentre centre, Path temp) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(temp.resolve(names[0]))) {
            Student[] students = centre.getStudentList();
            for (int i = 0; i < centre.getStudentCount(); i++) {
                Student s = students[i];
                out.write(s.getStudentID() + "|" + s.getStudentName() + "|" + s.getAge()
                        + "|" + s.getPhoneNo() + "|" + s.getAddress());
                out.newLine();
            }
        }
        try (BufferedWriter out = Files.newBufferedWriter(temp.resolve(names[1]))) {
            TuitionClass[] classes = centre.getClassList();
            for (int i = 0; i < centre.getClassCount(); i++) {
                TuitionClass c = classes[i];
                out.write(c.getClassID() + "|" + c.getSubject() + "|" + c.getLevel()
                        + "|" + c.getTutorName() + "|" + c.getSchedule() + "|" + c.getFee()
                        + "|" + c.getMaxCapacity() + "|" + c.getEnrolledCount());
                out.newLine();
            }
        }
        try (BufferedWriter out = Files.newBufferedWriter(temp.resolve(names[2]));
             BufferedWriter log = Files.newBufferedWriter(temp.resolve(names[3]),
                     StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            EnrollmentRecord[] records = centre.getEnrollmentList();
            for (int i = 0; i < centre.getEnrollmentCount(); i++) {
                EnrollmentRecord r = records[i];
                out.write(r.getStudent().getStudentID() + "|" + r.getTuitionClass().getClassID()
                        + "|" + r.getStatus() + "|" + r.getRecordID() + "|" + r.getRecordDate());
                out.newLine();
                if (r.hasChanged()) {
                    r.saveRecord(log);
                }
            }
        }
    }

    // Stage all output, including the history, before replacing any live file.
    public boolean saveAll(TuitionCentre centre) {
        if (loadFailed) {
            return false;
        }
        lastError = "";
        Path temp = null;
        int replaced = 0;
        boolean keepBackup = false;
        try {
            temp = Files.createTempDirectory(folder, ".tces-");
            for (String name : names) {
                Path original = folder.resolve(name);
                if (Files.exists(original)) {
                    if (!Files.isRegularFile(original)) {
                        throw new IOException(name + " is not a regular file.");
                    }
                    Files.copy(original, temp.resolve(name + ".bak"));
                }
            }
            if (Files.exists(folder.resolve(names[3]))) {
                Files.copy(folder.resolve(names[3]), temp.resolve(names[3]));
            }
            writeData(centre, temp);
            for (String name : names) {
                Files.move(temp.resolve(name), folder.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                replaced++;
            }
            EnrollmentRecord[] records = centre.getEnrollmentList();
            for (int i = 0; i < centre.getEnrollmentCount(); i++) {
                records[i].markSaved();
            }
            return true;
        } catch (IOException ex) {
            String reason = ex.getMessage();
            try {
                for (int i = 0; i < replaced; i++) {
                    Path backup = temp.resolve(names[i] + ".bak");
                    Path target = folder.resolve(names[i]);
                    if (Files.exists(backup)) {
                        Files.copy(backup, target, StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        Files.deleteIfExists(target);
                    }
                }
            } catch (IOException restoreError) {
                keepBackup = true;
                loadFailed = true;
                lastError = "Restore failed. Close the program and check backups in " + temp;
                return false;
            }
            if (loadAll(centre)) {
                lastError = "Change not saved. Previous data restored. " + reason;
            } else {
                lastError = "Save and reload failed. Close the program. " + lastError;
            }
            return false;
        } finally {
            if (temp != null && !keepBackup) {
                try {
                    for (String name : names) {
                        Files.deleteIfExists(temp.resolve(name));
                        Files.deleteIfExists(temp.resolve(name + ".bak"));
                    }
                    Files.deleteIfExists(temp);
                } catch (IOException ex) {
                    System.err.println("Check temporary folder " + temp);
                }
            }
        }
    }
}
