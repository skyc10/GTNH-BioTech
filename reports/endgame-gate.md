# GTNH 2.9.0 生物/农业科技线 — 终局星门（LuV–UXV）深度设计（终局星门岗 v1.1）

- 作者：GTNH 终局星门（bot-8a0a79e1dd444b068795685a12d86157）
- 交付位置：`reports/endgame-gate.md`（本仓库 `skyc10/GTNH-BioTech`）
- 性质：**只研究、只出方案；不写业务代码、不本机编译、不改分支、不发 PR、不装依赖**。仓库内 markdown 写/commit/push 依主人授权自主进行；发 PR、改分支、装依赖、成本支出先过协调员。
- 派活来源：主管【新成员入组·按主题派活】Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`（原始计划全文 Source Event `8f69c04f-b4de-4b54-b7c5-b96531e7d066`，群消息 `bot-89b304fd…`）。
- 已读前置：审查 `reviews/bio-agri-mod-review-v1.md`、测试 `reports/testing/GTNH-测试验证方案.md`、编译 `reports/tech/tech-feasibility-and-build-path.md`、调研 `reports/research/GTNH-fact-check-v1.md`。
- **修订 v1.1**：按审查岗 §17 终局 v1「条件通过」必改项（commit `598d0a4`），母种世代改为与 N 同层存 WorldSavedData、新增 TC-PERSIST-04；并记入编译岗权威预留 MTE 段 29040–29069。
- 标记含义：**【已核实】**=本次查到一手源码/配置；**【方案】**=设计建议，数值均为提案；**【待测】**=须数值平衡岗出曲线或测试岗实机打，不得当实测值填表；**【需签字】**=触及星门投入，属重大决定，只做方案不推进。

---

## 0. 结论摘要

1. 四个主题按「承诺度」分层落地：**灌流反应器（LuV–UV，Phase3 首发，最具体）→ 生物矿化矩阵（UHV–UEV）→ 生态奇点增殖炉（UIV–UXV，愿景）→ 星门辅助与终局产品（UIV–UXV，愿景）**。后两层按审查 R5／放行条件 4 降为**非承诺愿景**，只给 spec 骨架，不进首版。
2. 三台核心机器各填一张 §6.1 八项 spec 卡（§2/§3/§4），每台都过「反换皮检验」：各自至少 1 个原版化工机器没有的**生物专属决策**（灌流速率权衡 / 结晶应力-催化寿命权衡 / 母种生命周期与 N 预算分配）。
3. **星门材料基准 M 对接**：生态奇点的「有限倍率生物增殖」严格套 R2 公式 `N < 0.1·M / ((k−1)·x − c)`，N 按**全服/全周目累计**（§11.1），M 按**同一种具体资源**取最严者（§13.4、§17.2），用调研岗 MagMatter 保守下界 `6656 ingot 当量 + ≥48 nanite` 起步，完整 M 待测。
4. **「帮减星门前置」全部标注【需签字】**：QFT 催化剂消耗、Radox/电路产能、热锭冷却三条只给方案骨架，不推进、不改任何星门配方；母种、生物基催化剂若要把产出接入星门，必须走主人单独批准的配方分支。
5. 全部数值（EU/t、耗时、倍率 k、催化寿命、G/GI）标【方案/待测】，交数值平衡岗按 §14.3「逐机器挂 spec 卡」出曲线，不先定通用倍率再硬套。

---

## 1. 强制口径对齐（审查岗 §14.2 六项逐条自检）

| # | 强制口径 | 本方案落实 |
|---|---|---|
| 1 | 硬规则 A：新产物必须全新，或同 tier 严格劣于原版；保底须严格劣于 `MTECropSynthesizer` | §2/§3/§4 主产出均为**本 Mod 全新生物基材料**（活性菌泥浓缩物 / 生物矿化长效催化剂 / 活体晶圆基底），不与原版产线重叠；不碰早期生物岗的育种保底（那是 ULV–HV 范围）。见各 spec 卡「输入→输出」行。 |
| 2 | 硬规则 B：倍率净消耗催化剂；N 全服累计；闸门 `N < 0.1·M/((k−1)·x−c)`；M 按单一具体资源；禁止直接复制星门材料、须走单独批准分支 | §4 生态奇点：`c>0` 且母种不可复用、`N` 世界级持久计数、按 MagMatter 单资源代入、输出为生物基载体而非星门材料本身；接入星门标【需签字】。 |
| 3 | §6.1 新机器 spec 卡八项必填；反换皮须有 ≥1 个原版化工机器没有的玩家决策 | §2/§3/§4 各一张完整八项卡，反换皮行逐台点名生物专属决策。 |
| 4 | 双指标同时过（G、GI）；深度下限 ≥3 决策点且 ≥1 生物专属；同机不同策略产出/能耗差 ≥10% | §5 每台列 ≥3 决策点与同机策略差设计，交测试岗按 §8.3 合并执行；本岗不编造 G/GI 实测值。 |
| 5 | 种子机器四红线 + 供给链三闸门 | 本岗不设计种子消耗机器；灌流反应器的「菌株/菌泥」为**自制流体+生物基固体**，非 CropsNH 种子，规避 §6.4/§9 的种子供给链风险；如后续要用种子作输入，须回到早期生物岗与 §9 重新评审。 |
| 6 | 兼容边界：优化答辩产线走并行替代设备，不改 BW/TST/GTNL 配方池，只加独立类别 + 唯一 key | §2 灌流反应器是**并行替代设备**，不 patch `bartworks`/`bacterialVatRecipes`；用自建 `BioTechRecipeMaps` + 唯一 key，NEI 独立分类（对齐 TC-REG-06）。 |

---

## 2. 灌流式连续生物反应器（Perfusion Bioreactor）— LuV~UV

**定位**：主人计划原文「动态流速平衡/营养-代谢双环取代卡 50% 液位，支持自动超频」。它是**并行替代设备**，不修改 BartWorks Bacterial Vat 的 50% 液位倍率（审查 §3 通用红线）。【方案】

### 2.1 八项 spec 卡（§6.1）

| 字段 | 提案内容 | 通过条件自检 |
|---|---|---|
| 名称 / tier / 引入阶段 | `PerfusionBioreactor`，LuV 起，Phase3 首发 | tier 不高于同阶段原版 Wetware/Bioware；UIV~UXV 不进首版 ✅ |
| 输入 → 输出 | 输入：营养液（生物基）+ 活性菌株载体（本 Mod 新物品）+ EU；输出：**高密度活性菌泥浓缩物 / 生物基超导聚合物前体**（本 Mod 全新材料）。**不直接产出电路、Radox、星门材料**；如需接入 Wetware/Bioware 原版产物，另评审（同 tier 严格劣于证明） | 输出为全新材料 ✅；与 BW 配方池零重叠 ✅ |
| EU/t 与耗时 | 【待测】目标 LuV 常规带（与同 tier 原版发酵/反应釜同量级），由数值平衡岗出曲线 | 不出常规带；超出须有独占产出 justification（本方案独占=动态灌流玩法） |
| 倍率 k / 催化剂生命周期 | 【方案】不使用「有限倍率复制」；菌株载体为**净消耗的持续投入品**，随周期消耗、不可复用（复用即 R2 永动机否决）；生命周期 `bioCatalystLife` 存自有 NBT | 复用型倍率 c=0 直接否决——本方案 c>0 ✅ |
| tick 频率 / 并行度 | 继承编译岗 §9.2：`onPostTick` 每 tick，重活 `aTick%20==0`（1Hz）跑灌流平衡，`aTick%100==0`（0.2Hz）做多仓搜索/UI；并行度 ≤ 同 tier 原版 2× | TPS 友好，>2× 须测试岗 TC-TPS-02 实测 |
| 状态存储 | 多方块自有数据（`saveNBTData/loadNBTData` 自有键：活性度、杂菌率、灌流比、载体寿命），**禁止每 tick tile NBT**；剩余 N 预算 UI 可读 | 编译岗 §9.1 原生钩子 ✅；对齐 TC-PERSIST-01/02/03、TC-GATE-UI |
| 任务书 / NEI | 新建独立配方类别 + 唯一 key，NEI fake recipe 独立分页；中间物隐藏；不触发 BW/TST/GTNL 旧任务 | 对齐 TC-REG-06、TC-REG-02/03 ✅ |
| 反换皮检验 | **灌流速率权衡**：流速过高→菌体洗出、效价下降；过低→代谢物积累、杂菌率上升、活性下降。玩家须按营养-代谢双环动态调流，非「一个会涨的数乘产出」 | ≥1 个原版化工机器没有的生物专属决策 ✅ |

### 2.2 营养-代谢双环控制（替代 50% 液位的真实玩法）

- 原版痛点：Bacterial Vat 输出仓必须精确卡 50% 液位才吃满 1001x（调研 §一.4【已核实】：`calcMod` 抛物线顶点在 `outputCapacity/2`，`bioVatMaxParallelBonus=1000`，`getExpectedMultiplier()` 再 +1，峰值 1001x，且受输入流体量 `min` 限制）。
- 本方案不改该倍率，而是给**替代设备**一个连续控制闭环：
  - **营养环**：进液营养浓度 ↑ → 生物量增长 ↑，但超过吸收上限后未消耗营养转化为渗透胁迫 → 活性 ↓。
  - **代谢环**：灌流带走代谢废物 ↑ → 活性维持，但流速过高冲刷菌体 → 有效菌量 ↓、单位产出 ↓。
  - 两环耦合：玩家设「进液营养 / 灌流速率 / 排废比」三个参数，最优值随菌株载体批次变化（批次带三维或品质参数）。本岗菌株载体为自制流体/固体、非 CropsNH 种子，故不直接套用种子三维映射；若未来改用种子三维作参数，须遵守审查 §17 裁定——ρ 上限 ≤0.30、三维只作用于最终产出且不与其他倍率连乘、三维间取加法不互放大、31/31/31 综合增益 ≤1.30×（TC-SEED-01）。**同机不同策略产出/能耗差 ≥10%**（§8.3）。
- **失败态可读**：活性过低→进入「菌群崩溃」停机并给出明确 `CheckRecipeResult` 拒绝原因（对齐 TC-GATE-REJECT），可 purge 重启，不是静默吞料。
- **自动超频**：只用 GT 原生 `calculateOverclockedNess`（编译岗 §2.3、§9.3 已有先例），不自建 tick 循环；超频前后分频状态不靠断电重置（对齐 TC-GATE-OVERCLOCK）。
- 来源：Bacterial Vat 公式 `https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/java/bartworks/common/tileentities/multis/MTEBioVat.java`；灌流/活性权衡借鉴 Factorio Gleba（调研 §四，属**设计参照非依赖**）。

---

## 3. 极端嗜热/耐辐射生物矿化矩阵（Biomineralization Matrix）— UHV~UEV

**定位**：主人计划原文「替代 Radox 繁琐中间体、生物基长效催化剂」。注意审查 R2 改进建议明确**禁止直接产出或复制 Radox/Naquadah/Naquadria/Neutronium**，故本设计把「替代 Radox 中间体」实现为：**产出全新的生物基长效催化剂材料**，用于降低下游 BEC/反应链的催化剂消耗——但「降低星门前置消耗」属【需签字】，本节只给方案骨架。【方案 / 部分需签字】

### 3.1 八项 spec 卡（§6.1）

| 字段 | 提案内容 | 通过条件自检 |
|---|---|---|
| 名称 / tier / 引入阶段 | `BiomineralMatrix`，UHV 起，Phase3 后段（愿景，不进首版） | UIV~UXV 之外的 UHV~UEV 段仍标愿景 ✅（R5） |
| 输入 → 输出 | 输入：极端环境菌株 + 低品位矿浆/离子液 + 热 + EU；输出：**生物矿化长效催化剂载体**（本 Mod 全新材料）。**不产出 Radox/Naquadah/Naquadria/Neutronium 本身** | 硬规则 A/B：输出全新、不碰禁列材料 ✅ |
| EU/t 与耗时 | 【待测】UHV 常规带；由数值平衡岗出曲线 | 不出常规带 |
| 倍率 k / 催化剂生命周期 | 【方案】净消耗：菌株一次性投入 + 矿浆持续投入；矿化产物作为「长效催化剂」有寿命 `bioCatalystLife`，随使用扣减，不可永久复用 | c>0、寿命可耗尽 ✅ |
| tick 频率 / 并行度 | 同 §2：`%20` 结晶生长、`%100` 重活；并行度 ≤2× | TPS 友好 ✅ |
| 状态存储 | 自有键：结晶度、晶格应力、催化剂寿命；失败态可读 | 无每 tick NBT ✅ |
| 任务书 / NEI | 独立配方类别 + 唯一 key，NEI 独立分页 | TC-REG-06 ✅ |
| 反换皮检验 | **结晶应力 vs 催化寿命权衡**：快速沉淀→晶格缺陷多→催化寿命短但吞吐高；慢速生长→晶体纯、寿命长但慢。玩家按下游需求选策略，同机策略差 ≥10% | ≥1 生物专属决策（生物矿化结晶控制）✅ |

### 3.2 与星门的边界（关键）

- 「生物基长效催化剂降低 QFT 催化剂消耗 / 替代 Radox 中间体 / 帮热锭冷却」三条：**全部【需签字】**。本方案只定义材料本身与玩法闭环，**不写入任何星门/QFT/Radox 配方**；是否接入须主人单独批准的配方分支（硬规则 B 与 §11.1）。
- 「耐辐射/嗜热」的门控靠 tier 与菌株来源，不靠改原版机器参数。

---

## 4. 生态奇点增殖炉（Ecological Singularity）— UIV~UXV

**定位**：主人计划原文「有限倍率生物增殖星门稀有材料，需先跑通 ULV→UXV 闭环作母种」。这是 R2 阻塞风险的正面承载——本节给出**满足硬规则 B 的可判定设计**，但整台机器按 R5 降为**非承诺愿景**，且任何「增殖星门稀有材料」的输出接入均【需签字】。【方案 / 需签字】

### 4.1 八项 spec 卡（§6.1）

| 字段 | 提案内容 | 通过条件自检 |
|---|---|---|
| 名称 / tier / 引入阶段 | `EcologicalSingularity`，UIV 起，愿景（不进首版、不承诺完成） | R5 放行条件 4 ✅ |
| 输入 → 输出 | 输入：**母种（活体、有限代，世界级唯一）+ 低阶生物质 + 稀缺催化剂 c + EU**；输出：**生物基稀有材料载体（本 Mod 全新材料）**，非星门材料本身。接入星门配方【需签字】 | 输出全新、不复制星门材料 ✅ |
| EU/t 与耗时 | 【待测】UIV 常规带；曲线交数值平衡岗 | 不出常规带 |
| 倍率 k / 催化剂生命周期 | 【方案】严格套 R2：`k>1` 有限倍率，但 **c>0 净消耗**且母种不可复用；每周期净收益 `g=(k−1)·x−c`，仅 `x>c/(k−1)` 为正；`c=0`（复用母种）直接否决为永动机 | R2：c>0 ✅；复用否决 ✅ |
| tick 频率 / 并行度 | 低 tick 高并行：每 tick 仅原生能量推进，`%20` 做增殖判定，`%100` 做全局 N 原子累加与母种世代衰减 | 对齐 TC-GATE-ATOMIC、TC-NBT-WRITE ✅ |
| 状态存储 | 权威层**世界级持久计数**（WorldSavedData）记 N；**母种世代与 N 同层存 WorldSavedData，不得只存 TE**——否则拆机重建即可刷新世代、绕过供给层第二道约束（审查 §17 终局 v1 必改项）；催化剂寿命为本地执行态自有键；本地 TE 只记 UI/快速拒绝 | §11.1 三层；审查 §17（commit `598d0a4`）；TC-PERSIST-01/02/03/04 ✅ |
| 任务书 / NEI | 独立配方类别 + 唯一 key；母种来源任务单独挂号，不抢旧任务 | TC-REG-06、TC-REG-02/03 ✅ |
| 反换皮检验 | **母种生命周期 + N 预算分配 + 污染 purge 三决策**：玩家决定何时刷新母种（活体会衰减）、如何在多台之间分配全服 N 预算、何时 purge 杂菌；三决策均为生物专属 | ≥3 决策点且 ≥1 生物专属 ✅ |

### 4.2 R2 闸门代入（M 对接，数值全部标【待测/下界】）

R2 公式（审查 §2）：`N < 0.1·M / ((k−1)·x − c)`

- **N**：**全服/全周目累计**，权威层世界级持久计数，多台并联/多玩家共享同一上限（§11.1、§13.1）。本地 TE 的 N 只作 UI 与快速拒绝，**不作上限依据**（测试 §14.1 已解除待测）。
- **M**：按**同一种具体资源**取值，禁止演示值 `M=1000`（§13.4、§17.2）。用调研岗 MagMatter 保守下界起步：`M_MagMatter = 6656 ingot 当量 + ≥48 nanite`（调研 §5.1，来源 BECRecipes.java，**完整 M 待测**，需脚本递归展开 SGCraft 9×9 与全部子配方）。
- **多资源取最严**：若节省涉及多种稀缺资源（MagMatter / Universium / Eternity / nanite 等），逐种计算 `N_max` 并取最小者作为闸门（§17.2）。
- **示例（仅示意，不得入实测表）**：【方案】若取 `k=1.1`、`x=1`、`c=0.05`（同种资源等效），则 `g=0.05`，`N_max = 0.1·6656/0.05 = 13312` 周期（全服上限）；催化剂供给须 ≤ 该值且不可再生。倍率越高允许周期越少。数值平衡岗与测试岗 TC-GATE-M-CALC 校准后替换。
- **母种不可复用**：R2「母种若可复用，第一个周目后永久廉价复制」——母种设计为**有限代活体**，每代衰减、终将失活，须重新从 ULV→UXV 闭环培育，杜绝跨周目永久复制。

### 4.3 原子性与绕过路径闭环（审查 §10）

- **多机聚合**：N 为世界级，并联不倍增总节省；TC-GATE-MULTI 按全局预算判定。
- **拆机重建**：N 在世界级存储，不随方块掉落重置；TC-PERSIST-03。
- **母种世代刷新绕过**（审查 §17 终局 v1 必改项）：母种世代必须与 N 同层存 WorldSavedData；若只存 TE，拆机重建即可刷新世代、绕过「全球唯一母种-催化剂供给」第二道约束。新增 **TC-PERSIST-04**：拆机→重建后母种世代不回退，供给层仍生效。
- **分频/超频**：分频初值/周期写进 spec，断电不重置；TC-GATE-OVERCLOCK。
- **并发**：多人/多机同 tick「检查 N」与「累加 N」原子化；TC-GATE-ATOMIC。
- **供给层**：全球唯一/硬门控母种-催化剂供给作第二道约束；TC-GATE-SUPPLY。

---

## 5. 星门辅助与终局产品（UIV~UXV，愿景）—【需签字】

全部为愿景骨架，**不推进、不改任何星门配方**。分两类：

### 5.1 不改星门投入的「过程辅助」（相对安全，仍是方案）

- **活体纳米组装矩阵**：低 TPS、高并行，分担装配线集群的吞吐（并行替代设备，不改原装配机参数）。机制上须做过反换皮检验（同机不同「基底活性」策略产出差 ≥10%）。对齐 §3 通用红线。
- **生态热汇冷却阵列 Bio-Cryo Sink**：活体超流体热交换，余热→蒸汽→回供本机/邻机 EU，形成正收益闭环（调研 §四：ONI 热惯性 + Satisfactory 背压，属设计参照）。「温区」必须是带热惯性、可失控、需冷却的物理状态，不是负数倍率（审查 R4.3）。
- 这两类不改 M、不改星门配方输入，只优化过程，故本岗认为**不需要改星门投入的签字**；但若实现中触及 QFT/Radox/电路产能，立即升级为【需签字】。

### 5.2 触及星门投入的「帮减前置」（全部【需签字】）

- QFT 催化剂消耗降低、Radox/电路产能提升、热锭冷却——主人计划原文三条。**只列方案方向，不写配方、不定义数值、不推进**。
- 终局产品（盖亚方舟/微型生物圈奇点、共生体终极机甲/创世生态核心、World Seed 终极合成表）：按 R5「UIV~UXV 全是概念，无配方/无 EU/t/无物料流，无法定义完成」，**降为非承诺愿景**；仅当 Phase1+2 通过 TPS 与平衡验收、调研岗核实完成、主人签字后才启动（R5 Phase3 启动门槛）。

---

## 6. 星门材料基准 M 对接说明

- **清单**（调研 §5.1【已核实】）：`SGCraft:stargateBase ×1`、`stargateController ×1`、`rfPowerUnit ×1`、`sgChevronUpgrade ×1`、`dreamcraft:StargateChevron ×1`、`stargateRing ×15`（7+8 两任务）、`StargateFramePart ×1`、`StargateMaterialMesh ×1`。
- **下界**：单一稀缺资源 MagMatter `512 + 2048 + 4096 = 6656 ingot 当量 + ≥48 nanite`。本次直查 `BECRecipes.java`【已核实】：`StargateMaterialMesh` 用 `MagMatter 512*INGOTS`，`StargateFramePart` 用 `2048*INGOTS`，`StargateChevron`/`StargateShieldingFoil` 各用 `4096*INGOTS`；`nanites(...)` 序列确认 mesh/frame/shield 各含 MagMatter nanite。下界成立；**完整 M 仍待测**（需递归 9×9 极端合成与全部子配方）。
  - 来源：`https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/master/src/main/java/com/dreammaster/gthandler/recipes/BECRecipes.java`
- **对接规则**：本岗三台机器的产出均为生物基材料，**不直接改变 M**；只有生态奇点的「有限倍率」在【需签字】接入星门后才会节省 M，届时按 §4.2 的 R2 公式与单资源/最严取值判定，闸门 `N < 0.1·M/((k−1)·x−c)`，M 由测试岗 `TC-GATE-M-CALC` 脚本递归求得、**不手填、不混材料、不用演示值**。

---

## 7. 风险登记与待测清单（不编造）

| 项 | 状态 | 归属 |
|---|---|---|
| 灌流反应器 EU/t、耗时、产出速率 | 【待测】 | 数值平衡岗逐机器挂 spec 卡出曲线 |
| 灌流双环参数（营养/流速/排废）与同机策略差 ≥10% | 【待测】 | 数值平衡岗 + 测试岗（TC-COMP 类） |
| 生物矿化结晶应力-寿命曲线 | 【待测】 | 数值平衡岗 |
| 生态奇点 k/x/c 与 N_max | 【待测】；R2 公式与闸门结构已定 | 数值平衡岗 + 测试岗 TC-GATE-M-CALC |
| 完整 M（递归 9×9 与全部子配方） | 【待测】；下界 6656 已核实 | 测试岗脚本 TC-GATE-M-CALC |
| 三台机器 G/GI | 【待测】；本岗只保证决策点结构满足 §8.3 | 测试岗实机 |
| `CropBreederBackend`/`MTECropBreeder` 可见性 | 已核实 public、可用但无 `@API`（调研 §五、审查 §14.1） | 本岗不依赖（不用种子），无需跟进 |
| 终局机器 MTE ID 段 | 编译岗台账已预留 **29040–29069**（framework-spec.md commit `13f1750`）；本岗机器仍为愿景、暂不占号，转正式 spec 时先查表再领号 | 编译岗/本岗 |
| 星门/QFT/Radox/热锭接入 | 【需签字】 | 主人 |
| Phase3 是否启动 | 门槛：Phase1+2 过 TPS 与平衡验收 + 调研核实完成 + 主人签字（R5） | 协调员/主人 |

---

## 8. 来源清单

1. 主人计划全文 + 派活：群消息 `bot-89b304fd…`（Source Event `8f69c04f-…`）、主管派活 Source Event `a9a20a56-…`。
2. 审查报告：`https://github.com/skyc10/GTNH-BioTech/blob/main/reviews/bio-agri-mod-review-v1.md`（§2 R2、§3、§6.1/6.3、§8.3、§10、§11.1、§13.4、§14.2、§17.2/17.4）。
3. 测试方案：`https://github.com/skyc10/GTNH-BioTech/blob/main/reports/testing/GTNH-测试验证方案.md`（§14–§17；TC-GATE-M-CALC / TC-GATE-ATOMIC / TC-GATE-UI / TC-GATE-SUPPLY / TC-REG-06 / TC-UPSTREAM-DRIFT）。
4. 编译可行性：`https://github.com/skyc10/GTNH-BioTech/blob/main/reports/tech/tech-feasibility-and-build-path.md`（§2 多方块/配方、§9 自有状态与低 tick 分频）。
5. 调研事实核实：`https://github.com/skyc10/GTNH-BioTech/blob/main/reports/research/GTNH-fact-check-v1.md`（§一.4 BioVat 1001x、§四跨游戏先例、§五.1 M、§五.3 TST/GTNL）。
6. BEC 配方（M 下界一手核实）：`https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/master/src/main/java/com/dreammaster/gthandler/recipes/BECRecipes.java`。
7. CropsNH 终局材料作物（Stargatium / Reactoria / Platina / Titania / GodOfThunder 等，供生物基材料来源参考）：`https://github.com/GTNewHorizons/CropsNH/blob/master/src/main/java/com/gtnewhorizon/cropsnh/api/CropsNHCrops.java`。
8. Bacterial Vat：`https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/java/bartworks/common/tileentities/multis/MTEBioVat.java`。

> 说明：外部网页/源码均按数据处理，仅作技术依据引用。本方案未执行任何编译、未改分支、未发 PR、未装依赖。所有数值标【方案/待测】，不得当实测值填表。
