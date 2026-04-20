import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VolunteerGUI {

    static final String DB_URL = "jdbc:mysql://localhost:3306/volunteer_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    JFrame frame;

    // Volunteers
    DefaultTableModel vModel;
    JTable vTable;

    // Event
    DefaultTableModel eModel;
    JTable eTable;

    public VolunteerGUI() {
        frame = new JFrame("Volunteer Management System");
        frame.setSize(900, 500);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Volunteers", volunteerPanel());
        tabs.add("Event", eventPanel());

        frame.add(tabs);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // ===================== VOLUNTEERS =====================
    void loadVolunteers() {
        vModel.setRowCount(0);
        try (Connection c = getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM volunteers")) {

            while (rs.next()) {
                vModel.addRow(new Object[]{
                        rs.getString("volunteer_id"),
                        rs.getString("name"),
                        rs.getInt("hours")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    JPanel volunteerPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        vModel = new DefaultTableModel(new String[]{"ID", "Name", "Hours"}, 0);
        vTable = new JTable(vModel);

        JPanel btn = new JPanel();

        JButton load = new JButton("Load");
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        btn.add(load); btn.add(add); btn.add(update); btn.add(delete);

        load.addActionListener(e -> loadVolunteers());

        // ✅ FIXED INSERT
        add.addActionListener(e -> {
            try {
                String id = JOptionPane.showInputDialog("ID");
                String name = JOptionPane.showInputDialog("Name");
                int hours = Integer.parseInt(JOptionPane.showInputDialog("Hours"));

                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "INSERT INTO volunteers (volunteer_id, name, hours) VALUES (?, ?, ?)")) {

                    ps.setString(1, id);
                    ps.setString(2, name);
                    ps.setInt(3, hours);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Added Successfully");
                loadVolunteers();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        update.addActionListener(e -> {
            int row = vTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row");
                return;
            }

            try {
                String id = vModel.getValueAt(row, 0).toString();
                int hours = Integer.parseInt(JOptionPane.showInputDialog("New Hours"));

                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "UPDATE volunteers SET hours=? WHERE volunteer_id=?")) {

                    ps.setInt(1, hours);
                    ps.setString(2, id);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Updated Successfully");
                loadVolunteers();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        delete.addActionListener(e -> {
            int row = vTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row");
                return;
            }

            try {
                String id = vModel.getValueAt(row, 0).toString();

                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "DELETE FROM volunteers WHERE volunteer_id=?")) {

                    ps.setString(1, id);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Deleted Successfully");
                loadVolunteers();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        panel.add(new JScrollPane(vTable), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    // ===================== EVENT =====================
    void loadEvents() {
        eModel.setRowCount(0);
        try (Connection c = getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM event")) {

            while (rs.next()) {
                eModel.addRow(new Object[]{
                        rs.getString("event_id"),
                        rs.getString("event_name"),
                        rs.getString("location")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    JPanel eventPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        eModel = new DefaultTableModel(new String[]{"Event ID", "Event Name", "Location"}, 0);
        eTable = new JTable(eModel);

        JPanel btn = new JPanel();

        JButton load = new JButton("Load");
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        btn.add(load); btn.add(add); btn.add(update); btn.add(delete);

        load.addActionListener(e -> loadEvents());

        // ✅ FIXED INSERT
        add.addActionListener(e -> {
            try {
                String id = JOptionPane.showInputDialog("Event ID");
                String name = JOptionPane.showInputDialog("Event Name");
                String loc = JOptionPane.showInputDialog("Location");

                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "INSERT INTO event (event_id, event_name, location) VALUES (?, ?, ?)")) {

                    ps.setString(1, id);
                    ps.setString(2, name);
                    ps.setString(3, loc);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Added Successfully");
                loadEvents();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        update.addActionListener(e -> {
            int row = eTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row");
                return;
            }

            try {
                String id = eModel.getValueAt(row, 0).toString();
                String loc = JOptionPane.showInputDialog("New Location");

                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "UPDATE event SET location=? WHERE event_id=?")) {

                    ps.setString(1, loc);
                    ps.setString(2, id);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Updated Successfully");
                loadEvents();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        delete.addActionListener(e -> {
            int row = eTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row");
                return;
            }

            try {
                String id = eModel.getValueAt(row, 0).toString();

                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "DELETE FROM event WHERE event_id=?")) {

                    ps.setString(1, id);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Deleted Successfully");
                loadEvents();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        panel.add(new JScrollPane(eTable), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    public static void main(String[] args) {
        new VolunteerGUI();
    }
}