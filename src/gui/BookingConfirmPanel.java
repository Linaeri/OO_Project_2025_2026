/**
 * Displays the booking confirmation form after seats have been selected.
 * Collects customer name and email address, validates input,
 * and saves the booking to the database on confirmation.
 * @author Lini Brennan
 * @version 1.0
 */

package gui;

import util.DBConnect;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class BookingConfirmPanel extends JPanel
{
    // Reference to main frame
    private MainFrame mainFrame;

    // Booking details passed from SeatPickerPanel
    private int currentScreeningId;
    private int currentMovieId;
    private List<String> selectedSeats;
    private double ticketPrice;

    // UI components
    private JLabel summaryLabel;
    private JLabel totalLabel;
    private JTextField nameField;
    private JTextField emailField;
    private JLabel statusLabel;
    private JButton payButton;
    private JButton backButton;

    public BookingConfirmPanel(MainFrame mainFrame)
    {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setupLayout();
    } // end constructor

    private void setupLayout()
    {
        // header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 20, 40));
        headerPanel.setPreferredSize(new Dimension(0, 50));

        backButton = new JButton("Back");
        backButton.setBackground(new Color(60, 60, 80));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBorder(new EmptyBorder(5, 15, 5, 15));
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(new BackButtonHandler());

        JLabel headerLabel = new JLabel("Booking Details", SwingConstants.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));

        headerPanel.add(backButton,   BorderLayout.WEST);
        headerPanel.add(headerLabel,  BorderLayout.CENTER);

        // form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Booking summary
        summaryLabel = new JLabel("Seats: ");
        summaryLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalLabel = new JLabel("Total: €0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // divider
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(500, 10));
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);

        // name field
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(400, 32));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Email field
        JLabel emailLabel = new JLabel("Email Address:");
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new JTextField();
        emailField.setMaximumSize(new Dimension(400, 32));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Pay button
        payButton = new JButton("Pay Now");
        payButton.setBackground(new Color(20, 20, 40));
        payButton.setForeground(Color.WHITE);
        payButton.setFocusPainted(false);
        payButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        payButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        payButton.addActionListener(new PayButtonHandler());

        // status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add them to form
        formPanel.add(summaryLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(totalLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(separator);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(nameLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(nameField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        formPanel.add(emailLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(emailField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(payButton);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(statusLabel);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel,   BorderLayout.CENTER);

    } // end setupLayout

    /**
     * Loads the booking details ready for the customer to confirm.
     * Called by MainFrame when the Next button is clicked on SeatPickerPanel.
     * @param screeningId the database ID of the screening
     * @param movieId the database ID of the movie
     * @param seats the list of selected seat codes
     * @param price the ticket price per seat
     */
    public void loadBooking(int screeningId, int movieId,
                            List<String> seats, double price)
    {
        // Called by SeatPickerPanel when Confirm is clicked
        this.currentScreeningId = screeningId;
        this.currentMovieId     = movieId;
        this.selectedSeats      = seats;
        this.ticketPrice        = price;

        // Update summary
        summaryLabel.setText("Seats: " + seats.toString());
        double total = seats.size() * price;
        totalLabel.setText("Total: €" + String.format("%.2f", total));

        // Clear fields
        nameField.setText("");
        emailField.setText("");
        statusLabel.setText(" ");
    }

    // for Pay button
    private class PayButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent event)
        {
            String name  = nameField.getText().trim();
            String email = emailField.getText().trim();

            // error handling
            if (name.isEmpty())
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please enter your name.");
                return;
            }

            if (name.length() < 2)
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Name must be at least 2 characters.");
                return;
            }

            if (email.isEmpty())
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please enter your email address.");
                return;
            }

            // Basic email format check - must contain @ and dot after it
            if (!email.contains("@") || !email.contains(".") ||
                    email.indexOf("@") > email.lastIndexOf(".")) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please enter a valid email address.");
                return;
            }

            // save each seat as a booking
            String sql = "INSERT INTO bookings "
                    + "(screening_id, customer_name, customer_email, seat_row, seat_col) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try
            {
                Connection con = DBConnect.getConnection();

                for (String seat : selectedSeats)
                {
                    PreparedStatement pstmt = con.prepareStatement(sql);

                    String seatRow = String.valueOf(seat.charAt(0));
                    int    seatCol = Integer.parseInt(seat.substring(1));

                    pstmt.setInt(1, currentScreeningId);
                    pstmt.setString(2, name);
                    pstmt.setString(3, email);
                    pstmt.setString(4, seatRow);
                    pstmt.setInt(5, seatCol);

                    pstmt.executeUpdate();
                    pstmt.close();
                }

                // Success message
                JOptionPane.showMessageDialog(
                        BookingConfirmPanel.this,
                        "Booking confirmed!\nBooking details have been sent to " + email,
                        "Booking Confirmed",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Go back to movie detail
                mainFrame.showMovieDetail(currentMovieId);

            } catch (Exception e)
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Database error. Check error_log.txt");
                System.err.println("Error saving booking.");
                e.printStackTrace();
            }
        } // end actionPerformed

    } // end class PayButtonHandler

    // class for back button
    private class BackButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent event)
        {
            // Go back to seat picker
            mainFrame.showSeatPicker(currentScreeningId, currentMovieId);
        }
    }

} // end class