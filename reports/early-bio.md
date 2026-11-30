# GTNH 2.9.0 生物/农业科技线 — 早期生物岗深度设计（ULV–HV）

- **岗位**：GTNH 早期生物（ULV–HV）
- **日期**：2026-11-29
- **范围**：仅研究与设计。不写业务代码、不本机编译、不改分支、不发 PR、不装依赖；只提交本 markdown。
- **交付路径**：本仓库 `reports/early-bio.md`。
- **任务来源**：主管派活（Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`）——深挖 CropsNH 联动、堆肥发酵/浸种台、酶解炼制、生物浸出，重点做"解决杂交费事"与"种子产物品新机器"的具体机器产线设计。
- **主人计划**：全文由主管转发，审查岗 `reviews/bio-agri-mod-review-v1.md` §0 记录原始 Source Event `65e4aa49-...`/`ed8fa719-...`/`96bb1013-...`；本文按该报告 §总论/§六归纳的三方向（新机器/育种减肝/种子即原料）对齐，不另立口径。
- **编码可用实现 spec**：`reports/early-bio-impl.md`（六机类名/MTE号/registry key/接口方法/伪代码/NBT 键/编译落地顺序，供编译岗落码；数值仍待测）。

---

## 0. 继承的强制基线（不自行改，逐条对账见 §6）

| 基线 | 本文落实方式 | 来源 |
|---|---|---|
| 硬规则 A（新产物全新，或同 tier 严格劣于原版） | 全部产出用 `gtnhbiotech.` 前缀新物品/流体；复用原版物品一律"同 tier 严格更劣"并挂原版专属前置；保底路线严格劣于 `MTECropSynthesizer` | 审查 §6.1/§13.3 |
| 硬规则 B（倍率净消耗催化剂；N=全服累计；10%·M 闸门） | 早期机器不做 k>1 自复制；酶自增殖严格净消耗（产出催化价值<投入）。我方机器均**不减少星门投入**，故 10%·M 闸门不绑定，但仍守催化剂净消耗与"早期不可再生" | 审查 §2/§10/§11.1 |
| N=全服/全周目累计，权威层 WorldSavedData，本地 TE 仅 UI/快速拒绝 | 若未来某早期机器引入倍率，按三层实现；本文暂不涉及倍率机 | 审查 §11.1、编译 `spec-budget-and-tick.md` §1 |
| 保底走 `CropBreederBackend` 受控扩展，不另造平行属性系统、不外部直写三维 NBT | §3.4/§5 全部保底/浸种逻辑作为 backend 的概率偏置注入；不用 protected `addToItemMap` | 审查 §11.2/§13.5/§14.1 |
| 双指标 G 与 GI 同时过 + 反换皮（≥3 决策点、≥1 生物专属、同机不同策略差≥10%） | 每台填 §6.1 spec 卡；G 基线取原版最优（机器辅助），GI 对比同种子双档，数值标"待测" | 审查 §6.2/§8.3；测试 §6/§9 |
| 种子机器红线（消耗不返还、输入受限、产出限生物基、三维决定产出）+ 供给链三闸门 | §3.1 逐条落实 | 审查 §6.4/§9；测试 §9.5 |
| 兼容边界（并行替代设备，不改 BW/TST/GTNL 配方池，独立类别+唯一 key） | §6.5 逐条对账 | 审查 §3/§13.2/§14.2 |
| MTE ID / 命名 / 配方分类统一 | §2 提议 early 子段，须编译岗登记 + 启动期扫描，不自行定稿 | 编译 `framework-spec.md` §3；审查 §15.1 |

> **边界声明**：本岗范围止于 HV。UIV~UXV（星门辅助、生态奇点等）属终局星门岗；"帮减星门前置"仍需主人签字，本文只做方案、不涉及。任何需要发 PR / 改分支 / 装依赖 / 成本支出的动作先过主管。

---

## 1. 总览：两条闭环产线（本文的核心交付）

两条产线共享一台"种子裂解机"作为枢纽，把**杂交废料变资源**，同时反哺育种减肝——这正是审查 §6.4 判定"通过且优先做"、调研 §2.4 推荐的设计。

```
【产线 A · 减肝闭环（方向②：解决杂交费事）】
失败/高属性种子、杂草、作物残渣
   │
   ├─→ 堆肥发酵仓 ──→ 堆肥/有机肥 + 营养液 + 沼气
   │                        │                 └→ 供能/并网
   │                        └→ 营养液 ─┐
   └─→ 种子裂解机 ──→ 菌株载体(催化剂) ─┤
                                        ▼
                              浸种台（目标性状概率偏置）
                                        │
                                        ▼
                     育种加速舱（CropBreederBackend 受控扩展）
                     单项 +1 / 软上限 28 / 严格劣于 Synthesizer
                                        │
                                        ▼
                                达标种子 → 目标作物 → 回到裂解/发酵

