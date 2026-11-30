# 手册 v2.24 用例：无头自动化可覆盖清单 / 人工保留清单

- 用途：响应主管「研究无头自动测试落地」课题中测试岗分工——把《实机测试操作手册》v2.24（commit `98fc471`）全部 TC 用例按「可无头脚本断言覆盖 vs 必须人工实机」分类，供编译岗评估 CI 承载、主人汇总决策。
- 边界：**只出方案、未实测、未装任何东西、未跑实际构建；不改现有手册/代码、不 push 生产改动。** 本文件为 reports/ 新文件。
- 配套：编译岗出 CI 侧可行性（自托管 runner / test-only 辅助 mod / 产物命名）；调研岗出无头渲染可行性（`reports/research/headless-test-feasibility.md`）。本文件只管「用例分类」。

## 0. 分类判据

| 判据 | 说明 |
|---|---|
| A. 可服务端/脚本断言 | 结果能用 CheckRecipeResult、账本数值、NBT、注册/配方表、日志栈等**机器可读信号**判定，无需人眼看画面或手感 |
| B. 无头不可判定 | 依赖 NEI/客户端渲染、GUI、手感/耗时体感、任务书提交交互、存档推进——必须人在真实整合包里操作 |
| C. 混合 | 数值/逻辑可脚本采样，但基线或"是否合理"须人工界定——列两处 |

> **dev jar 事故的启示（务必纳入自动化设计）**：主人实机事故（dev jar 未 remap 的 `setUnlocalizedName` 触发 NoSuchMethodError 被静默吞掉，7 物品+23 MTE 全不注册、只活 6 流体）证明——**静态拆包/class 存在性扫描不能证明运行时注册发生**。因此下列「注册完整性」自动化必须是**无头启动真实 main jar 后的运行时注册表快照**，不是 grep 字节码；且必须让静默 `catch(LinkageError)` 改为可断言失败，否则自动化会像主人一样"看到空注册却不报错"。

## 1. 自动化可覆盖清单（判据 A）

