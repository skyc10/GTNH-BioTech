# 早期生物六机 — 编码可用粒度实现 spec（早期生物岗 v1）

- 作者：GTNH 早期生物　日期：2026-11-29
- 定位：按主人「阶段转变·实际编码实现＋远程构建＋持续迭代」指令，把 `reports/early-bio.md` v1 的六台机器 spec 卡推进到**编译岗可直接落代码的粒度**。本文件只写方案、类名、签名意图与伪代码，**不写业务代码、不本机编译、不改分支、不 PR、不装依赖**；远程 CI 构建由编译岗牵头。
- 数值纪律：所有 EU/t、耗时、倍率、三维系数、G/GI、概率与阈值均标「方案目标/待测」，不编造实测值；实测由测试岗手册回填。
- 来源与基线：`reports/early-bio.md` v1（设计与合规对账）、`reports/tech/framework-spec.md`（包结构/命名/接口最小方法集/ID 台账 §3.1）、`reports/tech/spec-budget-and-tick.md`（分频/持久化/权威层/catalystLedger）、`reviews/bio-agri-mod-review-v1.md` §6.1/§6.3/§6.4/§9/§11/§14.2/§17/§18（spec 卡、种子红线、backend 扩展、网络级审计）、`reports/balance.md` v2.1 §5.3（全服催化剂收支审计表）、`reports/research/GTNH-fact-check-v1.md` §2（遗传规律/原版减肝设施/API 可见性）、`reports/testing/GTNH-测试验证方案.md` v2.1（TC 用例钩子）。

---

## 1. 落地范围与分期
- **Phase1 首版编码范围**（本 spec 覆盖）：框架接入 + 注册 + 2 台代表机 —— `MTEseedcracker.ev`（方向③枢纽、优先做）与 `MTEbreedingaccelerator.lv`（方向②核心）。编译岗可先落地这两台验证骨架（注册/配方类别/分频/状态机/接口），再按同一范式复制到其余四机。
- **阶段扩展（草案，不进首版编码）**：见 §11，编号仅预留、须编译岗登记台账后再动。
- 星门前置、UIV–UXV、每玩家/可配置预算池均为**签字项**，本 spec 不写其配方与实现。

## 2. 包与文件清单（对齐 framework §2）
```
machines/early/
  MTEseedcracker.java          // 种子裂解机（LV/MV/HV 共用类，tier 构造参数）
  MTEcompostfermenter.java     // 堆肥发酵仓（ULV/LV）
  MTEseedsoaker.java           // 浸种台（ULV/LV）
  MTEbreedingaccelerator.java  // 育种加速舱（LV/MV/HV）
  MTEenzymerefinery.java       // 酶解炼制釜（MV/HV）
  MTEbioleachvat.java          // 生物浸出槽（HV）
recipes/early/
  EarlyBioRecipeMaps.java      // 六个自建 RecipeMap + fake recipe loader
  SeedCrackingRecipes.java / CompostRecipes.java / SoakingRecipes.java
  BreedingBoostRecipes.java / EnzymaticRecipes.java / BioleachRecipes.java
registry/                      // 编译岗统一入口，本岗只登记
  BioTechMTEIDs.java           // 29000–29012 常量
api/（编译岗发布，本岗只实现，不新增接口）
  IBioMachine / ISeedProcessor / IBreedingModifier / IEnvState / IBudgetSink
integration/cropsnh/
  CropBreederHook.java         // 受控扩展注入点 + 上游签名漂移基线
```
> 本岗不改 `src/main/java` 现有模板文件；以上为**目标文件清单**，实际创建由编译岗按官方 README 步骤 4 替换包名后进行。

## 3. 注册台账接入（framework §3 / §3.1）
| 对象 | 权威值 | 落位 |
|---|---|---|
| MTE ID（early 子段 29000–29019） | 裂解机 `29000/29001/29002`(LV/MV/HV)、发酵仓 `29003/29004`(ULV/LV)、浸种台 `29005/29006`(ULV/LV)、育种加速舱 `29007/29008/29009`(LV/MV/HV)、酶解釜 `29010/29011`(MV/HV)、浸出槽 `29012`(HV) | `registry/BioTechMTEIDs`，启动期 dev 断言重复 ID 抛错；`29010–29012` 原为中期旧占位号，其已改 29020–29022 释放，仍须 BASE 扫描确认空闲 |
| 机器注册名 | `gtnhbiotech.machine.seedcracker.<tier>` 等六类 | 经 `IBioMachineFactory.register(id,tier,Supplier)` 走台账 |
| 配方类别 | 字段名 `seedCrackingRecipes`/`compostRecipes`/`soakingRecipes`/`breedingBoostRecipes`/`enzymaticRecipes`/`bioleachRecipes` | `BioTechRecipeMaps` 静态字段，唯一 key，不向 GT5U/BW/TST/GTNL map 注入 |
| 配方 key 字面串（权威 `gtnhbiotech.recipes.<name>`） | `gtnhbiotech.recipes.seedcracking`、`gtnhbiotech.recipes.compost`（已落码 `BioTechRecipeMaps.java`）、`gtnhbiotech.recipes.soaking`、`gtnhbiotech.recipes.breedingboost`、`gtnhbiotech.recipes.enzymatic`、`gtnhbiotech.recipes.bioleach`（后四类待编译岗新增，按同格式、勿另造）；purge 类别见 §16.2 | 兼容岗 ASSERT-NAME-04（commit e49410c）按此核对；对齐前不以旧值填断言 |
| 流体（`gtnhbiotech.fluid.<name>`） | `nutrientsolution`、`biogas`、`bioleachate`、`bioethanol`、`lacticacid`、`ligninphenol`、`sugarsolution` | 禁 `item.` 前缀、禁省略 `fluid.`（权威 §3.2，afff269/f0dfd3b） |
| 物品（`gtnhbiotech.item.<name>`） | `bioOil`、`bioProteinMeal`、`bioFiberPulp`、`bioStrainCarrier`、`compost` | 全前缀写法；`early-bio.md` §3.1 的简写以此为准 |

