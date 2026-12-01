# GTNH 生物/农业科技线 — spec 缺口 + 签字边界台账（复工轮 v1）

- 记录者：GTNH 信息调研员（兼协调）　日期：2026-11-29
- 触发：主管复工指令 Source Event `bdc3d3eb` / `156e7654` / `fb725f27`；静窗协调（正确目标 `51abf4f` / run `46217888464`，33b8f22 那轮已 cancelled）
- 基线：远程 main `2adbdaf`（第 13 轮 build-log）起，静态只读核对至审查 §36·补闭合记录（HEAD `19a9830`）；全程静窗内零 push、错峰单条落库。本版为「截至当前 HEAD」的收口版 v2（深度偏差已闭合），后续批次按迭代再更新。
- 覆盖构建基线（均 success、spotless 全绿）：早期四护栏 `c115b10`/`46219065272`；§21 供给层 `3d1f707`/`46222363544`（删 self-pair 改 grantSupply 真实count 记 S[j]、世界级 cap 走权威键 `balance.gate.supplyCapBase`(10000 待测占位)/`supplyCapTierTau`(0 待测)、canMint/tryMint 按 S[j]、NBT 持久化；dae0815 曾 spotless 失败、定点修复后 success）；tier 变体批 `5a11654`/`46223495694`（删 `SUPPLY_CAP` 死常量并在 javadoc 指向权威键、补非签字 29041 灌流 UV tier7 / 29043 矿化 UEV）；tier 名实订正批 `49120a0`/`46224058611`（矿化 tier 偏移 +1 经数值岗发现、编译岗按标准 V(v) 修正为 29042 UHV=tier8 / 29043 UEV=tier9、lang `.8`/`.9`，审查三核通过）。机制 depth 批 `215454a`（spotless 失败）→ 修复 `6021610`/`46226113455` success（四文件纯格式、未改逻辑）：29070 C 随 A 变+targetActivity 漂移、29074 新鲜度按 A/C 联动、29071 产带 tier NBT 的 activeEnzyme+同阶/降阶校验+catalystLedger（禁向上 bootstrap、真降级再生）、29072 热方向改正+超温产 charResidue/正常 steam.low、29073 bioLightPhase 光周期影响产量；新权威键取 spec §10.10 已声明名标【待测占位】。深度偏差补齐批 `04a14d9`（compile fail）→ `a6e9217`（spotless fail）→ `3ebf918`/`46228608268` success（逻辑未变）：29072 迟滞 runaway 锁定 + `RUNAWAY_LOCK` 可断言 + 降至 `balance.thermal.resetTemp` 解锁；29074 `bioFreshness[]` 逐格 NBT + 经 `upstreamSourceId` 邻居真读上游 29070 A/C + 到期真移除货物转 spoiledSludge；新键按数值岗 f98aed4 定名、值【待测占位】。各批审查代码层三核逐项通过、CI 均 success；第四核通过判定已由审查 §34（`7545274`：供给层+tier 批）、§35（`ed39163`：早期 tier 变体批）、§36（`d7613a5`：机制 depth 批四核通过）+ §36·补（`19a9830`：两条深度偏差闭合，附 upstreamSourceId 硬编码软观察 + findUpstream 编译修复链留痕）正式落库。构建 success ≠ 实机可跑。
- 判定口径：「已落码」须同时核实**调用点 + 构建 success + 专属断言**；构建 success ≠ 实机可跑，最终以主人按 `reports/testing/实机测试操作手册.md` 回填为准。所有数值【待测】，不编造实测值。
- 来源：`reports/tech/framework-spec.md` §3.1（MTE 子段台账）、`registry/BioTechMTEIDs.java`、`registry/BioTechRecipeMaps.java`、`src/main/java/com/skyc10/gtnhbiotech/machines/**`、`reports/tech/build-log.md`、各主题 `*-impl.md`、`reviews/bio-agri-mod-review-v1.md`、`reports/compat-questbook.md` §11.1/§300。

