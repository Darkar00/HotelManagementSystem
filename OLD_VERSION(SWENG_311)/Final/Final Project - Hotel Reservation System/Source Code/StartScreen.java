/**Andrew Kuntz, Jacob Riggs
 * SWENG 311
 * Final Project - Hotel Management System
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StartScreen extends JFrame implements ActionListener {
    JButton custLoginBtn, empLoginBtn, exitBtn;
    JPanel mainPanel;
    CardLayout cardLayout;
    Connection conn;
    String dbName = "Hotel";
    String connectionURL = "jdbc:derby:" + dbName + ";create=true";

    public StartScreen() throws SQLException {
        setTitle("Hotel");
        setSize(700, 300);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        //Main menu panel
        JPanel menuPanel = new JPanel();
        custLoginBtn = new JButton("Customer Login");
        empLoginBtn = new JButton("Employee Login");
        exitBtn = new JButton("Exit");

        menuPanel.add(custLoginBtn);
        menuPanel.add(empLoginBtn);
        menuPanel.add(exitBtn);

        custLoginBtn.addActionListener(this);
        empLoginBtn.addActionListener(this);
        exitBtn.addActionListener(this);

        mainPanel.add(menuPanel, "Menu");

        try {
            conn = DriverManager.getConnection(connectionURL);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
        }

        //Create Hotel Room table
        new RoomDatabase(this, conn);

        //Adding panels
        mainPanel.add(new CustomerLoginPanel(this, conn), "CustomerLogin");
        mainPanel.add(new CustomerRegisterPanel(this, conn), "CustomerRegister");
        mainPanel.add(new EmployeeLoginPanel(this, conn), "EmployeeLogin");

        add(mainPanel);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == custLoginBtn) {
            cardLayout.show(mainPanel, "CustomerLogin");
        } else if (e.getSource() == empLoginBtn) {
            cardLayout.show(mainPanel, "EmployeeLogin");
        } else if (e.getSource() == exitBtn) {
            System.exit(0);
        }
    }

    public static void main(String[] args) throws SQLException {
        new StartScreen();
    }
}
