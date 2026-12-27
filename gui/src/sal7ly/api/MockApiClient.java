package sal7ly.api;

import java.util.*;

public class MockApiClient implements IApiClient {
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

        public RequestDto createEmergencyRequest(String description) throws ApiException {
        delay();
        if (description == null || description.trim().length() < 5) throw new ApiException("اكتب وصف مختصر للمشكلة");
        String t = description.trim();
        return new RequestDto(99, t.length() > 45 ? t.substring(0, 45) + "..." : t,
                "سباكة", "مدينة السادات", "Open", true, 0, 0);
    }

    public void createReview(int requestId, int rating, String comment) throws ApiException {
        delay();
        if (rating < 1 || rating > 5) throw new ApiException("اختاري تقييم من 1 لـ 5");
    }
    public List<OfferDto> getOffers(int requestId) throws ApiException {
    delay();

    List<OfferDto> offers = new ArrayList<>();

    if (requestId == 1) {
        offers.add(new OfferDto(
                1, 1, 101, "أحمد محمد",
                4.8, new java.math.BigDecimal("250"),
                2, "هصلح التسريب وأراجع الوصلات",
                "Pending", "2026-12-23"
        ));

        offers.add(new OfferDto(
                2, 1, 102, "محمد علي",
                4.5, new java.math.BigDecimal("200"),
                3, "صيانة كاملة للحوض",
                "Pending", "2026-12-23"
        ));

        offers.add(new OfferDto(
                3, 1, 103, "محمود حسن",
                4.9, new java.math.BigDecimal("300"),
                1, "إصلاح سريع للتسريب",
                "Pending", "2026-12-23"
        ));
    }

    return offers;
}
}
