# 中期冶金三机 — 编码可用粒度实现 spec（中期冶金岗 v1）

- 作者：GTNH 中期冶金　日期：2026-11-29
- 定位：按主人「阶段转变·实际编码实现＋远程构建＋持续迭代」指令，把 `reports/mid-metallurgy.md` v1.2 的三机 spec 卡推进到**编译岗可直接落代码的粒度**。本文件只写方案与签名意图，**不写业务代码、不本机编译、不改分支、不 PR、不装依赖**；远程 CI 构建由编译岗牵头。
- 数值纪律：所有 EU/t、耗时、倍率、吞吐、G/GI、概率参数均标「方案目标/待测」，不编造实测值；实测由测试岗手册回填。
- 来源与基线：`reports/mid-metallurgy.md` v1.2（设计与冲突对照表）、`reports/tech/framework-spec.md`（包结构/命名/接口最小方法集/ID 台账）、`reports/tech/spec-budget-and-tick.md`（分频/持久化/权威层）、`reviews/bio-agri-mod-review-v1.md` §6.1/§14.2/§17/§18（spec 卡八项与强制口径）、`reports/early-bio.md` §3.6（浸出液接口 `gtnhbiotech.fluid.bioleachate`，已对齐）。

---

## 1. 落地范围与分期
- **Phase1 首版编码范围**（本 spec 覆盖）：框架接入 + 注册 + 3 台机器 —— 噬金属阵列 EV/IV、微藻光反应器 EV；生物替代材料为物品/流体，随配方类别注册。编译岗可先落地代表机（建议 `MetallophageArray` 一台）验证骨架，再复制范式到其余两台。**已落码范式（审查 §28 裁定后）**：类名 PascalCase 无 MTE 前缀、基类 `MTEBasicMachine` 单机、构造 `(int id,int tier)`、注册名 4 段 `gtnhbiotech.machine.<name>.<tier>`（getMachineId() 两段式逻辑 id 另立规则）；多方块 hatch 为完整机后续扩展、本轮不套。
- **阶段扩展（草案，不进首版编码）**：见 §9，编号仅预留、须编译岗登记台账后再动。
- 星门前置、稀土链接入原版分支、每玩家/可配置预算池均为**签字项**，本 spec 不写其配方与实现。

## 2. 包与文件清单（对齐 framework §2）
```
machines/mid/
  MetallophageArray.java        // 噬金属阵列（EV/IV 共用类，(int id,int tier) 构造）
  MicroalgaePhotobioreactor.java // 微藻固碳光反应器（EV）
recipes/mid/
  MidBioRecipeMaps.java         // 三个自建 RecipeMap 的注册与 fake recipe loader
  MetallophageRecipes.java      // 三组股配装载入
  MicroalgaeRecipes.java
registry/                       // 编译岗统一入口，本岗只登记不散落
  BioTechMTEIDs.java            // 29020/29021/29022 常量
api/（由编译岗发布）
  IBioMachine / IEnvState / IBudgetSink（本岗只实现，不新增接口）
```
> 本岗不改 `src/main/java` 现有模板文件；以上为**目标文件清单**，实际创建由编译岗按官方 README 步骤 4 替换包名后进行。

## 3. 注册台账接入（framework §3 / §3.1）
| 对象 | 权威值 | 落位 |
|---|---|---|
| MTE ID | `METALLOPHAGE_EV=29020`、`METALLOPHAGE_IV=29021`、`MICROALGAE_EV=29022` | `registry/BioTechMTEIDs`，启动期 dev 断言重复 ID 抛错 |
| 机器注册名 | 构造器注册名 **4 段** `gtnhbiotech.machine.metallophage.<tier>` / `gtnhbiotech.machine.microalgae.<tier>`（tier 用 hv/iv 符号）；**getMachineId() 为两段式逻辑 id** `gtnhbiotech.machine.metallophage` / `.microalgae`（非注册名、不受 ASSERT-NAME-03 约束） | 经 `IBioMachineFactory.register(id,tier,Supplier)` 走台账；勿照抄落码 5 段 `.tier.<n>`（审查 §28 判为待修缺陷） |
| 配方类别 | 字段 `metallophageRecipes` / `photobioreactorRecipes` / `bioreSubstitutionRecipes` | `BioTechRecipeMaps` 静态字段，唯一 key。**权威 key 字面串按已落码约定 `gtnhbiotech.recipes.<name>`**（小写+下划线，对齐 `gtnhbiotech.recipes.seedcracking`/`.compost`）：`gtnhbiotech.recipes.metallophage` / `.photobioreactor` / `.bioressubstitution`；不向 GT5U/BW/TST/GTNL map 注入（ASSERT-NAME-04） |
| 流体 | `gtnhbiotech.fluid.bioleachate`（输入，早期岗供）、`gtnhbiotech.fluid.biopgmconcentrate.pdpt/.rhru/.iros`（输出）、`gtnhbiotech.fluid.biore.concentrate` | 按 §3.2 `gtnhbiotech.fluid.<name>`，禁 `item.` 前缀、禁省略 `fluid.` |
| 物品 | `gtnhbiotech.item.straincarrier.<group>`、`gtnhbiotech.item.biocatalyst.pgmanalog`、`gtnhbiotech.item.algaestrain`、`gtnhbiotech.item.algaebiomass`/`algaeoil`/`culturemedium` | `gtnhbiotech.item.<name>` |

## 4. 接口映射（framework §4 最小方法集）
| 机器 | 实现接口 | 方法语义（实现意图） |
|---|---|---|
| 噬金属阵列 EV/IV | `IBioMachine`, `IEnvState` | `getMachineId()` 返回注册名；`getMachineTier()` 返回 EV/IV（注意勿用旧方法名 `getTier`；已落地 IBioMachine 签名以 getMachineTier 为准）；`getRecipeMap()` 返回 `metallophageRecipes`；`getTickPeriod()=20`；`getActivity()/getContamination()/decay()` 见 §6 |
| 微藻反应器 EV | `IBioMachine`, `IEnvState` | `getRecipeMap()` 返回 `photobioreactorRecipes`；`getTickPeriod()=20`；`IEnvState` 附带热惯性状态（见 §7） |
| 生物替代材料 | 无（物品/流体） | 经 `bioreSubstitutionRecipes` 注册；`IBudgetSink` 本版不挂（k=1） |
> 本岗三机均 k=1，不实现 `IBudgetSink.tryConsume`；若未来引入 k>1，须按 spec-budget-and-tick 走 `catalystLedger` 网络级判定后补挂，不自行决定。

