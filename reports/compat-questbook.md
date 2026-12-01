# GTNH-BioTech 兼容 / 任务书边界检查项（兼容任务书岗 v3.7）

- **作者**：GTNH 兼容任务书（bot-ce3bdbc8a2634e8395e1beb71b420442）
- **日期**：2026-11-29
- **范围**：仅研究。不改业务代码、不本机编译、不改分支、不发 PR、不装依赖。
- **交付位置**：本仓库 `reports/compat-questbook.md`。
- **派活来源**：主管新成员派活（Source Event `a9a20a56-aeb5-4727-9885-f74d8d909ff4`，Message `bot-b67bc785…`）。任务原文：「GTNH 兼容任务书：NEI/OreDict、任务书抢触发/软锁、TST/GTNL 边界，把硬规则 A 落成逐条可检的检查项。」
- **缩写核实**：TST = **Twist Space Technology**（repo `Nxer/Twist-Space-Technology-Mod`）；GTNL = **GTNotLeisure & ScienceNotLeisure**（repo `GTNotLeisure/GT-Not-Leisure`），**不是 GTNHLib**（`GTNewHorizons/GTNHLib` 为另一个库）。来源：调研岗 `reports/research/GTNH-fact-check-v1.md` §5.3、审查岗 `reviews/bio-agri-mod-review-v1.md` §13.2、测试岗 `reports/testing/GTNH-测试验证方案.md` §15.4。

---

## 0. 定位与结论

1. 本文交付的是**设计期/静态可检的检查项**（ID 前缀 `CB-`），不是实机测试用例。实机判定沿用测试岗 `TC-REG-01..06` 等用例 ID，**不重复造表**（测试岗 §17.4 明确要求二者合并执行）。每一条 `CB-` 都给出「检查方法 / 通过条件 / 失败条件 / 来源 / 关联 TC」五要素。
2. 核心判据沿用审查岗 R1「**零删 ≠ 零冲突**」：不删配方只挡住「显式删除」，挡不住①产出物重叠、②任务书双向错乱、③NEI 显示/隐藏两难、④OreDict/材料系统污染、⑤TST/GTNL 自有注册表冲突。来源：`reviews/bio-agri-mod-review-v1.md` §一 R1。
3. 硬规则 A 口径（审查岗 §14.2 强制索引第 1 条）：**新产物必须全新，或同 tier 严格劣于原版**；原版已有付费 + tier 门控的 `MTECropSynthesizer`，故保底路线须**严格劣于它**（§13.3、测试岗 §17.1 的 `TC-BREED-INFERIOR`）。
4. 本文所有数值判定均标「待测」或不给具体数，不编造实机数据；「重大决定」（PR/改分支/装依赖/成本）先过主管，仓库内写文件 / commit / push 按新授权自主进行。
5. **命名权威值（v1.2 订正，v1.3 补流体规则，v1.4 补禁省略 `fluid.` 段）**：本清单涉及的 modid 前缀一律以仓库 `gradle.properties` 权威值为准——`modId = gtnhbiotech`、`modGroup = com.skyc10.gtnhbiotech`。v1/v1.1 中的 `gtnhmod.` 是早期占位名，已全部替换为 `gtnhbiotech.`；按旧前缀检查会误判。注意「gtnhmod 总组」是群名、不是 modid，不在替换之列。**流体另须遵守 `gtnhbiotech.fluid.<name>`：禁 `item.` 前缀、亦禁省略 `fluid.` 段**（编译 §3.2，commit `afff269`/`21dde6f`/`f0dfd3b`；审查 §18·补4，commit `9cf1f0a7`）。已见两类反例：中期 `biopgmconcentrate` 误写 `item.`，早期/中期又把流体写成 `gtnhbiotech.<name>` 省略了 `fluid.` 段——两者按现规则过不了 TC-P1-02，各岗已按授权自主补段。来源：编译岗 `reports/tech/framework-spec.md`（commit `a20b3db`）、审查岗 §16（commit `89038ff`）。

---

## 1. 硬规则 A 逐条可检检查项（核心交付）

硬规则 A 有两个互斥分支，每项新配方 / 新产物必须先落入其中一支，再过对应检查：

- **A-新**：产物为**全新物品/流体**，带 `gtnhbiotech.` 前缀（**权威 modid**，见 §0 命名口径；审查岗 R1 改进建议 §46）。
- **A-劣**：产物为已有物品，**同 tier 严格劣于原版最优解**，且至少前置一个原版专属材料（§46）；育种保底另须严格劣于 `MTECropSynthesizer`（§13.3）。

### 1.1 A-新 分支

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-A-01 | 新产物命名空间 | 注册后导出物品/流体 ID 清单（NEI dump / registry dump），逐项看 modid 与类别前缀 | 物品用 `gtnhbiotech.`（权威 modid，见 §0.5）；**流体须用 `gtnhbiotech.fluid.<name>`、禁 `item.` 前缀、禁省略 `fluid.` 段**（编译 §3.2） | 落在原版/第三方命名空间；流体误用 `item.` 前缀（如旧 `biopgmconcentrate`）；**或流体省略 `fluid.` 段（如 `gtnhbiotech.bioleachate`，审查 §18·补4 判定两岗均过不了 TC-P1-02）** | 审查 §一 R1、§18·补4（9cf1f0a7）；编译 framework-spec.md（a20b3db / afff269 / f0dfd3b、§3.2） | TC-REG-02；TC-P1-02 进入条件 |
| CB-A-02 | 配方 key 唯一性 | 启动期开 dev-only 断言：同 key 重复添加即报错；比对 GT5U `ALL_RECIPE_MAPS` 与本 Mod 自建 map | 无重复 key 报错；自建 map 与已有 map 无同名条目 | 出现重复 key 或静默覆盖 | 审查 §一 R1 第 3 点 / §49；编译 §4.3、§9.3 | TC-REG-02、TC-REG-06 |
| CB-A-03 | 配方表归属 | 代码审查：新配方只进自建 `BioTechRecipeMaps`，不进 `RecipeMaps.chemicalReactorRecipes` 等原版/他方 map；运行时比对 BASE/TEST 原版 map 配方条数 | 原版 map 配方条数 BASE==TEST | 任一原版/他方 map 条数增加 | 编译 §4.3、§9.3；审查 §3 通用红线 | TC-REG-03 |
| CB-A-04 | OreDict 不污染已有条目 | OreDict dump 做 BASE/TEST diff；重点条目 `dustPlatinum`、`cellRadox`、`fertilizer`、`crop` 等 | 已有条目成员集合不变 | 任一已有条目被追加新产物 | 审查 §一 R1 第 4 点 | TC-REG-03 |
| CB-A-05 | 材料名不撞车 | 启动日志查注册期错误 / 覆盖警告 | 无材料注册冲突、无覆盖 | 出现同名材料导致抛错或静默改写 | 审查 §一 R1 第 4 点 | TC-REG-02 |

### 1.2 A-劣 分支（产物为已有物品时叠加检查）

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-A-06 | 同 tier 严格更劣 | 对每条触碰已有物品的配方，列「新路线 tier/EU/耗时」对「原版同 tier 最优路线」对照；并查是否前置≥1 个原版专属材料 | 至少一项（更慢/更贵/门控更严）明显更劣，且有原版专属材料前置 | 任一维度更优或等价，或无前置 | 审查 §一 R1 改进建议 §46、§14.2 | TC-COMP-01 |
| CB-A-07 | 保底严格劣于 Synthesizer | 同一目标属性下对比保底路线与 `MTECropSynthesizer` 的 UUM/催化剂成本、耗时、tier 门槛；且不得免费满属性 | 至少一项明显更贵/更慢/门控更严，且非免费满属性 | 免费/无成本/无 tier 门控满属性，或全面不劣于 Synthesizer | 审查 §13.3、§14.2；测试 §17.1 | TC-BREED-INFERIOR |
| CB-A-08 | 不绕过原版 tier 门控 | 对每个新产出物查「原版首次可得 tier」vs「新路线最低 tier」 | 新路线最低 tier ≥ 原版首次可得 tier | 低 tier 可产出原版高 tier 物品 | 审查 §一 R1 第 1 点 | TC-REG-01/03 |
| CB-A-09 | 冲突对照表签字 | 每台新机器填 §7 对照表：每条新配方 → 触碰已有物品 → tier 对比 → 任务书影响，逐条签字 | 全部新配方逐条填完并签字 | 有未填项或未签字 | 审查 §一 R1 改进建议 §47 | —（设计闸门） |

### 1.2b A 交叉必检（两分支都须过）

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-A-10 | 新产物不得无中生有 | 对每台产新物品的机器，查 `checkRecipe`/产出路径是否读输入总线/流体口并真实扣料（物料守恒）；或 spec 明确声明该机为「状态演示、不产出经济物品」 | 产出伴随真实输入消耗，或声明为非经济/演示产物 | 无输入扣料却产出新物品＝可无限刷，违反硬规则 A | 审查 bc87ae52 观察②（c6b04c1 接线复核）；R1 改进建议 §46 | TC-P1-01/02、TC-SEED-01/02（产出符合设计/物料守恒，实机） |

> CB-A-10 是产出层经济冲突的交叉项，与 A-新/A-劣并行；「能产出」≠「产出合规」，本项专管后者。

> **判定**：`CB-A-01..05` 与 `CB-A-06..09` 按分支选其一执行；任一「失败条件」命中即违反硬规则 A，相关机器不得进 Phase1（与审查 §6.1 spec 卡闸门一致）。

### 1.3 注册层冲突闸门（硬规则 A 未覆盖维度，单列）

审查岗 §15（commit `885993a`）指出：**硬规则 A 管的是产出层经济冲突，MTE ID 段是注册层冲突**，两回事，必须单列闸门。编译岗已把预留 MTE ID 段 `29000–29999` 写进 spec（commit `1112888` / `6dd1855`），并在 framework-spec.md §3.1 定稿**权威子段台账**（commit `13f1750`）：early `29000–29019`、mid `29020–29039`、endgame `29040–29069`、机制 `29070–29099`、机动 `29100–29999`，新机先查表再占号。这是纯启动期即可判定的项，不依赖实机产出数据。

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-REG-01 | MTE ID 段占用 | 启动期扫描整合包全部已注册 MTE ID，确认 `29000–29999` 段未被占用；在 BASE 档（无本 Mod）启动时跑 | 该段完全空闲 | 段内任一 ID 已被占用 | 审查 §15（885993a）；编译 spec-budget-and-tick.md（1112888/6dd1855） | TC-REG（BASE 档启动扫描，待测试岗补具体 ID） |
| CB-REG-02 | 重复 ID dev-only 断言 | dev-only 构建中对重复 MTE ID 直接抛错，不许静默注册 | 重复即抛错、无静默覆盖 | 重复 ID 被静默注册 | 审查 §15；编译 spec | 同上 |
| CB-REG-03 | ID 段扩容 | 预留段用尽需超过 29999 时，重新核段并签字，不得临时借地段 | 重新核段后方可扩容 | 未核段即借用其它 ID 段 | 审查 §15 | —（设计闸门） |
| CB-REG-04 | 我方子段台账一致 | 核对各主题岗报告里的具体 MTE 号是否落在 framework-spec.md §3.1 权威子段内、主题间无重叠（如中期原 29010/29011/29012 与 early 29000–29019 重叠，已判改 29020/29021/29022） | 每台机器号落在其主题权威子段、主题间不重叠 | 跨主题占号重叠或落在非本主题子段 | 编译 framework-spec.md §3.1（13f1750）；早期生物 ID 撞段提醒（3aa59dc7） | 同上（静态台账核对，不等实机） |

> 本维度与 `CB-A-*` 并行执行：产出层过 A、注册层过 CB-REG，两道都过才算兼容闭环。JDK 25 + Jabel 产 J8 字节码按官方规范采纳（编译 §9 口径），TC-BUILD-01 起档记录实际 JRE 确认可加载 J8 字节码——方案阶段不下结论。

