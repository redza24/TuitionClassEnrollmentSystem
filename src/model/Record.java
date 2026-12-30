package model;

public abstract class Record {
    protected String recordID;
    protected String recordDate;

    public Record(String recordID, String recordDate) {
        this.recordID = recordID;
        this.recordDate = recordDate;
    }

    public String getRecordID() {
        return recordID;
    }

    public String getRecordDate() {
        return recordDate;
    }

    public abstract void saveRecord(java.io.BufferedWriter out) throws java.io.IOException;

    public void displayRecord() {
        System.out.println("Record ID: " + recordID + " | Date: " + recordDate);
    }
}
