import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RoomDatabase extends Component {
    StartScreen parent;
    Connection conn;

    public RoomDatabase(StartScreen parent, Connection conn) throws SQLException {
        this.parent = parent;
        this.conn = conn;

        CreateRoomTable();
        InsertRooms();
    }

    private void CreateRoomTable() throws SQLException {
        String query = "CREATE TABLE Rooms (" +
                "roomNum VARCHAR(3) PRIMARY KEY, " +
                "roomType VARCHAR(15), " +
                "numBeds INT, " +
                "pricePerNight FLOAT, " +
                "reserved BOOLEAN, " +
                "checkedIn BOOLEAN DEFAULT false, " +
                "custUsername VARCHAR(15))";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(query);
        } catch (SQLException ex) {
            if (ex.getSQLState().equals("X0Y32")) { // Table exists
                return;
            } else {
                throw ex;
            }
        }
    }


    private void InsertRooms() throws SQLException {
        String query = "INSERT INTO Rooms (roomNum, roomType, numBeds, pricePerNight, reserved) VALUES" +
                " (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, "001");
            pstmt.setString(2, "Single");
            pstmt.setInt(3, 1);
            pstmt.setFloat(4, 100);
            pstmt.setBoolean(5, false);
            pstmt.executeUpdate();

            pstmt.setString(1, "002");
            pstmt.setString(2, "Double");
            pstmt.setInt(3, 2);
            pstmt.setFloat(4, 150);
            pstmt.setBoolean(5, false);
            pstmt.executeUpdate();

            pstmt.setString(1, "003");
            pstmt.setString(2, "Suite");
            pstmt.setInt(3, 3);
            pstmt.setFloat(4, 250);
            pstmt.setBoolean(5, false);
            pstmt.executeUpdate();

            pstmt.setString(1, "004");
            pstmt.setString(2, "Single");
            pstmt.setInt(3, 1);
            pstmt.setFloat(4, 100);
            pstmt.setBoolean(5, false);
            pstmt.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException ex) {
            return;
        } catch (SQLException ex) {
            //Catch general SQL exceptions
            JOptionPane.showMessageDialog(parent, "Error while inserting rooms: " + ex.getMessage());
        }
    }
}
