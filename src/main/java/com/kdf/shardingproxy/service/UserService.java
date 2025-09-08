package com.kdf.shardingproxy.service;


import com.kdf.shardingproxy.model.User;

import java.util.List;

public interface UserService {

    void addUser(User user);

    List<User> findUsers();

}
