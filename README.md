# Hinge Xposed

Hinge 待命助手是 [Hinge](https://github.com/Chengeeker/Hinge) 的可选 Xposed 模块。0.7.3 按待命协议识别兼容的 Hinge，在 Android 报告已绑定设备出现时为 Hinge 申请一次短时运行窗口。该功能处于实验阶段，默认关闭。下方历史版 0.5.1 不包含系统侧代码。

**[下载待命助手 0.7.3 · ARM64](https://github.com/Chengeeker/Hinge-Xposed/releases/download/v0.7.3/Hinge-Standby-0.7.3-arm64.apk)** · [发行说明](https://github.com/Chengeeker/Hinge-Xposed/releases/tag/v0.7.3)

包名 `com.hinge.standby`，构建号 22。APK SHA-256 为 `24e13cbae50c014c42f14545134b8696ac2607f2fcfbaf3b0fe969e44b2efe19`。

**历史版本**　**[下载待命助手 0.5.1 · ARM64](https://github.com/Chengeeker/Hinge-Xposed/releases/download/v0.5.1/Hinge-Standby-0.5.1-arm64.apk)** · [查看 0.5.1 发行说明](https://github.com/Chengeeker/Hinge-Xposed/releases/tag/v0.5.1) · [查看构建结果](https://github.com/Chengeeker/Hinge-Xposed/actions/workflows/standby-build.yml)

<details>
<summary>核对历史版 0.5.1 安装包</summary>

- 文件名 `Hinge-Standby-0.5.1-arm64.apk`
- 包名 `com.hinge.standby`，版本号 14
- APK SHA-256 `397e50d3f3280f4cd38e127f36dfcde4e4181927e6313ddf01cc9076a28f4138`

</details>

## 安装与启用

需要 Android 14 或更高版本、ARM64 设备、原签名 Hinge 和支持 [libxposed API](https://github.com/libxposed/api) 101 或 102 的框架。临时 root 可以配合运行中的 LSPosed 使用。重启手机后，临时 root 和框架可能需要重新启用。

1. 在 Windows Hinge 开启「60 秒 BLE 配对广播」，手机在「保活设置 → Windows 自动唤醒」完成绑定，允许附近设备权限。保持蓝牙开启、两端局域网互通。Hinge 从 3.8.0 起自带待命和重连，可先关闭所有保活开关验证基础收件。
2. 如需实验性系统增强，请使用同签名的待命助手 0.7.3 和下表中支持系统唤醒的 Hinge。限主用户和兼容的 Android 16、17。作用域限定为 Hinge 和系统框架。不选系统界面、蓝牙或其他应用。系统框架作用域会在系统进程加载代码，存在稳定性风险。如只使用普通待命，请保持模块停用。
3. 按框架提示使系统作用域生效。单独重启 Hinge 只能刷新应用端。临时 root 可能在重启后丢失，请先确认框架支持加载系统进程。旧客户端只使用应用内逻辑，建议保留旧版助手。
4. 等传输结束后重新打开 Hinge，在「保活设置」开启「Xposed 模块」。旧版偏好不会自动授权。开启时暂停常驻通知和透明悬浮窗，传输期间系统仍可能显示必要通知。
5. 锁屏并确认旧 TCP 已断开后，从已绑定电脑发送小文件。核对系统事件、重新认证、文件保存与电脑回执。只看到应用端加载或已授权，仍无法确认系统侧已工作。

## 查看状态

| 助手显示 | 含义与操作 |
| --- | --- |
| 已授权，等待系统事件 | 应用端已加载并允许接收。尚未证实系统侧已投递。 |
| 已收到系统唤醒 | 当前进程已核验来自系统的伴生设备事件。收件结果另看文件和电脑回执。 |
| 模块已生效 | 旧版 Hinge 的应用内待命策略已启用。 |
| 模块已加载，尚未开启 | 在 Hinge 的「保活设置」开启「Xposed 模块」。 |
| 模块未生效 | 当前 Hinge 进程未加载模块。检查框架和作用域，再重启 Hinge 进程。 |
| 未收到状态 | 助手暂时无法确认。先打开 Hinge，再返回助手刷新。 |

「状态」只在打开或手动刷新时查询已运行的原签名 Hinge。最近记录中的蓝牙请求、会话恢复和文件保存是三个独立事件。蓝牙监听登记成功并不能保证每次锁屏都能收到系统投递。

### 版本兼容性

从 Hinge 3.11.1+247 起，主应用在应用清单中用整型 `com.hinge.office.STANDBY_API` 声明待命协议。协议 1 包括 `activate(Application)` 入口、状态查询 V2、主应用开关和系统唤醒 V1。普通升级只要沿用协议 1，即可继续使用已安装的助手 0.7.0 至 0.7.3，无需同步更新助手。

助手会核验主应用的包名和签名。新版主应用缺少声明、声明格式有误或协议未知时，助手会停用增强。仅以下历史版本按内部版本号兼容。

| Hinge 版本与声明 | 待命助手 0.7.3 的行为 |
| --- | --- |
| 247 起声明协议 1，或历史版 243–246 | 蓝牙待命、文件唤醒优先级、认证、收件和重连均由 Hinge 独立完成，模块提供可选系统唤醒。 |
| 236–242 | 支持状态面板和主应用内的「Xposed 模块」开关。 |
| 235 | 加载后直接启用待命策略。可在助手查看状态，常驻通知和透明悬浮窗可手动关闭。 |
| 225–234 | 支持蓝牙恢复和界面多播锁管理。可在连接诊断首行查找 `hinge_standby v1`。 |
| 其他版本 | 暂不接入，保留原有行为。 |

## 使用与停用

- **隐藏桌面图标**　在助手「设置 → 助手外观」关闭「在桌面显示图标」，无需重启。要恢复，可从 LSPosed 的模块设置进入助手，或长按系统快捷设置中的「打开 Hinge」磁贴。单击磁贴会打开原签名 Hinge。
- **调整外观**　「状态」「指南」「设置」通过 Lucent UI 悬浮底栏切换。可单独为助手选择液态玻璃样式、调整参数和保存预设。
- **临时停用**　在 Hinge 的「保活设置」关闭「Xposed 模块」，常驻通知和透明悬浮窗恢复原偏好。
- **完全停用**　先关闭 Hinge 内的模块开关。等传输结束，在 LSPosed 停用助手，按框架提示卸载系统侧代码，再重新打开 Hinge。无需清除应用数据或解除电脑绑定。

## 工作原理与限制

应用端只为新版 Hinge 接入开关和状态。系统侧只观察伴生设备服务的两个出现回调，不改变系统方法的结果。只处理主用户、原签名、独占 UID、协议兼容且明确授权的 Hinge。强行停止、挂起、未解锁用户、组件关闭和接口不匹配时跳过增强。不改全局冻结策略或永久电池白名单。

系统事件只发送给 Hinge 的非导出接收器，申请最长 20 秒的临时窗口。每分钟最多一次，滚动一小时最多六次。Hinge 再核验来源、时效和当前绑定。文件仍使用原有的认证连接。若系统未报告设备出现、蓝牙地址变化或厂商限制后台，增强可能没有机会运行。长锁屏下的送达率与耗电需按机型实测。

助手声明了联网权限，仅在你点按「检查更新」时访问 GitHub，查询本仓库的公开发行记录，必要时读取公开构建配置以核对版本号。切换通道只保存选择。你可以在「设置 → 关于与支持」离线查看开放源代码许可与隐私政策。

代码会在选中的宿主进程内执行，请使用可信来源的框架和模块，反馈时请勿公开完整诊断。

## 源码与构建

本项目从 [Hinge v3.7.0 的 standby 目录](https://github.com/Chengeeker/Hinge/tree/9bef666ace48cf7f45df449de1cc935310323c26/standby) 独立出来。运行时源码、资源和测试位于 [src](src)，无需检出 Hinge 主应用或 [Hinge Relay](https://github.com/Chengeeker/Hinge-Relay)。

[GitHub Actions 工作流](.github/workflows/standby-build.yml) 使用 JDK 21 和 Gradle 9.8.2，检出固定版本的 [Lucent UI](https://github.com/Chengeeker/LucentUI/tree/9ab8b93c91aabd994c6229913227b6e38388e5a1)，运行单元测试、Release lint 和 ARM64 构建，并检查权限、作用域及模块入口。可在 Actions 页面选择 **Run workflow** 手动触发。

工作流产物为未签名 APK 和 SHA-256 校验文件。覆盖安装和系统增强均需原签名配套版本。上方历史包仅用于旧版客户端。

项目采用 [MITNC-1.0 许可证](LICENSE)。第三方许可见 [licenses](src/main/assets/licenses)。
