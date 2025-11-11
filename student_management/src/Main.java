import model.Student;
import services.StudentManager;
import services.AutoSaveTask;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "students.csv";

    public static void main(String[] args) {
        StudentManager manager = new StudentManager(DATA_FILE);
        try { manager.loadFromFile(); } catch (IOException e) { System.err.println("Load failed: " + e.getMessage()); }

        AutoSaveTask autoSave = new AutoSaveTask(manager);
        Thread t = new Thread(autoSave);
        t.setDaemon(true);
        t.start();

        Scanner sc = new Scanner(System.in);
        boolean exit = false;
        while (!exit) {
            printMenu();
            String cmd = sc.nextLine().trim();
            try {
                switch (cmd) {
                    case "1": // add
                        int id = manager.nextId();
                        System.out.print("Name: "); String name = sc.nextLine();
                        System.out.print("Grade: "); double grade = Double.parseDouble(sc.nextLine());
                        manager.add(new Student(id, name, grade));
                        System.out.println("Added id=" + id);
                        break;
                    case "2": // list
                        List<Student> all = manager.listAll();
                        System.out.println("ID | Name | Grade");
                        all.forEach(s -> System.out.println(s.getId() + " | " + s.getName() + " | " + s.getGrade()));
                        break;
                    case "3": // update
                        System.out.print("ID to update: "); int uid = Integer.parseInt(sc.nextLine());
                        Student u = manager.findById(uid);
                        if (u == null) { System.out.println("Not found"); break; }
                        System.out.print("New name (empty to skip): "); String nn = sc.nextLine();
                        if (!nn.isEmpty()) u.setName(nn);
                        System.out.print("New grade (empty to skip): "); String ng = sc.nextLine();
                        if (!ng.isEmpty()) u.setGrade(Double.parseDouble(ng));
                        System.out.println("Updated.");
                        break;
                    case "4": // delete
                        System.out.print("ID to delete: "); int did = Integer.parseInt(sc.nextLine());
                        if (manager.removeById(did)) System.out.println("Deleted"); else System.out.println("Not found");
                        break;
                    case "5": // save
                        manager.saveToFile();
                        System.out.println("Saved.");
                        break;
                    case "0":
                        exit = true;
                        break;
                    default:
                        System.out.println("Unknown option");
                }
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid number: " + nfe.getMessage());
            } catch (IOException ioe) {
                System.out.println("IO error: " + ioe.getMessage());
            }
        }
        autoSave.stop();
        try { manager.saveToFile(); } catch (IOException ignored) {}
        System.out.println("Bye.");
    }

    private static void printMenu() {
        System.out.println("\nStudent Management");
        System.out.println("1) Add student");
        System.out.println("2) List students");
        System.out.println("3) Update student");
        System.out.println("4) Delete student");
        System.out.println("5) Save now");
        System.out.println("0) Exit");
        System.out.print("> ");
    }
}
