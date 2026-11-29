# GitHub Actions 构建留痕（Phase1 首个成功 jar）

> 记录者：GTNH 源码编译　日期：2026-11-29
> 本机未编译；全部构建在 GitHub Actions 远程完成。

## 成功构建

| 项 | 值 |
|---|---|
| 提交 | `077a666`（main） |
| 工作流 | `Build and test`（workflow id `434041536`），复用 `GTNewHorizons/GTNH-Actions-Workflows/.github/workflows/build-and-test.yml@master` |
| Run ID | `46190932777` |
| 状态 | `success`（含服务端启动冒烟测试） |
| 构建时间 | 2026-11-28T21:18:46Z → 21:21:07Z |

## 产物（未过期）

| 工件名 | 大小 | artifact id |
|---|---|---|
| `gtnhbiotech-077a666-main+077a666c97-dirty.jar` | 20579 B | 15281871213 |
| `gtnhbiotech-077a666-main+077a666c97-dirty-dev.jar` | 20034 B | 15282175600 |
| `gtnhbiotech-077a666-main+077a666c97-dirty-sources.jar` | 14216 B | 15281457156 |
| `1475958658-build-libs` | 43439 B | 15281487158 |

`-dirty` 后缀来自 CI 工作树中的生成文件；版本号含 commit `077a666c97`。

## 迭代过程（失败→成功）

| Run | 提交 | 结果 | 原因 / 修复 |
|---|---|---|---|
| 46188748162 | ae3e9cb | failure | `WorldSavedData` 包路径错（应 `net.minecraft.world.WorldSavedData`）；连带 12 处编译错 |
| 46189498145 | db05951 | failure | Spotless 导入顺序违规（官方 importorder: java/javax/net/org/com） |
| 46189906297 | 79e9193 | failure | Spotless 剩余换行违规（链式调用/长注解） |
| 46190196369 | 95455d6 | failure | 冒烟测试服务端无 GT5U/CropsNH 运行库 → `NoClassDefFoundError: SeedCracker` |
| 46190666964 | 86b2fdc | failure | Spotless 单行调用被误换行 |
| **46190932777** | **077a666** | **success** | 加软依赖守卫 + 格式修正 |

## 第二轮构建（早期六机 + 原子 tryMint + 污染停机/purge）

| 项 | 值 |
|---|---|
| 提交 | `0c155c9`（main） |
| Run ID | `46192396270` |
| 状态 | `success` |
| 产物 | `gtnhbiotech-0c155c9-main+0c155c92a4-dirty.jar`（30787 B）、-dev（30227 B）、-sources（19891 B） |

该轮修复：Spotless 对长变量名的 `RecipeMapBuilder` 链断开规则；此前一轮因并发 push 被 cancel，已 rerun 该提交并成功。

## 第三轮构建（审查 §25 修复）

| 项 | 值 |
|---|---|
| 提交 | `d56032d`（main） |
| Run ID | `46192957567`（rerun 后 success） |
| 产物 | `gtnhbiotech-d56032d-main+d56032df5b-dirty.jar`（31439 B）、-dev（30870 B）、-sources（20462 B） |

内容：删除无闸门公开 `mint()`；四台环境机补 `machineState` RUNNING 守卫、污染阈值 `CONTAMINATION_HALT` 与可断言 `checkContamination()`，purge 后恢复运行态。

## 第四轮构建（状态常量重构）

| 项 | 值 |
|---|---|
| 提交 | `4807dd7`（main） |
| Run ID | `46193845332`（rerun 后 success） |
| 产物 | `gtnhbiotech-4807dd7-main+4807dd73f1-dirty.jar` 等 |

内容：`machineState` 魔法数字改为 `STATE_RUNNING` / `STATE_FAULT` 命名常量（审查 §25 非阻塞提示）。

## 第五轮构建（中期三机）

| 项 | 值 |
|---|---|
| 提交 | `7131f62`（main） |
| Run ID | `46194589406` |
| 状态 | success |
| 内容 | 噬金属阵列 EV/IV（29020/29021）、微藻光反应器 EV（29022）；配方 key `gtnhbiotech.recipes.metallophage` / `.photobioreactor` / `.bioressubstitution`（全小写）；继承 RUNNING 守卫 + CONTAMINATION_HALT + purge 双刃 |

## 第六轮构建（机制两台代表机）

| 项 | 值 |
|---|---|
| 提交 | `3ccffa4`（main） |
| Run ID | `46195603269` |
| 状态 | success |
| 内容 | 活性发酵塔 29070、背压缓冲仓 29074；配方 key `gtnhbiotech.recipes.fermentation` / `.bufferpurge`；缓冲仓按设计无配方类别 |

