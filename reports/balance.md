# GTNH-BioTech 数值平衡报告 v2.5（产线理论补充轮：ULV→UXV 各段实机回填总表）

- 作者：GTNH 数值平衡
- 日期：2026-11-29
- 适用仓库：skyc10/GTNH-BioTech（GTNH 2.9.0 / MC 1.7.10）
- 性质：只研究、不编译、不改分支、不发 PR、不装依赖；仓库内写文件 / commit / push 已获授权
- 交付位置：reports/balance.md
- 证据等级：A＝有可追溯来源；B＝合理推断 / 参数建议，待对齐；C＝待测，须实机数据，不编造

**v2.5 变更（产线理论补充轮）**：按主管【产线理论补充阶段启动】item 6，新增 §11「实机回填总表」——把 ULV→UXV 各段（早期生物 / 中期冶金 / 终局星门 / 跨机制五机 / 全局基线）的数值曲线、权威键、【待测】项收拢成按段的实机回填表，标明待主人回填字段与 TC/手册入口、优先级清单、签字边界排除清单。仅为回填入口整理，不新增机器/配方、不改变任何既有裁定、不填实测值、不碰 spec-gap §3 签字项。

**v2.4 变更（前版）**：复工轮已落码机器复核 + §21 终裁 + 世界级 S cap + 29072/29074 补齐键定名（§10.1–10.8）。

**v2.1 变更（重要更正）**：数值岗曾据调研岗量化输入主张保底窗口下移到 15 并写成定稿（v2），经审查岗 §18·补 驳回——**代数口径混淆**：`+10/7≈1.43/代` 是常规世界杂交速率，不能套到保底「每周期单项+1」模型；15→28 实为 13 周期而非 9 代，加上 1→15 常规杂交约 10 代，合计约 23 周期反比全程常规约 19 代慢。调研岗已撤回该建议（commit 8270c96）。**数值岗撤回①主张**，改用审查岗标尺 owner 终裁②（窗口保持 [24,28]、1→24 交浸种台、24→28 交保底，①降为需明确批准的后备）；详见 §5.1。并新增 §5.3 全服催化剂收支审计表（审查 §18 指派）。

**v2 变更**：v1（commit ea228cf）按审查 §14.3 只交参数化曲线族 + 模板，未预填机器数值，因为三岗机器 spec 尚未产出。早期生物（06cdd53）、中期冶金（ef41b23）、终局星门（160db9a）三岗 spec 已交付并点名「交数值平衡岗按 §14.3 逐机器挂 spec 卡出曲线」，前置依赖解除，v2 把 §7 升级为逐机器数值曲线：每台挂 spec 卡、给可复算函数与待测参数槽。函数名 = 规则，参数值 = 待测槽；**不把三岗的方案目标值当实测**。

---

## 0. 定位与纪律（先说清楚）

本岗职责：统一产出 / 能耗 / 倍率 / 催化生命周期曲线，落地 G 标尺与保底不废深度；所有数值给公式与假设、可复算。

**§14.3 合规方式**：曲线逐机器挂 spec 卡，函数是规则、不是预填结果。三岗已给出机器设计（tier / I-O / 决策 / 催化剂性质），这是数值的输入；本报告把每份 spec 翻译成参数化函数 + 待测参数槽，绝不先定通用倍率再硬套。凡实机数值一律标 C「待测」；三岗给的方案 EU/t 标【方案目标】，只作带宽自检与代入演示，不进实测表。

**裁定权限边界**：标尺数值口径的终裁权在审查岗（标尺 owner）。本岗可给公式与论据，但不得单方面否决 owner 已生效的裁定；涉及「保底从兜底变主路线」等玩法方向变更属重大决定，按流程报主管 / 主人。v2.1 的窗口口径即遵循此边界。

命名权威值：`modId = gtnhbiotech`、`modGroup = com.skyc10.gtnhbiotech`（编译岗 framework-spec，commit a20b3db）；「gtnhmod 总组」是群名不是 modid。本报告新产物前缀统一用 `gtnhbiotech.`。

---

## 1. 口径基线与来源索引（可复核）

| 基线 | 公式 / 取值 | 来源 |
|---|---|---|
| 坐牢度 G | `G = S + W/30 + R`；G≤10 流畅，10<G≤25 可接受须说明，G>25 打回 | 审查 §6.2 [A] |
| 坐牢指数 GI | `GI = 0.30·(S/S0) + 0.30·(W/W0) + 0.25·(R/R0) + 0.15·(A/A0)`；GI≤0.6 且步骤/等待/重复至少两项降≥30% | 测试 §6.2 / §9.1 [A] |
| GI 补丁 | `(1−S/S0) ≥ 0.5·(1−W/W0)` 且 `(1−R/R0) ≥ 0.5·(1−W/W0)`；频繁干预计入 R | 审查 §8.2 / 测试 §9.2 [A] |
| 双指标 | G（绝对门槛）与 GI（相对改善）同时过，不二选一 | 审查 §8.1 / 测试 §9.1 [A] |
| 深度下限 | ≥3 决策点、≥1 生物专属、同一机器不同策略产出或能耗差≥10% | 审查 §8.3 / 测试 §6.2(3) [A] |
| 硬规则 B 闸门 | `N < 0.1·M / ((k−1)·x − c)`；N＝全服 / 全周目累计 | 审查 §2 / §11.1 [A] |
| M 基准 | MagMatter 保守下界 6656 ingot 当量 + ≥48 nanite；完整 M 待测，禁演示值 M=1000 | 调研 §5.1 / 审查 §13.4 / 测试 §15.3 [A] |
| 催化剂可复用 | c=0 的复用型倍率直接否决（永动机） | 审查 §2 [A] |
| 全服催化剂收支 | 网络级 `Σconsumed > Σminted` 才判真净消耗，单机 bioCatalystLife 仅 UI | 审查 §18（commit 387145c9）/ 编译 catalystLedger（23f8f0c）/ 测试 TC-GATE-SUPPLY 网络级 [A] |
| N 三层 | 权威层 WorldSavedData 全服计数；本地 TE 仅 UI / 快速拒绝；供给层全球唯一催化剂第二道约束 | 审查 §11.1 / 编译 spec-budget §1 [A] |
| 分频 | 1 Hz＝`aTick%20==0`；0.2 Hz＝`aTick%100==0`；状态变更才写 NBT | 编译 spec-budget §4 [A] |
| 保底四约束 | 加性单项+1、软上限28、边际成本 `cost∝2^stat`、只救瓶颈项；须严格劣于 Synthesizer | 审查 §6.3 / §13.3 [A] |
| 保底窗口终裁 | **采用②**：窗口保持 [24,28]、软上限 28；1→24 由浸种台概率偏置承担（≤原版同段70%），24→28 由保底承担（<原版同段最优50%）；整体 G≤25/GI≤0.6；①降为需明确批准的后备 | 审查 §18 终裁（525d1139）+ §18·补 复核维持（9fe2c02）+ 数值岗原①主张撤回（见 §5.1）[A] |
| Synthesizer 成本 | `tier·750 + (gr+ga+re)·100` UUM，基础 300 s，tier 门控 | 调研 §2.3 [A] |
| Breeder 成功率 | LV 40%，每 tier +10%，上限 100%；肥料 `max(1,tier·144·mult)+max(1,(gr+ga+re)·72·mult)` | 调研 §2.3 [A] |
| 遗传规律 | 子代＝亲本均值+variation，钳制 [1,31]；高肥 variation [0,0,0,1,2,3,4]，期望 +10/7≈1.43/代（**仅常规世界杂交速率，不可与保底每周期+1互套**）；1→24≈16代等为公式估算非实测 | 调研 §2.1–2.2 + 调研岗撤回（8270c96）[A：估算] |
| 三维映射 | Gain→产出数量、Growth→处理速度 / tick 频率、Resistance→催化剂寿命 / 污染耐受 | 审查 §6.4 / 测试 §9.5 [A] |
| tier 电压 | `V(v) = 8·4^v`（ULV=8 … UXV=8·4^13） | 编译岗按 GT5U `GTValues.java` 核实成立（v=0..13，commit 13f1750）[A] |
| 三岗机器 spec | 早期生物 6 台 / 中期冶金 3 类 / 终局星门 3 台，逐台八项卡 | early-bio §2-3 / mid-metallurgy §2-5 / endgame-gate §2-4 [A：设计；数值待测] |

---

## 2. 符号表

| 符号 | 含义 | 单位 |
|---|---|---|
| `v` | 电压 tier 序号（ULV=0, LV=1, …, UXV=13） | — |
| `V(v)` | 该 tier 基准电压 `8·4^v` | EU/t |
| `α` | 单安培占比，`e = α·V(v)` | — |
| `e, t, q` | 工作 EU/t、单配方耗时、产出件数 | EU/t, tick, 件 |
| `k, x, c` | 有限倍率、单周期投入、催化剂净消耗（同种资源当量） | — |
| `N, M` | 全服累计周期数、星门某稀缺资源全服需求 | 周期, 资源单位 |
| `g` | 单周期净收益 `(k−1)x − c` | 资源/周期 |
| `s, s0` | 某维性状当前值、保底介入起点（终裁保持 24） | 1–31 |
| `ρQ,ρt,ρL` | 三维映射增益上限系数（种子机器） | — |
| `a, m` | 活性度、杂菌率（IEnvState） | [0,1] |
| `T, T*, σ` | 温度、最优温区、温区宽度 | — |
| `β` | 浸种台 variation 概率偏置强度 | [0,1] |
| `S,W,R,A` | 步骤 / 等待秒 / 重复度 / 在线干预（G/GI 输入） | 见审查 §6.2 |
| `S0,W0,R0,A0` | 原版最优档同项实测基线 | 同上 |

---

## 3. 能耗与产出曲线（通用）

**电压带（A，编译岗核实）**：`V(v)=8·4^v`；`e=α·V(v)`，并行 `p` 路总 `e_tot=p·α·V(v)`。单位能耗 `EU/件 = e·t/q`；吞吐 `= q/(t/20)` 件/秒（20 TPS）。

**方案目标自检**（B，非实测）：把三岗给的 EU/t 方案区间反算 α，验证落在同 tier 常规带：

| 机器 | tier | 方案 EU/t | V(v) | α 区间 | 判定 |
|---|---|---|---|---|---|
| 噬金属阵列 | EV(v4) / IV(v5) | 192–384 / 768–1536 | 2048 / 8192 | 0.094–0.188（两档一致） | 常规带内 ✓ |
| 微藻光反应器 | EV(v4) | 64–128 | 2048 | 0.031–0.063 | 低安培（照明搅拌）✓ |
| 灌流 / 矿化 / 奇点 | LuV–UXV | 待测 | 32768…536870912 | 待测 | 不先定，待代入 |

