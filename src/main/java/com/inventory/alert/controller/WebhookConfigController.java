package com.inventory.alert.controller;

import com.inventory.alert.dto.WebhookConfigRequest;
import com.inventory.alert.entity.WebhookConfig;
import com.inventory.alert.service.WebhookConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookConfigController {

    @Autowired
    private WebhookConfigService webhookConfigService;

    @GetMapping
    public List<WebhookConfig> findAll() {
        return webhookConfigService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WebhookConfig> findById(@PathVariable Long id) {
        return webhookConfigService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody WebhookConfigRequest request) {
        if (request.getUrl() == null || request.getUrl().isEmpty()) {
            return ResponseEntity.badRequest().body("Webhook URL不能为空");
        }

        WebhookConfig config = new WebhookConfig();
        config.setUrl(request.getUrl());
        config.setDescription(request.getDescription());
        config.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        return ResponseEntity.ok(webhookConfigService.save(config));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody WebhookConfigRequest request) {
        return webhookConfigService.findById(id)
                .map(config -> {
                    if (request.getUrl() != null) {
                        config.setUrl(request.getUrl());
                    }
                    if (request.getDescription() != null) {
                        config.setDescription(request.getDescription());
                    }
                    if (request.getIsActive() != null) {
                        config.setIsActive(request.getIsActive());
                    }
                    return ResponseEntity.ok(webhookConfigService.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (webhookConfigService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        webhookConfigService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
