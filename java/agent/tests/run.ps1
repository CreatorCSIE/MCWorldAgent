# run.ps1 - MCWorldAgent headless test master entry (ASCII only, PS5, no chained separators)
# Archived 2026-11-22 from %TEMP%\mcaut (B5 test-infra archival batch). Suites:
#   old 11 (A2 0618/0629/1121 + F1 RegistryEquals + VersionResolver)
#   a1.2.0 trio, b1.2_02 trio, b1.7.3 trio, b1.8.1 trio
#   B5LoaderTest x2 branches (classes-dir + jar resources), 218 assertions each
#   [L-65 knife8 2026-12-06] HookSnapshot retired: all hardcode hook groups
#   now live in runtime JSON; family tests carry the fromTable eight-field legs
#   storage module StorageTest (skipped if java\storage\out\classes absent)
#   A2Table19pre3Test (potion live-landing batch 2026-11-28: b1.9-pre3-1402 minimal
#   promotion - SHA1 reverse + potion-chain slots vs T1 forensics + hook group via
#   HookTargets.groupFor JSON path + pre2 chain recheck + gate boundary)
# All compile output goes to %TEMP%\mcaut\tests-out\ (repo stays artifact-free).
# Agent sources are compiled to java\agent\out\classes (gitignored build dir),
# same as build.ps1 / the original per-batch runners.
$ErrorActionPreference = 'Stop'
$J = 'C:\Program Files\Java\jdk1.8.0_202\bin'
$agent = 'E:\4k\github-projects\MCWorldAgent\java\agent'
$T = Join-Path $agent 'tests'
$O = Join-Path $env:TEMP 'mcaut\tests-out'
Set-Location $agent

if (Test-Path $O) { Remove-Item -Recurse -Force $O }
foreach ($d in @('', 'a2out', 'a2out120', 'a2out1202', 'a2out1401', 'a2out1501', 'a2out16', 'a2out173', 'a2out181', 'a2out19pre2', 'a2out19pre3', 'a2outgap', 'b5out', 'inj0618', 'storage_cls')) {
  New-Item -ItemType Directory -Force (Join-Path $O $d) | Out-Null
}

# ---- agent classes + fingerprint resources (dir-branch loader needs them) ----
# [L-48c] storage 源并入（与 build.ps1 同步：GuiHijack→SaveAssemble 游戏内盘写腿）
$srcs = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
$srcs += Get-ChildItem -Recurse -Filter *.java (Join-Path $PSScriptRoot '..\..\storage\src') | ForEach-Object { $_.FullName }
& "$J\javac.exe" -encoding UTF-8 -cp libs\asm-9.7.jar -d out\classes $srcs
if ($LASTEXITCODE -ne 0) { throw 'agent javac failed' }
$fpDst = 'out\classes\fingerprints'
New-Item -ItemType Directory -Force $fpDst | Out-Null
Copy-Item 'registry\fingerprints\*.json' $fpDst -Force
Write-Host 'AGENT COMPILE OK'

# ---- fake 0618 World (b(Z)V core, F1 ruling 2026-11-21) for InjectSmoke0618 ----
& "$J\javac.exe" -encoding UTF-8 -d (Join-Path $O 'inj0618') (Join-Path $T 'src\inj0618\g.java')
if ($LASTEXITCODE -ne 0) { throw 'inj0618 fake javac failed' }

# ---- old 11-suite ----
$root0629 = Get-ChildItem "$T\src\root0629" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$root1121 = Get-ChildItem "$T\src\root1121" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$old = @(
  "$T\src\com\mcworldagent\agent\A2TableTest.java",
  "$T\src\com\mcworldagent\agent\A2Table0629Test.java",
  "$T\src\com\mcworldagent\agent\A2Table1121Test.java",
  "$T\src\com\mcworldagent\agent\FakeOps0618Test.java",
  "$T\src\com\mcworldagent\agent\FakeOps0629Test.java",
  "$T\src\com\mcworldagent\agent\FakeOps1121Test.java",
  "$T\src\com\mcworldagent\agent\InjectSmoke0618Test.java",
  "$T\src\com\mcworldagent\agent\InjectSmoke0629Test.java",
  "$T\src\com\mcworldagent\agent\InjectSmoke1121Test.java",
  "$T\src\com\mcworldagent\agent\VersionResolverA2Test.java",
  "$T\src\net\minecraft\a\c\e.java",
  "$T\src\net\minecraft\client\Minecraft.java",
  "$T\src\RegistryEqualsTest.java") + $root0629 + $root1121
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out" $old
if ($LASTEXITCODE -ne 0) { throw 'old suite javac failed' }

