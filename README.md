# Hinge Xposed

Hinge 待命助手是 [Hinge](https://github.com/Chengeeker/Hinge) 的可选 Xposed 模块。电脑发文件时，Android 可以通过蓝牙事件通知手机尝试恢复连接。空闲时，助手帮助 Hinge 缩短持锁时间，在蓝牙重新开启后恢复监听，并减少不必要的重连。

**[下载待命助手 0.5.1 · ARM64](https://github.com/Chengeeker/Hinge/releases/download/v3.7.0/Hinge-Standby-0.5.1-arm64.apk)** · [下载配套 Hinge 3.7.0](https://github.com/Chengeeker/Hinge/releases/tag/v3.7.0) · [查看构建结果](https://github.com/Chengeeker/Hinge-Xposed/actions/workflows/standby-build.yml)

<details>
<summary>核对安装包</summary>

- 文件名 `Hinge-Standby-0.5.1-arm64.apk`
- 包名 `com.hinge.standby`，版本号 14
- APK SHA-256 `397e50d3f3280f4cd38e127f36dfcde4e4181927e6313ddf01cc9076a28f4138`

</details>

## 安装与启用

需要 Android 14 或更高版本、ARM64 设备、原签名 Hinge 和支持 [libxposed API](https://github.com/libxposed/api) 101 或 102 的框架。临时 root 可以配合运行中的 LSPosed 使用。重启手机后，临时 root 和框架可能需要重新启用。

1. 安装 Hinge 和待命助手，在 LSPosed 启用「Hinge 待命助手」。**作用域只选 Hinge**（`com.hinge.office`），无需勾选系统框架、系统界面或蓝牙应用。
2. 等文件传输结束，打开助手的「指南」，点第 2 步进入 Hinge 应用信息。强行停止 Hinge 后重新打开。首次启用、更新模块或更改作用域时通常只需重启 Hinge 进程，无需软重启或重启手机。
3. 在 Hinge 的「保活设置」开启「Xposed 模块」。加载成功后开关才可用。开启期间，常驻通知和透明悬浮窗会关闭并锁定。系统仍可能显示工作期间的前台服务通知。
4. 第一次使用电脑唤醒时，在 Windows 版 Hinge 开启「60 秒 BLE 配对广播」。在手机「保活设置 → Windows 自动唤醒」绑定电脑，并允许附近设备权限。保持蓝牙开启，两端局域网互通。
5. 返回助手的「状态」页，检查模块、电脑绑定和蓝牙监听。可从电脑发送一份小文件，核对手机保存记录和电脑回执。

## 查看状态

| 助手显示 | 含义与操作 |
| --- | --- |
| 模块已生效 | 待命策略已开启。收件还需要电脑绑定和蓝牙授权。 |
| 模块已加载，尚未开启 | 在 Hinge 的「保活设置」开启「Xposed 模块」。 |
| 模块未生效 | 当前 Hinge 进程未加载模块。检查框架和作用域，再重启 Hinge 进程。 |
| 未收到状态 | 助手暂时无法确认。先打开 Hinge，再返回助手刷新。 |

「状态」只在打开或手动刷新时查询已运行的原签名 Hinge。最近记录中的蓝牙请求、会话恢复和文件保存是三个独立事件。蓝牙监听登记成功并不能保证每次锁屏都能收到系统投递。

### 版本兼容性

| Hinge 内部版本号 | 待命助手 0.5.1 的行为 |
| --- | --- |
| 236–242 | 支持状态面板和主应用内的「Xposed 模块」开关。 |
| 235 | 加载后直接启用待命策略。可在助手查看状态，常驻通知和透明悬浮窗可手动关闭。 |
| 225–234 | 支持蓝牙恢复和界面多播锁管理。可在连接诊断首行查找 `hinge_standby v1`。 |
| 其他版本 | 暂不接入，保留原有行为。 |

## 使用与停用

- **隐藏桌面图标**　在助手「设置 → 助手外观」关闭「在桌面显示图标」，无需重启。要恢复，可从 LSPosed 的模块设置进入助手，或长按系统快捷设置中的「打开 Hinge」磁贴。单击磁贴会打开原签名 Hinge。
- **调整外观**　「状态」「指南」「设置」通过 Lucent UI 悬浮底栏切换。可单独为助手选择液态玻璃样式、调整参数和保存预设。
- **临时停用**　在 Hinge 的「保活设置」关闭「Xposed 模块」，常驻通知和透明悬浮窗恢复原偏好。
- **完全停用**　等传输结束，在 LSPosed 停用助手，再强行停止并重新打开 Hinge。无需清除应用数据或解除电脑绑定。

## 工作原理与限制

Hinge 3.6.0 起，主应用的收件核心可在界面退到后台后负责唤醒、身份验证和文件保存。基础收件能力无需 root。助手只在原签名 Hinge 主进程中工作，不修改系统冻结策略，也不接入互传联盟。

蓝牙事件用于触发重连，文件仍通过 Hinge 的认证连接传输。只有近期收到匹配的唤醒并成功保存该电脑发来的文件，助手才会放慢这台电脑空闲时的失败重试。厂商冻结、强行停止或蓝牙事件漏投都可能导致延迟。遇到这种情况，请打开 Hinge 恢复连接，再查看电脑发送队列。

助手 APK 不申请 Android 权限，加载到 Hinge 的代码拥有宿主进程的权限。请只使用可信来源的框架和模块，反馈问题时请勿公开完整连接诊断。

## 源码与构建

本项目从 [Hinge v3.7.0 的 standby 目录](https://github.com/Chengeeker/Hinge/tree/9bef666ace48cf7f45df449de1cc935310323c26/standby) 独立出来。运行时源码、资源和测试位于 [src](src)，无需检出 Hinge 主应用或 [Hinge Relay](https://github.com/Chengeeker/Hinge-Relay)。

[GitHub Actions 工作流](.github/workflows/standby-build.yml) 使用 JDK 21 和 Gradle 9.8.2，检出固定版本的 [Lucent UI](https://github.com/Chengeeker/LucentUI/tree/9ab8b93c91aabd994c6229913227b6e38388e5a1)，运行单元测试、Release lint 和 ARM64 构建，并检查权限、作用域及模块入口。可在 Actions 页面选择 **Run workflow** 手动触发。

工作流产物为未签名 APK 和 SHA-256 校验文件。需要覆盖安装或使用与主应用同签名的状态查询时，请使用上方原签名安装包。

项目采用 [MIT 许可证](LICENSE)。第三方许可见 [licenses](src/main/assets/licenses)。
