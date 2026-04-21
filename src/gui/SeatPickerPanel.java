/**
 * Displays an interactive seat selection grid for a chosen screening.
 * Available seats are shown in green, selected seats in blue,
 * and already booked seats in red.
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
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SeatPickerPanel extends JPanel
{
    // Reference to main frame for switching panels
    private MainFrame mainFrame;

    // Current screening details
    private int currentScreeningId;
    private int currentMovieId;
    private double ticketPrice;

    // UI components
    private JLabel screeningInfoLabel;
    private JLabel ticketCountLabel;
    private JSpinner ticketCountSpinner;
    private JLabel totalPriceLabel;
    private JPanel seatGridPanel;
    private JLabel statusLabel;
    private JButton backButton;
    private JButton nextButton;

    // Tracks which seat buttons are selected by the customer
    private List<JButton>   selectedButtons;
    private List<String>    selectedSeats;

    public SeatPickerPanel(MainFrame mainFrame)
    {
        this.mainFrame      = mainFrame;
        this.selectedButtons = new ArrayList<>();
        this.selectedSeats   = new ArrayList<>();
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setupLayout();
    } // end constructor

    private void setupLayout()
    {

        // header bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 20, 40));
        headerPanel.setPreferredSize(new Dimension(0, 50));

        backButton = new JButton("Back");
        backButton.setBackground(new Color(60, 60, 80));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setBorder(new EmptyBorder(5, 15, 5, 15));
        backButton.addActionListener(new BackButtonHandler());

        screeningInfoLabel = new JLabel("", SwingConstants.CENTER);
        screeningInfoLabel.setForeground(Color.WHITE);
        screeningInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));

        headerPanel.add(backButton,         BorderLayout.WEST);
        headerPanel.add(screeningInfoLabel,  BorderLayout.CENTER);

        // ticket count panel
        JPanel ticketPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        ticketPanel.setBackground(Color.WHITE);
        ticketPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        ticketCountLabel = new JLabel("Number of tickets:");
        ticketCountLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // Spinner for ticket count 1 to 10
        ticketCountSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        ticketCountSpinner.setPreferredSize(new Dimension(60, 30));

            ticketCountSpinner.addChangeListener(new javax.swing.event.ChangeListener()
            {
            public void stateChanged(javax.swing.event.ChangeEvent e)
            {
                updateTotalPrice();
                resetSeatsIfOverLimit();  // reset seats if count dropped below selected
                updateNextButton(); // Make sure next button is updated
            } // end stateChanged
            });

        totalPriceLabel = new JLabel("Total: €0.00");
        totalPriceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalPriceLabel.setForeground(new Color(20, 20, 40));

        ticketPanel.add(ticketCountLabel);
        ticketPanel.add(ticketCountSpinner);
        ticketPanel.add(totalPriceLabel);

        // seat grid
        seatGridPanel = new JPanel();
        seatGridPanel.setBackground(Color.WHITE);
        seatGridPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(seatGridPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // legend
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        legendPanel.setBackground(Color.WHITE);
        legendPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        legendPanel.add(createLegendItem("Available", new Color(100, 180, 100)));
        legendPanel.add(createLegendItem("Selected",  new Color(50, 100, 200)));
        legendPanel.add(createLegendItem("Booked",    new Color(200, 80, 80)));

        // status label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 13));

        // NEXT BUTTON on its own row
        JPanel nextPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        nextPanel.setBackground(Color.WHITE);
        nextPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        nextButton = new JButton("Next: Enter Details");
        nextButton.setBackground(new Color(20, 20, 40));
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.setEnabled(false);
        nextButton.addActionListener(new ConfirmBookingHandler());

        nextPanel.add(statusLabel);
        nextPanel.add(nextButton);

        // BOTTOM PANEL stacks legend then next button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.add(legendPanel);
        bottomPanel.add(nextPanel);

        // wrap grid + ticket panel together
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(ticketPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane,  BorderLayout.CENTER);

        // add all to frame
        add(headerPanel,  BorderLayout.NORTH);
        add(centerPanel,  BorderLayout.CENTER);
        add(bottomPanel,  BorderLayout.SOUTH);

    } // end setupLayout

    private JPanel createLegendItem(String text, Color color)
    {
        // Creates a small coloured box with a label for the legend
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setBackground(Color.WHITE);

        JPanel colorBox = new JPanel();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(16, 16));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 12));

        item.add(colorBox);
        item.add(label);
        return item;
    }

    /**
     * Loads the seat grid for the given screening.
     * Called by MainFrame when the Book button is clicked.
     * @param screeningId the database ID of the screening
     * @param movieId the database ID of the movie
     */
    public void loadScreening(int screeningId, int movieId) {
        // Called by MainFrame when Book is clicked on MovieDetailPanel
        this.currentScreeningId = screeningId;
        this.currentMovieId     = movieId;
        selectedButtons.clear();
        selectedSeats.clear();

        loadScreeningInfo(screeningId);
        buildSeatGrid(screeningId);
        updateTotalPrice();
        updateNextButton(); // the next button will start as greyed out
    } // end loadScreening

    private void loadScreeningInfo(int screeningId)
    {
        // Fetches screening details to show in the header
        String sql = "SELECT sc.show_datetime, sc.ticket_price, sr.screen_name, m.title "
                + "FROM screenings sc "
                + "INNER JOIN screens sr ON sc.screen_id = sr.screen_id "
                + "INNER JOIN movies  m  ON sc.movie_id  = m.movie_id "
                + "WHERE sc.screening_id = ?";

        try
        {
            Connection        con   = DBConnect.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, screeningId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String title      = rs.getString("title");
                String datetime   = rs.getString("show_datetime");
                String screenName = rs.getString("screen_name");
                ticketPrice       = rs.getDouble("ticket_price");

                screeningInfoLabel.setText(title + "  |  " + datetime + "  |  " + screenName);
                updateTotalPrice();
            }

            rs.close();
            pstmt.close();

        } catch (Exception e)
        {
            System.err.println("Error loading screening info.");
            e.printStackTrace();
        }

    } // end loadScreeningInfo

    private void buildSeatGrid(int screeningId)
    {
        // Clears and rebuilds the seat grid for this screening
        seatGridPanel.removeAll();

        // Get screen dimensions and booked seats
        String sql = "SELECT sr.total_rows, sr.total_cols "
                + "FROM screenings sc "
                + "INNER JOIN screens sr ON sc.screen_id = sr.screen_id "
                + "WHERE sc.screening_id = ?";

        try
        {
            Connection        con   = DBConnect.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, screeningId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next())
            {
                int totalRows = rs.getInt("total_rows");
                int totalCols = rs.getInt("total_cols");

                // Get list of already booked seats for this screening
                List<String> bookedSeats = getBookedSeats(screeningId);

                // Build the grid layout
                seatGridPanel.setLayout(new GridLayout(totalRows + 1, totalCols + 1, 5, 5));

                // Top-left empty corner cell
                seatGridPanel.add(new JLabel(""));

                // Column numbers across the top
                for (int col = 1; col <= totalCols; col++)
                {
                    JLabel colLabel = new JLabel(String.valueOf(col), SwingConstants.CENTER);
                    colLabel.setFont(new Font("Arial", Font.BOLD, 11));
                    seatGridPanel.add(colLabel);
                }

                // Rows of seats
                for (int row = 1; row <= totalRows; row++)
                {
                    // convert row number to letter e.g. 1 = A, 2 = B
                    char rowLetter = (char) ('A' + row - 1);
                    JLabel rowLabel = new JLabel(String.valueOf(rowLetter), SwingConstants.CENTER);
                    rowLabel.setFont(new Font("Arial", Font.BOLD, 11));
                    seatGridPanel.add(rowLabel);

                    // Seat buttons across the row
                    for (int col = 1; col <= totalCols; col++)
                    {
                        // combine letter and number into seat code e.g. A1, A2
                        String seatCode = rowLetter + "" + col;

                        // check DB list to see if seat is already booked
                        JButton seatBtn = createSeatButton(seatCode, bookedSeats.contains(seatCode));
                        seatGridPanel.add(seatBtn);
                    }
                }
            } // end if

            rs.close();
            pstmt.close();

            // Refresh the grid
            seatGridPanel.revalidate();
            seatGridPanel.repaint();

        } catch (Exception e) {
            System.err.println("Error building seat grid.");
            e.printStackTrace();
        } // end try-catch

    } // end buildSeatGrid

    private List<String> getBookedSeats(int screeningId) {
        // Returns a list of seat codes already booked e.g. "A1", "B3"
        List<String> booked = new ArrayList<>();

        String sql = "SELECT seat_row, seat_col FROM bookings WHERE screening_id = ?";

        try {
            Connection        con   = DBConnect.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, screeningId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String seatCode = rs.getString("seat_row") + rs.getInt("seat_col");
                booked.add(seatCode);
            } // end while

            rs.close();
            pstmt.close();

        } catch (Exception e) {
            System.err.println("Error getting booked seats.");
            e.printStackTrace();
        } // end try-catch

        return booked;
    } // end getBookedSeats

    private JButton createSeatButton(String seatCode, boolean isBooked) {
        // Creates a single seat button, red if booked, green if available
        JButton btn = new JButton(seatCode);
        btn.setFont(new Font("Arial", Font.PLAIN, 10));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(48, 36));

        if (isBooked) {
            // Red - already taken, cannot be clicked
            btn.setBackground(new Color(200, 80, 80));
            btn.setForeground(Color.WHITE);
            btn.setEnabled(false);
        } else {
            // Green - available
            btn.setBackground(new Color(100, 180, 100));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(new SeatButtonHandler(btn, seatCode));
        } // end if

        return btn;
    } // end createSeatButton

    private void updateTotalPrice() {
        // Updates the total price label based on ticket count
        int count  = (int) ticketCountSpinner.getValue();
        double total = count * ticketPrice;
        totalPriceLabel.setText("Total: €" + String.format("%.2f", total));
    } // end updateTotalPrice

    // Private inner class for seat button clicks
    private class SeatButtonHandler implements ActionListener {

        private JButton button;
        private String  seatCode;

        public SeatButtonHandler(JButton button, String seatCode) {
            this.button   = button;
            this.seatCode = seatCode;
        } // end constructor

        public void actionPerformed(ActionEvent event) {
            int ticketsNeeded = (int) ticketCountSpinner.getValue();

            if (selectedSeats.contains(seatCode)) {
                // Deselect - turn back to green
                selectedSeats.remove(seatCode);
                selectedButtons.remove(button);
                button.setBackground(new Color(100, 180, 100));
            } else {
                // Check if we already have enough seats selected
                if (selectedSeats.size() >= ticketsNeeded) {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText("You have already selected " + ticketsNeeded + " seat(s).");
                    return;
                } // end if

                // Select - turn blue
                selectedSeats.add(seatCode);
                selectedButtons.add(button);
                button.setBackground(new Color(50, 100, 200));
            } // end if

            // Update status
            statusLabel.setForeground(Color.DARK_GRAY);
            statusLabel.setText("Selected: " + selectedSeats.size() + " of " + ticketsNeeded + " seat(s).");

            updateNextButton();

        } // end actionPerformed

    } // end private inner class SeatButtonHandler

    // Replace the ConfirmBookingHandler inner class entirely:
    private class ConfirmBookingHandler implements ActionListener {

        public void actionPerformed(ActionEvent event) {
            int ticketsNeeded = (int) ticketCountSpinner.getValue();

            // Check correct number of seats selected
            if (selectedSeats.size() != ticketsNeeded) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please select exactly " + ticketsNeeded + " seat(s).");
                return;
            } // end if

            // Pass booking details to the confirm panel
            mainFrame.showBookingConfirm(currentScreeningId, currentMovieId,
                    new ArrayList<>(selectedSeats), ticketPrice);
        } // end actionPerformed

    } // end private inner class ConfirmBookingHandler

    // Private inner class for back button
    private class BackButtonHandler implements ActionListener {

        public void actionPerformed(ActionEvent event) {
            // Clear selections and go back to movie detail
            selectedSeats.clear();
            selectedButtons.clear();
            mainFrame.showMovieDetail(currentMovieId);
        } // end actionPerformed

    } // end private inner class BackButtonHandler

    // When selected seats is greater than tickets amount, reset selection
    private void resetSeatsIfOverLimit() {
        // If the user lowers ticket count below selected seats, reset all selections
        int ticketsNeeded = (int) ticketCountSpinner.getValue();

        if (selectedSeats.size() > ticketsNeeded) {
            // Turn all selected buttons back to green
            for (JButton btn : selectedButtons) {
                btn.setBackground(new Color(100, 180, 100));
            } // end for

            selectedSeats.clear();
            selectedButtons.clear();

            statusLabel.setForeground(Color.DARK_GRAY);
            statusLabel.setText("Seat selection reset. Please reselect your seats.");

            updateNextButton(); // for whether the selection is eligible to proceed to booking

        } // end if

    } // end resetSeatsIfOverLimit

    // Limits the user to only press next when they select the right amount of seats
    private void updateNextButton() {

        // if nextButton isn't created yet, return
        if (nextButton == null) {
            return;
        } // end if

        // Enable Next button only when selected seats matches ticket count
        int ticketsNeeded = (int) ticketCountSpinner.getValue();
        boolean ready     = selectedSeats.size() == ticketsNeeded;

        nextButton.setEnabled(ready);

        if (ready) {
            nextButton.setBackground(new Color(0, 130, 0));     // green when ready
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("All seats selected. Click Next to continue.");
        } else {
            nextButton.setBackground(new Color(20, 20, 40));    // dark when not ready
        } // end if

    } // end updateNextButton

} // end class