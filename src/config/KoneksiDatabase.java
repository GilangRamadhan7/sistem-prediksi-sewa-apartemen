package config;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.Properties;

public class KoneksiDatabase {

    public static final String[] DRIVERS = {
        "Connector/J 8.0.33  (com.mysql.cj.jdbc.Driver)",
        "Connector/Java 5.1.23  (com.mysql.jdbc.Driver)"
    };

    private static final KoneksiDatabase INSTANCE = new KoneksiDatabase();

    public String host = "localhost";
    public String port = "3306";
    public String name = "db_sewa_apartemen";
    public String user = "root";
    public String pass = "";
    public int driverIdx = 0;

    private KoneksiDatabase() {
    }

    public static KoneksiDatabase getInstance() {
        return INSTANCE;
    }

    public Connection buka(boolean denganDb) throws Exception {
        String cls = driverIdx == 0 ? "com.mysql.cj.jdbc.Driver" : "com.mysql.jdbc.Driver";
        Driver d = (Driver) Class.forName(cls).newInstance();
        String opt = driverIdx == 0
                ? "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8"
                : "?useUnicode=true&characterEncoding=UTF-8";
        String url = "jdbc:mysql://" + host + ":" + port + "/" + (denganDb ? name : "") + opt;
        Properties p = new Properties();
        p.put("user", user);
        p.put("password", pass);
        Connection c = d.connect(url, p);
        if (c == null) {
            throw new SQLException("Driver tidak dapat membuka URL: " + url);
        }
        return c;
    }

    public String ringkas() {
        return host + ":" + port + "/" + name;
    }
}
