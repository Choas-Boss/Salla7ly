// api/TokenStore.java
package com.salla7ly.gui.api;

public class TokenStore {
    private static String token;
    public static void set(String t) { token = t; }
    public static String get() { return token; }
    public static void clear() { token = null; }
}