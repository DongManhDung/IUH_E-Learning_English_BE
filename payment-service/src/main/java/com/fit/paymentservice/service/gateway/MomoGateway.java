package com.fit.paymentservice.service.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.repository.PaymentGateway;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
@Qualifier("momo")
@Getter
@Setter
public class MomoGateway implements PaymentGateway {

    private final String partnerCode;
    private final String accessKey;
    private final String secretKey;
    private final String momoUrl;
    private final String redirectUrl;
    private final String ipnUrl;

    public MomoGateway() {
        Dotenv dotenv = Dotenv.load();
        this.partnerCode = dotenv.get("MOMO_PARTNER_CODE", "MOMO");
        this.accessKey = dotenv.get("MOMO_ACCESS_KEY");
        this.secretKey = dotenv.get("MOMO_SECRET_KEY");
        this.momoUrl = dotenv.get("MOMO_URL", "https://test-payment.momo.vn/v2/gateway/api/create");
        this.redirectUrl = dotenv.get("MOMO_RETURN_URL", "https://webhook.site/test-return");
        this.ipnUrl = dotenv.get("MOMO_IPN_URL", "https://webhook.site/test-ipn");
    }

    @Override
    public PaymentStatus pay(PaymentRequest request) {
        try {
            String orderId = request.getOrderId();
            String requestId = request.getTxnRef();

            String orderInfo = "Thanh toán đơn hàng " + orderId;
            String amount = request.getAmount().toPlainString();
            String extraData = "";

            // Raw signature
            String rawSignature =
                    "accessKey=" + accessKey +
                            "&amount=" + amount +
                            "&extraData=" + extraData +
                            "&ipnUrl=" + ipnUrl +
                            "&orderId=" + orderId +
                            "&orderInfo=" + orderInfo +
                            "&partnerCode=" + partnerCode +
                            "&redirectUrl=" + redirectUrl +
                            "&requestId=" + requestId +
                            "&requestType=payWithATM";

            // HMAC SHA256
            String signature = hmacSHA256(secretKey, rawSignature);

            // JSON body
            Map<String, Object> body = new HashMap<>();
            body.put("partnerCode", partnerCode);
            body.put("partnerName", "MoMoTest");
            body.put("storeId", "MoMoTestStore");
            body.put("requestId", requestId);
            body.put("amount", amount);
            body.put("orderId", orderId);
            body.put("orderInfo", orderInfo);
            body.put("redirectUrl", redirectUrl);
            body.put("ipnUrl", ipnUrl);
            body.put("lang", "vi");
            body.put("requestType", "payWithATM");
            body.put("autoCapture", true);
            body.put("extraData", extraData);
            body.put("signature", signature);

            // Call MoMo API
            ObjectMapper mapper = new ObjectMapper();
            String jsonRequest = mapper.writeValueAsString(body);

            URL url = new URL(momoUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonRequest.getBytes(StandardCharsets.UTF_8));
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            Map<String, Object> responseMap = mapper.readValue(response.toString(), Map.class);

            String payUrl = (String) responseMap.get("payUrl");
            request.setRedirectUrl(payUrl);

            System.out.println("MOMO RAW SIGNATURE: " + rawSignature);
            System.out.println("MOMO SIGNATURE: " + signature);
            System.out.println("MOMO PAYMENT URL: " + payUrl);

            return PaymentStatus.PENDING;

        } catch (Exception e) {
            e.printStackTrace();
            return PaymentStatus.FAILED;
        }
    }

    public String hmacSHA256(String key, String data) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        hmac.init(secretKey);
        byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hash = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hash.append("0");
            hash.append(hex);
        }
        return hash.toString();
    }
}
