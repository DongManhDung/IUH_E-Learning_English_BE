package com.fit.userservice.mapper;


import com.fit.userservice.dto.request.RoleRequest;
import com.fit.userservice.dto.request.UserCreationRequest;
import com.fit.userservice.dto.request.UserUpdateRequest;
import com.fit.userservice.dto.response.RoleResponse;
import com.fit.userservice.dto.response.UserResponse;
import com.fit.userservice.entity.Role;
import com.fit.userservice.entity.User;
import org.mapstruct.*;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "roles", ignore = true)
    User toUser(UserCreationRequest request);

    UserResponse toUserResponse(User user);


    @Mapping(target = "roles", ignore = true)
    @Mapping(source = "avatarurl", target = "avatarurl", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}