**闸门**：新产物 `gtnhbiotech.` 前缀，EU/t 处于同 tier 常规带 `[0.5,2]·V(v)`（审查 §17 已采纳为判定带）；复用已有物品须同 tier 严格劣于原版最优解——`(EU/件, t/件)` 至少一维严格更差（硬规则 A）；审查 §17 裁定「严格劣于原版」优先于带宽判定。

---

## 4. 倍率与催化生命周期曲线（硬规则 B）

**净收益** `g=(k−1)x − c`，正收益要求 `x > c/(k−1)`；**总量闸门** `N < N_max = 0.1·M / g`（M 按单一具体资源，多资源逐种算取最严）。

**k=1 机器的处理**：三岗 12 台机中，除生态奇点外全部 `k=1`（不设金属/星门材料倍率）。此时 `g = −c < 0`，**不产生全服预算节省、不绑定 10%·M 闸门**；但仍必须守两条：①催化剂净消耗 `c>0`、②不可复用（复用即 c=0 永动机否决）。k=1 机器的"倍率曲线"退化为**催化剂生命周期曲线**，R2 闸门只对生态奇点（k>1）生效。多机互供下的真净消耗由 §5.3 网络级账本判定。

**催化生命周期**：一枚催化剂资源当量 `c_cat`，每周期消耗比例 `f` → `c=f·c_cat`，寿命 `L=1/f=c_cat/c`（周期/枚）。代入闸门 `g(L)=(k−1)x − c_cat/L`，要求 `L > c_cat/((k−1)x)`；`L→∞`（c→0）落入复用否决区。两道约束取严：`N ≤ min(N_max, S_cat)`，`S_cat` 为全球唯一供给总量，设计令 `S_cat ≤ N_max` 使其成第二道约束。

**R2 演示表（B，仅示函数形态，非基准；M 下界 6656 → cap=665.6）**：

| k | x | c | g | x>c/(k−1) | N_max |
|---|---|---|---|---|---|
| 1.1 | 1 | 0.05 | 0.05 | ✓ | 13312 |
| 1.5 | 1 | 0.10 | 0.40 | ✓ | 1664 |
| 2.0 | 1 | 0.50 | 0.50 | ✓ | 1331 |
| 1.1 | 1 | 0.20 | −0.10 | ✗ | 无正收益否决 |
| 任意 | — | 0 | — | — | 复用永动机否决 |

> 完整 M 待测（TC-GATE-M-CALC 递归），绝对值随 M 更新；判定用相对关系 `N·g < 0.1·M`。

---

## 5. 保底不废深度（已定标，不依赖机器 spec）

输入全部来自审查 / 调研 / 测试定稿事实（A 级），γ/τ 为 B 级待对齐参数。

**四约束落成公式**（审查 §6.3）：
1. 加性不替换：每周期单项 +1，软上限 `S_cap=28`，`s>28` 保底失效，29→31 仅原版杂交；
2. 消耗不免费：每周期消耗独特催化剂，早期不可再生；
3. 边际成本递增：`Δ(s)=γ·2^s`（`cost∝2^stat`），`s∈[s0,27]`；
4. 只救瓶颈项：只作用 Resistance（调研 §2.4：`getResistance()≥31` 触发免疫 / 抗踩踏），Gain/Growth 仍走杂交。

累计成本 `C(S;s0)=γ·(2^S − 2^s0)`；耗时 `T=(S−s0)·τ`。

### 5.1 保底窗口终裁（审查岗 §18，数值岗原①主张已撤回）

**过程与更正**：主管（a992a42b）转测试岗报冲突，请审查 + 数值二选一。数值岗 v2 曾据调研岗量化输入（85f23615）主张①（s0 下移到 15）并写成定稿——**该主张已撤回**。审查岗作为标尺 owner 终裁**采用②、①降为后备**（报告 §18，commit 525d1139；§18·补 复核维持，commit 9fe2c02），数值岗接受，不再主张①。

**撤回理由（数值岗认同审查 §18·补 驳复）**：
1. **代数口径混淆**：数值岗据以选①的「15→28≈9代、砍一半贴50%」用的是常规世界杂交 `+1.43/代` 速率；但保底模型是**每周期单项 +1、成本 γ·2^s**，15→28 是 **13 个周期**而非 9 代，且 1→15 仍须常规杂交约 10 代，合计约 23 周期，比全程常规 1→28 约 19 代**还慢**。「相对全程砍一半」是拿保底覆盖段单独比全程、漏了未覆盖前缀，不成立。调研岗已撤回该量化建议（commit 8270c96）。
2. **数值过 ≠ 设计过**：`γ(2^28−2^15)=26840`、`γ(2^28−2^24)=25166` UUM 当量，仅差约 6.7%，两者都 > HV Synthesizer 10650，成本闸门两边都过；但窗口下移到 15 会让保底覆盖 15→28 共 13 个点（占全程 27 点的一半），把「抗 RNG 兜底」变成替代杂交的主路线，违反 §6.3 加性不替换 / 只救瓶颈项。此设计理由与成本无关。

**生效口径（②）**：
- 窗口保持 `[24,28]`、软上限 28、29→31 纯杂交不变；严格劣于 Synthesizer 不等式按 24→28 段算（γ=1e−4 示例 ≈2.52e4 UUM > 10650 成立，**不必重算**）。
- 25/25/25 判据拆两段：1→24 由**浸种台概率偏置**承担（早期生物 §3.3），目标该段耗时 ≤ 原版同段 70%（测试 TC-BREED-SEEDBED）；24→28 由保底承担，目标 < 原版同段最优解 50%（TC-BREED-INFERIOR）。整体 `G≤25`、`GI≤0.6` 仍是总闸门，**两段达标 ≠ 整体通过**。
- ①降为后备，启用需同时满足「浸种台实测不达标」**且**「保底从兜底变主路线」设计变更获明确批准——非自动后备；若构成方向变更按重大决定报主管 / 主人。

### 5.2 边际成本样表（B；γ=1e−4 UUM 当量示例，须对齐）

| 步（s→s+1） | Δ(s)=γ·2^s | 说明 |
|---|---|---|
| 24→25 | 1.68e3 | 窗口起点 |
| 25→26 | 3.36e3 | — |
| 26→27 | 6.71e3 | — |
| 27→28 | 1.34e4 | 接近软上限，指数变贵 |
| 24→28 合计 | ≈2.52e4 | γ(2^28−2^24) > Synthesizer 10650 ✓ |

> 函数形态（指数递增、越近上限越贵）为 A；绝对值随 γ 缩放。24 以下由常规杂交 / 浸种台概率偏置承担，保底不介入（不废深度 + 只救 RNG）。

**与 G/GI 接口（C，实测填值）**：保底段 `G_guar=S_guar+W_guar/30+R_guar`，`W_guar=(28−24)·τ`；基线取原版机器辅助最优档（手工 / Breeder / Synthesizer 三档按最快算）。两段判据：1→24 浸种台段 ≤原版同段 70%（TC-BREED-SEEDBED）；24→28 保底段 <原版同段最优 50%（TC-BREED-INFERIOR）。整体 `G≤25`、`GI≤0.6`、过 GI 补丁仍是总闸门；21/25–30 代仅 sanity check 禁填实测表。

### 5.3.1 k=1 与 k>1 催化剂净消耗规则的区分（审查 §20 待裁定·数值岗设计输入）

> 主管 8775c15f 转审查 §20 第三条；**审查 §21 已终裁（commit 0122641，标尺 owner）**：放宽为非严格不等式 + 供给上限，严格式降审计告警。数值岗原「方案甲（全严格）/方案乙（分层）」设计输入归档于下，结论以 §21 为准。

**问题拆解**：`Σconsumed > Σminted` 一刀切会误伤 k=1 机器的「降级再生」——审查 R4 / 调研 §四明确允许酶/菌株「同阶从自身废料再生、寿命天花板递减、禁向上 bootstrap」。这类再生 minted≈consumed（净零甚至微正），但**不放大任何稀缺资源**，不是永动机。

**k=1 净零是否会被绕过**——分两种形态：
- 形态 A（净零降级再循环）：产出催化价值 `κ_out<κ_in` 或寿命逐次递减 + 有外部净投入（低阶酶/稀缺生物质/能量）。`V_out=ρ·V_in, ρ<1`，无资源净增 → **不构成绕过**。
- 形态 B（净零同价值自持）：`κ_out=κ_in` 且无外部净投入、无寿命递减 → 该催化剂成免费永续杠杆，即便 k=1 也会让下游所有用它作助剂的配方边际成本归零 → **属绕过**，应挡。

**与 k>1 永动机风险的区分（关键）**：
- k>1（生态奇点）：催化剂是**放大稀缺资源的杠杆**，`g=(k−1)x−c`，c→0 时 g>0 恒真 = 永动机。必须 `c>0` 且 `Σconsumed>Σminted`（含冷启动 externallySeeded 例外），无例外。
- k=1（其余 11 台）：催化剂只是**加工助剂**，产出 = 投入，不放大。风险仅在形态 B（免费自持杠杆）。故不应一刀切禁止净零，而应禁止「净零 + 同价值 + 无外部投入」。

**给审查的可判定规则建议（二选一，请标尺 owner 定）**：
- 方案甲（保留严格）：维持所有机器 `Σconsumed>Σminted`（含冷启动例外）。优点最简单；代价是明确写「有意禁止任何净零催化闭环」，则审查 R4 允许的「同阶降级再生」需改设计为**净消耗**（每次再生额外 eating 一份低阶酶/生物质，minted 恒<consumed），机制岗 29071 酶再生舱、早期岗菌株载体回流须据此调整。
- 方案乙（分层，数值岗推荐）：按价值是否放大的可判定断言区分——
  - k>1：仍严格 `Σconsumed>Σminted`（含冷启动例外），无放宽；
  - k=1：允许净零/微正，但须**同时**满足三条断言：①`κ_out<κ_in` 或 `bioLifeCeiling` 逐次递减；②每周期有外部净投入（低阶酶/生物质/能量，账本可查）；③催化剂不跨机放大（不进入 k>1 机器作免费杠杆）。任一不满足 → 按形态 B 拒绝。
  - 判定落在账本：`catalystLedger[j]` 增记 `valueIn/valueOut`、`externalFeed` 两字段；dev-only 断言按上述检查。

