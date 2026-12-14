# 人工智能安全知识库与风险查询平台（aisec-kb）

《人工智能安全知识库与风险查询平台设计与实现》课程设计可运行 Demo，采用 **Spring Boot 3.2 + MyBatis-Plus + PageHelper + Redis + JWT + Vue 3 + Element Plus** 前后端分离架构，代码简洁直白、中文注释清晰，便于本地联调、云端部署与答辩讲解。

---

## 一、目录结构

```text
aisec-kb/
├── sql/
│   └── schema.sql            # MySQL 8.0 建表脚本（9 张表）与初始化测试数据
├── backend/                  # Spring Boot 3.2.5 后端工程（JDK 17 + Maven）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/aisec/kb/
│       │   ├── common/       # Result / PageResult / ErrorCode
│       │   ├── config/       # WebMvc / CORS / Redis / CacheService / OpenAPI
│       │   ├── security/     # JwtUtil / AuthInterceptor / @RequireAdmin / UserContext
│       │   ├── aop/          # @AuditLog / AuditLogAspect 后台操作审计切面
│       │   ├── exception/    # BusinessException / GlobalExceptionHandler
│       │   ├── controller/   # portal（前台）与 admin（后台）控制器
│       │   ├── service/      # 核心业务逻辑与定时浏览量刷库任务
│       │   ├── mapper/       # MyBatis-Plus Mapper 接口
│       │   └── model/        # entity / dto / vo
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           ├── application-prod.yml
│           └── mapper/*.xml  # MyBatis 动态 SQL（多标签 EXISTS、联表检索）
├── frontend/                 # Vue 3 + Vite + Element Plus 前端工程（纯 JS，无 Pinia）
└── README.md
```

---

## 二、预置演示账号

导入 `sql/schema.sql` 后即可直接使用以下账号登录（密码均采用 BCrypt 加密存储）：

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 可访问前台及后台管理系统（文章/风险/评论审核/附件/审计日志） |
| 普通用户 | `user` | `user123` | 可在前台检索知识库、查询风险卡片、下载文档、发表评论与查看审核进度 |

---

## 三、本地启动步骤

### 1. 环境要求
- JDK 17+
- Maven 3.8+
- Node.js 18+ & npm
- MySQL 8.0+
- Redis 6.0+（可选：若本地未启动 Redis，后端 `CacheService` 会自动降级直连数据库，不影响基础功能演示；开启 Redis 后自动启用缓存与浏览量定时刷库）

### 2. 初始化数据库
1. 启动本机 MySQL 8.0 服务。
2. 执行建表与初始化数据脚本：
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
3. 根据你的本机 MySQL / Redis 账号密码，修改 `backend/src/main/resources/application-dev.yml`（默认连接 `127.0.0.1:3306/aisec_kb`，用户名 `root`，密码 `123456`），或通过环境变量 `DB_USER` / `DB_PASSWORD` / `REDIS_HOST` 覆盖。

### 3. 启动后端服务
```bash
cd backend
mvn spring-boot:run
```
- 后端默认端口：`http://localhost:8080`
- Knife4j 接口文档：`http://localhost:8080/doc.html`

### 4. 启动前端开发服务
```bash
cd frontend
npm install
npm run dev
```
- 前端访问地址：`http://localhost:5173`
- Vite 开发服务器已内置将 `/api` 代理到 `http://localhost:8080`，无跨域困扰。

---

## 四、云服务器部署参考（Nginx 反向代理）

### 1. 打包前后端
```bash
# 后端打 JAR 包
cd backend && mvn clean package -DskipTests
# 生成 target/aisec-kb-backend-1.0.0.jar

# 前端构建静态资源
cd frontend && npm run build
# 生成 dist/ 目录
```

### 2. 启动后端（生产配置）
```bash
export DB_HOST=127.0.0.1
export DB_USER=aisec_user
export DB_PASSWORD='YourStrongDbPassword!'
export AISEC_JWT_SECRET='ReplaceWithAtLeast32BytesRandomSecretKey!'
export AISEC_UPLOAD_DIR=/data/aisec-kb/uploads

nohup java -jar aisec-kb-backend-1.0.0.jar --spring.profiles.active=prod > app.log 2>&1 &
```

### 3. Nginx 配置示例
将前端 `dist/` 上传至 `/var/www/aisec-kb/dist`，并在 `/etc/nginx/conf.d/aisec-kb.conf` 中配置：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 允许上传最大 25MB 附件
    client_max_body_size 25M;

    # 前端 Vue 3 SPA 静态资源
    location / {
        root /var/www/aisec-kb/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # 反向代理后端接口（前端 axios baseURL 为 /api，无需修改代码）
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

重载 Nginx：`nginx -t && systemctl reload nginx`。
