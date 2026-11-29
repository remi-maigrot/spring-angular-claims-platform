package com.claimsplatform.user.web;

import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.service.UserQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
public class CurrentUserController {

    private final UserQueryService userQueryService;
    private final UserMapper userMapper;

    public CurrentUserController(UserQueryService userQueryService, UserMapper userMapper) {
        this.userQueryService = userQueryService;
        this.userMapper = userMapper;
    }

    @GetMapping("/me")
    @Operation(summary = "Profile of the authenticated user")
    public UserResponse me(AuthenticatedUser user) {
        return userMapper.toResponse(userQueryService.getById(user.id()));
    }
}
