package com.hulkhiretech.payments.constant;


public class Constant {
    private Constant() {
        // Private constructor to prevent instantiation
    }
    public static final String MODE = "payment";
    public static final String SUCCESS_URL = "https://yourapp.com/success";
    public static final String CANCEL_URL = "https://yourapp.com/cancel";
    public static final String CURRENCY = "INR";

    public static final String FORM_MODE_KEY = "mode";
    public static final String FORM_SUCCESS_URL_KEY = "success_url";
    public static final String FORM_CANCEL_URL_KEY = "cancel_url";

    public static final String LINE_ITEMS_BASE_KEY = "line_items";
    public static final String LINE_ITEM_PRICE_DATA_CURRENCY_KEY = "[price_data][currency]";
    public static final String LINE_ITEM_PRICE_DATA_UNIT_AMOUNT_KEY = "[price_data][unit_amount]";
    public static final String LINE_ITEM_PRICE_DATA_PRODUCT_NAME_KEY = "[price_data][product_data][name]";
    public static final String LINE_ITEM_QUANTITY_KEY = "[quantity]";
}
