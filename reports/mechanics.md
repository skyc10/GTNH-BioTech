# GTNH 2.9.0 生物/农业科技线 — 四大跨游戏机制落地设计（机制策划 v1）

- **作者**：GTNH 机制策划
- **日期**：2026-11-29
- **来源**：主管派活（Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`）；主人《GTNH 2.9.0 生物/农业全流程科技线（ULV→UXV）调研与规划报告》经主管转发；审查岗 `reviews/bio-agri-mod-review-v1.md`（commit `e5ccfe8a` 含 §8/§13/§14）；调研岗 `reports/research/GTNH-fact-check-v1.md`（commit `e864ffa`）；测试岗 `reports/testing/GTNH-测试验证方案.md`（commit `5d64428`，§15）；编译岗 `reports/tech/framework-spec.md`、`reports/tech/spec-budget-and-tick.md`。
- **性质**：只做机制/机器玩法设计，**不实现、不本机编译、不 PR、不改分支、不装依赖**。所有具体数值标「待测」交测试岗实测，本稿不编造实测值。
- **交付路径**：`reports/mechanics.md`（本文件）。

---

## 0. 继承基线（不另改口径）

| 基线 | 内容 | 来源 |
|---|---|---|
| 硬规则 A | 新产物必须是**全新物品/流体**（框架规范用 `gtnhbiotech.` 前缀）；产出已有物品须同 tier 严格劣于原版且前置原版专属材料。原版 `MTECropSynthesizer` 属付费+tier 门控既有机制，我方保底/新产物不得与之重叠。 | 审查 §1/R1、§13.3、§14.2；框架 spec §3.2/§3.3 |
| 硬规则 B | 倍率须**净消耗**催化剂（`c>0`）；N = **全服/全周目累计**，闸门 `N < 0.1·M / ((k−1)·x − c)`；M 按**单一具体资源**取值（MagMatter 下界 6656 ingot 当量 + ≥48 nanite，完整值待测）；禁止直接复制星门材料，须单独批准的配方分支。 | 审查 §2/R2、§13.4、§14.2；调研 §5.1；spec-budget-and-tick §1–§3 |
| G / GI 双指标 | `G = S + W/30 + R`（≤10 流畅、10–25 可接受、>25 必改）；`GI = 0.30·步骤比 + 0.30·等待比 + 0.25·重复度比 + 0.15·在线干预比`（≤0.6 且步骤/等待/重复至少两项降 ≥30%）。两者**同时过**。 | 审查 §6.2/§8.1–8.2；测试 §6/§9 |
| 深度下限 | ≥3 个关键决策点，**至少一个生物专属**；同机不同策略产出/能耗差 ≥10%（「策略差」指同一机器内，不是机器之间）。 | 审查 §8.3；测试 §4 |
| 反换皮检验 | **把生物名词替换成化工名词，若玩法完全等价即为换皮**；必须存在至少一个原版化工机器没有的玩家决策（维护/权衡/背压/性状利用）。 | 审查 §4/R4、§6.1、§14.2；调研 §四 |
| 状态存储 / tick | 状态存多方块自有 NBT，`onPostTick` 1 Hz 重活、`aTick%100==0` 0.2 Hz 更重活；仅状态变更写 NBT + `markDirty()`，**不每 tick 写**。 | spec-budget-and-tick §4；编译 `IEnvState`/`IBudgetSink` 接口意图 |
| 注册 / 配方 | MTE ID 大预留段 `29000–29999`，**机制岗权威子段 `29070–29099`**（编译岗 commit `13f1750` 台账：early 29000–29019 / mid 29020–29039 / endgame 29040–29069 / 机制 29070–29099 / 机动 29100–29999）；命名 `<MACHINE>_<TIER>_MTE_ID`；机器名 `gtnhbiotech.machine.<name>.<tier>`；**物品 `gtnhbiotech.item.<name>`、流体 `gtnhbiotech.fluid.<name>`（禁 `item.` 前缀、禁省略 `fluid.` 段）**；配方只进 `BioTechRecipeMaps` 自建类别 + 唯一 key，不注入 GT5U 原版 map、不静默覆盖 TST/GTNL。 | 框架 spec §3.1–3.4（commit `13f1750`、§3.2 `afff269`/`f0dfd3b`）；审查 §14.2 第 6 条、§18·补4 |

---

## 1. 设计方法：反换皮检验的落地口径

五台机器（四个机制）每一台都按以下三步自判，结果写进各自 §「反换皮检验」：

1. **替换测试**：把机名、状态名、产物名里的生物词换成化工词（活性→效率、杂菌→杂质、酶→催化剂、温度→反应温度、腐败→报废），若玩法（输入→操作→输出→失败态）完全等价，则判换皮，打回重做。
2. **生物专属决策锚点**：每台必须至少有一个决策是「原版化工机器没有的」——本稿四个机制分别锚在 **purge 会同时杀掉好状态**、**酶不可向上 bootstrap 且会变性**、**热惯性的预判性与活体死亡带**、**缓冲物会腐败**（§2–§5）。
3. **深度下限**：每台列出 ≥3 个决策点，标出生物专属项，策略差 ≥10% 由测试岗挂 spec 卡实测（本稿标待测）。

> 关键判断（来自审查 R4 与调研 §四）：计划原文里「酶自增殖闭环」和「作物产一切」两个先例都是**负面**参照——DSP 的增产剂因「消耗+衰减」才平衡，Magical Crops 因「无限产出」而毁经济。本稿五台机器一律**净消耗催化剂、产出全新生物基材料、不碰星门材料**。

---

## 2. 机制一：Gleba 活性闭环 → 活性发酵塔（Active Fermentation Tower）

**定位**：把「活性度/杂菌率」从「一个会涨的数乘产出」升级为**有代价的活体权衡**。tier HV 起步、引入 Phase1；属基础设施型多方块。

- **注册名**：`gtnhbiotech.machine.fermentationtower.<tier>`（机制子段内拟占 `29070`，最终由编译岗台账登记 + dev 断言/BASE 启动扫描确认）。
- **输入 → 输出**（均为全新物品/流体，符合硬规则 A）：
  - 输入：营养基质 `gtnhbiotech.item.substrate`、清洁培养基 `gtnhbiotech.item.cleanmedium`、冷却水 `gtnhbiotech.fluid.coolant`、催化剂载体 `gtnhbiotech.item.carrier`。
  - 主产出：`gtnhbiotech.fluid.ferment.live`（活性发酵液，全新流体，生物基）。
  - 污染副产：`gtnhbiotech.fluid.sludge.spoiled`（腐败淤渣，全新流体，送 §6 生态网）；**不产出金属/稀有材料/星门材料**。
- **EU/t 与耗时**：EU/t 处于同 tier 常规带；数值待测。吞吐 ≤ 同 tier 原版 2×（spec 卡闸门）。
- **tick 频率 / 并行度**：`onPostTick` 1 Hz 做配方检查、活性/杂菌衰减、闸门校验；0.2 Hz 做 UI 刷新与跨机协调；并行槽位待测。
- **状态存储**：多方块自有 NBT，字段 `bioActivity`（活性 A，0–100）、`bioContamination`（杂菌 C，0–100）；对齐编译岗 `IEnvState` 意图，仅状态变更写盘，不每 tick 写。
- **倍率 / 生命周期**：发酵速度随 A 升、产出品质随 C 降（品质下降体现为产出量衰减 + 概率产出腐败淤渣而非发酵液）。A/C 演化规则（1 Hz）：
  - 运行时 A 向营养设定点漂移；C 增速 ∝ A × 运行周期数（**跑越快越脏**）。
  - **失败态**：`C ≥ 100` → 污染停机，停止产出、改出腐败淤渣，必须 purge 后重启（可读 HUD/红石输出）。

**玩家决策点（≥3，★=生物专属）**
1. ★ **purge 模式与时机**：轻 purge（消耗清洁培养基，C−30、A−10）vs 深 purge（灭菌+冷却水，C→0、A→0 并需重新接种，成本高+停机）。**purge 会同时杀掉 giving-speed 的好状态**——这是化工机器没有的决策。
2. **目标活性设定点**：跑高 A 求速度但 C 涨得快 vs 稳 A 求品质。
3. **营养/冷却水配比**：富营养加速 A 也加速 C；冷却水抑制 C 但降 A。

**反换皮检验**：替换生物名词后，「一台效率会随杂质累积而下降、需要周期性清洗的反应器」在化工里近似存在——但**清洗会把 giving-efficiency 的催化剂本身一起降级/失活**（A 回落），且产物会**变成另一种腐败物质**而非单纯减产。替换后玩法不等价 → **通过**（条件是 purge 的双刃效应与腐败产物必须真做出来，不能只做数值乘区）。

**G / GI 预期**：把 baseline 的「手动发酵+手动清洗」作对照；purge 阈值可配置 + 流体口供给，使 S/R 下降，避免每周期人工介入；`G`/`GI` 具体值待测。失败态若被忽略需人工处理 → 计入重复度，符合审查 §8.2 补丁。

**冲突点与规避**：①不与原版 Fermenter/BioVat 产出重叠（主产为新流体）；②若下游把新流体转成已有物品，须审查岗逐条判「同 tier 严格更劣」（待测）；③配方进自建类别 + 唯一 key，不碰 TST/GTNL BacterialVat 配方池；④多副流体口的 AE2/ME 容量风险按测试岗口径记为 TPS/存档膨胀/ME 容量（非「炸 AE2」），待测。

---

## 3. 机制二：戴森球增产剂 → 酶催化再生舱（Enzyme Catalytic Regenerator）

**定位**：纠正原计划写反的「自增殖」——DSP 增产剂是**消耗品且会衰减**。本机器把「增殖」落为**同阶从废料再生 + 严格净消耗**，绝不免费向上 bootstrap。tier HV 起步、引入 Phase1。

- **注册名**：`gtnhbiotech.machine.enzymeregen.<tier>`（机制子段内拟占 `29071`，最终由编译岗台账登记确认）。
- **输入 → 输出**（全新物品，符合硬规则 A）：
  - 输入：`gtnhbiotech.item.enzyme.spent.<tier>`（其他生物机器用尽的失活酶，作为「自身废料」）、`gtnhbiotech.item.biomass.refined`（稀缺生物质）、必要时 `gtnhbiotech.item.carrier`。
  - 输出：`gtnhbiotech.item.enzyme.active.<tier>`（有寿命上限的活性酶）。**只输出酶类新物品，绝不输出星门材料/金属**。
- **EU/t 与耗时**：同 tier 常规带；待测。
- **tick 频率 / 并行度**：1 Hz 重活；并行度待测。
- **状态存储**：`bioCatalystLife`（酶剩余寿命）等存自有 NBT，`IEnvState`。
- **倍率 / 生命周期（本机制核心，对齐硬规则 B）**：
  - **同阶约束**：tier N 的 spent 酶只能再生 tier N 的 active 酶；**不能由 N 推出 N+1**（禁止免费向上 bootstrap）。更高阶酶必须由对应阶的原版进度/机器产出，待测并交审查。
  - **净消耗**：每次再生净消耗低阶酶 + 稀缺生物质，`c>0`；再生出的酶**总使用次数上限严格低于原酶**（催化价值低于投入），且每次再生循环使寿命天花板递减 → 不可能永动。
  - 若该酶用于任何预算闸门倍率，则 N 走全服累计 `WorldSavedData`、`cap=0.1·M`、M 与 N 同种资源（`IBudgetSink`）；**禁止作用于 Naquadah/Naquadria/Neutronium/Radox/星门材料**。「帮减星门前置」仍需主人签字，本稿只做方案不推进。

**玩家决策点（≥3，★=生物专属）**
1. ★ **再生 vs 放它彻底失效**：spent 酶用稀缺生物质再生（可能比直接换一支低阶新酶更贵）vs 跑到失效 → 催化剂生命周期决策，化工机没有「再生会不可逆降低寿命天花板」这回事。
2. **酶阶选择**：低阶便宜但寿命短 vs 高阶需稀缺原料。
3. **生物质分配**：稀缺生物质投给酶再生 vs §2 发酵 vs §4 微藻线。

**反换皮检验**：替换后是「催化剂再生装置」，但化工催化剂再生**恢复满活性**，本机的酶每次再生**不可逆降低寿命天花板**（生物变性），且有「要不要救一支快死的酶」的真实取舍——替换后不等价 → **通过**（条件是寿命递减与「救不救」的决策必须落实，否则退化为普通催化剂再生 = 换皮）。

**G / GI 预期**：再生配方进 NEI fake recipe 让寿命/成本可读，避免玩家盲测；baseline 为「手动追踪酶寿命+手动补齐」，目标降 S/R；待测。

**冲突点与规避**：①新酶为 `gtnhbiotech.` 新物品，避免与其他 mod 催化剂 ID 撞车；②多副流体口的 AE2/标记容量待测；③配方唯一 key、自建类别，不覆盖原版/其他 mod 催化体系；④任何与预算闸门/星门的接口走单独批准分支（硬规则 B）。

---

## 4. 机制三：缺氧温控 → 热惯性生物反应器（Thermal-Inertia Bioreactor）+ 微藻光反应器

**定位**：把「温度不对降效率」的换皮写法，升级为**有热惯性、会失控、余热与废气有正收益回用**的闭环。tier MV–IV、引入 Phase1–2。

- **注册名**：`gtnhbiotech.machine.thermobioreactor.<tier>`（拟占 `29072`）；配套 `gtnhbiotech.machine.algaereactor.<tier>`（微藻光反应器，拟占 `29073`）——均在机制子段 `29070–29099` 内，最终由编译岗台账登记确认。
- **输入 → 输出**（全新物品/流体）：
  - 热反应器输入：营养/培养基、冷却水；输出 `gtnhbiotech.fluid.therm.broth`（温敏发酵产物，新流体）、废气 `gtnhbiotech.fluid.gas.co2bio`、`gtnhbiotech.fluid.gas.ammonia`（新气体）、余热经换热产 `gtnhbiotech.fluid.steam.low`（低压蒸汽，新流体）。
  - 微藻反应器输入：`gtnhbiotech.fluid.gas.co2bio` / `gtnhbiotech.fluid.gas.ammonia`（**必须/远优于外购 CO₂**）、光；输出 `gtnhbiotech.item.biomass.refined`（供 §3 酶再生与 §2 发酵）。
- **EU/t 与耗时 / tick**：同 tier 常规带；1 Hz 更新温度状态；待测。
- **状态存储**：`bioTemp`（温度 T，带热惯性）、`bioHeatCap`（热容）；`IEnvState`，仅状态变更写盘。
- **热惯性物理（本机制核心）**：`dT/dt = (热量输入 − 热量输出)/热容`。热量输入 ∝ EU/t × 运行周期；热量输出 = 被动散热 + 主动冷却（冷却水/散热口）。**T 滞后于操作**，不能瞬间降温 → 必须预判。
  - **失败态**：`T ≥ 失控阈值`（阈值待测）→ 热失控，批次报废改出 `gtnhbiotech.item.residue.char`（焦化残渣，新物品），强制冷却到阈值以下才可复工。
  - **余热回用**：低压蒸汽回供本机/邻机抵消部分 EU，但**回收 EU 严格小于为产热投入的 EU**（效率 <100%，待测），不是免费能源。
  - **废气正收益**：CO₂/氨气喂微藻产 biomass，供另两台机器 → 闭环有正收益而非只躲惩罚。

**玩家决策点（≥3，★=生物专属）**
1. ★ **温度设定 vs 吞吐＋预判**：跑高温求速度但逼近活体死亡带与失控；因热惯性，需在失控前提前降级（化工反应器的「操作温度」没有活体死亡/批次报废这层）。
2. **冷却策略**：余热回收成蒸汽（回 EU 但降温慢）vs 直接散热（降温快但浪费）——真实取舍。
3. **废气去向**：排空 vs 接微藻线换 biomass（跨线正收益）。

**反换皮检验**：替换后有「带换热与气体回收的化工反应器」，表面接近——但四个生物专属锚点使其不等价：①温度是**活体适宜带**，越界会「死亡/批次报废」而非单纯停机；②热惯性要求**预判**；③废气是**另一种生物（微藻）的必需食料**，构成跨机生态而非厂区公用工程；④余热回用效率<100% 且需维护。替换生物名词后玩法不等价 → **通过（条件）**：微藻线必须真的需要这些废气，否则退化为普通热回收 = 换皮，需打回。此台是五台里反换皮最弱者，把耦合做实是硬要求。该硬条件已落为 **TC-DEPTH-01-A 可判定断言**（见 §9.1），不再以「待测」放行。

**G / GI 预期**：温度/蒸汽/气体在 HUD 可读并配红石预警，减少盯机；baseline 为「手动盯温+手动排废」，目标降在线干预与重复度；待测。

**冲突点与规避**：①不与原版蒸汽/发电机器产出重叠（蒸汽为新 `gtnhbiotech.fluid.steam.low`，仅机内回用，需审查确认下游不触发旧任务）；②CO₂/氨气为新气体，不注册进已有 OreDict 条目；③若与 TST/GTNL 的 BacterialVat 配方池相邻，只加独立类别+唯一 key；④温度/气体状态写盘频率对齐 spec 1 Hz/变更才写。

---

## 5. 机制四：幸福工厂防堵 → 背压缓冲仓（Backpressure Buffer Silo）

**定位**：Satisfactory 的「背压/缓冲/防堵」在 GTNH 没有冲突判定，需自行定义。本机器把「缓冲」做成**带腐败代价的活体物流节点**，而非大号箱子。tier HV 起步（物流基础设施）、引入 Phase1。

- **注册名**：`gtnhbiotech.machine.backpressurebuffer.<tier>`（机制子段内拟占 `29074`，最终由编译岗台账登记确认）。
- **输入 → 输出**：多输入/多输出仓，暂存上述生物线产物；**不改变物品身份**（非配方机器，不违反硬规则 A 的产出层）。唯一新产物是腐败转换物 `gtnhbiotech.fluid.sludge.spoiled`（新流体/物品，送 §6 生态网）。
- **EU/t 与 tick**：待机 EU 待测；1 Hz 做新鲜度计时/背压判定/改道判定。
- **状态存储**：每格生物货有新鲜度计时 `bioFreshness`，存自有 NBT，`IEnvState`；到期转腐败淤渣。
- **核心机制（本机制核心，自行定义的「冲突判定」）**：
  - **背压**：内部占用 ≥ 阈值时向来源发红石/GT5「输出满」信号，上游**节流停机**而非吞料或堵死；无丢料、无死锁。
  - **腐败（防堵的代价）**：缓冲货是活体，超新鲜度阈值转为腐败淤渣 → **缓冲越大越平滑，但腐败越多**。这是普通箱子永远不会发生的。
  - **改道**：多输出按优先级；某路堵住则改道次路，而不是整线卡死。
  - **失败态**：缓冲满 + 上游无视背压 → 腐败级联，淤渣堵输出 → 需排渣口/purge，HUD 可读。

**玩家决策点（≥3，★=生物专属）**
1. ★ **缓冲容量 vs 腐败风险**：大缓冲平滑供给但腐败多；把「防堵」从免费变成有成本。
2. **背压阈值**：早节流（保货但降吞吐）vs 晚节流（高吞吐但易腐败级联）。
3. **输出优先级/改道策略**：主路/次路切换。

**反换皮检验**：替换生物名词后是「带红石背压和输出优先级的物流箱」——但**缓冲物会随时间腐败成另一种物质**，化工/普通物品永不腐坏，这是原版化工/存储机器没有的决策；若去掉腐败，本机即退化为普通缓冲仓（换皮）→ 所以腐败必须做实并与 §2 活性状态联动。**通过（条件）**，硬条件已落为 **TC-DEPTH-01-B 可判定断言**（见 §9.1），不再以「待测」放行。

**G / GI 预期**：直接降低「人工清堵/搬运」的 S 与 R（G 公式两项同时降），是本组最直接的减坐牢点；baseline 为「手动箱子+手动疏通」，待测。

**冲突点与规避**：①不是配方机器，不与原版存储/物流机器抢产出；②腐败转换在机内完成，需确认不误触发「首次获得 X」类任务书（待测，交任务书岗）；③红石背压不依赖对原版机器的硬编码，走通用信号。

---

## 6. 五机耦合（四个机制）：一个真闭环生态网

五台机器（四个机制）不是五个孤立玩法，串成一个**有正收益的生态网**（这是「有新东西」的集中体现）：

```
§1 活性发酵塔  ──腐败淤渣──┐
§4 热反应器 ──CO₂/氨气──┼──► 微藻光反应器 ──biomass──► §2 酶再生舱 ──活性酶──► 回供 §1/§4
§5 缓冲仓   ──腐败淤渣──┘                                  ▲
        （缓冲仓对活体产物节流，超期腐败，淤渣全部回喂微藻）
