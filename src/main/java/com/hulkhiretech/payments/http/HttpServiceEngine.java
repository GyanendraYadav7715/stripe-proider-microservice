package com.hulkhiretech.payments.http;


import com.hulkhiretech.payments.config.StripeConfig;
import com.hulkhiretech.payments.exception.StripeProviderException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;


@Slf4j
@Component
@RequiredArgsConstructor
public class HttpServiceEngine {
    private  final StripeConfig stripeConfig;


    public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {
        log.info("Making HTTP call to Stripe API with base URL");

        try {
            return stripeConfig.stripeRestClient()
                    .method(httpRequest.getMethod())
                    .uri(httpRequest.getUrl())
                    .headers((HttpHeaders t)-> t.addAll(httpRequest.getHttpHeaders()))
                    .body(httpRequest.getBody())
                    .retrieve()
                    .toEntity(String.class);

        }catch (HttpClientErrorException | HttpServerErrorException ex) {
            log.error("HTTP error occurred while calling Stripe API: Status code {}, Response body: {}", ex.getStatusCode(), ex.getResponseBodyAsString(),ex);

            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
         } catch (Exception ex) {
            //when we are not get any response from stripe api,Network issue or any other issue
            log.error("An error occurred while calling Stripe API: {}",ex.getMessage(),ex);
            throw new StripeProviderException(null,"3002","Error occurred while communicating with stripe api Please try again later",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}