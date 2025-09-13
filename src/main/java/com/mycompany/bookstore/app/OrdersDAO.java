/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bookstore.app;
import java.sql.*;
import java.util.*;
import com.mycompany.bookstore.config.DB;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author AB
 */
public class OrdersDAO {
    
    public static void checkoutCart(long userId, String addr) throws SQLException {
    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try {
            // جيب كل العناصر من الكارت
            String cartSql = "SELECT book_id, qty FROM cart_item WHERE customer_id = ?";
            try (PreparedStatement ps = con.prepareStatement(cartSql)) {
                ps.setLong(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long bookId = rs.getLong("book_id");
                        int qty = rs.getInt("qty");
                        checkoutOne(con, userId, bookId, qty, addr);
                    }
                }
            }

            // فرّغ الكارت
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM cart_item WHERE customer_id = ?")) {
                ps.setLong(1, userId);
                ps.executeUpdate();
            }

            con.commit();
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    }
}

    
    
    //////////////////////////////////////////
    
   

    // 1) نقل الطلب من orders إلى deleted_orders
public static void moveOrderToTrash(long orderId) throws SQLException {
    String sqlInsert = """
INSERT INTO deleted_orders (
    id_order, created_at, order_status, customer_addr,
    book_id, book_title, isbn13, book_price,
    customer_id, qty, deleted_at
)
SELECT o.id_order, o.created_at, o.order_status, o.customer_addr,
       b.book_id, b.book_title, b.isbn13, b.book_price,
       o.customer_id, o.qty, NOW()
FROM order_simple_fk o
JOIN book b ON b.book_id = o.book_id
WHERE o.id_order = ?
""";



    String sqlDelete = "DELETE FROM order_simple_fk WHERE id_order = ?";

    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try (PreparedStatement psInsert = con.prepareStatement(sqlInsert);
             PreparedStatement psDelete = con.prepareStatement(sqlDelete)) {

            psInsert.setLong(1, orderId);
            psInsert.executeUpdate();

            psDelete.setLong(1, orderId);
            psDelete.executeUpdate();

            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}


// 2) استرجاع طلب من deleted_orders إلى order_simple_fk
public static void restoreOrder(long orderId) throws SQLException {
    String sqlInsert = """
        INSERT INTO order_simple_fk (customer_id, book_id, customer_addr, order_status, created_at, qty)
        SELECT customer_id, book_id, customer_addr, order_status, created_at, qty
        FROM deleted_orders
        WHERE id_order = ?
    """;

    String sqlDelete = "DELETE FROM deleted_orders WHERE id_order = ?";

    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try (PreparedStatement psInsert = con.prepareStatement(sqlInsert);
             PreparedStatement psDelete = con.prepareStatement(sqlDelete)) {

            psInsert.setLong(1, orderId);
            psInsert.executeUpdate();

            psDelete.setLong(1, orderId);
            psDelete.executeUpdate();

            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    }
}



// 3) جلب الطلبات من جدول المهملات
public static List<Object[]> findAllDeletedOrders() throws SQLException {
    String sql = """
        SELECT d.id_order,
               d.customer_id,
               d.book_id,
               d.customer_addr,
               d.order_status,
               d.created_at,
               d.qty,
               d.book_title,
               d.isbn13,
               d.book_price,
               d.deleted_at
        FROM deleted_orders d
        ORDER BY d.deleted_at DESC
    """;
    return fetchOrdersDeleted(sql, null);
}

public static void deletePermanently(long orderId) throws SQLException {
    String sql = "DELETE FROM deleted_orders WHERE id_order = ?";
    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setLong(1, orderId);
        ps.executeUpdate();
    }
}


    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
