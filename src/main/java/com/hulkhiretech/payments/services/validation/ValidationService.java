package com.hulkhiretech.payments.services.validation;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.dto.CreatePaymentRequest;
import com.hulkhiretech.payments.dto.LineItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
public class ValidationService {

    private static final Pattern URL_PATTERN = Pattern.compile("^https?://.+", Pattern.CASE_INSENSITIVE);

    public void isVaild(CreatePaymentRequest createPaymentRequest) {
        if (createPaymentRequest == null) {
            log.warn("CreatePaymentRequest is null");
            throw buildException(ErrorCodeEnum.REQUEST_BODY_REQUIRED);
        }
        if (isBlank(createPaymentRequest.getSuccessUrl())) {
            log.warn("successUrl is blank");
            throw buildException(ErrorCodeEnum.SUCCESS_URL_REQUIRED);
        }
        if (!isValidUrl(createPaymentRequest.getSuccessUrl())) {
            log.warn("successUrl is invalid: {}", createPaymentRequest.getSuccessUrl());
            throw buildException(ErrorCodeEnum.SUCCESS_URL_INVALID);
        }
        if (isBlank(createPaymentRequest.getCancelUrl())) {
            log.warn("cancelUrl is blank");
            throw buildException(ErrorCodeEnum.CANCEL_URL_REQUIRED);
        }
        if (!isValidUrl(createPaymentRequest.getCancelUrl())) {
            log.warn("cancelUrl is invalid: {}", createPaymentRequest.getCancelUrl());
            throw buildException(ErrorCodeEnum.CANCEL_URL_INVALID);
        }
        List<LineItem> lineItems = createPaymentRequest.getLineItems();
        if (lineItems == null || lineItems.isEmpty()) {
            log.warn("lineItems missing in request");
            throw buildException(ErrorCodeEnum.LINE_ITEM_REQUIRED);
        }
        for (int index = 0; index < lineItems.size(); index++) {
            LineItem lineItem = lineItems.get(index);
            validateLineItem(lineItem, index);
        }
    }

    private void validateLineItem(LineItem lineItem, int index) {
        if (lineItem == null) {
            log.warn("Line item at index {} is null", index);
            throw buildException(ErrorCodeEnum.LINE_ITEM_NULL);
        }
        if (isBlank(lineItem.getCurrency())) {
            log.warn("Currency missing for line item {}", index);
            throw buildException(ErrorCodeEnum.CURRENCY_REQUIRED);
        }
        if (isBlank(lineItem.getProductName())) {
            log.warn("Product name missing for line item {}", index);
            throw buildException(ErrorCodeEnum.PRODUCT_NAME_REQUIRED);
        }
        if (lineItem.getUnitAmount() <= 0) {
            log.warn("Unit amount invalid for line item {}", index);
            throw buildException(ErrorCodeEnum.UNIT_AMOUNT_INVALID);
        }
        if (lineItem.getQuantity() <= 0) {
            log.warn("Quantity invalid for line item {}", index);
            throw buildException(ErrorCodeEnum.QUANTITY_INVALID);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isValidUrl(String url) {
        return url != null && URL_PATTERN.matcher(url).matches();
    }

    private StripeProviderException buildException(ErrorCodeEnum errorCodeEnum) {
        return new StripeProviderException(
                errorCodeEnum.getMessage(),
                errorCodeEnum.getCode(),
                errorCodeEnum.getMessage(),
                errorCodeEnum.getHttpStatus()
        );
    }
}