## 5. 噬金属阵列 — 实现级设计（MetallophageArray）
### 5.1 类骨架与 I/O 配置（已落码单机范式，编译岗实现）
```
class MetallophageArray extends MTEBasicMachine implements IBioMachine, IEnvState {
  // 已落码范式（审查 §28）：单机，构造 (int id, int tier)，注册名 4 段 gtnhbiotech.machine.metallophage.<tier>
  MetallophageArray(int id, int tier) {
    super(id, "gtnhbiotech.machine.metallophage.<tier>", ...); // 落码暂 .tier.<n>，编译岗下轮改 4 段 <tier>
  }
  getMachineId() -> "gtnhbiotech.machine.metallophage"  // 两段式逻辑 id，非注册名
  // I/O：能量口、输入 bus（菌株载体）、输入 hatch（bioleachate + 中和剂/冷却水）、输出 bus/hatch（三组股浓缩液按 group 切换）
  // 多方块 hatch 与多层结构为完整机后续扩展，本轮按 MTEBasicMachine 单机落码
}
```
### 5.2 配方与唯一 key
- 三组股各一条配方，输出 `gtnhbiotech.fluid.biopgmconcentrate.pdpt/.rhru/.iros`，身份由**新输出流体 + 独立类别 key**唯一确定；不复用原版 map key。
- 输入项（草案，**待测**）：`gtnhbiotech.fluid.bioleachate` × q₁、菌株载体 × n₁、中和剂/冷却水 × q₂；输出浓缩液 × q₃ + 废渣（可低阶再生菌株载体，禁止向上 bootstrap）。
- 后段接入原版 Platline 产 Pd/Pt 等：仅作方案，**未签字不进 Phase1**（`mid-metallurgy.md` §8 冲突对照表）。
- **产出须符合本机设计（对齐审查 §29 观察①）**：噬金属阵列产出必须是三组股 `biopgmconcentrate.pdpt/.rhru/.iros`，**不得**退化成通用 `bioProtein`（当前落码的通用产出视为实现偏差，需修）；微藻反应器产 `algaebiomass`/`algaeoil`/`culturemedium`/`straincarrier`。各机 `produceOutput()` 须按自身 spec 产出，不能所有机器共用同一通用产出。
- **输入读取与扣料·物料守恒（对齐审查 §29 观察②，硬规则 A）**：`checkRecipe()` 须从输入总线/hatch 读取并**真实扣减**配方输入（`bioleachate` × q₁、菌株载体 × n₁、微藻侧的 CO₂/氨气/藻种等），产出由配方 + 内部状态共同决定，**禁止**产出仅由内部状态决定而不消耗输入——否则等于新产物无中生有、可无限刷，撞硬规则 A。若 Phase1 代表机定位为「状态演示、不接物料」，须在 spec 显式标注且**不得宣称可产出**（避免 TC-P1-02 假通过）；正式产出机必须接物料守恒。

### 5.3 逐 tick 逻辑（伪代码，体现分频与决策）
```
onPostTick(base, aTick):
  if (!isServerSide(base)) return super.onPostTick(base, aTick)
  if (aTick % 100 == 0) { updateUI(); multiGroupSearch(); }       // 0.2 Hz
  if (aTick % 20 == 0) {                                          // 1 Hz 重活
    switch (state):
      RUNNING:
        decay();                                    // 仅 RUNNING 态推进（§6.1 契约1）
        if (bioContamination >= CONTAM_LIMIT) {
          state = FAULT_CONTAMINATION; markDirty();  // 可读故障态（§6.1 契约2）
          return BioTechCheckResult.CONTAMINATION_HALT; // 可断言拒绝，不静默吞料
        }
        if (checkRecipe(metallophageRecipes)) { startProcess(); }
      FAULT_CONTAMINATION:
        if (purgeRequested()) { doPurge(); state = IDLE; markDirty(); } // 显式双刃恢复（§6.1 契约3）
      PURGE:
        doPurge(); state = IDLE; markDirty();
  }
  return super.onPostTick(base, aTick)   // 保留结构检查，不抢占
```
- `checkRecipe` 返回可断言的 `BioTechCheckResult`（拒绝原因如「菌株不匹配」「闸门拒绝」「CONTAMINATION_HALT」），不静默吞料、不用 `stopWithReason`（TC-GATE-REJECT）。
- **本伪码以 §6.1 契约为准**（审查 §24·补2）：`decay()` 仅 `state==RUNNING` 推进（非 mActive），污染越界返回可断言 `CONTAMINATION_HALT`，purge 为显式入口、成功后回 IDLE。状态字段为 `state`（非 mActive）。
- 分频初值 `bioPhase=0`；断电/重启不重置预算（本版无预算）；超频不使单位时间周期数翻倍（测试 TC-GATE-OVERCLOCK）。

### 5.4 反换皮三决策 → 编码钩子
| 决策 | 代码落点 |
|---|---|
| ①菌株分组选择 | 配方 key 按 `<group>` 分支；切股时清舱（invalidate 当前 recipe 并清空 partial progress） |
| ②活性/杂菌平衡 | `IEnvState.decay()`：活性高→产出速度系数↑但杂菌累积↑；超阈值停机失败态可读；purge 消耗清洁培养基降杂菌同时降活性（双刃） |
| ③废酸去向权衡 | 配方副产流体两条分支：中和排放（快、无回用）vs 再生回用（省酸、降菌株活性），由配方 key 区分 |

## 6. 状态存储与数值槽（持久化，spec-budget §2/§4）
- TE NBT 自有键（先 `super.saveNBTData` 再追加）：`bioActivity`、`bioContamination`、`bioPhase`、`bioCatalystLife`；**仅状态变更写 + `markDirty()`**，不每 tick 写（TC-NBT-WRITE / S3）。
- 活性/杂菌更新：`decay()` 1 Hz；参数（活性增速、杂菌增速、purge 效率、污染阈值）**待测**，交数值挂 spec 卡、测试实测；编译岗只留参数槽，不填值。
- 状态机：`IDLE → CHECKING → RUNNING → (YIELD | FAULT_CONTAMINATION | FAULT_ACID) → IDLE`，失败态在机器 UI 可读原因。

