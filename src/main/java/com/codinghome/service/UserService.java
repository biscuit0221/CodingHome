package com.codinghome.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.codinghome.dto.UserCreateDTO;
import com.codinghome.vo.UserVO;

public interface UserService {

    UserVO createUser(UserCreateDTO dto);

    UserVO getUserById(Long id);

    Page<UserVO> listUsers(Integer page, Integer size);

    UserVO updateUser(Long id, UserCreateDTO dto);

    void deleteUser(Long id);
}