package com.kdf.shardingproxy.controller;

import com.kdf.shardingproxy.model.User;
import com.kdf.shardingproxy.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/add")
    public Boolean addUser(@RequestBody User user) {
        // 获取用户信息
        userService.addUser(user);
        return true;
    }

    @GetMapping("/list")
    public List<User> list() {
        return userService.findUsers();
    }

}
