/**
 * Model class: one mock-test / exam-paper result.
 * Inherits id from BaseRecord (Inheritance).
 * All fields are private with getters and setters (Encapsulation).
 */
public class TestRecord extends BaseRecord {
    private String examName;     // CDS / AFCAT / CAPF / CSE
    private String subject;
    private String testDate;     // stored as YYYY-MM-DD
    private double marks;
    private double maxMarks;
    private double accuracy;     // percentage
    private String weakPoints;
    private String mistakes;

    public TestRecord() {
    }

    public TestRecord(int id, String examName, String subject, String testDate,
                      double marks, double maxMarks, double accuracy,
                      String weakPoints, String mistakes) {
        super(id);
        this.examName = examName;
        this.subject = subject;
        this.testDate = testDate;
        this.marks = marks;
        this.maxMarks = maxMarks;
        this.accuracy = accuracy;
        this.weakPoints = weakPoints;
        this.mistakes = mistakes;
    }

    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getTestDate() { return testDate; }
    public void setTestDate(String testDate) { this.testDate = testDate; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    public double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }

    public double getAccuracy() { return accuracy; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }

    public String getWeakPoints() { return weakPoints; }
    public void setWeakPoints(String weakPoints) { this.weakPoints = weakPoints; }

    public String getMistakes() { return mistakes; }
    public void setMistakes(String mistakes) { this.mistakes = mistakes; }
}