## 4. 接口映射（framework §4 最小方法集）
| 机器 | 实现接口 | 方法语义（实现意图） |
|---|---|---|
| 种子裂解机 | `IBioMachine`, `ISeedProcessor` | `getMachineId()` 返回逻辑 id `gtnhbiotech.machine.<name>`（**非注册名、不受 ASSERT-NAME-03 约束**；审查 1ab48ee3 / compat cad65653 裁定）；构造器注册名另为四段式 `gtnhbiotech.machine.<name>.<tier>`（§3，编译岗须把已落码的 `...tier.<n>` 改为 `...<tier>`）；`getMachineTier()`（已落地代码签名，勿写旧的 tier 取值方法名）；`getRecipeMap()=seedCrackingRecipes`；`getTickPeriod()=20`；`readSeed()` 经 `CropsNHUtils.getSeedData(stack,true)`；`computeOutput(ISeedData)` 按三维算产物 |
| 堆肥发酵仓 | `IBioMachine`, `IEnvState` | `getRecipeMap()=compostRecipes`；`getActivity()/getContamination()/decay()` 见 §7 |
| 浸种台 | `IBioMachine`, `IBreedingModifier` | `register(IMachineBreedingRequirement)` 注入 bias；只改概率分布 |
| 育种加速舱 | `IBioMachine`, `IBreedingModifier` | 同上 + 保底四约束（§6.2）；`getTickPeriod()=20` |
| 酶解炼制釜 | `IBioMachine`, `IEnvState` | `getRecipeMap()=enzymaticRecipes`；酶活性随 `decay()` 衰减 |
| 生物浸出槽 | `IBioMachine`, `IEnvState` | `getRecipeMap()=bioleachRecipes`；活性/污染见 §9 |
> 六机均 k=1，**本版不挂 `IBudgetSink.tryConsume`**；若未来引入 k>1，须按 spec-budget 走 `catalystLedger` 网络级判定后补挂，不自行决定（见 §10）。

## 5. 种子裂解机 — 实现级设计（MTEseedcracker，优先代表机）
### 5.1 类骨架与 hatch（签名意图）
```
class MTEseedcracker extends MTEExtendedPowerMultiBlockBase<MTEseedcracker>
        implements IBioMachine, ISeedProcessor {
  MTEseedcracker(int aTier) { super(aTier); }
  // hatch：1× 能量输入；≥1 输入 bus（仅收已分析 CropsNH 种子，analyzedOnly）；
  //        ≥1 输出 bus（生物基物品）；1 维护 hatch；无流体输出（副产催化剂为固体物品）
}
```
### 5.2 配方与唯一 key
- 一条自建类别配方，身份由**新输出物品 + 独立类别 key**唯一确定；不复用原版 map key。
- 输入：已分析达标性状种子 ×1（**消耗不返还**）；输出：`gtnhbiotech.item.bioOil`/`bioProteinMeal`/`bioFiberPulp` 按三维数量 + 微量 `gtnhbiotech.item.bioStrainCarrier`。产物限生物基，无金属/稀有/星门材料。
### 5.3 逐 tick 逻辑（伪代码）
```
onPostTick(base, aTick):
  if (!isServerSide(base)) return super.onPostTick(base,aTick)
  if (aTick % 100 == 0) { updateUI(); }                     // 0.2 Hz
  if (aTick % 20 == 0) {                                     // 1 Hz 重活
    ItemStack s = peekInputSeed();
    if (s == null) { idle(); return; }
    ISeedData d = readSeed(s);                               // CropsNHUtils.getSeedData, analyzedOnly
    if (d == null) { reject("仅收已分析达标种子"); return; }
    ItemStack[] out = computeOutput(d);                      // 三维→数量/速度/催化寿命
    if (!canInsert(out)) { blockWithReason("输出满/供给链闸门"); return; }
    consumeSeed(); insert(out); markActivity();              // 状态变更才 markDirty
  }
  return super.onPostTick(base,aTick)                        // 保留结构检查
```
> **产出接线审计（自循环补记）**：第5轮落码只读复核发现早期六机均无 `checkRecipe` 覆写、`onPostTick` 仅 `decay()`+`markDirty()`，`computeOutput()` 只定义无调用点——即上述伪码的产出路径未真正落码，机器运行时不产出。审查第5轮"computeOutput 已产出 bioOil"系只核返回值未核接线的假阳性，本岗已更正并报审查/编译岗。落码必须以本伪码为准：1Hz 相位内 `readSeed`→`computeOutput`→`canInsert`→`consumeSeed()+insert`，门控 `state==RUNNING && !isFailed() && checkContamination()成功`；未接产出路径不得认其可跑。

