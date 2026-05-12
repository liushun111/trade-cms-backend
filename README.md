# 外贸公司官网 Java 后端

基于需求文档实现的轻量 CMS 后端，技术栈为 Spring Boot 3、Spring Security、Spring Data JPA、H2。适合先做官网前台和后台管理的 API 对接，后续可平滑替换 MySQL、对象存储和邮件服务。

## 运行

```bash
cd trade-cms-backend
mvn spring-boot:run
```

默认地址：

```text
http://localhost:8080
```

H2 控制台：

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:file:./data/trade-cms
User: sa
Password: 留空
```

后台初始账号：

```text
admin / admin123
```

## 主要能力

- 前台公开接口：首页、站点配置、页面内容、产品分类、产品列表/详情、解决方案、新闻、询盘提交。
- 后台接口：JWT 登录、数据看板、产品管理、产品分类、内容页面、解决方案、新闻、询盘跟进、文件上传、站点配置、用户与角色管理。
- 安全：后台接口 Bearer Token 保护，密码 BCrypt 加密，基础角色控制，上传格式限制，操作审计日志。
- 数据：启动时自动初始化角色、管理员、站点配置、页面、示例产品、新闻和解决方案。

## API 概览

公开接口：

```text
GET  /api/public/home
GET  /api/public/site-config
GET  /api/public/pages/{HOME|ABOUT|CONTACT|ADVANTAGE|CERTIFICATION|CUSTOMER}
GET  /api/public/product-categories
GET  /api/public/products?q=&categoryId=&page=&size=
GET  /api/public/products/{slug}
GET  /api/public/solutions
GET  /api/public/solutions/{slug}
GET  /api/public/news
GET  /api/public/news/{slug}
POST /api/public/inquiries
```

后台接口：

```text
POST /api/auth/login
GET  /api/admin/dashboard
GET/POST/PUT/DELETE /api/admin/catalog/products
GET/POST/PUT/DELETE /api/admin/catalog/categories
GET/POST/PUT/DELETE /api/admin/content/pages
GET/POST/PUT/DELETE /api/admin/content/solutions
GET/POST/PUT/DELETE /api/admin/content/news
GET/PATCH /api/admin/inquiries
GET/POST/DELETE /api/admin/files
GET/PUT /api/admin/system/config
GET/POST/PUT/DELETE /api/admin/system/roles
GET/POST/PUT/PATCH /api/admin/system/users
```

登录示例：

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}'
```

使用返回的 `token`：

```bash
curl http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer <token>"
```