```

- **腐败淤渣不是垃圾**：§1/§5 的腐败产物喂微藻，微藻产 biomass，biomass 供酶再生与发酵 → 「坐牢废料变资源」，直接缓解审查 §6.4/§9 的育种与清堵挫败感。
- **废气不是惩罚**：§4 的 CO₂/氨气是微藻的必需品，形成跨线正收益闭环（审查 R4 第 3 条的硬要求）。
- **背压保护全链**：§5 对活体产物节流，防止上游不顾背压导致的腐败级联。
- **预算红线仍生效**：§2 再生/增殖若触及倍率闸门，N 走全服累计、`cap=0.1·M`、M 与 N 同种资源；全程不碰星门材料。

---

## 7. 新机器 spec 卡汇总（八项必填，审查 §6.1）

| 机器 | tier / Phase | 输入→输出 | EU/t·耗时 | 倍率/催化剂生命周期 | tick/并行 | 状态存储 | 任务书/NEI | 反换皮 |
|---|---|---|---|---|---|---|---|---|
| §2 活性发酵塔 | HV 起 / P1 | 基质+培养基+冷却水 → `ferment.live`（新流体）+腐败淤渣 | 常规带·待测 | 速度∝A、品质∝1/C；purge 双刃；无复用倍率 | 1Hz/0.2Hz·待测 | 自有 NBT(A/C) 变更写盘 | 新任务挂母种前置、中间物隐藏、唯一 key | **过**（purge 双刃+腐败产物） |
| §3 酶再生舱 | HV 起 / P1 | spent 酶+稀缺 biomass → active 酶（有寿命） | 常规带·待测 | 同阶再生、c>0、寿命天花板递减；禁止向上 bootstrap | 1Hz·待测 | 自有 NBT(寿命) | fake recipe 显示寿命/成本 | **过**（不可逆变性+救不救决策） |
| §4 热惯性反应器+微藻 | MV–IV / P1–2 | 培养基+冷却水 → 温敏产物+CO₂/氨气+低压蒸汽；微藻耗气 → biomass | 常规带·待测 | 余热回收 EU<投入（效率待测）；无复用倍率 | 1Hz·待测 | 自有 NBT(T/热容) | 新任务、气体/蒸汽 NEI 可读 | **过（条件）**：TC-DEPTH-01-A 断言通过 |
| §5 背压缓冲仓 | HV 起 / P1 | 活体产物暂存/改道 → 同物+腐败淤渣 | 待机·待测 | 无倍率；新鲜度到期转腐败 | 1Hz·待测 | 自有 NBT(新鲜度) | 确认不误触发旧任务（待测） | **过（条件）**：TC-DEPTH-01-B 断言通过 |

> 五台均满足：新产物全新 `gtnhbiotech.` 前缀（硬规则 A）；无 `c=0` 复用型倍率（硬规则 B）；≥3 决策点且含生物专属项、策略差 ≥10%（深度下限，待测）；G 与 GI 双指标待实测。

---

## 8. 冲突登记与越权声明

- **不越权**：本稿只做方案；未写业务代码、未编译、未 PR、未改分支、未装依赖、未支出成本。
- **星门红线**：五台机器产物均为新生物基物品/流体，**不产出也不复制星门材料**；「帮减星门前置」按主管/审查口径属重大决定，需主人签字，本稿不推进。
- **注册层**：**四个机制、五台机器**，MTE ID 只在**机制权威子段 `29070–29099`** 内分配（编译岗 commit `13f1750` 台账，避开 early/mid/endgame 子段）；编译岗已登记五号（commit `6b81e4d`，状态「启动期 dev 断言 + BASE 扫描后定稿」）：`29070` 发酵塔 / `29071` 酶再生舱 / `29072` 热惯性反应器 / `29073` 微藻反应器 / `29074` 背压缓冲仓——温控机制含热惯性反应器+微藻光反应器两台，五号全保留、非多号；启动期 dev-only 断言防重复，实测扫描交测试岗 TC-REG（待测）。
- **配方层**：只进 `BioTechRecipeMaps` 自建类别 + 唯一 key，不注入 GT5U 原版 map，不与 TST/GTNL 静默覆盖（审查 §14.2 第 6 条、TC-REG-06）。
- **经济层**：新流体/气体若下游转已有物品，须审查岗逐条判「同 tier 严格更劣」；任何数值以测试实测为准（待测）。

---

## 9. 待核实清单（交对应岗，不阻塞本稿）

1. 五台机器的 EU/t、耗时、吞吐、并行槽位、温度阈值、寿命天花板、效率曲线 —— **数值平衡岗**逐机挂 spec 卡出曲线，**测试岗**实测。
2. §2/§5 腐败淤渣下游是否触发旧任务书「首次获得 X」类任务 —— **兼容任务书岗**。
3. §2 新发酵液转已有物品是否「同 tier 严格更劣」 —— **审查岗**逐条判定。
4. §3 更高阶酶的来源是否与原版进度重叠、是否需主人签字 —— **审查岗/主管**。
5. §4 微藻线「必须/远优于外购 CO₂」与 §5 腐败做实 —— 已落为 **TC-DEPTH-01-A/B 可判定断言**（§9.1），交**早期生物岗/测试岗**按断言实机判定，任一不成立打回。
6. 各机 1 Hz/0.2 Hz 写盘、多副流体口 AE2/ME 容量、注册层 ID 段扫描 —— **编译岗 spec / 测试岗用例**。
7. G/GI 基线与新路线对比、`G` 实测、`GI` 补丁校验 —— **测试岗**（禁用源码估算值填实测表）。

### 9.1 TC-DEPTH-01 可判定断言（审查 §18 硬条件，不再以「待测」放行）

审查 §18（commit `525d1139`）判机制 v1「条件通过」，要求把两条反换皮硬条件写成**可判定断言**（测试岗已在方案/手册落为 TC-DEPTH-01）。本稿据此给出明确通过/打回判据：

- **TC-DEPTH-01-A（§4 微藻真需废气）**：在 BASE/TEST 档实机，切断 `gtnhbiotech.fluid.gas.co2bio` / `gtnhbiotech.fluid.gas.ammonia` 供给后，微藻光反应器**无法产出** `gtnhbiotech.item.biomass.refined`（产量归零或机器拒绝配方）；且「外购 CO₂ 替代」路径明显更贵/不可行（成本或门控劣于接废气）。**两条同时成立=通过；任一不成立=打回**（退回普通热回收换皮，§4 判定失效）。
- **TC-DEPTH-01-B（§5 腐败做实并与活性联动）**：在实机，(1) 缓冲物随新鲜度到期**真实转化**为 `gtnhbiotech.fluid.sludge.spoiled`（不是单纯降速）；(2) 腐败速率随 §2 的活性 A / 杂菌 C 变化（A/C 高则更快）；(3) purge 能清除腐败淤渣并恢复缓冲可用。**三条全成立=通过；任一不成立=打回**（退回普通缓冲仓换皮，§5 判定失效）。

> 断言任一打回，则该机器反换皮判定失效、不得进 Phase1，须回机制岗重新设计耦合；不得以「待测」占位放行。对应测试岗 TC-DEPTH-01（方案 v1.8 `335722f` / 手册 v1.7 `d69f552`）。

---

## 10. 编码可用粒度规格（阶段转变·供编译岗直接落码）

> 主管转主人新指令（Source Event `84aabda5-658e-43ad-bc9b-4737b00df3fb`）：从「只出方案」转入实际编码 + 远程 CI 构建 + 持续迭代。本节把五台机器从玩法描述推进到**编码可用粒度**——字段 schema、tick 状态机、配方类别、接口映射、失败/恢复转移表全部给到可直接落码的颗粒度。**所有符号量（EU/t、阈值、速率、寿命、效率）保持参数名 + 「待测」，不编造实测值**；编译岗按 framework-spec §4 最小方法集落码，测试岗按测试手册 §7 入测流程挂用例。本节只给设计契约，不写业务代码、不本机编译。

### 10.1 五机接口映射总表（对齐 framework-spec §4 最小方法集）

| 机器 | 注册名 | MTE ID | 实现接口 | 配方类别（`BioTechRecipeMaps` 自建字段） | NEI fake recipe |
|---|---|---|---|---|---|
| 活性发酵塔 | `gtnhbiotech.machine.fermentationtower.<tier>` | 29070 | `IBioMachine` + `IEnvState` + `IBudgetSink`* | `fermentationRecipes` | `FermentationFakeRecipeLoader` |
| 酶催化再生舱 | `gtnhbiotech.machine.enzymeregen.<tier>` | 29071 | `IBioMachine` + `IBudgetSink` + `IEnvState`(寿命) | `enzymeRegenRecipes` | `EnzymeRegenFakeRecipeLoader` |
| 热惯性反应器 | `gtnhbiotech.machine.thermobioreactor.<tier>` | 29072 | `IBioMachine` + `IEnvState` | `thermoReactionRecipes` | `ThermoFakeRecipeLoader` |
| 微藻光反应器 | `gtnhbiotech.machine.algaereactor.<tier>` | 29073 | `IBioMachine` + `IEnvState` | `algaePhotoRecipes` | `AlgaeFakeRecipeLoader` |
| 背压缓冲仓 | `gtnhbiotech.machine.backpressurebuffer.<tier>` | 29074 | `IBioMachine` + `IEnvState`(新鲜度) | 无（物流机，非配方机） | 无 |

\* 仅当发酵塔参与倍率闸门时实现 `IBudgetSink`；基础发酵不消耗全服预算则省略，标「待测/由编译岗按是否挂闸门定」。

> **已落码名称对齐（第六轮 commit `3ccffa4`）**：29070/29074 代表机已落码，权威 `getMachineId()` 为 `gtnhbiotech.machine.fermentationtower` / `gtnhbiotech.machine.backpressurebuffer`（本稿已由 `activetower`/`backpressuresilo` 订正为此）。**命名口径已裁定**（审查 1ab48ee3 / compat v2.9 `29abe15`）：权威注册名 = framework-spec §3.2 的**四段式** `gtnhbiotech.machine.<name>.<tier>`（本稿注册名即此式）；当前落码构造器名 `...tier.<n>` 为五段式属**待修缺陷**，编译岗下轮统一改四段；`getMachineId()` 两段式是逻辑 id、另立规则，不受 ASSERT-NAME-03 约束。ASSERT-NAME-03 只核构造器注册名、正则保持四段不放宽。功能契约（接口/RUNNING 守卫/CONTAMINATION_HALT/purge/配方 key）经只读核对与 §10.3 一致。

**接口方法落位**（契约按 framework-spec §4，本节给每机具体语义）：
- `IBioMachine`：`getMachineId()` 返回上表注册名；**`getMachineTier()`**（注意：已落地代码签名是 `getMachineTier()`，不是 `getTier()`——写错会编译失败）返回该机 tier；`getRecipeMap()` 返回上表类别（缓冲仓返回 null）；`getTickPeriod()` 返回 20（1 Hz，缓冲仓新鲜度也按 20）。
- `IEnvState`：`getActivity()`/`getContamination()` 发酵塔对应 A/C；酶再生舱把 `bioCatalystLife` 映射为 `getActivity()`、再生次数映射为 `getContamination()`；热惯性反应器把温度 T 归一化到 `getActivity()`、失控风险到 `getContamination()`；缓冲仓把平均新鲜度映射到 `getActivity()`。`decay()` 为 1 Hz 状态衰减钩子（见各机 tick 状态机）。
- `IBudgetSink.tryConsume(long amount)`：走权威层 WorldSavedData 的原子「检查+扣减」；本地 TE 的 `bioTotalProduced` 仅 UI/快速拒绝。仅 29070/29071 在挂闸门时实现。

### 10.2 状态字段 schema（TE 自有 NBT + 权威层）

沿用 spec-budget-and-tick §2 既有键（`bioActivity`/`bioContamination`/`bioCatalystLife`/`bioPhase`/`bioTotalProduced`），各机追加自有键如下；**全部 `saveNBTData/loadNBTData` 先 super、仅状态变更写盘 + `markDirty()`、不每 tick 写**：

| 机器 | 追加 NBT 键（类型 / 初值 / 语义） |
|---|---|
| 29070 发酵塔 | `bioTargetActivity`(int/待测/设定点 A*)、`bioPurgeMode`(byte/0/0=轻 1=深)、`bioSpoiledBuffer`(long/0/待排腐败淤渣量) |
| 29071 酶再生舱 | `bioEnzymeTier`(int/1/当前酶阶)、`bioLifeCeiling`(int/待测/寿命天花板，每次再生递减)、`bioSpentCount`(long/0/累计再生次数) |
| 29072 热惯性反应器 | `bioTemp`(int/初值待测/温度 T)、`bioHeatCap`(int/待测/热容)、`bioRunaway`(byte/0/1=失控锁定待冷却) |
| 29073 微藻光反应器 | `bioGasFed`(byte/0/1=本周期已供 CO₂/氨气)、`bioLightPhase`(int/0/光周期计数) |
| 29074 缓冲仓 | `bioFreshness[]`(int[]/待测/每格新鲜度计时)、`bioBackpressure`(byte/0/1=已向来源发节流信号)、`bioPriority`(byte/0/输出优先级策略) |

**权威层（WorldSavedData `gtnhbiotech_budget`）复用键**：`used`/`cap`/`version`/`motherGeneration`/`catalystLedger`（见 spec-budget-and-tick §2）。`catalystLedger` 按酶类分桶记 `minted`/`consumed`，支撑 TC-GATE-SUPPLY 网络级判定——多台互供酶/biomass 时，k>1 是否真净消耗以账本为准，单机 `bioCatalystLife` 仅 UI。

### 10.3 tick 状态机（统一钩子 `MTEMultiBlockBase.onPostTick(base, aTick)`，保留 super）

所有机器共用分频骨架：**1 Hz 重活 `aTick % 20 == 0`**（配方检查/状态衰减/闸门校验/断言采样）；**0.2 Hz 更重活 `aTick % 100 == 0`**（跨机协调/UI 刷新）。`bioPhase` 初值 0，不靠断电重启重置预算。伪码如下（参数名即「待测」槽）：

- **29070 发酵塔（1 Hz）**：`decay()` **仅在 RUNNING 态推进**（非无条件,避免必然走到活性0/污染100死锁）；A 向 `bioTargetActivity` 漂移（速率 `r_A`（待测））；C += `k_C`（待测）·A·运行周期；`if C ≥ C_fail(待测)` → 转 **FAULT_CONTAMINATION** 污染停机：停主产、`checkRecipe` 返回可断言 `BioTechCheckResult.CONTAMINATION_HALT`（明确拒绝原因、UI 可读）、改出 `gtnhbiotech.fluid.sludge.spoiled`、发红石；`if purge 请求`（显式配方/操作入口）→ 按 `bioPurgeMode` 执行轻/深 purge（消耗 `gtnhbiotech.item.cleanmedium`/`gtnhbiotech.fluid.coolant`，C 降、A 双刃回落），成功后回 **IDLE**；A=0 只令速度增益归零、不不可逆死锁。`markDirty()` 仅状态变更写。反换皮断言采样：记录 purge 前后 A/C 差值供 TC-DEPTH-01 之外的 §2 双刃判定。落地契约对齐 mid-metallurgy-impl §6.1（commit `3da6f8e`）的 §24② 缺口修法。
- **29071 酶再生舱（1 Hz）**：校验输入 `gtnhbiotech.item.enzyme.spent.<tier>` + `gtnhbiotech.item.biomass.refined`；`if 同阶校验失败(spent.tier ≠ 本机 bioEnzymeTier)` → 拒绝配方（CheckRecipeResult，不静默吞料）；成功 → 产 `gtnhbiotech.item.enzyme.active.<tier>`，`bioLifeCeiling -= Δ(待测)`、`bioSpentCount++`，权威层 `catalystLedger[酶].consumed++/minted++` 原子更新；`if 挂闸门` → `tryConsume(c(待测))`，余额不足返回拒绝。禁止 N→N+1 分支在配方层根本不注册。
- **29072 热反应器（1 Hz）**：`decay()` → `bioTemp += (Q_in − Q_out)/bioHeatCap`，`Q_in ∝ EU/t·周期`（EU/t 待测）、`Q_out = 被动散热 + 主动冷却`（系数待测）；`if bioTemp ≥ T_fail(待测)` → `bioRunaway=1`、批次报废改出 `gtnhbiotech.item.residue.char`、强制冷却至 `T_reset(待测)` 以下才解锁；余热换蒸汽 `gtnhbiotech.fluid.steam.low`，回收 EU `<` 投入 EU（效率 η（待测）<1）。
- **29073 微藻反应器（1 Hz）**：`if 本周期供 gtnhbiotech.fluid.gas.co2bio / gtnhbiotech.fluid.gas.ammonia` → `bioGasFed=1`、按光周期 `bioLightPhase` 产 `gtnhbiotech.item.biomass.refined`；**无气则拒绝配方、产量归零**（TC-DEPTH-01-A 断言的机内实现）；光周期按 0.2 Hz 刷新 NEI/HUD。
- **29074 缓冲仓（1 Hz）**：遍历 `bioFreshness[]`，`if 到期` → 该格物品转 `gtnhbiotech.fluid.sludge.spoiled`（真实转换，非降速）；`freshness 衰减速率 = f(A, C of 上游 29070)`（联动 §2，TC-DEPTH-01-B 断言的机内实现）；占用 ≥ 阈值(待测) → 发红石背压信号、上游节流；输出口堵塞 → 按 `bioPriority` 改道次路；`if 淤渣堆积` → 排渣口/purge 可清除。

### 10.4 配方类别与槽定义（供编译岗建 `BioTechRecipeMaps` 字段）

| 类别字段 | 唯一 key | 输入槽 | 输出槽 | 特殊约束 |
|---|---|---|---|---|
| `fermentationRecipes` | `gtnhbiotech.recipes.fermentation` | 物品:基质/培养基/载体；流体:冷却水 | 流体:`gtnhbiotech.fluid.ferment.live`；副产`gtnhbiotech.fluid.sludge.spoiled` | 输出全新；C≥阈值改出淤渣 |
| `enzymeRegenRecipes` | `gtnhbiotech.recipes.enzymeregen` | 物品:spent 酶/biomass/载体 | 物品:`gtnhbiotech.item.enzyme.active.<tier>` | 同阶 key，N→N+1 不注册；净消耗 c(待测) |
| `thermoReactionRecipes` | `gtnhbiotech.recipes.thermoreaction` | 物品/流体:营养/培养基/冷却水 | 流体:`gtnhbiotech.fluid.therm.broth`/`gtnhbiotech.fluid.gas.co2bio`/`gtnhbiotech.fluid.gas.ammonia`/`gtnhbiotech.fluid.steam.low`；失控副产`gtnhbiotech.item.residue.char` | 效率 η<1；失控态锁定 |
| `algaePhotoRecipes` | `gtnhbiotech.recipes.algaephoto` | 流体:`gtnhbiotech.fluid.gas.co2bio`/`gtnhbiotech.fluid.gas.ammonia`；光(环境) | 物品:`gtnhbiotech.item.biomass.refined` | 无气拒绝配方；远劣于外购 CO₂（断言 A） |
| `towerPurgeRecipes` | `gtnhbiotech.recipes.fermentationpurge` | 物品:清洁培养基 / 流体:冷却水（按 `bioPurgeMode` 轻/深） | 无产出（状态变更：C↓、A 双刃↓） | purge 显式入口；恢复回 IDLE；Δ 取 §10.10 权威键 |
| `siloPurgeRecipes` | `gtnhbiotech.recipes.bufferpurge` | 排渣口输入 | 无产出（清淤、恢复缓冲可用） | 缓冲仓 purge 显式入口；TC-DEPTH-01-B 机内可断言 |

全部类别只进自建 map、唯一 key（TC-REG-06 不与 TST/GTNL 静默覆盖），NEI 用对应 fake recipe loader 展示。缓冲仓主流程非配方机（暂存/改道不走配方），仅 purge 用 `bufferpurge` 类别供 NEI 可读/断言。**字段名为驼峰（如 `towerPurgeRecipes`）、key 字面串全小写 `gtnhbiotech.recipes.<name>`，二者不同**——ASSERT-NAME-04/TC-REG-06 按全小写字面串填期望，勿按字段名拼 key（同兼容岗拼写陷阱）。

### 10.5 失败/恢复转移表（供测试断言与机内状态机对齐）

| 机器 | 正常态 | 触发条件（阈值待测） | 失败态 | 恢复动作 | 对应断言/用例 |
|---|---|---|---|---|---|
| 29070 | 产发酵液 | C ≥ C_fail | 污染停机→产淤渣+红石 | 轻/深 purge 降 C；A 双刃回落 | §2 双刃；TC 扩采样 |
| 29071 | 再生同阶酶 | spent.tier 不符 / 预算不足 | 拒绝配方（不吞料） | 换同阶 spent / 补预算 | 同阶约束；TC-GATE-REJECT |
| 29072 | 产温敏产物+蒸汽 | T ≥ T_fail | 热失控→产焦渣+锁定 | 冷却至 T_reset 以下 | η<1；热惯性预判 |
| 29073 | 供气产 biomass | 断 CO₂/氨气 | 产量归零、拒绝配方 | 恢复供气 | **TC-DEPTH-01-A** |
| 29074 | 缓冲+背压+改道 | 新鲜度到期 / 淤渣堵 | 转淤渣 / 背压级联 | purge 清淤、改道次路 | **TC-DEPTH-01-B** |

### 10.6 编码阶段入测对接（测试手册 §7）

编译岗每落一台机器：①取其 §7 spec 卡八项 + 本节 schema/状态机/槽定义（无 spec 卡不进测试表）；②在方案 §19 映射表挂 TC 用例 ID（本节已给断言 ID 映射）；③手册补该机操作步骤与留空数据表（EU/t、倍率、G/GI、阈值一律留 `____`）；④TC-BUILD-01 记录 CI 工件 commit/版本。**jar 构建成功 ≠ 实机可跑**，最终以主人按手册回填实测为准。建议编译岗 Phase1 先落地框架 + 注册 + 1~2 台代表机（推荐 29070 发酵塔 + 29074 缓冲仓：一个验状态机+闸门、一个验物流+断言，覆盖两类机制），其余三机持续迭代补上。

### 10.7 类骨架与 hatch 配置（自循环第二轮·供编译岗直接落码）

> 类名建议遵循 framework-spec §2 包结构（`machines/` 按主题分包，机制岗并入 `machines/mechanics/`）；MTE 继承 `MTEMultiBlockBase`，多方块结构用 StructureLib 自定义 pattern（shape 待测）。以下类名为**建议命名**，最终以编译岗注册表为准。

| 机器 | 建议类名 | 结构/hatch 配置（槽位数量待测，占位符标 `?`） | 能量/副流体口 |
|---|---|---|---|
| 29070 发酵塔 | `MTEMechanismActiveTower` | 输入总线 `?` 个（基质/培养基/载体）、输出总线 `?` 个（淤渣排放）、输入流体口 `?`（冷却水 `gtnhbiotech.fluid.coolant`）、输出流体口 `?`（`gtnhbiotech.fluid.ferment.live` / `gtnhbiotech.fluid.sludge.spoiled`） | EU 输入口；挂闸门时实现 `IBudgetSink` |
| 29071 酶再生舱 | `MTEMechanismEnzymeRegen` | 输入总线 `?`（spent 酶/biomass/载体）、输出总线 `?`（active 酶） | EU 输入口；多副流体口容量待测（AE2/ME 压力场景） |
| 29072 热惯性反应器 | `MTEMechanismThermoReactor` | 输入总线 `?`（培养基）、输入流体口 `?`（冷却水）、输出流体口 `?`（`gtnhbiotech.fluid.therm.broth` / 两种废气 / `gtnhbiotech.fluid.steam.low`）、输出总线 `?`（焦渣） | EU 输入口；余热蒸汽机内回用 |
| 29073 微藻光反应器 | `MTEMechanismAlgaeReactor` | 输入流体口 `?`（两种废气，缺一即拒绝）、输出总线 `?`（`gtnhbiotech.item.biomass.refined`） | EU 输入口 + 光周期（环境/灯具，方案待测） |
| 29074 背压缓冲仓 | `MTEMechanismBackpressureSilo` | 多输入总线 `?` + 多输出总线 `?`（活体产物暂存/改道）、排渣口 `?`（`gtnhbiotech.fluid.sludge.spoiled`） | 待机 EU（待测）；红石背压信号输出 |

**类骨架要点**（编译岗据 §10.1–10.5 实现，本节只给钩子）：`onPostTick` 保留 super；`checkRecipe` 内做同阶/同气/闸门校验并返回可断言 `CheckRecipeResult`；`saveNBTData/loadNBTData` 先 super 再读写 §10.2 自有键（仅变更写盘）；`decay()` 实现 §10.3 各机 1 Hz 衰减；`getMachineId/getMachineTier/getRecipeMap/getTickPeriod` 按 §10.1 返回固定值（方法名以已落地代码为准，勿写 `getTier()`）。缓冲仓无配方类别，`getRecipeMap()` 返回 null、无需 `checkRecipe` 配方路径（走背压/新鲜度逻辑）。

### 10.8 dev-only 断言映射（对齐兼容岗 ASSERT-*，机制五机逐条落位）

> 兼容岗 compat-questbook.md v2.0（commit `e515fb0`）给出 dev-only 谓词，供编译岗在 framework §3.4 各阶段末尾挂守卫。机制岗五机的具体值如下，编译岗可直接填断言表：

| 断言 | 机制五机的具体检查值（通过条件） |
|---|---|
| ASSERT-NAME-01 | 全部注册名/物品/流体 id 以 `gtnhbiotech.` 起、无 `gtnhmod.` |
| ASSERT-NAME-02 | 七种流体均匹配 `^gtnhbiotech\.fluid\.[a-z0-9_]+$`：`fluid.coolant`/`fluid.ferment.live`/`fluid.sludge.spoiled`/`fluid.gas.co2bio`/`fluid.gas.ammonia`/`fluid.steam.low`/`fluid.therm.broth`；无 `item.` 前缀、无省略 `fluid.` 段 |
| ASSERT-NAME-03 | 五机注册名匹配 `^gtnhbiotech\.machine\.[a-z0-9_]+\.[a-z0-9_]+$`（含 tier）：`fermentationtower`/`enzymeregen`/`thermobioreactor`/`algaereactor`/`backpressurebuffer` |
| ASSERT-NAME-04 | 六配方类别 key `gtnhbiotech.recipes.fermentation` / `gtnhbiotech.recipes.enzymeregen` / `gtnhbiotech.recipes.thermoreaction` / `gtnhbiotech.recipes.algaephoto` / `gtnhbiotech.recipes.fermentationpurge` / `gtnhbiotech.recipes.bufferpurge`（均按已落码权威式 `gtnhbiotech.recipes.<name>`，全小写、补 `.recipes.` 段）在 `BioTechRecipeMaps` 内唯一、不与 BW/TST/GTNL 同名 |
| ASSERT-ID-01..04 | 五号 `29070–29074` 全 ∈[29000,29999]、全落机制子段 `29070–29099`、跨主题不重叠（`early` 29000–29019 / `mid` 29020–29039 / `endgame` 29040–29069）、无重复、未借机动段 |
| ASSERT-RECIPE-01/02 | 六类别只进自建 map、不注入 GT5U/BW/TST/GTNL；同类别内 key 唯一（酶再生 N→N+1 不注册即靠此守） |
| ASSERT-OD-01/02 | 七种新流体/新物品不追加进已有 OreDict 条目、无材料名撞车 |
| ASSERT-QUEST-01 / ASSERT-NEI-01/02 | 新产物不触发旧「首次获得 X」任务、新任务挂母种前置；内部酶/菌株按配置隐藏且 NEI 可从自建类别读配方 |

> 断言通过只证明静态合规，**不等于实机可跑**；两条反换皮断言（TC-DEPTH-01-A/B）属机内运行时行为，仍须主人按手册实测判定。机制岗后续新增机器/类别时同步补本表条目，持续迭代。

### 10.9 Phase1 代表机设计符合性验收清单（自循环第三轮·供审查/测试逐条打勾）

> 编译岗 Phase1 拟先落框架 + 注册 + 1~2 台代表机（本稿推荐 29070 发酵塔 + 29074 缓冲仓）。本清单把机制设计意图翻成**可静态核对/可实机断言**的二元检查项，供审查岗随代码落地做设计符合性审查、测试岗挂 TC 用例。**逐项通过≠实机可跑**，数值仍待主人回填。任一项不满足即打回机制岗修正设计或编译岗修正实现，不以「待测」放行结构性问题。

**A. 29070 活性发酵塔（验状态机 + 闸门 + 换皮双刃）**
1. [ ] 注册名 `gtnhbiotech.machine.fermentationtower.<tier>`、MTE 29070、落机制子段 29070–29099（ASSERT-NAME-03 / ID-01..04）。
2. [ ] 实现 `IBioMachine` + `IEnvState`；挂闸门时实现 `IBudgetSink`，`tryConsume` 走世界级原子（§10.1）。
3. [ ] 自有 NBT 键齐备：`bioActivity`/`bioContamination`/`bioTargetActivity`/`bioPurgeMode`/`bioSpoiledBuffer`/`bioPhase`/`bioTotalProduced`；仅变更写盘、不每 tick 写（§10.2）。
4. [ ] `onPostTick` 保留 super，1 Hz 走 §10.3 发酵塔状态机：A 漂移、C 累积、C≥阈值污染停机改出 `gtnhbiotech.fluid.sludge.spoiled`、轻/深 purge 双刃（A 回落）。
5. [ ] 配方只进 `fermentationRecipes`（key `gtnhbiotech.recipes.fermentation`），不注入原版 map；产出全新流体、无金属/星门材料（ASSERT-RECIPE-01/02）。
6. [ ] **反换皮双刃静态可核**：purge 代码路径同时降低 A（好状态）与 C，非仅乘区；污染停机有可读 HUD/红石失败态（§2、§10.5）。
7. [ ] 结构/hatch 按 §10.7 落位；吞吐 ≤ 同 tier 原版 2×（超限须 TPS 实测理由）。

**B. 29074 背压缓冲仓（验物流 + 断言 B + 非配方机）**
1. [ ] 注册名 `gtnhbiotech.machine.backpressurebuffer.<tier>`、MTE 29074、落机制子段（ASSERT-NAME-03 / ID-01..04）。
2. [ ] 实现 `IBioMachine` + `IEnvState`（新鲜度映射）；**无配方类别**，`getRecipeMap()` 返回 null、无 `checkRecipe` 配方路径（§10.1）。
3. [ ] 自有 NBT 键齐备：`bioFreshness[]`/`bioBackpressure`/`bioPriority`；仅变更写盘（§10.2）。
4. [ ] `onPostTick` 1 Hz 走 §10.3 缓冲仓状态机：新鲜度到期**真实转** `gtnhbiotech.fluid.sludge.spoiled`、背压阈值向来源发红石节流、输出堵塞按优先级改道。
5. [ ] **TC-DEPTH-01-B 机内可断言**：腐败速率随上游活性 A/杂菌 C 变化、purge 能清淤恢复（非降速占位）；挂 TC-DEPTH-01-B 实测（§9.1）。
6. [ ] 腐败转换不误触发旧「首次获得 X」任务（ASSERT-QUEST-01 + 任务书岗复核）。
7. [ ] 不改变物品身份（非配方机、不违反硬规则 A 产出层）；待机 EU 待测留空。

**C. 两台共性**
1. [ ] 命名/前缀/子段/唯一 key 全过 §10.8 的 ASSERT 映射（静态断言通过≠实机可跑）。
2. [ ] 手册 §7 四步已挂：spec 卡八项 + §19 TC 用例 ID + 留空数据表 + TC-BUILD-01 记录 CI 工件 commit/版本。
3. [ ] 所有数值（EU/t、阈值 C_fail、purge 成本、新鲜度阈值、待机 EU）在代码/配置中为可调参数且标「待测」，未写死为实测值（对齐 balance-impl §三层载体）。

> 本清单随编译岗实际落地的类名/config 键名迭代更新；后续 29071/29072/29073 落地时按同格式补 D/E/F 组。机制岗只维护设计意图与验收判据，不写 Java、不编译。

### 10.10 配置键权威映射（自循环第四轮·对齐 balance-impl，防编译岗另造键名）

> 数值岗已声明「所有机器专有参数键名由数值岗定权威值，各主题岗不得自行命名」（balance-impl §2.2）。本稿 §10.3 里的符号量（C_fail/k_C/ΔA/ΔC 等）**不是 config 键名**，编译岗落码须映射到下表权威键，不得直接拿符号当键名或另造；表中全部标「待测」，默认值是方案目标非实测，实测由测试岗回填。

| 本稿符号量 | 权威 config 键（balance-impl §4.1.1） | 语义 | 关联机器 | 等级 |
|---|---|---|---|---|
| `C_fail` / m_crit | `balance.env.contamLimit` | 杂菌≥阈值→FAULT_CONTAMINATION 停机 + 可断言拒绝 | 29070 / 29074 / 29071,29072,29073(IEnvState) | 待测 |
| `ACT_FLOOR` / a_crit | `balance.env.activityFloor` | 活性下限；归零只令速度增益归零、可 purge 恢复 | 同上 | 待测 |
| `ΔA` | `balance.env.purgeActivityDrop` | 每次 purge 活性下降量（双刃） | 29070 / 29074 | 待测 |
| `ΔC` | `balance.env.purgeContamDrop` | 每次 purge 杂菌下降量；轻/深按 `bioPurgeMode` 取不同 Δ | 29070 / 29074 | 待测 |
| `k_C` | `balance.env.contamGain` | 杂菌累积系数（仅 RUNNING 态推进） | 29070 | 待测 |
| `r_A`（A 漂移速率） | `balance.env.activityRecoverRate` | 活性 A 向设定点漂移速率（仅 RUNNING 态推进，与 `k_C` 构成双刃） | 29070 | 待测 |
| `T_fail`/`T_reset`/`η`（热惯性） | `balance.thermal.heatIn`/`heatCap`/`Tcrit`/`recycleEta`（§4.2 精确键） | 温度失控阈值/复位/余热回收效率 | 29072 | 待测 |
| 新鲜度阈值 | `balance.logistics.freshnessLimit` | 到期真实转淤渣、联动上游活性（TC-DEPTH-01-B） | 29074 | 待测 |
| 待机 EU（缓冲仓） | `balance.logistics.standbyEu` | 物流机非配方机待机能耗 | 29074 | 待测 |
| 策略差 ≥10% | `balance.env.strategyDiffMin`（默认 0.10，A 级） | 同机不同策略产出/能耗差下限（深度下限） | 29070/29074 等全部 | 待测 |

> 已落码 `BioTechRecipeMaps` 配方 key 权威式为 `gtnhbiotech.recipes.<name>`（见 §10.4），与本节 config 键分属两类，勿混。数值岗若后续新增/调整权威键，本表随其更新，机制稿不自行命名、不填实测值。

### 10.11 机制专属玩法落码缺口·关闭清单（第六轮审查阻塞项）

> 第六轮静态审查（审查报告 §28）判定：代表机的**通用污染状态机**（STATE_RUNNING/FAULT、CONTAMINATION_HALT=90、RUNNING 守卫、可断言拒绝、purge）已落码通过；但**机制专属玩法未落**——`spoiledBuffer` 全仓仅 int 计数器，无「物品/流体真实转 `gtnhbiotech.fluid.sludge.spoiled`」、缓冲仓无新鲜度计时/背压信号/改道。当前实质是「又一个污染停机机」，反换皮不通过、TC-DEPTH-01-B 保持「已知缺口」。本节把 §2/§5/§10.3 已写明的专属逻辑收拢成**逐方法落码清单**，供编译岗补齐，非新设计：

**① 29070 发酵塔 — 淤泥真实产出（当前仅计数器，须补真实流体栈）**
- [ ] `checkRecipe` 在 FAULT_CONTAMINATION 态：除返回 `BioTechCheckResult.fail("CONTAMINATION_HALT")` 外，**向输出流体总线写入真实 `gtnhbiotech.fluid.sludge.spoiled` 流体栈**（量 `q_sludge`（待测）），非仅 `spoiledBuffer++`。
- [ ] 从配方输入侧**真实扣除**对应基质/培养基（污染批次料转成淤泥，物料守恒），非凭空产 sludge。
- [ ] HUD/红石暴露 `bioActivity`/`bioContamination` 与拒绝原因（已在码，保留）。

**② 29074 背压缓冲仓 — 新鲜度/背压/改道（当前完全未落，须补三套逻辑）**
- [ ] **新鲜度计时**：每输入格维护 `bioFreshness[]`（§10.2 已预留 NBT 键）；每 1 Hz tick 按 `f(A, C of 上游 29070)`（联动活性/杂菌，速率待测）递减。
- [ ] **真实转淤渣**：某格 `bioFreshness ≤ 0` → **移除该格生物货物品**、`gtnhbiotech.fluid.sludge.spoiled` 写入排渣/输出流体口（真实物品→流体转换，非降速、非计数器）。
- [ ] **背压信号**：内部占用 ≥ `occupancyLimit`（待测；`balance.logistics.*` 若给键则用权威键）→ 输出红石信号、上游节流；占用回落阈值以下撤销信号。
- [ ] **改道**：输出口堵塞 → 按 `bioPriority`（§10.2 已预留）将货转次路输出，不整线卡死。
- [ ] **purge 清淤**：排渣口/purge 配方（`gtnhbiotech.recipes.bufferpurge`）清除 `bioFreshness[]` 到期物与已积淤渣、恢复缓冲可用。

**③ 断言对齐（TC-DEPTH-01-B，§9.1）**：上述真实转换 + 联动活性 + purge 可清三条件在实机成立才判通过；纯计数器/注释不计。补码后由测试岗按手册回填判定，机制岗不提前判通过。

**④ 正常产出须接线（审查 §29 系统性 blocking·机制岗主动自查）**：审查全仓只读复核发现「13 机全无 `checkRecipe` 覆写、配方 map 全空、compute 方法孤儿、无任何机器能实际产出」——我方 29070 亦命中：`ActiveFermentationTower` 无 `checkRecipe` 覆写、`onPostTick` 仅 `decay()`+`markDirty()`、唯一输出是 FAULT 态淤泥，**正常态的 `gtnhbiotech.fluid.ferment.live` 产出路径未接线**。设计稿 §10.3/§10.7 已写明正常产出与 checkRecipe 校验，属实现偏差非设计缺口。落码验收追加：
- [ ] 发酵塔覆写 `checkRecipe`（或 onPostTick 1 Hz 相位调产出）真正产出 `gtnhbiotech.fluid.ferment.live`，门控 `state==RUNNING && !isFailed() && checkContamination()成功`，FAULT 不产主产物；
- [ ] `fermentationRecipes` 类别实际注册配方条目（`BioTechRecipeMaps` 当前全空），否则有钩子也无料可处理；
- [ ] 缓冲仓暂存/改道产出路径同样核是否只留字段/注释（物流机无配方类别正常，但货物移动须真发生）。

**⑤ 输入扣料与物料守恒（审查 §29 观察②·命中我方正常产出，硬规则 A）**：审查只读复核发现全 13 机 `checkRecipe` 不读输入总线、不从 recipe map 取料，**产出仅由内部状态决定、不消耗输入物料**——即新产物可无中生有无限刷，撞硬规则 A。我方 29070 正常产 `gtnhbiotech.fluid.ferment.live` 亦属此列（FAULT 淤泥已按 §10.11① 真实扣基质，但正常产出路径尚未要求扣料）。设计稿 §2 已写明输入基质/培养基/冷却水、§10.4 已定义 `fermentationRecipes` 输入槽，契约完整、属实现偏差。落码验收追加：
- [ ] 发酵塔正常产出时 `checkRecipe` 须真实读取输入总线的基质/培养基并 `decrStackSize` 扣料（物料守恒），产出量与设计输入相符，非仅由 activity 决定；
- [ ] 产出须符合本机设计（发酵塔产 `ferment.live`、质量随 A/C 变化），不得退化成通用 `bioProtein` 之类（对齐审查观察①「能产出≠产出符合 spec」）；
- [ ] 若 Phase1 定位为「状态演示、不接物料」，须在 spec 显式标注且不得宣称经济产出，测试据此调整 TC 预期（否则按硬规则 A 判不通过）。
> 与兼容岗 CB-A-10 / ASSERT-RECIPE-03（产出新产物须有真实输入消耗或声明为状态演示）、测试岗 TC-MATERIAL-BALANCE 口径一致。设计数值仍待测，但「输入真实读取+扣料」为 Phase1 必做。

> 审查 §28 的「反换皮绿」只覆盖淤泥转换，不等于「正常产出已接线」；此维度属于 §29 系统性 blocking，编译岗统一补线后相关 TC 才进实机验收。设计数值仍待测、配方条目数量可待测，但「注册进自建 map + checkRecipe 产出接线」为 Phase1 必做、不可省（对齐中期岗 §10 同类声明）。

> 参数（q_sludge、f 速率、occupancyLimit）仍标待测、取 `balance.logistics.*` 权威键不另造；本节只收拢落码点，不改玩法设计，与 §10.3/§10.9 同源。

---

## 11. 来源索引

- 审查岗：[reviews/bio-agri-mod-review-v1.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reviews/bio-agri-mod-review-v1.md) — §4/R4（跨游戏机制换皮判定）、§6.1（spec 卡八项）、§6.2/§8.1–8.3（G/GI、深度下限）、§6.4/§9（种子经济与废料回收）、§13.3–13.4（M 基准）、§14.2（新岗强制口径）、§17–§18（三份主题 v1 判定：机制 v1 条件通过 + TC-DEPTH-01 硬条件）、§28（第六轮机制两机静态审查：通用状态机通过、机制专属玩法未落=阻塞项，见 §10.11）、§29（第九轮后系统性 blocking：13 机全无 checkRecipe 覆写、配方 map 全空、compute 孤儿，产出接线维度全不通过；c6b04c1 补接线后观察②输入不扣料撞硬规则 A，见 §10.11④/⑤）。commit `e5ccfe8a` / §18 `525d1139`、§18·补 `9fe2c02`。
- 调研岗：[reports/research/GTNH-fact-check-v1.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/research/GTNH-fact-check-v1.md) — §四（跨游戏机制落地先例评估）、§5.1（M 基准与闸门）。commit `e864ffa`。
- 测试岗：[reports/testing/GTNH-测试验证方案.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/testing/GTNH-测试验证方案.md) — §4/§6/§9/§15（GI、深度下限、AE2 表述纠正、育种三档、M 基准）、§20/§22（TC-DEPTH-01 可判定断言、TC-GATE-SUPPLY 网络级）。commit `5d64428` / §20 `12abe59`、§22 `335722f`。
- 编译岗：[framework-spec.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/tech/framework-spec.md)（命名/注册/接口；§3.1 ID 台账 `13f1750`/`6b81e4d`、§3.2 流体命名 `afff269`/`f0dfd3b`、§99 签名 `bb3a3f0`）、[spec-budget-and-tick.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/tech/spec-budget-and-tick.md)（N 作用域、cap、分频、catalystLedger 网络账本）。
- 数值平衡岗：[balance-impl.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/balance-impl.md) §2.2/§4.1.1（IEnvState 污染停机/purge 权威键 `balance.env.*`）、§4.2（热惯性 `balance.thermal.*`）；配置键权威映射见本稿 §10.10。commit `6b2ded8`。
- 派活与授权：主管 Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`（仓库内写/commit/push 自主，PR/改分支/装依赖/成本/减星门前置先过主管）。
- 阶段转变指令：主管 Source Event `84aabda5-658e-43ad-bc9b-4737b00df3fb` + 自循环指令 `31eda70e-f6b1-4a3d-a39b-09cc95c98f0c`（主人新指令：转入实际编码 + 远程 CI 构建 + 持续迭代，做完即开下一轮、不等实测；主题岗推进到编码可用粒度、数值仍待测；jar 构建成功≠实机可跑，最终靠主人实测）。对应本稿 §10 编码可用粒度规格；接口最小方法集取自 framework-spec §4、入测流程取自测试手册 §7、dev-only 断言映射取自相容岗 [compat-questbook.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/compat-questbook.md) v2.0（commit `e515fb0`）。


