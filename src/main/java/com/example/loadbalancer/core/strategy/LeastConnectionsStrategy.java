package com.example.loadbalancer.core.strategy;

import com.example.loadbalancer.model.BackendInstance;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class LeastConnectionsStrategy implements LoadBalancingStrategy{

    @Override
    public BackendInstance select(List<BackendInstance> backendInstances) {
        return backendInstances.stream().min(Comparator.comparing(i->i.getActiveConnections().get())).orElseThrow();
    }
}
