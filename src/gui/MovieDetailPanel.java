/**
 * Displays the full details of a selected movie on the right side panel.
 * Shows the movie poster, title, genre, duration, description
 * and a list of upcoming screenings for the next 7 days.
 * @author Lini Brennan
 * @version 1.0
 */

package gui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import util.DBConnect;

public class MovieDetailPanel extends JPanel
{

    // Reference to main frame for switching panels
    private MainFrame mainFrame;

    // Currently displayed movie
    private int currentMovieId;

    // UI components
    private JLabel    posterLabel;
    private JLabel    titleLabel;
    private JLabel    genreLabel;
    private JLabel    durationLabel;
    private JTextArea descriptionArea;
    private JPanel    screeningsPanel;
    private JScrollPane scrollPane;

    public MovieDetailPanel(MainFrame mainFrame)
    {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setupLayout();
    } // end constructor

    private void setupLayout() {

    // --- TOP SECTION: poster + info in a fixed left-aligned panel ---
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));  
    topPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    topPanel.setBackground(Color.WHITE);

    // Poster
    posterLabel = new JLabel();
    posterLabel.setPreferredSize(new Dimension(150, 220));
    posterLabel.setHorizontalAlignment(SwingConstants.CENTER);
    posterLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

    // Info panel fixed width next to poster
    JPanel infoPanel = new JPanel();
    infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
    infoPanel.setBackground(Color.WHITE);
    infoPanel.setPreferredSize(new Dimension(400, 220));

    titleLabel = new JLabel("Select a movie");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
    titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    genreLabel = new JLabel("Genre: ");
    genreLabel.setFont(new Font("Arial", Font.PLAIN, 14));
    genreLabel.setForeground(Color.GRAY);
    genreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    durationLabel = new JLabel("Duration: ");
    durationLabel.setFont(new Font("Arial", Font.PLAIN, 14));
    durationLabel.setForeground(Color.GRAY);
    durationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    descriptionArea = new JTextArea();
    descriptionArea.setFont(new Font("Arial", Font.PLAIN, 13));
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    descriptionArea.setEditable(false);
    descriptionArea.setBackground(Color.WHITE);
    descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);

    infoPanel.add(titleLabel);
    infoPanel.add(Box.createRigidArea(new Dimension(0, 8)));
    infoPanel.add(genreLabel);
    infoPanel.add(Box.createRigidArea(new Dimension(0, 4)));
    infoPanel.add(durationLabel);
    infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    infoPanel.add(descriptionArea);

    topPanel.add(posterLabel);
    topPanel.add(infoPanel);

    // --- SCREENINGS SECTION ---
    JPanel screeningsHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
    screeningsHeaderPanel.setBackground(Color.WHITE);
    screeningsHeaderPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel screeningsHeader = new JLabel("Upcoming Screenings");
    screeningsHeader.setFont(new Font("Arial", Font.BOLD, 16));
    screeningsHeaderPanel.add(screeningsHeader);

    // Fix the screenings panel alignment
    screeningsPanel = new JPanel();
    screeningsPanel.setLayout(new BoxLayout(screeningsPanel, BoxLayout.Y_AXIS));
    screeningsPanel.setBackground(Color.WHITE);
    screeningsPanel.setBorder(new EmptyBorder(0, 20, 20, 20));
    screeningsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    // Stack everything vertically in one content panel
    JPanel contentPanel = new JPanel();
    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
    contentPanel.setBackground(Color.WHITE);
    contentPanel.add(topPanel);
    contentPanel.add(screeningsHeaderPanel);   // changed from screeningsHeader
    contentPanel.add(screeningsPanel);

    scrollPane = new JScrollPane(contentPanel);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.getVerticalScrollBar().setUnitIncrement(10);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

    add(scrollPane, BorderLayout.CENTER);
} // end setupLayout

    /**
     * Loads and displays the details and screenings for the given movie.
     * Called by MainFrame when a movie is clicked in the movie list.
     * @param movieId the database ID of the movie to load
     */
    public void loadMovie(int movieId)
    {
        // Called by MainFrame when a movie is clicked on the left panel
        this.currentMovieId = movieId;

        loadMovieDetails(movieId);
        loadScreenings(movieId);
    } // end loadMovie

    private void loadMovieDetails(int movieId)
    {
        // Fetches movie info from the database and updates the UI
        String sql = "SELECT title, description, poster_url, genre, duration_mins "
                   + "FROM movies WHERE movie_id = ?";

        try
        {
            Connection con = DBConnect.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, movieId);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next())
            {
                String title       = rs.getString("title");
                String description = rs.getString("description");
                String posterUrl   = rs.getString("poster_url");
                String genre       = rs.getString("genre");
                int    duration    = rs.getInt("duration_mins");

                // Update labels
                titleLabel.setText(title);
                genreLabel.setText("Genre: " + genre);
                durationLabel.setText("Duration: " + duration + " mins");
                descriptionArea.setText(description);

                // Load poster image from URL
                loadPoster(posterUrl);
            } // end if

            rs.close();
            pstmt.close();

        } catch (Exception e)
        {
            System.err.println("Error loading movie details.");
            e.printStackTrace();
        }

    } // end loadMovieDetails

    // Downloads and displays the movie poster from TMDB
    private void loadPoster(String posterUrl)
    {
        try
        {
            if (posterUrl == null || posterUrl.isEmpty())
            {
                posterLabel.setText("No poster");
                return;
            }

            URL url = new URL(posterUrl);
            ImageIcon originalIcon = new ImageIcon(url);

            // Scale the poster to fit the label
            Image scaledImage = originalIcon.getImage()
                .getScaledInstance(150, 220, Image.SCALE_SMOOTH);

            posterLabel.setIcon(new ImageIcon(scaledImage));
            posterLabel.setText("");

        } catch (Exception e)
        {
            posterLabel.setText("No poster");
            System.err.println("Error loading poster image.");
            e.printStackTrace();
        }
    } // end loadPoster

    private void loadScreenings(int movieId)
    {
        // Fetches screenings for this movie in the next 7 days
        screeningsPanel.removeAll(); // clear old screenings

        String sql = "SELECT sc.screening_id, sc.show_datetime, sc.ticket_price, "
                + "       sr.screen_name "
                + "FROM screenings sc "
                + "INNER JOIN screens sr ON sc.screen_id = sr.screen_id "
                + "WHERE sc.movie_id = ? "
                + "AND sc.show_datetime >= NOW() "
                + "AND sc.show_datetime <= DATE_ADD(CURDATE(), INTERVAL 7 DAY) "
                + "ORDER BY sc.show_datetime ASC";

        try
        {
            Connection con = DBConnect.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, movieId);

            ResultSet rs = pstmt.executeQuery();

            boolean hasScreenings = false;

            while (rs.next())
            {
                hasScreenings = true;

                int    screeningId  = rs.getInt("screening_id");
                String datetime     = rs.getString("show_datetime");
                double price        = rs.getDouble("ticket_price");
                String screenName   = rs.getString("screen_name");

                // Create a row for each screening
                JPanel row = createScreeningRow(screeningId, datetime, price, screenName);
                screeningsPanel.add(row);
                screeningsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            } // end while

            if (!hasScreenings)
            {
                JLabel noScreenings = new JLabel("No screenings in the next 7 days.");
                noScreenings.setForeground(Color.GRAY);
                noScreenings.setFont(new Font("Arial", Font.ITALIC, 13));
                screeningsPanel.add(noScreenings);
            }

            rs.close();
            pstmt.close();

            // Refresh the panel to show new content
            screeningsPanel.revalidate();
            screeningsPanel.repaint();

        } catch (Exception e)
        {
            System.err.println("Error loading screenings.");
            e.printStackTrace();
        } // end try-catch

    } // end loadScreenings

    private JPanel createScreeningRow(int screeningId, String datetime,
                                       double price, String screenName)
    {
        // Creates a single row showing one screening with a Book button
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(245, 245, 250));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 230)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        // Datetime and screen name on the left
        JLabel infoLabel = new JLabel(datetime + "  |  " + screenName);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        // Price and book button on the right
        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightSide.setBackground(new Color(245, 245, 250));

        JLabel priceLabel = new JLabel("€" + String.format("%.2f", price));
        priceLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JButton bookButton = new JButton("Book");
        bookButton.setBackground(new Color(20, 20, 40));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFocusPainted(false);
        bookButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bookButton.addActionListener(new BookButtonHandler(screeningId));

        rightSide.add(priceLabel);
        rightSide.add(bookButton);

        row.add(infoLabel,  BorderLayout.WEST);
        row.add(rightSide,  BorderLayout.EAST);

        return row;
    } // end createScreeningRow

    // class for handling Book button clicks
    private class BookButtonHandler implements ActionListener
    {
        private int screeningId;

        public BookButtonHandler(int screeningId)
        {
            this.screeningId = screeningId;
        } // end constructor

        public void actionPerformed(ActionEvent event)
        {
            mainFrame.showSeatPicker(screeningId, currentMovieId);  // pass movieId too
        } // end actionPerformed

    } // end class BookButtonHandler

} // end class