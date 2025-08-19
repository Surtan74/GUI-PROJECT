import java.util.LinkedHashMap;
import java.util.Map;

public class AttendanceData {
    // seeded students in stable order
    private static final String[] SEED = {"John Doe","Mary Jane","Ali Hassan","Grace Wanjiku"};
    private static final Map<String,String> map = new LinkedHashMap<>();

    static {
        for (String s : SEED) map.put(s, "Not Marked");
    }

    public static String[] getStudents() {
        return map.keySet().toArray(new String[0]);
    }

    public static boolean isKnownStudent(String name) {
        return map.containsKey(name);
    }

    public static void setAttendance(String studentName, String status) {
        if (map.containsKey(studentName)) map.put(studentName, status);
    }

    public static String getAttendance(String studentName) {
        return map.getOrDefault(studentName, "Not Found");
    }

    public static Map<String,String> getAll() {
        return map;
    }
}