# ---- per-version trios (separate out dirs: root letter collisions) ----
function Compile-Trio([string]$tag, [string[]]$trio) {
  $root = Get-ChildItem "$T\src\root$tag" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
  $files = @("$T\src\com\mcworldagent\agent\A2TableTest.java") +
    ($trio | ForEach-Object { "$T\src\com\mcworldagent\agent\${_}.java" }) + $root
  & "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out$tag" $files
  if ($LASTEXITCODE -ne 0) { throw "suite $tag javac failed" }
}
Compile-Trio '120' @('A2Table120Test', 'FakeOps120Test', 'InjectSmoke120Test')
Compile-Trio '1202' @('A2Table1202Test', 'FakeOps1202Test', 'InjectSmoke1202Test')
Compile-Trio '173' @('A2Table173Test', 'FakeOps173Test', 'InjectSmoke173Test', 'A2Table17FamilyTest')
Compile-Trio '181' @('A2Table181Test', 'FakeOps181Test', 'InjectSmoke181Test', 'A2Table18FamilyTest')
Compile-Trio '19pre2' @('A2Table19pre2Test', 'FakeOps19pre2Test', 'InjectSmoke19pre2Test')
Compile-Trio '1501' @('A2Table1501Test', 'FakeOps1501Test', 'InjectSmoke1501Test')
Compile-Trio '1401' @('A2Table1401Test', 'FakeOps1401Test', 'InjectSmoke1401Test')
Compile-Trio '16' @('A2Table16Test', 'FakeOps16Test', 'InjectSmoke16Test', 'A2Table16FamilyTest')

# [b1.9-pre 带批 2026-11-28 L-15] TinyAnchor 家族批（无 trio 依赖——冒烟腿=
# 逐版 ASM 合成实形，本带逐版独立映射无共用 a2out 件）
New-Item -ItemType Directory -Force "$O\a2out19pre" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out19pre" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table19PreFamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 19pre javac failed' }

# [RC 带批 2026-11-29] 1.0.0-rc1+rc2 三构建四件家族批（同 19pre 体例——ASM 合成
# 实形冒烟；iframesF=Y 翻案+rc2 漂移四槽+pre6 交叉+HUD afq/afr 跨组隔离腿）
New-Item -ItemType Directory -Force "$O\a2out100rc" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out100rc" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableRcFamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 100rc javac failed' }

# [b1.8-pre1 取证批 2026-11-28 L-16；L-65 十二刀账本 §78 换轨 JSON 对榫]
# TinyAnchor 直建两版家族批（同 19pre 体例——ops 98+mobs 8+hooks 4 六元组
# json label；ASM 合成实形冒烟；181 字母 rv/abj 跨组零钩隔离腿）
New-Item -ItemType Directory -Force "$O\a2out18pre1" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out18pre1" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table18Pre1FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 18pre1 javac failed' }

# [Alpha a1.2 子带批 2026-11-28 L-17；L-65 十一刀账本 §77 换轨 JSON 对榫]
# TinyAnchor 直建五版家族批（同体例——
# WORLD_CTOR 五元组+mob=fb 在册+跨组 cu/mz 零钩隔离腿）
New-Item -ItemType Directory -Force "$O\a2out12a" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out12a" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table12FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 12a javac failed' }

# [Alpha a1.1 子带批 2026-11-28 L-18；L-65 十一刀账本 §77 换轨 JSON 对榫]
# 三版家族批（TARGETS_110 新组 nt 断代→fromTable JSON 路+
# a1.1.2→件 hooks 段承接（四刀表 hookSpecs 先例）+两参 LOAD_WORLD 冒烟）
New-Item -ItemType Directory -Force "$O\a2out11a" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out11a" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table11FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 11a javac failed' }

# [缺口取证批 2026-12-06 L-65 账本 §79] b1.0~b1.5 十件家族批（同 19pre 体例——
# ASM 合成实形冒烟；b1.0 手工全谱钉+九件 TinyAnchor 直建/转正）
New-Item -ItemType Directory -Force "$O\a2outgap" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2outgap" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableGapBetaFamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite gap javac failed' }

# [Infdev 带批 2026-11-28 L-19] 十版运行时 JSON 家族对榫（B5 数据路线零 Java 表）
# [Infdev 早期段批 2026-11-28 L-20] 0413-0420 四版家族对榫（同路线）
# [L-34 A档entity批 2026-11-30] 0316-0325 四版实体面 JSON 对榫（同路线）
New-Item -ItemType Directory -Force "$O\a2outinf" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2outinf" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevFamilyTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevEarlyTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevEntityTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableIndev223Test.java" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableIndevBandTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableIndev031Test.java" `
  "$T\src\com\mcworldagent\agent\SeedIndexTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevProtoTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite inf javac failed' }

# [Alpha a1.0.x 子带批 2026-11-28 L-21] 六版运行时 JSON 家族对榫（同 B5 路线）
New-Item -ItemType Directory -Force "$O\a2outa10" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2outa10" `
  "$T\src\com\mcworldagent\agent\A2TableA10FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite a10 javac failed' }

# ---- B5 loader + guard batch ----
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\B5LoaderTest.java" "$T\src\com\mcworldagent\agent\GuardTest.java" `
  "$T\src\com\mcworldagent\agent\D8GateTest.java" `
  "$T\src\com\mcworldagent\agent\NbtCodecTest.java" `
  "$T\src\com\mcworldagent\agent\NoiseSeedTest.java"
if ($LASTEXITCODE -ne 0) { throw 'b5 test javac failed' }
Write-Host 'COMPILE OK'

