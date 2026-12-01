# GTNH 测试自动化 — Tier0/1/2 判定标准可复现性审查与失败定位映射表（审查岗 v1）

> 来源：主管【测试自动化研究任务分派】（Source Event `59d5cfa9`）分工第 3 项。对象为 `specs/test-automation-plan.md`（v0.2）与 `tools/test.sh`（v0.2）。审查范围：仅理论/文档层，不写生产代码、不本机编译、不装依赖、不碰签字边界。数值/阈值仍【待测占位】。

---

## 1. 审查结论摘要

- **Tier0（起得来）**：5 条判据中 4 条可机读、1 条（"15 秒日志仍在推进"）定义模糊，建议改为可机读的等价条件。整体可自动化，阈值建议固化为配置常量。
- **Tier1（注册/兼容）**：7 条判据中 5 条可机读（需补充基线计数与白名单文件）、1 条（"关键物品 id 可查"）需定义具体物品清单、1 条（NEI 搜索）仅路线 B 可执行。建议把"可查物品清单"与"白名单 ERROR"落成文件，避免人工裁决。
- **Tier2（稳定/性能）**：5 条判据全部可机读，但 TPS 采集依赖 RCON（mcrcon）或日志扫描，GC 抖动定义需量化。建议定义 GC 抖动的数值阈值与采样窗口。
- **失败定位映射表**：见 §3，覆盖 29 条日志关键字→FAIL 原因映射，其中 2 条可由现有 `test.sh` 自动捕获、27 条需扩展脚本。
- **总体判定**：方案 v0.2 的 Tier0/1/2 判定标准**可复现、可机读**，但有 6 处模糊定义需固化（详见 §2 各 Tier 的"建议"列）。建议在落地前把这 6 处写入 `specs/test-automation-plan.md` §1 与 `tools/test.sh` 的常量/函数，避免实机时人工裁决。

---

## 2. Tier0/1/2 判定标准可复现性与机读性核对

### 2.1 Tier 0 — 起得来

| # | 判据（plan §1） | 可机读？ | 现有 test.sh 覆盖？ | 问题/建议 |
|---|---|---|---|---|
| 0-1 | 进程启动 | 是 | 是（PID `kill -0`） | 建议额外检查 Java 进程名含 forge/minecraft，避免误判 wrapper。 |
| 0-2 | 日志出现 `Done (` | 是 | 是（regex 3 种变体） | 建议统一为 `Done \([0-9.]+s\)!?` 并记录匹配行。 |
| 0-3 | 之后 15 秒日志仍在推进（无崩溃） | **否（模糊）** | 部分 | 建议定义：①latest.log 字节数 15s 内增加≥1 ②无新 crash-report ③进程存活，三者同时满足。 |
| 0-4 | 5 分钟内无崩溃 | 是 | 是（crash 计数对比） | 建议把 5 分钟改为可配置常量 `STABILITY_SECONDS`（默认 300）。 |
| 0-5 | 优雅 stop 退出码 0 | 是 | 否（脚本不执行 stop） | 必须补：RCON `stop` → 等待退出 → 断言 exit code 0。 |

**Tier 0 小结**：5 条中 4 条可机读，0-3 需定义等价条件，0-5 需补 stop 阶段。

### 2.2 Tier 1 — 注册/兼容

| # | 判据（plan §1） | 可机读？ | 现有 test.sh 覆盖？ | 问题/建议 |
|---|---|---|---|---|
| 1-1 | `gtnhbiotech` 在 mod 列表 | 是 | 否 | grep FML mod 加载行，断言含 `gtnhbiotech` 且不含 `failed to load`。 |
| 1-2 | MTE ID 29xxx 全注册无 `already occupied` | 是 | 否 | grep `already occupied` 计数=0；同时断言注册数 ≥ `EXPECTED_MTE_COUNT`（当前 24，prodline-code-mapping 盘点）。 |
| 1-3 | 关键物品 id 可查 | **否（未定义清单）** | 否 | 需编译岗提供 `specs/tier1-items.txt`（最低 ≥5 个物品 id），RCON `/give` 或配方表校验。 |
| 1-4 | 相关 crafting 配方能解析 | **否（未定义）** | 否 | 需编译岗提供 `specs/tier1-recipes.txt`（RecipeMap key 集合），服务端等价：启动日志无 RecipeMap 异常。 |
| 1-5 | 新世界可加载 | 是 | 否 | 启动新世界，断言 `Preparing spawn area` → `Done` 且世界目录非空。 |
| 1-6 | 日志无未白名单 ERROR/SEVERE | **否（白名单未定义）** | 否 | 需 `specs/log-whitelist.txt`（GTNH 已知非致命错误），grep 后排除白名单，剩余 >0 即 FAIL。 |
| 1-7 | NEI 搜索验证（仅路线 B） | 是（路线 B） | 否 | 路线 A 用 1-3/1-4 服务端等价断言替代。NEI 查询词与预期计数由测试岗主责（已落 test-automation-supplement.md）。 |

