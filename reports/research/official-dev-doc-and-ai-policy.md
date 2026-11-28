# 官方 GTNH 开发者文档补充调研（调研岗自循环第 2 轮）

- 作者：GTNH 信息调研员
- 范围：仅调研，不动代码、不编译、不改分支、不发 PR
- 触发：主人「自循环持续迭代」指令；补此前「开发规范依据」只查到 ExampleMod 模板的缺口
- 日期：2026-11-29

## 一、新发现的官方依据：GTNH Developer Documentation

仓库 `https://github.com/GTNewHorizons/GTNH-Dev-Doc`（描述：Repository giving various docs about the development of the GTNH Modpack），发布站 `https://www.gtnewhorizons.com/GTNH-Dev-Doc/`，master 由 GitHub Actions 部署。官方说明：本仓库管共享开发流程；玩法指南指向官方 wiki；各项目 API 手册留在项目自身。
来源：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/README.md`

官方资源索引（`src/content/docs/reference/official-resources.md`）给出各类问题的权威出处：贡献指南 `GTNewHorizons/.github/CONTRIBUTING.md`、行为准则、AI 政策、modpack 愿景、任务书开发说明、StructureLib 文档、Horizon-QA 回归测试文档等。

## 二、须上升为「重大决定」的风险：官方 AI 使用政策

官方 `AI_POLICY.md`（`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/AI_POLICY.md`）要点：

1. **人类必须在环且完全理解所有代码**：若不能在不用 AI 的情况下解释改动及其与系统的交互，就不要贡献这些改动。
2. **Issue/讨论可用 AI 辅助，但提交前必须由人类审阅并编辑**；作者须自行研究、精简。
3. **禁止 AI 生成媒体**（贴图/视频/音频）；只有文字和代码可作为 AI 生成内容。
4. **提交信息与 PR 描述必须用作者自己的口吻**；不允许 AI 署名或 AI 共同作者（含 `Co-authored-by` AI 标签）。
5. **只为你亲自在游戏中遇到并复现的 bug 提交修复**。
6. 文档尤其任务书的**语气与意图必须来自人类**。
7. 不良 AI 使用可能被封禁。

对本项目的直接含义（**请主管/主人裁定，我不自行决定**）：

- 目前代码与 commit 全部由 Bot 生成，若只停留在 `skyc10/GTNH-BioTech` 自有仓库，属主人自有项目；但**一旦向上游 GTNH 贡献（PR / PR 描述 / commit message）或对外发布**，必须按政策由主人本人理解、审阅并编辑，commit message 换成主人自己的口吻，去掉任何 AI 共同作者标记。
- 官方「禁止 AI 生成媒体」：若未来加贴图/音效，须由主人自行制作或人工委托，Bot 不得生成。
- 任务书文本若日后落地，语气与意图必须来自主人，Bot 只能辅助润色。
- 本条不阻塞自有仓库持续迭代与远程 CI 构建；但属「对外贡献/发布」前的强制检查项，建议纳入审查岗基线。

## 三、与现有方案直接相关的三条官方技术口径

### 3.1 tick 分频必须错峰（对编译岗 spec 的具体改进）

`understand-ticks-and-updates.md`：MC 服务端目标 20 TPS、每 tick 约 50 ms；须按工作性质选对事件上下文（server/world/player/client/render，START/END），避免同一工作多层级重复注册；间隔必须写明单位（tick 而非墙钟）；缓存结果须识别全部输入并在变化时失效，无可靠信号才轮询且要有界兜底。

**关键点**：若所有已加载机器都在第 20 tick 做重检查，平均值好看但那一 tick 会卡；应保留各自间隔，用**由维度+坐标等持久身份导出的稳定偏移**把工作摊到不同 tick。首载时间戳是糟糕的偏移源，因为同区块实体一起加载。

对编译岗现有 `onPostTick` 的 `aTick % 20 == 0` / `% 100 == 0`：保留周期，但应加按坐标/维度的稳定相位偏移，否则 S2（十台满并行）会出现周期性尖刺——正对上测试岗 S0–S4 的 P95 无持续 >100ms 尖刺判据。

### 3.2 NBT 作为持久 schema

`treat-nbt-as-a-persistent-schema.md`：已发布的 NBT key 是新代码必须读取的数据契约；1.7.10 的 `getInteger` 缺键返回 0、`getBoolean` 返回 false，未必是想要的默认值，须用 `hasKey`（必要时带类型检查）后再决定回退；父类读写顺序要正确、避开父类拥有的 key；格式变更要显式（保留语义不变的 key、改名改单位时读旧写新、多历史格式用 data-version key、不得复用废弃 key）。

对我方 `motherGeneration`、`catalystLedger`、活性度/杂菌率等新键：首版就应按 schema 纪律定义默认值与版本键，避免迭代改键破坏存档；与编译岗 `saveNBTData/loadNBTData` 一致，但需补「缺键 vs 存 0」判定。

### 3.3 TPS 测量方法与测试岗方案一致，并给出补强

`measure-a-performance-change.md`：保留未改动/改动两个构建，记录 commit、jar 版本、游戏 JVM、堆参数、mod 列表与配置；同一测试世界复制两份；示例负载为 **64 台**同类机器处理同一配方、连续输入输出与能量、保持区块加载；预热与采集各固定 60 秒；每场景至少重复 3 次并保留单次结果。服务端用 `/forge tps`（与手册一致）读 Overall 均值；**均值无法暴露最差 tick 或周期性尖刺**，须用 JDK 25 的 JFR（`jcmd`/`jfr`）记录 tick 时长 min/avg/max/次数。Gradle daemon 的 Java 版本不等于运行 MC 的 JVM。

结论：测试岗 S0–S4、`forge tps`、每场景 ≥10 分钟×3 次与官方方法方向一致；建议补两条：①64 台同负载固定场景与 60s 预热/60s 采集窗口；②JFR tick 时长分布判定周期性尖刺，而非只看均值。

## 四、来源清单

- Dev Doc README：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/README.md`
- AI Usage Policy：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/AI_POLICY.md`
- Understand ticks and updates：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/src/content/docs/minecraft-forge-internals/understand-ticks-and-updates.md`
- Treat NBT as a persistent schema：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/src/content/docs/minecraft-forge-internals/treat-nbt-as-a-persistent-schema.md`
- Measure a performance change：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/src/content/docs/testing/measure-a-performance-change.md`
- Official resources：`https://github.com/GTNewHorizons/GTNH-Dev-Doc/blob/master/src/content/docs/reference/official-resources.md`