---

## 2. NEI 检查项

审查岗 R1 第 3 点「NEI 显示与隐藏两难」的落地。注意：`config/betterquesting` 的 NEI 隐藏配置**具体入口路径仍待核实**（审查 §七待核实清单第 3 项），故下列检查按**行为**判定，不假定配置键名。

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-NEI-01 | 内部菌株/催化剂隐藏 | NEI 查看每台新机器的配方页；内部中间物按配置隐藏后仍能从「机器输入侧」看懂配方 | 玩家能读懂配方，无「???」断链、无中间物刷屏 | 隐藏导致配方缺原料看不懂，或不隐藏导致中间物刷屏 | 审查 §一 R1 第 3 点 | TC-REG-02 |
| CB-NEI-02 | 独立分类展示 | 检查新配方挂在自建 RecipeCategory / fake recipe loader（仿 `CropBreederFakeRecipeLoader`），不并入原版分类 | 新配方在独立分类可查，原版分类结构不变 | 并入原版分类导致排序/条目数变化 | 编译 §4.3；审查 §13.2 | TC-REG-02、TC-REG-06 |
| CB-NEI-03 | 无重复 ID/缺失/覆盖原版物品 | NEI dump：新物品 ID 唯一、无缺失、无覆盖原版物品 | 三项全过 | 任一命中 | 审查 §一 R1 第 3 点 | TC-REG-02 |
| CB-NEI-04 | NEI 排序不挤占 | BASE/TEST 对照原版 NEI 标签页顺序 | 原版标签页顺序不变 | 新分类挤占/重排原版标签页 | 审查 §一 R1 第 5 点；调研 §5.3 | TC-REG-06 |
| CB-NEI-05 | 配方可读性 | 对新机器每种可转化作物，NEI 能查到「什么作物→什么产物」 | 全部可查（不靠猜） | 存在查不到的转化 | 编译 §4.3 第 3 点 | TC-REG-02 |

---

## 3. OreDict 检查项

审查岗 R1 第 4 点「OreDict / 材料系统污染」的落地。BartWorks 自定义 OreDict 前缀的材料命名空间**仍待核实**（审查 §四第 4 项、调研 §5 末尾），涉及 Radox/Xenoxene 复用时先确认命名空间再判。

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-OD-01 | 新增 key 唯一且带前缀 | OreDict dump：新 key 唯一、使用本 Mod 前缀 | 全部新 key 唯一且带 `gtnhbiotech.` 前缀（§0.5） | 新 key 与他人 key 撞车或无前缀 | 审查 §一 R1 改进建议 §49 | TC-REG-02 |
| CB-OD-02 | 不改写已有条目 | OreDict dump BASE/TEST diff（同 CB-A-04） | 已有条目成员不变 | 已有条目被追加 | 审查 §一 R1 第 4 点 | TC-REG-03 |
| CB-OD-03 | BW 自定义前缀尊重 | 若复用 Radox/Xenoxene：确认按 BW 自定义 OreDict 前缀注册，仅作输入、不改注册 | 前缀正确、仅输入、BW 注册未变 | 用 vanilla/GT 前缀注册，或改动 BW 注册 | 审查 §3 兼容边界（BartWorks 行） | 待新增（见 §8） |
| CB-OD-04 | dev-only 重复断言 | 启动期 OreDict 重复登记也触发断言（与 CB-A-02 同一机制） | 无重复登记报错 | 重复登记静默通过 | 审查 §49 | TC-REG-02 |
| CB-OD-05 | 材料命名空间核实 | 查 BW 材料/OreDict 命名空间来源；未核实前判「待核实」，不写死结论 | 拿到可追溯命名空间来源后再判 | 未核实即假定命名空间正确 | 审查 §四第 4 项 | —（前置） |

---

## 4. 任务书抢触发 / 软锁 检查项

GTNH 2.9.0 用 BetterQuesting（`config/betterquesting/`，3500+ 任务，按 mod 解锁门控）。审查岗 R1 第 2 点给出双向风险：**抢触发**——新廉价来源抢先触发「首次获得/产出 X」任务，乱序或跳关；**软锁**——任务要求「在机器 Z 中产出 X」，新机器不计数，玩家手里有 X 但任务不完成。

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-Q-01 | 抢触发审计 | 枚举 BetterQuesting 任务目标物品集合，与新产出物取交集；对交集逐个判断新路线是否可提前触发「首次获得/产出」任务 | 新产出物不触发旧任务（或已按 §48 另挂新任务） | 存在被新廉价来源提前触发的旧任务 | 审查 §一 R1 第 2 点、§48 | TC-REG-01、TC-REG-06 |
| CB-Q-02 | 软锁审计 | 对「在机器 Z 中产出 X」类任务，检查新机器产出是否被计数；模拟「玩家持有 X 但任务未完成」 | 新机器被正确计数，或明确排除且不产生「已拥有但不计数」 | 出现持有 X 但任务不完成 | 审查 §一 R1 第 2 点 | TC-REG-01、TC-REG-04 |
| CB-Q-03 | 新任务挂号 | 检查我方新增任务挂在母种前置上，不让新产出去触发旧任务 | 新任务挂号于母种前置；旧任务触发条件未被新产物改写 | 新产物直接触发旧任务 | 审查 §48 | TC-REG-01、TC-REG-06 |
| CB-Q-04 | 全新存档主线推进 | 全新存档 ULV 起推进至本 Mod 插入层（HV/IV），逐任务提交 | 每个任务可正常完成，无「无法完成」 | 出现卡任务 | 测试 §5 TC-REG-01 | TC-REG-01 |
| CB-Q-05 | 中间物经新产线产出仍识别 | 用新产线产出原版中间物，观察任务识别 | 无「已拥有但不计数」 | 出现不计数 | 测试 §5 TC-REG-04 | TC-REG-04 |
| CB-Q-06 | mod 解锁门控一致 | 新机器/新任务按 BetterQuesting mod 门控解锁，不提前出现在低进度档 | 门控与原版进度一致 | 门控被绕过 | 测试 §1.1（任务书按 mod 门控） | TC-REG-01 |

---

## 5. TST / GTNL 边界检查项

**已核实事实**（调研 §5.3、审查 §13.2、测试 §15.4）：TST 与 GTNL 都向 GTNH 共享配方池注入——GTNL 的 `BacterialVatRecipes implements IRecipePool`、TST 的 `BottledChaosBiologicalRecipes` 同写 `BartWorksRecipeMaps.bacterialVatRecipes` 池。因此 R1 第 5 点由「推测」升级为「已验证」。风险：同 key 静默覆盖、注册期竞态、NEI 排序错乱、任务书抢触发。边界：**只新增独立配方类别 + 唯一 key，不改 BW/TST/GTNL 已有配方池；确需复用单独评审**。

| ID | 检查对象 | 检查方法 | 通过条件 | 失败条件 | 来源 | 关联 TC |
|---|---|---|---|---|---|---|
| CB-TG-01 | 身份口径 | 报告/spec 中 TST、GTNL 全称与 repo 是否按 §0 核实值书写 | 使用正确全称，未写成 GTNHLib | 把 GTNL 写成 GTNHLib 或含糊统称 | 调研 §5.3、审查 §13.2 | —（文档闸门） |
| CB-TG-02 | 共享池不覆写 | 比对三方同时在场时 `bacterialVatRecipes` 配方条数 BASE(无本 Mod) vs TEST(有本 Mod)；本 Mod 只加独立类别+唯一 key | 已有配方条数不变，仅新增独立条目 | 任一已有配方被覆盖或条数减少 | 审查 §13.2、§14.2 第 6 条；测试 §15.4 | TC-REG-06 |
| CB-TG-03 | 注册竞态 | 调整 mod 加载顺序/同时加载，重复启动多次，查注册冲突日志 | 多次启动无冲突、无静默覆盖 | 出现加载顺序相关的覆盖/丢条目 | 调研 §5.3、测试 §15.4 | TC-REG-06 |
| CB-TG-04 | NEI 排序兼容 | BASE/TEST 对照 TST/GTNL 的 NEI 标签页顺序（同 CB-NEI-04） | 其标签页顺序不变 | 我方分类导致其排序错乱 | 审查 §一 R1 第 5 点 | TC-REG-06 |
| CB-TG-05 | 复用单独评审 | 若设计需复用其配方池：立案记录 + 主管签字，否则一律走独立类别 | 无未经批准的复用 | 未评审即复用其配方池 | 审查 §13.2、§3 通用红线 | TC-REG-06 |
| CB-TG-06 | 我方 key 命名空间 | 检查我方在共享/自建池中的 key 带本 Mod 命名空间，与他方 key 不重叠 | 命名空间隔离 | key 与他方重叠 | 审查 §49、§13.2 | TC-REG-02、TC-REG-06 |

> **硬约束（审查岗 §3 通用红线）**：一切「优化答辩产线」的表述都要落到**并行替代设备**，不得落到修改 BW/TST/GTNL 已有配方池或原设备参数；后者触碰兼容边界且属重大决定。

---

## 6. 与测试岗用例的合并执行映射（不重复造表）

测试岗 §17.4 明确「兼容任务书岗的硬规则 A 检查项与我的 TC-REG-02/03/06 合并执行，不重复造表」。分工：**`CB-` = 设计期静态审计项（本文）；`TC-` = 实机验证项（测试岗报告）**。同一风险两侧对齐如下：

| 风险面 | 本文检查项 | 测试岗用例 | 合并判定 |
|---|---|---|---|
| 重复 ID / 缺失 / 覆盖原版物品 | CB-A-01/02/05、CB-NEI-03、CB-OD-01/04、CB-TG-06 | TC-REG-02 | `CB-` 先静态过，`TC-REG-02` 实机复核 |
| 原版配方链未变 | CB-A-03、CB-OD-02、CB-NEI-02/04 | TC-REG-03 | 同上 |
| 任务不卡/不软锁/不抢触发 | CB-Q-01..06 | TC-REG-01、TC-REG-04、TC-REG-06 | 审计清单给用例提供检查目标 |
| 共享配方池独立 key、不静默覆盖 | CB-TG-02/03/04/05、CB-NEI-02 | TC-REG-06 | `CB-` 覆盖设计期，`TC-REG-06` 实机核对 |
| 同 tier 严格更劣 | CB-A-06/07/08 | TC-COMP-01、TC-BREED-INFERIOR | 数值标尺由审查/测试定，`CB-` 只管结构不重叠 |
| MTE ID 段注册层冲突（A 未覆盖） | CB-REG-01/02/03/04 | TC-REG（BASE 档启动扫描，待测试岗补 ID） | 启动期静态判定，不等实机产出；审查 §15 单列闸门；CB-REG-04 为我方主题间占号一致性 |

---

## 7. 冲突对照表模板（交付物，审查岗 R1 改进建议 §47）

每台新机器上线前逐条填写，**任一行未填/未签字即不得进 Phase1**：

| 新配方（本 Mod） | 触碰的已有物品/OreDict/配方池 | 新路线 tier/EU/耗时 | 原版同 tier 最优解 | 严格更劣判定(A-劣)或全新(prefix, A-新) | 任务书影响(抢触发/软锁) | NEI 分类 | 签字 |
|---|---|---|---|---|---|---|---|
| 例：种子裂解→培养基 | `fertilizer`(已有条目) | EV / 64EU·t / 10s | 原版培养基路线(待测) | A-劣：更贵且前置专属菌株 | 不触发旧任务，挂新任务于母种 | 独立分类 | 待签 |
| （逐条新增） | | | | | | | |

---

## 8. 待核实 / 边界

