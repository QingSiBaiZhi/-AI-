package com.xiaobaitiao.springbootinit.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xiaobaitiao.springbootinit.model.entity.User;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用户服务测试
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
@SpringBootTest
public class UserServiceTest {

    @Resource
    private UserService userService;

    @Test
    void updateUserPassword() {
        // 为管理员账户 xiaobai 设置密码 12345678（使用 MD5+Salt 加密）
        String userAccount = "xiaobai";
        String userPassword = "12345678";
        
        // 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        User user = userService.getOne(queryWrapper);
        
        if (user != null) {
            // 使用与注册相同的加密方式：MD5(SALT + password)
            String salt = "xiaobaitiao"; // 使用与UserServiceImpl中相同的盐值
            String encryptPassword = DigestUtils.md5DigestAsHex((salt + userPassword).getBytes());
            
            // 更新密码
            user.setUserPassword(encryptPassword);
            boolean result = userService.updateById(user);
            
            Assertions.assertTrue(result, "密码更新失败");
            System.out.println("✅ 管理员账户 " + userAccount + " 密码已成功更新为：" + userPassword);
            System.out.println("🔐 加密后的密码：" + encryptPassword);
        } else {
            System.err.println("❌ 用户 " + userAccount + " 不存在");
            Assertions.fail("用户不存在");
        }
    }
}