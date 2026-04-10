import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

String[] emails = {
    "diegoramosg3b@gmail.com",
    "admin.sprint2a@demo.com",
    "staff.sprint2a@demo.com",
    "superadmin.sprint2a@demo.com"
};

String[] roles = {
    "CLIENTE",
    "ADMIN_NEGOCIO",
    "STAFF",
    "SUPER_ADMIN"
};

String sql = "INSERT INTO user_roles (user_id, role_id) SELECT u.id, r.id FROM users u JOIN roles r ON r.name = ? WHERE u.email = ? ON CONFLICT DO NOTHING";

try (Connection connection = DriverManager.getConnection(
    "jdbc:postgresql://localhost:5432/reservas_system",
    "postgres",
    "muchatarea"
)) {
    for (int i = 0; i < emails.length; i++) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, roles[i]);
            statement.setString(2, emails[i]);
            int affected = statement.executeUpdate();
            System.out.println(emails[i] + " -> " + roles[i] + " => " + affected);
        }
    }
}

/exit
