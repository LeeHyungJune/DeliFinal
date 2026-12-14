package com.githrd.deli.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.githrd.deli.dao.PayDao;
import com.githrd.deli.vo.PayVO;

@Service
public class PayService {
    @Autowired
    PayDao paDao;

    public static final String IMPORT_TOKEN_URL = "https://api.iamport.kr/users/getToken";
    public static final String IMPORT_PAYMENTINFO_URL = "https://api.iamport.kr/payments/find/";
    public static final String IMPORT_CANCEL_URL = "https://api.iamport.kr/payments/cancel";
    public static final String IMPORT_PREPARE_URL = "https://api.iamport.kr/payments/prepare";

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Missing payment configuration: " + name);
        }
        return value;
    }

    private static boolean validMerchantUid(String uid) {
        return uid != null && uid.matches("merchant_[A-Za-z0-9_-]{1,80}");
    }

    private JsonNode execute(HttpUriRequest request) {
        RequestConfig config = RequestConfig.custom()
            .setConnectTimeout(5000).setSocketTimeout(10000)
            .setConnectionRequestTimeout(5000).build();
        try (CloseableHttpClient client = HttpClients.custom()
                .setDefaultRequestConfig(config).disableAutomaticRetries()
                .disableRedirectHandling().build();
             CloseableHttpResponse response = client.execute(request)) {
            int status = response.getStatusLine().getStatusCode();
            if (status < 200 || status >= 300 || response.getEntity() == null) {
                throw new IllegalStateException("Payment provider HTTP error");
            }
            JsonNode root = new ObjectMapper().readTree(EntityUtils.toString(response.getEntity()));
            if (root == null || !root.path("code").isIntegralNumber()
                    || root.path("code").asInt() != 0 || !root.path("response").isObject()) {
                throw new IllegalStateException("Payment provider rejected request");
            }
            return root.path("response");
        } catch (IOException e) {
            // Do not log request bodies, tokens or provider response contents.
            throw new IllegalStateException("Payment provider communication failed");
        }
    }

    private JsonNode post(String url, String token, Map<String, String> params) {
        HttpPost post = new HttpPost(url);
        if (token != null) {
            post.setHeader("Authorization", token);
        }
        List<NameValuePair> fields = new ArrayList<NameValuePair>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            fields.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
        }
        post.setEntity(new UrlEncodedFormEntity(fields, java.nio.charset.StandardCharsets.UTF_8));
        return execute(post);
    }

    public String getImportToken() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("imp_key", requiredEnv("IAMPORT_API_KEY"));
        params.put("imp_secret", requiredEnv("IAMPORT_API_SECRET"));
        String token = post(IMPORT_TOKEN_URL, null, params).path("access_token").asText();
        if (token.trim().isEmpty()) {
            throw new IllegalStateException("Payment provider did not return a token");
        }
        return token;
    }

    public JsonNode getPaidPayment(String token, String merchantUid) {
        if (!validMerchantUid(merchantUid)) {
            throw new IllegalArgumentException("Invalid order ID");
        }
        HttpGet get = new HttpGet(IMPORT_PAYMENTINFO_URL + merchantUid + "/paid");
        get.setHeader("Authorization", token);
        JsonNode payment = execute(get);
        if (!merchantUid.equals(payment.path("merchant_uid").asText())
                || !"paid".equals(payment.path("status").asText())) {
            throw new IllegalStateException("Payment is not verified");
        }
        return payment;
    }

    public String getAmount(String token, String merchantUid) {
        JsonNode amount = getPaidPayment(token, merchantUid).path("amount");
        if (!amount.isNumber()) {
            throw new IllegalStateException("Payment amount missing");
        }
        return amount.asText();
    }

    // Register a server-calculated amount before payment, never a returned client amount.
    public void setHackCheck(String amount, String merchantUid, String token) {
        if (!validMerchantUid(merchantUid)) {
            throw new IllegalArgumentException("Invalid order ID");
        }
        Map<String, String> params = new HashMap<String, String>();
        params.put("amount", amount);
        params.put("merchant_uid", merchantUid);
        post(IMPORT_PREPARE_URL, token, params);
    }

    public int cancelPayment(String token, String merchantUid) {
        if (!validMerchantUid(merchantUid)) {
            return -1;
        }
        Map<String, String> params = new HashMap<String, String>();
        params.put("merchant_uid", merchantUid);
        try {
            JsonNode payment = post(IMPORT_CANCEL_URL, token, params);
            return merchantUid.equals(payment.path("merchant_uid").asText())
                && "cancelled".equals(payment.path("status").asText()) ? 1 : -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    @Transactional
    public void insertAllM(PayVO paVO) {
        if (paDao.insertOdt(paVO) != 1 || paDao.insertOdl(paVO) != 1
                || paDao.insertOdm(paVO) != 1) {
            throw new IllegalStateException("Order insert failed");
        }
    }

    @Transactional
    public void delAllM(String ono) {
        paDao.delOdt(ono);
        paDao.delOdl(ono);
        paDao.delOdm(ono);
    }

    @Transactional
    public int cancelOwnedOrder(String merchantUid, int memberNo) {
        if (!validMerchantUid(merchantUid) || memberNo <= 0
                || paDao.lockOwnedOrder(merchantUid, memberNo) == null) {
            return -1;
        }
        if (cancelPayment(getImportToken(), merchantUid) != 1) {
            return -1;
        }
        // Only change the order after a confirmed provider cancellation.
        if (paDao.delOdt(merchantUid) != 1 || paDao.delOdl(merchantUid) < 1
                || paDao.delOdm(merchantUid) < 1) {
            throw new IllegalStateException("Cancelled payment requires order reconciliation");
        }
        return 1;
    }

    public void confirmPay(String impUid) {
        getImportToken();
    }
}