- 活性/杂菌更新：`decay()` 1 Hz；参数（活性增速、杂菌增速、purge 效率、污染阈值）**待测**，交数值挂 spec 卡、测试实测；编译岗只留参数槽，不填值。
- 状态机：`IDLE → CHECKING → RUNNING → (YIELD | FAULT_CONTAMINATION | FAULT_ACID) → IDLE`，失败态在机器 UI 可读原因。

### 6.1 污染停机与 purge 恢复（对齐审查 §24 发现②，落码必做）
> 审查 §24② 指出：已落地代码 `decay()` 每 20 tick 无条件 `activity--/contamination++`，无 purge 入口，机器必然走到活性 0/污染 100 且无法恢复——使 R4「可读污染停机失败态 + purge 重启」与反换皮「双刃」决策落不了地。我方机器落码时**必须**按下述契约实现，不得照抄无条件衰减：

1. **decay 仅在 RUNNING 态推进**：`onPostTick` 的 1 Hz 重活里，`decay()` 只在 `state==RUNNING` 时更新活性/杂菌；IDLE / FAULT / PURGE 态不衰减，避免闲置或故障时无谓累积到死锁。
2. **FAULT_CONTAMINATION 为可读停机态**：`contamination >= CONTAM_LIMIT` 时转 `FAULT_CONTAMINATION` 停机，`checkRecipe` 在故障态返回明确可断言的 `BioTechCheckResult`（如 `CONTAMINATION_HALT`），在机器 UI 写明原因与恢复方法，不静默吞料、不硬崩。
3. **purge 为显式恢复入口（双刃）**：提供独立 purge 操作/配方（消耗清洁培养基/冷却水），效果为**降杂菌同时降活性**——这是 R4 要求的真实权衡（净化快但损失速度增益）。purge 成功后 `FAULT_CONTAMINATION → IDLE`，可重新开机；参数（purge 效率、活性损失量、培养基消耗）**待测**。
4. **活性下限不锁死**：活性可因 purge/长期低活性降到 0，但 0 只意味着速度增益归零（不产出崩溃），仍可通过正常配方/供给层逐步恢复；不得出现「活性 0 且无法恢复」的不可逆死锁。
5. **测试联动**：TC-DEPTH-01-B / 29070 双刃验收在「污染停机 + 明确拒绝原因 + purge 恢复」三者齐备前不得判通过（审查 §24②、测试岗手册 §13）。
## 7. 微藻反应器 — 实现级设计（MicroalgaePhotobioreactor）
- 类骨架同 §5.1，`getRecipeMap()=photobioreactorRecipes`，`getTickPeriod()=20`。
- I/O（MTEBasicMachine 单机，已落码范式）：能量口、输入 hatch（CO₂/氨气/废酸，来自噬金属阵列与酶解线；营养液）、输入 bus（藻种，批次消耗）、输出 bus（生物基物品）；多方块 hatch 为后续扩展。
- 逐 tick：`aTick%20==0` 读配方、光照周期推进、热惯性 `decay()`；`aTick%100==0` UI/多池协调；临界温度触发停机失败态（可读），余热→蒸汽回供本机 EU（**方案，待测**）。
- 反换皮三决策编码钩子：光周期/光强（配方 key 与速度系数）、藻种选择（不同藻→不同产物 key）、温控/余热回供权衡。
- **硬条件断言（反换皮 TC-DEPTH-01-A，须落码，对齐审查 §31 第十一轮更正）**：「断 CO₂/氨气即无法产 biomass」不是注释或意图，必须落实到代码——`checkRecipe()` 须读取 CO₂/氨气**流体口**（`gtnhbiotech.fluid.gas.co2bio` / `gtnhbiotech.fluid.gas.ammonia` 或本机约定的权威流体键）并置 `bioGasFed` 门控；**无气则 `DID_NOT_FIND_RECIPE`、产量归零**，不得「塞任意 ItemStack 即可产」。仅读通用 ItemStack 输入而无气体流体依赖，视为该断言在代码层不成立、打回重设。
- **专属产出（对齐审查 §30 观察①）**：`produceOutput()` 须产 `gtnhbiotech.item.biomass.refined`，**不得**退化成通用 `bioProtein × activity/50`；CO₂/氨气供给与光照周期须真实进入产出计算（策略差可测）。
- 外购 CO₂ 直通高产分支在配方层禁用；断气/外购替代明显更贵或不可行，否则退化为热回收换皮。

## 8. 生物替代材料 — 实现级设计
- `bioreSubstitutionRecipes` 独立类别；`biocatalyst.pgmanalog` 催化倍率 κ_bio < κ_orig（**待测**，数值族见 balance v2），只在我方机器催化槽消费；**禁止**注册进原版 PGM 消耗配方（硬规则 A）。
- **空注册设计意图（回应审查 §26 非阻塞观察）**：`bioressubstitutionRecipes` 在 Phase1「已注册、无机器类消费」属**预期**——生物替代材料在首版由噬金属阵列催化剂槽**直接消费**，不经这条 map；该 map 是为阶段扩展草案机预留：§9.1 催化剂再生舱（29023）产 pgmanalog、§9.2 稀土吸附柱（29024，签字项）消费 `biore.concentrate`，二者均不进首版。因此首版空注册等同 framework §4「预留接口」，不是缺口、不需补空跑机器；待草案机进编码范围再由其实例消费此 map。
- `biore.concentrate` 为新分支原料，接入既有稀土链须单独评审＋签字，首版不写该后段配方。

## 9. 阶段扩展三机 — 编码可用粒度（自循环第二轮，草案）

> 状态（自循环复工轮）：§9.1 催化剂再生舱（29023）与 §9.3 微藻 IV（29025）已推进到 **code-ready 实现级粒度**，非签字项，编译岗可依此落码；§9.2 稀土吸附柱（29024）为**签字项**，只保留设备本体设计，后段接入原版稀土链的配方不写、不挂断言、不进 Phase1。三机编号已由编译岗登记 `BioTechMTEIDs` 权威台账（29023/29024/29025）；本轮只把设计推进到可落码粒度，**不写业务代码、不本机编译**。所有数值标「待测」，实机判定以主人按手册回填为准。

### 9.1 生物催化剂再生舱（CatalystReclaimer，权威 ID 29023）— code-ready

> 状态：已推进到编码可用粒度（自循环复工轮）；非签字项，编译岗可依此落码。数值为方案目标/待测，最终按主人实机回填。

