package com.lab.dao.impl;

import com.lab.dao.UserDao;
import com.lab.entity.User;
import com.lab.util.DBUtil;
import com.lab.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDaoImpl implements UserDao {

    /**
     * 登录校验：先按「加盐摘要」比对；未命中时兼容旧库的明文密码，
     * 命中后自动把该账号升级为摘要存储，旧库无需任何手工迁移。
     */
    public User login(String username, String password) {
        String hashed = PasswordUtil.hash(password);
        User user = query(username, hashed);
        if (user == null) {
            user = query(username, password);
            if (user != null) {
                upgradePassword(user.getUid(), hashed);
            }
        }
        return user;
    }

    private User query(String username, String storedPassword) {
        String sql = "SELECT * FROM user WHERE username=? AND password=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, storedPassword);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUid(rs.getInt("uid"));
                    user.setUsername(rs.getString("username"));
                    // 密码摘要不写入 Session 中的用户对象
                    user.setRole(rs.getInt("role"));
                    user.setName(rs.getString("name"));
                    return user;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 数据库层面失败不能伪装成「账号密码错误」，抛给上层展示真实原因
            throw new RuntimeException("数据库访问失败：" + e.getMessage(), e);
        }
        return null;
    }

    private void upgradePassword(Integer uid, String hashed) {
        String sql = "UPDATE user SET password=? WHERE uid=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, hashed);
            pstmt.setInt(2, uid);
            pstmt.executeUpdate();
        } catch (Exception e) {
            // 升级失败不影响本次登录，下次登录会再尝试
            e.printStackTrace();
        }
    }
}
