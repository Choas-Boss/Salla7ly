package sal7ly.api;

import java.util.List;

public interface ApiClient {
    void requestLoginOtp(String phone) throws ApiException;                       // ابعت كود الدخول
    void register(String fullName, String phone, String role) throws ApiException; // إنشاء حساب ← يبعت كود
    void requestRecoveryOtp(String phone) throws ApiException;                    // استعادة الحساب
    Session verifyOtp(String phone, String code) throws ApiException;             // تأكيد الكود (دخول أو تسجيل)
    List<RequestDto> getMyRequests() throws ApiException;
    void createReview(int requestId, int rating, String comment) throws ApiException;
}
