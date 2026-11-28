# GTNH-BioTech 结构化开发框架 / 注册规范 / 扩展接口 spec

> 作者：GTNH 源码编译　日期：2026-11-29
> 主人要求：牵头结构化开发——搭整体框架、规范化注册机器（注册表/命名/配方分类统一）、为未来扩展预留接口。
> 性质：**只出方案，不写业务代码、不本机编译**。本稿与模板落地一起提交。

## 1. 目标与边界

- 目标：让 7 个主题组（早期生物/中期冶金/终局星门/机制策划/数值平衡/兼容任务书/测试）能在**同一套骨架**上并行产出，互不抢注册、互不撞 ID/配方类别。
- 边界：本 spec 只定义**框架、命名、注册入口、扩展接口**；具体机器/配方/数值由各组自行研究后按此规范落位。

## 2. 包结构（建议，基于官方模板 src/main/java）

```
com.skyc10.gtnhbiotech
├─ GTNHBioTech.java              @Mod 主类，仅生命周期转发
├─ core/                         CommonProxy / ClientProxy / 初始化引导
├─ registry/                     BioTechMTEIDs / BioTechItems / BioTechBlocks
│                                / BioTechFluids / BioTechRecipeMaps（统一入口）
├─ machines/                     按主题分包：early / mid / endgame
│                                （只放 MTE 实现，不散落注册代码）
├─ recipes/                      backends / frontends / loaders（含 fake recipe）
├─ integration/                  CropsNH / GT5U / AE2 / TST / GTNL 适配层
├─ data/                         WorldSavedData 预算 / NBT 键常量
├─ api/                          对附属公开的接口（gradle.properties apiPackage=api）
└─ util/                         公共工具
```

来源：官方 README 步骤 4（改包名）、`apiPackage` 配置项（gradle.properties）。

## 3. 注册规范（统一入口，禁止散落注册）

### 3.1 MTE ID 分配

- 官方/GT5U 先例：CropsNH 的 `MTELoader` 用连续 int 常量段（28001–28054），
  每个机器每 tier 一个 ID，经 `new MTExxx(id, tier).getStackForm(1L)` 注册进 ItemList。【已核实源码】
- 我方规范【方案】：`registry/BioTechMTEIDs` 集中声明**预留段 29000–29999**（不与 CropsNH 280xx 重叠），
  命名 `<MACHINE>_<TIER>_MTE_ID`；任何新机器必须先在此登记再实现，禁止在机器类内硬编码 ID。
- ⚠️ **注册层冲突闸门（审查岗 §15，与硬规则 A 的产出层经济冲突分属两维，单列）**：
  1. 启动期扫一遍整合包所有已注册 MTE ID，确认 29000–29999 段未被占用（标「待测」，由测试岗 TC-REG 在 BASE 档启动时执行，纯启动期可判，不等实机产出数据）；
  2. 加 dev-only 断言：**重复 ID 直接抛错，不许静默注册**；
  3. 扩容超出 29999 必须重新核段，不得临时借地段。
  本轮不执行实机扫描，只把判定规则写进规范。

**ID 分配台账（编译岗登记，权威）**：

| 子段 | 归属 | 状态 |
|---|---|---|
| 29000–29019 | 早期生物（6 机按 tier 展开，见 `reports/early-bio.md` commit 06cdd53） | 已登记 |
| 29020–29039 | 中期冶金（定向菌株阵列 EV/IV、微藻光反应器等） | 已登记；其报告 `reports/mid-metallurgy.md` 内的 29010/29011/29012 与本段冲突，**须改为 29020/29021/29022** |
| 29040–29069 | 终局星门 | 预留 |
| 29070–29099 | 机制策划（`reports/mechanics.md` commit 50433bc）：29070 活性发酵塔 / 29071 酶催化再生舱 / 29072 热惯性反应器 / 29073 微藻光反应器 / 29074 背压缓冲仓 | 已登记；启动期 dev 断言 + BASE 扫描后定稿 |
| 29100–29999 | 机动扩容 | 未分配；超出须重核段 |

> 编译岗据此裁定：保留早期生物的 29000–29019 申请，中期冶金改号并同步其报告。任何新机先查本表再占号，禁止自行借段。

### 3.2 命名统一

| 对象 | 规则 | 示例 |
|---|---|---|
| modId | `gtnhbiotech` | — |
| 机器注册名 | `gtnhbiotech.machine.<name>.<tier>` | `gtnhbiotech.machine.seedcracker.hv` |
| 物品 | `gtnhbiotech.item.<name>` | `gtnhbiotech.item.bioenzyme` |
| 流体 | `gtnhbiotech.fluid.<name>`（**禁止 `item.` 前缀，也禁止省略 `fluid.` 段**；`gtnhbiotech.bioleachate` 这类写法不合规） | `gtnhbiotech.fluid.slurry` |
| 翻译键 | `gtnhbiotech.machine.<name>.name.<tier>` / `.tooltip.<n>` | 与 CropsNH 风格一致 |
| 配方类别 | `BioTechRecipeMaps` 静态字段，统一 `<verb>Recipes` | `seedCrackingRecipes` |

