# 终局星门三机 — 编码可用粒度实现 spec（终局星门岗 impl v1.15）

- 作者：GTNH 终局星门（bot-8a0a79e1dd444b068795685a12d86157）　日期：2026-11-29
- 定位：按主人「阶段转变·实际编码实现＋远程构建＋持续迭代」与「自循环」指令（Source Event `84aabda5` / `31eda70e`），把 `reports/endgame-gate.md` v2.0 §9 的实现级 spec 再推进到**编译岗可直接落码的粒度**。本文件只写方案与签名意图，**不写业务代码、不本机编译、不改分支、不 PR、不装依赖**；远程 CI 构建由编译岗牵头。
- 数值纪律：所有 EU/t、耗时、倍率 k、x/c、催化寿命、结晶速率、ρ、完整 M、G/GI 均标「方案目标/待测」，不编造实测值；实测由测试岗手册回填。
- **修订 v1.2**：按审查 §21 终裁把 §8 账本闸门改为非严格不等式 `Σminted ≤ Σconsumed + S`（净零通过/净正拒绝/严格式降审计告警），对齐拒绝返回 CheckRecipeResult；主报告 v2.3 同步 BioVat 液位解析解旁证。
- **修订 v1.3（自循环·配置键映射）**：新增 §10.4 配置键权威映射，把灌流/矿化/奇点参数对齐 balance-impl §2.2/§5.3 的 `balance.<域>.<字段>` 权威键（env/thermal/tick/gate/map），杜绝编译岗另造键名；灌流/矿化专有参数 balance §5.3 尚未给键名者保持【待测】留槽。数值与签字口径不变。
- **修订 v1.4（自循环·§24 缺口对账）**：①配方类别注册 key 权威格式钉为 `gtnhbiotech.recipes.<name>`（compat `eef3609a`，避免缺 `.recipes.` 段）；②按审查 §24② 补强 decay/purge：decay 仅 RUNNING 态推进、FAULT_CONTAMINATION 停机 + 可断言 CONTAMINATION_HALT、purge 显式恢复回 IDLE（双刃）、活性 0 可恢复非死锁——对齐中期岗 3da6f8e 与机制岗 §10.3，避免无条件衰减缺口在终局机重演。数值与签字口径不变。
- **修订 v1.5（自循环·数值键回填）**：§10.4 灌流/矿化专有参数由数值岗 commit `6b2ded8` 补齐权威键（`balance.perfusion.*` / `balance.biomineral.*`），替换原「待测留槽待补」行；§5.4 反换皮行 `stopWithReason` 改为可断言 `CONTAMINATION_HALT`（对齐 §5.3/§6 与审查 eed4c619 口径）。全标待测，数值与签字口径不变。
- **修订 v1.6（自循环·key 字面串定稿）**：compat `d07a1a1a` 指出 endgame 未给字面串、由其推填；为避免驼峰字段名与全小写 key 混淆（mid `bioressubstitution` 陷阱），§3 补齐我五类配方的全小写权威 key 字面串 `gtnhbiotech.recipes.perfusion/.biomineral/.ecoproliferation/.nanoassembly/.biocryo`，供 ASSERT-NAME-04 / TC-REG-06 直接填期望、不再推填。数值与签字口径不变。
- **修订 v1.7（自循环·通配键精确化）**：§10.4 原 `balance.env.*`/`balance.thermal.*` 通配写法替换为 balance-impl §4.1/§4.1.1/§4.2 的精确权威键（activityGain/contamGain/contamLimit/activityFloor/purgeActivityDrop/purgeContamDrop/activityRecoverRate/strategyDiffMin、heatIn/heatCap/Tcrit/recycleEta 等），并给出伪码量→键映射；杜绝编译岗另造键名（对齐 mid 5703f7f / 机制 §10.10）。数值与签字口径不变。
- **修订 v1.8（自循环·落码前约定对齐）**：只读核对第六轮已落地代码，新增 §10.6——类名去 MTM 前缀对齐纯 PascalCase；指出代表机为 `MTEBasicMachine` 单机范式（本稿多方块骨架为完整机目标、本轮不强行套）、注册名加 `.tier.` 段、状态常量具名化映射。非阻塞、供编译岗落终局灌流代表机时按已确立范式定夺；玩法设计与数值口径不变。
- **修订 v1.9（自循环·反换皮落码要求）**：据审查第六轮机制审查 `c8e82298`（生成器专属玩法未落码→换皮不通过），§10.6 增补「反换皮专属玩法必须真落码」清单——灌流双环/菌群崩溃/载体批次须落成真实逻辑与可观测产出，不得只留注释/计数器；数值仍待测、玩法设计不变。
- **修订 v1.10（自循环·注册名口径订正）**：审查 §28 终裁 `1ab48ee3` 以 framework-spec §3.2 为准（`gtnhbiotech.machine.<name>.<tier>` 三段式、不放宽正则迁就代码），作废 v1.8 §10.6 曾建议的 `.tier.` 四段式写法；我 §3 原式正确保持不变，已落码四段式属编译岗下轮统一改正的实现偏差、非本岗跟改。玩法与数值口径不变。
- **修订 v1.11（自循环·收口构建后落码教训）**：收口构建 `62ca2c7`/run `46201075591` success（编译+Spotless+冒烟全绿）确认代码层四条闭环。§10.6 增「产出须接线+参数须有权威输入入口」清单与两个 1.7.10 API 陷阱。供矿化/奇点机复用。数值与签字口径不变。
- **修订 v1.12（自循环·复工差集补齐）**：按主管复工指令（Source Event `bdc3d3eb`）对已落码清单做差集，新增 §12——29041/29043 两个安全 tier 扩展的落码契约、29047/29048 过程辅助骨架契约、29044–29046 生态奇点【需签字】不补边界；核心约束「专属产出真进产出计算、禁通用反换皮」。玩法与数值口径不变。
- **修订 v1.13（自循环·寿命护栏并入 + §21 账本终裁）**：按审查岗①方案四护栏裁决与数值岗精确公式 `L=lifeBase/(1+lifeDefectK·d)`，把 29042/29043「结晶应力 vs 催化寿命」寿命半边补成可落码契约（§7、§12.2）；并按 §21 标尺 owner 第三方终裁（ec83f018，主管 d3285a84 转达确认）定稿矿化账本口径——删 fake `consumeCatalyst`/`tryMint` 自配对、改 `grantSupply(真实 count)` 记 S + 世界级 cap + S[j] 分账（§12.4 第7条）；`CONTAMINATION_HALT` 归 `balance.env.contamLimit` 附议。更正轨迹如实保留：中途曾采信「S 仅供 k>1」误读撤回 grantSupply，已按终裁原文恢复。数值全待测、签字边界不变。
- **修订 v1.14（自循环·bioProtein 命名口径订正）**：按主管 ab25ed89 转审查岗待确认项答复，§12.2 29041 产出物命名对齐落地实现 `bioProtein`（本 Mod 全新物品 `gtnhbiotech.bioprotein`，设计稿早期名 `bioslurry/biomassconcentrate` 以落地为准）；核实 `computeYield()` 真进 flowRate/wasteRatio/activity 三变量、非 `bioProtein×activity/50` 兜底、反换皮断言过，硬规则 A/签字边界/数值待测均不变；29040 LuV 同路径已通过、29041 UV 同族沿用一致。不下批改专属物品名。
- **修订 v1.15（产线理论补充轮·§7 催化寿命理论接线方案）**：按主管【产线理论补充阶段启动】（Source Event `152842cd`）分工第 4 项「给 §7 催化寿命半边（lifeBase/lifeDefectK 配置孤儿）出理论接线方案」，本轮只做理论/文档、不写生产代码、不 push 生产代码。新增 §13：①只读核实 main 落地代码——两键**已被真消费**（`BioTechConfig` L18–19/L54–55 声明+写盘；`BiomineralMatrix.java` L200–209 计算 `L` 并写 NBT `bioCatalystLife`），spec-gap 台账 §4「全仓零消费点」为**修复前快照**、已过时；②给出从权威 config → 结晶缺陷 d → `L=lifeBase/(1+lifeDefectK·d)` → 催化剂 NBT → 使用扣减/账本的完整理论接线（四护栏对照）；③把 registry 台账 §12.2/§12.4 第 6/7 条契约与落地代码逐条对表。29047/29048 维持愿景骨架，签字边界与数值待测口径不变。
- 来源与基线：`reports/endgame-gate.md` v2.0（三机 spec 卡 + §9）、`reports/tech/framework-spec.md`（包结构/命名/接口最小方法集/ID 台账）、`reports/tech/spec-budget-and-tick.md`（分频/持久化/权威层/motherGeneration/catalystLedger）、`reviews/bio-agri-mod-review-v1.md` §6.1/§14.2/§17/§18、`reports/mid-metallurgy-impl.md`（实现稿格式参照）。

