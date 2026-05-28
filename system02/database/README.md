# system02 数据库初始化

后端默认连接本机 MySQL：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/system_db02
    username: root
    password: ${MYSQL_PASSWORD}
```

导入数据库：

```powershell
mysql -u root -p < .\database\schema.sql
```

初始化后可用测试账号登录：

- 账号：`test`
- 密码：`123456`

启动后端前请设置本机 MySQL 密码环境变量：

```powershell
$env:MYSQL_PASSWORD="你的MySQL密码"
```
