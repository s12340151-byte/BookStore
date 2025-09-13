/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.bookstore.app;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import com.mycompany.bookstore.model.UserAccount;

import com.mycompany.bookstore.config.DB;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author AB
 */
public class mycart extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(mycart.class.getName());
        private  UserAccount currentUser;
private userAfterLogin parentFrame;

public mycart(UserAccount user, userAfterLogin parentFrame) {
    initComponents();
    this.currentUser = user;
    this.parentFrame = parentFrame;
}
    /**
     * Creates new form mycart
     */

    // افتح النافذة دائماً مع يوزر (لو ما وصل، خُذ من AppSession)
    public mycart(UserAccount user) {
        this.currentUser = (user != null) ? user : AppSession.getUser();

        initComponents();                 // لازم يكون أول شي
        setTitle("My Cart");
        setLocationRelativeTo(null);
        setResizable(false);
        
        configureCartTable();             // إخفاء الأعمدة وترتيب الجدول
        reloadCart();                     // حمّل بيانات السلة
    }

    // كونستركتور افتراضي يمرّر لـ فوق
    public mycart() { this(AppSession.getUser()); }

    private void configureCartTable() {
        hideColumn("cart_id");
        hideColumn("book_id");
        tblCart.setAutoCreateRowSorter(true);
    }
private Integer modelRowSelected() {
    int v = tblCart.getSelectedRow();
    return (v < 0) ? null : tblCart.convertRowIndexToModel(v);
}
private Long selectedBookId() {
    Integer r = modelRowSelected(); if (r == null) return null;
    var m = (javax.swing.table.DefaultTableModel) tblCart.getModel();
    return ((Number) m.getValueAt(r, m.findColumn("book_id"))).longValue();
}
private void updateCartTotals() {
    var m = (javax.swing.table.DefaultTableModel) tblCart.getModel();
    int total = 0;
    for (int i=0;i<m.getRowCount();i++){
        int qty   = ((Number)m.getValueAt(i, m.findColumn("qty"))).intValue();
        int price = ((Number)m.getValueAt(i, m.findColumn("book_price"))).intValue();
        total += qty * price;
    }
    // لو عندك Label اسمه lblCartTotal
     lblCartTotal.setText(String.valueOf(total));
}

private void hideColumn(String name){
    var m = (javax.swing.table.DefaultTableModel) tblCart.getModel();
    int idx = m.findColumn(name);
    if (idx >= 0) {
        var col = tblCart.getColumnModel().getColumn(idx);
        col.setMinWidth(0); col.setMaxWidth(0); col.setPreferredWidth(0);
    }
}

private void reloadCart() {
    String sql = """
        SELECT cart_id, added_at, qty, book_id, book_title, isbn13, 
               book_price, book_status, author_name, stock_qty
        FROM public.v_cart_items
        WHERE customer_email = ?::citext
        ORDER BY added_at DESC, cart_id DESC
    """;
    try (var c = DB.getConnection(); var ps = c.prepareStatement(sql)) {
        ps.setString(1, AppSession.getEmail());
        try (var rs = ps.executeQuery()) {
            var m = (javax.swing.table.DefaultTableModel) tblCart.getModel();
            m.setRowCount(0);
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getLong("cart_id"),
                    rs.getTimestamp("added_at"),
                    rs.getInt("qty"),
                    rs.getLong("book_id"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getInt("book_price"),
                    rs.getString("book_status"),
                    rs.getString("author_name"),
                    rs.getInt("stock_qty")
                });
            }
        }
        updateCartTotals(); // <<< مهم جداً
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Load cart failed: " + ex.getMessage(),
                                      "DB Error", JOptionPane.ERROR_MESSAGE);
    }
}

