// api/HttpApiClient.java
package com.salla7ly.gui.api;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.salla7ly.gui.model.*;
import java.net.URI;
import java.net.http.*;
import java.util.*;

public class HttpApiClient implements ApiClient {
    private static final String BASE = "http://localhost:5000/api"; // عدليه من الـ Swagger
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    private HttpRequest.Builder req(String path) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path))
                .header("Content-Type", "application/json");
        if (TokenStore.get() != null)
            b.header("Authorization", "Bearer " + TokenStore.get());
        return b;
    }

    private String send(HttpRequest request) throws ApiException {
        try {
            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) return res.body();
            throw parseError(res);
        } catch (ApiException e) {
            throw e;
        } catch (java.net.ConnectException e) {
            throw new ApiException("مش قادرة أوصل للسيرفر، اتأكدي إنه شغال");
        } catch (Exception e) {
            throw new ApiException("حصل خطأ في الاتصال");
        }
    }

    // ProblemDetails: { title, status, detail, errors: { Field: [msgs] } }
    private ApiException parseError(HttpResponse<String> res) {
        int status = res.statusCode();
        try {
            JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
            String title = o.has("title") && !o.get("title").isJsonNull()
                    ? o.get("title").getAsString() : "حصل خطأ";
            if (o.has("detail") && !o.get("detail").isJsonNull())
                title = o.get("detail").getAsString();
            Map<String, List<String>> errors = new LinkedHashMap<>();
            if (o.has("errors") && o.get("errors").isJsonObject()) {
                for (var e : o.getAsJsonObject("errors").entrySet()) {
                    List<String> msgs = new ArrayList<>();
                    e.getValue().getAsJsonArray().forEach(m -> msgs.add(m.getAsString()));
                    errors.put(e.getKey(), msgs);
                }
            }
            return new ApiException(title, status, errors);
        } catch (Exception ex) {
            return new ApiException("خطأ من السيرفر (" + status + ")", status, Map.of());
        }
    }

    @Override
    public LoginResponse login(String email, String password) throws ApiException {
        String body = gson.toJson(Map.of("email", email, "password", password));
        String json = send(req("/auth/login").POST(HttpRequest.BodyPublishers.ofString(body)).build());
        return gson.fromJson(json, LoginResponse.class);
    }

    @Override
    public void register(RegisterRequest r) throws ApiException {
        send(req("/auth/register").POST(HttpRequest.BodyPublishers.ofString(gson.toJson(r))).build());
    }

    @Override
    public List<RequestDto> getMyRequests() throws ApiException {
        String json = send(req("/client/requests").GET().build());
        return gson.fromJson(json, new TypeToken<List<RequestDto>>() {}.getType());
    }

    @Override
    public void createReview(int requestId, int rating, String comment) throws ApiException {
        String body = gson.toJson(Map.of("requestId", requestId, "rating", rating, "comment", comment));
        send(req("/reviews").POST(HttpRequest.BodyPublishers.ofString(body)).build());
    }

    @Override
    public List<OfferDto> getOffersForRequest(long requestId) throws ApiException {
        String json = send(req("/requests/" + requestId + "/offers?sortBy=price").GET().build());
        return gson.fromJson(json, new TypeToken<List<OfferDto>>() {}.getType());
    }

    @Override
    public void acceptOffer(long offerId) throws ApiException {
        send(req("/offers/" + offerId + "/accept")
                .POST(HttpRequest.BodyPublishers.noBody()).build());
    }
}