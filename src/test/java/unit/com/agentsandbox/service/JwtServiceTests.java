package unit.com.agentsandbox.service;

import com.agentsandbox.entity.AppUser;
import com.agentsandbox.service.JwtService;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTests {

    private static KeyPair keyPair;
    private static Resource privateKeyResource;
    private static Resource publicKeyResource;

    private JwtService jwtService;

    @BeforeAll
    static void generateKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        keyPair = keyPairGenerator.generateKeyPair();
        privateKeyResource = pemResource("PRIVATE KEY", keyPair.getPrivate().getEncoded());
        publicKeyResource = pemResource("PUBLIC KEY", keyPair.getPublic().getEncoded());
    }

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService(privateKeyResource, 3600, publicKeyResource);
    }

    @Test
    void generatedTokenVerifiesAndContainsUserId() throws Exception {
        UUID userId = UUID.randomUUID();
        AppUser user = new AppUser("google-123", "user@example.com", "User");
        user.setId(userId);

        String token = jwtService.generateToken(user);
        SignedJWT signedJWT = SignedJWT.parse(token);

        assertEquals(JWSAlgorithm.RS256, signedJWT.getHeader().getAlgorithm());
        assertEquals(userId.toString(), signedJWT.getJWTClaimsSet().getSubject());
        assertTrue(signedJWT.getJWTClaimsSet().getExpirationTime().after(new Date()));
        assertEquals(userId, jwtService.verifyToken(token));
    }

    @Test
    void verifyTokenRejectsInvalidSignature() throws Exception {
        KeyPair differentKeyPair = generateRsaKeyPair();
        String token = signedToken(
                differentKeyPair.getPrivate(),
                JWSAlgorithm.RS256,
                UUID.randomUUID(),
                Instant.now().plusSeconds(60)
        );

        assertThrows(IllegalArgumentException.class, () -> jwtService.verifyToken(token));
    }

    @Test
    void verifyTokenRejectsExpiredToken() throws Exception {
        String token = signedToken(
                keyPair.getPrivate(),
                JWSAlgorithm.RS256,
                UUID.randomUUID(),
                Instant.now().minusSeconds(60)
        );

        assertThrows(IllegalArgumentException.class, () -> jwtService.verifyToken(token));
    }

    @Test
    void verifyTokenRejectsUnexpectedAlgorithm() throws Exception {
        String token = signedToken(
                keyPair.getPrivate(),
                JWSAlgorithm.HS256,
                UUID.randomUUID(),
                Instant.now().plusSeconds(60)
        );

        assertThrows(IllegalArgumentException.class, () -> jwtService.verifyToken(token));
    }

    @Test
    void verifyTokenRejectsMalformedToken() {
        assertThrows(IllegalArgumentException.class,
                () -> jwtService.verifyToken("not-a-jwt"));
    }

    private static String signedToken(
            PrivateKey signingKey,
            JWSAlgorithm algorithm,
            UUID subject,
            Instant expiration
    ) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(subject.toString())
                .issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(expiration))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(algorithm), claims);

        if (JWSAlgorithm.HS256.equals(algorithm)) {
            jwt.sign(new MACSigner(new byte[32]));
        } else {
            jwt.sign(new RSASSASigner(signingKey));
        }

        return jwt.serialize();
    }

    private static KeyPair generateRsaKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048, new SecureRandom());
        return keyPairGenerator.generateKeyPair();
    }

    private static Resource pemResource(String keyType, byte[] encodedKey) {
        String pem = "-----BEGIN " + keyType + "-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(encodedKey)
                + "\n-----END " + keyType + "-----\n";
        return new ByteArrayResource(pem.getBytes(StandardCharsets.UTF_8));
    }
}
