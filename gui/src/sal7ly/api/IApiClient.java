
package sal7ly.api;

import java.util.List;

public interface IApiClient {

    void requestLoginOtp(String phone);

    void register(String fullName, String phone, String role);

    void requestRecoveryOtp(String phone);

    Session verifyOtp(String phone, String code);

    List<RequestDto> getMyRequests();

    void createReview(int requestId, int rating, String comment);

    List<OfferDto> getOffers(int requestId);

    RequestDto createEmergencyRequest(String description) throws ApiException;
}