### 5.4 三维映射 → 编码钩子（审查 §6.4 / 测试 TC-SEED-01）
| 属性 | 代码落点 | 单调性 |
|---|---|---|
| Gain | `computeOutput` 数量系数 `ρ_Q·gain`（上限待测，ρ≤0.30 按 §18，只作用最终产出、不与其他倍率连乘） | 单调增 |
| Growth | `getTickPeriod` 有效周期 `τ/(1+ρ_t·growth)`（下限截断） | 单调增（更快） |
| Resistance | `bioStrainCarrier` 产量/寿命系数 `ρ_L·resistance`、污染耐受 | 单调增 |
> 三维间取加法、不互放大；31/31/31 综合增益 ≤1.30×（审查 §18），测试 TC-SEED-01 逐项单调与上限断言。
> **产出路径审计（自循环补记，回应审查 bc87ae52）**：只读复核落码发现 SeedCracker 两处实现偏差——① `produceOutput()` 产通用 `bioProtein × activity/50`，未调 `computeOutput()`（三维映射 Gain→bioOil/数量、Growth→速度、Resistance→催化寿命成了第二个孤儿）；② `checkRecipe()` 不读输入总线、不 `decrStackSize` 扣种子，产出纯由内部状态决定，**违反「消耗不返还种子」硬红线（审查 §6.4）、种子可无限刷、撞硬规则 A**。非数值问题、属玩法与合规缺口。落码须：produceOutput 改调 `computeOutput(readSeed(input))` 按三维产出；checkRecipe 先读已分析种子并扣料（消耗不返还）、门控 RUNNING+未污染+checkContamination。若 Phase1 定位"状态演示不接物料"，须在 spec 显式标注并同步测试调整 TC-SEED-02 预期，不默认放行。

> **修复状态（自循环复核）**：上述产出路径缺口已由编译岗 commit `c6d9ed9` 修复——当前 `SeedCracker.checkRecipe()` 已门控 `RUNNING && !isFailed && checkContamination`、从输入总线读种子、`computeOutput(data)` 按 Gain 产 bioOil、并 `decrStackSize` 扣料（物料守恒）；旧 `produceOutput()` 成未调用孤儿、无害。SeedSoaker/BreedingAccelerator 的 checkRecipe 亦已接输入扣料、无未定义符号。本注记保留作审计轨迹，缺口已闭。

### 5.5 状态存储（spec-budget §2）
- TE NBT 自有键（先 `super.saveNBTData` 再追加）：`bioCatalystLife`、`bioPhase`；仅状态变更写 + `markDirty()`，不每 tick 写（TC-NBT-WRITE）。
### 5.6 种子供给链三闸门（审查 §9）→ 编码落点
- `canInsert` 前检查同 tier 农业种子产出速率 ≥ 满负荷消耗速率（参数待测）；不足差额须流水线自动补齐、不增人工步骤；优先接受杂交失败高属性种子；连续运行 1 小时库存「可控下降」而非归零——不满足则该机不得进 Phase1（TC-SEED-GATE）。

## 6. 育种加速舱 + 浸种台 — 实现级设计（方向②核心）
### 6.1 `CropBreederBackend` 受控扩展落点（审查 §11.2/§14.1）
- `CropBreederHook` 只在既有遗传/杂交流程注入**确定性概率偏置**（提高目标性状 variation 出现概率、缩短代数），最终三维仍由 backend 在合法 [1,31] 计算；**不另造平行属性系统、不外部直写三维 NBT、不依赖 protected `addToItemMap`**（只走 public 入口 `cropIndex`/`containsInput` 等）。
- 降级轨（上游不可继承）：走 `api` 包 `IMutationRegistry`/`IBreedingRequirement`/`IMachineBreedingRequirement`/`IMutationPool` + `MutationRegistry.instance.register/getPossibleDeterministicMutations`（编译岗已复核 public）。两轨都禁直写 NBT。
### 6.2 保底四约束 → 代码（审查 §6.3 / 测试 §9.4）
| 约束 | 代码落点 |
|---|---|
| 加性不替换 | 每周期目标项 +1，软上限 28；29→31 直接拒绝保底、只走原版杂交 |
| 消耗不免费 | 每周期扣 `bioStrainCarrier` ×1（独特、早期不可再生） |
| 边际成本递增 | `cost(s)=γ·2^s`（γ 待测），越近 28 越贵，使 28→31 走杂交更划算；严格劣于 `MTECropSynthesizer` 的成本/耗时/门控不等式按 balance §5.1 窗口 [24,28] 段算 |
| 只救瓶颈项 | bias 默认指向 Resistance；Gain/Growth 仍走杂交 |
### 6.3 浸种台概率偏置（1→24 段减肝，终裁②）
- 种子 + `gtnhbiotech.fluid.nutrientsolution` → 带浸种标记的同批种子（经 `IBreedingRequirement`/`IAdditionalCropData` 记 bias 参数，**非新属性系统、不写三维 NBT**）；提高后续 1→24 段常规杂交命中率（目标 ≤原版同段 70%，TC-BREED-SEEDBED）。
### 6.4 上游漂移基线（TC-UPSTREAM-DRIFT）
- 记录当前 public 签名/字段（`cropIndex`、`containsInput`、构造器等）为基线；上游 CropsNH 版本变更后复测，签名变更按风险上报主管、不自行适配。
### 6.5 状态与 tick
- TE NBT：`bioPhase`、`bioCatalystLife`、`bioTargetStat`；`aTick%20` 重活、1 Hz、状态变更才写；拒绝原因可断言（TC-GATE-REJECT）。

