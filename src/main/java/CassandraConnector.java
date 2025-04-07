import com.datastax.oss.driver.api.core.CqlSession;

public class CassandraConnector {
    private static CqlSession session;

    public static void connect() {
        session = CqlSession.builder().build();
        session.execute("Create Keyspace if not exists user_activity_ks " +
                        "WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};" );
        session.execute(
                "CREATE TABLE IF NOT EXISTS user_activity_ks.user_activity_log (" +
                "user_id uuid," +
                "activity_id uuid," +
                "activity_type text," +
                "activity_time timestamp," +
                "PRIMARY KEY (user_id, activity_time)" +
                ") WITH CLUSTERING ORDER BY (activity_time DESC) " +
                "AND default_time_to_live = 2592000;" // 30 days TTL
        );
        session.close();
        session = CqlSession.builder().withKeyspace("user_activity_ks").build();
    }

    public static CqlSession getSession() {
        return session;
    }

    public static void close() {
        if (session != null) session.close();
    }
}