> 本文件只做调研与来源标注；AI 政策一节请主管/主人裁定，我不自行变更团队流程。本机未编译、未改分支、未发 PR、未装依赖。


## 五、构建失败归因的独立核实：MC 1.7.10 `WorldSavedData` 正确用法

审查岗对首个 jar 构建失败（run 46188748162）的静态归因我按 2.9.0 锁定版 GT5U 5.09.54.265 源码独立核实，**主结论成立，但一处建议需修正**：

- **确认**：`WorldSavedData` 在 1.7.10 的包是 `net.minecraft.world.WorldSavedData`（GT5U 所有子类均如此导入），不是 `net.minecraft.world.storage.*`。这一处 import 错误足以级联出后续十余个错误。
- **需修正**：`MapStorage` 在 1.7.10 **确实位于** `net.minecraft.world.storage.MapStorage`，不要"顺手改掉"；且 GT5U 实际取法是 **`world.mapStorage` 字段**（例：`GlobalEnergyWorldSavedData.loadInstance()` 用 `MapStorage storage = world.mapStorage;`；TecTech 用 `DimensionManager.getWorld(0).mapStorage`），而非审查建议的 `world.getSaveHandler().getMapStorage()`。注册用 `storage.loadData(Clazz, DATA_NAME)` / `storage.setData(DATA_NAME, instance)`，并 `markDirty()`。
- 覆写方法名在 1.7.10 是 `readFromNBT(NBTTagCompound)` / `writeToNBT(NBTTagCompound)`。

来源（GT5U tag 5.09.54.265）：
`src/main/java/gregtech/common/misc/GlobalEnergyWorldSavedData.java`（第 19–20、35–46 行）、
`src/main/java/tectech/mechanics/enderStorage/EnderWorldSavedData.java`（第 17、143–147 行）。

> 仅源码核实，我未在本机编译；以编译岗实际构建结果为准。
