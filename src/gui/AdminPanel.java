/**
 * Admin panel for managing the cinema system.
 * Provides functionality to add, update and delete screenings,
 * and to refresh the movie list from the TMDB API.
 * @author Lini Brennan
 * @version 1.0
 */

package gui;

import api.TMDBClient;
import util.DBConnect;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.SpinnerDateModel;
import java.text.SimpleDateFormat;

public class AdminPanel extends JPanel
{
    // Reference to main frame
    private MainFrame mainFrame;

    // Add screening components
    private JComboBox<String> movieComboBox;
    private JComboBox<String> screenComboBox;
    private JComboBox<String> timeComboBox;
    private JTextField priceField;
    private JButton addScreeningButton;
    private JButton refreshMoviesButton;
    private JLabel statusLabel;
    private JSpinner daySpinner;
    private JSpinner monthSpinner;
    private JSpinner yearSpinner;

    // Manage screenings components
    private JComboBox<String> screeningComboBox;
    private JComboBox<String> updateTimeComboBox;
    private JTextField updatePriceField;
    private JSpinner updateDaySpinner;
    private JSpinner updateMonthSpinner;
    private JSpinner updateYearSpinner;
    private JLabel manageStatusLabel;

    // Store IDs for dropdowns
    private int[] movieIds;
    private int[] screenIds;
    private int[] screeningIds;

    public AdminPanel(MainFrame mainFrame)
    {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setupLayout();
        loadMovies();
        loadScreens();
        loadScreenings();
    } // end constructor

    private void setupLayout() {

        // header
        JLabel header = new JLabel("  Admin Panel");
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(20, 20, 40));
        header.setPreferredSize(new Dimension(0, 50));
        add(header, BorderLayout.NORTH);

        // scrollable form container
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        //ADD SCREENING
        JLabel addSectionLabel = new JLabel("Add New Screening");
        addSectionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        addSectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // movie dropdown
        JLabel movieLabel = new JLabel("Movie:");
        movieLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        movieComboBox = new JComboBox<>();
        movieComboBox.setMaximumSize(new Dimension(400, 30));
        movieComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // screen dropdown
        JLabel screenLabel = new JLabel("Screen:");
        screenLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        screenComboBox = new JComboBox<>();
        screenComboBox.setMaximumSize(new Dimension(400, 30));
        screenComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // date label
        JLabel dateLabel = new JLabel("Date (DD-MM-YYYY):");
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // default calendar date set to tomorrow
        java.util.Calendar tomorrow = java.util.Calendar.getInstance();
        tomorrow.add(java.util.Calendar.DAY_OF_MONTH, 1);
        int tomorrowDay   = tomorrow.get(java.util.Calendar.DAY_OF_MONTH);
        int tomorrowMonth = tomorrow.get(java.util.Calendar.MONTH) + 1;
        int tomorrowYear  = tomorrow.get(java.util.Calendar.YEAR);

        // panel for day/month/year spinners
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.setBackground(Color.WHITE);
        datePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        datePanel.setMaximumSize(new Dimension(600, 50));
        datePanel.setMinimumSize(new Dimension(200, 50));
        datePanel.setPreferredSize(new Dimension(400, 50));

        // date spinners
        daySpinner   = new JSpinner(new SpinnerNumberModel(tomorrowDay,   1, 31, 1));
        monthSpinner = new JSpinner(new SpinnerNumberModel(tomorrowMonth, 1, 12, 1));
        yearSpinner  = new JSpinner(new SpinnerNumberModel(tomorrowYear,  tomorrowYear, tomorrowYear + 5, 1));
        daySpinner.setPreferredSize(new Dimension(55, 28));
        monthSpinner.setPreferredSize(new Dimension(55, 28));
        yearSpinner.setPreferredSize(new Dimension(70, 28));

        // add spinners & labels
        datePanel.add(daySpinner);
        datePanel.add(new JLabel("DD"));
        datePanel.add(monthSpinner);
        datePanel.add(new JLabel("MM"));
        datePanel.add(yearSpinner);
        datePanel.add(new JLabel("YYYY"));

        // time dropdown, 30 min slots
        JLabel timeLabel = new JLabel("Time:");
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeComboBox = new JComboBox<>();
        timeComboBox.setMaximumSize(new Dimension(400, 30));
        timeComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        populateTimeDropdown(timeComboBox);

