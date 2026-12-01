# GTNH 社区现有测试/CI 做法调研（别重复造轮子）

- 记录者：GTNH 信息调研员（兼协调）　日期：2026-12-01
- 触发：主管【测试自动化研究任务分派】（Source Event `59d5cfa9`），分工第 4 项。
- 目的：查 GTNH 社区现有测试/CI 做法，尤其 1.7.10 服务端自动化与 RCON/TPS 采集；避免重复造轮子；结论供测试/编译/审查岗对齐。
- 边界：只调研/文档，不编译、不装依赖、不写生产代码、不 push 生产改动；所有数值/结论以公开资料为准，未实测处标【推断/未实测】。
- 配套：`reports/testing/headless-test-case-coverage.md`（用例三分类）、`reports/tech/headless-ci-plan.md`（编译岗 CI 侧方案）、`reports/research/headless-test-feasibility.md`（无头渲染/承载层可行性）。

## 0. 一句话结论

**GTNH 社区已经有一套相当成熟的 1.7.10 自动化测试基础设施，我们不应从零造轮子**：GTNH 官方团队维护了 `Horizon-QA`（GameTest 框架，CI 模式 + JUnit XML + 无头运行）和 `GTNH-Actions-Workflows`（reusable CI workflow，含 runServer 冒烟 + Horizon-QA 集成 + server.sh/verify_server.sh），以及每日全包集成测试（MalTeeez/packscripts + Docker）。我们的 BioTech mod 只需接入这套 paved road，补上 test-only 断言代码与产物命名规范，不必自建测试框架或 CI 基础设施。

## 1. Horizon-QA：GTNH 官方 GameTest 框架（核心发现）

- **仓库**：`GTNewHorizons/Horizon-QA`（11 stars，MIT，Java，更新 2026-11-01）。文档：<https://www.gtnewhorizons.com/Horizon-QA/>
- **定位**：在 1.7.10 上实现现代 Minecraft GameTest API，专为 GTNH 的多块机器与机器状态验证。clean-room 实现，MIT 许可。
- **关键能力**：
  - `@GameTest` 注解 + `GameTestHelper` 断言 API（`assertFalse`、`onEachTick`、`succeedAtTimeout` 等）。
  - **GTNH 专用**：EU、maintenance、time-warping（时间加速）、多块结构导出/放置/验证（NBT/JSON）。
  - **CI 模式**：`-Dhorizonqa.mode=ci`，自动发现→运行→写报告→确定性退出码（0/1/2）。
  - **报告**：JUnit XML（`TEST-horizonqa.xml`）+ status JSON（`horizonqa-result.json`，schema v3），可被 JUnit publisher 消费。
  - **选择器**：`horizonqa.tests` 支持 namespace/class/method 粒度筛选。
  - **turbo**：`horizonqa.turbo=1..100`，CI 批次期间加速 tick（抑制 autosave 与 Can't keep up 警告）。
  - **无头运行**：void world 默认，`horizonqa.world=normal` 可切正常世界；`horizonqa.stopServer=true` 自动关服。
  - **Horizon Wand**：游戏内结构编辑器，导出模板供测试用。
- **CI 集成方式**（官方 workflow 已 paved）：
  ```bash
  ./gradlew runServer --mcJvmArgs=-Dhorizonqa.mode=ci \
    --mcJvmArgs="-Dhorizonqa.reportDir=${PWD}/build/horizonqa"
  ```
  注意：`--mcJvmArgs` 是 RFG 提供的选项，**不要**把 `-Dhorizonqa.mode=ci` 直接传给 Gradle（会设到 daemon 上，server 读不到）。
- **JUnit XML 字段**：`classname` = test ID 前缀（如 `mymod:AssemblerTests`），`name` = 方法名（参数化 case 带 `[caseName]`），`time` = ticks/20 秒。
- **退出码**：0=passed, 1=required failure/timeout, 2=基础设施/配置/模板/清理/报告错误。
- **可选测试**：`@GameTest(required=false)`，失败不阻断 CI（计为 skipped）。
- **结论**：这是我们 test-only 断言载体的首选，无需自建 GameTest 框架。引入作为 test 依赖需主人批准（涉及装依赖+代码改动）。