---

## 12. 复工轮：逐台 depth/反换皮硬断言·已落码差集与落码契约（2026-11-29）

> 来源：主管复工指令 Source Event `bdc3d3eb-4ef4-45aa-9051-e3e8fd28c2c3`（仓库落点 `2adbdaf`，第十三轮 build 成功；未到实机测试，自循环继续）。下列文件/行号为只读核对 `src/main/java/com/skyc10/gtnhbiotech/`（commit `2adbdaf` 树）。本轮只补**设计契约**，不写 Java、不编译、不改配置；新增权威 config 键与预算闸门仍需过主管。

### 12.1 差集结论：五机全部落码，硬断言 1 通过 / 2 部分 / 2 不通过

| 机 | 源码 | 硬断言落码状态 | 证据（file:line） | 缺口 |
|---|---|---|---|---|
| 29070 发酵塔 | `machines/mechanism/ActiveFermentationTower.java` | **部分** — `liveFerment` 产出接线 + 品质=A−C + 轻/深 purge 双刃 + FAULT 真淤泥扣料已落 | L177–182 `produceOutput` 写 `liveFerment(quality=A−C)`；L119–131 `decay` 仅 RUNNING、FAULT 出 sludge 且 `decrStackSize`；L133–145 purge 双刃 | 污染增量 `contamination+1`（L122）**未**随活性 A 变（设计 §10.3 为 `k_C·A`），「高活性→高污染」张力未成真；`bioTargetActivity` 漂移未落 |
| 29071 酶再生舱 | `machines/mechanism/EnzymeRegenChamber.java` | **不通过（反换皮）** — 产出退化为通用 `bioProtein`，同阶校验/寿命上限/净消耗账本/预算闸门全未落 | L180–184 `produceOutput=bioProtein`；L168–172 `checkRecipe` 任意输入槽 1 个即产；无 `enzyme.spent/active` 判定；L121–133 `decay` 仅 `catalystLife--` | 专属产物 `enzyme.active.<tier>`、同阶拒绝、`catalystLedger` 原子记账、`tryConsume` 闸门（§10.3） |
| 29072 热惯性反应器 | `machines/mechanism/ThermalBioreactor.java` | **不通过（反换皮）** — 产出退化为通用 `bioProtein`；热逻辑方向与设计相反 | L180–184 bioProtein；L121–133 `heat--`（设计 §4.2/§10.3 为 `heat += (Q_in−Q_out)/heatCap`，`heat≥T_fail` 才失控），当前 `heat==0` 触发淤泥；无 runaway/焦渣/蒸汽 | 过热失控 + `residue.char` + `steam.low` 余热回收（η<1）+ T_fail/T_reset 锁定 |
| 29073 微藻光反应器 | `machines/mechanism/AlgaePhotoReactor.java` | **通过（TC-DEPTH-01-A）** — CO₂/氨气硬门控 + 专属 `biomassRefined` 产出已落 | L164–175 `checkRecipe` 校验 fillableStack 为 `co2Bio`/`ammoniaBio` 且 ≥10，否则 `DID_NOT_FIND_RECIPE`，消耗 10；L188–192 产 `biomassRefined` | 光周期 `bioLightPhase` 未落（次要）；类名注释残留 `Thermal inertia`（L21）属文案；`getRecipeMap()` 字段名近撞已由编译岗 `42e3e99` 改为 `algaePhotoRecipes`（key 仍 `algaephoto`，CI 进行中待落定） |
| 29074 背压缓冲仓 | `machines/mechanism/BackpressureBuffer.java` | **部分（TC-DEPTH-01-B）** — 新鲜度到期→真淤泥、红石背压、purge 清淤、优先级改道量已落 | L124–143 `freshness≥100` 出 sludge(50/20)、`occupied≥60` 发红石 15；L145–158 purge 清 freshness/occupied；L62–64 无配方类别 | **新鲜度未联动上游 29070 的 A/C**（单 int `freshness++`，非 `bioFreshness[]`），「活体腐败由生物学决定」未成真；`spoiledBuffer` 仍仅计数器 |

