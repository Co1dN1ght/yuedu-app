# 阅读 · 自用定制版

基于 **Legado with MD3** 的纯个人自用深度定制版,内置经过深度质检的精选书源与精选开源楷体,开箱即搜即读。

这个仓库不是上游的自动镜像:默认数据、交互策略和发布节奏都由维护者按自用标准人工筛选与取舍。脚本和 AI 只承担检索、批量校验和重复劳动,保留什么、拦什么、什么时候发版,由人判断。

> ⚠️ **仅供个人本地学习研究使用,不分发、不商用。** 本项目不存储任何小说/漫画内容,仅包含指向第三方网站的解析规则;全部代码遵循上游 **GPL-3.0** 许可(见 [LICENSE](LICENSE))。如需使用原版,请访问上游仓库。

## 相对上游的定制内容

| 定制 | 说明 |
|---|---|
| **内置精选书源 476 条** | 来自 43 个上游仓库的聚合去重池,经硬性质检(剔除缺正文规则/无入口/测试占位/上游标死源)后按质量分排序,并从 600 条中剔除最早未更新的 20% 及强制验证码搜索源;首启自动导入 |
| **内置 TTS 朗读源 545 条** | HTTP TTS 在线朗读引擎,首启自动导入 |
| **内置 RSS 订阅源 200 条** | 精选订阅,首启自动导入 |
| **内置 3 款开源楷体** | 霞鹜文楷 Regular / Medium、芫荽;首启自动搬运至字体目录,字体选择器直接可选 |
| **书源质检与更新管线** | `按 bookSourceUrl 去重 → 硬性剔除劣质 → 质量分降序 → customOrder 重编`,配套一键更新脚本与 GitHub 分发仓库 |
| **书源交互治理(默认开启)** | 批量搜索、换源、书架导入等后台链路通过 `NoSourceInteraction` 禁止书源弹出内置浏览器或验证码窗口;等待人工验证的调用会直接失败,不再阻塞整轮搜索 |
| **移除应用内更新** | 不再请求更新清单;新版统一从 GitHub Releases 手动下载,避免应用内更新链与自签名包冲突 |
| **自签名发布流水线** | 维护者本地生成并备份签名密钥,CI 通过 Actions Secrets 使用;Release 同时产出 core / comic 两种产品与三种 ABI |
| **界面定制** | 应用名「阅读」,定制图标 |

除上述定制外,其余功能沿用上游(MD3 设计、预测性返回、漫画 AI 翻译、有声书等),详见上游仓库说明。

## 人在回路

这个仓库的定制不是跑一遍脚本就结束:

- 书源保留 476 条、从 600 条中剔除最早未更新的 20% 和强制验证码搜索源,比例与标准由维护者按实际搜索体验决定;
- 搜索、换源、导入等链路里哪些书源交互必须拦截,由维护者根据日常使用中的弹窗和卡顿逐项确认;
- 字体从 27 款精简到 3 款楷体,应用内更新被整体移除,都是为了让自用包更轻、行为更可预期;
- 每次 Release 的包型、ABI、版本号和发布时间,由维护者在构建前确认。

自动化脚本和 AI 工具可以负责抓取、去重、批量校验和构建,但它们不替代人的判断:一条书源是否还值得留、一个交互是否该放行、一个包是否该发布,最终由维护者决定。

## 书源分发与更新