## 2. GTNH-Actions-Workflows：官方 CI paved road

- **仓库**：`GTNewHorizons/GTNH-Actions-Workflows`（9 stars，更新 2026-11-25）。reusable workflow：`build-and-test.yml@master`。
- **已具备的无头要素**：
  - `runs-on: ubuntu-26.04`，安装 `mesa-utils xvfb x11-xserver-utils`。
  - `xvfb-run --server-args="-screen 0 1366x768x24"` 跑 `./gradlew build`（post-build checks）。
  - `runServer`：创建 `run/server`、`eula=true`、固定种子 `-6202107849386030209`，默认 90 秒后自动写 `stop` 关服；`disable-server-auto-stop` 可控制。
  - `test_no_error_reports`：检查服务端日志无 crash/fatal/duplicate mod/force-stopped。
  - Horizon-QA 输入：`horizonqa: true`、`horizonqa-tests`、`horizonqa-allow-no-tests`。
  - 产物：`build/libs` 打成 `${repo_id}-build-libs` ZIP；前 10 个 jar 逐个上传（无语义名——这是 dev jar 误装的诱因，编译岗建议重命名）。
  - 并发组 `cancel-in-progress: true`：同一 ref 新 push 取消在途 run（本轮我们就撞了多次）。
- **daily integration test**：`latest-daily-integration-test.yml`——用 Docker 容器 `ghcr.io/malteeez/gtnh-daily:latest` 跑完整 GTNH 包，MalTeeez/packscripts apply PR build artifact 到 pack，30 分钟超时，跑 `server.sh` + `verify_server.sh`。这是**完整包**级别的集成测试，不是单 mod 测试。
- **结论**：我们 BioTech mod 的 CI 应直接复用 `build-and-test.yml@master`，加 `horizonqa: true` 即可启用 Horizon-QA 断言。不必自建 workflow。

## 3. server.sh：社区标准的服务端启停脚本

来源：`GTNH-Actions-Workflows/scripts/server.sh`（MalTeeez packscripts 基础）。

- **RCON 配置**：脚本自动修改 `server.properties`：
  ```
  enable-rcon=true
  rcon.password=${RCON_PASSWORD}  (默认 "whoahaplaintextpassword")
  rcon.port=${RCON_PORT}  (默认 25575)
  online-mode=false
  ```
- **就绪检测**：轮询 server.log，grep `'Done.*For help, type'`，最多 `START_TIMEOUT=240s`，每 5s 一次。
- ** settle**：就绪后等 `SETTLE_DURATION=30s`。
- **关服**：`rcon-cli --host localhost --port 25575 --password ... stop`，然后 `stop_and_reap`（wait JVM，记录退出码）。
- **JVM 参数**：`-Xms1G -Xmx2G -Dfml.readTimeout=5 @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui`。
- **RCON 密码**：默认明文 `whoahaplaintextpassword`，仅 localhost；生产环境应覆盖 `RCON_PASSWORD` 环境变量。
- **结论**：RCON 是社区标准的控制通道，`rcon-cli` 是标准工具。我们的 TPS 采集与控制应复用此模式。

## 4. verify_server.sh：社区标准的失败检测

来源：`GTNH-Actions-Workflows/scripts/verify_server.sh`。

检测项（按顺序）：
1. **退出码**：`server.exit` 文件记录的 JVM 退出码必须为 0。
2. **Crash reports**：`crash-reports/crash*.txt` 存在即 fail。
3. **JVM fatal error**：`hs_err_pid*.log` 存在即 fail。
4. **Fatal errors**：server.log 含 "Fatal errors were detected"。
5. **Force stopped**：server.log 含 "ERRORED and forced into state SERVER_STOPPED"。
6. **Duplicate mods**：server.log 含 "Duplicate mod found:" 且两 jar 名不同（同一 jar 被扫描两次不算）。
7. **Unclean shutdown**：server.log 含 "Exception stopping the server"。
8. **Startup incomplete**：server.log 不含 "Done (...)! For help, type"。