        // price field
        JLabel priceLabel = new JLabel("Ticket Price (e.g. 12.50):");
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceField = new JTextField();
        priceField.setMaximumSize(new Dimension(400, 30));
        priceField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // submit button
        addScreeningButton = new JButton("Add Screening");
        addScreeningButton.setBackground(new Color(20, 20, 40));
        addScreeningButton.setForeground(Color.WHITE);
        addScreeningButton.setFocusPainted(false);
        addScreeningButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        addScreeningButton.addActionListener(new AddScreeningHandler());

        // feedback label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        //MANAGE SCREENINGS
        JSeparator sep1 = new JSeparator();
        sep1.setMaximumSize(new Dimension(500, 10));
        sep1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel manageSectionLabel = new JLabel("Update / Delete a Screening");
        manageSectionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        manageSectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // screening picker dropdown
        JLabel screeningPickLabel = new JLabel("Select Screening:");
        screeningPickLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        screeningComboBox = new JComboBox<>();
        screeningComboBox.setMaximumSize(new Dimension(400, 30));
        screeningComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // auto-fills price field when a screening is selected
        screeningComboBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                loadCurrentScreeningPrice();
            } // end actionPerformed
        }); // end screeningComboBox listener

        // new date spinners for update
        JLabel updateDateLabel = new JLabel("New Date (DD-MM-YYYY):");
        updateDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel updateDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        updateDatePanel.setBackground(Color.WHITE);
        updateDatePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateDatePanel.setMaximumSize(new Dimension(600, 50));
        updateDatePanel.setMinimumSize(new Dimension(200, 50));
        updateDatePanel.setPreferredSize(new Dimension(400, 50));

        updateDaySpinner   = new JSpinner(new SpinnerNumberModel(tomorrowDay,   1, 31, 1));
        updateMonthSpinner = new JSpinner(new SpinnerNumberModel(tomorrowMonth, 1, 12, 1));
        updateYearSpinner  = new JSpinner(new SpinnerNumberModel(tomorrowYear,  tomorrowYear, tomorrowYear + 5, 1));
        updateDaySpinner.setPreferredSize(new Dimension(55, 28));
        updateMonthSpinner.setPreferredSize(new Dimension(55, 28));
        updateYearSpinner.setPreferredSize(new Dimension(70, 28));

        updateDatePanel.add(updateDaySpinner);
        updateDatePanel.add(new JLabel("DD"));
        updateDatePanel.add(updateMonthSpinner);
        updateDatePanel.add(new JLabel("MM"));
        updateDatePanel.add(updateYearSpinner);
        updateDatePanel.add(new JLabel("YYYY"));

        // new time dropdown for update
        JLabel updateTimeLabel = new JLabel("New Time:");
        updateTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateTimeComboBox = new JComboBox<>();
        updateTimeComboBox.setMaximumSize(new Dimension(400, 30));
        updateTimeComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        populateTimeDropdown(updateTimeComboBox);

        // new price field, pre-filled with current price on selection
        JLabel updatePriceLabel = new JLabel("New Ticket Price:");
        updatePriceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updatePriceField = new JTextField();
        updatePriceField.setMaximumSize(new Dimension(400, 30));
        updatePriceField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // update and delete buttons
        JPanel manageButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        manageButtonPanel.setBackground(Color.WHITE);
        manageButtonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton updateButton = new JButton("Update Screening");
        updateButton.setBackground(new Color(20, 100, 160));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);
        updateButton.addActionListener(new UpdateScreeningHandler());

        JButton deleteButton = new JButton("Delete Screening");
        deleteButton.setBackground(new Color(180, 0, 0));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(new DeleteScreeningHandler());

        manageButtonPanel.add(updateButton);
        manageButtonPanel.add(deleteButton);

        // feedback label
        manageStatusLabel = new JLabel(" ");
        manageStatusLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        manageStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        //REFRESH MOVIES
        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(500, 10));
        sep2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel refreshLabel = new JLabel("Refresh Movies from TMDB");
        refreshLabel.setFont(new Font("Arial", Font.BOLD, 16));
        refreshLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // clears all movies, screenings and bookings then fetches latest 10
        refreshMoviesButton = new JButton("Fetch Latest 10 Movies");
        refreshMoviesButton.setBackground(new Color(180, 0, 0));
        refreshMoviesButton.setForeground(Color.WHITE);
        refreshMoviesButton.setFocusPainted(false);
        refreshMoviesButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshMoviesButton.addActionListener(new RefreshMoviesHandler());

        // add all components to form in display order
        formPanel.add(addSectionLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(movieLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(movieComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(screenLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(screenComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(dateLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(datePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(timeLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(timeComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(priceLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(priceField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(addScreeningButton);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(statusLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(sep1);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(manageSectionLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(screeningPickLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(screeningComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(updateDateLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(updateDatePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(updateTimeLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(updateTimeComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(updatePriceLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(updatePriceField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(manageButtonPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(manageStatusLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(sep2);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(refreshLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(refreshMoviesButton);

        // wrap in scroll pane so all sections visible on smaller screens
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);

    } // end setupLayout

    private void populateTimeDropdown(JComboBox<String> comboBox)
    {
        // fills comboBox with 30 min slots from 10:00 to 23:30
        String[] hours   = {"10","11","12","13","14","15","16","17","18","19","20","21","22","23"};
        String[] minutes = {"00","30"};
        for (String hour : hours)
        {
            for (String minute : minutes)
            {
                comboBox.addItem(hour + ":" + minute); // e.g. 10:00, 10:30, 11:00
            }
        }
    }

    private void loadMovies()
    {
        // loads movie titles and IDs from DB into movieComboBox
        try
        {
            Connection con = DBConnect.getConnection();
            ResultSet  rs  = con.createStatement()
                    .executeQuery("SELECT movie_id, title FROM movies ORDER BY title");

            java.util.List<String>  titles = new java.util.ArrayList<>();
            java.util.List<Integer> ids    = new java.util.ArrayList<>();

            // store each movie id and title from result set
            while (rs.next())
            {
                ids.add(rs.getInt("movie_id"));
                titles.add(rs.getString("title"));
            }

            // copy list into int array for index lookup later
            movieIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++)
            {
                movieIds[i] = ids.get(i);
            }

            // add titles to dropdown
            for (int i = 0; i < titles.size(); i++)
            {
                movieComboBox.addItem(titles.get(i));
            }

            rs.close();

        }
        catch (Exception e)
        {
            System.err.println("Error loading movies into dropdown.");
            e.printStackTrace();
        }

    }

    // loads screen names and IDs from DB into screenComboBox
    private void loadScreens()
    {
        try
        {
            Connection con = DBConnect.getConnection();
            ResultSet  rs  = con.createStatement()
                    .executeQuery("SELECT screen_id, screen_name FROM screens");

            java.util.List<String>  names = new java.util.ArrayList<>();
            java.util.List<Integer> ids   = new java.util.ArrayList<>();

            // store each screen id and name from result set
            while (rs.next())
            {
                ids.add(rs.getInt("screen_id"));
                names.add(rs.getString("screen_name"));
            }

            // copy list into int array for index lookup later
            screenIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++)
            {
                screenIds[i] = ids.get(i);
            }

            // add screen names to dropdown
            for (int i = 0; i < names.size(); i++)
            {
                screenComboBox.addItem(names.get(i));
            } // end for

            rs.close();

        } catch (Exception e)
        {
            System.err.println("Error loading screens into dropdown.");
            e.printStackTrace();
        } // end try-catch

    } // end loadScreens

    private void loadScreenings()
    {
        // loads all screenings into screeningComboBox for update/delete section
        try
        {
            screeningComboBox.removeAllItems(); // clear before reload

            Connection con = DBConnect.getConnection();
            ResultSet  rs  = con.createStatement().executeQuery(
                    "SELECT sc.screening_id, m.title, sc.show_datetime " +
                            "FROM screenings sc " +
                            "INNER JOIN movies m ON sc.movie_id = m.movie_id " +
                            "ORDER BY sc.show_datetime ASC"
            );

            java.util.List<String>  labels = new java.util.ArrayList<>();
            java.util.List<Integer> ids    = new java.util.ArrayList<>();

            // build display label from movie title and datetime
            while (rs.next())
            {
                ids.add(rs.getInt("screening_id"));
                labels.add(rs.getString("title") + " | " + rs.getString("show_datetime"));
            }

            // copy list into int array for index lookup later
            screeningIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++)
            {
                screeningIds[i] = ids.get(i);
            }

            // add labels to dropdown
            for (int i = 0; i < labels.size(); i++)
            {
                screeningComboBox.addItem(labels.get(i));
            }

            rs.close();

        }
        catch (Exception e)
        {
            System.err.println("Error loading screenings into dropdown.");
            e.printStackTrace();
        } // end try-catch

        loadCurrentScreeningPrice(); // prefill price field for first item

    } // end loadScreenings

    // handles Add Screening button click
    private class AddScreeningHandler implements ActionListener
    {

        public void actionPerformed(ActionEvent event)
        {

            // build date string from spinners
            int    day   = (int) daySpinner.getValue();
            int    month = (int) monthSpinner.getValue();
            int    year  = (int) yearSpinner.getValue();
            String date  = String.format("%04d-%02d-%02d", year, month, day);
            String time  = (String) timeComboBox.getSelectedItem();
            String price = priceField.getText().trim();

            // check price is not empty
            if (price.isEmpty())
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please enter a ticket price.");
                return;
            }

            // check price is a valid positive number
            double ticketPrice;
            try
            {
                ticketPrice = Double.parseDouble(price);
                if (ticketPrice <= 0)
                {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText("Price must be greater than 0.");
                    return;
                } // end if
            } catch (NumberFormatException e)
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Price must be a valid number e.g. 12.50");
                return;
            } // end try-catch

            // get IDs from arrays using dropdown index
            int    movieId  = movieIds[movieComboBox.getSelectedIndex()];
            int    screenId = screenIds[screenComboBox.getSelectedIndex()];
            String datetime = date + " " + time + ":00";

            // insert new screening into DB
            String sql = "INSERT INTO screenings (movie_id, screen_id, show_datetime, ticket_price) "
                    + "VALUES (?, ?, ?, ?)";

            try
            {
                Connection        con   = DBConnect.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, movieId);
                pstmt.setInt(2, screenId);
                pstmt.setString(3, datetime);
                pstmt.setDouble(4, ticketPrice);
                pstmt.executeUpdate();
                pstmt.close();

                statusLabel.setForeground(new Color(0, 130, 0));
                statusLabel.setText("Screening added successfully!");
                priceField.setText("");

                loadScreenings(); // refresh manage dropdown with new entry

            } catch (Exception e)
            {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Database error. Check error_log.txt");
                System.err.println("Error adding screening.");
                e.printStackTrace();
            }

        } // end actionPerformed

    } // end AddScreeningHandler

    // handles Update Screening button click
    private class UpdateScreeningHandler implements ActionListener
    {

        public void actionPerformed(ActionEvent event)
        {
            // check there are screenings to update
            if (screeningIds == null || screeningIds.length == 0)
            {
                manageStatusLabel.setForeground(Color.RED);
                manageStatusLabel.setText("No screenings available to update.");
                return;
            }

            // build new date string from spinners
            int    day   = (int) updateDaySpinner.getValue();
            int    month = (int) updateMonthSpinner.getValue();
            int    year  = (int) updateYearSpinner.getValue();
            String date  = String.format("%04d-%02d-%02d", year, month, day);
            String time  = (String) updateTimeComboBox.getSelectedItem();
            String price = updatePriceField.getText().trim();

            // check price is not empty
            if (price.isEmpty())
            {
                manageStatusLabel.setForeground(Color.RED);
                manageStatusLabel.setText("Please enter a new ticket price.");
                return;
            }

            // check price is a valid positive number
            double ticketPrice;
            try
            {
                ticketPrice = Double.parseDouble(price);
                if (ticketPrice <= 0)
                {
                    manageStatusLabel.setForeground(Color.RED);
                    manageStatusLabel.setText("Price must be greater than 0.");
                    return;
                }
            } catch (NumberFormatException e)
            {
                manageStatusLabel.setForeground(Color.RED);
                manageStatusLabel.setText("Price must be a valid number e.g. 12.50");
                return;
            }

            // get screening ID from array using dropdown index
            int screeningId = screeningIds[screeningComboBox.getSelectedIndex()];
            String datetime    = date + " " + time + ":00";

            // update datetime and price for selected screening
            String sql = "UPDATE screenings SET show_datetime = ?, ticket_price = ? "
                    + "WHERE screening_id = ?";

            try
            {
                Connection        con   = DBConnect.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql);
                pstmt.setString(1, datetime);
                pstmt.setDouble(2, ticketPrice);
                pstmt.setInt(3, screeningId);
                pstmt.executeUpdate();
                pstmt.close();

                manageStatusLabel.setForeground(new Color(0, 130, 0));
                manageStatusLabel.setText("Screening updated successfully!");
                updatePriceField.setText("");

                loadScreenings(); // refresh dropdown to show updated entry

            } catch (Exception e)
            {
                manageStatusLabel.setForeground(Color.RED);
                manageStatusLabel.setText("Database error. Check error_log.txt");
                System.err.println("Error updating screening.");
                e.printStackTrace();
            }
        } // end actionPerformed

    } // end UpdateScreeningHandler

    // handles Delete Screening button click
    private class DeleteScreeningHandler implements ActionListener
    {

        public void actionPerformed(ActionEvent event)
        {
            // check there are screenings to delete
            if (screeningIds == null || screeningIds.length == 0)
            {
                manageStatusLabel.setForeground(Color.RED);
                manageStatusLabel.setText("No screenings available to delete.");
                return;
            }

            String selected = (String) screeningComboBox.getSelectedItem();

            // ask for confirmation before deleting
            int choice = JOptionPane.showConfirmDialog(
                    AdminPanel.this,
                    "Delete this screening?\n" + selected + "\nThis will also delete all bookings for it.",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            // exit if user clicked No
            if (choice != JOptionPane.YES_OPTION)
            {
                return;
            } // end if

            int screeningId = screeningIds[screeningComboBox.getSelectedIndex()];

            try
            {
                Connection con = DBConnect.getConnection();

                // delete bookings first to respect foreign key constraint
                PreparedStatement delBookings = con.prepareStatement(
                        "DELETE FROM bookings WHERE screening_id = ?"
                );
                delBookings.setInt(1, screeningId);
                delBookings.executeUpdate();
                delBookings.close();

                // then delete the screening itself
                PreparedStatement delScreening = con.prepareStatement(
                        "DELETE FROM screenings WHERE screening_id = ?"
                );
                delScreening.setInt(1, screeningId);
                delScreening.executeUpdate();
                delScreening.close();

                manageStatusLabel.setForeground(new Color(0, 130, 0));
                manageStatusLabel.setText("Screening deleted successfully!");

                loadScreenings(); // refresh dropdown to remove deleted entry

            } catch (Exception e)
            {
                manageStatusLabel.setForeground(Color.RED);
                manageStatusLabel.setText("Database error. Check error_log.txt");
                System.err.println("Error deleting screening.");
                e.printStackTrace();
            }
        } // end actionPerformed

    } // end class DeleteScreeningHandler

    // handles Fetch Latest 10 Movies button click
    private class RefreshMoviesHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent event)
        {
            // warn user this is destructive before proceeding
            int choice = JOptionPane.showConfirmDialog(
                    AdminPanel.this,
                    "This will delete all existing movies, screenings and bookings.\nContinue?",
                    "Confirm Refresh",
                    JOptionPane.YES_NO_OPTION
            );

            // only fetch if user confirmed
            if (choice == JOptionPane.YES_OPTION)
            {
                statusLabel.setForeground(Color.GRAY);
                statusLabel.setText("Fetching movies...");

                TMDBClient.fetchAndSaveLatestMovies(); // calls TMDB API and saves to DB

                // reload movie dropdown with new titles
                movieComboBox.removeAllItems();
                loadMovies();
                loadScreenings();

                mainFrame.reloadMovieList(); // refresh movie details page
                mainFrame.showDefaultView(); // return to default menu

                statusLabel.setForeground(new Color(0, 130, 0));
                statusLabel.setText("Movies refreshed successfully!");
            } // end if

        } // end actionPerformed

    } // end class RefreshMoviesHandler

    // fetches current price of selected screening and fills updatePriceField
    private void loadCurrentScreeningPrice()
    {
        // nothing to load if no screenings exist
        if (screeningIds == null || screeningIds.length == 0)
        {
            return;
        } // end if

        // nothing to load if no item is selected
        int selectedIndex = screeningComboBox.getSelectedIndex();
        if (selectedIndex < 0)
        {
            return;
        } // end if

        int screeningId = screeningIds[selectedIndex];

        String sql = "SELECT ticket_price FROM screenings WHERE screening_id = ?";

        try
        {
            Connection        con   = DBConnect.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, screeningId);
            ResultSet rs = pstmt.executeQuery();

            // pre-fill price field with current value
            if (rs.next())
            {
                double price = rs.getDouble("ticket_price");
                updatePriceField.setText(String.format("%.2f", price));
            } // end if

            rs.close();
            pstmt.close();

        } catch (Exception e)
        {
            System.err.println("Error loading current screening price.");
            e.printStackTrace();
        }
    } // end loadCurrentScreeningPrice
} // end class