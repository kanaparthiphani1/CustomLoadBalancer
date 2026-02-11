package com.example.loadbalancer.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.atomic.AtomicInteger;

@Getter
@Setter
@Builder
public class BackendInstance {
    private String id;
    private String host;
    private int port;

    private volatile boolean healthy;

    private AtomicInteger activeConnections = new AtomicInteger(0);

    public String getBaseUrl() {
        return "http://" + host + ":" + port;
    }
}
