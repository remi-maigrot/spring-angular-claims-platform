package com.claimsplatform.user.web;

import com.claimsplatform.common.web.PageResponse;
import com.claimsplatform.common.web.SortWhitelist;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.Role;
import com.claimsplatform.user.service.CreateUserCommand;
import com.claimsplatform.user.service.UpdateUserCommand;
import com.claimsplatform.user.service.UserAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@Tag(name = "Administration")
public class AdminUserController {

    private static final Set<String> SORTABLE = Set.of("lastName", "email", "role", "createdAt");

    private final UserAdministrationService administrationService;
    private final UserMapper userMapper;

    public AdminUserController(UserAdministrationService administrationService, UserMapper userMapper) {
        this.administrationService = administrationService;
        this.userMapper = userMapper;
    }

    @GetMapping
    @Operation(summary = "Search user accounts")
    public PageResponse<UserResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled,
            @ParameterObject @PageableDefault(size = 20, sort = "lastName") Pageable pageable) {
        var page = administrationService.search(search, role, enabled, SortWhitelist.check(pageable, SORTABLE));
        return PageResponse.of(page, userMapper::toResponse);
    }

    @PostMapping
    @Operation(summary = "Create an account with an initial password")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request, AuthenticatedUser admin) {
        var user = administrationService.create(
                new CreateUserCommand(
                        request.email(), request.firstName(), request.lastName(), request.role(), request.password()),
                admin);
        return ResponseEntity.created(URI.create("/api/admin/users/" + user.getId()))
                .body(userMapper.toResponse(user));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update an account's identity, role and activation")
    public UserResponse update(
            @PathVariable long userId, @Valid @RequestBody UpdateUserRequest request, AuthenticatedUser admin) {
        var user = administrationService.update(
                userId,
                new UpdateUserCommand(request.firstName(), request.lastName(), request.role(), request.enabled()),
                admin);
        return userMapper.toResponse(user);
    }
}
