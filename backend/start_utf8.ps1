# 设置 PowerShell 编码为 UTF-8
$OutputEncoding = [System.Text.UTF8Encoding]::new()
[console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
[console]::InputEncoding = [System.Text.UTF8Encoding]::new()

# 设置环境变量
$env:JAVA_OPTS = "-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"
$env:GRADLE_OPTS = "-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"

# 输出编码信息
Write-Host "PowerShell 输出编码: $($OutputEncoding.EncodingName)"
Write-Host "控制台输出编码: $([console]::OutputEncoding.EncodingName)"
Write-Host "控制台输入编码: $([console]::InputEncoding.EncodingName)"
Write-Host "JAVA_OPTS: $env:JAVA_OPTS"
Write-Host "GRADLE_OPTS: $env:GRADLE_OPTS"

# 启动应用
Write-Host "正在启动 CampusCycle 后端服务..."
Write-Host "使用 UTF-8 编码..."

# 执行启动命令
.\gradlew bootRun
