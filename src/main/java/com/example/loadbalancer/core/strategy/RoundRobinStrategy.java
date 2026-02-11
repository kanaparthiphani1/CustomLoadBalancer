package com.example.loadbalancer.core.strategy;

import com.example.loadbalancer.model.BackendInstance;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RoundRobinStrategy implements LoadBalancingStrategy{

    private final AtomicInteger counter = new AtomicInteger(0);
    @Override
    public BackendInstance select(List<BackendInstance> backendInstances) {
        if(backendInstances.isEmpty()) throw new RuntimeException("No healthy instances");

        int index = Math.abs(counter.getAndIncrement() % backendInstances.size());

        return backendInstances.get(index);
    }
}
