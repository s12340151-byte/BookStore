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
// Session.java
public final class Session {
    private static UserAccount currentUser;

    public static void setCurrentUser(UserAccount u) { currentUser = u; }
    public static UserAccount getCurrentUser()       { return currentUser; }

    // اختصارات مفيدة
    public static UserAccount getUser()     { return currentUser; }   // للتوافق مع كودك الحالي
    public static long getUserId()          { return currentUser != null ? currentUser.userId : 0L; }
    public static String getEmail()         { return currentUser != null ? currentUser.email : null; }

    private Session() {}
}