【产线 B · 种子即原料（方向③：种子产物品新机器）】
杂交失败但高属性种子 / 达标性状种子
   │
   ▼
种子裂解机（Gain→产量, Growth→速度, Resistance→催化寿命/耐污）
   ├─→ 生物油 / 蛋白粉 / 纤维浆（新生物基材料）
   ├─→ 菌株载体 ──→ 回流产线 A 的育种加速舱/浸种台（催化剂）
   └─→ 残渣 ──→ 酶解炼制釜 ──→ 平台化学品；或 → 堆肥发酵仓
```

**为什么先做产线 B**：它同时缓解方向②的肝度（把反复选育产生的"失败高属性种子"变成有价资源，降低 `G` 的 `R` 重复度与浪费感），且审查 §6.5 明确方向③"通过（优先做）"、建议提到 Phase1 最前面。

---

## 2. 机器清单与分层（MTE/命名/配方分类提议，须编译岗登记）

| 机器 | 中文名 | tier / Phase | 实现接口 | 配方类别（`BioTechRecipeMaps`） | 产出性质 |
|---|---|---|---|---|---|
| SeedCracker | 种子裂解机 | LV–HV / Phase1 首台 | `IBioMachine` + `ISeedProcessor` | `seedCrackingRecipes` | 全新生物基材料 |
| CompostFermenter | 堆肥发酵仓 | ULV–LV / Phase1 | `IBioMachine` + `IEnvState` | `compostRecipes` | 新肥料/营养液 + 沼气 |
| SeedSoaker | 浸种台 | ULV–LV / Phase1 | `IBioMachine` + `IBreedingModifier` | `soakingRecipes` | 浸种标记（非新属性系统） |
| BreedingAccelerator | 育种加速舱 | LV–HV / Phase1 | `IBioMachine` + `IBreedingModifier` | `breedingBoostRecipes` | 达标 CropsNH 种子（合法 NBT） |
| EnzymeRefinery | 酶解炼制釜 | MV–HV / Phase1~2 | `IBioMachine` + `IEnvState` | `enzymaticRecipes` | 新生物基平台化学品 |
| BioleachVat | 生物浸出槽 | HV / Phase2 | `IBioMachine` + `IEnvState` | `bioleachRecipes` | 新生物基浸出浓缩物（严格更劣，禁星门材料） |

- **命名**：机器 `gtnhbiotech.machine.<name>.<tier>`；物品 `gtnhbiotech.item.<name>`；流体 `gtnhbiotech.fluid.<name>`；翻译键、配方类别按编译岗 `framework-spec.md` §3.2。
- **MTE ID**：提议在编译岗预留段 `29000–29999` 内划 early 子段 `29000–29019`（裂解机/发酵仓/浸种台/育种加速舱/酶解釜/浸出槽各按 tier 展开）。**此为提议，不自行定稿**：须编译岗在 `registry/BioTechMTEIDs` 登记，并按审查 §15.1 在 BASE 档启动扫描全包 ID 占用，重复即换段。
- **来源**：编译 `framework-spec.md` §3.1–3.4、§4；审查 §15.1。

---

## 3. 逐台 spec 卡（字段按审查 §6.1 八项 + G/GI + 测试用例钩子）

### 3.1 种子裂解机（SeedCracker）— 方向③枢纽，优先做

| 字段 | 内容 |
|---|---|
| 名称/tier/阶段 | SeedCracker，LV–HV，Phase1 首台 |
| 输入→输出 | 输入：达标性状或杂交失败高属性 CropsNH 种子（经 `CropsNHUtils.getSeedData` 读三维；**不返还种子**）；输出：`gtnhbiotech.item.bioOil`（生物油）、`gtnhbiotech.item.bioProteinMeal`（蛋白粉）、`gtnhbiotech.item.bioFiberPulp`（纤维浆）+ 微量 `gtnhbiotech.item.bioStrainCarrier`（菌株载体，回流催化剂）。产出由三维决定，**全为生物基新物品**，无金属/稀有/星门材料 |
| 三维映射（正向设计核心） | `Gain` → 产出数量（单调增）；`Growth` → 处理速度/tick 频率（单调增）；`Resistance` → 催化剂寿命/污染耐受（单调增）。三维须逐项单调性验证（测试 TC-SEED-01） |
| EU/t 与耗时 | 处于同 tier 常规带（LV/MV/HV 分档），初值待数值平衡岗；产出/能耗落在审查 §6.4 标尺内 |
| 倍率/催化剂 | 不做 k>1；菌株载体为副产催化剂，**净产出<投入的等效价值**，早期不可再生；不触碰硬规则 B 的 10% 闸门（不减星门投入） |
| tick/并行 | `onPostTick` 钩子，重活 `aTick % 20 == 0`（1 Hz），更重活 `% 100`；并行槽 ≤ 同 tier 原版 2×（超此须 TPS 实测） |
| 状态存储 | 多方块自有 NBT（催化寿命/污染计数），仅状态变更写 + `markDirty()`，不每 tick 写；1 Hz 更新 |
| 任务书/NEI | 独立配方类别 + 唯一 key；NEI fake recipe 可查；任务书**新增**自有任务挂母种前置，不抢触发旧"首次获得"任务 |
| 反换皮检验 | 玩家决策：选择哪批性状种子喂哪条产物线（Gain 型喂油、Growth 型喂快周转、Resistance 型回收催化剂）——这是原版化工机器没有的"性状利用"决策；同机不同投料策略产出差 ≥10% |
| G/GI | 把育种废料的 `R`（重复选育后的浪费）转为产出；具体 G/GI 待测（TC-G-02/GI-PATCH） |
| 兼容红线 | 消耗不返还种子；输入限生物专属/达标性状种子；产出限生物基；不绕过种子获取成本（EU+耕地+时间）| 审查 §6.4 |
| 测试钩子 | TC-SEED-01（三维单调）、TC-SEED-02（红线）、TC-SPEC-01（spec 卡）、§9 种子供给链三闸门 |

> **种子供给链闸门（审查 §9）**：同 tier 现有农业种子产出速率 ≥ 本机满负荷消耗速率；不足差额须自动补齐且不增人工步骤；优先接受杂交失败高属性种子；连续运行 1 小时库存为"可控下降"而非归零停机。不满足则本机**不得进 Phase1**，即使 G/GI 通过。

### 3.2 堆肥发酵仓（CompostFermenter）— 产线 A 肥料/营养液源

| 字段 | 内容 |
|---|---|
| 名称/tier/阶段 | CompostFermenter，ULV–LV，Phase1 |
| 输入→输出 | 输入：作物残渣/杂草/失败种子 + 水 + 少量营养；输出：`gtnhbiotech.item.compost`（新有机肥）、`gtnhbiotech.fluid.nutrientsolution`（营养液，供浸种台）、`gtnhbiotech.fluid.biogas`（沼气，供能）。新 OreDict key，不写已有 `fertilizer`/`crop` 条目 |
| EU/t 与耗时 | 同 tier 常规带；低于同 tier 原版肥料路线为"严格更劣"兜底，或作原版无的新肥料品类 |
| 倍率/催化剂 | 无 k>1；活性度↑→分解快但杂菌率↑→肥料品质↓，须周期性用清洁培养基/冷却水 purge（真实权衡，反换皮） |
| tick/并行 | `IEnvState` 活性度/杂菌率 1 Hz 更新；自有 NBT，非每 tick 写 |
| 状态存储 | 多方块自有数据；失败态可读（污染停机）|
| 任务书/NEI | 独立类别 `compostRecipes` + 唯一 key；NEI 隐藏内部菌株/催化剂 |
| 反换皮检验 | 决策：purge 时机与培养基投入量——活性/品质权衡是原版化工机器没有的；不同 purge 策略产出/能耗差 ≥10% |
| G/GI | 把"处理废料"从负担变为自觉维护循环，保留 ≥3 决策点（投料比、purge 时机、营养液去向）|
| 兼容 | 不注册进已有 OreDict 条目；不改 BW 发酵/vat 配方池 |

### 3.3 浸种台（SeedSoaker）— 方向②前置，概率偏置

| 字段 | 内容 |
|---|---|
| 名称/tier/阶段 | SeedSoaker，ULV–LV，Phase1 |
| 输入→输出 | 输入：已分析 CropsNH 种子 + `nutrientSolution`（来自发酵仓）；输出：带"浸种标记"的同批种子（通过 `IBreedingRequirement`/`IAdditionalCropData` 记录偏置参数），**不直接写三维 NBT、不造平行属性系统** |
| 作用机制 | 通过 `IBreedingModifier` 向 `CropBreederBackend` 注入目标性状的 variation 概率偏置（偏向瓶颈项 Resistance），提高后续杂交命中率、缩短代数；改的是**概率分布**而非属性值 |
| EU/t/倍率 | 低耗、无 k>1；营养液净消耗 |
| tick/状态 | 1 Hz；自有 NBT |
| 反换皮检验 | 决策：浸哪一种子/偏置哪一维/投入多少营养液；"选性状下注"是原版化工机器没有的决策 |
| G/GI | 降低后续选育代数 → 降 `W`（等待）与 `R`（重复），G 基线对比见 §4 |
| 兼容 | 只用 CropsNH public 入口；不依赖 protected `addToItemMap`；签名变更按上游风险上报（TC-UPSTREAM-DRIFT）|

### 3.4 育种加速舱（BreedingAccelerator）— 方向②核心，解决杂交费事

| 字段 | 内容 |
|---|---|
| 名称/tier/阶段 | BreedingAccelerator，LV–HV，Phase1 |
| 输入→输出 | 输入：≥2 已分析种子 + 浸种标记（可选）+ 独特菌株载体催化剂；输出：子代种子，三维经 backend 计算、按受控保底提升目标项，**写入合法 NBT 区间 1–31**（不越界、不每 tick 写）|
| 保底四约束（审查 §6.3） | ①**加性不替换**：每周期单项 +1，软上限 **28**，29→31 只能原版杂交；②**消耗不免费**：每次消耗独特菌株载体，早期不可再生；③**边际成本递增**：`cost(stat) ∝ 2^stat`，越接近 28 越贵，使 28→31 走杂交更划算；④**只救瓶颈项**：优先 Resistance（调研 §2.4：Resistance≥31 触发免疫/抗踩踏），Gain/Growth 仍走杂交 |
| 严格劣于 Synthesizer（§13.3） | `MTECropSynthesizer` 已能用 UUM 直接指定 1–31、受 tier 门控、300s 起；本机以生物催化剂替代 UUM，但**总耗时更长、多周期人工介入、催化剂稀缺**，同等目标属性严格更贵/更慢——定位"无 UUM/抗 RNG 兜底"，不是替代路线 |
| EU/t/倍率 | 同 tier 常规带；无 k>1；催化剂净消耗 |
| tick/并行 | 1 Hz 重活；并行 ≤ 同 tier 2× |
| 状态存储 | 自有 NBT（本轮催化寿命/已提升项），非每 tick 写 |
| G/GI | G 基线取原版最优（手工/MTECropBreeder/MTECropSynthesizer 三档，按最优算）；目标 G≤25、GI≤0.6；25/25/25 可达线，但 31/31/31 仍需技巧与时间 |
| 反换皮检验 | 决策：救哪一维、何时止损转杂交、催化剂分配——"边际成本递增下的策略选择"是原版机器没有的；同机不同策略差 ≥10% |
| 测试钩子 | TC-G-01（原版 G 基线实测，不估算）、TC-G-02、TC-GI-PATCH、TC-DEPTH-01、TC-BREED-BACKEND、TC-UPSTREAM-DRIFT、§9.4 |

### 3.5 酶解炼制釜（EnzymeRefinery）— 酶解炼制

| 字段 | 内容 |
|---|---|
| 名称/tier/阶段 | EnzymeRefinery，MV–HV，Phase1~2 |
| 输入→输出 | 输入：纤维浆/作物残渣（来自裂解机/发酵仓）+ 酶催化剂 + 水/溶剂；输出：`gtnhbiotech.fluid.bioethanol`、`gtnhbiotech.fluid.lacticacid`、`gtnhbiotech.fluid.ligninphenol`、`gtnhbiotech.fluid.sugarsolution`（全新生物基平台化学品）。不产出与原版重叠的石化前体，除非同 tier 严格更劣 |
| 酶自增殖（反 R2 永动机） | 复制严格**净消耗**低阶酶 + 稀缺生物质；输出催化价值<投入；酶阶数 ≤ 机器 tier；"自增殖"仅限同阶从自身废料再生，**禁止免费向上 bootstrap** |
| EU/t/倍率 | 同 tier 常规带；无净 k>1；多副流体口须核通道/容量（审查 R4）|
| tick/状态 | 1 Hz；`IEnvState` 酶活性衰减，自有 NBT |
| 反换皮检验 | 决策：酶阶选择、活性管理、副流体口配置；≥3 决策点、≥1 生物专属 |
| 兼容 | 不改 BW/TST/GTNL 已有配方池；独立类别 `enzymaticRecipes` + 唯一 key |

### 3.6 生物浸出槽（BioleachVat）— 生物浸出（限 ULV–HV，守红线）

| 字段 | 内容 |
|---|---|
| 名称/tier/阶段 | BioleachVat，HV，Phase2 |
| 输入→输出 | 输入：低品位矿/尾矿 + 浸出菌株载体 + 浸出液；输出：`gtnhbiotech.fluid.bioleachate`（生物浸出浓缩液，新流体；键与中期冶金 EV 阵列输入一致，接口锁定）作为**中间物**交现有 BW/GT 产线处理，同 tier **严格更劣**于原版浸出/冶炼路线且须前置一个原版专属材料 |
| 禁区（R2） | **禁止直接产出 Naquadah/Naquadria/Neutronium/Radox 及其下游**；不减星门投入，不触碰 10%·M 闸门；产出限生物基中间物，不做金属本体 |
| 倍率/催化剂 | 菌株载体净消耗、早期不可再生；无 k>1 |
| tick/状态 | 1 Hz；`IEnvState` 活性/污染，自有 NBT |
| 反换皮检验 | 决策：菌株选择、浸出液配比、尾矿品位取舍；≥1 生物专属决策 |
| 兼容 | 不改 BW 材料命名空间/OreDict 前缀；如需复用 Radox/Xenoxene 仅作输入且不改注册；并行替代设备而非改原设备 |

---

## 4. 方向②/③达标分析（G/GI 口径，数值待实测，不编造）

- **G 基线（审查 §6.2 / 测试 §9.4）**：原版 31/31/31 反复选育的 `G=S+W/30+R` 由测试岗在 2.9.0 存档、**以 MTECropBreeder 机器辅助最优路线**实测（TC-G-01），不采用调研 §2.2 的源码公式估算（21 代/25–30 代仅 sanity check）。
- **减肝幅度**：产线 A 以"浸种偏置 + 育种加速舱"降低代数（`W`）与重复选育（`R`）；目标保底路线 `G ≤ 25`（>10 须书面说明）、相对基线下降；`GI ≤ 0.6` 且步骤/等待/重复三项至少两项降 ≥30%、步骤比与重复度比降幅 ≥ 等待比降幅一半（TC-GI-PATCH）。
- **深度下限**：三方向均保留 ≥3 决策点、≥1 生物专属（性状利用/purge/酶阶/边际止损），同机不同策略产出或能耗差 ≥10%（TC-DEPTH-01）。
- **方向③达标**：种子不返还、输入受限、产出限生物基、三维逐项单调（TC-SEED-01/02）+ 种子供给链三闸门；把杂交失败高属性种子回收，直接缓解方向②的坐牢感。
- **结论**：两条产线在口径上满足审查 §14.2 强制索引全部六项；所有具体数值（EU/t、代数、耗时、G/GI、策略差）标"待测"，交数值平衡岗出曲线、测试岗实机打基线，本文不填数。

---

## 5. CropsNH 联动的技术落位（保底/浸种如何"受控扩展"）

1. **接入点**：按调研 §3 / 审查 §14.1，`CropBreederBackend`、`MTECropBreeder` 均 `public class`，构造器与 `cropIndex/cached/usageRecipeCache/craftingRecipeCache` 字段、`containsInput` 均 public（仅 `addToItemMap` protected）。§11.2 的受控扩展成立，§13.5 的"走开放接口降级备选"**不启用**。
2. **做法**：`IBreedingModifier` 实现在既有遗传/杂交流程中注入确定性偏置（提高目标性状 variation 出现概率、缩短代数），**不另造平行属性系统、不外部直写三维 NBT**；浸种台改的是 backend 的 variation 概率分布，育种加速舱改的是命中率/代数，最终属性值仍由 backend 在合法 [1,31] 内计算。
3. **禁止项**：不依赖 protected `addToItemMap`；不直接把三维写到种子 NBT（违反硬规则 A / R3、破坏杂交表、丢失兼容）。
4. **上游漂移风险**：两类不在 `cropsnh.api`、无 `@API` 声明、org 内无第三方先例——属"可用但无稳定兼容承诺"。记录当前 public 签名/字段为基线（TC-UPSTREAM-DRIFT），上游版本变更后复测，签名变更按风险上报主管，不自行适配。
5. **三维数据来源**：`CropsNHUtils.getSeedData` / `ISeedStats`（api 包正式 `@API v1.0` 开放）读三维，不每 tick 访问 crop tile NBT（对齐审查 R6/低 tick）。

> 来源：调研 `GTNH-fact-check-v1.md` §2.3/§2.4/§3；审查 §11.2/§13.5/§14.1；编译 `spec-budget-and-tick.md` §5 / `framework-spec.md` §4；测试 §16。

---

## 6. 合规对账表（逐条自判，全通过才进设计定稿）

| 闸门 | 本文结论 | 证据/落位 |
|---|---|---|
| 硬规则 A：新产物全新或严格更劣 | ✅ 全部 `gtnhbiotech.` 新物品；保底严格劣于 Synthesizer；浸出浓缩物严格更劣且需原版前置 | §3 各卡、§0 |
| 硬规则 B：净消耗催化剂、N 全服累计、10%·M | ✅ 早期无 k>1 自复制；酶/浸出/保底均净消耗；不减星门投入故 10% 闸门不绑定 | §3.1/3.4/3.5/3.6 |
| 保底走 backend 受控扩展，不直写 NBT | ✅ 概率偏置注入；软上限 28；不依赖 protected 方法 | §5、§3.4 |
| 新机器 spec 卡八项必填 | ✅ 六台逐台填卡 | §3 |
| 双指标 G/GI 同时过 + 深度下限 | ✅ 口径落实，数值标待测；≥3 决策点、≥1 生物专属、策略差≥10% | §4、§3 |
| 种子机器红线 + 供给链三闸门 | ✅ 裂解机逐条落实；供给链不满足则不得进 Phase1 | §3.1 |
| 兼容边界（并行替代、不改 BW/TST/GTNL、独立 key） | ✅ 独立配方类别+唯一 key；浸出仅作输入不改注册 | §3、§0 |
| MTE ID / 命名 / 配方分类统一 | ⚠️ 提议子段 29000–29019，须编译岗登记 + 启动期扫描占用，不自行定稿 | §2 |
| NBT/TPS：不每 tick 写、1 Hz、自有状态 | ✅ 各卡状态存储字段 | §3 |
| 版本对齐（MC 1.7.10 等）| ✅ 沿用编译岗锁定值，不在本文改构建/依赖 | §0 |

---

## 7. 数值初值建议（供数值平衡岗；均标"待测"，不编造）

> 依审查 §14.3：数值必须**逐机器挂 spec 卡**，不得先出通用倍率硬套。以下为设计意图与约束，不是实测值。

| 机器 | EU/t 带 | 耗时意图 | 催化剂/成本曲线 | 三维/策略差 |
|---|---|---|---|---|
| 种子裂解机 | tier 常规带 | 随 Growth 提速（单调） | 菌株载体净产出<投入 | Gain→产量、Growth→速度、Resistance→寿命，均单调 |
| 堆肥发酵仓 | tier 常规带 | 随活性提速、污染拖慢 | 清洁培养基/purge 净消耗 | 活性/品质权衡，策略差≥10% |
| 浸种台 | 低耗 | 短 | 营养液净消耗 | 偏置维度不同 → 后续命中率差≥10% |
| 育种加速舱 | tier 常规带 | 严格慢于 Synthesizer 同等目标 | `cost(stat) ∝ 2^stat`，软上限 28 | 救不同维/止损时机差≥10% |
| 酶解炼制釜 | tier 常规带 | 随酶活性 | 酶净消耗、`cost ∝ 2^stat` 类递增 | 酶阶选择差≥10% |
| 生物浸出槽 | tier 常规带 | 严格慢于原版浸出 | 菌株载体净消耗 | 菌株/配比差≥10% |

---

## 8. 待测 / 存疑（不编造）

1. 各机器 EU/t、耗时、G/GI、三维映射系数、策略差 —— 待测（数值平衡岗出曲线，测试岗实机打基线）。
2. 原版 31/31/31 机器辅助 G 基线实测值 —— TC-G-01，待测。
3. 同 tier 现有农业种子产出速率 vs 裂解机满负荷消耗速率 —— 供给链闸门，待测。
4. early MTE 子段 29000–29019 的 ID 占用 —— 启动期扫描，待测。
5. `CropBreederBackend` public 签名基线 —— TC-UPSTREAM-DRIFT 记录，待测。
6. 肥料配比 2.9.0 diff、Xenoxene→Radox、Pam's 食物/木焦油/种子油、QFT/EoH —— 调研岗标存疑，本文不依赖这些结论。

---

## 9. 需主管 / 主人拍板的重大决定（本文未自行决定）

1. **early MTE ID 子段分配**（29000–29019）：须编译岗登记并扫占用后定稿。
2. **UIV~UXV 与星门辅助**：属终局星门岗 + 主人签字，本文不涉及。
3. **若未来把保底做成"每玩家/可配置预算池"**：属重大决定，须主人签字（审查 §11.1 边界）。
4. **任何 PR / 改分支 / 装依赖 / 成本支出**：先过主管。

---

## 10. 来源清单

- 审查岗 `reviews/bio-agri-mod-review-v1.md`：§6（spec 卡/G/GI/四约束/种子红线/三方向判定）、§8（GI 收敛）、§9（种子供给链）、§10（硬规则 B 绕过）、§11（N 作用域/backend 扩展）、§13（调研回补订正）、§14（可见性结论/强制索引/数值依赖/授权）、§15（MTE ID 段）。
- 调研岗 `reports/research/GTNH-fact-check-v1.md`：§1（事实核实）、§2（遗传规律/代数估算/原版减肝设施/保底参考）、§3（CropsNH API 开放边界）、§5.1（M 下界）。
- 编译岗 `reports/tech/framework-spec.md`：§3（MTE ID/命名/配方分类统一）、§4（扩展接口）；`spec-budget-and-tick.md`：§1（N 三层）、§4（分频参数）、§5（方向②技术落位）。
- 测试岗 `reports/testing/GTNH-测试验证方案.md`：§6（GI/G/深度下限）、§9.4（育种数值）、§9.5（种子验收）、§16（后端可见性/上游漂移）。
- 权威上游 URL（经上述报告核实）：CropsNH `https://github.com/GTNewHorizons/CropsNH`、GT5U `https://github.com/GTNewHorizons/GT5-Unofficial`、官方模板 `https://github.com/GTNewHorizons/ExampleMod1.7.10`。

