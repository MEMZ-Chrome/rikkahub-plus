<div align="center">
  <img src="docs/icon.png" alt="App 图标" width="100" />
  <h1>RikkaHub Plus</h1>

一个原生 Android LLM 聊天客户端，支持切换不同的供应商进行聊天 🤖💬

[English](README_EN.md) | 简体中文

</div>

<div align="center">
  <img src="docs/img/poster.png" alt="RikkaHub Plus" width="800" />
</div>

> [!NOTE]
> 本项目是 [RikkaHub](https://github.com/rikkahub/rikkahub) 的个人修改版，与上游无关，上游也不接收第三方改动。
> 除下面列出的几处调整外，其余代码与上游 `master` 保持一致。

## 🚀 下载

🔗 [前往 Releases 下载 APK](../../releases/latest)

由 GitHub Actions 在每次推送到 `master` 时构建，可直接覆盖安装升级。包名与官方版不同，两者可以共存，互不覆盖。

## 功能

基础功能同上游 [RikkaHub](https://github.com/rikkahub/rikkahub)，以下是本仓库改动和新增的部分：

- **Phone Use**
  - 兼容 Android 8.0 – 10：通过手动授权的录屏取帧替代无障碍截图（设置 → 助手 → 本地工具 → Phone Use → 屏幕捕获，仅 Android 11 以下显示；关闭开关或重启应用即停）。
  - 支持 Shizuku 和 root：除无障碍外可选 Shizuku 或 root 执行操作，首次打开先选执行方式（设置 → 助手 → 本地工具 → Phone Use → 执行方式；这两种方式输入非 ASCII 文字走剪贴板粘贴，少数应用可能不支持）。
  - 禁用应用改为自选：去掉上游写死的支付/银行（含微信）黑名单，默认不限制，按需在「禁用的应用」里勾选即可。
- **启动任务**
  - 在设置根页增加「启动任务」，可设定默认执行工作区并添加多条命令，支持每次启动、每天首次、每周首次或仅一次触发。本地工作区复用后台命令与前台保活，适合启动应用时拉起本地 MCP 等常驻服务，也支持手动运行、停止和实时查看日志。
- **DeepSeek Web 联网搜索**
  - 在「设置 → 联网搜索」新增 DeepSeek Web 服务，支持应用内网页登录提取 Token，免费调用 DeepSeek 联网搜索并解析来源，可在设置页自定义传给主模型的搜索工具提示词。
- **首页自定义短语**
  - 在「设置 → 偏好设置 → 界面偏好设置 → 首页自定义短语」编写 JS 脚本，新对话空白页居中展示自定义图片与短语，点击直接填入输入框。支持浅/深色双图、本地缓存静默刷新以及 Rive (`.riv`) 动效。
- **更新检查与代理**
  - 应用内更新改指向本仓库 Release；可在「设置 → 偏好设置 → 网络 → 更新代理域名」填写 GitHub 代理，检查更新和下载安装包均走代理。
- **移除 Firebase**
  - 去掉 Firebase 统计与崩溃上报，不再上报使用数据，也不需要 `google-services.json` 就能直接编译。
- **移除赞助商与推广内容**
  - 移除全部内置第三方赞助商提供商、推荐提供商弹窗、赞助页与 100 次启动赞助弹窗、返佣链接/请求头及赞助商资源文件，仅保留官方厂商与通用聚合平台。

## 🛠️ 开发

用 [Android Studio](https://developer.android.com/studio) 直接打开即可，不需要额外放置
`google-services.json`（上游 README 里那条要求在本项目不适用）。

```bash
# 编译 APK
./gradlew assembleGithubRelease
```

技术栈与上游一致：

- [Kotlin](https://kotlinlang.org/)（开发语言）
- [Koin](https://insert-koin.io/)（依赖注入）
- [Jetpack Compose](https://developer.android.com/jetpack/compose)（UI 框架）
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)（偏好数据存储）
- [Room](https://developer.android.com/training/data-storage/room)（数据库）
- [Coil](https://coil-kt.github.io/coil/)（图片加载）
- [Material 3 Expressive](https://m3.material.io/)（UI 设计）
- [Navigation 3](https://developer.android.com/guide/navigation/navigation-3)（导航）
- [OkHttp](https://square.github.io/okhttp/)（HTTP 客户端）
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)（JSON 序列化）

### 构建与同步上游

CI 配置在 `.github/workflows/build.yml`：推送到 `master` 产出 APK artifact，打 `v*` tag 会额外发一个
prerelease。

```bash
# 同步上游
git fetch upstream
git merge upstream/master
```

## 📄 许可证

本项目基于 [GNU Affero General Public License v3.0](LICENSE) (AGPL-3.0) 开源，与上游一致。
