package com.kdf.shardingproxy.service.impl;

import com.kdf.shardingproxy.mapper.UserMapper;
import com.kdf.shardingproxy.model.User;
import com.kdf.shardingproxy.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public void addUser(User user) {
        userMapper.addUser(user);
    }

    @Override
    public List<User> findUsers() {
        return userMapper.findUsers();
    }

}
