# AnvilFluidTest

AnvilFluidTest 是面向 Minecraft 26.4.1、NeoForge 26.4.1.3-beta 的流体系统实验仓库。

仓库包含两个 Gradle 模块：

- `fluid`：流体属性、密度分层、管网图、气体扩散、网络同步和 RPC 诊断等库代码。
- `test`：客户端运行测试模组，注册储罐、大储罐、管道、红石泵、测试流体和测试物品。

设计参考：

- [PigeonPlus](https://github.com/PigeonNian/PigeonPlus)
- [Anvilcraft-Plasticraft](https://github.com/WhereisFff/Anvilcraft-Plasticraft)

项目遵循砧艺 `style.xml` 的 Java 格式，并额外遵守以下规则：

1. 静态内部类全部提取为顶层类型，其他内部类保持最少使用。
2. 所有公开类型以及公开或接口内的非 `@Override` 方法与构造器使用 `///` Markdown Javadoc。
3. 除纯数学算法外，避免复杂三元运算符和位运算。

本项目使用 ARR（All Rights Reserved）许可。

## 命令驱动客户端测试

`test` 模块提供三个服务端命令，适合在调试客户端或专用服务端中直接执行：

```text
/anvilfluidtest network setup
/anvilfluidtest network verify
/anvilfluidtest network run
```

`run` 会在命令来源附近创建测试结构，填充水、熔岩和测试气体，等待 20 个服务端刻，
然后检查密度分层、红石泵输送和气体扩散，并在服务端日志中输出
`FLUID_COMMAND_TEST: PASS` 或 `FLUID_COMMAND_TEST: FAIL`。

要启动真实客户端并自动进入 `test/run/saves/New World`、发送 `network run` 命令：

```powershell
.\gradlew.bat :test:runDebugClient --console=plain
```

`runDebugClient` 使用 Java 调试端口 `5005`（JDWP，`suspend=n`），客户端自动执行器由
`-Danvilfluidtest.auto_test=true` 启用。测试结果可从
`test/run/logs/latest.log` 查询：

```powershell
Select-String -Path test/run/logs/latest.log -Pattern 'FLUID_COMMAND_TEST'
```