# [L-48c GUI hijack legs] fake 0313 GUI classes (rootgui) + feed/inject tests
New-Item -ItemType Directory -Force "$O\gui_cls" | Out-Null
$guiSrc = Get-ChildItem "$T\src\rootgui" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "$J\javac.exe" -encoding UTF-8 -d "$O\gui_cls" $guiSrc
if ($LASTEXITCODE -ne 0) { throw 'rootgui fake javac failed' }
& "$J\javac.exe" -encoding UTF-8 -cp "out\classes;$O\gui_cls;libs\asm-9.7.jar" -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\GuiHijackFeedTest.java" `
  "$T\src\com\mcworldagent\agent\GuiHijackInjectTest.java" `
  "$T\src\com\mcworldagent\agent\EraInjectTest.java"
if ($LASTEXITCODE -ne 0) { throw 'GuiHijack tests javac failed' }

# [§129 Band 0 mclevel] fake 0114 GUI/World classes (rootb0) + codec/hijack bench.
# Separate out dir + classpath: 0114 letters collide with era rootgui fakes
# (net.minecraft.client.d etc.) by design—never co-load.
New-Item -ItemType Directory -Force "$O\gui0_cls" | Out-Null
$b0Src = Get-ChildItem "$T\src\rootb0" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "$J\javac.exe" -encoding UTF-8 -d "$O\gui0_cls" $b0Src
if ($LASTEXITCODE -ne 0) { throw 'rootb0 fake javac failed' }
& "$J\javac.exe" -encoding UTF-8 -cp "out\classes;$O\gui0_cls;libs\asm-9.7.jar" -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\Band0McLevelTest.java"
if ($LASTEXITCODE -ne 0) { throw 'Band0McLevelTest javac failed' }

# ---- agent jar (jar-branch + resource assertions) ----
& powershell -File (Join-Path $agent 'build.ps1')
if ($LASTEXITCODE -ne 0) { throw 'jar build failed' }
$jar = Join-Path $agent 'out\mcworldagent-agent.jar'
$asm = Join-Path $agent 'libs\asm-9.7.jar'

$results = @()
function Invoke-Test([string]$name, [string]$cp, [string]$cls, [string[]]$argv) {
  # tests print expected stderr noise (javac notes / stack traces on failure);
  # keep Stop from promoting native stderr to a terminating error
  $eap = $ErrorActionPreference
  $ErrorActionPreference = 'Continue'
  $out = & "$J\java.exe" -cp $cp $cls @argv 2>&1
  $code = $LASTEXITCODE
  $ErrorActionPreference = $eap
  $status = if ($code -eq 0) { 'GREEN' } else { 'RED' }
  $last = (($out | Where-Object { $_ -is [string] } | Select-Object -Last 1))
  if ($null -eq $last) { $last = '' }
  $script:results += [pscustomobject]@{ Name = $name; Status = $status; Summary = $last }
  Write-Host ("{0} {1} :: {2}" -f $status, $name, $last)
  if ($status -ne 'GREEN') { ($out | Select-Object -Last 12) | ForEach-Object { Write-Host "  | $_" } }
}

# old 11
$cpOld = "$O\a2out;out\classes;libs\asm-9.7.jar"
foreach ($cls in @('com.mcworldagent.agent.A2TableTest',
                   'com.mcworldagent.agent.A2Table0629Test',
                   'com.mcworldagent.agent.A2Table1121Test',
                   'com.mcworldagent.agent.FakeOps0618Test',
                   'com.mcworldagent.agent.FakeOps0629Test',
                   'com.mcworldagent.agent.FakeOps1121Test',
                   'com.mcworldagent.agent.InjectSmoke0618Test',
                   'com.mcworldagent.agent.InjectSmoke0629Test',
                   'com.mcworldagent.agent.InjectSmoke1121Test',
                   'com.mcworldagent.agent.VersionResolverA2Test',
                   'RegistryEqualsTest')) {
  Invoke-Test $cls $cpOld $cls @()
}
# trios
foreach ($vtag in @('120', '1202', '173', '181', '19pre2')) {
  $cp = "$O\a2out$vtag;out\classes;libs\asm-9.7.jar"
  foreach ($cls in @("com.mcworldagent.agent.A2Table$($vtag)Test",
                     "com.mcworldagent.agent.FakeOps$($vtag)Test",
                     "com.mcworldagent.agent.InjectSmoke$($vtag)Test")) {
    Invoke-Test $cls $cp $cls @()
  }
}
# b1.7 带家族批（2026-11-28 L-13 批→L-65 六刀换轨 JSON 路，账本 §72：三派生件 vs
# 基准件 b1.7.3 全谱等值+钩组 fromTable+逐版织入冒烟；跑在 a2out173 件上=带内零断代同形实证）
Invoke-Test 'com.mcworldagent.agent.A2Table17FamilyTest' `
  "$O\a2out173;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table17FamilyTest' @()
