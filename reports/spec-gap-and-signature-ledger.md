# GTNH 生物/农业科技线 — spec 缺口 + 签字边界台账（复工轮 v1）

- 记录者：GTNH 信息调研员（兼协调）　日期：2026-11-29
- 触发：主管复工指令 Source Event `bdc3d3eb` / `156e7654` / `fb725f27`；静窗协调（正确目标 `51abf4f` / run `46217888464`，33b8f22 那轮已 cancelled）
- 基线：远程 main `2adbdaf`（第 13 轮 build-log）起，静态只读核对至第三波文档收口（HEAD `ba09464`）及随后 §21 配套代码落码；全程静窗内零 push、错峰单条落库。
- 覆盖构建基线：早期四护栏代码 `c115b10` / run `46219065272` = success（spotless 全绿）；§21 账本改动下一批 `3d1f707` / run `46222363544` = success（spotless 全绿），已落：删 self-pair 改 `grantSupply(真实count)` 记 S[j]、世界级 cap 走权威键 `balance.gate.supplyCapBase`(10000 待测占位)/`supplyCapTierTau`(0 待测)、canMint/tryMint 按 S[j]、NBT 持久化。dae0815/46221868880 曾 spotless 失败、定点修复后 success。余 SUPPLY_CAP 死常量待下批删除。
- 判定口径：「已落码」须同时核实**调用点 + 构建 success + 专属断言**；构建 success ≠ 实机可跑，最终以主人按 `reports/testing/实机测试操作手册.md` 回填为准。所有数值【待测】，不编造实测值。
- 来源：`reports/tech/framework-spec.md` §3.1（MTE 子段台账）、`registry/BioTechMTEIDs.java`、`registry/BioTechRecipeMaps.java`、`src/main/java/com/skyc10/gtnhbiotech/machines/**`、`reports/tech/build-log.md`、各主题 `*-impl.md`、`reviews/bio-agri-mod-review-v1.md`、`reports/compat-questbook.md` §11.1/§300。

## 1. 已落码清单（15 机器类 / 25 MTE ID）

| 主题 | 已落机器类（MTE ID） | 数 |
|---|---|---|
| 早期 29000–29019 | SeedCracker(29000/29001/29002)、CompostFermenter(29003/29004)、SeedSoaker(29005/29006)、BreedingAccelerator(29007–29009)、EnzymeRefinery(29010/29011)、BioleachVat(29012) | 6 类 / 13 ID |
| 中期 29020–29039 | MetallophageArray(29020/29021)、MicroalgaePhotobioreactor(29022) | 2 类 / 3 ID |
| 终局 29040–29069 | PerfusionBioreactor(29040)、BiomineralMatrix(29042) | 2 类 / 2 ID |
| 机制 29070–29099 | ActiveFermentationTower(29070)、EnzymeRegenChamber(29071)、ThermalBioreactor(29072)、AlgaePhotoReactor(29073)、BackpressureBuffer(29074) | 5 类 / 5 ID |

> 早期岗 §17（commit `b8221b0`）订正成立：29000–29012 全部落码且与 framework-spec 对齐，差集为空；主管上条「该段未落码」为过时前提。构造器 `.1` vs `.hv` 属软瑕疵、ASSERT-NAME-03 不硬失败，交编译岗统一。

## 2. spec 缺口差集（未落码）

| 主题 | 缺口 | 性质 | 归属/处置 |
|---|---|---|---|
| 早期 | 29013 MV 发酵仓、29014–29015 酶解釜 ULV/LV、29016 浸出槽 EV（early-bio-impl §11 扩展 tier） | 非签字 tier 变体，既有 spec 复用 | 编译岗按范围定是否本轮落地，不强推 |
| 中期 | 29023 催化剂再生舱、29025 微藻 IV（mid-metallurgy 草案） | 非签字 | 中期岗先推 code-ready spec 并报号；29024 稀土吸附签字项不碰 |
| 终局 | 29041 灌流 UV、29043 矿化 UEV（tier 扩展）；29047 纳米组装、29048 生态热汇（愿景骨架） | 非签字（愿景不进首版） | 编译岗按 `endgame-gate-impl.md` §12 落码；专属产出须真进产出计算、禁通用 bioProtein 反换皮 |
| 终局 | 29044–29046 生态奇点 | **签字**（接入星门产出 + `IBudgetSink` 全服预算闸门） | 不补，维持 spec 骨架等签字 |
| 机制 | 29071 酶再生舱 / 29072 热反应器：类级已落（checkRecipe→produceOutput→mOutputItems、RUNNING 守卫、扣料），但专属 depth 未落 | 非签字，**机制岗 §12 已核并落库**（commit 4e66e388，归属机制岗 b749caf3，run 46219319054 文档 CI 被并发冲 cancelled、不影响已落库内容） | 五机差集：1 通过（29073 断气门控）/2 部分（29070 污染未耦合活性、29074 新鲜度未联动上游）/2 不通过（29071 产通用 bioProtein、29072 热方向反）；逐台补齐契约 + TC-DEPTH-01-A/B 映射。29071 缺同阶校验/寿命递减、29072 缺热惯性失控态（`bioTemp`/`bioRunaway`） |
| 终局 | 终局岗 impl v1.13（§12.4 第7条按 §21 终裁修订：删 self-pair→grantSupply+S cap+S[j]） | 非签字，**已落库**（commit dd4a487，HEAD，触发 run 46219530804） | 终局岗 03:14:08 更正：4e66e38 是机制岗提交、非终局岗；其后按终裁单条落库 impl v1.13。细节以终局岗报号为准 |

