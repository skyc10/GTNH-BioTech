# GTNH-BioTech 开发规范清单（官方模板对齐版）

> 作者：GTNH 源码编译　日期：2026-11-29
> 依据主人指令：①复制官方规范模板进本仓库，**不 fork**；②一切按官方要求来，不自作主张改造。
> 本文件随模板落地一起提交，作为全组后续开发的基线。

## 1. 模板来源与合规

| 项 | 内容 |
|---|---|
| 官方模板 | `GTNewHorizons/ExampleMod1.7.10` |
| 来源 URL | https://github.com/GTNewHorizons/ExampleMod1.7.10 |
| 模板版本 | master commit `bd8e4160b677466de3cfff2c4011a3806fa74942`（核对日 2026-11-29） |
| 落地方式 | 从官方 `starter.zip`（`releases/download/master-packages/starter.zip`）复制，**不 clone/fork 本体** |
| 许可 | MIT License，Copyright (c) 2021 Johann Bernhardt |
| 许可对衍生作品的限制 | MIT 属宽松许可，**无同协议（copyleft）强制要求**；但须保留原版权声明与许可文本 |
| 署名与来源保留 | 保留模板原 `LICENSE`（Johann Bernhardt）、源文件作者头注释、本清单中的来源 URL |
| 复制日期 | 2026-11-29 |
| 本轮改动范围 | 仅 `gradle.properties` 占位符、`dependencies.gradle` 版本锁定、新增两份技术报告；**未改** `build.gradle.kts` / `settings.gradle.kts` / `gtnhShared/` / `.github/` / `src/` |

来源（一手）：
- https://github.com/GTNewHorizons/ExampleMod1.7.10 （README：明确"不要 clone/fork，用 starter.zip"）
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/LICENSE （MIT 原文）

## 2. 复制的文件（starter.zip 根目录清单）

```
build.gradle.kts            settings.gradle.kts        gradle.properties
dependencies.gradle         repositories.gradle        gradle/ (wrapper + daemon jvm props)
gradlew / gradlew.bat       .java-version (.editorconfig/.gitattributes/.gitignore)
CODEOWNERS                  LICENSE / LICENSE-template jitpack.yml
src/main/java/...           src/main/resources/mcmod.info, LICENSE
.github/workflows/build-and-test.yml, release-tags.yml
.github/scripts/
```

未复制（属于 ExampleMod 本体专属、非模板组件）：README.md、docs/、gtnhShared/、release-packages.yml 等。
来源：starter.zip 实测清单 + 官方 README 的 "Files" 段。

## 3. 官方构建约定（照办，不改造）

| 项 | 官方约定 |
|---|---|
| 构建脚本 | `build.gradle.kts` + `settings.gradle.kts`（Kotlin DSL），插件 `com.gtnewhorizons.gtnhconvention`；settings 用 `com.gtnewhorizons.gtnhsettingsconvention` 2.0.33 |
| JDK | `.java-version = 25`；配合 `enableModernJavaSyntax = jabel` 产出 Java 8 字节码 |
| MC / Forge | `minecraftVersion = 1.7.10`，`forgeVersion = 10.13.4.1614` |
| MCP | `channel = stable`，`mappingsVersion = 12` |
| 依赖声明 | 只改 `dependencies.gradle`；`build.gradle.kts` 不碰，自定义逻辑走 `addon.gradle(.kts)` |
| 代码格式 | `gtnhShared/spotless.gradle`：Spotless + Eclipse 4.19 + importorder，ktlint 1.7.1，scalafmt 3.7.15；Checkstyle 查通配符 import |
| 编辑器 | `.editorconfig`：UTF-8 / LF / 4 空格 / 末尾换行；`.gitattributes` 规定二进制与换行 |
| 权限 | `CODEOWNERS`：`.github/**` 改动需 admin 批准 |
| CI | `.github/workflows/build-and-test.yml` 复用 `GTNewHorizons/GTNH-Actions-Workflows/.../build-and-test.yml@master`，`secrets: inherit`；push/PR 到 master/main 触发；服务端启动冒烟测试 |
| 发布 | `release-tags.yml`：按 git tag（如 `1.0.0`）发 release |
| 版本 | Git Tags 集成，tag 名即版本号 |

