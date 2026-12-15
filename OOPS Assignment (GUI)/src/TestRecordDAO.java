import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object: all SQL (CRUD + search + summary) lives here.
 * Every query uses PreparedStatement with ? placeholders.
 */
public class TestRecordDAO {

    // ---------- helper lists for dropdowns ----------

    public List<String> getExamNames() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT exam_name FROM exams ORDER BY exam_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("exam_name"));
            }
        }
        return list;
    }

    public List<String> getSubjects() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT subject FROM test_records ORDER BY subject";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("subject"));
            }
        }
        return list;
    }

    // ---------- CREATE ----------

    public void insert(TestRecord r) throws SQLException {
        String sql = "INSERT INTO test_records " +
                "(exam_id, subject, test_date, marks, max_marks, accuracy, weak_points, mistakes) " +
                "VALUES ((SELECT exam_id FROM exams WHERE exam_name = ?), ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getExamName());
            ps.setString(2, r.getSubject());
            ps.setString(3, r.getTestDate());
            ps.setDouble(4, r.getMarks());
            ps.setDouble(5, r.getMaxMarks());
            ps.setDouble(6, r.getAccuracy());
            ps.setString(7, r.getWeakPoints());
            ps.setString(8, r.getMistakes());
            ps.executeUpdate();
        }
    }

    // ---------- READ + SEARCH + FILTER ----------

    /**
     * Returns records filtered by exam and subject (pass "All" for no filter)
     * and by a keyword searched in subject, weak points and mistakes.
     */
    public List<TestRecord> search(String exam, String subject, String keyword) throws SQLException {
        List<TestRecord> list = new ArrayList<>();
        List<String> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT t.record_id, e.exam_name, t.subject, t.test_date, t.marks, t.max_marks, " +
            "t.accuracy, t.weak_points, t.mistakes " +
            "FROM test_records t JOIN exams e ON t.exam_id = e.exam_id WHERE 1 = 1");

        if (exam != null && !exam.equals("All")) {
            sql.append(" AND e.exam_name = ?");
            params.add(exam);
        }
        if (subject != null && !subject.equals("All")) {
            sql.append(" AND t.subject = ?");
            params.add(subject);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (t.subject LIKE ? OR t.weak_points LIKE ? OR t.mistakes LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY t.test_date DESC, t.record_id DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TestRecord(
                        rs.getInt("record_id"),
                        rs.getString("exam_name"),
                        rs.getString("subject"),
                        rs.getString("test_date"),
                        rs.getDouble("marks"),
                        rs.getDouble("max_marks"),
                        rs.getDouble("accuracy"),
                        rs.getString("weak_points"),
                        rs.getString("mistakes")));
                }
            }
        }
        return list;
    }

    // ---------- UPDATE ----------

    public void update(TestRecord r) throws SQLException {
        String sql = "UPDATE test_records SET " +
                "exam_id = (SELECT exam_id FROM exams WHERE exam_name = ?), " +
                "subject = ?, test_date = ?, marks = ?, max_marks = ?, accuracy = ?, " +
                "weak_points = ?, mistakes = ? WHERE record_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getExamName());
            ps.setString(2, r.getSubject());
            ps.setString(3, r.getTestDate());
            ps.setDouble(4, r.getMarks());
            ps.setDouble(5, r.getMaxMarks());
            ps.setDouble(6, r.getAccuracy());
            ps.setString(7, r.getWeakPoints());
            ps.setString(8, r.getMistakes());
            ps.setInt(9, r.getId());
            ps.executeUpdate();
        }
    }

    // ---------- DELETE ----------

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM test_records WHERE record_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ---------- SUMMARY (average per exam and subject) ----------

    public List<Object[]> getSummary() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT e.exam_name, t.subject, COUNT(*) AS tests, " +
                "ROUND(AVG(t.marks), 2) AS avg_marks, ROUND(AVG(t.accuracy), 2) AS avg_acc " +
                "FROM test_records t JOIN exams e ON t.exam_id = e.exam_id " +
                "GROUP BY e.exam_name, t.subject ORDER BY e.exam_name, t.subject";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("exam_name"),
                    rs.getString("subject"),
                    rs.getInt("tests"),
                    rs.getDouble("avg_marks"),
                    rs.getDouble("avg_acc")});
            }
        }
        return rows;
    }
}
