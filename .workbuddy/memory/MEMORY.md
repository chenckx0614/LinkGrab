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
- **次要按钮必须有可见的底**：`IOS26OutlinedButton` 用 `colorScheme.surfaceVariant`（浅 #ECECEC / 深 #333333）。不要用 `iosGlass()`——它等于 `surface`，和卡片同色，白卡片上就只剩字（3.4.42 修）。

## 动画规范（长期有效，写进 CLAUDE.md）
- 所有动画默认：**弹簧动画（spring）**，且默认不回弹（`Spring.DampingRatioNoBouncy`）。
- 拖动过程必须 1:1 跟手（直接用手势位移驱动），松手后用弹簧接住手指速度（把速度传给 spring，如 `initialVelocity`）。
- 颜色 / 透明度等不挪位置的属性照常淡入淡出（tween / animate*AsState）。

## 玻璃材质（3.4.11 起，单套界面）
- 只有一套柔光玻璃界面，`LocalUnifiedUi` 已删；玻璃统一走源码内置的 SoftGlass（`com.haooz.softglass`，Apache-2.0），胶水层在 `ui/glass/SoftGlassSurface.kt`。**不要重新引入 Kyant shapes/capsule，也不要重新引入 YINU shader（AGPL）**；Kyant backdrop 是例外，只在液态档底栏用（见下条），其他玻璃仍然不许走它。
- 四档材质 `GlassMaterialLevel`（SOFT 柔光 / LIQUID 液态 / FROSTED 清透磨砂 / NONE 无材质），设置键 `material` 0~3；材质档位必须进 `remember` key。
- 每块玻璃的 shader key 必须独占（库按 key 全进程共享 RuntimeShader，共用会串尺寸/圆角），用胶水层键池。
- **Compose 实际版本是 1.11.1**（不是 BOM 名义上的 1.8.2），靠 `app/build.gradle.kts` 的 `constraints {}` 钉住，别删、别为此换 BOM。
- **液态档底栏（3.4.28 起）= 3.1.0 那版原样搬回**：`ui/glass/LiquidGlassBottomBar.kt` 的 `LiquidGlassBottomTabs`，走 Kyant backdrop（已加回 `io.github.kyant0:backdrop:2.0.0`，Apache-2.0，**只给液态档底栏用**；SoftGlass 是它的 fork，但没把 lens / 色散暴露成独立 effect，拿 softGlass 硬凑做不出液体感）。结构 = ① 可见层（玻璃胶囊 + 普通颜色页签）② 捕获层（`alpha(0f)` + `layerBackdrop`，页签染成 accent 色，屏幕上看不见，只透过滑块折射显形）③ 玻璃滑块（采样 `rememberCombinedBackdrop(page, tabs)`，色散 lens + 高光/投影/内阴影 + 速度形变）。**选中项的实色就是捕获层透过折射显形**，别再改成「复写层画选中项」——换页途中会半路换图标，还会和可见层那份重影。
- 宽度仍是每格占屏 0.21（`TAB_WIDTH_FRACTION`，3 格 = 屏宽 63%，居中悬浮）；通栏被用户否过两次，别改回 `fillMaxWidth()`。
- 采样层不重复录：SoftGlass 的 `GlassBackdrop` 与 Kyant `Backdrop` 接口同构，`GlassBackdropAsKyant` 纯转发，两个库共用同一份全屏录制层。
- 短胶囊下必须收敛放大：滑块横向缩放压到四成（`1 + (scaleX - 1) * 0.4`）、`pressedScale` 1.2、折射带 `lens(5.dp, 9.dp)`。原版等比 1.39 + 10/14 是给通栏定的，挪到 63% 短胶囊会从两端甩出一块悬空玻璃，还把贴近滑块底边的文字拉出一条重影。
- 深色：容器 `#0A0A0A` 0.34、选中块 `Black` 0.14、描边 `White` 0.14。**不要再加深**：0.72 会把 blur 采样盖死成一块纯黑塑料板，用户明确要求「要有模糊，不能纯黑」。
- 页签**不要 `clip(ContinuousCapsule)`**：捕获层放大超出本格时会被自己的裁剪啃掉一块。
- **验证前先确认材质档**：默认 `material = 0` 是柔光档，走 nexioui `BottomBar`（窄胶囊），根本不是这个底栏。重装应用后必须先去「我的 → 应用材质效果」切到液态玻璃，否则改了半天看的是另一个组件（3.4.25 为此白折腾一小时）。
- **许可证红线**：hyper_schedule 是 AGPL-3.0，代码一律不搬；可搬的只有 NexioUI / SoftGlass（Apache-2.0）。NexioUI 子集已内置 `com.haooz.nexioui`（3.4.12），主界面底栏默认就是它的 `BottomBar`，随材质档位换样式；底栏样式切换功能已删除，不要再加回来。
- nexioui 控件从 `NexioTheme` + 全局 `NexioMaterial.level` 取值，两者在 `LinkGrabTheme` 里同步。
- 底栏胶囊点按/翻页一律 `settleTo(..., stretch=false)`：pager 经过中间页会二次 settle，若按当前距离开橡皮筋会把胶囊拉成横穿底栏的长条；跟手拉伸只由拖动期 `onDrag(trailPx)` 提供。`CapsuleSelector` 两条弹簧阻尼比固定 1.0（临界阻尼、不回弹），别调回 0.7x。
- 更新日志按天展示：`rawRecentLogs` 记发布版本，`recentLogs` 按 date 分组，同一天只留最新版本并合并改动（见 UpdateLogScreen.kt）。
- 深色模式只换页面底色和文字：按钮/开关/选中胶囊的 primary/onPrimary/primaryContainer 深浅共用一套，`IOS26Switch` 关闭态轨道固定浅灰；用户明确说控件不该反色。
- 莫奈取色：`ui/theme/MonetColor.kt` 读 `WallpaperColors.primaryColor` 抬饱和度/明度做强调色，键 `monet_color`，从 ViewModel 传到 `LinkGrabTheme(monetColor=)`。
- 应用锁定竖屏：Manifest + `MainActivity.requestedOrientation = SCREEN_ORIENTATION_PORTRAIT` 双保险。
- 页面转场对齐课程表参照：push 720ms / pop 480ms，下层页让位 28%；`IOSPageSurface` 遮罩时长同步。Navigation 2.8 自带返回处理器抢先消费预测返回事件，在导航根另注册 `rememberNavigationBack` 读不到手势进度（只出系统返回箭头），别重复尝试。
- **压暗只给被盖住的页**：pop 时离场页不得压暗。判断靠 AppNavigation 自己维护的访问栈（`routeStackState` + `navIsPopState` + `previousRouteState`），**不要**用 `navController.currentBackStack`（目的地回调那一瞬可能还没刷新，push 会被误判成 pop）。
- 下拉统一走 `ui/glass/NexioMenu.kt`（薄封装 nexioui `OverlayDropdownPopup`）；LinkGrab 只在根部提供 `LocalNexioRootDialogStates`，`NexioPopupHost` 必须同时画 root 和 local 两份列表，否则下拉永远不显示。