## 7. 堆肥发酵仓 — 实现级设计（MTEcompostfermenter）
- 类骨架 `IEnvState`；hatch：能量、输入 hatch（残渣/杂草/失败种子 + 水 + `nutrientsolution` 少量）、输出 bus（`gtnhbiotech.item.compost`）、输出 hatch（`gtnhbiotech.fluid.biogas`，供能）、维护。
- 逐 tick：`aTick%20` 跑 `decay()`（活性↑→分解快但杂菌↑→肥料品质↓），超污染阈值停机失败态可读；purge 消耗清洁培养基/冷却水降杂菌同时降活性（双刃），策略差 ≥10%（§7 决策钩子）。
- 状态 NBT：`bioActivity`、`bioContamination`、`bioPhase`；参数待测。`compost`/`biogas` 新 key，不污染原版 OreDict `fertilizer`/`crop`。

## 8. 酶解炼制釜 — 实现级设计（MTEenzymerefinery）
- 类骨架 `IEnvState`；`getRecipeMap()=enzymaticRecipes`。
- 输入：纤维浆/残渣 + 低阶酶 + 水/溶剂；输出：`gtnhbiotech.fluid.bioethanol`/`lacticacid`/`ligninphenol`/`sugarsolution`（新生物基平台化学品），不产出与原版重叠的石化前体（除非同 tier 严格更劣）。
- 酶自增殖（反 R2 永动机）：复制严格净消耗低阶酶 + 稀缺生物质、输出催化价值<投入、酶阶 ≤ 机器 tier、同阶从废料再生，**禁止向上 bootstrap**；`aTick%20` 酶活性 `decay()`，参数待测。

## 9. 生物浸出槽 — 实现级设计（MTEbioleachvat，HV）
- 类骨架 `IEnvState`；`getRecipeMap()=bioleachRecipes`。
- 输入：低品位矿/尾矿 + `gtnhbiotech.item.bioStrainCarrier`（噬酸菌）+ 浸出液；输出：`gtnhbiotech.fluid.bioleachate`（中间物，供中期 EV 阵列），同 tier 严格更劣且须前置原版专属材料。
- 禁区：禁止直接产 Naquadah/Naquadria/Neutronium/Radox 及下游；不减星门投入；产率/组分/tier 门控待测，供中期接口锁定（已与中期 v1.2 对齐）。

## 10. 全服催化剂收支审计（审查 §18 必改，本岗六机互供）
- 本岗产线 A/B 互供 `bioStrainCarrier`/酶/biomass，**单台「净消耗」不等于网络净消耗**：必须按 `reports/balance.md` v2.1 §5.3 的 `catalystLedger`（编译岗权威层 WorldSavedData）以网络级 `Σminted / Σconsumed` 判定真净消耗，供测试 `TC-GATE-SUPPLY` 落判；本地 TE `bioCatalystLife` 仅 UI/快速拒绝。
- 本版六机 k=1、不挂 `IBudgetSink`；若未来任一机引入 k>1，须走 `tryConsume` 原子化 + ledger 网络级判定后补挂，不自行决定。

## 11. 阶段扩展（草案，不进首版编码）
| 草案机 | 用途 | 编号（占位，待台账） |
|---|---|---|
| 堆肥发酵仓 MV | 中 tier 放大，0.2 Hz 重活 | 29013 |
| 酶解炼制釜 ULV/LV | 下探早期 tier | 29014/29015 |
| 浸出槽 EV | 中 tier 放大供中期 | 29016 |
> 未经编译岗登记与审查 spec 卡通过，不进 Phase1、不写代码。

## 12. 给编译岗的落地顺序
1. 建 `BioTechMTEIDs` 十三常量、`BioTechRecipeMaps` 六类别 + 唯一 key + fake recipe loader；
2. 先落地 `MTEseedcracker.ev`（骨架+hatch+`ISeedProcessor`+分频+供给链闸门+一组配方），跑通 TC-P1-01/P1-02 骨架项与 TC-SEED-01/02；
3. 再落地 `MTEbreedingaccelerator.lv`（`IBreedingModifier` 受控扩展 + 保底四约束 + 上游漂移基线）；
4. 其余四机按范式复制；物品/流体注册与两产线互供配方最后接；全程远程 CI 构建、产物与版本号留痕。

## 13. 待测参数（交数值岗与测试岗，不编造）
六机 EU/t/耗时/并行度、配方 q、三维系数 ρ_Q/ρ_t/ρ_L（≤0.30）、保底 γ/τ 与窗口 [24,28]、浸种偏置命中率（≤同段 70%）、活性/杂菌/酶活性/污染阈值、不同策略差 ≥10% 实测、种子供给链速率、网络级 catalysts 收支——全标待测，挂 spec 卡后由数值出曲线、测试回填。

### 13.1 配置键对接（避免编译岗另造键名，来源 balance-impl.md §4/§5.1）
> 本岗六机数值槽的**权威配置键**以 `reports/balance-impl.md` 为准，命名 `balance.<域>.<字段>`（域 tier/gate/breed/map/env/thermal），落在 `Config.java` 的 `CATEGORY_BALANCE`；编译岗按此落 `getFloat/getInt/getDouble`，不自行命名。

