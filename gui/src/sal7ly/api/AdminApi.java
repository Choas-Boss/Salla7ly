package sal7ly.api;

import java.nio.file.Path;
import sal7ly.model.Models.*;

/** Thin adapter used by the existing Admin screens. */
public class AdminApi {
    private final ApiClient client;

    public AdminApi(ApiClient client) {
        this.client = client;
    }

    public PagedResult<DocumentQueueItem> queue(int page) {
        return client.getAdminVerificationQueue(page, 20);
    }

    public Path downloadDocument(long id) {
        return client.downloadAdminVerificationDocument(id);
    }

    public VerificationDocument review(long documentId, boolean approve, String reason) {
        return client.reviewAdminDocument(documentId, approve, reason);
    }

    public TechnicianProfile technician(long id) {
        return client.getAdminTechnician(id);
    }

    public TechnicianProfile setVerification(long id, String status, String reason) {
        return client.setAdminTechnicianVerificationStatus(id, status, reason);
    }

    public PagedResult<AdminUser> users(String role, String status, int page) {
        return client.getAdminUsers(role, status, page, 20);
    }

    public void setAccountStatus(long userId, String status) {
        client.setAdminUserStatus(userId, status, null);
    }
}