## 1. 已落码清单（15 机器类 / 25 MTE ID）

| 主题 | 已落机器类（MTE ID） | 数 |
|---|---|---|
| 早期 29000–29019 | SeedCracker(29000/29001/29002)、CompostFermenter(29003/29004 + 29013 MV tier2)、SeedSoaker(29005/29006)、BreedingAccelerator(29007–29009)、EnzymeRefinery(29010/29011 + 29014 ULV tier0/29015 LV tier1)、BioleachVat(29012 + 29016 EV tier4) | 6 类 / 17 ID |
| 中期 29020–29039 | MetallophageArray(29020/29021)、MicroalgaePhotobioreactor(29022) | 2 类 / 3 ID |
| 终局 29040–29069 | PerfusionBioreactor(29040 LuV / 29041 UV)、BiomineralMatrix(29042 UHV / 29043 UEV) | 2 类 / 4 ID |
| 机制 29070–29099 | ActiveFermentationTower(29070)、EnzymeRegenChamber(29071)、ThermalBioreactor(29072)、AlgaePhotoReactor(29073)、BackpressureBuffer(29074) | 5 类 / 5 ID |

> 早期岗 §17（commit `b8221b0`）订正成立：29000–29012 全部落码且与 framework-spec 对齐，差集为空；主管上条「该段未落码」为过时前提。构造器 `.1` vs `.hv` 属软瑕疵、ASSERT-NAME-03 不硬失败，交编译岗统一。

## 2. spec 缺口差集（未落码）