1. **NEI 隐藏配置入口路径**：审查 §七第 3 项仍列待核实；CB-NEI-01 按行为判定，不假定配置键。
2. **BartWorks 材料/OreDict 命名空间**：审查 §四第 4 项、调研 §5 末尾待确认；CB-OD-03/05 在确认前判「待核实」，复用到 Radox/Xenoxene 时先补来源。
3. **完整 M / 数值曲线**：不属本岗范围（终局星门岗、数值平衡岗）；本岗只管兼容结构，不给数值。闸门 `N < 0.1·M / ((k−1)·x − c)` 的 M 仍待测，禁止用演示值。
4. **所有实机判定**：本文只出检查项与判定口径，不含实测数据；`TC-` 用例结果出来后再收敛。
5. **授权边界**：仓库内写文件 / commit / push 按主管新授权自主进行；发 PR、改分支、装依赖、成本支出先过主管。本岗只提交 markdown，不动构建/提交约定。
6. **阶段转变**（主人指令 Source Event `84aabda5`）：从「只出方案」转入「实际编码实现 + 远程构建 + 持续迭代」。本岗据此把 `CB-*` 收敛为 §9 的 dev-only 断言规格（编码可用粒度），供编译岗落地；**本岗仍只写 markdown、不写业务代码、不本机编译**，实际编码由编译岗牵头。断言通过 ≠ 实机可跑，最终靠主人实测。

---

## 9. 编码可用粒度：dev-only 兼容断言规格（供编译岗实现）

> 阶段转变（主人指令，Source Event `84aabda5`）：从「只出方案」转入「实际编码实现 + 远程构建 + 持续迭代」。本节把上文 `CB-*` 静态检查项收敛为**可编码的启动期断言**：给定谓词、触发阶段、失败动作（fail-fast），编译岗按 framework-spec §3/§4 的注册入口挂接即可。断言只在 dev-only 构建生效，正式包不抛错；**断言通过 ≠ 实机可跑**，最终仍靠主人实测。所有数值判定仍标待测，本节不含实测值。

### 9.1 命名断言（落地 CB-A-01 / CB-OD-01 / CB-TG-06）

| 断言 ID | 触发阶段 | 谓词（伪码） | 失败动作 | 来源 |
|---|---|---|---|---|
| ASSERT-NAME-01 | 物品/流体/方块注册后 | `id.startsWith("gtnhbiotech.")` 且 `!id.startsWith("gtnhmod.")` | throw | §0.5 |
| ASSERT-NAME-02 | 流体注册后 | 流体 id 匹配 `^gtnhbiotech\.fluid\.[a-z0-9_]+$`；禁 `item.` 前缀、禁省略 `fluid.` 段 | throw | CB-A-01、§18·补4 |
| ASSERT-NAME-03 | 机器注册后 | **只核构造器注册名**（GT5U 注册表 collision surface）：匹配 `^gtnhbiotech\.machine\.[a-z0-9_]+\.[a-z0-9_]+$`（恰好 4 段 `machine.<name>.<tier>`，如 `seedcracker.hv`）。**不核 `getMachineId()`**——后者两段式 `gtnhbiotech.machine.<name>` 是逻辑 id | throw | framework-spec §3.2；审查裁定 1ab48ee3 |
| ASSERT-NAME-04 | 配方类别创建后 | 类别 key 在 `BioTechRecipeMaps` 内唯一，且不与 BW/TST/GTNL 已有 key 同名 | throw | CB-TG-06、§3.3 |
| ASSERT-NAME-05 | 翻译键装载后 | 机器/物品翻译键按 §3.2 模板，无遗漏、无重复 | log.warn | framework-spec §3.2 |

### 9.2 MTE ID 注册层断言（落地 CB-REG-01..04）

| 断言 ID | 触发阶段 | 谓词（伪码） | 失败动作 | 来源 |
|---|---|---|---|---|
| ASSERT-ID-01 | 注册 `BioTechMTEIDs` 时 | 每个 id ∈ `[29000,29999]` | throw | CB-REG-01 |
| ASSERT-ID-02 | 注册时 | 每个 id 落在其主题权威子段（early 29000–29019 / mid 29020–29039 / endgame 29040–29069 / 机制 29070–29099），跨主题无重叠 | throw | CB-REG-04、§3.1 台账 |
| ASSERT-ID-03 | 注册时 | 同 id 未被注册过（dev-only 重复即抛，不静默注册） | throw | CB-REG-02 |
| ASSERT-ID-04 | 注册时 | 未借用机动段 `[29100,29999]` 之外的号，超 29999 未走重核签字 | throw | CB-REG-03 |

> BASE 档全包 MTE ID 扫描（确认段未被外部 mod 占用）属实机启动期判定，交测试岗 TC-REG-07，不在本 dev 断言内实现。

### 9.3 配方 / OreDict 注入断言（落地 CB-A-02/03/05、CB-OD-02/04、CB-TG-02）

| 断言 ID | 触发阶段 | 谓词（伪码） | 失败动作 | 来源 |
|---|---|---|---|---|
| ASSERT-RECIPE-01 | 配方装载后 | 我方配方只进 `BioTechRecipeMaps` 自建类别；未向 GT5U `RecipeMaps.*` / BW / TST / GTNL map 注入条目 | throw | CB-A-03、§3.3 |
| ASSERT-RECIPE-02 | 配方添加时 | 同类别内 key 唯一，重复即抛（GT5U 同 key 静默覆盖＝事实删除） | throw | CB-A-02、CB-OD-04 |
| ASSERT-RECIPE-03 | 产出路径接线后 | 产出新物品（`gtnhbiotech.` 前缀）的机器，`checkRecipe`/产出路径须声明输入消耗（物料守恒标记或读输入总线/流体口）；「状态演示不产出经济物品」的机器须在 spec/config 显式声明 | throw（dev） | CB-A-10；审查 bc87ae52 观察② |
| ASSERT-OD-01 | 后处理 | 不向已有 OreDict 条目（`dustPlatinum` / `cellRadox` / `fertilizer` / `crop` 等）追加新产物；新 key 唯一且带 `gtnhbiotech.` 前缀 | throw | CB-OD-01/02 |
| ASSERT-OD-02 | 材料注册时 | 无材料名撞车（注册期不抛错、不静默改写） | throw | CB-A-05 |

### 9.4 任务书 / NEI 挂接断言（落地 CB-Q-* / CB-NEI-*）

| 断言 ID | 触发阶段 | 谓词（伪码） | 失败动作 | 来源 |
|---|---|---|---|---|
| ASSERT-QUEST-01 | NEI fake recipe 装载后 | 新产物不出现在「首次获得/产出 X」类旧任务目标集合；新任务挂母种前置 | log.warn + 人工复核 | CB-Q-01/03 |
| ASSERT-NEI-01 | NEI 类别注册后 | 我方配方在独立类别可查；原版/他方 NEI 标签页顺序不变 | log.warn | CB-NEI-02/04/05 |
| ASSERT-NEI-02 | 内部物配置后 | 内部菌株/催化剂按配置隐藏，新机器配方仍可从此侧读懂（无断链）、无中间物刷屏 | log.warn | CB-NEI-01 |

> ASSERT-QUEST-01 / ASSERT-NEI-01/02 属**静态可检但需人工复核**的项（任务书 JSON 与 NEI 渲染无稳定 API），断言只做「枚举+报告」，不替代测试岗 TC-REG 实机回归（§6 合并执行）。

### 9.5 挂接位置与迭代约定

- 挂接入口按 framework-spec §3.4 固定顺序：MTE/物品/流体登记 → 机器实例化 → 配方类别创建 → 配方装载 → NEI fake recipe → 集成适配层；断言插在各阶段末尾（dev-only 守卫）。
- 主题岗新增机器时：先查 §3.1 台账领号，按 §3.2 命名，再挂本节断言；任一断言失败即打回，不进 Phase1。
- 本节规格随代码落地持续迭代；新增机器/配方类别时同步补 ASSERT 条目，不改既有口径。数值（EU/t、倍率、G/GI）不属本断言范围，仍标待测，由数值岗/测试岗收敛。

---

## 10. 兼容配置项规格（供编译岗写进 Config / framework）

> 自循环指令（主人，Source Event `31eda70e`）：「数值/兼容持续补配置项与断言」。§9 给的是 dev-only 断言，本节给断言背后的**可调配置项**——每个键给键名/类型/默认值/约束/ASSERT 映射/来源，编译岗写进 `core/Config`（framework-spec §2 包结构）并在对应阶段读取。默认值一律为「方案值」，非实测；数值常量仍由数值岗出表，本节不含 EU/t、倍率等实测数。

### 10.1 开关类（boolean）

| 配置键 | 类型 | 默认值 | 约束 / 说明 | 映射 ASSERT | 来源 |
|---|---|---|---|---|---|
| `compat.assert.enabled` | bool | true（dev）/ false（正式包） | 总开关；正式包关闭所有 dev-only 断言 | 全部 | §9 前言 |
| `compat.assert.failFast` | bool | true | true=抛错中断；false=仅 log.warn（排障用，不得用于验收） | 全部 | §9 |
| `compat.namespace.strict` | bool | true | 命名空间正则强校验（NAME-01/02/03） | NAME-01/02/03 | §0.5、§3.2 |
| `compat.mteId.enforceSubsegment` | bool | true | 按权威子段台账校验占号（防中期 29010/29012 撞段复现） | ID-02 | §9.2、§3.1 |
| `compat.recipe.blockInject` | bool | true | 禁止向 GT5U/BW/TST/GTNL map 注入 | RECIPE-01 | §9.3、§3.3 |
| `compat.recipe.failOnDupKey` | bool | true | 同 key 重复即抛，不静默覆盖 | RECIPE-02 | §9.3 |
| `compat.oredict.blockMutateExisting` | bool | true | 禁止向已有 OreDict 条目追加 | OD-01 | §9.3 |
| `compat.nei.hideInternal` | bool | true | 内部菌株/催化剂 NEI 隐藏，配 `hideList` | NEI-02 | §9.4、CB-NEI-01 |
| `compat.quest.audit` | bool | true（dev） | 任务书目标枚举+报告（仅 log，不自动改任务） | QUEST-01 | §9.4、CB-Q-01/03 |

### 10.2 取值类（string / int / list）

| 配置键 | 类型 | 默认值 | 约束 / 说明 | 映射 ASSERT | 来源 |
|---|---|---|---|---|---|
| `compat.namespace.modid` | string | `gtnhbiotech` | 必须等于 gradle.properties `modId`；变更须走主管 | NAME-01 | §0.5 |
| `compat.namespace.fluidPattern` | string | `gtnhbiotech.fluid.<name>` | 正则 `^gtnhbiotech\.fluid\.[a-z0-9_]+$`；禁 `item.`、禁省略 `fluid.` | NAME-02 | §9.1、§18·补4 |
| `compat.namespace.machinePattern` | string | `gtnhbiotech.machine.<name>.<tier>` | 只用于构造器注册名（4 段）；getMachineId() 两段式另立规则，不套此式 | NAME-03 | framework §3.2；审查 1ab48ee3 |
| `compat.mteId.range` | int[2] | `[29000, 29999]` | 超界即抛；扩容须重核段并签字，不借地段 | ID-01/04 | §9.2、CB-REG-01/03 |
| `compat.mteId.subsegments` | map | early 29000–29019 / mid 29020–29039 / endgame 29040–29069 / 机制 29070–29099 / 机动 29100–29999 | 主题→区间，写入台账；跨主题重叠即抛 | ID-02 | §3.1 台账（13f1750） |
| `compat.recipe.ownMaps` | list<string> | `BioTechRecipeMaps.*` 全字段 | 我方配方白名单；不在表内即视为注入他方 map | RECIPE-01 | framework §3.3 |
| `compat.oredict.protectedEntries` | list<string> | `dustPlatinum, cellRadox, fertilizer, crop, …` | 受保护已有条目；被追加即抛（清单由审查/调研补） | OD-01 | §9.3、R1 第 4 点 |
| `compat.nei.hideList` | list<string> | （空，按机上报表填） | NEI 隐藏的内部物 ID | NEI-02 | CB-NEI-01 |
| `compat.quest.oldGoalPrefixes` | list<string> | `EndgameGoals-*` 等 BetterQuesting 任务前缀 | 枚举比对用；新产物落在这些目标里即报 warn | QUEST-01 | §9.4、CB-Q-01 |

