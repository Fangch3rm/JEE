# 会话交接文档 · 正式模拟排障与前端 UI 优化（2026-11-28）

> 本交接文档记录本次会话的排障结论、工具配置、前端代码改动、验证状态及后续待办；原有用户与简历模块交接文档仍保留在仓库根目录 `交接文档.md`。

---

## 1. 会话完成事项总览

1. **排查「正式模拟页提示语音转写服务尚未配置」根因**（给出修复方案，未直接改动 Git 忽略的本地密钥文件）。
2. **安装并初始化 `impeccable` 设计技能（v4.11.1）**，建立项目产品档案 `PRODUCT.md` 与构建/实时预览配置。
3. **对 `FormalInterview.vue` 完成双代理独立评审（基线评分 `20/40`）**，并按确认范围依次落地了 `layout` → `colorize` → `harden` → `clarify` → `polish` 五轮优化。
4. **修复全站两处明显交互 Bug**：登录页（及主按钮）hover 白闪与边缘抖动、顶部导航栏深绿选中项 hover 时左侧图标消失。

---

## 2. 排障结论（需接手人按需手动补配）

### 现象
打开正式模拟面试页（`#/formal`）时提示「语音转写服务尚未配置」，但未提示项目提问服务未配置。

### 根因
- `backend/src/main/resources/application.yml` 中 `training.speech.provider` 默认值为 `none`。
- `backend/src/main/java/com/aiinterview/voice/integration/isi/IsiSpeechConfiguration.java` 标注了 `@ConditionalOnProperty(name = "training.speech.provider", havingValue = "isi")`。
- 本机 `backend/config/local/application.yml` 中虽已配置阿里云 ISI 的 AccessKey、AppKey、Region 与 `ffmpeg-path`，但**缺少 `provider: 'isi'`**，导致语音 Bean 未装配，`VoiceService` 回退至 `unconfiguredSpeech()`，接口 `/api/formal-interviews/options` 返回 `asrReady: false`。

### 处理步骤
1. 在本机 `backend/config/local/application.yml` 的 `training.speech` 下补上 `provider: 'isi'` 后重启后端（或通过环境变量设置 `TRAINING_SPEECH_PROVIDER=isi`）。
2. 确认启动后端时：
   - **未使用 `demo` profile**（`application.yml` 仅在 `!demo & !test` 下导入本地配置）；
   - **工作目录为仓库根目录 `JEE-main`**（避免相对路径 `./backend/config/local/application.yml` 未命中）；
   - 本机 `PATH` 中可执行 `ffmpeg`（或将 `ffmpeg-path` 改为绝对路径）。

---

## 3. 新增项目资产与环境配置

### 本机全局安装（不入库）
- Skill：`impeccable` v4.11.1（通过 `npx skills add https://github.com/pbakaus/impeccable.git -g -y` 安装至 `~/.gemini/config/skills/impeccable` 与 `~/.agents/skills/impeccable`）。
- 引擎缓存：`impeccable` 引擎 `0.1.31` 已缓存至 `~/.impeccable/bin/0.1.31`。

### 项目新增文件
| 文件 | 用途 | 是否建议提交 Git |
| --- | --- | --- |
| `PRODUCT.md` | 确认后的「面序」产品定位、用户角色、工作流、约束与证据边界（`Platform: web`，桌面端优先、手机端后续兼容） | 建议提交 |
| `.impeccable/config.json` | 构建默认策略（`"buildPath": "comp"`，仅作用于新建落地页/展示页；应用与文档页保持 `code-first`） | 建议提交 |
| `.impeccable/live/config.json` | 实时预览配置（指向 `frontend/index.html`，已检测无 CSP，`cspChecked: true`） | 建议提交 |
| `.impeccable/critique/2026-11-28T12-22-40Z__frontend-src-modules-formal-formalinterview-vue.md` | 首轮双代理评审基线快照（`20/40`，含全部 5 项优先问题与角色走查，供后续继续推进暂缓项） | 运行时快照，默认留作本地历史即可 |

> 注意：不要在 `.gitignore` 中整目录忽略 `.impeccable/`，以免丢失共享配置。

---

## 4. 代码修改明细

本次共改动 5 个前端文件（未改动后端接口、`formalApi.js` 协议或既有 E2E 断言文本）：

