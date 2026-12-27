package sal7ly.api;

import com.google.gson.*;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.Map;
import sal7ly.model.Models.AuthResponse;
import java.util.List;
import sal7ly.model.Models.CategoryDto;

public class ApiClient
{
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();
    private final String baseUrl;
    private String accessToken, refreshToken;

    public ApiClient(String baseUrl)
    {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    public AuthResponse login(String phone, String password)
    {
        var res = exec("POST", "/api/auth/login", Map.of("phone", phone, "password", password),
                HttpResponse.BodyHandlers.ofString(), false);

        AuthResponse a = parse(res, AuthResponse.class);
        accessToken = a.accessToken();
        refreshToken = a.refreshToken();

        return a;
    }

    public <T> T request(String method, String path, Object body, Type type) 
    {
        return parse
        (
            exec(method, path, body, HttpResponse.BodyHandlers.ofString(), true), type
        );
    }

    public Path download(String path)
    {
        var res = exec("GET", path, null, HttpResponse.BodyHandlers.ofByteArray(), true);

        if (res.statusCode() >= 400)
            throw new ApiException("Cannot save file: " + res.statusCode(), res.statusCode());

        String ct = res.headers().firstValue("Content-Type").orElse("");
        String ext = ct.contains("pdf") ? ".pdf" : ct.contains("png") ? ".png" : ".jpg";

        try
        {
            Path f = Files.createTempFile("fixit-doc-", ext);
            Files.write(f, res.body());
            f.toFile().deleteOnExit();
            return f;
        }
        catch (IOException e)
        {
            throw new ApiException("Cannot save file: " + e.getMessage(), 0);
        }
    }

    private <T> HttpResponse<T> exec(String method, String path, Object body, HttpResponse.BodyHandler<T> handler, boolean auth)
    {
        try
        {
            var res = http.send(build(method, path, body, auth), handler);

            if (auth && res.statusCode() == 401 && refreshToken != null && tryRefresh())
                res = http.send(build(method, path, body, auth), handler);

            return res;
        }
        catch (IOException e)
        {
            throw new ApiException("Cannot reach server: " + e.getMessage(), 0);
        }
        catch (InterruptedException e)



        
        {
            Thread.currentThread().interrupt();
            throw new ApiException("Request interrupted", 0);
        }
    }

    private HttpRequest build(String method, String path, Object body, boolean auth)
    {
        var b = HttpRequest.newBuilder(URI.create(baseUrl + path));

        if (auth && accessToken != null)
            b.header("Authorization", "Bearer " + accessToken);

        if (body != null)
            b.header("Content-Type", "application/json");

        b.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                                    : HttpRequest.BodyPublishers.ofString(gson.toJson(body)));

        return b.build();
    }

    private boolean tryRefresh()
    {
        try
        {
            var res = exec("POST", "/api/auth/refresh", Map.of("refreshToken", refreshToken),
                    HttpResponse.BodyHandlers.ofString(), false);

            if (res.statusCode() != 200)
                return false;

            AuthResponse a = gson.fromJson(res.body(), AuthResponse.class);
            accessToken = a.accessToken();
            refreshToken = a.refreshToken();

            return true;
        }
        catch (RuntimeException e)
        {
            return false;
        }
    }

    private <T> T parse(HttpResponse<String> res, Type type)
    {
        int s = res.statusCode();

        if (s >= 400)
            throw new ApiException(errorMessage(s, res.body()), s);

        if (res.body() == null || res.body().isBlank())
            return null;

        return gson.fromJson(res.body(), type);
    }

      private String errorMessage(int status, String body)
    {
        try
        {
            var o = JsonParser.parseString(body).getAsJsonObject();
            var msg = new StringBuilder();

            if (o.has("detail") && !o.get("detail").isJsonNull())
                msg.append(o.get("detail").getAsString());

            else if (o.has("title"))
                msg.append(o.get("title").getAsString());

            if (o.has("errors"))
                o.getAsJsonObject("errors").entrySet().forEach(e ->
                    msg.append("\n- ").append(e.getKey()).append(": ").append(e.getValue())
                );

            if (msg.length() > 0)
                return msg.toString();
        }
        catch (RuntimeException ignored)
        {
        }

        return switch (status)
        {
            case 401 -> "Session expired. Please login again.";
            case 403 -> "Forbidden: this action requires an Admin account.";
            default -> "Request failed (" + status + ")";
        };
    }

    public List<CategoryDto> getCategories()
    {
        return request(
            "GET",
            "/api/catalog/categories",
            null,
            new com.google.gson.reflect.TypeToken<List<CategoryDto>>() {}.getType()
        );
    }
}