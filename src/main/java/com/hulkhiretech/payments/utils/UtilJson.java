package com.hulkhiretech.payments.utils; 

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payments.pojo.CheckoutSessionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Utility component for converting between JSON strings and Java objects.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UtilJson {

    private final ObjectMapper objectMapper;

    /**
     * Converts the provided JSON string into an instance of the requested class type.
     *
     * @param jsonString JSON payload to deserialize; ignored if null or blank
     * @param clazz      class to instantiate
     * @param <T>        target object type
     * @return deserialized object or {@code null} if input is invalid or parsing fails
     */
    public <T> T convertJsonToObject(String jsonString, Class<T> clazz) {
        if (jsonString == null || jsonString.isBlank() || clazz == null) {
            log.warn("convertJsonToObject received invalid input: jsonString empty? {} | clazz: {}",
                    jsonString == null || jsonString.isBlank(), clazz);
            return null;
        }
        try {
            return objectMapper.readValue(jsonString, clazz);
        } catch (IllegalArgumentException | IOException ex) {
            log.error("Failed to convert JSON to {}", clazz, ex);
            return null;
        }
    }

    /**
     * Converts the provided Java object into a pretty-printed JSON string.
     *
     * @param object                       object to serialize
     * @param checkoutSessionResponseClass
     * @return JSON representation or {@code null} if the object is null or serialization fails
     */
    public String convertObjectToJson(Object object, Class<CheckoutSessionResponse> checkoutSessionResponseClass) {
        if (object == null) {
            log.warn("convertObjectToJson received null object");
            return null;
        }
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (JsonProcessingException ex) {
            log.error("Failed to convert object of type {} to JSON", object.getClass(), ex);
            return null;
        }
    }
}



