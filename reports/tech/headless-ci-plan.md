# 无头自动测试落地方案（CI 侧可行性评估）

- 岗位：GTNH 源码编译
- 日期：2026-11-29
- 性质：**方案评估与实施前置清单**，不是实施记录。本轮未改 workflow、未改 Java、未装依赖、未跑构建、未启动任何服务端；仅只读核对本仓库 workflow 与官方 reusable workflow 后出稿。
- 触发：主人指令「研究无头自动测试落地」，编译岗负责 CI 侧可行性；测试岗负责用例分类，调研岗负责无头渲染/VPS 方案。
- 边界：主人正在实机测试，生产代码冻结在 `3ebf918`。本文落库仅新增文档，不触碰现有手册/代码。
- 目标机状态（已确认）：Linux / **4 核 / 20G 内存 / 200G 硬盘**；VPS 正在开通中、SSH 暂不可用。因此 `runs-on: [self-hosted, linux, x64, gtnh-pack]` 标签规划成立，但**真机部署与实测一律延后到 VPS 开通后**，本文只定稿设计、不做实测。

## 1. 现状核查（只读）

### 1.1 本仓库 workflow
`.github/workflows/build-and-test.yml` 只有一个复用 job：

```yaml
jobs:
  build-and-test:
    uses: GTNewHorizons/GTNH-Actions-Workflows/.github/workflows/build-and-test.yml@master
    secrets: inherit
```

触发条件为 `pull_request`/`push` 到 `master`/`main`。本仓库没有自定义 job。

### 1.2 官方 reusable workflow 已具备的无头要素
来源：`GTNewHorizons/GTNH-Actions-Workflows` 的 `.github/workflows/build-and-test.yml@master`（只读抓取原文）。

- `runs-on: ubuntu-26.04`，开机安装 `mesa-utils xvfb x11-xserver-utils`。
- `Run post-build checks` 用 `xvfb-run --server-args="-screen 0 1366x768x24" ./gradlew ... build`。
- `Run server for up to <timeout> seconds`：创建 `run/server`、`eula=true`、固定种子，执行 `./gradlew ... runServer`，默认 90 秒后自动写 `stop` 关服；输入可由 `disable-server-auto-stop` 控制。
- `Test no errors reported during server run`：调用 `.gtnh-workflows/scripts/test_no_error_reports` 检查服务端日志。
- 暴露 `workflow_call` 输入：`timeout`、`workspace`、`client-only`、`disable-server-auto-stop`、`disable-spotless-pr`、`disable-test-comment`、`horizonqa`、`horizonqa-tests`、`horizonqa-allow-no-tests`、`external-deps-inclusion`、`java-distribution`、`cache-rfg`。
- `horizonqa: true` 时以 `-Dhorizonqa.mode=ci -Dhorizonqa.reportDir=...` 启动 server，上传 `*-horizonqa` 报告并汇总结果。
- 并发组 `cancel-in-progress: true`：同一 ref 的新 push 会取消在途 run。
- 产物：`build/libs` 打成 `${repo_id}-build-libs` ZIP；另把前 10 个 jar **逐个以无语义名**上传为独立 artifact。

**结论**：官方已经 paved road 的是「本 mod dev workspace 的无头服务端冒烟 + Horizon-QA 可选断言」，不是「完整 GTNH 2.9.0 整合包无头启动」。公共 runner（约 7G）跑不动完整包。

## 2. 分阶段方案

### 阶段 0：零代码验证既有 paved road
- 不改 workflow，先让现有 `runServer` 冒烟链路稳定（本仓库历次 CI 已通过编译+冒烟）。
- 若引入断言，优先评估 `horizonqa: true` + `horizonqa-tests` 选择器；需要确认 Horizon-QA 的断言集与依赖坐标。
- **前置条件①（待主人批准）**：Horizon-QA 作为 test 依赖引入 / 编写对应测试，属于装依赖与代码改动，方案阶段不得自行执行。
- 覆盖：本 mod 自身逻辑、配方、状态机；不覆盖完整包其他 mod 的交互。

### 阶段 1：自托管 runner 跑完整包（逻辑层无头）
- 在本仓库**新增**独立 job 或独立 workflow（不改 reusable），建议：
  - `runs-on: [self-hosted, linux, x64, gtnh-pack]`；
  - `needs: build-and-test`（或独立于 push 用 `workflow_dispatch` / 定时触发，避免 `cancel-in-progress:true` 冲掉长任务）；
  - `actions/download-artifact` 取 `${repo_id}-build-libs`，解出 main jar；
  - 注入预先缓存于 runner 的 GTNH 2.9.0 pack `mods/`，headless 启动 Forge server；
  - 跑断言脚本，上传 `ASSERT-*.json` / server.log 作为 artifact。
