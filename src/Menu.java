import java.time.LocalTime;
import java.util.Date;
import java.util.Scanner;

public class Menu {

    // Service dùng để xử lý logic liên quan đến task
    private TaskManagement service;
    private Scanner sc = new Scanner(System.in);

    public Menu(TaskManagement service) {
        // Gán service để menu gọi xử lý nghiệp vụ
        this.service = service;
    }

    public void display() {
        // Vòng lặp hiển thị menu cho đến khi người dùng chọn thoát
        while (true) {
            System.out.println("\nTASK MANAGEMENT: ");
            System.out.println("1. Add Task");
            System.out.println("2. Delete Task");
            System.out.println("3. Show Task");
            System.out.println("4. Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine();

            // Xử lý chức năng tương ứng với lựa chọn
            switch (choice) {
                case "1":
                    addTask();
                    break;
                case "2":
                    deleteTask();
                    break;
                case "3":
                    showTask();
                    break;
                case "4":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void addTask() {
        try {
            // Nhập tên requirement, không cho phép rỗng
            String req;
            do {
                System.out.print("Requirement Name: ");
                req = sc.nextLine().trim();
                if (req.isEmpty()) {
                    System.out.println("Please enter a task name.");
                }
            } while (req.isEmpty());

            // Nhập assignee, không cho phép rỗng
            String assignee;
            do {
                System.out.print("Assignee: ");
                assignee = sc.nextLine().trim();
                if (assignee.isEmpty()) {
                    System.out.println("Please enter a task assignee.");
                }
            } while (assignee.isEmpty());

            // Nhập reviewer, không cho phép rỗng
            String reviewer;
            do {
                System.out.print("Reviewer: ");
                reviewer = sc.nextLine().trim();
                if (reviewer.isEmpty()) {
                    System.out.println("Please enter a task reviewer.");
                }
            } while (reviewer.isEmpty());

            // Hiển thị danh sách task type để người dùng chọn
            System.out.println("\nTask Type:");
            System.out.println("ID | Name");
            System.out.println("1  | Code");
            System.out.println("2  | Test");
            System.out.println("3  | Design");
            System.out.println("4  | Review");

            // Chỉ cho phép chọn task type từ 1 đến 4
            String type;
            while (true) {
                System.out.print("Choose Task Type ID (1-4): ");
                type = sc.nextLine();
                if (type.matches("[1-4]")) break;
                System.out.println("Invalid Task Type!");
            }

            // Nhập ngày làm task, không cho phép ngày trong quá khứ
            Date date;
            while (true) {
                try {
                    System.out.print("Date (dd-MM-yyyy): ");
                    date = service.getSdf().parse(sc.nextLine());
                    if (service.isPastDate(date)) {
                        System.out.println("Date cannot be in the past!");
                        continue;
                    }
                    break;
                } catch (Exception e) {
                    System.out.println("Invalid date!");
                }
            }

            // Nhập thời gian bắt đầu, chỉ cho phép từ 8.0 đến 17.0 và bước 0.5
            double from;
            while (true) {
                try {
                    System.out.print("Plan From (8.0 - 17.0): ");
                    from = Double.parseDouble(sc.nextLine());

                    if (from < 8.0 || from > 17.0 || from % 0.5 != 0) {
                        System.out.println("Invalid Plan From!");
                        continue;
                    }

                    // Nếu task là hôm nay thì không cho chọn giờ đã qua
                    if (service.sameDate(date, new Date())) {
                        LocalTime now = LocalTime.now();
                        int currentHour = now.getHour();
                        int currentMinute = now.getMinute();

                        int fromHour = (int) from;
                        int fromMinute = (from % 1 == 0.5) ? 30 : 0;

                        if (fromHour < currentHour ||
                                (fromHour == currentHour && fromMinute <= currentMinute)) {
                            System.out.println("Plan From cannot be in the past!");
                            continue;
                        }
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number!");
                }
            }

            // Nhập thời gian kết thúc, phải lớn hơn plan from và không vượt quá 17.5
            double to;
            while (true) {
                try {
                    System.out.print("Plan To (<plan from> - 17.5): ");
                    to = Double.parseDouble(sc.nextLine());

                    if (to % 0.5 != 0) {
                        System.out.println("Invalid Plan To!");
                        continue;
                    }

                    if (to <= from || to > 17.5) {
                        System.out.println("Plan To must be greater than Plan From!");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number!");
                }
            }

            // Kiểm tra assignee có bị trùng task trong cùng khoảng thời gian không
            if (service.isAssigneeBusy(assignee, date, from, to)) {
                System.out.println("Assignee already has a task in this time range!");
                return;
            }

            // Gọi service để thêm task mới
            int id = service.addTask(
                    req, assignee, reviewer,
                    type,
                    service.getSdf().format(date),
                    String.valueOf(from),
                    String.valueOf(to)
            );

            System.out.println("Add task success! ID = " + id);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void deleteTask() {
        // Nhập ID và gọi service để xóa task
        try {
            System.out.print("Enter Task ID: ");
            service.deleteTask(sc.nextLine());
            System.out.println("Delete success!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void showTask() {
        // In tiêu đề bảng danh sách task
        System.out.println("\n=========================================== TASK LIST ============================================");
        System.out.printf(
                "%-4s | %-8s | %-20s | %-12s | %-6s | %-6s | %-12s | %-12s%n",
                "ID", "Type", "Requirement", "Date",
                "From", "To", "Assignee", "Reviewer"
        );
        System.out.println("--------------------------------------------------------------------------------------------------");

        // Nếu không có task nào thì thông báo
        if (service.getDataTasks().isEmpty()) {
            System.out.println("Task list is empty!");
            return;
        }

        // Duyệt danh sách task và in ra từng dòng
        for (Task t : service.getDataTasks()) {
            System.out.printf(
                    "%-4d | %-8s | %-20s | %-12s | %-6.1f | %-6.1f | %-12s | %-12s%n",
                    t.getId(),
                    service.getTaskTypeName(t.getTaskTypeId()),
                    t.getRequirementName(),
                    service.getSdf().format(t.getDate()),
                    t.getPlanFrom(),
                    t.getPlanTo(),
                    t.getAssignee(),
                    t.getReviewer()
            );
        }
    }
}