- 书源合集仓库:**[Co1dN1ght/yuedu-shuyuan](https://github.com/Co1dN1ght/yuedu-shuyuan)**(小文件走 jsDelivr,全量大文件走 Release)
- 本机一键更新管线:重聚合 43 个上游仓库 → 质检去重 → 推送 GitHub;手机端在「订阅」页一键拉取

## 从源码构建

要求 JDK 21、Python 3.11+、Android SDK(平台 36 / 37.x):

```shell
git submodule update --init modules/miuix modules/coui modules/mochi
python scripts/prepare-ui-forks.py
./gradlew assembleAppComicRelease -PenableAbiSplits=false \
  -PRELEASE_STORE_FILE=<密钥路径> -PRELEASE_STORE_PASSWORD=<密码> \
  -PRELEASE_KEY_ALIAS=<别名> -PRELEASE_KEY_PASSWORD=<密码> \
  --no-configuration-cache
```

注意:**项目路径不要包含非 ASCII 字符**(AGP 会拒绝;若必须,可加 `android.overridePathCheck=true`,但 Windows 下不保证一切正常);`GRADLE_USER_HOME` 建议与项目同盘(KSP 在 Windows 跨盘符会失败);`clean` 会删除 `build/ui-forks/maven`,之后需重跑 `prepare-ui-forks.py`。

## 发布与签名

- 发布入口:**[GitHub Releases](https://github.com/Co1dN1ght/yuedu-app/releases)**;3.26.32 是首个使用新签名密钥的正式版。
- 签名密钥由维护者在本地生成并离线备份;CI 通过仓库 Actions Secrets(`SIGNING_KEY`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`)注入,私钥不进入仓库。
- `Release APK` 工作流在 `main` 分支手动触发,生成 core / comic 两种产品,各自包含 `arm64-v8a`、`armeabi-v7a` 和 `universal` 三种 APK,并附带 R8 mapping。
- 3.26.32 起使用新签名密钥。从旧版升级需要先卸载一次旧包;之后同密钥的新版本可以直接覆盖安装。

## 致谢

本项目站在以下巨人的肩膀上,深深致谢:

### 核心上游

- **[gedoor/legado](https://github.com/gedoor/legado)** —— 「阅读 3.0」本尊,一切的原点
- **[HapeLee/legado-with-MD3](https://github.com/HapeLee/legado-with-MD3)** —— 本仓库的直接上游:Material Design 3 重构、Jetpack Compose 迁移与大量体验增强
- [Luoyacheng/yuedu](https://github.com/Luoyacheng/yuedu) · [rimvoid/legado](https://github.com/rimvoid/legado) —— 上游分支的扩展功能来源

### UI 库

- [ItosEO/COUI-Kit](https://github.com/ItosEO/COUI-Kit) —— Compose 复刻 ColorOS 17 风格
- [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix) —— HyperOS 风格 Compose 组件库
- [feice11/mochi-compose](https://github.com/feice11/mochi-compose) —— 软弹跟手的 Compose 动效组件
- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) · [jordond/MaterialKolor](https://github.com/jordond/MaterialKolor) · [Calvin-LL/Reorderable](https://github.com/Calvin-LL/Reorderable)

### 字体(均为 SIL OFL / 开源许可)

- **[lxgw](https://github.com/lxgw)** —— 霞鹜文楷
- **[ButTaiwan](https://github.com/ButTaiwan)** —— 芫荽(台湾教育部标准楷书)

### 书源来源(43 个聚合仓库的代表性致谢)

[ZGQ-inc/source](https://github.com/ZGQ-inc/source) · [shidahuilang/shuyuan-bak](https://github.com/shidahuilang/shuyuan-bak) · [tickmao/Novel](https://github.com/tickmao/Novel) · [Luoyacheng/yuedu](https://github.com/Luoyacheng/yuedu) · [jiwangyihao/source-j-legado](https://github.com/jiwangyihao/source-j-legado) · [liufuyou/read](https://github.com/liufuyou/read) · [XIU2/Yuedu](https://github.com/XIU2/Yuedu) · [aoaostar/legado](https://github.com/aoaostar/legado) · [scaryburial/legado-book-sources](https://github.com/scaryburial/legado-book-sources) · [farfarfun-read/funread-cache](https://github.com/farfarfun-read/funread-cache) · [GEd520/legado-sources](https://github.com/GEd520/legado-sources) · [cjj200011222/legado-booksource](https://github.com/cjj200011222/legado-booksource) · [ll1791/YueDu-ShuYuan](https://github.com/ll1791/YueDu-ShuYuan) · [DowneyRem/PixivSource](https://github.com/DowneyRem/PixivSource) 等

> 书源均为社区公开分享的解析规则,版权归原作者/整理者所有;若涉及侵权请联系对应仓库处理。

## 许可

- 代码:遵循上游 **GPL-3.0**([LICENSE](LICENSE))
- 字体:各随其源,均为 SIL OFL 1.1 等开源许可
- 本仓库内容(含书源 JSON)仅供个人学习研究,禁止任何形式的分发与商用