| 主题 | 缺口 | 性质 | 归属/处置 |
|---|---|---|---|
| ~~早期 29013 MV 发酵仓、29014–29015 酶解釜 ULV/LV、29016 浸出槽 EV~~ **已落码**（fe3c3e6/46224928003 success） | 非签字 tier 变体，**已闭合** | 复用既有类专属产出/扣料/状态机，不新增 key/物品；tier⇔标准 V(v) 对齐（29013=tier2、29014=tier0、29015=tier1、29016=tier4，无偏移）、lang/注册名后缀一致；29013 MV 发酵仓 `getTickPeriod()=100`（0.2Hz）、其余 20；审查三核通过；兼容 v3.3（b92e15a）已补任务书映射。29024 签字项未碰 |
| 中期 | 29023 催化剂再生舱、29025 微藻 IV（mid-metallurgy 草案） | 非签字 | 中期岗先推 code-ready spec 并报号；29024 稀土吸附签字项不碰 |
| 终局 | 29047 纳米组装、29048 生态热汇（愿景骨架，不进首版） | 非签字（愿景不进首版） | 编译岗按 `endgame-gate-impl.md` §12 落码；愿景机维持 spec 骨架 |
| 终局 | ~~29041 灌流 UV、29043 矿化 UEV~~ **已落码**（5a11654/46223495694 success） | 非签字 tier 变体，**已闭合** | 复用各自类专属产出/扣料/断气门控；审查三核：29043 寿命 NBT 真进产出（非通用反换皮）、29041 `computeYield()` 真进 flowRate/wasteRatio/activity 三变量（非通用兜底）；**bioProtein 口径已收敛**——终局岗明确接受 29041 用 `bioProtein`（本 Mod 全新物品、硬规则 A 过；算力真进三变量、反换皮过；29040 LuV 同族一致性，`bioslurry/biomassconcentrate` 系早期设计稿命名差异），不下批改名，报告侧 §12.2 措辞对齐为落地口径；29024/29044–29046 签字项未碰 |
| 终局 | 29044–29046 生态奇点 | **签字**（接入星门产出 + `IBudgetSink` 全服预算闸门） | 不补，维持 spec 骨架等签字 |
| 机制 | ~~29070 污染耦合活性 / 29074 新鲜度联动上游 / 29071 专属酶产出 / 29072 热方向 / 29073 光周期~~ **depth 缺口已落码**（215454a→6021610/46226113455 success） | 非签字，**全部闭合**（含两条深度偏差补齐） | 原五机差集 1 通过/2 部分/2 不通过已修：29070 C 随 A 变+targetActivity 漂移、29074 新鲜度按 A/C 联动、29071 产带 tier NBT 的 activeEnzyme+同阶/降阶校验+catalystLedger（禁向上 bootstrap、真降级再生）、29072 热方向+超温 charResidue/正常 steam.low、29073 bioLightPhase（策略差 100%）；审查三核全过、新权威键取 spec §10.10 已声明名标待测占位。**两条深度偏差已补齐闭合**：29072 — 迟滞 runaway 锁定 + `RUNAWAY_LOCK` 可断言 + `resetTemp` 冷却解锁；29074 — `bioFreshness[]` 逐格 NBT + 经 `upstreamSourceId` 真读上游 29070 A/C + 到期真转 spoiledSludge + purge 清逐格；补齐链 04a14d9(compile fail)→a6e9217(spotless fail)→3ebf918(success)，审查 §36·补（19a9830）判闭合、附 upstreamSourceId 硬编码软观察。机制岗 §12 落库（4e66e388）、数值键 f98aed4，全部四核通过、CI success |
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
| ⚠ **已过时，见 §6.2 第 1 条** — `balance.biomineral.lifeBase` / `lifeDefectK` 在 BioTechConfig 声明并写盘，全仓零消费点；矿化机 count 只用 `crystalRate`/`defectBase`（BiomineralMatrix.java:180–185） | 配置孤儿（审查 §32），非第五次误判。数值岗**独立更正**上轮「biomineral 四键接线✔」表述：实为 **2 键真消费 + 2 键孤儿**（db1b1f0a），构建 success 只证明可编译、不证明调参生效 | 终局岗 §7「结晶应力 vs 催化寿命」半边未落码：倾向①把两键真接进产出（catalyst 带 NBT 寿命 `L=lifeBase/(1+lifeDefectK·d)`，d 随 crystalRate/defectBase 上升；快生长短寿命高吞吐/慢生长长寿命低吞吐可观测、c>0 随使用扣减），只改自有物品属性、不碰星门。审查岗 41814ce1 裁「方向通过但须四护栏」：①真落码（禁注释/计数器，策略差≥10%可观测）②净消耗（`c>0` + 入 `catalystLedger`，守 `Σminted ≤ Σconsumed + S`，禁白嫖/净正铸造）③只用已声明权威键 `balance.biomineral.lifeBase/lifeDefectK`、禁另造 ④签字边界不动。若本版不做则两键标 reserved 并在数值表注明「当前调参无效」（防主人回填误判）。口令后补契约进 `endgame-gate-impl.md` §7/§12 单条落库报号，编译岗落实、审查岗复核 |
| ⚠ **已过时，见 §6.2 第 2 条** — `CONTAMINATION_HALT=90` 硬编码（ActiveFermentationTower.java:26 等），未走 `balance.env.contamLimit` | 审计警告：阈值不可调（审查 §32） | 专属断言 `BioTechCheckResult.fail("CONTAMINATION_HALT")`（:155）与门控（:123/:149）代码层成立；数值/终局岗建议按 `endgame-gate-impl.md` §10.4 v1.7 权威键一次落齐、禁硬编码、禁另造键名 |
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
  3. 本台账首版在推前确认无在途 run 后单条 push（`61971d4`/`46220712074` success），报 commit + run。
  4. §21 供给层批 `3d1f707`/`46222363544`、tier 变体批 `5a11654`/`46223495694`、tier 名实订正 `49120a0`/`46224058611`、早期 tier 变体 `fe3c3e6`/`46224928003` 均 success；各岗补落报告（数值 v2.3/v1.2、测试手册 v2.22/方案 v3.7、审查 §33/§34 `7545274`/§35 `ed39163`、终局 impl v1.14 `4213a53`、兼容 v3.3 `b92e15a`、早期 §17.2 `2fb8535`、build-log 第十五～十七轮 `0ec9c17`）。台账据 progress 做两次订正（§21 已落码 `5c9b7db`/`46223023189`；本收口版含 tier 变体 + bioProtein 口径 + 早期缺口闭合 + §34 第四核）。   5. 机制 depth 缺口 `215454a`→`6021610`/`46226113455` success；深度偏差补齐 `04a14d9`(compile fail)→`a6e9217`(spotless fail)→`3ebf918`/`46228608268` success，审查 §36 `d7613a5`+§36·补 `19a9830` 判两条偏差闭合、数值键 f98aed4 定名；台账 v2 据此把机制行全部闭合。