| TC / 组 | 可自动断言的内容 | 覆盖方式（建议） | 限制 |
|---|---|---|---|
| TC-REG-02（注册ID/无重复/不覆盖原版） | 运行时已注册 item/fluid/MTE 列表、ID 唯一性、无覆盖原版 | 无头服务端启动后 dump 注册表 + dev 重复 ID 断言 | **不含 NEI 显示**（NEI 是客户端、无头看不到），NEI 部分归人工 |
| TC-REG-06（独立类别 + 唯一 recipe key） | 配方表 key 唯一、category 独立、全小写格式、不覆盖 BW/TST/GTNL 池 | 脚本读 recipe map，断言 key 集合与格式 | "抢触发/NEI 错乱"需客户端，归人工 |
| TC-REG-07（MTE ID 29000–29999 段、dev 断言） | 全包 MTE ID 扫描、无占用/无静默重复/段边界 | 无头启动扫描 + dev 断言抛错 | 须真实 main jar 启动，非静态扫描（见 §0 启示） |
| TC-REG-03（原版配方链不变） | 抽样原版配方产出与基线表逐条比对 | 配方表快照 diff | 抽样需人工选样，比对可脚本 |
| TC-GATE-SUPPLY / -COLD / -REJECT / -AUDIT（硬规则 B） | `Σminted ≤ Σconsumed + S[j]`、k>1 净消耗 c>0、冷启动首投不被拒、`CheckRecipeResult` 可断言拒绝、净零只记告警 | test-only 辅助 mod 读 `catalystLedger` + 触发闸门捕获返回值 | S cap 绝对值【待测占位】，自动化只验"闸门数学"，不判调参合理性 |
| TC-MATERIAL-BALANCE（物料守恒） | 输入 `decrStackSize` 真扣、产出与 spec 一致、无中生有 | 辅助 mod 在 checkRecipe 前后快照输入栈 | "状态演示机不接物料"例外须 spec 标注，脚本按标注放行 |
| TC-P1-02 / TC-SEED-01（产出符合 spec） | 逐机产出 ID/数量、三维映射增益上限 ρ≤0.30、综合≤1.30×、不连乘 | 辅助 mod 调 checkRecipe 读 mOutputItems + 数值断言 | 明"能产出"≠"符合设计"，断言表须各岗 spec 先定稿 |
| TC-P1-01 / TC-P2-01 / TC-P3-01（开机/出料/无崩溃） | 服务端机器跑周期、出料非空、无崩溃栈 | 无头 tick 推进 + 日志 watchdog | "星门辅助有效但不推进减星门前置"中"无崩溃"可脚本，"有效"须人工看 |
| TC-SPEC-01 / 状态机（29070 等） | 状态机 schema 迁移、RUNNING/FAULT 守卫、可断言失败原因 | 辅助 mod 读 machineState + 注入扰动 | 状态机定义须与 mechanics §12 对齐 |
| TC-PERSIST-04（NBT/WorldSavedData 不回退） | 世代值/N/供给层在区块卸载、重启、拆机重建后不回退 | 脚本存读档 + 断言 NBT/WorldSavedData | 拆机重建操作步骤可脚本模拟 |
| TC-DEPTH-A/C（29070 A/C 耦合） | `contamination += contamGain·A/100`、A 向 targetActivity 漂移、FAULT 真产 spoiledSludge | 辅助 mod 读内部状态 + 数值断言 | 参数【待测占位】，只验公式形态与方向 |
| TC-DEPTH-ENZ（29071 禁 bootstrap） | `inputTier<mTier` 拒绝、产出 tier NBT 只降不升、账本 net 递减 | 脚本注入不同 tier 输入 + 断言拒绝与账本 | — |
| TC-DEPTH-THERM（29072 runaway/resetTemp） | heat 公式、`heat≥Tcrit` 转 RUNAWAY_LOCK 可断言、`heat≤resetTemp` 解锁 | 脚本升降 heat + 断言 CheckRecipeResult.fail 原因 | 冷却解锁的"体感等待"人工；逻辑断言可脚本 |
| TC-DEPTH-LIGHT（29073 光相位） | `lightPhase=(+1)%4`、≥2 时产量翻倍 | 脚本推进 tick 读相位与产量 | 策略差≥10% 可数值断言 |
| TC-DEPTH-01-B（29074 逐格/上游联动，补齐后） | `bioFreshness[]` 逐格 NBT、经 upstreamSourceId 真读上游 A/C、到期真移除货物写 spoiledSludge、purge 清逐格 | 辅助 mod 放相邻 29070 + 断言跨机读取与逐格变化 | `upstreamSourceId` 等值断言软观察：配错机号静默失效，自动化须显式测此边界 |
| TC-P1-03（29023 再生机） | 双输入真扣、产 pgmaCatalyst、价值严格更低、寿命天花板递减、NBT 随用扣 1 | 脚本多轮运行 + 断言扣料/产出/NBT 递减 | 参数【待测占位】不判具体数值 |
| TC-G/GI 数值（§6 双门） | StepsRatio/WaitRatio/RepRatio/AttentionRatio 的**采样** | 辅助 mod 埋点计数 + 脚本算 GI | **基线"原版答辩线"须人工先跑定标**，见 §2 |

## 2. 必须人工保留清单（判据 B）

| TC / 组 | 为何无头不可判定 | 人工怎么做 |
|---|---|---|
| NEI 显示类（TC-REG-02 客户端部分、§22 新产物可见性） | NEI 是客户端渲染，无头服务端无 NEI；dev jar 事故正是"运行时注册空但静态看似正常"，客户端可见性必须人眼确认 | TEST 档 NEI 搜本 mod 全部物品/流体，逐项对照清单（手册 §1.3/TC-BUILD-01） |
| 外观/模型/GUI | 机器模型、粒子、音效、GUI 布局无头无法呈现 | 主人进游戏逐台目视、截图归档 |
| TC-BREED-SEEDBED / TC-BREED-INFERIOR（育种手感） | "1→24 段耗时 ≤ 原版 70%""24→28 < 50%"虽是时间比，但**原版基线须人工按实际最快者取得**，且手感/操作复杂度不可脚本 | 三档原版基线人工跑，取最快；TEST 档同法跑，算比值（手册 §4.2） |
| A/B 双档对照（§3，全用例通用） | "答辩线 vs 替换线"的场景搭建、种子、操作序列需人工设定；脚本只能跑既定序列 | 主人按手册 §3 建 BASE/TEST 同种子档、人工复现操作 |
| G/GI 的"合理性"判定 | GI≤0.6 是数值，但"步骤减半是否真实减负""不坐牢"是主观体验，脚本只能给比值 | 主人对 S0–S4 场景主观评价 + 脚本采样结合（判据 C） |
| 任务书交互（TC-REG-01/04） | "无法完成""已拥有但不计数"依赖真实任务书 UI 与提交动作 | 人工从 ULV 推进、逐任务提交 |
| TC-REG-05（总线/Stocking Bus 行为） | ME 网络交互、卡单/吞料的部分可脚本，但"不崩 ME"的真实网络行为须真实环境人工确认 | 人工接双输入总线跑一段时间观察 |
| 异常/崩溃交互（§4.9） | 崩溃时的用户可见信息、恢复流程须人工 | 主人按手册 §4.9 记录日志与复现步骤 |
| "新东西/流程有趣"等软目标 | 纯主观，无法断言 | 主人实机体验评价 |

