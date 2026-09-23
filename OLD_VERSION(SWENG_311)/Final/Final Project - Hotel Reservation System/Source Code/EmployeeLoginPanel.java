import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EmployeeLoginPanel extends JPanel implements ActionListener {
    JTextField empNumberField;
    JPasswordField empPasswordField;
    JButton empLoginSubmitBtn, empBackBtn;
    StartScreen parent;
    Connection conn;

    public EmployeeLoginPanel(StartScreen parent, Connection conn) throws SQLException {
        this.parent = parent;
        this.conn = conn;

        setLayout(new GridLayout(4, 1, 5, 5));

        empNumberField = new JTextField(15);
        empPasswordField = new JPasswordField(15);
        empLoginSubmitBtn = new JButton("Login");
        empBackBtn = new JButton("Back");

        empLoginSubmitBtn.addActionListener(this);
        empBackBtn.addActionListener(this);

        add(new JLabel("Employee Number: "));
        add(empNumberField);
        add(new JLabel("Password: "));
        add(empPasswordField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(empLoginSubmitBtn);
        buttonPanel.add(empBackBtn);

        add(buttonPanel);

        //Create Employee table
        createEmployeeTable();
        insertEmployees();
    }

    private void createEmployeeTable() throws SQLException {
        String query = "CREATE TABLE Employee (" +
                "empNum VARCHAR(15) PRIMARY KEY, " +
                "empPassword VARCHAR(15), " +
                "empName VARCHAR(30))";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(query);
        } catch (SQLException ex) {
            if (ex.getSQLState().equals("X0Y32")) {
                return;
            } else {
                throw ex;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == empLoginSubmitBtn) {
            EmployeeLogin();
        } else if (e.getSource() == empBackBtn) {
            parent.cardLayout.show(parent.mainPanel, "Menu");
        }
    }

    private void EmployeeLogin() {
        String empNum = empNumberField.getText();
        String password = new String(empPasswordField.getPassword());
        //SQL query to check if the username exists in the database
        String query = "SELECT empPassword FROM Employee WHERE empNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the employee number in the query
            stmt.setString(1, empNum);

            //Execute the query and get the result
            ResultSet rs = stmt.executeQuery();

            //Check if the employee exists
            if (rs.next()) {
                //Retrieve the stored password from the database
                String storedPassword = rs.getString("empPassword");

                //Compare the entered password with the stored password
                if (password.equals(storedPassword)) {
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    EmployeeDashboard employeeDashboard = new EmployeeDashboard(parent, conn, empNum);
                    parent.mainPanel.add(employeeDashboard, "EmployeeDashboard");
                    parent.cardLayout.show(parent.mainPanel, "EmployeeDashboard");
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect password. " +
                            "Please try again.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error checking login: " +
                    ex.getMessage());
        }
    }

    private void insertEmployees() throws SQLException {
        String query = "INSERT INTO Employee (empNum, empPassword, empName) VALUES" +
                " (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, "1234");
            pstmt.setString(2, "Fido104");
            pstmt.setString(3, "Wilson John");
            pstmt.executeUpdate();

            pstmt.setString(1, "5678");
            pstmt.setString(2, "JohnMadden");
            pstmt.setString(3, "John Madden");
            pstmt.executeUpdate();

            pstmt.setString(1, "9101");
            pstmt.setString(2, "Waldo12");
            pstmt.setString(3, "Lily Luke");
            pstmt.executeUpdate();

            pstmt.setString(1, "1112");
            pstmt.setString(2, "TiredMan");
            pstmt.setString(3, "Peter Piper");
            pstmt.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException ex) {
            return;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent, "Error while inserting employees: " + ex.getMessage());
        }

    }
}