# b1.8 带家族批（2026-11-28 全覆盖批产 L-14 批→L-65 七刀换轨 JSON 路，账本 §73：两派生件
# vs 基准件 b1.8.1 全谱等值+钩组 fromTable+逐版织入冒烟；跑在 a2out181 件上=带内零断代同形实证）
Invoke-Test 'com.mcworldagent.agent.A2Table18FamilyTest' `
  "$O\a2out181;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table18FamilyTest' @()
# b1.9-pre 带家族批（2026-11-28 全覆盖批产 L-15: TinyAnchor 直建 pre1/pre3-1402/
# pre5+SlotVerify 继承 pre3-1350 四版 vs 终账锚 100 槽+留案负判决+ASM 合成冒烟）
Invoke-Test 'com.mcworldagent.agent.A2Table19PreFamilyTest' `
  "$O\a2out19pre;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table19PreFamilyTest' @()
# RC 带批（2026-11-29: TinyAnchor 直建 rc1+rc2 三构建四件 vs 终账锚 100 槽+
# iframesF=Y 翻案钉+rc2 漂移四槽+pre6 交叉+钩组复用+ASM 合成冒烟）
Invoke-Test 'com.mcworldagent.agent.A2TableRcFamilyTest' `
  "$O\a2out100rc;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableRcFamilyTest' @()
# b1.8-pre1 取证批（2026-11-28 全覆盖批产 L-16；[L-65 十二刀 2026-12-06 账本 §78]
# build18pre1/derive18pre1_2+TARGETS_18pre1 硬编码退役=运行时 JSON 换轨对榫：
# ops 98+mobs 8（EntityCreature 抽象 mob 槽不登记）+hooks 4 六元组 json label+
# saveNullArgOk=TRUE 入谱+rv/abj 跨组零钩+专项钉值/181 基线不回退腿）
Invoke-Test 'com.mcworldagent.agent.A2Table18Pre1FamilyTest' `
  "$O\a2out18pre1;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table18Pre1FamilyTest' @()
# Alpha a1.2 子带批（2026-11-28 全覆盖批产 L-17；[L-65 十一刀 2026-12-06 账本 §77]
# build123/derive123/build125+TARGETS_123/125 硬编码退役=运行时 JSON 换轨对榫：
# ops 57+mobs 9（mob=fb 在册）+hooks 5 六元组 json label+WORLD_CTOR+跨组零钩+ASM 冒烟）
Invoke-Test 'com.mcworldagent.agent.A2Table12FamilyTest' `
  "$O\a2out12a;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table12FamilyTest' @()
# Alpha a1.1 子带批（2026-11-28 全覆盖批产 L-18；[L-65 十一刀 2026-12-06 账本 §77]
# build110/derive1102/build112+TARGETS_110 硬编码退役=运行时 JSON 换轨对榫：
# ops 54+mobs 9（mob=ek）+hooks 5 六元组 json label（nt/nu 断代）+两参 LOAD 冒烟）
Invoke-Test 'com.mcworldagent.agent.A2Table11FamilyTest' `
  "$O\a2out11a;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table11FamilyTest' @()
# Infdev 带批（2026-11-28 全覆盖批产 L-19: TinyAnchor 直建十版运行时 JSON vs
# 钉值+hooks 六元组+mobs 8 键+跨组隔离+基线不回退）
Invoke-Test 'com.mcworldagent.agent.A2TableInfdevFamilyTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableInfdevFamilyTest' @()
# Infdev 早期段批（2026-11-28 L-20: TinyAnchor 直建四版运行时 JSON vs
# 钉值+hooks 六元组+mobs 8 键+跨组隔离+基线不回退）
Invoke-Test 'com.mcworldagent.agent.A2TableInfdevEarlyTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableInfdevEarlyTest' @()
# L-34 A档entity批（0316-0325 四版实体面 JSON vs 钉值+三钩六/七元组+mobs 10 键+
# 部分画像负判决+0321 runTick 漂移腿+0327 kind 正名 monster=a.c.a.e）
Invoke-Test 'com.mcworldagent.agent.A2TableInfdevEntityTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableInfdevEntityTest' @()
# [Indev 战役批1 2026-12-09 账本 §108] in-20100223 改写 runtime 全谱对榫：
# ops 77 槽+三翻案负腿+Indev 机制门八新槽+mobs 8 键 ldc 终判+hooks 5 键
# （GEN_SEED 白名单+fromTable 解析+跨组隔离）+基线不回退（0413/0227 不受连坐）
Invoke-Test 'com.mcworldagent.agent.A2TableIndev223Test' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableIndev223Test' @()
# [Indev 战役批3 2026-12-09 账本 §110] 十三件静态入表带系对榫：Band I×3/II×4/III×2+
# 高仿×4，断代槽矩阵+ops 键谱计数+缺位负腿+高仿 provenance 三态门（全件 fingerprint）
Invoke-Test 'com.mcworldagent.agent.A2TableIndevBandTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableIndevBandTest' @()
# [Indev 战役批4a 2026-12-12 账本 §114] 0.31 期原始十三件静态入表对榫：
# Band A×2/B×2/C×9，断代槽矩阵（health U→V、setDead g→h→i、isDmg 0131、
# RUN_TICK access 逐版）+ops 键谱计数 20/26/31/32/64×5/65×4+缺位负腿（全件
# randSeedF/setMetaSilentM null；Band A/B 存盘/TE/mobs null；1459 物品面 null）
Invoke-Test 'com.mcworldagent.agent.A2TableIndev031Test' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableIndev031Test' @()
# [种子持久化批 2026-12-13 账本 §128] SeedIndex 索引层协议台架：合成向量回环+
# 转义+坏件拒写不覆盖+oversize 拒写+键全序+indexFile 锚。
Invoke-Test 'com.mcworldagent.agent.SeedIndexTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.SeedIndexTest' @()
# L-35 画像批（0227/0313 两件部分画像 JSON vs entity 面钉值+三重死负腿+
# 双钩六元组+mobs 10 键+跨组隔离+基线不回退）
Invoke-Test 'com.mcworldagent.agent.A2TableInfdevProtoTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableInfdevProtoTest' @()
# Alpha a1.0.x 子带批（2026-11-28 L-21: TinyAnchor specA10 直建六版运行时 JSON）
Invoke-Test 'com.mcworldagent.agent.A2TableA10FamilyTest' `
  "$O\a2outa10;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableA10FamilyTest' @()
# [缺口取证批 2026-12-06 账本 §79] b1.0~b1.5 十件家族对榫（注册三态+ops 49/61/62/69
# 四形状+mobs 9/8+hooks 5/4 六元组 json label+合成实形冒烟+同表判决/负判决腿）
Invoke-Test 'com.mcworldagent.agent.A2TableGapBetaFamilyTest' `
  "$O\a2outgap;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableGapBetaFamilyTest' @()
