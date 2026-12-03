# totp-demo — Spring Boot TOTP 后端

一个完整可运行的 TOTP（基于时间的一次性密码）后端示例：
为账号信息生成密钥、生成二维码内容（otpauth:// URI 与 PNG 图片）、校验验证码。
参数与主流身份验证器 App 的约定一致：HMAC-SHA1、6 位、30 秒。

核心能力优先使用成熟库，本项目只写 Spring 装配与必要的薄封装：

| 能力 | 使用的库 | Maven 坐标 |
| --- | --- | --- |
| Web 接口 | Spring Boot Starter Web | org.springframework.boot:spring-boot-starter-web |
| 参数校验 | Spring Boot Starter Validation | org.springframework.boot:spring-boot-starter-validation |
| 验证码生成 / 校验（HOTP + TOTP 核心算法） | java-otp（jchambers） | com.eatthepath:java-otp:1.0.0 |
| Base32 编解码（密钥的存储 / 展示形式） | Apache Commons Codec | commons-codec:commons-codec:1.23.0 |
| 二维码编码 | ZXing | com.google.zxing:core / javase:3.5.3 |
| 测试 | Spring Boot Starter Test (JUnit 5) | org.springframework.boot:spring-boot-starter-test |

java-otp 是个很专注的库：零依赖，只做一件事——用一个密钥和时间点
生成 / 校验一次性密码。它不管下面这些，本项目用薄封装补上（都在
TotpService 里，一目了然）：

- 密钥生成：JDK 自带的 KeyGenerator 生成随机密钥字节，
  再用 Commons Codec 的 Base32 编码成 App 用的密钥字符串；
- otpauth:// URI 拼接：二维码的文本内容，按 App 约定格式手工拼；
- ±1 时间窗校验：java-otp 的 validate 只比对单个时间点，
  时钟偏差容错由调用方自己循环相邻周期实现。

## 环境要求

- JDK 17 或更高
- Maven 3.9+（或用你 IDE 自带的 Maven）

## 运行

    mvn spring-boot:run

或打包后运行：

    mvn clean package
    java -jar target/totp-demo-0.0.1-SNAPSHOT.jar

启动后服务监听 http://localhost:8080 。跑测试：

    mvn test

测试里用 RFC 6238 官方测试向量验证了整条链路（密钥
GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ 在 T=59s 时的 6 位码为 287082）。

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
的时钟偏差，可在 application.yml 里改 totp.allowed-discrepancy。

## 配置（application.yml 的 totp.*）

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| totp.digits | 6 | 验证码位数（java-otp 支持 6–8） |
| totp.period-seconds | 30 | 每个验证码的有效期（秒） |
| totp.allowed-discrepancy | 1 | 校验时前后各放宽几个周期 |
| totp.secret-bytes | 20 | 生成密钥的原始字节数（20 字节 = 160 bit = 32 个 Base32 字符） |
| totp.qr-size | 256 | 二维码图片边长（像素） |

## 目录结构

    src/main/java/com/example/totpdemo/
      TotpDemoApplication.java      启动类
      config/TotpProperties.java    totp.* 配置映射
      config/TotpConfig.java        把 java-otp 生成器与 Clock 装配为 Spring Bean
      service/TotpService.java      密钥 / URI / 当前码 / 校验（薄封装）
      service/QrCodeService.java    二维码 PNG 生成（直接调 ZXing）
      web/TotpController.java       三个 REST 接口
      web/GlobalExceptionHandler.java  校验失败统一转 400
      web/dto/                      请求 / 响应对象
    src/test/java/com/example/totpdemo/service/TotpServiceTest.java

## 上生产前要注意

本项目是演示骨架，下面几点在真实系统里必须改：

- 密钥只在绑定时生成一次，加密后存到用户记录上；不要每次请求都生成。
- /verify 应按登录用户从服务端查密钥，不要像演示这样让客户端传 secret。
- /qrcode 不要把 secret 放在 URL 参数里；应绑定登录会话。
- 校验接口要限流（防暴力猜码）、并记录已用过的计数器防重放：
  同一个验证码在一个周期内只能成功一次。
- 服务器与手机都要开 NTP 时钟同步，TOTP 对时钟偏差很敏感。
- 全站 HTTPS。