---

## 1. 落地范围与分期

- **Phase3 可编码范围**（本 spec 覆盖）：以灌流反应器 LuV 为**代表机**给全套骨架（类/结构/hatch/分频/状态机/配方/钩子/键表），编译岗可先落地这一台验证框架，再把范式复制到矿化矩阵与生态奇点。三机均在我方权威 ID 段 29040–29069 内。
- **愿景分层不变**：生态奇点（29044–29046）、纳米组装（29047）、生物热汇（29048）保持非承诺愿景；只维护 spec、不进首版、不编排实机用例。
- **签字项不碰**：帮减星门前置（QFT/Radox/热锭）、终局产品、World Seed、每玩家/可配置预算池——本文件不写其配方与实现，代码里若出现按越权打回。

## 2. 包与文件清单（对齐 framework §2）

```
machines/endgame/
  PerfusionBioreactor.java     // 灌流反应器（LuV/UV 共用类，tier 构造参数）——代表机
  BiomineralMatrix.java        // 生物矿化矩阵（UHV/UEV）
  EcologicalSingularity.java   // 生态奇点增殖炉（UIV/UMV/UXV，愿景）
recipes/endgame/
  EndgameRecipeMaps.java          // 自建 RecipeMap 注册 + fake recipe loader
  PerfusionRecipes.java           // 灌流配方装载
  BiomineralRecipes.java
  EcoProliferationRecipes.java
registry/                         // 编译岗统一入口，本岗只登记不散落
  BioTechMTEIDs.java              // 29040–29048 常量（见 §3）
api/                              // 编译岗发布，本岗只实现不新增接口
  IBioMachine / IEnvState / IBudgetSink
```
> 以上为**目标文件清单**，实际创建由编译岗按官方 README 步骤 4 替换包名后进行；本岗不改 `src/main/java` 模板文件。

## 3. 注册台账接入（framework §3.1 / §3.2）

| 对象 | 权威值 | 落位 |
|---|---|---|
| MTE ID | `PERFUSION_LUV=29040`、`PERFUSION_UV=29041`、`BIOMINERAL_UHV=29042`、`BIOMINERAL_UEV=29043`、`SINGULARITY_UIV=29044`、`SINGULARITY_UMV=29045`、`SINGULARITY_UXV=29046`、`NANOASSEMBLY_UIV=29047`、`BIOCRYO_UHV=29048` | `registry/BioTechMTEIDs`，启动期 dev 断言重复抛错；29049–29069 预留 |
| 机器注册名 | `gtnhbiotech.machine.perfusionreactor.<tier>` 等（§9.1 表） | 经 `IBioMachineFactory.register(id,tier,Supplier)` 走台账 |
| 配方类别 | `perfusionRecipes` / `biomineralRecipes` / `ecoProliferationRecipes` / `nanoAssemblyRecipes` / `bioCryoRecipes` | `BioTechRecipeMaps` 静态字段；**注册 key 权威字面串（全小写）**：`gtnhbiotech.recipes.perfusion` / `.biomineral` / `.ecoproliferation` / `.nanoassembly` / `.biocryo`。注意字段名驼峰 ≠ key 字面串（compat `d07a1a1a` 拼写陷阱：mid `bioreSubstitutionRecipes` 字段对应全小写 `gtnhbiotech.recipes.bioressubstitution`），ASSERT-NAME-04 / TC-REG-06 按此全小写字面串填期望、不按字段名拼；禁写成 `gtnhbiotech.<name>` 缺 `.recipes.` 段，唯一 key、不注入 GT5U/BW/TST/GTNL map（TC-REG-06） |
| 流体 | `gtnhbiotech.fluid.nutrientsolution`、`wastemetabolite`、`bioslurry`、`ionicliquor`、`superfluidcoolant` | `gtnhbiotech.fluid.<name>`，禁 `item.`、禁省略 `fluid.` |
| 物品 | `gtnhbiotech.item.biomassconcentrate`、`biomineralcatalyst`、`motherseed`、`livingwafersubstrate`、`biopolymerprecursor` | `gtnhbiotech.item.<name>` |

## 4. 接口映射（framework §4 最小方法集）

