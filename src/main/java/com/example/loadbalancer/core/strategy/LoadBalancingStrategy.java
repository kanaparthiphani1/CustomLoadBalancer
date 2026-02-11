package com.example.loadbalancer.core.strategy;

import com.example.loadbalancer.model.BackendInstance;

import java.util.List;

public interface LoadBalancingStrategy {
    BackendInstance select(List<BackendInstance> backendInstances);
}