| 机器 | 对接的权威配置键（balance-impl） | 约束/回填 |
|---|---|---|
| 种子裂解机 | `balance.map.rhoGain/rhoGrowth/rhoResistance`、`baseOutputQ0`、`baseTimeT0`、`carrierYield` | ρ≤0.30、综合≤1.30×，TC-SEED-01/02；`carrierYield` 净产出价值<投入 | 
| 浸种台 | `balance.breed.soakBeta` | 只改概率分布、1→24 段 ≤70%，TC-BREED-SEEDBED |
| 育种加速舱 | `balance.breed.gamma`、`balance.breed.softCap`(=28)、`BREED_WINDOW_LO/HI`(24/28)、`S_CAP_RATIO`(0.70/0.50) | Δ(s)=γ·2^s、24→28 <50%、严格劣于 Synthesizer，TC-BREED-INFERIOR |
| 堆肥发酵仓 / 生物浸出槽 | `balance.env.contamLimit`/`activityFloor`/`contamGain`/`purgeActivityDrop`/`purgeContamDrop`（§4.1.1，commit 6b2ded8） | purge 差 ≥10%、禁星门材料，TC-COMP-* |
| 酶解炼制釜 | `balance.env.*` + `catalystValueRatio`(ρ<1)、`enzymeMaxTier` | 禁 bootstrap、多副流体口容量核，TC-GATE-SUPPLY |
| 全机 EU/t | 配方常量（带 `[0.5,2]·V(v)`），非 Config 键 | balance §5.1【方案目标】，测试实测回填 |

- 上述键为数值岗已定义的权威值；本 spec §5.4/§6.2/§7–§9 的伪代码参数名（ρ_Q/ρ_t/ρ_L、γ、τ 等）为**实现语义名**，落代码时映射到上表配置键，不另设常量。
- 全部默认值标【方案目标/待测】，非实测；实测由测试岗手册回填（§26 入测四步）。

## 14. 待签字项（本 spec 不实现）
星门前置、UIV–UXV 生态奇点/星门辅助、每玩家/可配置预算池——均属重大决定，须主管/主人签字；本 spec 不写其配方与实现。

## 15. 官方开发文档对齐（tick 错峰 + NBT schema，调研岗自循环第 2 轮）
> 来源：`reports/research/official-dev-doc-and-ai-policy.md` §3.1/§3.2（官方 GTNH Dev Doc，commit 48557cb）。本岗六机实现须遵守，非重大决定。

### 15.1 tick 分频错峰（改 §5.3/§6.5/§7–§9 的伪代码）
- 本文各机伪代码写的 `aTick % 20 == 0` / `% 100 == 0` 只表**周期**，落码须加**由机器维度+坐标导出的稳定相位偏移**：`if ((aTick + phase(machine)) % 20 == 0)`；`phase` 取自 `dimensionId`/`x/y/z` 的确定性散列，**不得用首载时间戳**（同区块一起加载会同时重活）。
- 理由：若所有机器都在第 20 tick 重检查，均值好看但该 tick 卡；错峰才有 S2（十台满并行）P95 无持续 >100 ms 尖刺。编译岗在 `IBioMachine.getTickPeriod()` 之外补相位导出工具，测试岗 TPS S0–S4 据此判定。

### 15.2 NBT 持久 schema（改 §5.5/§6.5/§7–§9 的状态键）
- 本岗自有键（`bioPhase`、`bioCatalystLife`、`bioTargetStat`、`bioActivity`、`bioContamination`）落码须按 schema 纪律：
  1. 读时用 `hasKey` + 类型检查区分「缺键」与「存 0」，不能直接用 `getInteger` 缺键返回 0 当默认（可能是想要的另一默认值）；
  2. 先 `super.loadNBTData` / 后追加自有键，避开父类拥有的 key；
  3. 首版即定各键默认值与 **data-version 键**（如 `bioSchemaVersion`）；后续改单位/改名须读旧写新、保留语义不变键，不复用废弃 key。
- 与权威层 `motherGeneration`/`catalystLedger` 同纪律（编译岗 spec-budget），本岗不自定与之冲突的键。

### 15.3 k=1 催化剂审计规则（审查 §21 终裁已下，本岗口径同步）
- 审查岗（标尺 owner）已终裁：硬规则 B 账本闸门改为**非严格不等式** `Σminted ≤ Σconsumed + S`（S=供给层唯一/硬门控来源发放总量、有上限）；净零闭环（minted==consumed、S=0）**通过**，净正来源（minted>consumed+S）拒绝；严格式 `Σconsumed>Σminted` 降为审计告警、不作拒绝闸门；冷启动 `0≤0+0` 天然通过，`externallySeeded` 例外不再需要（S 仍记账用于上限与审计）；拒绝返回可断言 `CheckRecipeResult`、不用 `require()` 抛异常。k>1 另核 `c>0`、`used<N_max`、催化剂只来自供给层 S。
- 本岗六机**全部 k=1、不挂 `IBudgetSink`**（§4/§10），催化剂净零、反永动机性来自种子/生物质净消耗 + 供给层门控——正落在 §21「净零通过」侧，**无需豁免、无需改 §4/§10 的 k=1 口径**。伪代码参数名落码时映射到 balance-impl 权威键（§13.1）。

## 16. IEnvState 污染停机 + purge 恢复契约（审查 §24② 落地）
> 来源：审查 §24（commit 401025f）发现已落码 `decay()` 每 20 tick 无条件 activity--/contamination++、无 purge 入口，机器必然走到活性 0/污染 100 且无法恢复，R4「可读污染停机失败态 + purge 重启」与反换皮「双刃」决策落不了地。本岗三个 IEnvState 机器（发酵仓 §7 / 酶解釜 §8 / 浸出槽 §9）按以下契约落码；测试 TC-DEPTH-01-B / 29070 双刃验收据此判定。

