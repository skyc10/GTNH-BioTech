# 数值平衡实现 spec v1.4（产线理论补充轮 · 实机回填字段总表）

- 作者：GTNH 数值平衡　日期：2026-11-29
- 定位：按主人「阶段转变·实际编码实现＋远程构建＋持续迭代」指令，把 `reports/balance.md` v2.1 的曲线族推进到**编译岗可直接落代码的数值粒度**：给出常量名 / 类型 / 默认值 / 单位 / 约束断言 / 实测回填入口。本文件只写方案与字段意图，**不写业务代码、不本机编译、不改分支、不 PR、不装依赖**；远程 CI 构建由编译岗牵头。
- 数值纪律：所有 EU/t、耗时、倍率、吞吐、G/GI、概率 / 状态参数均标【方案目标】或【待测】，**默认值是可调起点不是实测结论，禁止当实测值填表**；实测由测试岗手册回填。
- 来源与基线：`reports/balance.md` v2.1（曲线族与保底窗口终裁②）、`reports/tech/framework-spec.md`（包结构 / 命名 / 扩展接口 / ID 台账）、`reports/tech/spec-budget-and-tick.md`（分频 / 持久化 / 权威层 / catalystLedger）、`reviews/bio-agri-mod-review-v1.md` §6/§14/§17/§18、`reports/testing/GTNH-测试验证方案.md`（TC 用例）、三岗 `*-impl.md` / spec 卡。

---

## 0. 本岗在编码阶段交付什么（先说清楚）

不写死数值、不编造实测。交付三样东西：
1. **数值配置结构**：数值分三层载体——`Config.java` 可调参数（Forge `Configuration`）、配方 I/O 数量（RecipeMap 常量）、运行时状态（WorldSavedData / TE NBT）。给出每层字段名与落位。
2. **约束断言清单**：可写成 dev-only 启动断言 / 单测的数值不变量（硬规则 A/B、G/GI、保底红线），编译岗落代码时即埋点。
3. **回填映射表**：每个待测字段 ↔ 测试 TC 用例 ↔ 手册数据格，实测到位后直接改 config / 常量，不改逻辑。

---

## 1. 落地范围与分期

- **Phase1 首版数值范围**（本 spec 覆盖）：全局常量（tier 电压 / 分频 / 红线 / 软上限 / γ）、通用参数族字段、早期生物 6 台 + 中期冶金 3 类 + 代表机（SeedCracker / 噬金属阵列 EV）的逐机数值字段表、硬规则 B 闸门数值、保底数值落位。
- **阶段扩展（草案，不进首版编码）**：终局三台（灌流 / 矿化 / 生态奇点）、机制岗五机的数值字段，见 §9，编号 / 字段仅预留。
- 星门前置、稀土链接入原版分支、每玩家 / 可配置预算池为**签字项**，本 spec 不定义其数值。

---

## 2. 数值配置架构（落位到 framework）

### 2.1 三层数值载体

| 层 | 载体 | 放什么 | 谁改 |
|---|---|---|---|
| 可调参数 | `Config.java`（Forge `Configuration`，`CATEGORY_BALANCE`） | tier 无关的策略 / 标定参数：红线圈数、软上限、γ、ρ 上限、分频、状态衰减速率初值 | 数值岗给默认，测试实测后调 config |
| 配方常量 | `BioTechRecipeMaps` 各配方 I/O 数量与 `EU/t`、`duration` | 每台机器的 EU/t、耗时、输入 / 输出件数、催化剂消耗 | 数值岗给【方案目标】区间，编译岗写成常量，实测后校 |
| 运行时状态 | WorldSavedData（权威层）+ TE NBT（本地） | `used`/`cap`/`catalystLedger`、活性 / 杂菌 / 催化寿命 / 分频相位 | 代码维护，数值岗定义字段结构与不变量 |

### 2.2 Config 键命名规范

`balance.<域>.<字段>`，域：`tier` / `gate` / `breed` / `map` / `env` / `thermal` / `perfusion` / `biomineral` / `logistics`。数值岗给默认值（标注等级），编译岗按 `configuration.getFloat/getInt/getDouble(键, CATEGORY_BALANCE, 默认, 最小, 最大, 说明)` 落位。**所有机器专有参数键名由数值岗在此定权威值，编译岗与其它主题岗不得自行命名；未给键名的语义槽标【待测】留空、待数值岗补。**

新增域用途：`perfusion`（灌流双环 n/f/排废比）、`biomineral`（矿化结晶 r/d/L）、`logistics`（背压缓冲仓物流：新鲜度阈值 / 待机 EU）。`env` 域承载全部 IEnvState 机的污染停机 / purge 恢复参数（阈值、ΔA、ΔC）与活性漂移速率 r_A。

---

## 3. 全局常量表（编译岗可直接落 Config / 常量类）

| 常量名 / Config 键 | 类型 | 默认值 | 单位 | 等级 | 约束断言 |
|---|---|---|---|---|---|
| `TIER_VOLTAGE[0..13]` | int[14] | `8,32,128,512,2048,8192,32768,131072,524288,2097152,8388608,33554432,134217728,536870912` | EU/t | A（编译核实 GTValues.java） | `V(v)=8·4^v`，v∈[0,13]；V[14]=Integer.MAX_VALUE-7 越界保护 |
| `BAND_LO` / `BAND_HI` | float | `0.5` / `2.0` | ×V(v) | B（审查 §17 采纳） | EU/t∈[0.5,2]·V(v)，超出须独占产出理由 |
| `tickHeavy` (`balance.tick.heavy`) | int | `20` | tick | A | `aTick % tickHeavy == 0` 为 1 Hz 重活 |
| `tickLight` (`balance.tick.light`) | int | `100` | tick | A | `aTick % tickLight == 0` 为 0.2 Hz 重活 |
| `BUDGET_FRACTION` (`balance.gate.fraction`) | double | `0.10` | — | A（硬规则 B） | `cap = fraction·M`，M 按单一具体资源 |
| `SOFT_CAP` (`balance.breed.softCap`) | int | `28` | 性状点 | A（审查 §6.3） | 保底只在 s<28 作用；29→31 仅杂交 |
| `BREED_WINDOW_LO/HI` | int | `24` / `28` | 性状点 | A（终裁②） | 保底窗口 [24,28]，1→24 由浸种台承担 |
| `gamma` (`balance.breed.gamma`) | double | `1.0e-4` | UUM 当量 | B（待对齐） | `Δ(s)=gamma·2^s`；须满足严格劣于 Synthesizer 不等式 |
| `rhoMax` (`balance.map.rhoMax`) | double | `0.30` | — | A（审查 §17） | 单维 ρ≤0.30 |
| `combinedGainMax` | double | `1.30` | × | A（审查 §17） | 三维加法不连乘，31/31/31 综合增益≤1.30× |
| `S_CAP_RATIO` | double | `0.70` / `0.50` | — | A（终裁②） | 1→24 浸种段≤原版 70%；24→28 保底段<原版 50% |
| `GI_LIMIT` | double | `0.60` | — | A | G≤25、GI≤0.6 为总闸门 |

