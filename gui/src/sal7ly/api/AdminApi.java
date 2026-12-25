package sal7ly.api;

import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import sal7ly.model.Models.*;

public class AdminApi
{
    private final ApiClient c;

    public AdminApi(ApiClient c)
    {
        this.c = c;
    }

    public PagedResult<DocumentQueueItem> queue(int page)
    {
        return c.request("GET", "/api/admin/verification/queue?page=" + page + "&pageSize=20", null,
                new TypeToken<PagedResult<DocumentQueueItem>>() {}.getType());
    }

    public Path downloadDocument(long id)
    {
        return c.download("/api/admin/verification/documents/" + id + "/file");
    }

    public VerificationDocument review(long docId, boolean approve, String reason)
    {
        return c.request("POST", "/api/admin/verification/documents/" + docId + "/review",
                new ReviewBody(approve, reason), VerificationDocument.class);
    }

    public TechnicianProfile technician(long id)
    {
        return c.request("GET", "/api/admin/verification/technicians/" + id, null, TechnicianProfile.class);
    }

    public TechnicianProfile setVerification(long id, String status, String reason)
    {
        return c.request("PUT", "/api/admin/verification/technicians/" + id + "/status",
                new StatusBody(status, reason), TechnicianProfile.class);
    }

    public PagedResult<AdminUser> users(String role, String status, int page)
    {
        String q = "?page=" + page + "&pageSize=20"
                + (role != null ? "&role=" + role : "") + (status != null ? "&status=" + status : "");

        return c.request("GET", "/api/admin/users" + q, null,
                new TypeToken<PagedResult<AdminUser>>() {}.getType());
    }

    public void setAccountStatus(long userId, String status)
    {
        c.request("PUT", "/api/admin/users/" + userId + "/status", new StatusBody(status, null), Void.class);
    }
}