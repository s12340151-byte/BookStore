/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bookstore.app;

import com.mycompany.bookstore.config.DB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author AB
 */
public class FavoritesDAO {

    // عرض المفضلات للزبون الحالي
    public static List<Object[]> findByCustomer(long customerId) throws SQLException {
       String sql = """
    SELECT f.fav_id, f.added_at,
           b.book_id, b.book_title AS book_title, b.isbn13,
           b.book_price AS book_price, b.book_status AS book_status,
           a.author_name AS author_name, b.stock_qty
    FROM favorite_item f
    JOIN book b ON b.book_id = f.book_id
    LEFT JOIN book_author ba ON ba.book_id = b.book_id
    LEFT JOIN author a ON a.author_id = ba.author_id
    WHERE f.customer_id = ?
    ORDER BY f.added_at DESC
""";



        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Object[]> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getLong("fav_id"),
                        rs.getTimestamp("added_at"),
                        rs.getLong("book_id"),
                        rs.getString("book_title"),
                        rs.getString("isbn13"),
                        rs.getBigDecimal("book_price"),
                        rs.getString("book_status"),
                        rs.getString("author_name"),
                        rs.getInt("stock_qty")
                    });
                }
                return list;
            }
        }
    }

    // إضافة كتاب للمفضلة
    public static void addFavorite(long customerId, long bookId) throws SQLException {
        String sql = """
            INSERT INTO favorite_item (customer_id, book_id, added_at)
            VALUES (?, ?, NOW())
            ON CONFLICT (customer_id, book_id) DO NOTHING
        """;
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setLong(2, bookId);
            ps.executeUpdate();
        }
    }

    // حذف كتاب من المفضلة
    public static void removeFavorite(long favId) throws SQLException {
        String sql = "DELETE FROM favorite_item WHERE fav_id = ?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, favId);
            ps.executeUpdate();
        }
    }
}