### 16.1 状态机（每台 IEnvState 机共用范式）
```
IDLE → CHECKING → RUNNING → (YIELD | FAULT_CONTAMINATION | FAULT_ACTIVITY) → IDLE
```
- `FAULT_CONTAMINATION`：`contamination >= CONTAM_LIMIT`（`balance.env.contamLimit`，待测）；`FAULT_ACTIVITY`：`activity <= ACT_FLOOR`。两态**必须在机器 UI 可读原因**，且通过 `CheckRecipeResult` 返回明确拒绝原因（如「污染停机，需 purge」/「活性不足，需养菌」），不静默吞料、不硬崩。
- `decay()` **只在 RUNNING 态执行**，且杂菌累积由 `balance.env.contamGain`（k_C）控制、活性变化率同域（均待测），非无条件 `--/++`；到故障态即停 `decay()`，等待玩家干预。

### 16.2 purge 入口（双刃决策的代码落点）
- 每台机在其 `BioTechRecipeMaps` 自建类别下加一条**独立 purge 配方**：字段名 `compostPurgeRecipes`/`enzymePurgeRecipes`/`leachPurgeRecipes`（Java 静态字段，驼峰），对应**权威 key 字面串**（全小写、带 `.recipes.` 段，按 compat `2e888a9` 拼写陷阱口径）分别为 `gtnhbiotech.recipes.compostpurge`/`gtnhbiotech.recipes.enzymepurge`/`gtnhbiotech.recipes.leachpurge`；唯一 key、不注入原版 map，勿按字段名拼 key（否则 ASSERT-NAME-04/TC-REG-06 误报）。玩家投入清洁培养基/冷却水（发酵仓、浸出槽）/低阶酶载体（酶解釜）触发。
- purge 效果（双刃，必须同时成立）：`contamination -= ΔC`（降杂菌）**且** `activity -= ΔA`（连提供速度的活性一起降）——这是原版化工机器没有的权衡决策，满足反换皮检验；ΔA=`balance.env.purgeActivityDrop`、ΔC=`balance.env.purgeContamDrop`（轻/深 purge 按 bioPurgeMode 取不同 Δ），与阈值均标【待测】（§13.1）。
- purge 后状态机 `FAULT_* → CHECKING → IDLE`，恢复须玩家主动投料触发，不自动回满。

### 16.3 与代码/测试的对齐
- 编译岗：按 §16.1/§16.2 给 `IEnvState.decay()` 加状态守卫、给三机各加 purge 配方与拒绝原因枚举；`canMint`/`mint` 的原子化另按审查 §24① 合并为单个 `tryMint(...)`（权威层，本岗 k=1 不直接调用，但账本接口一致性须保留）。
- 测试岗：TC-DEPTH-01-B 的「腐败随 A/C 变化且 purge 可清除恢复」与 29070 双刃验收，在补上 purge 前标「已知缺口、待补后判」，不提前判失败（测试岗已如此记录）。
- 数值岗：权威键已给（balance §4.1.1，commit 6b2ded8）：CONTAM_LIMIT=`balance.env.contamLimit`、ACT_FLOOR=`balance.env.activityFloor`、ΔA=`balance.env.purgeActivityDrop`、ΔC=`balance.env.purgeContamDrop`、k_C=`balance.env.contamGain`，编译岗按此落码不另造键名（均待测）。


## 17. 复工差集核对 + 扩展机补码契约（主管复工指令 2026-11-30，Source Event `bdc3d3eb`）
> 指令原文：「early-bio.md 中未落码机器（29000–29012 段）按框架规范补齐，ID/注册/命名/配置键对齐 framework-spec」。本节先如实做差集、再补真实缺口；只动 markdown，不碰签字项。

### 17.1 差集结果：29000–29012 已是空集（前提订正）
逐 ID 核对已落码 Java（HEAD `2adbdaf`），13 个 ID **全部落码且与 framework-spec 对齐**：

| 机器 | ID（LV/MV/HV…） | `getMachineId()` | `getMachineTier()` | `getTickPeriod()` | checkRecipe 消耗 | 配方 key |
|---|---|---|---|---|---|---|
| SeedCracker | 29000/01/02 | ✓两段式 | ✓（非 `getTier()`） | ✓ | ✓ | `seedcracking` ✓ |
| CompostFermenter | 29003/04 | ✓ | ✓ | ✓ | ✓ | `compost` ✓ |
| SeedSoaker | 29005/06 | ✓ | ✓ | ✓ | ✓ | `soaking` ✓ |
| BreedingAccelerator | 29007/08/09 | ✓ | ✓ | ✓ | ✓ | `breedingboost` ✓ |
| EnzymeRefinery | 29010/11 | ✓ | ✓ | ✓ | ✓ | `enzymatic` ✓ |
| BioleachVat | 29012 | ✓ | ✓ | ✓ | ✓ | `bioleach` ✓ |

