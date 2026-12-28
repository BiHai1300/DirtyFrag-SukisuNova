<div align="center"><img src="tools/icon-source.png" alt="DirtyFrag-SukisuNova 手雷图标" width="116" /><h1>DirtyFrag-SukisuNova</h1>
<p><strong>无需解锁 Bootloader，重启后自动消失的临时 root</strong></p>
<p>
  基于 <strong>CVE-2026-43284</strong> 的临时 Android root 工具。<br />
  面向三星设备，采用 <strong>One UI 风格界面</strong>，集成 KernelSU，并支持 SukiSU Nova；<br />
  在存在漏洞的设备上，无需自定义内核或解锁 Bootloader。
</p>
<p>
  <img src="https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white" alt="Android 12+">
  <img src="https://img.shields.io/badge/%F0%9F%94%B5-One%20UI%209-555" alt="One UI 9">
  <img src="https://img.shields.io/badge/SU-KernelSU%20%2F%20SukiSU%20Nova-555" alt="KernelSU / SukiSU Nova">
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--2.0--only-555" alt="GPL-2.0-only">
  </a>
  <a href="https://github.com/deepseek-ai/deepseek-harness">
    <img src="https://img.shields.io/badge/powered_by-dsh-4D6BFE?style=flat-square&logo=deepseek&logoColor=white" alt="powered by dsh">
  </a>
</p>
<p>
  <a href="https://github.com/BiHai1300/DirtyFrag-SukisuNova/actions/workflows/build.yml"><strong>从 Actions 下载安装包</strong></a>
  &nbsp;·&nbsp; <a href="https://github.com/BiHai1300/DirtyFrag-SukisuNova/issues">反馈问题</a>
  &nbsp;·&nbsp; <a href="https://github.com/mitschud/DirtyFrag">上游项目</a>
</p></div>

> [!IMPORTANT]
> 兼容性取决于设备内核与安全补丁。root 是**临时**的：内核模块、`su` 以及已加载的模块都会在设备
> 重启后消失。重启会让手机回到干净的无 root 状态，这也是运行失败时的恢复方式。

## 下载与安装

安装包从本仓库的 GitHub Actions 获取：

