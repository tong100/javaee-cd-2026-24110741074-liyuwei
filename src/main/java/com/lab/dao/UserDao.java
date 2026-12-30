package com.lab.dao;

import com.lab.entity.User;

/**
 * UserDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface UserDao {

    User login(String username, String password);

}