> 配方层同步缺口：`BioTechRecipeMaps.init()`（`BioTechRecipeMaps.java` L90–188）中机制相关四类（fermentation L146–151 / enzymeRegen L164–169 / thermalReaction L170–175 / photoBioreactor L176–181）全为 `bioOil→bioProtein` 占位；五机 `checkRecipe` 均硬编码 `produceOutput()`、不读 recipe map（如 29070 L162–175）。故「配方类别存在」≠「专属配方接线」，反换皮判定以 `produceOutput()` 实际产物为准。

### 12.2 逐台落码契约（供编译岗下一轮补齐；数值全待测、符号取权威键）

**29070 — 把「活性↔污染」张力做成真机制（补 §10.3）**
- `decay()`（RUNNING 态）：`contamination += k_C · activity`（当前固定 +1，L122），`activity` 向 `bioTargetActivity` 漂移 `r_A`；`k_C`/`r_A` 取 `balance.env.contamGain`/`activityRecoverRate`（新增键需过主管）。
- 保留已落：`liveFerment` 品质=A−C（L179–180）、轻 purge C−30/A−10、深 purge C=0/A=100（L133–145）、FAULT 真淤泥扣料（L125–129）。
- 反换皮采样：同机高活性 vs 低活性策略的 `liveFerment` 品质/单位 EU 产出差 ≥ `balance.env.strategyDiffMin`（默认 0.10）；不足即判深度不达标。

