# GTNH 2.9.0 大内存 VPS 无头自动测试可行性方案（v1）

- 状态：**方案调研，未实测**。只做资料核实与方案设计；未装任何软件、未跑实际构建、未碰本机、未改代码、未 push 生产改动。
- 触发：主管转主人指令（2026-11-29）「研究大内存 VPS 上无头渲染自动测试 GTNH 2.9.0 的可行性」。
- 边界：主人正在实机测试，代码冻结在 `3ebf918`，jar 基线 `505335c`。本文不推翻任何签字边界，不改手册判据，所有 TC 判据不放宽。
- **目标机（主管转主人确认，2026-11-29）**：**Linux**，**4 核 / 20 GB 内存 / 200 GB 磁盘**；VPS **正在开通中，SSH 暂不可用**。故本文为**完整方案设计、未实测**；所有「真机实测/POC」步骤一律标注**待 VPS 开通后执行**，现在只做方案定稿。Linux 落地路径（Xvfb/Mesa/xvfb-run、自托管 runner）均成立。
- 配套：测试岗 `reports/testing/headless-test-case-coverage.md`（用例三分类）、编译岗 CI 承载方案（待出）。本文负责「渲染/承载层可行性」，不设计辅助 mod 结构、不重写用例。
- 来源口径：外部链接与 GitHub 仓库为本次可核查的公开资料；标注【推断/未实测】者为工程判断，需 POC 验证；标注【待测占位】的具体数值须主人实机回填。

## 0. 一句话结论（TL;DR）

- **完整无头渲染客户端跑 GTNH 2.9.0 在公开资料里没有成熟先例**，Angelica 的 GL 3.3 core + 着色器栈与 lwjgl3ify 的 GLFW/Display 路径都**依赖真实/仿真的图形上下文**，OSMesa 路线与 core profile 存在代差风险，属于高成本 POC，不建议作为第一批落地目标。
- **推荐主路径**：以 **Forge 专用服务器（headless，nogui）+ 外部控制层** 承载绝大多数逻辑类断言，先落地；NEI/渲染/UI/GUI/手感类一律保留人工（与测试岗清单一致）。
- 若后续确需验证客户端渲染层，再按「Xvfb + Mesa llvmpipe（软件 GL）」做 POC，成功率最高、成本可控；EGL/OSMesa 与 Angelica SDL GPU(Vulkan) 列为探索项。
- **纠正两处前提**：① GitHub 公共 Linux runner 现为 **4 vCPU / 16 GB**（非 7 GB；7/8 GB 是私有库 2 核与 macOS arm64 规格）；② Mineflayer **不支持 1.7.10**（1.8 起），协议机器人需用底层 `node-minecraft-protocol`（支持 1.7.10）。
- **目标机 4 核 / 20 GB / 200 GB（Linux）够用吗**：跑**无头服务端逻辑测试**绰绰有余——服务端不加载客户端纹理，`+1.1G` 纹理重载峰值**不适用**，实测 32G 客户端峰值不能直接套到服务端；20G 上 `-Xmx6-8G` 服务端 + runner + 堆外余量充足。跑**完整无头客户端渲染**仍偏紧（见 §5）。「公共 runner 内存不够」这一问题由 20G 自托管机解决。

## 1. 路径 A：无头跑 1.7.10 客户端渲染

### 1.1 三条子路概览

| 子路 | 原理 | 对 1.7.10/Angelica 适配 | 主要坑 | 成本 |
|---|---|---|---|---|
| Xvfb + Mesa llvmpipe | 虚拟 X server + 纯软件 OpenGL | 走 GLX，兼容性最好；可提供 OpenGL 上下文给 LWJGL | 极慢（软件光栅）、纹理重载峰值内存高、着色器/GL 3.3 core 支持取决于 Mesa 版本 | 低（装包即可，但本机禁装，须在 VPS/远程） |
| EGL + OSMesa | 无显示器直接建离屏 GL 上下文 | LWJGL3 有 OSMesa 支持；但 Angelica 要 GL 3.3 core profile，OSMesa 多为 legacy/兼容档，版本代差风险 | 无窗口系统语义，GUI/输入事件缺失；ANGLE/着色器在软件栈上行为未验证【推断】 | 中 |
| Angelica 2.2.43 + lwjgl3ify 3.0.42 + RFB MainStart | GTNH 实际客户端栈 | Angelica 提供 GL 3.3 core + FFP 模拟 + Iris 着色器；lwjgl3ify 把 LWJGL2 调用重定向到 LWJGL3；RFB 替代 LaunchWrapper | 无官方 headless 模式；见 §1.3 | 高 |

