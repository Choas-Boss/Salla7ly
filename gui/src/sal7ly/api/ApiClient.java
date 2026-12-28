
package sal7ly.api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import sal7ly.model.Models.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * HTTP client for the endpoints currently exposed by the Fix It for Me API.
 */
public class ApiClient {

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);

    private final HttpClient http;
    private final Gson gson;
    private final String baseUrl;

    private volatile String accessToken;
    private volatile String refreshToken;

    public ApiClient(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("API base URL cannot be empty.");
        }

        this.baseUrl = baseUrl.replaceAll("/+$", "");

        this.http = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();

        this.gson = new Gson();

        // Restore the access token used by the existing application.
        this.accessToken = TokenStore.get();
    }

    // ============================================================
    // Session / tokens
    // ============================================================

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setTokens(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;

        if (accessToken == null || accessToken.isBlank()) {
            TokenStore.clear();
        } else {
            TokenStore.set(accessToken);
        }
    }

    public void clearSession() {
        accessToken = null;
        refreshToken = null;
        TokenStore.clear();
    }

    private void saveAuth(AuthResponse response) {
        if (response == null
                || response.accessToken() == null
                || response.accessToken().isBlank()) {

            throw new ApiException(
                    "The API returned an invalid authentication response.",
                    0
            );
        }

        setTokens(response.accessToken(), response.refreshToken());
    }

    // ============================================================
    // Authentication
    // ============================================================

    public AuthResponse login(String phone, String password) {
        return login(new LoginRequest(phone, password));
    }

    public AuthResponse login(LoginRequest body) {
        AuthResponse response = publicRequest(
                "POST",
                "/api/auth/login",
                body,
                AuthResponse.class
        );

        saveAuth(response);
        return response;
    }

    /**
     * Registration starts the registration/OTP flow.
     * Swagger defines no response body.
     */
    public void register(RegisterRequest body) {
        publicRequest("POST", "/api/auth/register", body, Void.class);
    }

    public AuthResponse verifyOtp(VerifyOtpRequest body) {
        AuthResponse response = publicRequest(
                "POST",
                "/api/auth/verify-otp",
                body,
                AuthResponse.class
        );

        saveAuth(response);
        return response;
    }

    public void resendOtp(ResendOtpRequest body) {
        publicRequest("POST", "/api/auth/resend-otp", body, Void.class);
    }

    public void resetPassword(ResetPasswordRequest body) {
        publicRequest("POST", "/api/auth/reset-password", body, Void.class);
    }

    public AuthResponse refresh() {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ApiException(
                    "There is no refresh token. Please log in again.",
                    401
            );
        }

        AuthResponse response = publicRequest(
                "POST",
                "/api/auth/refresh",
                new RefreshRequest(refreshToken),
                AuthResponse.class
        );

        saveAuth(response);
        return response;
    }

    // ============================================================
    // Generic request methods
    // ============================================================

    /**
     * Sends an authenticated request.
     * Kept for compatibility with AdminApi.
     */
    public <T> T request(
            String method,
            String path,
            Object body,
            Type responseType
    ) {
        return request(method, path, body, responseType, true);
    }

    /**
     * Sends a request without adding the Bearer token.
     * Used by login/register/OTP/refresh endpoints.
     */
    public <T> T publicRequest(
            String method,
            String path,
            Object body,
            Type responseType
    ) {
        return request(method, path, body, responseType, false);
    }

    public <T> T request(
            String method,
            String path,
            Object body,
            Type responseType,
            boolean authenticated
    ) {
        HttpResponse<String> response = executeJson(
                method,
                path,
                body,
                authenticated
        );

        return parse(response, responseType);
    }

    private HttpResponse<String> executeJson(
            String method,
            String path,
            Object body,
            boolean authenticated
    ) {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(
                gson.toJson(body),
                StandardCharsets.UTF_8
        );

        String contentType = body == null
                ? null
                : "application/json; charset=UTF-8";

        return execute(
                method,
                path,
                publisher,
                contentType,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8),
                authenticated
        );
    }

    private <T> HttpResponse<T> execute(
            String method,
            String path,
            HttpRequest.BodyPublisher body,
            String contentType,
            HttpResponse.BodyHandler<T> responseHandler,
            boolean authenticated
    ) {
        try {
            HttpResponse<T> response = http.send(
                    build(method, path, body, contentType, authenticated),
                    responseHandler
            );

            if (authenticated
                    && response.statusCode() == 401
                    && refreshToken != null
                    && tryRefresh()) {

                response = http.send(
                        build(method, path, body, contentType, true),
                        responseHandler
                );
            }

            return response;

        } catch (IOException ex) {
            throw new ApiException(
                    "Cannot reach server: " + ex.getMessage(),
                    0
            );

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request interrupted.", 0);
        }
    }

    private HttpRequest build(
            String method,
            String path,
            HttpRequest.BodyPublisher body,
            String contentType,
            boolean authenticated
    ) {
        String normalizedPath = path.startsWith("/")
                ? path
                : "/" + path;

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + normalizedPath))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json");

        if (authenticated
                && accessToken != null
                && !accessToken.isBlank()) {

            builder.header(
                    "Authorization",
                    "Bearer " + accessToken
            );
        }

        if (contentType != null && !contentType.isBlank()) {
            builder.header("Content-Type", contentType);
        }

        builder.method(
                method,
                body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : body
        );

        return builder.build();
    }

    private synchronized boolean tryRefresh() {
        if (refreshToken == null || refreshToken.isBlank()) {
            return false;
        }

        try {
            HttpResponse<String> response = executeJson(
                    "POST",
                    "/api/auth/refresh",
                    new RefreshRequest(refreshToken),
                    false
            );

            if (response.statusCode() >= 400
                    || response.body() == null
                    || response.body().isBlank()) {

                clearSession();
                return false;
            }

            AuthResponse auth = gson.fromJson(
                    response.body(),
                    AuthResponse.class
            );

            if (auth == null
                    || auth.accessToken() == null
                    || auth.accessToken().isBlank()) {

                clearSession();
                return false;
            }

            saveAuth(auth);
            return true;

        } catch (RuntimeException ex) {
            clearSession();
            return false;
        }
    }

    // ============================================================
    // File download / upload
    // ============================================================

    public Path download(String path) {
        HttpResponse<byte[]> response = execute(
                "GET",
                path,
                HttpRequest.BodyPublishers.noBody(),
                null,
                HttpResponse.BodyHandlers.ofByteArray(),
                true
        );

        if (response.statusCode() >= 400) {
            String body = new String(
                    response.body(),
                    StandardCharsets.UTF_8
            );

            throw new ApiException(
                    errorMessage(response.statusCode(), body),
                    response.statusCode()
            );
        }

        String contentType = response.headers()
                .firstValue("Content-Type")
                .orElse("")
                .toLowerCase();

        String extension;

        if (contentType.contains("pdf")) {
            extension = ".pdf";
        } else if (contentType.contains("png")) {
            extension = ".png";
        } else if (contentType.contains("jpeg")
                || contentType.contains("jpg")) {
            extension = ".jpg";
        } else if (contentType.contains("webp")) {
            extension = ".webp";
        } else {
            extension = ".bin";
        }

        try {
            Path file = Files.createTempFile(
                    "fixit-document-",
                    extension
            );

            Files.write(file, response.body());
            file.toFile().deleteOnExit();

            return file;

        } catch (IOException ex) {
            throw new ApiException(
                    "Cannot save downloaded file: " + ex.getMessage(),
                    0
            );
        }
    }

    /**
     * Swagger specifies multipart/form-data with fields:
     * DocumentType (required), CategoryId (optional), File (required).
     */
    public VerificationDocument uploadTechnicianDocument(
            String documentType,
            Long categoryId,
            Path file
    ) {
        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException(
                    "DocumentType is required."
            );
        }

        if (file == null || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException(
                    "Please select a valid document file."
            );
        }

        String boundary = "----FixItBoundary" + UUID.randomUUID();

        try {
            String fileName = file.getFileName()
                    .toString()
                    .replace("\"", "");

            String mimeType = Files.probeContentType(file);

            if (mimeType == null || mimeType.isBlank()) {
                mimeType = "application/octet-stream";
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();

            writeUtf8(output, "--" + boundary + "\r\n");
            writeUtf8(
                    output,
                    "Content-Disposition: form-data; name=\"DocumentType\"\r\n\r\n"
            );
            writeUtf8(output, documentType + "\r\n");

            if (categoryId != null) {
                writeUtf8(output, "--" + boundary + "\r\n");
                writeUtf8(
                        output,
                        "Content-Disposition: form-data; name=\"CategoryId\"\r\n\r\n"
                );
                writeUtf8(output, categoryId + "\r\n");
            }

            writeUtf8(output, "--" + boundary + "\r\n");
            writeUtf8(
                    output,
                    "Content-Disposition: form-data; name=\"File\"; filename=\""
                            + fileName + "\"\r\n"
            );
            writeUtf8(output, "Content-Type: " + mimeType + "\r\n\r\n");

            output.write(Files.readAllBytes(file));

            writeUtf8(output, "\r\n--" + boundary + "--\r\n");

            HttpResponse<String> response = execute(
                    "POST",
                    "/api/technician/documents",
                    HttpRequest.BodyPublishers.ofByteArray(
                            output.toByteArray()
                    ),
                    "multipart/form-data; boundary=" + boundary,
                    HttpResponse.BodyHandlers.ofString(
                            StandardCharsets.UTF_8
                    ),
                    true
            );

            return parse(response, VerificationDocument.class);

        } catch (IOException ex) {
            throw new ApiException(
                    "Cannot read selected document: " + ex.getMessage(),
                    0
            );
        }
    }

    private static void writeUtf8(
            ByteArrayOutputStream output,
            String value
    ) throws IOException {
        output.write(value.getBytes(StandardCharsets.UTF_8));
    }

    // ============================================================
    // Catalog
    // ============================================================

    public List<CityDto> getCities() {
        return request(
                "GET",
                "/api/cities",
                null,
                listType(CityDto.class)
        );
    }

    public List<CategoryDto> getCategories() {
        return request(
                "GET",
                "/api/catalog/categories",
                null,
                listType(CategoryDto.class)
        );
    }

    public List<ServiceDto> getServices(long categoryId) {
        return request(
                "GET",
                "/api/catalog/categories/" + categoryId + "/services",
                null,
                listType(ServiceDto.class)
        );
    }

    public ServiceDto getService(int serviceId) {
        return request(
                "GET",
                "/api/catalog/services/" + serviceId,
                null,
                ServiceDto.class
        );
    }

    // ============================================================
    // Client requests
    // ============================================================

    public RepairRequestDetailsDto createRepairRequest(
            CreateRepairRequestDto body
    ) {
        return request(
                "POST",
                "/api/client/requests",
                body,
                RepairRequestDetailsDto.class
        );
    }

    public PagedResult<RepairRequestSummaryDto> getClientRequests(
            int page,
            int pageSize
    ) {
        String path = withQuery(
                "/api/client/requests",
                Map.of(
                        "Page", page,
                        "PageSize", pageSize
                )
        );

        return request(
                "GET",
                path,
                null,
                pageType(RepairRequestSummaryDto.class)
        );
    }

    public RepairRequestDetailsDto getClientRequest(long requestId) {
        return request(
                "GET",
                "/api/client/requests/" + requestId,
                null,
                RepairRequestDetailsDto.class
        );
    }

    public void cancelClientRequest(
            long requestId,
            String reason
    ) {
        request(
                "POST",
                "/api/client/requests/" + requestId + "/cancel",
                new CancelRequestDto(reason),
                Void.class
        );
    }

    // ============================================================
    // Emergency
    // ============================================================

    public EmergencyRequestDto createEmergency(
            CreateEmergencyRequest body
    ) {
        return request(
                "POST",
                "/api/emergency",
                body,
                EmergencyRequestDto.class
        );
    }

    public EmergencyRequestDto getEmergency(int emergencyId) {
        return request(
                "GET",
                "/api/emergency/" + emergencyId,
                null,
                EmergencyRequestDto.class
        );
    }

    public List<EmergencyServiceDto> getEmergencyServices() {
        return request(
                "GET",
                "/api/emergency/services",
                null,
                listType(EmergencyServiceDto.class)
        );
    }

    // ============================================================
    // Reviews
    // ============================================================

    public ReviewDto createReview(CreateReviewRequest body) {
        return request(
                "POST",
                "/api/reviews",
                body,
                ReviewDto.class
        );
    }

    public PagedResult<ReviewDto> getTechnicianReviews(
            long technicianId,
            int page,
            int pageSize
    ) {
        String path = withQuery(
                "/api/technicians/" + technicianId + "/reviews",
                Map.of(
                        "Page", page,
                        "PageSize", pageSize
                )
        );

        return request(
                "GET",
                path,
                null,
                pageType(ReviewDto.class)
        );
    }

    // ============================================================
    // Technician profile / coverage / feed / documents
    // ============================================================

    public TechnicianProfile getTechnicianProfile() {
        return request(
                "GET",
                "/api/technician/profile",
                null,
                TechnicianProfile.class
        );
    }

    public TechnicianProfile updateTechnicianProfile(
            UpdateTechnicianProfileDto body
    ) {
        return request(
                "PUT",
                "/api/technician/profile",
                body,
                TechnicianProfile.class
        );
    }

    public TechnicianProfile updateTechnicianCoverage(
            UpdateCoverageDto body
    ) {
        return request(
                "PUT",
                "/api/technician/coverage",
                body,
                TechnicianProfile.class
        );
    }

    public PagedResult<OpenRequestFeedItemDto> getTechnicianFeed(
            Long cityId,
            Long categoryId,
            Boolean emergencyOnly,
            int page,
            int pageSize
    ) {
        Map<String, Object> query = new LinkedHashMap<>();

        if (cityId != null) {
            query.put("CityId", cityId);
        }

        if (categoryId != null) {
            query.put("CategoryId", categoryId);
        }

        if (emergencyOnly != null) {
            query.put("EmergencyOnly", emergencyOnly);
        }

        query.put("Page", page);
        query.put("PageSize", pageSize);

        return request(
                "GET",
                withQuery("/api/technician/feed", query),
                null,
                pageType(OpenRequestFeedItemDto.class)
        );
    }

    public List<VerificationDocument> getTechnicianDocuments() {
        return request(
                "GET",
                "/api/technician/documents",
                null,
                listType(VerificationDocument.class)
        );
    }

    // ============================================================
    // Jobs / job parts
    // ============================================================

    public JobDto getJob(long requestId) {
        return request(
                "GET",
                "/api/jobs/" + requestId,
                null,
                JobDto.class
        );
    }

    public JobDto startJob(long requestId) {
        return request(
                "POST",
                "/api/jobs/" + requestId + "/start",
                null,
                JobDto.class
        );
    }

    public JobDto completeJob(long requestId) {
        return request(
                "POST",
                "/api/jobs/" + requestId + "/complete",
                null,
                JobDto.class
        );
    }

    public JobCostSummaryDto getJobCostSummary(long requestId) {
        return request(
                "GET",
                "/api/jobs/" + requestId + "/cost-summary",
                null,
                JobCostSummaryDto.class
        );
    }

    public AssignedJobAddressDto getAssignedJobAddress(long requestId) {
        return request(
                "GET",
                "/api/jobs/" + requestId + "/address",
                null,
                AssignedJobAddressDto.class
        );
    }

    public List<JobPartDto> getJobParts(long requestId) {
        return request(
                "GET",
                "/api/jobs/" + requestId + "/parts",
                null,
                listType(JobPartDto.class)
        );
    }

    public JobPartDto proposePart(
            long requestId,
            ProposePartRequest body
    ) {
        return request(
                "POST",
                "/api/jobs/" + requestId + "/parts",
                body,
                JobPartDto.class
        );
    }

    public JobPartDto decidePart(
            long requestId,
            long partId,
            boolean approve
    ) {
        return request(
                "POST",
                "/api/jobs/" + requestId + "/parts/" + partId + "/decision",
                new DecidePartRequest(approve),
                JobPartDto.class
        );
    }

    // ============================================================
    // Admin
    // ============================================================

    public PagedResult<AdminUser> getAdminUsers(
            String role,
            String status,
            int page,
            int pageSize
    ) {
        Map<String, Object> query = new LinkedHashMap<>();

        if (role != null && !role.isBlank()) {
            query.put("role", role);
        }

        if (status != null && !status.isBlank()) {
            query.put("status", status);
        }

        query.put("Page", page);
        query.put("PageSize", pageSize);

        return request(
                "GET",
                withQuery("/api/admin/users", query),
                null,
                pageType(AdminUser.class)
        );
    }

    public void setAdminUserStatus(
            long userId,
            String status,
            String reason
    ) {
        request(
                "PUT",
                "/api/admin/users/" + userId + "/status",
                new StatusBody(status, reason),
                Void.class
        );
    }

    public PagedResult<DocumentQueueItem> getAdminVerificationQueue(
            int page,
            int pageSize
    ) {
        String path = withQuery(
                "/api/admin/verification/queue",
                Map.of(
                        "Page", page,
                        "PageSize", pageSize
                )
        );

        return request(
                "GET",
                path,
                null,
                pageType(DocumentQueueItem.class)
        );
    }

    public Path downloadAdminVerificationDocument(long documentId) {
        return download(
                "/api/admin/verification/documents/" + documentId + "/file"
        );
    }

    public VerificationDocument reviewAdminDocument(
            long documentId,
            boolean approve,
            String reason
    ) {
        return request(
                "POST",
                "/api/admin/verification/documents/" + documentId + "/review",
                new ReviewBody(approve, reason),
                VerificationDocument.class
        );
    }

    public TechnicianProfile getAdminTechnician(long technicianId) {
        return request(
                "GET",
                "/api/admin/verification/technicians/" + technicianId,
                null,
                TechnicianProfile.class
        );
    }

    public TechnicianProfile setAdminTechnicianVerificationStatus(
            long technicianId,
            String status,
            String reason
    ) {
        return request(
                "PUT",
                "/api/admin/verification/technicians/"
                        + technicianId + "/status",
                new StatusBody(status, reason),
                TechnicianProfile.class
        );
    }

    // ============================================================
    // Parsing, errors and generic types
    // ============================================================

    private <T> T parse(
            HttpResponse<String> response,
            Type responseType
    ) {
        int status = response.statusCode();
        String body = response.body();

        if (status >= 400) {
            throw new ApiException(
                    errorMessage(status, body),
                    status
            );
        }

        if (body == null
                || body.isBlank()
                || responseType == Void.class) {
            return null;
        }

        return gson.fromJson(body, responseType);
    }

    private String errorMessage(int status, String body) {
        try {
            if (body != null && !body.isBlank()) {
                JsonElement parsed = JsonParser.parseString(body);

                if (parsed.isJsonObject()) {
                    JsonObject object = parsed.getAsJsonObject();
                    StringBuilder message = new StringBuilder();

                    appendJsonString(object, "detail", message);

                    if (message.length() == 0) {
                        appendJsonString(object, "title", message);
                    }

                    if (object.has("errors")
                            && object.get("errors").isJsonObject()) {

                        for (Map.Entry<String, JsonElement> entry
                                : object.getAsJsonObject("errors").entrySet()) {

                            message.append("\n- ")
                                    .append(entry.getKey())
                                    .append(": ")
                                    .append(entry.getValue());
                        }
                    }

                    if (message.length() > 0) {
                        return message.toString();
                    }
                }
            }

        } catch (RuntimeException ignored) {
            // The server may return plain text rather than ProblemDetails JSON.
        }

        if (body != null
                && !body.isBlank()
                && !body.trim().startsWith("{")) {
            return body.trim();
        }

        return switch (status) {
            case 400 -> "The request contains invalid data.";
            case 401 -> "Session expired. Please log in again.";
            case 403 -> "You do not have permission to perform this action.";
            case 404 -> "The requested resource was not found.";
            case 409 -> "This action conflicts with the current resource state.";
            case 422 -> "The request could not be processed.";
            default -> "Request failed (HTTP " + status + ").";
        };
    }

    private static void appendJsonString(
            JsonObject object,
            String key,
            StringBuilder output
    ) {
        if (object.has(key) && !object.get(key).isJsonNull()) {
            output.append(object.get(key).getAsString());
        }
    }

    private static Type listType(Class<?> itemType) {
        return TypeToken.getParameterized(
                List.class,
                itemType
        ).getType();
    }

    private static Type pageType(Class<?> itemType) {
        return TypeToken.getParameterized(
                PagedResult.class,
                itemType
        ).getType();
    }

    private static String withQuery(
            String path,
            Map<String, ?> query
    ) {
        StringBuilder result = new StringBuilder(path);
        boolean first = true;

        for (Map.Entry<String, ?> entry : query.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }

            result.append(first ? '?' : '&');
            first = false;

            result.append(encode(entry.getKey()))
                    .append('=')
                    .append(encode(String.valueOf(entry.getValue())));
        }

        return result.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(
                value,
                StandardCharsets.UTF_8
        );
    }

    // ============================================================
    // Account
    // ============================================================

    public record AccountInfo(
            String fullName,
            String email
    ) {}

    public AccountInfo getAccount() {
        return request(
                "GET",
                "/api/account/me",
                null,
                AccountInfo.class
        );
    }

    public AccountInfo updateAccount(AccountInfo body) {
        return request(
                "PUT",
                "/api/account/me",
                body,
                AccountInfo.class
        );
    }
}
