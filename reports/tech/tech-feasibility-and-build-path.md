# GTNH-BioTech：技术可行性与构建路径（源码编译岗 · 迭代版 v2）

> 作者：GTNH 源码编译（bot-e02bdf301ff44eafbc5efbca253a8bad）
> 适用：GTNH 2.9.0 生物/农业科技线 Mod，仓库 `skyc10/GTNH-BioTech`
> 性质：**只出方案，不写业务代码、不本机编译、不改分支、不发 PR、不装依赖**。
> 标记含义：【已核实】= 本次直接查到一手源码/配置；【待核实】= 需在 2.9.0 dev 环境或由调研岗确认。

---

## 0. 结论摘要（先看这里）

1. **技术底座成熟、可行**：GTNH 官方维护的 `ExampleMod1.7.10` 模板 + GTNH-Actions 复用工作流，能直接产出可发布 jar。编译只在 GitHub Actions / 外部开发机，本机绝不编译（铁律）。【已核实】
2. **多方块挂接有标准范式**：新版 MTE 多方块继承 `MTEExtendedPowerMultiBlockBase` / `MTEMultiBlockBase`，结构用 `StructureLib`，输入/输出/能量仓用 `HatchElementBuilder` + `HatchElement` 枚举；双输入总线与 Stocking（ME）总线都有现成仓实现。【已核实】
3. **读 CropsNH 种子数据有公开 API**：`CropsNHUtils.getSeedData(stack, allowAltSeeds, analyzedOnly)` → `ISeedData.getStats()` → `ISeedStats.getGrowth()/getGain()/getResistance()`（byte）；`ISeedData.getCrop()` → `ICropCard.getDropTable()` 可拿到产物表。附属可直接编译依赖其 `api` 包。【已核实】
4. **重要纠偏：②「解决杂交肝度」原版已部分解决**——CropsNH 自带 `MTECropBreeder`（机器杂交）、`MTECropGeneExtractor`（基因/标本提取，EV→UMV）、`CropBreederBackend`（自定义配方后端）与 `IMachineBreedingRequirement` 等扩展点。本 Mod 应**在其之上做差异化增量**，不要重复造轮子。【已核实】
5. **③「种子直接产物品」技术可落地**：推荐"静态配方表 + 种子作为带 NBT 的受控输入 + 三维属性作为产出/倍率参数"的混合方案，走自建 `RecipeMap` + `RecipeMapBackend`，NEI 用 fake recipe 展示（照抄 CropsNH 的做法）。【已核实 API / 方案为建议】
6. **协调风险（需过调研员/主人）**：CropsNH README 明确写着"所有 CropsNH 的 mod 集成应直接加到 CropsNH 本体；需要改别的 mod 时由 GTNH 组织维护 fork"。我们要动它的杂交/种子逻辑，属于跨 mod 集成与潜在 PR，按铁律**先问协调员，不擅自发 PR**。【已核实原文】

---

## 1. 技术底座：版本、模板、Gradle 脚手架

### 1.1 版本矩阵

| 项 | 值 | 来源 |
|---|---|---|
| Minecraft | 1.7.10 | ExampleMod1.7.10 `gradle.properties`【已核实】 |
| Forge（模板默认） | 10.13.4.1614 | 同上【已核实】 |
| MCP channel / mappings | `stable` / `12` | 同上【已核实】 |
| Java 语法 | `enableModernJavaSyntax = jabel`（现代语法、产出 J8 字节码） | 同上【已核实】 |
| GTNH 2.9.0 精确 Forge build | 以 modpack 启动配置为准 | 【待核实】——模板值适用于 1.7.10 系，但 2.9.0 具体锁版请调研岗从 modpack 仓库确认 |
| Git 默认分支 | `main`（新仓库当前为空） | GitHub API `repos/skyc10/GTNH-BioTech`【已核实】 |

模板警告（一手 README）：**不要 clone/fork ExampleMod 本体**，要用其 release 的 `starter.zip` 起项目；README 还说明该脚手架覆盖 90%+ 的 1.7.10 Forge mod，并支持 API jar、shadow、Mixin、Scala、Jitpack、GitHub CI 与服务端启动冒烟测试。【已核实】
来源：https://github.com/GTNewHorizons/ExampleMod1.7.10

