import java.io.*;
import java.util.*;

// Custom Exception
class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String msg) {
        super(msg);
    }
}

// Abstract Person class
abstract class Person {
    String name, email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}

// Student class extending Person
class Student extends Person {
    int rollNo;
    String course;
    double marks;
    char grade;

    public Student(int rollNo, String name, String email, String course, double marks) {
        super(name, email);
        this.rollNo = rollNo;
        this.course = course;
        this.marks = marks;
        calculateGrade();
    }

    public void calculateGrade() {
        if (marks >= 90) grade = 'A';
        else if (marks >= 75) grade = 'B';
        else if (marks >= 50) grade = 'C';
        else grade = 'D';
    }

    @Override
    public void displayInfo() {
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
        System.out.println();
    }

    public String toFileString() {
        return rollNo + "," + name + "," + email + "," + course + "," + marks;
    }
}

// Interface for student actions
interface RecordActions {
    void addStudent(Scanner sc);
    void deleteStudent(Scanner sc);
    void updateStudent(Scanner sc);
    void searchStudent(Scanner sc);
    void viewAllStudents();
}

// Loader thread class
class Loader implements Runnable {
    public void run() {
        try {
            System.out.print("Loading");
            for (int i = 0; i < 5; i++) {
                System.out.print(".");
                Thread.sleep(300);
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("Loading interrupted.");
        }
    }
}

// StudentManager implementing the interface
class StudentManager implements RecordActions {

    List<Student> students = new ArrayList<>();

    // Load from file
    public void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader("students.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String data[] = line.split(",");
                Student s = new Student(
                        Integer.parseInt(data[0]),
                        data[1],
                        data[2],
                        data[3],
                        Double.parseDouble(data[4])
                );
                students.add(s);
            }
        } catch (Exception e) {
            System.out.println("No saved records found. Starting fresh.");
        }
    }

    // Save to file
    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("students.txt"))) {
            for (Student s : students) {
                bw.write(s.toFileString());
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Error writing to file.");
        }
    }

    @Override
    public void addStudent(Scanner sc) {
        try {
            System.out.print("Enter Roll No: ");
            int roll = sc.nextInt();
            sc.nextLine();

            for (Student s : students) {
                if (s.rollNo == roll) {
                    throw new Exception("Duplicate roll number not allowed.");
                }
            }

            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            System.out.print("Enter Course: ");
            String course = sc.nextLine();

            System.out.print("Enter Marks: ");
            double marks = sc.nextDouble();

            if (marks < 0 || marks > 100) {
                throw new Exception("Invalid marks entered.");
            }

            Thread t = new Thread(new Loader());
            t.start();
            t.join();

            students.add(new Student(roll, name, email, course, marks));

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void deleteStudent(Scanner sc) {
        System.out.print("Enter name to delete: ");
        String name = sc.nextLine();

        Iterator<Student> it = students.iterator();
        boolean found = false;

        while (it.hasNext()) {
            if (it.next().name.equalsIgnoreCase(name)) {
                it.remove();
                found = true;
                System.out.println("Student record deleted.\n");
                break;
            }
        }

        if (!found) System.out.println("Student not found.\n");
    }

    @Override
    public void updateStudent(Scanner sc) {
        System.out.print("Enter roll number to update: ");
        int roll = sc.nextInt();
        sc.nextLine();

        boolean found = false;

        for (Student s : students) {
            if (s.rollNo == roll) {
                found = true;

                System.out.print("Enter new course: ");
                s.course = sc.nextLine();

                System.out.print("Enter new marks: ");
                s.marks = sc.nextDouble();
                s.calculateGrade();

                System.out.println("Record updated successfully.\n");
                break;
            }
        }

        if (!found) System.out.println("Student not found.\n");
    }

    @Override
    public void searchStudent(Scanner sc) {
        System.out.print("Enter name to search: ");
        String name = sc.nextLine();

        boolean found = false;

        for (Student s : students) {
            if (s.name.equalsIgnoreCase(name)) {
                System.out.println("Student Info:");
                s.displayInfo();
                found = true;
            }
        }

        if (!found) System.out.println("No student found.\n");
    }

    @Override
    public void viewAllStudents() {
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            it.next().displayInfo();
        }
    }

    public void sortByMarks() {
        students.sort((a, b) -> Double.compare(b.marks, a.marks)); // descending
        System.out.println("Sorted Student List by Marks:\n");
        viewAllStudents();
    }
}

// Main class
public class Main {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        StudentManager sm = new StudentManager();

        sm.loadFromFile();

        while (true) {
            System.out.println("===== Capstone Student Menu =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search by Name");
            System.out.println("4. Delete by Name");
            System.out.println("5. Sort by Marks");
            System.out.println("6. Save and Exit");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1: sm.addStudent(sc); break;
                case 2: sm.viewAllStudents(); break;
                case 3: sm.searchStudent(sc); break;
                case 4: sm.deleteStudent(sc); break;
                case 5: sm.sortByMarks(); break;
                case 6:
                    sm.saveToFile();
                    System.out.println("Saved and exiting.");
                    return;
                default:
                    System.out.println("Invalid choice.\n");
            }
        }
    }
}