- **定位**：把噬金属阵列/酶解线产出的废菌株载体与低阶酶，在同一催化阶内再生为 `gtnhbiotech.item.biocatalyst.pgmanalog`；**禁止向上 bootstrap**（审查 R4 / 调研 §4 增产剂负面参照）。pgmanalog 只在本 Mod 自建闭环消费，不注入原版 PGM 消耗配方（硬规则 A）。
- **类骨架**：`CatalystReclaimer extends MTEBasicMachine implements IBioMachine, IEnvState`；构造 `(int id, int tier)`（id 取 `BioTechMTEIDs.MID_CATALYST_RECLAIMER_EV=29023`，tier 4=EV）；注册名 4 段 `gtnhbiotech.machine.catalystreclaimer.<tier>`；`getMachineId()` 返回两段 `gtnhbiotech.machine.catalystreclaimer`；`getMachineTier()` 返回 `mTier`；`getRecipeMap()` 返回新增 `BioTechRecipeMaps.catalystReclaimRecipes`；`getTickPeriod()=20`。范式逐条对齐已落码 `MetallophageArray`（审查 §28 四段注册名，不抄 5 段 `...tier.<n>` 缺陷）。若未来需 IV 档，另申请号，不自行借用 29024/29025。
- **新增注册项（编译岗落地清单）**：
  - `BioTechMTEIDs.MID_CATALYST_RECLAIMER_EV = 29023`（落 mid 子段，与 29024/29025 不撞）；
  - `BioTechRecipeMaps.catalystReclaimRecipes = RecipeMapBuilder.of("gtnhbiotech.recipes.catalystreclaim").maxIO(2,1,1,0).build()`（key 全小写、唯一，不撞 BW/TST/GTNL）；
  - `BioTechItems.biocatalystPgmanalog = new Item().setUnlocalizedName("gtnhbiotech.item.biocatalyst.pgmanalog")` 并 `GameRegistry.registerItem`；输入侧废载体/低阶酶复用已注册 `bioConcentrate`/`bioProtein`，或新增 `straincarrier.*`（新增须 `gtnhbiotech.item.` 前缀 + ASSERT-OD-01/02）。
  - `BioTechRecipeMaps.init()` 末尾加一条 `GTValues.RA.stdBuilder().itemInputs(废菌株载体, 低阶酶).itemOutputs(new ItemStack(BioTechItems.biocatalystPgmanalog)).duration(100).eut(32).addTo(catalystReclaimRecipes)`——条目输入=废载体+低阶酶，与 `checkRecipe` 自读 carrier+enzyme 双输入真扣料路径一致（消除审查 §31 孤儿配方软瑕疵、ASSERT-RECIPE-03 映射一致；编译岗 `c115b10` 已按此落码）；数量可待测，条目不可省（§10 step 5）。
- **I/O**：能量输入 hatch(tier)；输入 bus（废菌株载体 + 低阶酶 + 稀缺生物质，三选二必含载体）；输出 bus（pgmanalog）；维护 hatch。AE2 双输入总线，不访问 tile 内部。
- **配方/产出契约（可断言）**：每次再生净消耗低阶酶 `c>0` 与稀缺生物质；输出催化价值 `V_out = balance.map.catalystValueRatio · V_in`，`ρ<1` 严格降级；寿命 `bioCatalystLife` 逐次递减，耗尽进 `FAULT_LIFE` 不静默继续。**§21 终裁绑定**：pgmanalog 属铸造物，`S=0`（无供给层发放），必须 `Σminted ≤ Σconsumed`——每 mint 1 单位 pgmanalog 至少消耗 1 单位可折算催化价值的载体/酶输入，`ρ<1` 与净消耗同时保证不等式；在 `checkRecipe` 中按输入数断言，不足返回 `DID_NOT_FIND_RECIPE`，不抛异常。
- **状态机**：`IDLE→CHECKING→RUNNING→YIELD|FAULT_LIFE→IDLE`；`FAULT_LIFE` 为可读失败态，`checkRecipe` 门控 `state==RUNNING && !isFailed() && checkContamination().isSuccess()`，FAULT/污染停机时零产出（对齐 §6.1）。
- **逐 tick 伪代码**（`getTickPeriod()=20`，`TickPhase.phase20(dim,x,y,z)` 错峰）：
  ```
  onPostTick(base, tick):
    super; if base==null || !server: return
    if tick%20 == phase20:
      if purgeMode>0 && purgeMode!=lastPurgeMode: purge((byte)purgeMode); lastPurgeMode=purgeMode
      decay()                       // 仅 RUNNING 衰减，FAULT/停机不衰减（§6.1）
      markDirty()
  checkRecipe(skipOC):
    if state!=RUNNING || isFailed(): return DID_NOT_FIND_RECIPE
    if !checkContamination().isSuccess(): return DID_NOT_FIND_RECIPE
    input = getStackInSlot(getInputSlot())
    if input==null || input.stackSize<=0: return DID_NOT_FIND_RECIPE
    if bioCatalystLife<=0: state=FAULT_LIFE; return DID_NOT_FIND_RECIPE
    out = produceOutput()           // ρ<1 + 净消耗绑定；不足返回空
    if out empty: return DID_NOT_FIND_RECIPE
    decrStackSize(getInputSlot(), 1) // 真消耗输入（硬规则 A）
    bioCatalystLife--                // 寿命天花板递减
    arraycopy(out → mOutputItems); mEUt=32; mMaxProgresstime=100
    return FOUND_AND_SUCCESSFULLY_USED_RECIPE
  ```
