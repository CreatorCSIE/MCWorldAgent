# run.ps1 - MCWorldAgent headless test master entry (ASCII only, PS5, no chained separators)
# Archived 2026-11-22 from %TEMP%\mcaut (B5 test-infra archival batch). Suites:
#   old 11 (A2 0618/0629/1121 + F1 RegistryEquals + VersionResolver)
#   a1.2.0 trio, b1.2_02 trio, b1.7.3 trio, b1.8.1 trio
#   B5LoaderTest x2 branches (classes-dir + jar resources), 218 assertions each
#   HookSnapshot byte-compare vs baseline\hook-snapshot.txt (3 hardcoded groups;
#   inf-20100327/inf-20100618/inf-20100629/a1.1.2_01/a1.2.0/b1.2_02 retired to runtime JSON in L-65)
#   storage module StorageTest (skipped if java\storage\out\classes absent)
#   A2Table19pre3Test (potion live-landing batch 2026-11-28: b1.9-pre3-1402 minimal
#   promotion - SHA1 reverse + potion-chain slots vs T1 forensics + TARGETS_19pre3
#   six-tuples + pre2 chain recheck + gate boundary; no JSON anchor, no fakes)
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
foreach ($d in @('', 'a2out', 'a2out120', 'a2out1202', 'a2out1401', 'a2out1501', 'a2out16', 'a2out173', 'a2out181', 'a2out19pre2', 'a2out19pre3', 'b5out', 'inj0618', 'storage_cls')) {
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

# [b1.8-pre1 取证批 2026-11-28 L-16] TinyAnchor 直建两版家族批（同 19pre 体例——
# ASM 合成实形冒烟；181 字母 rv/abj 跨组零钩隔离腿）
New-Item -ItemType Directory -Force "$O\a2out18pre1" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out18pre1" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table18Pre1FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 18pre1 javac failed' }

# [Alpha a1.2 子带批 2026-11-28 L-17] TinyAnchor 直建五版家族批（同体例——
# WORLD_CTOR 五元组+mob=fb 在册+跨组 cu/mz 零钩隔离腿）
New-Item -ItemType Directory -Force "$O\a2out12a" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out12a" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table12FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 12a javac failed' }

# [Alpha a1.1 子带批 2026-11-28 L-18] 三版家族批（TARGETS_110 新组 nt 断代+
# a1.1.2→表 hookSpecs 承接（L-65 四刀）+两参 LOAD_WORLD 冒烟）
New-Item -ItemType Directory -Force "$O\a2out11a" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2out11a" `
  "$T\src\com\mcworldagent\agent\A2TableTest.java" `
  "$T\src\com\mcworldagent\agent\A2Table11FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite 11a javac failed' }

# [Infdev 带批 2026-11-28 L-19] 十版运行时 JSON 家族对榫（B5 数据路线零 Java 表）
# [Infdev 早期段批 2026-11-28 L-20] 0413-0420 四版家族对榫（同路线）
# [L-34 A档entity批 2026-11-30] 0316-0325 四版实体面 JSON 对榫（同路线）
New-Item -ItemType Directory -Force "$O\a2outinf" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2outinf" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevFamilyTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevEarlyTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevEntityTest.java" `
  "$T\src\com\mcworldagent\agent\A2TableInfdevProtoTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite inf javac failed' }

# [Alpha a1.0.x 子带批 2026-11-28 L-21] 六版运行时 JSON 家族对榫（同 B5 路线）
New-Item -ItemType Directory -Force "$O\a2outa10" | Out-Null
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\a2outa10" `
  "$T\src\com\mcworldagent\agent\A2TableA10FamilyTest.java"
if ($LASTEXITCODE -ne 0) { throw 'suite a10 javac failed' }

# ---- B5 loader + snapshot tools + guard batch ----
& "$J\javac.exe" -encoding UTF-8 -cp 'out\classes;libs\asm-9.7.jar' -d "$O\b5out" `
  "$T\src\com\mcworldagent\agent\B5LoaderTest.java" "$T\src\com\mcworldagent\agent\GuardTest.java" `
  "$T\src\com\mcworldagent\agent\D8GateTest.java" `
  "$T\src\com\mcworldagent\agent\NbtCodecTest.java" `
  "$T\src\com\mcworldagent\agent\NoiseSeedTest.java" `
  "$T\src\com\mcworldagent\agent\HookSnapshot.java"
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
# b1.8-pre1 取证批（2026-11-28 全覆盖批产 L-16: TinyAnchor 直建 pre1-1/pre1-2 两版
# vs 终账锚 98 槽+跨组隔离+ASM 合成冒烟+XP 右移/扩展面专项钉值）
Invoke-Test 'com.mcworldagent.agent.A2Table18Pre1FamilyTest' `
  "$O\a2out18pre1;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table18Pre1FamilyTest' @()
# Alpha a1.2 子带批（2026-11-28 全覆盖批产 L-17: TinyAnchor 直建 a1.2.3 系四件+
# a1.2.5 五版 vs 终账锚 61 槽+mobClasses 9+mob=fb 在册+WORLD_CTOR+跨组零钩+ASM 冒烟）
Invoke-Test 'com.mcworldagent.agent.A2Table12FamilyTest' `
  "$O\a2out12a;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2Table12FamilyTest' @()
# Alpha a1.1 子带批（2026-11-28 全覆盖批产 L-18: TinyAnchor 直建 a1.1.0-1/-2+
# a1.1.2 三版 vs 终账锚 58 槽+mob=ek+TARGETS_110 复用/a1.1.2 hookSpecs 承接+两参 LOAD 冒烟）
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
# L-35 画像批（0227/0313 两件部分画像 JSON vs entity 面钉值+三重死负腿+
# 双钩六元组+mobs 10 键+跨组隔离+基线不回退）
Invoke-Test 'com.mcworldagent.agent.A2TableInfdevProtoTest' `
  "$O\a2outinf;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableInfdevProtoTest' @()
# Alpha a1.0.x 子带批（2026-11-28 L-21: TinyAnchor specA10 直建六版运行时 JSON）
Invoke-Test 'com.mcworldagent.agent.A2TableA10FamilyTest' `
  "$O\a2outa10;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.A2TableA10FamilyTest' @()
# b1.5_01 trio (2026-11-28 转正批: builtin build1501()+TARGETS_1501 in, InjectSmoke added;
# A2Table1501Test keeps injectTable as anchor-regression leg after builtin cross-check)
$cp1501 = "$O\a2out1501;out\classes;libs\asm-9.7.jar"
foreach ($cls in @("com.mcworldagent.agent.A2Table1501Test",
                   "com.mcworldagent.agent.FakeOps1501Test",
                   "com.mcworldagent.agent.InjectSmoke1501Test")) {
  Invoke-Test $cls $cp1501 $cls @()
}
# b1.4_01 trio (2026-11-28 转正批: builtin build1401()+TARGETS_1401 in, InjectSmoke added;
# A2Table1401Test keeps injectTable as anchor-regression leg after builtin cross-check)
$cp1401 = "$O\a2out1401;out\classes;libs\asm-9.7.jar"
foreach ($cls in @("com.mcworldagent.agent.A2Table1401Test",
                   "com.mcworldagent.agent.FakeOps1401Test",
                   "com.mcworldagent.agent.InjectSmoke1401Test")) {
  Invoke-Test $cls $cp1401 $cls @()
}
# b1.6 trio (2026-11-28 转正批: builtin build16()+TARGETS_16 in, InjectSmoke added;
# A2Table16Test keeps injectTable as anchor-regression leg after builtin cross-check)
# + family test (2026-11-28 全覆盖批产试点转正批: derive16 x6 vs draft JSONs +
# TARGETS_16 reuse + per-version transform smoke)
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
# D8 gate: weather must UNSUPPORTED loudly on L0 lines (own JVMs, static T bind)
Invoke-Test 'D8GateTest(0624)' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.D8GateTest' @('inf-20100624')
Invoke-Test 'D8GateTest(a1.0.3)' "$O\b5out;out\classes;libs\asm-9.7.jar" 'com.mcworldagent.agent.D8GateTest' @('a1.0.3')

# HookSnapshot regression: byte-compare vs archived baseline
$snap = & "$J\java.exe" -cp "$O\b5out;out\classes;libs\asm-9.7.jar" com.mcworldagent.agent.HookSnapshot 2>&1
$snapFile = Join-Path $O 'hook-snapshot.txt'
[System.IO.File]::WriteAllLines($snapFile, ($snap | ForEach-Object { "$_" }), (New-Object System.Text.UTF8Encoding($false)))
$base = Get-Content (Join-Path $T 'baseline\hook-snapshot.txt')
$cur = Get-Content $snapFile
$diff = @(Compare-Object $base $cur)
if ($diff.Count -eq 0) {
  $results += [pscustomobject]@{ Name = 'HookSnapshot-vs-baseline'; Status = 'GREEN'; Summary = "byte-identical ($($cur.Count) lines)" }
  Write-Host "GREEN HookSnapshot-vs-baseline :: byte-identical ($($cur.Count) lines)"
} else {
  $results += [pscustomobject]@{ Name = 'HookSnapshot-vs-baseline'; Status = 'RED'; Summary = "$($diff.Count) diff lines" }
  Write-Host "RED HookSnapshot-vs-baseline :: $($diff.Count) diff lines"
  $diff | Select-Object -First 10 | ForEach-Object { Write-Host ("  {0} {1}" -f $_.SideIndicator, $_.InputObject) }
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