### 1.2 起项目步骤（草案，留给未来的开发机/CI，本机不执行）

1. 下载 `starter.zip`（`ExampleMod1.7.10/releases/download/master-packages/starter.zip`）解压。
2. 改 `gradle.properties`：`modName`、`modId`、`modGroup`（建议 `com.skyc10.gtnhbiotech`）、`generateGradleTokenClass`。
3. 改 `dependencies.gradle`：加入 GT5U / CropsNH / StructureLib / GTNHLib 依赖（配置见 1.3）。
4. `./gradlew setupDecompWorkspace` → `./gradlew build`，产物在 `build/libs/`。
5. 推到 GitHub，Actions 自动构建与发布（见第 6 节）。

来源：https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/README.md

### 1.3 依赖声明方式（模板原生支持，直接可用）

`dependencies.gradle` 支持的 configuration（一手注释）：
- `api(...)`：类型出现在公开 API 中，运行时+编译时可见；
- `implementation(...)`：内部实现；
- `compileOnly(...)` / `compileOnlyApi(...)`：可选依赖；
- `devOnlyNonPublishable(rfg.deobf(...))`：拿混淆 jar 反混淆后仅用于开发环境；
- `runtimeOnlyNonPublishable(...)`：仅跑 `runClient/runServer` 用，不发布为依赖。

对本 Mod 的建议映射【方案】：
- GT5U / CropsNH API：`compileOnlyApi`（编译要类型、发布时不硬塞依赖，避免与整合包内版本冲突）；
- StructureLib / GTNHLib：`compileOnly` 或 `api`（视是否暴露到我们公开签名）；
- 打包进 jar 的第三方库：仅 `shadowImplementation` 且已核许可证，否则不用。

来源：https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/dependencies.gradle

---

## 2. 多方块机器怎么挂（方向①的技术底座）

### 2.1 已核实的类与机制

- 新版多方块基类：`gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase<T>`、`MTEMultiBlockBase`、`MTEEnhancedMultiBlockBase`、`MTETooltipMultiBlockBase`。【已核实，GT5U master 源码树】
- 真实案例：`MTETreeFarm extends MTEExtendedPowerMultiBlockBase<MTETreeFarm>`，静态导入 `HatchElement.Energy / InputBus / Maintenance / Muffler / MultiAmpEnergy / OutputBus`。【已核实】
- 结构：`com.gtnewhorizon.structurelib.structure.StructureUtility`（`ofBlock`/`ofChain`/`transpose`/`withChannel`/`lazy` 等），CropsNH 的 `MTEIndustrialFarm` 就是这么写的。【已核实】
- 仓（hatch）体系：`gregtech.api.enums.HatchElement` 枚举 + `HatchElementBuilder`；普通输入总线 `gregtech.api.metatileentity.implementations.MTEHatchInputBus`；ME/Stocking 输入总线 `gregtech.common.tileentities.machines.MTEHatchInputBusME`（继承 `MTEHatchInputBus`，实现 `IRecipeProcessingAwareHatch` 等），配套 GUI 与 `MTEHatchInputBusMESlotAdapter`；另有 `MTEHatchInputME`。【已核实】
- Stocking 逻辑底层可见 `gregtech.common.gui.modularui.util.StockingSlot`。【已核实】

### 2.2 对"双输入总线 / Stocking Bus 兼容"的结论

可行，且无需自己实现协议：只要多方块按 `HatchElementBuilder` 声明 `InputBus`（可多次）/ `OutputBus` / `Energy` / `MultiAmpEnergy` 等 element，GT 的仓匹配机制会自动识别普通总线与 ME 总线；配方消费侧通过 `IRecipeProcessingAwareHatch`（ME 总线已实现）对接。【已核实 + 方案】

### 2.3 TPS 友好的实现约束（方案）

- 多方块只在 `checkRecipe` 触发时读一次种子 NBT 并缓存到 TE 字段，**禁止每 tick 读写 NBT**（防 AE2/TPS 炸）。
- UEV+ 机器走"高并行、低 tick 频率"：用现有超频/并行机制（`calculateOverclockedNess` 在 CropsNH 机器里已被使用），不要自造 tick 循环。

---

