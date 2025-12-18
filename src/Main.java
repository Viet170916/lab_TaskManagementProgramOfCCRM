
public class Main {
    public static void main(String[] args) {
        TaskManagement service = new TaskManagement();
        Menu menu = new Menu(service);
        menu.display();
    }
}
