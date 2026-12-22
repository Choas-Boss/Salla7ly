package com.salla7ly.gui.api;

import com.salla7ly.gui.model.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class MockApiClient implements ApiClient {

    private boolean offerAccepted = false;

    @Override
    public LoginResponse login(String email, String password) throws ApiException {
        simulateDelay();
        if (email.equals("client@test.com") && password.equals("123456")) {
            return new LoginResponse("fake-jwt-token", "Client", "Ahmed Client");
        }
        throw new ApiException("البريد الإلكتروني أو كلمة المرور غير صحيحة");
    }

    @Override
    public void register(RegisterRequest req) throws ApiException {
        simulateDelay();
        if (req.email.equals("client@test.com")) {
            throw new ApiException("البريد الإلكتروني مستخدم بالفعل");
        }
    }

    @Override
    public List<RequestDto> getMyRequests() {
        simulateDelay();
        return List.of(
            new RequestDto(1, "تسريب مياه في الحمام", "سباكة", "Open", false),
            new RequestDto(2, "تماس كهربائي", "كهرباء", "Open", true),
            new RequestDto(3, "تصليح غسالة", "أجهزة منزلية", "Assigned", false),
            new RequestDto(4, "تغيير مفتاح كهرباء", "كهرباء", "Completed", false)
        );
    }

    @Override
    public void createReview(int requestId, int rating, String comment) throws ApiException {
        simulateDelay();
        if (rating < 1) throw new ApiException("اختاري تقييم من 1 لـ 5");
    }

    @Override
    public List<OfferDto> getOffersForRequest(long requestId) throws ApiException {
        simulateDelay();
        return List.of(
            new OfferDto(1, requestId, 11, "أحمد السباك", 4.7, new BigDecimal("250"), 3, "معايا قطع الغيار", "Pending", "2026-12-22T10:00:00Z"),
            new OfferDto(2, requestId, 12, "محمود علي", 4.9, new BigDecimal("300"), 2, null, "Pending", "2026-12-22T10:05:00Z"),
            new OfferDto(3, requestId, 13, "كريم حسن", 4.2, new BigDecimal("220"), 24, "أجي بكرة الصبح", "Pending", "2026-12-22T10:10:00Z")
        );
    }

    @Override
    public void acceptOffer(long offerId) throws ApiException {
        simulateDelay();
        if (offerAccepted) {
            throw new ApiException("الطلب اتقبل له عرض تاني قبل كده", 409, Map.of());
        }
        offerAccepted = true;
    }

    // بيحاكي بطء النت عشان تجربي الـ Loading
    private void simulateDelay() {
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}
    }
}