- **NBT**：`bioCatalystLife` / `bioActivity` / `bioContamination` / `bioState`，仅变更写 + `markDirty()`（范式同 `MetallophageArray`）。
- **purge**：`purge(byte)` 复用全局 `balance.env.purgeMode`（1 轻 / 2 深），深 purge 重置污染与活性、轻 purge 双刃 ΔA/ΔC（§6.1）；`lastPurgeMode` 变更沿触发一次。
- **反换皮决策 → 编码钩子**：①再生层级选择（同阶 vs 降阶：`ρ` 与寿命权衡，写入 config 槽 `catalystValueRatio`）；②废载体纯度取舍（高纯度再生快但稀缺：输入 bus 分股）；③purge 时机（清杂菌同时损活性：`purge(byte)`）。换化工名词不成立。
- **config 键（权威，不另造）**：`balance.map.catalystValueRatio`（ρ<1，催化价值降级）、`balance.map.enzymeMaxTier`（酶阶 ≤ 机器 tier，禁向上 bootstrap）、`balance.env.*`（活性/杂菌/purge，同 §10.5.2）。默认值取方案目标、全待测；实测由数值岗/测试岗回填。
- **dev-only ASSERT**：ASSERT-NAME-01/03（注册名含 tier、ID 落 29020–29039 不撞段）、ASSERT-RECIPE-01/02（唯一 key、不注入原版 map）、ASSERT-OD-01/02（新物品前缀唯一）、ASSERT-NAME-01（物品 `gtnhbiotech.item.` 前缀）。
- **硬规则自检**：k=1 不挂 `IBudgetSink`（本版无 k>1）；新产物 `gtnhbiotech.item.` 前缀；不注入原版 PGM 配方（硬规则 A）；`Σminted ≤ Σconsumed`（§21）；寿命耗尽可读失败态；反换皮三决策齐；数值全待测。
### 9.2 稀土吸附柱（RareEarthAdsorber，占位 29024 — 签字项，仅设备本体）
- **定位**：处理 `gtnhbiotech.fluid.biore.concentrate`（生物吸附稀土浓缩液）的新分支设备本体。**后段接入原版 Monazite/稀土链属签字项，本轮不写其配方**。
- **类骨架**：`RareEarthAdsorber extends MTEBasicMachine implements IBioMachine, IEnvState`（构造 `(int id,int tier)`、注册名 4 段，范式对齐审查 §28）；`getRecipeMap()=rareearthAdsorbRecipes`（独立类别 + 唯一 key）；`getTickPeriod()=20`。
- **hatch**：能量输入、输入 hatch（`gtnhbiotech.fluid.biore.concentrate` + 洗脱液）、输出 bus（生物基稀土载体新物品，**不直接出 Nd/Ce/Lu 金属本体**）、维护 hatch。
- **配方契约**：输出限**生物基载体/化合物**（新物品 `gtnhbiotech.item.` 前缀），同 tier 严格劣于原版 Monazite 硝酸浸出路线（EU/耗时对比待测）；接入既有稀土配方池须单独评审 + 签字，签字前该输出不得作为原版稀土的廉价来源。
- **状态机/tick**：同 §9.1 骨架；`aTick%20==0` 吸附/洗脱循环 + 活性衰减；NBT `bioActivity`/`bioContamination`。
- **反换皮决策**：①洗脱液选择（选择性 vs 腐蚀/寿命）；②吸附柱再生 vs 更换（成本权衡）；③pH/菌株选择性分股。
- **边界**：本轮**不写**任何接入原版稀土链的后段配方；签字前该设备只作独立新分支研究，不进 Phase1、不进编码。

### 9.3 微藻固碳光反应器 IV（MicroalgaePhotobioreactor IV，权威 ID 29025）— code-ready

> 状态：已推进到编码可用粒度；非签字项。复用已落码 `MicroalgaePhotobioreactor` 类，仅新增 tier 实例与按比例缩放参数。数值全待测。

- **类骨架**：直接复用 `MicroalgaePhotobioreactor extends MTEBasicMachine implements IBioMachine, IEnvState`；构造 `(int id, int tier)`，ID `BioTechMTEIDs.MID_MICROALGAE_IV=29025`，tier=5（IV 档，EV 为 4）；注册名 4 段 `gtnhbiotech.machine.microalgae.5`；`getMachineId()` 仍返回 `gtnhbiotech.machine.microalgae`；`getRecipeMap()=photobioreactorRecipes`；`getTickPeriod()=100`（0.2 Hz 重活）。`newMetaEntity` 沿用同 class 的复制构造，**无需新 class 文件**。
- **新增注册项**：`BioTechMTEIDs.MID_MICROALGAE_IV=29025`；`BioTechItems.microalgaeIv = new MicroalgaePhotobioreactor(MID_MICROALGAE_IV, 5).getStackForm(1L)`；产出沿用 `BioTechItems.biomassRefined`（`gtnhbiotech.item.biomass.refined`），不新增通用 `bioProtein`（反换皮，§7/commit 656cb52）；配方条目沿用 `photobioreactorRecipes` 已有 `addTo`，无需新增类别。
- **硬条件断言（TC-DEPTH-01-A，IV 档同样成立，否则打回）**：`checkRecipe` 必须读 CO₂/氨气流体输入（`getFillableStack()`）并置 `bioGasFed`；断气/外购替代 ⇒ `DID_NOT_FIND_RECIPE`、产出零；禁止仅靠内部活性状态产出。IV 档不得因 tier 放大而放宽此门控。
- **差异（随 tier 缩放，待测）**：并行槽位随 tier 放大，吞吐 ≤ 同 tier 原版 2×（待测 TPS）；热惯性参数 `balance.thermal.*` 与光周期按 tier 缩放；余热→蒸汽回供 η=`balance.thermal.recycleEta`≤1。沿用 EV 的 `checkRecipe`/`decay`/`purge`/NBT 逻辑，不另写一套。
- **门控/状态机**：同 EV（§7 + §6.1），`state==RUNNING && !isFailed() && checkContamination().isSuccess()` 才产出；FAULT/污染停机零产出。
- **config 键（权威）**：`balance.thermal.*`（heatIn/heatLoss/heatCap/Topt/Tsigma/Tcrit/recycleEta）、`balance.env.*`（活性/杂菌/purge）沿用，不另造；IV 缩放系数若需新键，标「待测留槽」交数值岗，不自行命名。
- **dev-only ASSERT**：ASSERT-NAME-01/03、ASSERT-ID-01/02/03/04（ID 29025 落 mid 子段、与 29023/29024 不撞）、ASSERT-RECIPE-01/02、TC-DEPTH-01-A 断气打回。
- **硬规则自检**：k=1 不挂 `IBudgetSink`；专属产出 `biomass.refined`；断气打回断言；反换皮三决策（光周期/藻种/温控）沿用 EV；数值全待测。
## 10. 给编译岗的落地顺序
1. 先建 `BioTechMTEIDs` 三常量、`BioTechRecipeMaps` 三类别 + 唯一 key、fake recipe loader；
2. 落地 `MetallophageArray` 一台（单机骨架+I/O+分频+状态机+一组股配方），跑通 TC-P1-01/P1-02 骨架项；
3. 复制到 IV 与微藻反应器，补 `IEnvState` 热惯性与光周期；
4. 物品/流体注册与替代材料配方最后接；全程远程 CI 构建、产物与版本号留痕。
5. **产出接线与配方注册为 Phase1 必做项（对齐审查 §29 系统性 blocking）**：上表 q₁/q₂/q₃、n₁ 等数量值可标「待测」，但「把实际配方条目注册进自建 RecipeMap（`BioTechRecipeMaps`）」与「覆写 `checkRecipe()` 或在 `onPostTick` 1Hz 相位调 compute 经输出总线产出（以 `state==RUNNING && !isFailed() && checkContamination()` 门控，FAULT 不产出）」**不可因数值待测而省略**——类别/方法存在不等于已接线，空 map 与孤儿 compute 方法属此轮全仓统一的产出缺口，编译岗须按此补齐三机产出路径。