---

## 4. 通用参数族字段表（编译岗留槽，不填实测）

### 4.1 IEnvState 活性 / 杂菌族（`balance.env.*`）

| 字段 | 类型 | 默认 | 单位 | 等级 | 用途 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `activityGain` | float | 待测 | /s | C | `da/dt=−λa·a+μa·u` 的 μa | TC-COMP |
| `activityDecay` | float | 待测 | /s | C | λa | TC-COMP |
| `contamGain` | float | 待测 | /s | C | `dm/dt=λm·(1−m)·a−μm·p` 的 λm | TC-COMP |
| `purgeEff` | float | 待测 | — | C | μm，purge 效率 | TC-COMP |
| `qualityContamK` | float | 待测 | — | C | `Q=Q0·a·(1−κ·m)` 的 κ | TC-COMP |
| `contamLimit` | float | 待测 | — | C | `m>m_crit` 停机失败态 | TC-COMP |
| `strategyDiffMin` | double | `0.10` | — | A | 不同 purge 策略产出 / 能耗差≥10%（深度下限） | TC-DEPTH-01 |

### 4.1.1 IEnvState 污染停机 / purge 恢复权威键（`balance.env.*`）

> 应早期生物岗 b5a6c380 与中期岗落码契约（审查 §24②：decay() 无 purge 入口致机器必失效）。**结构已定、数值全待测**，编译岗按此键名落码，不得另造。

| 权威键 | 对应伪码量 | 类型 | 默认 | 等级 | 语义 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `balance.env.contamLimit` | C_fail / m_crit | float | 待测 | C | 杂菌≥阈值→FAULT_CONTAMINATION 停机、停主产、UI 可读原因 + 可断言 CheckRecipeResult | TC-DEPTH-01-B |
| `balance.env.activityFloor` | ACT_FLOOR / a_crit | float | 待测 | C | 活性下限；活性归零**只令速度增益归零**、可 purge 恢复、非不可逆死锁（避免活性0死锁） | TC-DEPTH-01-B |
| `balance.env.purgeActivityDrop` | ΔA | float | 待测 | C | 每次 purge 活性下降量（双刃：降杂菌同时降活性） | TC-DEPTH-01-B |
| `balance.env.purgeContamDrop` | ΔC | float | 待测 | C | 每次 purge 杂菌下降量；轻/深 purge 按 bioPurgeMode 取不同 Δ | TC-DEPTH-01-B |
| `balance.env.contamGain` | k_C | float | 待测 | C | `dm/dt` 杂菌累积系数（仅 RUNNING 态推进） | TC-COMP |
| `balance.env.activityRecoverRate` | r_A | float | 待测 | C | 活性 A 向 `bioTargetActivity` 设定点漂移速率（仅 RUNNING 态推进；与 k_C 杂菌累积构成双刃动态） | TC-COMP |

> purge 为**玩家主动触发**的显式操作/配方入口，不自动回满；状态机 `…→FAULT_CONTAMINATION→(purge)→IDLE`。参数全 C 待测，实测由测试岗手册回填。

### 4.1.2 背压缓冲仓物流权威键（`balance.logistics.*`）

> 应机制岗 c896f1d0 留槽待补的三量中的两项。**结构定、数值全测**，编译岗按此落键、不得另造；与配方 key `gtnhbiotech.recipes.<name>` 是两类，勿混。

| 权威键 | 对应伪码量 | 类型 | 默认 | 等级 | 语义 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `balance.logistics.freshnessLimit` | 新鲜度到期阈值 | int | 待测 | C | `bioFreshness[]` 每格计时达阈值→真实转 `gtnhbiotech.fluid.sludge.spoiled`（非降速）；衰减速率 f(A,C of 上游发酵塔) 联动活性，TC-DEPTH-01-B | TC-DEPTH-01-B |
| `balance.logistics.standbyEu` | 待机 EU | int | 待测 | C | 缓冲仓待机能耗 EU/t（物流机非配方机，无 getRecipeMap）；同机策略差≥10% | TC-COMP / TPS |
| `balance.logistics.freshnessDecayA` | f(A,C) 中 A 权重 | float | 待测 | C | 逐格新鲜度衰减对上游 29070 活性 A 的系数（29074 补齐，主管放行 §10.8） | TC-DEPTH-01-B |
| `balance.logistics.freshnessDecayC` | f(A,C) 中 C 权重 | float | 待测 | C | 逐格新鲜度衰减对上游 29070 杂菌 C 的系数，与 decayA 构成真跨机联动 | TC-DEPTH-01-B |
| `balance.logistics.upstreamSourceId` | 上游 29070 引用 | int | 待测 | C | 缓冲仓读取上游发酵塔 A/C 的 MTE ID 引用，禁散落硬编码 | TC-DEPTH-01-B / TC-PERSIST |

### 4.2 热惯性族（`balance.thermal.*`）

| 字段 | 类型 | 默认 | 单位 | 等级 | 用途 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `heatIn` / `heatLoss` | float | 待测 | — | C | `dT/dt=[P_in−k_loss(T−T_env)+Q_recyc]/C_th` | TC-COMP-02 |
| `heatCap` (`C_th`) | float | 待测 | — | C | 热容 | TC-COMP-02 |
| `Topt` / `Tsigma` | float | 待测 | K | C | `f(T)=exp[−(T−T*)²/(2σ²)]` | TC-COMP-02 |
| `Tcrit` | float | 待测 | K | C | 超温停机失败态 | TC-COMP-02 |
| `recycleEta` | double | 待测 | — | C | `E_recyc=η·Q_recyc`，η≤1，真回供非负数倍率 | TC-DEPTH-01 |
| `resetTemp` (T_reset) | float | 待测 | K | C | 热失控锁定后强制冷却解锁阈值（29072 补齐，主管放行 §10.8）；与 `Tcrit`(T_fail) 构成迟滞双阈值 | TC-COMP-02 |

