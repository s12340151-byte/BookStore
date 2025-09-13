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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author AB
 */
public class myordersCustomer extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(myordersCustomer.class.getName());
 private UserAccount user;
        private  UserAccount currentUser;
 private userAfterLogin parentFrame;

public myordersCustomer(UserAccount user, userAfterLogin parentFrame) {
    initComponents();
    this.currentUser = user;
    this.parentFrame = parentFrame;
}
    /**
     * Creates new form myordersCustomer
     */
    public myordersCustomer() {
        
        this(AppSession.getUser());
        this.currentUser = AppSession.getUser();
        
        setTitle("MY ORDERS");
        setLocationRelativeTo(null);
        setResizable(false); 
         enableSearch();       // تفعيل البحث في txtSearch
    reloadOrders(null);
    }
    
public myordersCustomer(UserAccount user) {
    this.user = user;    
    this.currentUser = user;// استلم من اللوجين
    // خزن اليوزر
    initComponents(); 
        }




private String currentFilter = null; // null=all, "PENDING" or "PAID"

private void reloadOrders(String status) {
    currentFilter = status; // خزّن الفلتر الحالي
    String sql = """
    SELECT o.id_order, o.created_at AS order_date, o.order_status, o.customer_addr,
           b.book_id, b.book_title, b.isbn13, b.book_price
    FROM public.order_simple_fk o
    JOIN public.book b ON b.book_id = o.book_id
    WHERE o.customer_id = (SELECT user_id FROM public.user_account WHERE email = ?)
    """ + (status == null ? "" : " AND o.order_status = ? ") + """
    ORDER BY o.created_at DESC, o.id_order DESC
""";

    try (Connection c = DB.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setString(1, AppSession.getEmail());
        if (status != null)         ps.setObject(2, status.toUpperCase(), java.sql.Types.OTHER);


        try (ResultSet rs = ps.executeQuery()) {
            var m = (javax.swing.table.DefaultTableModel) tblOrders.getModel();
            m.setRowCount(0);
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getLong("id_order"),
                    rs.getTimestamp("order_date").toString(),
                    rs.getString("order_status"),
                    rs.getString("customer_addr"),
                    rs.getLong("book_id"),
                    rs.getString("book_title"),
                    rs.getString("isbn13"),
                    rs.getInt("book_price")
                });
            }
        }
    } catch (Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "تحميل الطلبات فشل: " + ex.getMessage(),
                "DB Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}

private javax.swing.table.TableRowSorter sorter;

private void enableSearch() {
    sorter = new javax.swing.table.TableRowSorter(tblOrders.getModel());
    tblOrders.setRowSorter(sorter);
    txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        private void filter() {
            String q = txtSearch.getText().trim();
            sorter.setRowFilter(q.isEmpty() ? null :
                javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q),
                    tblOrders.getColumnModel().getColumnIndex("book_title"))); // بحث بالعنوان
        }
        public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
    });
}
//*******************************************
private void fillOrdersTable(List<Object[]> rows) {
    DefaultTableModel m = new DefaultTableModel();
    m.setColumnIdentifiers(new Object[]{
        "id_order", "order_date", "order_status",
        "customer_addr", "book_id", "book_title",
        "isbn13", "book_price"
    });
    for (Object[] r : rows) m.addRow(r);
    tblOrders.setModel(m);
    tblOrders.setAutoCreateRowSorter(true);
    updateTotalFromModel(); // احسب الإجمالي فورًا
}

private void updateTotalFromModel() {
    BigDecimal total = BigDecimal.ZERO;
    for (int i = 0; i < tblOrders.getRowCount(); i++) {
        String status = tblOrders.getValueAt(i, 2).toString();
        if (!"PENDING".equalsIgnoreCase(status)) continue; // فقط PENDING
        Object val = tblOrders.getValueAt(i, 7); // book_price
        if (val instanceof BigDecimal bd) total = total.add(bd);
        else if (val != null) total = total.add(new BigDecimal(val.toString()));
    }
    txtTotal.setText(total.toString());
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
        tblOrders = new javax.swing.JTable();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        Refresh = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        txtTotal = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "id_order", "order_date", "order_status", "customer_addr", "book_id", "book_title", "isbn13", "book_price"
            }
        ));
        tblOrders.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblOrders);

        jButton2.setText("cancel");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("back");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        Refresh.setText("Refresh");
        Refresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RefreshActionPerformed(evt);
            }
        });

        txtSearch.setText("MY ADDRESS");
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });

        jLabel1.setText("Total price :");

        jButton4.setText("show all");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(136, 136, 136)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(Refresh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton3)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 834, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Refresh)
                            .addComponent(jButton4)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(26, 26, 26)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 437, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jButton3))
                .addGap(24, 24, 24))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
int row = tblOrders.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select an order first.");
        return;
    }

    long orderId = Long.parseLong(tblOrders.getValueAt(row, 0).toString());
    String status = tblOrders.getValueAt(row, 2).toString();

    if (!"PENDING".equals(status)) {
        JOptionPane.showMessageDialog(this, "Only PENDING orders can be canceled.");
        return;
    }

    int ok = JOptionPane.showConfirmDialog(this,
            "Cancel order #" + orderId + " ?", "Confirm",
            JOptionPane.YES_NO_OPTION);
    if (ok != JOptionPane.YES_OPTION) return;

    try {
        boolean done = OrdersDAO.cancelPending(currentUser.getUserId(), orderId);
        if (!done) {
            JOptionPane.showMessageDialog(this, "Order not cancelable (not yours or not PENDING).");
            return;
        }
        JOptionPane.showMessageDialog(this, "Order canceled.");
        jButton4ActionPerformed(null); // reload + total recalc
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
this.dispose();                // سكّر واجهة الكتب
    parentFrame.setVisible(true);      // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void RefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RefreshActionPerformed
    jButton4ActionPerformed(null);
        // TODO add your handling code here:
    }//GEN-LAST:event_RefreshActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        try {
            fillOrdersTable(OrdersDAO.findByCustomer(currentUser.getUserId()));
            updateTotalFromModel(); // عشان يتحدث الإجمالي بعد العرض
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error while loading orders: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jButton4ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new myordersCustomer().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Refresh;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
