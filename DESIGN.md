---
name: 面序 · AI 模拟面试平台
description: 静室考台：亲和轻盈、触感明确的中文校招简历梳理与 AI 模拟面试设计系统
colors:
  pine-soot-green: "#064e43"
  pine-soot-hover: "#0a5f52"
  pine-soot-press: "#043a32"
  pine-mist-50: "#eef5f1"
  pine-mist-100: "#dcebe3"
  amber-seal-gold: "#f5c000"
  amber-seal-text: "#8a6400"
  amber-seal-strong: "#755400"
  amber-seal-50: "#fdf6dc"
  indigo-slate-text: "#0f4c5c"
  indigo-slate-50: "#eaf3f5"
  indigo-slate-100: "#d2e6eb"
  cinnabar-danger: "#b42318"
  cinnabar-danger-50: "#fef3f2"
  cinnabar-recording: "#d92d20"
  xuan-paper-canvas: "#f6f7f4"
  pure-paper-surface: "#ffffff"
  sunken-paper-gray: "#f1f3ef"
  frosted-paper-glass: "rgba(246, 247, 244, 0.82)"
  pine-ink: "#14201b"
  pine-ink-body: "#3d4a43"
  moss-muted: "#5f6c65"
  bamboo-subtle: "#9aa59f"
  ink-hairline: "rgba(20, 32, 27, 0.08)"
  ink-hairline-strong: "rgba(20, 32, 27, 0.16)"
typography:
  display:
    fontFamily: "\"Segoe UI Variable Text\", \"Segoe UI\", -apple-system, BlinkMacSystemFont, \"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei UI\", \"Microsoft YaHei\", system-ui, sans-serif"
    fontSize: "36px"
    fontWeight: 700
    lineHeight: 1.3
    letterSpacing: "-0.01em"
    fontFeature: "tabular-nums"
  headline:
    fontFamily: "\"Segoe UI Variable Text\", \"Segoe UI\", -apple-system, BlinkMacSystemFont, \"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei UI\", \"Microsoft YaHei\", system-ui, sans-serif"
    fontSize: "28px"
    fontWeight: 600
    lineHeight: 1.35
    letterSpacing: "0em"
  title:
    fontFamily: "\"Segoe UI Variable Text\", \"Segoe UI\", -apple-system, BlinkMacSystemFont, \"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei UI\", \"Microsoft YaHei\", system-ui, sans-serif"
    fontSize: "20px"
    fontWeight: 600
    lineHeight: 1.45
    letterSpacing: "0em"
  body:
    fontFamily: "\"Segoe UI Variable Text\", \"Segoe UI\", -apple-system, BlinkMacSystemFont, \"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei UI\", \"Microsoft YaHei\", system-ui, sans-serif"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: 1.75
    letterSpacing: "0em"
  ui:
    fontFamily: "\"Segoe UI Variable Text\", \"Segoe UI\", -apple-system, BlinkMacSystemFont, \"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei UI\", \"Microsoft YaHei\", system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 500
    lineHeight: 1.5
    letterSpacing: "0em"
  label:
    fontFamily: "\"Segoe UI Variable Text\", \"Segoe UI\", -apple-system, BlinkMacSystemFont, \"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei UI\", \"Microsoft YaHei\", system-ui, sans-serif"
    fontSize: "12px"
    fontWeight: 600
    lineHeight: 1.5
    letterSpacing: "0.04em"
    fontFeature: "tabular-nums"
rounded:
  sm: "8px"
  md: "10px"
  lg: "16px"
  xl: "20px"
  full: "999px"
spacing:
  s-1: "4px"
  s-2: "8px"
  s-3: "12px"
  s-4: "16px"
  s-5: "20px"
  s-6: "24px"
  s-8: "32px"
  s-10: "40px"
  s-14: "56px"
  s-18: "72px"
