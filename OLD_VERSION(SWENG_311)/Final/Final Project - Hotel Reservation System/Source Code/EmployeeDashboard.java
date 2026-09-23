import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EmployeeDashboard extends JPanel implements ActionListener {
    JButton empLogoutBtn, empReserveBtn, empCancelBtn, empShowRoombtn, empShowResRoomBtn,
            checkInBtn, checkOutBtn;
    JComboBox<String> reservedRooms, unreservedRooms;
    StartScreen parent;
    Connection conn;
    String empNum;

    public EmployeeDashboard(StartScreen parent, Connection conn, String empNum) throws SQLException {
        this.parent = parent;
        this.conn = conn;
        this.empNum = empNum;

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        //Fetch the employee's name using the empNum
        String employeeName = fetchEmployeeName(empNum);

        //Add a label to display the logged-in employee's name
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(new JLabel("Welcome, " + employeeName + "!"), gbc);

        //Current Reservations
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(new JLabel("Current Reservations: "), gbc);

        reservedRooms = new JComboBox<>();
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(reservedRooms, gbc);

        //Available Rooms
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Available Rooms: "), gbc);

        unreservedRooms = new JComboBox<>();
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(unreservedRooms, gbc);

        //Button Panel 1 (Reservation and Cancellation)
        JPanel buttonPanel1 = new JPanel(new GridLayout(1, 2, 5, 5));
        empReserveBtn = new JButton("Create Reservation");
        empCancelBtn = new JButton("Cancel Reservation");
        buttonPanel1.add(empReserveBtn);
        buttonPanel1.add(empCancelBtn);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(buttonPanel1, gbc);

        //Button Panel 2 (Room Info and Logout)
        JPanel buttonPanel2 = new JPanel(new GridLayout(1, 3, 5, 5));
        empShowRoombtn = new JButton("Show Room Info");
        empShowResRoomBtn = new JButton("Show Reserved Room Info");
        empLogoutBtn = new JButton("Logout");
        buttonPanel2.add(empShowRoombtn);
        buttonPanel2.add(empShowResRoomBtn);
        buttonPanel2.add(empLogoutBtn);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        add(buttonPanel2, gbc);

        //Button Panel 3 (Check-In and Check-Out)
        JPanel buttonPanel3 = new JPanel(new GridLayout(1, 2, 5, 5));
        checkInBtn = new JButton("Check-In");
        checkOutBtn = new JButton("Check-Out");
        buttonPanel1.add(checkInBtn);
        buttonPanel1.add(checkOutBtn);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        add(buttonPanel3, gbc);

        //Add action listeners
        empReserveBtn.addActionListener(this);
        empCancelBtn.addActionListener(this);
        empLogoutBtn.addActionListener(this);
        empShowRoombtn.addActionListener(this);
        empShowResRoomBtn.addActionListener(this);
        checkInBtn.addActionListener(this);
        checkOutBtn.addActionListener(this);

        //Load data into dropdowns
        loadReservations();
        loadAvailable();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == empReserveBtn) {
            try {
                ReserveRoom();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        } else if (e.getSource() == empCancelBtn) {
            CancelReservation();
        } else if (e.getSource() == empLogoutBtn) {
            parent.cardLayout.show(parent.mainPanel, "Menu");
        } else if (e.getSource() == empShowRoombtn) {
            try {
                ShowRoomInfo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        } else if (e.getSource() == empShowResRoomBtn) {
            ShowReservedRoomInfo();
        } else if (e.getSource() == checkInBtn) {
            CheckIn();
        } else if (e.getSource() == checkOutBtn) {
            CheckOut();
        }
    }

    private void ReserveRoom() throws SQLException {
        //Get the selected room number from the unreserved rooms dropdown
        String roomNum = (String) unreservedRooms.getSelectedItem();

        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "Please select a room to reserve.");
            return;
        }
        //Prompt the employee to enter the customer's username
        String custUsername = JOptionPane.showInputDialog(this, "Enter customer's username",
                "Customer Username", JOptionPane.PLAIN_MESSAGE);

        if (custUsername == null || custUsername.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer username cannot be empty.");
            return;
        }

        //Validate that the username exists in the Customer table
        String validateUserQuery = "SELECT COUNT(*) FROM Customer WHERE custUsername = ?";
        try (PreparedStatement validateStmt = conn.prepareStatement(validateUserQuery)) {
            validateStmt.setString(1, custUsername);

            try (ResultSet rs = validateStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    JOptionPane.showMessageDialog(this, "Customer username not found.");
                    return;
                }
            }
        }

        String query = "UPDATE Rooms SET reserved = ?, custUsername = ? WHERE roomNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the parameters in the query
            stmt.setBoolean(1, true);      //Set reserved = true
            stmt.setString(2, custUsername);  //Assign the room to the inputed customer
            stmt.setString(3, roomNum);   //Specify the room number to update

            //Execute the update query
            int rowsUpdated = stmt.executeUpdate();

            //Check if the update was successful
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Room " + roomNum +
                        " reserved successfully!");
                //Reload the reservations and available rooms
                loadReservations();
                loadAvailable();
            } else {
                JOptionPane.showMessageDialog(this, "Reservation failed. " +
                        "Room may no longer be available.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error making reservation: " + ex.getMessage());
        }
    }


    private void CancelReservation() {
        //Get the selected room number from the reserved rooms dropdown
        String roomNum = (String) reservedRooms.getSelectedItem();

        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "Please select a room reservation to cancel.");
            return;
        }

        String query = "UPDATE Rooms SET reserved = ?, custUsername = ? WHERE roomNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the parameters in the query
            stmt.setBoolean(1, false);      //Set reserved = false
            stmt.setString(2, null);  //De-assign the room to the logged-in user
            stmt.setString(3, roomNum);   //Specify the room number to update

            //Execute the update query
            int rowsUpdated = stmt.executeUpdate();

            //Check if the update was successful
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Cancelled reservation for room "
                        + roomNum + " successfully!");
                //Reload the reservations and available rooms
                loadReservations();
                loadAvailable();
            } else {
                JOptionPane.showMessageDialog(this, "Reservation cancellation failed. " +
                        "Room may not be reserved.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error making reservation: " +
                    ex.getMessage());
        }
    }

    private void loadReservations() throws SQLException {
        reservedRooms.removeAllItems();
        String query = "SELECT roomNum FROM Rooms WHERE reserved = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the reservation in the query
            stmt.setBoolean(1, true);

            //Execute the query and get the result
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reservedRooms.addItem(rs.getString("roomNum"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading reservation(s): " +
                    ex.getMessage());
        }
    }

    private void loadAvailable() throws SQLException{
        unreservedRooms.removeAllItems();
        String query = "SELECT roomNum FROM Rooms WHERE reserved = false";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Execute the query and get the result
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                unreservedRooms.addItem(rs.getString("roomNum"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading available room(s): " +
                    ex.getMessage());
        }
    }

    private void ShowRoomInfo() throws SQLException {
        String roomNum = (String) unreservedRooms.getSelectedItem();

        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "Please select a room to view its " +
                    "information.");
            return;
        }

        //Query to fetch room details
        String query = "SELECT * FROM Rooms WHERE roomNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, roomNum);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String roomType = rs.getString("roomType");
                    int numBeds = rs.getInt("numBeds");
                    float pricePerNight = rs.getFloat("pricePerNight");
                    boolean reserved = rs.getBoolean("reserved");
                    String custUsername = rs.getString("custUsername");

                    String message = String.format(
                            "Room Number: %s\nRoom Type: %s\nNumber of Beds: %d\nPrice per Night: $%.2f\n" +
                                    "Reserved: %s\nReserved By: %s",
                            roomNum, roomType, numBeds, pricePerNight, reserved ? "Yes" : "No",
                            reserved ? custUsername : "N/A"
                    );

                    JOptionPane.showMessageDialog(this, message, "Room Information", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No information found for the " +
                            "selected room.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error retrieving room information: "
                    + ex.getMessage());
        }
    }

    private void ShowReservedRoomInfo() {
        String roomNum = (String) reservedRooms.getSelectedItem();

        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "Please select a room to view its " +
                    "information.");
            return;
        }

        //Query to fetch room details
        String query = "SELECT * FROM Rooms WHERE roomNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, roomNum);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String roomType = rs.getString("roomType");
                    int numBeds = rs.getInt("numBeds");
                    float pricePerNight = rs.getFloat("pricePerNight");
                    boolean reserved = rs.getBoolean("reserved");
                    boolean checkedIn = rs.getBoolean("checkedIn");
                    String custUsername = rs.getString("custUsername");

                    String message = String.format(
                            "Room Number: %s\nRoom Type: %s\nNumber of Beds: %d\nPrice per Night: $%.2f\n" +
                                    "Reserved: %s\nChecked-In: %S\nReserved By: %s",
                            roomNum, roomType, numBeds, pricePerNight, reserved ? "Yes" : "No",
                            checkedIn ? "Yes" : "No", reserved ? custUsername : "N/A"
                    );

                    JOptionPane.showMessageDialog(this, message, "Room Information",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No information found for the " +
                            "selected room.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error retrieving room information: "
                    + ex.getMessage());
        }
    }

    private void CheckIn() {
        String roomNum = (String) reservedRooms.getSelectedItem();

        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "Please select a room to check-in.");
            return;
        }

        String query = "UPDATE Rooms SET checkedIn = ? WHERE roomNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the parameters in the query
            stmt.setBoolean(1, true);      //Set checkedIn = true
            stmt.setString(2, roomNum);   //Specify the room number to update

            //Execute the update query
            int rowsUpdated = stmt.executeUpdate();

            //Check if the update was successful
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Room " + roomNum +
                        " checked-in successfully!");
                //Reload the reservations and available rooms
                loadReservations();
                loadAvailable();
            } else {
                JOptionPane.showMessageDialog(this, "Check-In failed. " +
                        "Room may no longer be available.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error checking-in: " + ex.getMessage());
        }
    }

    private void CheckOut() {
        String roomNum = (String) reservedRooms.getSelectedItem();

        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "Please select a room to check-out.");
            return;
        }

        //Query to get check-in info
        String checkInQuery = "Select checkedIn from Rooms where roomNum = ?";
        try (PreparedStatement stmt = conn.prepareStatement(checkInQuery)) {
            //Set roomNum in query
            stmt.setString(1, roomNum);

            //execute the query
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    if (!rs.getBoolean("checkedIn")) {
                        JOptionPane.showMessageDialog(this, "Room must be check-in before checking-out.");
                        return;
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error error getting checking-in status: " + ex.getMessage());
        }

        String query = "UPDATE Rooms SET reserved = ?, checkedIn = ?, custUsername = ? WHERE roomNum = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            //Set the parameters in the query
            stmt.setBoolean(1, false);      //Set reservation = false
            stmt.setBoolean(2, false);      //Set checkedIn = false
            stmt.setString(3, null);        //Set custUsername = null
            stmt.setString(4, roomNum);   //Specify the room number to update

            //Execute the update query
            int rowsUpdated = stmt.executeUpdate();

            //Check if the update was successful
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Room " + roomNum +
                        " checked-out successfully!");
                //Reload the reservations and available rooms
                loadReservations();
                loadAvailable();
            } else {
                JOptionPane.showMessageDialog(this, "Check-Out failed. " +
                        "Room may no longer be available.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error checking-out: " + ex.getMessage());
        }
    }

    //Method to fetch the employee's name from the database
    private String fetchEmployeeName(String empNum) {
        String query = "SELECT empName FROM Employee WHERE empNum = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, empNum);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("empName");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching employee name: " + ex.getMessage());
        }
        return "Unknown Employee";
    }
}