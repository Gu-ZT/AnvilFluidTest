---
trigger: always-on
---

# AnvilFluidTest 开发规范

- 使用简体中文编写回复、文档和注释，Java 标识符与第三方 API 名称保持原样。
- 以根目录 `style.xml` 作为 Java 格式标准。
- 静态内部类全部提取为顶层类型，其他内部类保持最少使用。
- `fluid` 模块的公开类型和公开方法必须包含 Markdown 风格 Javadoc。
- 除纯数学算法外，避免复杂三元运算符和位运算。
- 每个功能阶段单独提交，提交信息使用 Conventional Commits 格式，并在阶段验证后推送。