**结论**：这是社区标准的"服务端冒烟"失败检测集。我们的失败定位映射表应以此为基础扩展（见 §7）。

## 5. RCON 与 TPS 采集

### 5.1 RCON 基础
- Minecraft 1.7.10 `server.properties` 原生支持 `enable-rcon` / `rcon.password` / `rcon.port`。
- RCON 是明文 TCP 协议（无加密），建议仅 localhost 或内网。
- 工具：`rcon-cli`（Go 实现，轻量）、`mcrcon`（C 实现，可解析 TPS 输出）。
- GTNH 社区的 server.sh 使用 `rcon-cli` 发送 `stop` 命令。

### 5.2 TPS 采集
- **Forge 1.7.10 TPS 命令**：`/forge tps` 或 `/tps`（部分 mod 提供），输出格式通常为 `TPS from last 1m, 5m, 15m: 20.0, 20.0, 20.0`。
- **mcrcon 方式**（测试岗推荐）：`mcrcon -H localhost -P 25575 -p password "forge tps"` → 解析输出中的 `TPS from last 1m`。
- **日志扫描方式**（备选）：无 mcrcon 时，扫描 server.log 中的 TPS 相关行；Forge 默认不持续输出 TPS，需主动发送命令。
- **RCON 密码注入**：通过 `RCON_PASS` 环境变量，脚本结束后恢复 `server.properties`（避免密钥落库）。
- **GTNH 社区现状**：社区没有标准化的 TPS 采集工具/脚本；Horizon-QA 的 turbo 模式和 time-warping 是测试侧的加速手段，不是 TPS 监控。TPS 采集属于我们自建的辅助层。
- **结论**：RCON 是正确的采集通道；mcrcon 解析 `TPS from last 1m` 是可行路径；日志扫描为无 mcrcon 环境的回退。密钥通过环境变量注入、不落库。

## 6. 1.7.10 服务端自动化：社区现状

### 6.1 通用模式（非 GTNH 专属）
- **Forge 专用服务器**：`forge-1.7.10-10.13.4.1614-server` + `nogui`，配合 lwjgl3ify forgePatches。Thermos/Crucible/Hybrid 不支持。
- **RCON 控制**：原生支持，是社区事实标准。
- **日志监控**：grep server.log 是社区事实标准（crash reports、fatal errors、duplicate mods）。
- **Mineflayer**：不支持 1.7.10（1.8 起），不能用于本包。
- **node-minecraft-protocol**：支持 1.7.10，可做协议层驱动，但 Forge 握手需 POC，渲染不可见。适合模拟在线玩家行为，不适合机器逻辑断言。

### 6.2 GTNH 专属
- **Horizon-QA**：GTNH 唯一的 GameTest 框架，覆盖多块、机器逻辑、物流、EU、maintenance、time-warping。
- **GTNH-Actions-Workflows**：官方 reusable workflow，已集成 runServer + Horizon-QA + verify_server。
- **Daily integration test**：全包级别，Docker + packscripts，30 分钟超时。
- **ServerUtilities (FTBU 回填)**：运维/权限 mod，不是测试框架，但权限系统可用于测试账号隔离。

### 6.3 社区没有的（我们需自建的）
- **TPS 采集标准化脚本**：社区没有现成的 TPS 监控脚本，需自建（基于 RCON + mcrcon/日志扫描）。
- **失败定位映射表**：社区只有 verify_server.sh 的基础检查，没有 GTNH 特定的"日志关键字→FAIL 原因"映射。审查岗应基于 verify_server.sh 扩展。
- **Tier 分级的自动化分级运行**：Horizon-QA 支持 selectors（`horizonqa.tests`），但 Tier0/1/2 的分级策略需我们自定义（测试岗已提供映射表）。
- **产物命名规范**：官方 workflow 逐个上传无语义名 jar 是误装诱因，需自建重命名步骤（编译岗已提出方案）。

## 7. 不应重复造轮子的清单