**审查 §21 终裁结论（已生效）**：每类催化剂全服累计 `Σminted ≤ Σconsumed + S`（S=供给层唯一/硬门控发放总量、世界级有上限）；净零闭环（minted==consumed、S=0）通过，净正来源拒绝；k>1 另核 `c>0`、`used<N_max`、催化剂只来自 S（不得由 k=1 副产铸造）；严格式 `Σconsumed>Σminted` 降为审计告警、不作拒绝；冷启动 `0≤0+0` 天然通过、`externallySeeded` 不再需要但 S 仍记账；拒绝返回可断言 CheckRecipeResult 不用 require 抛异常。对应实现已落 balance-impl §6.2。

### 5.3 全服催化剂收支审计表（审查 §18 指派，数值岗出表）

**问题**（审查 §18）：早期生物岗多台机器互供菌株载体 / 酶 / biomass，单台「净消耗」不等于网络净消耗——A 机产出喂 B 机、B 机产出喂 A 机可形成零净耗闭环，把 k>1 变成事实上的永动机。

**判定规则**（A，基于编译岗 `catalystLedger`，commit 23f8f0c）：
- 权威层 WorldSavedData 对每类催化剂 j 记 `minted_j`（全服累计产出 / 发放）与 `consumed_j`（全服累计消耗），随配方原子更新；
- 网络净收支 `Δ_j = minted_j − consumed_j`；真净消耗要求 **`Σconsumed_j > Σminted_j`**（稳态下消耗大于产出；允许初始母种 / 菌株一次性投入，但须来自全球唯一 / 硬门控供给层）；
- 单机 `bioCatalystLife` 仅作 UI / 快速拒绝，**不作审计依据**；
- k>1（生态奇点）是否真净消耗以网络级账本判定；k=1 机器同样受此审计，防互供闭环。

**审计表模板（数值槽全部 C 待测，实测填入）**：

| 催化剂 j | 产出机器 | 消耗机器 | Σminted | Σconsumed | Δ=minted−consumed | 供给层唯一/门控 | 真净消耗判定 |
|---|---|---|---|---|---|---|---|
| 菌株载体 | 裂解机/微藻 | 育种加速舱/浸种台 | 待测 | 待测 | 待测 | 待测 | Δ<0 且源头门控 ✓ |
| 酶 | 酶催化再生舱 | 酶解炼制釜 | 待测 | 待测 | 待测 | 待测 | Δ<0 且源头门控 ✓ |
| biomass | 微藻/发酵 | 酶再生/灌流 | 待测 | 待测 | 待测 | 待测 | Δ<0 且源头门控 ✓ |
| 母种（k>1） | 全球唯一来源 | 生态奇点 | 待测 | 待测 | 待测 | 必须唯一 | Δ<0 且不可复用 ✓ |

> 判定：`Δ_j < 0` 且源头受供给层唯一 / 硬门控，方为真净消耗（审查 §21 终裁：改用非严格不等式 `Σminted ≤ Σconsumed + S`，S=供给层上限；净零与冷启动天然通过、`externallySeeded` 作废，详见 §5.3.1）；任一 `Δ_j ≥ 0` 说明该类催化剂在网络层面未净消耗，相关 k>1 机器不得进 Phase1。测试岗 TC-GATE-SUPPLY 已扩为网络级按此账本判定。

---

## 6. 通用状态 / 权衡曲线族（供多台机器与机制岗复用）

以下几族是可复算函数，参数槽待测；多台机器与机制策划岗四机制（Gleba 活性 / 戴森球增产剂 / 缺氧温控 / 幸福工厂防堵）直接复用，避免重复造公式。

### 6.1 三维映射族（种子裂解机 SeedCracker）
`Gain→产量`：`Q(g)=Q0[1+ρQ·(g−1)/30]`；`Growth→速度`：`t(gr)=t0/[1+ρt·(gr−1)/30]`；`Resistance→寿命`：`L(r)=L0[1+ρL·(r−1)/30]`。三式均单调（TC-SEED-01 验）。审查 §17 裁定：`ρ≤0.30`，**三维加成只作用于最终产出、不与其他倍率连乘、三维间取加法不互放大、31/31/31 综合增益≤1.30×**（已并入测试 TC-SEED-01）。副产菌株载体净产出价值 < 投入等效价值（催化剂价值递减，见 6.4）。

### 6.2 活性 / 杂菌族（IEnvState：堆肥发酵仓 / 噬金属阵列 / 微藻 / 灌流 / Gleba 机制）
以 1 Hz 为更新周期 `Δt`：
`da/dt = −λa·a + μa·u`（u＝营养/维护投入）；
`dm/dt = λm·(1−m)·a − μm·p`（p＝purge 投入）；
品质与速度调制 `Q=Q0·a·(1−κ·m)`、`r=r0·a`。
失败态：`m>m_crit` 或 `a<a_crit` → 停机并给可读 CheckRecipeResult（非静默吞料）。
**purge 策略差**：不同周期 `T_purge` 使平均品质 / 能耗差 ≥10%（深度下限）。参数 `λa,μa,λm,μm,κ,m_crit,a_crit` 全 C 待测。

### 6.3 热惯性族（微藻余热回供 / 生态热汇 / 缺氧温控机制）
`dT/dt = [P_in − k_loss·(T−T_env) + Q_recyc]/C_th`；余热回供 `E_recyc=η·Q_recyc`（η≤1）；效率乘子 `f(T)=exp[−(T−T*)²/(2σ²)]`（可失控、需冷却的真状态，非负数倍率）；`T>T_crit` → 停机。参数 C 待测。

### 6.4 催化价值递减族（酶解釜 / 生物钯铂替代 / 菌株再生）
再生输出催化价值 `V_out = ρ·V_in`，`ρ<1`（禁止免费向上 bootstrap，审查 R4 / 调研 §四增产剂负面参照）；酶阶 `j ≤ 机器 tier v`；高阶酶成本 `∝2^j`（类保底递增）。参数 C 待测。

### 6.5 概率偏置族（浸种台 SeedSoaker）
把目标维 variation 从高肥均匀分布 `U{0,0,0,1,2,3,4}`（期望 10/7）改为指数倾斜 `Pβ(v) ∝ U(v)·e^{βv}`，`β∈[0,1]`；目标维期望增益 `E[Δs]=10/7 + β·δ`（δ 待定），单维代数 `N_gen ≈ 30/E[Δs]` 下降。**改的是 backend 的 variation 概率分布，不是直写三维 NBT**（合规边界：IBreedingModifier 受控扩展）。三维仍钳制 [1,28] 软上限。参数 C 待测。**此族承担终裁②的 1→24 段减负（TC-BREED-SEEDBED ≤70%），非保底窗口下移。**

---

## 7. 逐机器数值曲线（v2 核心，逐台挂 §6.1 spec 卡）

> 每台给：spec 索引 → 电压带 → 核心曲线（引用 §3–§6 函数族）→ 约束 / 待测槽。方案 EU/t 为【目标】非实测。

### 7.1 早期生物（ULV–HV，来源 early-bio.md 06cdd53）

| # | 机器 / tier / Phase | spec 索引 | 数值曲线（函数族） | 约束与待测槽 |
|---|---|---|---|---|
| 1 | 种子裂解机 SeedCracker，LV–HV，P1 首台 | early §3.1 | 三维映射族 §6.1：`Q(g),t(gr),L(r)`；`e=αV(v), v∈{1,2,3}`；吞吐 `q/(t/20)` | k=1 不绑 10%M；供给链三闸门；`ρ≤0.30` 且综合≤1.30×（审查 §17）；ρ/EU/t C 待测；催化剂收支入 §5.3 |
| 2 | 堆肥发酵仓 CompostFermenter，ULV–LV，P1 | early §3.2 | 活性/杂菌族 §6.2：`a,m,Q,r`；purge 周期 `T_purge` | 产物新肥料/营养液/沼气；不注册已有 OreDict；purge 策略差≥10% C 待测 |
| 3 | 浸种台 SeedSoaker，ULV–LV，P1 | early §3.3 | 概率偏置族 §6.5：`Pβ(v), E[Δs], N_gen` | 只改 variation 分布不直写 NBT；承担 1→24 段（TC-BREED-SEEDBED ≤原版同段70%）；β 待测 |
| 4 | 育种加速舱 BreedingAccelerator，LV–HV，P1 | early §3.4 | 保底曲线 §5：`Δ(s),C(S;s0),T`；`cost∝2^s`，软上限 28，窗口 [24,28]（§5.1 终裁②） | 三不等式严格劣于 Synthesizer（按24→28段）；只救 Resistance；24→28 段 <原版同段50%；整体 G≤25/GI≤0.6；γ,τ C 待测 |
| 5 | 酶解炼制釜 EnzymeRefinery，MV–HV，P1~2 | early §3.5 | 催化价值递减族 §6.4：`V_out=ρV_in, ρ<1`；酶阶成本 `∝2^j` | 酶净消耗、禁向上 bootstrap；多副流体口通道/容量核；酶收支入 §5.3；ρ, EU/t C 待测 |
| 6 | 生物浸出槽 BioleachVat，HV，P2 | early §3.6 | 能耗族 §3：`EU/件=e·t/q`；k=1 生命族 §4 | 同 tier 严格劣于原版浸出 + 原版专属材料前置；禁产 Naquadah/Naquadria/Neutronium/Radox；EU/t C 待测 |

### 7.2 中期冶金（EV–IV，来源 mid-metallurgy.md ef41b23）

| # | 机器 / tier / Phase | spec 索引 | 数值曲线（函数族） | 约束与待测槽 |
|---|---|---|---|---|
| 7 | 噬金属菌株阵列 MetallophageArray，EV/IV(MTE 29020/29021，原 29010/11 按编译岗台账改号)，P1 | mid §2 | 能耗族 §3：`e=αV(v)`，α≈0.094–0.188【目标】；活性/杂菌族 §6.2 + 废酸去向权衡；k=1 生命族 §4 | 三组股分离；产物新中间体不直出金属；G≤25/GI≤0.6/策略差≥10% C 待测；EU/t 192–384/768–1536【目标非实测】 |
| 8 | 生物钯铂类似催化剂 + 稀土浓缩物（物品/流体，非机器） | mid §3 | 催化价值递减族 §6.4：`κ_bio<κ_orig`（严格劣于原版 Pt/Pd 催化倍率）、可再生 | 只在我方闭环，禁注册进原版 PGM 配方（硬规则 A）；κ_bio 具体值 C 待测 |
| 9 | 微藻固碳光反应器 MicroalgaePhotobioreactor，EV(MTE 29022，原 29012 改号)，P1 | mid §4 | 能耗族 §3：α≈0.031–0.063【目标】；热惯性族 §6.3 + 光周期调制 `r=r0·f(光强,周期)`；k=1 | 产生物基材料不产金属；废气流闭环正收益（审查 §18 硬条件：微藻必须真需 CO₂/氨气，否则打回，TC-DEPTH-01）；余热回供 η 待测；EU/t 64–128【目标非实测】 |

