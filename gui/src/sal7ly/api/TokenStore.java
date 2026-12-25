package sal7ly.api;

public final class TokenStore {
    private static String token;
    private TokenStore() {}
    public static void set(String t) { token = t; }
    public static String get() { return token; }
    public static void clear() { token = null; }
}
