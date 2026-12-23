package sal7ly.api;

public class Session {
    public final String token, role, fullName;   // role: Client / Technician / Admin
    public Session(String token, String role, String fullName) {
        this.token = token; this.role = role; this.fullName = fullName;
    }
}