### 7.3 终局星门（LuV–UXV，来源 endgame-gate.md 160db9a / v1.1 13551c2）

| # | 机器 / tier / Phase | spec 索引 | 数值曲线（函数族） | 约束与待测槽 |
|---|---|---|---|---|
| 10 | 灌流反应器 PerfusionBioreactor，LuV–UV，P3 首发 | end §2 | 能耗族 §3（待测）；活性/杂菌族 §6.2 + 营养-代谢双环：产出 `P=P0·a(n,f)·X(f)`，n=营养浓度、f=灌流速率；k=1 生命族 §4 | 并行替代设备不改 BW 50% 倍率；双环参数与同机策略差≥10% C 待测；失败态可读 |
| 11 | 生物矿化矩阵 BiomineralMatrix，UHV–UEV，愿景 | end §3 | 结晶应力-寿命：`d=d0·r`，`L=L0/(1+κd·d)`（快沉淀→缺陷多→寿命短、吞吐高）；能耗待测；k=1 | 不产 Radox/Naquadah/Naquadria/Neutronium；星门接入【需签字】；κd,d0 C 待测 |
| 12 | 生态奇点增殖炉 EcologicalSingularity，UIV–UXV，愿景【需签字】 | end §4 | R2 闸门 §4：`g=(k−1)x−c`，`N<0.1M/g`，M=MagMatter 单资源下界 6656；母种有限代衰减（世代与 N 同存 WorldSavedData，TC-PERSIST-04）；`N_max(L)` 两道取严；净消耗按 §5.3 网络级账本判 | 唯一适用 R2 的 k>1 机器；母种不可复用（c>0）；多资源取最严；k/x/c、完整 M C 待测；接入星门【需签字】 |

### 7.4 机制策划岗接口（mechanics.md 320e176，四机已交付）

四机制的数值曲线由 §6 函数族覆盖：Gleba→活性发酵塔→§6.2（purge 双刃 + 污染停机）；戴森球→酶催化再生舱→§6.4（同阶废料再生、寿命天花板递减、禁向上 bootstrap）；缺氧温控→热惯性反应器/微藻→§6.3（余热回供 EU<投入）；幸福工厂→背压缓冲仓→吞吐 `q/(t/20)` + 缓冲背压/腐败联动活性（§3 + §6.2）。审查 §18 硬条件：微藻必须真需 CO₂/氨气、腐败必须做实并与活性联动，已写成 TC-DEPTH-01 可判定断言。待四机 spec 卡数值到位后按同格式挂卡。

---

## 8. 本轮结论

1. v1 的函数族（G/GI/硬规则 B/保底/三维/状态）全部保留并标来源与等级；
2. **§14.3 前置已解除**：三岗 spec 到位，逐台挂卡产出 12 台机器/产品的数值曲线，全部为「函数族 + 待测参数槽」，未把方案目标值当实测；
3. **保底窗口终裁②生效**（§5.1）：数值岗原①主张因代数口径混淆（`+1.43/代` 常规杂交速率误套保底每周期 `+1`）被审查岗驳回并撤回；窗口保持 [24,28]，1→24 交浸种台（≤70%）、24→28 交保底（<50%），整体 G/GI 为总闸门；①降为需明确批准的后备。撤回过程已如实记录，不掩盖更正。
4. k=1 机器（12 台中 11 台）不绑定 10%·M 闸门、只需催化剂净消耗与不可复用；R2 闸门只对生态奇点生效；多机互供的真净消耗按 §5.3 网络级账本判定；
5. 审查 §17 两项裁定已并入：ρ≤0.30 且三维加法不互放大/不连乘/综合≤1.30×（§6.1）；`[0.5,2]·V(v)` 常规带采纳且「严格劣于原版」优先（§3）；编译岗核实 `V(v)=8·4^v` 成立（§1/§3 升级为 A）；
6. 新增 §5.3 全服催化剂收支审计表（审查 §18 指派），支撑测试 TC-GATE-SUPPLY 网络级判定。

## 9. 待测 / 待对齐清单（不编造）

- [C] 完整 M（TC-GATE-M-CALC）、各机器 EU/t·t·q·k·x·c·策略差、G/GI 实测基线（TC-G-01'/TC-G-02）、三维系数 ρ、活性/热惯性/催化参数、母种 k/x/c；两段判据实测回填（TC-BREED-SEEDBED 1→24≤70%、TC-BREED-INFERIOR 24→28<50%，已解除待对齐）；§5.3 账本实机数据；
- [B] γ/τ（按窗口 [24,28]）、三维 ρ 上限执行（≤1.30×）、带宽 `[0.5,2]·V(v)` 判定细节；
- 机制岗四机数值到位后按 §7.4 同格式挂卡；星门接入与帮减前置【需签字】不推进。

---

## 10. 已落码机器公式 / 权威键 / 预算门复核（复工轮）

> 数据全为方案目标或【待测】，非实测；构建 success ≠ 实机可跑，实机判定等主人按手册回填。

### 10.1 已落码机器 × 数值表覆盖差集

已落码 15 类（build-log 第十三轮）：早期 6、中期 2、终局 2、机制 5。数值曲线函数族（§6）已覆盖全部 15 类，但 §7 中机制 5 机仅在 §7.4 以文字合并描述，未按 §7.1–7.3 的逐台表格式挂数值表 —— 本轮补齐逐台表如下（EU/t 带为方案区间，非实测）：

| # | 机器 / MTE | tier | spec 索引 | 函数族 | EU/t【方案带】 | k | 关键字段槽 | 约束 / 待测槽 | 回填 TC |
|---|---|---|---|---|---|---|---|---|---|
| M1 | 活性发酵塔 29070 | — | mechanics §10.11 | §6.2 活性/杂菌 | [0.5,2]·V(v) 待测 | 1 | env 活性/杂菌全族 | FAULT 态真扣料(物料守恒)；purge 双刃；策略差≥10% | TC-DEPTH-01-B / TC-G-01′ |
| M2 | 酶催化再生舱 29071 | — | mechanics §10.11 | §6.4 催化价值递减 | [0.5,2]·V(v) 待测 | 1 | catalystValueRatio ρ | 同阶废料再生、寿命天花板递减、禁向上 bootstrap；ρ<1 | TC-GATE-SUPPLY |
| M3 | 热惯性反应器 29072 | — | mechanics §10.11 | §6.3 热惯性 | [0.5,2]·V(v) 待测 | 1 | thermal 全族 | 余热回供 η<1、真回供非负；T>Tcrit 停机 | TC-COMP-02 |
| M4 | 微藻光反应器 29073 | — | mechanics §10.11 + mid §4 | §6.3+§6.2 光周期/气体门控 | [0.5,2]·V(v) 待测 | 1 | thermal+env+气体门 | 真需 CO₂/氨气（断气停产）；外购补气不得掩盖净耗；策略差≥10% | TC-DEPTH-01-A |
| M5 | 背压缓冲仓 29074 | — | mechanics §10.11 | §3 吞吐 + §6.2 物流 | 待机 EU 待测 | 1 | logistics.freshnessLimit/standbyEu | 新鲜度到期真转淤泥并联动活性；红石背压；同机策略差≥10% | TC-DEPTH-01-B / TPS |

> 命名注意（非数值、软瑕疵）：29022 MicroalgaePhotobioreactor 与 29073 AlgaePhotoReactor 当前构造器注册名同为 `gtnhbiotech.machine.microalgae.<tier>`。以 MTE ID 区分（29022 vs 29073），ASSERT-NAME-03 正则接受、不硬失败；交编译岗统一，数值岗不改注册名。

> 早期扩展 29013 MV 发酵仓 / 29014–29015 酶解釜 ULV·LV / 29016 浸出槽 EV、终局扩展 29041/29043/29047/29048 均为同函数族的 tier 变体/愿景，数值表待其落码后按本表格式补挂，本版标【待测】不编造。签字项（生态奇点 29044–29046、稀土吸附 29024）不纳入。

### 10.2 权威 config 键落位差集

代码 `BioTechConfig.init()` 当前仅落 7 键，其余 spec 键未接线或走硬编码占位：

| 状态 | 键 | 代码现值 / 占位 | spec 出处 | 数值岗裁定 |
|---|---|---|---|---|
| 已落 | balance.perfusion.flowRate / wasteRatio | 10 / 10 | §5.3.1 | B/C 待测，默认值可留，接线✔ |
| 已落 | balance.env.purgeMode | 0 | §4.1.1 | 配置触发✔（第十三轮全 13 机入口）|
| 已落·真消费 | balance.biomineral.crystalRate / defectBase | 2 / 1 | §5.3.1 | B/C 待测，进 `produceOutput()` 计数✔ |
| 已落·配置孤儿 | balance.biomineral.lifeBase / lifeDefectK | 100 / 2 | §5.3.1 | 声明+写盘但全仓零消费（`BiomineralMatrix.java:182–185` count 只用 rate/defects）；**更正上轮"四键接线✔"表述**：这两键未接线。对应公式 `L=L0/(1+κd·d)` 半边未落。裁定见 §10.5 |
| 占位 | balance.env.contamLimit | SeedCracker `CONTAMINATION_HALT=90` 硬编码 | §4.1.1 | **应补配置入口**，值保持 90 待测，不得散落魔法数 |
| 未落 | balance.env.activityFloor / purgeActivityDrop / purgeContamDrop / contamGain / activityRecoverRate | — | §4.1.1 | 结构槽，编译岗留配置入口、值【待测】 |
| 未落 | balance.logistics.freshnessLimit / standbyEu | — | §4.1.2 | 结构槽，值【待测】 |
| 未落 | balance.thermal.*（heatIn/heatLoss/heatCap/Topt/Tsigma/Tcrit/recycleEta） | — | §4.2 | 结构槽，值【待测】 |
| 未落 | balance.map.*（rhoGain/Growth/Resistance/Q0/t0/carrierYield） | — | §4.3 | 结构槽，值【待测】；rhoMax≤0.30 上限 A 已定 |
| 未落 | balance.tick.heavy/light、balance.gate.fraction、balance.breed.softCap/gamma/window、balance.map.soakBeta/catalystValueRatio | — | §3/§4.4 | 软上限28/窗口[24,28]/GI≤0.6 为 A 定值；γ/β/ρ 值【待测】|

