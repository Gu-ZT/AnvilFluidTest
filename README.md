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
2. `fluid` 模块的公开类型和公开方法使用 Markdown 风格 Javadoc。
3. 除纯数学算法外，避免复杂三元运算符和位运算。

本项目使用 ARR（All Rights Reserved）许可。
