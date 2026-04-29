import model.Ride;
import rmi.RideRemote;
import ui.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.rmi.Naming;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PassengerClient extends JFrame {

    private RideRemote server;

    private String passengerId;
    private String passengerName;
    private String currentRideId;   // null when no ride is active

    private JTextField txtFrom, txtTo, txtPrice, txtRaise;
    private JLabel     lblMinPrice, lblStatus, lblBadge;
    private JTextArea  txtLog;
    private JButton    btnRequest, btnCancel, btnRaise, btnHistory;

    public PassengerClient(String passengerId, String passengerName) {
        this.passengerId   = passengerId;
        this.passengerName = passengerName;
        this.currentRideId = null;

        Theme.apply();
        connectToServer();
        buildGUI();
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
        setTitle("MiniUber — Passenger");
        setSize(520, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(Theme.headerPanel("Passenger", passengerName), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(Theme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        center.add(buildRequestCard());
        center.add(Box.createVerticalStrut(12));   // 12px gap
        center.add(buildStatusCard());
        center.add(Box.createVerticalStrut(12));
        center.add(buildNegotiationCard());

        return center;
    }

    private JPanel buildRequestCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_CARD);
        card.setBorder(Theme.cardBorder("📍  Request a Ride"));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        GridBagConstraints g = new GridBagConstraints();
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 4, 5, 4);

        g.gridx = 0; g.gridy = 0; g.weightx = 0.3;
        card.add(Theme.muted("From"), g);
        g.gridx = 1; g.weightx = 0.7;
        txtFrom = Theme.styledField("Pickup location");
        card.add(txtFrom, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0.3;
        card.add(Theme.muted("To"), g);
        g.gridx = 1; g.weightx = 0.7;
        txtTo = Theme.styledField("Destination");
        card.add(txtTo, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0.3;
        card.add(Theme.muted("Min price (DT)"), g);
        g.gridx = 1; g.weightx = 0.7;
        lblMinPrice = new JLabel("  —");
        lblMinPrice.setFont(Theme.FONT_BODY);
        lblMinPrice.setForeground(Theme.SUCCESS);
        card.add(lblMinPrice, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0.3;
        card.add(Theme.muted("Your offer (DT)"), g);
        g.gridx = 1; g.weightx = 0.7;
        txtPrice = Theme.styledField("e.g. 12.50");
        card.add(txtPrice, g);

        g.gridx = 0; g.gridy = 4; g.gridwidth = 2;
        g.insets = new Insets(12, 4, 0, 4);
        btnRequest = Theme.accentButton("Request Ride  →");
        card.add(btnRequest, g);

        // When user leaves the "To" field, recalculate min price
        txtTo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                updateMinPriceLabel();
            }
        });

        btnRequest.addActionListener(e -> requestRide());
        return card;
    }

    private JPanel buildStatusCard() {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(Theme.cardBorder("📡  Live Status"));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        lblBadge = new JLabel("  IDLE  ");
        lblBadge.setFont(Theme.FONT_LABEL);
        lblBadge.setForeground(Theme.TEXT_MUTED);
        lblBadge.setBackground(Theme.BG_INPUT);
        lblBadge.setOpaque(true);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BG_CARD);
        top.add(lblBadge, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(Theme.FONT_MONO);
        txtLog.setBackground(new Color(0x1E2132));
        txtLog.setForeground(Theme.TEXT_PRIMARY);
        txtLog.setLineWrap(true);

        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildNegotiationCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_CARD);
        card.setBorder(Theme.cardBorder("💬  Negotiation"));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        GridBagConstraints g = new GridBagConstraints();
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 5, 5, 5);

        g.gridx = 0; g.gridy = 0; g.weightx = 0.0;
        card.add(Theme.muted("New price:"), g);
        g.gridx = 1; g.weightx = 1.0;
        txtRaise = Theme.styledField("Enter amount in DT");
        card.add(txtRaise, g);
        g.gridx = 2; g.weightx = 0.0;
        btnRaise = Theme.accentButton("Raise Price");
        btnRaise.setEnabled(false);   // disabled until a ride exists
        card.add(btnRaise, g);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 3;
        g.insets = new Insets(8, 5, 0, 5);
        btnCancel = Theme.dangerButton("✕  Cancel Ride");
        btnCancel.setEnabled(false);  // disabled until a ride exists
        card.add(btnCancel, g);

        btnRaise.addActionListener(e  -> raisePrice());
        btnCancel.addActionListener(e -> cancelRide());

        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.BG_DARK);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 16, 12, 16)
        ));

        btnHistory = Theme.ghostButton("📋  My Ride History");
        btnHistory.addActionListener(e -> new RideHistoryWindow(passengerId));

        lblStatus = new JLabel("  Connected  ●");
        lblStatus.setFont(Theme.FONT_SMALL);
        lblStatus.setForeground(Theme.SUCCESS);

        footer.add(btnHistory, BorderLayout.WEST);
        footer.add(lblStatus,  BorderLayout.EAST);
        return footer;
    }


    private double calcMinPrice(String from, String to) {
        String route = (from + to).toLowerCase();
        if (route.contains("airport") || route.contains("aeroport")) return 20.0;
        if (route.contains("centre")  || route.contains("center"))   return 8.0;
        if (route.contains("suburb")  || route.contains("banlieue")) return 12.0;
        return 5.0;
    }

    private void updateMinPriceLabel() {
        String from = txtFrom.getText().trim();
        String to   = txtTo.getText().trim();
        if (!from.isEmpty() && !to.isEmpty()) {
            lblMinPrice.setText("  " + calcMinPrice(from, to) + " DT");
        }
    }

    private void requestRide() {
        String from  = txtFrom.getText().trim();
        String to    = txtTo.getText().trim();
        String input = txtPrice.getText().trim();

        if (from.isEmpty() || to.isEmpty() || input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double minPrice = calcMinPrice(from, to);
        if (price < minPrice) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Price is below minimum (" + minPrice + " DT). Continue anyway?",
                    "Low Price", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
        }

        currentRideId = passengerId + "_" + System.currentTimeMillis();
        Ride ride = new Ride(currentRideId, passengerId, passengerName, from, to, price, minPrice);

        try {
            server.requestRide(ride);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Server error: " + e.getMessage());
            return;
        }

        log("Ride requested: " + from + " → " + to + " for " + price + " DT");
        log("Waiting for a driver...");
        setBadge("WAITING", Theme.ACCENT);
        btnRequest.setEnabled(false);
        btnCancel.setEnabled(true);
        btnRaise.setEnabled(true);
        lblStatus.setText("  Waiting for driver...");
        lblStatus.setForeground(Theme.ACCENT);
    }

    private void cancelRide() {
        if (currentRideId == null) return;

        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel?", "Cancel Ride", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            server.cancelRide(currentRideId);
            log("Ride cancelled.");
            setBadge("CANCELLED", Theme.DANGER);
            resetForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void raisePrice() {
        if (currentRideId == null) return;

        String input = txtRaise.getText().trim();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a new price.", "Missing", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double newPrice = Double.parseDouble(input);
            server.updatePrice(currentRideId, newPrice);
            log("Price raised to " + newPrice + " DT. Waiting...");
            txtRaise.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void startPolling() {
        Thread poller = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000);

                    // Only poll if we have an active ride
                    if (currentRideId == null) continue;

                    Ride myRide = server.getMyRide(passengerId);
                    if (myRide == null) continue;

                    if ("ACCEPTED".equals(myRide.getStatus())) {
                        // Must update UI on the Event Dispatch Thread
                        SwingUtilities.invokeLater(() -> onRideAccepted(myRide));
                    }

                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                }
            }
        });
        poller.setDaemon(true);  // thread dies when the app closes
        poller.start();
    }

    private void onRideAccepted(Ride ride) {
        log("✔  Driver " + ride.getDriverName() + " accepted your ride!");
        log("   Final price: " + ride.getPrice() + " DT");
        setBadge("ACCEPTED", Theme.SUCCESS);
        lblStatus.setText("  Driver on the way!  ●");
        lblStatus.setForeground(Theme.SUCCESS);
        btnCancel.setEnabled(false);
        btnRaise.setEnabled(false);
        currentRideId = null;

        JOptionPane.showMessageDialog(this,
                "🚗  " + ride.getDriverName() + " is on the way!\nPrice: " + ride.getPrice() + " DT",
                "Ride Accepted!", JOptionPane.INFORMATION_MESSAGE);

        btnRequest.setEnabled(true);
    }


    private void log(String msg) {
        txtLog.append(now() + "  " + msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength()); // scroll to bottom
    }


    private void setBadge(String text, Color color) {
        lblBadge.setText("  " + text + "  ");
        lblBadge.setForeground(color);
    }

    private void resetForm() {
        currentRideId = null;
        txtFrom.setText("");
        txtTo.setText("");
        txtPrice.setText("");
        txtRaise.setText("");
        lblMinPrice.setText("  —");
        btnRequest.setEnabled(true);
        btnCancel.setEnabled(false);
        btnRaise.setEnabled(false);
        lblStatus.setText("  Connected  ●");
        lblStatus.setForeground(Theme.SUCCESS);
        setBadge("IDLE", Theme.TEXT_MUTED);
    }

    private String now() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    public static void main(String[] args) {
        Theme.apply();
        SwingUtilities.invokeLater(() -> {
            JTextField tfId   = Theme.styledField("e.g. P001");
            JTextField tfName = Theme.styledField("e.g. Salma");

            JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
            form.add(Theme.muted("Passenger ID:")); form.add(tfId);
            form.add(Theme.muted("Your Name:"));    form.add(tfName);

            int result = JOptionPane.showConfirmDialog(
                    null, form, "Passenger Login", JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                String id   = tfId.getText().trim();
                String name = tfName.getText().trim();
                if (!id.isEmpty() && !name.isEmpty()) {
                    new PassengerClient(id, name);
                }
            }
        });
    }
}