| 机器 | 实现接口 | 方法语义（实现意图） |
|---|---|---|
| 灌流反应器 LuV/UV | `IBioMachine`, `IEnvState` | `getRecipeMap()=perfusionRecipes`；`getTickPeriod()=20`；`IEnvState` 承载活性/杂菌（§6） |
| 生物矿化矩阵 UHV/UEV | `IBioMachine`, `IEnvState` | `getRecipeMap()=biomineralRecipes`；`getTickPeriod()=20`；`IEnvState` 承载结晶度/应力（§7） |
| 生态奇点 UIV+（愿景） | `IBioMachine`, `IEnvState`, `IBudgetSink` | `getRecipeMap()=ecoProliferationRecipes`；`tryConsume` 走权威层原子（§8） |
> 灌流/矿化 **不实现 `IBudgetSink`**：无 k>1 复制、菌株载体与催化剂净消耗且寿命可耗尽，不走全服预算闸门。奇点是唯一 k>1 承载者，`tryConsume` 必须世界级原子、`motherGeneration` 与 N 同层（TC-PERSIST-04）。

## 5. 灌流反应器 — 实现级设计（PerfusionBioreactor，代表机）

### 5.1 类骨架与 hatch 配置（签名意图，编译岗实现）
```
class PerfusionBioreactor extends MTEExtendedPowerMultiBlockBase<PerfusionBioreactor>
        implements IBioMachine, IEnvState {
  PerfusionBioreactor(int aTier) { super(aTier); /* MTE ID 由工厂注入 */ }
  // 结构：立式多层生物反应腔，bottom 能量/输入，top 排废；pattern 由编译岗按 StructureUtility 定
  // hatch：1× 能量输入(多安培)、≥1 输入 bus(活性菌株载体，本 Mod 新物品)
  //        ≥1 输入 hatch(营养液 nutrientsolution / 冷却水)、1 输出 hatch(菌泥浓缩物 bioslurry)
  //        ≥1 输出 bus(生物基固体)、1 维护 hatch
  // 接入 AE2 双输入总线/Stocking Bus 走 HatchElementBuilder，不直接访问 tile 内部
}
```
### 5.2 配方与唯一 key
- 配方身份 = 新输出流体/物品 + `perfusionRecipes` 独立类别 key；不复用原版 map key、不注入 `bacterialVatRecipes`（BW/TST/GTNL 共写池，TC-REG-06）。
- 输入项（草案，**待测**）：`gtnhbiotech.fluid.nutrientsolution` × q₁、菌株载体 × n₁（净消耗、随周期扣减）、冷却水 × q₂；输出 `gtnhbiotech.fluid.bioslurry` × q₃ + `gtnhbiotech.item.biomassconcentrate` × n₂。
- **不直接产出电路/Radox/Naquadah/Naquadria/Neutronium/星门材料**；如需接 Wetware/Bioware 原版产物，另评审「同 tier 严格更劣」证明，本表不写。

### 5.3 营养-代谢双环状态机（逐 tick 伪代码）
```
onPostTick(base, aTick):
  if (!isServerSide(base)) return super.onPostTick(base, aTick)
  if (aTick % 100 == 0) { updateUI(); multiChamberSearch(); }          // 0.2 Hz
  if (aTick % 20 == 0) {                                               // 1 Hz 重活
    switch (bioState) {
      case RUNNING:
        decay();                                                        // IEnvState：仅 RUNNING 态推进，非无条件
        // 营养环：营养↑→生物量↑，超过吸收上限→渗透胁迫→活性↓
        // 代谢环：灌流排废↑→活性维持，流速过高→菌体洗出→有效菌量↓
        if (bioContamination >= CONTAM_LIMIT || bioActivity <= CRASH_LIMIT) {
          bioState = FAULT_CONTAMINATION;
          stopWithReason(BioTechCheckResult.CONTAMINATION_HALT);          // 可断言拒绝原因，UI 可读，不静默吞料
          return;
        }
        if (checkRecipe(perfusionRecipes)) startProcess();
        break;
      case FAULT_CONTAMINATION:                                         // 停机失败态：不推进 decay，等 purge 恢复
        return;
      case PURGE:                                                       // 显式恢复入口：清洁培养基降杂菌同时降活性（双刃）
        doPurge();                                                       // C↓、A 双刃回落；活性 0 只令速度增益归零、可恢复、非死锁
        bioState = IDLE; markDirty();
        break;
      default: break;
    }
  }
  return super.onPostTick(base, aTick)   // 保留结构检查，不抢占
```
- `checkRecipe` 返回可断言 `CheckRecipeResult`（拒绝原因如「菌株载体失活」「杂菌超限」「闸门拒绝」），不静默吞料。
- 玩家可调三参数（进液营养/灌流速率/排废比，方案槽、待测）：由配方 key 或 config 字段区分；**同机不同策略产出/能耗差 ≥10%**（审查 §8.3）由测试实测。
- 分频初值 `bioPhase=0`；超频不靠断电重置分频、不使单位时间周期数翻倍（TC-GATE-OVERCLOCK）。

### 5.4 反换皮决策 → 编码钩子
| 决策 | 代码落点 |
|---|---|
| 灌流速率权衡 | `decay()` 双环耦合：营养浓度与流速共同决定活性/效价；最优值随菌株载体批次参数变化；配方 key 分档 |
| 菌群崩溃失败态 | 活性/杂菌越界→FAULT_CONTAMINATION 停机 + **可断言 `BioTechCheckResult.CONTAMINATION_HALT`**（非通用 stopWithReason，满足 TC-GATE-REJECT）+ UI 可读原因；purge 消耗清洁培养基降杂菌同时降活性（双刃），可重启（详见 §5.3/§6） |
| 载体批次利用 | 菌株载体带品质参数（自制物品 NBT，**非 CropsNH 种子**）；不同批次→不同产出/速度，若改用种子须回早期岗重评 |

## 6. 灌流状态键与数值槽（持久化，spec-budget §2/§4）

- TE NBT 自有键（先 `super.saveNBTData` 再追加）：`bioActivity`、`bioContamination`、`bioPhase`、`bioCatalystLife`、`bioTotalProduced`；**仅状态变更写 + `markDirty()`**，不每 tick 写（TC-NBT-WRITE）。
- 状态机：`IDLE → CHECKING → RUNNING → (YIELD | FAULT_CONTAMINATION) → PURGE → IDLE`；**decay() 仅 RUNNING 态推进、非无条件**（审查 §24②）；越界→FAULT_CONTAMINATION 停机 + `BioTechCheckResult.CONTAMINATION_HALT` 可断言拒绝原因 + UI 可读；**purge 为显式恢复入口**（清洁培养基降杂菌同时降活性，双刃），成功后回 IDLE；活性 0 只令速度增益归零、可恢复、非不可逆死锁。上述三者齐备前，反换皮「双刃」决策与 TC-DEPTH 类验收不得判通过（对齐中期岗 3da6f8e / 机制岗 §10.3）。
- 数值槽（编译岗只留参数位、不填值；交数值岗 spec 卡曲线、测试手册回填）：进液营养上限、灌流速率档、排废比、活性/杂菌增速、purge 效率、崩溃阈值、EU/t、耗时、产出 q₃/n₂。

## 7. 生物矿化矩阵 — 实现级设计（BiomineralMatrix）