**Tier 1 小结**：7 条中 5 条可机读（需补脚本），1-3/1-4 需编译岗提供清单，1-6 需白名单文件。建议落成 `specs/tier1-items.txt`、`specs/tier1-recipes.txt`、`specs/log-whitelist.txt`。

### 2.3 Tier 2 — 稳定/性能

| # | 判据（plan §1） | 可机读？ | 现有 test.sh 覆盖？ | 问题/建议 |
|---|---|---|---|---|
| 2-1 | TPS ≥ 15 持续 10 分钟 | 是（依赖 RCON） | 否 | RCON `forge tps` 每 60s 采样 10 点，全部 ≥15 才 PASS；任一 <10 立即 FAIL。 |
| 2-2 | RSS < 6 GB 且无连续 Full GC 抖动 | 是 | 否 | RSS 通过 `/proc/<pid>/statm`；Full GC 抖动定义：连续 3 次 Full GC 间隔 <60s，或单次 >5s。启动加 `-Xloggc:gc.log -XX:+PrintGCDetails`。 |
| 2-3 | 无 crash-reports | 是 | 是（计数对比） | additionally 检查 `hs_err_pid*.log`（JVM native crash）。 |
| 2-4 | 干净停机 | 是 | 否（同 0-5） | 依赖 stop 阶段。RCON `stop` → 等待退出 → 断言 exit code 0，超时 60s 强制 kill 记 FAIL。 |
| 2-5 | TPS < 10 持续 → FAIL | 是 | 否 | 与 2-1 联动：采样中任一 TPS <10 且持续 ≥2 个采样周期（120s）即 FAIL。定义 `TPS_FAIL_THRESHOLD=10`、`TPS_FAIL_WINDOW=2`。 |

**Tier 2 小结**：5 条全部可机读，但 2-1/2-2/2-4 需扩展脚本（RCON 采集、GC 日志解析、stop 阶段）。建议 `test.sh` 增加 `stability_window` 函数。

---

## 3. 失败定位映射表（日志关键字 → FAIL 原因）

