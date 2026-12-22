package com.salla7ly.gui.api;

import com.salla7ly.gui.model.*;
import java.util.List;

public interface ApiClient {
    LoginResponse login(String email, String password) throws ApiException;
    void register(RegisterRequest req) throws ApiException;
    List<RequestDto> getMyRequests() throws ApiException;
    void createReview(int requestId, int rating, String comment) throws ApiException;

    // العروض
    List<OfferDto> getOffersForRequest(long requestId) throws ApiException;
    void acceptOffer(long offerId) throws ApiException;
}