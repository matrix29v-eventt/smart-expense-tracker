package com.smartexpense.mapper;

import com.smartexpense.dto.UserInfoResponse;
import com.smartexpense.entity.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserInfoResponse toUserInfoResponse(User user);

    List<UserInfoResponse> toUserInfoResponseList(List<User> users);
}