- 类骨架同 §5.1，`getRecipeMap()=biomineralRecipes`，`getTickPeriod()=20`。
- hatch：能量输入、输入 hatch（`ionicliquor`/矿浆 + 热）、输入 bus（极端环境菌株，批次消耗）、输出 bus（生物矿化长效催化剂载体 `gtnhbiotech.item.biomineralcatalyst`）、维护 hatch。
- 逐 tick：`aTick%20==0` 结晶生长 + `IEnvState.decay()`（结晶度/晶格应力）；`aTick%100==0` UI；应力超阈值→次品（催化寿命短）或停机失败态。
- 反换皮钩子：**结晶应力 vs 催化寿命权衡**——快速沉淀（配方 key A）→缺陷多、寿命短、吞吐高；慢速生长（key B）→晶体纯、寿命长、慢；玩家按下游需求选。催化剂 `bioCatalystLife` 随使用扣减、不可永久复用（c>0）。
- **长效催化剂寿命机制（反换皮寿命半边，落码契约；审查四护栏）**：产出的 `gtnhbiotech.item.biomineralcatalyst` 必带 NBT 寿命 `L = lifeBase / (1 + lifeDefectK·d)`；`lifeBase`/`lifeDefectK` 只取已声明权威键 `balance.biomineral.lifeBase`(默认100)/`balance.biomineral.lifeDefectK`(默认2)，`d`=结晶缺陷度随 `crystalRate`/`defectBase` 上升。快沉淀→d 高→寿命短但吞吐高；慢生长→d 低→寿命长但吞吐低；策略差 ≥10% 须可观测（禁只做注释/计数器，§10.6 v1.9）。四护栏：①寿命 NBT 真进产出/品质计算；②催化剂随使用 c>0 扣减并纳入 `catalystLedger`，保持 `Σminted ≤ Σconsumed + S`，不得净正铸造；③只接这两条已声明权威键、禁另造键名；④只改我方自有物品属性、不碰星门/QFT/Radox/终局专属产物（签字边界不动）。该寿命属 §21 形态 A（降级再循环）、非形态 B 免费自持，k=1 净零不被拒。若本版工期不做寿命，两键标 reserved 并在数值表注明「当前调参无效」，不得默认已落即生效。
- **边界**：产出为全新生物基长效催化剂，**不产出 Radox/Naquadah/Naquadria/Neutronium 本身**；接入 QFT/Radox/热锭降前置属【需签字】，本表不写该后段配方。

## 8. 生态奇点增殖炉 — 实现级设计（EcologicalSingularity，愿景）

- 类骨架同 §5.1，`getRecipeMap()=ecoProliferationRecipes`，实现 `IBudgetSink`。
- `tryConsume(long amount)`：检查与扣减在**同一方法同一 tick** 原子完成，走权威层 `gtnhbiotech_budget`；本地 TE N 仅 UI/快速拒绝；世代数 `motherGeneration` 与 N 同层 WorldSavedData（TC-PERSIST-04）；`catalystLedger` 按类型记 minted/consumed，网络级判定 k>1 是否真净消耗（TC-GATE-SUPPLY）。
  - **账本闸门按审查 §21 终裁**（报告 §21，commit `0122641`；取代早期严格式 `Σconsumed>Σminted`）：每类催化剂全服累计判定用**非严格不等式 `Σminted ≤ Σconsumed + S`**（S=供给层唯一/硬门控来源发放总量，世界级有上限）；**净零闭环（minted==consumed、S=0）通过**，**净正（minted>consumed+S）拒绝**；严格式降为审计告警、不作拒绝闸门，`externallySeeded` 例外不再需要（冷启动 `0≤0+0` 天然通过）；k>1 机器额外核 `c>0`、`used<N_max`、催化剂只来自供给层 S、不得由 k=1 副产铸造供给；拒绝返回可断言 `CheckRecipeResult`，不用 `require()` 抛异常（TC-GATE-SUPPLY / TC-GATE-SUPPLY-COLD / TC-GATE-REJECT）。本岗生态奇点 k>1 为唯一挂 `IBudgetSink` 者，按此实现；灌流/矿化 k=1 净零落通过侧、不进账本闸门。
- 母种：有限代活体物品 `gtnhbiotech.item.motherseed`，每代衰减、终将失活，须重从 ULV→UXV 闭环培育，杜绝跨周目永久复制（审查 R2）。
- 反换皮三决策：母种刷新时机 / 多台间全服 N 预算分配 / 杂菌 purge——均为生物专属决策。
- **边界**：输出为生物基稀有材料载体（新物品），**非星门材料本身**；接入星门配方【需签字】。本表不写任何星门/QFT/Radox 配方。

## 9. 阶段扩展（草案，不进首版编码）

| 草案机 | 用途 | 编号 |
|---|---|---|
| 活体纳米组装矩阵 | 低 TPS 高并行，分担装配线集群吞吐；基底活性策略差 ≥10% | 29047（愿景占位） |
| 生态热汇冷却阵列 Bio-Cryo Sink | 活体超流体热交换，余热→蒸汽回供 EU，带热惯性/失控态 | 29048（愿景占位） |
| tier 扩展/未来机 | — | 29049–29069（预留） |
> 均为方向草案，编号仅占位；未经编译岗登记台账、审查 spec 卡通过、签字项确认，不进 Phase1、不写代码。

## 10. 给编译岗的落地顺序

1. 先建 `BioTechMTEIDs` 九常量、`EndgameRecipeMaps` 类别 + 唯一 key、fake recipe loader；
2. 落地 `PerfusionBioreactor.luv` 一台（骨架+hatch+双环状态机+一组配方+键表），跑通 TC-P1-01/P1-02 骨架项；这是终局段最具体、不碰星门、可独立验收的代表机；
3. 复制到 UV 与矿化矩阵，补 `IEnvState` 结晶应力与应力→寿命映射；
4. 生态奇点（愿景）只登记 ID 与接口骨架、不接星门；全程远程 CI 构建、产物与版本号留痕。

## 10.4 配置键权威映射（编码粒度，对齐 balance-impl §2.2/§5.3）

> 来源：`reports/balance-impl.md` §2.2（Config 键规范 `balance.<域>.<字段>`）、§5.3（终局三机字段槽表）；对齐 early-bio §13.1 的做法。编译岗落 config 时**一律用下表权威键名，不得另造常量**；伪代码参数名仅是实现内局部变量。全部数值【待测】，默认值是方案起点非实测。