> 按团队铁律：本文未本机编译、未改分支、未发 PR、未装依赖；仅提交 markdown 到 skyc10/GTNH-BioTech。


---

## 11. 产线理论补充轮 v3 — ULV–HV 两条闭环端到端全景

> 本轮为「机器到位前的产线理论补充」：只做文档，不写生产代码；数值一律【待测占位】，不编造实测；签字边界（29024 稀土吸附后段、29044–29046 接星门、QFT/Radox/Naquadah、保底变主路线、终局专属产物）一律不碰。节点 ID 以现有 `BioTechMTEIDs` 落码常量为准，tier 按 §2 区间顺序展开，待编译岗据常量注释核实。来源：本文 §1–§5、`early-bio-impl.md` §17、framework-spec §3.1/§3.2/§4、spec-budget-and-tick §1/§4/§5、compat-questbook §274/§279/§300、审查 §6/§9/§11/§14/§21。

### 11.1 统一节点链（端到端，含 29013–29016 定位）

```
[作物残渣 / 失败或高属性种子]
   │  CropsNHUtils.getSeedData → ISeedStats（@API v1.0，读三维）
   ▼
N1 种子裂解机  LV/MV/HV = 29000/29001/29002
   ├─ bioOil / bioProteinMeal / bioFiberPulp ──────┐
   ├─ bioStrainCarrier（菌株载体，净产出<投入）────┼─→ N2b / N3 / N5
   └─ 残渣 ─────────────────────────────────────┼─→ N2a
                                                 ▼
N2a 堆肥发酵仓  ULV/LV/**MV新增29013** = 29003/29004/29013
   ├─ compost（新有机肥）
   ├─ nutrientSolution（营养液）────────────────→ N2b
   └─ biogas（沼气，供能/并网）
                                                 ▼
N2b 浸种台  ULV/LV = 29005/29006
   └─ 带浸种标记的同批种子（IBreedingModifier 概率偏置，不写三维 NBT）→ N3
                                                 ▼
N3 育种加速舱  LV/MV/HV = 29007/29008/29009
   └─ 达标 CropsNH 种子（合法 NBT [1,31]，单项+1/软上限28）→ 回 N1 / N2a / N2b
                                                 ▼
N4 酶解炼制釜  **ULV新增29014 / LV新增29015** / MV/HV = 29010/29011
   └─ bioethanol / lacticacid / ligninphenol / sugarsolution（平台化学品）
                                                 ▼
N5 生物浸出槽  HV/**EV新增29016** = 29012/29016
   └─ bioleachate（中间物）→ 中期冶金 EV 阵列（输入接口锁定，禁星门材料）
```

