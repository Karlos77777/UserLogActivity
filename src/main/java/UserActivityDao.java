import java.util.*;

import com.datastax.oss.driver.api.core.ConsistencyLevel;
import com.datastax.oss.driver.api.core.cql.*;
import com.datastax.oss.driver.api.core.CqlSession;
import java.time.Instant;

public class UserActivityDao {

    private final CqlSession session;
    private final PreparedStatement insertStatement;
    private final PreparedStatement recentActivitiesStatement;
    private final PreparedStatement rangeStatement;

    public UserActivityDao(CqlSession session) {
        this.session = session;
        this.insertStatement = session.prepare("Insert Into user_activity_log(user_id, activity_time, activity_id, activity_type) VALUES (?, ?, ?, ?)");
        this.recentActivitiesStatement = session.prepare("Select activity_type, activity_time FROM user_activity_log WHERE user_id = ? LIMIT ?");
        this.rangeStatement = session.prepare(
                "SELECT activity_type, activity_time FROM user_activity_log WHERE user_id = ? AND activity_time >= ? AND activity_time <= ?");
    }

    public void insertActivity(UUID userId, String activityType) {
        UUID activityId = UUID.randomUUID();
        Instant activityTime = Instant.now();
        session.execute(insertStatement.bind(userId, activityTime, activityId, activityType)
                                .setConsistencyLevel(ConsistencyLevel.ONE));
    }

    public List<String> getRecentActivities(UUID userId, int limit) {
       ResultSet resultSet = session.execute(recentActivitiesStatement.bind(userId, limit)
                                .setConsistencyLevel(ConsistencyLevel.QUORUM));

        List<String> activities = new ArrayList<>();
        resultSet.forEach(row -> activities.add(row.getString("activity_type") + " at " + row.getInstant("activity_time")));
        return activities;

    }

    public List<String> getActivitiesInRange(UUID userId, Instant from, Instant to) {
        ResultSet resultSet = session.execute(rangeStatement.bind(userId, from, to)
                                                      .setConsistencyLevel(ConsistencyLevel.QUORUM));
        List<String> activities = new ArrayList<>();
        resultSet.forEach(row -> activities.add(row.getString("activity_type") + " at " + row.getInstant("activity_time")));
        return activities;
    }

    public List<String> getAllActivities(UUID userId) {
        ResultSet rs = session.execute(SimpleStatement.builder(
                        "SELECT activity_type, activity_time FROM user_activity_log WHERE user_id = ?")
                                               .addPositionalValues(userId)
                                               .build().setConsistencyLevel(ConsistencyLevel.QUORUM));
        List<String> activities = new ArrayList<>();
        rs.forEach(row -> activities.add(row.getString("activity_type") + " at " + row.getInstant("activity_time")));
        return activities;
    }
}