### 4.1 `frontend/src/modules/formal/FormalInterview.vue`
- **布局结构与焦点管理（`layout`）**：
  - 移除标题上方多余的 `<div class="eyebrow">训练</div>`；
  - 将双服务未配置时的 2 条 `ElAlert` + 1 段重复灰字合并为单一 `.formal-readiness` 提示卡（保留精确文本「语音转写服务尚未配置」「项目提问服务尚未配置」，保持 `frontend/tests/browser-platform.mjs` 兼容）；
  - 为「目标岗位」「已确认项目」补全显式 `<label for>` 与 `id`，补齐空岗位提示；常规就绪态收敛「刷新选项」按钮（仅在未就绪、缺数据或报错时展示）；
  - 重构 `.formal-timer` 为横向双列（左侧「本题剩余」/「待开始」，右侧「整场剩余」），为未开录态增加 `.is-placeholder` / `.is-idle`；
  - 补充设置 / 作答 / 结束视图切换及换题时的 `nextTick` 程序化焦点管理；新增 `returnToSettings()` 清空残留 `error` 与 `pending`；移除 L299 不可达死分支菜单项。
- **语义着色与徽章（`colorize`）**：
  - 三阶段标签区分语义色：`自我介绍`（品牌绿）、`项目深挖 / 追问`（暖琥珀）、`技术问答`（青灰）；
  - 计时区按状态区分待开始（中性灰）、录音中（浅品牌绿）与 ≤10 秒紧急态（浅琥珀 + 文字徽章）；
  - 状态提示条按处理中（`is-info`）、可重试恢复（`is-warning`）、丢录异常（`is-danger`）分层；
  - 结束页按 4 种结束原因展示语义徽章（顺利完成 / 计时结束 / 提前结束 / 技术中断）。
- **安全护栏与容错加固（`harden`）**：
  - 接入 `window.beforeunload` 与 Vue Router `onBeforeRouteLeave`（登出/令牌失效时自动放行；处理中阻止离开；录音中或持有 `pending.blob` 时强确认防丢录；其他活跃态温和确认）；
  - 「提前结束」与「标记技术中断」统一接入 `ElMessageBox.confirm` 二次确认（禁止点遮罩误关）；
  - 引入 `isAudioLost`，在丢录态底部 `.formal-actions` 直接渲染「刷新会话状态」与「标记技术中断」按钮，消除无按钮死胡同；
  - `submitRecording()` 增加 `recorder.state !== 'inactive'` 防御，`uploadPending()` 增加 `pending` 空值守卫，`setInterval` 增加 `!busy` 与 `autoRefreshedTurnId` 去重，防止 `AWAITING_AUDIO` 超时断网时高频轮询风暴。
- **加载态拆分与清晰文案（`clarify`）**：
  - 将单一 `busy` 拆分为具名 `busyAction`（`load` / `create` / `start` / `submit` / `upload` / `retry` / `skip` / `refresh` / `end`），首载选项不再误让「检查麦克风并开始」转圈；
  - 提交与重试等待期间保留主按钮位置并显示 `:loading="true"` 及明确耗时说明（如「通常需要 10–30 秒，请勿刷新或关闭页面」）；
  - 将「重试处理」拆分为精准的「重试语音转写」与「重试生成追问」，「重试上传」细化为「重试上传录音」，「跳过追问」细化为「跳过追问，进入下一题」；
  - 剩余 ≤10 秒时除可见徽章「不足 10 秒，到期将自动提交」外，增加一次性 `.visually-hidden` + `aria-live="assertive"` 读屏播报；
  - 结束页补充 4 种结束原因对应的回答留存安抚说明。

### 4.2 `frontend/src/styles/pages.css`
- 统一 `.page-heading`、顶部 `.formal-error`、`.formal-settings` 与 `.formal-turn` 为 `760px` 居中列宽，消除原先 60px 错位；结束页补齐 `gap: var(--s-4)` 并与顶部报错同宽 `560px`。
- 统一 `.formal-turn` 内部左对齐阅读轴线；`.formal-question` 收敛至 `var(--fs-h2)`（20px），`.formal-timer__seconds` 收敛至 `var(--fs-display)`（36px）。
- 顶部 `.is-focus .formal-focus-status` 胶囊由告警琥珀色改为品牌绿。
- 补齐 `.formal-field` `min-width: 0` 防长文本撑破网格、`.formal-timer__label` `flex-wrap: wrap`、`.formal-recording__dot` `flex-shrink: 0`、`.formal-settings a` 下划线及 `<=550px` 窄屏按钮等宽堆叠。