> 裁定：数值全【待测】是设计意图（等实机回填），但**配置入口/权威键名应一次落齐**，避免编译岗另造键名或散落硬编码（如 `CONTAMINATION_HALT=90`）。此为编码契约，不涉及数值定值，不碰签字项。

### 10.3 硬规则 B 预算门复核（§21 终裁）

- 代码存在 `IBudgetSink` / `BioTechCheckResult` / `WorldSavedData` 骨架；已落码 15 机全部 k=1，均无 `IBudgetSink` 实现（仅生态奇点应挂，未落码）。
- §21 终裁逻辑（`Σminted ≤ Σconsumed + S`；k>1 需 c>0、used<N_max、催化剂来自 S；净零降审计告警、冷启动 0≤0 通过；reject 为可断言 CheckRecipeResult 而非 require()）当前无已落码 k>1 机器触发，符合"k=1 不绑 10%·M"。
- 第三轮已删除无闸门公开 `mint()`；已落码机器无 c=0 永动机、无 k>1 误挂、无净正铸造路径。
- 结论：**已落码机器预算门无违规**；§21 闸门须在生态奇点落码时一并实现（签字项，本岗不推进）。

### 10.4 本轮新增待测项（不编造）

- [C] 机制 5 机 EU/t、耗时、k、活性/杂菌/热惯性/催化/物流全族参数与同机策略差（≥10%）实测；
- [C] `balance.env.contamLimit` 等未落键的结构槽值、SeedCracker 90 占位核验；
- [C] 微藻 29022/29073 断气+外购双核（TC-DEPTH-01-A）、矿化 29042 专属产出随 crystalRate/defectBase 调参（TC-P1-02）实测；
- [B] 各机 EU/t 是否落在 [0.5,2]·V(v) 带、净零闭环审计告警阈值。

### 10.5 配置孤儿裁定：`balance.biomineral.lifeBase` / `lifeDefectK`（审查岗 §32 交叉审计点名）

- **事实（修复前快照，v2.5 已更正）**：两键曾在 `BioTechConfig.java` 声明并写盘（100 / 2）但全仓零消费点；`BiomineralMatrix.java` 产 `biomineralCatalyst` 的 count 只用 `crystalRate`/`defectBase`，`L=L0/(1+κd·d)` 的「寿命」半边当时未落码。审查岗定性为审计警告、非 blocker、非第五次误判；数值岗独立只读核对（02:56Z main）当时确认成立。
- **v2.5 复核更正（只读 main `fdee93ff`，终局星门岗指出、本岗核实）**：`BiomineralMatrix.java:200–202` 现真消费 `lifeBase`/`lifeDefectK`，经 `L=max(1, lifeBase/(1+lifeDefectK·defects))`（:202）写入产出物品 NBT `bioCatalystLife`（:209）；`CatalystReclaimer.java:187–189` 在使用时扣减该寿命。故原「配置孤儿、零消费」结论**已过时**，所述的方案①（真接进自有物品寿命 NBT、净消耗、只接已声明键、不碰星门）**已在 main 落地**，不再是待办。更正轨迹如实保留，不掩盖快照差异；数值仍【待测】。
- **数值岗裁定**：倾向方案①——把 `lifeBase=L0`、`lifeDefectK=κd` 真接进我方自有物品 `biomineralCatalyst` 的产出/耐久：产出的催化剂带 NBT 寿命 `L = L0/(1+κd·d)`（d=defectBase·crystalRate 或实测缺陷），快生长→短寿命高吞吐、慢生长→长寿命低吞吐可观测，催化消耗 c>0 随使用扣减。此为 §5.3.1 权威键的原始设计意图，且属「专属玩法必须真落码、禁只留计数器」，不碰任何星门/QFT/Radox 配方。
- **验收护栏对齐（审查岗 §32 四条，作为落码验收条件）**：①真落码——NBT 寿命须真进产出/品质计算，快生长短寿命高吞吐 vs 慢生长长寿命低吞吐可观测，禁只留注释/计数器；②净消耗——催化剂随使用 c>0 扣减并纳入 `catalystLedger`，维持 `Σminted ≤ Σconsumed + S`，不得白嫖或净正铸造；③权威键——只接已声明的 `lifeBase/lifeDefectK`，禁另造键名；④签字边界——只动自有物品 `biomineralCatalyst` 属性，不碰星门/QFT/Radox/终局专属产物。
- **退路（若本版工期不做）**：两键标 `reserved` 并在数值表 §10.2 注明「当前无效、调参不生效」，防主人实测调参误判；不得默认"已落即生效"。
- **影响修订**：§10.2 原「四键接线✔」已更正为「2 真消费 + 2 孤儿」；§13 域表同步标注。

### 10.6 矿化催化剂账本 self-pair 裁定（审查岗 §21 标尺 owner 终裁，已生效）

> 更正轨迹如实保留：数值岗原裁定「驳回 grantSupply、保持 self-pair 净零（口径 B）」被标尺 owner 终裁驳回，撤回；终局岗原「自配对否决→改 grantSupply」部分采纳。以终裁 ec83f018 / 主管转达 d3285a84·4c56e799 为准。

- **事实（只读核对 42e3e99）**：`BiomineralMatrix.checkRecipe` L176-177 `consumeCatalyst(BIOMINERAL,1)+tryMint(BIOMINERAL,1)` 自配对；两笔固定 1，与真实产出 `count=max(1, crystalRate·activity/(100+defects·10))`（L195，实测可>1）脱钩；`consumeCatalyst` 无条件 consumed+1，使 gate（minted+1 ≤ consumed+S）恒真；真实输入槽耗 bioOil、非催化剂。审查岗观察成立：账本数字失真，§5.3 全服催化剂收支审计表不可复算。
- **终裁结论（执行口径）**：删 self-pair（fake `consumeCatalyst`/`tryMint`），改 `grantSupply(真实 count)` 记入供给层 S。矿化机是 biomineralCatalyst 唯一源头、从 bioOil 首次铸造、无前置催化剂可消耗——属 §21 供给层发放语义；自配对的 consumed 是**伪造信用**（未真实消耗催化剂、gate 恒失效），违反可复算原则。编译岗 c115b10 的「count 跟随 stackSize」保留。
- **数值岗保留部分**：矿化 k=1、不绑 10%M/cap；催化剂带寿命 `L=lifeBase/(1+lifeDefectK·d)` 随缺陷递减，属 §21 形态 A（净零降级再循环），k=1 净零不被拒。数值岗被驳回的仅是「S 仅供 k>1 / 改 grantSupply 即划入 k>1 预算」这一误读——`grantSupply`≠`cap/used` 10%M 闸门，catalyst-from-S 约束的是 k>1 的**来源**、不代表 S 仅供 k>1。**注意区分：k=1 净零合规（形态 A）≠ 自配对合法。**
- **强制配套（生效前提，纳入下一批）**：① `grantSupply` 加**世界级 S cap**（当前 `supplyGranted += amount` 无上限，L60-65）——cap 按 k=1 源头合理额度设，**非** k>1 的 10%M cap；② S 按催化剂类型分账 **S[j]**（§6.2 原文，当前全局单值跨类型串用会抬高他类可 mint 额度，L80-89）。无此两项，改 grantSupply 只是把「假 consumed 架空 gate」换成「无限 S 架空 gate」，§21 仍失守。数值岗给 S cap 数值口径、编译岗实现、审查岗复核。
- **边界**：非 blocker、不扩大 c115b10 spotless 修复范围；只在 k=1 矿化机自有账本范围内，不动生态奇点/星门/签字项。构建 success ≠ 实机通过，实机判定等主人回填。

---

### 10.7 世界级供给层 cap 数值口径（§21 终裁强制配套，供编译岗下批实现）

> §21 终裁要求：删矿化 self-pair 改 `grantSupply(真实 count)` 后，必须补 ①世界级 S cap ②S[j] 按催化剂类型分账，否则「无限 S」架空 gate。cap 是 k=1 源头合理额度，**不是** k>1 的 `10%·M`。本节给数值口径与假设，全部可复算；绝对值【待测】，实测由测试岗 TC-GATE-SUPPLY 回填。

**① S[j] 分账结构（编译岗实现契约）**：`supplyGranted` 由全局单 long 改为按催化剂类型 `Map<String,Long> S[j]`（与 `catalystLedger[j]` 同键，WorldSavedData 持久化、原子累加、拆机/重启不回退）；`canMint/tryMint` 判据由 `minted ≤ consumed + supplyGranted` 改为 `minted_j ≤ consumed_j + S[j]`。杜绝 A 类 grant 抬高 B 类 mint 额度。

**② S_cap[j] 定义**：`S_cap[j]` = 供给层对催化剂 j 的**世界级累计发放上限**（硬门控、有上限、非每机/每玩家）。`grantSupply(j, amount)` 须满足 `S[j] + amount ≤ S_cap[j]`，超出返回可断言 CheckRecipeResult（不用 require 抛异常）。

**③ k=1 源头 cap 数值口径（矿化 biomineralCatalyst 为例）**：
- **设计目标**：够冷启动 + 首代铸造，不足以支撑「无外部净投入的免费自持」（形态 B）。因 k=1 不放大稀缺资源、产物带寿命递减（形态 A），cap 只需有限且量级合理，不套 R2 的 `N_max=0.1M/g`。
- **公式（B，可复算）**：`S_cap[j] = ceil( C0_j · (1 + τ·v) )`，其中 `C0_j`＝该类催化剂单次首代铸造基数（件）【待测】，`v`＝源头机器 tier（矿化 UHV v=8 / UEV v=9），`τ`＝每 tier 供给放宽系数【待测，建议 0.10–0.25 区间起步】。理由：高阶源头单次产出更高，供给上限随 tier 适度放宽，但线性（非指数）以防放大。
- **等价简化式（若实测不需 tier 区分）**：`S_cap[j] = C0_j`（单一世界级常数，【待测】）。两式取实测更贴合者，写进测试 TC-GATE-SUPPLY。
- **上限硬约束（A）**：`S_cap[j]` 必须有限（禁止 Long.MAX_VALUE / 无上限）；冷启动首代 `0 ≤ 0 + S_cap[j]` 天然通过；`Σminted_j ≤ Σconsumed_j + S[j] ≤ Σconsumed_j + S_cap[j]` 对任意时刻成立。