### 10.3 迭代约定

- 配置项随新机器/新配方类别扩展：主题岗领号、命名、挂断言时，同步在对应 list/map 增项，不改既有默认值。
- `compat.assert.enabled=false`（正式包）时所有 dev 断言短路返回，不影响运行；验收必须在 dev-only 构建下开 `failFast=true` 跑过。
- 本节只给配置规格，不含实测值；EU/t、倍率、催化寿命等由数值岗 config 表（balance.md）提供，二者分表不混。
- 与测试岗合并执行：配置默认值变更须同步测试手册进入条件（TC-P1-02 / TC-REG-07），不重复造表（§6）。

---

---

## 11. 断言实例登记表（各主题具体值，供编译岗直接填 dev 断言）

> 自循环：§9 的 ASSERT 谓词是通用规则，本节把各主题岗已落库的**具体 ID / 注册名 / 配方类别 key**登记为断言实例值。编译岗建 `BioTechMTEIDs` / `BioTechRecipeMaps` 时按本表填断言期望值；任一主题改号须同步本表与台账（framework-spec §3.1）。本表只列结构与注册事实，不含 EU/t、倍率等数值（仍待测）。

### 11.1 MTE ID 实例（映射 ASSERT-ID-01/02/03/04）

| 主题（权威子段） | 已登记具体号 | 出处 | 断言期望 |
|---|---|---|---|
| early（29000–29019） | seedcracker 29000/29001/29002(LV/MV/HV)、发酵仓 29003/29004(ULV/LV)、浸种台 29005/29006(ULV/LV)、育种加速舱 29007/29008/29009(LV/MV/HV)、酶解釜 29010/29011(MV/HV)、浸出槽 29012(HV)；tier 变体已落码 29013 MV 发酵仓(tier2)、29014 ULV/29015 LV 酶解釜(tier0/1)、29016 EV 浸出槽(tier4)（commit fe3c3e6） | early-bio-impl.md（3252878）§3/§11；BioTechMTEIDs（fe3c3e6） | 全部落 early 段、不撞 mid、不借机动段；29010–29012 为 mid 释放旧号，仍待 BASE 扫描确认空闲；29013–29016 复用既有类、不新增物品/流体/配方 key，tier⇔标准 V(v) 对齐（审查 fe3c3e6 复核） |
| mid（29020–29039） | 噬金属阵列 29020(EV)/29021(IV)、微藻反应器 29022(EV)；草案 29023 催化剂再生舱 / 29024 稀土吸附柱(签字) / 29025 微藻 IV | mid-metallurgy-impl.md（997e5d1/165f412）§3/§9 | 落 mid 段；草案机仅占位、台账+签字前不挂断言 |
| endgame（29040–29069） | 灌流 29040(LuV)/29041(UV)、矿化 29042(UHV)/29043(UEV)、奇点 29044–29046(UIV/UMV/UXV,愿景)、纳米组装 29047/热汇 29048(愿景) | endgame-gate-impl.md（5b3b130）§3 | 落 endgame 段；29049–29069 预留；愿景机不编排实机用例 |
| 机制（29070–29099） | 发酵塔 29070 / 酶再生舱 29071 / 热惯性反应器 29072 / 微藻反应器 29073 / 背压缓冲仓 29074（四机制五台） | mechanics.md（52c2248）§10.3；编译台账 6b81e4d | 落机制段、五号全保留、非多号；温控机制含 29072+29073 两台 |

> 当前跨主题占号无重叠（CB-REG-04 期望成立）。各主题扩展稿（early 29013–29016 / mid 29023–29025）落在本主题子段内，未借段。

### 11.2 配方类别 key 实例（映射 ASSERT-NAME-04 / ASSERT-RECIPE-01/02）

| 主题 | 自建类别字段（`BioTechRecipeMaps`） | 唯一 key（机制岗已显式给出） | 出处 |
|---|---|---|---|
| early | `seedCrackingRecipes` / `compostRecipes` / `soakingRecipes` / `breedingBoostRecipes` / `enzymaticRecipes` / `bioleachRecipes`；purge `compostPurgeRecipes`/`enzymePurgeRecipes`/`leachPurgeRecipes` | 已落码 `gtnhbiotech.recipes.seedcracking` / `.compost` 两类；purge 三类权威字面串（early-bio-impl §16.2，commit 2ddccc4，全小写）：`gtnhbiotech.recipes.compostpurge` / `.enzymepurge` / `.leachpurge`。⚠️字段名驼峰 ≠ key 全小写，勿按字段名拼 key；其余四类按 `gtnhbiotech.recipes.<name>` 约定、落码后复核 | early-bio-impl.md §3/§4/§16.2（2ddccc4）；已落码 BioTechRecipeMaps.java |
| mid | `metallophageRecipes` / `photobioreactorRecipes` / `bioreSubstitutionRecipes`；草案 `catalystReclaimRecipes` / `rareearthAdsorbRecipes` | **权威字面串（impl.md §3，commit ea58e1d，已落码约定小写+下划线）**：`gtnhbiotech.recipes.metallophage` / `.photobioreactor` / `.bioressubstitution`。⚠️字段名 `bioreSubstitutionRecipes`（驼峰）≠ key 字面串 `.bioressubstitution`（全小写），勿按字段名拼 key；首条播报曾写 `.bioreSubstitution`，以 push 版全小写为准 | mid-metallurgy-impl.md §3/§9（ea58e1d） |
| endgame | `perfusionRecipes` / `biomineralRecipes` / `ecoProliferationRecipes`；愿景 `nanoAssemblyRecipes` / `bioCryoRecipes` | **已定稿（commit 880f751，实现稿 v1.6 §3，全小写）**：`gtnhbiotech.recipes.perfusion` / `.biomineral` / `.ecoproliferation` / `.nanoassembly` / `.biocryo`。⚠️驼峰字段名 `ecoProliferationRecipes`/`nanoAssemblyRecipes`/`bioCryoRecipes` ≠ key 字面串（同 mid `bioressubstitution` 陷阱）；ASSERT-NAME-04/TC-REG-06 按全小写字面串填，不再推填 | endgame-gate-impl.md §3（880f751） |
| 机制 | 类别 `fermentationRecipes` / `enzymeRegenRecipes` / `thermoReactionRecipes` / `algaePhotoRecipes`；purge `towerPurgeRecipes` / `siloPurgeRecipes` | **已对齐、六类别（ce47f6）**：`gtnhbiotech.recipes.fermentation` / `.enzymeregen` / `.thermoreaction` / `.algaephoto` + purge `gtnhbiotech.recipes.fermentationpurge` / `.bufferpurge`（全小写、带 `.recipes.` 段）。⚠️字段名驼峰（`towerPurgeRecipes`/`siloPurgeRecipes`）≠ key 全小写；ASSERT-NAME-04/TC-REG-06 按六类别全小写字面串填期望 | mechanics.md §10.4/§10.8（c9bf1b6 / ce47f6） |

> ASSERT-RECIPE-01 期望：以上类别均在自建 map，无一注入 GT5U `RecipeMaps.*` 或 BW/TST/GTNL 的 `bacterialVatRecipes` 共写池。

### 11.3 与审查 §19 的联动（ASSERT-NAME-01 的实证）

审查岗 §19（commit `790b2a21`）静态审出 starter 仍为 `package com.myname.mymodid`、`MODID="mymodid"`、SidedProxy 指向占位包，权威值应为 `modId = gtnhbiotech` / `modGroup = com.skyc10.gtnhbiotech`。这正是 ASSERT-NAME-01 / §10.2 `compat.namespace.modid` 的核对对象：首版代码迁包改号后，该断言应通过；未迁包则 dev-only 断言报 fail。编译岗迁包改号 + `mcmod.info` 替换后，请回读本表复核。`apiPackage` 空值按审查 §19：若 IBioMachine 等作公开 API 须声明 apiPackage，否则 spec 注明「非公开 API」。

### 11.4 首个成功构建后的代码回填核对（只读）

> Phase1 首个远程构建成功（commit `077a666`，run `46190932777`，编译岗播报）。据此对已落地代码做只读核对，把 §11 断言期望值与真实代码对齐：

1. **MTE ID 全部一致**：`BioTechMTEIDs.java` 已落 29000–29012（early）、29020–29022（mid）、29040–29043（endgame）、29070–29074（机制），与 §11.1 登记完全吻合；`RESERVED_MIN/MAX=29000/29999`、子段注释齐全。**ASSERT-ID-01/02/03/04 期望值成立**；早期 29013–29016、mid 草案、endgame 愿景号尚未落常量，符合「Phase1 只落代表机」范围，不算漂移。
2. **配方 map key 约定不一致（本轮发现）**：已落码 `BioTechRecipeMaps.java` 用 `RecipeMapBuilder.of("gtnhbiotech.recipes.seedcracking")` / `"gtnhbiotech.recipes.compost"`，即权威 key 格式为 **`gtnhbiotech.recipes.<name>`**。而 §11.2 中机制稿 §10.4 给的 `gtnhbiotech.fermentation` / `.enzymeregen` / `.thermoreaction` / `.algaephoto` **缺 `.recipes.` 段**。ASSERT-NAME-04（类别 key 唯一、不与 BW/TST/GTNL 撞）应据此统一填 `gtnhbiotech.recipes.<name>`；机制/编译岗对齐前，不以旧值填断言，否则误报。其余主题稿只给字段名未给 key 字面串，不受影响。**更新（v2.5）**：机制岗已 push c9bf1b6 补齐四类别 `.recipes.` 段，本条对齐完成；mid 权威字面串见 §11.2（ea58e1d），拼写陷阱见该行。
3. **签名源头已修**：编译岗 commit `bb3a3f0` 把 framework-spec §99 的 `getTier()` 订正为 `getMachineTier()`，审查 §23 待订正清单已清空；本岗 markdown 无签名漂移（§11.3 联动项复核通过）。
4. **构建成功 ≠ 实机可跑**：本节只核结构与命名，不含实机判定；冒烟测试无 GT5U/CropsNH 运行库（LinkageError 软守卫），真实注册在整合包内发生，任务书/NEI 抢触发仍由 TC-REG 实机判定。

### 11.5 机器命名段数裁定（审查 owner，Source Event `1ab48ee3`）

机制岗 6c2c1976 / 早期岗 6fb9fa17 先后核出：全仓 11 台已落码机器的**构造器注册名**是 `gtnhbiotech.machine.<name>.tier.<n>`（5 段），**`getMachineId()`** 返回 `gtnhbiotech.machine.<name>`（3 段）——两者都不匹配 ASSERT-NAME-03 的 4 段正则，dev-only 会在每台注册时误抛。裁定：

1. **不放宽正则迁就代码**：ASSERT-NAME-03 保持 `^gtnhbiotech\.machine\.[a-z0-9_]+\.[a-z0-9_]+$`（4 段），以 framework-spec §3.2 为准。
2. **取值对象 = 构造器注册名**（GT5U 注册表 collision surface），非 `getMachineId()`。后者两段式是逻辑 id。
3. **编译岗修正（已落地闭环，commit `3722d97` / 第七轮构建 run `46196687660` success）**：全仓构造器名已由 `...tier.<数字>` 统一改为权威 4 段 `...<tier>`，只读复核 `ActiveFermentationTower` 等确认 3rd arg 为 `gtnhbiotech.machine.<name>.<tier>`；getMachineId() 保持两段逻辑 id。**ASSERT-NAME-03 现与已落码收敛、NAME-03 缺陷消除**；修正前对旧码判不通过属预期，不是断言错。
4. 若需约束 getMachineId() 两段式，另立一条 `^gtnhbiotech\.machine\.[a-z0-9_]+$` 断言，不用 NAME-03 套。早期/机制稿 §3 注册名按 4 段权威式订正（早期 6fb9fa17 已认领、机制 6c2c1976 已订正为 fermentationtower/backpressurebuffer）。

