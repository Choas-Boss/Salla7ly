package sal7ly.model;

import java.util.List;

public final class Models {
    private Models() {}

    public record UserInfo(long id, String fullName, String phone, String role) {}

    public record AuthResponse(String accessToken, String refreshToken, String expiresAt, UserInfo user) {}

    public record DocumentQueueItem(long id, long technicianId, String technicianName, String docType,
                                    Long categoryId, String status, String submittedAt) {}

    public record VerificationDocument(long id, String docType, Long categoryId, String status,
                                    String rejectionReason, String submittedAt, String reviewedAt) {}

    public record TechnicianProfile(long userId, String fullName, String bio, Short yearsExperience,
                                    String verificationStatus, String statusReason, boolean acceptsEmergencies,
                                    List<Long> categoryIds, List<Long> cityIds) {}

    public record AdminUser(long id, String fullName, String phone, String role, String status, String createdAt) {}

    public record CategoryDto(long id, String slug, String nameEn, String nameAr,
                          boolean requiresLicense) {}

    public record PagedResult<T>(List<T> items, int total, int page, int pageSize) {}

    public record ReviewBody(boolean approve, String rejectionReason) {}

    public record StatusBody(String status, String reason) {}

    public record AccountDto(String fullName, String phone, boolean phoneVerified, String email,
                             String status, String lastCity, int requestCount, List<String> items) {}

}