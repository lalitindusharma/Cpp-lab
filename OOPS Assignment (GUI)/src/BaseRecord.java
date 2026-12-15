/**
 * Parent class for every database record.
 * Holds the id (primary key) - TestRecord inherits from this class.
 */
public class BaseRecord {
    private int id;

    public BaseRecord() {
    }

    public BaseRecord(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
