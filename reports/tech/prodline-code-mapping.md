# 产线→代码映射理论预研（源码编译岗 v1）

> 作者：GTNH 源码编译　日期：2026-11-30 14:26 UTC
> 触发：主管「产线理论补充阶段启动」（Source Event `152842cd`，分工第 8 项）
> 基线：远程 `main` HEAD `6cfa872`；**生产代码冻结点 `3ebf918`**（主人已进实机测试，本轮不解冻）
> 性质：**纯理论 / 文档**。不写生产代码、不 push 生产代码、不发 PR、不装依赖、不本机编译。
> 数值一律【待测占位】，不编造实测；spec-gap §3 签字边界一律不碰。
> 定位：本文是「机器到位→进入写代码阶段」前的**代码落位地图**，供各岗 v3 产线文档与后续编码对齐，**不是实施清单**。
> 更正（2026-11-30 14:40）：初稿 §3.3/§3.4/§4.1 按 spec-gap §4/§32 快照把 `lifeBase/lifeDefectK` 记为配置孤儿、`CONTAMINATION_HALT` 记为硬编码 90；经终局岗 §13、机制岗 §13.1、审查 §37 只读核实**当前 main 两项均已接线闭合**，本稿已同步订正，以订正后正文为准。

---

## 1. 输入与方法

- 只读输入：仓库 `registry/BioTechMTEIDs.java`、`registry/BioTechItems.java`、`registry/BioTechFluids.java`、`registry/BioTechRecipeMaps.java`、`core/BioTechConfig.java`、`data/BioTechSaveData.java`、`core/CommonProxy.java`、`api/*.java`、`machines/**/*.java`（16 类）、`src/main/resources/assets/gtnhbiotech/lang/en_US.lang`；报告 `framework-spec.md`、`spec-gap-and-signature-ledger.md`、`early-bio-impl.md`、`mid-metallurgy-impl.md`、`endgame-gate-impl.md`、`mechanics.md`、`balance-impl.md`、`compat-questbook.md`。
- 方法：静态盘点现有代码资产 → 按 tier 段把各岗产线步骤对齐到「类 / MTE ID / 接口 / 配方类别 / 配置键」→ 标注**复用 / 扩展 / 新增 / 签字冻结**四态 → 列注册与资源层预留。
- 注意：各岗 v3 产线文档正在并行补充；本文以当前已落库版本为基线，机器到位后用 v3 定稿做一次 diff 复核即可，**不抢各岗文档边界**。

## 2. 代码资产盘点（静态只读，非编译判定）

| 资产 | 现状 | 说明 |
|---|---|---|
| 机器类 | **16 个**，全部 `extends MTEBasicMachine implements IBioMachine`（+ 1~2 个专用接口），构造统一 `(int id, int tier)` | early 6 / mid 3 / endgame 2 / mechanism 5 |
| MTE ID 常量 | **31 个机器 ID**（`BioTechMTEIDs` 共 33 个常量含 `RESERVED_MIN/MAX`）；段 29000–29019 / 29020–29039 / 29040–29069 / 29070–29099，机动池 29100–29999 空闲 | 已登记 ≠ 已注册（见下） |
| 机器 ItemStack | **24 个** `new Xxx(id, tier).getStackForm(1L)` 注册进 `BioTechItems` | 其余 7 个 ID 只登记未出栈 |
| 通用物品 | 7 个（`bioOil`/`bioProtein`/`bioConcentrate`/`biomassRefined`/`biomineralCatalyst`/`pgmaCatalyst`/`activeEnzyme`），纯 `new Item()` + `setUnlocalizedName` | 无 `setTextureName`、无 png（资源层欠账，见 §4.2） |
| 流体 | 6 个（`gtnhbiotech.fluid.*`） | 各岗 spec 声明的 `nutrientsolution`/`bioleachate`/`biore.concentrate` 等多数未落地 |
| 配方类别 | 17 个 `RecipeMap`（`gtnhbiotech.recipes.<name>`），每条有一行占位配方 | 空类别/条目为占位，非实测配方 |
| API 接口 | 6 个：`IBioMachine` / `IBioMachineFactory` / `ISeedProcessor` / `IBreedingModifier` / `IBudgetSink` / `IEnvState`；`IBioMachine` 真签名 `getMachineTier()`（非 `getTier()`） | 扩展点已发布，附属可走 factory |
| 权威层 | `BioTechSaveData`（key `gtnhbiotech_budget`，`used`/`cap`/`supplyGranted`/`catalystLedger`/`supplyByType`/`motherGeneration`） | `Σminted ≤ Σconsumed + S[j]` 已落码；`S` 世界级 cap 走 `balance.gate.supplyCapBase/TierTau` |

