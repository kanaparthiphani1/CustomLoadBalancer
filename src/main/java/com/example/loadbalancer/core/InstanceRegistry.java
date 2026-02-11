package com.example.loadbalancer.core;

import com.example.loadbalancer.model.BackendInstance;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InstanceRegistry {
    private final ConcurrentHashMap<String, BackendInstance> instances = new ConcurrentHashMap<>();

    public void addInstance(BackendInstance instance) {
        instances.put(instance.getId(),instance);
    }

    public void deregisterInstance(String id) {
        instances.remove(id);
    }

    public List<BackendInstance> getHealthyInstances() {
        return instances.values().stream().filter(backendInstance -> backendInstance.isHealthy()).toList();
    }

    public List<BackendInstance> getAll(){
        return instances.values().stream().toList();
    }

}