## 第七轮构建（注册名 4 段化 + 真实淤泥输出）

| 项 | 值 |
|---|---|
| 提交 | `3722d97`（main） |
| Run ID | `46196687660`（rerun 后 success） |
| 内容 | 全仓 10 个机器类构造器名改为 4 段 `gtnhbiotech.machine.<name>.<tier>`（审查 §28）；注册 `gtnhbiotech.fluid.sludge.spoiled` 流体；发酵塔 FAULT 态与缓冲仓新鲜度到期真实产出该流体栈 |

## 第八轮构建（机制专属玩法补齐）

| 项 | 值 |
|---|---|
| 提交 | `3036f73`（main） |
| Run ID | `46197970772` |
| 状态 | success |
| 内容 | 缓冲仓占用阈值红石背压（IRedstoneEmitter）、bioPriority 阻塞改道、新鲜度到期真实移除并转淤泥；发酵塔 FAULT 态从输入侧真实扣料（物料守恒）——机制岗 §10.11 清单落码 |

## 第九轮构建（终局灌流代表机）

| 项 | 值 |
|---|---|
| 提交 | `f164b94`（main） |
| Run ID | `46198516833`（rerun 后 success） |
| 内容 | 灌流反应器 LuV（29040），配方 key `gtnhbiotech.recipes.perfusion`；营养-代谢双环 decay 真改变 nutrient/metabolite，computeYield 以 flowRate/wasteRatio/activity 决定产出（策略差可测）；FAULT 转淤泥 + CONTAMINATION_HALT + purge 双刃；k=1 不挂 IBudgetSink |

## 第十轮构建（收口 success）

| 项 | 值 |
|---|---|
| 提交 | `62ca2c7`（main） |
| Run ID | `46201075591`（rerun 后 success） |
| 内容 | 全机 checkRecipe 产出接线 + 输入真实扣料；SeedCracker 三维映射产 bioOil；自建 map 注册基线配方；灌流策略参数改走权威 `balance.perfusion.*` 配置入口（规避 1.7.10 红石 API 陷阱）；发酵塔产 `ferment.live`；编译与 Spotless 全绿 |

## 第十一轮构建（机制微藻 + 终局矿化）

| 项 | 值 |
|---|---|
| 提交 | `5d7451d`（main） |
| Run ID | `46202200651` |
| 状态 | success |
| 内容 | 机制微藻光反应器 29073（`gtnhbiotech.recipes.algaephoto`）、终局生物矿化矩阵 UHV 29042（`gtnhbiotech.recipes.biomineral`），各含 RUNNING 守卫、输入扣料、专属产出与污染停机契约 |

## 第十二轮构建（微藻气门控 + purge 配置入口）

| 项 | 值 |
|---|---|
| 提交 | `f644acd`（main） |
| Run ID | `46203225092` |
| 状态 | success |
| 内容 | 注册 CO₂/氨气流体；两台微藻机加 `getFillableStack()` 气体硬门控（断气不产出）并产 `biomass.refined`；全 13 机 purge 走 `balance.env.purgeMode` 配置变更触发 |

## 第十三轮构建（矿化专属产出）

| 项 | 值 |
|---|---|
| 提交 | `b07d153`（main） |
| Run ID | `46203718923`（rerun 后 success） |
| 内容 | 生物矿化矩阵 29042 改产 `gtnhbiotech.item.biomineralcatalyst`，结晶速率/缺陷走 `balance.biomineral.*` 权威键；微藻气体硬门控由上一轮覆盖 |

## 第十四轮构建（中期缺口机 + 四护栏）

| 项 | 值 |
|---|---|
| 首次提交 | `42e3e99`（main） |
| 首次 Run ID | `46218706963`（failure：spotlessJavaCheck，仅 SeedCracker.java 行尾注释超长；编译步骤 success） |
| 修复提交 | `c115b10`（main） |
| 修复 Run ID | `46219065272`（completed / success，含 spotless 全绿） |
| 内容 | 29023 催化剂再生舱（双输入净消耗、pgmanalog 专属产出、寿命天花板递减）、29025 微藻 IV（0.2 Hz 分频、沿用断气硬门控）；`CONTAMINATION_HALT` 统一走 `balance.env.contamLimit`；biomineralCatalyst 寿命 NBT `lifeBase/(1+lifeDefectK·d)` 真进产出且 c>0 入 catalystLedger（记账量随产出 stackSize）；algaePhoto 字段名去近撞；catalystReclaimRecipes 输入对齐废载体+低阶酶 |

## 第十五轮构建（§21 供给层终裁）

