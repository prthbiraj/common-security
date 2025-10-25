
package com.common.security.util;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import org.springframework.stereotype.Component;

@Component
public class MfaUtil {

    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    /**
     * Generates a new random secret key for MFA setup.
     * @return A new secret key string.
     */
    public String generateSecretKey() {
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        return key.getKey();
    }

    /**
     * Generates a QR code image URI for a given secret key, account name, and issuer.
     * This URI can be used to display a QR code that users can scan with their authenticator app.
     * @param secret The MFA secret key.
     * @param accountName The user's account name (e.g., email address).
     * @param issuer The issuer of the MFA (e.g., your application name).
     * @return A URI string for the QR code image.
     */
    public String generateQrCodeImageUri(String secret, String accountName, String issuer) {
        return GoogleAuthenticatorQRGenerator.getOtpAuthURL(issuer, accountName, 
                new GoogleAuthenticatorKey.Builder(secret).build());
    }

    /**
     * Verifies a given MFA code against a secret key.
     * @param secret The MFA secret key.
     * @param code The code provided by the user.
     * @return true if the code is valid, false otherwise.
     */
    public boolean verifyCode(String secret, String code) {
        try {
            return gAuth.authorize(secret, Integer.parseInt(code));
        } catch (NumberFormatException e) {
            // Handle cases where the code is not a valid integer
            return false;
        }
    }
}
