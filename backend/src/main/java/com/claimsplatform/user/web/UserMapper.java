package com.claimsplatform.user.web;

import com.claimsplatform.user.domain.AppUser;
import org.mapstruct.Mapper;

@Mapper
public interface UserMapper {

    UserResponse toResponse(AppUser user);
}
