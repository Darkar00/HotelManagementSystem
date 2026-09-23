import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CustomerLoginPanel extends JPanel implements ActionListener {
    JTextField custUsernameField;
    JPasswordField custPasswordField;
    JButton custLoginSubmitBtn, custRegisterBtn, custBackBtn;
    StartScreen parent;
    Connection conn;

    public CustomerLoginPanel(StartScreen parent, Connection conn) throws SQLException {
        this.parent = parent;
        this.conn = conn;

        setLayout(new GridLayout(4, 1, 5, 5));

        custUsernameField = new JTextField(15);
        custPasswordField = new JPasswordField(15);
        custLoginSubmitBtn = new JButton("Login");
        custRegisterBtn = new JButton("Register");
        custBackBtn = new JButton("Back");

        custLoginSubmitBtn.addActionListener(this);
        custRegisterBtn.addActionListener(this);
        custBackBtn.addActionListener(this);

        add(new JLabel("Username: "));
        add(custUsernameField);
        add(new JLabel("Password: "));
        add(custPasswordField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(custLoginSubmitBtn);
        buttonPanel.add(custRegisterBtn);
        buttonPanel.add(custBackBtn);

        add(buttonPanel);

        //Create Customer table
        createCustomerTable();
    }

    private void createCustomerTable() throws SQLException {
        //Add reservation array to database when implemented
        String query = "CREATE TABLE Customer (" +
                "custUsername VARCHAR(15) PRIMARY KEY, " +
                "custPassword VARCHAR(15), " +
                "custName VARCHAR(30))";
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
        if (e.getSource() == custLoginSubmitBtn) {
           CustomerLogin();
        } else if (e.getSource() == custRegisterBtn) {
            parent.cardLayout.show(parent.mainPanel, "CustomerRegister");
        } else if (e.getSource() == custBackBtn) {
            parent.cardLayout.show(parent.mainPanel, "Menu");
        }
    }

    private void CustomerLogin() {
        String username = custUsernameField.getText();
        String password = new String(custPasswordField.getPassword());

        //SQL query to check if the username exists in the database
        String query = "SELECT custPassword FROM Customer WHERE custUsername = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the username in the query
            stmt.setString(1, username);

            //Execute the query and get the result
            ResultSet rs = stmt.executeQuery();

            //Check if the user exists
            if (rs.next()) {
                //Retrieve the stored password from the database
                String storedPassword = rs.getString("custPassword");

                //Compare the entered password with the stored password
                if (password.equals(storedPassword)) {
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    CustomerDashboard customerDashboard = new CustomerDashboard(parent, conn, username);
                    parent.mainPanel.add(customerDashboard, "CustomerDashboard");
                    parent.cardLayout.show(parent.mainPanel, "CustomerDashboard");
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect password. " +
                            "Please try again.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Username not found. " +
                        "Please register.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error checking login: " +
                    ex.getMessage());
        }
    }
}


