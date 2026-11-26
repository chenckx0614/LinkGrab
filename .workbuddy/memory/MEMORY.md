# LinkGrab 项目长期约定

## 版本与发布
- **每次代码修改之后必须升版本号**，versionCode +1、versionName 按 3.0.x 递增（用户明确要求"每次都得"）。
- 更新日志（UpdateLogScreen.recentLogs）随版本号一起加条目。**写作规范（扒了微信/B站/网易云/Hive 的真实日志总结，用户 2026-10-28 认可此方向）**：① 每条只说一件事，动词开头（"可XX""支持XX""修复XX"），微信式短句；② 只写用户能得到什么，**永不写实现原理**（禁出现 Motion Photo 目录、内置浏览器通道、ttwid 等术语）；③ 去 AI 味 ≠ 加口语表演——"这个修好了""随便选""换了条路"这种刻意腔也是 AI 味，平实直说才对；④ 禁止"全新升级：A、B、C、D"冒号排比和一句话塞多件事的复合长句。ai-text-humanizer skill（AI味去除器）作为辅助检查。
- 交付链路：assembleRelease（release + debug 签名 + R8），出包后双 ABI 覆盖 dist/。
- 推送节奏：本地 commit → 用户确认 → 代理 7897 push GitHub/Gitee；Release 需用户说一声才发。
- 签名路径判空（3.4.7 踩坑，3.4.8 修）：`file(localProps.getProperty(...,""))` 在无 local.properties 的环境（CI/新克隆）会抛 "path may not be null or empty string" 打断配置阶段。必须空串时给必然不存在的占位路径再判 `exists()`。
- CI（release.yml）只在配了 LINKGRAB_KEYSTORE_BASE64 等 Secrets 时才发 Release；未配则 `signing=false`，仅产 artifact（debug 签名），不会污染正式包。

## UI 约定
- 图片展示一律原比例（FillWidth），禁止 FillBounds / 固定 aspectRatio 拉伸。
- 毛玻璃视觉统一：吸顶栏与底栏同配方 blur 18dp + 半透明着色，不用高不透明度实色遮罩盖住模糊。
- 按钮样式：白底胶囊 + iosBlue 蓝字（用户否掉了磨砂色团效果）。
- 卡片列表要有间距（14dp 节奏），引导页与设置页排列方式保持一致（竖排大图）。

## 动画规范（长期有效，写进 CLAUDE.md）
- 所有动画默认：**弹簧动画（spring）**，且默认不回弹（`Spring.DampingRatioNoBouncy`）。
- 拖动过程必须 1:1 跟手（直接用手势位移驱动），松手后用弹簧接住手指速度（把速度传给 spring，如 `initialVelocity`）。
- 颜色 / 透明度等不挪位置的属性照常淡入淡出（tween / animate*AsState）。

## 玻璃材质（3.4.11 起，单套界面）
- 只有一套柔光玻璃界面，`LocalUnifiedUi` 已删；玻璃统一走源码内置的 SoftGlass（`com.haooz.softglass`，Apache-2.0），胶水层在 `ui/glass/SoftGlassSurface.kt`。**不要重新引入 Kyant backdrop/shapes/capsule，也不要重新引入 YINU shader（AGPL）**。
- 四档材质 `GlassMaterialLevel`（SOFT 柔光 / LIQUID 液态 / FROSTED 清透磨砂 / NONE 无材质），设置键 `material` 0~3；材质档位必须进 `remember` key。
- 每块玻璃的 shader key 必须独占（库按 key 全进程共享 RuntimeShader，共用会串尺寸/圆角），用胶水层键池。
- **Compose 实际版本是 1.11.1**（不是 BOM 名义上的 1.8.2），靠 `app/build.gradle.kts` 的 `constraints {}` 钉住，别删、别为此换 BOM。

## 引导页（GuideScreen）
- 四页推进式：欢迎「3」→ 解析（guide_parse.png）→ 历史记录（guide_history.png）→ 底栏样式选择。
- 页间推进：旧页左移半屏渐隐 + 新页右滑入；完成时背景模糊 + 白纱展开 + 样式卡落位衔接真底栏（barEntryFrom Rect）。
- guide_shown 语义：key 不存在（首次安装）才显示。

## 已知教训
- 不要尝试引入 miuix 整体替换 UI（fork 深度耦合课程表项目，已回退）。
- ResultScreen 底栏 backdrop 必须用独立的 contentBackdrop，不能采样整个 NavHost（循环引用会崩溃）。
- 图标处理先看像素数据再看视觉：用户给的"透明图标"可能烙有棋盘格假透明（20px 白灰格、全不透明）；Launcher 图标正确做法=前景完整卡片居中(视口96%)+透明背景，禁止自己拟合渐变/抠 logo 重建（已被用户否掉两次）。
- **自适应图标安全区规则**（3.0.34/3.0.35 踩坑）：系统只显示 108dp 画布中央 72dp，再叠启动器遮罩。前景 logo 必须整体落在圆心半径 66dp（432px 画布上 ≤132px/对角≤264px）内，否则必被裁。前景只放 logo（透明底），渐变放背景层铺满；旧版 mipmap 内容缩进内切圆（对角≤边长，约 70%）。验证要模拟"视口裁切+遮罩"双重裁切，且只验前景像素（背景铺满被裁是正常的）。
- **ffmpeg-kit 不要再引入**（3.4.8）：作者已归档，`com.arthenica:ffmpeg-kit-*` 的 aar/pom 已从 Maven Central 全部下架（6.0-2、6.0.LTS 均 404），只剩本机 ~/.gradle 缓存 → 新克隆和 CI 必然构建失败。工具箱的转码已改为平台能力：MediaExtractor/MediaMuxer 直搬 AAC 出 M4A，MediaCodec 解码 PCM + 手写 RIFF 出 WAV，BMP 用手写 24 位编码器。MP3/OGG/FLAC 因此无法支持（纯 Java LAME 移植依赖 javax.sound.sampled，Android 没有）。
## 发布约定\n- Gitee 仓库附件配额 1GB：Release 附件只保留最近两个版本，发新包前删旧附件（本地 dist/ 有全量备份）。
- 签名：release 用固定 keystore app/linkgrab-sign.jks（gitignored），密码在 local.properties 的 LINKGRAB_*（gitignored，路径用正斜杠）。**此 keystore 丢失 = 所有用户必须卸载重装，务必备份**（建议复制到云盘/安全位置）。
