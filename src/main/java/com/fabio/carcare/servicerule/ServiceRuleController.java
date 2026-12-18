package com.fabio.carcare.servicerule;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ServiceRuleController {

    private final ServiceRuleService serviceRuleService;

    public ServiceRuleController(ServiceRuleService serviceRuleService) {
        this.serviceRuleService = serviceRuleService;
    }


    @GetMapping("/api/vehicles/{vehicleId}/service-rules")
    public List<ServiceRuleResponse> getServiceRules(@AuthenticationPrincipal Jwt jwt, @PathVariable Long vehicleId) {
        Long userId = Long.valueOf(jwt.getSubject());

        return serviceRuleService.getAll(userId, vehicleId);
    }

    @PostMapping("/api/vehicles/{vehicleId}/service-rules")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRuleResponse create(@AuthenticationPrincipal Jwt jwt,
                                      @PathVariable Long vehicleId,
                                      @Valid @RequestBody ServiceRuleRequest request){

        Long userId = Long.valueOf(jwt.getSubject());
        return serviceRuleService.create(userId, vehicleId, request);
    }

    @DeleteMapping("/api/service-rules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id) {
        Long userId = Long.valueOf(jwt.getSubject());

        serviceRuleService.delete(userId,id);
    }
}