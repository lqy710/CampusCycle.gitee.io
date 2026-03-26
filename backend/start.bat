@echo off

:: 设置编码为UTF-8
chcp 65001 >nul

:: 设置环境变量
set JAVA_OPTS=-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8
set GRADLE_OPTS=-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8

:: 启动应用
echo 正在启动 CampusCycle 后端服务...
echo 使用 UTF-8 编码...
.\gradlew bootRun

pause