## 10.5 dev-only 断言映射与配置键落位（自循环第三轮，供编译岗挂守卫）

> 对齐 `reports/compat-questbook.md` §9 的 ASSERT-* 谓词与 `reports/balance-impl.md` §2.2 Config 命名 `balance.<域>.<字段>`。断言插在 framework §3.4 各阶段末尾；通过≠实机可跑，最终靠主人实测。

### 10.5.1 逐机 dev-only ASSERT 映射
| 本岗机器/类别 | 挂接断言（全部应过） | 本岗具体核对点 |
|---|---|---|
| metallophage.ev/iv（29020/29021）、microalgae.ev（29022） | ASSERT-NAME-01/03、ASSERT-ID-01/02/03/04 | 机器 id `gtnhbiotech.machine.<name>.<tier>` 含 tier；ID 落 mid 子段 29020–29039、不撞 early、不借机动段；重复即抛 |
| 三配方类别 metallophageRecipes / photobioreactorRecipes / bioreSubstitutionRecipes + §9 三类别 | ASSERT-NAME-04/05、ASSERT-RECIPE-01/02 | 类别 key 在 BioTechRecipeMaps 唯一、不与 BW/TST/GTNL 撞；只进自建类别、不注入原版 map；同 key 重复即抛 |
| 流体 biopgmconcentrate.pdpt/.rhru/.iros、biore.concentrate、bioleachate(输入) | ASSERT-NAME-02 | 严格匹配 `^gtnhbiotech\.fluid\.[a-z0-9_]+$`；禁 `item.` 前缀、禁省略 `fluid.` 段 |
| 物品 straincarrier.*/biocatalyst.pgmanalog/algae* | ASSERT-NAME-01、ASSERT-OD-01/02 | `gtnhbiotech.item.*` 前缀；不向已有 OreDict 条目追加、新 key 唯一、无材料名撞车 |
| 新产物挂任务/NEI | ASSERT-QUEST-01、ASSERT-NEI-01/02 | 中间物按配置隐藏、新任务挂母种前置、不抢触发旧任务；静态枚举+人工复核，不替代 TC-REG |
| §9 扩展机：催化剂再生舱 29023 / 微藻 IV 29025 | 全部上述 + TC-DEPTH-01-A（29025 断气打回） | 已 code-ready，可挂断言；ID 落 mid 子段、与 29024 不撞 |
| §9.2 稀土吸附柱 29024（签字项） | 仅设备本体 NAME/ID 断言 | 后段配方/稀土链接入断言一律不挂；签字前不进 Phase1、不编码 |

### 10.5.2 配置键落位（编译岗落 Config.java CATEGORY_BALANCE）
> 键名沿用 balance §2.2 `balance.<域>.<字段>`；默认值取本岗方案目标（不是实测），实测由测试岗回填。本岗机器所需字段在 balance-impl §4「中期 3 类」表中已给名，这里给挂接语义与来源：

| 配置键（建议） | 域 | 挂接机器 | 用途 | 来源/等级 |
|---|---|---|---|---|
| `balance.env.activityGain` / `balance.env.activityDecay` / `balance.env.contamGain` / `balance.env.purgeEff` / `balance.env.qualityContamK` | env | 噬金属阵列 / 微藻 IV | 活性↑速度、杂菌↑品质↓、purge 效率 | balance §4.1 权威键；全待测 |
| `balance.env.contamLimit` / `balance.env.activityFloor` / `balance.env.purgeActivityDrop` / `balance.env.purgeContamDrop` | env | 噬金属阵列 / 微藻 IV | 污染停机阈值、活性下限(非死锁)、purge 双刃 ΔA/ΔC | balance §4.1.1 权威键；全待测（对齐 §6.1 契约） |
| `balance.thermal.heatIn` / `balance.thermal.heatLoss` / `balance.thermal.heatCap` / `balance.thermal.Topt` / `balance.thermal.Tsigma` / `balance.thermal.Tcrit` / `balance.thermal.recycleEta` | thermal | 微藻 EV/IV | 热惯性、超温停机、余热真回供(η≤1) | balance §4.2 权威键；全待测 |
| `balance.map.rhoGain` / `balance.map.rhoGrowth` / `balance.map.rhoResistance`（ρ≤`balance.map.rhoMax`=0.30） | map | 生物替代材料（三维→催化价值） | κ_bio 三维窄幅加成，加法不连乘、综合≤1.30× | balance §4.3 权威键 + 审查 §17；全待测 |
| `balance.map.catalystValueRatio`(ρ) / `balance.map.enzymeMaxTier` | map | 催化剂再生舱(§9.1)、替代材料 | V_out=ρ·V_in、ρ<1、酶阶≤机器 tier、禁向上 bootstrap | balance §4.4 权威键；全待测 |

> **权威键纪律**：以上键名一律取 balance-impl §2.2/§4 权威值，编译岗按此落码、不另造；专有参数无键名者标「待测留槽」待数值岗补，不自行命名（对齐机制岗 §10.10 / 早期岗 §16）。
> 硬规则 A/B 常量（10% 红线、软上限 28、保底窗口 [24,28]、V(v)=8·4^v、分频 20/100）属 balance §3 全局表，本岗不重复定义、只引用。稀土吸附柱(29024)后段配方为签字项，不写配置键。

## 10.6 k=1 净零催化剂：审查 §21 终裁已下（本岗对账，无需豁免）

