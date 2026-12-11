package com.ferreiradev.sistemamercado.user.mapper;

import com.ferreiradev.sistemamercado.user.dto.UserResponse;
import com.ferreiradev.sistemamercado.user.User;
import com.ferreiradev.sistemamercado.user.dto.UserStatusResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

   UserResponse toResponse(User user);

   UserStatusResponse toStatusResponse(User user);

}
