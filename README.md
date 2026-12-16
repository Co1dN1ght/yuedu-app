# 阅读 · 自用定制版

基于 **Legado with MD3** 的纯个人自用深度定制版,内置经过深度质检的精选书源与全套开源阅读字体,开箱即搜即读。

> ⚠️ **仅供个人本地学习研究使用,不分发、不商用。** 本项目不存储任何小说/漫画内容,仅包含指向第三方网站的解析规则;全部代码遵循上游 **GPL-3.0** 许可(见 [LICENSE](LICENSE))。如需使用原版,请访问上游仓库。

## 相对上游的定制内容

| 定制 | 说明 |
|---|---|
| **内置精选书源 476 条** | 来自 43 个上游仓库的聚合去重池,经硬性质检(剔除缺正文规则/无入口/测试占位/上游标死源)后按质量分排序,并从 600 条中剔除最早未更新的 20% 及强制验证码搜索源;首启自动导入 |
| **内置 TTS 朗读源 545 条** | HTTP TTS 在线朗读引擎,首启自动导入 |
| **内置 RSS 订阅源 200 条** | 精选订阅,首启自动导入 |
| **内置 27 款开源阅读字体** | 霞鹜文楷全系 / 屏幕阅读版 / GB 版、芫荽、霞鹜新晰黑、思源宋体 SC 全权重;首启自动搬运至字体目录,字体选择器直接可选 |
| **书源质检与更新管线** | `按 bookSourceUrl 去重 → 硬性剔除劣质 → 质量分降序 → customOrder 重编`,配套一键更新脚本与 GitHub 分发仓库 |
| **界面定制** | 应用名「阅读」,定制图标 |

其余功能与上游完全一致(MD3 设计、预测性返回、漫画 AI 翻译、有声书等),详见上游仓库说明。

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

- **[lxgw](https://github.com/lxgw)** —— 霞鹜文楷全系(标准 / 屏幕阅读版 / GB / 等宽)、霞鹜新晰黑
- **[ButTaiwan](https://github.com/ButTaiwan)** —— 芫荽(台湾教育部标准楷书)
- **[Adobe + Google](https://github.com/adobe-fonts/source-han-serif)** —— 思源宋体

### 书源来源(43 个聚合仓库的代表性致谢)

[ZGQ-inc/source](https://github.com/ZGQ-inc/source) · [shidahuilang/shuyuan-bak](https://github.com/shidahuilang/shuyuan-bak) · [tickmao/Novel](https://github.com/tickmao/Novel) · [Luoyacheng/yuedu](https://github.com/Luoyacheng/yuedu) · [jiwangyihao/source-j-legado](https://github.com/jiwangyihao/source-j-legado) · [liufuyou/read](https://github.com/liufuyou/read) · [XIU2/Yuedu](https://github.com/XIU2/Yuedu) · [aoaostar/legado](https://github.com/aoaostar/legado) · [scaryburial/legado-book-sources](https://github.com/scaryburial/legado-book-sources) · [farfarfun-read/funread-cache](https://github.com/farfarfun-read/funread-cache) · [GEd520/legado-sources](https://github.com/GEd520/legado-sources) · [cjj200011222/legado-booksource](https://github.com/cjj200011222/legado-booksource) · [ll1791/YueDu-ShuYuan](https://github.com/ll1791/YueDu-ShuYuan) · [DowneyRem/PixivSource](https://github.com/DowneyRem/PixivSource) 等

> 书源均为社区公开分享的解析规则,版权归原作者/整理者所有;若涉及侵权请联系对应仓库处理。

## 许可

- 代码:遵循上游 **GPL-3.0**([LICENSE](LICENSE))
- 字体:各随其源,均为 SIL OFL 1.1 等开源许可
- 本仓库内容(含书源 JSON)仅供个人学习研究,禁止任何形式的分发与商用
