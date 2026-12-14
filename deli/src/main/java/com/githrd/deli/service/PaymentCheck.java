package com.githrd.deli.service;

/**
 * Legacy compatibility facade. Keep payment credentials and HTTP handling
 * in PayService rather than maintaining a second implementation.
 */
public class PaymentCheck {
    private final PayService payment = new PayService();

    public static final String IMPORT_TOKEN_URL = PayService.IMPORT_TOKEN_URL;
    public static final String IMPORT_PAYMENTINFO_URL = PayService.IMPORT_PAYMENTINFO_URL;
    public static final String IMPORT_CANCEL_URL = PayService.IMPORT_CANCEL_URL;
    public static final String IMPORT_PREPARE_URL = PayService.IMPORT_PREPARE_URL;

    public String getImportToken() {
        return payment.getImportToken();
    }

    public int cancelPayment(String token, String merchantUid) {
        return payment.cancelPayment(token, merchantUid);
    }

    public String getAmount(String token, String merchantUid) {
        return payment.getAmount(token, merchantUid);
    }

    public void setHackCheck(String amount, String merchantUid, String token) {
        payment.setHackCheck(amount, merchantUid, token);
    }
}