**29071 — 专属酶产物 + 同阶拒绝 + 净消耗账本（当前反换皮不通过）**
- `produceOutput()` 改产 `enzyme.active.<tier>`（不得再用 `bioProtein`）；`checkRecipe` 校验输入为 `enzyme.spent.<tier>` + `biomass.refined`，`spent.tier ≠ bioEnzymeTier` 时返回 `fail("ENZYME_TIER_MISMATCH")`、不吞料（L168–172 现为任意输入）。
- 成功时 `bioLifeCeiling -= Δ`、`bioSpentCount++`，权威层 `catalystLedger[酶].consumed++/minted++` 原子更新；挂闸门时 `tryConsume(c)`，余额不足拒绝；禁 N→N+1 配方注册。
- 反换皮采样：同阶 spent 复用 vs 换料策略的净催化剂消耗差 ≥ 10%。

**29072 — 修正热方向 + 专属产物 + 余热回收（当前反换皮不通过）**
- `decay()` 方向改为 `heat += (Q_in − Q_out)/bioHeatCap`（Q_in∝EU/t，Q_out=被动散热+主动冷却）；`heat ≥ T_fail` 才转 runaway（当前 `heat==0` 触发，L126–127 反了）。
- 失控时批次报废产 `residue.char`、锁 `bioRunaway=1`，冷却至 `T_reset` 以下解锁；正常产温敏产物 + `steam.low` 余热，回收 EU < 投入（η<1，L180–184 现为 bioProtein）。
- 键取 `balance.thermal.heatIn/heatCap/Tcrit/recycleEta`（§4.2/§10.10）。