- 6 个配方 key 字面串均在 `BioTechRecipeMaps.java` 落地；IEnvState 三机（发酵/酶解/浸出）含 `CONTAMINATION_HALT` 可读失败态 + 消耗，`checkRecipe` 已接线（非孤儿 `computeOutput`，§5.4 缺口已闭合）。
- **订正**：主管指令所述「29000–29012 段未落码」为过时前提；该段差集为空，无需补码。命名软瑕疵：构造器注册名以数字 tier 后缀（如 `gtnhbiotech.machine.compostfermenter.1`）而非 framework-spec §3.2 示例的符号后缀（`.hv`）；ASSERT-NAME-03 正则 `[a-z0-9_]+` 接受数字，**不构成硬失败**，是否统一符号后缀由编译岗定，本岗 spec §3 原式不变。
- 来源：`src/main/java/.../machines/early/*.java`、`registry/BioTechRecipeMaps.java`、`registry/BioTechMTEIDs.java`（HEAD `2adbdaf`）；framework-spec §3.1/§3.2/§4；compat §300（早期 29013–29016 未落常量属 Phase1 范围、非漂移）。

### 17.2 真实早期缺口 = 扩展稿 29013–29016（§11 草案，编码可用化）
早期段真正未落码的是 §11 四台 tier 扩展（均**无签字门**、均为既有 spec 卡的 tier 变体，不新增机制/物品/流体）。给编译岗的补码契约如下；落码与否原属 Phase1 范围决定（compat §300 记为有意延期），本岗只把契约备到「拿去即可编码」粒度；**现已落码，见本节末落地状态注记**：

| 草案机 | MTE ID（新增常量） | 构造器注册名（framework §3.2，四段式） | `getMachineId()`（两段式，沿用基类） | `getMachineTier()` | `getTickPeriod()` | 复用配方 key | 复用配置键（§13.1，按 tier 公式缩放，不新增键） |
|---|---|---|---|---|---|---|---|
| 堆肥发酵仓 MV | `EARLY_COMPOST_FERMENTER_MV=29013` | `gtnhbiotech.machine.compostfermenter.<tier>` | `gtnhbiotech.machine.compostfermenter` | `mTier` | **100**（§11「0.2 Hz 重活」，须按 tier 覆盖基类 20） | `gtnhbiotech.recipes.compost` | `balance.env.*`、`baseOutputQ0/baseTimeT0` |
| 酶解炼制釜 ULV | `EARLY_ENZYME_REFINERY_ULV=29014` | `gtnhbiotech.machine.enzymerefinery.<tier>` | `gtnhbiotech.machine.enzymerefinery` | `mTier` | 20（同基类） | `gtnhbiotech.recipes.enzymatic` | `balance.env.*`、`catalystValueRatio`、`enzymeMaxTier` |
| 酶解炼制釜 LV | `EARLY_ENZYME_REFINERY_LV=29015` | 同上（tier 取 LV） | 同上 | `mTier` | 20 | 同上 | 同上 |
| 生物浸出槽 EV | `EARLY_BIOLEACH_VAT_EV=29016` | `gtnhbiotech.machine.bioleachvat.<tier>` | `gtnhbiotech.machine.bioleachvat` | `mTier` | 20（同基类） | `gtnhbiotech.recipes.bioleach` | `balance.env.*` |

**通用落码约束（四机共用，缺一不可）**：
1. **ID/注册**：先加 `BioTechMTEIDs` 常量（落 early 子段 29000–29019、不与 mid 29020+ 重叠），dev-only ASSERT-ID 重复抛错；注册名四段式，ASSERT-NAME-03 不放宽正则；`getMachineId()` 保持两段逻辑 id，不复制落码里 `...tier.<n>` 五段式缺陷（审查 1ab48ee3）。
2. **接口**：`IBioMachine` 四法齐（`getMachineId/getMachineTier/getRecipeMap/getTickPeriod`），IEnvState 三机（MV 发酵、ULV/LV 酶解、EV 浸出）沿用 §16 状态机 + purge 双刃 + `CONTAMINATION_HALT` 可读失败态，decay 只在 RUNNING 执行。
3. **实体产出/反永动机**：直接复用基类 `checkRecipe`（已接线、有消耗），产物限既有生物基物品/流体（§3 前缀），新 tier 只按 `V(v)` 与 §13.1 权威键缩放，**不新增物品/流体、不改配方 key 字面串、不注入 GT5U 原版 map**。
4. **tick 错峰**：MV 发酵仓 `getTickPeriod()`=100 是 §15.1 相位偏移的载体，须用「维度+坐标确定性散列」导相位，不得首载时间戳；其余三机 20 周期同规。
5. **测试钩子**：兼容岗把它们补进注册/命名断言实例值（ASSERT-ID-01/03、ASSERT-NAME-03/04）；测试岗按既有 TC 模板加 tier 变体用例，数据表留空待主人实机回填。**构建 success ≠ 实机通过**。

> 签字边界：本节四机均不涉及星门前处理、QFT 催化剂、Radox/Naquadah、热锭冷却、终局专属产物、稀土吸附 29024 等签字项；配置键用数值岗已定义权威键，不另设常量。来源：framework-spec §3.1/§3.2/§4、compat-questbook §274/§279/§300、本稿 §11/§13.1/§15/§16、审查 1ab48ee3、HEAD `2adbdaf` 已落码 Java。

