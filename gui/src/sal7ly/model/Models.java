package sal7ly.model;

import java.util.List;

/**
 * Java DTOs that mirror the Fix It for Me API Swagger schemas.
 * Property names intentionally match the JSON names returned by the API.
 */
public final class Models {

    private Models() {
    }

    // ---------------- Authentication ----------------

    public record UserInfo(long id, String fullName, String phone, String role) {
    }

    public record AuthResponse(String accessToken, String refreshToken, String expiresAt, UserInfo user) {
    }

    public record LoginRequest(String phone, String password) {
    }

    public record RegisterRequest(String fullName, String phone, String email, String password, String role) {
    }

    public record VerifyOtpRequest(String phone, String code, String purpose) {
    }

    public record ResendOtpRequest(String phone, String purpose) {
    }

    public record RefreshRequest(String refreshToken) {
    }

    public record ResetPasswordRequest(String phone, String code, String newPassword) {
    }

    // ---------------- Generic paging ----------------

    public record PagedResult<T>(List<T> items, int total, int page, int pageSize) {
    }

    // ---------------- Admin ----------------

    public record DocumentQueueItem(long id, long technicianId, String technicianName,
                                    String docType, Long categoryId, String status, String submittedAt) {
    }

    public record VerificationDocument(long id, String docType, Long categoryId, String status,
                                       String rejectionReason, String submittedAt, String reviewedAt) {
    }

    public record AdminUser(long id, String fullName, String phone, String role, String status, String createdAt) {
    }

    public record ReviewBody(boolean approve, String rejectionReason) {
    }

    public record StatusBody(String status, String reason) {
    }

    // ---------------- Catalog ----------------

    public record CityDto(long id, String nameEn, String nameAr, Double latitude, Double longitude) {
        @Override
        public String toString() {
            if (nameAr != null && !nameAr.isBlank()) return nameAr;
            if (nameEn != null && !nameEn.isBlank()) return nameEn;
            return "مدينة " + id;
        }
    }

    public record CategoryDto(long id, String slug, String nameEn, String nameAr, boolean requiresLicense) {
        @Override
        public String toString() {
            if (nameAr != null && !nameAr.isBlank()) return nameAr;
            if (nameEn != null && !nameEn.isBlank()) return nameEn;
            return "قسم " + id;
        }
    }

    public record ServiceDto(int id, long categoryId, String name, String description, Double startingPrice) {
    }

    // ---------------- Client requests ----------------

    public record RequestAddressDto(String street, String building, String floor, String notes,
                                    Double latitude, Double longitude) {
    }

    public record CreateRepairRequestDto(long cityId, long categoryId, String description,
                                         boolean isEmergency, Integer hazardTypeId, RequestAddressDto address) {
    }

    public record RepairRequestSummaryDto(long id, String status, long cityId, String cityNameEn,
                                          String cityNameAr, long categoryId, String categoryNameEn,
                                          String categoryNameAr, String description, boolean isEmergency,
                                          String createdAt) {
    }

    public record StatusHistoryDto(String fromStatus, String toStatus, String reason, String changedAt) {
    }

    public record RepairRequestDetailsDto(long id, String status, long cityId, long categoryId,
                                          String description, boolean isEmergency, Long hazardTypeId,
                                          RequestAddressDto address, List<StatusHistoryDto> statusHistory,
                                          String createdAt) {
    }

    public record CancelRequestDto(String reason) {
    }

    // ---------------- Emergency ----------------

    public record CreateEmergencyRequest(long categoryId, String description,
                                         double latitude, double longitude, String address) {
    }

    public record EmergencyRequestDto(int id, long categoryId, String description,
                                      String address, String status, String createdAt) {
    }

    public record EmergencyServiceDto(int id, long categoryId, String name,
                                      double emergencyFee, int estimatedArrivalMinutes) {
    }

    // ---------------- Reviews ----------------

    public record CreateReviewRequest(long requestId, int rating, String comment) {
    }

    public record ReviewDto(long id, long requestId, int rating, String comment, String createdAt) {
    }

    // ---------------- Technician ----------------

    public record TechnicianProfile(long userId,
                                    String fullName,
                                    String bio,
                                    Integer yearsExperience,
                                    String verificationStatus,
                                    String statusReason,
                                    boolean acceptsEmergencies,
                                    List<Long> categoryIds,
                                    List<Long> cityIds,
                                    Double coverageLatitude,
                                    Double coverageLongitude,
                                    Integer coverageRadiusKm) {

        /**
         * Backward-compatible constructor for older screens and SelfTest calls
         * that predate the coverage map fields.
         */
        public TechnicianProfile(long userId,
                                 String fullName,
                                 String bio,
                                 Integer yearsExperience,
                                 String verificationStatus,
                                 String statusReason,
                                 boolean acceptsEmergencies,
                                 List<Long> categoryIds,
                                 List<Long> cityIds) {
            this(userId, fullName, bio, yearsExperience, verificationStatus, statusReason,
                    acceptsEmergencies, categoryIds, cityIds, null, null, null);
        }
    }

    public record UpdateTechnicianProfileDto(String bio, Integer yearsExperience, boolean acceptsEmergencies) {
    }

    /**
     * Mirrors Contracts.Technicians.UpdateCoverageDto. The two-argument
     * constructor is retained for existing calls that only update category/city
     * selections; the API preserves the previously saved map data in that case.
     */
    public record UpdateCoverageDto(List<Long> categoryIds,
                                    List<Long> cityIds,
                                    Double coverageLatitude,
                                    Double coverageLongitude,
                                    Integer coverageRadiusKm) {
        public UpdateCoverageDto(List<Long> categoryIds, List<Long> cityIds) {
            this(categoryIds, cityIds, null, null, null);
        }
    }

    public record OpenRequestFeedItemDto(long id, String title, long cityId,
                                         String cityNameEn, long categoryId, String categoryNameEn,
                                         String description, boolean isEmergency, String createdAt) {
    }

    // ---------------- Jobs and parts ----------------

    public record JobStatusHistoryItemDto(String fromStatus, String toStatus, String changedAt) {
    }

    public record JobDto(long requestId, String title, String status, Long technicianId,
                         String technicianName, Double acceptedPrice, List<JobStatusHistoryItemDto> history) {
    }

    public record JobCostSummaryDto(long requestId, double offerPrice, double approvedPartsTotal,
                                    double pendingPartsTotal, double totalCost) {
    }

    public record AssignedJobAddressDto(long requestId, String street, String details,
                                        Double latitude, Double longitude) {
    }

    public record JobPartDto(long id, long requestId, String name, double unitPrice, int quantity,
                             double lineTotal, String status, String createdAt, String decidedAt) {
    }

    public record ProposePartRequest(String name, double unitPrice, int quantity) {
    }

    public record DecidePartRequest(boolean approve) {
    }
}