components:
  button-primary:
    backgroundColor: "{colors.pine-soot-green}"
    textColor: "{colors.pure-paper-surface}"
    typography: "{typography.ui}"
    rounded: "{rounded.md}"
    padding: "8px 16px"
    height: "40px"
  button-primary-hover:
    backgroundColor: "{colors.pine-soot-hover}"
    textColor: "{colors.pure-paper-surface}"
    rounded: "{rounded.md}"
  button-primary-active:
    backgroundColor: "{colors.pine-soot-press}"
    textColor: "{colors.pure-paper-surface}"
    rounded: "{rounded.md}"
  button-secondary:
    backgroundColor: "{colors.pure-paper-surface}"
    textColor: "{colors.pine-ink-body}"
    typography: "{typography.ui}"
    rounded: "{rounded.md}"
    padding: "8px 16px"
    height: "40px"
  button-secondary-hover:
    backgroundColor: "{colors.pine-mist-50}"
    textColor: "{colors.pine-soot-green}"
    rounded: "{rounded.md}"
  button-ghost:
    backgroundColor: "transparent"
    textColor: "{colors.pine-soot-green}"
    typography: "{typography.ui}"
    rounded: "{rounded.md}"
    padding: "8px"
    height: "40px"
  input-field:
    backgroundColor: "{colors.pure-paper-surface}"
    textColor: "{colors.pine-ink}"
    typography: "{typography.ui}"
    rounded: "{rounded.md}"
    padding: "0 12px"
    height: "44px"
  card-surface:
    backgroundColor: "{colors.pure-paper-surface}"
    textColor: "{colors.pine-ink}"
    rounded: "{rounded.lg}"
    padding: "24px"
  card-sunken:
    backgroundColor: "{colors.sunken-paper-gray}"
    textColor: "{colors.pine-ink-body}"
    rounded: "{rounded.md}"
    padding: "20px"
  status-pill-confirmed:
    backgroundColor: "{colors.pine-mist-50}"
    textColor: "{colors.pine-soot-green}"
    typography: "{typography.label}"
    rounded: "{rounded.full}"
    padding: "0 12px"
    height: "24px"
  status-pill-warning:
    backgroundColor: "{colors.amber-seal-50}"
    textColor: "{colors.amber-seal-text}"
    typography: "{typography.label}"
    rounded: "{rounded.full}"
    padding: "0 12px"
    height: "24px"
  nav-item-active:
    backgroundColor: "{colors.pine-soot-green}"
    textColor: "{colors.pure-paper-surface}"
    typography: "{typography.ui}"
    rounded: "{rounded.md}"
    padding: "0 12px"
    height: "40px"
  segmented-control:
    backgroundColor: "{colors.sunken-paper-gray}"
    textColor: "{colors.moss-muted}"
    typography: "{typography.ui}"
    rounded: "{rounded.md}"
    padding: "4px"
  formal-timer:
    backgroundColor: "{colors.sunken-paper-gray}"
    textColor: "{colors.pine-soot-green}"
    typography: "{typography.display}"
    rounded: "{rounded.md}"
    padding: "16px 20px"
---

# Design System: 面序 · AI 模拟面试平台

## Overview

**Creative North Star: "静室考台 · The Quiet Prep Desk"**

「面序」的界面是一张为校招求职学生铺开的温润纸感书桌与安静模拟考台。它以宣纸暖灰为画布、松烟深绿为定调主色，在秩序清晰的布局中传递亲和、轻盈、富有鼓励感的校园成长氛围——帮助学生卸下焦虑，把真实简历中的项目经历梳理清楚、讲出底气。

与冷冰冰的后台管理系统或压迫感强烈的在线监考平台不同，这套视觉系统明确拒绝生硬的后台表格感与严肃考场压力感。每一个主工作台（简历校对、示范学习、专项训练、正式模拟、五维报告）都通过清晰浮雕的纯白纸卡、明确的触感反馈与温和的语义色阶，让学生在每一步都清楚自己身处闭环的哪一环、下一步该做什么，从而获得持续推进的掌控感。