**盘点发现 F1（非 blocker，理论层记档）**：31 个机器 ID 中只有 24 个在 `BioTechItems` 出了 `ItemStack`；下列 **7 个 tier 实例只有常量、无注册栈**——`29000` SeedCracker LV、`29001` SeedCracker MV、`29003` CompostFermenter ULV、`29005` SeedSoaker ULV、`29008` BreedingAccelerator MV、`29009` BreedingAccelerator HV、`29011` EnzymeRefinery HV。早期岗 §17 判「29000–29012 差集为空」指**构造器已落**，与「玩家可获得的 ItemStack」是两个维度。机器到位后若需补齐，全部是**复用既有类 + 一行 `getStackForm` 注册**，无需新类；是否属有意子集需审查岗判。

**盘点发现 F2（资源层欠账，本轮不动）**：`src/main/resources/assets/gtnhbiotech/` 下只有 `lang/en_US.lang`，无任何 `.png`；7 个物品未 `setTextureName`；机器 lang 键为 `gtnhbiotech.machine.*.tier.<n>.name` / `...<n>.name`，与 GT5U 多方块机器通常读取的 `gt.blockmachines.<mName>.name` 不一致。此项与主人当前「贴图丢失 / 放不出去」实机现象属同一待批修复面，**按冻结纪律仅登记，等主人批准后再改**。

---

## 3. ULV → UXV 产线 → 代码映射

### 3.1 ULV–HV：早期生物闭环（种子裂解 → 堆肥/浸种 → 育种 → 酶解 → 浸出）

| 产线步骤 | 机器类（复用） | MTE ID | 接口 | 配方类别 | 判定 |
|---|---|---|---|---|---|
| 种子裂解（方向③，CropsNH 种子→生物基） | `machines/early/SeedCracker` | 29000 LV / 29001 MV / 29002 HV | `IBioMachine` + `ISeedProcessor` + `IEnvState` | `seedCrackingRecipes` | **复用**：tier 变体同一类；`readSeed` 走 `CropsNHUtils.getSeedData(stack,false,true)`，`computeOutput` 按 Gain 窄幅映射 |
| 堆肥发酵（残渣/失败种子→肥料+沼气） | `CompostFermenter` | 29003 ULV / 29004 LV / 29013 MV | `IBioMachine` + `IEnvState` | `compostRecipes` | **复用**；29013 MV `getTickPeriod()=100`（0.2 Hz 重活，已落地） |
| 浸种（1→24 段减肝） | `SeedSoaker` | 29005 ULV / 29006 LV | `IBioMachine` + `IBreedingModifier` | `soakingRecipes` | **复用**；`applyModifier()` 已落码（`boostedTier` +1，上限 31） |
| 育种加速（方向②，保底窗口 [24,28]） | `BreedingAccelerator` | 29007 LV / 29008 MV / 29009 HV | `IBioMachine` + `IBreedingModifier` | `breedingBoostRecipes` | **复用**；`applyModifier()` 已落码，软上限 28 类内硬编码 |
| 酶解炼制（纤维浆+低阶酶→生物基平台化学品） | `EnzymeRefinery` | 29010 MV / 29011 HV / 29014 ULV / 29015 LV | `IBioMachine` + `IEnvState` | `enzymaticRecipes` | **复用**；四 tier 同类，无新类 |
| 生物浸出（尾矿+菌株载体→浸出液供中期） | `BioleachVat` | 29012 HV / 29016 EV | `IBioMachine` + `IEnvState` | `bioleachRecipes` | **复用**；29016 EV 为早期→中期衔接点 |

