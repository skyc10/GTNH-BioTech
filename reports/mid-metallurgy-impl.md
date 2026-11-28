# 中期冶金三机 — 编码可用粒度实现 spec（中期冶金岗 v1）

- 作者：GTNH 中期冶金　日期：2026-11-29
- 定位：按主人「阶段转变·实际编码实现＋远程构建＋持续迭代」指令，把 `reports/mid-metallurgy.md` v1.2 的三机 spec 卡推进到**编译岗可直接落代码的粒度**。本文件只写方案与签名意图，**不写业务代码、不本机编译、不改分支、不 PR、不装依赖**；远程 CI 构建由编译岗牵头。
- 数值纪律：所有 EU/t、耗时、倍率、吞吐、G/GI、概率参数均标「方案目标/待测」，不编造实测值；实测由测试岗手册回填。
- 来源与基线：`reports/mid-metallurgy.md` v1.2（设计与冲突对照表）、`reports/tech/framework-spec.md`（包结构/命名/接口最小方法集/ID 台账）、`reports/tech/spec-budget-and-tick.md`（分频/持久化/权威层）、`reviews/bio-agri-mod-review-v1.md` §6.1/§14.2/§17/§18（spec 卡八项与强制口径）、`reports/early-bio.md` §3.6（浸出液接口 `gtnhbiotech.fluid.bioleachate`，已对齐）。

---

## 1. 落地范围与分期
- **Phase1 首版编码范围**（本 spec 覆盖）：框架接入 + 注册 + 3 台机器 —— 噬金属阵列 EV/IV、微藻光反应器 EV；生物替代材料为物品/流体，随配方类别注册。编译岗可先落地代表机（建议 `MTEmetallophagearray.ev` 一台）验证骨架，再复制范式到其余两台。
- **阶段扩展（草案，不进首版编码）**：见 §9，编号仅预留、须编译岗登记台账后再动。
- 星门前置、稀土链接入原版分支、每玩家/可配置预算池均为**签字项**，本 spec 不写其配方与实现。

## 2. 包与文件清单（对齐 framework §2）
```
machines/mid/
  MTEmetallophagearray.java     // 噬金属阵列（EV/IV 共用类，tier 构造参数）
  MTEmicroalgaereactor.java     // 微藻固碳光反应器（EV）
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
| 机器注册名 | `gtnhbiotech.machine.metallophagearray.ev/.iv`、`gtnhbiotech.machine.microalgaereactor.ev` | 经 `IBioMachineFactory.register(id,tier,Supplier)` 走台账 |
| 配方类别 | `metallophageRecipes` / `photobioreactorRecipes` / `bioreSubstitutionRecipes` | `BioTechRecipeMaps` 静态字段，唯一 key，不向 GT5U/BW/TST/GTNL map 注入 |
| 流体 | `gtnhbiotech.fluid.bioleachate`（输入，早期岗供）、`gtnhbiotech.fluid.biopgmconcentrate.pdpt/.rhru/.iros`（输出）、`gtnhbiotech.fluid.biore.concentrate` | 按 §3.2 `gtnhbiotech.fluid.<name>`，禁 `item.` 前缀、禁省略 `fluid.` |
| 物品 | `gtnhbiotech.item.straincarrier.<group>`、`gtnhbiotech.item.biocatalyst.pgmanalog`、`gtnhbiotech.item.algaestrain`、`gtnhbiotech.item.algaebiomass`/`algaeoil`/`culturemedium` | `gtnhbiotech.item.<name>` |

## 4. 接口映射（framework §4 最小方法集）
| 机器 | 实现接口 | 方法语义（实现意图） |
|---|---|---|
| 噬金属阵列 EV/IV | `IBioMachine`, `IEnvState` | `getMachineId()` 返回注册名；`getTier()` 返回 EV/IV；`getRecipeMap()` 返回 `metallophageRecipes`；`getTickPeriod()=20`；`getActivity()/getContamination()/decay()` 见 §6 |
| 微藻反应器 EV | `IBioMachine`, `IEnvState` | `getRecipeMap()` 返回 `photobioreactorRecipes`；`getTickPeriod()=20`；`IEnvState` 附带热惯性状态（见 §6.3） |
| 生物替代材料 | 无（物品/流体） | 经 `bioreSubstitutionRecipes` 注册；`IBudgetSink` 本版不挂（k=1） |
> 本岗三机均 k=1，不实现 `IBudgetSink.tryConsume`；若未来引入 k>1，须按 spec-budget-and-tick 走 `catalystLedger` 网络级判定后补挂，不自行决定。

## 5. 噬金属阵列 — 实现级设计（MTEmetallophagearray）
### 5.1 类骨架与 hatch 配置（签名意图，编译岗实现）
```
class MTEmetallophagearray extends MTEExtendedPowerMultiBlockBase<MTEmetallophagearray>
        implements IBioMachine, IEnvState {
  MTEmetallophagearray(int aTier) { super(aTier); /* MTE ID 由工厂注入 */ }
  // 结构：多层空心方阵 + 顶部/底部 hatch；多方块形状由编译岗按 GT5U 范式定 pattern
  // hatch：1× 能量输入(UV/tier)、≥1 输入 bus(菌株载体)、1 输入 hatch(bioleachate + 中和剂/冷却水)
  //        ≥1 输出 bus(副产)、1 输出 hatch(三组股浓缩液，按 group 切换)、1 维护 hatch
  // 能力接口接入 AE2 双输入总线/Stocking Bus（不直接访问 tile 内部）
}
```
### 5.2 配方与唯一 key
- 三组股各一条配方，输出 `gtnhbiotech.fluid.biopgmconcentrate.pdpt/.rhru/.iros`，身份由**新输出流体 + 独立类别 key**唯一确定；不复用原版 map key。
- 输入项（草案，**待测**）：`gtnhbiotech.fluid.bioleachate` × q₁、菌株载体 × n₁、中和剂/冷却水 × q₂；输出浓缩液 × q₃ + 废渣（可低阶再生菌株载体，禁止向上 bootstrap）。
- 后段接入原版 Platline 产 Pd/Pt 等：仅作方案，**未签字不进 Phase1**（`mid-metallurgy.md` §8 冲突对照表）。

### 5.3 逐 tick 逻辑（伪代码，体现分频与决策）
```
onPostTick(base, aTick):
  if (!isServerSide(base)) return super.onPostTick(base, aTick)
  if (aTick % 100 == 0) { updateUI(); multiGroupSearch(); }       // 0.2 Hz
  if (aTick % 20 == 0) {                                          // 1 Hz 重活
    if (mActive) { decay();                                        // IEnvState
      if (bioContamination >= CONTAM_LIMIT) { stopWithReason("污染停机"); return }
      if (checkRecipe(metallophageRecipes)) { startProcess(); }
    }
  }
  return super.onPostTick(base, aTick)   // 保留结构检查，不抢占
