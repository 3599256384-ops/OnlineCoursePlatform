# 组员6 一键编译并运行三个单元测试套件（Windows PowerShell）
# 用法：在项目根目录执行  powershell -ExecutionPolicy Bypass -File docs/组员6/tools/run_unit_tests.ps1

$ErrorActionPreference = "Stop"

$files = Get-ChildItem -Path src, test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $files) {
    throw "未找到 Java 源文件，请在项目根目录执行"
}

Write-Host "== 编译 src + test =="
& javac -encoding UTF-8 -d out $files
if ($LASTEXITCODE -ne 0) {
    throw "javac 失败，退出码 $LASTEXITCODE"
}

$tests = @(
    "com.course.service.CourseModuleTest",
    "com.course.service.UserLearningModuleTest",
    "com.course.service.QualityGateTest"
)

foreach ($test in $tests) {
    Write-Host "== 运行 $test =="
    & java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -cp out $test
    if ($LASTEXITCODE -ne 0) {
        throw "$test 失败，退出码 $LASTEXITCODE"
    }
}

Write-Host "== 全部单元测试通过 =="