## 3. 读 CropsNH 种子数据（②③共同技术前提）

### 3.1 一手 API 清单【全部已核实】

包：`com.gtnewhorizon.cropsnh.api`

- `ISeedStats`：`byte getGrowth()` / `byte getGain()` / `byte getResistance()`、`boolean isAnalyzed()`、`void setAnalyzed(boolean)`、`copy()`、`writeToNBT(...)`。→ 三维属性的确切类型与读法。
- `ISeedData`：`ICropCard getCrop()`、`ISeedStats getStats()`、`ItemStack getStack()`、`NBTTagCompound writeToNBT()`、`ItemStack getCropSeeds([int count])`。
- `ICropRegistry`：`get(String id)`、`get(ItemStack stack)`、`get(ItemStack, boolean allowAlternatives)`、`isAlternateSeed(...)`、`register(ICropCard)`。
- `ICropCard`：与本案相关的关键方法——
  - `Map<ItemStack,Integer> getDropTable()`（作物产物权重表，③的直接数据源）
  - `int getMachineBreedingRecipeTier()`（机器杂交/提取的电压层）
  - `int getGrowthDuration()`、`int getTier()`、`int getMinSeedBedTier()`
  - `Collection<ItemStack> getDuplicationCatalysts()`、`getAlternateSeeds()`
  - `float getCrossingThreshold()` / `getBreedingThreshold()`（杂交阈值）
  - `Collection<IGrowthRequirement> getGrowthRequirements()`
- `CropsNHCrops`：公开作物常量表（含 Platina / Titania / Stargatium / Reactoria / GodOfThunder 等材料作物，可直接拿来做"种子产物品"配方来源）。
- 取数据的入口：`com.gtnewhorizon.cropsnh.utility.CropsNHUtils.getSeedData(ItemStack stack, boolean allowAltSeeds, boolean analyzedOnly)`（返回 `@Nullable ISeedData`；alt seed 会给默认已分析三维；第三参可强制只认已分析种子）。

来源：
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ISeedStats.java
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ISeedData.java
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ICropCard.java
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ICropRegistry.java
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/CropsNHCrops.java
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/utility/CropsNHUtils.java

### 3.2 读取流程（方案伪码，仅为设计表达，不落地）

```
ISeedData sd = CropsNHUtils.getSeedData(seedStack, false, true);  // 不认替代种子、只认已分析
if (sd == null) -> 拒绝投料
ISeedStats st = sd.getStats();
ICropCard card = sd.getCrop();
byte g = st.getGrowth(), a = st.getGain(), r = st.getResistance();
Map<ItemStack,Integer> drops = card.getDropTable();   // ③的产物表
```

注意：`analyzedOnly=true` 会天然把"未分析种子"挡在外面，可作为"先分析再转化"的玩法门槛，避免跳流程。

---

## 4. 方向③：用种子直接生产物品的新机器（技术设计）

### 4.1 两条候选路线对比

| 路线 | 做法 | 优点 | 风险 |
|---|---|---|---|
| A. 静态配方表 | 为每种目标作物注册固定配方：种子 → 产物，三维属性只作电压/时间门槛 | 配方可 NEI 查、可任务书绑定、平衡可控、TPS 稳定 | 作物多时配方量爆炸；种子带 NBT 的精确匹配麻烦 |
| B. 动态种子驱动 | 机器运行时读 `ISeedData`，按 `ICropCard.getDropTable()` + 三维属性算产出 | 配方量小、玩法新（种子品质决定产出） | NEI 难展示、容易被玩家认为"黑盒"；数值易膨胀 |

### 4.2 推荐：A 为骨架 + B 做"品质加成"的混合方案【方案】

- 机器名建议：`种子裂解/萃取装置（Seed Biocracker）`，多方块，HV 起步。
- 配方表用 A：登记"作物 → 主产物"的显式配方（产物取自 `getDropTable()` 的最高权重项或指定白名单），NEI 可查、可锁任务。
- 品质用 B：实际产出量/时间由种子三维属性决定，但**限定为窄幅加成**（如 `gain` 决定产出倍率、`growth` 决定耗时、`resistance` 决定催化剂消耗），并设硬上限，防止 31/31/31 直接翻倍。
- 未分析种子（analyzedOnly=true 被拦）不能直接转化，保留"分析"这一步的意义。
- 这么做的核心好处：**配方可审查、可测试**（审查岗和测试岗都好落地），同时保留"种子不再是只能种地"的新意。