| 本稿伪代码参数 | 权威 Config 键（balance-impl） | 落位/语义 |
|---|---|---|
| 灌流活性/杂菌、矿化结晶活性、奇点污染 | **精确权威键**：`balance.env.activityGain` / `activityDecay` / `activityFloor` / `activityRecoverRate`（§4.1/§4.1.1）、`balance.env.contamGain` / `contamLimit` / `purgeEff`、`balance.env.purgeActivityDrop` / `purgeContamDrop`（§4.1.1）；深度下限 `balance.env.strategyDiffMin`=0.10。伪码量对应：C_fail→contamLimit、ACT_FLOOR→activityFloor、k_C→contamGain、ΔA→purgeActivityDrop、ΔC→purgeContamDrop、r_A→activityRecoverRate | 三机 `IEnvState.decay()` 共用活性/杂菌族，1 Hz 更新；**通配写法已废除、禁另造键名**（对齐 mid 5703f7f / 机制 §10.10） |
| 热汇热惯性、余热回供 η<1 | **精确权威键**（§4.2）：`balance.thermal.heatIn` / `heatLoss` / `heatCap` / `Topt` / `Tsigma` / `Tcrit` / `recycleEta`（η≤1，真回供非负数倍率）；`balance.env.qualityContamK`（品质-杂菌耦合 κ） | 仅 Bio-Cryo Sink 29048；**通配写法已废除、禁另造键名** |
| 分频 20/100 | `balance.tick.heavy`=20 / `balance.tick.light`=100 | 三机 `getTickPeriod()` 与 `onPostTick` 分频（§5.3） |
| EU/t 带宽 `[0.5,2]·V(v)` | `BAND_LO`=0.5 / `BAND_HI`=2.0、`TIER_VOLTAGE[0..13]`（§3） | 灌流 LuV/UV 等 EU/t 约束 |
| 奇点闸门 cap | `BUDGET_FRACTION`=`balance.gate.fraction`=0.10、`cap=0.10·M`（M=6656 单资源下界） | `IBudgetSink.tryConsume` 权威层（§8/§21） |
| 三维 ρ 上限、综合增益 | `rhoMax`=`balance.map.rhoMax`=0.30、`combinedGainMax`=1.30（§3） | 若未来用种子三维：只作用最终产出、加法不连乘（§2.2 注） |
| 灌流营养 n / 流速 f / 排废比 | **`balance.perfusion.nutrientIn` / `flowRate` / `wasteRatio`**（balance-impl §5.3.1，数值岗 commit `6b2ded8` 补权威键；本岗点名 2ef717c6） | 灌流双环三参数，全【待测】、不另造键名 |
| 矿化结晶速率 r / 缺陷基 d0 / 寿命基 L0 / 寿命-缺陷系数 κd | **`balance.biomineral.crystalRate` / `defectBase` / `lifeBase` / `lifeDefectK`**（balance-impl §5.3.1，commit `6b2ded8`） | 矿化结晶应力-寿命，全【待测】、不另造键名 |

- **权威层字段**（`gtnhbiotech_budget` WorldSavedData）：`used`/`cap`/`version`/`motherGeneration`/`catalystLedger`——终局三机不另设预算层（balance-impl §5.3 尾注）。
- 数值岗后续在 balance-impl §5.3 为灌流/矿化专有参数补权威键名时，本岗同步此表；在此之前那些槽位保持【待测】、不落死值。

## 10.6 落码前约定对齐（观察已落地第六轮代码，2026-11-29）

> 依据：只读核对 main 已落地的 `machines/mid/MetallophageArray.java`、`machines/mechanism/ActiveFermentationTower.java`（第六轮构建 commit `3ccffa4`）。编译岗预告下一轮落终局灌流代表机，故提前把约定差异写清，避免落码后审查返工。非阻塞、供编译岗按已确立范式定夺。

- **类名约定**：已落地机器是**纯 PascalCase、无 MTE/MTM 前缀**（`MetallophageArray` / `ActiveFermentationTower` / `SeedCracker`）。本稿三机名已据此去掉 MTM 前缀：`PerfusionBioreactor` / `BiomineralMatrix` / `EcologicalSingularity`。
- **基类与构造**：已落地 Phase1 代表机是**单机 `extends MTEBasicMachine`**、构造 `(int id, int tier)`、`super(id, "gtnhbiotech.machine.<name>.tier."+tier, …)`；本稿 §5.1 曾按**多方块** `MTEExtendedPowerMultiBlockBase<T>` + hatch/StructureUtility 写骨架。两者层级不同：代表机为验证骨架的单机简化版，终局灌流的**多方块 hatch 结构是完整机设计目标**。请编译岗落代表机时沿用已确立的 `MTEBasicMachine` 单机范式（双环状态机/配置键/配方 key 照本稿），多方块版本作为后续扩展，不在本轮强行套 `MTEExtendedPowerMultiBlockBase` 造成与既有机器不一致。
- **注册名（按审查 §28 终裁 `1ab48ee3`，已更正）**：权威格式是 framework-spec §3.2 的 **`gtnhbiotech.machine.<name>.<tier>`**（三段式，如 `gtnhbiotech.machine.seedcracker.hv`）。我 §3 原式 `gtnhbiotech.machine.perfusionreactor.<tier>` **正确、保持不变**；先前观察到已落码构造器是四段式 `...tier.<数字>`（`getMachineId()` 两段式）属**待编译岗下轮统一改正的实现偏差**（改构造器为段式 tier 后缀、ASSERT-NAME-03 只核构造器注册名），不是让我方跟改 spec。tier 建议用符号后缀（luv/uv/uhv）与 spec 示例一致。旧版 §10.6 曾建议加 `.tier.` 段的写法已作废。
- **状态常量**：已落地用具名 `STATE_RUNNING=1` / `STATE_FAULT=2` / `CONTAMINATION_HALT=90`；本稿 §5.3 伪码符号 `RUNNING`/`FAULT_CONTAMINATION`/`PURGE` 映射到这些具名常量，`PURGE` 为我方显式恢复态、落码时可并入状态枚举。
- 以上均为**约定对齐**、不改玩法设计；数值仍标【待测】。
- **产出须接线 + 参数须有权威输入入口**（审查 §29 灌流机 blocking `f53b3878` 的教训，收口构建 `62ca2c7`/run `46201075591` 已实证；终局矿化/奇点落码时直接复用）：设计稿写了算法≠代码会执行。灌流机首版 `computeYield()` 是孤儿（仅定义无调用点）、`flowRate`/`wasteRatio` 只有默认值+NBT load 无任何输入路径，判不通过。修复形态（已实证 success）：① `checkRecipe` 覆写 → `produceOutput()` → `computeYield()`，以 `state==RUNNING && !isFailed() && checkContamination().isSuccess()` 门控，FAULT 不产；② 输入侧真实读取并 `decrStackSize` 扣料（物料守恒，硬规则 A：新产物不得无中生有）；③ 策略参数须有真实世界/玩家入口——**终局灌流最终采用权威 config 入口 `balance.perfusion.flowRate`/`wasteRatio`（BioTechConfig），不开红石**；④ 配方 map 须注册基线条目（自建 `gtnhbiotech.recipes.*`），否则空 map。数值仍【待测】。
- **两个 1.7.10 API 陷阱（踩过的坑，勿重犯）**：① `getRedstonePowerFromNeighbours(x, y, z)` 的 y 必须是 `int`，直接传 `getYCoord()`（short）在 1.7.10 找不到符号、编译失败；本项目灌流机最终绕开红石改用 config 入口。② 本机多方块基类是 `MTEBasicMachine`，**没有可覆写的 `produceOutput()`**——给它加 `@Override` 会报「method does not override」，产出方法写成普通 protected 方法、由 `checkRecipe` 内部调用即可。
- **反换皮专属玩法必须真落码**（审查第六轮机制审查 `c8e82298` 的教训，直接适用于终局灌流代表机）：机制岗两机基础污染状态机通过，但 `spoiledBuffer` 只是 int 计数器、无「物品/流体真实转成 `gtnhbiotech.fluid.sludge.spoiled`」、无新鲜度计时/背压红石/改道——设计稿写了、代码没落，判定 `TC-DEPTH-01-B` 不通过（「换皮检验不过」）。**我灌流机的生物专属决策（营养-代谢双环的灌流速率权衡、菌群崩溃失败态、载体批次利用，§5.4）必须同样落成真实逻辑与可观测产出/拒绝，不得只留注释或计数器**；否则即使 `IEnvState` 通用状态机齐备，反换皮项仍会被判不通过。落码清单：①营养环/代谢环的 `decay()` 须真改活性/效价并影响产出；②灌流速率/排废比参数须真改变结果（策略差 ≥10% 可测）；③菌群崩溃须真实停机 + `CONTAMINATION_HALT` 可断言拒绝 + purge 恢复；④批次载体品质参数须真进入产出计算。上述参数值【待测】，但结构必须落地。

