
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

// ---------------- STUDENT CLASS ----------------
class Student {
    int rollNo;
    String name;
    int row, col;

    // Constructor
    Student(int rollNo, String name, int row, int col) {
        this.rollNo = rollNo;
        this.name = name;
        this.row = row;
        this.col = col;
    }
}

// ---------------- MAIN CLASS ----------------
public class ClassroomAllocator {
    static final int MAX_STUDENTS = 100;
    static Student[] students = new Student[MAX_STUDENTS];
    static int[][] friendship = new int[MAX_STUDENTS][MAX_STUDENTS];
    static int totalStudents = 0;
    static int ROWS = 5, COLS = 5;

    // ---------------- UTILITIES ----------------
    private static String getDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }

    // ---------------- FILE HANDLING ----------------
    private static void saveDailySeating() {
        try (FileWriter fw = new FileWriter("students.txt", true)) {
            fw.write("\n=== Seating Record: " + getDateTime() + " ===\n");
            fw.write("Rows: " + ROWS + " Cols: " + COLS + "\n");
            for (int i = 0; i < totalStudents; i++) {
                Student s = students[i];
                fw.write(s.rollNo + " " + s.name + " " + s.row + " " + s.col + "\n");
            }
            System.out.println("✅ Seating for today saved successfully!");
        } catch (IOException e) {
            System.out.println("❌ Error saving seating data!");
        }
    }

    private static void saveFriendshipPairs(int index1, int index2) {
        friendship[index1][index2]++;
        friendship[index2][index1]++;
        try (FileWriter fw = new FileWriter("friendships.txt", true)) {
            fw.write("[" + getDateTime() + "] " +
                    students[index1].rollNo + " <--> " + students[index2].rollNo + "\n");
        } catch (IOException e) {
            System.out.println("❌ Error saving friendship data!");
        }
    }

    // ---------------- FRIENDSHIP DETECTION ----------------
    private static void detectFriendships() {
        for (int i = 0; i < totalStudents; i++) {
            for (int j = 0; j < totalStudents; j++) {
                if (i == j) continue;
                Student a = students[i];
                Student b = students[j];

                // side-by-side check
                if (a.row == b.row && Math.abs(a.col - b.col) == 1) {
                    saveFriendshipPairs(i, j);
                }
            }
        }
        System.out.println("🤝 Friendships recorded automatically based on side-by-side seating.");
    }

    // ---------------- DISPLAY ----------------
    private static void displaySeating() {
        System.out.println("\n--- Today's Seating Layout ---");
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                boolean found = false;
                for (int i = 0; i < totalStudents; i++) {
                    if (students[i].row == r && students[i].col == c) {
                        System.out.printf("[%-6s] ", students[i].name);
                        found = true;
                        break;
                    }
                }
                if (!found) System.out.print("[------] ");
            }
            System.out.println();
        }
    }

    // ---------------- EXAM SEATING (avoiding friends) ----------------
    private static void generateExamSeating() {
        if (totalStudents == 0) {
            System.out.println("No student data available!");
            return;
        }

        int[][] assigned = new int[totalStudents][2];
        int[][] used = new int[ROWS][COLS];

        for (int i = 0; i < totalStudents; i++) {
            int bestR = -1, bestC = -1;
            double minPenalty = Double.MAX_VALUE;

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (used[r][c] == 1) continue;

                    double penalty = 0;
                    for (int k = 0; k < i; k++) {
                        int dist = Math.abs(assigned[k][0] - r) + Math.abs(assigned[k][1] - c);
                        if (dist == 0) dist = 1;
                        penalty += (double) friendship[i][k] / dist;
                    }

                    if (penalty < minPenalty) {
                        minPenalty = penalty;
                        bestR = r;
                        bestC = c;
                    }
                }
            }

            assigned[i][0] = bestR;
            assigned[i][1] = bestC;
            used[bestR][bestC] = 1;
        }

        // print & save arrangement
        try (FileWriter fw = new FileWriter("exam_arrangements.txt", true)) {
            String dateStr = getDateTime();
            fw.write("\n=== Exam Arrangement: " + dateStr + " ===\n");
            System.out.println("\n📘 --- Exam Seating Plan (" + dateStr + ") --- 📘");

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    boolean found = false;
                    for (int i = 0; i < totalStudents; i++) {
                        if (assigned[i][0] == r && assigned[i][1] == c) {
                            fw.write(String.format("[%-6s] ", students[i].name));
                            System.out.printf("[%-6s] ", students[i].name);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        fw.write("[------] ");
                        System.out.print("[------] ");
                    }
                }
                fw.write("\n");
                System.out.println();
            }
            System.out.println("✅ Exam seating saved in 'exam_arrangements.txt'");
        } catch (IOException e) {
            System.out.println("❌ Error saving exam seating!");
        }
    }

    // ---------------- MAIN ----------------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter classroom size (rows cols): ");
        ROWS = sc.nextInt();
        COLS = sc.nextInt();

        int choice;
        do {
            System.out.println("\n1. Enter Daily Seating");
            System.out.println("2. Generate Exam Seating");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            if (choice == 1) {
                totalStudents = 0;
                System.out.println("\nEnter seating (Roll Name Row Col). Type -1 to finish:");
                while (true) {
                    System.out.print("Roll: ");
                    int roll = sc.nextInt();
                    if (roll == -1) break;
                    System.out.print("Name: ");
                    String name = sc.next();
                    System.out.print("Row Col: ");
                    int row = sc.nextInt();
                    int col = sc.nextInt();

                    students[totalStudents++] = new Student(roll, name, row, col);
                }
                displaySeating();
                detectFriendships();
                saveDailySeating();

            } else if (choice == 2) {
                generateExamSeating();
            }

        } while (choice != 3);

        sc.close();
        System.out.println("👋 Program ended.");
    }
}

