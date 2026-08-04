# 免费域名申请指南

目标：拿到一个能指向你服务器 IP 的免费域名。两条路线：

- **EU.org**（推荐，永久免费、像正经域名）—— 但人工审核要 1~30 天
- **FreeDNS (afraid.org)**（即时开通）—— 先用它上线，等 EU.org 批下来再切换

> 原理都一样：申请一个子域名 → 把 A 记录指向服务器 IP → 配合 Caddy 自动签发 HTTPS 证书。

---

## 路线一：EU.org（永久免费，需等待审核）

### 1. 注册账号

1. 打开 https://www.eu.org/
2. 点击页面上的 **Apply for a domain**
3. 按提示注册账号（用户名、邮箱、密码），之后到注册邮箱收激活邮件
4. 登录 https://nic.eu.org/ 进入控制台

### 2. 申请域名

1. 登录后点击 **New domain**
2. 填写你想要的域名（建议一次提交 2~3 个候选，如 `campus-lost-found.eu.org`、`lost-found-2026.eu.org`）
3. 用途说明用英文写一两句，例如：
   > A campus lost-and-found web app for students to publish and claim lost items.
4. Nameservers 建议填 Cloudflare 的（见第 3 步），审核通过后就能直接用

### 3. 配合 Cloudflare 管理 DNS（免费）

1. 注册 https://dash.cloudflare.com/sign-up（免费）
2. **Add a site**，填入你申请的 `xxx.eu.org`，选 **Free** 套餐
3. Cloudflare 会分配两个 NS 地址（形如 `xxx.ns.cloudflare.com`），记下来
4. 回到 EU.org 申请表单，把这两个 NS 填进 Nameservers 栏
5. 等 EU.org 审核邮件（1~30 天）

### 4. 审核通过后

1. 收到通知邮件后，到 Cloudflare 该域名的 **DNS** 页面
2. 添加记录：

   | 类型 | 名称 | 内容 | 代理状态 |
   |---|---|---|---|
   | A | `@` | 服务器公网 IP | 关闭（仅 DNS）或开启（免费 CDN，国内访问建议关闭） |

3. 等几分钟到几小时生效，可用 `nslookup 你的域名` 验证

---

## 路线二：FreeDNS（即时开通，先用起来）

1. 打开 https://freedns.afraid.org/ 注册账号（免费）
2. 登录后进入 **Subdomains** 页面
3. 点击 **Add**，从列表里挑一个域名（如 `mooo.com`、`chickenkiller.com` 等任意后缀）
4. 填写：
   - **Type**: `A`
   - **Subdomain**: 你想要的名称，如 `lost-found`
   - **Destination**: 服务器公网 IP
5. 保存后域名即生效，形如 `lost-found.mooo.com`

> 该服务免费、无审核，缺点是域名后缀不太正式、稳定性一般，适合先跑通整条链路。

---

## 备用：ClouDNS

如果 FreeDNS 打不开或注册不了，可以试 ClouDNS（https://www.cloudns.net/）：

1. 注册免费账号 → **DNS hosting** → 选择免费子域名（如 `abrdns.com` 等）
2. 创建 zone 后添加 `A` 记录指向服务器 IP
3. 生效时间约 1~30 分钟

---

## 切换域名（从临时域名换到 EU.org）

只需两步，不需要重新部署：

1. 新域名解析生效后，编辑 `deploy/Caddyfile`，把域名换成新的
2. 执行 `docker compose -f docker-compose.yml -f deploy/docker-compose.caddy.yml up -d --build`

Caddy 会自动为新域名申请 HTTPS 证书，旧证书到期后自动失效。
