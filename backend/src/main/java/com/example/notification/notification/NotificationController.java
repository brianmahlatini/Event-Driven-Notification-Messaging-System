package com.example.notification.notification;

import com.example.notification.notification.NotificationDtos.CreateNotificationRequest;
import com.example.notification.notification.NotificationDtos.NotificationResponse;
import com.example.notification.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    private final NotificationMapper mapper;

    public NotificationController(NotificationService notificationService, NotificationMapper mapper) {
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @PostMapping
    NotificationResponse create(
            @Valid @RequestBody CreateNotificationRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return mapper.toResponse(notificationService.create(request, principal.getUsername()));
    }

    @GetMapping
    List<NotificationResponse> mine(@AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.listMine(principal.id()).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    List<NotificationResponse> all() {
        return notificationService.listAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    NotificationResponse one(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        boolean admin = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return mapper.toResponse(notificationService.getVisible(id, principal.id(), admin));
    }
}