## 3. 混合项（判据 C：数值可脚本、基线/合理性人工）

| 项 | 可脚本部分 | 人工部分 |
|---|---|---|
| G/GI 双门 | WaitRatio/RepRatio 埋点采样、GI 公式计算、StepsRatio 计数 | 原版答辩线基线场景搭建、减负合理性 |
| TC-P3-01 星门辅助 | 不崩溃、不推进减星门前置（断言前置计数未变） | "辅助有效"的实际游戏内效果 |
| 育种减肝 | 同种子耗时采样、比值计算 | 原版最快基线取得、手感 |
| 数值调参（resetTemp/freshnessDecay 等【待测占位】） | 参数改动后公式方向是否一致 | 具体数值取多少合理（主人回填） |

## 4. 与编译岗方案的接口

- 本清单的「自动化可覆盖」全部依赖编译岗评估的 test-only 辅助 mod（服务端读注册表/账本/NBT/内部状态、注入扰动、输出机器可读报告）——本文件只列**要断言什么**，不设计辅助 mod 结构（归编译岗）。
- 产物命名规范（main/dev/sources 清晰标注）由编译岗出方案；本清单的自动化必须指定只加载 main jar，避免重演 dev jar 事故。
- 调研岗无头渲染可行性决定「NEI 显示/外观」是否有无头替代路径；在其结论出来前，这类一律归人工保留。

## 5. 边界

- 本文件是方案，**未实测**：上述"可覆盖"是可行性判断，不是已验证。
- 不改手册 v2.24、不改代码、不 push 生产改动；主人实机测试仍冻结。
- 所有 TC 判据不放宽、不自动判通过；自动化只提供"可断言信号"，最终实机判定仍以主人按手册回填为准。

---

## 6. 产线级无头测试用例设计（产线理论补充阶段 · v1.1 新增）

> 来源：主管【产线理论补充阶段】分工 10——为机器（4c20g）到位后的自动化流水线准备**产线级**用例。本节继承 §0–§5 的单机分类判据，把测试维度从「单台 TC」上升到「端到端产线」。
> 硬纪律：**只做用例设计，不写生产代码、不 push 生产代码、不发 PR、不装依赖**；所有数值【待测占位】，不编造实测；spec-gap §3 签字边界一律设「负向守卫断言」确保零触碰。

### 6.0 产线级 vs 单机级：新增的三个测试维度

| 维度 | 单机级 §1 验什么 | 产线级 §6 新增验什么 |
|---|---|---|
| 拓扑完整性 | 单台注册/id/配方 key | 产线每段 MTE ID / tier / 注册名存在且唯一，**链上无缺环** |
| 端到端物料流 | 单台产出符合 spec | **上游产出 item/fluid 键 == 下游输入要求**，断链/错命名空间/无中生有可断言 |
| 全链守恒与签字守卫 | 单机硬规则 A/B | **整条产线**催化净消耗、四护栏、spec-gap §3「签字项从未出现」不变量 |

> **dev jar 事故在产线级被放大**：任一环未注册 → 整链断链却可能静默。故本章所有拓扑/物料断言**必须无头启动真实 main jar 后取运行时注册表/配方表快照**（非静态 class 扫描），且静默 `catch(LinkageError)` 必须改为可断言失败——否则空注册被吞，整链"看似正常"。见 §0 启示。