- CropsNH 受控扩展：现有 `ISeedProcessor` / `IBreedingModifier` 落地的是**独立方法**（`readSeed/computeOutput`、`applyModifier/getBoostedTier`），尚未注入 `CropBreederBackend` 的概率分布；`framework-spec §4` 的降级轨（`IMutationRegistry` 等）为预留接口，机器到位后按 v3 产线文档再定接线。
- 配置孤儿观察 F3：`balance.breed.softCap=28`、`gamma`、`soakBeta`、`balance.map.rhoGain/rhoGrowth/rhoResistance` 等权威键在数值岗声明，但 `BioTechConfig` 未落、`IBreedingModifier` 用类内常量（28/31）与固定映射。机器到位后统一走权威键（**改 config 读取入口，不改玩法**），数值【待测】。

### 3.2 EV–IV：中期冶金（噬金属阵列 / 生物钯铂替代 / 微藻固碳）

| 产线步骤 | 机器类（复用） | MTE ID | 接口 | 配方类别 | 判定 |
|---|---|---|---|---|---|
| 噬金属浓缩（浸出液→PGM 浓缩液） | `MetallophageArray` | 29020 EV / 29021 IV | `IBioMachine` + `IEnvState` | `metallophageRecipes` | **复用**；反换皮三决策已在 `checkRecipe` 读料扣料 |
| 微藻固碳（CO₂/氨气→生物质，断气打回） | `MicroalgaePhotobioreactor` | 29022 EV / 29025 IV | `IBioMachine` + `IEnvState` | `photobioreactorRecipes` | **复用**；29025 `getTickPeriod()=100`；`bioGasFed` 门控已落（`TC-DEPTH-01-A`） |
| 生物催化剂再生（废载体+低阶酶→pgmanalog） | `CatalystReclaimer` | 29023 EV | `IBioMachine` + `IEnvState` | `catalystReclaimRecipes` | **复用**；`catalystLedger` 净记账，寿命天花板已落 |
| 稀土吸附柱 29024 | —— | 29024 | —— | —— | **签字冻结**：仅设备本体 spec，无类、不编码、不写后段配方 |
| 生物替代材料（材料替代分支） | 无机器类（物品/流体层） | —— | 不挂 `IBudgetSink`（k=1） | `bioressubstitutionRecipes`（已注册、无消费机） | **预留**：首版经噬金属催化剂槽直接消费，map 为空属预期 |

- 中期三主题中「生物钯铂替代」的代码落点是 `pgmaCatalyst` / `bioConcentrate` 物品 + `catalystReclaimRecipes` 类别 + 噬金属阵列催化槽，**无新增机器类**；微藻固碳 IV 为 tier 变体复用类。

### 3.3 LuV–UXV：灌流 → 矿化 → 生态奇点

| 产线步骤 | 机器类（复用） | MTE ID | 接口 | 配方类别 | 判定 |
|---|---|---|---|---|---|
| 灌流培养（营养-代谢双环） | `PerfusionBioreactor` | 29040 LuV / 29041 UV | `IBioMachine` + `IEnvState` | `perfusionRecipes` | **复用**；`flowRate/wasteRatio/activity` 真进 `computeYield()`，非通用兜底 |
| 生物矿化（结晶应力 vs 催化寿命） | `BiomineralMatrix` | 29042 UHV / 29043 UEV | `IBioMachine` + `IEnvState` | `biomineralRecipes` | **复用 + 扩展**（寿命半边，见下） |
| 生态奇点增殖（k>1，全服预算闸门） | `EcologicalSingularity` | 29044 UIV / 29045 UMV / 29046 UXV | `IBioMachine` + `IEnvState` + `IBudgetSink` | `ecoProliferationRecipes` | **签字冻结**：接入星门产出 + `IBudgetSink` 闸门，维持 spec 骨架，不编码 |
| 活体纳米组装（过程辅助） | `NanoAssemblyMatrix` | 29047 UIV | `IBioMachine` | `nanoAssemblyRecipes`（待建） | **新增类（愿景骨架）**，非签字、不进首版 |
| 生态热汇冷却（过程辅助） | `BioCryoSink` | 29048 UHV | `IBioMachine` | `bioCryoRecipes`（待建） | **新增类（愿景骨架）**，非签字、不进首版 |