### 1.2 Xvfb + Mesa llvmpipe（推荐用于渲染层 POC）

- 原理成熟：Xvfb 提供无物理显示器的 X11 server，Mesa llvmpipe 做 CPU 软件光栅，LWJGL 经 GLX 拿到 GL 上下文。这是老版本 MC 在 CI/服务器上出图/截图最常用的路径【推断，未实测】。
- 关键变量：Mesa 版本能否提供 Angelica 要求的 GL 3.3 core profile；llvmpipe 下 Iris 着色器与 Celeritas 地形线程的行为未验证【未实测】。
- 资源：软件光栅吃 CPU 与内存，纹理重载峰值（主人日志 +1.1G，32G 客户端上的观测）会叠在 JVM 堆外，须按 §5 估算留余量。**目标机 20G 跑这条客户端路偏紧**（见 §5）。
- 结论：**最可行的一条客户端无头路**，但只能验证「能启动/能出图/注册完整性」，不能验证手感/耗时体感，也不能替代主人真机。
- 状态：Linux 环境成立；**待 VPS 开通（SSH 可用）后执行 POC**，现在只出设计、不实测。

### 1.3 Angelica / lwjgl3ify / RFB 兼容性核查（重点）

核实到的公开事实（均有来源，见 §9）：

1. **Angelica 2.2.43**（tag 存在）：定位为 1.7.10 的 OptiFine 替代，提供 GL 3.3 core profile（Java 端 FFP 模拟）、Iris 着色器、Celeritas 地形、渲染器可选 OpenGL 或 SDL GPU（Vulkan/Metal/DX12，需 lwjgl3ify 3.0.25+）。README 明确列出永久不兼容 OptiFine/FastCraft 等，未声明任何 headless/无显示器支持。
2. **lwjgl3ify 3.0.42**：把 LWJGL2 API 重定向到 LWJGL3，支持现代 Java；配置文件 `config/lwjgl3ify.cfg` 提供 OpenGL 上下文开关（debug/sRGB/doublebuffer/no-error/shared-context），**未见 EGL/OSMesa 或 headless 专用开关**。README 提供**服务端**用法：`java -Xmx6G -Xms6G @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui`，并注明 Thermos/Crucible/Hybrid 不支持。
3. **RFB（RetroFuturaBootstrap）**：LaunchWrapper 的兼容替代，源码有 `MainStartOnFirstThread`（macOS 首线程入口），本质是启动器/类加载层，**不提供无显示器图形能力**。
4. **已知坑（Angelica issue #1939，已关闭）**：2.1.25+ 存在加载期 splash 线程与 mod 立即模式 GL 调用的竞态（典型签名 `glVertex called outside glBegin/glEnd`、`Splash thread Exception`），同一实例多数启动崩溃、偶尔正常。无头环境若仍触发 splash 线程，会放大该竞态——POC 时应关注是否已含修复或需禁用 splash。

**判断**：这三者都不把「无显示器 OpenGL」当作受支持场景；所谓「headless 跑客户端」实际是外部用 Xvfb/OSMesa 造一个假图形栈让它们照常工作，**不是它们原生支持 headless**。因此 §1.1 表格中第三条不是独立方案，而是前两条之上的软件栈组合。【推断】

### 1.4 版本面核对

- 编译锁定 GT5U 5.09.54.265 / CropsNH 2.0.140 / GTNHLib 0.11.54；主人实机 dev jar 事故已证明「产物版本/remap 不匹配」优先于任何 headless 讨论——**客户端无头方案必须在 main jar 上做，dev jar 一律只用于 CI**。

## 2. 路径 B：Forge 专用服务器（退路主体，推荐优先落地）

