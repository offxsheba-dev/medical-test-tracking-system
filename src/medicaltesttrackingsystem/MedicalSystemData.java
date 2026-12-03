
package medicaltesttrackingsystem;

import java.util.ArrayList;
import java.util.List;

public class MedicalSystemData {

    public static class Patient {
        public String patientId;
        public String surname;
        public String otherName;
        public String phone;
        public String gender;

        public Patient(String patientId, String surname,
                       String otherName, String phone, String gender) {
            this.patientId = patientId;
            this.surname = surname;
            this.otherName = otherName;
            this.phone = phone;
            this.gender = gender;
        }
    }

    public static class TestRecord {
        public String referenceNo;
        public String patientId;
        public String testName;
        public String testDate;
        public String status;

        public TestRecord(String referenceNo, String patientId,
                          String testName, String testDate, String status) {
            this.referenceNo = referenceNo;
            this.patientId = patientId;
            this.testName = testName;
            this.testDate = testDate;
            this.status = status;
        }
    }

    public static final List<Patient> patients = new ArrayList<>();
    public static final List<TestRecord> tests = new ArrayList<>();

    private static int referenceCounter = 1000;

    public static boolean patientExists(String patientId) {
        for (Patient patient : patients) {
            if (patient.patientId.equalsIgnoreCase(patientId)) {
                return true;
            }
        }
        return false;
    }

    public static Patient findPatient(String patientId) {
        for (Patient patient : patients) {
            if (patient.patientId.equalsIgnoreCase(patientId)) {
                return patient;
            }
        }
        return null;
    }

    public static TestRecord findTest(String referenceNo) {
        for (TestRecord test : tests) {
            if (test.referenceNo.equalsIgnoreCase(referenceNo)) {
                return test;
            }
        }
        return null;
    }

    public static String generateReference() {
        String reference;
        do {
            reference = "MED-" + (++referenceCounter);
        } while (findTest(reference) != null);

        return reference;
    }
}