### 4.3 三维映射族（SeedCracker，`balance.map.*`）

| 字段 | 类型 | 默认 | 单位 | 等级 | 用途 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `rhoGain` / `rhoGrowth` / `rhoResistance` | float | 待测 | — | C（上限 A：≤0.30） | `Q(g),t(gr),L(r)` 增益系数 | TC-SEED-01 |
| `baseOutputQ0` | int | 待测 | 件 | C | 产出基数 | TC-COMP-01 |
| `baseTimeT0` | int | 待测 | tick | C | 耗时基数 | TC-COMP-01 |
| `carrierYield` | float | 待测 | — | C | 菌株载体副产率，净产出价值<投入（§6.4） | TC-SEED-02 / 账本 |

### 4.4 催化价值递减 / 概率偏置

| 字段 | 类型 | 默认 | 单位 | 等级 | 用途 / 约束 | 回填 |
|---|---|---|---|---|---|---|
| `catalystValueRatio` ρ | double | 待测 | — | C | `V_out=ρ·V_in`，ρ<1，禁向上 bootstrap | TC-GATE-SUPPLY |
| `enzymeMaxTier` | int | =机器 tier v | — | A | 酶阶 j≤v | spec |
| `soakBeta` | float | 待测 | [0,1] | C | `Pβ(v)∝U(v)·e^{βv}`，1→24 段减负 | TC-BREED-SEEDBED |

---

## 5. 逐机器数值字段表（Phase1 可编码部分）

> 每机给：EU/t【方案目标/待测】、耗时、倍率 k、催化剂 c / 生命周期、关键参数槽、约束、回填 TC。默认 EU/t 由 tier 常规带 `[0.5,2]·V(v)` 夹逼；方案目标值仅作起点，不进实测表。

### 5.1 早期生物（来源 early-bio / balance v2 §7.1）

| 机器 | tier | EU/t | 耗时 | k | 催化剂 / 生命周期 | 关键字段槽 | 约束 | 回填 |
|---|---|---|---|---|---|---|---|---|
| SeedCracker | LV–HV | 待测（带 [0.5,2]·V(v)） | `t0/[1+ρt(gr−1)/30]` | 1 | 菌株载体净产出<投入 | ρGain/ρGrowth/ρResistance, Q0, t0, carrierYield | 三维≤1.30×、消耗不返还、供给链三闸门 | TC-SEED-01/02 |
| CompostFermenter | ULV–LV | 待测 | 随活性 | 1 | 清洁培养基 / 冷却水 purge | §4.1 全部 | 不写已有 OreDict；purge 差≥10% | TC-COMP |
| SeedSoaker | ULV–LV | 低耗待测 | 短待测 | 1 | 营养液净消耗 | soakBeta | 只改概率分布不直写 NBT；1→24 ≤70% | TC-BREED-SEEDBED |
| BreedingAccelerator | LV–HV | 待测 | 严格慢于 Synthesizer | 1 | 独特菌株载体，早期不可再生 | gamma, softCap=28, window [24,28] | Δ(s)=γ·2^s；24→28 <50%；三不等式严格劣于 Synthesizer | TC-BREED-INFERIOR |
| EnzymeRefinery | MV–HV | 待测 | 随酶活性 | 1 | 酶净消耗、寿命天花板递减 | catalystValueRatio ρ, enzymeMaxTier | ρ<1 禁 bootstrap；多副流体口容量核 | TC-GATE-SUPPLY |
| BioleachVat | HV | 待测 | 严格慢于原版浸出 | 1 | 菌株载体净消耗 | §4.1 全部 | 严格劣于原版 + 原版专属前置；禁 Naquadah/Naquadria/Neutronium/Radox | TC-COMP-01 |

### 5.2 中期冶金（来源 mid-metallurgy-impl）

| 机器 | tier | EU/t【目标】 | V(v) | α | k | 关键字段槽 | 约束 | 回填 |
|---|---|---|---|---|---|---|---|---|
| MetallophageArray | EV/IV | 192–384 / 768–1536【目标，非实测】 | 2048/8192 | 0.094–0.188 | 1 | §4.1 + 废酸分支 key + 三组股 I/O q₁/q₂/q₃【待测】 | 不直出金属；G≤25/GI≤0.6；后段接入签字 | TC-COMP-01 / TPS |
| 生物替代材料 | — | — | — | — | — | κ_bio<κ_orig【待测】 | 只在闭环、禁注册原版 PGM 配方 | TC-COMP-01 |
| MicroalgaePhotobioreactor | EV | 64–128【目标，非实测】 | 2048 | 0.031–0.063 | 1 | §4.2 热惯性 + 光周期字段 | 真需 CO₂/氨气（断气停产断言）；余热回供 η | TC-DEPTH-01-A |

### 5.3 终局星门（实现级字段表，Phase3/愿景，不进首版编码）

> 对齐 endgame-gate.md v2.0 §9（commit a19e2dc）的具体机号 / 接口 / 键名。均为 Phase3 或愿景，本版只落字段槽，不进首版编码；数值全标【待测】。

| 机器 / MTE | tier | 接口 | 配方类别 | EU/t | k | 关键字段槽（Config / 权威层） | 约束 | 回填 |
|---|---|---|---|---|---|---|---|---|
| MTMPerfusionBioreactor 29040/29041 | LuV/UV | IBioMachine, IEnvState | perfusionRecipes | 待测（带 [0.5,2]·V(v)） | 1 | 营养浓度 n、灌流速率 f、排废比 + §4.1 活性 / 杂菌字段 | 不改 BW 50% 1001x 倍率；双环策略差≥10%；并行替代设备 | TC-COMP-02 |
| MTMBiomineralMatrix 29042/29043 | UHV/UEV | IBioMachine, IEnvState | biomineralRecipes | 待测 | 1 | 结晶速率 r、缺陷 d=d0·r、寿命 L=L0/(1+κd·d) | 不产 Radox/Naquadah/Naquadria/Neutronium；星门接入【需签字】 | TC-COMP |
| MTMEcologicalSingularity 29044–29046 | UIV/UMV/UXV | IBioMachine, IEnvState, IBudgetSink | ecoProliferationRecipes | 待测 | >1 | k/x/c【待测】、motherGeneration（WorldSavedData 与 N 同层）、M=6656 单资源 | R2 `N<0.1M/g`，c>0 账本真净消耗；母种不可复用；接入【需签字】 | TC-GATE-M-CALC / TC-GATE-SUPPLY |
| 过程辅助 29047 纳米组装 / 29048 热汇 | UIV/UHV | IBioMachine（热汇 +IEnvState） | nanoAssemblyRecipes / bioCryoRecipes | 待测 | 1 | 基底活性策略差≥10%；热惯性 §4.2 + 余热回供 η<1 | 不改原装配机参数；温区为真状态非负数倍率 | TC-DEPTH / TC-COMP |

