package io.github.hchauhandev.evolution;

import io.github.hchauhandev.evolution.FakeGoogle.Person;
import java.io.IOException;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import org.springframework.web.util.UriComponentsBuilder;

/** One person's browser: it keeps cookies between requests, and does what app.js does. */
final class TestBrowser {

    private final CookieManager cookies = new CookieManager();
    private final HttpClient http =
            HttpClient.newBuilder().cookieHandler(cookies).build();

    /** Goes through the whole sign-in and returns the address the person ends up at. */
    String signIn(RunningApp app, FakeGoogle google, Person person) throws Exception {
        var toGoogle = UriComponentsBuilder.fromUriString(location(get(app, "/oauth2/authorization/google")))
                .build()
                .getQueryParams();
        google.nextPersonIs(person, decoded(toGoogle.getFirst("nonce")));
        return location(get(app, "/login/oauth2/code/google?code=any&state=" + toGoogle.getFirst("state")));
    }

    HttpResponse<String> get(RunningApp app, String path) throws IOException, InterruptedException {
        return http.send(
                HttpRequest.newBuilder(URI.create(app.address() + path)).build(), BodyHandlers.ofString());
    }

    HttpResponse<String> post(RunningApp app, String path, String json) throws IOException, InterruptedException {
        return http.send(
                HttpRequest.newBuilder(URI.create(app.address() + path))
                        .header("Content-Type", "application/json")
                        .header("X-XSRF-TOKEN", cookie("XSRF-TOKEN"))
                        .POST(BodyPublishers.ofString(json))
                        .build(),
                BodyHandlers.ofString());
    }

    HttpCookie sessionCookie() {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("SESSION"))
                .findFirst()
                .orElseThrow();
    }

    private String cookie(String name) {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals(name))
                .map(HttpCookie::getValue)
                .findFirst()
                .orElse("missing");
    }

    private static String location(HttpResponse<String> response) {
        return response.headers().firstValue("Location").orElseThrow();
    }

    private static String decoded(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