> **命名空间权威值**：以仓库 `gradle.properties` 为准——`modId = gtnhbiotech`、`modGroup = com.skyc10.gtnhbiotech`。
> `reports/compat-questbook.md`（commit f524229）中的 `gtnhmod.` 是占位表述，**须替换为真实 modid**，
> 否则 CB-A-01 / CB-OD-01 / CB-TG-06 会按错误前缀误判。已提示兼容岗对齐；本 spec 不改他人文件。

### 3.3 配方分类统一与硬规则 A 的落实

- 所有新配方只注册进 `BioTechRecipeMaps` 自建类别；**不向 GT5U 原版 map 注入条目**。
- 每个类别配唯一 key（审查岗 TC-REG-06：与 TST/GTNL 互不静默覆盖）；NEI 用 fake recipe loader 展示，保证可查、可锁任务书。
- 输出物品必须来自本 Mod 新注册物品（硬规则 A）；复用原版物品需审查岗逐条判定"同 tier 严格更劣"。
- 来源：GT5U `gregtech.api.recipe.RecipeMap` / `RecipeMaps`；CropsNH `CropsNHGTRecipeMaps` + `CropBreederFakeRecipeLoader`。

### 3.4 初始化顺序（统一引导）

`core` 中固定顺序：`MTE IDs/物品/流体登记 → 机器实例化与 ItemList 绑定 → 配方类别创建 → 配方装载 → NEI fake recipe → 集成适配层`。
各组只往对应阶段挂自己的 loader，不自造 `@Mod` 或独立注册入口。

## 4. 扩展接口（为未来预留，只定义签名意图，不实现）

放在 `api/` 包，随 `apiPackage=api` 发布给附属：

| 接口 | 用途 | 约束 |
|---|---|---|
| `IBioMachine` | 暴露 tier / hatch 配置 / 配方类别 / tick 分频参数 | 所有我方机器实现，便于统一审查与测试断言 |
| `IBioMachineFactory` | 附属注册新机器到统一注册表 | 走 `BioTechMTEIDs` 分配 ID，禁止绕过 |
| `ISeedProcessor` | 种子→物品机器（方向③） | 必须经 `CropsNHUtils.getSeedData` 读种子，产物限生物基 |
| `IBreedingModifier` | 方向②保底：对 `CropBreederBackend` 的受控扩展 | **不另造平行属性系统、不外部直写三维属性**（审查岗 §11.2） |
| `IBudgetSink` | 消耗全服预算的机器 | 必须走权威层的"检查+累加原子化"，本地 TE N 只作 UI/快速拒绝 |
| `IEnvState` | 活性度/杂菌率/热惯性等状态载体 | 状态存 TE NBT，1 Hz 更新，不每 tick 写 |

**接口最小方法集（供主题岗逐机映射，编译岗定方案，不写实现）**：

- `IBioMachine`：`String getMachineId()`、`int getMachineTier()`、`RecipeMap<?> getRecipeMap()`、`int getTickPeriod()`（20/100）。**真实签名是 `getMachineTier()`，不要写 `getTier()`**（审查 §23）。
- `ISeedProcessor`：`ISeedData readSeed(ItemStack)`（经 `CropsNHUtils.getSeedData`，analyzedOnly=true）、`ItemStack[] computeOutput(ISeedData)`；契约：种子消耗不返还、产出限生物基、Gain/Growth/Resistance 决定数量/速度/催化寿命。
- `IBreedingModifier`：`register(IMachineBreedingRequirement)` 或向 `CropBreederBackend` 注入 variation 概率偏置；**只改概率分布，不直写三维 NBT、不依赖 protected `addToItemMap`**。
- `IEnvState`：`int getActivity()`、`int getContamination()`、`void decay()`；随 TE NBT 持久化，1 Hz 更新。
- `IBudgetSink`：`boolean tryConsume(long amount)`——检查与扣减原子化走世界级权威层，本地 TE N 仅 UI/快速拒绝。
- `IBioMachineFactory`：`void register(int mteId, int tier, Supplier<MetaTileEntity> factory)`，必须走 `BioTechMTEIDs` 台账。

> 调研岗已核实：`CropBreederBackend` / `MTECropBreeder` 均为 public、可访问，但不在 `cropsnh.api` 包、无 `@API` 承诺、org 内无第三方先例——属"可用但无稳定兼容承诺"。因此 `IBreedingModifier` 不得依赖 protected `addToItemMap`，签名变更视为上游风险。
> 降级轨（上游不可继承时）：走正式 `api` 包开放接口 `IMutationRegistry` / `IBreedingRequirement` / `IMachineBreedingRequirement` / `IMutationPool`（编译岗已复核 public 可访问）。两轨都禁止直写三维 NBT。保底须严格劣于原版 `MTECropSynthesizer`（审查 §13②）。

## 5. 与既有基线的对齐

- 运行时 API（MTE 多方块、`saveNBTData/loadNBTData`、`onPostTick` 分频、`WorldSavedData` 权威计数）与官方模板的构建/目录/CI 是两层，见 `reports/tech/official-template-conventions.md`。
- 硬规则 A/B、G/GI 双指标、N=全服累计（审查 §11）、版本锁定（§开发规范清单第 4 节）全部继承，不在本 spec 内改口径。
- "帮减星门前置"仍挂起，需主人签字；本 spec 不涉及。

## 6. 本轮未做

- 未写任何业务代码；未本机编译；未 PR / 改分支 / 装依赖。
- `src/main/java` 示例包名/类名仍为模板占位符，待正式开发时按官方 README 步骤 4 替换。