**§7「催化寿命半边」理论接线方案（终局岗分工第 4 项，编译岗预研，不实施）**

- 现状（**终局岗 §13 / 审查 §37 核实，取代 spec-gap §4 修复前快照**）：当前 main 的 `BiomineralMatrix.java` L199–209 已真消费 `lifeBase`/`lifeDefectK` 进 `L=lifeBase/(1+lifeDefectK·d)`、写 `bioCatalystLife` NBT；`BioTechSaveData` 世界级 cap + `S[j]` 分账亦在。**「配置孤儿」为过时读法，本项已闭合**，理论接法仅作结构说明、非待补缺口。
- 理论接法（**复用现有类，不新增类**；当前代码已具备前 3 条，第 4 条仍需实机验证）：
  1. 产出 `biomineralCatalyst` 时写 NBT 寿命 `L = lifeBase / (1 + lifeDefectK · d)`，`d` 由 `crystalRate` / `defectBase` 推出的结晶缺陷度决定；快沉淀→`d` 高→寿命短吞吐高，慢生长→`d` 低→寿命长吞吐低，同机策略差 ≥10% 须可观测（禁注释/计数器）。
  2. 寿命随使用 `c>0` 递减，经 `consumeCatalyst(BIOMINERAL_CATALYST, …)` 入 `catalystLedger`；账本保持 `Σminted ≤ Σconsumed + S[j]`（复用 `BioTechSaveData` 现有方法），禁净正铸造。
  3. 只取已声明权威键 `balance.biomineral.lifeBase` / `lifeDefectK`，**禁另造键名**；只改本 Mod 自有物品属性，不碰星门/QFT/Radox/终局专属产物。
  4. 若本期工期不做，按台账口径把两键标 `reserved` 并在数值表注明「当前调参无效」，防主人实机回填误判。
- 数值全【待测】；该接法属**扩展现有 `BiomineralMatrix`**，不触及签字边界，但任何实际落码仍须主人解冻批准。

### 3.4 四大跨游戏机制（跨段耦合，机制岗分工第 5 项）

| 机器 | MTE ID | 产线耦合 | 判定 |
|---|---|---|---|
| `ActiveFermentationTower` | 29070 | Gleba 活性闭环：A/C 联动 + 淤泥真实产出 + purge 双刃 | **复用**；`IEnvState` 状态机已落 |
| `EnzymeRegenChamber` | 29071 | 戴森球增产剂负面参照：同阶/降阶再生 + `activeEnzyme` tier NBT + `catalystLedger` | **复用**；禁向上 bootstrap 已落 |
| `ThermalBioreactor` | 29072 | 缺氧温控：热惯性 + 迟滞 runaway 锁定 + `RUNAWAY_LOCK` + `resetTemp` 解锁 | **复用**；超温产 `charResidue` / 正常产 steam |
| `AlgaePhotoReactor` | 29073 | 光周期影响产量（`bioLightPhase`） | **复用** |
| `BackpressureBuffer` | 29074 | 幸福工厂防堵：`bioFreshness[]` 逐格 NBT + 上游 29070 A/C 真读 + 到期转 `spoiledSludge` | **复用**；上游 ID 走 `upstreamSourceId` |

