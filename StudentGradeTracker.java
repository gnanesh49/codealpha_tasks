import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class StudentGradeTracker {

    // List to store students
    private static ArrayList<Student> students = new ArrayList<>();
    
    // UI Components
    private static JFrame frame;
    private static JTextField nameField, gradeField;
    private static JTextArea resultArea;
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentGradeTracker().createGUI();
        });
    }

    // Constructor to set up the GUI
    public StudentGradeTracker() {
        frame = new JFrame("Student Grade Tracker");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        
        nameField = new JTextField();
        gradeField = new JTextField();
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        
        // Panel to take input (name and grade)
        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Grade:"));
        inputPanel.add(gradeField);
        
        // Buttons to add student and show summary
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Student");
        JButton showSummaryButton = new JButton("Show Summary");
        
        buttonPanel.add(addButton);
        buttonPanel.add(showSummaryButton);
        
        // Adding components to the frame
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(new JScrollPane(resultArea), BorderLayout.SOUTH);
        
        // Add action listeners to the buttons
        addButton.addActionListener(this::addStudent);
        showSummaryButton.addActionListener(this::showSummary);
    }

    // Method to create the GUI
    private void createGUI() {
        frame.setVisible(true);
    }

    // Method to add a student
    private void addStudent(ActionEvent event) {
        try {
            String name = nameField.getText().trim();
            int grade = Integer.parseInt(gradeField.getText().trim());
            
            // Check for empty name field
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid name.");
                return;
            }

            // Validate grade input
            if (grade < 0 || grade > 100) {
                JOptionPane.showMessageDialog(frame, "Grade must be between 0 and 100.");
                return;
            }

            // Add student to the list
            students.add(new Student(name, grade));
            JOptionPane.showMessageDialog(frame, "Student added successfully.");
            
            // Clear input fields after adding student
            nameField.setText("");
            gradeField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid numeric grade.");
        }
    }

    // Method to show the summary of students and their grades
    private void showSummary(ActionEvent event) {
        if (students.isEmpty()) {
            resultArea.setText("No students in the list.");
            return;
        }

        // Calculations for summary
        StringBuilder summary = new StringBuilder("Student Grade Summary:\n");
        int totalGrades = 0;
        int highestGrade = Integer.MIN_VALUE;
        int lowestGrade = Integer.MAX_VALUE;

        for (Student student : students) {
            summary.append(student.getName()).append(" - Grade: ").append(student.getGrade()).append("\n");
            totalGrades += student.getGrade();
            highestGrade = Math.max(highestGrade, student.getGrade());
            lowestGrade = Math.min(lowestGrade, student.getGrade());
        }

        double averageGrade = (double) totalGrades / students.size();
        
        // Display the calculated summary
        summary.append("\nAverage Grade: ").append(String.format("%.2f", averageGrade));
        summary.append("\nHighest Grade: ").append(highestGrade);
        summary.append("\nLowest Grade: ").append(lowestGrade);
        
        resultArea.setText(summary.toString());
    }

    // Student class to represent each student and their grade
    static class Student {
        private String name;
        private int grade;

        // Constructor
        public Student(String name, int grade) {
            this.name = name;
            this.grade = grade;
        }

        // Getters
        public String getName() {
            return name;
        }

        public int getGrade() {
            return grade;
        }
    }
}