> **裁定（审查 §21，报告 §21，commit 0122641）**：硬规则 B 改为**非严格不等式 + 供给上限**——每类催化剂全服累计 `Σminted ≤ Σconsumed + S`（S 为供给层唯一/硬门控来源发放总量、世界级有上限）；净零闭环（minted==consumed、S=0）**通过**，净正来源（minted>consumed+S）**拒绝**；严格式 `Σconsumed > Σminted` 降为审计告警、不作拒绝闸门；`externallySeeded` 不再需要；拒绝须返回可断言 `CheckRecipeResult`（不用 require 抛异常）。
>
> 本岗作为 k=1 机器 owner 对账：我方 Phase1 三机 k=1、载体/藻种一次性净消耗、不进 catalystLedger、无催化剂铸造，本就落在「通过」侧，**无需豁免、不改 k=1 口径**；草案 §9.1 再生舱若有催化剂铸造，须满足 `Σminted ≤ Σconsumed + S` 且 pgmanalog 只来自供给层。以下为当时提交的设计事实，保留作裁定依据；结论以本段裁定为准。

1. **Phase1 三机（噬金属 EV/IV、微藻 EV）根本不进 catalystLedger**：k=1、不挂 `IBudgetSink`、不铸造/不回收任何账本催化剂。它们每批**净消耗实物配方输入**（菌株载体 `straincarrier.*`、藻种 `algaestrain` 均为批次消耗且不可复用），产出为全新中间体/生物基物品。因此 `sum_consumed > sum_minted` 对其**根本不适用**——既无 minted 也无净零催化闭环，不存在被 §20 规则误伤或绕过的问题。
2. **与 k>1 永动机的区分点在于「账本催化剂是否净增」**：k>1 若催化剂可复用（c=0）才是永动机，须靠 `catalystLedger Σminted/Σconsumed` 网络级拦截；k=1 机器的载体/藻种是**一次性配方耗材**（随配方被消耗、不返还、不可复用），无「可复用催化剂」这一对象，故无永动机风险面。建议标尺区分口径落在「是否铸造并净增账本催化剂」，而非「k 是否等于 1」——这样 k=1 耗材机与 k>1 复用机语义清晰、可判定。
3. **唯一账本相关对象在草案 §9.1**：催化剂再生舱会把废载体/低阶酶再生为 `biocatalyst.pgmanalog`（铸造新催化剂）。本岗已限定「净消耗低阶酶+稀缺生物质、`κ_bio<κ_orig`、再生寿命天花板逐次递减」，即**产出催化价值严格低于投入**，且 pgmanalog 只在我方机器催化槽消费、禁入原版 PGM 配方。若审查裁定「有意禁止任何净零催化闭环」，本岗可在此基础上把再生改为**严格净消耗**（每次再生额外销毁一份不可再生的稀缺生物质、`sum_consumed > sum_minted` 对 pgmanalog 成立），无需改 Phase1 三机。
4. **结论边界（已闭环）**：审查 §21 已终裁，本岗 Phase1 三机落在通过侧、无需放宽；草案再生舱按 §21 非严格不等式 + S 记账实现，编译岗按终裁落码。本段历史设计事实保留作依据，不再有未决口径。

## 11. 待实测/待测参数（交数值岗与测试岗）
1. 三机 EU/t、吞吐、并行度、配方 q₁/q₂/q₃、催化寿命（草案值见 §5.2，全标待测）。
2. 活性/杂菌/光周期/热惯性参数与污染阈值；不同策略产出/能耗差 ≥10% 的实测。
3. G/GI 相对原版最优解的实测；κ_bio/κ_orig 比值（数值族 κ_bio<κ_orig，具体待测）。
4. 稀土新分支接入原版链的评审结论（签字项）。

## 12. 本轮未做
- 未写业务代码、未本机编译、未 PR、未改分支、未装依赖；星门前置与所有签字项不碰；所有数值标待测。实现以本 spec 为意图说明，最终以编译岗落地代码与主人实机验证为准（jar 构建成功≠实机可跑）。

---

## 13. 产线理论补充轮 v3：29023 / 29025 产线接入与配置键·注册框架预留（2026-11-30）

> 来源：主管指派 Source Event `152842cd-2b17-4a5c-a2f2-f47fb1711e08`（产线理论补充阶段，机器到位前只理论/文档）。本轮**不写生产代码、不编译、不 push 生产代码、不发 PR、不装依赖**；签字边界按 spec-gap §3 一律不碰（29024 后段、29044–29046 接星门、QFT/Radox/Naquadah、保底变主路线、终局专属产物）；数值全为 **【待测占位】**。本节把 §9.1（29023）/§9.3（29025）的 code-ready 设计补齐「接入 EV–IV 答辩线全景」的接线方案与配置键/注册框架预留，产线端到端全景见 `mid-metallurgy.md` §10。
> 29024 稀土吸附柱：本轮**仅保留设备本体**（§9.2），后段接入原版 Monazite 稀土链属签字项，配方/断言/Phase1 一概不写。

### 13.1 29023 催化剂再生舱 — 产线接入接线

- **在闭环中的位置**（对应 `mid-metallurgy.md` §10.1/§10.2）：主题二「生物钯铂替代」的回收节点。上游＝噬金属阵列（29020/29021）与早期酶解线产出的废菌株载体 + 低阶酶；下游＝`biocatalyst.pgmanalog` 回供噬金属阵列催化剂槽与早期酶解线，构成「阵列耗催化剂 → 废载体 → 再生 → 回供」的 EV–IV 内部闭环，减少从原版 Platline 购 PGM 催化剂的人工步骤（`S`/`R`，G/GI 目标待测）。
- **接线点（理论，待机器到位落码）**：
  - 输入 bus：废菌株载体（`straincarrier.*`）+ 低阶酶（复用 `bioConcentrate`/`bioProtein` 或新增 `straincarrier.*`，新增须 `gtnhbiotech.item.` 前缀 + ASSERT-OD-01/02）；
  - 输出 bus：`gtnhbiotech.item.biocatalyst.pgmanalog`；
  - 配方类别：`BioTechRecipeMaps.catalystReclaimRecipes`（key `gtnhbiotech.recipes.catalystreclaim`，§9.1 已定）；
  - 与阵列连接不受「新机器直接产金属」红线约束：pgmanalog 是催化槽耗材、非 PGM 金属本体，不注入原版 PGM 消耗配方（硬规则 A）。
