package opspilot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads teams from the database. */
public class TeamDAO {

    public List<Team> getAllTeams() throws SQLException {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT * FROM teams ORDER BY team_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                teams.add(new Team(rs.getInt("team_id"), rs.getString("team_name"), rs.getString("description")));
            }
        }
        return teams;
    }

    /** Returns the team id for a team name, or 0 if there is no such team. */
    public int findIdByName(String teamName) throws SQLException {
        String sql = "SELECT team_id FROM teams WHERE team_name = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, teamName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("team_id") : 0;
            }
        }
    }
}
