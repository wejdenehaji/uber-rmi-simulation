import model.Ride;
import rmi.RideRemote;
import ui.Theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

public class RideHistoryWindow extends JFrame {

    private RideRemote rideService;
    private DefaultTableModel tableModel;
    private JLabel lblCount;
    private JLabel lblWaiting;
    private JLabel lblAccepted;
    private JLabel lblCancelled;
    private String passengerId;

    public RideHistoryWindow(String passengerId) {
        this.passengerId = passengerId;
        Theme.apply();
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 9002);
            rideService = (RideRemote) registry.lookup("ride");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Failed to connect to server:\n" + ex.getMessage(),
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }

        buildGUI();
        refresh();
    }

    private void buildGUI() {
        boolean isAdmin = (passengerId == null);
        setTitle(isAdmin ? "MiniUber — All Rides (Admin)" : "MiniUber — My Ride History");
        setSize(900, 500);
        setMinimumSize(new Dimension(750, 400));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 0));


        add(Theme.headerPanel(isAdmin ? "Admin" : "Passenger", isAdmin ? "All Rides" : "My History"),
                BorderLayout.NORTH);

        add(buildStatsBar(), BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildStatsBar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(Theme.BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_DARK);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        statsPanel.setBackground(Theme.BG_DARK);

        lblCount = statLabel("Total", "0", Theme.TEXT_MUTED);
        lblWaiting  = statLabel("Waiting", "0", Theme.ACCENT);
        lblAccepted  = statLabel("Accepted", "0", Theme.SUCCESS);
        lblCancelled = statLabel("Cancelled", "0", Theme.DANGER);

        statsPanel.add(lblCount);
        statsPanel.add(separatorV());
        statsPanel.add(lblWaiting);
        statsPanel.add(lblAccepted);
        statsPanel.add(lblCancelled);

        JButton btnRefresh = Theme.ghostButton("↻  Refresh");
        btnRefresh.addActionListener(e -> refresh());

        topBar.add(statsPanel, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);
        wrapper.add(topBar, BorderLayout.NORTH);


        String[] cols = {"Ride ID", "Passenger", "Driver", "From", "To", "Price", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        styleHistoryTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Theme.BG_DARK);
        tableCard.setBorder(Theme.cardBorder("Ride Records"));
        tableCard.add(scroll, BorderLayout.CENTER);

        wrapper.add(tableCard, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel statLabel(String title, String value, Color color) {
        JLabel l = new JLabel("<html><span style='color:#8892A4;font-size:9px'>" +
                title + "</span><br><b><font size='+1'>" + value + "</font></b></html>");
        l.setForeground(color);
        l.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return l;
    }

    private JSeparator separatorV() {
        JSeparator s = new JSeparator(JSeparator.VERTICAL);
        s.setForeground(Theme.BORDER);
        s.setPreferredSize(new Dimension(1, 30));
        return s;
    }

    private void styleHistoryTable(JTable t) {
        t.setBackground(Theme.BG_CARD);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.FONT_BODY);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(0xF5A623));
        t.setSelectionForeground(Theme.BG_DARK);

        JTableHeader header = t.getTableHeader();
        header.setBackground(Theme.BG_DARK);
        header.setForeground(Theme.ACCENT);
        header.setFont(Theme.FONT_LABEL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.BORDER));
        header.setReorderingAllowed(false);

        int[] widths = {160, 120, 110, 110, 110, 80, 90};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        t.setDefaultRenderer(Object.class, new HistoryRowRenderer());
        t.getColumnModel().getColumn(6).setCellRenderer(new HistoryStatusRenderer());
    }


    private void refresh() {
        try {
            List<Ride> rides = loadData();
            updateTable(rides);

            long waiting = rides.stream().filter(r -> "WAITING".equals(r.getStatus())).count();
            long accepted = rides.stream().filter(r -> "ACCEPTED".equals(r.getStatus())).count();
            long cancelled = rides.stream().filter(r -> "CANCELLED".equals(r.getStatus())).count();

            updateStatLabel(lblCount,"Total",String.valueOf(rides.size()),    Theme.TEXT_MUTED);
            updateStatLabel(lblWaiting,"Waiting",String.valueOf(waiting),          Theme.ACCENT);
            updateStatLabel(lblAccepted,"Accepted", String.valueOf(accepted),         Theme.SUCCESS);
            updateStatLabel(lblCancelled,"Cancelled", String.valueOf(cancelled),        Theme.DANGER);

        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this,
                    "Error fetching rides:\n" + e.getMessage(),
                    "Server Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatLabel(JLabel l, String title, String value, Color color) {
        l.setText("<html><span style='color:#8892A4;font-size:9px'>" +
                title + "</span><br><b><font size='+1'>" + value + "</font></b></html>");
        l.setForeground(color);
    }

    private List<Ride> loadData() throws RemoteException {
        if (passengerId == null) {
            return rideService.getAllRides();
        } else {
            Ride ride = rideService.getMyRide(passengerId);
            List<Ride> list = new ArrayList<>();
            if (ride != null) list.add(ride);
            return list;
        }
    }

    private void updateTable(List<Ride> rides) {
        tableModel.setRowCount(0);
        for (Ride r : rides) {
            tableModel.addRow(new Object[]{
                    r.getRideId(),
                    r.getPassengerName(),
                    (r.getDriverName() != null && !r.getDriverName().isEmpty())
                            ? r.getDriverName() : "—",
                    r.getFrom(),
                    r.getTo(),
                    String.format("%.2f DT", r.getPrice()),
                    r.getStatus()
            });
        }
    }

    class HistoryRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                                                       boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            if (!sel) {
                String status = "";
                try { status = (String) t.getValueAt(row, 6); } catch (Exception ignored) {}
                switch (status) {
                    case "ACCEPTED":
                        setBackground(Theme.ACCEPTED_BG);
                        setForeground(Theme.TEXT_PRIMARY);
                        break;
                    case "CANCELLED":
                        setBackground(Theme.CANCELLED_BG);
                        setForeground(Theme.TEXT_MUTED);
                        break;
                    default: // WAITING
                        setBackground(row%2==0 ? Theme.BG_CARD : new Color(0x222638));
                        setForeground(Theme.TEXT_PRIMARY);
                }
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    class HistoryStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                                                       boolean sel, boolean foc, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            String s = v != null ? v.toString() : "";
            lbl.setHorizontalAlignment(CENTER);
            lbl.setFont(Theme.FONT_LABEL);
            if (!sel) {
                switch (s) {
                    case "WAITING":   lbl.setForeground(Theme.ACCENT);  break;
                    case "ACCEPTED":  lbl.setForeground(Theme.SUCCESS); break;
                    case "CANCELLED": lbl.setForeground(Theme.DANGER);  break;
                    default:lbl.setForeground(Theme.TEXT_MUTED);
                }
            }
            return lbl;
        }
    }
}