package com.agentsandbox.service;

import com.agentsandbox.entity.AppUser;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.text.ParseException;
import java.util.Base64;
import java.util.Date;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;

import java.util.UUID;

@Service
public class JwtService {

    private final PrivateKey privateKey;
    private final long expirationSeconds;
    private final PublicKey publicKey;

    public JwtService(
            @Value("classpath:certs/private_key.pem") Resource privateKeyResource,
            @Value("${app.jwt.expiration}") long expirationSeconds,
            @Value("classpath:certs/public_key.pem") Resource publicKeyResource
    ) throws Exception {

        this.privateKey = loadPrivateKey(privateKeyResource);
        this.expirationSeconds = expirationSeconds;
        this.publicKey = loadPublicKey(publicKeyResource);
    }

    public String generateToken(AppUser user) {

        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(expirationSeconds);

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(user.getId().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(expiration))
                .build();

        SignedJWT signedJWT = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .type(JOSEObjectType.JWT)
                        .build(),
                claims
        );

        try {
            signedJWT.sign(new RSASSASigner(privateKey));
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to sign JWT", e);
        }

        return signedJWT.serialize();
    }

    private PrivateKey loadPrivateKey(Resource resource) throws Exception {

        String pem;

        try (InputStream inputStream = resource.getInputStream()) {
            pem = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        String privateKeyContent = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(privateKeyContent);

        PKCS8EncodedKeySpec keySpec =
                new PKCS8EncodedKeySpec(keyBytes);

        KeyFactory keyFactory =
                KeyFactory.getInstance("RSA");

        return keyFactory.generatePrivate(keySpec);
    }

    private PublicKey loadPublicKey(Resource resource) throws Exception {

        String pem;

        try (InputStream inputStream = resource.getInputStream()) {
            pem = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        String publicKeyContent = pem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(publicKeyContent);

        X509EncodedKeySpec keySpec =
                new X509EncodedKeySpec(keyBytes);

        KeyFactory keyFactory =
                KeyFactory.getInstance("RSA");

        return keyFactory.generatePublic(keySpec);
    }

    public UUID verifyToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);

            if (!JWSAlgorithm.RS256.equals(signedJWT.getHeader().getAlgorithm())) {
                throw new IllegalArgumentException("Unexpected JWT algorithm");
            }

            if (!(publicKey instanceof RSAPublicKey rsaPublicKey)) {
                throw new IllegalStateException("Public key is not an RSA public key");
            }

            JWSVerifier verifier = new RSASSAVerifier(rsaPublicKey);

            if (!signedJWT.verify(verifier)) {
                throw new IllegalArgumentException("Invalid JWT signature");
            }

            Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();

            if (expiration == null || expiration.before(new Date())) {
                throw new IllegalArgumentException("JWT has expired");
            }

            String subject = signedJWT.getJWTClaimsSet().getSubject();

            if (subject == null) {
                throw new IllegalArgumentException("JWT subject is missing");
            }

            return UUID.fromString(subject);

        } catch (ParseException | JOSEException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JWT", e);
        }
    }
}