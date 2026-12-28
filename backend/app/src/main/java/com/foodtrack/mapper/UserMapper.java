package com.foodtrack.mapper;

import com.foodtrack.dto.auth.LoginResponse;
import com.foodtrack.dto.auth.RegisterResponse;
import com.foodtrack.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    RegisterResponse toRegisterResponse(User user);

    LoginResponse.UserInfo toUserInfo(User user);
}