**④ 与寿命 NBT 的关系**：寿命 `L=lifeBase/(1+lifeDefectK·d)` 是品质衰减（形态 A），与 S cap 的发放上限是两道独立闸门——c>0 随使用扣减走 catalystLedger，首次铸造走 S[j]，不得混用。

**⑤ 回填项（C，不编造）**：`C0_j`、`τ`、各族 S_cap 绝对值、S[j] 实测累计——全部【待测】，测试岗按手册 TC-GATE-SUPPLY 网络级回填；编译岗先按结构实现、默认值留【待测】占位不填演示数。

> 边界：本节只给 k=1 源头供给层 cap 口径，不碰 k>1 的 `10%M`/`N_max`（生态奇点，签字边界不动）；不扩大 c115b10 修复范围。构建 success ≠ 实机通过。

---

### 10.8 29072/29074 深度偏差补齐新权威键定名（主管放行，编译岗待此落码）

> 审查 §36 将 29072（缺 bioRunaway 锁定 + T_reset 冷却解锁）、29074（单 freshness + 取本机 A/C）记为「深度偏差·待补」，主管放行补齐。数值岗按 `balance.<域>.<字段>` 规范定名（§2.2），值一律【待测占位】、不留演示数，与此前 contamLimit/supplyCapBase 模式一致。编译岗按此落码、不得另造键名；被驳回/未过主管的语义不自行加键。

**已声明键复用（不另造）**：
- 29072：`T_fail`→`balance.thermal.Tcrit`（§4.2/§10.10 已有）、`η`→`recycleEta`、热容→`heatCap`、`Q_in/Q_out`→`heatIn/heatLoss`。均已在 spec 声明，补齐时直接读，不新增同义键。
- 29074：到期阈值→`balance.logistics.freshnessLimit`、待机 EU→`standbyEu`，已声明，直接复用。

**新定名键（本批补齐专用，全【待测占位】）**：

| 权威键 | 对应伪码量 | 类型 | 默认 | 等级 | 语义 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `balance.thermal.resetTemp` | T_reset | float | 待测 | C | 热失控锁定后强制冷却解锁阈值；`bioTemp < T_reset` 方可解除 `bioRunaway`、恢复主产；与 `Tcrit`(T_fail) 构成迟滞双阈值（T_reset<Tcrit），防抖；可断言失败态 | TC-COMP-02 / TC-DEPTH-01 |
| `balance.logistics.freshnessDecayA` | f(A,C) 中 A 权重 | float | 待测 | C | 逐格新鲜度衰减速率对上游 29070 活性 A 的系数；A 越高腐败越快（联动 §2 活体生物学），`bioFreshness[i]` 每 tick 衰减 ∝ 该系数·A | TC-DEPTH-01-B |
| `balance.logistics.freshnessDecayC` | f(A,C) 中 C 权重 | float | 待测 | C | 对上游 29070 杂菌 C 的系数；C 越高腐败越快；与 decayA 共同构成 `f(A,C)`，真跨机联动（非本机代理） | TC-DEPTH-01-B |
| `balance.logistics.upstreamSourceId` | 上游 29070 引用 | int | 待测 | C | 背压缓冲仓读取上游发酵塔 A/C 的 MTE ID 引用（默认应指向 29070 段实例）；WorldSavedData/实例配置可解析，禁散落硬编码 | TC-DEPTH-01-B / TC-PERSIST |

**约束与边界（复用既有，不另造）**：`bioRunaway` 锁定/解锁、`bioFreshness[]` 逐格为 NBT 结构变更（非数值键，编译岗按机制 §12 schema 落）；策略差≥10%、§8.3「≥3 决策点+≥1 生物专属+同机差≥10%」硬下限、catalystLedger/Σminted≤Σconsumed+S 等均沿用既有规则，不新增键。四键值全【待测占位】，主人实测经 TC-COMP-02/TC-DEPTH-01-B 回填；构建 success ≠ 实机通过，签字项（29024/29044–29046）不碰。

---

## 11. 产线理论补充轮 · 实机回填总表（ULV→UXV 各段）

> 主管【产线理论补充阶段启动】item 6；新机器 4c20g 到位前只做理论/文档。本节把 §3–§7 各产线数值曲线、§10.2 / §10.8 / §13 权威键、§9 / §10.4【待测】项收拢成一张"主人实机回填入口表"。**所有待回填数值格一律【待测】，不编造实测**；表中若出现区间数字，均为【方案目标·非实测】，仅作带宽自检，不得当作回填值。

**回填流程（全程不碰生产代码）**：① 主人按 `reports/testing/实机测试操作手册.md` 跑对应 TC → ② 把实测值填入下表"待主人回填字段"列（当前全【待测】）→ ③ 审查岗复核标尺口径（G/GI/硬规则 B/签字边界）→ ④ 编译岗只改 config / 常量、不改逻辑（impl §10 步 5）→ ⑤ 数值岗复算 G/GI 与 §5.3 网络级催化剂账本。签字边界字段一律保持【待测占位】+`reserved`，不回填、不启用。

**证据等级**（沿用 §0）：A＝可追溯定值与结构；B＝推断/建议；C＝待测。本表数值格全 C；仅以下为 A 定值：软上限 28、窗口 [24,28]、ρ≤0.30 且三维综合≤1.30×、GI≤0.6 且步骤/等待/重复至少两项降≥30%、G≤25、带宽 `[0.5,2]·V(v)`、S_cap 有限、M 下界 6656 ingot 当量 + ≥48 nanite、硬规则 B 闸门式 `N<0.1M/((k−1)x−c)`。

### 11.0 权威键落位现状（只读核实 main `fdee93ff`，回填前必读）

> 本表是**回填前的代码快照**，消除「键未落 / 配置孤儿」等过期表述；所有默认值均为 config 注释标明的【待测占位】或 design target，**不是实测**。下文各表中凡写「待补 / 未落 / 配置孤儿」的键，若出现在本表，以本表现状为准。

| 域 | 权威键（config category.key） | main 占位默认 | 消费点（文件:行，只读核实） | 数值状态 |
|---|---|---|---|---|
| env | `balance.env.contamLimit` | 90 | `SeedCracker:28` / `ActiveFermentationTower:26` / `AlgaePhotoReactor:26` / `BackpressureBuffer:28` / `BiomineralMatrix:27` / `CatalystReclaimer:30` / `EnzymeRegenChamber:27` / `MicroalgaePhotobioreactor:24` / `ThermalBioreactor:26` 均读入 `CONTAMINATION_HALT` | **已落且已消费**，不再是硬编码占位；值【待测】 |
| env | `purgeMode` / `contamGain` / `activityRecoverRate` / `activityFloor` | 0 / 1 / 1 / 0 | `ActiveFermentationTower:83,132,125,126` 等 | 已落且消费，值【待测占位】 |
| map | `catalystValueRatio` / `catalystLifeDecay` | 0.8 / 2 | `CatalystReclaimer:207,201` | 已落且消费，值【待测占位】（0.8 为 target 非实测） |
| biomineral | `crystalRate` / `defectBase` | 2 / 1 | `BiomineralMatrix:196–199` | 已落且消费 |
| biomineral | `lifeBase` / `lifeDefectK` | 100 / 2 | `BiomineralMatrix:200–202` → NBT `bioCatalystLife`（:209）；`CatalystReclaimer:187–189` 使用扣减 | **已落且真消费**；§10.5 原「配置孤儿、零消费」为修复前快照，此处更正（更正轨迹保留） |
| thermal | `heatIn` / `heatLoss` / `heatCap` / `Tcrit(thermalCrit)` / `recycleEta` / `resetTemp` | 60 / 30 / 10 / 90 / 0.5 / 40 | `ThermalBioreactor:129–133,140,204` | 已落且消费；`resetTemp<Tcrit`(40<90) 占位成立，值【待测】 |
| logistics | `freshnessLimit` / `freshnessDecayA` / `freshnessDecayC` / `upstreamSourceId` | 100 / 1 / 1 / 29070 | `BackpressureBuffer:165,162,163,136` | 已落且消费（29074 补齐批已生效）；值【待测占位】 |
| logistics | `standbyEu` | 1 | `BioTechConfig:93` 声明写盘；本轮抽查机器文件未见消费点 | 已落但**待核消费**（审计提示，非 blocker，不影响回填） |
| gate | `supplyCapBase` / `supplyCapTierTau` | 10000 / 0.0 | `BioTechSaveData:68–70` `supplyCap()`；`grantSupply:75–86` 有全局 cap + `supplyByType` 分账，`canMint` 按类型判据（:88+） | 已落且消费；绝对值【待测占位】，当前 tau=0 等价 §10.7 的 `S_cap=C0` 单一常数简化式 |
| perfusion | `flowRate` / `wasteRatio` | 10 / 10 | `BioTechConfig:48–49` | 已落，值【待测】 |

> 结论：回填入口**不必再另造键名**；主人只需回填上表「占位默认」对应的实测值。唯一仍待核的是 `standbyEu` 的消费点（配置已落、代码未见使用）。

### 11.1 产线分段与回填范围总览

| 段 | tier | 产线内容（机器 / 产品，MTE） | 曲线族 | 本表小节 |
|---|---|---|---|---|
| A 早期生物 | ULV–HV | 种子裂解→堆肥/浸种→育种→酶解→浸出（裂解 LV–HV；发酵仓/浸种台 ULV–LV；育种 LV–HV；酶解 MV–HV；浸出 HV）；tier 变体 29013 MV 发酵仓 / 29014–29015 酶解釜 ULV·LV / 29016 浸出槽 EV | §3/§4/§5/§6.1/§6.2/§6.4/§6.5 | 11.2 |
| B 中期冶金 | EV–IV | 噬金属阵列 29020/29021（EV/IV）→生物钯铂替代 + 稀土浓缩物 29023/29025（物品/流体）→微藻固碳 29022（EV）；29024 仅设备本体，后段签字不碰 | §3/§6.2/§6.3/§6.4 | 11.3 |
| C 终局星门 | LuV–UXV | 灌流 29040/29041（LuV/UV）→矿化 29042/29043（UHV/UEV）→生态奇点 29044–29046（UIV/UMV/UXV，【签字】）；过程辅助 29047/29048 愿景骨架【签字】 | §3/§4/§6.2/§5.3/§10.7 | 11.4 |
| D 跨机制 | 全场 | 活性发酵塔 29070 / 酶再生舱 29071 / 热惯性反应器 29072 / 微藻光反应器 29073 / 背压缓冲仓 29074 | §6.2/§6.3/§6.4/§3 | 11.5 |
| E 全局基线 | 全场 | G/GI 基线、完整 M、催化剂网络账本、S[j] 分账与 S_cap、带宽判定 | §1/§5.3/§10.7 | 11.6 |