- **产线 A（减肝闭环）**：N1 → N2a → N2b → N3 → 回 N1。把失败/高属性种子与残渣转成营养液 + 菌株载体，喂回浸种与育种，降低 `W`（等待）与 `R`（重复选育）【结构性结论，G/GI 待测】。
- **产线 B（种子即原料）**：N1 → N4（并联 N2a 处理残渣），N1 → N5 为跨段支线。把高属性种子转成生物基平台化学品与浸出浓缩物；N5 产物仅作中间物交中期冶金，同 tier 严格更劣【待测】。

### 11.2 节点逐项对照表（ID / tier / 输入输出 / CropsNH 接口）

| 节点 | MTE ID | tier | 输入 | 输出 | CropsNH 受控扩展接口 | tick / 状态 |
|---|---|---|---|---|---|---|
| N1 种子裂解 | 29000/01/02 | LV/MV/HV | 达标或失败高属性种子（消耗、不返还） | `gtnhbiotech.item.bioOil` / `bioProteinMeal` / `bioFiberPulp` / `bioStrainCarrier` | `CropsNHUtils.getSeedData` / `ISeedStats`（@API v1.0）读三维；`ISeedProcessor.readSeed/computeOutput` | 20 周期；自有 NBT |
| N2a 堆肥发酵 | 29003/04 + **29013(MV)** | ULV/LV/**MV** | 残渣/杂草/失败种子 + 水 + 少量营养 | `gtnhbiotech.item.compost`、`gtnhbiotech.fluid.nutrientsolution`、`gtnhbiotech.fluid.biogas` | 无直接 API（仅处理 crop 残渣下游）；`IEnvState` 活性/污染 | 基类 20；**29013 = 100**（0.2 Hz 重活，相位散列） |
| N2b 浸种台 | 29005/06 | ULV/LV | 已分析种子 + `nutrientSolution` | 带浸种标记的同批种子 | `IBreedingModifier` → `CropBreederBackend` variation 概率偏置；不直写三维 NBT、不依赖 protected `addToItemMap` | 20；自有 NBT |
| N3 育种加速舱 | 29007/08/09 | LV/MV/HV | ≥2 已分析种子 + 浸种标记（可选）+ 菌株载体 | 子代种子（合法 NBT [1,31]，单项 +1 / 软上限 28） | `IBreedingModifier` + `CropBreederBackend` public 受控扩展（`containsInput` public）；改命中率/代数，属性值仍由 backend 算 | 20；自有 NBT |
| N4 酶解炼制釜 | **29014(ULV)/29015(LV)** + 29010/11 | **ULV/LV**/MV/HV | `bioFiberPulp` / 残渣 + 酶 + 水/溶剂 | `gtnhbiotech.fluid.bioethanol` / `lacticacid` / `ligninphenol` / `sugarsolution` | 无直接 CropsNH API（裂解/发酵下游）；`IEnvState` 酶活性衰减 | 20；自有 NBT |
| N5 生物浸出槽 | 29012 + **29016(EV)** | HV/**EV** | 低品位矿/尾矿 + 菌株载体 + 浸出液 | `gtnhbiotech.fluid.bioleachate`（中间物 → 中期冶金 EV） | 无 CropsNH API；`IEnvState` 活性/污染；与 mid EV 阵列输入接口锁定 | 20；自有 NBT |

- 所有节点产出/能耗/倍率均【待测占位】；「严格更劣」「净产出<投入」「k=1 净零闭环」是结构性约束，不是实测数值。
- 本轮不新增物品/流体/配方 key/配置键；输入输出沿用既有 `gtnhbiotech.item.*` / `gtnhbiotech.fluid.*` 与 §13.1 权威配置键。

### 11.3 29013–29016 产线定位（补齐 tier 变体）

| 新增 ID | 机种 / tier | 在产线中的空缺角色 | 上游依赖 / 下游去向 | 签字边界 |
|---|---|---|---|---|
| 29013 | CompostFermenter MV（tier2，`getTickPeriod()=100`） | 补 N2a 在 ULV/LV 之后的 MV 档，使产线 A 的营养液/沼气供给连续覆盖 ULV→HV；100 周期为 §15.1 相位散列载体 | 上游 N1 残渣；下游 N2b 营养液、N4 残渣入口 | 无签字项；仅按 tier 缩放既有权威键 |
| 29014 | EnzymeRefinery ULV（tier0） | 把 N4 从原 MV 起点下探到 ULV，让无 MV 起步档也能处理裂解纤维浆、产平台化学品 | 上游 N1 `bioFiberPulp` / N2a 残渣 | 无签字项；不产与石化重叠前体（除非严格更劣） |
| 29015 | EnzymeRefinery LV（tier1） | 同上 LV 档，衔接 ULV→MV | 同 29014 | 同上 |
| 29016 | BioleachVat EV（tier4） | 把 N5 从 HV 上探到 EV，作为早期生物 → 中期冶金 EV 阵列的桥接档 | 上游尾矿/菌株载体；下游 `bioleachate` → mid EV 输入 | 禁 Naquadah/Naquadria/Neutronium/Radox 及下游、禁星门材料、不减 10%·M |

- 四机均已落码（本岗 impl §17.2 / 编译 commit `fe3c3e6` / run `46224928003`，审查 §35 三核通过）；本节仅补**产线定位**，不重复契约、不改代码。
- 供给链闸门（§3.1）对 N1 全程生效；29013 的 0.2 Hz 分频后须再核一次同 tier 种子供给速率，不满足则产线 A 不算闭环。

### 11.4 CropsNH 受控扩展接口边界（端到端一致性）

- 可依赖：`CropsNHUtils.getSeedData` / `ISeedStats`（@API v1.0）读三维；`CropBreederBackend` / `MTECropBreeder` public 类、public 字段与 `containsInput`（受控扩展点）。
- 不可依赖：protected `addToItemMap`、外部直写种子三维 NBT、平行属性系统；签名漂移按 TC-UPSTREAM-DRIFT 上报主管，不自行适配。
- 接口只出现在 N1（读三维）/ N2b（variation 概率偏置）/ N3（命中率与代数）；N2a / N4 / N5 不直接调用 CropsNH API，仅消费其下游物料。

> 按铁律：本节只做理论补充，未写业务代码、未本机编译、未改分支、未发 PR、未装依赖；签字边界未碰。
