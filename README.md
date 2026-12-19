# 人工智能安全知识库与风险查询平台（aisec-kb）

《人工智能安全知识库与风险查询平台设计与实现》课程设计可运行 Demo，采用 **Spring Boot 3.2 + MyBatis-Plus + PageHelper + Redis + JWT + Vue 3 + Element Plus** 前后端分离架构，代码简洁直白、中文注释清晰，便于本地联调、云端部署与答辩讲解。

---

## 一、目录结构

```text
JAVA/
├── docker-compose.yml        # WSL2 / Docker 一键启停 MySQL 8.0 + Redis 7
├── sql/
│   └── schema.sql            # MySQL 8.0 建表脚本（10 张表，已声明 utf8mb4）与初始化测试数据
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
| 管理员 | `admin` | `admin123` | 可访问前台及后台管理系统（文章审核/风险/评论管理/审计日志） |
| 普通用户 | `user` | `user123` | 可在前台检索知识库、查询风险卡片、投稿、点赞、发表评论与查看个人主页 |

---

## 投稿与互动

- 登录后可在「投稿」填写正文或导入 UTF-8 的 TXT、MD 文件。管理员在「文章管理」筛选待审核投稿，点击标题预览后通过或驳回。
- 在投稿或后台文章编辑页点击「添加附件」，可选择 PDF、DOC、DOCX、MD 文件并设置类型。单个文件最多 20 MB，整次请求最多 25 MB。附件和文章一起保存，未发布时仅作者和管理员可查看。PDF 和 MD 支持预览。
- 移除旧附件可以在保存前撤销。保存移除操作或删除文章后，对应附件文件会永久删除。
- 点击用户名可查看其已发布文章。个人主页还提供自己的投稿状态、最近 30 篇浏览和最近 30 篇点赞记录。
- 评论发布后直接展示，管理员可隐藏或恢复。首页展示近一个月内最新两条高危、极高危风险。
- 已有数据库升级时在 WSL 项目根目录执行下方命令一次，新增互动表并公开历史待审评论，已隐藏评论保持隐藏。全新数据库已包含此步骤。

```bash
docker exec -i aisec-kb-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 aisec_kb < sql/community.sql
```

## 三、本地手动启停命令速查（推荐 WSL2 Docker + Windows 前后端）

### 1. 环境要求
- Windows 本机：JDK 17+、Maven 3.8+、Node.js 18+ & npm
- WSL2 (`Ubuntu`)：Docker + Docker Compose V2（用于运行 MySQL 8.0 与 Redis 7，自动转发 `127.0.0.1:3306` / `127.0.0.1:6379` 到 Windows）

---

### 2. 一键启动顺序（共开 3 个终端窗口）

#### ① 启动 MySQL 8.0 + Redis 7（在 WSL2 Ubuntu 终端运行）
> **注意**：WSL2 在没有前台终端保持打开时会自动休眠 `Ubuntu` 发行版，导致 Windows 无法访问 `3306/6379`。建议在 WSL 终端里保持该窗口打开（或使用 `docker compose logs -f` 保活）。

```bash
cd /mnt/e/codes-ke_she/JAVA

# 首次或日常启动容器（首次会自动导入 sql/schema.sql）
docker compose up -d --wait

# 查看容器健康状态
docker compose ps

# 可选：保持 WSL 活跃并查看数据库/Redis 日志（按 Ctrl+C 仅退出日志查看，不停止容器）
docker compose logs -f --tail=20
```

#### ② 启动 Spring Boot 后端（在 Windows PowerShell 运行）
```powershell
cd E:\codes-ke_she\JAVA\backend
mvn spring-boot:run
```
- 后端地址：`http://127.0.0.1:8080`
- Knife4j 接口文档：`http://127.0.0.1:8080/doc.html`
- 数据库/Redis 连接配置见 `backend/src/main/resources/application-dev.yml`（默认 `127.0.0.1:3306/aisec_kb`，`root / 123456`，Redis 无密码）。

#### ③ 启动 Vue 3 前端（新开一个 Windows PowerShell 运行）
```powershell
cd E:\codes-ke_she\JAVA\frontend
# 首次运行需安装依赖：npm install
npm run dev -- --host 127.0.0.1
```
- 前端访问地址：`http://127.0.0.1:5173`
- Vite 开发服务器已内置将 `/api` 代理到 `http://localhost:8080`，无跨域困扰。

---

### 3. 手动停止命令

1. **停止前端**：在前端 PowerShell 窗口按 `Ctrl + C`。
2. **停止后端**：在后端 PowerShell 窗口按 `Ctrl + C`。
3. **停止 MySQL + Redis（在 WSL2 Ubuntu 终端运行）**：
   ```bash
   cd /mnt/e/codes-ke_she/JAVA

   # 停止并移除容器（保留数据库与 Redis 数据卷，下次 up 数据仍在）
   docker compose down

   ```
   > 日常停止只执行上面的命令。`docker compose down -v` 会删除 MySQL 和 Redis 数据卷，仅在确定要清空数据时使用。
   > 也可以直接在 Windows PowerShell 一步执行：
   > ```powershell
   > wsl -d Ubuntu -- bash -c "cd /mnt/e/codes-ke_she/JAVA && docker compose down"
   > ```

---

### 4. 常用维护命令（重导数据 / 清缓存 / 查状态）

```bash
# 在 WSL2 Ubuntu 中以 UTF-8 重新导入 schema.sql（会重置 10 张表和初始数据）
docker exec -i aisec-kb-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 < /mnt/e/codes-ke_she/JAVA/sql/schema.sql

# 清空 Redis 缓存（重导数据库后务必执行，避免读到旧缓存）
docker exec aisec-kb-redis redis-cli FLUSHDB

# 查看当前 Redis 缓存的 Key
docker exec aisec-kb-redis redis-cli --scan

# 查看 MySQL 中各表数据
docker exec -it aisec-kb-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 aisec_kb
```

```powershell
# 在 Windows PowerShell 检查 3306 / 6379 / 8080 / 5173 端口是否已就绪
3306, 6379, 8080, 5173 | ForEach-Object {
    Test-NetConnection -ComputerName 127.0.0.1 -Port $_ -WarningAction SilentlyContinue |
        Select-Object RemotePort, TcpTestSucceeded
}
```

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

    # 单次请求上限 25 MB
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
