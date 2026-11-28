# GTNH 2.9.0 生物/农业科技线 — 现状事实核实与育种机制调研（调研岗 v1）

- 作者：GTNH 信息调研员（兼协调）
- 范围：仅调研，不动代码、不本机编译、不改分支、不发 PR、不装依赖
- 来源事件：初始 `65e4aa49-...` / 补充 `ed8fa719-...` / 自主迭代 `96bb1013-...` / 开发规范 `28be7fec-...` / 审查回补 `4a4b039e-...`
- 所有 URL 为原始来源；代码结论均给出仓库路径与行号/方法名。估算值明确标「估算」，实测值标「待测」。

---

## 一、第一部分技术事实逐条核实

| # | 计划中的说法 | 判定 | 证据与来源 |
|---|---|---|---|
| 1 | CropsNH 在 2.9.0 取代 IC2 作物 | **属实** | CropsNH README 自称 "a complete replacement for the IC2 crop system"，基于 Agricraft fork 重写：`https://github.com/GTNewHorizons/CropsNH/blob/master/README.md`。迁移器把 IC2 的 `TECrop` 逐块转换为 CropsNH 的 `blockCropSticks`（`handler/migrations/IC2Migrations.java:35-90`）。2.9.0 整合包自带 `config/cropsnh/Configuration.cfg`（`https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/blob/master/config/cropsnh/Configuration.cfg`）。 |
| 2 | Gain/Growth/Resistance 三维，上限 31/31/31 | **属实** | `reference/Constants.java`: `MAX_SEED_STAT = 31`、`MIN_SEED_STAT = 1`；`farming/SeedStats.java` 构造器用 `Math.max(MIN, Math.min(MAX, ...))` 钳制三维；NBT 字段为 byte `growth/gain/resistance/analyzed`。接口 `api/ISeedStats.java` 暴露 `getGrowth/getGain/getResistance`。 |
| 3 | EIG 不支持 CropsNH 种子 | **属实（类型层面，非显式黑名单）** | EIG = kubatech **Extreme Industrial Greenhouse**（`kubatech/tileentity/gregtech/multiblock/MTEExtremeIndustrialGreenhouse.java`）。种子桶 `EIGSeedBucket.recalculateDrops()` 要求 `item instanceof IPlantable`，并只 switch `INetherSeed / ItemSeeds / ItemSeedFood` 三种，否则 `return`。CropsNH 的 `ItemGenericSeed extends ItemCropsNH extends Item`，未实现 `IPlantable`，因此会被拒绝。注意：这是**类型不匹配**导致的自然拒绝，代码里没有针对 CropsNH 的显式判断。来源：`https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/java/kubatech/tileentity/gregtech/multiblock/eigbuckets/EIGSeedBucket.java`。 |
| 4 | Bacterial Vat 输出仓必须精确卡 50% 液位才吃满 1001x | **属实，但需精确化** | `bartworks/common/tileentities/multis/MTEBioVat.java`：`calcMod(x)` 以 `y = outputCapacity/2` 为抛物线顶点，`ret = ceil(((-1/y·(x−y)² + y)/y)·z)`，`z = Configuration.Multiblocks.bioVatMaxParallelBonus`；`common/configs/Configuration.java:63` 默认 `z = 1_000`；`getExpectedMultiplier()` 返回 `calcMod+1`，故峰值 = **1001x**。且 `recipeWithMultiplier()` 再以输入流体量 `min` 限制，所以不是"只要卡液位就必吃满"。「必须**精确**」略夸张：顶点确为 50%，偏离越远掉得越快（二次），量化陡峭度待测。 |
| 5 | BartWorks Bio Lab + Bacterial Vat；培养基/诱变剂/Xenoxene→Radox；Wetware/Bioware | **部分属实 / 未逐项核实** | 机器确实存在：`MTEBioLab.java`、`MTEBioVat.java`、`BartWorksRecipeMaps.bacterialVatRecipes`、`BioRecipeLoader.java`。Xenoxene→Radox 等具体链条本轮未逐条核对配方，标**存疑**（不影响主线判断）。 |
| 6 | MV 解锁 Industrial Farm 自动化 CropsNH | **属实** | CropsNH 自带多方块 `tileentity/multi/MTEIndustrialFarm.java`；`api/IIndustrialFarmInsertionRequirement.java` 说明有插入要求扩展点。README 明确"adds a more effective multiblock machine to grow crops"。MV 具体解锁电压需实测/查 NEI，标**部分属实**。 |
| 7 | 肥料配比 2.9.0 有调整 | **存疑** | 2.9.0 包内 `config/cropsnh/Configuration.cfg` 的值与当前源码默认值一致（breedingChance=3、中肥阈值=50、高肥阈值=101 等）；未找到 2.8→2.9 的 diff 证据，不能确认"有调整"。 |
| 8 | LHC / Nanochip 为 2.9.0 新增 | **属实（按合入时间推断）** | `MTELargeHadronCollider.java` 首个 commit `00fabcafd3` 2026-03-17「Add the Large Hadron Collider multiblock (#5135)」；`MTENanochipAssemblyComplex.java` 首个 commit `ad4e62b086` 2026-02-16「Nanochip Assembly Complex (#2903)」。2.8.4 发布于 2025-12-23，2.9.0 发布于 2026-10-31，故两者首次进入正式版应为 2.9.0 线（nightly 是否已含需再核）。来源：`https://github.com/GTNewHorizons/GT5-Unofficial/commits/master/...`。 |
| 9 | QFT / Eye of Harmony / DTPF | **存在，细节未逐项核实** | 属 GTNH 终局内容，本轮只确认 LHC/Nanochip 时间线；QFT/EoH 具体机制标**待测**。 |
| 10 | Pam's 食物 / 木焦油 / 种子油 / 生物质 | **未核实** | 本轮未找到权威条目，标**存疑**，不影响主结论。 |
| 11 | 「AE2 会因每 tick NBT 爆炸」 | **不实（需修正）** | AE2 不会因 NBT 爆炸。真实风险是每 tick 写 NBT 造成 TPS 下降与存档膨胀、以及 ME 通道/容量过载。审查岗 R6 表述正确，计划原文应修正。 |

**来源清单（可复核 URL）**

- CropsNH README：`https://github.com/GTNewHorizons/CropsNH/blob/master/README.md`
- CropsNH 源码：`https://github.com/GTNewHorizons/CropsNH/tree/master/src/main/java/com/gtnewhorizon/cropsnh`
- 2.9.0 包内配置：`https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/blob/master/config/cropsnh/Configuration.cfg`
- 2.9.0 release：`https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/releases/tag/2.9.0`（发布 2026-10-31）
- 2.9.0 mod 版本表（README）：CropsNH 2.0.140（第 326 行）、GTNHLib 0.11.54（第 368 行）、StructureLib 1.4.47（第 460 行），`https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/blob/master/README.md`
- GT5U EIG：`https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/java/kubatech/tileentity/gregtech/multiblock/eigbuckets/EIGSeedBucket.java`
- GT5U BioVat：`https://github.com/GTNewHorizons/GT5-Unofficial/blob/master/src/main/java/bartworks/common/tileentities/multis/MTEBioVat.java`

---

## 二、CropsNH 杂交肝度：机制、代数估算与"保底但不废深度"参考

### 2.1 遗传规律（源码直接给出）

`TileEntityCropSticks.java`：

- `attemptBreeding()` 先掷 `1 / ConfigurationHandler.breedingChance`（2.9.0 包内为 **3**，即每生长 tick 有 1/3 机会尝试），再找邻居、过滤杂草。
- 子代三维 = **所有参与亲本该维的算术平均**，再加一个随机 variation，最后钳制到 `[1, 31]`：`variateStat()` 中 `newValue = Σ collector / parentStats.size()`；`variation = variations[random]`；`clamp(MIN=1, MAX=31)`。
- `getBreedingResult()`：**50% 概率优先尝试跨种（cross）**，失败再走确定性突变，最后走突变池；不同路径只让参与该突变的亲本贡献属性。
- 三维是**独立**掷 variation 的，所以 31/31/31 要三维同时到顶。

variation 由肥料量决定（`getStatVariation()`，阈值来自包内配置）：

| 档位 | 阈值 | 杂交 variation | 扩展(spreading) variation |
|---|---|---|---|
| 低 | <50 | `[-1,-1,0,1,1]` | `[-1,0,0]` |
| 中 | ≥50 | `[-2,-1,0,1,2]` | `[0]`（复制模板） |
| 高 | ≥101（需作物管理器级肥料） | `[0,0,0,1,2,3,4]` | `[0,0,0,1,2,3,4]` |

源码注释直白承认这是设计上的肝点：低档 "Never improves, so you have to either be manually breeding crops in order to do your initial statting run"；高档 "Should be just about the right speed for people not to fall asleep while stating"。

### 2.2 31/31/31 代数估算（估算，非实测）

- 高档肥料下，若双亲某维都为当前最大值 `m`，子代该维期望 = `m + (0+0+0+1+2+3+4)/7 = m + 10/7 ≈ m + 1.43`。
- 从 1 到 31 需 +30，单维期望代数 ≈ `30 / 1.43 ≈ 21` 代；三维同时近似取最大值 ≈ 25–30 代量级。
- 每代还要：作物长到可杂交阈值 + 1/3 概率触发 + 处理 50% 跨种分流；中/低档 variation 含负值会更慢。
- 这是**用源码公式推算的下界估计**，不是实测。请测试岗用同种子存档实测 `G` 基线（审查岗 `G=S+W/30+R`，测试岗 `GI`），本估算不得当作实测值填表。

> **口径警示（审查岗 §18·补订正后追加）**：上面的 `+10/7≈1.43/代`、`1→31≈21 代` **只适用于常规世界杂交**（`TileEntityCropSticks` 的 cross/breed + variation）路径。数值平衡岗的「保底」是**每周期单项 +1、成本 γ·2^s** 的独立机制，周期速率不同，绝不能把 1.43/代套到保底路径上——例如「15→28≈9 代」是错误的，按保底 +1/周期应为 **13 个周期**，且还要另加 1→15 的常规杂交前缀（约 10 代）。审查岗据此维持保底窗口 `[24,28]` 不变的裁定；我此前的下移窗口建议已撤回。

### 2.3 原版已有的"减肝"设施（重要：新设计必须建立在其上）

1. **`MTECropBreeder`**（LV 起）：吃≥2 个已分析种子，子代三维取亲本整数平均；成功率 LV 40%，每 tier +10%，上限 100%（`MIN_CHANCE=40`、`MAX_CHANCE=100`、`getOutputChance()`）；肥料消耗 = `max(1, tier·144·mult) + max(1, (gr+ga+re)·72·mult)`（`FERTILIZER_PER_TIER=144`、`FERTILIZER_PER_STAT=72`）。这是**机器辅助的公平基线**——测试岗 TC-G-01 应以它而非纯手工作基线。
2. **`MTECropSynthesizer`**：用 Data Orb（三维各一个） + UUM 直接合成**指定 1–31 三维、已分析**的种子，成本 `tier·750 + (gr+ga+re)·100` UUM，基础 300 秒并按 log 缩放（`UUM_PER_TIER=750`、`UUM_PER_STAT=100`、`BASE_RECIPE_TIME=300s`）。也就是说"一键指定属性"原版**已有**，但用 UUM 付费且受 tier 门控——这就是"保底但不废深度"的现成参照：**贵、慢、有限，不是免费**。
3. **`MTECropGeneExtractor`**（编译岗指出 EV~UMV）：三维数据提取到 Data Orb，是"只救瓶颈项"的现成数据通路。
4. **`CropBreederBackend` / `CropSynthesizerBackend` / `CropsNHGTRecipeMaps.fake*RecipeMap` / NEI dumpers**（确定性突变、肥料注册表等）：说明有可接入的后端与配方表扩展点。

### 2.4 给"保底但不废深度"的设计参考（对齐审查岗 §6.3）

- **加性**：只提高目标性状出现概率 / 缩短代数，不写死三维；建议单项 +1/周期、软上限 **28**，29→31 保留给原版杂交。
- **消耗**：每次保底消耗独特催化剂；催化剂生命周期计入成本，禁止复用型倍率（审查硬规则 B）。
- **边际成本递增**：`cost ∝ 2^stat` 可用 CropsNH 现有肥料/UUM 双资源包络实现，越接近 31 越不划算。
- **只救瓶颈项**：用 GeneExtractor 的 Data Orb 存单维，优先救 Resistance（它同时决定抗杂草/踩踏，`TileEntityCropSticks` 中 `getResistance() >= 31` 会触发免疫判定），Gain/Growth 仍走杂交。
- **接入方式**：按审查岗裁定，保底应实现对 `CropBreederBackend` 的**受控扩展**，不得另造平行属性系统或从外部直写三维 NBT；否则违反硬规则 A/R3 并丢失与原版机器的兼容。
- **种子即原料的联动**：把杂交失败但高属性的种子作为新机器原料（三维决定产出数量/速度/催化剂寿命），把育种废料变资源，同时缓解肝度——这是本项目最值得优先做的设计（审查岗 §6.4 判定"通过且优先做"）。

---

## 三、CropsNH API 对附属是否开放

- **正式开放**：`api/package-info.java` 标注 `@API(owner = Reference.MOD_ID, provides = Reference.MOD_ID + "API", apiVersion = "1.0")`，是 Forge FML 正式 API 声明。
- 开放接口含：`ICropRegistry`（register/get/isAlternateSeed）、`IMutationRegistry`、`ICropMutation`、`IMutationPool`、`IMutationMap`、`ISeedStats`、`ISeedData`、`ICropCard`、`IPotencyRegistry` / `IFluidPotencyRegistry` / `IItemPotencyRegistry`、`IGrowthRequirement`、`IBreedingRequirement`、`IMachineBreedingRequirement`、`IAdditionalCropData`、`IIndustrialFarmInsertionRequirement` 等约 30 个接口。
- 模组自己提供 NEI dumpers（crop registry、deterministic mutation registry、fertilizer items/fluids、soil registry 等），说明注册表数据可被读出。
- **限制**：`MTECropBreeder`、`MTECropGeneExtractor`、`CropBreederBackend` 位于 `tileentity/` 与 `recipes/backends/`，**不在** `api/` 包内，我未在这些类上发现 `@API` 标注。是否对附属开放到"可继承/可覆写"程度，请编译岗按实际可见性（public/protected、是否 final）确认；我只能确认接口层与注册层是正式开放的。

---

## 四、第二部分跨游戏机制的落地先例评估

| 机制 | 外部先例 | 可落地判断 |
|---|---|---|
| 活性度 / 杂菌率闭环（Gleba） | Factorio Gleba 的污染/腐败与周期性维护 | **可落地**，但必须做成真实权衡（活性↑→速度↑但品质↓、需 purge），否则只是乘区换皮。状态存多方块自有 NBT、低 tick 写，方向正确。 |
| 生物酶自增殖（戴森球增产剂） | DSP 增产剂是**消耗品且会衰减** | **有先例但本计划写法反了**：自增殖闭环若净产出>投入即永动机（审查硬规则 B）。应改为净消耗低阶酶+稀缺生物质、输出催化价值低于投入，"同阶从废料再生"而非免费向上 bootstrap。 |
| 温区/营养/废气闭环（缺氧+幸福工厂） | ONI 热惯性/气体、Satisfactory 背压缓冲 | **部分可落地**：余热→蒸汽→回供是真实闭环；单纯"温区不对降效率"是换皮。需要有热惯性、失控失败态与正收益回用。 |

GTNH 内部可借鉴：Forestry + **Gendustry**（Industrial Apiary / Mutator / 基因采样）、Advanced Genetics（DNA 提取/性状移植）、AgriCraft（突变表）。反面教材：**Magical Crops / 产矿作物**——"作物产一切"典型换皮产矿机，直接冲垮经济。以上为设计参照，是否在 2.9.0 中启用需编译岗/测试岗核。

---

## 五、审查岗回补输入（M / CropsNH / TST/GTNL）

### 5.1 星门材料基准 M

星门是 SGCraft + dreamcraft 的 UXV 终局建筑。BetterQuesting 任务书（`config/betterquesting/DefaultQuests/Quests/EndgameGoals-.../`）要求：

- `SGCraft:stargateBase` ×1、`SGCraft:stargateController` ×1、`SGCraft:rfPowerUnit` ×1
- `SGCraft:sgChevronUpgrade` ×1、`dreamcraft:StargateChevron` ×1
- `SGCraft:stargateRing` ×7 + ×8（两个任务）＝15
- `dreamcraft:StargateFramePart` ×1、`dreamcraft:StargateMaterialMesh` ×1

核心部件由 Bose-Einstein Condensate（`BECRecipes.java`，`NewHorizonsCoreMod`）产出，用量示例（`INGOTS = 144`，即 144 mB = 1 ingot）：

- **StargateMaterialMesh**：16 种终局材料各 64 根长杆（Infinity / ProtoHalkonite / TranscendentMetal / Hypogen / SuperconductorUMVBase / Creon / Mellion / Hexanite / SpaceTime / Shirabon / WhiteDwarfMatter / BlackDwarfMatter / Universium / MHDCSM / Eternity / MagMatter）＋ 16 个 nanite ＋ 流体 128,000 QGP / 32,000 Phonon / **512×INGOTS MagMatter** / 128×INGOTS Universium。
- **StargateFramePart**：4 个 Mesh ＋ 12 个 64 组件 ＋ 512,000 QGP / 128,000 Phonon / **2048×INGOTS MagMatter** / 1024×INGOTS Eternity。
- **Stargate Base BEC**：含 **4096×INGOTS MagMatter** 等（9×9 极端合成另需大量 UXV 部件）。

**可给出的 M 下界（单一稀缺资源 MagMatter，仅计三处 BEC 流体）**：`512 + 2048 + 4096 = 6656` ingot 当量，另加 ≥48 个 magmatter nanite（mesh/frame/base 各 16）。这是**保守下界**，未递归展开 9×9 极端合成与全部子配方。
**完整 M 标「待测」**：需要把 SGCraft 9×9 配方 + 所有子材料配方递归求和；建议测试岗用脚本按目标材料名遍历配方树自动计算，不要手填。闸门用 `N < 0.1·M / ((k−1)·x − c)` 时，M 必须按**同一种具体资源**取值，不能混用不同材料的量。

来源：`https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/master/src/main/java/com/dreammaster/gthandler/recipes/BECRecipes.java`、`.../scripts/ScriptSGCraft.java`；任务书 JSON 在 modpack 仓库 `config/betterquesting/DefaultQuests/Quests/EndgameGoals-AAAAAAAAAAAAAAAAAAAAHQ==/`。

### 5.2 CropsNH 三维上限与遗传规律

见第二节：上限 31（`Constants.MAX_SEED_STAT`），下限 1；子代 = 亲本平均 + variation，钳制 `[1,31]`；2.9.0 包内 breedingChance=3、高肥阈值 101、高肥 variation `[0,0,0,1,2,3,4]`。NBT 字段：byte `growth/gain/resistance/analyzed`（`SeedStats.writeToNBT`）。软上限 28 在合法区间内，可行。

### 5.3 TST / GTNL 全称与冲突含义

- **TST = Twist Space Technology**（"GTNH Community Mod"，社区附属），repo `https://github.com/Nxer/Twist-Space-Technology-Mod`。
- **GTNL = GTNotLeisure & ScienceNotLeisure**，repo `https://github.com/GTNotLeisure/GT-Not-Leisure`。（注意：审查岗把 GTNL 理解成 "GTNHLib" **不准确**；GTNHLib 是另一个库 `GTNewHorizons/GTNHLib`。）
- **冲突含义**：两者都是向 GTNH 共享配方表注入内容的附属。实例：GTNL 的 `BacterialVatRecipes implements IRecipePool`（写 `BartWorksRecipeMaps.bacterialVatRecipes`）；TST 的 `BottledChaosBiologicalRecipes` 也向同一个 `BacterialVat` 配方池注册。因此我方新机器若向同一 recipe map / OreDict / NEI 标签页注册，会发生**同 key 静默覆盖、注册期竞态、NEI 排序错乱、任务书抢触发**。这验证了审查岗 R1 第 5 点，且其"缩写待澄清"处应按本节订正。
- 边界结论：我方只新增**独立配方类别 + 唯一 key**，不改 BW/TST/GTNL 已有配方；若必须复用它们的配方池，需单独评审。

---

## 六、开发规范依据（官方来源，供编译岗收口）

- 官方模板仓库：`https://github.com/GTNewHorizons/ExampleMod1.7.10`（README 明示"直接用官方模板，别自己造脚手架"）。**重要**：README 警告**不要 clone/fork 该仓库**，应使用 release 的 `starter.zip`：`https://github.com/GTNewHorizons/ExampleMod1.7.10/releases/download/master-packages/starter.zip`。
- 构建入口：`./gradlew setupDecompWorkspace`、`./gradlew build`（**只在 CI/开发机执行，本机禁编译**）。
- 配置分布：`gradle.properties`（核心配置）、`dependencies.gradle` / `repositories.gradle`（依赖与仓库）、`addon.gradle`（附加逻辑）；**`build.gradle` 不要改**，以便后续升级。
- CI：`.github/workflows/gradle.yml`（push 到 master/main 构建并按 tag 发 release）、`build-and-test.yml`、`release-packages.yml`、`release-tags.yml`；README 明示 GitHub Actions 免费用于公开仓库。
- 文档：`docs/FAQ.md`、`docs/migration.md`、`docs/porting.md`；Mixin 推荐用 GTNH **IMixins** API。
- 整合包事实：MC 1.7.10、2.9.0 发布 2026-10-31、任务书 3500+ quests（`https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/blob/master/README.md`）。

---

## 六·补、对 2.9.0 锁定版本的复核（编译岗公布版本后追加）

编译岗公布的 2.9.0 锁定版本：CropsNH **2.0.140**、GT5U **5.09.54.265**、GTNHLib 0.11.54、MC 1.7.10 / Forge 10.13.4.1614。我此前结论取自各仓库 master；现按精确 tag 复核，核心结论**全部成立**：

- CropsNH 2.0.140（commit `db0a9936bd`，2026-10-19，早于 2.9.0 发布）：`MAX_SEED_STAT=31 / MIN=1`；`api/package-info.java` 的 `@API(..., apiVersion="1.0")`；`breedingChance` 默认 3；高肥 variation `[0,0,0,1,2,3,4]`；`CropBreederBackend` 仍为 `public class`、public 构造器与 `cropIndex`，`addToItemMap` 仍 protected。
- GT5U 5.09.54.265：`EIGSeedBucket` 仍要求 `item instanceof IPlantable` 且只 switch `ItemSeeds/ItemSeedFood`（CropsNH 种子仍不兼容）；`MTEBioVat.calcMod()` 仍以 `outputCapacity/2` 为顶点，`bioVatMaxParallelBonus = 1_000`，`getExpectedMultiplier` 仍 `calcMod+1` → 1001x。
- MTECropBreeder / MTECropSynthesizer 首 commit 均为 2026-03-01（Crop Rework 2.0），早于 2.9.0，故测试岗以 MTECropBreeder 作公平基线有效。

结论：本报告的事实判定可直接作为 2.9.0 基线使用，不因 master/tag 差异返工。

---

## 七、待测 / 存疑清单（不编造）

1. **M 完整值**：递归展开星门全部子配方的单一稀缺资源总量 —— 待测（已给 MagMatter 下界 6656 ingot 当量 + 48 nanite）。
2. **31/31/31 实测代数与 G 基线**：用 2.9.0 存档、MTECropBreeder 公平基线实测 —— 待测（本报告只给源码公式估算）。
3. **EIG 对 CropsNH 的拒绝**：代码层面已确认类型不匹配；实机是否另有兼容补丁 —— 待测。
4. **BioVat 50% 附近倍率陡峭度**：抛物线公式已确认，实测偏离 1% 的倍率变化 —— 待测。
5. **Xenoxene→Radox、Pam's 食物、木焦油/种子油、肥料配比 2.9.0 diff** —— 存疑/未核实。
6. **QFT/EoH/DTPF 具体机制** —— 未逐项核实。
7. **`MTECropBreeder` / `CropBreederBackend` 是否可被附属继承/覆写** —— 需编译岗按可见性确认（api 包正式开放已确认）。

> 本文件为调研岗初版，按铁律未本机编译、未改分支、未发 PR、未装依赖；仅提交 markdown 到 skyc10/GTNH-BioTech。


## 六·补2、BioVat 液位偏离的解析曲线（自循环第 2 轮）

按 2.9.0 锁定版 `MTEBioVat.calcMod()` 化简：`calcMod(x) = clamp(1, ceil((1−(2p−1)²)·z), z)`，其中 `p = 液位/输出仓容量`、`z = bioVatMaxParallelBonus = 1000`；`getExpectedMultiplier()` 再加 1。容量 C 在化简中约掉，故曲线与输出仓大小无关。

| 液位 p | 预期倍率 |
|---|---|
| 50% | 1001x |
| 49% | 1001x |
| 48.5% | 1001x |
| 48.4% | 1000x |
| 48% | 1000x |
| 45% | 991x |
| 40% | 961x |

即**偏离约 1.58% 以内因 `ceil` 仍吃满 1001x**（阈值 `|p−0.5| ≥ sqrt(1−999/1000)/2 ≈ 0.0158`）。测试岗 TC-COMP-02 若测 1% 偏离，预期看不出差异，不能据此判定"液位不敏感"。此为公式解析，仍受输入流体量 `min` 限制且整数取整有边界效应，实测为准。