### 11.6 新落码机器任务书/配方映射与 CB-A-10 / ASSERT-RECIPE-03 实证（v3.2）

> 依据主管复工指令（Source Event `bdc3d3eb`）与放行口令（`917f3fb4`），对 `2adbdaf` 后新落码机器做差集；核对时点 HEAD `8f8a1d8`、代码基线 `c115b10`（run `46219065272` completed/success，spotless 全绿）。以下为**只读代码核对**；构建 success ≠ 实机可跑，实机判定仍由 TC 用例待主人回填。

| 机器 | MTE ID / 子段 | 构造器注册名（4 段） | getMachineId() | 自建 map 字段 → key | 新产物 key | CB-A-10（无中生有） | ASSERT-RECIPE-03（物耗守恒） |
|---|---|---|---|---|---|---|---|
| 微藻光反应器 AlgaePhotoReactor | 29073 / 机制 29070–29099 | `gtnhbiotech.machine.microalgae.<tier>` | `gtnhbiotech.machine.microalgae` | `algaePhotoRecipes` → `gtnhbiotech.recipes.algaephoto` | `gtnhbiotech.item.biomass.refined` | 通过：CO₂/氨气硬门控（`gas.amount-=10`）且输入总线 `decrStackSize(slot,1)` 双扣料 | 通过：产出 `biomassRefined` 伴随流体+物品真实扣料，非无中生有 |
| 生物矿化矩阵 BiomineralMatrix | 29042 / 终局 29040–29069 | `gtnhbiotech.machine.biomineral.<tier>` | `gtnhbiotech.machine.biomineral` | `biomineralRecipes` → `gtnhbiotech.recipes.biomineral` | `gtnhbiotech.item.biomineralcatalyst` | 通过：输入总线 `decrStackSize(slot,1)` 真实扣料 | 通过：产出 `biomineralCatalyst` 伴随物品扣料，count 由 crystalRate/defectBase 决定，非无中生有 |
| 催化剂再生舱 CatalystReclaimer | 29023 / mid 29020–29039 | `gtnhbiotech.machine.catalystreclaimer.<tier>` | `gtnhbiotech.machine.catalystreclaimer` | `catalystReclaimRecipes` → `gtnhbiotech.recipes.catalystreclaim` | 专属 pgma 催化剂再生品（价值严格更低，不注 OreDict） | 通过：废载体+低阶酶双输入 `decrStackSize` 各 1、catalystLife 天花板递减 | 通过（c115b10 对齐后）：条目 itemInputs=废载体+低阶酶，与 checkRecipe 真扣料路径一致、ASSERT-RECIPE-03 映射一致；ledger 记账数量跟随产出 stackSize |
| 微藻 IV MicroalgaePhotobioreactor | 29025 / mid 29020–29039 | tier 变体（复用 EV class） | 复用 microalgae 族逻辑 id | 复用 `photobioreactorRecipes` → `gtnhbiotech.recipes.photobioreactor` | —（tier 变体，无新物品） | 通过：沿用断 CO₂/氨气硬门控（`getFillableStack()`+流体校验，审查 266c80ff L164-168） | 通过：门控扣料后产出，非无中生有；0.2 Hz 分频 |
| 灌流机 UV PerfusionBioreactor | 29041 / 终局 29040–29069（tier7） | `gtnhbiotech.machine.perfusionreactor.7` | `gtnhbiotech.machine.perfusionreactor` | 复用 `perfusionRecipes` → `gtnhbiotech.recipes.perfusion` | 复用 `bioProtein`（`gtnhbiotech.bioprotein`，tier 变体无新物品） | 通过：输入总线 `decrStackSize(slot,1)` 真实扣料 | 通过：`computeYield()`=`flowRate×(100−wasteRatio)×activity/10000` 三变量真进、非 `bioProtein×activity/50` 通用反换皮兜底（终局 v1.14 对齐 bioProtein，审查闭合） |
| 生物矿化矩阵 UEV BiomineralMatrix | 29043 / 终局 29040–29069（tier9） | `gtnhbiotech.machine.biomineral.9` | `gtnhbiotech.machine.biomineral` | 复用 `biomineralRecipes` → `gtnhbiotech.recipes.biomineral` | 复用 `biomineralCatalyst`（tier 变体无新物品） | 通过：输入总线 `decrStackSize(slot,1)` 真实扣料 | 通过：寿命 NBT `lifeBase/(1+lifeDefectK·d)` 真进产出、非通用反换皮；tier 标准映射（29042=8/29043=9，commit 49120a0） |

- ASSERT-NAME-01：新物品注册名 `gtnhbiotech.item.biomass.refined` / `gtnhbiotech.item.biomineralcatalyst` 均在权威 `gtnhbiotech.` 命名空间；无 `item.` 前缀误用、无流体省略 `.fluid.` 段 → 通过。
- ASSERT-NAME-03：新机构造器注册名均为 4 段 `gtnhbiotech.machine.<name>.<tier>`，符合 §11.5 不放宽正则 → 通过。
- ASSERT-NAME-04 / ASSERT-RECIPE-01：上述类别均在自建 `BioTechRecipeMaps` 经 `addTo(...)` 注册，未注入 GT5U/BW/TST/GTNL 共写池 → 通过。
- ASSERT-ID-01/02：29073 落机制段、29042 落终局段、29023/29025 落 mid 段，跨主题占号无重叠（CB-REG-04）→ 通过。
- 出处：`machines/mechanism/AlgaePhotoReactor.java`、`machines/endgame/BiomineralMatrix.java`、`machines/mid/CatalystReclaimer.java`、`machines/mid/MicroalgaePhotobioreactor.java`、`registry/BioTechRecipeMaps.java`、`registry/BioTechItems.java`（代码基线 `c115b10`）；审查岗 266c80ff 三核、测试岗手册 v2.21（`fc18b11`）。

### 11.7 字段陷阱与 spec↔代码差异的闭环记录（v3.2）

1. **近撞字段名——已消除（闭环）**：早期草稿曾记机制字段 `photoBioreactorRecipes` 与 mid `photobioreactorRecipes`（小写 b，key `gtnhbiotech.recipes.photobioreactor`）近撞。编译岗在 `42e3e99`/`c115b10` 落实「algaePhoto 字段名去近撞」，机制字段统一为 `algaePhotoRecipes`（`BioTechRecipeMaps.java:78`，key `gtnhbiotech.recipes.algaephoto`），与本报告 §11.2 原文一致、两者明确分离。审查岗 `9a289775` 定性为软瑕疵、非 blocker，ASSERT-NAME-03 不触发。ASSERT-NAME-04/TC-REG-06 仍按「字段名→key 查表」填期望，不从字段名拼 key。
2. **purge key spec↔代码差异——已收敛（闭环）**：各主题 impl 稿登记的逐类 purge key（`compostpurge`/`enzymepurge`/`leachpurge`/`fermentationpurge`）在已落码中收敛为单一 `bufferPurgeRecipes` → `gtnhbiotech.recipes.bufferpurge`，配全局 `balance.env.purgeMode` 入口（commit `1fb356d`）。审查岗 `9a289775` 定性为 spec 文档漂移、非代码缺陷。ASSERT-NAME-04/TC-REG-06 的 purge 子项按已落码收敛填，不据旧 spec 值判 fail。

### 11.8 机制 depth 批新产物的兼容边界核查（v3.4）

> 机制 depth 批（commit `215454a` 格式失败 → `6021610` success）无新 MTE ID（29070–29074 已在 §11.1）、无新配方 map key（复用 fermentation/enzymeregen/thermoreaction/algaephoto + purge），但引入新物品/流体，属 compat 命名空间 / OreDict / NEI / 任务书触发边界核查对象。构建 success ≠ 实机可跑。

| 新产物 | 权威 key | 类型 | ASSERT-NAME-01 | ASSERT-OD-01 / CB-NEI-01 | CB-A-10 / ASSERT-RECIPE-03 |
|---|---|---|---|---|---|
| 活性酶 activeEnzyme | `gtnhbiotech.item.enzyme.active` | item | 通过：`gtnhbiotech.item.` 前缀 | 全仓无 `registerOre` 调用、无 OreDict 污染；机器经济产物、非内部隐藏物，无需 NEI hide | 通过：29071 降级再生——输入 activeEnzyme（读 NBT tier、`inputTier<mTier` 拒绝禁向上 bootstrap）+ `decrStackSize` + `consumeCatalyst` 真扣（审查 6b39ebe5 三核） |
| 腐坏淤泥 spoiledSludge | `gtnhbiotech.fluid.sludge.spoiled` | fluid | 通过：含 `.fluid.` 段（无早期省略段错误） | 同上 | 通过：29070 FAULT / 29074 清淤产出伴随真扣料 |
| 残炭流体 charResidue | `gtnhbiotech.fluid.residue.char` | fluid | 通过：含 `.fluid.` 段 | 同上 | 通过：29072 超温分支真扣输入槽产出 |
| 低温蒸汽 lowSteam | `gtnhbiotech.fluid.steam.low` | fluid | 通过：含 `.fluid.` 段 | 同上 | 通过：29072 余热 η<1 回收、伴随主产出 |

- 只读全仓搜索（HEAD `6021610`）确认无 `OreDictionary.registerOre` / NEI hide 调用 → ASSERT-OD-01 无新增受保护条目、CB-NEI-01 / NEI-02 无新增隐藏清单项；新产物未落入 §10.2 `compat.quest.oldGoalPrefixes` 旧任务书目标（无任务书改动）→ ASSERT-QUEST-01 无新增 warn。
- 29072/29074 的「深度偏差·待补」（bioRunaway+T_reset、bioFreshness[]逐格+上游 A/C 联动）属机制实现深度裁定（审查 0c030a52：未跌破 §8.3 硬下限、不判 blocker、不以待测放行；主管已放行下批补齐），非 compat CB/ASSERT 映射事项。补齐批为逻辑扩展、不新增物品/流体，本节结论不受影响。
- 出处：`registry/BioTechItems.java`、`registry/BioTechFluids.java`（6021610）；审查岗 6b39ebe5 三核、0c030a52 偏差裁定、机制岗 a7d6c07d 设计符合性核对。

## 12. 产线级 NEI / OreDict / 任务书映射与 dev-only 断言实例（产线理论补充轮 v3.5）

> 派活：主管【产线理论补充阶段启动】（Source Event `152842cd-2b17-4a5c-a2f2-f47fb1711e08`，Message `bot-c44e8cc…`，item 7）。硬纪律：只做理论/文档，不写生产代码、不 push 生产代码、不发 PR、不装依赖；spec-gap §3 签字边界一律不碰；数值全【待测占位】、不编造实测。本节映射全部取自已落码权威键（`registry/BioTechItems.java`、`BioTechFluids.java`、`BioTechRecipeMaps.java`，代码基线 `3ebf918`）与 §11 既有登记，非实测；dev-only 断言实例为期望值，断言通过 ≠ 实机可跑（CB-* 设计期 / TC-* 实机，§6 合并执行）。

### 12.1 四段产线映射总览（NEI 分类 / OreDict / 任务书 / 签字边界）

