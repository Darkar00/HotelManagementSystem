import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CustomerRegisterPanel extends JPanel implements ActionListener {
    JTextField custRegisterUserField, custRegisterNameField;
    JPasswordField custRegisterPassField;
    JButton custRegisterSubmitBtn, custRegisterBackBtn;
    StartScreen parent;
    Connection conn;

    public CustomerRegisterPanel(StartScreen parent, Connection conn) {
        this.parent = parent;
        this.conn = conn;

        setLayout(new GridLayout(4, 1, 5, 5));

        custRegisterUserField = new JTextField(15);
        custRegisterNameField = new JTextField(30);
        custRegisterPassField = new JPasswordField(15);
        custRegisterSubmitBtn = new JButton("Register");
        custRegisterBackBtn = new JButton("Back");

        custRegisterSubmitBtn.addActionListener(this);
        custRegisterBackBtn.addActionListener(this);

        add(new JLabel("Username: "));
        add(custRegisterUserField);
        add(new JLabel("Password: "));
        add(custRegisterPassField);
        add(new JLabel("Name: "));
        add(custRegisterNameField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(custRegisterSubmitBtn);
        buttonPanel.add(custRegisterBackBtn);

        add(buttonPanel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == custRegisterSubmitBtn) {
            String username = custRegisterUserField.getText();
            String password = new String(custRegisterPassField.getPassword());
            String name = custRegisterNameField.getText();

            try {
                String query = "INSERT INTO Customer (custUsername, custPassword, custName) VALUES (?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                pstmt.setString(3, name);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Customer registered successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else if (e.getSource() == custRegisterBackBtn) {
            parent.cardLayout.show(parent.mainPanel, "CustomerLogin");
        }
    }
}

