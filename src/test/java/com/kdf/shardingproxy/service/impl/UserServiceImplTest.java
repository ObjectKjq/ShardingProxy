package com.kdf.shardingproxy.service.impl;

import com.kdf.shardingproxy.model.User;
import com.kdf.shardingproxy.service.UserService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceImplTest {

    @Resource
    private UserService userService;

    @Test
    void addUser() {
        User user = new User();
        user.setNickname("昵称");
        user.setPassword("密码");
        user.setSex(1);
        user.setBirthday("2023-01-01");
        userService.addUser(user);

    }

    @Test
    void findUsers() {
        List<User> users = userService.findUsers();
        System.out.println(users);
    }
}