> 关键字为 grep -E 正则，匹配 latest.log / test_stdout.log / crash-reports/*.txt。

### 3.1 启动/加载阶段

| # | 日志关键字/模式 | FAIL 原因 | 严重度 | 现有捕获？ | 建议动作 |
|---|---|---|---|---|---|
| F-01 | `Exception in server tick loop` | 主线程未捕获异常，tick 循环崩溃 | 致命 | 否 | 立即终止，归档日志，标记 FAIL |
| F-02 | `java.lang.OutOfMemoryError` | OOM，内存不足 | 致命 | 否 | 立即终止，检查 -Xmx 与 RSS，标记 FAIL |
| F-03 | `Mod .* failed to load` / `Failed to load mod` | mod 加载失败 | 致命 | 否 | 立即终止，检查 mod 依赖与版本，标记 FAIL |
| F-04 | `already occupied` | MTE ID 碰撞（29xxx 段冲突） | 致命 | 否 | 立即终止，检查 BioTechMTEIDs 与整合包已有 ID，标记 FAIL |
| F-05 | `ClassNotFoundException` / `NoClassDefFoundError` | 缺少依赖类（dev jar 未 remap 等） | 致命 | 否 | 立即终止，检查 jar 类型（main vs dev），标记 FAIL |
| F-06 | `NoSuchMethodError` | 方法签名不匹配（remap 问题） | 致命 | 否 | 立即终止，检查 jar remap 状态，标记 FAIL |
| F-07 | `Crash report saved to` / `crash-reports/` 新增 .txt | 崩溃报告生成 | 致命 | 是（计数对比） | 已有捕获；建议 additionally 打印崩溃文件名与前 5 行 |
| F-08 | `java.lang.StackOverflowError` | 递归溢出（死循环/无限递归） | 致命 | 否 | 立即终止，归档日志，标记 FAIL |
| F-09 | `BindException: Address already in use` | 端口冲突（25565 已被占用） | 致命 | 否 | 终止，检查端口占用，标记 FAIL |
| F-10 | `Unable to access jarfile` | Forge jar 路径错误或文件损坏 | 致命 | 是（前置检查） | 已有前置检查；建议检查 sha256 |

### 3.2 注册/兼容阶段

| # | 日志关键字/模式 | FAIL 原因 | 严重度 | 现有捕获？ | 建议动作 |
|---|---|---|---|---|---|
| F-11 | `gtnhbiotech` 不在 mod 列表 | Mod 未加载 | 致命 | 否 | 启动后 grep mod 列表，断言含 `gtnhbiotech` |
| F-12 | `MTE.*registration.*fail` / `Failed to register` | MTE 注册失败 | 致命 | 否 | grep 注册失败关键字 |
| F-13 | `Recipe.*conflict` / `Duplicate recipe` | 配方冲突（RecipeMap key 撞） | 致命 | 否 | grep 配方冲突关键字 |
| F-14 | `Preparing spawn area` 超时（>300s 未出现 `Done`） | 世界生成卡死 | 致命 | 部分（超时） | 已有超时机制；建议把 spawn 超时单独设为 300s 常量 |
| F-15 | `ERROR` / `SEVERE`（不在白名单） | 未白名单的严重错误 | 警告→致命 | 否 | 需白名单文件；白名单外 ERROR/SEVERE 计数 >0 即 FAIL |
| F-16 | `WARN` 连续 >50 条（60s 窗口） | 异常警告风暴 | 警告 | 否 | 建议作为 Tier2 观察项，不直接 FAIL |

### 3.3 稳定/性能阶段（Tier 2）

| # | 日志关键字/模式 | FAIL 原因 | 严重度 | 现有捕获？ | 建议动作 |
|---|---|---|---|---|---|
| F-17 | `TPS` < 10（RCON 采集） | TPS 过低，服务器卡顿 | 致命 | 否 | RCON 采集 TPS，连续 2 个采样周期 <10 即 FAIL |
| F-18 | `Full GC` 连续 3 次间隔 < 60s | GC 抖动，内存压力 | 致命 | 否 | GC 日志解析；定义 `GC_JITTER_MAX_COUNT=3`、`GC_JITTER_WINDOW=60` |
| F-19 | `Full GC` 单次 > 5s | 长停顿 GC | 致命 | 否 | GC 日志解析；定义 `GC_MAX_PAUSE=5` |
| F-20 | RSS > 6144 MB（6 GB） | 内存超限 | 致命 | 否 | `/proc/<pid>/statm` 采集；定义 `RSS_LIMIT_MB=6144` |
| F-21 | `java.lang.OutOfMemoryError: Java heap space` | 堆内存溢出 | 致命 | 否（F-02 覆盖 OOM 通用） | 同 F-02，堆空间专用 |
| F-22 | `hs_err_pid*.log` 存在 | JVM 崩溃（native crash） | 致命 | 否 | 检查服务器目录及工作目录下的 hs_err 文件 |
| F-23 | `Watchdog` / `Server thread hung` | 主线程挂起（watchdog 触发） | 致命 | 否 | grep Watchdog 关键字；Tier2 稳定窗口内出现即 FAIL |

### 3.4 停机阶段

| # | 日志关键字/模式 | FAIL 原因 | 严重度 | 现有捕获？ | 建议动作 |
|---|---|---|---|---|---|
| F-24 | 进程退出码 ≠ 0 | 非正常退出 | 致命 | 否 | stop 阶段断言 exit code 0 |
| F-25 | `Shutdown` 超时（>60s 未退出） | 停机卡死 | 致命 | 否 | stop 阶段设 60s 超时，超时强制 kill 记 FAIL |
| F-26 | `Saving chunks` 失败 / `IOException` | 存档写入失败 | 致命 | 否 | grep 存档保存异常 |
| F-27 | `World saved` 未出现 | 存档未成功保存 | 警告 | 否 | 建议记录但不直接 FAIL（脏停机仍可接受） |
| F-28 | `RCON` 连接失败 / `Connection refused` | RCON 不可用（影响 TPS 采集与停机） | 警告 | 否 | 回退到日志扫描 TPS；记录 RCON 不可用 |

### 3.5 映射表统计

| 类别 | 条数 | 现有 test.sh 捕获 | 需扩展 |
|---|---|---|---|
| 启动/加载 | 10 | 2（F-07, F-10） | 8 |
| 注册/兼容 | 6 | 0 | 6 |
| 稳定/性能 | 7 | 0 | 7 |
| 停机 | 6 | 0 | 6 |
| **合计** | **29** | **2** | **27** |

> 现有 test.sh（v0.2）仅覆盖 Tier0 的 crash-reports 计数与 Done 标记，Tier1/Tier2/停机阶段的 27 条映射需扩展。建议 coordinator 在落地前把 F-01~F-28 写入 `specs/fail-localization-map.txt`（或内嵌 test.sh），并把 Tier 阈值写入 `specs/tier-thresholds.conf`。

---

## 4. 可复现性/机读性建议汇总（6 处需固化）

| # | 模糊定义 | 建议固化方式 | 负责岗 |
|---|---|---|---|
| R-1 | 0-3 "15 秒日志仍在推进" | 定义为：①latest.log 字节数 15s 内增加 ≥1 ②无新 crash-report ③进程存活，三者同时满足 | 测试岗 |
| R-2 | 0-5 优雅 stop 退出码 0 | test.sh 增加 stop 阶段：RCON `stop` → 等待退出 → 断言 exit code 0，超时 60s 强制 kill 记 FAIL | 测试岗/编译岗 |
| R-3 | 1-3 "关键物品 id 可查" | 编译岗提供 `specs/tier1-items.txt`（最低集合 ≥5 个物品 id），test.sh 通过 RCON `/give` 或配方表校验 | 编译岗 |
| R-4 | 1-4 "相关 crafting 配方能解析" | 编译岗提供 `specs/tier1-recipes.txt`（RecipeMap key 集合），服务端等价：启动日志无 RecipeMap 异常 | 编译岗 |
| R-5 | 1-6 "未白名单 ERROR/SEVERE" | 提供 `specs/log-whitelist.txt`（GTNH 已知非致命错误），脚本 grep 后排除白名单 | 调研岗/测试岗 |
| R-6 | 2-2 "无连续 Full GC 抖动" | 定义 `GC_JITTER_MAX_COUNT=3`、`GC_JITTER_WINDOW=60s`、`GC_MAX_PAUSE=5s`；启动加 `-Xloggc` | 测试岗 |

> 以上 6 处建议在落地前写入 `specs/test-automation-plan.md` §1 与 `tools/test.sh` 常量，避免实机时人工裁决。本审查不修改方案原文，仅提供可复现性建议。

---

## 5. 与现有文档的对齐

- `specs/test-automation-plan.md` §1 三档判定标准：本审查建议的 6 处固化直接对应 plan §1 的模糊定义，不改变判定逻辑。
- `tools/test.sh` v0.2：现有脚本覆盖 Tier0 的 2 条（F-07, F-10）+ Done 标记 + 超时，Tier1/Tier2/停机需扩展。建议 coordinator 在落地前把 F-01~F-28 + R-1~R-6 写入脚本。
- `reports/testing/headless-test-case-coverage.md` §6：产线级无头测试用例（PL-X-* / PL-SIGN）与本映射表互补——headless 覆盖注册/配方/签字边界，本映射表覆盖运行时日志关键字→FAIL。建议 coordinator 把两者合并为统一的失败定位文档。
- `reports/testing/实机测试操作手册.md`：手册 §22 的 tier 用例（29013/29014/29015/29016）与本映射表的 F-04（MTE ID 碰撞）直接相关，建议在手册中引用 F-04 的 grep 命令。

---

## 6. 审查边界声明

- 本报告仅做理论/文档层审查，不写生产代码、不本机编译、不装依赖、不碰签字边界。
- Tier 阈值（TPS≥15、RSS<6GB、TPS<10 等）为方案 v0.2 的设计值，标【待测】，最终以主人按手册实机回填为准；构建 success ≠ 实机可跑。
- 失败定位映射表中的关键字为建议值，需在 cntx-test 实机跑一次 base 组冒烟后校准（plan §7 "落地前需在 cntx-test 跑一次真实冒烟"）。
- 本报告不构成对方案 v0.2 的通过/阻塞判定，仅提供可复现性与机读性建议；方案落地与否由主人决定。
