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
public class CartDAO {

    // عرض محتويات الكارت
    public static List<Object[]> findByCustomer(long customerId) throws SQLException {
        String sql = """
    SELECT c.cart_id, c.added_at, c.qty,
           b.book_id, b.book_title AS book_title, b.isbn13,
           b.book_price AS book_price, b.book_status AS book_status,
           a.author_name AS author_name, b.stock_qty
    FROM cart_item c
    JOIN book b ON b.book_id = c.book_id
    LEFT JOIN book_author ba ON ba.book_id = b.book_id
    LEFT JOIN author a ON a.author_id = ba.author_id
    WHERE c.customer_id = ?
    ORDER BY c.added_at DESC
""";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Object[]> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getLong("cart_id"),
                        rs.getTimestamp("added_at"),
                        rs.getInt("qty"),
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

    // إضافة كتاب للكارت
    public static void addToCart(long customerId, long bookId) throws SQLException {
        String sql = """
            INSERT INTO cart_item (customer_id, book_id, qty, added_at)
            VALUES (?, ?, 1, NOW())
            ON CONFLICT (customer_id, book_id) DO UPDATE
                SET qty = cart_item.qty + 1
        """;
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setLong(2, bookId);
            ps.executeUpdate();
        }
    }

    // تحديث كمية
    public static void updateQty(long cartId, int newQty) throws SQLException {
        String sql = "UPDATE cart_item SET qty = ? WHERE cart_id = ?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newQty);
            ps.setLong(2, cartId);
            ps.executeUpdate();
        }
    }

    // حذف من الكارت
    public static void remove(long cartId) throws SQLException {
        String sql = "DELETE FROM cart_item WHERE cart_id = ?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            ps.executeUpdate();
        }
    }

    // تفريغ الكارت بعد الشراء
    public static void clear(long customerId) throws SQLException {
        String sql = "DELETE FROM cart_item WHERE customer_id = ?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.executeUpdate();
        }
    }
}