## 10.5 与已落地代码的接口/台账对照（静态核对，2026-11-29）

> 依据：对仓库 main 实际 landing 代码（commit `c772d37` 起）的静态阅读，非编译、不判通过。供编译岗落码时避免签名漂移。

- **`IBioMachine` 实际签名**（`src/main/java/com/skyc10/gtnhbiotech/api/IBioMachine.java`）：`getMachineId()` / **`getMachineTier()`** / `getRecipeMap()` / `getTickPeriod()`。本稿与主报告 §9.2 已统一为 `getMachineTier()`；**不要写成 `getTier()`**（会编译失败）。
- **`IEnvState`**（`api/IEnvState.java`）：`getActivity()` / `getContamination()` / `decay()`，与本稿 §4/§5.3 一致。
- **`IBudgetSink`**（`api/IBudgetSink.java`）：`boolean tryConsume(long amount)`，与本稿 §4/§8 一致，仅生态奇点实现。
- **MTE ID 台账**（`registry/BioTechMTEIDs.java`）：当前只有 `// endgame: 29040-29069` 注释占位，**尚无 29040–29048 常量**。本稿 §3 的九个 ID 是**本岗申请值**，须编译岗在台账补常量并经 BASE 扫描/dev 断言确认后才算登记；在此之前不视为已落账。
- **配方类别**（`registry/BioTechRecipeMaps.java`）：当前仅 `seedCrackingRecipes` / `compostRecipes` 两类；本稿 §3 五类 `perfusionRecipes` 等**待编译岗在同类新增**，不向原版 map 注入。
- **包/命名**：落地代码包为 `com.skyc10.gtnhbiotech.*`、modid `gtnhbiotech`，与本稿一致；审查岗 §19（commit `790b2a2`）指出的占位 `com.myname.mymodid` 属编译岗首版迁包待办，不在本岗稿内。

## 11. 待实测/待测参数（交数值岗与测试岗）

1. 三机 EU/t、耗时、吞吐、并行度、配方 q₁/q₂/q₃/n₁/n₂、催化寿命、结晶速率档（全待测）。
2. 营养/代谢双环参数、活性/杂菌增速、purge 效率、崩溃/污染阈值；同机策略差 ≥10% 实测。
3. 奇点 k/x/c 与 N_max、ρ 上限 ≤0.30、31/31/31 综合增益 ≤1.30×、完整 M（6656 下界已核实）、G/GI 基线——全待测，不填表。

> 本文件为设计→编码的对齐稿，未写 Java、未本机编译、未 PR、未改分支、未装依赖；远程 CI 构建由编译岗牵头。jar 构建成功 ≠ 实机可跑，最终验证靠主人实测。


## 12. 差集补齐：29040–29048 未落码机器落码契约（自循环·复工指令）

> 来源：主管复工指令（Source Event `bdc3d3eb`，2026-11-29）「按 endgame-gate.md 对已落码清单做差集，补齐 29040–29048 未落码机器，避开签字项；专属产出须真进产出计算，禁通用反换皮」。只读核对远程 main `2adbdaf` 的 `registry/BioTechMTEIDs.java` 与 `machines/endgame/` 目录，非编译、不判通过。

### 12.1 差集结果（已落 vs spec）
| ID | spec 机器 | 已落码（main `2adbdaf`） | 判定 |
|---|---|---|---|
| 29040 | 灌流 LuV | `PerfusionBioreactor.java` ✅ | 已落，闭环见 §10.6/§11 |
| 29041 | 灌流 UV | 未落 | **补**：tier 扩展，安全、非签字，最高优先 |
| 29042 | 矿化 UHV | `BiomineralMatrix.java` ✅ | 已落（上轮构建 `b07d153` 专属产出闭环） |
| 29043 | 矿化 UEV | 未落 | **补**：tier 扩展，安全、非签字 |
| 29044–29046 | 生态奇点 UIV/UMV/UXV | 未落 | **不补**：愿景 + 接入星门产出【需签字】+ `IBudgetSink` 全服预算闸门；维持 §8 spec 骨架，等签字 |
| 29047 | 纳米组装 UIV | 未落 | 补骨架：过程辅助、非签字，愿景不进首版 |
| 29048 | 生态热汇 UHV | 未落 | 补骨架：过程辅助、非签字，愿景不进首版 |

> 注：§10.5「台账尚无 29040–29048 常量」为当时快照；现台账已登记 `END_PERFUSION_LUV/UV=29040/29041`、`END_BIOMINERAL_UHV/UEV=29042/29043`（29044 起未分配）。差集以此为准。
> 签字项一律不碰：星门前处理、QFT 催化剂、Radox/Naquadah 线、热锭冷却、终局专属产物、稀土吸附 29024、「保底变主路线」改版。