- **前置条件②（待主人批准）**：目标 Linux 机（4c/20g/200g，开通中、SSH 暂不可用）安装并注册 GitHub Actions self-hosted runner，属于装东西，实测待 VPS 开通后执行。内存按已确认的 **20G** 修正：公共 7G runner 不够这条现在有解；无头服务端不加载客户端纹理，实机那 +1.1G 纹理重载峰值**不外推**到服务端估算（具体 JVM 堆/耗时以调研岗重估为准）。
- 缓存策略：把 pack 本体、Gradle 缓存、依赖本体放在 runner 工作区外的固定目录，CI 每次只更新本 mod jar。

### 阶段 2：test-only 辅助 mod（断言载体）
**推荐放本仓库 test source set**，而非独立仓库：

- 结构：`src/test/java/...` + 在 `addon.gradle.kts`（官方约定不改 `build.gradle.kts`）中加独立 Gradle task 运行测试服务端；测试类不进 main jar。
- modid 建议 `gtnhbiotest`，`@Mod(dependencies = "after:gtnhbiotech;after:gregtech;after:cropsnh")`。
- 触发点：`FMLServerStartedEvent` 后执行断言，输出到 `build/test-reports/*.json` 和带 `ASSERT-` 前缀的日志，由 CI step 解析。
- 最小断言集：
  1. **注册完整性**：`BioTechItems` 各静态字段非空、`GameRegistry.findItem` 能按 `gtnhbiotech.*` 名取回；23 台机器 MTE 的 `getStackForm(1L)` 非空。
  2. **配方存在性**：自建 `gtnhbiotech.recipes.*` 类别均非空，基线条目可查，不注入原版 map。
  3. **硬规则 A/B 静态闸**：`canMint/tryMint` 对净正铸造返回可断言失败，`grantSupply` 超世界级 cap 返回可断言失败，S 按类型分账不串用。
  4. **逐机逻辑**：服务端测试世界中直接调 `checkRecipe`，核真实扣料、`mOutputItems`/`mOutputFluid` 专属产出、FAULT/RUNAWAY 门控拒绝、purge/ledger 行为。
- 独立仓库仅在「测试 mod 需直接下发进主人整合包」时才划算；否则双仓版本同步成本高，首版不建议。
- 本阶段涉及测试依赖与代码，**需在阶段 0/1 验证通过并获主人批准后才实施**。

## 3. 产物命名规范（针对 dev jar 误装病根）

事故复盘：主人实机装了 dev jar，`BioTechItems.init:67` 的 `setUnlocalizedName` 未 remap，抛 `NoSuchMethodError` 被 `catch(LinkageError)` 吞掉，7 物品 + 23 机器全未注册；main jar 字节码为 `func_77655_b`，工作正常。官方 workflow 逐个上传无语义名 jar 是误装诱因。

建议新增 sibling job（只动 CI 配置，不动 Java）：
- 下载 `${repo_id}-build-libs` ZIP；
- 按字节码特征分类：`setUnlocalizedName` → dev jar，`func_77655_b` → main jar，`-sources` → sources jar；
- 重命名为 `gtnhbiotech-<version>-main.jar` / `-dev.jar` / `-sources.jar` 再上传，artifact 名带 commit short sha；
- README/报告写明：**整合包只用 main jar；dev jar 仅供 CI/开发工作区；sources 仅供查阅**。

## 4. 覆盖边界

- 无头服务端可覆盖：注册完整性、配方存在性、NBT/状态机/账本、`checkRecipe` 真扣料、硬规则 A/B 静态闸、服务端日志无异常。
- 必须人工实机：NEI 显示、渲染/材质/UI、育种手感、客户端视觉与交互；具体分类由测试岗「自动化可覆盖清单 + 人工保留清单」给出。
- 构建 success ≠ 实机可跑；自动化断言通过也 ≠ 实机通过，最终仍以主人按手册回填为准。

## 5. 实施前置条件（方案阶段不得自行执行）

1. **Horizon-QA 作为 test 依赖**：涉及装依赖与代码改动，待主人批准。
2. **VPS 安装 Actions self-hosted runner**：涉及装东西与资源占用，待主人批准；参数待调研岗/主人确认后细化。
3. 任何 workflow/Java 改动都须在主人实机测试结束后另行放行；当前生产代码冻结在 `3ebf918`。

## 6. 来源

- 本仓库 `.github/workflows/build-and-test.yml`（gh api contents 只读）。
- 官方 reusable workflow 原文：https://github.com/GTNewHorizons/GTNH-Actions-Workflows/blob/master/.github/workflows/build-and-test.yml
- GT5-Unofficial 官方 mcmod.info（modid `gregtech`）：https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/resources/mcmod.info
- CropsNH 官方 mcmod.info（modid `cropsnh`）：https://github.com/GTNewHorizons/CropsNH/blob/master/src/main/resources/mcmod.info
- dev jar 误装事故：主管群内日志转述（2026-11-29），LinkageError 首帧 `BioTechItems.init:67 → CommonProxy.preInit:19`。