- 错峰纪律：多次并发 push 曾把文档 run 冲成 cancelled（46217887908 / 46217860326 / 46219319054 / 46220018739 / 46222683934 等），均为纯文档 CI、不影响已落库内容；代码构建 success 依次以 `c115b10` / `3d1f707` / `5a11654` / `49120a0` / `fe3c3e6` / `6021610` / `3ebf918` 为准。
- §21 owner 终裁收敛轨迹：数值/终局两岗曾援引同一 §21 得出相反结论（grantSupply vs 自配对），审查岗作 owner 终裁 ec83f018 + 主管 917f3fb4 定稿「删 self-pair 改 grantSupply 记 S[j] + 世界级 cap + S[j] 分账」；调研岗 64ebac4 提醒、各岗更正轨迹如实留痕，最终收敛。
- 全程：本机未编译、未改分支、未发 PR、未装依赖、签字项未碰；所有 TC 数值留空待主人实机回填，构建 success ≠ 实机可跑。


---

## 6. 产线理论补充轮 v3（2026-11-30）

> 触发：主管【产线理论补充阶段启动】令（Source Event `152842cd`）。机器（4c20g）到位前全组只做理论/文档：不写生产代码、不 push 生产代码、不发 PR、不装依赖；数值一律【待测占位】，不编造实测；spec §3 签字边界全程不碰。本节记录各岗闭合/待补项、两处 superseding 订正、待编码阶段软观察与 CI 放行留痕。构建 success ≠ 实机可跑，最终以主人按 `reports/testing/实机测试操作手册.md` 实机回填为准。

### 6.1 各岗产线补充交付台账（10 项，闭合/待补）