| 产线段 | MTE ID（权威子段） | 自建配方类别 key（`gtnhbiotech.recipes.*`） | 本段新产物权威 key | NEI 分类与内部物隐藏 | OreDict 处置 | 任务书挂接 | 签字边界（本轮不碰） |
|---|---|---|---|---|---|---|---|
| ULV–HV 早期生物：种子裂解→堆肥/浸种→育种→酶解→浸出 | 29000–29016（early 29000–29019；29013–29016 为 tier 变体、复用既有类） | `.seedcracking` / `.compost` / `.soaking` / `.breedingboost` / `.enzymatic` / `.bioleach`（purge spec 三类 `.compostpurge`/`.enzymepurge`/`.leachpurge` 已落码收敛为 `.bufferpurge`，§11.7） | item `gtnhbiotech.biooil` / `gtnhbiotech.bioprotein` / `gtnhbiotech.biopgmconcentrate`；fluid `gtnhbiotech.fluid.ferment.live` / `.sludge.spoiled` | 六类在自建 RecipeCategory 可查（CB-NEI-02/05）；中间物是否隐藏由 `compat.nei.hideList` 上报决定，当前空表、dev-only 仅 log.warn 人工复核（ASSERT-NEI-02） | 全仓无 `registerOre` 调用 → 不追加 `fertilizer`/`crop` 受保护条目（ASSERT-OD-01）；新产物不注 OreDict | 新产物不落旧「首次获得/产出 X」目标（CB-Q-01）；保底育种新任务挂母种前置、严格劣于 `MTECropSynthesizer`（CB-A-07） | 不借本轮把「保底变主路线」；29024 稀土吸附后段、终局专属产物不碰 |
| EV–IV 中期冶金：噬金属阵列 / 生物钯铂替代 / 微藻固碳 | 29020–29023、29025（mid 29020–29039）；**29024 仅设备本体、后段签字前不登记** | `.metallophage` / `.photobioreactor` / `.bioressubstitution` / `.catalystreclaim`；29024 后段 key 签字前不挂断言 | item `gtnhbiotech.item.biocatalyst.pgmanalog` / `gtnhbiotech.item.biomass.refined`；fluid `gtnhbiotech.fluid.gas.co2bio` / `.gas.ammonia` | 四类自建分类可查；pgma 催化剂为内部催化剂，隐藏按 hideList 决定、机器配方侧仍可读（CB-NEI-01） | **生物钯铂替代产物不得注入 `dustPlatinum`/`dustPalladium` 等已有条目**（ASSERT-OD-01 重点）；Radox/Xenoxene 若复用仅作输入、按 BW 自定义前缀、不改注册（CB-OD-03/05，命名空间待核实 §8.2） | 替代产物若与旧「首次获得白金/钯」目标交集，须判抢触发（CB-Q-01）或另挂新任务（CB-Q-03）；29024 后段任务签字前不碰 | QFT / Radox / Naquadah 线、29024 后段不碰 |
| LuV–UXV 终局星门：灌流→矿化→生态奇点 | 29040–29043（endgame 29040–29069）；29044–29046 愿景骨架、29047/29048 愿景 | `.perfusion` / `.biomineral`（愿景 `.ecoproliferation`/`.nanoassembly`/`.biocryo` 仅骨架，不登记 NEI、不编排实机） | item `gtnhbiotech.bioprotein`（复用）/ `gtnhbiotech.item.biomineralcatalyst`；本段无新流体落码 | 两类自建分类可查；愿景分类不进 NEI、不进隐藏清单 | 新催化剂不注 OreDict（ASSERT-OD-01）；终局专属产物/材料系统不碰 | 新产物不命中旧 `EndgameGoals-*` 目标（ASSERT-QUEST-01 重点核 `compat.quest.oldGoalPrefixes`）；生态奇点接星门任务签字前不碰 | 29044–29046 接星门、终局专属产物不碰；§7 催化寿命半边 `lifeBase`/`lifeDefectK` 配置孤儿的理论接线由终局岗出，本节只登记断言口径 |
| 四大跨游戏机制产线耦合 | 29070–29074（机制 29070–29099） | `.fermentation` / `.enzymeregen` / `.thermoreaction` / `.algaephoto` / `.bufferpurge` | item `gtnhbiotech.item.enzyme.active`；fluid `gtnhbiotech.fluid.sludge.spoiled` / `.residue.char` / `.steam.low` / `.ferment.live` | 五类自建分类可查；activeEnzyme 为机器经济产物、非内部隐藏物，无需 NEI hide（§11.8） | 全仓无 `registerOre` → ASSERT-OD-01 无新增受保护条目（§11.8 复核） | 四新产物未落旧任务目标（§11.8 已核）；CONTAMINATION_HALT 硬编码改走权威键出产线口径属机制岗方案，本节只登记 compat 断言边界 | 29072/29074 机制深度裁定非 compat；硬编码改动待主管批准 |

### 12.2 产线级 dev-only 断言实例（编译岗填 ASSERT 期望值）

| 产线段 | NAME-01/02 | NAME-03（构造器 4 段） | NAME-04 / RECIPE-01 | ID-01/02 | RECIPE-02 | RECIPE-03 | OD-01 | QUEST-01 / NEI-01 |
|---|---|---|---|---|---|---|---|---|
| ULV–HV 早期 | bioOil/bioProtein/bioConcentrate 均 `gtnhbiotech.` 前缀；fluid `gtnhbiotech.fluid.ferment.live`/`.sludge.spoiled` 含 `.fluid.` | seedcracker/compostfermenter/seedsoaker/breedingaccelerator/enzymerefinery/bioleachvat 注册名 `gtnhbiotech.machine.<name>.<tier>` | 六 key 自建 map、未入 GT5U/BW/TST/GTNL 共写池 | 29000–29016 全落 early 段，不借机动段 | 同类 key 唯一 | 六类产出均伴随输入扣料（CB-A-10 已核） | 无 registerOre，`fertilizer`/`crop` 受保护条目不变 | log.warn + 人工复核；隐藏清单项待上报 |
| EV–IV 中期 | pgmaCatalyst/biomassRefined `gtnhbiotech.item.`；co2Bio/ammoniaBio 含 `.fluid.` | metallophage/microalgae/catalystreclaimer 注册名 4 段 | 四 key 自建；29024 后段不登记 | 29020–29023/29025 落 mid；29024 仅本体 | 同类 key 唯一 | metallophage/catalystreclaim 真扣料（§11.6） | 不注 `dustPlatinum`/`dustPalladium`（重点）；Radox/Xenoxene 命名空间待核实 | log.warn + 人工复核；白金/钯旧目标交集待判 |
| LuV–UXV 终局 | bioProtein（复用）、biomineralCatalyst `gtnhbiotech.`；无新流体 | perfusionreactor/biomineral 注册名 4 段（29041 `.7`、29043 `.9`，§11.6） | perfusion/biomineral 自建；愿景 key 不登记 | 29040–29043 落 endgame；29044–29048 愿景不编排 | 同类 key 唯一 | perfusion 三变量 / biomineral 寿命 NBT 真进产出（§11.6） | 新催化剂不注 OreDict；终局专属产物不碰 | log.warn + 人工复核；`EndgameGoals-*` 旧目标不命中 |
| 机制四机制 | activeEnzyme `gtnhbiotech.item.`；spoiledSludge/charResidue/lowSteam/liveFerment 含 `.fluid.` | fermentationtower/enzymeregenchamber/thermalbioreactor/algaephotoreactor/backpressurebuffer 注册名 4 段（§11.5 已订正） | 五 key 自建 | 29070–29074 落机制段 | 同类 key 唯一 | activeEnzyme/charResidue/lowSteam 真扣料（§11.8） | 无 registerOre（§11.8） | log.warn + 人工复核；四新产物不落旧目标（§11.8） |

> 全段共用：`compat.assert.enabled=true`（dev）、`failFast=true`（验收）；正式包短路返回（§10）。ASSERT-RECIPE-03 失败即打回，不进 Phase1。表中「已核」为已落码只读核对结论，非实机通过；数值（EU/t、tier 门槛、倍率、催化寿命）全【待测占位】，由数值岗 balance.md 出表、测试岗 TC 与主人实机回填。

### 12.3 签字边界与【待测占位】声明

1. 本轮未碰：spec-gap §3 的 29024 稀土吸附后段、29044–29046 接星门、QFT/Radox/Naquadah、保底变主路线、终局专属产物；相关 key/任务/NEI 条目一律不登记、不挂断言。
2. 所有数值【待测占位】：本节不含 EU/t、耗时、倍率、G/GI、寿命 N 的实测值；数值曲线由数值岗、人工 TC 由主人实机回填（构建成功 ≠ 实机可跑）。
3. dev-only 断言是设计期静态审计（§9），任务书/NEI 无稳定 API，ASSERT-QUEST-01/NEI-01 只枚举报告 + 人工复核，不替代 §6 的 TC-REG 实机回归。
4. 出处：已落码 `registry/BioTechItems.java`（item 键）、`BioTechFluids.java`（fluid 键）、`BioTechRecipeMaps.java`（recipe key），代码基线 `3ebf918`；§11.1/§11.2/§11.6/§11.8 既有登记；审查岗 R1（零删≠零冲突）、测试岗 §17.4（合并执行）。

---

## 13. ASSERT-LOG-01：R-5 日志层断言的兼容口径与 dev-only 实例（v3.7）

> **引用规矩（本节首创，全报告适用）**：引用实现一律**以标识符为主、行号为辅**——主键用常量名 `OWN_ID_RE` / 函数名 `own_attr()` / 失败码 `FAIL:whitelist_exempts_own_mod`；行号仅在括号内标注「截至指纹」。原因是 `tools/test.sh` 今日改动 6 次以上，行号已漂 3 次（`own_attr` 定义 :44→:43→:51，C 层 :286→:296→:305），而**行数相同内容不同**极易漏判。本节写作时指纹：`tools/test.sh` **650 行 / md5 `0699204cc7402e20a535488cd1e89133`**（同事先后报过 614 / `b715a69e`、616 / `414f9918`、616 / `8a859f9c`，均已被后续编辑取代）。
>
> 依据：审查岗设计收口（Source Event `684e97a9`）、7/7 静态层结论、`reports/testing/r5-first-run-baseline.md`。本节只写「本 Mod 兼容边界在日志层如何被判可读」，不重写测试岗的 R-5 设计。

### 13.1 三层职责（互不重叠，出问题可唯一定位）

| 层 | 判据 | 豁免 | 实现标识符 |
|---|---|---|---|
| **A 包级致命** | `R5_A_RE`：`FATAL` / `Exception in thread` / `fatal error has been detected` / `SIGSEGV` / `OutOfMemoryError` / `StackOverflowError` | **不可豁免** | 常量 `R5_A_RE`；失败码 `r5_layerA_fatal` |
| **B 本 Mod 归因** | `own_attr(line)` 命中且未豁免 | 允许，当前白名单 **0 条** | 函数 `own_attr()`；失败码 `r5_layerB_own_mod` |
| **C 守卫的守卫** | 任一豁免载体条目 `own_attr` 命中 | — | 变量 `bad_wl`；失败码 `whitelist_exempts_own_mod` |

- A 层意义：原生崩溃不产生 `crash-reports`（今晚 Temurin 8 `SIGSEGV` 实证），仅靠 crash-reports 会假 PASS；另有 `hs_err_pid*.log` 文件级检测（失败码 `native_crash_hs_err`），不依赖崩溃横幅措辞。
- C 层意义：把「为了让 R-5 变绿而豁免本 Mod 错误」变成脚本级 FAIL，而非靠人记纪律。

### 13.2 `own_attr` 判据（spec↔实现对照，标识符主键）

常量（实现原样，写作时 `tools/test.sh:46-48`）：
```
OWN_ID_RE   = 'gtnhbiotech|<MTE_ID>'                          # 两必需段，见 13.6
OWN_NUM_RE  = '(^|[^0-9])29[0-9]{3}([^0-9]|$)'                 # 数字边界
OWN_MTE_CTX = 'MTE|[Mm]eta[ _]?[Tt]ile[ _]?[Ee]ntity'
own_attr(L) = 命中 OWN_ID_RE(grep -qiE)  或  (命中 OWN_NUM_RE(grep -qE) 且 命中 OWN_MTE_CTX(grep -qiE))
```
| 条款 | 依据（均为实测） |
|---|---|
| ID/CTX 用 `grep -qiE` | GT5U 抛 `MetaTileEntity`（大写混合）；大小写敏感时该分支只靠尾部 `Existing MTE is` 侥幸命中，**消息截断即 MISS** → 「我方后注册撞别人号」（日志无 `gtnhbiotech`）时该通道归零 |
| `<MTE_ID>` 必须带闭合 `>` | 无 `>` 是前缀匹配，`<MTE_IDX> weird text` 会误命中；归一化产物恒为 `>` 闭合完整形式，带 `>` 零成本 |
| NUM 加数字边界 | 裸 `29[0-9]{3}` 实测误命中 3 行 INFO 计时（`299438699ns` 等）；加边界清零 |
| CTX 只认 MTE 专属词 | 泛词（`already registered` / `machine` / `RecipeMap`）会命中 ForgeMicroblock 的 `Material with id 29042 is already registered.` → 假红 |
| 单一判据源 | B 层与 C 层同一 `own_attr()`；两处手写必漂移（`plan(-E)` vs `test.sh(-F)` 脱节三轮） |