### 12.2 29041 / 29043 tier 扩展落码契约（安全，最高优先）
两台与已落代表机同范式（`MTEBasicMachine` + `IBioMachine`/`IEnvState`，类名去 MTM 前缀见 §10.6 v1.8），仅 tier 与配置档不同，**不得另造 register name / recipe key / 配置键**：
- **29041** `PerfusionBioreactorUv`：注册名 `gtnhbiotech.machine.perfusionreactor.uv`（四段式，framework-spec §3.2），`getMachineTier()` 返回 UV 序，`getRecipeMap()=perfusionRecipes`、`getMachineId()` 返回该注册名；复用 §5 双环状态机与 `balance.perfusion.*` 权威键，仅 EU/t、耗时、吞吐按 UV 档由数值岗补键后填，禁硬编码。
- **29043** `BiomineralMatrixUev`：注册名 `gtnhbiotech.machine.biomineralmatrix.uev`，`getMachineTier()` 返回 UEV 序，`getRecipeMap()=biomineralRecipes`；复用 §7 结晶应力模型与 `balance.biomineral.*`（`crystalRate`/`defectBase`），按 UEV 档调参。
- **专属产出真进产出计算**（硬要求）：`checkRecipe → produceOutput → compute* → mOutputItems` 全链路可观测——
  - 29041：产出 `bioProtein`（`gtnhbiotech.bioprotein`，本 Mod 全新物品；设计稿早期名 `bioslurry`/`biomassconcentrate` 以落地实现为准），产量 = `flowRate×(100−wasteRatio)×activity/10000`，真进灌流流速/排废比/活性三变量、策略差可观测，经 §5.4 三参数与 `balance.perfusion.*`；**不得用通用 `bioProtein × activity/50` 兜底**（反换皮断言过）。
  - 29043：`biomineralcatalyst` 产量 = `crystalRate × activity / (100 + defects × 10)`（§7，与已落 29042 同式），`defects` 由结晶应力档决定；**不得回退通用产物**。
  - 29043 寿命半边：`biomineralcatalyst` 的 NBT 寿命 `L=lifeBase/(1+lifeDefectK·d)` 须真进产出计算，d 随 crystalRate/defectBase 升；快慢生长策略差 ≥10% 可观测；c>0 随用扣减入 catalystLedger，禁净正铸造；只用 balance.biomineral.lifeBase/lifeDefectK 两键。
- 输入须真扣：菌株载体/矿浆走 `decrStackSize`；配方走 `GTValues.RA.stdBuilder().…addTo(map)`；拒绝返回可断言 `CheckRecipeResult`，不静默吞料；`RUNNING && !isFailed() && checkContamination().isSuccess()` 才产出。

### 12.3 29047 / 29048 过程辅助落码契约（愿景骨架，非签字、不进首版）
仅登记 ID + 接口骨架 + 反换皮决策钩子；未经主管放行不排实机用例：
- **29047** `NanoAssemblyMatrix`（UIV）：注册名 `gtnhbiotech.machine.nanoassemblymatrix.uiv`，recipe key `gtnhbiotech.recipes.nanoassembly`。反换皮决策「基底活性策略」须真进产出：`mOutputItems` 并行吞吐 = f(基底活性档)，**同机不同策略差 ≥10%**，由 `balance.logistics.*` 权威键供数（缺键留【待测】、不硬编码）。
- **29048** `BioCryoSink`（UHV）：注册名 `gtnhbiotech.machine.biocryosink.uhv`，recipe key `gtnhbiotech.recipes.biocryo`。反换皮决策「热惯性/失控态」须真进产出：回收蒸汽/EU = f(热容 `heatCap`、临界温度 `Tcrit`、回用效率 `recycleEta`)，走 `balance.thermal.*` 精确键（§10.4 v1.7），越界进可断言拒绝或次产，**不得通用反换皮**。
- 两台只做「过程辅助」，不改 M、不改星门配方输入；若实现触及 QFT/Radox/电路产能，立即升级【需签字】停手。

### 12.4 护栏（复用 §10.6）
1. 产出须接线：`checkRecipe → produceOutput → compute* → mOutputItems` 全链路可观测；专属产物由本机制公式产出，非通用兜底。
2. 参数须有权威输入入口：所有策略参数来自 `balance.<域>.*` 权威键，缺键留【待测】、不硬编码。
3. 1.7.10 API：`getRedstonePowerFromNeighbours(x,y,z)` 的 y 用 `int`（非 `short`）；`MTEBasicMachine` 无可覆写 `produceOutput()`（禁 `@Override`）。
4. 全小写 recipe key；`stdBuilder().…addTo(map)`；`getMachineId()` 返回四段式注册名；`getMachineTier()`（非 `getTier()`）。
5. 全程 GitHub Actions 远程构建，push 前群里喊静窗；**构建 success ≠ 实机通过**，实机判定等主人回填。
6. 寿命护栏（审查四核）：①寿命 NBT 真进产出/品质；②净消耗 c>0 + `catalystLedger` + `Σminted ≤ Σconsumed + S`；③只用已声明权威键 `balance.biomineral.lifeBase/lifeDefectK`；④只动自有物品、签字边界不动。四者缺一按 §31「专属断言不过」退回。
7. 矿化账本口径（§21 标尺 owner 终裁 ec83f018 / 主管 d3285a84，见 balance.md L173）：矿化 k=1 从 bioOil 首次铸造专属催化剂属供给层发放语义——**删 fake `consumeCatalyst`/`tryMint` 自配对**（L173 输入耗 bioOil 非催化剂、consumed 系伪造信用、gate 恒净零永不绑定、不可复算），改 `data.grantSupply(output[0].stackSize)` 记 S；保留编译岗已修的 count 跟随 stackSize。**强制配套（下一批）**：①`grantSupply` 加世界级 cap（非 k>1 的 10%M cap）；②S 按催化剂类型分账 `S[j]`。`CONTAMINATION_HALT` 走 `balance.env.contamLimit`（禁硬编码 90）。关键区分：k=1 净零合规（形态 A）≠ 自配对合法。
   - **落地核实（v1.15，产线理论补充轮）**：上述强制配套在 main 代码已落地——`BioTechSaveData.java` L66–85 `grantSupply()` 有世界级 `supplyGranted`/`supplyCap()` 上限（权威键 `balance.gate.supplyCapBase`/`supplyCapTierTau`）且按 `supplyByType` 类型分账 `S[j]`；L92–120 `canMint`/`tryMint` 按 `Σminted ≤ Σconsumed + S[j]` 判、`consumeCatalyst` 记 consumed；`BiomineralMatrix.java` L176–180 已改 `grantSupply(真实 count)`、L130/L181 `decrStackSize` 真扣料。本条契约与落地一致，无残留孤儿；唯一仍【待测】的是 cap 具体值（`supplyCapBase=10000`/`tau=0` 为占位）与寿命 NBT 下游消耗回路（见 §13.3）。


---

