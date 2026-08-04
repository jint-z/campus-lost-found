# 部署指南（Docker 一键部署）

项目已内置 Docker 化部署：后端（Spring Boot）、前端（Vue 构建后由 nginx 托管）、数据库（MySQL 8）三个容器一条命令启动。

## 一、准备工作

1. 一台 Linux 服务器（建议 2 核 2G 以上），安装 Docker 与 docker-compose 插件
2. 一个域名（见下文"域名怎么选"）
3. 服务器安全组放行 80（HTTP）与 443（HTTPS）端口

## 二、域名怎么选

### 免费（适合先跑起来）

| 渠道 | 域名形式 | 说明 |
|---|---|---|
| EU.org | `你的名字.eu.org` | 永久免费、稳定，人工审核 1-30 天 |
| FreeDNS (afraid.org) | `你的名字.xxx.org` | 免费子域名，即时开通 |
| ClouDNS | `你的名字.abrdns.com` 等 | 免费子域名，秒级生效 |
| .frii.site | `你的名字.frii.site` | 即时开通子域名 |

### 低价（推荐，首年几元到几十元）

| 后缀 | 首年参考价 | 续费参考 | 备注 |
|---|---|---|---|
| .top | 约 7-20 元 | 约 39 元 | 促销时最便宜 |
| .xyz | 约 14-32 元 | 约 109 元 | 续费较贵，注意 |
| .cn | 约 29-39 元 | 约 42 元 | 需实名，国内解析强制备案 |
| .com | 约 81 元 | 约 89 元 | 最主流 |

购买渠道：西部数码、聚名网（促销多）、阿里云/腾讯云（与服务器同账号方便解析）、Namesilo / Porkbun（国外，支持支付宝/PayPal 的少，需双币卡）。

> 注意：.top/.xyz 等新后缀续费普遍比首年贵，长期用优先 .com/.cn。

## 三、部署在哪里（关键决策）

### 方案 A：海外服务器（免备案，最快上线）⭐ 推荐

- 服务器：Oracle Cloud Always Free（4 核 ARM / 24G 内存，永久免费，需信用卡验证）；或 RackNerd 等 $11-20/年 小鸡
- 域名：任意，**不需要 ICP 备案**
- 缺点：国内访问速度一般；Oracle 新号注册有难度

**手把手教程（照做即可）：**

1. 申请免费域名 → 见 [domain-guide.md](domain-guide.md)（EU.org 永久免费 / FreeDNS 即时开通）
2. 开通免费服务器 → 见 [oracle-free-tier.md](oracle-free-tier.md)（含 SSH、端口、保活）
3. 把项目传到服务器（`scp -r campus-lost-found ubuntu@IP:~` 或 git clone）
4. 一键部署：`bash deploy/setup-server.sh`（自动装 Docker、生成安全配置、启动并健康检查）
5. 绑定域名 + HTTPS：`deploy/Caddyfile` 填入域名，执行
   `docker compose -f docker-compose.yml -f deploy/docker-compose.caddy.yml up -d --build`

> `deploy/setup-server.sh` 会生成随机的数据库密码和 JWT 密钥写入 `.env`（已加入 .gitignore，不会提交）。

### 方案 B：国内服务器（访问快，需备案）

- 服务器：阿里云轻量应用服务器（新用户 2核2G 约 38-68 元/年，2核4G 约 199 元/年）
- 域名：.top/.cn 等，**必须 ICP 备案**（实名 + 拍照 + 约 2-4 周审核），备案期间域名无法用 80/443 提供服务
- 流程：买服务器 + 域名 → 域名实名 + 提交备案 → 备案通过后部署
- 缺点：周期长

### 方案 C：Serverless（零维护，适合简历演示）

- 前端 Vercel/Netlify（免费）+ 后端 Render/Railway（免费层有睡眠）+ 数据库 TiDB Cloud Serverless（MySQL 兼容，免费层）
- 优点：不用管服务器；缺点：免费层不稳定、配置多，不适合长期对外服务

## 四、部署步骤（方案 A/B 通用）

```bash
# 1. 上传代码到服务器（或用 git clone）
scp -r campus-lost-found ubuntu@<服务器IP>:~ && ssh ubuntu@<服务器IP>

# 2. 配置环境变量
cd campus-lost-found
cp .env.example .env
vi .env   # 修改 MYSQL_ROOT_PASSWORD 和 JWT_SECRET（至少32位随机）

# 3. 构建并启动（首次构建需几分钟）
docker compose up -d --build

# 4. 验证
curl http://localhost/api/items
# 浏览器访问 http://服务器IP/ 或 http://域名/
```

数据库初始化脚本会自动执行（首次启动时建库建表），图片上传数据保存在 `uploads-data` 卷中。

> 也可以直接用一键脚本：`bash deploy/setup-server.sh`，密码和密钥会自动随机生成。

## 五、配置 HTTPS（推荐）

用 Caddy 自动申请 Let's Encrypt 证书最省事：

```bash
docker run -d --name caddy -p 80:80 -p 443:443 \
  -v caddy-data:/data \
  -v /var/run/docker.sock:/var/run/docker.sock \
  caddy:2
```

然后在 Caddyfile 中写：

```
你的域名 {
    reverse_proxy lf-frontend:80
}
```

或在 nginx 上使用 certbot 手动签发证书。HTTPS 启用后，上传图片返回的链接会自动带上 https（后端已支持 X-Forwarded-Proto）。

## 六、安全与运维小贴士

- 生产环境**必须**在 `.env` 中设置 JWT_SECRET，不要用默认密钥
- 修改 `MYSQL_ROOT_PASSWORD` 只在首次初始化生效，之后不要随意改
- 定期备份数据库：`docker exec lf-mysql mysqldump -uroot -p$MYSQL_ROOT_PASSWORD campus_lost_found > backup.sql`
- 升级代码：`git pull && docker compose up -d --build`
