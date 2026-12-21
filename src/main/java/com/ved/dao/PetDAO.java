package com.ved.dao;

import com.ved.model.Pet;
import com.ved.model.PetType;
import com.ved.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Loads and saves the pet of each user (table "pet").
 */
public class PetDAO {

    /** The user's pet. A new pet is created the first time. */
    public Pet getOrCreate(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement insert = null;
        PreparedStatement select = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            // INSERT IGNORE: does nothing if the user already has a pet
            insert = conn.prepareStatement(
                    "INSERT IGNORE INTO pet (user_id, last_active) VALUES (?, ?)");
            insert.setInt(1, userId);
            insert.setDate(2, Date.valueOf(LocalDate.now()));
            insert.executeUpdate();

            select = conn.prepareStatement(
                    "SELECT type, name, exp, happiness, last_active FROM pet WHERE user_id = ?");
            select.setInt(1, userId);
            rs = select.executeQuery();
            if (!rs.next()) {
                throw new SQLException("Pet not found.");
            }
            return new Pet(userId, PetType.fromCode(rs.getString("type")), rs.getString("name"), rs.getInt("exp"),
                    rs.getInt("happiness"), rs.getDate("last_active").toLocalDate());
        } finally {
            DBConnection.close(insert, null);
            DBConnection.close(rs, select, conn);
        }
    }

    /** Gives EXP to the user's pet (called after a right answer or a look-up). */
    public void addExp(int userId, int points) throws SQLException {
        Pet pet = getOrCreate(userId);
        pet.addExp(points, LocalDate.now());
        save(pet);
    }

    public void save(Pet pet) throws SQLException {
        String sql = "UPDATE pet SET type = ?, name = ?, exp = ?, happiness = ?, last_active = ? "
                   + "WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, pet.getType().getCode());
            ps.setString(2, pet.getName());
            ps.setInt(3, pet.getExp());
            ps.setInt(4, pet.getSavedHappiness());
            ps.setDate(5, Date.valueOf(pet.getLastActive()));
            ps.setInt(6, pet.getUserId());
            ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }
}