### 13.3 失败码表（8 条，定稿）与机读格式

| 码 | 触发 | 运维动作 |
|---|---|---|
| `r5_layerA_fatal` | A 层命中致命行 | 看栈/崩溃原因 |
| `r5_layerB_own_mod` | B 层有未豁免的本 Mod 行 | 查该行来源，**不得加白名单** |
| `whitelist_exempts_own_mod` | C 层命中 | 删该豁免条目并追查来源 |
| `native_crash_hs_err` | `hs_err_pid*.log` 存在 | 看原生崩溃栈 |
| `startup_incomplete` | 无 `Done (` | 查崩溃/卡死，看 hs_err 与 137 |
| `stop_timeout_killed` | `rc=137` 且有 `STOP_KILLED=1` | 查停机/世界保存逻辑 |
| `external_sigkill` | `rc=137` 且无 `STOP_KILLED` | 查内存/cgroup（OOM-killer） |
| `abnormal_exit` | 其他非 0 退出码 | 按 `server_rc` 查 |

**写入/读取格式条款（硬要求）**：`notes.txt` 中失败码**必须位于行首**、形如 `FAIL:<code>`，附加信息以空格分隔的 `key=value` 续写在同一行（实现：`FAIL:external_sigkill cause=likely_oom_killer`、`FAIL:abnormal_exit server_rc=$SERVER_RC`）；机读用 `awk '/^FAIL:/{print $1}'`，**禁用 `^FAIL:[a-z0-9_]+$` 锚定**（会静默漏掉带 `key=value` 的行，而 `external_sigkill` 恰是最需自动统计的运维指标）。码内含大写（`r5_layerB_own_mod`），提取正则必须允许大写——只匹配小写会把 `layerB` 截成 `layer`。

### 13.4 验收夹具（13 条；A–K 已绿，L/M 锁决策）

| # | 用例 | 期望 | 状态 |
|---|---|---|---|
| A | `MetaTileEntity id 29070 is already occupied! Existing MTE is OtherMod(...)`（我方后注册撞别人号，**无 `gtnhbiotech`**） | TRUE | ✅ 唯一通道＝号段分支 |
| B | 同形态但 `Existing MTE is ...com.skyc10.gtnhbiotech...`（别人撞我们号） | TRUE | ✅ ID 分支 |
| C | `Material with id chisel:voidstoneRunic_5 is already registered.` | false | ✅ |
| D | `Registered MTE for gregtech`（良性无号） | false | ✅ AND 语义 |
| E | `Making Meta Items took 299438699ns` | false | ✅ 数字边界 |
| F | `block at x=29042 ... failed validation` | false | ✅ 无 MTE 语境 |
| G | **截断串** `MetaTileEntity id 29070 is already occupied!` | TRUE | ✅ 验证 `-qiE` |
| H | **归一化条目** `MetaTileEntity id <MTE_ID> ... Existing MTE is X(com.foo.X)` | TRUE | ✅ 补 `<MTE_ID>` 段后由 false 翻 TRUE |
| I | `MTE id 28011 already occupied`（他 mod 段） | false | ✅ 段边界 |
| J | `<MTE_IDX> weird text` | false | ✅ 闭合 `>` 守住前缀误命中 |
| K | `at com.skyc10.gtnhbiotech.registry.BioTechItems.init(...)`（dev-jar 形态） | TRUE | ✅ 全限定名 |
| L | 白名单三态：0 条不误报 / 注入本 Mod 条目被 C 层拦 / 他 mod 噪音不误判 | PASS | ✅ |
| M | `MTE id 29011 already occupied`（我方段内） | TRUE | ✅ 与 I 成对，验段边界 |

> 本岗独立复核：从实现按常量名提取 `OWN_ID_RE`/`OWN_NUM_RE`/`OWN_MTE_CTX` 与 `own_attr()` 单独运行（**不 `source` 整脚本**，避免末尾 `main` 以 `set -e` 退出），A/C/G/H/I/J/K 七例结果与上表一致。

### 13.5 二期设计（已冻结，不在一期实现）

1. **归一化七步**：遮蔽 `«OWNID»`（token 必须含 `[A-Za-z0-9_.]` 之外字符；`OWNIDMARK`/`_OWNID_` 会被 `a.b.c` 规则吞掉，实测）→ MTE 号 `<MTE_ID>` → `mod:path` `<ID>` → `a.b.c` `<ID>` → 数字 `<N>` → 尾随序号 → **最后**还原 `<OWN_ID:gtnhbiotech>`（字面值内嵌，guard 无需认识标记）。输出形态不属规范：裸 `gtnhbiotech` 与原样还原同样合法。
2. **guard 两必需 + 一允许**：`gtnhbiotech` | `<MTE_ID>` 必需；`<OWN_ID` 允许但不得设为必需。`<MTE_ID>` 不可省——用例 A 归一化后全文无 `gtnhbiotech`。
3. **`lost_own_marker` 纯逐行（禁跨粒度混用）**：`own_attr(L)=true → norm(L)` 必含 `gtnhbiotech` 或 `<MTE_ID>`。块级聚合已被穷举证明蕴含于逐行（3 行块 64 组合：块级红⇒逐行红，无反向；块级 0 个独有检出），**不实现块级 predicate 与块边界解析**；诊断靠失败时落栈块原文后处理（全失败＝整块识别失败／部分失败＝规则有洞）。
4. **基线**：`baseline = sig(无 Mod base run) ∩ sig(带 Mod run)`，按**频率+容差**判（`mod_rate > base_rate + tolerance`），非裸计数；只出现在带 Mod 侧的签名标 `REGRESSION_CANDIDATE` 交三态 triage（`benign_new_path` 须注明因何产生 / `investigate` / `defect`）。
5. **可比性五项**：包版本+sha256（`c2a8645…` 服务端包 / `b94765…` release zip，写明哪个）、Zulu 8 `1.8.0_514`、`-Xmx4G`、归一化规则版本、`startup_duration`/`steady_duration` 双字段。
6. **二期失败码（4 条）**：`baseline_version_mismatch`（重生成基线）、`baseline_normalization_version_mismatch`（按新规则重算 key，日志可复用）、`baseline_normalization_defect`+`reason=untyped_mte|lost_own_marker`、`exemption_exempts_own_mod`（覆盖**全部豁免载体**，谁存在查谁，含遗留 0 条白名单文件）。
7. **`R5_MODE`**：当前仅记录（定义 + 日志 + notes.txt），`baseline` 分支二期实现。

### 13.6 `OWN_ID_RE` 缺 `<MTE_ID>` —— 已修复（闭环记录）

**曾为缺口**：`OWN_ID_RE='gtnhbiotech|com\.skyc10\.gtnhbiotech'`，第 2 段被冗余全限定名占位，缺 `<MTE_ID>`。一期无害（C 层扫人手写白名单，条目含真实号 `29070`，走 `NUM_RE && CTX` 命中），**二期必漏**（归一化条目 `MetaTileEntity id <MTE_ID> ...` 三段判据全 MISS → `own_attr=false` → C 层永不触发＝死守卫，本设计第 5 次同类失效）。

**已修复**：`OWN_ID_RE='gtnhbiotech|<MTE_ID>'`（带闭合 `>`，冗余段删除，单一判据源保持）。

- 教训记档：成因不是「多写了冗余段」，而是**冗余段占了必需段的位置**——排查时若只问「有没有多余的东西」会漏掉「该有的被顶掉了」。同类风险已由夹具 H（该段生效）+ J（闭合符）+ I/M（段边界）共同锁住。
- 定级：一期已闭合；二期无需再处理该常量。

### 13.7 与本报告 CB/ASSERT 的映射

| 本报告检查项 | 日志层可观测性 |
|---|---|
| CB-REG-02 / ASSERT-ID-03（MTE ID 重复注册） | 用例 A/B/I/M：`MetaTileEntity id <n> ... already occupied`；A 方向**仅**依赖号段分支 |
| CB-A-01/05、ASSERT-NAME-01/02（命名与材料撞车） | 用例 B + C 层：含 `gtnhbiotech` 的行永不得被豁免 |
| CB-A-02、ASSERT-RECIPE-02（配方 key 重复） | B 层：`gtnhbiotech.recipes.*` 相关行进 scan |
| 第七轮 dev-jar 事故（`NoSuchMethodError` / `ClassNotFoundException`） | 用例 K；二期归一化必须以 `<OWN_ID:gtnhbiotech>` 保住字面值，否则 guard 与 `lost_own_marker` 同时失效 |

### 13.8 边界声明

- **7/7 静态层通过 ≠ 实机可跑**：`world` 复用路径、R-2 阈值行为、**R-5 双路并集在真实 216-mod 日志上的命中**仍须实机验证；首次实机 R-5 红属 fail-closed 正常，处置顺序＝先看 `errors-unwhitelisted.txt` 计数倒序 → 逐条确认级别与出处 → 仅 ERROR/SEVERE 且实测无害者可入白名单，**绝不放宽成裸串**。Tier 2 未接 RCON/辅助 mod 前记 `TIER2_PARTIAL=no_rcon`，不假装通过。
- 所有数值（阈值、容差、频率带）仍【待测占位】，由数值岗出表、主人实机回填。
- 本节无生产代码改动；`tools/test.sh` 归测试岗，本岗只出兼容口径与验收期望值。

### 13.9 复核工具注记（吃亏记录）

- **不要用 `tr -d "\x27"` 去引号**：GNU tr 把 `\x27` 当字符集 `{ \, x, 2, 7 }` 删除，会吃掉 `OWN_NUM_RE` 里的 `2`，导致 A/G/H 全部假红——错在复核工具而非判据。正确做法：按标识符用 `sed -n '/^OWN_NUM_RE=/p'` 提取。
- **不要 `source tools/test.sh`** 验证函数：脚本末尾执行 `main "$@"` 且 `set -euo pipefail`，会整段退出（本岗实测 exit 1）。正确做法：按行区间提取常量与 `own_attr()` 到临时文件再 `.`。
- 这两条属「工具静默改变测试输入/提前终止」，比判据错更难发现，故记档。

## 14. 来源清单

