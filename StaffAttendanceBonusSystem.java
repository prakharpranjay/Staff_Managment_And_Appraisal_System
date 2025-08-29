import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;

class Staff {
    String name, id, role;
    int attendanceCount;
    double rating;

    public Staff(String name, String id, String role) {
        this.name = name;
        this.id = id;
        this.role = role;
        this.attendanceCount = 0;
        this.rating = 0.0;
    }

    public String toDataString() {
        return name + "," + id + "," + role + "," + attendanceCount + "," + rating;
    }

    public static Staff fromDataString(String data) {
        String[] parts = data.split(",");
        if (parts.length != 5) throw new IllegalArgumentException("Corrupted staff data: " + data);
        Staff s = new Staff(parts[0], parts[1], parts[2]);
        s.rating = Double.parseDouble(parts[4]);
        s.attendanceCount = Integer.parseInt(parts[3]);
        return s;
    }

    public double calculateAppraisal() {
        return attendanceCount * 100 + rating * 500;
    }
}

public class StaffAttendanceBonusSystem extends JFrame {
    private JTextField nameField, idField, roleField, ratingField;
    private JTextArea displayArea;
    private JButton addButton, viewButton, punchButton, rateButton, appraiseButton;
    private final File staffFile = new File("staff_data.txt");

    public StaffAttendanceBonusSystem() {
        setTitle("Staff Appraisal Management System");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(5, 2));
        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("ID:"));
        idField = new JTextField();
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Role:"));
        roleField = new JTextField();
        inputPanel.add(roleField);
        inputPanel.add(new JLabel("Rating (1-5):"));
        ratingField = new JTextField();
        inputPanel.add(ratingField);

        
        addButton = new JButton("Add Staff");
        viewButton = new JButton("View All Staff");
        punchButton = new JButton("Punch Attendance");
        rateButton = new JButton("Rate Staff");
        appraiseButton = new JButton("Calculate Appraisal");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(punchButton);
        buttonPanel.add(rateButton);
        buttonPanel.add(appraiseButton);

        
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);

        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);


        addButton.addActionListener(e -> addStaff());
        viewButton.addActionListener(e -> viewAllStaff());
        punchButton.addActionListener(e -> punchAttendance());
        rateButton.addActionListener(e -> rateStaff());
        appraiseButton.addActionListener(e -> calculateAppraisal());

        setVisible(true);
    }

    private void addStaff() {
        Staff staff = new Staff(nameField.getText(), idField.getText(), roleField.getText());
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(staffFile, true))) {
            writer.write(staff.toDataString());
            writer.newLine();
            displayArea.setText("Staff added successfully.");
        } catch (IOException e) {
            displayArea.setText("Error writing staff data: " + e.getMessage());
        }
    }

    private void viewAllStaff() {
        try (BufferedReader reader = new BufferedReader(new FileReader(staffFile))) {
            displayArea.setText("");
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Staff s = Staff.fromDataString(line);
                    displayArea.append(s.name + " | ID: " + s.id + " | Role: " + s.role +
                            " | Attendance: " + s.attendanceCount + " | Rating: " + s.rating + "\n");
                } catch (Exception ex) {
                    displayArea.append("Skipped corrupted entry: " + line + "\n");
                }
            }
        } catch (IOException e) {
            displayArea.setText("Error reading staff data.");
        }
    }

    private void punchAttendance() {
        updateStaff(idField.getText(), (s) -> {
            s.attendanceCount++;
            return s;
        }, "Attendance punched successfully.");
    }

    private void rateStaff() {
        try {
            double rate = Double.parseDouble(ratingField.getText());
            if (rate < 1 || rate > 5) throw new NumberFormatException();
            updateStaff(idField.getText(), (s) -> {
                s.rating = rate;
                return s;
            }, "Rating updated.");
        } catch (NumberFormatException ex) {
            displayArea.setText("Invalid rating. Please enter a value between 1 and 5.");
        }
    }

    private void calculateAppraisal() {
        String id = idField.getText();
        List<Staff> staffList = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(staffFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Staff s = Staff.fromDataString(line);
                if (s.id.equals(id)) {
                    double appraisal = s.calculateAppraisal();
                    displayArea.setText("Appraisal for " + s.name + " (ID: " + s.id + ") is: Rs. " + appraisal);
                    found = true;
                }
                staffList.add(s);
            }
        } catch (IOException e) {
            displayArea.setText("Error reading file.");
            return;
        }

        if (!found) {
            displayArea.setText("Staff with ID " + id + " not found.");
        }
    }

    private void updateStaff(String id, Function<Staff, Staff> updater, String successMsg) {
        List<Staff> staffList = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(staffFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Staff s = Staff.fromDataString(line);
                if (s.id.equals(id)) {
                    s = updater.apply(s);
                    found = true;
                }
                staffList.add(s);
            }
        } catch (IOException e) {
            displayArea.setText("Error reading file.");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(staffFile))) {
            for (Staff s : staffList) {
                writer.write(s.toDataString());
                writer.newLine();
            }
            displayArea.setText(found ? successMsg : "Staff with ID " + id + " not found.");
        } catch (IOException e) {
            displayArea.setText("Error writing file.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StaffAttendanceBonusSystem::new);
    }
}
