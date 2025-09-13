/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bookstore.app;
import com.mycompany.bookstore.model.UserAccount;
/**
 *
 * @author AB
 */

public final class AppSession {
    private static UserAccount currentUser;
    private AppSession() {}

    public static void set(UserAccount user) { currentUser = user; }
    public static UserAccount get() { return currentUser; }
    public static boolean isLoggedIn() { return currentUser != null; }
    public static void clear() { currentUser = null; }

    // ====== Aliases للتوافق مع الشيفرات القديمة ======
    public static void setCurrentUser(UserAccount user) { set(user); }
    public static UserAccount getCurrentUser() { return get(); }
    public static UserAccount getUser() { return get(); }
    public static String getEmail() { return currentUser != null ? currentUser.getEmail() : null; }
}