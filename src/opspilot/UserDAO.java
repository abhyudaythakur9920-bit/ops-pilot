package opspilot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the users table (JDBC with PreparedStatement). */
public class UserDAO {

    /** Turns one database row into an Employee, ITAgent or Admin object. */
    private User readRow(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        int id = rs.getInt("user_id");
        String name = rs.getString("full_name");
        String email = rs.getString("email");
        String dept = rs.getString("department");
        int teamId = rs.getInt("team_id");   // NULL becomes 0

        User user;
        if (role == Role.EMPLOYEE) {
            user = new Employee(id, name, email, dept, teamId);
        } else if (role == Role.IT_AGENT) {
            user = new ITAgent(id, name, email, dept, teamId);
        } else {
            user = new Admin(id, name, email, dept, teamId);
        }
        user.setPasswordHash(rs.getString("password_hash"));
        return user;
    }

    /** CREATE: saves a new user and returns the new id. */
    public int addUser(User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, department, team_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getDepartment());
            DBConnection.setIntOrNull(ps, 6, user.getTeamId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    /** READ: finds a user by email, or returns null. */
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readRow(rs) : null;
            }
        }
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readRow(rs) : null;
            }
        }
    }

    public List<User> getAllUsers() throws SQLException {
        return query("SELECT * FROM users ORDER BY role DESC, full_name");
    }

    public List<User> getUsersByRole(Role role) throws SQLException {
        return query("SELECT * FROM users WHERE role = '" + role.name() + "' ORDER BY full_name");
    }

    /** Runs a fixed query (no user input inside, so it is safe). */
    private List<User> query(String sql) throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(readRow(rs));
            }
        }
        return list;
    }

    /** UPDATE: moves an agent to another team. */
    public void updateTeam(int userId, int teamId) throws SQLException {
        String sql = "UPDATE users SET team_id = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            DBConnection.setIntOrNull(ps, 1, teamId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
