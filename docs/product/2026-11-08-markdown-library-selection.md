# 微简 Weijian — Markdown 库选型实测（第 22 轮）

> 日期：2026-11-08
> 决策来源：用户「使用 GitHub 优秀的 md 相关项目和依赖，不用自己研发的了，也不用富文本了」
> 结论先行：**解析层用 `org.jetbrains:markdown`（JetBrains 的 CommonMark 解析器，已在 classpath）；渲染层要换成成熟的 Compose 渲染库，前置是 Kotlin 1.9 → 2.0 的工具链升级。**

---

## 0. 为什么重新做选型

第 21 轮的结论是「`compose-rich-editor` 会静默删掉微简的表格/待办/引用/代码块，任何版本都不行」——
那是在找**富文本**方案。现在方向改回 Markdown，那么问题就变成：**Markdown 这一层该由谁来做**。

微简现状：解析/判定/渲染三块里有两块是自己写的：

| 自研部分 | 位置 | 行数 | 说明 |
|---|---|---|---|
| 行级分类 | `util/MarkdownLineParser.kt` | 190 | 手写 `startsWith` 判定标题/引用/列表/待办/表格 |
| 编辑态透明标记渲染 | `presentation/notebook/WysiwygRenderer.kt` | 332 | `VisualTransformation` + 1:1 长度保持 |
| 预览态渲染 | `presentation/notebook/PageEditor.kt` 里的 `MarkdownContent` | ~500 | 另一套行判定（与编辑态「对不上」的病根） |

第 21 轮已经做了一部分：`plainText()`（列表摘要）改成了 CommonMark 解析层。

---

## 1. 候选库实测（读 POM + 反编译，不是看文档猜的）

| 库 | GitHub | 用途 | kotlin-stdlib | Compose 要求 | 与微简（Kotlin 1.9.24 / Compose 1.6.8） |
|---|---|---|---|---|---|
| **`org.jetbrains:markdown:0.7.0`** | [JetBrains/markdown](https://github.com/JetBrains/markdown) ★1.4k | CommonMark+GFM **解析器**（AST） | **1.9.22** | 无（纯 JVM） | ✅ **完全兼容，已在 classpath** |
| `com.mikepenz:multiplatform-markdown-renderer` | [mikepenz/multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer) ★1.1k | Compose **渲染器** | 0.20.0 起 **2.0.0**（0.46.0 要 2.4.21） | Compose MP | ❌ 全部版本要 Kotlin 2.x |
| `com.halilibo.compose-richtext`（richtext-commonmark / richtext-ui-material3） | [Halilibo/compose-richtext](https://github.com/Halilibo/compose-richtext) | CommonMark→AnnotatedString + Compose UI | 1.0.0-alpha02 要 **2.0.21** | Compose 1.7+ | ❌ 要 Kotlin 2.x（0.16.0 是 2022 年的老版，功能太少） |
| `ru.noties:markwon` | [noties/Markwon](https://github.com/noties/Markwon) ★9k | Android **View** 系渲染 | — | View 体系 | ⚠️ 2024-04 停更 2.5 年；且是 View 体系，与微简「纯 Compose 无 XML Activity」冲突 |
| `com.vladsch.flexmark:flexmark:0.64.8` | [flexmark/flexmark-java](https://github.com/vsch/flexmark-java) ★2k | Java CommonMark+GFM 解析器 | Java 8 | 无 | ✅ 可用；但比 intellij-markdown 大，且 wikilink 要额外扩展 |

**硬结论**：在微简当前的工具链下，**能直接用的成熟 md 库就是 `org.jetbrains:markdown`**（而且它已经因为第 21 轮的摘要改造进了 classpath，零新增依赖）。
所有成熟的 **Compose 渲染器**（mike-penz / halilibo）**都要求 Kotlin 2.x** → 想换掉自研渲染层，得先升工具链。

---

## 2. 建议的落法（分三步，不是一步到位）

### D1（本轮）：解析层库化 —— 删掉手写判定

- `MarkdownLineParser` 新增 **文档级** `classifyAll(content)`：用 CommonMark AST **一次解析**得到每行的类别。
- 渲染热路径（编辑态 `WysiwygRenderer`、预览态 `MarkdownContent`）改用它 →
  **编辑态和预览态共用同一次解析的结果**，第 21 轮那句「两边对不上」的病根从根上消掉。
- 微简的方言（待办 `- [ ]`、表格、双链 `[[…]]`、只认 1–3 级标题、缩进子列表）作为**薄补丁**叠在库的 AST 上。

### D2（后续批次）：渲染层换库 —— 前置是工具链升级

- 升级到 **Kotlin 2.0.21**（不是 2.4！`compose-richtext` 1.0.0-alpha02 和 mike-penz 0.20–0.28 都只要 2.0.x）。
- 连带：Compose BOM 2024.06 → 2024.10+（compose 1.7.x）、加 `org.jetbrains.kotlin.plugin.compose`、Hilt/Room/AGP 对齐版本、kapt 保留（Kotlin 2.0 仍支持）。
- 之后可换 `com.halilibo.compose-richtext:richtext-commonmark`（CommonMark→AnnotatedString）或 mike-penz 的完整渲染器，替掉 332 + 500 行自研渲染。
- **风险**：本机 15GB 内存，R8 阶段已经只剩 0.35GB；工具链升级必须单独一轮，且要先跑通全量单测再出包。

### D3（可选）：flexmark 作为「第二解析器」

只有当微简要支持 flexmark 独有能力时才考虑（脚注、定义列表、复杂扩展）。`org.jetbrains:markdown` + 微简补丁层已经够用。

---

## 3. 踩坑记录

- **`org.jetbrains:markdown` 只有 jvm 变体**（会带 `it.unimi.dsi:fastutil-core:8.5.12`）。Kotlin 1.9.22 编译目标兼容，R8 后 APK 只多了 **52KB**（2.75MB → 2.79MB）。
- **空格是独立的 token**（`MarkdownTokenTypes.WHITE_SPACE`），不收它的话「**粗** 文字」会粘成「粗文字」。
- **转义字符在 AST 里保留反斜杠**（渲染器才去掉），取完文本要自己按 CommonMark 规则解一次转义。
- **`[[双链]]` 会被当成「快捷引用链接」**（方括号被吃掉、还留下别名），微简的双链要在解析**之前**先替换掉。
- **表格单元格的子节点就是单元格本身**：`GFMElementTypes.HEADER / ROW` 的 children 逐个拼空格即可。
- `getTextInNode` 是**扩展函数**：Kotlin 侧 `import org.intellij.markdown.ast.getTextInNode` 后写 `node.getTextInNode(source)`；写 `ASTUtilKt.getTextInNode(...)` 编译不过（那是 JVM 门面类）。