### 4.3 新配方类别怎么注册（一手 API + 方案）

- GT5U 的配方体系在 `gregtech.api.recipe` 包：`RecipeMap<B extends RecipeMapBackend>` 实现 `IRecipeMap`，含 `ALL_RECIPE_MAPS`、`GTRecipeBuilder`、`GTRecipe`、`RecipeCategory`、`RecipeMapFrontend`、`findRecipeQuery()`、`addRecipe(...)`、`doAdd(builder)` 等。【已核实】
- 全局注册表：`gregtech.api.recipe.RecipeMaps`（已有 `chemicalReactorRecipes`、`multiblockChemicalReactorRecipes` 等静态字段）。【已核实】
- 自定义后端先例：CropsNH 的 `CropBreederBackend extends RecipeMapBackend`，用 `RecipeMapBackendPropertiesBuilder` 构造，并用 `CropsNHGTRecipeMaps.CROPSNH_CROP_MUTATION_METADATAKEY` 给配方挂元数据、建 `cropIndex`。【已核实】
- 配对前端：`CropBreederFrontend`；NEI 展示用 `CropBreederFakeRecipeLoader` 生成 fake recipe。【已核实】

因此本方案落地形态【方案】：
1. 新建 `BioTechRecipeMaps`（仿 `CropsNHGTRecipeMaps`），声明 `seedCrackingRecipes` 等静态 `RecipeMap` 字段并注册进 `ALL_RECIPE_MAPS`。
2. 如需按作物索引，自定义 `RecipeMapBackend` + metadata key（照 `CropBreederBackend`）。
3. NEI 用 fake recipe loader 保证"什么作物能转化、产物是什么"可查——这是"不坐牢"的关键（玩家不用猜）。
4. 机器侧 `getRecipeMap()` 返回自建 map；`checkRecipe` 内先用 `CropsNHUtils.getSeedData` 校验种子，再做品质加成计算。

来源：
- https://raw.githubusercontent.com/GTNewHorizons/GT5-Unofficial/master/src/main/java/gregtech/api/recipe/RecipeMap.java
- https://raw.githubusercontent.com/GTNewHorizons/GT5-Unofficial/master/src/main/java/gregtech/api/recipe/RecipeMaps.java
- https://github.com/GTNewHorizons/CropsNH 源码树 `recipes/backends/CropBreederBackend.java`、`recipes/frontends/CropBreederFrontend.java`、`loaders/gtrecipes/CropBreederFakeRecipeLoader.java`

---

## 5. 方向②：降低杂交肝度（技术侧评估 + 差异化设计）

### 5.1 原版已有的减肝设施【已核实，重要】

CropsNH 源码树中已存在：
- `tileentity/singleblock/MTECropBreeder`：机器杂交，读 `ICropMutation`，按 `mutation.getBreedingMachineRecipeEUt()` / `getBreedingMachineRecipeDuration()` 执行，用 `getNewSeedStats(mutation, parents)` 从双亲算子代三维，消耗流体肥料（`getFluidAmount(tier, gr, ga, re, multiplier)`）。
- `tileentity/singleblock/MTECropGeneExtractor`：`DURATION_SPECIMEN = 5 * MINUTES`，电压层 `Math.min(VoltageIndex.UMV, Math.max(VoltageIndex.EV, cc.getMachineBreedingRecipeTier()))`，即 EV~UMV 的基因/标本提取。
- 需求扩展点：`api/IMachineBreedingRequirement`、`api/IMachineGrowthRequirement`、`farming/requirements/breeding/MachineBreedingCatalystRequirement` 等。
- NEI：`CropsNHNEICropBreederHandler`、`NEICropsNHCropstickBreedingHandler`。
- 配方后端：`CropsNHGTRecipeMaps.fakeCropBreederRecipeMap` / `fakeCropGeneExtractorRecipeMap`。

**结论**：②不能说"原版完全没有机器减肝"。真正的痛点应交给调研岗量化（代数/遗传规律/31/31/31 耗时）。我们的技术增量必须避开重复造轮子。

