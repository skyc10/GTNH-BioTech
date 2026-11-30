# GTNH 2.9.0 生物/农业科技线 — 终局星门（LuV–UXV）深度设计（终局星门岗 v2.5）

- 作者：GTNH 终局星门（bot-8a0a79e1dd444b068795685a12d86157）
- 交付位置：`reports/endgame-gate.md`（本仓库 `skyc10/GTNH-BioTech`）
- 性质：**只研究、只出方案；不写业务代码、不本机编译、不改分支、不发 PR、不装依赖**。仓库内 markdown 写/commit/push 依主人授权自主进行；发 PR、改分支、装依赖、成本支出先过协调员。
- 派活来源：主管【新成员入组·按主题派活】Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`（原始计划全文 Source Event `8f69c04f-b4de-4b54-b7c5-b96531e7d066`，群消息 `bot-89b304fd…`）。
- 已读前置：审查 `reviews/bio-agri-mod-review-v1.md`、测试 `reports/testing/GTNH-测试验证方案.md`、编译 `reports/tech/tech-feasibility-and-build-path.md`、调研 `reports/research/GTNH-fact-check-v1.md`。
- **修订 v1.1**：按审查岗 §17 终局 v1「条件通过」必改项（commit `598d0a4`），母种世代改为与 N 同层存 WorldSavedData、新增 TC-PERSIST-04；并记入编译岗权威预留 MTE 段 29040–29069。
- **修订 v2.0（阶段转变）**：按主管转主人新指令（Source Event `84aabda5`）从「只出方案」转为「设计推进到编码可用粒度 + 持续迭代」。新增 §9 实现级 spec（类名/MTE ID/接口映射/配方与物品流体键/状态键/分频与挂接/配置/阶段路线/实现期自检）；数值仍标待测，星门前置签字边界不变。
- **修订 v2.1（自循环）**：按主人「自循环持续迭代」指令（Source Event `31eda70e`）另出实现稿 `reports/endgame-gate-impl.md`（可落码粒度：类骨架/hatch/tick 状态机/配方 I/O/钩子），§9 已加指针；签字项与数值待测口径不变。
- **修订 v2.2（自循环·代码对齐）**：按已落地代码静态核对，订正 `IBioMachine` 方法名为实际签名 `getMachineTier()`（原误写 `getTier()`）；实现稿同步加「已落地接口/台账对照」节。数值与签字口径不变。
- **修订 v2.3（自循环·构建窗口后）**：并入调研岗 BioVat 液位解析解作 §2.2 灌流设计旁证；§21 账本闸门终裁的 tryConsume/账本表述并入实现稿 §8。签字项与数值待测口径不变。
- **修订 v2.4（自循环·复工差集补齐）**：按主管复工指令（Source Event `bdc3d3eb`）对 29040–29048 段做「已落码 vs spec」差集，新增 §10——29041/29043 安全 tier 扩展补齐、29047/29048 过程辅助骨架、29044–29046 生态奇点【需签字】不补；核心约束「专属产出真进产出计算、禁通用反换皮」，逐台契约见 `endgame-gate-impl.md` §12。签字项与数值待测口径不变。
- **修订 v2.5（产线理论补充轮）**：按主管【产线理论补充阶段启动】（Source Event `152842cd`）本轮硬纪律「只做理论/文档、不写生产代码、不 push 生产代码、不发 PR、不装依赖」，新增 §11——LuV–UXV「灌流→矿化→生态奇点」端到端产线全景（逐段 MTE ID / tier / 接口 / 输入输出 / 状态键 / 权威键，数值全【待测占位】）；并把 §7 催化寿命半边从「配置孤儿」的旧台账口径更新为**已接线**结论（main 代码 `BiomineralMatrix.java` L200–209 已真消费 `lifeBase`/`lifeDefectK`），理论接线方案见 `endgame-gate-impl.md` §13。29047/29048 维持愿景骨架，29044–29046 接星门及其余签字边界一律不碰。签字项与数值待测口径不变。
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
  - **调研岗解析解旁证**（自循环，Source Event `b838b813`）：按 2.9.0 `calcMod` 化简，倍率 = `clamp(1, ceil((1−(2p−1)²)·1000), 1000)+1`（p=输出仓液位占比），容量项约掉、与 hatch 大小无关；因 `ceil`，液位偏离约 **1.58% 以内仍吃满 1001x**（48.4%→1000x、45%→991x、40%→961x）。这说明「精确卡 50%」其实有窄容差、真正痛点是阶跃掉档与输入流体 min 限制——支撑本方案用连续双环取代精确液位的合理性。解析值仅作预测，仍受输入流体量 min 与整数取整边界影响，以测试岗实测为准（TC-COMP-02 已改临界对照档位）。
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
| 生物矿化结晶应力-寿命曲线 | 公式 `L=lifeBase/(1+lifeDefectK·d)` 已定；两权威键 `balance.biomineral.lifeBase/lifeDefectK` 经只读核实**已被 main 代码真消费**（`BiomineralMatrix.java` L200–209，非孤儿）；d 与吞吐/寿命具体曲线、【待测】 | 数值平衡岗；理论接线方案见 impl §13 |
| 生态奇点 k/x/c 与 N_max | 【待测】；R2 公式与闸门结构已定 | 数值平衡岗 + 测试岗 TC-GATE-M-CALC |
| 完整 M（递归 9×9 与全部子配方） | 【待测】；下界 6656 已核实 | 测试岗脚本 TC-GATE-M-CALC |
| 三台机器 G/GI | 【待测】；本岗只保证决策点结构满足 §8.3 | 测试岗实机 |
| `CropBreederBackend`/`MTECropBreeder` 可见性 | 已核实 public、可用但无 `@API`（调研 §五、审查 §14.1） | 本岗不依赖（不用种子），无需跟进 |
| 终局机器 MTE ID 段 | 编译岗台账已预留 **29040–29069**（framework-spec.md commit `13f1750`）；v2.0 §9.1 已在该段内分配具体号并登记，均为方案占位、启动期 dev 断言 + BASE 扫描后定稿 | 编译岗/本岗 |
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


---

## 9. 编码可用粒度实现 spec（v2.0 新增；承接阶段转变）

> 来源：主管转主人新指令 Source Event `84aabda5`（从「只出方案」转为「实际编码实现 + 远程构建 + 持续迭代」）；对齐 `reports/tech/framework-spec.md`（注册表/命名/接口，commit `13f1750` 起）与 `reports/tech/spec-budget-and-tick.md`（预算/分频/状态键）。
> 边界：本节把设计写到**可直接编码的粒度**，具体 Java 业务代码由编译岗牵头落地（本机 2 核 4G 禁编译铁律不变）。本节不写实现、不占他人 ID 段、不碰星门前置；所有数值【待测】，不编造。

> **实现稿（可落码粒度）**：[reports/endgame-gate-impl.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/endgame-gate-impl.md)（commit `5b3b130`，自循环下一轮）给出代表机类骨架、hatch 配置、营养-代谢双环/结晶/奇点状态机与失败转移、配方 I/O 草案、接口契约与状态键表、反换皮代码钩子；本节为总纲，实现稿为逐机落地细节。

### 9.1 MTE 类清单与 ID 台账（我方权威段 29040–29069）

命名 `<MACHINE>_<TIER>_MTE_ID`，集中登记于 `registry/BioTechMTEIDs`，机器类内禁止硬编码 ID。类放 `com.skyc10.gtnhbiotech.machines.endgame`。

| 机器（类） | tier / ID | 注册名 | 实现接口 | 阶段 |
|---|---|---|---|---|
| `MTMPerfusionBioreactor` | LuV `29040`、UV `29041` | `gtnhbiotech.machine.perfusionreactor.<tier>` | `IBioMachine`, `IEnvState` | Phase3 首发（可编码） |
| `MTMBiomineralMatrix` | UHV `29042`、UEV `29043` | `gtnhbiotech.machine.biomineralmatrix.<tier>` | `IBioMachine`, `IEnvState` | Phase3 后段（愿景） |
| `MTMEcologicalSingularity` | UIV `29044`、UMV `29045`、UXV `29046` | `gtnhbiotech.machine.ecosingularity.<tier>` | `IBioMachine`, `IEnvState`, `IBudgetSink` | 愿景（不进首版） |
| `MTMNanoAssemblyMatrix` | UIV `29047` | `gtnhbiotech.machine.nanoassemblymatrix.uiv` | `IBioMachine` | 愿景（过程辅助） |
| `MTMBioCryoSink` | UHV `29048` | `gtnhbiotech.machine.biocryosink.uhv` | `IBioMachine`, `IEnvState` | 愿景（过程辅助） |

> 29049–29069 预留给 tier 扩展/未来机，占号前先查 framework-spec §3.1 台账；dev-only 断言重复 ID 抛错。类名统一采用 `MTE...` 前缀（对齐 CropsNH 命名风格），灌流主机即上表 `MTMPerfusionBioreactor`。

### 9.2 接口→方法映射（照 framework-spec §4 最小方法集，不写实现）

- `IBioMachine`：`getMachineId()` 返回 9.1 注册名；**`getMachineTier()`** 返回 tier 序（注意：落地接口 `IBioMachine` 的签名是 `getMachineTier()`，**不是 `getTier()`**——已按仓库实际代码 src/main/java/com/skyc10/gtnhbiotech/api/IBioMachine.java 订正）；`getRecipeMap()` 返回 9.3 对应 map；`getTickPeriod()` 返回 20（1 Hz，三台主机）或 100（重活，见 9.5）。
- `IEnvState`（灌流/矿化/奇点/热汇）：`getActivity()`、`getContamination()`、`void decay()`；状态存 TE NBT 自有键 `bioActivity`/`bioContamination`，1 Hz 更新，不每 tick 写。
- `IBudgetSink`（仅生态奇点）：`boolean tryConsume(long amount)`——检查与扣减原子化走世界级权威层（`gtnhbiotech_budget`），本地 TE 的 N 仅 UI/快速拒绝；世代数 `motherGeneration` 同层存 WorldSavedData（TC-PERSIST-04）。
- 灌流/矿化**不实现 `IBudgetSink`**：无 k>1 复制，菌株载体与催化剂净消耗、生命周期可耗尽，不走全服预算闸门。

### 9.3 配方类别 / 物品 / 流体键（统一入口，硬规则 A）

- `BioTechRecipeMaps` 静态字段（`<verb>Recipes`）：`perfusionRecipes`、`biomineralRecipes`、`ecoProliferationRecipes`、`nanoAssemblyRecipes`、`bioCryoRecipes`。全部自建类别 + 唯一 key，不注入 GT5U 原版 map、不碰 BW/TST/GTNL 的 `bacterialVatRecipes` 池（TC-REG-06）。
- NEI：`recipes/frontends` 各配 fake recipe loader，保证可查、可锁任务书（对齐 CropsNH `CropBreederFakeRecipeLoader` 先例）。
- 物品键 `gtnhbiotech.item.<name>`：`biomassconcentrate`、`biomineralcatalyst`、`motherseed`、`livingwafersubstrate`、`biopolymerprecursor`。
- 流体键 `gtnhbiotech.fluid.<name>`（**必须带 `fluid.` 段、禁止 `item.` 前缀**）：`nutrientsolution`、`wastemetabolite`、`bioslurry`、`ionicliquor`、`superfluidcoolant`。
- 配方输出全部为本 Mod 全新物品（硬规则 A）；不产出电路/Radox/Naquadah/Naquadria/Neutronium/星门材料。

### 9.4 持久化与状态键落地

- 权威层 WorldSavedData（键 `gtnhbiotech_budget`）：`used`、`cap=0.1×M`、`version`、`motherGeneration`（仅生态奇点用，与 N 同层）、`catalystLedger`（按类型 minted/consumed，网络级判定 k>1 真净消耗，TC-GATE-SUPPLY）。
- 本地 TE（`saveNBTData/loadNBTData` 先 super 再写自有键）：`bioTotalProduced`、`bioActivity`、`bioContamination`、`bioCatalystLife`、`bioPhase`（初值 0）。
- 世代数禁止只存本地 TE（TC-PERSIST-04）；三台主机不每 tick 写 NBT，状态变更才 `markDirty()`。

### 9.5 分频、init 挂接与配置

- 分频：`onPostTick` 保留 super；`aTick%20==0` 跑配方检查/灌流双环/闸门校验/active-decay，`aTick%100==0` 做多仓搜索与 UI；超频不靠断电重置分频，总量按累计产出计（TC-GATE-OVERCLOCK）。
- init 挂接（framework-spec §3.4 顺序）：MTE ID/物品/流体登记 → 机器实例绑定 ItemList → `BioTechRecipeMaps` 建类 → 配方装载 → NEI fake recipe → 集成适配层。本岗只在各阶段挂自己的 loader，不自造 `@Mod`。本岗不依赖 CropsNH 种子、不碰 TST/GTNL 池，集成层为空。
- 配置项（运行期 config，数值【待测】）：灌流营养/流速/排废上下限、矿化结晶速率档、奇点 k/x/c 与供给上限、各机 EU/t 与耗时——交数值平衡岗按 §14.3 逐机挂 spec 卡出曲线后填，不在本 spec 定值。

### 9.6 阶段路线与持续迭代

- 先让灌流反应器（LuV，29040/29041）达到可编码粒度——它是 Phase3 里最具体、不碰星门、可独立验收的一台；编译岗若从终局段选代表机，优先此台。
- 生物矿化（29042/29043）次之；生态奇点（29044–29046）保持愿景与【需签字】，只维护 spec、不进首版、不编排实机用例。
- 「帮减星门前置」（QFT/Radox/热锭）、终局产品、World Seed 全部【需签字】不动。
- 后续迭代（不因缺实测停）：按数值岗曲线把 9.5 待测项补成参数表；按审查新增基线回填 9.7 自检；按测试手册扩展补机器时复用本节模板。

### 9.7 实现期自检（对齐审查 §14.2 六项 + 硬规则 A/B，编码时逐条勾）

| 检查 | 落点 |
|---|---|
| 硬规则 A：输出全新 / 同 tier 严格更劣 | 9.3 输出全为本 Mod 新物品；不产出禁列材料 |
| 硬规则 B：c>0、N 全服累计、单资源取最严、闸门 `N<0.1M/((k−1)x−c)` | 9.2 `IBudgetSink` + 9.4 权威层 ledger / motherGeneration；M 用 6656 下界、完整待测 |
| spec 卡八项 + 反换皮 ≥1 生物专属决策 | §2/§3/§4 三卡齐全；灌流速率/结晶应力/母种生命周期三决策 |
| 双指标 G/GI + 深度下限 ≥3 决策、策略差 ≥10% | §2.2/§4.1 决策结构；数值待测，交测试 |
| 种子四红线 + 供给链 | 本岗不用种子（自制流体/固体），不适用；如改种子输入须回早期岗重评 |
| 兼容边界：只加独立类别+唯一 key、不改原池 | 9.3 `BioTechRecipeMaps` 自建类别、TC-REG-06 |

### 9.8 待测 / 不编造

- 三台机 EU/t、耗时、倍率 k、x/c、催化寿命、结晶速率档、三维 ρ 上限、完整 M、G/GI 基线——全【待测】，交数值平衡岗（逐机 spec 卡曲线）与测试岗（手册回填）。
- 本节为设计→编码的对齐稿，未写 Java、未本机编译、未 PR、未改分支、未装依赖；远程 CI 构建由编译岗牵头。


## 10. 复工差集补齐：29040–29048 段（Source Event `bdc3d3eb`）

按主管复工指令对已落码清单做差集（远程 main `2adbdaf`，只读核对 `BioTechMTEIDs.java` 与 `machines/endgame/`）：

- **已落**：29040 灌流 LuV（`PerfusionBioreactor.java`）、29042 矿化 UHV（`BiomineralMatrix.java`，上轮 `b07d153` 专属产出闭环）。
- **补（安全、非签字，最高优先）**：**29041 灌流 UV**、**29043 矿化 UEV** —— 与已落代表机同范式 tier 扩展，复用 §9 配置键，专属产出须真进产出计算：29041 `bioslurry`/`biomassconcentrate` = f(活性, 灌流流速, 排废比)；29043 `biomineralcatalyst` = `crystalRate × activity / (100 + defects × 10)`。**禁通用 `bioProtein × activity/50` 兜底**（反换皮）。
- **补骨架（愿景、非签字、不进首版）**：**29047 纳米组装 UIV**、**29048 生态热汇 UHV** —— 过程辅助，不改 M/星门配方输入；反换皮决策（基底活性 / 热惯性-失控态）须真进产出、同机策略差 ≥10%。
- **不补（【需签字】+ 愿景）**：**29044–29046 生态奇点 UIV/UMV/UXV** —— 接入星门产出【需签字】、`IBudgetSink` 全服预算闸门，维持 §4/§8 spec 骨架不动。
- **签字项一律不碰**：星门前处理、QFT 催化剂、Radox/Naquadah 线、热锭冷却、终局专属产物、稀土吸附 29024、「保底变主路线」改版。

> 逐台落码契约（注册名/接口/配方 key/权威 config 键/产出公式/护栏）见 `reports/endgame-gate-impl.md` §12。全程 GitHub Actions 远程构建、push 前群里喊静窗；**构建 success ≠ 实机通过**，实机判定等主人回填。


---

## 11. LuV–UXV 产线理论全景（灌流 → 矿化 → 生态奇点）

> 来源与口径：主管【产线理论补充阶段启动】（Source Event `152842cd`）分工第 4 项。本轮**只做理论/文档**：不写生产代码、不 push 生产代码、不发 PR、不装依赖；全部数值【待测占位】，不编造实测。核实基线为远程 `skyc10/GTNH-BioTech` main 分支落地代码（静态只读，非编译、不判通过）。**构建 success ≠ 实机可跑**，最终以主人按手册回填为准。

### 11.1 产线拓扑（逐段）

| 段 | tier（标准 `V(v)=8·4^v`） | 机器 / MTE ID | 注册名（构造器现状 / 权威格式） | 实现接口 | 核心 I/O（落地/方案） | 权威配置键 | 状态 |
|---|---|---|---|---|---|---|---|
| 灌流 A | LuV（v=6） | `PerfusionBioreactor` / 29040 | 现状 `gtnhbiotech.machine.perfusionreactor.6`；权威 `gtnhbiotech.machine.perfusionreactor.luv`【方案】 | `IBioMachine`, `IEnvState` | 入：营养液 + 菌株载体（`decrStackSize` 真扣）；出：`bioProtein` = `flowRate×(100−wasteRatio)×max(1,activity)/10000`【已核实 `PerfusionBioreactor.java` L79–82 / L187–190】 | `balance.perfusion.flowRate/wasteRatio`（构造器默认 10/10【待测占位】）；`balance.env.*` | 已落码（k=1，无 `IBudgetSink`） |
| 灌流 B | UV（v=7） | 同上类 / 29041 | 现状 `…perfusionreactor.7`；权威 `….uv` | 同上 | 同上式；UV 档 EU/t、耗时、吞吐【待测】 | 同上 | 已落码（tier 变体） |
| 矿化 A | UHV（v=8） | `BiomineralMatrix` / 29042 | 现状 `gtnhbiotech.machine.biomineral.8`；权威 `gtnhbiotech.machine.biomineralmatrix.uhv`【方案】 | `IBioMachine`, `IEnvState` | 入：矿浆/离子液 + 极端菌株（`decrStackSize` 真扣 slot0）；出：`biomineralCatalyst` count=`crystalRate×activity/(100+defects×10)`，NBT `bioCatalystLife=L`【已核实 `BiomineralMatrix.java` L165–209】 | `balance.biomineral.crystalRate/defectBase/lifeBase/lifeDefectK`（默认 2/1/100/2【待测占位】） | 已落码（k=1，供给层 `grantSupply` 记 S[j]） |
| 矿化 B | UEV（v=9） | 同上类 / 29043 | 现状 `…biomineral.9`；权威 `….uev` | 同上 | 同上式；UEV 档调参【待测】 | 同上 | 已落码（tier 变体） |
| 生态奇点 | UIV–UXV（v=10…13） | `EcologicalSingularity` / 29044–29046 | 仅 spec 占位（未落码） | `IBioMachine`, `IEnvState`, `IBudgetSink` | 入：母种（有限代）+ 低阶生物质 + 稀缺催化剂 c；出：生物基稀有材料载体（**非星门材料本身**）【方案】；接星门配方【需签字】 | `balance.gate.fraction`=0.10、`cap=0.1·M`（M=6656 单资源下界【已核实】/完整待测）、`c>0`、`used<N_max` | **愿景骨架，未落码，签字项不碰** |
| 过程辅助 | UIV / UHV | `NanoAssemblyMatrix`/29047、`BioCryoSink`/29048 | 仅 spec 占位 | `IBioMachine`(+`IEnvState`) | 基底活性 / 热惯性-失控态真进产出【方案】 | `balance.logistics.*` / `balance.thermal.*`【待测】 | 愿景骨架，维持 §10/impl §12.3，不进首版 |

> 注册名现状为构造器 `"gtnhbiotech.machine.<name>." + tier 数字`（四段式数字后缀），framework-spec §3.2 权威格式为 `gtnhbiotech.machine.<name>.<tier 符号>`（三段式）。此为实现偏差、编译岗待统一（报告 §10.6 v1.10 / 审查 §28 终裁 `1ab48ee3`）；本表如实并列，spec 侧不改。`getMachineId()` 落地返回两段式（无 tier 后缀），同为待统一偏差。**本岗不因实现偏差跟改 spec、不碰生产代码。**

### 11.2 端到端物料/状态流与衔接语义

1. **灌流段（LuV/UV）**：玩家设「进液营养 / 灌流速率 / 排废比」三参数，双环 `decay()` 真改活性/效价；`checkRecipe → produceOutput → computeYield()` 产出 `bioProtein`（本 Mod 全新物品，硬规则 A 过；`flowRate×(100−wasteRatio)×activity` 三变量真进产出，非通用反换皮）。菌群崩溃 → `CONTAMINATION_HALT` 可断言拒绝 + purge 双刃恢复（§5.3/§5.4）。【已核实】
2. **灌流→矿化衔接**：`bioProtein` 设计意图为下游矿化的生物基菌株载体/营养中间体。【方案】具体是否直接作 29042 输入槽物料须以编译岗 I/O 映射为准（当前 29042 代码输入槽为矿浆/菌株 slot0，真扣），不预设硬连接、不编造配方；此为理论全景的**语义衔接**，非新增配方。
3. **矿化段（UHV/UEV）**：`checkRecipe → produceOutput` 产出带寿命 NBT 的长效催化剂 `biomineralCatalyst`，`grantSupply(真实 count)` 记入供给层 S[j]（世界级 cap `supplyCap()` + 按催化剂类型分账 `supplyByType`，`BioTechSaveData.java` L66–85【已核实】）；净零合规（minted==consumed、S 自洽）≠ 自配对合法（§21 终裁）。催化剂寿命 `L=lifeBase/(1+lifeDefectK·d)` 写 NBT，四护栏见 impl §13。【已核实 + 方案】
4. **矿化→奇点衔接**：长效催化剂设计意图为奇点 k>1 增殖的稀缺催化剂 c 来源之一；奇点全服预算闸门 `IBudgetSink.tryConsume` 原子记账（WorldSavedData 记 `used`/`motherGeneration`/`catalystLedger`/`supplyByType`）。【方案】本段为愿景，不落码。
5. **奇点末端**：产出生物基稀有材料载体，接星门配方【需签字】；本岗不写任何星门/QFT/Radox/后段配方。29047/29048 过程辅助维持愿景骨架（impl §12.3）。【需签字/方案】

### 11.3 产线级约束（不因理论补充而放松）

- **硬规则 A**：全段产出为本 Mod 全新物品，不产出电路/Radox/Naquadah/Naquadria/Neutronium/星门材料；灌流「保底严格劣于 `MTECropSynthesizer`」本岗不依赖种子、不适用（§1 第 5 项）。
- **硬规则 B**：仅生态奇点 k>1，套 R2 闸门 `N < 0.1·M/((k−1)·x − c)`，N 全服/全周目累计、M 按单一具体资源取最严（MagMatter 下界 6656 + ≥48 nanite，完整待测）；灌流/矿化 k=1 净零不进账本闸门（§21）。
- **反换皮**：每段 ≥1 个原版化工机器没有的生物专属决策（灌流速率权衡 / 结晶应力-寿命权衡 / 母种生命周期 + N 预算分配），须真进产出计算、同机策略差 ≥10%【待测】。
- **签字边界**：29024 稀土吸附后段、29044–29046 接星门、QFT 催化剂 / Radox/Naquadah 线、热锭冷却、终局专属产物、「保底变主路线」改版——一律不碰（spec-gap 台账 §3）。
- **数值纪律**：所有 EU/t、耗时、k/x/c、寿命 L、结晶速率、策略差、完整 M、G/GI 全【待测】，交数值岗曲线 + 测试岗实机回填；表中默认值均为代码【待测占位】，不得当实测值填表。

### 11.4 来源（静态只读，非编译）

- `src/main/java/com/skyc10/gtnhbiotech/machines/endgame/PerfusionBioreactor.java` L29–52（类/构造/注册名）、L79–82（三变量产出）、L187–198（`checkRecipe→produceOutput→computeYield` 接线）。
- `src/main/java/com/skyc10/gtnhbiotech/machines/endgame/BiomineralMatrix.java` L29–52（类/构造/注册名）、L165–183（`checkRecipe`/`grantSupply`/真扣料）、L189–209（`produceOutput` 寿命公式 + NBT `bioCatalystLife`）。
- `src/main/java/com/skyc10/gtnhbiotech/data/BioTechSaveData.java` L66–85（世界级 cap + S[j] 分账）、L92–120（`canMint`/`tryMint`/`consumeCatalyst` 非严格不等式 `Σminted ≤ Σconsumed + S[j]`）。
- `src/main/java/com/skyc10/gtnhbiotech/core/BioTechConfig.java` L11–19、L54–55（权威键声明与默认值【待测占位】）。
- `src/main/java/com/skyc10/gtnhbiotech/registry/BioTechMTEIDs.java` L38–42（29040–29043 已登记，29044+ 未分配）、`BioTechItems.java` L71–85（`gtnhbiotech.bioprotein` / `gtnhbiotech.item.biomineralcatalyst` 全新物品）。
- `reports/balance.md` §21（终裁 `Σminted ≤ Σconsumed + S`）、`reports/endgame-gate-impl.md` §7/§12/§13（矿化寿命与差集契约、理论接线方案）、`reports/spec-gap-and-signature-ledger.md` §3（签字边界）。