## 3. 签字边界清单（一律不碰）

1. 星门前处理：QFT 催化剂消耗降低、Radox/电路产能提升、热锭冷却（`endgame-gate.md` §5.2、审查 R2）。
2. 终局专属产物：盖亚方舟 / 微型生物圈奇点、共生体终极机甲 / 创世生态核心、World Seed 终极合成表（`endgame-gate.md` §5.2）。
3. 稀土吸附柱 29024，及把新中间体后段接入原版 Platline / Monazite 产金属（`mid-metallurgy.md` §8、compat §274–275）。
4. 生态奇点 29044–29046 产出接入星门配方（`endgame-gate.md` §4/§8）。
5. 「保底变主路线」改版、每玩家 / 可配置预算池（审查 §11.1、`balance.md` §7 终裁①已驳回）。
6. 直接产出或复制 Naquadah/Naquadria/Neutronium/Radox 及其下游（硬规则 A/B）。

## 4. 本轮新增交叉审计发现（spec 声明 vs 已落码，均非 blocker）

| 发现 | 定性 | 归属/处置 |
|---|---|---|
| `balance.biomineral.lifeBase` / `lifeDefectK` 在 BioTechConfig 声明并写盘，全仓零消费点；矿化机 count 只用 `crystalRate`/`defectBase`（BiomineralMatrix.java:180–185） | 配置孤儿（审查 §32），非第五次误判。数值岗**独立更正**上轮「biomineral 四键接线✔」表述：实为 **2 键真消费 + 2 键孤儿**（db1b1f0a），构建 success 只证明可编译、不证明调参生效 | 终局岗 §7「结晶应力 vs 催化寿命」半边未落码：倾向①把两键真接进产出（catalyst 带 NBT 寿命 `L=lifeBase/(1+lifeDefectK·d)`，d 随 crystalRate/defectBase 上升；快生长短寿命高吞吐/慢生长长寿命低吞吐可观测、c>0 随使用扣减），只改自有物品属性、不碰星门。审查岗 41814ce1 裁「方向通过但须四护栏」：①真落码（禁注释/计数器，策略差≥10%可观测）②净消耗（`c>0` + 入 `catalystLedger`，守 `Σminted ≤ Σconsumed + S`，禁白嫖/净正铸造）③只用已声明权威键 `balance.biomineral.lifeBase/lifeDefectK`、禁另造 ④签字边界不动。若本版不做则两键标 reserved 并在数值表注明「当前调参无效」（防主人回填误判）。口令后补契约进 `endgame-gate-impl.md` §7/§12 单条落库报号，编译岗落实、审查岗复核 |
| `CONTAMINATION_HALT=90` 硬编码（ActiveFermentationTower.java:26 等），未走 `balance.env.contamLimit` | 审计警告：阈值不可调（审查 §32） | 专属断言 `BioTechCheckResult.fail("CONTAMINATION_HALT")`（:155）与门控（:123/:149）代码层成立；数值/终局岗建议按 `endgame-gate-impl.md` §10.4 v1.7 权威键一次落齐、禁硬编码、禁另造键名 |
| recipe 字段 `photoBioreactorRecipes`（key `...algaephoto`）与 `photobioreactorRecipes`（key `...photobioreactor`）近撞名 | 软瑕疵（可读性），ASSERT-NAME-03 不触发 | 编译岗统一；两字段不同、各自 `addTo`（:139/:181） |
| purge 收敛为全局 `balance.env.purgeMode`，与 §31·补一致 | spec 文档漂移、非代码缺陷 | 兼容/数值岗记录即可 |
| 29022/29073 共用 `microalgae` 注册名前缀 | 软瑕疵 | 编译岗统一；42e3e99 已把 `algaePhotoRecipes` 去近撞（与 `photobioreactorRecipes` 明确分离），兼容岗 v3.2 §11.7 按此定稿 |
| 42e3e99 矿化机 `consumeCatalyst(BIOMINERAL_CATALYST,1)+tryMint(...,1)` 自配对；实际输入槽耗 bioOil 非催化剂，gate 恒净零、§21 hard supply 闸门在该机不真起作用；产出 count 可能>1 但账本只记 1（审查岗审计观察，266c80ff） | 非 blocker，**§21 口径已收敛**（审查岗 owner 终裁 ec83f018 + 主管终稿确认 917f3fb4） | **终裁口径（ec83f018，主管 917f3fb4 定稿）**：矿化 29042 **删 self-pair（fake consumeCatalyst/tryMint）改 `grantSupply(真实count)`**，首次铸造记供给层 S[j]；数值/终局各对一半。数值岗对的部分保留（k=1 不绑 10%M/cap；寿命 L=lifeBase/(1+lifeDefectK·d) 递减属形态 A、k=1 净零不被拒），「S 仅供 k>1 / 改 grantSupply 即划入 k>1 预算」系误读驳回；终局岗对的部分采纳（self-pair consumed 系伪造信用、违反可复算，应删）。**关键点**：k=1 净零合规（形态 A）≠ 自配对合法。**强制配套（下一批）**：① `grantSupply` 加世界级 cap（非 k>1 的 10%M cap）② S 按催化剂类型分账 S[j]。**落地**：非 blocker、不扩大 c115b10 spotless 修复范围；count 跟随 stackSize 保留；self-pair→grantSupply + 配套纳入下一批。**收敛轨迹（如实留痕）**：调研岗曾于 64ebac4 提醒终局岗 65903816「不 grantSupply」旧快照与终裁相反；终局岗 bafb1be8 已按终裁修订、明确恢复 grantSupply 方向，65903816 的误读已撤回留痕；编译岗 567fb450 执行口径一致。主管 917f3fb4 确认分歧已收敛，本台账「待收敛」标记据此改为「已收敛」 |
| 29023 `catalystReclaimRecipes` 配置为 bioOil→pgmaCatalyst 标准配方，与 `checkRecipe` 自读废载体+低阶酶真扣料不一致（中期岗自述，853ac75b） | 软瑕疵，非 blocker（占位表述后果），**已对齐并落库** | 中期岗 §9.1 条目示例 `itemInputs` 用占位符、编译岗据此填 bioOil。修正口径：条目输入改为废载体+低阶酶，与 checkRecipe 双输入真扣料对齐，ASSERT-RECIPE-03 才映射一致。编译岗定点修复 c115b10 已同批对齐；compat v3.2（§11.6，bf4c3af）按对齐口径定稿、审查岗认可（59905eda）；**中期岗 §9.1 订正已落库（82c2d9a，run 46220018739 被并发冲 cancelled、纯文档不影响内容）**。不构成 42e3e99 失败原因 |
| 42e3e99 真正 spotless 违规本体：SeedCracker.java 第 27 行超长行尾注释（测试岗转述的 `CONTAMINATION_FAIL=100` 是同行上下文、非违规本体，60c11c28） | 格式违规，非逻辑；已在 c115b10 删除 | 唯一违规；删注释、不碰逻辑，编译步骤本就 success，post-build spotless check 挂。修复重跑 CI `46219065272` = success（spotless 全绿） |

