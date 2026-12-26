package io.github.hchauhandev.evolution;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/** Stands in for the two Google addresses the app itself calls. It signs real tokens, with a key of its own. */
final class FakeGoogle implements AutoCloseable {

    private final HttpServer server;
    private final RSAKey key;

    private volatile String nextToken;

    FakeGoogle() throws IOException, JOSEException {
        key = new RSAKeyGenerator(2048).keyID("test-key").generate();
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/keys", exchange -> reply(exchange, new JWKSet(key.toPublicJWK()).toString()));
        server.createContext("/token", exchange -> reply(exchange, """
                        {"access_token": "unused", "token_type": "Bearer", "expires_in": 3600, "id_token": "%s"}""".formatted(nextToken)));
        server.start();
    }

    /** Makes the app call this object where it would call Google. */
    String[] settings() {
        String provider = "--spring.security.oauth2.client.provider.google.";
        String address = "http://localhost:" + server.getAddress().getPort();
        return new String[] {provider + "token-uri=" + address + "/token", provider + "jwk-set-uri=" + address + "/keys"
        };
    }

    void nextPersonIs(Person person, String nonce) throws JOSEException {
        Instant now = Instant.now();
        SignedJWT token = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
                new JWTClaimsSet.Builder()
                        .issuer("https://accounts.google.com")
                        .audience("test-client")
                        .subject(person.googleSubject())
                        .claim("email", person.email())
                        .claim("email_verified", person.emailVerified())
                        .claim("nonce", nonce)
                        .issueTime(Date.from(now))
                        .expirationTime(Date.from(now.plusSeconds(3600)))
                        .build());
        token.sign(new RSASSASigner(key));
        nextToken = token.serialize();
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static void reply(HttpExchange exchange, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    record Person(String googleSubject, String email, boolean emailVerified) {}
}
