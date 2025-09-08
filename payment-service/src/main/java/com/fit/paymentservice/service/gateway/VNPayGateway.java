package com.fit.paymentservice.service.gateway;

import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.repository.PaymentGateway;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
@Qualifier("vnPay")
public class VNPayGateway implements PaymentGateway {

    private final String tmnCode;
    private final String hashSecret;
    private final String vnpayUrl;
    private final String returnUrl;

    public VNPayGateway() {
        Dotenv dotenv = Dotenv.load();
        this.tmnCode = dotenv.get("VNPAY_TMN_CODE");
        this.hashSecret = dotenv.get("VNPAY_HASH_SECRET");
        this.vnpayUrl = dotenv.get("VNPAY_URL");
        this.returnUrl = dotenv.get("VNPAY_RETURN_URL");
    }

    @Override
    public PaymentStatus pay(PaymentRequest request) {
        try {
            String orderId = UUID.randomUUID().toString();
            String createDate = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

            long amount = request.getAmount().multiply(BigDecimal.valueOf(100)).longValue(); // nhân 100

            Map<String, String> vnpParams = new HashMap<>();
            vnpParams.put("vnp_Version", "2.1.0");
            vnpParams.put("vnp_Command", "pay");
            vnpParams.put("vnp_TmnCode", tmnCode);
            vnpParams.put("vnp_Locale", "vn");
            vnpParams.put("vnp_CurrCode", "VND");
            vnpParams.put("vnp_TxnRef", orderId);
            vnpParams.put("vnp_OrderInfo", "Thanh toan don hang " + orderId);
            vnpParams.put("vnp_Amount", String.valueOf(amount));
            vnpParams.put("vnp_ReturnUrl", returnUrl);
            vnpParams.put("vnp_CreateDate", createDate);

            // Sắp xếp key theo thứ tự alphabet
            List<String> sortedKeys = new ArrayList<>(vnpParams.keySet());
            Collections.sort(sortedKeys);

            // Tạo chuỗi hashData và query
            StringBuilder hashData = new StringBuilder();
            StringBuilder query = new StringBuilder();

            for (String key : sortedKeys) {
                String value = vnpParams.get(key);
                if (hashData.length() > 0) hashData.append("&");
                hashData.append(key).append("=").append(value);

                if (query.length() > 0) query.append("&");
                query.append(key).append("=").append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            }

            // Tạo secure hash
            String secureHash = hmacSHA512(hashSecret, hashData.toString());
            query.append("&vnp_SecureHash=").append(secureHash);

            // Tạo URL thanh toán
            String paymentUrl = vnpayUrl + "?" + query;
            System.out.println("Payment URL: " + paymentUrl);

            request.setRedirectUrl(paymentUrl);
            return PaymentStatus.PENDING;

        } catch (Exception e) {
            e.printStackTrace();
            return PaymentStatus.FAILED;
        }
    }


    private String hmacSHA512(String key, String data) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA512");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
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