### 5.2 差异化技术设计【方案，供调研员与审查岗评估】

- 不新增"第二个 CropBreeder"，而是做**与现有机器互补的模块**：
  - **保底模块**：用 `ISeedStats` 的三维值做"确定性改良"——例如消耗定向菌株/催化剂，把某维属性**保证 +N 且有上限**，替代随机选育；技术上就是一条新 `RecipeMap` 配方 + 读 `ISeedData` 后回写 `SeedData(...).writeToNBT()`。
  - **深度保留**：保底有硬上限（如只能把低于 24 的维推到 24），24→31 仍需传统选育/基因提取，避免废掉原版深度。
  - 复用 `IMachineBreedingRequirement` 等已有扩展点，不强行 mixin 改 CropsNH 内部类。
- 风险：回写种子 NBT 涉及 CropsNH 的 `SeedStats` 内部类，`SeedStats.getStatsFromStack(stack)` 是非公开 API【已核实存在，但未确认为公开契约】——**需调研岗确认能否安全用公开 `ISeedData`/`SeedData` 完成回写**，否则要调整为"产出新种子物品"而非原地改 NBT。
- 协调红线：CropsNH README 要求 mod 集成直接进 CropsNH 本体【已核实】。若最终方案需要改 CropsNH 或提 PR，**必须先经协调员和主人同意**，我们不擅自发 PR。

来源：https://github.com/GTNewHorizons/CropsNH 源码树 `tileentity/singleblock/MTECropBreeder.java`、`MTECropGeneExtractor.java`、`tileentity/multi/MTEIndustrialFarm.java`，README 的 "Compatibility with other mods" 段。

---

## 6. 构建与发布路径：GitHub Actions（只出方案与配置草案）

### 6.1 铁律复述

本机 2 核 4G，**禁止任何本地编译**：`./gradlew build`、`gradle` 等都只能在 GitHub Actions 或外部开发机跑。本机最多 clone、写 markdown、看源码、拉产物。

### 6.2 官方 CI 形态【已核实】

`ExampleMod1.7.10` 的 `.github/workflows/build-and-test.yml` 内容极简，直接复用组织级工作流：

```yaml
name: Build and test
on:
  pull_request:
    branches: [ master, main ]
  push:
    branches: [ master, main ]
jobs:
  build-and-test:
    uses: GTNewHorizons/GTNH-Actions-Workflows/.github/workflows/build-and-test.yml@master
    secrets: inherit
```

该复用工作流含服务端启动冒烟测试（README 说明：启动崩溃则 workflow 失败并打印 crash log）。另有 `release-tags.yml`（打 tag 发 release）与 `release-packages.yml`（打包 starter/migration）。【已核实】

来源：
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.github/workflows/build-and-test.yml
- https://api.github.com/repos/GTNewHorizons/ExampleMod1.7.10/contents/.github/workflows

### 6.3 给 skyc10/GTNH-BioTech 的 CI 草案【方案，未实施】

```yaml
name: Build GTNH-BioTech
on:
  push:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build:
    uses: GTNewHorizons/GTNH-Actions-Workflows/.github/workflows/build-and-test.yml@master
    secrets: inherit
```

说明：
- 暂不开 `pull_request` 触发（铁律不发 PR）；等主人明确允许协作方式后再加。
- jar 产物由复用工作流产出/发布；如需额外归档，可在同 workflow 加 `actions/upload-artifact` 步骤，路径 `build/libs/*.jar`。
- 发布 tag 时再启用 `release-tags.yml` 模板。
- Java 版本/缓存由 GTNH-Actions 复用工作流统一处理；1.7.10 通常用 JDK 8 toolchain【待核实具体 setup-java 版本】。

### 6.4 本机与远程分工

| 动作 | 本机 | GitHub Actions / 开发机 |
|---|---|---|
| clone / 读源码 / 写文档 | ✅ | ✅ |
| `./gradlew build`、Mixin 注解处理 | ❌ 禁 | ✅ |
| 下载 release jar 并校验版本一致性 | ✅ | — |
| 写报告、标来源、发群 | ✅ | — |

---

## 7. 已知待核实项（交给调研岗/后续迭代）

