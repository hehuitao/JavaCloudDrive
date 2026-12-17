# JavaCloudDrive · 线下开发
## 1. 同步项目
每人在 Windows 上准备 JDK 11 或更高、MySQL 8（mysql 命令可用，端口 3306，启用 TLS）、IDEA。已有仓库先提交自己的改动。首次克隆执行：

```powershell
git clone -b develop https://github.com/hehuitao/JavaCloudDrive.git
cd JavaCloudDrive
```

在干净工作区切换到自己的分支，以下以 B 为例。只有本地没有 feature/upload 时，git switch 才会自动从同名远程分支创建。

```powershell
git fetch origin
git switch feature/upload
git merge origin/develop
```

## 2. 首次启动
在仓库根目录执行。离线包已含 lib，可直接用第一条命令校验。第二条提示输入自己电脑的 MySQL root 密码，已初始化的电脑跳过第二条。

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\dependencies.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\setup.ps1
```

脚本新建或复用 java_cloud_drive 库和四张表，专用账号只获该库增删改查权限。runtime/db.properties 仅本机使用，禁止分享。IDEA 打开根目录，检查 Project SDK 指向本机 JDK，运行 server/Main.java，工作目录为仓库根目录。也可双击 start.cmd。访问 http://127.0.0.1:18081/index.html 。端口占用时运行 .\start.cmd 18083 并访问 18083。仅绑定本机地址，各机数据独立。

## 3. 第一轮分工（45 分钟）
|人员与分支|server / client|可独立验收的任务|
|---|---|---|
|A feature/user|User、UserDao、Passwords、Main、common、app.js|维护公共接口、会话和数据库，负责整合|
|B feature/upload|Upload.java / upload.html|先校验格式和同名文件，再与 E 协调磁盘路径和写库|
|C feature/manage|Manage.java / manage.html|先做搜索和排序，保证只列出当前用户文件|
|D feature/share|ShareApi.java / share.html|支持过期和取消，给 E 统一分享校验方法|
|E feature/download|Download.java / download.html|加下载进度，验证错误提取码和文件 ID 被拒绝|

每人只提交自己负责的文件。页面片段保留 form 和 pre。如需独立 JS，在自己的模块里写 ES 模块并和 A 约定加载入口。公共协议和表结构改动先协调。各分支提交后发起到 develop 的 PR，A 合并后再测。

## 4. 当前接口约定
同源 Cookie 会话，30 分钟无操作过期。除上传外 POST 使用 application/x-www-form-urlencoded。请求不传 userId。普通响应为 JSON，例如：

```json
{"success":true,"code":200,"message":"上传成功","data":{"fileId":1}}
```

|路径|方法与参数|成功结果|
|---|---|---|
|/api/user|GET 查看身份；POST action=register 或 login 加 username、password；POST action=logout|message 展示状态。注册后另行登录。账号 2～32 位，密码 8～128 位|
|/api/upload|POST multipart/form-data，字段 file|data.fileId，当前限单文件 5 MiB|
|/api/manage|GET|data 为 fileId、fileName、fileSize 对象数组|
|/api/share|POST fileId|data.token、data.code，提取码保留前导零|
|/api/download|POST fileId，非本人还需 token、code|成功返回文件流，失败返回 JSON|

常见错误包括 400 参数错误、401 未登录或密码错误、403 下载拒绝、404 文件不可用、409 账号重复、413 超限、503 数据库异常。服务端用 Drive.user(req) 获取 Long，DB.open() 返回 JDBC 连接，用 try-with-resources 释放。各业务模块负责资源归属校验。

## 5. 合并后验收（15 分钟）
普通窗口注册登录并上传文本，创建分享。隐私窗口用另一账号确认列表为空，直接下载原文件应返回 403。退出后用正确的文件 ID、令牌和提取码下载，比较内容。重启后验证仍可登录。当前只持久化账号，文件和分享暂存在内存，禁止上传真实资料。