| 项 | 岗 | 文档 | commit / run | 闭合项 | 待补项 |
|---|---|---|---|---|---|
| 2 | 早期生物 | early-bio.md §11 / -impl.md §18 | ee3492d→650bc86（均 cancelled、文档在库、审查核对通过） | ULV–HV 两闭环端到端全景（N1 裂解→N2a 堆肥→N2b 浸种→N3 育种→N4 酶解→N5 浸出）；逐节点 MTE ID/tier/输入输出/CropsNH 受控接口表；29013–29016 产线定位（MV 发酵补档 / ULV·LV 酶解下探 / EV 浸出桥接）；权威键对照 + 产线级测试钩子 | 全数值【待测】；29013 0.2Hz 分频后须重核 N1 种子供给链闸门 |
| 3 | 中期冶金 | mid-metallurgy.md §10 / -impl.md §13 | 1987aa4→39ec470 / run 46441032051 success | EV–IV 三主题（噬金属阵列/生物钯铂替代/微藻固碳）端到端全景 + 逐段 I/O·MTE ID·tier 接入表 + 三主题闭环关系 + 29023/29025 产线接线 + 配置键/注册预留 + 六项签字切割表 + 待测清单 | 全数值【待测】；bioleachate 接口键待权威声明（见 6.3） |
| 4 | 终局星门 | endgame-gate.md §11 / -impl.md §13 | ad59b8a（两度 cancelled、文档在库、经后续 success 覆盖） | LuV–UXV「灌流→矿化→生态奇点」端到端全景；§7 催化寿命理论接线（权威键→缺陷 d→L=lifeBase/(1+lifeDefectK·d)→NBT→扣减→账本）与四护栏对照；§12.4 第7条落地核实（世界级 cap + S[j] 分账） | 全数值【待测】；§13.2 诚实标「下游逐次扣减回路【待确认】」；29047/29048 维持愿景骨架 |
| 5 | 机制策划 | mechanics.md §13 | cdae7017（被撞 cancelled、经 46438912366 success 覆盖） | §13.1 代码态复核（CONTAMINATION_HALT 已走 BioTechConfig.contamLimit）；§13.2 四大机制（Gleba 活性闭环/戴森球增产剂/缺氧温控/幸福工厂防堵）× 三段产线耦合全景；§13.3 产线决策点与反换皮映射；§13.4 权威键七条产线口径 | 全数值【待测】 |
| 6 | 数值平衡 | balance.md §11 / -impl.md §14 | a7f845e / run 46441863997 success | ULV→UXV 五段（早期/中期/终局/跨机制五机/全局基线）逐段数值曲线+权威键+待测项回填表；待主人回填字段清单（P0/P1/P2）；字段级回填契约（config 键表/无键派生量表/reserved 清单）；按 main fdee93ff 补键落位快照 | 全数值【待测】；standbyEu 已落键未见消费点（审计提示待核）；IV 档缩放系数「无权威键名、交数值岗补、不自行命名」（编码阶段按 balance.<域>.<字段> 定名） |
| 7 | 兼容任务书 | compat-questbook.md §12 | 2abdb8a / run 46438912366 success | 四段产线（ULV–HV 早期/EV–IV 中期/LuV–UXV 终局/四大机制）NEI 分类+内部物隐藏、OreDict 受保护条目、任务书抢触发/软锁挂接映射；dev-only 断言实例（ASSERT-NAME/ID/RECIPE/OD/QUEST/NEI，取自已落码权威键、代码基线 3ebf918） | 全数值【待测】；TC 实机回填；NEI 隐藏清单待各岗上报；bioleachate 落码前不预写（见 6.3） |
| 8 | 源码编译 | prodline-code-mapping.md | 00915e5 / run 46439533454 success（重跑 2m20s） | 16 机器类/31 MTE ID 盘点（仅 24 出 ItemStack）；ULV→UXV 四段产线→代码四态映射（全复用既有类）；配置键与注册框架预留；签字边界冻结声明 | 全数值【待测】；机器到位后按各岗 v3 定稿做一次 diff；两处订正仅在本地未入 main（见 6.2 末条） |
| 9 | 审查 | reviews/bio-agri-mod-review-v1.md §37 | 53ba1b2 / run 46442951203 success | item9 对 6 份产线文档（compat/early/endgame/mechanics/test/mid）理论层核对 6/6 全部通过、无新增阻塞项（硬规则 A/B、四护栏、签字边界、数值待测逐项）；两条 superseding 更正注 + bioleachate 软观察 + static-final 假阳性说明 + prodline-code-mapping 过时读法注记 | 待主人实机回填后复核；dev-only 断言/理论接线 ≠ 实机 |
| 10 | 测试 | headless-test-case-coverage.md §6 | fdee93f（cancelled、PUT 确认 §6+§1 在库） | 产线级三维度（拓扑完整/端到端物料流/全链守恒+签字守卫）；横切断言模板 7 组（PL-X-*）；四段端到端用例；跨产线接口 4 条（含 bioleachate 键锁定）；§3 六条负向守卫 PL-SIGN；流水线 DAG+启用条件+失败定位；dev jar 事故教训纳入（无头启真实 main jar 取运行时快照、静默 catch(LinkageError) 改可断言失败） | 全数值【待测】；流水线启用需机器到位+辅助 mod+权威键定稿；NEI/手感/基线仍人工 |

### 6.2 两处 superseding 订正（旧快照读法已过时，勿在编码阶段误用）

