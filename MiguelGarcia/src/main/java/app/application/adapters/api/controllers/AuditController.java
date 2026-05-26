package app.application.adapters.api.controllers;

import app.application.adapters.api.response.ApiResponse;
import app.domain.models.OperationLog;
import app.domain.ports.out.OperationLogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping({"/api/audit", "/api/v1/auditoria"})
@RequiredArgsConstructor
public class AuditController {

    private final OperationLogPort operationLogPort;

    @GetMapping
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ApiResponse<List<OperationLog>> findAll() {

        return ApiResponse.<List<OperationLog>>builder()
                .success(true)
                .message("Registros encontrados")
                .data(operationLogPort.findAll())
                .build();
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ApiResponse<List<OperationLog>> findByUser(
            @PathVariable int userId) {

        return ApiResponse.<List<OperationLog>>builder()
                .success(true)
                .message("Registros encontrados")
                .data(operationLogPort.findByUserId(userId))
                .build();
    }

    @GetMapping("/entity/{entityId}")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ApiResponse<List<OperationLog>> findByEntity(
            @PathVariable String entityId) {

        return ApiResponse.<List<OperationLog>>builder()
                .success(true)
                .message("Registros encontrados")
                .data(operationLogPort.findByEntityId(entityId))
                .build();
    }

    @GetMapping("/action/{action}")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ApiResponse<List<OperationLog>> findByAction(
            @PathVariable String action) {

        return ApiResponse.<List<OperationLog>>builder()
                .success(true)
                .message("Registros encontrados")
                .data(operationLogPort.findByAction(action))
                .build();
    }

    @GetMapping("/range")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ApiResponse<List<OperationLog>> findByDateRange(
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end) {

        return ApiResponse.<List<OperationLog>>builder()
                .success(true)
                .message("Registros encontrados")
                .data(operationLogPort.findByDateRange(start, end))
                .build();
    }
}