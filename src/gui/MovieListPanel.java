/**
 * Displays a scrollable list of movies on the left side of the main window.
 * Each movie is shown as a clickable button that loads the movie detail panel.
 * Movies are loaded from the cinema_project database.
 * @author Lini Brennan
 * @version 1.0
 */

package gui;

import util.DBConnect;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class MovieListPanel extends JPanel
{

    // Reference to the main frame so we can trigger panel switches
    private MainFrame mainFrame;

    // Panel that holds the list of movie buttons
    private JPanel movieButtonsPanel;

    // Scrollable container for the movie buttons
    private JScrollPane scrollPane;

    // Header label
    private JLabel headerLabel;

    public MovieListPanel(MainFrame mainFrame)
    {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(30, 30, 50));   // dark navy background

        setupHeader();
        setupMovieList();
    } // end constructor

    private void setupHeader()
    {
        // Header bar at top of the list
        headerLabel = new JLabel("  Now Showing", SwingConstants.LEFT);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setOpaque(true);
        headerLabel.setBackground(new Color(20, 20, 40));
        headerLabel.setPreferredSize(new Dimension(0, 40));

        add(headerLabel, BorderLayout.NORTH);
    } // end setupHeader

    private void setupMovieList()
    {
        // Panel to hold all the movie buttons, stacked vertically
        movieButtonsPanel = new JPanel();
        movieButtonsPanel.setLayout(new BoxLayout(movieButtonsPanel, BoxLayout.Y_AXIS));
        movieButtonsPanel.setBackground(new Color(30, 30, 50));

        // Load movies from the database
        loadMoviesFromDB();

        // Wrap in a scroll pane in case there are many movies
        scrollPane = new JScrollPane(movieButtonsPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(10); // smooth scrolling

        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadMoviesFromDB()
    {
        // Query all movies from the database
        try
        {
            Connection con = DBConnect.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT movie_id, title, genre, duration_mins FROM movies");

            while (rs.next())
            {
                int movieId = rs.getInt("movie_id");
                String title = rs.getString("title");
                String genre = rs.getString("genre");
                int duration = rs.getInt("duration_mins");

                // Create a button card for each movie
                JButton movieButton = createMovieButton(movieId, title, genre, duration);
                movieButtonsPanel.add(movieButton);
                movieButtonsPanel.add(Box.createRigidArea(new Dimension(0, 2))); // small gap between buttons
            }

            rs.close();
            stmt.close();

        } catch (Exception e)
        {
            // Show error message in the panel if DB fails
            JLabel errorLabel = new JLabel("Could not load movies.", SwingConstants.CENTER);
            errorLabel.setForeground(Color.RED);
            movieButtonsPanel.add(errorLabel);

            System.err.println("Error loading movies from database.");
            e.printStackTrace();
        } // end try-catch
    } // end loadMoviesFromDB

    private JButton createMovieButton(int movieId, String title, String genre, int duration)
    {
        // Each movie is displayed as a styled button
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(new Color(45, 45, 70));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(280, 70));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70)); // stretch to fill width

        // Movie title label
        JLabel titleLabel = new JLabel("  " + title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        // Genre and duration label
        JLabel infoLabel = new JLabel("  " + genre + "  |  " + duration + " mins");
        infoLabel.setForeground(new Color(180, 180, 180));
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        button.add(titleLabel, BorderLayout.CENTER);
        button.add(infoLabel, BorderLayout.SOUTH);

        // Hover effect - lighten button when mouse is over it
        button.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mouseEntered(java.awt.event.MouseEvent e)
            {
                button.setBackground(new Color(70, 70, 100));
            } // end mouseEntered
            public void mouseExited(java.awt.event.MouseEvent e)
            {
                button.setBackground(new Color(45, 45, 70));
            } // end mouseExited
        });

        // When clicked, tell MainFrame to show the detail panel for this movie
        button.addActionListener(new MovieButtonHandler(movieId, title));

        return button;
    } // end createMovieButton

    // Private inner class for handling movie button clicks
    private class MovieButtonHandler implements ActionListener
    {

        private int movieId;
        private String title;

        public MovieButtonHandler(int movieId, String title)
        {
            this.movieId = movieId;
            this.title   = title;
        } // end constructor

        public void actionPerformed(ActionEvent event)
        {
            // Tell the main frame to switch to the detail view for this movie
            mainFrame.showMovieDetail(movieId);
        } // end actionPerformed

    } // end private inner class MovieButtonHandler

    // refresh movie list
    public void reload()
    {
        // clears and reloads the movie list after a TMDB refresh
        movieButtonsPanel.removeAll();
        loadMoviesFromDB();
        movieButtonsPanel.revalidate();
        movieButtonsPanel.repaint();
    } // end reload

} // end class