## 引导页（GuideScreen，3.4.20 起）
- **四页**：欢迎（超大数字「4」代表 4.0 版本）→ 解析（guide_parse.png）→ 历史（guide_history.png）→ 材质（3.4.29 起，末页按钮才对勾）。
- 两段转场照课程表 oobe（`/tmp/hs2/.../activities/oobe`）的机制重做，几何公式来自 NexioUI（Apache-2.0）自己重写，AGPL 的 arcBend 曲面 shader 没搬：
  - 0→1 **从按钮长成整页**：缩放 `按钮宽/屏宽`→1，位移把按钮中心送到屏幕中心，裁切高度从按钮高长到整屏。**裁切形状是重点：前 40% 一直是正圆**（直径 = 页面当前可见高度，圆心在页面顶边中点），40% 之后才横向撑满；圆角从 `直径/2` 收到 `36dp` 停住（**不要收到 0**，收到直角中途会明显「变方」）。内容 40% 时淡入完；源按钮跟页面顶边走、放大 1.45 倍淡出；下层欢迎页缩到 0.9 + 模糊 12dp + 黑幕 0.5（**铺满那一帧撤黑幕**）。
  - 1→2 **整块卡片翻面**：源卡是解析页那张截图卡的 rect。正面 0→-180、背面 -180→-360，90° 换手（Compose 无背面剔除，alpha 必须切）；宽高按 smoothstep 从卡片长到整屏，中心平移到屏幕中心，叠 U 型侧摆 `cardW*0.25*sin(πp)`；透视 `cameraDistance = 屏宽*0.1`。下层解析页同步缩到 0.9 + 模糊 + 黑幕 0.5 当背景。
  - 侧摆比例别给 0.5（课程的卡是 1000×134 的窄条）：我们的卡 922×669，0.5 会甩出屏幕；0.25 刚好。
  - 原卡片要在翻面开始后迅速淡出（0→0.18），否则和飞出去的那张重影。
