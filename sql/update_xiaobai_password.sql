-- ============================================================
-- 为管理员账户 xiaobai 设置密码 12345678
-- ============================================================
-- 加密方式：MD5 + Salt
-- 盐值：xiaobaitiao
-- 加密公式：MD5(SALT + password)
-- 计算：MD5("xiaobaitiao12345678")
-- 结果：01059c753223cd004dd34f0e5e140ba2
-- ============================================================

-- 如果不存在则创建账户
INSERT INTO user (userAccount, userPassword, userName, userProfile, userRole, aiRemainNumber, balance)
SELECT 'xiaobai', '01059c753223cd004dd34f0e5e140ba2', '小白条管理员', '系统管理员', 'admin', 100, 100.00
WHERE NOT EXISTS (SELECT 1 FROM user WHERE userAccount = 'xiaobai');

-- 更新密码（如果已存在）
UPDATE user 
SET userPassword = '01059c753223cd004dd34f0e5e140ba2',
    userName = '小白条管理员',
    userRole = 'admin',
    aiRemainNumber = 100,
    balance = 100.00
WHERE userAccount = 'xiaobai';

-- 验证更新
SELECT id, userAccount, userName, userRole, aiRemainNumber, balance FROM user WHERE userAccount = 'xiaobai';