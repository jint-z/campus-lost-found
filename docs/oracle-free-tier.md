# Oracle Cloud 永久免费服务器开通指南

Oracle Cloud **Always Free** 是目前最强的免费 VPS：4 核 ARM / 24GB 内存 / 200GB 存储 / 10TB 流量，永久免费。本项目所有镜像都支持 ARM 架构，跑在上面没有问题。

---

## 1. 注册账号

1. 打开 https://signup.cloud.oracle.com/ （或官网 oracle.com/cloud/free 点 **Start for free**）
2. 填写邮箱、国家、姓名，设置密码
3. 验证手机号
4. **绑定信用卡**（Visa/Mastercard 借记卡或信用卡均可，会预扣约 $1 验证，随后退回）——这是注册难点，风控较严，失败可换邮箱/换卡重试
5. 选择 **Home Region**（关键！后期不可更改）：
   - 推荐离你近的：**东京 (ap-tokyo-1)、大阪 (ap-osaka-1)、首尔 (ap-seoul-1)、新加坡 (ap-singapore-1)**
   - 华东华南地区选东京/大阪延迟较低；北方可选首尔
6. 完成注册后登录控制台 https://cloud.oracle.com/

> 被拒的常见原因：用了虚拟卡/预付卡、邮箱是新注册的、IP 异常。换真实常用邮箱和银行卡重试成功率更高。

## 2. 创建免费 ARM 实例

1. 控制台左上菜单 → **Compute** → **Instances** → **Create instance**
2. 名称填 `lf-server`
3. **Placement**：默认即可（始终选 Home Region）
4. **Image and shape**：
   - Image：**Ubuntu 22.04**（或 24.04）
   - Shape：**Ampere A1**（`VM.Standard.A1.Flex`），选择 **4 OCPU / 24 GB RAM**（Always Free 额度内，不产生费用）
5. **Networking**：默认 VCN 即可
6. **Add SSH keys**：**必做**
   - Windows 上打开 PowerShell 执行：`ssh-keygen -t ed25519`（一路回车），生成的公钥在 `C:\Users\你的用户名\.ssh\id_ed25519.pub`
   - 把公钥内容粘贴到 **Paste public key** 框
7. **Boot volume**：默认即可（Always Free 最多 200GB，建议 ≤100GB）
8. 点击 **Create**，等待实例状态变为 **Running**，记下 **Public IP**

## 3. 开放 80/443 端口

Oracle 默认只放行 22（SSH），需要手动放行 HTTP/HTTPS：

1. 实例详情页 → 点 VCN 链接 → **Security Lists** → 默认的 Default Security List
2. **Add Ingress Rules**，添加两条：
   - Source CIDR：`0.0.0.0/0`，IP Protocol：**TCP**，Destination Port：**80**
   - Source CIDR：`0.0.0.0/0`，IP Protocol：**TCP**，Destination Port：**443**
3. Ubuntu 默认防火墙（ufw）是关闭的，无需额外处理；如果手动开过 ufw，记得 `sudo ufw allow 80,443/tcp`

## 4. 连接服务器

Windows PowerShell：

```powershell
ssh -i $env:USERPROFILE\.ssh\id_ed25519 ubuntu@服务器IP
```

连接成功后，把项目代码传到服务器（两种方式任选）：

**方式一：scp 直接传（无需 Git 仓库）**

```powershell
# 在本机项目上一级目录执行（把整个项目传上去）
scp -r campus-lost-found ubuntu@服务器IP:~
```

**方式二：Git 仓库**

先把本机代码提交并推到 GitHub/Gitee，然后服务器上：

```bash
git clone 你的仓库地址 && cd campus-lost-found
```

## 5. 一键部署

```bash
cd campus-lost-found
bash deploy/setup-server.sh
```

脚本会自动：安装 Docker → 生成随机数据库密码和 JWT 密钥到 `.env` → 构建并启动全部容器 → 健康检查。

看到 `✅ 部署成功` 后，浏览器访问 `http://服务器IP/` 即可。

## 6. 绑定域名与 HTTPS

按 [domain-guide.md](domain-guide.md) 拿到免费域名后：

1. 在域名 DNS 面板添加 A 记录指向服务器 IP
2. 编辑 `deploy/Caddyfile` 填入域名
3. 执行：

```bash
docker compose -f docker-compose.yml -f deploy/docker-compose.caddy.yml up -d --build
```

Caddy 自动签发并续期 Let's Encrypt 证书，之后用 `https://你的域名` 访问。

## 7. 防止免费实例被回收

Oracle 会回收"长期闲置"的免费 ARM 实例（约 90 天无 CPU 活动）。加个保活任务：

```bash
crontab -e
# 追加一行（每 5 分钟访问一次自己的网站）
*/5 * * * * curl -sf https://你的域名/ >/dev/null 2>&1
```

## 兜底方案

如果 Oracle 注册始终不成功，可换便宜的海外 VPS（无需备案，流程完全相同）：

- **RackNerd**：黑五/促销时约 $11~15/年（1 核 / 1~2G 内存），官网 racknerd.com
- **HostHatch / GreenCloud** 等促销小鸡亦可

拿到任何 Linux VPS 后，`deploy/setup-server.sh` 的流程完全通用。
