package com.mycompany.bookstore.service;

import com.mycompany.bookstore.config.DB;
import com.mycompany.bookstore.model.UserAccount;

import java.sql.*;

public class AuthService {

    public static UserAccount login(String email, String rawPassword) throws Exception {
        String sql = """
            SELECT user_id, full_name, email, phone, role, is_active, created_at
            FROM user_account
            WHERE email = ?
              AND password_hash = crypt(?, password_hash)
            LIMIT 1
        """;

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, rawPassword);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null; // إيميل أو كلمة مرور خطأ
                }

                return new UserAccount(
                    rs.getLong("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("role"),
                    rs.getBoolean("is_active"),
                    rs.getTimestamp("created_at")
                );
            }
        }
    }
}