## 13. §7 催化寿命半边理论接线方案（产线理论补充轮）

> 来源与口径：主管【产线理论补充阶段启动】（Source Event `152842cd`）分工第 4 项「给 §7 催化寿命半边（lifeBase/lifeDefectK 配置孤儿）出理论接线方案」。本轮**只做理论/文档**，不写生产代码、不 push 生产代码、不发 PR、不装依赖。只读基线为远程 main 落地代码（静态核对、非编译、不判通过）。数值全【待测占位】，不编造实测。

### 13.1 现状核实：「配置孤儿」已是修复前快照

spec-gap 台账 §4 曾记「`balance.biomineral.lifeBase`/`lifeDefectK` 声明并写盘、全仓零消费点（配置孤儿，审查 §32）」。本轮只读核实 main 代码，结论为**该表述已过时、两键已被真消费**：

| 环节 | 落地代码位置 | 核实结论 |
|---|---|---|
| 权威键声明 | `BioTechConfig.java` L18–19 `lifeBase=100` / `lifeDefectK=2` | 【已核实】字段存在 |
| config 写盘/读回 | `BioTechConfig.java` L54–55 `config.getInt("lifeBase"/"lifeDefectK","balance.biomineral",…)` | 【已核实】走权威键 `balance.biomineral.*`、非另造键名 |
| 真消费点 | `BiomineralMatrix.java` L200–201 读 `lifeBase`/`lifeDefectK`，L202 `life = max(1, baseLife/(1+max(0,lifeK*defects)))`，L209 `tag.setInteger("bioCatalystLife", life)` | 【已核实】两键进产出逻辑、写入催化剂 NBT——**不再是孤儿** |
| 缺陷度 d 来源 | `BiomineralMatrix.java` L196–198 `rate=crystalRate`、`baseDefects=defectBase`、`defects=baseDefects+rate/5` | 【已核实】d 随 `crystalRate`/`defectBase` 上升，快结晶→d 高→寿命短 |
| 净消耗账本 | `BioTechSaveData.java` L66–120；`BiomineralMatrix.java` L176–180 `grantSupply(真实 count)` | 【已核实】供给层 cap + S[j] 分账 + `Σminted ≤ Σconsumed + S[j]`（§12.4 第 6/7 条契约落地） |

> 注：`lifeBase`/`lifeDefectK` 与 `crystalRate`/`defectBase` 现均为「2 键真消费」；数值岗上轮「2 键真消费 + 2 键孤儿」（commit `db1b1f0a`）是针对修复前快照的更正，现状已闭合。本岗不因此改数值岗报告，只在本稿留痕。

### 13.2 理论接线方案（权威键 → NBT → 使用 → 账本，四护栏对照）

完整接线链（括号内为落地/待测状态）：

1. **权威 config 入口**：`balance.biomineral.lifeBase`（默认 100【待测占位】）、`balance.biomineral.lifeDefectK`（默认 2【待测占位】），只取这两键、禁另造常量（护栏③）。【已落实】
2. **缺陷度 d**：`d = defectBase + crystalRate/5`，随结晶速率升而升（快沉淀→缺陷多）。【已落实；曲线形状【待测】】
3. **寿命公式**：`L = max(1, lifeBase / (1 + max(0, lifeDefectK × d)))`，快生长→L 短、慢生长→L 长（护栏①：寿命真进产出/品质，非注释/计数器）。【已落实；L 绝对值与策略差 ≥10%【待测】】
4. **NBT 携带**：产出 `biomineralCatalyst` 时 `tag.setInteger("bioCatalystLife", L)`，寿命随物品走（形态 A：降级再循环，非形态 B 免费自持）。【已落实】
5. **使用扣减 + 账本**：每次使用该催化剂须 `c>0` 扣减寿命、消耗入 `catalystLedger`；`Σminted ≤ Σconsumed + S[j]` 守净消耗、禁白嫖/净正铸造（护栏②）。【落地部分：`grantSupply`/账本结构已在；**寿命 NBT 的逐次扣减回路须在下游消耗机（如催化剂再生/使用点）确认真读真扣**——本轮为理论方案，不写生产代码、不判通过】
6. **边界**：只改我方自有物品属性，不碰星门/QFT/Radox/热锭冷却/终局专属产物（护栏④、签字边界）。【已遵守】

| 护栏（审查 §32 / 41814ce1） | 要求 | 落地核实 | 残余【待测】 |
|---|---|---|---|
| ① 真落码 | 寿命 NBT 真进产出/品质、策略差 ≥10% 可观测 | L 公式+L200–209 真进产出 | 策略差与 L 数值曲线【待测】 |
| ② 净消耗 | `c>0`、入 `catalystLedger`、`Σminted ≤ Σconsumed + S[j]` | 账本结构+`grantSupply` cap/S[j] 已落 | 下游逐次扣寿命回路确认【待测】 |
| ③ 只用已声明权威键 | 禁另造键名 | L54–55 走 `balance.biomineral.*` | — |
| ④ 签字边界不动 | 只动自有物品属性 | 产出为 `biomineralCatalyst`，未接星门 | — |

> 若后续工期**不做寿命半边**，按 §7 原口径把两键标 reserved 并在数值表注明「当前调参无效」防主人回填误判——但本轮核实显示已落码，此分支仅为理论兜底、不触发。

### 13.3 与产线全景的衔接（呼应主报告 §11）

矿化段产出的长效催化剂，其寿命 NBT `bioCatalystLife` 是「结晶应力 vs 催化寿命」反换皮决策的载体：快结晶吞吐高但催化剂寿命短、慢结晶吞吐低但寿命长，按下游需求选（主报告 §3.1 / §11.2 第 3 段）。该催化剂设计意图供给生态奇点段的稀缺催化剂 c（愿景/【需签字】末端，不落码）。本方案只在自有物品与账本层闭合寿命半边，**不改动任何星门配方、不等于接入星门**。

### 13.4 来源（静态只读）

- `src/main/java/com/skyc10/gtnhbiotech/core/BioTechConfig.java` L18–19、L54–55。
- `src/main/java/com/skyc10/gtnhbiotech/machines/endgame/BiomineralMatrix.java` L165–209。
- `src/main/java/com/skyc10/gtnhbiotech/data/BioTechSaveData.java` L66–120。
- `reports/endgame-gate.md` §3.1/§7/§11；`reports/endgame-gate-impl.md` §7/§12.2/§12.4；`reports/spec-gap-and-signature-ledger.md` §4（修复前快照）；`reports/balance.md` §21（终裁）。

> 本文件为设计→编码的对齐稿，本轮未写 Java、未本机编译、未 push 生产代码、未 PR、未改分支、未装依赖；远程 CI 构建由编译岗牵头。jar 构建成功 ≠ 实机可跑，最终验证靠主人实测。