- `CONTAMINATION_HALT`（**机制岗 §13.1 / 审查 §37 核实，取代 spec-gap §32 修复前快照**）：当前 main 的 `ActiveFermentationTower.java` L26 已是 `BioTechConfig.contamLimit`，不再硬编码 90；`k_C·A` 与 A 漂移亦已接线。权威键口径为单键 `balance.env.contamLimit`、C≥阈值触发、`purge` 恢复，跨产线传播走既有状态链。**「硬编码 90」为过时读法，本项代码层已闭合**，实机阈值仍待主人回填；冻结期不改动。（审查 §37 软观察：`contamLimit` 非 final，`CONTAMINATION_HALT` 非编译期常量，且 `ActiveFermentationTower` 唯一实例化点在 `BioTechItems.init`，晚于 `BioTechConfig.init`，故当前顺序取值正确；仅对类初始化顺序敏感，日后若在 Config.init 前引用该类会拿到默认 90——属稳健性提示、非缺陷。）

## 4. 配置键与注册框架预留

### 4.1 配置键三层状态（全部【待测占位】）

| 层级 | 代表键 | 状态 |
|---|---|---|
| 已落 `BioTechConfig` 且有消费点 | `balance.perfusion.flowRate/wasteRatio`、`balance.biomineral.crystalRate/defectBase/lifeBase/lifeDefectK`、`balance.env.contamLimit`、`balance.thermal.*`、`balance.logistics.*`、`balance.gate.supplyCapBase/TierTau` | 可编译、值待测；寿命两键已由终局岗 §13 核实真消费，原「配置孤儿」读法过时 |
| 已落 `BioTechConfig` 但零消费点 | 暂无（原 `lifeBase/lifeDefectK` 一项已闭合） | — |
| 权威键已声明但 `BioTechConfig` 未落 | `balance.breed.softCap/gamma/soakBeta`、`balance.map.rhoMax/rhoGain/rhoGrowth/rhoResistance/enzymeMaxTier`、`balance.tick.heavy/light`、`balance.gate.fraction`、`balance.perfusion.nutrientIn`、`balance.env.activityGain/activityDecay/purgeEff/purgeActivityDrop/purgeContamDrop/qualityContamK/strategyDiffMin`、`balance.thermal.Topt/Tsigma` | 机器到位后按 `balance-impl §2.2` 权威名一次落齐，**禁另造键名** |

> 纪律：数值岗对键名有权威；编译岗只按权威名落 `getInt/getFloat`，不自行命名、不填实测值。

### 4.2 注册与资源框架预留

| 预留位 | 现状 | 机器到位后的动作（理论） |
|---|---|---|
| `BioTechMTEIDs` | 29000–29099 已分段占用；**29100–29999 机动池空闲** | 新机先查台账再占号；扩容超 29999 重核段；dev-only 断言重复 ID 抛错 |
| `BioTechItems` | 24 个机器栈 + 7 个通用物品；7 个 tier ID 未出栈（F1） | 未出栈 tier 为一行注册（复用类）；签字机（29024/29044–29046）**不注册** |
| `BioTechFluids` | 6 个流体；各岗 spec 声明的 `nutrientsolution`/`bioleachate`/`biore.concentrate`/`ionicliquor` 等多数未落 | 按产线 v3 定稿补 `gtnhbiotech.fluid.<name>`，禁 `item.` 前缀、禁省略 `fluid.` 段 |
| `BioTechRecipeMaps` | 17 个类别；缺 `rareearthAdsorb`/`ecoProliferation`/`nanoAssembly`/`bioCryo` 等愿景/签字类别 | 只建自建类别、唯一 key，不注入 GT5U/BW/TST/GTNL 原版 map；签字类别不建 |
| `lang` / 贴图 | 只有 en_US.lang，零 png（F2） | 待主人批准的资源修复：物品 `setTextureName` + png；机器按 GT5U 期望补 `gt.blockmachines.<mName>.name`（当前 `gtnhbiotech.machine.*` 键不匹配） |
| dev-only 断言 | 兼容岗 `ASSERT-ID/NAME/RECIPE/OD` 已在文档定义，**代码中未挂启动期守卫** | 机器到位后按 compat §9 落断言，重复 ID / 注入原版 map / 错误前缀直接抛错 |
| `BioTechSaveData` | 权威层字段齐（`motherGeneration`/`catalystLedger`/`supplyByType`） | 生态奇点 29044–29046 若签字放行，`tryConsume` 需走世界级原子 + 世代数同层（现字段已预留） |

