package com.example.Auth.Service.mapper;

import com.example.Auth.Service.dto.UserResponse;
import com.example.Auth.Service.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

}