1. 打开 [Build 工作流](https://github.com/BiHai1300/DirtyFrag-SukisuNova/actions/workflows/build.yml)。
2. 选择最近一次成功（绿色对勾）的运行。
3. 在运行页面底部的 **Artifacts** 区域下载 **DFRoot**。
4. 解压后得到 `release/dirtyfrag.apk`，安装到手机。

> [!TIP]
> 如果最新的运行失败，请选择更早的成功运行；如果还没有任何成功运行，请等待维护者重新构建。

然后安装一个自带 `ksud` 的 SU 管理器，并完成首次运行：

1. 安装 SU 管理器：
   - 三星设备（**必需**）：
     - [diabl0w's KernelSU](https://github.com/diabl0w/KernelSU/releases)
   - 其他设备：
     - [KernelSU](https://github.com/tiann/KernelSU/releases/latest)
     - [KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next/releases/latest)
     - [KowSU](https://github.com/KOWX712/KernelSU/releases/latest)
     - [BakaSU](https://github.com/Baka-SU/BakaSU/releases/latest)（原 ReSukiSU）
     - [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova/releases/latest)（原 SukiSU Ultra）
2. 打开 DirtyFrag，在 **SU Manager（Root 管理器）** 卡片中选择你的管理器。
3. 点击 **Run exploit** 开始运行。

> [!NOTE]
> SukiSU Nova 每次构建都会随机化内置 `ksud` 守护进程的文件名。本分支会自动把管理器
> native 库目录（如 `lib/arm64-v8a`）中体积最大的 `.so` 识别为 `ksud`，不需要手动提取或
> 改文件名。

> [!WARNING]
> 从 1.10（上游 3.2）起，DirtyFrag 不再内置 `ksud`，而是从所选管理器中提取。管理器本身必须
> 自带 `ksud`，否则无法获得 root。过去“安装管理器的 CI / Actions 构建版”的建议已经不再适用。

> [!NOTE]
> 每次重新安装 DirtyFrag 都会获得新的 Android UID，因此重装后需要在 SU 管理器中重新授权。

<img width="540" height="1170" alt="DirtyFrag 界面截图" src="https://github.com/user-attachments/assets/78a9a0ce-7769-4107-8fcd-623f2df1c073" />

## 功能

- 在应用内选择 SU 管理器
- **开机自动提权（Autorun）**：需开启专家模式；运行失败后会自动停用，连续多次崩溃重启后也会
  自动暂停，重新打开开关即可恢复
- **自动软重启**：从 1.11（上游 4.1）起适用于所有 KernelSU 衍生管理器。`dfroot.ko` 在
  late-load 后卸载，然后执行 ksud 自带的 `soft-reboot`
- **KernelSU 模块开关**：无需 root 即可设置；内核模块会在 ksud 启动前应用该设置
- **RO 分区保护**
- **高级日志**：支持一键保存到 Downloads
- **工具栏 Odin 胶囊**：圆点指示本次开机是否允许进入下载模式，点击可查看判断依据
- **可写入的 Odin 访问（Recovery Writer）**：1.17 起支持，需专家模式和 root。开关通过修改
  三星 vault 中的一个授权字节来放行或清除本次开机的下载模式，并会回读确认写入成功。厂商会在
  自己的时间点清除该字节，而重启会同时带走 DirtyFrag 的 root，因此 **Autorun Writer** 会在
  每次重新提权时再次申请写入
- **更新提示**：上游发布新版本时，标题会变成青柠色的 **Update** 胶囊，点击即可前往发布页
- **English / 简体中文 / Tiếng Việt 界面**：应用跟随手机的语言列表（三星：设置 > 常规管理 >
  语言，拖动排序）。One UI 9 没有单独的应用语言开关，这个列表是唯一切换方式。高级日志在显示时
  翻译，`saveLog()` 写出的文件始终为英文
- 不需要 Shizuku

## SukiSU Nova 支持

本仓库是 [mitschud/DirtyFrag](https://github.com/mitschud/DirtyFrag) 的 fork，会跟随上游更新。

SukiSU Nova（原 SukiSU Ultra）会在每次发布构建中随机生成守护进程的 `.so` 文件名，原来的
`libksud.so` 字面匹配因此失效。本分支在选择管理器、运行前检查和实际暂存三个阶段使用同一套
解析逻辑：

1. 优先使用管理器 native 库目录中的 `libksud.so`，与上游行为一致；
2. 如果不存在，则仅对 SukiSU Nova / Ultra 的包名，回退到该目录中体积最大且不小于 1 MiB 的
   `.so`，即 `ksud` 守护进程。

这样不会影响其他管理器，也不会把浏览器、游戏等带大型 native 库的应用混进管理器列表。除
SukiSU Nova 的识别之外，其余运行逻辑与上游保持一致。

## 常见问题

**Q：日志提示修补失败，或者提示设备不受影响**

A：很抱歉，这种情况没有修复方法。原因通常是：

- 设备内核太新；
- 厂商已经合入了官方缓解补丁；
- 出现了[意外缓解](https://github.com/V4bel/dirtyfrag/issues/23#issuecomment-4405314290)
  （常见于内核 6.1）。

**Q：日志显示 SUCCESS 或 ksud 退出错误，但就是没有 root**

A：如果开启了 **Auto reboot**，先关掉再试。如果管理器没能完成软重启，已经加载的模块会回到
未加载状态。其他情况请参考[上游讨论 69](https://github.com/diabl0w/DFRoot/discussions/69)。

**Q：装了某个模块后，一启动 root 就崩溃**

A：把 **KernelSU 模块**卡片设为 Disabled，然后重新提权。这个开关不需要 root 就能生效，正是
为了在模块导致崩溃时留一条退路。

**Q：模块 + 自动提权导致开机循环**

A：Android 通常能检测到 bootloop 并进入安全模式；否则在开机时按住**音量下键**。进入安全模式
后关闭 Autorun，并把 KernelSU 模块设为 Disabled；也可以先卸载 DirtyFrag 直到设备稳定。如果
系统已经无法正常进入，在任意 PC 上执行 `adb uninstall df.root` 即可卸载（user 版本无需 root）。

**Q：进度条一直停在 0%**

A：这是应用对日志标记的映射结果，不是利用程序的问题。运行窗口为 70 秒，不要因为“看起来慢”
就重复运行，守护进程可能仍在工作。

**Q：如何彻底移除 root？**

A：在卸载前，用带 root 权限的文件管理器删除 `/data/adb/ksu`、`ksud` 以及模块残留。

## 工作原理

Android 内核会把 AES-CBC ESP 数据包直接解密到已打开用于 `splice()` 的文件的页缓存中。通过
构造 `IV = AES_ECB_DEC(key, current_content) XOR desired_content`，可以在没有写权限、也不
触发 copy-on-write 的情况下，覆盖已映射共享库中任意 16 字节对齐的块。

利用程序用这个原语把 shellcode 补丁进内核页缓存中的 `libc++.so`。下一次特权调用命中被 hook
的函数时，shellcode 会运行，并通过 `insmod` 加载内核模块。

### 利用链

1. **IpSec transform**：应用申请一个 `UdpEncapsulationSocket` 和 SPI，通过 `IpSecManager`
   建立 AES-CBC/HMAC-SHA256 的 ESP transform。
2. **splicehelper -> crash_dump64**：用 CBC 原语把 splicehelper 拼接进 `crash_dump64`。
   `crash_dump64` 运行在 `crash_dump` SELinux 域中，可以打开 `vendor_file` 标签的文件，而
   `untrusted_app` 没有这个权限——这就是需要的桥梁。
3. **dfroot.ko -> vendor_file**：内核模块通过这个桥梁写入一个带 `vendor_file` 标签的文件。
4. **libc++ hook**（在 init、uid=0、tid=1 时触发）：shellcode 被补丁到
   `std::ostream::sentry::sentry()`。它检查 uid 和 tid，创建 `/dev/df` 作为一次性互斥标记，
   防止重入，然后在 `vendor_modprobe` 域中执行 `insmod`。
5. **dfroot.ko init**：把 SELinux 设为 permissive，在支持的设备上通过 kprobes 绕过 DEFEX，
   然后使用 `call_usermodehelper` 启动 bootstrap。
6. **bootstrap**：读取应用的设备保护存储设置，接管 zygote 环境，把分区设为只读，按需禁用所有
   模块，最后从你安装的 SU 管理器启动 SU 守护进程。

## 致谢

- 上游项目与利用链：https://github.com/diabl0w/DFRoot
- 原始 PoC 及部分代码：https://github.com/lsposed/lspromise
- SELinux permissive 内核模块及部分代码：https://github.com/polygraphene/DFReroot
- 非特权 XFRM socket 方法：https://github.com/combeng6th/DirtyInit

## 许可证

GPL-2.0-only，完整文本见 [LICENSE](LICENSE)。上游在 `4ec133c` 中加入该许可证，因为上游
维护者要求这样做。上游对其代码保留自己的版权；本 fork 从 1.17 合并开始，新增部分同样以
GPL-2.0-only 授权。

这个许可证有一个必须提前说明的后果：**GPL-2.0-only 不能吸收 GPL-3.0-only 代码**。例如与
三星下载模式（Odin）相关的 GPL-3 参考实现，可以阅读其行为、记录格式和 API 命名，但不能把
其中任何代码复制、翻译或链接进本仓库。同样的规则也写在
[docs/d2-download-mode-writer.md](docs/d2-download-mode-writer.md) 中。