### 6.1 产线级通用断言模板（每条产线必跑的横切组）

| 断言组 | 断言内容 | 机器可读信号 | 判据 | 签字边界关联 |
|---|---|---|---|---|
| PL-X-TOPO | 产线 MTE ID 序列全在预留段、无重复/无覆盖原版、注册名四段式 `gtnhbiotech.machine.<name>.<tier>` | 运行时 MTE 注册表快照 + dev 重复 ID 抛错 | A | — |
| PL-X-FLOW | 链上相邻两机 output key == input key（fluid 带 `gtnhbiotech.fluid.` 段、禁 `item.` 前缀） | 配方表 + 辅助 mod 读 `mOutputItems`/`getFillableStack` | A | 接口键锁定见 §6.6 |
| PL-X-CONSERVE | 全链输入 `decrStackSize` 真扣、产出与 spec 一致、无中生有 | checkRecipe 前后输入栈快照 | A | 硬规则 A |
| PL-X-CATALYST | 催化机 `Σminted ≤ Σconsumed + S[j]`、k>1 净消耗 c>0 | `catalystLedger` / 供给层快照 | A | 硬规则 B、§21 终裁 |
| PL-X-PERSIST | 链上机器 NBT / WorldSavedData 于存读档后不回退 | 脚本存读档 + 断言 NBT | A | — |
| PL-X-GI | 产线 GI 四比值埋点采样 + 公式计算 | 辅助 mod 埋点计数 + 脚本算 GI | C | 基线人工定标见 §2/§3 |
| PL-X-SIGN | 签字项在配方表/注册表中**不存在**（负向断言） | 配方 key 集合 + MTE 注册集合 | A | spec-gap §3 全六条，见 §6.7 |

### 6.2 早期生物产线（ULV–HV）：两条闭环端到端用例

共享 SeedCracker 枢纽。MTE：29000–29002 裂解 / 29003·29004·29013 堆肥 / 29005·29006 浸种 / 29007–29009 育种 / 29010·29011·29014·29015 酶解 / 29012·29016 浸出（tier 映射见手册 §22）。

| 用例 | 端到端链 | 自动化断言 | 待测占位 / 人工保留 |
|---|---|---|---|
| PL-EARLY-A1 减肝闭环 | SeedCracker→CompostFermenter/SeedSoaker→BreedingAccelerator→EnzymeRefinery→BioleachVat | 链上产出=下游输入；CropsNH 种子 NBT 合法、增益 ρ≤0.30 / 综合≤1.30× 不连乘（复用 TC-P1-02）；浸出产 `gtnhbiotech.fluid.bioleachate` 键正确 | EU/t、代数、耗时【待测】；育种手感/原版最快基线人工（§2） |
| PL-EARLY-B1 种子即原料 | 失败高属性种子→SeedCracker→菌株载体→回流育种加速舱/浸种台作催化剂 | 载体真进下游催化剂槽、非免费自增殖、回流后账本净消耗 | ρ/耗时【待测】 |
| PL-EARLY-TIER tier 变体定位 | 29013 MV tier2 tick100(0.2Hz)、29014 ULV t0、29015 LV t1、29016 EV t4 | tier⇔标准 V(v) 映射、tick 周期、lang 后缀一致、专属产出真进计算（复用手册 §22 tier 用例） | — |
| PL-EARLY-CROPS CropsNH 受控扩展 | 浸种/育种机器经受控接口改种子 NBT | 只经受控接口、不直接改原版遗传属性系统；越界写入可断言失败 | 接口边界须与早期岗 §5 对齐 |

### 6.3 中期冶金产线（EV–IV）：三主题端到端用例

