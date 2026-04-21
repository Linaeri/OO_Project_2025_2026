/**
 * Entry point for the Cinema Booking System application.
 * Sets up error logging and launches the main window.
 * @author Lini Brennan
 * @version 1.0
 */
import gui.MainFrame;
import java.io.PrintStream;
import java.io.File;

public class Main {

    /**
     * Launches the application.
     * Redirects error output to error_log.txt and opens the main window.
     * @param args command line arguments (not used)
     */
    public static void main(String[] args)
    {

        // Write error log to same folder as the jar file
        try
        {
            // Gets the folder the jar is running from
            String jarFolder = new File(
                    Main.class.getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            ).getParent();

            File logFile = new File(jarFolder + File.separator + "error_log.txt");
            System.setErr(new PrintStream(logFile));
            System.err.println("Error log started.");
        } catch (Exception e)
        {
            e.printStackTrace();
        }

        // Launch the main window
        MainFrame frame = new MainFrame();
        frame.setVisible(true);

    } // end main

} // end class