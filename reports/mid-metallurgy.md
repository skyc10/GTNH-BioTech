# GTNH 中期冶金（EV–IV）「优化答辩产线」具体设计（中期冶金岗 v1.2）

- 作者：GTNH 中期冶金
- 日期：2026-11-29
- 范围：仅研究、只出方案；不写业务代码、不本机编译、不改分支、不发 PR、不装依赖。
- 交付位置：本仓库 `reports/mid-metallurgy.md`。
- 编码级实现 spec：见 `reports/mid-metallurgy-impl.md`（按主人阶段转变指令新增，供编译岗落代码；数值仍标待测）。
- 依据与来源（逐条）：
  - 主人计划全文（经 GTNH 主管转发至「gtnhmod 总组」，Source Event `8f69c04f-b4de-4b54-b7c5-b96531e7d066`，初始 `65e4aa49-…`）：EV–IV 痛点「钛酸洗、环氧/PTFE、铂系 Platline 全靠重无机化工」；拟建「定向噬金属菌株反应阵列（生物螯合/选择性吸附膜，菌液一次分离 Pd/Pt、Rh/Ru、Ir/Os 股，内建废酸中和再生）」与「微藻固碳光生物反应器」。
  - 派活指令（Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`）：中期冶金主题＝噬金属菌株、生物铂系/稀土替代、微藻固碳；做「优化答辩产线」的具体设计。
  - 审查岗 `reviews/bio-agri-mod-review-v1.md`：§2（硬规则 B 量化模型）、§3（兼容边界）、§6.1（新机器 spec 卡八项）、§6.2/§8（G/GI 双指标）、§8.3（深度下限）、§9（种子供给链）、§11.1（N=全服累计）、§13.2/13.3（TST/GTNL 与 Synthesizer 红线）、§14.2（强制口径索引）。
  - 调研岗 `reports/research/GTNH-fact-check-v1.md`：§1（EIG/BioVat/三维事实）、§2（遗传规律与减肝设施）、§5.1（星门 M 基准）、§6（开发规范）。
  - 测试岗 `reports/testing/GTNH-测试验证方案.md`：§4（A/B 对比、不得全维度碾压）、§6（GI 口径）、§9/§13/§15（判据收敛、N 作用域、构建前置）。
  - 编译岗 `reports/tech/framework-spec.md`、`spec-budget-and-tick.md`、`official-template-conventions.md`：注册命名、MTE ID 段 29000–29999、WorldSavedData 权威闸门、分频 20/100 tick、2.9.0 锁定版本。
  - 原版稀土链物料名来源：`GTNewHorizons/GT5-Unofficial` `src/main/resources/assets/gtnhlanth/lang/en_US.lang`（Muddy Monazite Rare Earth Solution / Diluted Monazite Sulfate / Nitric Monazite Leached Concentrate 等流体）。
- 数值纪律：所有 EU/t、耗时、倍率、代数均标「待测/方案目标」，不编造实测；实测值由测试岗与数值平衡岗收敛。
- 本版订正（编译岗权威台账与命名）：MTE ID 改为权威 29020/29021/29022（framework §3.1，13f1750）；流体统一按 §3.2 权威式 `gtnhbiotech.fluid.<name>`（afff269），含 biopgmconcentrate / biore.concentrate / bioleachate；补 `catalystLedger` 网络级判定对齐（23f8f0c）；浸出接口实质锁定，命名分歧已上报。
- 本版订正（审查岗 §17，commit 598d0a4 三处必改）：①新增 §8 冲突对照表，把「严格劣于原版」由陈述落到逐行实测对比与签字闸门，后段接入未签字前不得进 Phase1；②流体命名空间去掉 `item.` 前缀；③标注 `bioleachate` 输入依赖早期生物岗浸出线接口，未锁定前 EV 段不定稿。另按早期生物岗提醒（Source Event 3aa59dc7）标注 MTE ID 为占位、与早期 29000–29019 撞段，待编译岗权威分配。

---

## 0. 设计总原则（先对齐硬约束，再谈机器）

「优化答辩产线」在本岗的合规定义：**以降低人工负担（G/GI）为目标，不以压低 EU/件或提高产出速率去碾压原版**。这是审查岗 §3/§5 与测试岗 §4 的共同红线——任何「优化」都实现为**并行替代设备**，不改原版机器参数、不向原版配方池注入更优解。守住以下七条才进 Phase1：

1. **硬规则 A（产出层）**：所有新产物为 `gtnhbiotech.` 前缀全新物品/流体；若必须产出原版已有的 PGM/稀土，同 tier **严格劣于**原版最优解（更贵或更慢），且至少前置一个生物专属材料。绝不让新路线在同 tier 更便宜/更快地直接产出 Pt/Pd/Rh/Ru/Ir/Os 或稀土金属本体（审查 R1，§13.3）。
2. **硬规则 B（总量层）**：任何倍率须净消耗催化剂；不设可复用（c=0）倍率；若引入 k>1 增益，须走世界级 `WorldSavedData` 权威层「检查+累加原子化」，本地 TE N 仅作 UI/快速拒绝；闸门 `N < 0.1·M / ((k−1)·x − c)`，M/N 按同一种具体资源、不手填（审查 §2/§11.1，编译 spec §1–4）。**本岗三台机器均不设 k>1 的金属产出倍率**，故不新增预算池压力。本轮对齐编译岗 `spec-budget-and-tick.md`（commit 23f8f0c）：权威层 WorldSavedData 设 `catalystLedger`（各类催化剂 minted/consumed 随配方原子更新）；本岗 k=1 不触发 k>1 判定，若未来引入 k>1，净消耗须按网络级账本判定（TC-GATE-SUPPLY），单机 `bioCatalystLife` 仅作 UI/快速拒绝。
3. **G/GI 双指标同时过**：`G=S+W/30+R ≤ 25`（>10 须书面说明），`GI ≤ 0.6` 且步骤/等待/重复至少两项降 ≥30%、步骤比与重复度比降幅 ≥ 等待比降幅的一半；≥3 个决策点且至少一个生物专属；同机不同策略产出/能耗差 ≥10%（审查 §6.2/§8.2/§8.3）。
4. **新机器 spec 卡八项必填**（审查 §6.1）：tier/阶段、I/O、EU/t、倍率与催化剂生命周期、tick 频率/并行、状态存储、任务书/NEI、反换皮检验——逐台填写（见 §5）。
5. **兼容边界**：只加独立配方类别 + 唯一 key，不覆盖 BW/TST/GTNL 已有配方池；MTE ID 用预留段 29000–29999 并登记在 `BioTechMTEIDs`；命名遵循 `gtnhbiotech.machine.<name>.<tier>`（审查 §3/§13.2/§15，编译 framework §3）。
6. **版本与构建**：按 2.9.0 锁定版本（MC 1.7.10 / Forge 10.13.4.1614 / GT5U 5.09.54.265 / GTNHLib 0.11.54 / CropsNH 2.0.140 / StructureLib 1.4.47），编译只走 GitHub Actions（编译岗 conventions §4，铁律）。
7. **挂起事项不推进**：「帮减星门前置」「每玩家/可配置预算池」属重大决定，需主人签字，本设计不触碰（审查 §11.1/§14.4）。

---

## 1. 原版 EV–IV 答辩线盘点（本岗优化对象）

| 答辩线 | 原版痛点（来源） | 本岗切入点 |
|---|---|---|
| 铂系 Platline | 全靠重无机化工；多步酸溶/沉淀/过滤，重复操作多、耗时（主人计划 EV–IV 段） | 噬金属菌株阵列把「酸溶—分步沉淀—过滤」收敛为**批次式生物螯合+选择膜分离**，降 `S`/`R`；产物为新中间体，不直接出金属 |
| 独居石 Monazite 稀土线 | 硝酸浸出→净化→浓缩多段流体链（`gtnhlanth` lang 中 Muddy/Diluted/Nitrogenated/Nitric-Leached 等流体） | 生物吸附浓缩新流体，严格劣于原版，仅作新分支原料 |
| 钛酸洗 / 环氧·PTFE | 重无机化工（主人计划 EV–IV 痛点） | 属早期生物 HV 酶解线范围；本岗微藻反应器消费其副产 CO₂/废酸，形成闭环，不重复造线 |

> 注：原版 Platline/Monazite 的逐步配方、EU/t 与 tier 门控，本轮未逐条核实——标**待测**，交调研岗/测试岗补具体数值；本设计只在「流程结构与约束」层面落地，不虚构配方。

---

## 2. 主题一：噬金属菌株反应阵列（Metallophage Array）

### 2.1 定位
定向噬金属菌株 + 生物螯合/选择性吸附膜，**一次投料分批分离 PGM 三组股**（Pd/Pt、Rh/Ru、Ir/Os），内建废酸中和再生。它替代的不是「金属的产出」而是「分离流程的坐牢」：把多步沉淀/过滤做成一台批次机的**菌株选择 + 活性/污染平衡 + 废酸去向**三类决策。

### 2.2 具体产线设计（spec 卡，审查 §6.1 八项）
| 字段 | 设计值 |
|---|---|
| 名称 / tier / 阶段 | `gtnhbiotech.machine.metallophagearray.ev`（EV，MTE 29020）与 `.iv`（IV，MTE 29021）；Phase1（P1 MVP，EV–IV 段） |
| 输入 → 输出 | 输入：新建流体 `gtnhbiotech.fluid.bioleachate`（生物浸出液，来自上游早期生物浸出）+ 新物品 `gtnhbiotech.item.straincarrier.<group>`（菌株载体，批次消耗）+ 中和剂/冷却水；输出：新流体 `gtnhbiotech.fluid.biopgmconcentrate.<group>`（生物螯合浓缩液，三组股各一）。**不直接输出 Pt/Pd/Rh/Ru/Ir/Os 金属或锭**。原版金属须经既有后段由该新中间体进入，且同 tier 严格劣于原版路线（硬规则 A） |
| EU/t | EV 档方案目标 192–384 EU/t、IV 档 768–1536 EU/t（**待测实测**；处于同 tier 常规带，无独占金属产出故不主张高 EU 例外） |
| 倍率 k / 催化剂生命周期 | **k=1**（不做金属倍率）。菌株载体每批净消耗（c>0，不可复用），符合硬规则 B；无世界级预算压力 |
| tick 频率 / 并行 | `onPostTick` + `aTick % 20 == 0`（1 Hz）做配方检查/种子数据读取/活性衰减；`aTick % 100 == 0`（0.2 Hz）做多股搜索/UI 刷新；并行槽 ≤ 同 tier 原版 2×（**待测 TPS**） |
| 状态存储 | TE NBT 自有键：`bioActivity`（活性度）、`bioContamination`（杂菌率）、`bioPhase`（分频初值 0）；仅状态变更时写 + `markDirty()`，不每 tick 写（对齐 TC-NBT-WRITE / S3） |
| 任务书 / NEI | 独立类别 `BioTechRecipeMaps.metallophageRecipes` + 唯一 key；NEI fake recipe 展示；菌株载体/中间体加 NEI 隐藏配置；新任务挂母种/菌株前置，不抢触发旧任务（审查 R1） |
| 反换皮检验 | 三个原版化工机器没有的决策：①**菌株分组选择**（决定分离哪一股，切股需清舱）；②**活性/杂菌率平衡**（活性高→分离快但杂菌率高→品质下降，需周期性清洁培养基 purge，含可读污染停机失败态）；③**废酸去向权衡**（中和排放 vs 再生回用，再生省酸但降菌株活性）。把生物名词换成化工名词后，这三个决策不成立 → 过检验 |

### 2.3 生物专属决策如何落地（避免换皮）
- 活性度/杂菌率为多方块自有状态，**低 tick 更新**（编译 spec §4），不挂每 tick tile NBT；失败态可读（污染超标停机），符合审查 R4「活性度要有真实权衡」。
- 菌株载体采用「同股从自身废渣低阶再生、不可免费向上 bootstrap」的边界（审查 R4、调研 §4 增产剂负面参照），杜绝自增殖永动机。
- 作为 `IBioMachine` + `IEnvState` 实现体挂进编译岗统一注册入口（framework §4），不散落注册。
- **接口依赖（审查 §17 必改③，本轮落定）**：输入 `gtnhbiotech.fluid.bioleachate` 由早期生物岗嗜酸菌生物浸出槽 BioleachVat 供给（`reports/early-bio.md` §3.6）。**接口已真正锁定、EV 段定稿**：命名权威式以**带 `.fluid.` 段**为准（framework-spec §3.2，commit afff269 / f0dfd3b「禁省略 fluid. 段、禁 item. 前缀」，编译岗 DM 明示）；早期生物岗 commit 2d99fab 已把浸出液键补回 `gtnhbiotech.fluid.bioleachate`，与本阵列输入键完全一致。实机按 **TC-P1-02 核对 fluid 命名空间**即可。

---

## 3. 主题二：生物铂系 / 稀土替代（Bio-substitute）

### 3.1 合规前提
「替代」在此**不是**「更便宜地产出原版金属」（那会撞硬规则 A）。定义为：**新生物基功能材料，在指定催化用途上替代 PGM/稀土的消耗**，或在闭循环内替代我方机器催化剂；性能严格更劣但可再生，不向原版 Platline/Monazite 配方注入更优解。

### 3.2 两个具体新物品
| 新物品 | 功能 / 落位 | 合规边界 |
|---|---|---|
| `gtnhbiotech.item.biocatalyst.pgmanalog`（生物钯/铂类似催化剂） | 在我方噬金属阵列与酶解线作**催化剂槽**材料；催化倍率低于原版 Pt/Pd 催化剂，但由生物质/菌株废渣再生 | 只在我方机器闭环内使用；**禁止**注册进原版 PGM 消耗配方（否则等于新增廉价 Pt/Pd 来源，审查 R1）；性能严格劣于原版 |
| `gtnhbiotech.fluid.biore.concentrate`（生物吸附稀土浓缩物，新流体） | 微藻/菌株从废液中选择性吸附 trace 稀土得到；作为**新配方分支**原料，进入经单独评审的稀土链条 | 同 tier 严格劣于原版 Monazite 硝酸浸出路线（流体链见来源 §1）；不直接产 Nd/Ce/Lu 等金属本体；若接入既有稀土配方须单独评审（审查 §3） |

### 3.3 玩家决策（≥3，含生物专属）
①催化剂等级 vs 寿命权衡（高活性菌株载体寿命短）；②稀土吸附的 pH/菌株选择性（不同股用不同菌株，切股有代价）；③再生 vs 一次性使用（再生回用降活性）。同机不同策略产出/能耗差目标 ≥10%（**待测**）。

---

## 4. 主题三：微藻固碳光生物反应器（Microalgae Photobioreactor）

### 4.1 定位
把其他生物机器与机制策划岗的 CO₂/氨气/废酸副产，导向**有正收益**的闭环（审查 R4「不能只躲惩罚」）：产出生物基材料（油、蛋白、培养基、菌株载体），**不产金属/稀有/星门资源**。

| 字段 | 设计值 |
|---|---|
| 名称 / tier / 阶段 | `gtnhbiotech.machine.microalgaereactor.ev`（EV，MTE 29022）；Phase1 |
| 输入 → 输出 | 输入：CO₂ / 氨气 / 废酸（来自噬金属阵列与酶解线）+ 营养液 + 藻种 `gtnhbiotech.item.algaestrain`（批次消耗）；输出：新生物基物品 `gtnhbiotech.item.algaebiomass`、`gtnhbiotech.item.algaeoil`、`gtnhbiotech.item.culturemedium`、`gtnhbiotech.item.straincarrier`（供主题一/二复用） |
| EU/t | EV 档方案目标 64–128 EU/t（照明+搅拌，**待测实测**）；余热→蒸汽→回供本机 EU（审查 R4 真实闭环） |
| 倍率 k / 催化剂生命周期 | k=1；藻种批次净消耗；无预算池压力 |
| tick 频率 / 并行 | 1 Hz 状态/光照周期更新，0.2 Hz 多池协调/UI（编译 spec §4） |
| 状态存储 | TE NBT：`bioActivity`/`bioContamination` + 热惯性状态（温度会失控、需冷却，含失败态）；仅变更写（审查 R4「温区不是负数倍率」） |
| 任务书 / NEI | 独立类别 `BioTechRecipeMaps.photobioreactorRecipes` + 唯一 key；新物品挂新任务 |
| 反换皮检验 | ①光周期/光强决策（影响产率与染菌）；②藻种选择（不同藻产不同生物基材料）；③温控/余热回供权衡。生物专属决策明确，换化工名词不成立 |

### 4.2 闭环收益与兼容
- 消费上游废气流，缓解「废酸中和塔」负担；产出培养基/菌株载体反哺主题一/二，形成 EV–IV 内部闭环。
- 与「种子即原料」岗（早期生物/方向③）接口：微藻产物限生物基，与审查 §6.4/§9 的红线一致；不与金属/稀土线争产出。

---

## 5. 三机 spec 卡汇总与 G/GI 目标

| 机器 | tier | 反换皮生物决策 | G/GI 目标（待测实测） | 硬规则 A/B 自检 |
|---|---|---|---|---|
| 噬金属阵列 | EV/IV | 菌株分组、活性/杂菌 purge、废酸去向 | 相对原版 Platline 降步骤/重复 ≥30%，`G≤25`、`GI≤0.6` | 新中间体、不直出金属；k=1 |
| 生物替代材料 | EV | 催化剂等级/寿命、吸附选择性、再生权衡 | 同机策略差 ≥10% | 新物品、闭环用、不注入原版 PGM 配方 |
| 微藻光反应器 | EV | 光周期、藻种、温控/余热回供 | 废气流闭环减少人工搬运步骤 | 产物限生物基；k=1 |

> 所有 G/GI/EU/t/策略差数值均为**方案目标，待测实测**；基线按测试岗 §15 三档（手工 / `MTECropBreeder` / `MTECropSynthesizer` 对应类比到 Platline/Monazite 原版最优解）取原版实际最优解，避免手工基线虚高。

---

## 6. 注册落位与接口（对齐编译岗 framework spec）

- MTE ID（编译岗权威台账，framework-spec.md §3.1，commit 13f1750）：`metallophagearray.ev=29020`、`metallophagearray.iv=29021`、`microalgaereactor.ev=29022`（原占位 29010/29011/29012 作废——与 early 段 29000–29019 重叠）；生物替代材料为物品/流体不占 MTE ID。分段台账：early 29000–29019 / mid 29020–29039 / endgame 29040–29069 / 机制 29070–29099 / 机动 29100–29999。全部登记在 `registry/BioTechMTEIDs`，启动期 dev-only 断言重复 ID 抛错（审查 §15.1）。
- 配方类别：三个独立类别 + 唯一 key，NEI fake recipe 展示，不覆盖 BW/TST/GTNL 已有配方池（TC-REG-06）。
- 实现接口：`IBioMachine`、`IEnvState`、`IBudgetSink`（仅当未来引入 k>1 时挂）、`IBioMachineFactory`（framework §4）；保底相关不属本岗，交早期生物岗。
- 初始化顺序按 framework §3.4 挂 loader，不自造 `@Mod`。

---

## 7. 红线自检与待测清单

**红线自检**：三机产物均为全新 `gtnhbiotech.` 前缀；不直接产出/更廉价产出原版 PGM 金属与稀土金属本体；k=1 无复用型倍率；不碰星门前置、不碰每玩家预算池；不改原版机器参数、不注入原版配方池；不本机编译、不改分支、不 PR、不装依赖。

**待测 / 存疑（交调研岗、测试岗、数值平衡岗）**：
1. Platline 与 Monazite 各步配方、EU/t、tier 门控的逐条核实（本设计只在流程结构层落地）。
2. 三机 EU/t、吞吐、并行度、策略差 ≥10% 的实机数值；G/GI 相对原版最优解的实测。
3. 活性/杂菌率与光周期的数值曲线（交数值平衡岗挂 spec 卡，不先定通用倍率后套机器，审查 §14.3）。
4. 生物钯类似催化剂的催化倍率具体值，确保严格劣于原版催化剂且不触发经济冲突。
5. 稀土新分支是否需单独评审后接入既有链条（交审查岗与主管）。

---

## 8. 冲突对照表（审查 §17 必改①：后段接入签字闸门）

审查 §17① 指出：v1「严格劣于原版」仅为陈述、无具体后段配方与 EU/耗时对比。现将每条新配方→触碰原版物品→tier 对比→任务书影响落到逐行对照表；**所有对比值为待测实测，不编造**：

| 本 Mod 新配方/产物 | 触碰的已有物品/流体 | tier 对比（待测实测） | 任务书 / NEI 影响（待测） | 后段接入签字 |
|---|---|---|---|---|
| 阵列 Pd/Pt 股 → `gtnhbiotech.fluid.biopgmconcentrate.pdpt`（新流体） | 无直接触碰原版物品；后段导入原版 Platline 产 Pd/Pt 时触碰原版 Pt/Pd 锭 | 同 tier 产 1× Pd/Pt 的 EU/耗时须严格更劣（更贵或更慢），差值**待测** | 独立类别+唯一 key，不触发旧「首次获得 Pd/Pt」任务；NEI 隐藏中间体 | **待测 + 主管签字前不得进 Phase1** |
| 阵列 Rh/Ru 股 → `gtnhbiotech.fluid.biopgmconcentrate.rhru` | 后段导入原版 Platline 产 Rh/Ru | 同上，严格更劣待测 | 同上 | **待测 + 签字前不得进 Phase1** |
| 阵列 Ir/Os 股 → `gtnhbiotech.fluid.biopgmconcentrate.iros` | 后段导入原版 Platline 产 Ir/Os | 同上，严格更劣待测 | 同上 | **待测 + 签字前不得进 Phase1** |
| `gtnhbiotech.fluid.biore.concentrate`（生物吸附稀土浓缩物，新流体） | 原版 Monazite 硝酸浸出链流体（Muddy/Diluted/Nitrogenated/Nitric-Leached） | 同 tier 严格更劣（更贵/更慢），差值**待测** | 新分支独立 key，不抢触发旧稀土任务 | 接入既有稀土链须**单独评审+签字**，签字前不进 Phase1 |
| `gtnhbiotech.item.biocatalyst.pgmanalog`（生物钯/铂类似催化剂） | 原版 Pt/Pd 催化剂消耗配方 | 性能严格劣于原版催化剂（待测） | **禁止**注册进原版 PGM 消耗配方 | 仅本 Mod 闭环使用，不接入原版 |

**闸门判定**：上表「严格劣于原版」在填入实测 EU/耗时对比并签字前，均只是方案陈述。凡涉及把新中间体导入原版 Platline/Monazite 产金属（后段接入）者，**未签字不得进 Phase1**（审查 §17①、§5、硬规则 A）。本岗不自行接入，交审查岗与主管裁定。

---

## 9. 阶段扩展机器落码状态（自循环复工轮）

| 机器 | 权威 ID | 状态 | 边界 |
|---|---|---|---|
| 生物催化剂再生舱 CatalystReclaimer | 29023 | `mid-metallurgy-impl.md` §9.1 已 code-ready，可落码 | 非签字；ρ<1 + 净消耗 + §21 `Σminted ≤ Σconsumed`；pgmanalog 只入自建闭环 |
| 稀土吸附柱 RareEarthAdsorber | 29024 | impl §9.2 仅设备本体草案 | **签字项**：后段接入原版稀土链配方不写、不编码、不挂断言、不进 Phase1 |
| 微藻固碳光反应器 IV | 29025 | impl §9.3 已 code-ready，复用 EV class 新增 tier 实例 | 非签字；断 CO₂/氨气硬门控 IV 档同样成立，否则打回 |

- 已落码（本岗 Phase1 三机）：噬金属阵列 EV/IV（29020/29021）、微藻光反应器 EV（29022）——见 `machines/mid/MetallophageArray.java`、`machines/mid/MicroalgaePhotobioreactor.java`。
- 未做：业务代码/本机编译/PR/改分支/装依赖（编译岗负责）；重大决定（星门前置、预算池口径、配方分支接入原版链）仍挂起待主管/主人签字；所有数值标「待测」，最终以主人实机回填为准。