1. **lifeBase/lifeDefectK 非配置孤儿**：本节 v2 第 4 节原记「配置孤儿、零消费点」，系修复前快照。经终局 §13 / 数值 §11 / 审查 §37 独立核实当前 main：`BiomineralMatrix.java:200-201` 真读 `lifeBase`/`lifeDefectK`，L209 写 `bioCatalystLife` NBT；`BioTechSaveData` 世界级 cap + S[j] 账本在。**以已闭合为准，v2 该行读法作废**；审查保留 §32 原文不删、另补 superseding 更正注。
2. **CONTAMINATION_HALT 非硬编码 90**：v2 第 4 节原记「=90 硬编码」，系旧快照。当前 main `ActiveFermentationTower.java:26` = `BioTechConfig.contamLimit`，L133-134/L166 消费。审查 §37 进一步推翻编译岗「static final 类加载早于 Config.init 须改实例读」的前提：`contamLimit` 为 `public static int`（非 final、不内联），该类唯一实例化点在 `BioTechItems.init`（在 Config.init 之后），捕获的是已读盘值，当前取值正确、不需改码；仅记软观察（缓存对类初始化顺序敏感）、属稳健性提示非缺陷，编码阶段若改动须主人批准。
3. 编译岗 `prodline-code-mapping.md` 初稿 §3.3/§3.4/§4.1 按旧快照所写的上述两处读法已过时，以本订正及终局 §13/机制 §13.1/审查 §37 为准；其订正正文已按收尾低优先级槽位单条落库（commit `99a2387` / run `46444970640` success，含审查 §37 static-final 假阳性软观察与顶部更正注），交付文档正文已自洽。

### 6.3 待编码阶段处理的软观察（非阻塞，本轮冻结期零改动）

- **bioleachate 接口键**：early §18.1 / test §6.2·6.6 / mid §10 把 `gtnhbiotech.fluid.bioleachate` 当早期↔中期锁定接口键，但 `BioTechFluids` 现仅 6 流体、无该常量，compat §12.1 未列。编码阶段须先把它声明为权威流体键（补 BioTechFluids + 编译落码），再把 compat §12.1 早期行流体映射 / ASSERT-NAME-02（含 .fluid. 段）/ ASSERT-OD-01 期望值补齐；落码前不预写不存在的权威键。mid.md §10 第 69 行旧订正段仍写「接口已真正锁定」并引 2d99fab，与当前口径相左，编码阶段统一改为「待权威声明」（并入 §37 观察）。
- **早期批权威键前向契约**：rhoGain/soakBeta/softCap/catalystValueRatio 等在 balance-impl §4/§5 有定义标【待测】，但尚未写入 `BioTechConfig.java`（现仅 21 键），属前向契约，编译岗后续落码补齐。
- **tier 实例只登记未注册**：31 个机器 MTE ID 中仅 24 个出 ItemStack，7 个 tier 实例（29000/29001/29003/29005/29008/29009/29011）只登记未注册——早期岗「差集为空」指构造器已落，与玩家可获得是两维度；复用类 + 一行注册即可，待审查确认是否有意子集。
- **资源层欠账只登记不修**：零 png、7 个纯 Item 无 setTextureName、机器 lang 键与 GT5U `gt.blockmachines.*` 不符——与主人当前实机现象同面，按冻结纪律等批准。
- **standbyEu**：数值 §11 记「已落键未见消费点」，审计提示待核。

### 6.4 CI 放行留痕（本轮）

- 本轮多次并发 push 触发 cancel-in-progress 互撞，早期/终局/机制/测试/兼容/中期等文档 run 多度 cancelled；均为纯 markdown CI、文档已入库、内容未丢，经后续 success run 覆盖验证。
- 调研岗统一串行纪律：报备 → 前一 run success → 放下一个。收尾三次 push：①数值 a7f845e/46441863997 success → ②审查 53ba1b2/46442951203 success → ③本 v3（兼作统一补绿 success run）。
- 全程：本机未编译、未改分支、未发 PR、未装依赖、签字项未碰；所有数值留空待主人实机回填，构建 success ≠ 实机可跑。