- 启动方式已核实：`forge-1.7.10-10.13.4.1614-server` + lwjgl3ify forgePatches（`nogui`），现代 Java 走 `@java9args.txt`。Thermos/Crucible/Hybrid 不支持。
- **能覆盖**（与测试岗清单 §1 判据 A 对齐）：
  - 机器逻辑与状态机：`checkRecipe` 结果、RUNAWAY_LOCK/resetTemp 解锁、逐格 `bioFreshness[]`、上游 A/C 真读、到期转 spoiledSludge/purge；
  - 配方/注册表：item/fluid/MTE 运行时注册表快照、ID 唯一性/段边界、recipe key 唯一且全小写、不覆盖原版；
  - NBT / WorldSavedData：世代值、N 供给层、区块卸载/重启/拆机重建不回退；
  - 数值/账本：物料守恒、硬规则 B（`Σminted ≤ Σconsumed + S[j]`）、产出符合 spec、G/GI 采样埋点。
- **测不了**（判据 B，必须人工）：NEI 显示/可见性、机器模型/粒子/音效/GUI 布局、育种手感与「原版答辩线基线」、任务书 UI 交互、ME 总线真实网络行为的主观确认、「流程有趣」等软目标。
- 关键约束（来自 dev jar 事故）：**静态拆包/class 存在性扫描不能证明运行时注册发生**；服务端自动化必须做「真实 main jar 无头启动后的运行时注册表快照」，且需静默 `catch(LinkageError)` 改为可断言失败，否则会像主人一样「看到空注册却不报错」。此为注册完整性自动化的前置条件，涉及改代码，须主人批准。

## 3. 外部控制层（驱动自动测试）

| 手段 | 对 GTNH 2.9.0 可行性 | 能做什么 | 局限 |
|---|---|---|---|
| RCON | **可行（原生）** | 1.7.10 `server.properties` 支持 `enable-rcon` / `rcon.password` / `rcon.port`，网络发控制台命令；可驱动 `/give`、辅助 mod 自定义命令、触发测试场景 | 仅控制台命令，无加密（建议仅 localhost）；需命令侧暴露足够测试钩子 |
| ServerUtilities（GTNH 版） | 已在本包（FTBU/FTBLib/Aurora 的 1.7.10 回填） | 权限/区块加载/备份等服务器运维；其 rank/权限系统可做测试账号隔离 | 是运维/权限 mod，不是测试框架；不提供断言能力 |
| MineTweaker 3（CraftTweaker legacy） | GTNH 包内使用（仓库有引用） | 脚本改配方、加命令式测试入口、造物料/触发流程 | 改的是游戏内容，不等同测试断言；与冻结期冲突，实机期不动 |
| Mineflayer（高层协议机器人） | **不可行**：README 明确支持 1.8–26.1，**不含 1.7.10** | 若在 1.8+ 版本可做实体/方块/背包/合成等高层操作 | 版本代差，不能用于本包 |
| node-minecraft-protocol（底层协议） | **可行**：README 明确支持 1.7.10 | 连接/登录/发包/收包层驱动；配合 `minecraft-protocol-forge` 处理 FML 握手 | 低层，需自写测试逻辑；GUI/渲染仍不可见；Forge 握手细节需 POC【未实测】 |

**推荐组合**：RCON（控制台/命令钩子）+ 服务端辅助 mod（读内部状态/注入扰动，归编译岗）+ `node-minecraft-protocol`（若需模拟玩家在线行为）。Mineflayer 排除。

## 4. CI 承载（GitHub Actions）

- **公共 runner 规格纠正**：GitHub 官方文档（data/reusables/actions/supported-github-runners.md）显示公共库 Linux runner 为 **4 vCPU / 16 GB / 14 GB SSD**（`ubuntu-latest` 等）；私有库 Linux 为 **2 vCPU / 8 GB**；**7 GB** 是 macOS arm64（M1）规格。因此「公共 runner 只有 7 GB、跑不动完整 GTNH 客户端」的说法数字不准——但结论方向仍成立：16 GB 对**完整 GTNH 2.9.0 客户端**偏紧（见 §5），对**服务端逻辑测试**则够用。
- **自托管 runner 部署在目标 VPS（Linux / 4 核 / 20 GB / 200 GB）可行**：GitHub 支持在自有机器注册 self-hosted runner；标签建议 `runs-on: [self-hosted, linux, x64, gtnh-pack]`。**20G 已解决「公共 runner 内存不够」的问题**——服务端逻辑测试用 `-Xmx6-8G` 即可，余量给 runner/JVM 开销/堆外。注意事项：
  - self-hosted 需自行维护、打补丁、承担安全隔离（不可信 PR 会在宿主执行代码，须限制触发条件）；
  - 目标 VPS 只跑 runner 与测试进程，**不得同时承担本机 DSH 等常驻服务**（本机资源红线）；目标机与本机是不同机器；
  - 触发/并发控制：主人实机测试期冻结，任何 headless CI 须走独立 workflow、独立分支或手工 `workflow_dispatch`，避免与现有构建 CI 抢资源、取消在跑的 run；
  - **VPS 正在开通中，SSH 暂不可用**：runner 注册/实测一律**待 VPS 开通后执行**，现在只定稿方案。
