# macOS 环境依赖配置指南

本文档详细说明如何在 macOS 上安装和配置 SpionSvet 产品采购系统所需的所有依赖。

---

## 目录

- [系统要求](#系统要求)
- [安装 Homebrew](#安装-homebrew)
- [安装 Java JDK 17](#安装-java-jdk-17)
- [安装 Maven](#安装-maven)
- [安装 Node.js 20](#安装-node-js-20)
- [安装 MySQL 8.0](#安装-mysql-80)
- [安装 Git](#安装-git)
- [安装 Docker Desktop](#安装-docker-desktop)
- [配置环境变量](#配置环境变量)
- [验证安装](#验证安装)
- [常见问题](#常见问题)

---

## 系统要求

### 支持的 macOS 版本

- macOS 11 Big Sur (最低)
- macOS 12 Monterey
- macOS 13 Ventura
- macOS 14 Sonoma
- macOS 15 Sequoia

### 硬件要求

- **处理器**: Intel x86_64 或 Apple Silicon (M1/M2/M3)
- **内存**: 至少 8 GB RAM（推荐 16 GB）
- **磁盘**: 至少 10 GB 可用空间

### 检查 macOS 版本

```bash
# 查看当前 macOS 版本
sw_vers

# 输出示例：
# ProductName:	macOS
# ProductVersion:	14.x
# BuildVersion:	23xxx
```

### 检查处理器架构

```bash
# 查看处理器架构
uname -m

# 输出：
# x86_64  -> Intel 芯片
# arm64   -> Apple Silicon (M1/M2/M3)
```

---

## 安装 Homebrew

Homebrew 是 macOS 上最流行的包管理器，强烈推荐使用它来管理开发工具。

### 安装命令

```bash
# 打开 Terminal，执行以下命令
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

安装过程需要：
- 输入管理员密码
- 按回车键确认
- 等待下载和安装（约 5-10 分钟）

### 验证安装

```bash
brew --version
# 输出示例：Homebrew 4.x
```

### 配置 Homebrew（Apple Silicon 特定）

如果您使用的是 Apple Silicon 芯片，Homebrew 会安装在 `/opt/homebrew`：

```bash
# 将 Homebrew 添加到 PATH（添加到 ~/.zshrc 或 ~/.bash_profile）
echo 'eval "$(/opt/homebrew/bin/brew shellenv)"' >> ~/.zshrc
source ~/.zshrc
```

### 更新 Homebrew

```bash
# 更新 Homebrew 自身
brew update

# 升级所有已安装的包
brew upgrade
```

---

## 安装 Java JDK 17

### 推荐使用 Eclipse Temurin（免费开源）

```bash
# 安装 Eclipse Temurin 17（OpenJDK 发行版）
brew install openjdk@17

# 创建符号链接，使系统能识别该 JDK
sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk \
  /Library/Java/JavaVirtualMachines/openjdk-17.jdk

# 设置 JAVA_HOME（见下面的环境变量配置章节）
```

### 验证安装

```bash
java -version
# 应该输出：openjdk version "17.0.x" 或类似信息

# 检查安装路径
which java
# 应该输出：/opt/homebrew/bin/java 或 /usr/bin/java
```

### 查看已安装的 Java 版本

```bash
# 列出所有已安装的 JDK
ls /Library/Java/JavaVirtualMachines/

# 或使用 Homebrew 查看
brew list | grep openjdk
```

### 切换 Java 版本（如果安装了多个版本）

```bash
# 使用 jenv 管理 Java 版本（可选，高级用户）
brew install jenv

# 添加 jenv 到 shell
echo 'export PATH="$HOME/.jenv/bin:$PATH"' >> ~/.zshrc
echo 'eval "$(jenv init -)"' >> ~/.zshrc
source ~/.zshrc

# 添加 Java 到 jenv
jenv add /opt/homebrew/opt/openjdk@17
jenv global 17
```

---

## 安装 Maven

### 使用 Homebrew 安装

```bash
brew install maven
```

### 验证安装

```bash
mvn -version
# 输出示例：Apache Maven 3.9.x
# Maven home: /opt/homebrew/Cellar/maven/3.9.x/libexec
```

### 配置国内镜像源（加速下载）

编辑或创建 `~/.m2/settings.xml`：

```bash
# 创建或编辑 settings.xml
nano ~/.m2/settings.xml
```

添加以下内容：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          http://maven.apache.org/xsd/settings-1.0.0.xsd">
  <mirrors>
    <mirror>
      <id>aliyun-public</id>
      <mirrorOf>*</mirrorOf>
      <name>Aliyun Public</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
  <profiles>
    <profile>
      <id>jdk-17</id>
      <activation>
        <activeByDefault>true</activeByDefault>
        <jdk>17</jdk>
      </activation>
      <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <maven.compiler.compilerVersion>17</maven.compiler.compilerVersion>
      </properties>
    </profile>
  </profiles>
</settings>
```

---

## 安装 Node.js 20

### 使用 Homebrew 安装

```bash
brew install node@20
```

### 验证安装

```bash
node -version
# 输出示例：v20.x.x

npm -version
# 输出示例：10.x.x
```

### 配置 npm 国内镜像（加速）

```bash
# 配置淘宝镜像
npm config set registry https://registry.npmmirror.com

# 验证配置
npm config get registry
# 应该输出：https://registry.npmmirror.com
```

### 可选：安装 cnpm（淘宝 npm 客户端）

```bash
npm install -g cnpm --registry=https://registry.npmmirror.com

# 使用 cnpm 代替 npm
cnpm -version
```

### 全局安装常用工具

```bash
# 安装 pnpm（更快的包管理器）
npm install -g pnpm

# 安装 typescript
npm install -g typescript

# 验证安装
pnpm -version
tsc -version
```

---

## 安装 MySQL 8.0

### 使用 Homebrew 安装

```bash
brew install mysql@8.0
```

### 启动 MySQL 服务

```bash
# 启动 MySQL
brew services start mysql@8.0

# 或使用命令行（不推荐生产环境）
mysql.server start

# 查看服务状态
brew services list | grep mysql
```

brew ls -v mysql@8.0 | grep mysql_secure
sudo ln -s /opt/homebrew/Cellar/mysql@8.0/8.0.45/bin/mysql_secure_installation /usr/local/bin
### 首次安全配置

```bash
# 运行安全配置脚本
./mysql_secure_installation   

# 按提示操作：
# 1. 设置 root 密码（请记住此密码）
# 2. 移除匿名用户：Y
# 3. 禁止 root 远程登录：Y
# 4. 移除 test 数据库：Y
# 5. 重新加载权限表：Y
```

### 登录 MySQL

```bash
# 方式一：直接登录（使用密码）
./mysql -u root -p
# 输入设置的密码

# 方式二：使用 mysql_config_editor 保存凭据
mysql_config_editor set --login-path=local --host=localhost --user=root --password
# 然后只需输入
mysql --login-path=local
```

### 创建项目数据库

登录 MySQL 后执行：

```sql
-- 创建数据库
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建专用用户（可选但推荐）
CREATE USER 'spionsvet'@'localhost' IDENTIFIED BY 'your_secure_password';

-- 授予权限
GRANT ALL PRIVILEGES ON spionsvet.* TO 'spionsvet'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;

-- 查看数据库
SHOW DATABASES;

-- 退出
EXIT;
```

### MySQL 常用命令

```bash
# 启动服务
brew services start mysql@8.0

# 停止服务
brew services stop mysql@8.0

# 重启服务
brew services restart mysql@8.0

# 查看错误日志
tail -f /opt/homebrew/var/mysql/*.err
# 或
brew logs mysql@8.0
```

### 可视化管理工具（推荐）

```bash
# 安装 MySQL Workbench
brew install --cask mysqlworkbench

# 或安装 DBeaver（免费，支持多种数据库）
brew install --cask dbeaver-community

# 或安装 TablePlus（付费，但界面友好）
brew install --cask tableplus
```

---

## 安装 Git

### macOS 通常自带 Git

```bash
# 检查是否已安装
git --version
# 如果输出版本号，说明已安装
```

### 如果未安装或需要更新

```bash
brew install git
```

### 配置 Git

```bash
# 设置用户名和邮箱（替换为你的信息）
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"

# 查看配置
git config --list
```

### 配置 GitHub 认证（推荐）

```bash
# 使用 GitHub CLI（推荐）
brew install gh

# 登录 GitHub
gh auth login

# 或配置 SSH 密钥
ssh-keygen -t ed25519 -C "your.email@example.com"
# 然后将公钥添加到 GitHub SSH keys 设置中
cat ~/.ssh/id_ed25519.pub
```

---

## 安装 Docker Desktop

### 下载并安装

```bash
# 使用 Homebrew 安装 Cask
brew install --cask docker

# 或访问官网下载
# https://www.docker.com/products/docker-desktop
```

### 首次启动 Docker Desktop

1. 从应用程序文件夹启动 Docker
2. 阅读并接受服务协议
3. Docker 会请求相应权限（输入密码）
4. 等待 Docker 引擎启动（菜单栏图标变为静止状态）

### 验证安装

```bash
docker --version
# 输出示例：Docker version 24.x.x

docker-compose --version
# 输出示例：Docker Compose version v2.x.x
```

### Docker Desktop 设置

打开 Docker Desktop，建议配置：

1. **Resources → Memory**: 分配至少 4 GB
2. **Resources → Processors**: 分配至少 2 核心
3. **File Sharing**: 添加项目目录
4. **Preferences → General**: "Use the new Virtualization framework"

---

brew install colima docker docker-compose 2>&1

## 配置环境变量

### 使用 Zsh（macOS Catalina 及以后默认）

编辑 `~/.zshrc`：

```bash
# 打开配置文件
nano ~/.zshrc
```

添加以下内容：

```bash
# ========== Java 配置 ==========
export JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-17.jdk/Contents/Home
# 如果使用 Homebrew 安装的 Java：
# export JAVA_HOME=/opt/homebrew/opt/openjdk@17

# ========== Maven 配置 ==========
export MAVEN_HOME=/opt/homebrew/Cellar/maven/3.9.x/libexec
export PATH=$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH

# ========== Node.js 配置 ==========
export NODE_PATH=/opt/homebrew/lib/node_modules
# 如果安装了 node@20：
# export PATH="/opt/homebrew/opt/node@20/bin:$PATH"

# ========== MySQL 配置 ==========
export MYSQL_HOME=/opt/homebrew/Cellar/mysql@8.0
export PATH=$MYSQL_HOME/bin:$PATH

# ========== Git 配置 ==========
export GIT_HOME=/opt/homebrew
export PATH=$GIT_HOME/bin:$PATH

# ========== Docker 配置 ==========
export DOCKER_HOME=/Applications/Docker.app/Contents/Resources

# ========== 项目特定配置 ==========
export SPIONSVET_PROJECT="/Users/$(whoami)/opt/project/Slovak-Web"
export SPIONSVET_DB_PASSWORD="your_password_here"

# ========== 别名（可选） ==========
alias ll='ls -la'
alias gst='git status'
alias gco='git checkout'
alias gbr='git branch'
alias glog='git log --oneline --graph --all'
alias mysql-login='mysql -u spionsvet -p spionsvet'

# ========== 通用 PATH 配置 ==========
export PATH="/opt/homebrew/bin:/opt/homebrew/sbin:$PATH"
```

保存后执行：

```bash
# 使配置生效
source ~/.zshrc

# 验证配置
echo $JAVA_HOME
echo $PATH
```

### 使用 Bash（旧版 macOS）

如果使用 Bash 而不是 Zsh，编辑 `~/.bash_profile`：

```bash
nano ~/.bash_profile
```

添加与上述相同的内容，然后执行：

```bash
source ~/.bash_profile
```

---

## 验证安装

### 一键验证脚本

创建 `verify-macos.sh`：

```bash
#!/bin/bash

echo "=========================================="
echo "   macOS 环境依赖验证"
echo "=========================================="
echo ""

PASS_COUNT=0
FAIL_COUNT=0

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

check() {
    if command -v $1 &> /dev/null; then
        VERSION=$(eval $2 2>&1 | head -n 1 | awk '{print substr($0, 1, 50)}')
        echo -e "${GREEN}✓${NC} $3: $VERSION"
        ((PASS_COUNT++))
        return 0
    else
        echo -e "${RED}✗${NC} $3: 未安装"
        ((FAIL_COUNT++))
        return 1
    fi
}

# 检查 Homebrew
echo -n "检查 Homebrew... "
if brew --version &> /dev/null; then
    VERSION=$(brew --version | awk '{print $2}')
    echo -e "${GREEN}✓${NC} 已安装 (版本: $VERSION)"
    ((PASS_COUNT++))
else
    echo -e "${RED}✗${NC} 未安装"
    ((FAIL_COUNT++))
fi

# 检查其他依赖
check "java" "java -version" "Java"
check "mvn" "mvn -version" "Maven"
check "node" "node -version" "Node.js"
check "npm" "npm -version" "npm"
check "mysql" "mysql --version" "MySQL"
check "git" "git --version" "Git"
check "docker" "docker --version" "Docker"

echo ""
echo "=========================================="
echo -e "检查结果: ${GREEN}$PASS_COUNT 通过${NC}, ${RED}$FAIL_COUNT 失败${NC}"
echo "=========================================="

if [ $FAIL_COUNT -eq 0 ]; then
    echo -e "${GREEN}🎉 所有依赖已正确安装！${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠️  部分依赖未安装，请参考本文档进行安装${NC}"
    exit 1
fi
```

### 运行验证脚本

```bash
# 创建验证脚本
cat > verify-macos.sh << 'EOF'
# 上面的脚本内容
EOF

# 添加执行权限
chmod +x verify-macos.sh

# 运行验证
./verify-macos.sh
```

### 手动验证清单

```bash
# 1. Homebrew
brew --version

# 2. Java
java -version
echo $JAVA_HOME

# 3. Maven
mvn -version

# 4. Node.js
node -version
npm -version

# 5. MySQL
mysql --version
brew services list | grep mysql

# 6. Git
git --version

# 7. Docker
docker --version
docker ps
```

---

## 常见问题

### Q1: Homebrew 安装后找不到命令

**错误**: `command not found: brew`

**解决**:

```bash
# 将 Homebrew 添加到 PATH（Intel 芯片）
echo 'export PATH="/usr/local/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# Apple Silicon 芯片
echo 'export PATH="/opt/homebrew/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

### Q2: Java 版本不正确

**错误**: `java: invalid target release: 17`

**解决**:

```bash
# 确认使用的是 JDK 17
java -version

# 如果版本不对，设置 JAVA_HOME
export JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-17.jdk/Contents/Home

# 添加到 ~/.zshrc 使其永久生效
echo 'export JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-17.jdk/Contents/Home' >> ~/.zshrc
```

### Q3: MySQL 无法启动

**错误**: `ERROR! The server quit without updating PID file`

**解决**:

```bash
# 检查错误日志
tail -n 50 /opt/homebrew/var/mysql/*.err

# 常见原因：磁盘空间不足
df -h

# 常见原因：权限问题
sudo chown -R $(whoami) /opt/homebrew/var/mysql

# 重新初始化 MySQL（谨慎操作，会删除数据）
brew uninstall mysql@8.0
brew install mysql@8.0
mysql_secure_installation
```

### Q4: npm 权限错误

**错误**: `EACCES: permission denied`

**解决**:

```bash
# 修复 npm 权限
sudo chown -R $(whoami) ~/.npm
sudo chown -R $(whoami) /opt/homebrew/lib/node_modules

# 或使用 npx（不推荐全局安装）
npx <package>
```

### Q5: Docker Desktop 无法启动

**错误**: Docker 图标一直显示启动动画

**解决**:

```bash
# 重启 Docker
osascript -e 'quit app "Docker"' && open /Applications/Docker.app

# 清理 Docker 缓存
docker system prune -a

# 检查虚拟化框架是否启用
# 系统设置 → 隐私与安全性 → 开发者 → "使用本机虚拟化"
```

### Q6: 端口 3306 被占用

**错误**: `ERROR 2002 (HY000): Can't connect to local MySQL server`

**解决**:

```bash
# 查看端口占用
lsof -i :3306

# 如果有其他进程占用，终止它
kill -9 <PID>

# 或者更改 MySQL 端口
# 编辑 /opt/homebrew/etc/my.cnf
# [mysqld]
# port = 3307
```

### Q7: Apple Silicon 兼容性问题

某些工具在 M1/M2 芯片上可能需要 Rosetta 2：

```bash
# 安装 Rosetta 2
softwareupdate --install-rosetta

# 为 Homebrew 安装 x86 版本（必要时）
arch -x86_64 brew install <package>
```

### Q8: Zsh 配置不生效

**解决**:

```bash
# 检查使用的 shell
echo $SHELL

# 如果不是 /bin/zsh，切换到 zsh
chsh -s /bin/zsh

# 重新加载配置
source ~/.zshrc
```

---

## IDE 推荐

### IntelliJ IDEA（后端开发）

```bash
# 使用 Homebrew 安装
brew install --cask intellij-idea

# 或安装社区版（免费）
brew install --cask intellij-idea-ce
```

### VS Code（前端开发）

```bash
# 安装 VS Code
brew install --cask visual-studio-code

# 推荐扩展
code --install-extension dbaeumer.vscode-eslint
code --install-extension esbenp.prettier-vscode
code --install-extension Vue.volar
code --install-extension bradlc.vscode-tailwindcss
```

---

## 下一步

环境配置完成后，继续阅读：

- [部署与启动文档](DEPLOYMENT.md) - 启动应用
- [项目 README](README.md) - 项目概述

### 快速启动项目

```bash
# 克隆项目
git clone <repository-url>
cd Slovak-Web

# 方式一：使用 Docker（推荐）
docker-compose up -d

# 方式二：开发模式
# 后端
cd backend
mvn spring-boot:run

# 前端（新终端）
cd frontend
npm install
npm run dev
```

---

## 需要帮助？

如果遇到问题：

1. 检查本文档的常见问题部分
2. 运行验证脚本确认所有依赖已安装
3. 查看软件的官方文档
4. 在项目 Issues 中搜索类似问题

---

**最后更新**: 2024年
**适用版本**: macOS 11+ / Java 17 / Node.js 20 / MySQL 8.0