public static void checkoutOne(Connection con, long userId, long bookId, int qty, String addr) throws SQLException {
    // خصم المخزون
    String decSql = """
        UPDATE book SET stock_qty = stock_qty - ?
        WHERE book_id = ? AND stock_qty >= ?
    """;
    try (PreparedStatement ps = con.prepareStatement(decSql)) {
        ps.setInt(1, qty);
        ps.setLong(2, bookId);
        ps.setInt(3, qty);
        int updated = ps.executeUpdate();
        if (updated == 0) {
            throw new SQLException("Out of stock for book_id=" + bookId);
        }
    }

    // إنشاء طلب
    String insSql = """
        INSERT INTO order_simple_fk (customer_id, book_id, customer_addr, order_status, created_at)
        VALUES (?, ?, ?, 'PENDING', NOW())
    """;
    try (PreparedStatement ps = con.prepareStatement(insSql)) {
        ps.setLong(1, userId);
        ps.setLong(2, bookId);
        ps.setString(3, addr);
        ps.executeUpdate();
    }
}

    
  public static List<Object[]> findByCustomer(long customerId) throws SQLException {
    String sql = """
        SELECT o.id_order, o.customer_id, o.order_status, o.customer_addr,
               b.book_id, b.book_title AS book_title, b.isbn13, b.book_price AS book_price, o.created_at
        FROM order_simple_fk o
        JOIN book b ON b.book_id = o.book_id
        WHERE o.customer_id = ?
        ORDER BY o.created_at DESC
    """;
    return fetchOrders(sql, new Object[]{customerId});
}

public static List<Object[]> findByCustomerAndStatus(long customerId, String status) throws SQLException {
    String sql = """
        SELECT o.id_order, o.customer_id, o.order_status, o.customer_addr,
               b.book_id, b.book_title AS book_title, b.isbn13, b.book_price AS book_price, o.created_at
        FROM order_simple_fk o
        JOIN book b ON b.book_id = o.book_id
        WHERE o.customer_id = ? AND o.order_status = ?
        ORDER BY o.created_at DESC
    """;
    return fetchOrders(sql, new Object[]{customerId, status});
}
    // إلغاء طلب PENDING لزبون معيّن + إرجاع المخزون
public static boolean cancelPending(long customerId, long orderId) throws SQLException {
    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try {
            String q = """
                SELECT book_id
                FROM order_simple_fk
                WHERE id_order = ? AND customer_id = ? AND order_status = 'PENDING'
                FOR UPDATE
            """;
            Long bookId = null;
            try (PreparedStatement ps = con.prepareStatement(q)) {
                ps.setLong(1, orderId);
                ps.setLong(2, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) bookId = rs.getLong("book_id");
                }
            }
            if (bookId == null) {
                con.rollback();
                return false;
            }

            // رجع الكمية للمخزون (هسا حطينا qty=1 لأنه order_simple_fk ما عنده qty، إذا بدك تخزن qty أضف عمود جديد)
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE book SET stock_qty = stock_qty + 1 WHERE book_id = ?")) {
                ps.setLong(1, bookId);
                ps.executeUpdate();
            }

            // احذف الطلب
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM order_simple_fk WHERE id_order = ?")) {
                ps.setLong(1, orderId);
                ps.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    }
}


    
    //للطلبات
    public static List<Object[]> findAllOrdersSortedByPrice() throws SQLException {
    List<Object[]> list = new ArrayList<>();

    String sql = """
        SELECT o.id_order,
               o.created_at,
               o.order_status,
               o.customer_addr,
               o.customer_id,
               b.book_id,
               b.book_title,
               b.isbn13,
               b.book_price,
               o.qty
        FROM order_simple_fk o
        JOIN user_account ua ON ua.user_id = o.customer_id
        JOIN book b ON b.book_id = o.book_id
        ORDER BY b.book_price ASC
    """;

    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            list.add(new Object[]{
                rs.getLong("id_order"),
                rs.getTimestamp("created_at"),
                rs.getString("order_status"),
                rs.getString("customer_addr"),
                rs.getLong("customer_id"),
                rs.getLong("book_id"),
                rs.getString("book_title"),
                rs.getString("isbn13"),
                rs.getBigDecimal("book_price"),
                rs.getInt("qty")
            });
        }
    }

    return list;
}


    public static void createOrder(long customerId, long bookId, String addr) throws SQLException {
    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try {
            // 1) خصم المخزون (1 نسخة)
            String decSql = """
                UPDATE book
                SET stock_qty = stock_qty - 1
                WHERE book_id = ? AND stock_qty >= 1
            """;
            try (PreparedStatement ps = con.prepareStatement(decSql)) {
                ps.setLong(1, bookId);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    con.rollback();
                    throw new SQLException("Out of stock for book_id=" + bookId);
                }
            }

            // 2) إنشاء الطلب
            String insSql = """
                INSERT INTO order_simple_fk (customer_id, book_id, customer_addr, order_status, created_at)
                VALUES (?, ?, ?, 'PENDING', NOW())
            """;
            try (PreparedStatement ps = con.prepareStatement(insSql)) {
                ps.setLong(1, customerId);
                ps.setLong(2, bookId);
                ps.setString(3, addr);
                ps.executeUpdate();
            }

            con.commit();
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    }


    }
    

