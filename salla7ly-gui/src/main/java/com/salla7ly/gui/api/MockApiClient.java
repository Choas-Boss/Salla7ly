package com.salla7ly.gui.api;

import com.salla7ly.gui.model.*;
import java.util.List;

public class MockApiClient implements ApiClient {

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

    // بيحاكي بطء النت عشان تجربي الـ Loading
    private void simulateDelay() {
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}
    }

    @Override
    public void createReview(int requestId, int rating, String comment) throws ApiException {
        simulateDelay();
        if (rating < 1) throw new ApiException("اختاري تقييم من 1 لـ 5");
    }


}