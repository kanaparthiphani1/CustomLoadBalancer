package com.example.loadbalancer.controllers;

import com.example.loadbalancer.core.InstanceRegistry;
import com.example.loadbalancer.core.strategy.LoadBalancingStrategy;
import com.example.loadbalancer.model.BackendInstance;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
public class ProxyController {

    private final InstanceRegistry instanceRegistry;
    @Qualifier("roundRobinStrategy")
    private final LoadBalancingStrategy balancingStrategy;
    private final HttpClient httpClient;

    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailers",
            "transfer-encoding",
            "upgrade"
    );

    @RequestMapping("/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request, @RequestBody(required = false) byte[] body) throws Exception {

        List<BackendInstance> healthy = instanceRegistry.getHealthyInstances();

        BackendInstance selectedInstance= balancingStrategy.select(healthy);

        selectedInstance.getActiveConnections().incrementAndGet();

        try{
            URI uri = URI.create(selectedInstance.getBaseUrl() + request.getRequestURI());

            HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                    .method(request.getMethod(),
                            body != null
                                    ? HttpRequest.BodyPublishers.ofByteArray(body)
                                    : HttpRequest.BodyPublishers.noBody());



            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {

                String headerName = headerNames.nextElement();

                if (!HOP_BY_HOP_HEADERS.contains(headerName.toLowerCase())) {

                    Enumeration<String> values = request.getHeaders(headerName);
                    while (values.hasMoreElements()) {
                        builder.header(headerName, values.nextElement());
                    }
                }
            }

            HttpResponse<byte[]> backendResponse =
                    httpClient.send(
                            builder.build(),
                            HttpResponse.BodyHandlers.ofByteArray()
                    );

            HttpHeaders responseHeaders = new HttpHeaders();

            backendResponse.headers().map().forEach((key, values) -> {
                if (!HOP_BY_HOP_HEADERS.contains(key.toLowerCase())) {
                    for (String value : values) {
                        responseHeaders.add(key, value);
                    }
                }
            });

            return new ResponseEntity<>(
                    backendResponse.body(),
                    responseHeaders,
                    HttpStatus.valueOf(backendResponse.statusCode())
            );

        } finally {
            selectedInstance.getActiveConnections().decrementAndGet();
        }
    }


}
