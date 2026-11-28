# Spec：全服预算闸门（硬规则 B）与低 tick 分频参数

> 作者：GTNH 源码编译　日期：2026-11-29
> 依据：审查岗 §11 裁定（N = 全服/全周目累计，commit e5ccfe8a）、测试岗 v0.8/1.0 用例（2df2333 / 5d64428）。
> 性质：只出方案与参数，不写业务代码、不本机编译。供测试岗对齐 TC-GATE-* / TC-PERSIST-* / TC-TICK-* 预期。

## 1. N 的作用域与三层实现

| 层 | 载体 | 作用 |
|---|---|---|
| 权威层 | **世界级持久计数**（`WorldSavedData`，独立于任何 TE） | 全服/全周目累计 N；每次成功增殖原子累加；拆机重建、多机并联、重启均不回退 |
| 本地层 | 单机 TE 的自有 NBT 字段 | UI 显示 + 快速拒绝，**不得作为唯一上限** |
| 供给层 | 全球唯一/硬门控的催化剂供给 | 第二道独立约束，防催化剂复用导致永动机 |

- 权威层是硬规则 B 成立的前提；若改成"每玩家/可配置预算池"属重大决定，先过主人（审查岗已守住该边界）。
- M（星门材料基准）与 N 必须同种资源，不手填；测试岗 TC-GATE-M-CALC 递归求值。

## 2. 持久化字段（供测试断言）

权威层（WorldSavedData，世界存档键建议 `gtnhbiotech_budget`）：
- `used`：long，已消耗的全服预算；
- `cap`：long = 0.1 × M（硬规则 B 的 10% 红线）；
- `version`：int，便于后续迁移。
- `motherGeneration`：int，**母种世代与 N 同层存 WorldSavedData**（审查 §17 对终局星门岗的必改项 / TC-PERSIST-04）。若只存单机 TE，拆机重建即可刷新世代、绕过供给层第二道约束，故禁止本地化。
- `catalystLedger`：按催化剂类型的**全服收支账**（每类 `minted` / `consumed` 两个 long，随每次配方在权威层原子更新）。审查 §18 对早期生物岗的必改项：多台机器互供菌株载体/酶/biomass 时，**单台净消耗不等于网络净消耗**，k>1 是否真净消耗（c>0）必须以本账判定，不能只看单机 `bioCatalystLife`（后者仅作 UI/快速拒绝）。支撑测试岗 TC-GATE-SUPPLY 扩为网络级审计。

本地 TE（`saveNBTData/loadNBTData` 追加自有键，先 super）：
- `bioTotalProduced`：long，单机累计产出（仅显示/快速拒绝）；
- `bioActivity` / `bioContamination`：int，活性度/杂菌率；
- `bioCatalystLife`：int，催化剂剩余寿命；
- `bioPhase`：int，分频计数初值（见下）。

## 3. 原子化（防多机/多人同 tick 突破上限）

- "检查 N"与"累加 N"必须在**同一方法、同一 tick 内完成**，不允许跨 tick 拆分；
- 世界级数据对象上的该方法需同步/串行化（Minecraft 服务端 tick 主线程串行，但仍需显式保证，禁止异步累加）；
- 拒绝时返回可断言的 `CheckRecipeResult`（测试岗 TC-GATE-REJECT），不静默吞料；
- 剩余预算（cap − used）必须在机器 UI 可读（TC-GATE-UI）。

## 4. 分频参数（供 TC-TICK-01/02）

| 参数 | 值 | 说明 |
|---|---|---|
| 钩子 | `MTEMultiBlockBase.onPostTick(base, aTick)` | 保留 super 调用，不抢结构检查 |
| 重活周期 | `aTick % 20 == 0`（1 Hz） | 配方检查、种子 `ISeedData` 读取、闸门校验、活性度/杂菌率衰减 |
| 重活周期（更重） | `aTick % 100 == 0`（0.2 Hz） | 多作物搜索、跨机器协调、UI 刷新 |
| `bioPhase` 初值 | 0 | 每次开机从 0 起；**不靠断电重启重置预算**（预算在权威层） |
| 超频交互 | 单位时间周期数可能翻倍，但**总量闸门按累计产出而非周期数计** | 测试岗 TC-GATE-OVERCLOCK 验证"分频没变但周期数翻倍"不绕过总量上限 |
| NBT 写入 | 仅状态变更时写 + `markDirty()` | 不每 tick 写；对齐 TC-NBT-WRITE 与 S3 的 AE2 压力场景（真实风险是 TPS/存档膨胀/ME 容量，非"炸 AE2"） |

## 5. 方向②保底的技术落位（双轨，按审查岗 §13④ 定稿）

**首选轨：`CropBreederBackend` 受控扩展**（提高目标性状概率、缩短代数）。
**降级轨：走 CropsNH 正式 `api` 包开放接口**——已核实存在
`api/IMutationRegistry`、`api/IBreedingRequirement`、`api/IMachineBreedingRequirement`、
`api/IMutationPool`、`api/CropsNHMutationPools`；实现侧 `MutationRegistry.instance`
为 public，提供 `register(ICropMutation)`、`getPossibleDeterministicMutations(...)` 等 public 方法。
两轨都**禁止另造平行属性系统、禁止从外部直写三维 NBT**（审查 §11 R3）。

- 扩展点可见性（调研岗 commit e864ffa，编译岗复核）：`CropBreederBackend` / `MTECropBreeder` 是
  `public class`，主要入口与字段 public，附属技术上可访问；但**不在 `cropsnh.api` 包、无 `@API` 标注、
  org 内无第三方先例**，属"可用但无稳定兼容承诺"。因此：
  - 不依赖 protected `addToItemMap`；
  - 记录 `cropIndex` / `containsInput` 等 public 签名为基线（测试岗 TC-UPSTREAM-DRIFT）；
  - 上游签名变更按风险上报协调员，不自行适配。
- **红线收窄（审查 §13②）**："一键满属性"仅在**免费 / 无成本 / 无 tier 门控**时否决；
  原版 `MTECropSynthesizer` 用 Data Orb + UUM 合成指定 1–31 三维种子属付费受限的既有机制，
  不是否决对象。我方保底路线必须**严格劣于 `MTECropSynthesizer`**（测试岗 TC-BREED-INFERIOR）。
- G 基线按原版实际最优解：手工 / `MTECropBreeder` / `MTECropSynthesizer` 三档都测，
  减负幅度按最优档算（测试岗 §15）；21/25–30 代是源码估算，只作 sanity check，不填实测表。

## 6. 未做

- 未写业务代码、未编译、未 PR、未改分支、未装依赖；所有数值以测试实测为准，本 spec 只给字段与参数。