| 需求 | 社区已有 | 我们应做 | 不应做 |
|---|---|---|---|
| GameTest 框架 | Horizon-QA（官方） | 引入为 test 依赖，编写 BioTech 测试类 | 自建 GameTest 框架 |
| CI workflow | GTNH-Actions-Workflows reusable | 复用 build-and-test.yml，加 horizonqa: true | 自建 workflow |
| 服务端启停 | server.sh（RCON + ready detection） | 复用或适配 | 自建启停逻辑 |
| 失败检测 | verify_server.sh | 扩展 GTNH 特定关键字 | 从零写检测 |
| 完整包集成 | daily integration test（Docker） | 参考模式，按需接入 | 自建 Docker 镜像 |
| RCON 控制 | rcon-cli / mcrcon | 复用 | 自建 RCON 客户端 |
| 产物命名 | — | 自建重命名步骤（官方未做） | — |
| TPS 采集 | — | 自建（基于 RCON + mcrcon） | — |
| Tier 分级运行 | Horizon-QA selectors | 自定义 Tier 选择器 | — |

## 8. 对本项目（BioTech）的建议

1. **优先接入 Horizon-QA**：作为 test 依赖（需主人批准装依赖+代码改动），编写 BioTech 机器/配方/NBT/状态机断言。这是 GTNH 官方 paved road，避免自建。
2. **复用 GTNH-Actions-Workflows**：`build-and-test.yml@master` + `horizonqa: true` + `horizonqa-tests` 选择器，不自建 workflow。
3. **复用 server.sh/verify_server.sh**：适配 RCON 密码与超时参数，扩展 verify_server.sh 的 GTNH 特定关键字。
4. **RCON 为控制/TPS 采集通道**：mcrcon 解析 `TPS from last 1m`，日志扫描为回退；密码通过 `RCON_PASS` 环境变量注入，不落库。
5. **不重复造轮子**：不自建 GameTest 框架、CI workflow、服务端启停逻辑、RCON 客户端。只自建：产物命名规范、TPS 采集脚本、失败定位映射表（基于 verify_server.sh 扩展）、Tier 分级选择器。
6. **前置条件**：Horizon-QA 作为 test 依赖引入需主人批准；VPS self-hosted runner 安装需主人批准；workflow/Java 改动须在主人实机测试结束后放行。

## 9. 来源清单

- Horizon-QA README + CI guide：<https://github.com/GTNewHorizons/Horizon-QA>、<https://www.gtnewhorizons.com/Horizon-QA/guide/ci/>
- GTNH-Actions-Workflows reusable workflow：<https://github.com/GTNewHorizons/GTNH-Actions-Workflows>（build-and-test.yml、latest-daily-integration-test.yml、scripts/server.sh、scripts/verify_server.sh、scripts/summarize_horizonqa_result、scripts/test_horizonqa_result、scripts/test_no_error_reports）
- MalTeeez/packscripts（PR build artifact 应用到 GTNH pack）：<https://github.com/MalTeeez/packscripts>
- MalTeeez/gtnh-daily Docker 镜像（ghcr.io/malteeez/gtnh-daily:latest）
- GTNH ServerUtilities README（FTBU 回填、权限/区块）：<https://github.com/GTNewHorizons/ServerUtilities>
- Minecraft Wiki Server.properties（RCON 键）：<https://minecraft.wiki/w/Server.properties>
- lwjgl3ify README（服务端启动、RCON 配置）：<https://github.com/GTNewHorizons/lwjgl3ify>
- Angelica README（GL 3.3 core、渲染器）：<https://github.com/GTNewHorizons/Angelica>
- node-minecraft-protocol README（支持 1.7.10）：<https://github.com/PrismarineJS/node-minecraft-protocol>
- 本组已有研究：`reports/research/headless-test-feasibility.md`（无头渲染/承载层）、`reports/tech/headless-ci-plan.md`（CI 侧方案）、`reports/testing/headless-test-case-coverage.md`（用例三分类）。
- 主人实机资源数据（32G/115s/+1.1G）：主管转述，本调研未独立核验。