# b1.5_01 trio (2026-11-28 promoted; L-65 knife-9: build1501/TARGETS_1501 retired,
# runtime JSON b1.5_01.json is the table source; injectTable=buildOrThrow same-recipe leg)
$cp1501 = "$O\a2out1501;out\classes;libs\asm-9.7.jar"
foreach ($cls in @("com.mcworldagent.agent.A2Table1501Test",
                   "com.mcworldagent.agent.FakeOps1501Test",
                   "com.mcworldagent.agent.InjectSmoke1501Test")) {
  Invoke-Test $cls $cp1501 $cls @()
}
# b1.4_01 trio (2026-11-28 promoted; L-65 knife-9: build1401/TARGETS_1401 retired,
# runtime JSON b1.4_01.json is the table source; injectTable=buildOrThrow same-recipe leg)
$cp1401 = "$O\a2out1401;out\classes;libs\asm-9.7.jar"
foreach ($cls in @("com.mcworldagent.agent.A2Table1401Test",
                   "com.mcworldagent.agent.FakeOps1401Test",
                   "com.mcworldagent.agent.InjectSmoke1401Test")) {
  Invoke-Test $cls $cp1401 $cls @()
}
# b1.6 quartet (2026-11-28 转正批 established; L-65 knife-10 2026-12-06 reroute:
# build16/derive16/TARGETS_16 hardcoded retired=runtime JSON b1.6*.json take over;
# A2Table16Test injectTable=buildOrThrow same-recipe leg=FakeOps16 table source;
# InjectSmoke16 zero-change JSON-path self-proof)
# + family test (L-65 knife-10 reroute: derive x6 vs runtime JSONs 69 ops/mobs 9 +
# groupFor fromTable 八字段 json label + per-version transform smoke)
$cp16 = "$O\a2out16;out\classes;libs\asm-9.7.jar"
foreach ($cls in @("com.mcworldagent.agent.A2Table16Test",
                   "com.mcworldagent.agent.FakeOps16Test",
                   "com.mcworldagent.agent.InjectSmoke16Test",
                   "com.mcworldagent.agent.A2Table16FamilyTest")) {
  Invoke-Test $cls $cp16 $cls @()
}
# b1.9-pre3-1402 minimal promotion (potion batch 2026-11-28): standalone single test
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out19pre3" `
  "$T\src\com\mcworldagent\agent\A2Table19pre3Test.java"
if ($LASTEXITCODE -ne 0) { throw 'A2Table19pre3Test javac failed' }
Invoke-Test 'A2Table19pre3Test' "$O\a2out19pre3;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table19pre3Test' @()
# B5 loader: dir branch + jar branch
Invoke-Test 'B5LoaderTest(dir)' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.B5LoaderTest' @($jar)
Invoke-Test 'B5LoaderTest(jar)' "$O\b5out;$jar;libs\asm-9.7.jar" 'com.mcworldagent.agent.B5LoaderTest' @($jar)
# guard batch (strict loader + 13-JSON gate + MiniJson edges + envelope fuzz)
Invoke-Test 'GuardTest' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.GuardTest' @("$agent\registry\fingerprints")
# L-34 codec batch: agent-side NbtCodec (all-TAG synthetic vectors + loud rejects +
# real 0327 World3 level.dat/chunk payload-identity; absent fixture = skip-green leg)
Invoke-Test 'NbtCodecTest' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.NbtCodecTest' @()
# L-48b noise-seed leg: recoverSeed roundtrip + fake-tree capture/replay + loud rejects
Invoke-Test 'NoiseSeedTest' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.NoiseSeedTest' @()
# L-48c GUI hijack: feed/action direct-drive on fake 0313 screens + transform smoke
Invoke-Test 'GuiHijackFeedTest' "$O\b5out;out\classes;$O\gui_cls;libs\asm-9.7.jar" 'com.mcworldagent.agent.GuiHijackFeedTest' @()
Invoke-Test 'GuiHijackInjectTest' "$O\b5out;out\classes;$O\gui_cls;libs\asm-9.7.jar" 'com.mcworldagent.agent.GuiHijackInjectTest' @()
# [§129] Band 0 codec+hijack bench (rootb0 fakes only on cp—era fakes excluded)
Invoke-Test 'Band0McLevelTest' "$O\b5out;out\classes;$O\gui0_cls;libs\asm-9.7.jar" 'com.mcworldagent.agent.Band0McLevelTest' @()
# [§139 Environment boundary batch] real-jar env slot tie-out, 15 Band 0 codec ids
# (registry letters vs jar World fields, int type + 0104 absent-slot negatives).
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\McLevelEnvPinTest.java"
if ($LASTEXITCODE -ne 0) { throw 'McLevelEnvPinTest javac failed' }
$envVers = @(
  'in-20100104-2154','in-20100104-2258','in-20100106-2158','in-20100106-2220',
  'in-20100107-1851','in-20100107-1947','in-20100107-2010','in-20100109-1939',
  'in-20100109-2003','in-20100110','in-20100111-2207','in-20100111-2210',
  'in-20100112-0826','in-20100113-2015','in-20100114')