- 源矩形（按钮 / 截图卡 / 完成按钮）一律**在点击那一刻**读 `LayoutCoordinates.boundsInRoot()`，不要用 onGloballyPositioned 里当场存下来的 Rect——那时图层还带着缩放，会取到缩小后的值。
- 每页必须自己画极光背景（`drawAurora`），否则翻页会透出上一页文字。
- 文字用深靛蓝 `GuideInk #38325E`：背景是浅色弥散渐变，白字读不清。
- 底部按钮是白色圆形玻璃按钮（末页对勾），已去掉进度圆点。
- **收尾进入主界面（3.4.21 起，照课程表 oobe）**：引导页不再是导航栈里的一页，而是**盖在 NavHost 上的浮层**（`guideVisible` 状态 + `guideDecided`），这样它退场时下面已经是活着的主界面。收尾 = 整层缩到 0.8（`FINISH_SHRINK 0.2`）+ 模糊 8dp + 淡出，360ms（缩放走欠阻尼弹簧曲线，淡出走 sinOut，四角跟屏幕圆角对齐）；同时主界面从 1.36 弹回 1（700ms 同一条弹簧曲线）、alpha 0→1（230ms，延迟 60ms，sinOut）。为此删掉了原来的白纱遮罩和底栏 `barEntryFrom` 落位动画。
- 主界面入场要先 `snapTo(1.36/0)` 再显示引导层，顺序反过来会闪一帧主界面；没引导页时两个 Animatable 保持 1，冷启动不会多一次淡入。
- 翻面层落定（p≥1）必须停止裁圆角（`Outline.Rectangle`），否则四角会露出被压在后面的解析页。
- **返回上一页（3.4.22 起）**：`goBack()` 把去程那条动画倒着播（flipP / morphP+morphTy 回到 0），`page` 在动画落定那一刻才改——翻面层自己从整页缩回卡片，落定时背面已换回正面、与解析页那张卡完全重合，切页不跳。系统返回走 `BackHandler(enabled = page > 0 && !finishing)`，第一页交回系统（退出应用）。用 `navigating` 挡住翻页途中的重复触发，否则两条动画会抢同一个 Animatable。回程**不能**复用 `MorphOpenEasing`（四次方缓出，倒放 value=(1-f)^4，一开头就塌掉再慢慢挪），要用 `FastOutSlowInEasing`。
- **回程的两个坑（3.4.23）**：① 形变回程末尾裁切圆缩到按钮大小时，它的填充是浅紫极光、卸载瞬间换成白色按钮 → 会「闪」一下，靠根层 `alpha = p / MORPH_TAIL_FADE`（0.045）在最后几十毫秒淡掉；② 翻面回程若让原卡片跟着 `cardAlpha` 淡入，会和飞回来的那张卡重影（落定前它一直偏一点），必须用 `flipReversing` 期间把原卡钉在 0。
- **流畅度约定（3.4.23）**：进欢迎页 700ms 后把后两页按真实尺寸画一帧（alpha 0.004）做预热，位图/字体/裁切路径/模糊着色器一次建好；被完全盖住的层一律不画（欢迎页在 morphP≥0.999 时、MorphLayer 在 recede≥0.999 时、兜底底色只在 finishAlpha>0 时）。全屏极光渐变 + 12dp 模糊是这套动画里最贵的开销，层数能减就减。
- guide_shown 语义：key 不存在（首次安装）才显示。
- **2→3 页（3.4.30 起）**：历史页 → 材质页走**第二次翻面**，和 1→2 页同一个 `FlipLayer`，源矩形取历史页那张截图卡的 `boundsInRoot()`（点击那一刻读），历史页用 `recede = flip2P` 交给它自己糊。3.4.29 的 `MaterialLayer`/`PanelShape`（面板从下方上浮）已删，不要加回来。
- 材质页 = 四张实拍竖排 + 每张底下小字名字。**截图已经裁到底栏胶囊本身**（696×140），再按 `RoundedCornerShape(percent = 50)` 裁一次，四角残留背景直接被切掉，页面上只剩一条胶囊（3.4.33，用户连否两轮「有底框」：先套白卡不行，1080×200 的横条也不行）。选中态 = `iosBlue` 1.5dp 描边（顺胶囊走）+ 名字变蓝加对勾。
- **裁图坐标**：从 1080×2400 全屏截图的底栏区域，`crop=696:140:194:48`（原 1080×200 的条里胶囊在 x 196–888、y 50–185）。测边界别靠肉眼看白底——胶囊和背景都是白的，用 `format=gray,lut=y='clip((val-238)*13,0,255)'` 把 238–255 拉伸到全范围才看得见轮廓；再统计每行 `v<170` 的像素数定位图标/文字上下沿（图标 72–130、文字 152–184）。
- 四张卡的转正**直接绑定整页翻面进度**（3.4.33）：`MATERIAL_CARD_DELAY=0.42`、`STAGGER=0.11`、`SPAN=0.25`，第四张正好在翻面落定（1.0）那一刻转正。起点必须 ≥0.42——翻面过 0.5 才换手露出这一页，起点比它早的话前两张已经转完了，等于没动画。3.4.30–32 用独立 `contentP` 时钟（1400ms tween）跑在 720ms 翻面里，正常速度看不到，用户连说三次「动画不对」。
- 转正经 `transformOrigin(0f, 0.5f)`（左轴）+ `rotationY = -65°→0`，`cameraDistance = 200f * density`。**宽条别把相机拉太近**：110dp 时 4.97:1 的卡右边会被压成尖梯形。
- **验证动画的正确姿势**：`adb shell settings put global animator_duration_scale 10` 能把课程表这类 Compose 动画一起放慢（参考应用不能改代码，只能这样抓帧）；自己的包则临时把常量放大到 1500/4000ms。整屏 3D 合成时模拟器掉帧严重（1600ms 只落 2 帧），翻面要放到 4000ms 才够看；`screencap` 单次 0.5-1s 一样抓不住。

