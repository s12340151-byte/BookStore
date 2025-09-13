package com.mycompany.bookstore.app;

import com.mycompany.bookstore.config.DB;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BooksDAO {

    public static void loadAllBooks(DefaultTableModel model) throws SQLException {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("""
                SELECT book_id, book_title, isbn13, book_price, book_status,
                       author_name, created_at, stock_qty
                FROM public.v_books_browse
                ORDER BY created_at DESC, book_id DESC
             """);
             ResultSet rs = ps.executeQuery()) {

            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getLong("book_id"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getInt("book_price"),
                    rs.getString("book_status"),
                    rs.getString("author_name"),
                    rs.getTimestamp("created_at"),
                    rs.getInt("stock_qty")
                });
            }
        }
    }

    public static void searchBooks(DefaultTableModel model, String keyword) throws SQLException {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("""
                SELECT book_id, book_title, isbn13, book_price, book_status,
                       author_name, created_at, stock_qty
                FROM public.v_books_browse
                WHERE LOWER(book_title) LIKE LOWER(?) OR LOWER(author_name) LIKE LOWER(?)
                ORDER BY created_at DESC
             """)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                model.setRowCount(0);
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getLong("book_id"),
                        rs.getString("book_title"),
                        rs.getString("isbn13"),
                        rs.getInt("book_price"),
                        rs.getString("book_status"),
                        rs.getString("author_name"),
                        rs.getTimestamp("created_at"),
                        rs.getInt("stock_qty")
                    });
                }
            }
        }
    }

    public static void loadBooksOrderByPrice(DefaultTableModel model) throws SQLException {
    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement("""
            SELECT book_id, book_title, book_price, book_status, stock_qty
            FROM book
            WHERE book_status = 'AVAILABLE'
            ORDER BY book_price ASC
         """);
         ResultSet rs = ps.executeQuery()) {

        model.setRowCount(0); // تفريغ الجدول
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getLong("book_id"),
                rs.getString("book_title"),
                rs.getInt("book_price"),
                rs.getString("book_status"),
                rs.getInt("stock_qty")
            });
        }
    }
}
public static void sortBooksByPrice(DefaultTableModel model) throws SQLException {
    try (Connection c = DB.getConnection();
         PreparedStatement ps = c.prepareStatement("""
            SELECT book_id, book_title, isbn13, book_price, book_status,
                   author_name, created_at, stock_qty
            FROM public.v_books_browse
            WHERE stock_qty > 0
            ORDER BY book_price ASC
         """);
         ResultSet rs = ps.executeQuery()) {

        model.setRowCount(0); // مسح البيانات القديمة
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getLong("book_id"),
                rs.getString("book_title"),
                rs.getString("isbn13"),
                rs.getInt("book_price"),
                rs.getString("book_status"),
                rs.getString("author_name"),
                rs.getTimestamp("created_at"),
                rs.getInt("stock_qty")
            });
        }
    }
}


    
    
    public static void filterAvailableBooks(DefaultTableModel model) throws SQLException {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("""
                SELECT book_id, book_title, isbn13, book_price, book_status,
                       author_name, created_at, stock_qty
                FROM public.v_books_browse
                WHERE stock_qty > 0
                ORDER BY created_at DESC
             """);
             ResultSet rs = ps.executeQuery()) {

            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getLong("book_id"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getInt("book_price"),
                    rs.getString("book_status"),
                    rs.getString("author_name"),
                    rs.getTimestamp("created_at"),
                    rs.getInt("stock_qty")
                });
            }
        }
    }
}
