package services;

import model.Student;

import java.io.*;
import java.util.*;

public class StudentManager {
    private final List<Student> students = new ArrayList<>();
    private final File dataFile;

    public StudentManager(String filename) {
        this.dataFile = new File(filename);
    }

    public synchronized void add(Student s) { students.add(s); }
    public synchronized boolean removeById(int id) {
        return students.removeIf(s -> s.getId() == id);
    }
    public synchronized Student findById(int id) {
        return students.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
    }
    public synchronized List<Student> listAll() { return new ArrayList<>(students); }

    public synchronized void saveToFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dataFile))) {
            for (Student s : students) bw.write(s.toString() + "\n");
        }
    }

    public synchronized void loadFromFile() throws IOException {
        students.clear();
        if (!dataFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = br.readLine()) != null && !line.isEmpty()) {
                students.add(Student.fromCsv(line));
            }
        }
    }

    public synchronized int nextId() {
        return students.stream().mapToInt(Student::getId).max().orElse(0) + 1;
    }
}
