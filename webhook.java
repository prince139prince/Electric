@Component
@Slf4j
public class WebhookSecurityService {
    
    private static final String HMAC_SHA256 = "HmacSHA256";
    
    public boolean verifyRazorpaySignature(String payload, String signature, String secret) {
        try {
            Mac sha256_HMAC = Mac.getInstance(HMAC_SHA256);
            sha256_HMAC.init(new SecretKeySpec(secret.getBytes(), HMAC_SHA256));
            byte[] hash = sha256_HMAC.doFinal(payload.getBytes());
            String expectedSignature = bytesToHex(hash);
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            log.error("Razorpay signature verification failed", e);
            return false;
        }
    }
    
    public boolean verifyPhonePeSignature(String payload, String signature, String saltKey, String saltIndex) {
        try {
            String baseString = payload + "/pg/v1/pay" + saltKey;
            String sha256Hex = DigestUtils.sha256Hex(baseString);
            String finalString = sha256Hex + "###" + saltIndex;
            return finalString.equals(signature);
        } catch (Exception e) {
            log.error("PhonePe signature verification failed", e);
            return false;
        }
    }
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}