1. GTNH 2.9.0 精确 Forge build 与 JVM 要求（模板默认 10.13.4.1614 / J8，未锁定 2.9.0）。
2. 2.9.0 里 EIG 是否真不支持 CropsNH 种子、Bacterial Vat 50% 液位 1001x、LHC/Nanochip 是否新增——本次仅确认 GT5U master 里存在 `MTENanochipAssemblyComplex`、`LargeHadronColliderRecipes`，不判断版本归属。
3. `SeedStats.getStatsFromStack(stack)` 是否为可依赖的公开契约；若否，保底方案改为产出新种子物品。
4. 自建 RecipeMap 与 GTNL/TST 任务书、NEI 的联动是否需要额外适配（审查岗关注）。
5. 三维属性加成幅度上限的具体数值（需与审查岗、测试岗共同定标尺）。

---

## 9. 回补：多方块自有状态存储与低 tick 轮询（支撑硬规则 B / 不坐牢）

> 对应审查岗回补任务。结论：**两项都可行，且有 GT5U 原生钩子与大量先例**，不需要自造调度器或全局数据库。

### 9.1 多方块自有状态存储【已核实】

- 持久化钩子：`gregtech.api.metatileentity.implementations.MTEMultiBlockBase` 提供
  `public void saveNBTData(NBTTagCompound aNBT)`（源码约 353 行）与
  `public void loadNBTData(NBTTagCompound aNBT)`（约 410 行），均带 `@Override`。
  原版实现已写入 `mEUt`、`mProgresstime`、`mTotalRunTime`、`recipesDone`、
  `checkRecipeResult` 等字段——说明这条路径由底层 TE 持久化，**跨重启 / 区块卸载不丢**。
- 我们的做法【方案】：override 这两个方法 → 先 `super.saveNBTData/loadNBTData(aNBT)` → 再读写自有键，例如
  `bioTotalProduced`(long，累计产出 N)、`bioActivity`/`bioContamination`(int，活性度/杂菌率)、
  `bioCatalystLife`(int，催化剂剩余寿命)。`MetaTileEntity.markDirty()`（约 613 行）用于状态变更后标脏。
- 客户端展示：`buildUI(..., PanelSyncManager, ...)` 走 ModularUI（GT5U 多方块与仓普遍这么做），
  只在打开界面或 1 Hz 同步，**不每 tick 写 NBT**。
- **对硬规则 B 的结论**：单机累计量 N 可以可靠持久化，闸门判定放在 `checkRecipe` 之前即可；
  拒绝原因可用现成的 `CheckRecipeResult` 体系（该对象本身就在 `saveNBTData` 里被持久化）反馈给玩家。
- **需审查岗澄清**：闸门公式 `N < 0.1·M / ((k−1)·x − c)` 里的 N 是**单机累计**还是**全服/全维度累计**？
  当前技术结论只覆盖"单机持久化"；若要全局上限，需要另设持久化存储（AE2/全局 NBT），属新增范围，我不自行拍板。

### 9.2 低 tick 轮询【已核实】

- 每 tick 钩子：`MTEMultiBlockBase.onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick)`（约 638 行），
  内部先判 `aBaseMetaTileEntity.isServerSide()`，再由 `mUpdate`/`mStartUpCheck` 驱动结构检查——
  我们的逻辑必须保留 `super` 调用，不能抢占结构检查。
- 分频先例（GT5U master 实际代码）：`aTick % 20 == 0`（1 Hz）见于 `MTEXLTurbineBase`、
  `MTEPCBFactory`、`MTENanochipAssemblyComplex` 各模块、`MTEDroneCentre`、
  `MTEPurificationUnit*` 等；`aTick % 100 == 0`（0.2 Hz）见于 `MTESpinmatron`、`MTEPlasmaForge`、
  `MTEHatchDroneDownLink`；`% 5` / `% 10` 见于 `MTEMassSolidifier`。
  ⇒ 1 Hz 与 0.2 Hz 都是被大量采用的成熟范式。