## 已知教训
- 不要尝试引入 miuix 整体替换 UI（fork 深度耦合课程表项目，已回退）。
- ResultScreen 底栏 backdrop 必须用独立的 contentBackdrop，不能采样整个 NavHost（循环引用会崩溃）。
- 图标处理先看像素数据再看视觉：用户给的"透明图标"可能烙有棋盘格假透明（20px 白灰格、全不透明）；Launcher 图标正确做法=前景完整卡片居中(视口96%)+透明背景，禁止自己拟合渐变/抠 logo 重建（已被用户否掉两次）。
- **自适应图标安全区规则**（3.0.34/3.0.35 踩坑）：系统只显示 108dp 画布中央 72dp，再叠启动器遮罩。前景 logo 必须整体落在圆心半径 66dp（432px 画布上 ≤132px/对角≤264px）内，否则必被裁。前景只放 logo（透明底），渐变放背景层铺满；旧版 mipmap 内容缩进内切圆（对角≤边长，约 70%）。验证要模拟"视口裁切+遮罩"双重裁切，且只验前景像素（背景铺满被裁是正常的）。
- **实时通知（LiveUpdatesService）三条铁律**（3.4.42）：① 下载批次无论成败都必须 `finish()` 收尾，否则 ongoing 通知永远挂在状态栏；② 进度只在百分比变化时下发，服务内再用内容指纹去重——高频重建 = 状态栏频闪；③ 通知上的「取消」必须经 `LiveUpdateCancelBus` 中止下载任务，只关通知的话下一条进度会把它重新拉起来（划掉又冒出）。
- **引导页四张材质素材**（3.4.42）：必须同一页面（首页）、同一窗口截图裁切（x0=192, y0=2185, 696×147），`MATERIAL_CARD_ASPECT = 696f/147f`。裁剪后三簇图标中心应统一为 128/348/567。旧素材里 liquid 是另一批截的（整体右移 5px、胶囊缩一圈），四张放一起就"错位"。
- **模拟器点设置项别写死坐标**：切材质档后页面滚动位置会漂（材质行 y 从 1123 漂到 1318），写死坐标会点到隔壁行（误开过莫奈取色 / 关掉过更新提醒）。每次 `uiautomator dump` 动态读 bounds。
- **ffmpeg-kit 不要再引入**（3.4.8）：作者已归档，`com.arthenica:ffmpeg-kit-*` 的 aar/pom 已从 Maven Central 全部下架（6.0-2、6.0.LTS 均 404），只剩本机 ~/.gradle 缓存 → 新克隆和 CI 必然构建失败。工具箱的转码已改为平台能力：MediaExtractor/MediaMuxer 直搬 AAC 出 M4A，MediaCodec 解码 PCM + 手写 RIFF 出 WAV，BMP 用手写 24 位编码器。MP3/OGG/FLAC 因此无法支持（纯 Java LAME 移植依赖 javax.sound.sampled，Android 没有）。
## 发布约定\n- Gitee 仓库附件配额 1GB：Release 附件只保留最近两个版本，发新包前删旧附件（本地 dist/ 有全量备份）。
- 签名：release 用固定 keystore app/linkgrab-sign.jks（gitignored），密码在 local.properties 的 LINKGRAB_*（gitignored，路径用正斜杠）。**此 keystore 丢失 = 所有用户必须卸载重装，务必备份**（建议复制到云盘/安全位置）。
