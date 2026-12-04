# totp-demo — Spring Boot TOTP 后端

一个完整可运行的 TOTP（基于时间的一次性密码）后端示例：
为账号信息生成密钥、生成二维码内容（otpauth:// URI 与 PNG 图片）、校验验证码。
参数与主流身份验证器 App 的约定一致：HMAC-SHA1、6 位、30 秒。

TOTP 生成 / 验证与二维码全部来自单独仓库的 SDK
（soberlevi/totp-sdk），本项目只写 REST 接口层：

| 能力 | 使用的库 | Maven 坐标 |
| --- | --- | --- |
| Web 接口 | Spring Boot Starter Web | org.springframework.boot:spring-boot-starter-web |
| 参数校验 | Spring Boot Starter Validation | org.springframework.boot:spring-boot-starter-validation |
| TOTP 生成 / 验证 / 二维码 | totp-sdk（单独仓库） | io.github.soberlevi:totp-sdk-spring-boot-starter:1.0.0-SNAPSHOT |
| 测试 | Spring Boot Starter Test (JUnit 5) | org.springframework.boot:spring-boot-starter-test |

引入 starter 后直接注入 `TotpSdk` 即可，不用任何配置。账号信息不能
包含冒号（含冒号接口返回 400），因为身份验证器会按冒号切分显示名。

## 环境要求

- JDK 8 或更高（Spring Boot 2.7.18，Java 8 即可编译运行）
- Maven 3.6.3+（或用你 IDE 自带的 Maven）

## 运行

SDK 还没有发布到 Maven 中央仓库，先克隆 totp-sdk 仓库，把 SDK
装到本地 Maven 仓库（只需一次，SDK 更新后再装一次）：

    git clone https://github.com/soberlevi/totp-sdk.git
    cd totp-sdk && mvn install

然后回到本项目：

    mvn spring-boot:run

或打包后运行：

    mvn clean package
    java -jar target/totp-demo-0.0.1-SNAPSHOT.jar

启动后服务监听 http://localhost:8080 。跑测试：

    mvn test

测试用 TotpSdk.create() 直接验证 SDK 的生成结果（URI 形状、无 issuer）
与错误码校验；算法层面的 RFC 6238 官方测试向量在 totp-sdk 仓库
自己的测试里覆盖。

## 接口

### 1. 生成密钥

    curl -X POST http://localhost:8080/api/totp/secret -H "Content-Type: application/json" -d '{"account":"user@example.com"}'

返回：

    {
      "account": "user@example.com",
      "secret": "JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP",
      "otpAuthUri": "otpauth://totp/user%40example.com?secret=...&algorithm=SHA1&digits=6&period=30",
      "digits": 6,
      "periodSeconds": 30
    }

otpAuthUri 就是二维码的文本内容，前端也可以自己把它渲染成二维码。

### 2. 获取二维码图片（PNG）

    curl "http://localhost:8080/api/totp/qrcode?account=user@example.com&secret=JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP" -o qrcode.png

用身份验证器 App（如 FreeOTP / 身份验证器）扫码即可完成绑定。

### 3. 校验验证码

    curl -X POST http://localhost:8080/api/totp/verify -H "Content-Type: application/json" -d '{"secret":"JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP","code":"123456"}'

返回 {"valid": true} 或 {"valid": false}。校验允许 ±1 个周期（30 秒）
的时钟偏差（SDK 固定参数，不可配置）。

## 目录结构

    src/main/java/com/example/totpdemo/
      TotpDemoApplication.java      启动类（TotpSdk 由 SDK starter 自动装配）
      web/TotpController.java       三个 REST 接口（注入 TotpSdk）
      web/GlobalExceptionHandler.java  校验失败统一转 400
      web/dto/                      请求 / 响应对象
    src/test/java/com/example/totpdemo/TotpSdkUsageTest.java

## 上生产前要注意

本项目是演示骨架，下面几点在真实系统里必须改：

- 密钥只在绑定时生成一次，加密后存到用户记录上；不要每次请求都生成。
- /verify 应按登录用户从服务端查密钥，不要像演示这样让客户端传 secret。
- /qrcode 不要把 secret 放在 URL 参数里；应绑定登录会话。
- 校验接口要限流（防暴力猜码）、并记录已用过的计数器防重放：
  同一个验证码在一个周期内只能成功一次。
- 服务器与手机都要开 NTP 时钟同步，TOTP 对时钟偏差很敏感。
- 全站 HTTPS。