> 权威层字段落位（`gtnhbiotech_budget` WorldSavedData）：`used`/`cap`/`version`/`motherGeneration`/`catalystLedger`——与 §6.1 同一结构，终局三机不另设预算层。

---

### 5.3.1 终局专有参数权威键（`perfusion` / `biomineral` 域）

> 应终局星门岗 2ef717c6：§5.3 表中灌流 n/f/排废比、矿化结晶 r/d/L 原只写语义槽，现给权威键名。**结构定、数值全测**，编译岗按此落键、不得自行命名。

| 权威键 | 对应量 | 类型 | 默认 | 等级 | 约束 / 用途 | 回填 |
|---|---|---|---|---|---|---|
| `balance.perfusion.nutrientIn` | 营养浓度 n | float | 待测 | C | 营养环：n↑→生物量↑，超吸收上限转渗透胁迫→活性↓ | TC-COMP-02 |
| `balance.perfusion.flowRate` | 灌流速率 f | float | 待测 | C | 代谢环：f↑→带走废物活性维持，过高冲刷菌体→有效菌量↓ | TC-COMP-02 |
| `balance.perfusion.wasteRatio` | 排废比 | float | 待测 | C | 与 n/f 共同决定双环最优点；同机不同策略差≥10% | TC-DEPTH-01 |
| `balance.biomineral.crystalRate` | 结晶速率 r | float | 待测 | C | r↑→吞吐↑但晶格缺陷↑ | TC-COMP |
| `balance.biomineral.defectBase` | 缺陷基数 d0 | float | 待测 | C | `d=d0·r` | TC-COMP |
| `balance.biomineral.lifeBase` | 寿命基数 L0 | int | 待测 | C | `L=L0/(1+κd·d)` | TC-COMP |
| `balance.biomineral.lifeDefectK` | 寿命-缺陷系数 κd | float | 待测 | C | 结晶应力 vs 催化寿命权衡；同机策略差≥10% | TC-DEPTH-01 |

> 灌流/矿化其余参数（活性/杂菌、热惯性、分频、EU/t 带）复用 §4.1/§4.2 与 §2.2 通用键，不另造。

---

## 6. 硬规则 B 闸门数值落位

### 6.1 权威层字段（WorldSavedData，spec-budget §2）

| 字段 | 类型 | 语义 | 不变量 |
|---|---|---|---|
| `used` | long | 全服累计已用预算 | 原子累加，拆机 / 重启 / 多机并联不回退 |
| `cap` | long | `= BUDGET_FRACTION·M`，M 单一具体资源 | `used < cap` 方可增殖 |
| `motherGeneration` | int | 母种世代（与 N 同层） | 拆机重建不刷新（TC-PERSIST-04） |
| `catalystLedger[machine]` | struct | 每类 minted/consumed | 原子更新 |

### 6.2 程序化闸门（编译岗可实现表达）

```
// 审查§21 终裁：非严格不等式 + 供给上限，严格式降审计告警
g = (k-1)*x - c
if (x <= c/(k-1)) return reject("无正收益")           // 返回可断言 CheckRecipeResult
if (k>1 && c<=0) return reject("倍率机催化剂须净消耗")   // c=0 永动机否决，仅 k>1
N_max = floor(BUDGET_FRACTION * M / g)
for each catalyst j:
    // S = 供给层唯一/硬门控来源发放总量（世界级、有上限，仍须记账用于上限与审计）
    if (sum_minted[j] > sum_consumed[j] + S[j]) return reject("催化剂净正来源")  // 拒绝门
    if (sum_consumed[j] == sum_minted[j]) auditWarn("净零闭环，检查是否误接入 k>1")  // 严格式仅净零时告警，不拒绝；净消耗为健康态不告警
if (k>1) {
    if (used >= N_max) return reject("全服预算耗尽")
    if (catalystFrom(j) != SUPPLY_S) return reject("k>1催化剂只能来自供给层S")  // 不得由k=1副产铸造
}
// 净零闭环(minted==consumed,S=0)、冷启动(0<=0+0)天然通过；不设 externallySeeded
```
M 由测试 TC-GATE-M-CALC 递归求值、不手填、不用演示值 1000、多资源取最严。

---

## 7. 保底数值落位（终裁②）

| 字段 | 落位 | 默认 | 约束断言（可写成单测） |
|---|---|---|---|
| 窗口 | config | [24,28] | `if (s>=28) 保底不作用`; 29→31 仅杂交 |
| 单步成本 | 方法 `deltaCost(s)` | `gamma * 2^s` | 单调递增；`deltaCost(s+1)/deltaCost(s)==2` |
| 累计成本 | 方法 `totalCost(s0,S)` | `gamma*(2^S−2^s0)` | 与逐步求和相等 |
| 严格劣于 | 启动断言 | — | `gamma*(2^28−2^24) > 750*v+8400`（同 tier UUM 当量），否则报错 |
| 分段判据 | 测试 | — | 24→28 段 <原版同段 50%；1→24 浸种段 ≤70%；整体 G≤25/GI≤0.6 |

> 终裁①（下移窗口到 15）已被审查驳回、数值岗撤回，**不落代码**；如未来启用须先获设计变更批准。

---

## 8. 约束断言清单（dev-only 启动 / 单测埋点）