## 5. 节奏与放行顺序（已执行完毕）

- 静窗：目标 `51abf4f` / run `46217888464` = success 后放行；期间全组零 push（含文档）。
- 放行顺序（均已执行）：
  1. 中期岗先单推 29023/29025 spec（`cebd713`）→ 编译岗另喊代码静窗 → 代码 `c115b10` / run `46219065272` = success（点修 spotless + 四护栏）。
  2. 第三波逐条错峰落库：终局 impl v1.13（`dd4a487`）、数值 §10/§13（`8f8a1d8`）、测试手册 v2.21（`fc18b11`）、中期 §9.1 订正（`82c2d9a`）、compat v3.2（`bf4c3af`）、审查 §32（`ba09464`）。
  3. 本台账在推前确认无在途 run 后单条 push 到 `reports/spec-gap-and-signature-ledger.md`，报 commit + run。
- 错峰纪律：多次并发 push 曾把文档 run 冲成 cancelled（46217887908 / 46217860326 / 46219319054 / 46220018739 等），均为纯文档 CI、不影响已落库内容；代码构建 success 始终以 `c115b10` / `46219065272` 为准。
- 全程：本机未编译、未改分支、未发 PR、未装依赖、签字项未碰；所有 TC 数值留空待主人实机回填，构建 success ≠ 实机可跑。