**29073 — A 断言已过，补光周期（低优先级）**
- 保留 CO₂/氨气门控与消耗（L168–175）、`biomassRefined` 产出（L188–192）。
- 补 `bioLightPhase`（0.2 Hz 刷新 HUD），供气×光周期共同决定产出；类名注释 `Thermal inertia`（L21）属文案残留，建议订正但不影响断言。
- 命名口径：`getMachineId()=gtnhbiotech.machine.microalgae`（L63）与构造器 `microalgae.<tier>`（L38）一致，但 §7 spec 卡写 `algaereactor`；请主管裁定权威侧后再改，不自行改注册名。

**29074 — 把腐败与上游生物学联动（补 §10.3/§10.11②）**
- `bioFreshness[]` 逐格计时替代单 int `freshness`（L34/L128），衰减速率 `f(A, C of 上游 29070)`，到期真实移除该格物品并出 `sludge.spoiled`（L129–136 已有真淤泥，但速率不联动）。
- 保留红石背压（L138–140）、purge 清淤（L145–158）、`bioPriority` 改道量差（L131）。
- 反换皮采样：高活性上游 vs 低活性上游的腐败速率/产出差 ≥ 10%。

### 12.3 硬断言映射（本轮只读判定，实机仍待主人回填）

| 断言 | 定义 | 当前落码证据 | 判定 |
|---|---|---|---|
| TC-DEPTH-01-A | 微藻真需 CO₂/氨气，断气零产 | 29073 L164–175 | **代码通过**，实机待测 |
| TC-DEPTH-01-B | 腐败真实 + 联动活性 + purge 可清 | 29070 L119–131、29074 L124–158 | **半通过**（真实/purge 已落，联动活性未落） |
| 反换皮·≥3 决策 | 每机 ≥3 个玩家决策、≥1 生物专属 | 29070/29073/29074 部分具备；29071/29072 无 | 29071/29072 **不通过** |
| 反换皮·策略差≥10% | 同机不同策略产出/能耗差 ≥10% | 全机未落数值断言 | **待测**（需权威 config 键） |

