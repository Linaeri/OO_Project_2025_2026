/**
 * Main application window for the Cinema Booking System.
 * Contains the header, movie list panel and a right side panel
 * that swaps between different views using CardLayout.
 * @author Lini Brennan
 * @version 1.0
 */

package gui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.util.List; // for booking confirm panel

public class MainFrame extends JFrame
{

    // Main layout panels
    private JPanel headerPanel;
    private JPanel footerPanel;
    private JSplitPane splitPane;

    // Left side - movie list (stays fixed)
    private MovieListPanel movieListPanel;

    // Right side - swappable panels using CardLayout
    private CardLayout cardLayout;
    private JPanel rightPanel;

    // Card names for switching panels
    public static final String DEFAULT_VIEW = "DEFAULT_VIEW"; // blank
    public static final String DETAIL_VIEW  = "DETAIL_VIEW"; // movie selected
    public static final String SEAT_VIEW    = "SEAT_VIEW";
    public static final String ADMIN_VIEW   = "ADMIN_VIEW"; //admin panel
    public static final String CONFIRM_VIEW = "CONFIRM_VIEW"; // booking details panel

    // completed Panels
    private MovieDetailPanel movieDetailPanel;
    private AdminPanel adminPanel;
    private SeatPickerPanel seatPickerPanel;
    private BookingConfirmPanel bookingConfirmPanel;

    public MainFrame() {
        setupWindow();
        setupPanels();
    } // end constructor

    private void setupWindow()
    {
        setTitle("Cinema Booking System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);        // open in centre of screen
        setLayout(new BorderLayout());
    } // end setupWindow

    private void setupPanels()
    {

        // header
        headerPanel = new JPanel();
        headerPanel.setBackground(new Color(20, 20, 40));
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("   Cinema Booking System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // left side - movie list
        movieListPanel = new MovieListPanel(this);

        // right side - swapping out the screens as cards
        cardLayout = new CardLayout();
        rightPanel = new JPanel(cardLayout);

        // Welcome screen card shown on launch
        JPanel defaultCard = new JPanel();
        defaultCard.setLayout(new BoxLayout(defaultCard, BoxLayout.Y_AXIS));
        defaultCard.setBackground(Color.WHITE);

        JLabel welcomeHeading = new JLabel("Welcome to The Runtime Cinema");
        welcomeHeading.setFont(new Font("Arial", Font.BOLD, 26));
        welcomeHeading.setForeground(new Color(20, 20, 40));
        welcomeHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcomeSubtext = new JLabel("Select a movie to get started");
        welcomeSubtext.setFont(new Font("Arial", Font.PLAIN, 16));
        welcomeSubtext.setForeground(Color.GRAY);
        welcomeSubtext.setAlignmentX(Component.CENTER_ALIGNMENT);

        defaultCard.add(Box.createVerticalGlue()); // pushes content to centre
        defaultCard.add(welcomeHeading);
        defaultCard.add(Box.createRigidArea(new Dimension(0, 12)));
        defaultCard.add(welcomeSubtext);
        defaultCard.add(Box.createVerticalGlue()); // the top glue

        // MovieDetailPanel
        movieDetailPanel = new MovieDetailPanel(this);

        // Seat picker panel
        seatPickerPanel = new SeatPickerPanel(this);

        // Admin panel
        adminPanel = new AdminPanel(this);

        // Booking details panel
        bookingConfirmPanel = new BookingConfirmPanel(this);
        rightPanel.add(bookingConfirmPanel, CONFIRM_VIEW);

        // Add all cards to the right panel
        rightPanel.add(defaultCard, DEFAULT_VIEW);
        rightPanel.add(movieDetailPanel,  DETAIL_VIEW);
        rightPanel.add(seatPickerPanel, SEAT_VIEW);
        rightPanel.add(adminPanel, ADMIN_VIEW);

        // Show default card on launch
        cardLayout.show(rightPanel, DEFAULT_VIEW);

        // split the pane
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, movieListPanel, rightPanel);
        splitPane.setDividerLocation(300);
        splitPane.setDividerSize(3);
        splitPane.setEnabled(false); // stops user dragging the divider

        // footer
        footerPanel = new JPanel();
        footerPanel.setBackground(new Color(20, 20, 40));
        footerPanel.setPreferredSize(new Dimension(0, 50));
        footerPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JButton adminButton = new JButton("Admin Panel");
        adminButton.setBackground(new Color(180, 0, 0));
        adminButton.setForeground(Color.WHITE);
        adminButton.setFocusPainted(false);
        adminButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminButton.addActionListener(new AdminButtonHandler());
        footerPanel.add(adminButton);

        // add all to the frame
        add(headerPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    } // end setupPanels

    /**
     * Switches the right panel to show the movie detail view.
     * @param movieId the database ID of the movie to display
     */
    // Called by MovieListPanel when a movie is clicked
    public void showMovieDetail(int movieId)
    {
        movieDetailPanel.loadMovie(movieId);  // load the clicked movie
        cardLayout.show(rightPanel, DETAIL_VIEW);  // switch to detail panel
    } // end showMovieDetail

    /**
     * Switches the right panel to show the seat picker view.
     * @param screeningId the database ID of the screening
     * @param movieId the database ID of the movie
     */
    // Called by SeatPickerPanel button to load it
    public void showSeatPicker(int screeningId, int movieId)
    {
        seatPickerPanel.loadScreening(screeningId, movieId);
        cardLayout.show(rightPanel, SEAT_VIEW);
    }

    // class for admin button clicks
    private class AdminButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent event)
        {
            cardLayout.show(rightPanel, ADMIN_VIEW);
        }
    } // end class AdminButtonHandler

    /**
     * Switches the right panel to show the booking confirmation view.
     * @param screeningId the database ID of the screening
     * @param movieId the database ID of the movie
     * @param seats the list of selected seat codes e.g. "A1", "B3"
     * @param price the ticket price per seat
     */
    public void showBookingConfirm(int screeningId, int movieId,
                                   List<String> seats, double price)
    {
        bookingConfirmPanel.loadBooking(screeningId, movieId, seats, price);
        cardLayout.show(rightPanel, CONFIRM_VIEW);
    }

    // refresh movie details list
    public void reloadMovieList()
    {
        movieListPanel.reload();
    }

    // for movie DB refresh, goes to default right panel
    public void showDefaultView()
    {
        cardLayout.show(rightPanel, DEFAULT_VIEW);
    }

} // end class