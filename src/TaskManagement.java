import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class TaskManagement {

    // Danh sách lưu toàn bộ task đang có
    private ArrayList<Task> tasks = new ArrayList<>();

    // Biến dùng để tự tăng ID cho mỗi task mới
    private int lastId = 0;

    // Format chuẩn để parse và hiển thị ngày (dd-MM-yyyy)
    private SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

    public TaskManagement() {
        // Không cho phép nhập ngày sai format hoặc ngày không tồn tại (vd: 32-13-2025)
        sdf.setLenient(false);
    }

    // ADD TASK
    public int addTask(String requirementName, String assignee,
                       String reviewer, String taskTypeID,
                       String dateStr, String planFromStr,
                       String planToStr) throws Exception {

        // Convert task type từ String sang int
        int taskType = Integer.parseInt(taskTypeID);

        // Parse ngày từ String sang Date theo format dd-MM-yyyy
        Date date = sdf.parse(dateStr);

        // Thời gian bắt đầu và kết thúc (vd: 8.0, 8.5, 9.0 ...)
        double planFrom = Double.parseDouble(planFromStr);
        double planTo = Double.parseDouble(planToStr);

        // Tăng ID mỗi khi thêm task mới
        lastId++;

        // Tạo object Task mới từ các thông tin truyền vào
        Task task = new Task(lastId, taskType, requirementName,
                date, planFrom, planTo, assignee, reviewer);

        // Thêm task vào danh sách
        tasks.add(task);

        // Trả về ID của task vừa tạo
        return lastId;
    }

    // DELETE TASK
    public void deleteTask(String idStr) throws Exception {

        // Convert ID từ String sang int
        int id = Integer.parseInt(idStr);

        // Biến tạm để lưu task cần xóa
        Task deleteTask = null;

        // Duyệt danh sách task để tìm task có ID tương ứng
        for (Task t : tasks) {
            if (t.getId() == id) {
                deleteTask = t;
                break;
            }
        }

        // Nếu không tìm thấy task thì báo lỗi
        if (deleteTask == null)
            throw new Exception("Task ID not found!");

        // Xóa task khỏi danh sách
        tasks.remove(deleteTask);
    }

    // GET TASK LIST
    public ArrayList<Task> getDataTasks() {
        // Trả về toàn bộ danh sách task hiện có
        return tasks;
    }

    // TASK TYPE
    public String getTaskTypeName(int id) {
        // Mapping task type ID sang tên hiển thị
        switch (id) {
            case 1:
                return "Code";
            case 2:
                return "Test";
            case 3:
                return "Design";
            case 4:
                return "Review";
            default:
                return "N/A";
        }
    }

    // DATE & TIME UTIL
    public SimpleDateFormat getSdf() {
        // Trả về formatter để dùng chung ở nơi khác
        return sdf;
    }

    public boolean isPastDate(Date date) {
        // Lấy ngày hiện tại và set về 00:00:00 để so sánh theo ngày
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        // Kiểm tra ngày truyền vào có nhỏ hơn ngày hôm nay không
        return date.before(today.getTime());
    }

    public boolean sameDate(Date d1, Date d2) {
        // So sánh 2 Date có cùng ngày (không quan tâm giờ phút)
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(d1);
        c2.setTime(d2);

        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    public double getCurrentHour() {
        // Lấy giờ và phút hiện tại
        Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        // Quy ước: >= 30 phút thì tính thêm 0.5 (vd: 9h30 = 9.5)
        return hour + (minute >= 30 ? 0.5 : 0.0);
    }

    // ASSIGNEE CHECK
    public boolean isAssigneeBusy(String assignee, Date date,
                                  double from, double to) {

        // Duyệt tất cả task hiện có
        for (Task t : tasks) {

            // Check cùng assignee và cùng ngày
            if (t.getAssignee().equalsIgnoreCase(assignee)
                    && sameDate(t.getDate(), date)) {

                // Check trùng khoảng thời gian
                // from < planTo && to > planFrom => bị overlap
                if (from < t.getPlanTo() && to > t.getPlanFrom()) {
                    return true; // Assignee đang bận
                }
            }
        }

        // Không trùng task nào
        return false;
    }
}