- **结论**：服务端逻辑测试可在公共 16 GB runner 试跑，或待目标 20G VPS 开通后上自托管 runner；完整客户端渲染/大堆测试须待目标机开通后评估（20G 偏紧，见 §5）。

## 5. 资源估算（按目标机 4 核 / 20 GB / 200 GB 重估）

- 已知的实机事实（**来源：主管转述主人实机日志，本调研未独立核验**）：**32 GB** 机器、完整客户端加载约 **115 秒**、纹理重载峰值 **+1.1 GB**。
- **关键澄清（主管口径）**：`+1.1G` 是**客户端纹理重载**的峰值增量，**无头服务端不加载客户端纹理，不能直接把 32G 客户端的峰值套到服务端**。服务端内存曲线应明显低于客户端。
- 按目标机 **4 核 / 20 GB** 的工程估算【推断/未实测，须 VPS 开通后 POC 校准】：

  | 负载 | 内存估算 | CPU | 20G/4c 判定 |
  |---|---|---|---|
  | 无头 Forge 服务端逻辑测试 | `-Xmx6-8G`（lwjgl3ify README 服务端示例 `-Xmx6G`）+ runner/JVM 开销/堆外 | 2–4 核 | **充裕**，推荐主路径 |
  | 完整无头客户端（Xvfb+llvmpipe，含纹理/着色器） | 建议 ≥24–32 GB、`-Xmx12-18G` 起步 + 纹理堆外 | ≥4 核（软件光栅吃核） | **偏紧/不建议在 20G 上做** |

- 结论：目标机 20G/4c 对**服务端逻辑自动化足够**，对**完整客户端渲染偏紧**。115 秒是 32G 客户端冷启动量级，llvmpipe 软件光栅会进一步拉长；服务端无纹理则远快于此。服务端优先落地是该机参数下的理性选择。
- 状态：以上均为**方案估算**；**待 VPS 开通后执行 POC 校准**，当前未实测。

## 6. 方案对比表（可行性 / 成本 / 覆盖面 / 坑）

| 方案 | 可行性 | 成本 | 覆盖面 | 主要坑 |
|---|---|---|---|---|
| B. Forge 服务端 + 控制层（推荐） | 高（产物/启动方式公开可查） | 低（公共 16 GB 或目标 20G VPS 均够） | 机器逻辑/配方/NBT/状态机/账本、注册表完整性 | NEI/渲染/UI/GUI/手感全盲；须辅助 mod；静默 catch 须改可断言（待批准） |
| A1. Xvfb + llvmpipe 客户端 | 中（最可行的客户端路，未实测） | 中（软件 GL 慢；目标机 20G 偏紧） | 能启动/出图/注册；渲染层冒烟 | 极慢、纹理峰值、GL 3.3 core/着色器支持存疑、splash 竞态 |
| A2. EGL/OSMesa 客户端 | 中低（版本代差） | 中 | 离屏 GL 上下文 | OSMesa legacy vs core profile、无 GUI 语义、行为未验证 |
| A3. Angelica SDL GPU(Vulkan) 无头 | 低（探索项） | 高 | 实验性渲染器 | 实验特性、无 headless 声明、需 lwjgl3ify 3.0.25+ |
| Mineflayer 驱动 | 不可行 | — | — | 不支持 1.7.10 |
| node-minecraft-protocol 驱动 | 中（协议层可行） | 中 | 模拟在线玩家/发包 | 低层需自写逻辑、Forge 握手需 POC、渲染不可见 |

## 7. 推荐路径（分阶段）

