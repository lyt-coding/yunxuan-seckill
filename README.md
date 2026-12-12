# 云选秒杀

基于 RuoYi-Vue 二次开发的秒杀交易系统，后端使用 Spring Boot 4 + Spring Security + JWT + MyBatis + MySQL + Redis，前端使用 Vue3 + Element Plus。

## 功能

- 登录鉴权：验证码、BCrypt 密码、JWT + Redis 登录态、RBAC 菜单/按钮权限
- 秒杀商品管理：分页查询、新增、修改、上下架、库存调整、删除保护
- 秒杀大厅：进行中/即将开始商品、倒计时、立即秒杀
- 秒杀订单：我的订单、模拟支付、后台订单查询与取消
- 库存一致性：Redis 预扣库存、订单唯一索引兜底、超时取消回补、启动重建

## 秒杀核心设计

1. Redis Lua 原子完成：重复购买校验、库存校验、`DECR` 扣减、`SADD` 记录用户；
2. MySQL `seckill_order` 生成列 `active_flag` + 唯一索引，防止并发重复下单；
3. 待支付订单 15 分钟未支付，定时任务条件取消并回补 Redis 库存；
4. 启动时按“总库存 - 有效订单”重建 Redis 库存和已购用户集合；
5. 订单插入失败时回补 Redis，进程异常时由启动重建兜底。

## 技术栈

- Java 17、Spring Boot 4.1.2
- Spring Security、JWT、MyBatis、Druid
- MySQL 8、Redis
- Vue 3、Element Plus、Pinia、Vite

## 目录

```text
ruoyi-admin       启动模块、秒杀 Controller
ruoyi-framework   Security/JWT/数据源配置
ruoyi-system      用户角色菜单 + 秒杀业务
ruoyi-common      公共工具
ruoyi-ui          Vue3 前端
sql               系统表与业务表 SQL
```

## 快速启动

### 1. 数据库

创建数据库 `seckill`，依次导入：

```text
sql/ry_20261117.sql   RuoYi 系统表
sql/seckill.sql       秒杀业务表、菜单和示例商品
```

### 2. 后端配置

复制配置模板：

```bash
cp ruoyi-admin/src/main/resources/application-druid.example.yml \
   ruoyi-admin/src/main/resources/application-druid.yml
```

修改 `application-druid.yml` 中的 MySQL 地址、账号和密码；Redis 地址在 `application.yml` 中配置。

### 3. 启动后端

```bash
mvn -pl ruoyi-admin spring-boot:run
```

默认端口：`8080`。

### 4. 启动前端

```bash
cd ruoyi-ui
npm install
npm run dev
```

默认访问：`http://localhost`。

## 演示账号

- 管理员：`admin / admin123`
- 秒杀用户：`seckill / admin123`

## 说明

- 项目为学习/演示项目，支付为模拟支付；
- 秒杀链路未引入 MQ，Redis 扣减成功后同步落单，失败手动补偿；
- `application-druid.yml`、日志、`node_modules`、`target` 等本地文件不会提交到仓库。