foreach ($ev in $envVers) {
  $ej = Join-Path $env:APPDATA ('.betacraft\versions\' + $ev + '.jar')
  if (-not (Test-Path $ej)) { $ej = Join-Path $env:APPDATA ('.attic\versions\' + $ev + '.jar') }
  if (Test-Path $ej) {
    Invoke-Test ('McLevelEnvPinTest(' + $ev + ')') "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.McLevelEnvPinTest' @($ev, $ej)
  } else {
    $results += [pscustomobject]@{ Name = ('McLevelEnvPinTest(' + $ev + ')'); Status = 'SKIP'; Summary = 'jar absent' }
  }
}
# [§141/gap318] Indev spawn AI 挂接面真 jar 对榫（18 件正腿：setAIM/aiLivingClassG/
# AILiving 无参 ctor/EL.setAI 法在位，jar 按 SHA1 扫描对榫=落名别名免疫）
# + 负腿一批（pre-0122 十五件+Band A 五件+0205×2/0213/0223 双槽必 null；0204×2 勘误批转正腿）。
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\AiPinTest.java"
if ($LASTEXITCODE -ne 0) { throw 'AiPinTest javac failed' }
$aiVers = @(
  'in-20100122-2251','in-20100124-2119','in-20100124-2310','in-20100125',
  'in-20100128-2200','in-20100128-2304','in-20100129-1447','in-20100129-1452',
  'in-20100129-2332','in-20100130','in-20100131-2156','in-20100131-2229',
  'in-20100131-2236','in-20100131-2241','in-20100131-2244','in-20100201-0025',
  'in-20100201-2227','in-20100202','in-20100204-1541','in-20100204-2027')
foreach ($av in $aiVers) {
  Invoke-Test ('AiPinTest(' + $av + ')') "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.AiPinTest' `
    @($av, (Join-Path $env:APPDATA '.betacraft\versions'))
}
# [§142] Band 0 setter 形 15 件正腿（字母组 a.a.*：EL=a.a.d/AILiving=a.a.b/AI 基=a.a.a，
# pins_band0.jsonl 逐件直证）。
$aiVersB0 = @(
  'in-20100104-2154','in-20100104-2258','in-20100106-2158','in-20100106-2220',
  'in-20100107-1851','in-20100107-1947','in-20100107-2010','in-20100109-1939',
  'in-20100109-2003','in-20100110','in-20100111-2207','in-20100111-2210',
  'in-20100112-0826','in-20100113-2015','in-20100114')
foreach ($av in $aiVersB0) {
  Invoke-Test ('AiPinTest(' + $av + ')') "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.AiPinTest' `
    @($av, (Join-Path $env:APPDATA '.betacraft\versions'), 'net.minecraft.a.a.d', 'net.minecraft.a.a.b', 'net.minecraft.a.a.a')
}
$aiNeg = @(
  'in-20091223-0040','in-20091223-1459','in-20091231-2033','in-20091231-2147','in-20091231-2255',
  'in-20100205-1558','in-20100205-2241',
  'in-20100213','in-20100223')
Invoke-Test 'AiPinTest(neg9)' "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.AiPinTest' (@('neg') + $aiNeg)
# [E1] era REPLACE 织入冒烟（账本 §52）：真实 0227/0313 jar 的 BlockChest/BlockFurnace
# .blockActivated 泛化注入器产出合法（指纹中/REPLACED/非 null/注入体形制）。
$eraJ27 = Join-Path $env:APPDATA '.betacraft\versions\inf-20100227.jar'
$eraJ13 = Join-Path $env:APPDATA '.betacraft\versions\inf-20100313.jar'
if ((Test-Path $eraJ27) -and (Test-Path $eraJ13)) {
  Invoke-Test 'EraInjectTest(0227)' "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.EraInjectTest' @($eraJ27)
  Invoke-Test 'EraInjectTest(0313)' "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.EraInjectTest' @($eraJ13)
} else {
  $results += [pscustomobject]@{ Name = 'EraInjectTest'; Status = 'SKIP'; Summary = 'era jar absent' }
  Write-Host 'SKIP EraInjectTest (betacraft jars not found)'
}
# [L-66 impl batch, ledger 92] 0413/0414 six-leaf+Giant NEW_CTOR recipe bench:
# real-jar transform -> define -> getConstructor(World).newInstance(null)
# (super chain has zero world dereference, javap-verified) -> putfield values
# vs 0415 native bodies (natural-spawn leg revival acceptance).
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\InjectCtor0413Test.java"
if ($LASTEXITCODE -ne 0) { throw 'InjectCtor0413Test javac failed' }
$ctorJ13 = Join-Path $env:APPDATA '.betacraft\versions\inf-20100413.jar'
$ctorJ14 = Join-Path $env:APPDATA '.betacraft\versions\inf-20100414.jar'
if (Test-Path $ctorJ13) {
  Invoke-Test 'InjectCtor0413Test(0413)' "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.InjectCtor0413Test' @($ctorJ13)
} else {
  $results += [pscustomobject]@{ Name = 'InjectCtor0413Test(0413)'; Status = 'SKIP'; Summary = '0413 jar absent' }
}
if (Test-Path $ctorJ14) {
  Invoke-Test 'InjectCtor0413Test(0414)' "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.InjectCtor0413Test' @($ctorJ14)
} else {
  $results += [pscustomobject]@{ Name = 'InjectCtor0413Test(0414)'; Status = 'SKIP'; Summary = '0414 jar absent' }
}
# [GateFix batch ledger 117-4/5] WORLD_GATE_BYPASS real-jar weave bench: same-method
# dual-hook chain (LOAD_WORLD ENTRY + GATE PREFIX_INSTALL), prefix PUTFIELD shape,
# original-body instruction-sequence equality, class link check. Full 24-piece sweep
# (ledger 121 remaining-account b): anchors 0213/0114 were the initial pair; non-anchor
# pieces get headless weave coverage here (live windows remain user-click batch).
# Jar resolution: .betacraft originals, .attic投件 for high-repro ids.
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\InjectGateTest.java"
if ($LASTEXITCODE -ne 0) { throw 'InjectGateTest javac failed' }
$gateVers = @(
  'in-20100124-2310','in-20100128-2304','in-20100129-1452','in-20100130',
  'in-20100131-2244','in-20100201-2227','in-20100202','in-20100206-2103',
  'in-20100207-1101','in-20100207-1703','in-20100212-1622','in-20100213',
  'in-20100214','in-20100218-0016','in-20100219','in-20100223',
  'inf-20100227','inf-20100313','inf-20100316','inf-20100320',
  'in-20100112-0826','in-20100113-2015','in-20100114','in-20100122-2251')
foreach ($gv in $gateVers) {
  $gj = Join-Path $env:APPDATA ('.betacraft\versions\' + $gv + '.jar')
  if (-not (Test-Path $gj)) { $gj = Join-Path $env:APPDATA ('.attic\versions\' + $gv + '.jar') }
  if (Test-Path $gj) {
    Invoke-Test ('InjectGateTest(' + $gv + ')') "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.InjectGateTest' @($gv, $gj)
  } else {
    $results += [pscustomobject]@{ Name = ('InjectGateTest(' + $gv + ')'); Status = 'SKIP'; Summary = 'jar absent' }
  }
}
# D8 gate: weather must UNSUPPORTED loudly on L0 lines (own JVMs, static T bind)
Invoke-Test 'D8GateTest(0624)' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.D8GateTest' @('inf-20100624')
Invoke-Test 'D8GateTest(a1.0.3)' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.D8GateTest' @('a1.0.3')

# [§147 Band 0 HUD 补钉批] 假件链（ctor 三参放宽+门关观测+player-null+门开实画 y0=22）
# + 表侧五槽/钩对榫 + 0104 gate=b 断代腿 + 真 0110 b.k 织入冒烟（onHud x1+link 过）。
& "$J\javac.exe" -encoding UTF-8 -cp "out\classes;$O\b5out;$O\gui0_cls;libs\asm-9.7.jar" -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\Band0HudTest.java"
if ($LASTEXITCODE -ne 0) { throw 'Band0HudTest javac failed' }
$hj = Join-Path $env:APPDATA '.betacraft\versions\in-20100110.jar'
if (-not (Test-Path $hj)) { $hj = Join-Path $env:APPDATA '.attic\versions\in-20100110.jar' }
$g4j = Join-Path $env:APPDATA '.betacraft\versions\in-20100104-2154.jar'
if (-not (Test-Path $g4j)) { $g4j = Join-Path $env:APPDATA '.attic\versions\in-20100104-2154.jar' }
Invoke-Test 'Band0HudTest' "$O\b5out;out\classes;$O\gui0_cls;libs\asm-9.7.jar" 'com.mcworldagent.agent.Band0HudTest' @('in-20100110', $hj, 'in-20100104-2154', $g4j)

# [IsoFix batch ledger 126] isometric-screenshot patch class-replacement bench:
# real-jar SHA1 tie-out + patch resource SHA1 pins + this_class tie-out +
# transform output == patch bytes + ISOFIX-REPLACED log + non-whitelist /
# cross-version / disable=ISOFIX negative legs. Runs on $jar (classpath) so the
# jar-resource leg is proven too.
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\IsoFixTest.java"
if ($LASTEXITCODE -ne 0) { throw 'IsoFixTest javac failed' }
foreach ($iv in @('in-20100130','in-20100223','in-20100129-2332')) {
  $ij = Join-Path $env:APPDATA ('.betacraft\versions\' + $iv + '.jar')
  if (-not (Test-Path $ij)) { $ij = Join-Path $env:APPDATA ('.attic\versions\' + $iv + '.jar') }
  if (Test-Path $ij) {
    Invoke-Test ('IsoFixTest(' + $iv + ')') "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.IsoFixTest' @($iv, $ij)
  } else {
    $results += [pscustomobject]@{ Name = ('IsoFixTest(' + $iv + ')'); Status = 'SKIP'; Summary = 'jar absent' }
  }
}

# [F7 DIFF 簇实造批 2026-12-13 账本 §131] IsoAsm 台架×31 件：真 jar 形状对榫
# rulecheck.py 镜像终审钉表（R/arr/rebuild/dirty/type/flags/host）+ RG 新法体
# 逐指令断言 + 宿主原位等长结构断言（区域=B6+NOP2、区域外逐位等、新 methodref
# 解析对榫）+ 双锚（0130/0223 补丁资源 forceUpdateAllRenderers 体归一全等）+
# 负腿（非目标类/非白名单版门/disable=ISOFIX 回退）。
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\IsoAsmTest.java"
if ($LASTEXITCODE -ne 0) { throw 'IsoAsmTest javac failed' }
$isoAsm = @(
  'in-20100125','in-20100128-2200','in-20100128-2304','in-20100129-1447','in-20100129-1452',
  'in-20100131-2156','in-20100131-2229','in-20100131-2236','in-20100131-2241','in-20100131-2244',
  'in-20100201-0025','in-20100201-2227','in-20100202','in-20100204-1541','in-20100204-2027',
  'in-20100205-1558','in-20100205-2241','in-20100206-1437',
  'in-20100206-2034','in-20100206-2103','in-20100207-1101','in-20100207-1647','in-20100207-1703',
  'in-20100211-2327','in-20100212-1210','in-20100212-1622','in-20100213','in-20100214',
  'in-20100218-0011','in-20100218-0016','in-20100219'
)
foreach ($iv in $isoAsm) {
  $ij = Join-Path $env:APPDATA ('.betacraft\versions\' + $iv + '.jar')
  if (-not (Test-Path $ij)) { $ij = Join-Path $env:APPDATA ('.attic\versions\' + $iv + '.jar') }
  if (Test-Path $ij) {
    Invoke-Test ('IsoAsmTest(' + $iv + ')') "$O\b5out;$jar;$asm" 'com.mcworldagent.agent.IsoAsmTest' @($iv, $ij)
  } else {
    $results += [pscustomobject]@{ Name = ('IsoAsmTest(' + $iv + ')'); Status = 'SKIP'; Summary = 'jar absent' }
  }
}

# storage module regression (conditional)
# [L-48f] 先重编 storage 源入 out\classes——旧批编译件不刷新=新 assemble 行为
# 假红（Version 键腿实锤），与 agent 源同纪律。
$stg = 'E:\4k\github-projects\MCWorldAgent\java\storage\out\classes'
if (Test-Path $stg) {
  $stgSrcs = Get-ChildItem -Recurse -Filter *.java 'E:\4k\github-projects\MCWorldAgent\java\storage\src' | ForEach-Object { $_.FullName }
  & "$J\javac.exe" -encoding UTF-8 -d $stg $stgSrcs
  if ($LASTEXITCODE -ne 0) { throw 'storage src javac failed' }
  & "$J\javac.exe" -encoding UTF-8 -cp $stg -d "$O\storage_cls" "$T\src\storage\StorageTest.java"
  if ($LASTEXITCODE -ne 0) { throw 'StorageTest javac failed' }
  Invoke-Test 'storage.StorageTest' "$O\storage_cls;$stg" 'storage.StorageTest' @()
} else {
  $results += [pscustomobject]@{ Name = 'storage.StorageTest'; Status = 'SKIP'; Summary = 'java\storage\out\classes missing' }
  Write-Host 'SKIP storage.StorageTest (storage classes not built)'
}

# ---- final tally ----
Write-Host ''
Write-Host '===== HEADLESS FINAL TALLY ====='
$results | ForEach-Object { Write-Host ("{0,-4} {1,-55} {2}" -f $_.Status, $_.Name, $_.Summary) }
$green = @($results | Where-Object { $_.Status -eq 'GREEN' }).Count
$red = @($results | Where-Object { $_.Status -eq 'RED' }).Count
$skip = @($results | Where-Object { $_.Status -eq 'SKIP' }).Count
Write-Host ("TOTAL items={0} green={1} red={2} skip={3}" -f $results.Count, $green, $red, $skip)
if ($red -gt 0) { exit 1 }
Write-Host 'ALL HEADLESS GREEN (repo-archived suite)'
exit 0