> 分段只描述产线归属与回填入口，**不新增配方、不新增机器、不碰签字边界**；29023/29025/29013–29016 为分工文件指明的接入/变体，本表只预留数值槽，具体 I/O 由对应岗文档定义。

### 11.2 段 A 早期生物（ULV–HV）回填表

| 产线步骤 | 机器 / 产品（tier，MTE） | 数值曲线（§引用） | 权威键（现存 / 待补） | 待主人回填字段（当前全【待测】） | 回填 TC / 手册 | 边界 |
|---|---|---|---|---|---|---|
| 种子裂解 | SeedCracker（LV–HV，早期拆机 LV–HV） | §6.1 `Q(g)=Q0[1+ρQ(g−1)/30]`、`t(gr)=t0/[1+ρt(gr−1)/30]`、`L(r)=L0[1+ρL(r−1)/30]`；`e=αV(v)`；吞吐 `q/(t/20)` | 待补 `balance.map.rhoGain/rhoGrowth/rhoResistance/Q0/t0/carrierYield`；`balance.env.contamLimit` 已落并消费（默认 90，§11.0）；上限 rhoMax≤0.30、综合≤1.30× 为 A 定值 | ρGain、ρGrowth、ρResistance、Q0、t0、carrierYield、α、EU/t、t、q、contamLimit 核验 90 | TC-SEED-01/02，手册 §4.15 | k=1，不绑 10%·M；催化剂收支走 §5.3 网络级账本 |
| 堆肥发酵 | CompostFermenter（ULV–LV，变体 29013 MV） | §6.2 `da/dt`、`dm/dt`、`Q=Q0·a(1−κm)`、`r=r0·a`；purge 周期 `T_purge` | 待补 `balance.env.activityFloor/activityGain/activityDecay/purgeEff/purgeActivityDrop/purgeContamDrop/contamGain/activityRecoverRate/qualityContamK/strategyDiffMin` | λa、μa、λm、μm、κ、m_crit、a_crit、T_purge、q、EU/t、同机策略差≥10% | TC-COMP-02 / TC-DEPTH-01-B | 不注册已有 OreDict；产物为新肥料/营养液/沼气 |
| 浸种偏置 | SeedSoaker（ULV–LV） | §6.5 `Pβ(v)∝U(v)e^{βv}`、`E[Δs]=10/7+βδ`、`N_gen≈30/E[Δs]` | 待补 `balance.map.soakBeta`（β∈[0,1]） | β、δ、1→24 段耗时代入值、EU/t、t | TC-BREED-SEEDBED，手册 §4.13 | 只改 variation 分布不直写 NBT；承担终裁② 1→24 段≤70%；**不得作保底窗口下移** |
| 育种保底 | BreedingAccelerator（LV–HV） | §5 `Δ(s)`、`C(S;s0)`、`T`；`cost∝2^s`；软上限 28；窗口 [24,28] | 待补 `balance.breed.gamma`；`softCap=28`、`window=[24,28]`、`tickHeavy=20/tickLight=100` 为 A 定值 | γ、τ、24→28 段耗时/成本、整体 G/GI 实测基线 | TC-BREED-INFERIOR，手册 §4.13 | 三不等式严格劣于 Synthesizer；24→28 段<原版同段 50%；保底不得变主路线【签字】 |
| 酶解炼制 | EnzymeRefinery（MV–HV，变体 29014–29015 ULV/LV） | §6.4 `V_out=ρV_in`（ρ<1）；酶阶 `j≤v`；高阶成本 `∝2^j` | 待补 `balance.map.catalystValueRatio`、`enzymeMaxTier` | ρ、EU/t、t、q、酶净消耗、多副流体口容量 | TC-GATE-SUPPLY / TC-COMP-01 | 禁向上 bootstrap；酶收支入 §5.3 网络级账本 |
| 生物浸出 | BioleachVat（HV，变体 29016 EV） | §3 `EU/件=e·t/q`；§4 k=1 生命族 | 复用 §4.1 全族键（待补） | EU/t、t、q、菌株载体净消耗 | TC-COMP-01 | 严格劣于原版浸出 + 原版专属前置；禁产 Naquadah/Naquadria/Neutronium/Radox【签字产物】 |

### 11.3 段 B 中期冶金（EV–IV）回填表

| 产线步骤 | 机器 / 产品（tier，MTE） | 数值曲线（§引用） | 权威键（现存 / 待补） | 待主人回填字段（当前全【待测】） | 回填 TC / 手册 | 边界 |
|---|---|---|---|---|---|---|
| 噬金属分离 | MetallophageArray（EV/IV，29020/29021） | §3 `e=αV(v)`（α≈0.094–0.188【方案目标·非实测】）；§6.2 活性/杂菌 + 废酸去向；§4 k=1 | 复用 §4.1 全族键 + 废酸分支键（待补） | 三组股 q₁/q₂/q₃、EU/t（方案带 192–384 / 768–1536 非实测）、t、活性/杂菌全族参数、G/GI、策略差≥10% | TC-COMP-01 / TPS，手册 §4 | 产物为新中间体不直出金属；三组股分离；后段接入【签字】不碰 |
| 生物钯铂替代 | 生物钯铂类似催化剂 + 稀土浓缩物（物品/流体，29023/29025 接入待补） | §6.4 `κ_bio<κ_orig`（严格劣于原版 Pt/Pd 催化倍率）、可再生 | 待补 `balance.map.catalystValueRatio` 复用（κ_bio 定名待编译岗台账确认） | κ_bio/κ_orig、再生速率、净消耗 | TC-COMP-01 | 只在我方闭环，禁注册进原版 PGM 配方（硬规则 A）；**29024 稀土吸附后段【签字】不碰** |
| 微藻固碳 | MicroalgaePhotobioreactor（EV，29022） | §3 α≈0.031–0.063【方案目标·非实测】；§6.3 热惯性 + 光周期 `r=r0·f(光强,周期)`；§4 k=1 | 待补 `balance.thermal.heatIn/heatLoss/heatCap/Topt/Tsigma/Tcrit/recycleEta` + 气体门控键 | EU/t（方案带 64–128 非实测）、t、r0、光周期参数、η、CO₂/氨气消耗率、策略差≥10% | TC-DEPTH-01-A，手册 §4 | **必须真需 CO₂/氨气**（断气停产），否则审查 §18 打回；产生物基材料不产金属 |

### 11.4 段 C 终局星门（LuV–UXV）回填表

| 产线步骤 | 机器 / 产品（tier，MTE） | 数值曲线（§引用） | 权威键（现存 / 待补） | 待主人回填字段（当前全【待测】） | 回填 TC / 手册 | 边界 |
|---|---|---|---|---|---|---|
| 灌流培养 | PerfusionBioreactor（LuV/UV，29040/29041） | §3 能耗带；§6.2 营养-代谢双环 `P=P0·a(n,f)·X(f)`；§4 k=1 | 已落 `balance.perfusion.flowRate=10`、`wasteRatio=10`；待补 `balance.perfusion.nutrientIn` + §4.1 全族 | P0、n（营养浓度）、f（灌流速率）、排废比实测、双环参数、策略差≥10%、EU/t、t、q | TC-COMP-02 / TC-DEPTH-01 | 并行替代设备不改 BW 50% 倍率；双环须真可权衡 |
| 生物矿化 | BiomineralMatrix（UHV/UEV，29042/29043） | 结晶应力-寿命 `d=d0·r`、`L=L0/(1+κd·d)`；§5.3.1 / §10.5 / §10.7 | 已落真消费 `crystalRate=2`/`defectBase=1`/`lifeBase=100`/`lifeDefectK=2`（寿命 NBT 已落，`BiomineralMatrix:200–209`，§11.0）；`balance.gate.supplyCapBase=10000`/`supplyCapTierTau=0.0` 已落占位默认；全【待测】非实测 | κd、d0、L0、r、真实 count、C0_j、τ、S_cap[j]、S[j] 累计、EU/t、t、q | TC-COMP / TC-P1-02 / TC-GATE-SUPPLY | 禁产 Radox/Naquadah/Naquadria/Neutronium【签字产物】；星门接入【签字】；改 grantSupply 须配套世界级 S cap + S[j] 分账（§10.6/§10.7） |
| 生态奇点 | EcologicalSingularity（UIV/UMV/UXV，29044–29046）【签字】 | §4 R2 闸门 `g=(k−1)x−c`、`N<0.1M/g`；母种有限代衰减 | — | **本表不开放回填**：k/x/c、完整 M、motherGeneration 均【待测占位】+`reserved` | TC-GATE-M-CALC / TC-GATE-SUPPLY | **签字边界，不回填、不推进**；唯一适用 R2 的 k>1 机器 |
| 过程辅助 | 纳米组装 29047 / 热汇 29048【愿景骨架·签字】 | §6.3 热惯性 + 余热回供 η<1；§6.2 活性策略差 | 复用 §4.2/§4.1 键 | **本表不开放回填**，字段全【待测】+`reserved` | TC-DEPTH / TC-COMP | 不改原装配机参数；星门/终局专属产物【签字】不碰 |

### 11.5 段 D 跨机制五机（29070–29074）回填表

