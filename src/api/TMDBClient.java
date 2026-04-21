/**
 * Client for the TMDB (The Movie Database) API.
 * Fetches the latest 10 now-playing movies including posters,
 * descriptions, genres and durations, and saves them to the database.
 * @author Lini Brennan
 * @version 1.0
 */

package api;

import util.DBConnect;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class TMDBClient
{

    // TMDB API key
    private static final String API_KEY = "1afcaa03c729b6df19ecf73f76c04767";

    // TMDB endpoint for now playing movies
    private static final String API_URL = "https://api.themoviedb.org/3/movie/now_playing?api_key="
            + API_KEY + "&language=en-US&page=1";

    // Base URL for movie poster images
    private static final String POSTER_BASE = "https://image.tmdb.org/t/p/w500";

    /**
     * Fetches the latest 10 now-playing movies from TMDB
     * and saves them to the cinema_project database.
     * Clears existing movies, screenings and bookings before saving.
     */
    public static void fetchAndSaveLatestMovies()
    {
        System.out.println("Fetching latest movies from TMDB...");

        try
        {
            // Call the TMDB API
            String jsonResponse = callAPI(API_URL);

            if (jsonResponse == null)
            {
                System.err.println("No response from TMDB API.");
                return;
            }

            // Parse the JSON response
            JSONObject response  = new JSONObject(jsonResponse);
            JSONArray  movies    = response.getJSONArray("results");

            // Clear old movies and insert the new ones
            clearMoviesTable();

            // Only take the first 10 results
            int count = Math.min(10, movies.length());

            // for each movie in the list, gets the details and calls to save in DB
            for (int i = 0; i < count; i++)
            {
                JSONObject movie = movies.getJSONObject(i);

                int tmdbId = movie.getInt("id");
                String title = movie.getString("title");
                String description = movie.optString("overview", "No description available.");
                String posterPath = movie.optString("poster_path", "");
                String posterUrl = posterPath.isEmpty() ? "" : POSTER_BASE + posterPath;

                // Fetch full movie details for duration and genre
                JSONObject details  = fetchMovieDetails(tmdbId);
                int duration = 0;
                String genre = "Unknown";

                if (details != null) 
                {
                    // Use getInt instead of optInt to force read the runtime value
                    if (details.has("runtime"))
                    {
                        duration = details.getInt("runtime");
                    }

                    JSONArray genres = details.optJSONArray("genres");
                    if (genres != null && genres.length() > 0)
                    {
                        genre = genres.getJSONObject(0).optString("name", "Unknown");
                    }
                } // end if

                System.out.println("About to save: " + title + " duration=" + duration);

                saveMovieToDB(tmdbId, title, description, posterUrl, genre, duration);
                System.out.println("Saved: " + title + " | " + genre + " | " + duration + " mins");
            } // end for

            System.out.println("Done! " + count + " movies saved to database.");

        }
        catch (Exception e)
        {
            System.err.println("Error fetching movies from TMDB.");
            e.printStackTrace();
        } // end try-catch

    } // end fetchAndSaveLatestMovies

    private static String callAPI(String apiUrl)
    {
        // Makes the HTTP GET request and returns the response as a String
        try
        {
            URL url = new URL(apiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000); // 5 second timeout
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();

            if (responseCode != 200)
            {
                System.err.println("TMDB API returned error code: " + responseCode);
                return null;
            } // end if

            // Read the response line by line
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
            );

            StringBuilder result = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            } // end while

            reader.close();
            connection.disconnect();

            return result.toString();

        }
        catch (Exception e)
        {
            System.err.println("Error calling TMDB API.");
            e.printStackTrace();
            return null;
        } // end try-catch

    } // end callAPI

    private static void clearMoviesTable()
    {
        // Removes all existing movies before inserting fresh ones
        // Note: also clears screenings and bookings linked to those movies
        try
        {
            Connection con = DBConnect.getConnection();

            // Delete in order to respect foreign key constraints
            con.createStatement().executeUpdate("DELETE FROM bookings");
            con.createStatement().executeUpdate("DELETE FROM screenings");
            con.createStatement().executeUpdate("DELETE FROM movies");

            System.out.println("Cleared existing movies from database.");

        } catch (Exception e)
        {
            System.err.println("Error clearing movies table.");
            e.printStackTrace();
        } // end try-catch

    } // end clearMoviesTable

    private static void saveMovieToDB(int tmdbId, String title, String description,
                                      String posterUrl, String genre, int duration)
    {
    // Inserts a single movie into the database
    String sql = "INSERT INTO movies (tmdb_id, title, description, poster_url, genre, duration_mins) "
               + "VALUES (?, ?, ?, ?, ?, ?)";

    try
    {
        Connection        con   = DBConnect.getConnection();
        PreparedStatement pstmt = con.prepareStatement(sql);

        pstmt.setInt(1, tmdbId);
        pstmt.setString(2, title);
        pstmt.setString(3, description);
        pstmt.setString(4, posterUrl);
        pstmt.setString(5, genre);
        pstmt.setInt(6, duration);     

        pstmt.executeUpdate();
        pstmt.close();

    }
    catch (Exception e)
    {
        System.err.println("Error saving movie to database: " + title);
        e.printStackTrace();
    } // end try-catch

} // end saveMovieToDB


    // Makes a second API call to get full details for a single movie
    private static JSONObject fetchMovieDetails(int tmdbId) 
    {
    
        String detailUrl = "https://api.themoviedb.org/3/movie/" + tmdbId + "?api_key=" + API_KEY;

        try 
        {
            String response = callAPI(detailUrl);

            if (response == null) 
            {
                return null;
            }

            return new JSONObject(response);

        } 
        catch (Exception e) 
        {
            System.err.println("Error fetching details for movie ID: " + tmdbId);
            e.printStackTrace();
            return null;
        } // end try-catch

    } // end fetchMovieDetails

} // end class