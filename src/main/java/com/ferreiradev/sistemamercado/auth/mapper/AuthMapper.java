package com.ferreiradev.sistemamercado.auth.mapper;

import com.ferreiradev.sistemamercado.auth.dto.AdminResponse;
import com.ferreiradev.sistemamercado.user.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthMapper {
   AdminResponse toAdminResponse(User user);
}