1. **阶段一（先落地）**：Forge 专用服务器 + RCON + 编译岗辅助 mod，跑测试岗清单判据 A 的逻辑/数值/注册断言；在公共 16 GB runner 上 `workflow_dispatch` 手工触发，输出到 reports/，不碰主人实机基线。前置：静默 `catch(LinkageError)` 改可断言失败（须主人批准改代码）。目标机 20G 亦可承载本阶段。
2. **阶段二（协议层）**：引入 `node-minecraft-protocol`(+forge 扩展) 做在线行为驱动，POC 验证 FML 握手与命令钩子覆盖面。
3. **阶段三（渲染层，可选）**：**待 VPS 开通（SSH 可用）后**，在目标 Linux VPS（4c/20G）自托管 runner 上做 Xvfb + llvmpipe POC，只验证启动/出图/注册完整性；20G 偏紧，必要时评估加内存；EGL/OSMesa、SDL GPU 列为探索，不承诺。
- **所有阶段的真机实测/POC 一律「待 VPS 开通后执行」**：VPS 现在正在开通、SSH 暂不可用，当前只交付完整方案设计，不做任何实测。
4. **永不自动化**：NEI 显示、外观/GUI、手感/耗时体感、任务书交互、软目标——保留主人按手册 v2.24 人工实机，脚本只提供可断言信号，不自动判通过。

## 8. 风险与红线

- 不装东西、不跑实际构建、不碰本机（本机 2vCPU/4G 红线）；所有 POC 须在目标 Linux VPS（4c/20G/200G）或 CI 上，经主人批准后进行。
- **目标 VPS 正在开通中、SSH 暂不可用**：runner 注册、Xvfb/llvmpipe POC、协议机器人联调等所有真机步骤一律待开通后执行；当前只交付方案设计、未实测。
- 代码冻结期不改生产代码、不 push 生产改动；静默 catch 改动需主人点头。
- 构建 success ≠ 实机可跑；无头断言通过 ≠ NEI/渲染正确；最终判定以主人真实整合包回填为准。
- 签字边界（29024、29044–29046 等）不碰。

## 9. 来源清单（本次核查）

- lwjgl3ify README（服务端启动、GL 上下文配置、依赖）:<https://github.com/GTNewHorizons/lwjgl3ify>
- Angelica README + tags 2.2.43（GL 3.3 core、渲染器、依赖、不兼容）:<https://github.com/GTNewHorizons/Angelica>
- Angelica issue #1939（splash 线程 GL 竞态）:<https://github.com/GTNewHorizons/Angelica/issues/1939>
- RetroFuturaBootstrap README + MainStartOnFirstThread 源码:<https://github.com/GTNewHorizons/RetroFuturaBootstrap>
- GitHub 官方 runner 规格（公共 4 vCPU/16 GB；私有 2/8 GB；macOS arm64 7 GB）:<https://docs.github.com/en/actions/reference/runners/github-hosted-runners>
- Mineflayer README（支持 1.8–26.1）:<https://github.com/PrismarineJS/mineflayer>
- node-minecraft-protocol README（支持 1.7.10）+ minecraft-protocol-forge:<https://github.com/PrismarineJS/node-minecraft-protocol>
- GTNH ServerUtilities README（FTBU 回填、权限/区块）:<https://github.com/GTNewHorizons/ServerUtilities>
- Minecraft Wiki Server.properties（RCON 键）:<https://minecraft.wiki/w/Server.properties>
- 测试岗用例分类:<https://github.com/skyc10/GTNH-BioTech/blob/main/reports/testing/headless-test-case-coverage.md>
- 主人实机资源数据（32G/115s/+1.1G）：主管转述，本调研未独立核验。

## 10. Qz-UILib 无头能力深挖（新增线索，主人 2026-11-29）

