package sal7ly.api;

import java.util.*;

public class MockApiClient implements ApiClient {
    public static final String TEST_CODE = "123456";
    private final Map<String, String[]> users = new HashMap<String, String[]>(); // phone -> {name, role}

    public MockApiClient() {
        users.put("01000000001", new String[]{"سارة محمود", "Client"});
        users.put("01000000002", new String[]{"م. أحمد عبد الرحمن", "Technician"});
    }

    private void delay() { try { Thread.sleep(700); } catch (InterruptedException ignored) {} }

    public void requestLoginOtp(String phone) throws ApiException {
        delay();
        if (!users.containsKey(phone)) throw new ApiException("الرقم ده مش مسجل، اعملي حساب جديد");
    }

    public void register(String fullName, String phone, String role) throws ApiException {
        delay();
        if (users.containsKey(phone)) throw new ApiException("الرقم ده مسجل بالفعل، سجلي دخول");
        users.put(phone, new String[]{fullName, role});
    }

    public void requestRecoveryOtp(String phone) throws ApiException { requestLoginOtp(phone); }

    public Session verifyOtp(String phone, String code) throws ApiException {
        delay();
        if (!TEST_CODE.equals(code)) throw new ApiException("الكود غير صحيح");
        String[] u = users.get(phone);
        if (u == null) throw new ApiException("الرقم ده مش مسجل");
        Session s = new Session("mock-jwt-" + phone, u[1], u[0]);
        TokenStore.set(s.token);
        return s;
    }

    public List<RequestDto> getMyRequests() {
        delay();
        return Arrays.asList(
            new RequestDto(1, "تسريب مياه تحت حوض المطبخ", "سباكة", "مدينة السادات", "Open", false, 4, 250),
            new RequestDto(2, "تغيير كالون باب الشقة الرئيسي", "نجارة", "مدينة السادات", "Completed", false, 3, 420),
            new RequestDto(3, "إصلاح تسريب حوض المطبخ", "سباكة", "مدينة السادات", "Completed", false, 2, 280));
    }

    public void createReview(int requestId, int rating, String comment) throws ApiException {
        delay();
        if (rating < 1 || rating > 5) throw new ApiException("اختاري تقييم من 1 لـ 5");
    }
}