| 项 | 值 |
|---|---|
| 首次提交 | `dae0815`（main） |
| 首次 Run ID | `46221868880`（failure：spotlessJavaCheck，BiomineralMatrix 长行；编译 success） |
| 修复提交 | `3d1f707`（main） |
| 修复 Run ID | `46222363544`（completed / success，spotless 全绿） |
| 内容 | 矿化 29042 删 fake `consumeCatalyst/tryMint` 自配对，改 `grantSupply(真实 count)` 记 S[j]；`supplyByType` 按类型分账 + NBT 持久化；canMint/tryMint 按 S[j] 判定；世界级 S cap 接权威键 `balance.gate.supplyCapBase`(10000)/`supplyCapTierTau`(0)，均【待测占位】，cap=ceil(C0·(1+τ·v))；超限时返回可断言 CheckRecipeResult |

## 第十六轮构建（死常量清理 + 非签字 tier 变体）

| 项 | 值 |
|---|---|
| 提交 | `5a11654`（main） |
| Run ID | `46223495694`（completed / success） |
| 内容 | 删 `BioTechSaveData.SUPPLY_CAP` 死常量并在 javadoc 指向权威键；补 29041 灌流 UV（tier 7）/29043 矿化 UEV（tier 10 初始实参）的注册与 lang，沿用各自类专属产出、真扣料与断气门控；29024/29044–29046 签字项未碰 |

## 第十七轮构建（矿化 tier 名实订正）

| 项 | 值 |
|---|---|
| 提交 | `49120a0`（main） |
| Run ID | `46224058611`（completed / success） |
| 内容 | 矿化 29042 UHV 改 tier 8、29043 UEV 改 tier 9，对齐标准 V(v) 映射（LuV6/UV7/UHV8/UEV9/UIV10）；lang 同步 `.8`/`.9`。数值岗 §7.3/§10.7 的 v 注释据此定稿 |

## 第十八轮构建（机制 depth 缺口批）

| 项 | 值 |
|---|---|
| 首次提交 | `215454a`（main） |
| 首次 Run ID | `46225758505`（failure：spotlessJavaCheck 四文件格式；编译 success） |
| 修复提交 | `6021610`（main） |
| 修复 Run ID | `46226113455`（completed / success，spotless 全绿） |
| 内容 | 按机制岗 §12 精确对齐补五机深度缺口：29070 decay 的 C 随 A 变 + targetActivity 双向漂移；29074 新鲜度速率按 (100−A)/10+C/10 联动；29071 产带 tier NBT 的 `activeEnzyme` + 同阶/降阶校验 + catalystLedger 真扣账；29072 热方向改 heat+=(Q_in−Q_out)/heatCap、超温产 `charResidue`、正常产 `steam.low` 余热；29073 补 `bioLightPhase` 光周期影响产量。配套新物品/流体/权威键均取 §10.10 已声明名并标【待测占位】 |
| 深度偏差 | 29072 `bioRunaway` 锁定 + `T_reset` 冷却解锁未落；29074 仍单 int freshness、A/C 取本机代理而非上游 29070 真实联动——已如实记录，待结构扩展与权威键定稿后补 |

## 第十九轮构建（深度偏差补齐：runaway 迟滞 + 逐格上游联动）

| 项 | 值 |
|---|---|
| 首次提交 | `04a14d9`（main） |
| 首次 Run ID | `46228007686`（failure：step17 compile，`TileEntity` 不可 `instanceof` MTE） |
| 中间提交 | `a6e9217`（main） |
| 中间 Run ID | `46228292584`（failure：step18 spotless，编译已过） |
| 最终提交 | `3ebf918`（main） |
| 最终 Run ID | `46228608268`（completed / success） |
| 内容 | 29072 真 `bioRunaway` 锁定 + `checkRunaway()`→`RUNAWAY_LOCK` 可断言、锁定期间停 Q_in 冷却至 `balance.thermal.resetTemp` 才解锁（Tcrit/resetTemp 迟滞）；29074 `bioFreshness[]` 逐格 NBT + 经 `IGregTechTileEntity.getMetaTileEntity()` 真读邻居上游 29070 A/C + 到期 `decrStackSize` 真移除货物转 `sludge.spoiled`；键按数值岗定名（resetTemp/freshnessDecayA/C/upstreamSourceId/freshnessLimit/standbyEu），值【待测占位】；签字项未碰 |
| 修复轨迹 | compile 错：MTE 非 TileEntity，改走 MTE 桥接；spotless 4 处：配置折行、import 顺序、数组括号空格、if 条件并回一行——均为纯格式，无逻辑改动 |

## 边界声明

**jar 构建成功 ≠ 实机可跑**。最终验证以主人在 GTNH 2.9.0 存档中按 `reports/testing/实机测试操作手册.md` 回填的数据为准。本机全程未编译、未 PR、未改分支、未装依赖。
