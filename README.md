# 安卓版 Windows 11 风格计算器

这是一个 Kotlin + Jetpack Compose Android 工程，包名为 `com.local.win11calculator`，最低支持 Android 8.0。

## 功能

- 标准和科学计算器：历史记录、内存键、百分号、退格、开方、平方、倒数、三角函数、对数、阶乘、角度制。
- 程序员模式：DEC/HEX/OCT/BIN、QWORD/DWORD/WORD/BYTE、AND/OR/XOR/LSH/RSH、二进制位面板。
- 日期计算：日期差、日期加减。
- 单位换算：长度、质量、温度、面积、体积、速度、时间、功率、能量、数据、压力、角度、手动汇率货币。
- 本地 DataStore 保存主题、最近模式、历史记录、内存值和手动汇率。

## 构建

当前项目目录包含中文字符。Windows 下 Android Gradle Plugin 的单元测试运行时 classpath 可能受影响，所以推荐使用脚本自动映射临时 ASCII 盘符：

```powershell
powershell -ExecutionPolicy Bypass -File .\build-debug.ps1
```

输出 APK：

```text
app\build\outputs\apk\debug\app-debug.apk
```