### 4.3 `frontend/src/styles/tokens.css` & `frontend/src/styles/base.css`
- `tokens.css`：新增 `--amber-text-strong: #755400`（在 `--amber-50` 上对比度 6.4:1）以及技术阶段青灰 `--teal-text` / `--teal-50` / `--teal-100`（对比度 8.4:1）。
- `base.css`：全局补充 `caret-color: var(--green)` 与 `::selection`（`--green-100` 底 + `--ink` 字，12.5:1）。

### 4.4 `frontend/src/styles/refine.css`
- **修复正式模拟 10 秒紧急色失效**：移除 `.formal-timer__seconds` 上的渐变裁剪文字（`-webkit-text-fill-color: transparent` 此前会遮蔽 `.is-urgent` 颜色），同步移除 `.formal-status` 的径向渐变背景。
- **修复登录按钮（及主按钮）hover 闪烁**：将 `.el-button--primary` / `.el-button--success` 从 `background: var(--refine-brand-grad)` → `background: var(--green-hover)` 切换（`background-image` 瞬消 + `background-color` 从 `transparent` 过渡导致 120ms 白闪）改为纯色 `background-color`（`--green` → `--green-hover` → `--green-press`）平滑过渡，同时移除 `:hover` 的 `translateY(-1px)` 消除底边 1px 抖动，并排除 `.is-plain` / `.is-disabled`。
- **修复顶部导航选中项 hover 时左侧图标消失**：将悬停变绿规则限定为 `.main-links a:not(.router-link-active):hover .nav-icon`，并明确声明 `.main-links a.router-link-active:hover .nav-icon { color: var(--surface); }`，解决原优先级 `0,3,1` 压过 `0,3,0` 导致图标变深绿融入背景的问题。

---

## 5. 验证情况

### 已通过
- `npm.cmd --prefix frontend run build`（`vue-tsc --noEmit && vite build`）：通过（exit 0，1733 modules，6.77s）。
- `npm.cmd --prefix frontend run test:merge`：5 / 5 全部通过。
- `impeccable detect --json --changed`：本次所有修改区域 **0 命中**（仅报出一处未触碰的既有训练页样式 `refine.css:406` `.question-row:has(.el-checkbox.is-checked)` 左侧 3px 边条警告）。

### 尚未实机验证（需接手人在浏览器环境补测）
- 启动前端开发服（`npm.cmd --prefix frontend run dev`）与后端后，实测：
  1. 登录页按钮 hover 平滑过渡、顶部导航栏深绿选中项 hover 图标可见性；
  2. 正式模拟页在桌面端（1440px）与窄屏（390px）的视觉对齐与状态着色；
  3. 录音中 / 待上传时切换导航与刷新页面的拦截弹窗、提前结束/技术中断确认框、倒计时最后 10 秒预警与自动提交、断网重试与丢录恢复路径；
  4. 按需运行既有浏览器测试：`npm.cmd --prefix frontend run test:states`、`npm.cmd --prefix frontend run test:e2e` 或后端 `PlatformBrowserVerificationTest`。

---

## 6. 后续建议工作

### 短期（可直接推进）
1. **补齐本地语音开关**：在 `backend/config/local/application.yml` 加入 `training.speech.provider: 'isi'` 并重启后端，联调阿里云实时转写与 DeepSeek 项目追问。
2. **复评正式模拟页**：运行 `$impeccable critique frontend/src/modules/formal/FormalInterview.vue`，对比首轮 `20/40` 查看分数与趋势提升。
3. **检查工具状态（可选）**：运行 `$impeccable doctor` 查看项目 Hook 安装提示，按需开启或关闭自动设计检测 Hook。

### 中期（首轮评审已归档的暂缓项）
以下两项 P1 体验升级已刻意暂缓并保留在评审快照中，后续可按需承接：
1. **独立麦克风试音与实时收音音量条（`$impeccable shape`）**：将「测试麦克风」与不可逆的「开始正式模拟」解耦，并在录音中提供实时音频电平反馈，彻底消除“盲录静音”焦虑。
2. **考前规则预期、过程上下文与结束页升级（`$impeccable onboard`）**：设置页补充三阶段流程与规则速览；作答页顶部保留当前「目标岗位 · 已确认项目」上下文与三阶段进度脉络；结束页以本场完成摘要替代突出显示的原始会话编号。
3. **顺手清理既有训练页样式警告（可选）**：将 `frontend/src/styles/refine.css:406` `.question-row:has(.el-checkbox.is-checked)` 的左侧 3px `inset box-shadow` 改为全边框或柔和底色。
