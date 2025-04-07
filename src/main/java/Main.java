import com.datastax.oss.driver.api.core.CqlSession;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            CassandraConnector.connect();
            CqlSession session = CassandraConnector.getSession();

            UserActivityDao dao = new UserActivityDao(session);
            UUID userId = UUID.randomUUID();

            dao.insertActivity(userId, "login");
            dao.insertActivity(userId, "view");
            dao.insertActivity(userId, "logout");

            System.out.println("\nAll Activities:");
            dao.getAllActivities(userId).forEach(System.out::println);

            System.out.println("\nRecent Activities (limit 5):");
            dao.getRecentActivities(userId, 5).forEach(System.out::println);

            Instant now = Instant.now();
            Instant oneHourAgo = now.minus(1, ChronoUnit.HOURS);
            System.out.println("\nActivities in last hour:");
            dao.getActivitiesInRange(userId, oneHourAgo, now).forEach(System.out::println);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            CassandraConnector.close();
        }

    }
}