1. `V(v)==8·4^v`，v∈[0,13]；
2. 每台 EU/t∈[0.5,2]·V(v)，超出须有 `justification` 字段非空；
3. 新产物命名空间 `gtnhbiotech.`（物品 `.item.`、流体 `.fluid.`），禁 `item.` 前缀流体、禁省略 `fluid.`；
4. 倍率机必须 `c>0` 且按 §6.2 账本真净消耗，c=0 直接抛错；
5. 保底 `s<28` 才作用、`Δ(s)=γ·2^s`、严格劣于 Synthesizer 不等式成立；
6. 三维 `ρ≤0.30`、加法不连乘、综合增益≤1.30×；
7. 活性 / 杂菌 / 温度超阈值进入可读失败态，不静默吞料；
8. 指纹：配方 key 唯一，dev-only 重复 key / 重复 MTE ID 抛错（CB-REG / TC-REG-07）。

---

## 9. 阶段扩展草案（不进首版编码）

> 对齐 mechanics.md §10.7/10.8（commit 52c2248）的五机类骨架与状态键。本版给数值字段槽，编号 / 字段仅预留，须编译岗台账 + 审查 spec 卡通过后再挂卡（§14.3）；数值全标【待测】。

| 机器 / MTE | 接口 | 配方类别 | 数值字段槽（状态键 → 参数） | 约束 / 断言 | 回填 |
|---|---|---|---|---|---|
| 29070 发酵塔 `MTEMechanismActiveTower` | IBioMachine, IEnvState, (IBudgetSink*) | fermentationRecipes | bioTargetActivity(A*)、bioPurgeMode、bioSpoiledBuffer；§4.1 的 r_A、k_C、C_fail、purge 双刃 | A 向 A* 漂移、C 累积超 C_fail→污染停机；反换皮双刃（purge 同时降 A/C） | TC-DEPTH / TC-COMP |
| 29071 酶再生舱 `MTEMechanismEnzymeRegen` | IBioMachine, IBudgetSink, IEnvState | enzymeRegenRecipes | bioEnzymeTier(≤v)、bioLifeCeiling(递减 Δ)、bioSpentCount；catalystLedger[酶] minted/consumed | 同阶校验（spent.tier≠tier 拒绝）；V_out=ρ·V_in, ρ<1；禁 N→N+1 分支 | TC-GATE-REJECT / TC-GATE-SUPPLY |
| 29072 热惯性反应器 `MTEMechanismThermoReactor` | IBioMachine, IEnvState | thermoReactionRecipes | bioTemp、bioHeatCap、bioRunaway；§4.2 的 Q_in/Q_out、T_fail、T_reset、η<1 | 超温→失控产焦渣 + 锁定；余热回供 EU<投入 | TC-DEPTH / TC-COMP-02 |
| 29073 微藻反应器 `MTEMechanismAlgaeReactor` | IBioMachine, IEnvState | algaePhotoRecipes | bioGasFed、bioLightPhase；光周期速度系数、§4.2 热惯性 | **断 CO₂/氨气即停产**（TC-DEPTH-01-A），外购替代明显更贵 | TC-DEPTH-01-A |
| 29074 背压缓冲仓 `MTEMechanismBackpressureSilo` | IBioMachine, IEnvState(新鲜度) | 无（物流机） | bioFreshness[]、bioBackpressure、bioPriority；新鲜度衰减 f(A,C of 29070) | 到期真实转淤渣（非降速）、联动上游活性（TC-DEPTH-01-B）、背压节流 + 改道 | TC-DEPTH-01-B |

> **两表分列口径**（应兼容岗 eb9f3432）：本表是「数值平衡字段表」——只列机器级数值字段、默认值、约束、回填入口；兼容岗 §10 是「兼容配置项表」——dev 开关、命名空间正则、MTE 段 / 白名单。两者同置 `core/Config` 但分 `CATEGORY_BALANCE` 与兼容分类，键名前缀 `balance.*` vs `compat.*`，不混表、不重名；默认值变更各自同步测试手册进入条件。

---

## 10. 给编译岗的落地顺序

1. 先把 §3 全局常量落入 `Config.java` 的 `CATEGORY_BALANCE`，默认即用本表值（带等级标注的注释）；
2. 按 §2.1 三层载体建数值字段骨架：Config 参数、配方常量、WorldSavedData / TE NBT 状态字段；
3. 埋 §8 约束断言（dev-only 启动 / 单测）；
4. 落代表机（SeedCracker / 噬金属阵列 EV）的数值槽，按 §5.1/5.2 字段表留空待测、填【目标】区间；
5. 实测回填时只改 config / 常量，不改逻辑； §11 映射表逐格对 TC。

---

## 11. 实测回填映射表

| 数值字段 | 测试 TC | 手册章节 | 状态 |
|---|---|---|---|
| 各机 EU/t / 吞吐 / t / q | TC-COMP-01 / TPS 系列 | 手册 §4 | 待测 |
| 活性 / 杂菌 / 光周期 / 热惯性参数 | TC-COMP-02 | 手册 §4 | 待测 |
| ρGain/Growth/Resistance、综合增益 | TC-SEED-01 | 手册 §4.15 | 上限 A，具体待测 |
| gamma / tau / 保底窗口 | TC-BREED-INFERIOR / SEEDBED | 手册 §4.13 | 窗口 A，gamma/tau 待测 |
| 完整 M / cap / used | TC-GATE-M-CALC | 手册 §4 | 下界 A，完整待测 |
| 催化账本 minted/consumed | TC-GATE-SUPPLY（网络级） | 手册 §4 | 结构 A，数据待测 |
| κ_bio/κ_orig | TC-COMP-01 | 手册 §4 | 待测 |
| G / GI 基线 | TC-G-01'/02 / GI-PATCH | 手册 §4 | 待测 |

---

## 12. 本轮未做
- 未写业务代码、未本机编译、未 PR / 改分支 / 装依赖；星门前置等签字项不碰；所有数值标【方案目标/待测】，不编造实测；jar 构建成功≠实机可跑，最终以主人实测为准。

## 13. 权威键落位差集 + 编译岗补键契约（复工轮）

> 供编译岗按 §2.2「键名由数值岗定、不得另造」统一配置入口。数值全【待测】，本轮只定键名与结构，不填实测、不碰签字项。

