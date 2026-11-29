package com.claimsplatform.followup.web;

import com.claimsplatform.followup.batch.DocumentsFollowUpLauncher;
import com.claimsplatform.followup.batch.FollowUpExecutionReport;
import com.claimsplatform.followup.batch.FollowUpTrigger;
import com.claimsplatform.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/admin/follow-up/executions")
@Tag(name = "Administration")
public class FollowUpAdminController {

    private final DocumentsFollowUpLauncher launcher;

    public FollowUpAdminController(DocumentsFollowUpLauncher launcher) {
        this.launcher = launcher;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Run the documents follow-up job now and return its execution report")
    public FollowUpExecutionReport run(AuthenticatedUser admin) {
        return launcher.run(FollowUpTrigger.MANUAL, admin.email());
    }

    @GetMapping
    @Operation(summary = "Most recent executions of the documents follow-up job")
    public List<FollowUpExecutionReport> recent(@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return launcher.recentExecutions(limit);
    }
}
