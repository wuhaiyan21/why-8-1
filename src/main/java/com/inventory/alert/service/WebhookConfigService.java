package com.inventory.alert.service;

import com.inventory.alert.entity.WebhookConfig;
import com.inventory.alert.repository.WebhookConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WebhookConfigService {

    @Autowired
    private WebhookConfigRepository webhookConfigRepository;

    public List<WebhookConfig> findAll() {
        return webhookConfigRepository.findAll();
    }

    public List<WebhookConfig> findActiveWebhooks() {
        return webhookConfigRepository.findByIsActiveTrue();
    }

    public Optional<WebhookConfig> findById(Long id) {
        return webhookConfigRepository.findById(id);
    }

    public WebhookConfig save(WebhookConfig webhookConfig) {
        return webhookConfigRepository.save(webhookConfig);
    }

    public void deleteById(Long id) {
        webhookConfigRepository.deleteById(id);
    }
}