//********************************************
public static void checkoutOne(Connection con, long customerId, long bookId, int qty, String addr) throws SQLException {
    // خصم مخزون بالكمية المطلوبة
    String decSql = """
        UPDATE book
        SET stock_qty = stock_qty - ?
        WHERE book_id = ? AND stock_qty >= ?
    """;
    try (PreparedStatement ps = con.prepareStatement(decSql)) {
        ps.setInt(1, qty);
        ps.setLong(2, bookId);
        ps.setInt(3, qty);
        int updated = ps.executeUpdate();
        if (updated == 0) throw new SQLException("Out of stock for book_id=" + bookId);
    }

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
}
public static void checkoutCart(long customerId, String addr) throws SQLException {
    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try {
            // اسحب كل عناصر الكارت (book_id, qty)
            String q = "SELECT book_id, qty FROM cart_item WHERE customer_id = ? ORDER BY added_at";
            List<long[]> items = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(q)) {
                ps.setLong(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) items.add(new long[]{ rs.getLong("book_id"), rs.getInt("qty") });
                }
            }
            if (items.isEmpty()) throw new SQLException("Cart is empty");

            // نفّذ شراء عنصر عنصر
            for (long[] it : items) {
                long bookId = it[0];
                int qty      = (int) it[1];
                checkoutOne(con, customerId, bookId, qty, addr);
            }

            // فضّي الكارت
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM cart_item WHERE customer_id = ?")) {
                ps.setLong(1, customerId);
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











    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        back = new javax.swing.JButton();
        lblCartTotal = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(835, 587));
        setSize(new java.awt.Dimension(646, 429));

        tblCart.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "cart_id", "added_at", "qty", "book_id", "book_title", "isbn13", "book_price", "book_status", "author_name", "stock_qty"
            }
        ));
        tblCart.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblCart);

        jButton1.setText("+");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("−");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Remove");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Checkout All");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setText("Checkout");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setText("show all");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        back.setText("back");
        back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 835, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblCartTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(back))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton6)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4)
                    .addComponent(jButton5)
                    .addComponent(jButton6))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 471, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(back, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCartTotal, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
int row = tblCart.getSelectedRow();
    if (row == -1) return;
    long cartId = (long) tblCart.getValueAt(row, 0);
    int qty = (int) tblCart.getValueAt(row, 2) + 1;
    try {
        CartDAO.updateQty(cartId, qty);
        jButton6ActionPerformed(null);
    } catch (SQLException ex) { ex.printStackTrace(); }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
int row = tblCart.getSelectedRow();
    if (row == -1) return;
    long cartId = (long) tblCart.getValueAt(row, 0);
    int qty = (int) tblCart.getValueAt(row, 2) - 1;
    if (qty <= 0) return;
    try {
        CartDAO.updateQty(cartId, qty);
        jButton6ActionPerformed(null);
    } catch (SQLException ex) { ex.printStackTrace(); }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
int viewRow = tblCart.getSelectedRow();
    if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Select a cart item first."); return; }

    int row = tblCart.convertRowIndexToModel(viewRow);
    long cartId = ((Number) tblCart.getModel().getValueAt(row, 0)).longValue(); // col cart_id

    try {
        CartDAO.remove(cartId);
        JOptionPane.showMessageDialog(this, "Removed ❌");
        jButton6ActionPerformed(null); // refresh
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
    String addr = JOptionPane.showInputDialog(this, "Enter your address:");
    if (addr == null || addr.isBlank()) return;

    try {
        checkoutCart(currentUser.getUserId(), addr); // استدعاء الدالة الموجودة عندك
        JOptionPane.showMessageDialog(this, "All orders placed successfully!");
        reloadCart();        // تحديث البيانات
        updateCartTotals();  // تحديث الإجمالي
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            ex.getMessage(),
            "Checkout failed",
            JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
int row = tblCart.getSelectedRow();
    if (row == -1) return;

    long bookId = (long) tblCart.getValueAt(row, 3);
    int qty     = (int)  tblCart.getValueAt(row, 2);

    String addr = JOptionPane.showInputDialog(this, "Enter your address:");
    if (addr == null || addr.isBlank()) return;

    try (Connection con = DB.getConnection()) {
        con.setAutoCommit(false);
        try {
            checkoutOne(con, currentUser.getUserId(), bookId, qty, addr);
            // بعد ما ينجح الشراء، إحذف العنصر من الكارت
            CartDAO.remove((long) tblCart.getValueAt(row, 0));
            con.commit();
            JOptionPane.showMessageDialog(this, "Order placed!");
            reloadCart();
            updateCartTotals();
        } catch (SQLException ex) {
            con.rollback();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Checkout failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            con.setAutoCommit(true);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backActionPerformed
this.dispose();                // سكّر واجهة الكتب
    parentFrame.setVisible(true);      // TODO add your handling code here:
    }//GEN-LAST:event_backActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
    try {
        List<Object[]> rows = CartDAO.findByCustomer(currentUser.getUserId());

        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        model.setRowCount(0);

        for (Object[] row : rows) {
            model.addRow(row);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    }//GEN-LAST:event_jButton6ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new mycart().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton back;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCartTotal;
    private javax.swing.JTable tblCart;
    // End of variables declaration//GEN-END:variables
}