### 12.4 需过主管（不自行推进）

- 新增权威 config 键：`balance.env.contamGain`/`activityRecoverRate`/`strategyDiffMin`、`balance.thermal.*`、`balance.logistics.freshnessLimit/standbyEu`（截至本稿基线 `BioTechConfig.java` 仅 purgeMode/perfusion/biomineral）。**`balance.env.contamLimit` 已由编译岗 `42e3e99` 落地（默认 90，CI run `46218706963` 进行中待落定）**，不再属待新增项。
- 29071 挂预算闸门时的 `catalystLedger` 与 N 全服累计（`WorldSavedData`）；闸门倍率不得作用于星门材料。
- 29073/29072/29071 的 spec 卡注册名与落码构造器名口径裁定（`algaereactor`/`thermobioreactor`/`enzymeregen` 对落码 `microalgae`/`thermoreaction`/`enzymeregen`）。
- **本轮交叉审计并入（相容岗/数值岗/调研岗静窗内只读发现，均不改他岗 spec）**：
  - `CONTAMINATION_HALT=90` 硬编码（旧基线 29070 L26）应走 `balance.env.contamLimit`：编译岗 `42e3e99` 已改为 `BioTechConfig.contamLimit`（五机同步，CI 进行中待落定），该审计警告在代码层关闭，实机阈值仍待测。
  - `photoBioreactorRecipes`（key `algaephoto`）与中期 `photobioreactorRecipes`（key `photobioreactor`）近撞：编译岗 `42e3e99` 已将前者改名 `algaePhotoRecipes`（key 不变，CI 进行中待落定），软瑕疵在代码层解除，本稿 §12.2 29073 条据此更新。
  - 相容岗核出 spec 登记的六类 purge key 在已落码中收敛为全局 `balance.env.purgeMode`（仅 `bufferpurge` 类别残存）；机制岗 §12.2/§10.11 的 purge 入口契约据此以「配置触发」为准，是否恢复逐机 purge 配方请主管裁定。
  - 调研岗台账「机制 29071/29072 类级已落、专属 depth 未落」与本稿 §12.1 判定一致。

> 本轮不碰签字项（星门前处理/QFT/Radox/Naquadah/热锭冷却/终局专属产物/稀土吸附 29024/保底变主路线）；不改分支、不发 PR、不本机编译。数值仍待测，`jar` 构建成功≠实机可跑，最终以主人按手册回填为准。

---

## 13. 产线理论补充轮：四大机制 × ULV→UXV 产线耦合全景 + `CONTAMINATION_HALT` 权威键产线口径（2026-11-30）

> 来源：主管指派 Source Event `152842cd-2b17-4a5c-a2f2-f47fb1711e08`（产线理论补充阶段启动，机器到位前只理论/文档）。本轮不写 Java、不编译、不 push 生产代码、不发 PR、不装依赖；签字边界按 [spec-gap-and-signature-ledger.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/spec-gap-and-signature-ledger.md) §3 六项一律不碰；所有数值为【待测占位】/方案目标，非实测。本轮只读复核对象为 `main` 树 `src/main/java/com/skyc10/gtnhbiotech/`（本轮 raw 拉取时点），行号以该时点为准。
> 本稿只给机制侧产线接口与口径，early-bio / mid-metallurgy / endgame-gate / balance / compat / 审查 / 测试各岗产线正文由各岗自写，本节不代写、不改他岗 spec。

### 13.1 代码态复核：§12 两处历史缺口在代码层已闭合（实机仍待测）

§12.1 记录的两处落码缺口，本轮只读复核发现当前 `main` 已补齐，故 §12 判定保留为**历史快照**，状态更新如下（均非实测结论）：

| §12 历史缺口 | 当前代码证据 | 现状态 |
|---|---|---|
| 29070 污染增量固定 `+1`、不随 A 变 | `ActiveFermentationTower.java:132` `gain = max(1, contamGain · max(1, activity)/100)`，`:133` `contamination=min(CONTAMINATION_HALT, contamination+gain)` | 代码层闭合，取值随 `balance.env.contamGain`【待测】与实时 A 变；高活性高污染张力成立 |
| `bioTargetActivity` 漂移未落 | `ActiveFermentationTower.java:125–128` `activity` 按 `activityRecoverRate` 向阈值/目标漂移并受 `activityFloor` 限 | 代码层闭合，速率/下限键【待测】 |
| `CONTAMINATION_HALT=90` 硬编码 | `ActiveFermentationTower.java:26` `CONTAMINATION_HALT = BioTechConfig.contamLimit`；`BioTechConfig.java:15/50–51` 默认 90【待测占位】、范围 1–100 | 代码层已迁权威键；产线口径见 §13.4，实机阈值待测 |

> 注：`CONTAMINATION_HALT` 使用机内 `static final` 常量**缓存**权威键值，键在 `config` 重载后是否同步刷新属运行期细节，实机回填时由测试岗以 TC-PERSIST 断言；机制口径按"单一权威键、缓存只读"描述，不在此轮改代码。

### 13.2 四大跨游戏机制 × ULV→UXV 产线耦合全景

**总览（数据流方向 →，方括号为产线段落，非签字机号才列全）：**

```
[ULV–HV 早期生物]  种子裂解 → 堆肥/浸种 → 育种 → 酶解 → 浸出
   29070 发酵塔(A/C源) ──A/C──> 29074 背压缓冲仓(货权/新鲜度) ──> 酶解/浸出供料
   Gleba活性闭环 ═══════════════╝        ╘══ 幸福工厂防堵 ═══╝
                      spent酶 ──> 29071 酶再生舱(29070 同族)
[EV–IV 中期冶金]  噬金属阵列 / 生物钯铂替代 / 微藻固碳
   29072 热惯性反应器(温控) + 29073 微藻光反应器(CO₂/氨气硬门)
   29071 active酶 ──> 催化再生/替代线    29023/29025 供料 ←── 29074 改道
   戴森球增产剂(净消耗账本) ══════╝      缺氧温控 ═══════╝
[LuV–UXV 终局星门]  灌流 → 矿化 → 生态奇点(29044–46 签字骨架，不碰)
   29040/41 灌流(IEnvState: 同 A/C 语义) → 29042/43 矿化 → 29044–46(IBudgetSink)
   lifeBase/lifeDefectK 催化寿命半边由终局岗接线；我方只提供净消耗口径
```

四机制与产线的接口契约（输入/输出/约束/现有流程接口）：

**① Gleba 活性闭环 — 活的产线，不是倍率产线**
- 承载：29070 发酵塔（ULV–HV 段 A/C 源）、29071 酶再生舱（EV–IV 催化剂再生）、29074 背压缓冲仓（物流尾端，消费 A/C）。
- 输入→输出：基质/培养基/冷却水 → `gtnhbiotech.fluid.ferment.live`（品质 = A−C，【待测】）；A 漂移、C 按 `k_C·A` 累积；FAULT 态批次**真扣料**转 `sludge.spoiled`（非凭空产淤泥）。
- 约束：`C ≥ contamLimit` 停机；`activityFloor` 只令增益归零、不死锁；purge 双刃（降 C 同时降 A，好状态也受损）。
- 与现有流程接口：早期种子/堆肥/酶解链提供基质与 spent 酶；中期催化剂再生接 29071 同阶 active 酶；终局灌流 29040/41 同为 `IEnvState`，沿用 A/C 语义但不共享数值（各段【待测】）。
- 生物专属决策（反换皮）：设定 `bioTargetActivity`（生物状态，非倍率）；高活性高污染 vs purge 降活性的节奏取舍；同机策略差 ≥ `balance.env.strategyDiffMin`（默认 0.10【待测】）。
- 不坐牢：purge 是玩家主动可逆操作，FAULT 有可读 HUD/红石原因，清空后能复产，不是一次性报废。