private static List<Object[]> fetchOrdersWithCustomerAndQty(String sql, Object[] params) throws SQLException {
    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
        }

        try (ResultSet rs = ps.executeQuery()) {
            List<Object[]> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getLong("id_order"),
                    rs.getTimestamp("created_at"),
                    rs.getString("order_status"),
                    rs.getString("customer_addr"),
                    rs.getLong("customer_id"),
                    rs.getLong("book_id"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getBigDecimal("book_price"),
                    rs.getInt("qty")
                });
            }
            return list;
        }
    }
}

// جلب كل الطلبات
  public static List<Object[]> findAll() throws SQLException {
    String sql = """
        SELECT o.id_order,
               o.created_at,
               o.order_status,
               o.customer_addr,
               o.customer_id,
               o.book_id,
               b.book_title AS book_title,
               b.isbn13,
               b.book_price,
               o.qty
        FROM order_simple_fk o
        JOIN user_account ua ON ua.user_id = o.customer_id
        JOIN book b ON b.book_id = o.book_id
        ORDER BY o.created_at DESC
    """;

    return fetchOrdersWithCustomerAndQty(sql, null);
}



    // جلب الطلبات المعلقة فقط
  public static List<Object[]> findPending() throws SQLException {
    String sql = """
        SELECT o.id_order,
               o.created_at,
               o.order_status,
               o.customer_addr,
               b.book_id,
               b.book_title AS book_title,
               b.isbn13,
               b.book_price
        FROM order_simple_fk o
        JOIN user_account ua ON ua.user_id = o.customer_id
        JOIN book b ON b.book_id = o.book_id
        WHERE o.order_status = 'PENDING'
        ORDER BY o.created_at DESC
    """;

    return fetchOrders(sql, null);
}


    // تحديث حالة الطلب إلى "PAID"
    public static void markPaid(long idOrder) throws SQLException {
        String sql = "UPDATE order_simple_fk SET order_status = 'PAID' WHERE id_order = ?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idOrder);
            ps.executeUpdate();
        }
    }

    // حذف طلب
    public static void delete(long idOrder) throws SQLException {
        String sql = "DELETE FROM order_simple_fk WHERE id_order = ?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idOrder);
            ps.executeUpdate();
        }
    }

    // دالة مساعدة
  private static List<Object[]> fetchOrders(String sql, Object[] params) throws SQLException {
    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
        }

        try (ResultSet rs = ps.executeQuery()) {
            List<Object[]> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getLong("id_order"),
                    rs.getTimestamp("created_at"),
                    rs.getString("order_status"),
                    rs.getString("customer_addr"),
                    rs.getLong("book_id"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getBigDecimal("book_price")
                });
            }
            return list;
        }
    }
}


 private static List<Object[]> fetchOrdersDeleted(String sql, Object[] params) throws SQLException {
    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
        }

        try (ResultSet rs = ps.executeQuery()) {
            List<Object[]> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getLong("id_order"),
                    rs.getLong("customer_id"),
                    rs.getLong("book_id"),
                    rs.getString("customer_addr"),
                    rs.getString("order_status"),
                    rs.getTimestamp("created_at"),
                    rs.getInt("qty"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getBigDecimal("book_price"),
                    rs.getTimestamp("deleted_at")
                });
            }
            return list;
        }
    }
}

public static void markPending(long idOrder) throws SQLException {
    final String sql = "UPDATE order_simple_fk SET order_status = 'PENDING' WHERE id_order = ?";
    try (Connection con = DB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setLong(1, idOrder);
        int updated = ps.executeUpdate();
        if (updated == 0) {
            throw new SQLException("No order updated (id not found): " + idOrder);
        }
    }
}
}

//*******************للمهملات