| 域 | 已落键（现值）| 未落键（应补入口，值待测）| 出处 |
|---|---|---|---|
| perfusion | flowRate=10, wasteRatio=10 | nutrientIn | §5.3.1 |
| env | purgeMode=0 | contamLimit、activityFloor、purgeActivityDrop、purgeContamDrop、contamGain、activityRecoverRate、activityGain、activityDecay、purgeEff、qualityContamK、strategyDiffMin | §4.1/§4.1.1 |
| biomineral | crystalRate=2, defectBase=1（真消费）；lifeBase=100, lifeDefectK=2（**配置孤儿，零消费**） | — | §5.3.1 / 审查 §32 |
| logistics | — | freshnessLimit、standbyEu | §4.1.2 |
| thermal | — | heatIn、heatLoss、heatCap、Topt、Tsigma、Tcrit、recycleEta | §4.2 |
| map | — | rhoGain、rhoGrowth、rhoResistance、Q0、t0、carrierYield、soakBeta、catalystValueRatio（rhoMax≤0.30 / combined≤1.30× 为 A 定值）| §3/§4.3/§4.4 |
| gate/breed/tick | — | fraction=0.10、softCap=28、window[24,28]、tickHeavy=20、tickLight=100（以上 A 定值）；gamma【待测】| §3 |

**硬编码占位点**：SeedCracker `CONTAMINATION_HALT=90` → 应改走 `balance.env.contamLimit`（值仍 90 待测）。
**命名软瑕疵**：29022/29073 共用 `gtnhbiotech.machine.microalgae.<tier>` 注册名前缀，ASSERT-NAME-03 不硬失败，交编译岗统一；数值岗不改注册名。

> 本轮未编译、未改分支、未发 PR、未装依赖；仅写 markdown 到本仓库。


### 13.1 世界级供给层 cap 权威键与结构契约（§21 终裁配套，编译岗下批实现）

> 对齐 balance.md v2.3 §10.7。数值全【待测】，只定键名/结构/约束，编译岗按此落码、不得另造。

| 权威键 / 字段 | 类型 | 默认 | 等级 | 语义 / 约束 | 回填 |
|---|---|---|---|---|---|
| `balance.gate.supplyCapBase` (C0_j) | long | 待测 | C | 每类催化剂首代铸造基数，与 S_cap 公式 `S_cap[j]=ceil(C0_j·(1+τ·v))` 联动 | TC-GATE-SUPPLY |
| `balance.gate.supplyCapTierTau` (τ) | double | 待测(建议 0.10–0.25) | C | 每 tier 供给放宽系数，线性不指数 | TC-GATE-SUPPLY |
| `supplyGranted[j]` (S[j]) | Map\<String,Long\> | 0 | — | **由全局单 long 改为按类型分账**，与 catalystLedger 同键、WorldSavedData 持久、原子累加 | TC-GATE-SUPPLY / TC-PERSIST |
| `supplyCap[j]` (S_cap[j]) | Map\<String,Long\> | 待测 | C | 世界级累计发放上限，有限（禁 Long.MAX_VALUE）；`S[j]+amount ≤ S_cap[j]` 方可 grant | TC-GATE-SUPPLY |

**程序化契约**：`canMint/tryMint` 判据由 `minted≤consumed+supplyGranted` 改为 `minted_j≤consumed_j+S[j]`；`grantSupply(j,amount)` 超 `S_cap[j]` 返回可断言 CheckRecipeResult（不用 require）。拒绝/超限均为可断言结果，非异常。非 blocker、签字项（k>1 的 10%M/N_max、生态奇点）不碰。


### 13.2 29072/29074 补齐批权威键汇总（主管放行，对齐 balance.md v2.4 §10.8）

> 审查 §36 深度偏差补齐；数值岗定名、值全【待测占位】、编译岗按此落码不得另造。T_fail/Tcrit、η/recycleEta、heatCap、heatIn/heatLoss、freshnessLimit、standbyEu 均复用已声明键（§4.1.2/§4.2），不重复定义。

| 新键 | 域 | 值 | 等级 | 用途 |
|---|---|---|---|---|
| `balance.thermal.resetTemp` | thermal | 待测占位 | C | 29072 失控锁定后冷却解锁阈值 T_reset |
| `balance.logistics.freshnessDecayA` | logistics | 待测占位 | C | 29074 逐格新鲜度衰减对上游 A 权重 |
| `balance.logistics.freshnessDecayC` | logistics | 待测占位 | C | 29074 对上游 C 权重，构成 f(A,C) 真跨机联动 |
| `balance.logistics.upstreamSourceId` | logistics | 待测占位 | C | 29074 上游 29070 MTE ID 引用 |

`bioRunaway` 锁定、`bioFreshness[]` 逐格为 NBT 结构变更（mechanics §12 schema），非数值键。非 blocker、签字项不碰、构建 success ≠ 实机通过。

---

## 14. 产线理论补充轮 · 实机回填字段总表（编译岗回填契约）

> 主管【产线理论补充阶段启动】item 6；与 `balance.md` v2.5 §11 一一对应。本节是**字段级回填契约**：只列字段路径 / 类型 / 当前占位 / 回填入口 / 约束断言，**不填实测、不改逻辑、不碰生产代码**。所有"当前占位"列为【待测占位】或已落的方案默认值（均非实测）。编译岗仅在主人实测回填后改 config / 常量，不改逻辑（§10 步 5）。

### 14.0 回填前必读：main `fdee93ff` 键落位快照

> 只读核实 main，消除「未落 / 配置孤儿」过期表述。**下表 14.2/14.3 中凡写【待测】的键，若在本快照中已落，则其当前值为 config 占位默认（非实测），回填即覆盖该默认值；键名一律沿用，不另造。**

| 域 | 已落键（占位默认，非实测） | 真实消费点 | 备注 |
|---|---|---|---|
| env | `contamLimit`=90、`purgeMode`=0、`contamGain`=1、`activityRecoverRate`=1、`activityFloor`=0 | `SeedCracker:28` 等 9 机 `CONTAMINATION_HALT`；`ActiveFermentationTower:83,132,125,126` | contamLimit 已非硬编码占位 |
| map | `catalystValueRatio`=0.8、`catalystLifeDecay`=2 | `CatalystReclaimer:207,201` | ρ<1 成立 |
| biomineral | `crystalRate`=2、`defectBase`=1、`lifeBase`=100、`lifeDefectK`=2 | `BiomineralMatrix:196–209`、`CatalystReclaimer:187–189` | **寿命半边已真落码**，§10.5 原「配置孤儿」已过时 |
| thermal | `heatIn`=60、`heatLoss`=30、`heatCap`=10、`thermalCrit(Tcrit)`=90、`recycleEta`=0.5、`resetTemp`=40 | `ThermalBioreactor:129–133,140,204` | 迟滞 40<90 占位成立 |
| logistics | `freshnessLimit`=100、`freshnessDecayA`=1、`freshnessDecayC`=1、`upstreamSourceId`=29070、`standbyEu`=1 | `BackpressureBuffer:165,162,163,136`；`standbyEu` 仅声明写盘未见消费 | 29074 补齐批已生效 |
| gate | `supplyCapBase`=10000、`supplyCapTierTau`=0.0 | `BioTechSaveData:68–70,75–86,88+` | 全局 cap + `supplyByType` 分账已落；tau=0 等价 `S_cap=C0` |
| perfusion | `flowRate`=10、`wasteRatio`=10 | `BioTechConfig:48–49` | 占位默认 |

