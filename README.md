# Device Admin Reset (v1.0)

Android 设备管理控制台：通过系统设备管理器（Device Admin / `DevicePolicyManager`）申请设备管理权限，并在用户明确二次确认后执行恢复出厂设置。

> **危险操作**：恢复出厂设置会永久清除本机全部数据，且无法撤销。请只在自有、测试或明确获授权管理的设备上使用。

## 版本

- versionCode：`1`
- versionName：`1.0`
- 包名：`com.example.deviceadminreset`
- minSdk：`23`（Android 6.0）
- targetSdk：`33`
- compileSdk：`35`

## 功能

第一版只包含以下完整流程：

1. **激活设备管理器**：使用 `DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN` 打开系统授权页，由用户确认。
2. **检查状态**：调用 `isAdminActive()` / `isDeviceOwnerApp()`，显示当前状态、系统版本和权限信息。
3. **恢复出厂设置**：只有设备管理器已激活时按钮才可用；点击后先弹出二次确认，确认后调用 `DevicePolicyManager.wipeData(0)`。
   - 如果应用恰好是 Device Owner 且系统为 Android 14 及以上，则调用 `wipeDevice(0)`。
   - 不包含无障碍服务、锁死退出、假取消、自动倒计时或后台静默清机。

## 为什么 targetSdk 是 33

传统设备管理员调用 `wipeData()` 的可用路径与 `targetSdk` 有关：

- `targetSdk <= 33`：激活后的传统设备管理员可以从主用户调用 `wipeData()`。
- `targetSdk >= 34`：非 Device Owner 应用调用 `wipeData()` 会抛出 `IllegalStateException`，需要改用要求 Device Owner 的 `wipeDevice()`。

因此第一版固定 `targetSdk = 33`。它不是为 Google Play 上架准备的版本。

## 构建

环境：

- JDK 17
- Android SDK Platform 35
- Gradle 8.9（项目带 Wrapper）
- Android Gradle Plugin 8.7.3

Windows：

```powershell
.\gradlew.bat assembleDebug
```

Debug APK 输出：

```text
app\build\outputs\apk\debug\app-debug.apk
```

Release 构建启用了 R8 混淆、资源压缩和去日志，并使用本地调试证书签名：

```powershell
.\gradlew.bat assembleRelease
```

正式发布前应替换为自己的私有 release keystore。

## 源码说明

这是 v1.0 的**重建源码**，不是当时未留档的逐字原始工程。

原 v1.0 工程文件当时没有单独保留；当前目录从已发布的 v1.0 APK 恢复资源文件（布局、字符串、颜色、图标等），并重写了 `MainActivity` / `AdminReceiver` 以复现 v1.0 的行为。布局、配色、三个按钮和手动二次确认流程与 v1.0 一致，功能流程也一致。此说明保留在仓库中，不作隐藏。

## 许可

本仓库采用 **MIT License**，完整文本见 [LICENSE](LICENSE)。

你可以自由使用、修改、分发和商业使用本软件，但必须保留版权声明和许可声明。本软件按“原样”提供，不附带任何担保；使用恢复出厂设置功能导致的数据丢失由使用者自行承担。

## 安全说明

- 不同厂商 ROM 可能限制传统设备管理员执行恢复出厂设置；失败时应用会显示异常原因。
- 设备存在工作资料、多用户或企业策略时，系统可能拒绝操作。
- 这不是绕过 FRP、屏幕锁或其他设备保护的工具；恢复后系统仍可能要求原账户凭据。
- 请勿在非本人或未获授权的设备上使用。