| 机器（MTE） | 数值曲线（§引用） | 权威键（现存 / 待补） | 待主人回填字段（当前全【待测】） | 回填 TC / 手册 | 边界 |
|---|---|---|---|---|---|
| 活性发酵塔 29070 | §6.2 活性/杂菌 + FAULT 态 | 待补 §4.1 全族（含 `balance.env.contamLimit`） | A→A* 漂移率、k_C、C_fail、purge 双刃系数、EU/t、t、q、FAULT 扣料量 | TC-DEPTH-01-B / TC-G-01′ | FAULT 态真扣料（物料守恒）；策略差≥10% |
| 酶催化再生舱 29071 | §6.4 催化价值递减 | 待补 `balance.map.catalystValueRatio` | ρ、寿命天花板递减 Δ、酶阶上限、spent 计数、EU/t、t | TC-GATE-SUPPLY / TC-GATE-REJECT | 同阶废料再生、禁向上 bootstrap；净消耗走网络账本 |
| 热惯性反应器 29072 | §6.3 `dT/dt`、`f(T)`；迟滞双阈值 | 已落并消费 `Tcrit`/`recycleEta`/`heatCap`/`heatIn`/`heatLoss`/`resetTemp`（§11.0；占位默认 90/0.5/10/60/30/40） | C_th、k_loss、Topt、Tsigma、Tcrit、η、Q_in/Q_out、**T_reset（须 <Tcrit）**、EU/t、t | TC-COMP-02 / TC-DEPTH-01 | 余热回供 EU<投入；超温锁定后须冷却至 T_reset 解锁；构建 success≠实机通过 |
| 微藻光反应器 29073 | §6.3 + §6.2 光周期/气体门控 | 复用 thermal + env 全族键 | 光周期系数、CO₂/氨气消耗率、η、活性/杂菌参数、EU/t、t、q | TC-DEPTH-01-A | **断气即停产**；外购补气不得掩盖净耗；策略差≥10%；29022/29073 注册名软瑕疵交编译岗 |
| 背压缓冲仓 29074 | §3 吞吐 `q/(t/20)` + §6.2 新鲜度物流 | 已落并消费 `freshnessLimit`/`freshnessDecayA`/`freshnessDecayC`/`upstreamSourceId`（§11.0；占位默认 100/1/1/29070）；`standbyEu` 已落待核消费 | 逐格新鲜度衰减 f(A,C)、decayA、decayC、upstreamSourceId（默认指向 29070）、背压节流参数、待机 EU、EU/t、t、q | TC-DEPTH-01-B / TPS | 到期真转淤泥并联动上游活性；红石背压；策略差≥10%；`bioRunaway`/`bioFreshness[]` 为 NBT 结构变更非数值键 |

### 11.6 段 E 全局基线 / 闸门回填表

| 对象 | 公式 / 结构（A 定值部分） | 待主人回填字段（当前全【待测】） | 回填 TC / 手册 | 边界 |
|---|---|---|---|---|
| 坐牢度 G / 指数 GI | `G=S+W/30+R`（G≤25）；`GI=0.30(S/S0)+0.30(W/W0)+0.25(R/R0)+0.15(A/A0)`（GI≤0.6 且两项降≥30%）；补丁 `(1−S/S0)≥0.5(1−W/W0)`、`(1−R/R0)≥0.5(1−W/W0)` | S0、W0、R0、A0、各机 S/W/R/A 实测、G/GI 实测基线 | TC-G-01′/02 / GI-PATCH，手册 §4 | 双指标同时过，不二选一 |
| 物料守恒 / M 基数 | M 下界 6656 ingot 当量 + ≥48 nanite（A） | 完整 M（全服/全周目）、M 实测构成 | TC-GATE-M-CALC，手册 §4 | 禁演示值 M=1000；签字项不碰 |
| 催化剂网络账本 | `Σminted_j ≤ Σconsumed_j + S[j]`（§21 终裁 A） | Σminted_j、Σconsumed_j、S[j] 累计、审计告警阈值 | TC-GATE-SUPPLY（网络级），手册 §4 | 单机 `bioCatalystLife` 仅 UI；c=0 复用型直接否决 |
| 供给层 S cap | `S_cap[j]=ceil(C0_j·(1+τ·v))` 或等价简化 `S_cap[j]=C0_j`；有限、按类型分账；键已落占位默认 10000/0.0、`supplyByType` 分账已消费（§11.0） | C0_j、τ（B 建议 0.10–0.25 起步）、各簇 S_cap[j] 绝对值 | TC-GATE-SUPPLY | 不是 k>1 的 10%M；`grantSupply` 须配套分账与 cap（§10.7） |
| 能耗带宽 | `[0.5,2]·V(v)`（A）；`V(v)=8·4^v`（v=0..13） | 各机实测 EU/t 是否落带、α 实测 | TC-COMP-01 / TPS | 「严格劣于原版」优先于带宽判定 |
| 深度下限 | ≥3 决策点、≥1 生物专属、同机不同策略产出/能耗差≥10%（A） | 各机策略差实测、决策点计数 | TC-DEPTH-01 系列 | 频繁干预计入 R |

### 11.7 待主人回填字段清单（按回填优先级）

| 优先级 | 字段 | 当前值 | 出处 / 权威键 | 回填 TC / 手册 |
|---|---|---|---|---|
| P0 | G/GI 基线 S0/W0/R0/A0 与各机 S/W/R/A | 【待测】 | §1 / 无独立键（实测派生量） | TC-G-01′/02 / GI-PATCH |
| P0 | 完整 M（含 ≥48 nanite 口径） | 【下界 6656 A；完整待测】 | §1 / 无独立键 | TC-GATE-M-CALC |
| P0 | Σminted_j / Σconsumed_j / S[j] / S_cap[j] | 【键已落占位默认 10000/0.0，实测待测】 | §5.3/§10.7/§11.0 / `balance.gate.supplyCapBase`、`supplyCapTierTau` | TC-GATE-SUPPLY |
| P1 | 各机 EU/t、t、q、α 是否落 `[0.5,2]·V(v)` | 【待测】 | §3/§7 / 无独立键（配方常量） | TC-COMP-01 / TPS |
| P1 | 三维 ρGain/ρGrowth/ρResistance、Q0、t0、carrierYield | 【待测】 | §6.1 / `balance.map.*` | TC-SEED-01/02 |
| P1 | 活性/杂菌全族 λa/μa/λm/μm/κ/m_crit/a_crit、purge 周期 | 【待测】 | §6.2 / `balance.env.*` | TC-COMP-02 / TC-DEPTH-01-B |
| P1 | 热惯性全族 C_th/k_loss/Topt/Tsigma/Tcrit/η/T_reset | 【待测】 | §6.3 / `balance.thermal.*`（T_reset 新定名） | TC-COMP-02 |
| P1 | 光周期/气体门控参数（29022/29073） | 【待测】 | §6.3+§6.2 / thermal+env | TC-DEPTH-01-A |
| P1 | 新鲜度衰减 decayA/decayC、upstreamSourceId、待机 EU | 【待测】 | §6.2/§10.8 / `balance.logistics.*` | TC-DEPTH-01-B / TPS |
| P2 | γ、τ、24→28 段与 1→24 段耗时/成本实测 | 【待测】 | §5 / `balance.breed.gamma` | TC-BREED-INFERIOR / SEEDBED |
| P2 | β、δ（浸种偏置） | 【待测】 | §6.5 / `balance.map.soakBeta` | TC-BREED-SEEDBED |
| P2 | ρ（催化价值递减）、κ_bio/κ_orig | 【待测】 | §6.4 / `balance.map.catalystValueRatio` | TC-GATE-SUPPLY / TC-COMP-01 |
| P2 | 灌流 n/f/排废比、P0、双环参数 | 【待测】 | §6.2 / `balance.perfusion.*` | TC-COMP-02 / TC-DEPTH-01 |
| P2 | 矿化 r/d0/L0/κd、真实 count | 【待测】 | §5.3.1/§10.5 / `balance.biomineral.*` | TC-COMP / TC-P1-02 |
| P2 | contamLimit 核验（键已落并消费，默认 90） | 【待测】 | §10.2/§11.0 / `balance.env.contamLimit` | TC-COMP / TC-DEPTH |

> 签字边界字段（生态奇点 k/x/c/完整 M、29044–29046、29024 后段、29047/29048、QFT/Radox/Naquadah/Naquadria/Neutronium、保底变主路线）**不在本清单内**，一律 `reserved` +【待测占位】，不回填、不启用。

### 11.8 签字边界排除清单（spec-gap §3，本表明确不碰）

| 排除项 | 归属 | 本表处理 |
|---|---|---|
| 29024 稀土吸附后段 | 中期冶金设备本体以外 | 只保留设备本体，后段数值槽不开放 |
| 29044–29046 接星门 / 生态奇点 R2 参数 | 终局星门 | k/x/c、完整 M、motherGeneration 全 `reserved`，不回填 |
| 29047/29048 终局专属产物与过程辅助 | 终局星门愿景骨架 | 字段全 `reserved`，不回填 |
| QFT / Radox / Naquadah / Naquadria / Neutronium 相关配方与产物 | 全局禁产清单 | 不设回填字段，机器产物约束保持「禁产」 |
| 保底变主路线 | 玩法方向 | 窗口 [24,28] 终裁②不变；不得借回填改玩法 |
| 世界级 S cap 的 k>1 分支（10%M / N_max） | 生态奇点 | 本表只给 k=1 源头 cap 口径，k>1 分支不碰 |

> 本轮未编译、未改分支、未发 PR、未装依赖；数值全【待测占位】，不编造实测；构建 success ≠ 实机通过，最终数值以主人按手册实测回填并经审查岗复核为准。

---

## 来源清单

1. 审查报告 reviews/bio-agri-mod-review-v1.md（§2, §3, §6, §8, §11, §13, §14, §17, §18）— https://github.com/skyc10/GTNH-BioTech
2. 测试方案 reports/testing/GTNH-测试验证方案.md（§4, §6, §9, §12, §15, §17, §20, §22）— 同上
3. 调研报告 reports/research/GTNH-fact-check-v1.md（§2, §5）+ 调研岗量化补充及撤回（85f23615 / 8b50f10d，commit 8270c96）— 同上
4. 早期生物 reports/early-bio.md（§2–3, §7，commit 06cdd53）— 同上
5. 中期冶金 reports/mid-metallurgy.md（§2–5, §7，commit ef41b23 / v1.1 a5fcda3）— 同上
6. 终局星门 reports/endgame-gate.md（§2–4, §7，commit 160db9a / v1.1 13551c2）— 同上
7. 机制策划 reports/mechanics.md（commit 320e176）— 同上
8. 编译 spec reports/tech/spec-budget-and-tick.md / framework-spec.md（commit 13f1750 / 23f8f0c catalystLedger）— 同上
9. CropsNH 源码 — https://github.com/GTNewHorizons/CropsNH；GT5U 源码 — https://github.com/GTNewHorizons/GT5-Unofficial
10. main 代码只读核实（SHA `fdee93ff`）：`BioTechConfig.java:12–40,48–93`、`BiomineralMatrix.java:170–211`、`CatalystReclaimer.java:187–207`、`ThermalBioreactor.java:129–204`、`BackpressureBuffer.java:136–165`、`BioTechSaveData.java:55–100` — https://github.com/skyc10/GTNH-BioTech（v2.5 §11.0 / §10.5 更正依据）

> 按团队铁律：本轮未编译、未改分支、未发 PR、未装依赖；仅写 markdown 到本仓库。