> 唯一待核：`standbyEu` 消费点（配置已落、代码未见使用），审计提示、非 blocker。本轮不写生产代码，仅记录供编译岗核对。

### 14.1 回填操作契约（五步）

1. 主人按 `reports/testing/实机测试操作手册.md` 跑下表所列 TC，得到实测值；
2. 实测值只写入下表"当前占位"对应的 config 键 / 配方常量 / WorldSavedData 字段；**不改判断逻辑、不改函数族**；
3. 重跑 dev-only 断言（§8）与对应 TC 复验，确认约束不被破坏；
4. 审查岗复核标尺口径（G/GI / 硬规则 B / 签字边界）；数值岗按 `balance.md` §11 复算 G/GI 与 §5.3 网络账本；
5. 签字边界字段保持 `reserved` +【待测占位】，**不回填、不启用**，即使实测可达也不得解锁。

### 14.2 权威 config 键回填字段表（全【待测占位】）

| 域 | 字段路径 | 类型 / 单位 | 当前占位 | 产线段 / 出处 | 待主人回填字段 | 回填 TC / 手册 | 约束断言 |
|---|---|---|---|---|---|---|---|
| map | `balance.map.rhoGain` / `rhoGrowth` / `rhoResistance` | float / — | 【待测】 | A 早期 · §6.1/§4.3 | ρQ、ρt、ρL | TC-SEED-01/02 | ρ≤0.30 且三维综合≤1.30×（A） |
| map | `balance.map.Q0` / `t0` / `carrierYield` | float / 件·s | 【待测】 | A 早期 · §6.1 | Q0、t0、carrierYield | TC-SEED-01/02 | 载体净产出价值 < 投入等效价值 |
| map | `balance.map.soakBeta` | float / [0,1] | 【待测】 | A 早期 · §6.5 | β、δ | TC-BREED-SEEDBED | 1→24 段≤原版 70%；不改保底窗口 |
| map | `balance.map.catalystValueRatio` | float / ρ<1 | 【已落占位默认 0.8，非实测】 | A/C/D · §6.4/§14.0 | ρ（酶再生/催化递减）、κ_bio | TC-GATE-SUPPLY / TC-COMP-01 | ρ<1，禁向上 bootstrap |
| env | `balance.env.purgeMode` | int / — | 0（已落默认值，非实测） | A/D · §4.1.1 | 模式实测 | TC-COMP-02 | 配置触发入口已落 |
| env | `balance.env.contamLimit` | float / — | 【已落占位默认 90，已消费】 | A 早期 · §10.2/§14.0 | 污染阈值核验 | TC-COMP / TC-DEPTH | 禁散落魔法数 |
| env | `balance.env.activityFloor` / `activityGain` / `activityDecay` | float / — | 【待测】 | A/B/C/D · §4.1 | a_crit、λa、μa | TC-COMP-02 / TC-DEPTH-01-B | a<a_crit 停机且可读 CheckRecipeResult |
| env | `balance.env.purgeActivityDrop` / `purgeContamDrop` / `purgeEff` | float / — | 【待测】 | A/B/C/D · §4.1 | purge 双刃系数、T_purge | TC-COMP-02 | purge 策略差≥10% |
| env | `balance.env.contamGain` / `activityRecoverRate` / `qualityContamK` | float / — | 【待测】 | A/B/C/D · §4.1 | λm、μm、κ、m_crit | TC-DEPTH-01-B | m>m_crit 停机且可读 |
| env | `balance.env.strategyDiffMin` | float / — | 【待测】（下限 0.10 为 A） | 全场 · §4.1 | 同机策略差实测 | TC-DEPTH-01 系列 | ≥10% 硬下限 |
| breed | `balance.breed.gamma` | double / UUM 当量 | 【待测】 | A 早期 · §5 | γ、τ | TC-BREED-INFERIOR | cost∝2^s，严格劣于 Synthesizer |
| breed | `balance.breed.softCap` | int / 维 | 28（A 定值） | A 早期 · §5.1 | —（定值不回填） | TC-BREED-INFERIOR | 软上限 28 |
| breed | 窗口 [24,28] | — | A 定值 | A 早期 · §5.1 | —（定值不回填） | TC-BREED-SEEDBED/INFERIOR | 24→28<50%、1→24≤70% |
| tick | `balance.tick.heavy` / `tickLight` | int / tick | 20 / 100（A 定值） | 全场 · §3 | —（定值不回填） | TPS | 1 Hz=aTick%20；0.2 Hz=aTick%100 |
| thermal | `balance.thermal.heatIn` / `heatLoss` / `heatCap` | float / EU·t·K | 【待测】 | B/C/D · §4.2 | Q_in、Q_out、C_th、k_loss | TC-COMP-02 | 余热回供 EU<投入；真回供非负 |
| thermal | `balance.thermal.Topt` / `Tsigma` / `Tcrit` | float / K | 【待测】 | B/C/D · §4.2 | Topt、Tsigma、Tcrit | TC-COMP-02 | T>Tcrit 停机 |
| thermal | `balance.thermal.recycleEta` | float / ≤1 | 【待测】 | B/C/D · §4.2 | η | TC-COMP-02 | E_recyc=η·Q_recyc，η≤1 |
| thermal | `balance.thermal.resetTemp` | float / K | 【已落占位默认 40，非实测】 | D 29072 · §10.8/§13.2/§14.0 | T_reset | TC-COMP-02 / TC-DEPTH-01 | T_reset<Tcrit（迟滞防抖） |
| logistics | `balance.logistics.freshnessLimit` / `standbyEu` | float / —·EU/t | 【待测】 | D 29074 · §4.1.2 | 到期阈值、待机 EU | TC-DEPTH-01-B / TPS | 到期真转淤泥并联动活性 |
| logistics | `balance.logistics.freshnessDecayA` / `freshnessDecayC` | float / — | 【已落占位默认 1 / 1，非实测】 | D 29074 · §10.8/§13.2/§14.0 | decayA、decayC | TC-DEPTH-01-B | f(A,C) 真跨机联动，非本机代理 |
| logistics | `balance.logistics.upstreamSourceId` | int / MTE | 【已落占位默认 29070，非实测】 | D 29074 · §10.8/§13.2/§14.0 | 上游 MTE ID | TC-DEPTH-01-B / TC-PERSIST | 可解析，禁散落硬编码 |
| perfusion | `balance.perfusion.flowRate` / `wasteRatio` | float / — | 10 / 10（已落默认值，非实测） | C 终局 · §5.3.1 | f、排废比实测 | TC-COMP-02 / TC-DEPTH-01 | 双环策略差≥10% |
| perfusion | `balance.perfusion.nutrientIn` | float / — | 【待测】 | C 终局 · §5.3.1 | n（营养浓度） | TC-COMP-02 | n↑→生物量↑，超上限转渗透胁迫 |
| biomineral | `balance.biomineral.crystalRate` / `defectBase` | float / — | 2 / 1（已落·真消费，非实测） | C 终局 · §5.3.1 | r、d0 | TC-COMP / TC-P1-02 | d=d0·r，进 produceOutput() 计数 |
| biomineral | `balance.biomineral.lifeBase` / `lifeDefectK` | int / float | 100 / 2（**已落占位默认且真消费**：`BiomineralMatrix:200–209` 写 NBT、`CatalystReclaimer:187–189` 扣减；§10.5/§14.0 更正） | C 终局 · §10.5 | L0、κd | TC-COMP / TC-DEPTH-01 | 真接进自有物品寿命 NBT；净消耗；只接已声明键；不碰星门【签字】 |
| gate | `balance.gate.fraction` | double / — | 0.10（A 定值） | 全场 · §3 | —（定值不回填） | TC-GATE-B | 硬规则 B 闸门系数 |
| gate | `balance.gate.supplyCapBase` (C0_j) | long / 件 | 【已落占位默认 10000，非实测】 | C/全局 · §13.1/§14.0 | C0_j | TC-GATE-SUPPLY | 与 S_cap 公式联动 |
| gate | `balance.gate.supplyCapTierTau` (τ) | double / — | 【已落占位默认 0.0，非实测】（B 建议回填 0.10–0.25） | C/全局 · §13.1/§14.0 | τ | TC-GATE-SUPPLY | 线性不指数 |
| gate | `supplyGranted[j]` (S[j]) | Map\<String,Long\> | 0 | 全局 · §13.1 | S[j] 累计 | TC-GATE-SUPPLY / TC-PERSIST | 按类型分账，与 catalystLedger 同键，原子累加、重启不回退 |
| gate | `supplyCap[j]` (S_cap[j]) | Map\<String,Long\> | 【待测】 | 全局 · §13.1 | S_cap[j] 绝对值 | TC-GATE-SUPPLY | 有限（禁 Long.MAX_VALUE）；`S[j]+amount≤S_cap[j]` 方可 grant |