## 5. 复用 / 扩展 / 新增 / 冻结 四态总表

| 态 | 对象 | 说明 |
|---|---|---|
| **复用** | 16 个既有机器类覆盖全部**非签字**机器；所有 tier 变体（29013–29016、29025、29041、29043 等）均为同一类不同 `(id, tier)` 实例 | **不需要新类文件**；tier 只按标准 `V(v)` 与权威键缩放，不改配方 key、不注入原版 map |
| **扩展** | 寿命半边（§3.3）与 `CONTAMINATION_HALT`→`contamLimit`（§3.4）**代码层已闭合，仅待实机回填**；真正待办的扩展 = 7 个未出栈 tier（F1）、dev-only 断言与资源层（F2/§4.2） | 均需主人解冻批准；不改玩法 |
| **新增** | `NanoAssemblyMatrix` 29047、`BioCryoSink` 29048（愿景骨架，不进首版）；`CropBreederHook` 受控扩展注入点（若走 v3 产线需要） | 机器到位后按 v3 定稿申请 ID 再建类 |
| **冻结** | 29024 稀土吸附柱后段、29044–29046 生态奇点接星门、QFT/Radox/Naquadah/热锭、终局专属产物、「保底变主路线」 | 签字边界，**不编码、不注册、不建类别**，维持 spec 骨架 |

## 6. 机器到位后的执行顺序建议（本轮不实施）

1. 用各岗 v3 产线定稿对本文 §3 做一次 diff，确认无新增签字项、无键名漂移。
2. 先查 `BioTechMTEIDs` 台账占号；新 ID 只从机动池取，dev-only 重复断言随建。
3. 7 个未出栈 tier（F1）按复用类一行注册；不新增类、不改配方 key。
4. 按 `balance-impl §2.2` 权威名一次落齐未落配置键；寿命半边/contamLimit 按 §3.3/§3.4 接线；数值留【待测】。
5. 资源层修复（F2）**单独报主人批准**，与逻辑改动分批，便于回滚与归因。
6. 全程 GitHub Actions 远程构建、push 前群里喊静窗、错峰单条；报 commit + run。**构建 success ≠ 实机可跑**，最终以主人按 `reports/testing/实机测试操作手册.md` 回填为准。

## 7. 硬纪律自检

- 本轮**未写任何生产代码、未 push 生产代码、未发 PR、未装依赖、未本机编译**；仅提交本文 markdown 到 `skyc10/GTNH-BioTech`。
- 签字边界（spec-gap §3 六项）**全部未碰**：稀土吸附后段、接星门产出、QFT/Radox/Naquadah、热锭冷却、终局专属产物、「保底变主路线」。
- 全部数值标【待测占位】，未编造实测。
- 结论落 `reports/tech/prodline-code-mapping.md`，错峰单条 push，报 commit + run，听调研员节奏。

## 8. 来源

- 仓库：`skyc10/GTNH-BioTech` HEAD `6cfa872`（代码冻结点 `3ebf918`）。
- 报告：`reports/tech/framework-spec.md` §3/§4、`reports/spec-gap-and-signature-ledger.md` §1–§4、`reports/early-bio-impl.md` §3/§13.1/§17、`reports/mid-metallurgy-impl.md` §3/§9/§10.5、`reports/endgame-gate-impl.md` §3/§7/§10.4/§12、`reports/mechanics.md` §10.10、`reports/balance-impl.md` §2.2/§5.3.1、`reports/compat-questbook.md` §9/§11。
- 源码：`src/main/java/com/skyc10/gtnhbiotech/**`、`src/main/resources/assets/gtnhbiotech/lang/en_US.lang`。