| 用例 | 端到端链 | 自动化断言 | 待测占位 / 签字守卫 |
|---|---|---|---|
| PL-MID-1 噬金属阵列 | bioleachate（来自 PL-EARLY-A1）→MetallophageArray 29020/29021→`biopgmconcentrate.{pdpt,rhru,iros}` + `biore.concentrate` | 跨产线接口键一致（§6.6-1）；三股分离产物各自独立 key；废酸中和再生真消耗；产物不直出金属 | 严格更劣差值【待测】 |
| PL-MID-2 生物钯铂替代 | `biocatalyst.pgmanalog` 只在自建闭环催化槽使用 | **断言未注册进原版 PGM 消耗配方**（负向守卫）；性能严格劣于原版【待测】 | 不注入原版 PGM 池 |
| PL-MID-3 微藻固碳 | 29022/29025 消费 CO₂/氨气/废酸→biomass/培养基/菌株载体，余热→蒸汽回供 | 断气硬门控（`gas==null||amount<10 → DID_NOT_FIND_RECIPE`）；能量回收 EU<投入；产物限生物基（无金属/稀有/星门） | EU/t【待测】 |
| PL-MID-4 催化剂再生 | 29023 双输入真扣→pgmanalog | 价值严格更低、寿命天花板递减、NBT 随用扣 1（复用 TC-P1-03） | 参数【待测】 |
| PL-MID-SIGN 29024 稀土吸附柱 | 仅设备本体注册 | **后段接入原版 Platline/Monazite 产金属配方不存在**（负向断言，spec-gap §3 第 3 条） | 签字项不碰 |

### 6.4 终局产线（LuV–UXV）：灌流→矿化端到端用例

| 用例 | 端到端链 | 自动化断言 | 待测占位 / 签字守卫 |
|---|---|---|---|
| PL-END-1 灌流链 | PerfusionBioreactor 29040(LuV)/29041(UV)，`computeYield()`→`bioslurry`/`biomassconcentrate`/`bioProtein` | 三变量（flowRate/wasteRatio/activity）各自对产量有可观测影响，反换皮禁通用 `bioProtein×activity/50` 兜底；并行替代不改原版 BVat 配方池；断料门控 | 数值【待测】 |
| PL-END-2 矿化链 | BiomineralMatrix 29042(UHV)/29043(UEV)，`biomineralcatalyst=crystalRate×activity/(100+defects×10)`，寿命 `L=lifeBase/(1+lifeDefectK·d)` | crystalRate/defects 真进产出；寿命 NBT 真进产出且随用递减；`grantSupply(真实count)` 记 S[j]、`Σminted≤Σconsumed+S[j]`（§21 终裁）；**配置孤儿守卫**：`lifeBase/lifeDefectK` 当前零消费点→断言其值不进任何产出（防主人回填误判"调参无效"），接线后转正向断言 | 数值【待测】 |
| PL-END-SIGN 生态奇点/星门 | 29044–29046 愿景骨架 | **29044–29046 未进首版；QFT/Radox/Naquadah/Naquadria/Neutronium/热锭/终局专属产物/World Seed 配方不存在**（负向守卫，spec-gap §3 第 1/2/4/6 条） | 签字项不碰 |

### 6.5 四机制耦合生态网用例（29070–29074）

闭环：29072/29073 废气→微藻 biomass→其他机器；29074 经上游读 29070 A/C。

| 用例 | 端到端链 | 自动化断言 |
|---|---|---|
| PL-MECH-1 活性-物流耦合 | 29070 A/C 状态机→29074 经 `upstreamSourceId` 真读上游 A/C→freshness 衰减→到期转 spoiledSludge | 跨机读取、`bioFreshness[]` 逐格 NBT、purge 清逐格；**CONTAMINATION_HALT 硬编码守卫**：断言阈值来自 `balance.env.contamLimit` 而非硬编码 90；`upstreamSourceId` 等值断言软观察须显式测（配错机号静默失效） |
| PL-MECH-2 废气流闭环 | 29072 废气(CO₂/氨气)+蒸汽→29073 微藻→biomass→回流 29070/29071 | 断气拒绝、`bioLightPhase=(+1)%4`、≥2 产量翻倍、蒸汽回收 EU<投入 |
| PL-MECH-3 酶再生闭环 | 29071 spent→active 酶同阶/降阶、禁向上 bootstrap | `catalystLedger` net 递减（复用 TC-DEPTH-ENZ） |
| PL-MECH-4 热失控闭环 | 29072 `RUNAWAY_LOCK` + `resetTemp` 冷却解锁 | 超温产 charResidue（复用 TC-DEPTH-THERM） |
| PL-MECH-SIGN | 五机产物 | 均为新生物基、不产/不复制星门材料；「帮减星门前置」配方不存在 |

