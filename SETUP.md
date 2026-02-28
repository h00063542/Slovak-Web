# 环境依赖部署指南

本文档详细说明如何在不同操作系统上安装和配置 SpionSvet 产品采购系统所需的所有前置依赖。

---

## 目录

- [系统要求](#系统要求)
- [Windows 环境](#windows-环境)
- [macOS 环境](#macos-环境)
- [Linux 环境](#linux-环境)
- [Docker 环境（推荐）](#docker-环境推荐)
- [依赖验证](#依赖验证)
- [常见问题](#常见问题)

---

## 系统要求

### 最低硬件要求

| 资源 | 开发环境 | 生产环境 |
|------|----------|----------|
| CPU | 2 核心 | 2 核心 |
| 内存 | 4 GB | 2 GB |
| 磁盘 | 10 GB 可用空间 | 5 GB 可用空间 |

### 支持的操作系统

- Windows 10/11
- macOS 11+ (Big Sur 或更高版本)
- Ubuntu 20.04+ / Debian 11+
- CentOS 8+ / Rocky Linux 8+

### 必需软件版本

| 软件 | 版本要求 | 用途 |
|------|----------|------|
| Java | JDK 17+ | 后端运行环境 |
| Maven | 3.9+ | 后端构建工具 |
| Node.js | 20+ | 前端运行环境 |
| MySQL | 8.0+ | 数据库 |
| Git | 2.30+ | 版本控制 |

---

## Windows 环境

### 1. 安装 Java JDK 17

#### 方式一：使用 winget（推荐）

```powershell
# 搜索可用的 JDK 版本
winget search "Oracle.JDK.17"

# 安装 Oracle JDK 17
winget install Oracle.JDK.17

# 或安装 Eclipse Temurin（开源）
winget install EclipseAdoptium.Temurin.17.JDK
```

#### 方式二：手动下载

1. 访问 [Oracle JDK 17 下载页](https://www.oracle.com/java/technologies/downloads/#java17)
2. 下载 Windows x64 Installer
3. 运行安装程序，按提示完成安装

#### 验证安装

```powershell
java -version
# 输出示例：java version "17.0.x"
```

#### 配置环境变量

1. 右键"此电脑" → 属性 → 高级系统设置 → 环境变量
2. 在"系统变量"中新建：
   - 变量名：`JAVA_HOME`
   - 变量值：`C:\Program Files\Java\jdk-17`（安装路径）
3. 编辑 `Path` 变量，添加：`%JAVA_HOME%\bin`

### 2. 安装 Maven

#### 方式一：使用 winget

```powershell
winget install Apache.Maven
```

#### 方式二：手动安装

1. 下载 [Maven](https://maven.apache.org/download.cgi)
2. 解压到 `C:\Program Files\Maven`
3. 配置环境变量：
   - `MAVEN_HOME` = `C:\Program Files\Maven`
   - `Path` 添加 `%MAVEN_HOME%\bin`

#### 验证安装

```powershell
mvn -version
# 输出示例：Apache Maven 3.9.x
```

### 3. 安装 Node.js 20

#### 官方安装包

1. 访问 [Node.js 官网](https://nodejs.org/)
2. 下载 Windows LTS 版本（20.x）
3. 运行安装程序，按提示完成安装

#### 验证安装

```powershell
node -version
# 输出示例：v20.x.x

npm -version
# 输出示例：10.x.x
```

### 4. 安装 MySQL 8.0

#### 使用 MySQL Installer

1. 下载 [MySQL Installer](https://dev.mysql.com/downloads/installer/)
2. 选择 "mysql-installer-community-8.0.x.msi"
3. 运行安装程序：
   - 选择 "Custom" 安装类型
   - 选择 "MySQL Server" 8.0.x
   - 设置 root 密码（请妥善保管）
   - 配置端口：3306
   - 启用 TCP/IP 网络
   - 选择 "Standalone MySQL Server"

#### 配置 MySQL

```sql
-- 以管理员身份运行 MySQL 命令行客户端
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'spionsvet'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON spionsvet.* TO 'spionsvet'@'localhost';
FLUSH PRIVILEGES;
```

### 5. 安装 Git

#### 使用 winget

```powershell
winget install Git.Git
```

#### 手动安装

1. 访问 [Git 官网](https://git-scm.com/download/win)
2. 下载并安装

#### 验证安装

```powershell
git --version
# 输出示例：git version 2.4x.x
```

### 6. 安装 Docker Desktop（可选）

1. 访问 [Docker Desktop](https://www.docker.com/products/docker-desktop/)
2. 下载 Windows 版本
3. 运行安装程序
4. 重启计算机
5. 启动 Docker Desktop

#### 验证安装

```powershell
docker --version
docker-compose --version
```

---

## macOS 环境

> **💡 详细的 macOS 专项指南**: 查看 [SETUP-MAC.md](SETUP-MAC.md) 获取完整的 macOS 环境配置说明，包括 Apple Silicon (M1/M2/M3) 特定配置、常见问题排查和 IDE 推荐配置。

### 快速安装摘要（使用 Homebrew）

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

### 2. 安装 Java JDK 17

```bash
# 搜索可用版本
brew search openjdk

# 安装 Eclipse Temurin 17（推荐，开源免费）
brew install openjdk@17

# 创建符号链接
sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk \
  /Library/Java/JavaVirtualMachines/openjdk-17.jdk

# 验证安装
java -version
```

### 3. 安装 Maven

```bash
brew install maven

# 验证安装
mvn -version
```

### 4. 安装 Node.js 20

```bash
brew install node@20

# 验证安装
node -version
npm -version
```

### 5. 安装 MySQL 8.0

```bash
brew install mysql@8.0

# 启动 MySQL 服务
brew services start mysql@8.0

# 设置 root 密码（首次安装）
mysql_secure_installation

# 登录 MySQL
mysql -u root -p
```

#### 配置数据库

```sql
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'spionsvet'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON spionsvet.* TO 'spionsvet'@'localhost';
FLUSH PRIVILEGES;
```

### 6. 安装 Git

```bash
brew install git

# 验证安装
git --version
```

### 7. 安装 Docker Desktop（可选）

```bash
brew install --cask docker

# 启动 Docker Desktop
open /Applications/Docker.app
```

---

## Linux 环境（Ubuntu/Debian）

### 1. 更新系统包

```bash
sudo apt update
sudo apt upgrade -y
```

### 2. 安装 Java JDK 17

```bash
# 安装 OpenJDK 17
sudo apt install -y openjdk-17-jdk

# 验证安装
java -version

# 设置 JAVA_HOME（添加到 ~/.bashrc 或 ~/.zshrc）
echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
source ~/.bashrc
```

### 3. 安装 Maven

```bash
sudo apt install -y maven

# 验证安装
mvn -version
```

### 4. 安装 Node.js 20

#### 使用 NodeSource 仓库

```bash
# 安装依赖
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -

# 安装 Node.js
sudo apt install -y nodejs

# 验证安装
node -version
npm -version
```

### 5. 安装 MySQL 8.0

```bash
# 安装 MySQL Server
sudo apt install -y mysql-server

# 启动 MySQL 服务
sudo systemctl start mysql
sudo systemctl enable mysql

# 安全配置
sudo mysql_secure_installation

# 登录 MySQL
sudo mysql
```

#### 配置数据库

```sql
-- 在 MySQL 提示符下执行
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'spionsvet'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON spionsvet.* TO 'spionsvet'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 6. 安装 Git

```bash
sudo apt install -y git

# 验证安装
git --version
```

### 7. 安装 Docker（可选）

```bash
# 安装依赖
sudo apt install -y ca-certificates curl gnupg lsb-release

# 添加 Docker GPG 密钥
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# 添加 Docker 仓库
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装 Docker
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# 启动 Docker
sudo systemctl start docker
sudo systemctl enable docker

# 将当前用户添加到 docker 组（避免每次使用 sudo）
sudo usermod -aG docker $USER

# 重新登录后验证
docker --version
```

---

## Docker 环境（推荐）

使用 Docker 可以避免手动安装所有依赖，只需安装 Docker Desktop 即可。

### Windows

```powershell
# 下载并安装 Docker Desktop
# https://www.docker.com/products/docker-desktop

# 验证安装
docker --version
docker-compose --version
```

### macOS

```bash
brew install --cask docker

# 启动 Docker Desktop
open /Applications/Docker.app

# 验证安装
docker --version
```

### Linux

```bash
# 按上述 Linux 环境中 Docker 安装步骤执行
```

---

## 依赖验证

### 完整验证脚本

创建一个验证脚本 `check-env.sh`（Linux/macOS）或 `check-env.bat`（Windows）：

#### Linux/macOS (check-env.sh)

```bash
#!/bin/bash

echo "========== 环境依赖检查 =========="

# 检查 Java
echo -n "检查 Java... "
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
    echo "✓ 已安装 (版本: $JAVA_VERSION)"
else
    echo "✗ 未安装"
fi

# 检查 Maven
echo -n "检查 Maven... "
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version | head -n 1 | awk '{print $3}')
    echo "✓ 已安装 (版本: $MVN_VERSION)"
else
    echo "✗ 未安装"
fi

# 检查 Node.js
echo -n "检查 Node.js... "
if command -v node &> /dev/null; then
    NODE_VERSION=$(node -version)
    echo "✓ 已安装 (版本: $NODE_VERSION)"
else
    echo "✗ 未安装"
fi

# 检查 MySQL
echo -n "检查 MySQL... "
if command -v mysql &> /dev/null; then
    MYSQL_VERSION=$(mysql --version)
    echo "✓ 已安装 ($MYSQL_VERSION)"
else
    echo "✗ 未安装"
fi

# 检查 Git
echo -n "检查 Git... "
if command -v git &> /dev/null; then
    GIT_VERSION=$(git --version)
    echo "✓ 已安装 ($GIT_VERSION)"
else
    echo "✗ 未安装"
fi

# 检查 Docker
echo -n "检查 Docker... "
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version)
    echo "✓ 已安装 ($DOCKER_VERSION)"
else
    echo "✗ 未安装"
fi

echo "=================================="
echo "检查完成！"
```

运行验证：

```bash
chmod +x check-env.sh
./check-env.sh
```

---

## 常见问题

### Q1: Java 版本不匹配

**问题**：`java.lang.UnsupportedClassVersionError`

**解决**：

```bash
# 检查当前 Java 版本
java -version

# 确保使用 JDK 17
# Windows: 在环境变量中检查 JAVA_HOME
# Linux/macOS: which java
```

### Q2: Maven 无法下载依赖

**问题**：下载速度慢或失败

**解决**：配置国内镜像源

编辑 `~/.m2/settings.xml`：

```xml
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <name>Aliyun Maven</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
```

### Q3: MySQL 连接被拒绝

**问题**：`Communications link failure`

**解决**：

```bash
# 检查 MySQL 服务状态
# Windows: services.msc → MySQL80
# macOS: brew services list
# Linux: sudo systemctl status mysql

# 启动 MySQL
# Windows: net start MySQL80
# macOS: brew services start mysql@8.0
# Linux: sudo systemctl start mysql
```

### Q4: Node.js npm 安装失败

**问题**：`EACCES` 权限错误

**解决**：配置 npm 使用国内镜像

```bash
# 配置淘宝镜像
npm config set registry https://registry.npmmirror.com

# 或使用 cnpm
npm install -g cnpm --registry=https://registry.npmmirror.com
```

### Q5: Docker 权限问题（Linux）

**问题**：`Got permission denied while trying to connect to the Docker daemon socket`

**解决**：

```bash
# 将当前用户添加到 docker 组
sudo usermod -aG docker $USER

# 重新登录或执行
newgrp docker
```

### Q6: 端口被占用

**问题**：`Port 8080 is already in use`

**解决**：

```bash
# Windows: 查看端口占用
netstat -ano | findstr :8080

# macOS/Linux: 查看端口占用
lsof -i :8080

# 终止占用进程（替换 PID）
# Windows: taskkill /PID <PID> /F
# macOS/Linux: kill -9 <PID>
```

---

## IDE 配置推荐

### IntelliJ IDEA（推荐用于后端）

1. 安装插件：
   - Lombok
   - Spring Boot
   - MyBatisX
   - CheckStyle-IDEA

2. 配置 JDK：
   - File → Project Structure → SDKs
   - 添加 JDK 17

3. 配置 Maven：
   - File → Settings → Build → Build Tools → Maven
   - Maven home path: 选择 Maven 安装路径

### VS Code（推荐用于前端）

1. 安装扩展：
   - ESLint
   - Prettier
   - TypeScript Vue Plugin (Volar)
   - Auto Rename Tag
   - Path Intellisense

2. 配置 settings.json：

```json
{
  "editor.formatOnSave": true,
  "editor.defaultFormatter": "esbenp.prettier-vscode",
  "[typescript]": {
    "editor.defaultFormatter": "esbenp.prettier-vscode"
  }
}
```

---

## 下一步

环境配置完成后，请继续阅读：

1. [部署文档](DEPLOYMENT.md) - 启动和部署应用
2. [API 文档](specs/001-product-shopping/contracts/openapi.yaml) - API 接口说明
3. [功能规格](specs/001-product-shopping/spec.md) - 功能详细说明

---

## 获取帮助

如遇到环境配置问题，请：

1. 查看本文档的常见问题部分
2. 检查软件版本是否满足要求
3. 在项目 Issues 中搜索类似问题
4. 提交新的 Issue，附上详细的错误信息和系统环境
