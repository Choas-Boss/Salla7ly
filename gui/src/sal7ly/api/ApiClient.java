package sal7ly.api;

import java.util.List;

public interface ApiClient {
    void requestLoginOtp(String phone) throws ApiException;
    void register(String fullName, String phone, String role) throws ApiException;
    void requestRecoveryOtp(String phone) throws ApiException;
    Session verifyOtp(String phone, String code) throws ApiException;

    List<RequestDto> getMyRequests() throws ApiException;

    // NEW: Get offers for a specific request
    List<OfferDto> getOffers(int requestId) throws ApiException;

    void createReview(int requestId, int rating, String comment) throws ApiException;
}