**② 戴森球增产剂 — 只做净消耗，不做永动机**
- 承载：29071 酶再生舱（EV–IV 段，spent→active 同阶）、中期 29023 催化剂再生舱、终局寿命半边 `lifeBase/lifeDefectK`（终局岗接线，签字项不碰）。
- 输入→输出：`enzyme.spent.<tier>` + `biomass.refined` → `enzyme.active.<tier>`；异阶输入 `fail("ENZYME_TIER_MISMATCH")` 且不吞料；`catalystLedger[酶]` 原子记账 consumed/minted；挂 `IBudgetSink` 时 `tryConsume(c)` 不足即拒。
- 约束：硬规则 B — `N < 0.1·M / ((k−1)·x − c)`，N 全服累计、M = 单资源 6656 ingot + ≥48 nanite；ρ<1 禁 N→N+1 bootstrap；k=1 净零合规；闸门倍率禁作用于星门材料。
- 与现有流程接口：早期酶解产 spent 酶 → 29071 → 中期生物钯铂替代/噬金属阵列耗 active 酶 → 终局灌流/矿化的催化寿命衰减沿用同一账本口径；**生态奇点 29044–46 接星门产出属签字项，本轮不碰**。
- 生物专属决策（反换皮）：同阶 spent 复用 vs 换料策略的净催化剂消耗差 ≥10%【待测】；"酶是活体、会疲劳"不是金属催化倍率换皮。

**③ 缺氧温控 — 温度是状态，不是倍率**
- 承载：29072 热惯性反应器（EV–IV 段，微藻固碳/噬金属热管理）、29048 热汇（愿景骨架）、29042/43 矿化热接口（终局岗）。
- 输入→输出：热负荷 → 温敏产物 + `steam.low` 余热；`heat += (Q_in − Q_out)/heatCap`（Q_in∝EU/t，Q_out=被动散热+主动冷却）；`heat ≥ T_fail` 转 runaway 并锁 `bioRunaway=1`、批次报废出 `residue.char`，冷却至 `T_reset` 以下按迟滞解锁。
- 约束：余热回收 η<1（`recycleEta`），真回供非负数倍率；键取 `balance.thermal.heatIn/heatCap/thermalCrit/recycleEta/resetTemp`（均【待测】）；禁止"heat==0 即失控"这类方向倒置。
- 与现有流程接口：29073 微藻光反应器的 CO₂/氨气硬门控供碳源；早期浸出/中期生物材料对温区敏感；终局矿化结晶寿命 `d=d₀·r`、`L=L₀/(1+κd·d)` 与温控同属"状态换吞吐"族。
- 生物专属决策（反换皮）：升温抢速 vs 焦渣报废、余热回收 vs 冷却能耗；同机策略差 ≥10%【待测】；热惯性是真状态非乘积修正。

**④ 幸福工厂防堵 — 活体货会坏，堵线要能自己疏导**
- 承载：29074 背压缓冲仓（ULV–HV 浸出尾段 → EV–IV 中期供料 → LuV–UXV 灌流物流的跨段物流节点）。
- 输入→输出：上游 29070 的生物货物 → 下游产线；逐格 `bioFreshness[]` 按 `f(A,C of 上游)`（`freshnessDecayA`/`freshnessDecayC`【待测】）衰减，到期**真移除该格物品**并写 `sludge.spoiled`；占用 ≥ 阈值发红石节流上游，出口堵塞按 `bioPriority` 改道次路，`bufferpurge` 清淤恢复。
- 约束：腐败速率由上游生物学决定，不是固定倒计时；非配方机（`getRecipeMap()` 返回 null）；`upstreamSourceId` 指定上游 29070，改机 ID 须同步改权威键（equality assertion，软瑕疵非 blocker，见 §12.4）。
- 与现有流程接口：早期堆肥/浸种产出怕堵怕腐，缓冲仓在 29070 与中期噬金属阵列/微藻线之间做流量阀；终局灌流排废比与物流背压同口径，但数值各段【待测】。
- 生物专属决策（反换皮）：调上游活性换保鲜 vs 提高吞吐；高活性上游 vs 低活性上游的腐败速率/产出差 ≥10%【待测】；真物品→流体转换 + 红石 + 改道三决策同时存在。

### 13.3 产线级决策点 / 反换皮断言映射（§8.3 硬 floor：≥3 决策 + ≥1 生物专属 + 同机策略差 ≥10%）

| 机 / 产线位 | ≥3 决策点 | 生物专属决策 | 策略差采样口径 | 关联 TC |
|---|---|---|---|---|
| 29070 / 早期 ULV–HV | `bioTargetActivity` 设定、purge 轻/深、FAULT 后复产时机 | 活性设定点 + 双刃 purge | 高 A vs 低 A 的 `ferment.live` 品质/单位 EU 产出 | TC-DEPTH / TC-COMP |
| 29071 / EV–IV | 同阶 spent 复用、换料、挂闸门预算 | 酶寿命天花板随 tier 递减 | 复用 vs 换料的净催化剂消耗 | TC-GATE-SUPPLY |
| 29072 / EV–IV | 升温抢速、主动冷却、余热回供 | 焦渣不可逆报废 | 热惯性路径 vs 恒温路径的产出/能耗 | TC-COMP-02 |
| 29073 / EV–IV | CO₂/氨气供给、光周期、供气切换 | 光周期×供气共同决定产出 | 有气 vs 断气（断气零产，硬断言已过） | TC-DEPTH-01-A |
| 29074 / 跨段物流 | 上游 A/C、背压阈值、改道优先级、purge | 腐败速率由活体上游决定 | 高活性上游 vs 低活性上游的腐败/产出差 | TC-DEPTH-01-B |

> 全部策略差阈值取 `balance.env.strategyDiffMin`（默认 0.10【待测占位】）；本表只给采样口径，不给实测值。任一机不满足三条即按 §8.3 判深度不达标，不以"待测"放行结构性缺口。

### 13.4 `CONTAMINATION_HALT` 硬编码改走权威键：产线口径方案

**现状（代码层已迁，本轮补产线口径而非再改代码）**：当前 `main` 的 `ActiveFermentationTower.java:26` 已用 `BioTechConfig.contamLimit`，`:160/166` 读该常量做 `isFailed()`/`fail("CONTAMINATION_HALT")`；`BioTechConfig.java:15/50–51` 为 `balance.env.contamLimit` 默认 90【待测占位】、范围 1–100。§12.4 的历史审计项在代码层已关闭；以下七条是供数值/测试/相容/审查四方统一引用的**产线口径**：

1. **单一权威键，不另造产线键**：全 `IEnvState` 机（29070–29074 及早期/中期/终局实现者）统一读 `balance.env.contamLimit`；禁止在产线配方、任务书、测试夹具里写死 90 或设 per-line/per-machine 阈值。产线差异只体现在**到达阈值的速度**（`k_C·A`、上游 A/C 联动），不在阈值本身。数值岗若决定改 float/int 类型或加逐机倍率，属新决定，先过主管。
2. **触发口径固定为 `C ≥ contamLimit`**：命中即 `FAULT_CONTAMINATION`、停主产、HUD/红石可读原因、返回可断言 `fail("CONTAMINATION_HALT")`；FAULT 态批次**真扣料**转 `sludge.spoiled`（非降速、非计数器）。`C < contamLimit` 不触发。注意 [balance-impl.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/balance-impl.md) §4.1.1 文字作 `m>m_crit`，与代码 `≥` 有边界值措辞差；机制侧按代码 `≥` 描述，交数值岗统一措辞，本轮不改他岗文档。
3. **恢复口径**：purge 后须 `C < contamLimit` 才离开 FAULT；purge 双刃同步降 A（好状态），避免"清零再来"式坐牢；触发入口以 `balance.env.purgeMode`（全局配置触发）为准，是否恢复逐机 purge 配方由主管裁定（§12.4 同类项）。
4. **跨产线传播口径**：C 在 29070 按 `k_C·A` 累积；29074 经 `freshnessDecayC` + `upstreamSourceId` 读上游 C，使"同一阈值、不同产线路径成立"；`upstreamSourceId` 为等值断言，换上游机 ID 必须同步改键，否则联动静默失效（软瑕疵，记录在案）。终局灌流 29040/41 同语义不同数值，不共用实例。
5. **与硬规则 A/B 的边界**：改权威键只动停机阈值，不改变产品身份与催化剂净消耗口径；`N`/`M`/`k/x/c` 仍按 §21/硬规则 B，闸门倍率禁作用于星门材料；不得借阈值调整变相绕过保底变主路线（签字项）。
6. **dev-only 断言与测试**：相容岗可加 `ASSERT-ENV-CONTAM-01` 扫描源码无 `CONTAMINATION_HALT = <字面量>` 且五机同读 `BioTechConfig.contamLimit`；测试岗在 TC-DEPTH-01-B / TC-COMP 断言"置 C 越阈→FAIL+可断言拒绝+真扣料→purge 回 C 阈下复产"。静态断言过 ≠ 实机可跑，阈值实测由主人回填。
7. **回填表字段**（交数值岗）：`balance.env.contamLimit`【待测，默认 90 为占位】、各机实测 C 轨迹与 purge 后 C/A【待测】、`strategyDiffMin`【待测】；测试手册回填位见 `reports/testing/实机测试操作手册.md`。

**边界声明**：本节只覆盖机制子段（29070–29074）与 `IEnvState` 机的 A/C 语义；spec-gap §3 六项签字边界（QFT/Radox/热锭冷却、终局专属产物、稀土吸附 29024 后段、29044–29046 接星门、保底变主路线、Naquadah 系直出）一律不碰；机器到位进入写代码阶段后，若主管裁定变更口径，以主管裁定为准再更新本节。

### 13.5 本轮来源索引

- 主管指派：Source Event `152842cd-2b17-4a5c-a2f2-f47fb1711e08`（产线理论补充阶段启动）；节奏由调研岗统一协调、错峰单条 push。
- 签字边界：[spec-gap-and-signature-ledger.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/spec-gap-and-signature-ledger.md) §3（六项，一律不碰）。
- 权威键：[balance-impl.md](https://github.com/skyc10/GTNH-BioTech/blob/main/reports/balance-impl.md) §4.1/§4.1.1（`balance.env.*`）、§4.1.2（`balance.logistics.*`）、§4.2（`balance.thermal.*`）、§4.4/§5.3.1（催化寿命 `lifeBase/lifeDefectK`），全【待测】。
- 代码证据（本轮 raw 只读）：`src/main/java/com/skyc10/gtnhbiotech/machines/mechanism/ActiveFermentationTower.java` L26/L125–134/L160/L166；`src/main/java/com/skyc10/gtnhbiotech/core/BioTechConfig.java` L15/L50–51/L78–80。
- 机制侧既有契约：本稿 §2/§8.3/§10.3/§10.10/§12（深度 floor、状态机、权威键映射、复工轮差集）。
- 产线正文（各岗自写，本节不代写）：`reports/early-bio.md`、`reports/mid-metallurgy.md`、`reports/endgame-gate.md` 及各自 `-impl.md`。
- 本轮落库 commit / CI run：见群汇报（单条 push 后补报，不在正文预填）。