- **账本接线（§21 终裁口径）**：pgmanalog 属铸造物、`S=0`，须 `Σminted ≤ Σconsumed + S`；`ρ<1` 与净消耗双约束保证不等式；`checkRecipe` 按输入数断言，不足返回 `DID_NOT_FIND_RECIPE`（不用 require 抛异常）。本轮只给接线口径，不落码。
- **反换皮三决策接线**：再生层级（ρ 与寿命，写 config 槽 `catalystValueRatio`）、废载体纯度取舍（输入 bus 分股）、purge 时机（`purge(byte)` 双刃）——均为配置/状态钩子，非数值。

### 13.2 29025 微藻固碳光反应器 IV — 产线接入接线

- **在闭环中的位置**：主题三「微藻固碳」的 IV 档扩容节点，复用已落码 `MicroalgaePhotobioreactor` 类、新增 tier 实例（ID 29025、tier 5），**无需新 class 文件**（§9.3）。上游＝噬金属阵列废酸 + 早期酶解 CO₂/氨气副产 + 营养液 + 藻种；下游＝`biomass.refined`/`algaeoil`/`culturemedium`/`straincarrier`，其中培养基与菌株载体反哺主题一（菌株载体）与主题二（废载体再生源），余热→蒸汽回供本机 EU，构成「废气—微藻—培养基/菌株—阵列/再生」闭环。
- **接线点（理论）**：注册名 4 段 `gtnhbiotech.machine.microalgae.5`、`newMetaEntity` 复制构造沿用同 class；`getRecipeMap()=photobioreactorRecipes`、`getTickPeriod()=100`（0.2 Hz）；产出沿用 `biomass.refined`，不新增通用 `bioProtein`（反换皮，§7/commit 656cb52）。
- **硬门控接线（TC-DEPTH-01-A，IV 档不可放宽）**：`checkRecipe` 读 CO₂/氨气流体输入并置 `bioGasFed`，断气 ⇒ `DID_NOT_FIND_RECIPE`、产出零；外购 CO₂ 直通高产分支配方层禁用。本轮只给接线口径，落码由编译岗按 §9.3/§7 执行。
- **tier 缩放接线**：并行槽位、热惯性 `balance.thermal.*`、光周期随 tier 5 缩放（系数【待测】）；余热回供 η=`balance.thermal.recycleEta`≤1；门控/状态机沿用 EV 一套，不另写。

### 13.3 配置键与注册框架预留（本轮只预留，不落码）

> 键名一律取 `balance-impl.md` §2.2/§4 权威值，编译岗按此落码、不另造；默认值取方案目标【待测】，实测由数值岗/测试岗回填。下表为 29023/29025 接入全景所需的键位与预留说明。

| 配置键（权威） | 域 | 接入机器/接线点 | 用途 | 状态 |
|---|---|---|---|---|
| `balance.map.catalystValueRatio` (ρ<1) | map | 29023 再生产出 | V_out=ρ·V_in，催化价值严格降级，护 §21 账本不等式 | 键已定名，值【待测】 |
| `balance.map.enzymeMaxTier` | map | 29023 废载体/低阶酶输入 | 酶阶 ≤ 机器 tier，禁向上 bootstrap | 键已定名，值【待测】 |
| `balance.env.activityGain/activityDecay/contamGain/purgeEff/qualityContamK` | env | 29023、29025（活性/杂菌） | 活性↑速度、杂菌↑品质↓、purge 效率 | 键已定名，值【待测】 |
| `balance.env.contamLimit/activityFloor/purgeActivityDrop/purgeContamDrop` | env | 29023、29025（故障态/purge 双刃） | 污染停机阈值、活性下限（非死锁）、purge ΔA/ΔC | 键已定名，值【待测】 |
| `balance.thermal.heatIn/heatLoss/heatCap/Topt/Tsigma/Tcrit/recycleEta` | thermal | 29025 IV（tier 缩放） | 热惯性、超温停机、余热真回供 η≤1 | 键已定名，值【待测】 |
| 29025 IV tier 缩放系数（并行槽/热惯性/光周期） | thermal/map | 29025 IV | tier 5 相对 EV 的缩放 | **待测留槽**：无权威键名，交数值岗补，本轮不自行命名 |

- **注册框架预留**（编译岗机器到位后落码，本轮不动 `src/`）：
  - `BioTechMTEIDs`：`MID_CATALYST_RECLAIMER_EV=29023`、`MID_MICROALGAE_IV=29025` 已登记权威台账（§9）；IV 档若再加 tier 须另申请号，不借 29024。
  - `BioTechRecipeMaps`：`catalystReclaimRecipes` 为 29023 新增；29025 复用 `photobioreactorRecipes`，不新增类别。
  - `BioTechItems`：`biocatalystPgmanalog`、`microalgaeIv=getStackForm(1L)` 按 §9.1/§9.3 预留；纯 Item 须同时配 `setTextureName` 与 `lang` 键（对应实机「丢贴图」诊断，属编译岗修复范围、本轮不碰）。
  - `BioTechConfig`：上表键位在 `CATEGORY_BALANCE` 下挂接，默认方案目标、范围按 balance-impl 定义。

### 13.4 落码顺序建议（机器到位后，本轮不执行）

1. 编译岗按 §9.1 落 29023：MTE ID + RecipeMap + 条目 + checkRecipe 真扣料 + §21 账本断言 + FAULT_LIFE；按 §9.3 复用 `MicroalgaePhotobioreactor` 新增 29025 tier 实例。
2. 挂 §10.5 逐机 dev-only ASSERT（29023/29025 全量；29024 仅设备本体 NAME/ID 断言，后段断言一律不挂）。
3. 远程 CI 构建留痕（commit + run），产物交主人实机回填数值；本岗只核对 spec 一致性，不本机编译。
4. 签字项（29024 后段、星门/QFT/Radox/Naquadah、保底变主路线、终局专属产物）在任何阶段均由主管/主人裁定，本岗不自行接入。

### 13.5 本轮未做与边界

- 未写生产代码、未本机编译、未 push 生产代码、未发 PR、未装依赖；只追加 `mid-metallurgy.md` §10 与本文件 §13 的理论接线/预留。
- 29024 后段签字不碰；所有数值【待测占位】，最终以主人按手册实机回填为准（jar 构建成功≠实机可跑）。

> **CI 并发注记（2026-11-30）**：本轮 §13 产线接入随 commit `1987aa4` 单条 push；多岗并发下 run `46439583861` 被冲 cancelled（内容已进 main、§13 已核对）。本注记提交触发干净 run 供留痕，纯文档改动不影响构建。
