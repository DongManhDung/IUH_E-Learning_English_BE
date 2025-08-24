package com.fit.userservice.mapper;


import com.fit.userservice.dto.request.RoleRequest;
import com.fit.userservice.dto.request.RoleUpdateRequest;
import com.fit.userservice.dto.response.RoleResponse;
import com.fit.userservice.entity.Role;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions",ignore = true)
    Role toRole(RoleRequest request);

        RoleResponse toRoleResponse(Role role);
    @Mapping(target = "permissions", ignore = true)
        @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
        void updateRole(RoleUpdateRequest request, @MappingTarget Role role);
}