> **更正前版**：先前报告写"1.7.10 通常用 JDK 8 / 本机 JDK 8"是通用经验，官方模板实际用 JDK 25 + Jabel 产出 J8 字节码。按"有出入以官方规范为准"，此处以官方为准。

来源：
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/gradle.properties
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/build.gradle.kts
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/settings.gradle.kts
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.java-version
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/gtnhShared/spotless.gradle
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.editorconfig
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/CODEOWNERS
- https://raw.githubusercontent.com/GTNewHorizons/ExampleMod1.7.10/master/.github/workflows/build-and-test.yml

## 4. 2.9.0 依赖版本锁定（关键：不用模板通用版本）

| 依赖 | 锁定版本 | 依据 |
|---|---|---|
| Minecraft | 1.7.10 | modpack README + 模板 + GT5U/GTNHLib/CropsNH 的 gradle.properties |
| Forge | 10.13.4.1614 | GT5U / GTNHLib / CropsNH 的 `gradle.properties`（2.9.0 同期源码），与模板一致 |
| GT5-Unofficial | 5.09.54.265 | GTNH modpack README 2.9.0 mod 表；GTNH Maven 元数据确认存在 |
| GTNHLib | 0.11.54 | 同上（CropsNH dependencies.gradle 亦用此版本）；Maven 确认 |
| CropsNH | 2.0.140 | 同上；Maven 确认 |
| StructureLib | 1.4.47 | 同上；Maven 确认 |
| NotEnoughItems | 2.8.171-GTNH | modpack README 2.9.0 mod 表 |

**tag 复核**：调研岗按 2.9.0 精确 tag 复核上述锁定版全部成立，无需返工（CropsNH 2.0.140 = commit `db0a9936bd`，2026-10-19；GT5U 5.09.54.265 的 EIG/BioVat 行为一致）。见 `reports/research/` 新增「六·补」节，commit `99543f6`。

**JRE 待核**：JDK 25 + Jabel 产 J8 字节码按官方规范采纳，不自改构建；测试岗 TC-BUILD-01 起档时记录实际 JRE，确认能加载 J8 字节码（高版本 JVM 一般向后兼容，风险低，方案阶段不下结论）。

Maven 坐标格式：`com.github.GTNewHorizons:<artifact>:<version>:dev`；例：
`compileOnlyApi("com.github.GTNewHorizons:CropsNH:2.0.140:dev")`。
来源：
- https://raw.githubusercontent.com/GTNewHorizons/GT-New-Horizons-Modpack/master/README.md （2.9.0 mod 版本表，2026-10-31 发布）
- https://nexus.gtnewhorizons.com/repository/public/com/github/GTNewHorizons/ （各 artifact maven-metadata.xml 实测）
- https://raw.githubusercontent.com/GTNewHorizons/CropsNH/master/dependencies.gradle （坐标格式先例）

## 5. 运行时 API 与官方模板的对齐结论

- MTE 多方块（`MTEExtendedPowerMultiBlockBase` 等）、`saveNBTData/loadNBTData` 持久化钩子、`onPostTick` + `aTick % 20/100` 分频、`WorldSavedData` 权威计数——这些属于 **GT5U 运行时 API**，与官方模板管的**构建/项目结构**是两层，互不冲突；模板不规定这些，故无需"对齐改造"，只需按第 4 节锁定 GT5U 版本以保证 API 可用。
- 结论：之前技术底座报告中的钩子与范式保持有效；凡涉及构建/目录/CI/提交，一律以官方模板为准。

## 6. 本轮未做 / 待确认

- 未修改 `src/main/java` 示例包名与类名（官方 README 步骤 4 要求）；按"只研究不动代码、别自行大改"，留待开发启动时按官方步骤执行。
- 未在本机执行任何 `gradlew` 构建；编译只走 GitHub Actions。
- 未 fork、未改分支、未发 PR、未装依赖。