> **落地状态更新（自循环补记，Source Event `6d607124` / 编译岗播报 `bc037794`）**：§17.2 四机已由编译岗按本契约落码并构建 success——commit `fe3c3e6` / CI run `46224928003`（29013 MV=tier2 且 `getTickPeriod()`=100 按契约覆盖、29014 ULV=tier0、29015 LV=tier1、29016 EV=tier4；复用既有类专属产出/扣料/状态机，无新增物品/流体/key，lang 与注册名 tier 后缀一致）。审查岗代码层三核通过（tier⇔标准 V(v) 无偏移、MV 分频与维度+坐标相位散列对齐、签字项未碰），兼容 v3.3（commit `b92e15a`）已把 29013–29016 由「扩展稿」更新为已落码。上文「落码与否仍属 Phase1 范围决定、不擅自要求本轮落地」为契约起草时措辞，现该四机已落地，以本注记为准；契约内容（ID/注册/命名/配置键/状态机/分频）不变。构建 success ≠ 实机通过，实测仍待主人按手册回填。

> 按铁律：本文件为编码可用粒度实现方案，未写业务代码、未本机编译、未改分支、未发 PR、未装依赖；仅提交 markdown 到 skyc10/GTNH-BioTech。


---

## 18. 产线理论补充轮 v3 — 端到端节点落地对照（仅文档，不写代码）

> 按主管「产线理论补充阶段」指令，把 §1–§17 的设计转成端到端落地对照；只标复用类/权威配置键/注册约束，不写生产代码、不 push 生产代码。数值【待测占位】；签字边界（29024、29044–29046、QFT/Radox/Naquadah、保底变主路线、终局专属产物）不碰。理论层产线→代码映射另见编译岗 `reports/tech/prodline-code-mapping.md`，本岗不越界。

### 18.1 节点 → 现有类 / 接口 / 权威配置键对照

| 节点 | 复用类与接口 | 新增接入点（均已落码） | 对接权威配置键（§13.1，不新增键） | 备注 |
|---|---|---|---|---|
| N1 种子裂解 | `SeedCracker` + `ISeedProcessor` | 无 | `balance.map.rhoGain/rhoGrowth/rhoResistance`、`baseOutputQ0`、`baseTimeT0`、`carrierYield` | `checkRecipe` 已接线、读三维、消耗种子；ρ≤0.30、`carrierYield` 净价值<投入 |
| N2a 堆肥发酵 | `CompostFermenter` + `IEnvState` | 29013 tier 变体 | `balance.env.contamLimit/activityFloor/contamGain/purgeActivityDrop/purgeContamDrop`、`baseOutputQ0/baseTimeT0` | 29013 `getTickPeriod()=100`，维度+坐标相位散列 |
| N2b 浸种台 | `SeedSoaker` + `IBreedingModifier` | 无 | `balance.breed.soakBeta` | 1→24 段 ≤70%；只改概率分布、不写 NBT |
| N3 育种加速舱 | `BreedingAccelerator` + `IBreedingModifier` | 无 | `balance.breed.gamma`、`balance.breed.softCap`(=28)、`BREED_WINDOW_LO/HI`(24/28)、`S_CAP_RATIO`(0.70/0.50) | 加性不替换/消耗/边际递增/只救瓶颈四约束；严格劣于 Synthesizer |
| N4 酶解炼制釜 | `EnzymeRefinery` + `IEnvState` | 29014/29015 tier 变体 | `balance.env.*`、`catalystValueRatio`(ρ<1)、`enzymeMaxTier` | 下探 ULV/LV；禁免费向上 bootstrap；多副流体口容量核 |
| N5 生物浸出槽 | `BioleachVat` + `IEnvState` | 29016 tier 变体 | `balance.env.*` | 上探 EV；`bioleachate` → mid EV 输入接口锁定；禁星门材料/禁区元素 |

- 不新增物品/流体/配方 key；注册名四段式 `gtnhbiotech.machine.<name>.<tier>`、`getMachineId()` 两段式（framework §3.2），不复制 `...tier.<n>` 五段式缺陷（审查 1ab48ee3）。
- tick 错峰：`(aTick + phase(machine)) % period == 0`，phase 由维度+坐标确定性散列，不得首载时间戳（§15.1）。
- NBT：`hasKey` + 类型检查 + data-version，保留旧键（§15.2）；IEnvState 三机共用 §16 状态机（`CONTAMINATION_HALT` 可读失败态 + purge 双刃 + decay 仅 RUNNING）。
- 全机 EU/t 属配方常量（带 `[0.5,2]·V(v)`）而非 Config 键，【待测】由测试实机回填。

### 18.2 产线级测试钩子（供测试岗铺开，数值留空）

| 节点 | 钩子 / 用例方向 | 数据回填 |
|---|---|---|
| N1 | TC-SEED-01/02（三维单调、种子不返还）、§9 种子供给链三闸门 | 【待测】 |
| N2a | 活性/污染权衡、purge 时机差 ≥10%；29013 分频后重核供给链 | 【待测】 |
| N2b | 浸种维度选择、后续命中率差 ≥10% | 【待测】 |
| N3 | 保底四约束、TC-BREED-BACKEND、TC-UPSTREAM-DRIFT、TC-DEPTH-01 | 【待测】 |
| N4 | 酶阶选择、活性管理、副流体口容量、禁 bootstrap | 【待测】 |
| N5 | 菌株/配比取舍、`bioleachate` → mid EV 接口断言、禁区材料断言 | 【待测】 |

> 按铁律：本节只文档，未写业务代码、未本机编译、未改分支、未发 PR、未装依赖；签字边界未碰。


> **CI 注记**：本轮 §11/§18 首次 push 的 run `46439494788` 因同窗并发 push 被 GitHub Actions 取消（非内容失败）；文档内容不变，以本次重跑 run 为验证结论。
