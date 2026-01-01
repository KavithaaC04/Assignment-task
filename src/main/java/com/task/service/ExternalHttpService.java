package com.task.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ExternalHttpService {

    private static final Logger log =
            LoggerFactory.getLogger(ExternalHttpService.class);

    private final WebClient webClient;

    public ExternalHttpService(WebClient webClient) {
        this.webClient = webClient;
    }

    public void call(String url) {
        try {
            webClient.get()
                    .uri(url)
                    .retrieve()
                    .toBodilessEntity()
                    .doOnSuccess(res ->
                            log.info("Called endpoint={} status={}",
                                    url, res.getStatusCode()))
                    .block();
        } catch (Exception ex) {
            log.error("HTTP call failed for {}", url, ex);
            throw ex;
        }
    }
}