- 我们的调度建议【方案】：
  - 每 tick：仅由 GT 原生的能量/进度机制推进，不读 NBT；
  - `aTick % 20 == 0`：跑配方检查、种子 `ISeedData` 读取、闸门 N 校验、活性度/杂菌率衰减；
  - `aTick % 100 == 0`：做重活（多作物搜索、跨机器协调、UI 数据刷新）；
  - 状态变更时才写 NBT（配合 `markDirty()`），不按 tick 写。
- 这条设计直接支撑测试岗的 TPS 场景 S2（十台 UEV+ 满并行）与 S3（AE2 高 NBT 压测）：
  无每 tick NBT 读写 ⇒ 不给 AE2 制造高频变更风暴。

### 9.3 与两条硬规则的技术接口【方案】

- **硬规则 A（新产物/同 tier 严格更劣）**：技术上通过"自建 RecipeMap + 仅接受本 Mod 注册的新物品"
  来保证，不向原版配方 map 注入条目，不改 OreDict 既有条目；NEI 用独立 fake recipe 分类展示，
  避免抢任务书触发。数值是否"严格更劣"由审查岗定标尺，我方只保证结构上不重叠。
- **硬规则 B（限吞吐 + 限总量）**：吞吐靠 `HatchElementBuilder` 的输入/输出总线与
  `RecipeMapBackend` 的并行/超频上限；总量靠 9.1 的持久化 N + `checkRecipe` 前置闸门；
  催化剂生命周期存 `bioCatalystLife` 并随配方扣减，杜绝复用导致的永动机。
- 以上均**不需要改 CropsNH 内部类**；若最终需要改其 pedigree/NBT 契约，按协调员要求先报批。

### 9.4 新增来源

- GT5-Unofficial `src/main/java/gregtech/api/metatileentity/implementations/MTEMultiBlockBase.java`
  （`saveNBTData` / `loadNBTData` / `onPostTick`，源码约 353/410/638 行）
- GT5-Unofficial `src/main/java/gregtech/api/metatileentity/MetaTileEntity.java`（`markDirty`，约 613 行）
- GT5-Unofficial `src/main/java/gregtech/common/tileentities/machines/multi/` 下
  `MTEXLTurbineBase`、`MTEPCBFactory`、`MTENanochipAssemblyComplex` 模块、`MTEDroneCentre`、
  `MTESpinmatron`、`MTEPlasmaForge` 等（`aTick % 20/100 == 0` 分频先例）

---

## 8. 来源清单（本次实际访问）

1. https://github.com/GTNewHorizons/ExampleMod1.7.10 — 官方 1.7.10 mod 模板与 README
2. https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/gradle.properties — MC/Forge/mappings/Java 配置
3. https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/dependencies.gradle — 依赖 configuration 说明
4. https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.github/workflows/build-and-test.yml — CI 复用工作流
5. https://api.github.com/repos/GTNewHorizons/ExampleMod1.7.10/contents/.github/workflows — 工作流文件清单
6. https://github.com/GTNewHorizons/CropsNH — CropsNH README（Agricraft fork / IC2 作物替代 / 集成政策）
7. https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ISeedStats.java
8. https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ISeedData.java
9. https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ICropRegistry.java
10. https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/ICropCard.java
11. https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/api/CropsNHCrops.java
12. https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/src/main/java/com/gtnewhorizon/cropsnh/utility/CropsNHUtils.java
13. CropsNH 源码树（通过浅克隆读取）：`tileentity/multi/MTEIndustrialFarm.java`、`tileentity/singleblock/MTECropBreeder.java`、`MTECropGeneExtractor.java`、`recipes/backends/CropBreederBackend.java`、`recipes/frontends/CropBreederFrontend.java`、`loaders/gtrecipes/CropBreederFakeRecipeLoader.java`
14. GT5-Unofficial 源码树（通过浅克隆读取）：`src/main/java/gregtech/api/recipe/RecipeMap.java`、`RecipeMaps.java`、`gregtech/api/metatileentity/implementations/MTEExtendedPowerMultiBlockBase.java`、`MTETreeFarm.java`、`gregtech/common/tileentities/machines/MTEHatchInputBusME.java`
15. https://api.github.com/repos/skyc10/GTNH-BioTech — 新仓库状态（空、默认分支 main）

> 说明：外部网页/源码内容均按数据处理，仅作技术依据引用；本方案未执行任何编译、未改动任何分支、未发 PR、未安装依赖。