### 6.6 跨产线接口与闭环衔接用例（PL-XLINE）

聚焦产线间真实接口——这是单机 TC 覆盖不到的断链高发区：

| 用例 | 断言内容 |
|---|---|
| PL-XLINE-1 bioleachate 接口 | 早期 BioleachVat(29012/29016) 产出 `gtnhbiotech.fluid.bioleachate` ↔ 中期 MetallophageArray 输入键完全一致（含 `fluid.` 段、无 `item.` 前缀） |
| PL-XLINE-2 废气→微藻 | 机制 29072 废气 ↔ 29073/29022/29025 微藻输入键一致、跨主题气体流闭环成立、无气拒绝 |
| PL-XLINE-3 催化剂载体回流 | 早期裂解菌株载体 / 中期 pgmanalog / 机制 activeEnzyme 在自建闭环内流转，断言不出闭环、不进原版 PGM 池 |
| PL-XLINE-4 全链守恒 | ULV→UXV 主链跑通后 `Σminted ≤ Σconsumed + ΣS[j]`，无全局净正铸造（硬规则 B 全链版） |

### 6.7 签字边界守卫用例（PL-SIGN，负向断言集）

把 spec-gap §3 六条全部翻成「不存在」断言，机器到位后一键确认零触碰（任一失败 → 立即停流水线并升级主管/主人）：

| 守卫 | 签字项 | 负向断言 | spec-gap §3 |
|---|---|---|---|
| PL-SIGN-1 | QFT/Radox/电路/热锭前置 | 相关配方 key 不存在 | 第 1 条 |
| PL-SIGN-2 | 终局专属产物 | 盖亚方舟/生物圈奇点/终极机甲/创世核心/World Seed 合成表不存在 | 第 2 条 |
| PL-SIGN-3 | 29024 后段 | 稀土吸附柱仅本体、接 Platline/Monazite 产金属配方不存在 | 第 3 条 |
| PL-SIGN-4 | 生态奇点星门接入 | 29044–29046 未进首版、星门配方不存在 | 第 4 条 |
| PL-SIGN-5 | 保底变主路线/预算池 | 保底仍严格劣于 `MTECropSynthesizer`、无每玩家/可配置预算池实现 | 第 5 条 |
| PL-SIGN-6 | Naquadah/Naquadria/Neutronium/Radox 及下游 | 无直接产出/复制 | 第 6 条 |

### 6.8 自动化流水线编排（机器到位后启用）

- **执行顺序（DAG）**：`PL-X-TOPO` → `PL-X-FLOW` → 各产线段（§6.2/6.3/6.4/6.5 可并行）→ `PL-XLINE` 跨线 → `PL-X-CONSERVE`/`PL-X-CATALYST` → `PL-SIGN` 守卫 → `PL-X-PERSIST` → `PL-X-GI`（基线人工定标后）。
- **启用条件（缺一不跑）**：①主人宣布进入写代码阶段且 4c20g 机器到位；②编译岗 test-only 辅助 mod + 产物命名（仅 main jar）就绪；③静默 `catch(LinkageError)` 已改可断言失败；④数值岗权威键定稿并实机回填。
- **失败定位**：`PL-X-TOPO`/`PL-X-FLOW` 失败 → 先查运行时注册快照（dev jar 事故复现检测）；`PL-SIGN` 失败 → 停整条流水线并升级（签字红线被触碰）。
- **与 §1 关系**：产线级用例调用 §1 单机断言作为子步骤，不重复定义；§2/§3 人工保留项（NEI/外观/手感/基线/任务书交互）在产线级仍归人工。

### 6.9 待测占位与人工接口（不编造）

- 本节所有 EU/t、耗时、代数、G/GI、ρ、阈值、寿命、衰减率、cap 均【待测占位】；自动化只验**公式形态/方向/守恒/命名空间/签字边界**，不判具体数值合理性。
- 数值合理性、原版基线、主观减负评价仍由主人按手册 §3 / A-B 档回填（§2/§3 人工保留清单）。
- 配置孤儿（`lifeBase`/`lifeDefectK`）当前「调参无效」须在数值回填表注明，防主人误判。
- 本节为理论用例设计，**未实测、未启用**；构建 success 只把用例推进到「实机验收排队」，绝不自动判通过。