**Key Characteristics:**
- **文房自然色谱**：宣纸暖灰画布叠加松烟深绿主色、琥珀印金提示与靛青石技术色，全套色值带极微绿意而无刺眼荧光。
- **亲和轻盈的成长陪伴感**：充足的留白与呼吸感、鼓励性的状态提示与进度脉络，拒绝冷硬后台表格式堆砌与高压监考氛围。
- **明确浮雕与空间主次**：核心纸卡、吸底操作条与弹层通过 1px 墨线与多层结构投影建立清晰的立体落差，主次一目了然。
- **利落自信的控件触感**：饱满的圆角、40–44px 舒适点击热区、纯色稳态过渡的主按钮与滑动分段器，交互干脆可预期。
- **中文长文与数据双优排版**：15px / 1.75 行高服务简历与作答复盘阅读，全站等宽数字（`tabular-nums`）稳定承载倒计时与五维评分。

## Colors

一套源自文房自然意象的低饱和暖纸与深墨绿色谱，以极高的文字可读性（AA/AAA 级对比度）为底线，用色阶区分成长阶段与反馈情绪。

### Primary
- **松烟深绿（Pine-Soot Green）** (#064e43): 品牌核心主色（白底对比度 9.6:1）。用于主行动按钮、激活态导航胶囊、品牌印记、输入框聚焦边框、输入光标（`caret-color`）、核心数据强调与自我介绍阶段标签。
- **松烟悬停绿（Pine-Soot Hover）** (#0a5f52): 主按钮悬停态与品牌渐变尾端色，提供清晰但不刺眼的提亮反馈。
- **松烟按压绿（Pine-Soot Press）** (#043a32): 主按钮按下态，稳健下沉，确立利落的点击确认感。
- **松烟薄雾 50（Pine Mist 50）** (#eef5f1): 轻盈的鼓励性高亮底色，用于已确认状态胶囊、已练习徽章、选中题卡底色、录音进行中计时槽与导航悬停底。
- **松烟薄雾 100（Pine Mist 100）** (#dcebe3): 浅绿描边、文本选中背景（`::selection`，对比度 12.5:1）与已完成进度节点的柔和填充。

### Secondary
- **琥珀印金（Amber Seal Gold）** (#f5c000): 品牌图标右下角斜尾点睛色、登录页主标语下划线高光与提醒条装饰，象征被点亮的关键经历。
- **琥珀温墨（Amber Seal Text）** (#8a6400): 白底对比度 5.4:1，用于待校对状态胶囊、未保存编辑提示与温和警示文字。
- **琥珀浓墨（Amber Seal Strong）** (#755400): 在琥珀浅底上达 6.4:1，专用于正式模拟的「项目深挖 / 追问」阶段标签、最后 10 秒倒计时紧急预警及服务未就绪提示卡。
- **琥珀浅笺（Amber Seal 50）** (#fdf6dc): 琥珀语义的柔和底色，用于提醒条、可重试恢复提示、倒计时最后 10 秒预警槽与项目深挖徽章底。

### Tertiary
- **靛青石（Indigo Slate Text）** (#0f4c5c): 与松烟深绿邻近的冷静青灰（浅青底上 8.4:1），专用于区分正式模拟的「技术问答」阶段，使三阶段脉络（绿 → 琥珀 → 靛青）一眼可辨而不显杂乱。
- **靛青薄雾 50 / 100（Indigo Slate 50 / 100）** (#eaf3f5 / #d2e6eb): 技术问答标签的浅底与细描边。

### Neutral
- **宣纸暖灰（Xuan-Paper Canvas）** (#f6f7f4): 全站纯色画布底色，不叠加花哨纹理或背景图，以温和的纸感降低长时间校对与复盘的视觉疲劳。
- **纯白纸面（Pure Paper Surface）** (#ffffff): 卡片、表单输入框、弹窗、抽屉与浮层操作条的前景表面，与宣纸暖灰形成明快纸张叠层。
- **素笺沉降灰（Sunken Paper Gray）** (#f1f3ef): 沉降式辅助表面，用于只读简历区块、表头、分段器轨道、空态计时槽与进度条底层轨道。
- **毛玻璃纸雾（Frosted Paper Glass）** (rgba(246, 247, 244, 0.82)): 吸顶导航栏半透明底色，配合 `backdrop-filter: saturate(180%) blur(20px)` 在滚动时保持通透层次。
- **墨绿炭黑（Pine-Ink）** (#14201b): 带微弱松绿底色的主标题与核心文字色，比纯黑更温润协调。
- **松墨正文灰（Pine-Ink Body）** (#3d4a43): 正文内容、表单字段标签与次级按钮文字。
- **青苔辅助灰（Moss Muted）** (#5f6c65): 白底 5.5:1 / 画布 5.1:1，用于辅助说明、元信息、占位提示与页脚。
- **淡竹装饰灰（Bamboo Subtle）** (#9aa59f): 仅限图标、空状态线稿与纯装饰元素，禁止承载需阅读的正文或关键提示。
- **墨韵细线（Ink Hairline / Strong）** (rgba(20, 32, 27, 0.08) / rgba(20, 32, 27, 0.16)): 分割线、卡片轮廓与控件描边。
- **朱砂警示系（Cinnabar Danger / Recording）** (#b42318 / #fef3f2 / #d92d20): 严格限定于错误提示、删除/技术中断等不可逆风险与录音实时红点脉冲（白底 6.6:1）。

### Named Rules
**The One-Voice Ink Rule.** 松烟深绿是全站唯一的主导品牌色；琥珀印金仅服务于「高光点睛、项目阶段与预警」，靛青石仅服务于「技术阶段区分」，朱砂红仅服务于「危险与录音态」，绝不把多种高饱和色同时铺满同一屏。

**The Solid-State Action Rule.** 主行动按钮与关键倒计时数字必须使用纯色前景与纯色背景过渡，禁止在可切换语义色的数字上使用 `background-clip: text` 渐变裁剪，也禁止在按钮悬停时切换 `background-image` 导致短暂白闪。

## Typography

**Display Font:** `"Segoe UI Variable Text", "Segoe UI", -apple-system, BlinkMacSystemFont, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei UI", "Microsoft YaHei", system-ui, sans-serif`
**Body Font:** 同上（中文桌面端原生无衬线栈，关闭伪粗体 `font-synthesis: none`，启用 `text-rendering: optimizeLegibility`）
**Label/Mono Font:** 同字体栈配合 `font-variant-numeric: tabular-nums`（用于计时器、题号、评分、分页与时间戳）

**Character:** 零外部字体加载延迟、在 Windows 与 macOS 上均清晰锐利的现代中文无衬线排版。通过宽松的中文行高（1.75）缓解长文本压迫感，以粗细对比与等宽数字建立利落的阅读秩序。

### Hierarchy
- **Display** (700, 36px / 页头响应 `clamp(26px, 3vw, 36px)`, line-height 1.3, letter-spacing -0.01em): 登录页品牌主标题、正式模拟倒计时大数字（`tabular-nums`）及五维报告总分展示。
- **Headline** (600, 28px, line-height 1.35): 页面一级标题（`h1`）与登录表单卡片主标题，配合 `text-wrap: balance` 避免孤字换行。
- **Title** (600–650, 20px, line-height 1.45): 面板二级标题（`h2`，带 4×18px 左侧松烟绿竖标）、弹窗标题与正式模拟题干。
- **Subtitle** (600, 16px, line-height 1.5): 卡片子标题（`h3`）、项目条目标题与引导卡标题。
- **Body** (400, 15px, line-height 1.75): 简历正文、典型示范解析、题目详细描述与复盘点评；页头副标题限制 `max-width: 62ch` 保证舒适行宽。
- **UI & Small** (500 / 400, 14px / 1.5 与 13px / 1.6): 按钮、导航项、输入框内容、表单标签（13px, 600）与辅助说明文案。
- **Label / Caption** (500–600, 12px, line-height 1.5, letter-spacing 0.04em): 眉标（带 14×2px 绿色横线）、状态胶囊、元信息时间与表格表头。

### Named Rules
**The Steady-Digit Rule.** 所有会跳动或需纵向对齐的数字——倒计时秒数、总耗时、题号、简历计数、五维得分与页码——必须启用 `font-variant-numeric: tabular-nums`，杜绝刷新时的横向抖动。

**The Readable-Chinese Measure Rule.** 中文正文固定使用 15px 配合 1.75 行高，长说明段落不超过 62ch，标题与正文一律开启 `overflow-wrap: anywhere` 防止超长英文技术词撑破卡片。

## Layout

系统遵循**桌面端优先、渐进兼容**的空间模型，以居中容器和清晰列宽为不同任务匹配最舒适的视线宽度：

- **容器层级**：
  - 全站主画布与顶部导航：`max-width: 1180px`，左右自适应留白 `clamp(20px, 3vw, 32px)`，顶部留白 `40px`、底部留白 `72px`。
  - 登录双栏页：`max-width: 1120px`，左故事示例卡与右登录表单呈 `1.1fr : 1fr` 比例，列间距 `56px`。
  - 模拟训练工作台：`max-width: 1080px`，防止超宽屏下题目列表视线横向漂移。
  - 专注单栏任务（正式模拟、窄版个人页）：`820px` 窄页壳；正式模拟内部页头、报错条、设置卡与作答卡严格统一为 `760px` 居中阅读列，结束结果卡收束至 `560px`。
- **空间节奏（4px 基准步阶）**：
  - 控件内部紧排：`4px` / `8px` / `12px`（图标间距、标签组、选项间隙）。
  - 表单与卡片内部呼吸：`16px` / `20px` / `24px`（标准卡片内边距 `24px`，表单项下边距 `24px`）。
  - 区块与页面大节奏：`32px` / `40px` / `56px` / `72px`（页头下边距 `32px`、登录栏间距 `56px`）。
- **网格与主从模式**：
  - 简历校对与项目管理采用「左原文/列表 + 右编辑/详情」两栏主从结构；表单内部使用 `repeat(2, minmax(0, 1fr))` 网格（`gap: 0 20px`）。
  - 顶部导航固定 `64px` 高；正式模拟进入作答后在根节点挂载专注态，弱化顶部导航非焦点项（`opacity: 0.4`）以收敛干扰。
- **响应式断点**：
  - `≤ 1024px`：导航栏隐藏副标题与链接图标，主导航折行至第二排并支持横向滑动渐隐（`100px` 导航高）。
  - `< 960px`：登录页隐藏左侧故事展示区，表单居中收束至 `480px`。
  - `≤ 900px`：两栏项目字段网格与专项配置区折叠为单栏。
  - `≤ 760px`：页面顶部内边距收紧至 `24px`，卡片内边距减至 `20px`，表单网格与带操作页头改为纵向堆叠，弹窗底部按钮等宽铺满。
  - `< 480px`：导航右侧隐藏用户名与下拉箭头，仅保留头像圆钮；`≤ 550px` 时正式模拟底部按钮等宽堆叠。

## Elevation & Depth

本系统采用**明确浮雕 + 结构投影**的空间哲学：在安静的宣纸暖灰画布之上，每一张纯白纸卡、浮起操作条和模态弹层都拥有清晰可辨的立体落差，让用户无需仔细找边框就能瞬间辨别“哪一层是当前主操作台、哪一层只是辅助承载区”。所有阴影均以墨绿炭黑（`rgba(20, 32, 27, ...)`）或松烟深绿（`rgba(6, 78, 67, ...)`）为色底，避免生硬死黑。

### Shadow Vocabulary
- **沉降层（Sunken）** (`background: #f1f3ef`，无阴影): 低于纯白纸面的辅助槽位，用于只读区、分段器轨道、未激活计时区与表格表头。
- **静置纸卡（Card Elevation）** (`0 0 0 1px rgba(20,32,27,.08), 0 1px 2px rgba(20,32,27,.04), 0 4px 16px -4px rgba(20,32,27,.06)`): 标准卡片与工具条的默认立体落差，1px 极细墨线锁边加柔和底影。
- **浮起焦点（Raised Elevation）** (`0 0 0 1px rgba(20,32,27,.08), 0 2px 4px rgba(20,32,27,.04), 0 12px 32px -8px rgba(6,78,67,.14)`): 登录主卡、示例展示卡与悬停简历卡，带松烟绿环境光晕。
- **交互托举（Interactive Lift）** (`0 0 0 1px rgba(20,32,27,.08), 0 10px 28px -12px rgba(6,78,67,.20)` + `translateY(-2px / -3px)`): 仪表盘面板与简历卡片悬停时的明确上浮反馈。
- **悬浮操作与弹层（Pop Elevation）** (`0 0 0 1px rgba(20,32,27,.08), 0 16px 48px -12px rgba(20,32,27,.20)`): 对话框、确认弹窗、抽屉、吸底训练操作栏与校对页操作栏；模态背景叠加 `rgba(20,32,27,.32)` 与 `blur(2px)` 遮罩。
- **焦点光环（Focus Ring）** (`0 0 0 3px rgba(6, 78, 67, 0.28)`): 全站统一的键盘 `:focus-visible` 与输入聚焦光环，清晰友好。

### Named Rules
**The Layered-Hierarchy Rule.** 页面中最多同时出现三层空间深度：宣纸画布 → 纯白纸卡（Card / Raised）→ 悬浮操作栏或弹层（Pop）。禁止在纯白纸卡内部再嵌套带 `Card` 投影的二级白卡；嵌套区块一律改用素笺沉降灰（`#f1f3ef`）向内退让。

**The Tinted-Shadow Rule.** 阴影必须继承墨绿炭黑或松烟深绿的色相，且随浮起高度自然加深扩散；禁止使用纯黑 `rgba(0,0,0,...)` 硬投影。

## Shapes

整体造型遵循**亲和圆润、层级递增**的圆角梯度，容器越大圆角越舒展，传达轻盈友好而不稚气的校园成长气质：

- **圆角梯度**：
  - `8px`（`sm`）：小徽章、分段器内部滑块、标签、品牌方块印记、提示条与微按钮。
  - `10px`（`md`）：按钮、输入框、下拉框、导航激活胶囊、沉降区块、题目卡与列表行。
  - `16px`（`lg`）：主表面卡片、简历卡片、准备流程轨、训练吸底操作条与空状态虚线框。
  - `20px`（`xl`）：登录表单卡、示例预览卡、对话框与消息确认框，给予主舞台与弹层更温润的包裹感。
  - `999px`（`full`）：状态胶囊、圆形头像、进度条、步骤序号圆点与推荐筹码。
- **结构锚点与标识几何**：
  - 品牌印记（`favicon.svg` 与页头标识）为圆角方框叠加右下 43° 斜向印尾（图标版采用松烟绿底 + 纯白方框 + 琥珀印金斜尾），寓意「方正有序、履历留痕」。
  - 卡片顶部常用 `2px` 松烟绿细顶条与 `4×18px` 标题左侧竖标建立阅读起点；选中题卡与项目行采用左侧 `3px` 松烟绿内嵌高亮线配浅绿底色；空状态与「新增简历」卡采用 `1–1.5px dashed` 虚线轮廓与常规实体卡形成明显区分。

## Components

所有基础控件以**利落自信、触感明确（Tactile & Confident）**为设计准则：点击热区不低于 `40px`，动效统一使用平滑减速曲线（`cubic-bezier(0.22, 1, 0.36, 1)`，微交互 `120ms`，卡片与滑块 `200ms`，页面切换 `360ms`），并全局尊重 `prefers-reduced-motion: reduce`。

### Buttons
触感明确、主次分明的行动控件，让每一步推进都有干脆的反馈。
- **Shape:** 饱满圆角矩形（`10px` 半径），默认最小高度 `40px`（大号与登录提交按钮 `44–46px`），内边距 `8px 16px`，字号 `14px`，字重 `500`（主按钮 `600`）。
- **Primary:** 松烟深绿纯色底（`#064e43`）配纯白字（`#ffffff`）与轻度绿调底影（`0 2px 8px -4px rgba(6,78,67,.55)`）。
- **Hover / Focus / Active:** 主按钮悬停切换至 `#0a5f52` 并加深绿调底影（不位移、无背景图切换防闪烁），按下沉入 `#043a32`；次级按钮悬停切换至松烟薄雾底（`#eef5f1`）配深绿边框与文字，轻微上浮 `1px` 并在按下回落；键盘聚焦统一展示 `3px` 松烟绿光环。
- **Secondary / Ghost / Danger:** 次级按钮采用纯白底 + 墨韵描边 + 松墨字；文字/链接按钮无边框，松烟绿字，悬停透出 `#eef5f1` 浅底；删除等危险动作采用纯白底配朱砂红字，悬停渐入 `#fef3f2` 浅红底（确认弹窗中的主删除钮直接采用朱砂红实心底）。

### Chips & Status Pills
一眼可辨的状态与语义标记，克制而不嘈杂。
- **Style:** 状态胶囊采用全圆角（`999px`）、最小高度 `22–24px`、内边距 `0 12px`、12px 粗体文字，左侧自带 `4px` 实心圆点（继承 `currentColor`）；常规内容标签采用 `8px` 轻圆角。
- **State:** 已确认/成功/自我介绍使用松烟薄雾底 + 松烟绿字 + 浅绿内描边；待处理/项目深挖使用琥珀浅笺底 + 琥珀墨字；技术问答使用靛青浅底 + 靛青石字；失败/异常使用朱砂浅红底 + 朱砂红字；中性/归档使用素笺沉降灰底 + 青苔灰字。

### Cards / Containers
清晰的纸张浮雕容器，托起页面核心任务流。
- **Corner Style:** 标准纸卡 `16px` 半径；登录主卡与弹层 `20px` 半径；内部沉降槽 `10px` 半径。
- **Background:** 表面纯白（`#ffffff`）；关键概览头卡（简历页头、个人资料、报告总览）叠加极轻的松烟绿到纯白径向/线性微润渐变（`#eef5f1 → #ffffff`）。
- **Shadow Strategy:** 静置用 `Card Elevation`，主视觉与登录卡用 `Raised Elevation`，可点击仪表盘面板与简历卡悬停触发 `Interactive Lift` 上浮。
- **Border:** 1px 墨韵细线（`rgba(20, 32, 27, 0.08)`），仪表盘主面板顶部带 2px 松烟绿细饰线（`opacity: 0.65`）。
- **Internal Padding:** 自适应 `clamp(20px, 3vw, 32px)`，标准面板 `24px`，移动端收敛至 `20px`。

### Inputs / Fields
宽敞稳健、容错友好的录入体验，适配长篇简历与作答内容。
- **Style:** 纯白底、1px 墨韵强描边内阴影、`10px` 圆角、最小高度 `44px`；文本域使用 `12px` 内边距与 `1.75` 宽松行高；字段标签采用 `13px / 600` 松墨灰，与输入框间距 `8px`。
- **Hover / Focus:** 悬停加深内描边至 `rgba(20,32,27,.28)` 并微润 4% 浅绿底；聚焦切换为 `1px` 松烟绿内框 + `3px` 焦点光环，输入光标为松烟绿。
- **Error / Upload:** 校验错误聚焦时内框切换为 `1px` 朱砂红；拖拽上传区采用素笺沉降灰底配虚线边，拖入或悬停变为松烟绿描边与 `#eef5f1` 柔和底色。

### Navigation
通透轻盈的顶部导航，将校招备考闭环自然分组，并在正式模拟时懂得退让。
- **Style & Typography:** 吸顶 `64px` 高，毛玻璃暖灰底（`rgba(246, 247, 244, 0.82)` + `blur(20px)`）与 1px 底细线，滚动超过 4px 后浮现底部软阴影。左侧为「面序」品牌印记与「AI 模拟面试」副标，中间按「资料准备 · 模拟演练 · 报告复盘」三组以 `3px` 圆点分隔，右侧为带头像圆钮的个人账户菜单。
- **States:** 默认松墨字配 `15px` 青苔灰图标；悬停透出 `#eef5f1` 浅底与松烟绿图文；激活项切换为松烟绿实心胶囊（配纯白图文与绿调底影），图标在激活悬停态严格保持纯白可见。
- **Focus & Mobile Treatment:** 正式模拟中开启专注态，左侧浮现「正式模拟进行中」浅绿胶囊，中间无关导航自动降至 `0.4` 透明度；`< 1024px` 时副标与图标隐藏、主导航折行横向滚动。

### Signature Components
- **面序品牌印记（Brand Mark）:** `20–32px` 圆角绿框叠加右下角 43° 斜尾（图标版采用琥珀印金斜尾），在启动页与导航左上角构成独特记忆点。
- **滑动分段器（Segmented Control）:** 素笺沉降灰圆角槽（`10px`）内嵌纯白带卡影的滑动指示块（`200ms` 缓出平移），支持方向键切换与 `aria-pressed`，用于训练模式等互斥视图切换。
- **三步备考引导轨（Prep Rail）:** 展示「上传简历 → 校对确认 → 选择项目」进度，已完节点显示松烟绿勾选圆点，当前节点配绿色微光环，完成后右侧浮现「去选择项目 →」轻巧入口。
- **正式模拟计时与作答卡（Formal Interview Timer Card）:** 横向双列布局（左「本题剩余」36px 粗体等宽大数字，右「整场剩余」20px 等宽时钟），按「待开始（沉降灰）→ 录音中（松烟浅绿）→ 最后 10 秒（琥珀浅笺 + 琥珀浓墨徽章）」平滑变色，并配独立朱砂红脉冲录音状态条。

## Do's and Don'ts

### Do:
- **Do** 在宣纸暖灰（`#f6f7f4`）画布上用纯白纸卡（`#ffffff`）+ 墨韵细线与结构投影建立主次层次，把素笺沉降灰（`#f1f3ef`）留给卡内辅助区块。
- **Do** 严格执行「一色主导」原则：全站主行动统一用松烟深绿（`#064e43`），三阶段面试分别用松烟绿（自我介绍）、琥珀浓墨（项目深挖）、靛青石（技术问答）清晰区分。
- **Do** 给所有倒计时、评分、题号、计数与时间戳启用等宽数字（`tabular-nums`），确保数据跳动时画面纹丝不动。
- **Do** 保持按钮至少 `40px` 高、输入框至少 `44px` 高，并确保所有交互控件拥有清晰的 `:hover`、`:active` 与 `3px` 松烟绿 `:focus-visible` 反馈。
- **Do** 在关键等待、空状态与流程结束页给出温和、有鼓励感且明确下一步的中文提示，延续“静室考台”的校园成长陪伴气质。
- **Do** 确保所有动效在 `prefers-reduced-motion: reduce` 下自动收敛，无障碍对比度满足文本 ≥ 4.5:1。

### Don't:
- **Don't** 将界面做成冷硬密集的后台表格或高压监考风格（禁止无留白的网格墙、刺眼纯红警示满屏或冷冰冰的数据库编号直出）。
- **Don't** 在纯白纸卡内部再叠放带阴影的纯白子卡，破坏清晰的三层空间落差。
- **Don't** 在主按钮上使用悬停 `background-image` 切换或位移抖动，也不要在会切换警示色的倒计时数字上使用渐变裁剪文字（`-webkit-text-fill-color: transparent`）。
- **Don't** 用淡竹装饰灰（`#9aa59f`）展示正文、错误说明或需要阅读的辅助文案；所有可读次要文字最低使用青苔辅助灰（`#5f6c65`）。
- **Don't** 引入霓虹色、纯黑硬投影或脱离 `tokens.css` 字阶与间距标尺的随意硬编码像素值。
