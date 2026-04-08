import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet responsible for handling event calendar requests.
 * This servlet processes GET requests to retrieve and display user events in JSON format.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
public class EventCalendarServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Check if the user is authenticated by looking for an existing session and userID attribute
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userID") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().print("{\"error\": \"Unauthorized\"}");
            return;
        }

        // Retrieve the user ID from the session
        String userID = (String) session.getAttribute("userID");
        List<Event> events = new ArrayList<>();

        // Establish a database connection and query for events associated with the user ID
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT event_date, event_type FROM events WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, userID);
                try (ResultSet rs = pstmt.executeQuery()) {
                    // Iterate through the result set and add events to the list
                    while (rs.next()) {
                        events.add(new Event(rs.getString("event_date"), rs.getString("event_type")));
                    }
                }
            }
        } catch (Exception e) {
            // Handle any exceptions that occur during database operations
            e.printStackTrace();
            resp.getWriter().print("{\"error\": \"Database error\"}");
            return;
        }

        // Convert the list of events to JSON format
        String json = convertToJson(events);
        resp.getWriter().print(json);
    }

    /**
     * Converts a list of events to JSON format.
     *
     * @param events The list of events to convert.
     * @return A JSON string representing the list of events.
     */
    private String convertToJson(List<Event> events) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[");
        for (int i = 0; i < events.size(); i++) {
            jsonBuilder.append("{");
            jsonBuilder.append("\"date\": \"").append(events.get(i).getDate()).append("\"");
            jsonBuilder.append(",\"type\": \"").append(events.get(i).getType()).append("\"");
            jsonBuilder.append("}");
            if (i < events.size() - 1) jsonBuilder.append(",");
        }
        jsonBuilder.append("]");
        return jsonBuilder.toString();
    }

    // Inner class to represent an event
    private static class Event {
        private String date;
        private String type;

        public Event(String date, String type) {
            this.date = date;
            this.type = type;
        }

        public String getDate() {
            return date;
        }

        public String getType() {
            return type;
        }
    }

    @Override
    public ServletConfig getServletConfig() {
        return super.getServletConfig();
    }

    @Override
    public String getServletInfo() {
        return "EventCalendarServlet - handles event dates and types for a user.";
    }

    @Override
    public void destroy() {
        System.out.println("EventCalendarServlet destroyed...");
    }
}