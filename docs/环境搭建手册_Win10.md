# Win10 开发环境搭建手册（研究生培训）

> 适用对象：本次课程的学生机器（Windows 10，64 位）。
> 安装包请按本手册列出的「安装包名称」自行下载后离线安装，下文不再给出下载地址。
> 全部安装完成后，用文末「验收清单」逐项核对。

---

## 一、版本选型总览

| 组件 | Win10 支持情况 | 推荐安装版本 | 安装包名称（自行下载） |
|---|---|---|---|
| Java JDK | 支持 JDK 8/11/17/21 等 | **JDK 8（Temurin/OpenJDK，免费）** | `OpenJDK8U-jdk_x64_windows_hotspot_*.msi` |
| Node | 支持 18/20/22/24（64 位） | **Node 20 LTS** 或 **Node 22 LTS** | `node-v20.*-x64.msi` |
| Git | 支持 2.x | 最新稳定版（约 2.4x） | `Git-2.*-64-bit.exe` |
| MySQL | 支持 5.7、8.0、8.4 LTS、9.x | **MySQL 8.0.45（64 位离线版）** | `mysql-installer-community-8.0.45.0.msi` |
| CodeBuddy | 支持 Win10/11（64 位） | 官方桌面客户端（AI 代码编辑器） | `CodeBuddy-Setup-x64-*.exe` |

> JDK 授权提醒：优先使用 **Temurin（Adoptium）OpenJDK 8**，免费且可商用；Oracle 官方 JDK 8 在 8u202 之后商用需付费，且下载需 Oracle 账号。

> MySQL 提醒：务必选 **Windows (x86, 64-bit)** 的 `mysql-installer-community-8.0.45.0.msi`（约 556M 的离线完整版），不要下 32 位，也不要下只有 2.1M 的 `*-web-community-*`（需联网安装）。

---

## 二、Java JDK 8 安装

1. 双击 `OpenJDK8U-jdk_x64_windows_hotspot_*.msi`，一路 Next。
2. 安装界面务必勾选：
   - **Set JAVA_HOME variable**
   - **Add to PATH**
3. 默认安装路径：`C:\Program Files\Eclipse Adoptium\jdk-8.x.x.x-hotspot\`

**验证：**
```bat
java -version
javac -version
echo %JAVA_HOME%
```
看到 `1.8.0_xxx` / `openjdk version "1.8..."` 且 `JAVA_HOME` 输出 JDK 目录即成功。

---

## 三、Node 安装（Win10）

1. 双击 `node-v20.*-x64.msi`（或 22 LTS），一路 Next，默认会把 `node` 和 `npm` 加入 PATH。
2. 建议安装路径默认：`C:\Program Files\nodejs\`

**验证 + 配置国内镜像（提速）：**
```bat
node -v
npm -v
npm config set registry https://registry.npmmirror.com
```

---

## 四、Git 安装（Win10）

1. 双击 `Git-2.*-64-bit.exe`，一路 Next，关键选项：
   - **Select Components**：默认勾选（含 Git Bash、Git GUI）。
   - **Choosing the default editor**：选 `Visual Studio Code`（已装）或 `Notepad++`，避免默认 Vim 新手不会退出。
   - **Adjusting the name of the initial branch**：选 `Override the default branch name` 并填 `main`。
   - **PATH environment**：选 `Git from the command line and also from 3rd-party software`。
   - **Line ending conversions**：选默认 `Checkout Windows-style, commit Unix-style`。
2. 其余默认 → Install。

**验证 + 基础配置：**
```bat
git --version
git config --global user.name  "你的名字"
git config --global user.email "你的邮箱@example.com"
git config --global init.defaultBranch main
git config --global --list
```

**配合 GitHub / 远程仓库（可选）：**
```bat
ssh-keygen -t ed25519 -C "你的邮箱@example.com"
# 把 ~/.ssh/id_ed25519.pub 内容加到 GitHub → Settings → SSH keys
ssh -T git@github.com
```

---

## 五、MySQL 8.0.45 安装（Win10）

1. 双击 `mysql-installer-community-8.0.45.0.msi` → 选 **Developer Default** 或 **Server only** → Next。
2. 类型配置选 **Standalone MySQL Server**。
3. 网络类型默认；认证方式选 `Use Strong Password Encryption`（默认）。
4. 设置 **root 密码**（务必记住）；可勾选 `Add User` 建一个普通账号。
5. 一路 Next → Execute → 完成。默认服务名 `MySQL80`，开机自启。

**验证：**
```bat
mysql -u root -p
```
输入密码进入 `mysql>` 提示符后执行：
```sql
SELECT VERSION();
```
能显示 `8.0.45` 即成功。

**常见问题：** 若 `mysql` 不是内部命令，把 `C:\Program Files\MySQL\MySQL Server 8.0\bin` 加入系统 PATH。

---

## 六、CodeBuddy 安装（Win10）

> CodeBuddy 是腾讯云出品的 AI 代码编辑器（基于混元代码大模型），提供技术对话、代码补全、代码诊断与优化等能力，可作为学生主力编码工具。

1. 从 CodeBuddy 官网下载 Windows 版安装包（按处理器架构选 x64）。
2. 双击 `CodeBuddy-Setup-x64-*.exe`，按安装向导一路 Next 完成安装（默认会创建桌面快捷方式）。
3. 首次打开 CodeBuddy，使用微信/手机号等方式**登录账号**；登录成功即进入编辑器主界面。
4. 如需中文界面：左下角头像 → 设置 → 切换界面语言为中文。

**可选：VS Code / IDEA 插件方式**
- 若学生已装 VS Code 或 IntelliJ IDEA，也可直接在对应插件市场搜索 `CodeBuddy` 安装插件，无需单独安装桌面客户端。

**验证：**
- 打开 CodeBuddy 客户端，登录后标题栏/关于页能看到版本号即安装成功。
- 在对话框中随便问一句（如「写个 hello world」），能正常返回回答即 AI 能力可用。

---

## 七、验收清单（学生机器交付标准）

在命令提示符（CMD）中逐项执行，全部正常输出即合格：

```bat
java -version   # 1.8.x
javac -version  # 1.8.x
node -v         # v20.x 或 v22.x
npm -v          # 对应版本
git --version   # git version 2.x.x
mysql -V        # Ver 8.0.45 for Win64
```
- CodeBuddy：打开客户端能登录并正常使用 AI 对话即合格。