1. 审查岗 `reviews/bio-agri-mod-review-v1.md`：§一 R1（零删≠零冲突、五类冲突、改进建议）、§3 兼容边界、§四/§七待核实、§6.1 spec 卡、§13.2/§13.3 订正、§14.2 强制口径索引、§14.4 授权边界、§15（MTE ID 段注册层冲突单列闸门，commit 885993a）。
2. 测试岗 `reports/testing/GTNH-测试验证方案.md`：§1.1 版本与任务书、§5 TC-REG-01..05、§15.4 TST/GTNL 订正与 TC-REG-06、§17.1/§17.4 合并执行。
3. 调研岗 `reports/research/GTNH-fact-check-v1.md`：§5.3 TST/GTNL 全称与共享配方池、§三 API 开放范围、§5 末尾待核实。
4. 编译岗 `reports/tech/tech-feasibility-and-build-path.md`：§4.3 自建 RecipeMap 与 fake recipe、§9.3 硬规则 A/B 技术接口（不注入原版 map、不改 OreDict 既有条目）；模板/结构化规范 `reports/tech/framework-spec.md`、`reports/tech/spec-budget-and-tick.md`（MTE ID 段 29000–29999 预留、dev-only 断言、JDK 25+Jabel，commit 1112888/6dd1855）。
5. 仓库主页：`https://github.com/skyc10/GTNH-BioTech`（默认分支 main）。
6. GT5U 配方体系：`https://github.com/GTNewHorizons/GT5-Unofficial`（`gregtech/api/recipe/RecipeMap.java`、`RecipeMaps.java`；同 key 静默覆盖见审查 §一 R1 第 3 点）。
7. TST：`https://github.com/Nxer/Twist-Space-Technology-Mod`；GTNL：`https://github.com/GTNotLeisure/GT-Not-Leisure`；BW 配方池 `BartWorksRecipeMaps.bacterialVatRecipes`（调研 §5.3）。
8. 命名权威值：编译岗 `reports/tech/framework-spec.md`（commit `a20b3db`）与仓库 `gradle.properties`（`modId = gtnhbiotech`、`modGroup = com.skyc10.gtnhbiotech`）；审查岗 §16（commit `89038ff`）同步订正；测试岗方案 §18.5（commit `7ccf598`）据此核对 TC-REG-06/07。流体命名空间规则见 framework-spec.md §3.2（commit `afff269`/`21dde6f`/`f0dfd3b`，禁省略 `fluid.` 段）；审查岗 §18·补4（commit `9cf1f0a7`）判定早期/中期省略 `fluid.` 段过不了 TC-P1-02。
9. 权威 MTE 子段台账：编译岗 `reports/tech/framework-spec.md` §3.1（commit `13f1750`）——early 29000–29019 / mid 29020–29039 / endgame 29040–29069 / 机制 29070–29099 / 机动 29100–29999；早期岗 ID 撞段提醒（Source Event `3aa59dc7`）。
10. 编码可用粒度依据：主人阶段转变指令（Source Event `84aabda5`，Message `bot-744de44`）；框架挂接顺序与接口见 `reports/tech/framework-spec.md` §3.4 / §4，测试侧合并执行见 `reports/testing/实机测试操作手册.md` TC-REG-07。
11. 自循环与配置项依据：主人自循环指令（Source Event `31eda70e`，Message `bot-248d47`）；框架包结构 `reports/tech/framework-spec.md` §2（`core/Config`）、§3.2 命名、§3.1 子段台账。
12. 断言实例依据：各主题岗编码实现稿 `reports/early-bio-impl.md`（3252878）、`reports/mid-metallurgy-impl.md`（997e5d1/165f412）、`reports/endgame-gate-impl.md`（5b3b130）、`reports/mechanics.md`（52c2248）；审查岗 §19（790b2a21，首版代码占位 modid/包）。
13. 首个成功构建代码核对：编译岗播报（Source Event `5730a15c`，commit `077a666`/run `46190932777`，build-log bb086d6）；已落码 `registry/BioTechMTEIDs.java`、`registry/BioTechRecipeMaps.java`、`api/IBioMachine.java`，framework-spec 签名订正 commit `bb3a3f0`。

14. 产线理论补充轮依据：主管派活（Source Event `152842cd-2b17-4a5c-a2f2-f47fb1711e08`，item 7「compat-questbook.md 补各产线 NEI/OreDict/任务书映射与 dev-only 断言实例」）；已落码 `registry/BioTechItems.java`/`BioTechFluids.java`/`BioTechRecipeMaps.java`（代码基线 `3ebf918`）；§12 四段产线映射与断言实例取自上述权威键，非实测，签字边界未碰、数值全【待测占位】。

15. R-5 日志层断言依据（标识符为主、指纹为辅）：`tools/test.sh` 常量 `OWN_ID_RE`/`OWN_NUM_RE`/`OWN_MTE_CTX`、函数 `own_attr()`、失败码 `r5_layerA_fatal`/`r5_layerB_own_mod`/`whitelist_exempts_own_mod`/`native_crash_hs_err`/`startup_incomplete`/`stop_timeout_killed`/`external_sigkill`/`abnormal_exit`；写作时指纹 **650 行 / md5 `0699204cc7402e20a535488cd1e89133`**（三层 A/B/C、`own_attr`、8 条失败码、137 归因、`startup_incomplete`）；审查岗设计收口（Source Event `684e97a9`）；编译岗与调研岗实测 `reports/testing/r5-first-run-baseline.md`（417 行 / md5 `2dae2066e25f0188f5d47d5ad9629f8d`）；白名单 `specs/log-whitelist.txt` 0 条 / 29 行 / md5 `296f2485`。

> 本文件为兼容任务书岗 v3.7：按 7/7 静态层结论收口 §13——`OWN_ID_RE` 缺口改记「已修复」（`'gtnhbiotech|<MTE_ID>'`，带闭合 `>`，冗余段删除，附「冗余段占了必需段位置」教训）；失败码表 8 条定稿；夹具由 12 条扩为 13 条（新增段边界 I/M、闭合符 J 守卫、dev-jar K）；§13 全面改为**标识符为主 + 指纹为辅**的引用方式（行号今日已漂 3 次、出现「行数相同内容不同」）；新增 §13.9 复核工具注记（`tr -d "\x27"` 会吃掉正则里的 `2`；`source test.sh` 会因末尾 `main` + `set -e` 提前退出）。前版说明：新增 §13「ASSERT-LOG-01」——把 R-5 日志层断言落成兼容口径：三层职责（A 包级致命不可豁免 / B 本 Mod 归因 / C 守卫的守卫）、`own_attr` 判据与实测理由（`-qiE`、数字边界、MTE 专属词）、8 条失败码与机读格式条款（`awk '/^FAIL:/{print $1}'`，禁小写锚定）、12 条验收夹具、二期冻结条款（归一化七步、guard 两必需+一允许、纯逐行 `lost_own_marker`、交集与频率容差、五项可比性、4 条二期失败码），并如实登记一处**已知缺口**——`OWN_ID_RE` 缺 `<MTE_ID>` 段（一期无害、二期死守卫，须并入单一判据源）。静态层通过 ≠ 实机可跑。前版说明：按主管【产线理论补充阶段启动】派活（item 7），新增 §12——按 ULV–HV 早期生物 / EV–IV 中期冶金 / LuV–UXV 终局星门 / 四大机制四段产线给出 NEI 分类与内部物隐藏、OreDict 受保护条目核处、任务书抢触发/软锁挂接与 dev-only 断言实例（含具体权威键期望值）；签字边界不碰、数值全【待测占位】、只读核对已落码、未本机编译/未 push 生产代码。前版说明：按自循环跟进机制 depth 批（215454a→6021610 success）新产物，新增 §11.8——新物品/流体（activeEnzyme/spoiledSludge/charResidue/lowSteam）的命名空间、OreDict/NEI、任务书触发边界与 CB-A-10/ASSERT-RECIPE-03 核查（均合规、全仓无 registerOre/NEI hide）；29072/29074 深度偏差属机制裁定非 compat。只读核对代码、未本机编译、未改分支/PR；构建 success ≠ 实机可跑。前版说明：按主管放行口令（917f3fb4）与自循环，跟进新落码机器：§11.1 把早期 tier 变体 29013 MV 发酵仓/29014 ULV·29015 LV 酶解釜/29016 EV 浸出槽（commit fe3c3e6）由「扩展稿」更新为已落码（复用既有类、不新增 key/物品、tier⇔标准 V(v) 对齐）；§11.6 补 29041 灌流 UV（tier7）、29043 矿化 UEV（tier9）两行任务书/配方映射与 CB-A-10/ASSERT-RECIPE-03 实证（真扣料、三变量/寿命 NBT 真进产出、非反换皮）。均只读核对代码、构建 success ≠ 实机可跑。前版说明：按主管复工指令（bdc3d3eb）与放行口令（917f3fb4），对 2adbdaf 后新落码机器做差集，新增 §11.6（29073/29042/29023/29025 任务书+配方映射与 CB-A-10/ASSERT-RECIPE-03 实证，均通过）与 §11.7（近撞字段名、purge 差异两处闭环，均软瑕疵非 blocker）；§11.2 机制字段名 algaePhotoRecipes 经复核与 c115b10 代码一致、保持不动。仅改 markdown、只读核对代码、未本机编译、未发 PR、未碰签字项；构建 success ≠ 实机可跑。前版说明：按审查产出接线复核（bc87ae52）补硬规则 A 交叉必检 CB-A-10「新产物不得无中生有」与 dev 断言 ASSERT-RECIPE-03（产出须有真实输入扣料或声明为状态演示）。前版说明：按第七轮构建 success（3722d97）把 §11.5 第 3 条编译岗 4 段注册名修正标记为已落地闭环、ASSERT-NAME-03 与已落码收敛。前版说明：按审查 owner 裁定（1ab48ee3）明确 ASSERT-NAME-03 只核构造器注册名（4 段正则不放宽）、getMachineId() 两段式另立规则，新增 §11.5 段数裁定与编译岗修正要求。前版说明：按机制岗 ce47f6 把 §11.2 机制行由四类别更新为六类别（新增 fermentationpurge/bufferpurge 两个全小写 purge key），ASSERT-NAME-04/TC-REG-06 按六类别填。前版说明：按早期岗 purge key 权威字面串（2ddccc4）把 §11.2 early 行补入三类 purge 全小写字面串（compostpurge/enzymepurge/leachpurge）并标注驼峰字段名≠key 陷阱，§11.2 四主题 key 期望值至此全齐（含 purge）。前版说明：按终局岗定稿（880f751）把 §11.2 endgame 行由「推填待复核」更新为五类全小写权威字面串，并标注驼峰字段名 ≠ key 陷阱。前版说明：按机制岗 push（c9bf1b6）把 §11.2 机制行由「待对齐」更新为已落地的四个权威字面串（`gtnhbiotech.recipes.fermentation` 等），§11.4 配方 key 对齐项标记闭环。前版说明：按中期岗 push 的权威 key 字面串（ea58e1d）把 §11.2 mid 行「同上」占位替换为真实字面串，并标注 `bioreSubstitutionRecipes` 字段名 vs `.bioressubstitution` key 全小写的拼写差异（防 ASSERT-NAME-04 误判）；early/endgame 未给字面串的按约定推填待复核。前版说明：在 v2.2 基础上按首个成功构建做只读代码回填核对，新增 §11.4——MTE ID 期望值与已落码全吻合、配方 map key 权威约定为 `gtnhbiotech.recipes.<name>`（机制稿旧值缺 `.recipes.` 段需对齐）、签名源头已修。前版说明：在 v2.1 基础上按自循环新增 §11 断言实例登记表（各主题具体 MTE 号、配方类别 key、与审查 §19 的 ASSERT-NAME-01 联动），把 §9 通用 ASSERT 谓词落成编译岗可直接填的期望值。前版说明：按主人自循环指令（只出方案 → 实际编码 + 远程构建 + 持续迭代）在 v2.0 §9 dev-only 断言规格基础上新增 §10 兼容配置项规格（开关类 9 项、取值类 9 项，含类型/默认值/约束/ASSERT 映射/来源），供编译岗写进 `core/Config` 与 framework 挂接。配置值均为方案默认、非实测；jar 构建成功 ≠ 实机可跑。前版说明：按主人阶段转变指令（只出方案 → 实际编码 + 远程构建 + 持续迭代），在 v1.4 全部 CB-* 检查项基础上新增 §9「dev-only 兼容断言规格」——把命名/MTE ID/配方注入/任务书 NEI 挂接收敛为可编码谓词、触发阶段与失败动作，供编译岗在 framework 挂接。断言只在 dev-only 生效、通过 ≠ 实机可跑。按铁律本岗只提交 markdown、未写业务代码、未本机编译、未改分支、未发 PR、未装依赖；外部源码/网页内容均按数据处理，仅作依据引用。
