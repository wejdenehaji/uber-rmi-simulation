import model.Ride;
import rmi.RideRemote;
import ui.Theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.rmi.Naming;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DriverClient extends JFrame {

    private RideRemote server;
    private String driverId;
    private String driverName;

    private List<Ride> currentRides;
    private int lastSelectedIndex = -1;

    private DefaultTableModel tableModel;
    private JTable            rideTable;
    private JTextArea         txtLog;
    private JButton           btnAccept, btnHistory, btnRefresh;
    private JLabel            lblStatus, lblCount;

    public DriverClient(String driverId, String driverName) {
        this.driverId   = driverId;
        this.driverName = driverName;

        Theme.apply();
        connectToServer();
        buildGUI();
        refreshRides();
        startPolling();
    }

    private void connectToServer() {
        try {
            server = (RideRemote) Naming.lookup("rmi://localhost:9002/ride");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to server!\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void buildGUI() {
        setTitle("MiniUber — Driver");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(Theme.headerPanel("Driver", driverName), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JSplitPane buildCenter() {
        String[] columns = {"Passenger", "From", "→", "To", "Price (DT)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        rideTable = new JTable(tableModel);
        styleTable(rideTable);

        lblCount = new JLabel("  Waiting rides: 0");
        lblCount.setFont(Theme.FONT_SMALL);
        lblCount.setForeground(Theme.TEXT_MUTED);

        JScrollPane tableScroll = new JScrollPane(rideTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));

        JPanel tablePanel = new JPanel(new BorderLayout(0, 6));
        tablePanel.setBackground(Theme.BG_DARK);
        tablePanel.setBorder(Theme.cardBorder("Available Ride Requests"));
        tablePanel.add(lblCount,      BorderLayout.NORTH);
        tablePanel.add(tableScroll,   BorderLayout.CENTER);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(Theme.FONT_MONO);
        txtLog.setBackground(Theme.BG_CARD);
        txtLog.setForeground(Theme.TEXT_PRIMARY);
        txtLog.setLineWrap(true);

        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(Theme.BG_DARK);
        logPanel.setBorder(Theme.cardBorder("Activity Log"));
        logPanel.add(logScroll, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, logPanel);
        split.setDividerLocation(300);
        split.setBorder(BorderFactory.createEmptyBorder(12, 14, 0, 14));
        split.setBackground(Theme.BG_DARK);
        return split;
    }

    private JPanel buildFooter() {
        btnAccept  = Theme.successButton("✔  Accept Selected Ride");
        btnHistory = Theme.ghostButton("📋  All Rides History");
        btnRefresh = Theme.ghostButton("↻  Refresh");

        btnAccept.addActionListener(e  -> acceptSelectedRide());
        btnHistory.addActionListener(e -> new RideHistoryWindow(null));
        btnRefresh.addActionListener(e -> refreshRides());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBackground(Theme.BG_DARK);
        btnPanel.add(btnAccept);
        btnPanel.add(btnHistory);
        btnPanel.add(btnRefresh);

        lblStatus = new JLabel("  Ready — polling every 2s");
        lblStatus.setFont(Theme.FONT_SMALL);
        lblStatus.setForeground(Theme.TEXT_MUTED);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.BG_DARK);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 14, 16)
        ));
        footer.add(btnPanel,  BorderLayout.WEST);
        footer.add(lblStatus, BorderLayout.EAST);
        return footer;
    }

    private void styleTable(JTable t) {
        t.setBackground(Theme.BG_CARD);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.FONT_BODY);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(Theme.ACCENT);
        t.setSelectionForeground(Theme.BG_DARK);

        JTableHeader header = t.getTableHeader();
        header.setBackground(Theme.BG_DARK);
        header.setForeground(Theme.ACCENT);
        header.setFont(Theme.FONT_LABEL);
        header.setReorderingAllowed(false);

        int[] widths = {130, 120, 30, 120, 90, 90};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        t.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        t.setDefaultRenderer(Object.class, new AlternatingRowRenderer());


        t.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) {
                int row = t.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    lastSelectedIndex = row;
                    btnAccept.setText("✔  Accept Ride #" + (row + 1));
                }
            }
        });
    }

    private void refreshRides() {
        try {
            currentRides = server.getAvailableRides();
            tableModel.setRowCount(0);  // clear all rows

            for (Ride r : currentRides) {
                tableModel.addRow(new Object[]{
                        r.getPassengerName(),
                        r.getFrom(),
                        "→",
                        r.getTo(),
                        String.format("%.2f", r.getPrice()),
                        r.getStatus()
                });
            }

            lblCount.setText("  Waiting rides: " + currentRides.size());
            lblStatus.setText("  " + currentRides.size() + " ride(s) — last refresh: " + now());

            if (lastSelectedIndex >= 0 && lastSelectedIndex < currentRides.size()) {
                rideTable.setRowSelectionInterval(lastSelectedIndex, lastSelectedIndex);
            } else {
                lastSelectedIndex = -1;
                btnAccept.setText("✔  Accept Selected Ride");
            }

        } catch (Exception e) {
            log("⚠  Error: " + e.getMessage());
            lblStatus.setText("  Connection error");
        }
    }

    private void acceptSelectedRide() {
        if (lastSelectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Select a ride from the table first.");
            return;
        }
        if (currentRides == null || lastSelectedIndex >= currentRides.size()) {
            JOptionPane.showMessageDialog(this, "Ride no longer available. Please refresh.");
            lastSelectedIndex = -1;
            return;
        }

        Ride r = currentRides.get(lastSelectedIndex);
        try {
            boolean accepted = server.acceptRide(r.getRideId(), driverName);
            if (accepted) {
                log("✔  Ride ACCEPTED!");
                log("   Passenger: " + r.getPassengerName());
                log("   Route:     " + r.getFrom() + " → " + r.getTo());
                log("   Price:     " + r.getPrice() + " DT");
                lblStatus.setText("  Go pick up " + r.getPassengerName() + "!");
            } else {
                log("✗  Too late — another driver already took that ride.");
                lblStatus.setText("  Ride taken by another driver");
            }
        } catch (Exception e) {
            log("⚠  Error: " + e.getMessage());
        }

        refreshRides();  // always refresh after an accept attempt
    }

    private void startPolling() {
        Thread poller = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000);
                    SwingUtilities.invokeLater(this::refreshRides);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {}
            }
        });
        poller.setDaemon(true);  // dies when app closes
        poller.start();
    }


    private void log(String msg) {
        txtLog.append(now() + "  " + msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength()); // scroll to bottom
    }

    private String now() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }


    class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            if (!sel) {
                setBackground(row % 2 == 0 ? Theme.BG_CARD : new Color(0x222638));
                setForeground(Theme.TEXT_PRIMARY);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            String status = v != null ? v.toString() : "";
            setHorizontalAlignment(CENTER);
            if (!sel) {
                switch (status) {
                    case "WAITING":   setForeground(Theme.ACCENT);   break;
                    case "ACCEPTED":  setForeground(Theme.SUCCESS);  break;
                    case "CANCELLED": setForeground(Theme.DANGER);   break;
                    default:          setForeground(Theme.TEXT_MUTED);
                }
            }
            return this;
        }
    }

    public static void main(String[] args) {
        Theme.apply();
        SwingUtilities.invokeLater(() -> {
            JTextField tfId   = Theme.styledField("e.g. D001");
            JTextField tfName = Theme.styledField("e.g. Hamza");

            JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
            form.add(Theme.muted("Driver ID:"));  form.add(tfId);
            form.add(Theme.muted("Your Name:")); form.add(tfName);

            int result = JOptionPane.showConfirmDialog(
                    null, form, "Driver Login", JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                String id   = tfId.getText().trim();
                String name = tfName.getText().trim();
                if (!id.isEmpty() && !name.isEmpty()) {
                    new DriverClient(id, name);
                }
            }
        });
    }
}