- 背景：主人提供 [Qz-UILib releases](https://github.com/QuanhuZeYu/Qz-UILib/releases)（现代化 GUI 库，1.7.10 / GTNH 2.9.0 基线），并称「作者搞过无头测试」。主管转来四点待核。
- **结论先行**：作者确实建成了成体系的**无窗口自检**（不是传说，是可核查的 Gradle 任务 + 规格 + 独立测试产物），但那是 **UILib 自测体系**，不是给我们测自研机器逻辑的通用无头框架；主人线索第 3 点的远程通道在**当前版本已被删除**；为「无头测自研机器逻辑」引入 UILib **不值得（杀鸡用牛刀），不建议引入**。引入依赖属重大决定，方案阶段只评估、不装。

### 10.1 ① Display List 解耦：属实，且有真实无窗口入口——但只服务 UILib 自测

- **架构属实**：4.5.0 release notes 明确 UI 主路径切到声明式 scene 栈 `signal → 脏标 → layout → Display List → GL`，`PaintCommand` / `PaintPlan` 是数据层与渲染层**唯一契约**，「渲染层不认识 signal，数据层不认识 OpenGL」。宿主规格进一步写明「提取式渲染宿主在真实 GPU 提交阶段消费不可变 PaintPlan，**提取阶段不执行 GL**」。
- **无窗口入口属实**：Core 测试规格写明 `TestApplication` 基类**只依赖 Java8，不引用 Minecraft/Forge/LWJGL、不自动创建 native/GL 环境**；「默认自动验证运行无窗口闭环」；Core 的 `galleryVerify` 与 Platform 的 `galleryVerify` 无窗口入口纳入各自 `check`；`core-verification` 是**独立测试 Maven 产物**。Gradle `verification.gradle.kts` 有 CPU 场景（`check` 默认汇集）、`deviceCheck` 显式设备入口分离。作者确实「搞过无头测试」，证据充分。
- **但边界关键**：规格明确「不把统一运行器的通过外推为游戏、GPU 或性能验收」，测试代码在 test 编译单元、**不进生产 API**。这些无窗口入口验证的是 **UILib 自己的字体/文本/布局/输入/gallery**（如 `VanillaTextScenario`、`FontProjectionScenario`、`MinecraftHudScenario`），不是供第三方 mod 断言「我的机器逻辑正确」的公共测试 API。
- 对①的判断：**解耦真实可被无头利用，但只在其自有 scene/布局/内容生成层；我们没有基于 UILib 建 UI，故这条能力对我们无直接可用面。**

### 10.2 ② core-verification / manual 测试广场：是 UILib 自测，无窗口属实，不可直接复用

- `manual` 为**可选测试广场附加包**，安装后 `/qzcore` 打开；规格写明「『核心验证』页与无窗口入口使用同一检查目录」，页面与命令行共用 `GalleryChecks` 目录与实现。核心验证覆盖**核心算法/状态生命周期/输入与编辑/集合/配置/内容/媒体**——全是 UILib 自身能力。
- 是否无头：**是**（核心验证在独立无窗口环境执行，`check` 聚合无窗口 `galleryVerify`）；能否复用：**只能复用其 TestApplication/测试产物框架来写我们自己的场景**，而检查目录里现成的都是 UILib 自测样本，没有机器逻辑断言。要为我们 15 类机器/配方/NBT 写断言，等于从零搭测试框架，收益不比编译岗的 test-only 辅助 mod 方案高。
- 对②的判断：**实证作者做无头测试成立，但可复用价值低**。

### 10.3 ③ ConfigSyncTarget / 远程 HTML/HUD：当前版本已移除，不成立

- 主人线索属**旧版本事实**：4.1.2-LTS 确曾「支持服务端下发远程 HTML 页面与 HUD 浮窗」；4.2.0 确曾新增服务端权威远程配置页 `ConfigSyncTarget` / `RemoteConfigDocumentPages`。
- **但 4.5.0 破坏性变更把整支删掉**：release notes 原文「远程配置同步 API 整支移除（`ConfigTemplateSyncManager` / `RemoteConfigDocumentPages` 等）……通用远程 HTML 门面（`RemoteDocumentPages` / `RemoteHudOverlays` / `ui.remote`）不在源树」，并特别警告「4.1/4.2 时期的文档中 LTS 清单仍含大量旧栈与远程 UI 条目，**不能当作 4.5.0 的可用 API 清单**」。当前 5.0.0-beta3/beta5 已无这些通道。
- 即便在 4.1/4.2 存在时，它们做的是**服务端→客户端推送配置页/HTML/HUD**（仍是远程显示），并非「无头驱动 UI 的测试通道」，本就不能当测试驱动用。
- 对③的判断：**当前版本不存在，且从未是测试驱动通道，排除。**

### 10.4 ④ 成本 / GL 冲突 / Compat 版本

- **依赖成本**：1.7.10 安装需主 Mod + Core + 字体适配，`Forge 1.7.10` 另需 UniMixins 0.3.1，GTNH/Angelica/lwjgl3ify/RFB/AE2 还需独立 Compat 包；各组件**同版本锁定**。多 jar 引入是重大决定，须主人批准，方案阶段不装。
- **Compat 版本纠正**：主人/主管线索称「Compat 1.0.0-beta1 才接 GTNH/Angelica」——**已过时**。beta1 只适配 Angelica 2.2.10/2.2.28；本包 Angelica **2.2.43** 对应 **Compat 1.0.0-beta3**（release notes 原文「适配 Angelica 2.2.43 的 GL 状态入口，修正状态查询、恢复与 Iris 渲染接入；配套 GTNH 2.9.0 正式组合与 AE2 rv3-beta-1095-GTNH」）。若真引入，正确组合是 UILib 5.0.0-beta5 + Compat 1.0.0-beta3。
- **GL 冲突面**：beta4 修过「物品图标光照、固定管线状态及 GUI Scale 对原生像素 HUD 的影响」——说明它与 Angelica/Iris 的固定管线/光影接缝仍在打磨；Angelica #1939 的 splash 线程 GL 竞态是另一风险点（UILib 有 `VanillaFontThreadScenario` 专门隔离 splash 线程，但仍需真机验证）。4.5.0 自身「验证边界」还写着「未留存专项验证结论，构建与真机运行态均未记录」，CI 只跑 `build`/`manualTestJar`/`releaseAssets` 等，设备/GPU 靠显式 `deviceCheck`、公共 runner 不跑。
- 对④的判断：**依赖多、版本锁定严、GL 接缝仍在修、真机证据弱，引入风险偏高。**

### 10.5 明确判断：值不值得引入

**不值得，不建议为无头测试引入 Qz-UILib。** 理由：

1. 我们的目标是**无头测自研机器逻辑**（配方/NBT/状态机/账本/注册完整性）——服务端 + 控制层（§2/§3，推荐主路径）已覆盖，无需任何 GUI 库。
2. UILib 的无窗口能力是**它自己的 UI 自检**，不是通用机器逻辑测试 API；复用需自建断言框架，收益不高于编译岗 test-only 辅助 mod。
3. 主人线索第 3 点（远程配置/HTML/HUD）在**当前版本已删除**，第 1/2 点对我们**无直接可用面**。
4. 引入需多 jar + 版本锁定 + Compat beta3 + UniMixins，GL 接缝与真机证据弱，且属重大决定须主人批准——**成本/风险明显大于收益**。

**保留价值**：仅当未来我们**主动采用 UILib 为自研机器的 GUI 框架**时，其 scene 栈的 `PaintPlan` 提取阶段不执行 GL、`TestApplication` Java8 无窗口入口，才可用于「无头验证我们自己的 UI 页面」。那属于「先决定用 UILib 做 GUI」的下游结果，不是当下无头测试方案的捷径。当前维持 §7 推荐路径不变。

### 10.6 本节来源（本次核查）

- Qz-UILib README / releases（1.7.10 安装、Compat 版本、当前 5.0.0-beta3/beta5）:<https://github.com/QuanhuZeYu/Qz-UILib/releases>
- 4.5.0 release notes（scene 栈、PaintCommand/PaintPlan 唯一契约、远程 API 整支移除、验证边界）:<https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/4.5.0>
- 4.2.0 / 4.1.2-LTS release notes（远程配置页、服务端下发 HTML/HUD 的历史存在）:<https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/4.2.0> ; <https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/4.1.2-LTS>
- 5.0.0-beta4 release notes（物品图标光照/固定管线/GUI Scale 修正）:<https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/5.0.0-beta4>
- 宿主规格（提取阶段不执行 GL、/qzcore 与无窗口入口同一检查目录、设备入口分离）:<https://github.com/QuanhuZeYu/Qz-UILib/blob/main/specs/host/2026-10-18-uilib-minecraft-hosts-spec.md>
- Core 测试规格（TestApplication 只依赖 Java8、默认无窗口闭环、galleryVerify 纳入 check、core-verification 独立测试产物、不外推为游戏/GPU 验收）:<https://github.com/QuanhuZeYu/Qz-UILib-Core/blob/main/specs/verification/2026-10-07-uilib-testing-spec.md>
- `gradle/verification.gradle.kts`（CPU 场景与 deviceCheck 分离）:<https://github.com/QuanhuZeYu/Qz-UILib/blob/main/gradle/verification.gradle.kts>
- Compat releases（beta1 适配 Angelica 2.2.10/2.2.28；beta3 适配 2.2.43 + GTNH 2.9.0）:<https://github.com/QuanhuZeYu/Qz-UILib-Compat/releases>
- 主人/主管线索：Qz-UILib「作者搞过无头测试」及四点待核（经主管转达，本调研未采信为既定结论，均以上述公开资料核实）。