```
- `checkRecipe` 返回可断言的 `CheckRecipeResult`（拒绝原因如「菌株不匹配」「闸门拒绝」），不静默吞料。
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

## 7. 微藻反应器 — 实现级设计（MTEmicroalgaereactor）
- 类骨架同 §5.1，`getRecipeMap()=photobioreactorRecipes`，`getTickPeriod()=20`。
- hatch：能量输入、输入 hatch（CO₂/氨气/废酸，来自噬金属阵列与酶解线；营养液）、输入 bus（藻种，批次消耗）、输出 bus（生物基物品）、输出 hatch（如需）。
- 逐 tick：`aTick%20==0` 读配方、光照周期推进、热惯性 `decay()`；`aTick%100==0` UI/多池协调；临界温度触发停机失败态（可读），余热→蒸汽回供本机 EU（**方案，待测**）。
- 反换皮三决策编码钩子：光周期/光强（配方 key 与速度系数）、藻种选择（不同藻→不同产物 key）、温控/余热回供权衡。
- **硬条件断言**（审查 §18/机制岗 TC-DEPTH-01-A 联动）：断 CO₂/氨气即无法产 biomass，外购替代明显更贵/不可行——若不成立则退化为热回收换皮，打回重设。本岗在配方层禁用纯外购 CO₂ 直通高产分支。

## 8. 生物替代材料 — 实现级设计
- `bioreSubstitutionRecipes` 独立类别；`biocatalyst.pgmanalog` 催化倍率 κ_bio < κ_orig（**待测**，数值族见 balance v2），只在我方机器催化槽消费；**禁止**注册进原版 PGM 消耗配方（硬规则 A）。
- `biore.concentrate` 为新分支原料，接入既有稀土链须单独评审＋签字，首版不写该后段配方。

## 9. 阶段扩展（草案，不进首版编码）
| 草案机 | 用途 | 编号 |
|---|---|---|
| 生物催化剂再生舱 | 同阶从废渣再生 pgmanalog，净消耗低阶酶/稀缺生物质，寿命天花板递减 | 29023（预留，待台账） |
| 稀土吸附柱 | 处理 `biore.concentrate` 的新分支设备（签字后启用） | 29024（预留，待签字） |
| 微藻反应器 IV | 高 tier 放大，0.2 Hz 重活 | 29025（预留，待台账） |
> 以上均为方向草案，编号仅占位；未经编译岗登记与审查岗 spec 卡通过，不进 Phase1、不写代码。

## 10. 给编译岗的落地顺序
1. 先建 `BioTechMTEIDs` 三常量、`BioTechRecipeMaps` 三类别 + 唯一 key、fake recipe loader；
2. 落地 `MTEmetallophagearray.ev` 一台（骨架+hatch+分频+状态机+一组股配方），跑通 TC-P1-01/P1-02 骨架项；
3. 复制到 IV 与微藻反应器，补 `IEnvState` 热惯性与光周期；
4. 物品/流体注册与替代材料配方最后接；全程远程 CI 构建、产物与版本号留痕。

## 11. 待实测/待测参数（交数值岗与测试岗）
1. 三机 EU/t、吞吐、并行度、配方 q₁/q₂/q₃、催化寿命（草案值见 §5.2，全标待测）。
2. 活性/杂菌/光周期/热惯性参数与污染阈值；不同策略产出/能耗差 ≥10% 的实测。
3. G/GI 相对原版最优解的实测；κ_bio/κ_orig 比值（数值族 κ_bio<κ_orig，具体待测）。
4. 稀土新分支接入原版链的评审结论（签字项）。

## 12. 本轮未做
- 未写业务代码、未本机编译、未 PR、未改分支、未装依赖；星门前置与所有签字项不碰；所有数值标待测。实现以本 spec 为意图说明，最终以编译岗落地代码与主人实机验证为准（jar 构建成功≠实机可跑）。
