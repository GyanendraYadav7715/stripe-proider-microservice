package com.hulkhiretech.payments.services.helper;

import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.dto.CreatePaymentRequest;
import com.hulkhiretech.payments.dto.LineItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;

@Service
public class CreatePaymentHelper {


    @Value("${stripe.api.key}")
    private String stripeKey;
    @Value("${stripe.api.url}")
    private String stripeUrl;

    public HttpRequest prepareStripeCreateSessionRequest(CreatePaymentRequest createPaymentRequest) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBasicAuth( stripeKey,
                ""
        );
        httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // ✅ Form Data
        MultiValueMap<String, String> formData = platformData(createPaymentRequest);

        // ✅ HTTP Request
        HttpRequest httpRequest = new HttpRequest();
        httpRequest.setMethod(HttpMethod.POST);
        httpRequest.setUrl(stripeUrl);
        httpRequest.setHttpHeaders(httpHeaders);
        httpRequest.setBody(formData);
        return httpRequest;
    }

    private MultiValueMap<String, String> platformData(CreatePaymentRequest createPaymentRequest) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add(Constant.FORM_MODE_KEY, Constant.MODE);
        formData.add(Constant.FORM_SUCCESS_URL_KEY, createPaymentRequest.getSuccessUrl());
        formData.add(Constant.FORM_CANCEL_URL_KEY, createPaymentRequest.getCancelUrl());

        List<LineItem> items = createPaymentRequest.getLineItems();

        for (int i = 0; i < items.size(); i++) {
            LineItem item = items.get(i);
            String baseKey = Constant.LINE_ITEMS_BASE_KEY + "[" + i + "]";

            formData.add(baseKey + Constant.LINE_ITEM_PRICE_DATA_CURRENCY_KEY, item.getCurrency());
            formData.add(baseKey + Constant.LINE_ITEM_PRICE_DATA_UNIT_AMOUNT_KEY, String.valueOf(item.getUnitAmount()));
            formData.add(baseKey + Constant.LINE_ITEM_PRICE_DATA_PRODUCT_NAME_KEY, item.getProductName());
            formData.add(baseKey + Constant.LINE_ITEM_QUANTITY_KEY, String.valueOf(item.getQuantity()));
        }
        return formData;
    }


}