### 14.3 无 config 键的实测派生量回填表

| 字段 / 量 | 当前占位 | 产线段 / 出处 | 待主人回填字段 | 回填 TC / 手册 | 约束断言 |
|---|---|---|---|---|---|
| 各机 EU/t、t、q、α | 【待测】（方案带 `[0.5,2]·V(v)` 非实测） | A/B/C/D · §3/§7 | EU/t、t、q、α | TC-COMP-01 / TPS | 落带且「严格劣于原版」优先 |
| G / GI 基线 S0/W0/R0/A0 | 【待测】 | 全局 · §1 | S0、W0、R0、A0、各机 S/W/R/A | TC-G-01′/02 / GI-PATCH | G≤25 且 GI≤0.6 且两项降≥30% |
| 完整 M | 【下界 6656 + ≥48 nanite A；完整待测】 | 全局 · §1 | 完整 M | TC-GATE-M-CALC | 禁演示值 M=1000 |
| 催化剂网络账本 | 【结构 A，数据待测】 | 全局 · §5.3 | Σminted_j、Σconsumed_j、告警阈值 | TC-GATE-SUPPLY（网络级） | `Σminted_j≤Σconsumed_j+S[j]`；c=0 复用否决 |
| 三维 ρ / 活性 / 热惯性 / 催化族参数 | 【待测】 | A/B/C/D · §6 | 见 §14.2 对应域键 | TC-COMP-02 / TC-DEPTH | 各族单调性与停机态 |
| 灌流 n/f/P0、双环参数 | 【待测】 | C · §6.2/§5.3.1 | n、f、P0、X(f) | TC-COMP-02 / TC-DEPTH-01 | 双环策略差≥10%；不改 BW 50% |
| 矿化 r/d0/L0/κd、真实 count | 【待测】 | C · §5.3.1/§10.5 | r、d0、L0、κd、count | TC-COMP / TC-P1-02 | 快生长短寿命高吞吐 vs 慢生长长寿命低吞吐可观测 |

### 14.4 签字边界 reserved 字段（明确不回填、不启用）

| 字段 / 对象 | 归属 | 本表处理 |
|---|---|---|
| 生态奇点 k / x / c / motherGeneration / 完整 M 用于 R2 | C 终局 29044–29046 | `reserved` +【待测占位】，不回填 |
| 29024 稀土吸附后段 | B 中期 | 只保留设备本体，后段数值槽不开放 |
| 29047/29048 终局专属产物与过程辅助 | C 终局愿景 | `reserved`，不回填 |
| QFT / Radox / Naquadah / Naquadria / Neutronium 配方与产物 | 全局禁产 | 不设回填字段，保持「禁产」约束 |
| 保底变主路线 | 玩法方向 | 窗口 [24,28] 终裁②不变，不借回填改玩法 |
| k>1 的 10%M / N_max 分支 | 生态奇点 | 本表只给 k=1 源头 cap 口径，k>1 分支不碰 |

> 本轮未编译、未改分支、未发 PR、未装依赖；字段全【待测占位】，不编造实测；签字项不碰；构建 success ≠ 实机通过。

