## 第二百一十七轮：定时退出反馈与分享标题对齐上游 + 同步弹窗加载动效（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（396 个上游真实引用 key，音源导入/使用、搜索、播放、列表、评论、设置全量复核），定位 3 处低风险真实差异并改 3 个源码文件（+50/−10）：① `ui/screens/player/PlayerScreen.kt` 定时退出弹窗取消后对齐 `timeout_exit_tip_cancel`「已取消定时停止播放」（`TimeoutShortcutDialog` 增 `onHint` 回调，复用同页 `hintText` 淡入/位移/礼貌播报/静帧降级轻提示），超 1440 分钟对齐 `timeout_exit_tip_max`「最多只能设置 1440 分钟哦」；② `core/repository/ShareRepository.kt` 系统分享 Chooser 标题对齐 `share_card_title_music`「将「{name}」分享到...」；③ `ui/screens/mylist/MyListsScreen.kt` 同步进度弹窗居中标题 + `heading()`，进度行复用 `LoadingHint` 三点 alpha 呼吸动效（`LocalReduceMotion` 静帧降级、`LiveRegion.Polite` 不变），与第 216 轮更新弹窗统一。主题 token/动效参数/深色模式/响应式/组件结构/播放内核/路由/状态管理/音源协议/`assets/` 全不变，零新增依赖。源码 commit `176e2e4` 已推送 `origin/master`，本地/`git ls-remote`/云端 head_sha 三方一致；`python3 scripts/selfcheck.py` 退出码 0，`git diff --check`/`git diff --staged --check` 退出码 0，暂存区凭证扫描 0 命中；云端「Build APK」Run `51506322019`（head `176e2e4`）全 12 步 `completed/success`，artifact `lingxu-music-apk` 16,329,175 B。假设与待确认：① 定时取消用播放页 `hintText` 替代全局 toast、先关弹窗再提示；② 超上限文案就地回显不关窗；③ 同步弹窗仅统一动效与层级、不改拉取逻辑；④ 沙箱无 GUI，真机三主题/字号/TalkBack/APK 回归待确认；⑤ 回退 `git revert 176e2e4`。完整交付报告见本地 `reports/round217/`（未入库）。

---

## 第二百一十六轮：检查更新弹窗加载动效 + 居中标题 + 防溢出 + 按钮常驻

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（520 key / 112 个上游真实引用 + 三语一致性 + 历史 215 轮报告全文零命中），定位更新弹窗加载态与视觉层级差异：上游 `src/navigation/components/VersionModal.tsx:44-71,124-130,190-192,219-223` 标题居中、日志用 `ScrollView + flexGrow:0` 承载、checking 状态仍有 `version_btn_close`「关闭」；移植版 `ui/screens/setting/SettingScreen.kt:1291-1322` 检查中仅显示静态「正在连接更新源」、无动效与读屏播报、按钮区隐藏造成高度跳变，标题左对齐且长 changelog 无高度上限。改 2 个源码文件（+36/−5）：`LoadingHint.kt` 新增可选 `verticalPadding: Dp = Dimens.EmptyStateVPadding`（其余 5 处调用零变化）；`SettingScreen.kt` 更新弹窗检查中用 `LoadingHint("检查更新中...", verticalPadding = 16.dp)`、标题居中、正文 `heightIn(max = 260.dp) + verticalScroll` 防溢出、「关闭」按钮常驻且对齐 `version_btn_close`，「前往下载」仅结果态显示。不动路由、状态管理、播放器核心、音源协议与依赖。源码 commit `0fc964f`，云端「Build APK」Run `51497216025` `completed/success`（artifact `lingxu-music-apk` 16,329,110 B），报告见 `reports/round216/`，凭证已清理。

---

## 第二百一十五轮：目标列表弹窗官方标题 + 主色层级 + 清除缓存失败反馈

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（520 key / 132 个上游真实引用 + 三语一致性 + 历史 214 轮报告全文 key/文案双零命中），定位两处低风险差异：① `MusicMultiAddModal/Title.tsx:14` 与 `MusicAddModal/Title.tsx:14` 的目标列表弹窗标题「添加/移动已选的 N 首歌曲到...」（多选，`list_multi_add_title_first_*` + `list_multi_add_title_last`）、「移动 <歌名> 到...」（单曲，`list_add_title_first_move` + `list_add_title_last`），数量/歌名用 `c-primary-font` 主色强调并居中；② `MusicList/listAction.ts:125` 清理播放链接缓存失败 toast `list_remove_cache_fail_tip`「清理失败：{msg}」。改 2 个源码文件（`ui/screens/mylist/MyListsScreen.kt`、`ui/components/SongActionMenu.kt`，+37/−6）：标题逐字对齐官方、`MiuixTheme.colorScheme.primary` 强调、居中限 2 行省略；`finishAsync` 新增可选 `failPrefix`（默认不变），清除链接缓存传「清理失败」。主题 token/动效参数/深色模式/响应式/组件结构/播放内核/路由/状态管理/仓库与持久化/音源协议/`assets/` 全不变，零新增依赖。源码 commit `7b864036932569120076f3be5f73977c71d3f0d3`（首轮云端 Run `51489406634` 因 `withStyle` 漏 import 失败）与修复 commit `502afd7d9933b401bf600e19927f63cf209658a5` 均已推送 master，本地/`git ls-remote`/云端 head_sha 三方一致；`scripts/selfcheck.py` 退出码 0（改前/后），云端「Build APK」Run `51489970526`（head `502afd7`）`completed`/`success`（artifact `lingxu-music-apk` 16,328,538 B）。假设与待确认：① 以 `selectMode` 区分单曲/多选，歌名查不到时回退数量文案；② 沙箱无 Android SDK/Gradle 缓存，未做本地编译；③ 真机三主题/150% 字号/TalkBack 富文本/APK 安装回归待确认；④ `AGENTS.md` 与 `app/build.gradle.kts` 的 `applicationId` 记载差异待确认；回退 `git revert 502afd7 7b86403`。完整交付报告见本地 `reports/round215/`（未入库）。

---

## 第二百一十四轮：单曲「调整位置」官方文案 + 跨列表移动失败反馈

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（520 key / 397 个真实引用 + 三语一致性 + 历史 213 轮报告全文零命中），定位两处低风险差异：① `MusicPositionModal.tsx:16-24,55` 的 `change_position_music_title`「将「{name}」的位置调整到」与 `change_position_tip`「请输入新的位置」；② `MusicAddModal.tsx:61-63` / `MusicMultiAddModal.tsx:61` 的 `list_edit_action_tip_move_failed`「移动失败」。改 1 个源码文件（`ui/screens/mylist/MyListsScreen.kt`，+35/−21）：单曲位置弹窗标题/placeholder 逐字对齐官方、副标题去重歌名；`MyListsViewModel.moveMusics` 回传两步写入成败，失败仅 toast「移动失败」并保留多选，成功路径维持原反馈与退出多选。主题 token/动效参数/深色模式/响应式/组件结构/播放内核/路由/状态管理/仓库与持久化/音源协议/`assets/` 全不变，零新增依赖。源码 commit `1139331b05f632a0ea65924e25ea0ce8a830aad5` 已推送 master，本地/远端/云端 head_sha 一致；`scripts/selfcheck.py` 退出码 0（改前/后），云端「Build APK」Run `51479988978` `completed`/`success`（artifact `lingxu-music-apk` 16,327,845 B）。假设与待确认：① 保留「当前第 X 首」副标题与 `1..musics.size` 范围校验；② 失败不自动回滚部分写入；③ 沙箱无 Android SDK/Gradle 缓存，未做本地编译；④ 真机三主题/150% 字号/TalkBack/APK 安装回归待确认；回退 `git revert 1139331`。完整交付报告见本地 `reports/round214/`（未入库）。

---

## 第二百一十三轮：多选批量「调整位置」

对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key、395 个上游真实引用与 UI/动效）：前 212 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias/单列表备份 ID 冲突覆盖确认），按默认策略继续跳过并记录。本轮通过「上游真实引用 key + 三语一致性 + 历史 212 轮报告全文 key/文案双零命中」定位到一处真实、低风险的多选批量操作能力缺失：上游 `src/screens/Home/Views/Mylist/MusicList/MusicPositionModal.tsx:16-24` 的 Title 按 `selectedList.length` 显示 `change_position_music_multi_title`「将已选的 {num} 首歌曲的位置调整到」，`src/screens/Home/Views/Mylist/MusicList/listAction.ts:43-51` 的 `handleUpdateMusicPosition` 在选中列表非空时调用 `updateListMusicPosition(listId, position, selectedList.map(s => s.id))` 并退出多选；移植版此前仅支持长按单曲的「调整位置」（`ui/screens/mylist/MyListsScreen.kt:118-120,771-833`），`core/repository/MyListsRepository.kt:242-250` 只有单曲 `moveMusic`，多选底栏无对应入口。按「小步、低风险、可回滚」默认策略改 2 个源码文件（+69/−10）：新增 `MyListsRepository.moveMusics`（按原相对顺序一次抽出、一次插入、一次落盘）+ ViewModel `moveMusics`，多选底栏在「移动」后追加「调整位置」，复用既有 `GlassDialog`、输入校验与减动效降级，标题逐字对齐官方 `change_position_music_multi_title`，成功后 `exitSelect()` 并 toast「已将 N 首歌曲移到第 X 首」；不改路由/状态管理/播放内核/音源协议/`assets/`，零新增依赖。源码 commit `a45efcba520f78ba61476b2c34a80deea493ab08`，`python3 scripts/selfcheck.py` 退出码 0，本地离线 `./gradlew assembleRelease --offline --no-daemon` `BUILD SUCCESSFUL in 1m 58s`（退出码 0），dex 新文案全部命中；云端「Build APK」Run `51272581717` 云端「Build APK」Run `51272581717`（head `a45efcb`）`completed` / `success`，artifact `lingxu-music-apk` 16,327,114 B，未引入回归。  假设与待确认：① 移植版沿用既有 `GlassDialog` 与「取消/确定」按钮，批量标题逐字对齐官方 `change_position_music_multi_title`；② 输入校验沿用移植版既有 `1..musics.size` 范围约束（比上游 `/^[1-9]\d*/` 更严格）；③ 选中歌曲按原列表相对顺序整体插入，与上游 `updateListMusicPosition` 批量语义一致；④ 不改多选底栏既有按钮顺序与路由/状态管理/播放内核/音源协议；⑤ `AGENTS.md`「本地无 Java」与本地离线构建成功差异按默认策略未改；⑥ 真机浅/深/Monet 三主题、150% 字号档与 TalkBack 播报（沙箱无 GUI）；回退 `git revert a45efcb`。完整交付报告见本地 `reports/round213/`（未入库）。

---

---

## 第二百一十二轮：在线列表「同步到最新」补齐二次确认（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key、153 个上游真实引用与 UI/动效）：前 211 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮通过「上游真实引用 key + 三语一致性 + 历史 211 轮报告全文 key/文案双零命中」定位到一处真实、低风险的破坏性覆盖操作确认缺失：上游 `src/screens/Home/Views/Mylist/MyList/listAction.ts:81-93` 的 `handleSync`（由 `index.tsx:54` / `ListMenu.tsx:95` 触发）在 `syncSourceList` 用远端歌曲覆盖本地列表前先 `confirmDialog` 弹出 `list_sync_confirm_tip`「这将会把「{name}」内的歌曲替换成在线列表的歌曲，你确认要更新吗？」（zh-tw / en-us 三语一致），确认按钮 `list_remove_tip_button`「是的，没错」（三语一致），完成后 toast `list_update_success`「「{name}」更新成功」/ `list_update_error`「「{name}」更新失败」；移植版 `ui/screens/mylist/MyListsScreen.kt:687-706` 点「同步到最新」直接 `showSync=true` + `viewModel.syncList(...)` 覆盖本地，无确认且结果文案为「同步完成（N 首）」/「同步失败：...」。历史报告对 `list_sync_confirm_tip`/`list_update_success`/`list_update_error`/「这将会把」/「你确认要更新吗」均 0 命中。按「小步、低风险、可回滚」默认策略改 1 个源码文件（+53/−13）：新增 `pendingSync: Playlist?` 两阶段确认状态（先关「列表操作」菜单、150ms 后弹窗，与既有 `pendingRemoveIds` 同构，避免双层遮罩闪烁），正文逐字对齐官方文案、确认按钮「是的，没错」、取消沿用全站「取消」，确认后才执行原 `viewModel.syncList` 与进度弹窗，取消/点外部/返回键不触发拉取或覆盖；成功/失败 toast 对齐官方文案，失败具体原因写入 `AppLog` 便于运行日志排查。纯交互确认与文案：主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/规则存储与匹配/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。主动排除：`dialog_cancel`「我不」（调侃口吻与全站风格不符）、`date_format_*`（`BuiltinSdkBridge.kt:332-340` 已实现相对时间）、`setting__other_music_url_clear_btn`/`setting__other_meta_cache`（`SettingScreen.kt`「歌词与链接缓存」等价入口）、`list_sort_modal_by_random`/`by_source`（已有「随机打乱」「音源 升序/降序」）、`version_*`（更新检查链路已实现）、`sync__*`/`metadata_edit_modal_*`/`ChoosePath/*`/`storage_permission_*`（高风险）。会话开始 HEAD `526a520` 与远端一致、工作区干净；克隆首次 502 重试第 2 次成功并清理临时令牌 URL；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check`/`git diff --staged --check` 退出码 0，暂存区凭证扫描 0 命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` `BUILD SUCCESSFUL in 2m 8s`（48 tasks: 29 executed, 19 from cache，`:app:compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex「这将会把「」/「内的歌曲替换成在线列表的歌曲，你确认要更新吗？」/「同步到最新」/「更新成功」/「更新失败」/「是的，没错」均命中 `classes3.dex`，无 `local.properties` 残留。源码 commit `a9d5e7ada6f2c7dab30ad300ea70122ae5112a49`（`feat(list)`）已推送 master（`526a520..a9d5e7a` 快进，第 1 次成功），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证复用 `gh auth git-credential` 托管，克隆临时 URL 已清理为纯 HTTPS、`git config` 无明文令牌、命令中未出现明文。云端「Build APK」Run `51262812845`（head `a9d5e7`）`status=completed` / `conclusion=success`（job build success，耗时 4m31s，artifact `lingxu-music-apk` 16,324,037 B），未引入回归。  假设与待确认：① 上游 `confirmDialog` `bgClose: false` 与移植版 `GlassDialog` 允许点外部/返回键取消的差异（语义同为不覆盖本地、更贴合 Android 习惯）；② 弹窗标题「同步到最新」与入口一致，确认「是的，没错」+ 取消沿用全站「取消」；③ 失败 toast 对齐官方、具体异常写入运行日志；④ 「同步到最新」入口仍在「列表操作」对话框（移植版既有结构，未改菜单）；⑤ `AGENTS.md`「本地无 Java」与本地离线构建成功差异按默认策略未改；⑥ 真机浅/深/Monet 三主题、150% 字号档与 TalkBack 播报（沙箱无 GUI）；回退 `git revert a9d5e7a`。完整交付报告见本地 `reports/round212/`（未入库）。

---

## 第二百一十一轮：「不喜欢这首歌」补齐二次确认

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key、395 个真实引用与 UI/动效）：前 210 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮通过「上游真实引用 key + 三语一致性 + 历史 210 轮报告全文 key/文案双零命中」定位到一处真实、低风险的破坏性操作确认缺失：上游 `src/screens/Home/Views/Mylist/MusicList/listAction.ts:131-145` 与 `src/components/OnlineList/listAction.ts:49-63` 的 `handleDislikeMusic` 在 `addDislikeInfo` 前先 `confirmDialog` 弹出 `lists_dislike_music_singer_tip`「你真的不喜欢「{singer}」的「{name}」吗？」/ `lists_dislike_music_tip`「你真的不喜欢「{name}」吗？」（zh-tw / en-us 三语一致），确认按钮 `confirm_button_text`「是的」（三语一致），确认后 toast `lists_dislike_music_add_tip`「已添加」并在当前播放命中时 `playNext(true)`；移植版 `ui/components/SongActionMenu.kt:352-368` 点「不喜欢这首歌」直接 `dislikeRepository.add(rule)` + `playerRepository.next()`，误触即写入自动跳过规则并切歌。历史报告对 `lists_dislike_music_singer_tip`/`lists_dislike_music_tip`/`lists_dislike_music_add_tip`/`cancel_button_text_2`/「你真的不喜欢」均 0 命中。按「小步、低风险、可回滚」默认策略改 1 个源码文件（+49/−8）：新增 `pendingDislike` 两阶段确认状态（先关菜单、150ms 后弹窗，与既有 `pendingCreateName`/`showTip` 同构，避免双层遮罩闪烁），正文按歌手是否为空逐字对齐官方文案，确认按钮取「是的」、取消沿用全站「取消」，确认后才执行原 `dislikeRepository.add` + `next()` + toast，取消/点外部/返回键不改动规则与播放状态；顺带修复同屏菜单副标题空歌手时「歌名 - 」尾随分隔符。纯交互确认与 UI 细节：主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/规则存储与匹配/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。主动排除：`cancel_button_text_2`「不不不，点错了」（调侃口吻与全站风格不符）、`music_toggle__duplicate_tip`（换源重复确认涉列表重排与队列替换，中风险留后）、`setting__other_dislike_list_saved_tip`（移植版已有反馈）、`comment_show_text`/`comment_hide_text`/`comment_show_image`（`CommentScreen.kt` 已实现）、`setting_other_log_btn_clean`（第 209 轮已对齐）、`play_all`/`list_rename`/`list_export`（等价实现）。会话开始 HEAD `2ab43ad` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check`/`git diff --staged --check` 退出码 0，暂存区凭证扫描 0 命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` `BUILD SUCCESSFUL in 2m 10s`（48 tasks: 29 executed, 19 from cache，`:app:compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex「你真的不喜欢「」/「是的」/「不喜欢这首歌」/「已加入不喜欢列表，之后会自动跳过」均命中 `classes3.dex`，无 `local.properties` 残留。源码 commit `68e73c8e0b7b4784ad4d7536b9bc3209a2846399`（`feat(list)`）已推送 master（`2ab43ad..68e73c8` 快进，第 1 次成功），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证复用 `gh auth git-credential` 托管，克隆临时 URL 已清理为纯 HTTPS、`git config` 无明文令牌、命令中未出现明文。云端「Build APK」Run `51253180958`（head `68e73c8`）`status=completed` / `conclusion=success`（job build 全 12 步 success，artifact `lingxu-music-apk` 16,318,683 B），未引入回归。假设与待确认：① 上游 `confirmDialog` `bgClose: false` 与移植版 `GlassDialog` 允许点外部/返回键取消的差异（语义同为不落盘、更贴合 Android 习惯）；② 确认「是的」+ 取消沿用全站「取消」；③ toast 保留移植版信息更全措辞；④ `AGENTS.md`「本地无 Java」与本地离线构建成功差异按默认策略未改；⑤ 真机浅/深/Monet 三主题、150% 字号档与 TalkBack 播报（沙箱无 GUI）；回退 `git revert 68e73c8`。完整交付报告见本地 `reports/round211/`（未入库）。

---

## 第二百一十轮：多选批量移除补齐二次确认

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key、395 个真实引用与 UI/动效）：前 209 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮定位到一处真实、低风险的破坏性批量操作确认缺失：上游 `src/screens/Home/Views/Mylist/MusicList/listAction.ts:28-39` 的 `handleRemove` 在 `selectedList.length > 0` 时先 `confirmDialog` 弹出 `list_remove_music_multi_tip`「你真的想要移除所选的 {num} 首歌曲吗？」（三语一致），确认按钮 `list_remove_tip_button`「是的，没错」（三语一致）；移植版 `ui/screens/mylist/MyListsScreen.kt:540-546` 多选「移除」直接删除并退出多选，无二次确认。历史报告对 `list_remove_music_multi_tip`/「你真的想要移除所选」/`list_remove_tip_button`/「是的，没错」均 0 命中。改 1 个源码文件（+37/−5）：新增 `pendingRemoveIds` 选中 id 快照与 `GlassDialog` 二次确认，取消/点外部保持多选态与选中集合；确认时经 `openList?.let` 复用既有 `viewModel.removeMusics` + `musics.filterNot` + `exitSelect()`，删除语义与持久化零变化；确认按钮取官方「是的，没错」，取消沿用全站「取消」。纯交互确认与文案：主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/布局/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。主动排除 `setting_play_cache_size_save_tip`（移植版实时生效，语义错误）、`songlist_tag_default`/`songlist_tag_hot`、`list_remove_tip`、`dialog_cancel`、`date_format_*`、`setting_other_cache_*`、`list_sort_modal_by_type`/`list_select_single`/`list_select_range`、`version_btn_*`/`sync__*`/`metadata_edit_modal_*` 等候选。会话开始 HEAD `d623a12` 与远端一致；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check`/`git diff --staged --check` 0，凭证扫描 0 命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 首次因 `listId` 作用域报 `Unresolved reference 'listId'`（退出码 1），改为 `openList?.let` 后 `BUILD SUCCESSFUL in 1m 15s`（0 error），APK 19,748,135 B，dex 新文案命中 `classes3.dex`。源码 commit `0796fb6ccfb4ae7434e9b3913e4d43aa1eb43135`（`feat(list)`）已推送 master（`d623a12..0796fb6` 快进，第 1 次成功），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证复用 `gh auth git-credential` 托管、无明文残留。云端「Build APK」Run `51244401303`（head `0796fb6`）`status=completed` / `conclusion=success`（job build 全 12 步 success，artifact `lingxu-music-apk` 16,316,772 B），未引入回归。假设与待确认：① `selected.isNotEmpty()` 与上游 `selectedList.length > 0` 等价；② 确认「是的，没错」+ 取消「取消」；③ id 快照避免状态漂移；④ `AGENTS.md`「本地无 Java」与本地离线构建成功差异未改；⑤ 真机三主题/150% 字号/TalkBack（沙箱无 GUI）；回退 `git revert 0796fb6`。完整交付报告见本地 `reports/round210/`（未入库）。

---

## 第二百零九轮：运行日志弹窗空态与清空反馈对齐上游

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 208 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮通过「上游真实引用 key + 三语一致性 + 历史 208 轮报告全文 key/文案双零命中」过滤，定位到一处真实、低风险的空态交互与官方 i18n 差异：上游 `src/screens/Home/Views/Setting/settings/Other/Log.tsx:65` 向 `ConfirmAlert` 传 `showConfirm={!!logText}`（`src/components/common/ConfirmAlert.tsx:118-122` 据此隐藏确认按钮），日志为空时不展示「清空」按钮；移植版 `ui/screens/setting/SettingScreen.kt:1682-1692` `showRuntimeLog` 对话框无条件显示 error 色「清空」，空态点击仍弹「已清空运行日志」空反馈。清空成功 toast 上游为 `src/lang/zh-cn.json` `setting_other_log_tip_clean_success`「日志清理完成」（zh-tw「日誌清理完成」/ en-us「Log cleanup complete」三语一致，`Log.tsx:39` 真实引用）。历史报告对 `setting_other_log_tip_clean_success`/「日志清理完成」/`showConfirm`/「已清空运行日志」均 0 命中。改 1 个源码文件（+19/−10）：「清空」`TextActionButton` 与其 `Spacer(8.dp)` 加 `if (runtimeLogText.isNotBlank())` 门控，toast 对齐「日志清理完成」并附出处注释；空态引导文案与「完成」按钮保留移植版风格。纯空态交互与文案：主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。主动排除 `setting_other_log_sync_log`、`setting_other_log_tip_null`、`setting_other_log_btn_hide`、`version_btn_downloading`、`player__getting_url_delay_retry`、`toggle_source_try`、`lyric__load_error`、`player__end`、`setting__other_music_url_label`、`lists__duplicate`、`comment_tab_new`、`copy_name_tip` 等候选。会话开始 HEAD `e320c3d` 与远端一致；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check`/`git diff --staged --check` 0，凭证扫描 0 命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 1m 11s`、最终（`:app:compileReleaseKotlin` 实跑）`BUILD SUCCESSFUL in 1m 8s`（0 error），APK 19,748,135 B，dex `日志清理完成` ×1、旧「已清空运行日志」×0。源码 commit `51cad1c8046bcfe216f11ad173b614ff606b9459`（`fix(setting)`）已推送 master（`e320c3d..51cad1c` 快进，第 1 次成功），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证仅一次性 basic-auth header 传递，remote URL 为纯 HTTPS、无明文残留。云端「Build APK」Run `51234752340`（head `51cad1c`）`status=completed` / `conclusion=success`（job build 全 12 步 success，artifact `lingxu-music-apk` 16,313,775 B），未引入回归。假设与待确认：① `showConfirm={!!logText}` 与 `runtimeLogText.isNotBlank()` 判空等价；② 保留移植版空态指引与「完成」按钮；③ `AGENTS.md`「本地无 Java」与本地离线构建成功差异未改；④ 真机三主题/150% 字号/TalkBack（沙箱无 GUI）；回退 `git revert 51cad1c`。完整交付报告见本地 `reports/round209/`（未入库）。

---

## 第二百零八轮：补齐「添加到已收录歌单」置灰与重复提示（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 207 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮定位到一处真实、低风险的列表交互反馈缺失：上游 `src/components/MusicAddModal/ListItem.tsx:16-24` 通过 `useMusicExistsList` 判定目标歌单是否已含当前歌曲，已存在时按钮 `opacity: 0.4` 置灰并 `toast(t('list_add_tip_exists'))`「列表已经存在这首歌啦，不要再点我啦~😡」（三语一致）且不重复写入；移植版 `ui/components/SongActionMenu.kt:447-468`「添加到我的列表」二级面板虽在 `MyListsRepository.addMusics` 按 id 去重，但 UI 点击已收录歌单仍提示「已添加到「X」」造成空反馈。历史报告对 `list_add_tip_exists`/「列表已经存在这首歌」均 0 命中，确认从未评估。改 1 个源码文件（+28/−7）：歌单行按 `music.id in list.musics` 判重，已收录时 `summary="已包含"`、`MenuRow` 新增默认参数 `dimmed=false` 以 `onSurface.copy(alpha=0.4f)` 弱化（复用 `MotionFastMs` 过渡与 `LocalReduceMotion` 静帧降级），点击走既有 `showTip("列表已经存在这首歌")` 两阶段关闭提示、不重复落盘；按移植版无 emoji 风格仅取官方核心措辞，三语全文保留在源码注释。纯 UI 反馈与弱化态：主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/规则存储与匹配/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。会话开始 HEAD `3757c86` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check`/`git diff --staged --check` 退出码 0，暂存区凭证扫描 0 命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 1m 1s`、最终（`:app:compileReleaseKotlin` 实跑）`BUILD SUCCESSFUL in 1m 10s`（0 error），主工作克隆增量 `BUILD SUCCESSFUL in 11s`。源码 commit `7857339e9c75dfd298f65df08a527d0a06675be7`（`feat(list)`）已推送 master（`3757c86..7857339` 快进），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证仅由 `gh auth` 托管，`git config` 无 `http.extraheader`、无明文残留。云端「Build APK」Run `51228804030`（head `7857339`）`status=completed` / `conclusion=success`（job build 全 12 步 success，artifact `lingxu-music-apk` 16,314,205 B），未引入回归。待确认：真机窄屏/150% 字体档下「已包含」对齐、浅/深/Monet 主题 0.4 alpha 对比度、TalkBack 播报与减弱动效静帧（沙箱无 GUI）；回退 `git revert 7857339`。假设与待确认：① 上游 `useMusicExistsList` 与移植版 `music.id in list.musics` 判重等价；② 仅取官方核心措辞、不引入 emoji；③ `dimmed` 保持可点击对齐上游 toast 语义，与 `enabled=false` 禁用态区分；④ `AGENTS.md`「本地无 Java」与本地离线构建成功差异未改。完整交付报告见本地 `reports/round208/`（未入库）。

---

## 第二百零七轮：补齐「不喜欢列表」规则数量展示（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 206 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮定位到一处真实、低风险的功能缺失：上游 `src/screens/Home/Views/Setting/settings/Other/DislikeList.tsx:32-34` 在「不喜欢的歌曲」规则分区内单独一行实时显示 `setting__other_dislike_list_label`「规则数量：{num}」（zh-tw「規則數量：{num}」/ en-us「Number of rules: {num}」三语一致），`useRuleNum()`（`src/store/dislikeList/hook.ts:6-17`）为三个规范化 Set 之和并监听 `dislike_changed`；移植版 `ui/screens/setting/SettingScreen.kt:1066-1071` 此前仅有摘要行。历史报告对 `setting__other_dislike_list_label`/「规则数量」/「Number of rules」均 0 命中，确认从未评估。改 1 个源码文件（+16/−0）：订阅既有 `viewModel.dislikeRules` StateFlow（`DislikeRepository.rules` 已去重并过滤空行与单独 `@`，与上游三 Set 之和等价）的 `size`，在「不喜欢列表」前新增一行 `Text("规则数量：${dislikeRules.size}")`（`MiuixTheme.textStyles.body2.fontSize`、`onSurfaceVariantSummary`、`padding(start = 16.dp, bottom = 2.dp)`）。纯展示：主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/规则存储与匹配/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。会话开始 HEAD `5c340c1` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check`/`git diff --staged --check` 退出码 0，暂存区凭证扫描 0 命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 48s`、最终 `BUILD SUCCESSFUL in 1m 25s`（48 tasks，8 executed，40 up-to-date，`compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex `规则数量：` 命中 `classes3.dex` ×1，无 `local.properties` 残留。源码 commit `d7ea26576e3d07a14d15652bf2cb88d104f94da8`（`feat(setting)`）已推送 master（`5c340c1..d7ea265` 快进，第 1 次成功），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证仅由 `gh auth setup-git` 托管，`git config` 无 `http.extraheader`、remote URL 为纯 HTTPS、无明文残留。云端「Build APK」Run `51216748197`（head `d7ea265`）`completed`/`success`（job build 全 12 步 success，artifact `lingxu-music-apk` 16,313,360 B），未引入回归。待确认：真机「规则数量：N」在窄屏/150% 字体档下的对齐与浅/深/Monet 主题对比度、TalkBack 播报措辞与编辑保存后的即时刷新（沙箱无 GUI）；回退 `git revert d7ea265`。假设与待确认：① 上游 `useRuleNum` 与移植版 `dislikeRules.size` 等价；② 主动排除 `date_format_*`/`setting_backup_part_*_setting`/`timeout_exit_tip_cancel` 等语义陷阱；③ `AGENTS.md`「本地无 Java」与本地离线构建成功差异未改。完整交付报告见本地 `reports/round207/`（未入库）。

---

## 第二百零六轮：补齐「不喜欢的歌曲」规则 # 转义别名支持（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 205 轮已对齐，功能层面剩余均为高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias），按默认策略继续跳过并记录。本轮定位到一处真实、低风险的功能缺失：上游 `src/config/constant.ts:5-8` 定义 `DISLIKE_NAME='@'` / `DISLIKE_NAME_ALIAS='#'`，`src/utils/dislikeManage.ts:20-45` 与 `src/store/dislikeList/action.ts:12-20` 在解析/匹配「不喜欢的歌曲」规则时把歌曲名/歌手中的 `@` 归一化为 `#`，使 `#` 成为字面 `@` 的转义别名，`src/lang/zh-cn.json` `setting_dislike_list_tips` 第 1 条由 `DislikeEditModal.tsx:92` 真实展示；移植版 `core/repository/DislikeRepository.kt:125-138` `matches()` 缺少该归一化，导致名称含 `@` 的歌曲（如「A@B」）即便按官方写法「A#B」也无法命中自动跳过规则。历史报告对 `DISLIKE_NAME_ALIAS`/`setting_dislike_list_tips` 等 0 命中，确认从未评估。改 2 个源码文件（+14/−5）：`matches()` 补齐 `name/singer` 的 `@`→`#` 归一化与 `.trim()`；设置页 `ui/screens/setting/SettingScreen.kt:1356` 规则提示补「名称含 @ 时用 # 代替」。纯匹配逻辑与展示文案：规则存储格式、公共 API、主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。会话开始 HEAD `9d933d6` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（首轮注释半角 `1)` 触发括号告警，改 `1.` 后通过），`git diff --check`/`git diff --staged --check` 退出码 0，凭证扫描 0 命中；上游 JS 语义与移植版 Kotlin 语义 9 组样例对照全一致。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 40s`、最终 `BUILD SUCCESSFUL in 32s` 且 `:app:compileReleaseKotlin --rerun` `BUILD SUCCESSFUL in 32s`（0 error），APK 19,748,135 B。源码 commit `580ecbf993c5795ba561cdfccb0e5e37407e3edc`（`feat(dislike)`）已推送 master（`9d933d6..580ecbf` 快进），本地/`git ls-remote`/GitHub API 三方 SHA 一致；凭证仅一次性 basic-auth header 传递、无明文残留。云端「Build APK」Run `51205202385`（head `580ecbf`）`completed`/`success`（job build 全 12 步 success，artifact `lingxu-music-apk` 16,313,417 B），未引入回归。待确认：真机含 `@` 歌曲的自动跳过行为与设置页提示换行（沙箱无 GUI）；回退 `git revert 580ecbf`。假设与待确认：① 上游 `#` 转义为规范语义；② `matches` 分支与上游三 Set 匹配在归一化后等价（9 组样例验证）；③ 保持全站「歌手」术语不强行对齐「艺术家」；④ `AGENTS.md`「本地无 Java」与本地离线构建成功差异未改。完整交付报告见本地 `reports/round206/`（未入库）。

---

## 第二百零四轮：更新检查结果标题对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 203 轮已对齐，功能层面无新增低风险可增加项；高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias）按默认策略继续跳过并记录。本轮定位到一处真实差异：设置页 `checkUpdate` 结果标题自译「已是最新版本」（`SettingViewModel.kt:187`，经 `onResult` 首参直达 `SettingScreen.kt:1279` 弹窗标题），上游 `version_title_latest`=「🎉 当前版本已是最新 🎊」（zh-tw「🎉 目前版本已是最新 🎊」/ en-us「🎉 The current version is already the latest 🎊」三语核心措辞一致），由 `src/navigation/components/VersionModal.tsx:93` 在 `versionInfo.isLatest` 时真实引用。移植版 `compareVersion(...) <= 0` 与上游 `versionInfo.isLatest` 等价。按默认策略仅采用官方核心措辞「当前版本已是最新」，不引入上游 emoji，保持移植版更新弹窗标题统一无 emoji 风格。主动跳过 `play_next`/`play_prev`（僵尸 key）、`user_api_btn_import_online_input_tip`（示例 URL placeholder 更好）、`list_sort`（非同一 UI）、`timeout_exit_min`/`tip_max`（语义陷阱）、`date_format_*`（仅空格）等候选。
>
> 改 1 个源码文件（+9/−1）：标题字面量 + 8 行官方出处注释。纯 UI 文案：`onResult` body 与 downloadUrl 判断、`checkUpdate` 逻辑、路由、状态管理、主题 token、动效参数、深色模式、响应式、音源协议全不变；零新增依赖、未升级、未改锁文件。会话开始 HEAD `136b13b` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check` 与 `git diff --staged --check` 退出码 0，凭证扫描无命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 1m 5s`、最终 `BUILD SUCCESSFUL in 1m 15s`（48 tasks，8 executed，40 up-to-date，`compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex 新文案「当前版本已是最新」×1、旧「已是最新版本」×0；无 `local.properties` 残留。源码 commit `53b792972d9d06209309220a2dbd3e7ff9b13218`（`style(setting)`）已推送 master（`136b13b..53b7929` 快进，第 1 次遇 502、第 2 次成功），本地 / `git ls-remote` 三方 SHA 一致；凭证仅以一次性 basic-auth / Bearer 头传递，`git remote -v` 为纯 HTTPS URL，无明文残留。云端「Build APK」Run `50978178889`（head `53b7929`）已由推送自动触发，结果见 Overview。待确认：真机更新弹窗新标题在窄屏 / 150% 字体档下的显示与 TalkBack 播报、检查更新/下载行为不变（沙箱无 GUI）；若需回退 `git revert 53b7929`。假设与待确认：① 上游三语官方措辞为规范用词；② `compareVersion(...) <= 0` 与 `versionInfo.isLatest` 等价；③ 保守取官方核心措辞不引入 emoji；④ 语义陷阱候选与高风险功能差异跳过；⑤ `AGENTS.md`「本地无 Java」与本地离线构建成功差异未改。完整交付报告见本地 `reports/round204/`（未入库）。

---

## 第二百零三轮：播放页定时弹窗状态行对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 202 轮已对齐，功能层面无新增低风险可增加项；高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出等待播完额外状态行与「取消退出」按钮/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias）按默认策略继续跳过并记录。本轮定位到一处真实差异：播放页定时退出弹窗状态行 `ui/screens/player/PlayerScreen.kt:835`（`TimeoutShortcutDialog`）用自译「定时中，剩余 $timeText」/「当前未设置定时」，对应上游 `src/components/TimeoutExitEditModal.tsx:28-45` 的 `Status` 组件，官方文案为 `src/lang/zh-cn.json` `timeout_exit_tip_on`「{time} 后停止播放」（zh-tw「{time} 後停止播放」/ en-us「Stop playing after {time}」三语一致）与 `timeout_exit_tip_off`「设置定时停止播放」（zh-tw「設定定時停止播放」/ en-us「Set timer to stop playing」三语一致）。移植版 `active = remainingSeconds >= 0` 与上游 `exitTimeInfo.time >= 0` 等价，`timeText` 与上游 `formatTime` 同为 h:mm:ss / mm:ss；该两 key 在历史 202 轮报告中仅第 202 轮建议提及 1 次，从未作为对齐项评估。主动跳过 9 个语义陷阱候选与上游 `toast(t('timeout_exit_tip_on', ...))` 反馈（播放页无独立 Toast 组件，新增会引入额外 UI 结构）。改 1 个源码文件（+10/−2）：状态行两处展示文案 + 9 行官方出处注释。纯 UI 文案：Polite liveRegion 读屏、主色高亮、字号、`timeText` 计算、`1..1440` 校验、`supportingText`、确认/取消下发、播放状态机、路由、状态管理、主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/音源协议/QuickJS/`assets/` 全不变；TalkBack 播报与官方术语一致，正向可访问性改善。零新增依赖、未升级、未改锁文件。
>
> 会话开始 HEAD `e2699fdf` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check` 与 `git diff --staged --check` 退出码 0，凭证扫描无命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 1m 20s`、最终 `BUILD SUCCESSFUL in 1m 12s`（48 tasks，8 executed，40 up-to-date，`compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex 新文案「后停止播放」×1、「设置定时停止播放」×1、旧「定时中，剩余」×0、旧「当前未设置定时」×0；无 `local.properties` 残留。源码 commit `7b95408675aeca976c43638357d30c7de3b30483`（`style(player)`）已推送 master（`e2699fd..7b95408` 快进，第 1 次成功），本地 / `git ls-remote` 三方 SHA 一致；凭证仅以一次性 basic-auth / Bearer 头传递，`git remote -v` 为纯 HTTPS URL，无明文残留。云端「Build APK」Run 50969465184（head 7b95408）已由推送自动触发，静态自检步骤 success，release APK 构建与 artifact 上传结果见 Overview。待确认：真机播放页定时弹窗在窄屏 / 150% 字体档下的显示与 TalkBack 播报、倒计时下发行为不变（沙箱无 GUI）；若需回退 `git revert 7b95408`。完整交付报告见本地 `reports/round203/`（未入库）。
>
> 假设与待确认：① 上游三语一致的官方术语是应逐字对齐的规范用词，与第 171–202 轮同构主线同策；② 播放页 `TimeoutShortcutDialog` 状态行与上游 `Status` 组件为同一 UI 元素（`active` 与 `timeText` 语义/格式均等价）；③ 设置页自有 `ArrowPreference` 定时摘要非上游对应入口，保持不动；④ 上游「计时已结束，正在等待退出...」依赖 `PlayerRepository.kt:224` 私有 `pendingTimeoutStop`，暴露需改核心状态机，按默认策略跳过；⑤ 高风险差异继续跳过；⑥ `AGENTS.md`「本地无 Java」与本地离线构建成功的差异按默认策略未改；⑦ 9 个语义陷阱候选主动跳过。

---

## 第二百零二轮：定时弹窗输入框提示与已有定时确认按钮对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 201 轮已对齐，功能层面无新增低风险可增加项；高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出整体功能/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias）按默认策略继续跳过并记录。用全量 `zh-cn.json`（520 key，395 个被上游组件真实引用）与移植版 `.kt` 中文字符串字面量（531 项）做精确 + 模糊（difflib）双向比对并对历史 2.15M 字符报告做 key 与文案双零命中过滤，定位到两处真实差异：① 定时弹窗自定义分钟输入框 label「自定义分钟（1-1440）」对齐 `src/lang/zh-cn.json` `timeout_exit_input_tip`「输入倒计时分钟数」（zh-tw「輸入倒數計時分鐘數」/ en-us「Enter countdown minutes」三语一致，`TimeoutExitEditModal.tsx:75` Input.placeholder 真实引用）；② 已有定时时确认按钮按上游 `TimeoutExitEditModal.tsx:124` `useTimeInfo` active 状态显示 `timeout_exit_btn_update`「更新定时」（三语一致），未开启时保持「开始定时」。移植版两处同构弹窗 `ui/screens/setting/SettingScreen.kt:1450/1464` 与 `ui/screens/player/PlayerScreen.kt:856/868`（`TimeoutShortcutDialog`）同步对齐；主动跳过 9 个语义陷阱候选（`setting_basic_font_size`「重启后生效」与实时字号冲突、`list_remove_tip` 移除列表 vs 删除音源、`setting_version_show_ver_modal` emoji 与外链语义不符、`setting_backup_part_*` 上游已注释且移植版统一「配置」、`date_format_*` 仅空格、`list_error`/`no_item`/`setting_play_cache_size_no_cache`/`setting__other_other_source_clear_btn` 非同一 UI 元素）。与第 171/174/176/178/180–183/190–201 轮同构。

> 改 2 个源码文件（+24/−4）：4 处展示文案 + 每处 5–6 行出处注释。纯 UI 文案与既有布尔状态分支：`1..1440` 校验、`supportingText` 内联错误提示、数字键盘、`onClick` 下发、播放状态机、路由、状态管理、主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/音源协议/QuickJS/`assets/` 全不变；TalkBack 播报与官方术语一致且「已有定时」按钮语义更准确，正向可访问性改善。零新增依赖、未升级、未改锁文件。

> 会话开始 HEAD `6ee69d5` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check` 与 `git diff --staged --check` 退出码 0，凭证扫描无命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` 基线 `BUILD SUCCESSFUL in 56s`、最终 `BUILD SUCCESSFUL in 46s`（48 tasks，8 executed，40 up-to-date，`compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex 新文案「输入倒计时分钟数」×1、「更新定时」×1、旧 label「自定义分钟（1-1440）」×0；无 `local.properties` 残留。源码 commit `8d915286e0940f0570bae0f0a0ac2e4269d04799`（`style(setting)`）已推送 master（`6ee69d5..8d91528` 快进，第 1 次成功），本地 / `git ls-remote` 三方 SHA 一致；凭证仅一次性 basic-auth header 传递，无明文残留。云端「Build APK」Run `50960445113`（head `8d91528`）`completed`/`success`，基线 Run `50955251074` 亦 success，未引入回归。待确认：真机两个定时弹窗在窄屏 / 150% 字体档下的显示与 TalkBack 播报、开关与下发行为不变（沙箱无 GUI）；若需回退 `git revert 8d91528`。完整交付报告见本地 `reports/round202/`（未入库）。

---

## 第二百零一轮：定时退出开关标题逐字对齐上游官方 i18n

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4（复核音源导入/使用、搜索、播放、列表、评论、设置全量 520 key 与 UI/动效）：前 200 轮已对齐，功能层面无新增低风险可增加项；高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清空已播放列表/音源 SDK 打分排序/定时退出整体功能/本地歌曲标签编辑/系统文件选择器/总是保留状态栏高度/`sourceNameType` 默认值 real vs alias）按默认策略继续跳过并记录。本轮用全量 `zh-cn.json`（520 key）与移植版 `.kt` 字符串字面量（2109 项）做精确 + 模糊（difflib）比对，对候选逐条检索历史报告做 key 与文案双重命中过滤，并核对上游组件真实引用（仅上游 UI 真实引用的文案构成未对齐）。定位到一处真实差异：设置页定时退出的「播完当前歌曲再停」开关标题，上游 `src/lang/zh-cn.json` `timeout_exit_label_isPlayed`=「等待歌曲播放完毕再停止播放」（zh-tw「等待歌曲播放完畢再停止播放」/ en-us「Wait for the song to finish playing and then stop playing」三语一致），由 `src/components/TimeoutExitEditModal.tsx:93` 的 `CheckBox` label 真实引用（state=`player.timeoutExitPlayed` / `updateSetting`，与移植版 `timeoutExitPlayed` / `viewModel.setTimeoutExitPlayed(it)` 同一偏好键、语义完全匹配）；移植版 `ui/screens/setting/SettingScreen.kt:608` 的 `SwitchPreference title` 用自译短名「播完当前歌曲再停」。该 key 与官方文案历史命中 0 次（旧短名仅在 CHANGELOG 第67轮作为背景描述出现 1 次，非文案对齐记录），确认从未作为对齐项评估。同时主动跳过若干语义陷阱候选：`setting_basic_theme`（上游 SubTitle 分区标题 vs 移植版主色选择 ArrowPreference，非同一 UI 元素）、`setting_basic_show_back_btn`（移植版"二级页返回上一页" vs 上游"返回桌面"）、`setting_basic_auto_hide_play_bar`（移植版滚动隐藏 vs 上游键盘弹出隐藏）、以及 `version_title_checking`（上游含 emoji 风格「⏳ 检查更新中 ⏳」，与移植版更新弹窗其余自译标题风格不一致，机械对齐反而不协调）。与第 171/174/176/178/180/181/182/183/190/192/193/194/195/196/197/198/199/200 轮同构。

> 改 1 个源码文件（+8/−1）：title 逐字对齐 + 7 行出处注释。纯字符串字面量：`summary`/`checked`/`onCheckedChange`/下发/持久化/主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/音源协议/QuickJS/`assets/` 全不变；读屏播报的设置标题与官方术语一致，正向可访问性改善。零新增依赖、未升级、未改锁文件。

> 会话开始 HEAD `4504d76` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check` 与 `git diff --staged --check` 退出码 0，凭证扫描无命中（仅 AGENTS.md 历史 `$TOKEN` 文档占位，未触及）。本地环境实有 Java 20 + `/opt/android-sdk` + Gradle 缓存，`ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` `BUILD SUCCESSFUL in 2m 34s`（48 tasks，29 executed，19 from cache，`compileReleaseKotlin` 实跑，0 error，仅既有 deprecation 警告），APK 19,748,135 B，dex 中新文案命中 `classes3.dex` ×1、旧 title 字面量残留 0；无 `local.properties` 残留。源码 commit `ef459a5e367260c9f580e6e979f45168ac6af895`（`style(setting)`）已推送 master（`4504d76..ef459a5` 快进，第 1 次即成功），本地 / `git ls-remote` 三方 SHA 一致 `ef459a5e367260c9f580e6e979f45168ac6af895`；凭证仅以一次性 basic-auth header 传递，克隆写入 `.git/config` 的临时 URL 已清理，无明文残留。云端「Build APK」构建由推送自动触发（结果见 Overview）。待确认：真机设置页该长标题在窄屏/大字号下的显示与 TalkBack 播报、开关行为不变（沙箱无 GUI）；若需回退 `git revert ef459a5`。完整交付报告见本地 `reports/round201/`（未入库）。

---

## 第一百九十八轮：动态背景开关标题逐字对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，延续 i18n 逐字对齐低风险主线，用全量 `zh-cn.json`（520 key）与移植版 `.kt` 字符串字面量精确 + 模糊（difflib）比对并经历史报告双重命中过滤、核对上游组件真实引用，定位到一处从未评估的真实差异：主题设置页动态背景开关标题，移植版 `ui/screens/setting/SettingScreen.kt:331` 用自译短名「播放页动态背景」，上游 `src/lang/zh-cn.json` `setting_basic_theme_dynamic_bg`=「使用动态背景」（zh-tw「使用動態背景」/ en「Use dynamic backgrounds」三语一致），由 `settings/Theme/IsDynamicBg.tsx:20` 的 CheckBoxItem label 真实引用（state=`theme.dynamicBg` / setter=`setIsDynamicBg`，与移植版 `dynamicBg` / `viewModel.setDynamicBg(it)` 语义完全匹配）。key 与文案历史命中 0 次，确认从未评估。同时主动跳过三个语义陷阱候选：`setting_basic_show_back_btn`（移植版"二级页返回上一页" vs 上游"返回桌面"）、`setting_basic_auto_hide_play_bar`（移植版"滚动列表时隐藏" vs 上游"弹出键盘时隐藏"）、`setting_basic_theme`（上游 SubTitle 分区标题 vs 移植版主色选择 ArrowPreference），避免机械对齐造成读屏误导。按既定原则（同第 171/174/176/178/180/181/182/183/190/192/193/194/195/196/197 轮）改 1 个源码文件（+7/−1）：标题逐字对齐 + 6 行出处注释。纯字符串字面量：`summary`/`checked`/`onCheckedChange`/下发/持久化/主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/音源协议/QuickJS/`assets/` 全不变；读屏播报的设置标题与官方术语一致。零新增依赖、未升级、未改锁文件。会话开始 HEAD `122037d` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --check` 与 `git diff --staged --check` 退出码 0、凭证扫描无命中。本地 `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease --offline --no-daemon` `BUILD SUCCESSFUL in 1m 54s`（48 tasks，29 executed，19 from cache，`compileReleaseKotlin` 实跑，0 error，仅既有 deprecation 警告），APK 19 MB，dex 新文案命中 classes3.dex ×1、旧 title 字面量残留 0。源码 commit `8ebb816eb2ac471e75c9fc70d59ffd39c62e9598`（`style(setting)`）已推送 master（`122037d..8ebb816`，第 1 次即成功），本地/API/ls-remote 三方 SHA 一致。云端「Build APK」Run `50922240643`（head `8ebb816`）`status=completed`/`conclusion=success`（job build 全 steps success），基线 Run `50741298926` 亦 success，未引入回归。凭证仅一次性 basic-auth header 传递、未写入 remote URL/源码/报告/提交。待确认：真机标题显示与 TalkBack 播报、窄屏/大字号换行（沙箱无 GUI）；回退 `git revert 8ebb816`。完整报告见本地 `reports/round198/`（未入库）。

---

## 第一百九十七轮：通知栏封面开关标题逐字对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，延续 i18n 逐字对齐低风险主线，用全量 `zh-cn.json`（520 key，真实 UI 引用 369 key）与移植版 `.kt` 字符串字面量（633 项）精确 + 模糊比对并经历史报告双重命中过滤，定位到一处从未评估的真实差异：设置页「播放设置」区通知栏封面开关标题，移植版 `ui/screens/setting/SettingScreen.kt:523` 用口语简写「通知栏显示封面」，上游 `src/lang/zh-cn.json:363` `setting_play_show_notification_image`=「在通知栏显示歌曲专辑封面图片」（zh-tw「在通知欄顯示歌曲專輯封面圖片」/ en「Show album cover in notification bar」三语一致），由 `settings/Player/IsShowNotificationImage.tsx:20` 的 CheckBoxItem label 真实使用。key 与文案历史命中 0 次，确认从未评估。按既定原则（同第 171/174/176/178/180/181/182/183/186/190/192/193/194/195/196 轮）改 1 个源码文件（+7/−1）：标题逐字对齐 + 6 行出处注释。纯字符串字面量：`summary`/`checked`/`onCheckedChange`/下发/持久化/主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/音源协议/QuickJS/`assets/` 全不变；读屏播报的设置标题与官方术语一致。零新增依赖、未升级、未改锁文件。会话开始 HEAD `a10fdbb` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --cached --check` 与凭证扫描通过、无敏感词命中。本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 45s`（48 tasks，9 executed，39 up-to-date，`compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex 新文案命中 classes3.dex ×1。源码 commit 3e247013610280935c36204e8a641a87244a2765（`style(setting)`）已推送 master（`a10fdbb..3e24701` 快进），本地/`git ls-remote`/GitHub API 三方 SHA 一致。云端「Build APK」Run 50740602721（head `3e24701`）`status=completed`/`conclusion=success`（job build 全 12 步 success），基线 Run `50733053041` 亦 success，未引入回归。凭证仅一次性 basic-auth header 传递、未写入 remote URL/源码/报告/提交。待确认：真机标题显示与 TalkBack 播报、窄屏/大字号换行（沙箱无 GUI）；回退 `git revert 3e24701`。完整报告见本地 `reports/round197/`（未入库）。

---

## 第一百九十六轮：播放设置两处标题逐字对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，落实第 186 轮明确记录的待确认项「设置页『音量』与弹窗术语是否需统一」（同区『播放倍速』已于第 194 轮对齐为『播放速率』）。定位到设置页「播放设置」区两处标题未逐字对齐官方 i18n：①「保存播放进度」→「记住播放进度」（上游 `zh-cn.json:360` `setting_play_save_play_time`，`:367` `setting_player_save_play_time` 同值；zh-tw「記住播放進度」/ en「Remember playback progress」三语一致）；②「音量」→「音量大小」（上游 `zh-cn.json:197` `play_detail_setting_volume`，zh-tw 同 / en「Volume」；播放页 SettingPopup 已按此术语对齐）。历史报告对两 key/术语作为文案对齐项命中 0 次，确认从未评估。按「忠实移植、逐字对齐上游」既定原则（同第 171/174/176/178/180/181/182/183/186/190/192/193/194/195 轮）改 1 个源码文件（+13/−2）：两处标题逐字对齐 + 各 5–6 行出处注释。纯字符串字面量：`checked`/`summary`/`onCheckedChange`/`onValueChange` 回调 / 数值 xx% / `valueRange` / `setVolumeAndApply` 下发 / 落盘 / 主题 token / 字号 / 颜色 / 间距 / 圆角 / 阴影 / 字体 / 按钮反馈 / 动效参数 / `LocalReduceMotion` / 深色模式 / 响应式 / 组件结构 / 布局 / ViewModel / 播放状态机 / 路由 / 状态管理 / 持久化 / 音源协议 / QuickJS / `assets/` 全不变；读屏播报的设置标题与官方术语一致。零新增依赖、未升级、未改锁文件。会话开始 HEAD `035975d` 与远端一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后），`git diff --staged` 与凭证扫描通过、无敏感词命中。本地编译按 `AGENTS.md` 约束未执行（本会话无 Java/SDK 37，一律云端）；源码 commit `2a17b3fe655bd8be9706bc73cd8c9749c5dad607`（`style(setting)`）已推送 master（`035975d..2a17b3f`），本地/`git ls-remote`/GitHub API 三方 SHA 一致。云端「Build APK」Run `50732509730`（head `2a17b3f`）`status=completed` / `conclusion=success`（job build 全 12 步 success），基线 Run `50726944919` 亦 success，未引入回归。凭证仅以一次性 basic-auth header 传递、未写入 remote URL/源码/报告/提交。待确认：真机两处标题显示与 TalkBack 播报、窄屏/大字号换行（沙箱无 GUI）；若需回退 `git revert 2a17b3f`。完整报告见本地 `reports/round196/`（未入库）。

---

## 第一百九十五轮：打开歌单输入框引导文案逐字对齐上游官方 i18n

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，延续 i18n 逐字对齐低风险主线，用全量 `zh-cn.json`（459 项）与移植版 `.kt` 字符串字面量（600 项）做精确 + 模糊（difflib）比对，定位到打开歌单弹窗输入框引导文案未逐字对齐：上游 `src/lang/zh-cn.json:398` `songlist_open_input_placeholder`=「输入歌单链接或歌单 ID」（zh-tw「輸入歌單連結或歌單 ID」/ en-us「Enter a playlist link/ID」三语一致），由 `OpenList/Modal.tsx:38` 的 `Input placeholder` 真实使用；移植版 `ui/screens/songlist/SongListScreen.kt:292` 用「歌单链接或歌单 ID」漏「输入」二字。历史报告对上游原文与该 key 命中 0 次，确认从未评估。按既定原则（同第 171/174/176/178/180/181/182/183/190/192/193/194 轮）改 1 个源码文件（+9/−1）：文案逐字对齐 + 8 行出处注释。纯字符串字面量：`value`/`onValueChange`（含 500 字截断）/`singleLine`/`Modifier`、弹窗结构、按钮、导航、主题 token、字号/颜色/间距/圆角/阴影、动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放内核/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；读屏播报的输入框提示随之与官方术语一致。零新增依赖、未升级、未改锁文件。会话开始 HEAD `4f21e1d` 与 `origin/master` 一致、工作区干净；`selfcheck` 退出码 0（改前/后）、`git diff --check` 与精确令牌扫描通过、括号平衡 160=160/83=83。本地 `assembleRelease --offline` 基线 `BUILD SUCCESSFUL in 1m 4s`、改动后 `BUILD SUCCESSFUL in 1m`（48 tasks，8 executed，40 up-to-date，`compileReleaseKotlin` 实跑，0 error），APK 19,748,135 B，dex 新文案命中 classes3.dex ×1、旧串独立 0 命中。源码 commit `9ce2bd4c3e1bda22fdf5f0d16984e43552458fc4`（`style(songlist)`）已推送 master（`4f21e1d..9ce2bd4`），本地/GitHub API/ls-remote 三方 SHA 一致。云端「Build APK」Run `50726276656`（head `9ce2bd4`）`status=completed`/`conclusion=success`（job build success），基线 Run `50720094400` 亦 success。凭证仅一次性 helper 传递、推送后即删、无全局残留，未写入 remote URL/源码/报告/提交。待确认：真机输入框引导文案显示与 TalkBack 播报、500 字截断与空值不响应行为不变（沙箱无 GUI）；回退 `git revert 9ce2bd4`。完整报告见本地 `reports/`（未入库）。

---

## 第一百九十四轮：设置页三处文案逐字对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，延续 i18n 逐字对齐低风险主线，定位到设置页三处未对齐官方 i18n 文案：① 基本分区播放倍速滑杆「播放倍速」→「播放速率」（`play_detail_setting_playback_rate`，zh-tw/en-us 三语一致，且与播放页 `PlayerScreen.kt:1672` 已对齐用词统一）；② 其他分区「清除缓存」→「清理缓存」（`setting_other_cache_clear_btn`，对应 `Other/ResourceCache.tsx`）；③ 分享方式 system 分支摘要「系统分享」→「使用系统分享」（`setting_basic_share_type_system`，对应 `settings/Basic/ShareType.tsx`，clipboard 分支已一致）。三处经模糊扫描 + 历史报告检索确认从未作为文案对齐项评估。按「忠实移植、逐字对齐上游」既定原则（同第 171/174/176/178/180/181/182/183/190/192/193 轮）改 1 个源码文件（+17/−3）：三处文案逐字对齐 + 各 4-6 行出处注释。纯字符串字面量：`checked`/`summary`/`onCheckedChange`/`onValueChange` 回调、数值 xx%、`valueRange`、`diskCacheSizeBytes`/`clearDiskCache` 调用、toast 文案、`cycleShareType` 逻辑、主题 token、字号、颜色、间距、圆角、阴影、字体、按钮反馈、动效参数、`LocalReduceMotion`、深色模式、响应式、组件结构、布局、ViewModel、播放状态机、路由、状态管理、持久化、音源协议、QuickJS、`assets/` 全不变；读屏播报的设置标题与官方术语一致。零新增依赖、未升级、未改锁文件。会话开始 HEAD `dbad60a` 与远端一致、工作区干净；`selfcheck` 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过、无敏感词命中。本地 `assembleRelease --offline` 基线 `BUILD SUCCESSFUL in 1m 45s`、改动后 `BUILD SUCCESSFUL in 41s`（48 tasks，`compileReleaseKotlin` 实跑，0 error），APK 19MB。源码 commit `f5d6cbd30d984d995d4f1ebdd2adf7c8bcfea519`（`style(setting)`）待推送 master。凭证仅以一次性 helper 传递、未写入 remote URL/源码/报告/提交。待确认：真机三处标题/摘要显示与 TalkBack 播报、「清理缓存」用词取舍、窄屏/大字号换行（沙箱无 GUI）。完整报告见本地 `reports/`（未入库）。

---

## 第一百九十轮：桌面歌词颜色分区标题逐字对齐上游官方「歌词主题色」（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，落实 round189「后续优化建议 2」明确记录的待办：设置页「桌面歌词」颜色分区标题用自译短名「歌词颜色」，非上游官方术语。上游 `src/lang/zh-cn.json:330` `setting_lyric_desktop_theme`=「歌词主题色」（zh-tw「歌詞主題色」/ en「Lyric Theme Color」三语一致），由 `LyricDesktop/Theme.tsx:46` `SubTitle title={t(...)}` 真实使用；历史文档对该 key/术语零命中，确认从未评估。按「忠实移植、逐字对齐上游」既定原则（同第 178/180/189 轮）改 1 个源码文件（+7/−1）：标题逐字对齐 + 6 行出处注释。审慎保留移植版扩展设计（上游单组色板被拆为「歌词主题色/未播放歌词颜色/阴影颜色」三组，本轮仅对齐首组标题）。纯文案：`SectionTitle` 结构 / 色板选项 / 偏好键 id / `setDesktopLyricPlayedColor` 回调 / 取值域 / 持久化 / 动效参数 / `LocalReduceMotion` / 主题 token / 字号 / 颜色 / 间距 / 圆角 / 阴影 / 字体 / 按压缩放 / 深色模式 / 响应式 / 布局 / ViewModel / 播放状态机 / 路由 / 状态管理 / 音源协议 / QuickJS / `assets/` 全不变；读屏标题播报随之与官方术语一致。零新增依赖、未升级、未改锁文件。会话开始 HEAD `46d7545` 与远端一致、工作区干净；`selfcheck` 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过、括号平衡 797=797/336=336。本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 42s`（48 tasks，29 executed，0 error），dex「歌词主题色」命中 ×1。源码 commit `6a697db30d984d995d4f1ebdd2adf7c8bcfea519`（`style(setting)`）已推送 master（`46d7545..6a697db`），本地/API/ls-remote 三方 SHA 一致。云端「Build APK」Run `50693110036`（head `6a697db`）`conclusion=success`（job build 全 12 步 success），基线 run `50686887245` 亦 success。凭证经一次性 helper 传递、曾落盘 `/root/.git-credentials`，交付前已清理并复查无明文残留。待确认：真机标题显示与 TalkBack 播报、三组颜色标题并列语义、窄屏/大字号换行（沙箱无 GUI）。完整报告见本地 `reports/round190/`（未入库）。

---

## 第一百八十四轮：歌词翻译/罗马音开关标题逐字对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到两处文案未逐字对齐官方 i18n：歌词设置分区「显示翻译歌词」/「显示罗马音」对应上游 `src/lang/zh-cn.json` `setting_play_show_translation`=「显示歌词翻译（如果可用）」（zh-tw「顯示歌詞翻譯（如果可用）」/ en-us「Show translated lyrics if available」三语一致）与 `setting_play_show_roma`=「显示歌词罗马音（如果可用）」（zh-tw「顯示歌詞羅馬音（如果可用）」/ en-us「Show romanized lyrics if available」三语一致），分别对应 `settings/Player/IsShowLyricTranslation.tsx` / `IsShowLyricRoma.tsx` 的 CheckBoxItem label（state `isShowLyricTranslation` / `isShowLyricRoma`），与移植版 `showLyricTranslation` / `showLyricRoma` 逐字对应；原简写词序颠倒且丢了「歌词」主体与「（如果可用）」限定（音源未必提供 tlyric/rlyric，该限定对用户有实际意义）。核实近义 key `setting_play_lyric_transition` 对应播放页动画开关、非本开关，排除误用。本轮按「忠实移植、逐字对齐上游」既定原则（同第 171/174/176/178/180/181/182/183 轮）改 1 个源码文件（+16/−2）：两处标题逐字对齐 + 各 6 行出处注释。纯文案：设置项结构/回调/偏好键 id/summary/主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；TalkBack 播报的开关标题即官方术语。零新增依赖、未升级、未改锁文件。会话开始 HEAD `27c7bcb` 与远端一致、工作区干净；`selfcheck` 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过、括号平衡 333=333/794=794。源码 commit `59d02b74b1f2c147ac8a43b1016e341072ccbd4e`（`style(setting)`）已推送 master（`27c7bcb..59d02b7`），本地/API 远端 SHA 一致 `59d02b74b1f2c147ac8a43b1016e341072ccbd4e`。云端「Build APK」Run `50545596030`（head `59d02b7`）`status=completed` / `conclusion=success`（job build 全 12 步 success）。凭证未落盘、未写入 remote URL、未入提交。待确认：真机标题显示与 TalkBack 播报、长标题窄屏/大字号换行（沙箱无 GUI）。完整报告见本地 `reports/round184/`（未入库）。

---

## 第一百八十二轮：音源导入按钮逐字对齐上游「本地导入」（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到用户点名的"音源导入"范围内一处文案未逐字对齐官方 i18n：上游 `src/lang/zh-cn.json` `user_api_btn_import_local`=「本地导入」（zh-tw「從本機匯入」/ en-us「From Local」三语一致），`ImportBtn.tsx` 的 `action='local'` → `scriptImportExport.import()` 文件选择器导入；移植版 `ui/screens/source/SourceScreen.kt:184` 同行为按钮（`filePicker.launch`）此前用自译「文件导入」。本轮按「忠实移植、逐字对齐上游」既定原则（同第 114 轮「网络导入→在线导入」）改 1 个源码文件（+5/−1）：「文件导入」→「本地导入」+ 4 行出处注释。审慎保留移植版特有的「剪贴板导入」、示例 URL 占位（第 114 轮评估过）、弹窗标题与「音源脚本编写说明：」（更明确，历史按本地化取舍保留）。纯文案：按钮结构/`filePicker` 行为/导入链路/主题 token/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；TalkBack 播报的按钮文字即官方术语。零新增依赖、未升级、未改锁文件。会话开始 HEAD `06b8e6c` 与远端一致、工作区干净；`selfcheck` 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过，临时 `local.properties` 用后即删。本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 43s`（48 tasks，9 executed，39 up-to-date，0 error），dex「本地导入」命中 classes3.dex ×1、旧串「文件导入」全 dex ×0。源码 commit `00831e414866f0671baa6ef38833520c1e098896`（`style(source)`）已推送 master（`06b8e6c..00831e4`），本地/API/ls-remote 三方 SHA 一致。云端「Build APK」Run `50430809703`（head `00831e4`）`status=completed` / `conclusion=success`（job build 全 12 步 success）。凭证未落盘、未写入 remote URL、未入提交。待确认：真机导入按钮显示与 TalkBack 播报、三按钮窄屏/大字号横滑观感（沙箱无 GUI）。完整报告见本地 `reports/round182/`（未入库）。

---

## 第一百八十一轮：桌面歌词设置组标题逐字对齐上游官方 i18n（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到桌面歌词设置组 5 个标题未逐字对齐官方 i18n（zh-cn/zh-tw/en-us 三语一致）：`setting_lyric_desktop_single_line`=「使用单行歌词」、`maxlineNum`=「最大行数」、`view_width`=「窗口百分比宽度」、`toggle_anima`=「显示歌词切换动画」、`text_opacity`=「歌词字体透明度」，而移植版 `ui/screens/setting/SettingScreen.kt` 此前用「单行显示/显示行数/歌词宽度/切换动画/文字不透明度」自译短名。本轮按「忠实移植、逐字对齐上游」既定原则改 1 个源码文件（+10/−5，含 6 行出处注释）：5 处标题逐字对齐 + 集中出处注释。审慎保留「桌面歌词字号」（避与主歌词「歌词字体大小」同名混淆）、「锁定歌词位置」（设置页/播放页跨页一致）、分区标题（避混淆），机械对齐会引入歧义故不改。纯文案：id/回调/落盘/取值域/summary/主题/字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全不变；零新增依赖、未升级、未改锁文件。会话开始 HEAD `6b817f0` 与远端一致、工作区干净；`selfcheck` 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过，临时 `local.properties` 用后即删。本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 51s`（48 tasks，29 executed，0 error），dex 5 处新文案各命中、保留的 2 处旧文案各命中。源码 commit `0402f8a09c5d8a622ac1177a77902c418119894e`（`style(setting)`）已推送 master（`6b817f0..0402f8a`），本地/API/ls-remote 三方 SHA 一致。云端「Build APK」Run `50423989133`（head `0402f8a`）`status=completed` / `conclusion=success`（job build 全 12 步 success）。凭证未落盘、未写入 remote URL、未入提交。待确认：真机标题显示与 TalkBack 播报、长标题窄屏/大字号换行（沙箱无 GUI）。完整报告见本地 `reports/round181/`（未入库）。

---

## 第一百八十轮：桌面歌词对齐档位文案逐字对齐上游官方术语（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到设置页桌面歌词对齐档位文案未逐字对齐官方 i18n（`src/lang/zh-cn.json` 等三语一致）：水平 `setting_lyric_desktop_text_x_left/center/right`=「居左/居中/居右」、垂直 `setting_lyric_desktop_text_y_top/center/bottom`=「居顶/居中/居底」，而移植版 `ui/screens/setting/SettingScreen.kt` 此前用「左/居中/右」「顶部/居中/底部」自译（第 177/178 轮已列为待处理/建议项）。本轮按「忠实移植、逐字对齐上游」既定原则（同第 124/135/167/171/174/175/177/178 轮）改 1 个源码文件（+7/−2，含出处注释）：水平档位→「居左/居中/居右」、垂直档位→「居顶/居中/居底」。纯文案：id（`left/center/right`、`top/center/bottom`）、选中判断、回调、落盘、主题 token、字号/颜色/间距/圆角/阴影、字体、按钮反馈、动效参数/`LocalReduceMotion`、深色模式、响应式、组件结构、布局、ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/` 全部不变；FilterChip 自带读屏「已选中」语义，label 即播报内容，同步改善术语一致性。零新增依赖、未升级、未改锁文件。会话开始 HEAD `ad07a1d` 与 `origin/master` 一致、工作区干净；`python3 scripts/selfcheck.py` 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过，临时 `local.properties` 用后即删。本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 34s`（48 tasks，9 executed，39 up-to-date，0 error），dex 中「居左/居右/居中/居顶/居底」新文案全部命中，确认编入产物。源码 commit `5a4df7eba20e0f5b1a8beb310790d2bda3091349`（`style(setting)`）已推送 master（`ad07a1d..5a4df7e`），本地/API/ls-remote 三方 SHA 一致 `5a4df7eba20e0f5b1a8beb310790d2bda3091349`（首次推送遇代理瞬时 502，HTTP 连通性探测 200 后重试一次成功，未伪造）。云端「Build APK」Run `50415662108`（head `5a4df7e`，job `155552889837`）`status=completed` / `conclusion=success`（job build 全 12 步 success：静态自检 + release APK 构建 + artifact 上传全绿）。凭证未落盘、未写入 remote URL、未入提交。待确认：真机桌面歌词档位显示与 TalkBack 播报（沙箱无 GUI）；分区标题「桌面歌词对齐/垂直位置」是否也需逐字对齐上游更长表述（本轮按小步原则保留）。完整报告见本地 `reports/round180/`（未入库）。

---

## 第一百七十九轮：评论热门/最新 Tab 切换增加 alpha 淡入转场（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，上游 `screens/Comment/index.tsx` 用 `PagerView` 切「热门/最新」Tab 有淡变/位移转场，移植版此前用 `FilterChip` 硬切无过渡。本轮按「小步、低风险、可回滚」改 1 个源码文件（+21/−5）：`ui/screens/comment/CommentScreen.kt` 以 `currentTab` 为 key，`remember`+`LaunchedEffect` 触发内容区 `alpha 0→1` 淡入（`animateFloatAsState`+`tween(MotionBaseMs=240)`，`graphicsLayer` 只动合成层不触发布局）；遵循 `LocalReduceMotion` 静帧降级；同 Tab 内刷新不重放。不改评论数据/分页/scrollState/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/`；不改字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/深色模式/响应式/组件结构/布局；零新增依赖、未升级、未改锁文件。会话开始 HEAD `4d3ed13`，远端已推进第178轮 `96892ac`，stash+rebase+pop 无冲突；`selfcheck` 退出码 0、`git diff --check` 与令牌扫描通过；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 2m 3s`（48 tasks，29 executed，19 from cache，0 error），dex `commentTabFade` ×1。源码 commit `ae37c89fad052a54cb02f49627a990199eb5fa5e` 已推送 master（`96892ac..ae37c89`），本地/API/ls-remote 三方 SHA 一致。云端「Build APK」Run `50407913349`（head `ae37c89`）`status=completed`/`conclusion=success`（job build 全 12 步 success）。凭证未落盘。待确认：真机 Tab 切换淡入观感、减弱动效静帧与 TalkBack（沙箱无 GUI）；上游左右位移刻意跳过（叠加下拉手势风险高）。完整报告见本地 `reports/round179/`。

---

## 第一百七十八轮：歌词设置文案逐字对齐上游官方术语（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到播放歌词设置文案未逐字对齐官方 i18n（`src/lang/zh-cn.json` 等三语一致）：`play_detail_setting_lrc_font_size`=「歌词字体大小」、`play_detail_setting_lrc_align`=「歌词对齐方式」及 `_left/_center/_right`=「居左/居中/居右」、`play_detail_setting_show_lyric_progress_setting`=「允许通过拖拽歌词调整播放进度」。移植版播放弹窗（`PlayerScreen.kt` 的 `PlayerMoreSettings`）与设置页（`SettingScreen.kt`）此前用自译短名，第 177 轮已列为待处理项。本轮改 2 个源码文件（+26/−17，含出处注释；用户可见字符串 9 处）同步逐字对齐，并更新 Slider 读屏 contentDescription。纯文案+注释，不改任何偏好键/取值域/落盘逻辑/ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/`；不改字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局；零新增依赖、未升级、未改锁文件。会话开始 HEAD `fd8d4cc` 与远端一致、工作区干净；`selfcheck` 退出码 0（改前/后/清理后）、`git diff --check` 与凭证扫描通过；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 41s`（48 tasks，29 executed，0 error），dex 新文案各命中 1 次、旧文案 0 次。源码 commit `b33e32112024353355e4cccb6df37bba3b93d2f9` 已推送 master（`fd8d4cc..b33e321`），本地/远端 SHA 一致；云端「Build APK」Run `50398677904`（head `b33e321`）`status=completed` / `conclusion=success`。凭证未落盘。待确认：真机两处入口文案显示与 TalkBack 播报（沙箱无 GUI）。完整报告见本地 `reports/round178/`。

---

## 第一百七十七轮：首页榜单长按收藏（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到 `screens/Home/Views/Leaderboard/BoardsList/ListMenu.tsx` 对排行榜长按提供「播放/收藏」菜单，而移植版首页 `ui/screens/home/HomeScreen.kt` 的榜单行此前只有单击进详情。本轮按「小步、低风险、可回滚」原则，仅给现有 `GlassSurface` 增加 `onLongClick`/`onLongClickLabel`/`role`：调用既有 `MyListsRepository.collectBoard`，按 `board__${source}__${bangId}` UI 幂等提示，复用榜单详情页同款 `GlassDialog` 反馈。只补「收藏」不补「播放」——播放保留详情内「播放全部」，避免把上游 `getListDetailAll` 全量拉链逻辑搬入首页（核心逻辑不动）。不改主题 token、字号/间距/圆角/阴影、行高与列表布局、动效参数、深色模式、响应式、路由、状态管理、播放内核、QuickJS/音源协议/`assets/`；零新增依赖、未升级、未改锁文件。
> 验证：selfcheck 退出码 0（改前/后）、`git diff --check` 与凭证扫描通过；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 54s`（48 tasks，29 executed，19 from cache，0 error），APK dex 命中新增文案。源码 commit `a4299876e30a3254cc5ce0c48e49f7f60850f2ae` 已推送 master；本地/远端 SHA 一致 `a4299876e30a3254cc5ce0c48e49f7f60850f2ae`。云端「Build APK」Run `50388628296`（head `a429987`）`status=completed` / `conclusion=success`（job build success）。凭证未落盘。待确认：真机长按收藏、重复提示、TalkBack「长按，收藏榜单」播报（沙箱无 GUI）。完整报告见本地 `reports/round177/`。

---

## 第一百七十六轮：本地歌曲评论空态文案对齐上游 comment_not support（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到 `src/lang/zh-cn.json:21` `comment_not support` 三语为「该歌曲不支持获取评论」/「該歌曲不支援獲取評論」/「Unable to get comments for this song.」，`screens/Comment/index.tsx:168` 对 `source=='local'` 的歌曲即渲染该文案；移植版 `ui/screens/comment/CommentScreen.kt:222` 本地歌曲空态此前写「本地歌曲暂不支持评论」，语义相近但非官方术语。本轮按「忠实移植、逐字对齐上游」原则（同第 124/135/167/171/174/175 轮）改 1 个源码文件（+6/−1）：文案→「该歌曲不支持获取评论」+5 行出处注释。纯文案，不改图标/`EmptyHint`/空态动效/`liveRegion`/判断条件（source==LOCAL）/ViewModel/播放状态机/路由/状态管理/偏好键/Glass 采样边界；零新增依赖、未改锁文件。`selfcheck` 退出码 0（改前/后），`git diff --check` 通过，精确令牌格式扫描无命中；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 28s`（48 tasks，29 executed，0 error），dex 中新文案 ×1、旧串 ×0。源码 commit `089adc1bb06a58846b8f2fd4fb5903d03c36e552`、文档 commit `e73a5a564cc8ae80badef11571bfb33a4b1719c2` 已推送 master，三方 SHA 一致 `e73a5a564cc8ae80badef11571bfb33a4b1719c2`。云端「Build APK」源码 Run `50199960680`（head `089adc1`）、文档 Run `50200007195`（head `e73a5a5`）均 `conclusion=success`（job build 全步骤 success）。凭证未落盘。待确认：真机本地歌曲评论页空态文案与 TalkBack 播报（沙箱无 GUI）。完整报告见本地 `reports/round176/`。

---

## 第一百七十五轮：歌曲菜单「歌曲详情」逐字对齐上游「歌曲详情页」（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到 `src/lang/zh-cn.json:162` `music_source_detail` 三语为「歌曲详情页」/「歌曲詳情頁」/「Song Detail」，`OnlineList/ListMenu.tsx:64` 与 `Mylist/ListMenu.tsx` 的 `musicSourceDetail` 项即用该术语打开平台歌曲详情页；移植版 `ui/components/SongActionMenu.kt:239` 同一功能（`getMusicDetailPageUrl`，行为一致）的菜单 label/toast 写「歌曲详情」/「已打开歌曲详情」，少一「页」字。本轮按「忠实移植、逐字对齐上游」原则（同第 124/135/167/171/174 轮）改 1 个源码文件（+5/−2）：label「歌曲详情」→「歌曲详情页」、toast「已打开歌曲详情」→「已打开歌曲详情页」，补 3 行出处注释。不改图标/回调/相邻项/动效/主题/布局/ViewModel/播放状态机/路由/状态管理/偏好键/Glass 采样边界；零新增依赖、未改锁文件。`selfcheck` 退出码 0（改前/后），`git diff --check` 通过，精确令牌格式扫描无命中；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 43s`（48 tasks，29 executed，0 error），dex 中新文案各命中、无独立旧串残留。源码 commit 25c2b08ba7eb8d4d54864123ea07b52ed50ad9f1 已推送 master（`9f64938..25c2b08`），本地/GitHub API 远端 SHA 一致。云端「Build APK」源码 Run `50189974877`（head `25c2b08`）、文档 Run `50190120469`（head `9f20610`）均 `conclusion=success`（全步骤 success）。凭证未落盘。待确认：真机菜单/toast 与 TalkBack 播报（沙箱无 GUI）。完整报告见本地 `reports/round175/`。

---

## 第一百七十四轮：歌曲菜单「下一首播放」逐字对齐上游「稍后播放」（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到 `src/lang/zh-cn.json:199` `play_later` 三语为「稍后播放」/「稍後播放」/「Play Later」、`onPlayLater` 把歌曲插到当前播放之后，而移植版 `ui/components/SongActionMenu.kt:214` 同一功能（`playNext`，行为一致）的菜单/toast 写「下一首播放」。本轮按「忠实移植、逐字对齐上游」原则（同第 124/135/167/171 轮）改 1 个源码文件（+4/−4）：label「下一首播放」→「稍后播放」、toast「已添加到下一首播放」→「已添加到稍后播放」，同步两处注释 + 补 3 行出处注释。不改图标/回调/相邻项/动效/主题/布局、不改 ViewModel/播放状态机/QuickJS/音源协议/路由/状态管理/偏好键/Glass 采样边界；零新增依赖、未改锁文件。`selfcheck` 退出码 0（改前/后）、`git diff --check` 通过、令牌扫描无命中；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 41s`（48 tasks，11 executed，0 error），dex 中新文案各 1 次、旧串 0 次。源码 commit `716040b7d051168833e20f1305827e67d7e92634`、文档 commit `1d6dddd6ce6b80692ee2bad41355b94dc9c6e92f` 已推送 master（`4c811bb..1d6dddd`），三方 SHA 一致 `1d6dddd6ce6b80692ee2bad41355b94dc9c6e92f`；云端「Build APK」Run `50181621569`（head `1d6dddd`）`conclusion=success`（job build 全 12 步 success）。凭证未落盘。待确认：真机菜单/toast 与 TalkBack（沙箱无 GUI）。完整报告见本地 `reports/round174/`。

## 第一百七十三轮：评论列表到底补 list_end 收尾提示（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到 `src/screens/Comment/components/List.tsx:73` 在 `status==='end'` 时渲染 `list_end`「到底啦~」，而移植版 `ui/screens/comment/CommentScreen.kt` 评论区末页只有空白、无收尾反馈。本轮改 1 个源码文件（+10/−0）：新增 `ListEndHint` import，在 `!hasMore && !loading && err==null && comments.isNotEmpty()` 时补 `item { ListEndHint() }`，与 LoadMoreButton/RetryHint 互斥。复用第 168 轮公共组件（footnote1 次要色、居中、`liveRegion=Polite`、Miuix 语义色），纯静态不启动动画。不改分页/状态管理/播放内核/QuickJS/音源协议/路由/偏好键/Glass 采样边界；零新增依赖、未改锁文件。`selfcheck` 退出码 0（改前/后）、`git diff --check` 通过、令牌扫描无命中；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 40s`（48 tasks，29 executed，0 error）。源码 commit `7042817e4c16ff072a0ce258b143c60c256fcf5c` 已推送 master（`3390439..7042817`），三方 SHA 一致。云端「Build APK」Run `50169711648`（head `7042817e4c`）`conclusion=success`（全 12 步 success）。凭证一次性 URL 传递、未落盘。待确认：真机末页收尾观感与 TalkBack 播报（沙箱无 GUI）。完整报告见本地 `reports/round173/`。

---

## 第一百七十二轮：音源初始化失败提示带音源名称（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4，定位到 `src/core/init/userApi/index.ts:184` 的 `user_api__init_failed_alert` 三语均为「自定义源「{name}」初始化失败：」+换行+错误信息，而移植版 `SourceViewModel.kt:123` 失败提示固定缺 name。本轮改 1 个源码文件（+10/−1）：失败时按 `apiId` 从内存 `userApis` 取名称拼两行文案缺失则回退原泛化。不改 UI 组件/动效/深色/响应式/核心逻辑；零新增依赖。`selfcheck` 退出码 0、`git diff --check` 通过、凭证扫描无命中；本地 `assembleRelease --offline` BUILD SUCCESSFUL in 2m 5s。源码 commit `d2fe960878e22bea973d00bac3f5ae72c9f58630` 已推送 master（`d90b618..d2fe960`）。待确认：真机两行排版与 TalkBack 播报。完整报告见本地 `reports/round172/`。

---

## 第一百七十一轮：音质角标文案逐字对齐上游官方术语 SQ/HQ（本次）

> 与上游 `lyswhut/lx-music-mobile` v1.9.4 逐字比对，定位到上游 `components/OnlineList/ListItem.tsx:20-26` 的 `useQualityTag` 直接以 i18n 文案作音质角标，且 `src/lang/zh-cn.json`/`zh-tw.json`/`en-us.json` 三语完全一致为「24bit / SQ / HQ」——`SQ`（Super Quality，无损）/`HQ`（High Quality，高品质）是上游跨语言官方术语。移植版 `ui/components/QualityBadge.kt` 自第 26 轮起用中文意译「24bit / 无损 / 高品质」，语义可读但与上游中文版不逐字一致。本轮改 1 个源码文件（+15/−3）：`LOSSLESS`「无损」→`SQ`、`HIGH`「高品质」→`HQ`，`24bit` 保持，补出处/设计取向注释。纯文案对齐，档位判定 `qualityTierOf`、三档颜色、字号 9sp、淡底/圆角 `CornerXS`、换源刷新 key、读屏「音质：$label」结构一律不变。不改字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效参数/`LocalReduceMotion`/深色模式/响应式/组件结构/布局，不改 ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/`；零新增依赖、未升级、未改锁文件。本地快照原为第 167 轮，执行中远端已推进至第 170 轮 `bc5e8db`，首次推送被拒后 fetch + rebase（无冲突）+ 修正轮次编号 + amend，最终源码 commit `a3de170a38c594b60d23be6fad3f8e6752769a54` 推送 master（`bc5e8db..a3de170`），三方 SHA 一致。`scripts/selfcheck.py` 退出码 0（改前/后/rebase 后），`git diff --check` 通过；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 42s`（48 tasks，9 executed，19MB APK，无 `error:`）。云端「Build APK」Run `49938624864`（head `a3de170`）`status=completed`/`conclusion=success`，job `build` 全步骤 success（静态自检 + assembleRelease + artifact 上传全绿）。凭证未落盘。待确认：SQ/HQ 忠实度与中文可读性取舍、真机角标与 TalkBack 播报（沙箱无 GUI），若偏好可读性可一行回退。完整交付报告见本地 `reports/round171/`（未入库）。

---

## 第一百七十轮：缓存大小单位对齐上游 IEC 标准（KiB/MiB/GiB/TiB）（本次）

> 与上游 `lyswhut/lx-music-mobile` v1.9.4 逐条比对，定位到上游 `16b33c9`（fix: use IEC units for binary sizes #1108，v1.9.2）把字节大小单位标签由 `KB/MB/GB` 改为 IEC 的 `KiB/MiB/GiB`（含 `TiB` 五档）；移植版 `SettingScreen.kt:formatSize` 沿用 1024 进制却标 `KB/MB/GB`，标签与口径不符。本轮改 1 个源码文件（+12/−4）：仅把显示标签改为 `KiB/MiB/GiB` 并补 `TiB` 档 + 出处注释；数值口径（1024）、一位小数精度与所有调用点不变，纯文案对齐。不改字号/颜色/间距/圆角/阴影/字体/按钮反馈/动效/`LocalReduceMotion`/深色模式/响应式/组件结构/布局，不改 ViewModel/播放状态机/路由/状态管理/持久化/音源协议/QuickJS/`assets/`；零新增依赖、未升级、未改锁文件。
> 验证：selfcheck 退出码 0（改前/后）、`git diff --check` 通过、逻辑用例 8/8、本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 52s`（48 tasks，10 executed，无 `error:`）、APK 19MB dex 命中 `KiB/MiB/GiB/TiB`。源码 commit `7a36104a483b3cabc2ef465fa45b3f0ec49caef8`。首次云端 Run `49929344856` 因 `org.jetbrains.kotlin.plugin.compose:2.4.21` 瞬时仓库解析失败（与改动无关）conclusion=failure，retry 后 conclusion=success（head `7a36104`，job build 全绿），如实记录。凭证未落盘。待确认：真机缓存提示单位显示与排版（沙箱无 GUI）。

---

## 第一百六十九轮：换源候选补版本字符防误配（对齐上游 v1.9.0 findMusic）（本次）

> 与上游 `lyswhut/lx-music-mobile` v1.9.4 逐条比对近期功能提交，定位到上游 v1.9.0（`de0e69b`）新增 `versionChars.ts`（91 条版本词）并在 `findMusic` 用 `filterStr` 归一化 + 版本词一致性校验换源，避免误配 Live/伴奏/翻唱版本；移植版换源候选此前仅严格相等、无版本概念。本轮改 1 个源码文件（+55/−2）：companion 忠实收录 91 条版本词 + 归一化/版本校验纯函数，换源筛选改为「歌手严格相等不变」且「严格曲名相等（原路径保留）或（归一化相等 + 版本词集合一致）」的纯增量分支。严格相等命中路径 100% 保留，老用户零突变；删除该分支即完整回滚。

- **功能差异**：以 v1.9.4 为基准，音源导入/使用、搜索全链路与全量设置键/菜单/弹窗在前 168 轮已对齐；本轮补齐上游 v1.9.0 的版本字符防误配。未移植包含匹配+时长/专辑判定+9 轮打分排序（核心逻辑重构，记录待确认）；歌手维持严格相等防误配。
- **UI / 动效 / 深色 / 响应式 / a11y**：数据层纯计算改动，不触碰任何颜色/字号/间距/圆角/阴影/字体/按压缩放/动效时长/`LocalReduceMotion`/主题 token/布局/组件结构；深浅色与响应式不受影响；无逐帧开销、不触 backdrop 采样边界。
- **边界**：不改 ViewModel/播放状态机/路由/状态管理/持久化/移植适配逻辑/音源协议/QuickJS/`assets/`；零新增依赖、未升级、未改锁文件。
- **验证**：selfcheck 退出码 0（括号平衡 201=201 / 85=85），词表 91=91 一致，9/9 逻辑用例通过；`assembleRelease` `BUILD SUCCESSFUL in 1m 41s`，APK dex 命中全部新增版本词字符串，确认最终源码编入产物；精确凭证扫描无命中。源码 commit `5ffb8aa5ac6d93a52e8a1ce1fda9d58eb76064ae`；云端「Build APK」Run `49917690823`（head `7e046bad`）`conclusion=success`（全步骤 success）。
- **待确认**：真机手动换源候选不含 Live/伴奏/翻唱异版本、跨源带空格/标点的同名歌曲能出现（沙箱无 GUI）。

---

## 第一百六十八轮：歌单/榜单详情补 list_end 收尾提示并收口公共组件（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4 与移植版，定位到一处真实的列表收尾反馈差异：上游所有用 `OnlineList` 的分页列表（搜索音乐/歌单、歌单详情、榜单详情）在 `status==='end'`（`maxPage<=page`）时由统一 `Footer` 渲染 `list_end`「到底啦~」（`zh-cn.json:68`、`OnlineList/List.tsx:204-247`）。移植版此前仅搜索页两个列表内联了 `ListEndHint`，歌单详情 `SongListDetailScreen.kt`、榜单详情 `BoardDetailScreen.kt` 加载到末页时列表尾部空白，用户无法区分「已到末页」与「加载中断」。本轮改 4 个源码文件（+58/−23）：新增公共组件 `ui/components/ListEndHint.kt`，两个详情页在 `hasMore=false` 且有内容、非加载中、无错误时补收尾提示，搜索页删私有副本改用公共组件（视觉/读屏零变化）。

- **UI / 组件**：新增 `ListEndHint.kt`（footnote1 居中静态文案 + 16dp 留白 + `liveRegion` 礼貌播报 + Miuix 语义色，纯静态不启动画），一处定义三页复用，避免内联副本文案/样式漂移；不改字号/颜色/间距/圆角/阴影/字体/布局/深色模式/响应式/组件结构。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路，含「到底啦~」收尾），前 167 轮已对齐，本轮补齐歌单详情/榜单详情的 `list_end`。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值等）按默认策略跳过并记录。
- **动效 / 可访问性 / 性能**：未触碰任何 tween/spring/时长/`LocalReduceMotion`（收尾提示本就是纯静态）；`liveRegion=Polite` 让读屏被动获知已到末页；`.semantics{}` 为组合期标记、无逐帧开销；不触 backdrop 采样边界。
- **边界**：不改分页逻辑/加载状态/播放/路由/状态管理/持久化/音源协议/QuickJS/`assets/`；零新增依赖、未升级、未改锁文件。搜索页两处调用点视觉与读屏语义零变化。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；`git diff --check` 通过；精确令牌格式扫描无命中（宽泛扫描命中的是注释里「语义色 token」字样，非凭证）；本地 `--offline` `assembleRelease` `BUILD SUCCESSFUL in 1m 44s`（48 tasks，29 executed，19 from cache），警告均历史遗留、本轮 4 文件无新增，`error:` 计数 0；未生成 `local.properties`。源码 commit `539b60b136b8502ecfc984f9d588e8469043fd69`。
- **提交与推送**：源码 commit `539b60b136b8502ecfc984f9d588e8469043fd69` 与文档 commit `d0dee17c08353fa25ab1bf18f28f850188a1992c` 已推送 master（`6e9173b..d0dee17`），本地/GitHub API 远端 SHA 一致 `d0dee17c08353fa25ab1bf18f28f850188a1992c`；云端「Build APK」Run `49905517980`（head `d0dee17`）`status=completed` / `conclusion=success`（一次代理瞬时空响应重试得结论，未伪造）。凭证未落盘，详见 `reports/round168/06_commit_push.md`。
- **待确认**：真机歌单详情/榜单详情翻到末页显示「到底啦~」、读屏礼貌播报且不重复、三处观感一致（沙箱无 GUI）。

---

## 第一百六十七轮：我的列表批量栏全选按钮文案对齐上游「反选」（本次）

> 对比上游 `lyswhut/lx-music-mobile` v1.9.4 与移植版，定位到一处真实、可逐字对齐上游的文案差异：上游 `MultipleModeBar.tsx:127` 多选底栏全选按钮以 `isSelectAll` 切换 `list_select_all`「全选」/ `list_select_unall`「反选」（英文 Select none，语义=取消当前全选），移植版 `MyListsScreen.kt:505` 在「已全选」态写作「取消全选」，点击行为两处逐字等价。本轮改 1 个源码文件（+7/−1，1 行文案 + 7 行出处注释）：「取消全选」→「反选」。

- **UI / 文案**：纯文案对齐上游用词，与第 124 轮「音乐→歌曲」、第 135 轮「热搜→热门搜索」同构；不改字号/颜色/间距/圆角/阴影/字体/按钮反馈/深色模式/响应式/组件结构/布局。
- **动效 / 可访问性 / 性能**：未触碰任何 tween/spring/时长/`LocalReduceMotion`；`TextActionButton` 的 48dp 热区、按压缩放、Role.Button 读屏语义原样保留，读屏文案随参数更新为「反选」；一次字符串替换零运行时开销。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 166 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值等）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；敏感词扫描无命中；本地 `--offline` `assembleRelease` `BUILD SUCCESSFUL in 2m 22s`（48 tasks，29 executed，19 from cache，产物 19MB），本轮文件无新增警告、`error:` 计数 0；编译后已删 `local.properties`。
- **提交与推送**：源码 commit `75fd15f8d9d63e924c8bb8d9917a6738835c6552` 与文档 commit `f184d7cff10563ad9023793f8b183f18a06f75ec` 已推送 master（`612a2fc..f184d7c`），三方 SHA 一致；云端「Build APK」Run `49691915365`（head `f184d7cf`）`conclusion=success`（API 轮询代理瞬时空响应，重试得结论，未伪造）；凭证未落盘。详见 `reports/round167/06_commit_push.md`。
- **待确认**：真机「我的列表」多选态下按钮在「已全选」时显示「反选」、点击清空选择的观感与读屏播报（沙箱无 GUI）。

---

## 第一百六十六轮：音源页顶栏标题补齐 heading 读屏语义（本次）

> 延续第161–165轮「标题语义」审计主线做最终收尾：音源管理页 `ui/screens/source/SourceScreen.kt:144` 顶栏是全站最后一个仍用手写 `Text`、未补 heading 的页面主标题。本轮改 1 个源码文件（+7/−0，7 行均为出处注释）：`heading()`/`semantics()` import 已存在，仅给该 `Text` 加 `Modifier.semantics { heading() }`。纯语义标注、零视觉/动效/布局/功能变化；零新增依赖、未升级、未改锁文件。

- **可访问性**：音源页顶栏主标题成为语义标题节点（`SemanticsProperties.Heading=true`），TalkBack 支持标题导航定位本页主标题；与音源页两个分区标题的 heading 并存、层级自然；不覆盖原 Text 朗读，不改任何 `contentDescription`/`liveRegion`/`Role`/`selected` 语义；对话框标题不误标为页面标题。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动（字号 title1、布局全保留）；未触碰 tween/spring/reduceMotion；`.semantics{}` 为组合期标记、无逐帧开销；不触 backdrop 采样边界；不改路由/状态管理/播放内核/音源协议/QuickJS/偏好键/任何业务逻辑。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 165 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；暂存区敏感词扫描无命中；本地 `--offline`：`compileReleaseKotlin` `BUILD SUCCESSFUL in 1m 1s`（6 tasks，1 executed）、`assembleRelease` `BUILD SUCCESSFUL in 55s`（48 tasks、产物 19MB），本轮文件无新增警告。
- **提交与推送**：源码 commit `0df9187d4c7c3c4f5a0a2236cdfd3a197d84e11e` 与文档 commit `22241ffa254e91b9ac28e696903558472a166f1e` 已推送 master，三方 SHA 一致；云端「Build APK」Run `49680638584`（head `22241ff`）`conclusion=success`（API 曾遇代理 502，HTTP/1.1 重试得 200 确认）；详见 `reports/round166/06_commit_push.md`，凭证未落盘。
- **待确认**：真机 TalkBack 标题导航可用、普通朗读未回退、视觉与交互未变化（沙箱无 GUI）。至此全站页面级顶栏/区块级标题语义完全闭环。

---

## 第一百六十五轮：收藏/播放队列/我的列表/评论页顶栏标题补齐 heading 读屏语义（本次）

> 延续第161–164轮「标题语义」审计主线做收尾：第162轮只覆盖走共享 `TopBarTitle` 的三个二级页，另有四个页面顶栏为手写 `Text` 从未获得 heading。本轮改 4 个源码文件（+25/−3，含 4 行 import 与 12 行出处注释）：`FavoriteScreen`「我喜欢」、`PlayQueueScreen`「播放队列（N）」、`MyListsScreen`「我的列表/列表名」、`CommentScreen`「评论」各补 `Modifier.semantics { heading() }`。纯语义标注、零视觉/动效/布局/功能变化；零新增依赖、未升级、未改锁文件。

- **可访问性**：4 个页面顶栏主标题成为语义标题节点（`SemanticsProperties.Heading=true`），TalkBack 支持标题导航定位页面主标题；不覆盖原 Text 朗读，不改任何 `contentDescription`/`liveRegion`/`Role`/`selected` 语义；评论页副标题（歌名-歌手）仍按普通文本朗读。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动（字号/省略/weight/padding 全保留）；未触碰 tween/spring/reduceMotion；`.semantics{}` 为组合期标记、无逐帧开销；不触 backdrop 采样边界；不改路由/状态管理/播放内核/音源协议/QuickJS/偏好键/任何业务逻辑。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 164 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；`git diff --check` 通过；本地 `--offline`：`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 1m 8s`（6 tasks executed）、`assembleRelease` `BUILD SUCCESSFUL in 57s`（48 tasks、产物 19MB），本轮文件无新增警告。
- **提交与推送**：源码 commit `1d69897c30cc90695a3fd7a8800b0b87708a4a1c` 已创建；推送、远端 SHA 校验与云端构建结论见 `reports/round165/06_commit_push.md`，凭证未落盘。
- **待确认**：真机 TalkBack 标题导航可用、普通朗读未回退、视觉与交互未变化（沙箱无 GUI）。至此全站页面级/区块级标题语义闭环。

---

## 第一百六十四轮：音源页分区标题补齐 heading 读屏语义（本次）

> 延续第161/162/163轮「标题语义」审计主线。音源页是可滚动长内容页，其两个分区标题 `ui/screens/source/SourceScreen.kt:244`「内置音源」、`:282`「自定义音源（x/20）」此前均为普通 `Text`，TalkBack 用户无法用「标题导航」在区块间跳转。本轮改 1 个源码文件（+11/−1，含 1 行 import 与 6 行出处注释）：新增 `import androidx.compose.ui.semantics.heading`，两处 `Text` 各补 `Modifier.semantics { heading() }`。纯语义标注、零视觉/动效/布局/功能变化；零新增依赖、未升级、未改锁文件。

- **可访问性**：2 个分区标题成为语义标题节点（`SemanticsProperties.Heading=true`），TalkBack 支持标题导航在「内置音源/自定义音源」区块间跳转；不覆盖原 Text 朗读，不改任何 `contentDescription`/`liveRegion`/`Role`/`selected` 语义。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动（字号 body2、颜色、间距全保留）；未触碰 tween/spring/reduceMotion；`.semantics{}` 为组合期标记、无逐帧开销；不触 backdrop 采样边界；不改路由/状态管理/播放内核/音源协议/QuickJS/偏好键/任何业务逻辑。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 163 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；`git diff --check` 通过；本地 `--offline`：`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 1m 10s`（6 tasks executed）、`assembleRelease` `BUILD SUCCESSFUL in 58s`（48 tasks、产物 19MB），本轮文件无新增警告。
- **提交与推送**：源码 commit `2f84249d31fdb7a8268c38caac2c84347e861644` 已推送 master，本地/ls-remote/GitHub API 三方 SHA 一致；云端「Build APK」Run `49660320164`（head `2f84249`）由推送触发，凭证未落盘。
- **待确认**：真机 TalkBack 标题导航可用、普通朗读未回退、视觉与交互未变化（沙箱无 GUI）。至此主要页面「页面级/区块级标题语义」闭环。

---

## 第一百六十三轮：首页与搜索页分区标题补齐 heading 读屏语义（本次）

> 延续第161/162轮「标题语义」审计主线。首页可滚动内容页的两个分区标题（`HomeScreen.kt:154` 热门搜索、`:223` 排行榜）与搜索引导页的两个分区标题（`SearchScreen.kt:456` 热门搜索、`:489` 历史搜索）此前均为普通 `Text`，TalkBack 用户无法用「标题导航」在区块间跳转。本轮改 2 个源码文件（+29/−4，含 2 行 import 与 8 行出处注释）：两文件各加 `heading` import，四处 `Text` 各补 `Modifier.semantics { heading() }`。纯语义标注、零视觉/动效/布局/功能变化；零新增依赖、未升级、未改锁文件。

- **可访问性**：4 个分区标题成为语义标题节点（`SemanticsProperties.Heading=true`），TalkBack 支持标题导航在「热门搜索/排行榜/历史搜索」区块间跳转；不覆盖原 Text 朗读，不改任何 `contentDescription`/`liveRegion`/`Role`。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动（字号 title1/body2、颜色、间距全保留）；未触碰 tween/spring/reduceMotion；`.semantics{}` 为组合期标记、无逐帧开销；无硬编码色、深浅色自适应；不触 backdrop 采样边界。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 162 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；`git diff --check` 通过；本地 `--offline`：`compileReleaseKotlin`（设 ANDROID_HOME 重试后）`BUILD SUCCESSFUL in 50s`（6 tasks executed）、`assembleRelease` `BUILD SUCCESSFUL in 59s`（48 tasks、产物 19MB），本轮文件无新增警告。源码 commit `c521e2422157fab58ea1b5dc74a2d2d6e9036944`。
- **提交与推送**：源码 commit 已推送 master，本地/ls-remote/GitHub API 三方 SHA 一致；云端「Build APK」Run `49648227620`（head `c521e24`）由推送触发并 `conclusion=success`（静态自检 + release APK 构建 + artifact 上传 9 步骤全绿）；凭证未落盘。
- **待确认**：真机 TalkBack 标题导航可用、普通朗读未回退、视觉与交互未变化（沙箱无 GUI）。

---

## 第一百六十二轮：二级页顶栏标题补齐 heading 读屏语义

> 延续第161轮「标题语义」审计主线。二级页顶栏标题公共组件 `TopBarTitle.kt` 的 `RowScope.TopBarTitle()` 被歌单广场/歌单详情/榜单详情三页 `GlassTopBar` 用作页面级主标题（H1），此前只是普通 `Text`——TalkBack 用户无法用「标题导航」定位当前页主标题。本轮改 1 个源码文件（+15/−2，含 2 行 import 与出处注释）：新增 `heading`/`semantics` 两个 import，modifier 末尾追加 `.semantics { heading() }`，一处改动三页生效。纯语义标注、零视觉/动效/布局/功能变化；零新增依赖、未升级、未改锁文件。

- **可访问性**：三个二级页顶栏主标题成为语义标题节点（`SemanticsProperties.Heading=true`），TalkBack 支持标题导航；不覆盖原 Text 朗读，不改任何 `contentDescription`/`liveRegion`/`Role`。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动（字号 title1/省略 maxLines=1/padding 12dp/weight 全保留）；未触碰 tween/spring/reduceMotion；`.semantics{}` 为组合期标记、无逐帧开销；无硬编码色、深浅色自适应；不触 backdrop 采样边界。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 161 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0；`git diff --check` 通过；本地 `assembleRelease --offline` `BUILD SUCCESSFUL in 1m 11s`（48 tasks：9 executed、39 up-to-date），`compileReleaseKotlin` 实际执行、`heading()` 符号编译通过。源码 commit `8b274d0bc0c5e46fbb02b49b759a33712ebc70e8`。
- **提交与推送**：源码 commit 已推送 master，本地/GitHub API 校验远端 SHA 一致；云端「Build APK」Run `49635662483`（head `8b274d0`）由推送触发并 `conclusion=success`（全步骤全绿）；凭证未落盘。
- **待确认**：真机 TalkBack 标题导航可用、普通朗读未回退、视觉与交互未变化（沙箱无 GUI）。

---

## 第一百六十一轮：设置页分区标题补齐 heading 读屏语义

> 延续读屏语义审计主线，转向尚未覆盖的「标题语义」维度。设置页是全站最长的单列滚动页（18 个分区），私有组件 `SectionTitle()` 此前把每个分区标题渲染为普通 `Text`，全仓 `grep Role.Heading\|heading` 无任何先例——TalkBack 用户只能线性通读、无法用「标题导航」跳转分区。本轮改 1 个源码文件（+11/−2，含 1 行 import 与 6 行出处注释）：新增 `import androidx.compose.ui.semantics.heading`，`SectionTitle` 的 `Text` modifier 追加 `.semantics { heading() }`，一处改动覆盖全部 18 处调用。纯语义标注、零视觉/动效/布局/功能变化；零新增依赖、未升级、未改锁文件。

- **可访问性**：18 个分区标题成为语义标题节点（`SemanticsProperties.Heading=true`），TalkBack 支持标题导航；不覆盖原 Text 朗读，不改任何 `contentDescription`/`liveRegion`/`Role`。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动（字号 body1/主色 primary/padding 6+2dp 全保留）；未触碰 tween/spring/reduceMotion；`.semantics{}` 为组合期标记、无逐帧开销；无硬编码色、深浅色自适应；不触 backdrop 采样边界。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 160 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改前/后）；`git diff --check` 通过；本地 `compileReleaseKotlin --offline --rerun-tasks` `BUILD SUCCESSFUL in 1m 18s`（6 tasks executed、error 0）、`assembleRelease --offline` `BUILD SUCCESSFUL in 1m 20s`（48 tasks、产物 19MB），本轮文件无新增警告；编译后删 `local.properties`。源码 commit `51705403cb3023a5b41215f59c94dfa3ccd6ccf2`。
- **提交与推送**：源码 commit 已推送 master，本地/ls-remote/GitHub API 三方 SHA 一致；云端「Build APK」Run `49437143646`（head `5170540`）由推送触发并 `conclusion=success`（全步骤全绿）；凭证未落盘。
- **待确认**：真机 TalkBack 标题导航可用、普通朗读未回退、视觉与交互未变化（沙箱无 GUI）。

---

## 第一百五十八轮：播放队列上移/下移按钮禁用态补齐读屏语义（本次）

> 延续第154轮「禁用态读屏语义」审计主线，全仓复核条件式 `clickable(enabled=...)` 的 Disabled 语义覆盖：Miuix Button 自带语义、FilterChip 的 enabled 分支为死代码、BackIconButton 关闭时有意 hideFromAccessibility，均已覆盖；唯一真实遗漏是 `PlayQueueScreen.queueActionClickable`——队列首项「上移」/末项「下移」禁用时走 `clickable(enabled=false)`，Compose 会连同 Role.Button 一起移除整个语义节点，TalkBack 当普通图像。本轮改 1 个源码文件（+14/−0，含 3 行 import 与出处注释），禁用分支补 `Role.Button` + `SemanticsProperties.Disabled`，播报「按钮，已禁用」，与 SongActionMenu.MenuRow 禁用态语言一致。零新增依赖、未升级、未改锁文件。

- **可访问性**：`queueActionClickable(enabled=false)` 追加 `.semantics { role = Role.Button; set(SemanticsProperties.Disabled, Unit) }`，用底层 key 避开 `disabled()` 同名函数歧义；启用态仍走原 `clickable(role=Role.Button)`，两条路径语义对称；内层 Icon 的 contentDescription（上移/下移/移除）原样保留。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动，无颜色/字号/间距/圆角/阴影/字体变化、无硬编码色；按压缩放 0.85（`Motion.press`，只动 transform）、`LocalReduceMotion` 静帧降级、48dp 热区全部原样；`.semantics{}` 为组合期标记、无逐帧/协程/IO 开销。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 157 轮已对齐；上游 v1.9.2~1.9.4 修复项（默认禁用音频卸载、歌词时间标签解析、kg 歌单加载）移植版均已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动前/rebase 后/改动后）；`git diff --check` 通过；首次编译因漏加 `semantics.role` import 报 `Unresolved reference 'role'`，补 import 后 `compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 31s`（6 tasks 全 executed，error 0）、`assembleRelease --offline` `BUILD SUCCESSFUL in 50s`（产物 19MB），无新增警告。会话开始本地 HEAD `11e99bf` 落后远端 2 轮，已 stash → rebase 到 `f31161f`（第157轮）→ pop，rebase 干净无冲突。
- **提交与推送**：源码 commit `286d68f6ffedd0e78592bb9b0d1e7a3eed50cacc`；文档 commit 与推送结果、SHA 校验、云端构建触发见本地 `reports/round156/`（未入库）；凭证未落盘。
- **待确认**：真机 TalkBack 对首项「上移」/末项「下移」聚焦时播报「按钮，已禁用」、启用态播报未回退、点按禁用项仍无操作（沙箱无 GUI）。

---

## 第一百五十七轮：全站图标按钮触控热区 token 收口（本次）

> 对比上游 v1.9.4（重点音源导入/使用、搜索），功能层无新增低风险缺口；转做 token 一致性审计，发现 `Dimens.TouchTarget = 48.dp` 之外仍有 8 处图标按钮热区硬编码 `48.dp`。本轮改 6 个源码文件（+18/−8，含 2 行 import 与 8 行出处注释），全部统一到 token，值同为 48.dp，零视觉/行为变化。零新增依赖、未升级、未改锁文件。

- **style(tokens)**：`AppRoot.kt`（MiniBarAction）、`components/BackIconButton.kt`、`components/MoreActionIcon.kt`、`SearchScreen.kt`（MoreActionIcon/FavoriteToggleIcon）、`FavoriteScreen.kt`、`MyListsScreen.kt`（两处）共 8 处 `.size(48.dp)` → `.size(Dimens.TouchTarget)`；后两个组件补 `Dimens` import。历史已有 `712838a`/`3085e6c` 局部收口，本轮补齐剩余图标按钮，达成全站一致。
- **边界**：不改颜色/字号/圆角/阴影/字体/深色模式/响应式/组件结构/动效参数/ReduceMotion 降级，不触 backdrop、路由、状态管理、播放内核、音源协议、QuickJS、偏好键与业务逻辑。
- **验证**：selfcheck 退出码 0（改前/后）；`compileReleaseKotlin --rerun-tasks` BUILD SUCCESSFUL in 56s（error 0）；`assembleRelease` BUILD SUCCESSFUL in 51s（APK 19MB），本轮文件无新增警告。
- **提交**：源码 commit `2d71b49` 已推送 master，远端 SHA 校验一致；云端 Build APK Run `49393135309`（head `2d71b49`）与 `49393408376`（head `b52b9dc`）均 conclusion=success。

---

## 第一百五十六轮：「回到当前歌词」浮层热区补齐至 48dp

> 对比上游 v1.9.4（重点音源导入/使用、搜索），功能层无新增低风险缺口；转做触控热区审计，定位播放页 LyricView「回到当前歌词」浮层 content 仅 vertical=8dp 内边距（约 33dp 高），低于无障碍最小热区 48dp，与同页歌词跳转图标（第152轮已补 48dp）不一致。本轮改 1 个源码文件（+8/−1，含 1 行 import 与出处注释），纯 a11y 一致性补齐，零新增依赖、未升级、未改锁文件。

- **可访问性**：`Text("回到当前歌词")` 的 modifier 由 `padding(horizontal=16, vertical=8)` 改为 `heightIn(min=Dimens.TouchTarget)` + `padding(horizontal=16)`，热区从约 33dp 抬至 ≥48dp，复用既有 token；role=Role.Button 与读屏语义不变，命中更容易。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：视觉仅上下各多约 7dp 留白，圆角/主题色/字号不变；不改入场（180ms）/退场（120ms）与 LocalReduceMotion 静帧降级；无硬编码颜色、深浅色自适应；heightIn 是一次布局约束、无逐帧开销；不触 backdrop 采样边界。
- **功能差异对比结论**：以 v1.9.4 为基准逐项复核（重点音源导入/使用、搜索全链路），前 155 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载/自动清理已播放列表、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动前/后），`git diff --check` 通过；`compileReleaseKotlin --offline --rerun-tasks` `BUILD SUCCESSFUL in 1m 5s`（6 tasks 全 executed，error 0）、`assembleRelease --offline` `BUILD SUCCESSFUL in 57s`（48 tasks、28 executed，error 0，产物 19MB），本轮文件无新增警告。
- **提交与推送**：源码 commit 与文档 commit 推送 master，SHA / 远端校验 / 云端「Build APK」触发结果见本地 `reports/round156/`（未入库）；凭证未落盘。
- **待确认**：真机 TalkBack 播报与命中区、系统「移除动画」下仍可点、视觉高度变化可接受（沙箱无 GUI）。

---

## 第一百五十五轮：收藏页补齐独立更多操作入口（本次）

> 对比上游 v1.9.4（重点音源导入/使用、搜索），功能层无新增低风险缺口；回到列表交互入口一致性，发现收藏页行尾缺独立更多按钮（其余在线/本地列表前序已补齐）。本轮改 1 个源码文件（+7/−0），复用共享 MoreActionIcon，零新增依赖、未升级、未改锁文件。

- **功能 / 可发现性**：`FavoriteScreen.FavoriteCard` 行尾在「移除」前新增 `MoreActionIcon(onClick = onAddToList)`，对齐上游 `Mylist/MusicList/ListItem.tsx` 的 dots-vertical 与搜索页/歌单详情/榜单详情/我的列表的入口语言；此前收藏页只能靠隐藏长按打开歌曲菜单，读屏与新用户难发现。按钮与长按共用同一回调，点按结果一致。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：形态/tint 由共享组件决定、无硬编码颜色、深浅色自适应；按压缩放 0.85 只动 transform、reduceMotion 静帧；48dp 命中区与「移除」并列，文本列 weight 收缩 + 单行省略兜底；共享组件自带 Role.Button +「更多操作」读屏；仅局部状态、无逐帧/IO 开销。
- **功能差异对比结论**：以 v1.9.4 为基准逐项复核（重点音源导入/使用、搜索全链路），前 154 轮已对齐，本轮仅补列表入口一致性一项。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录；播放队列行尾已满有意不加第四个。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动前/后），`git diff --check` 通过；`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 1m 11s`（6 tasks 全 executed，error 0）、`assembleRelease --offline` `BUILD SUCCESSFUL in 1m`（48 tasks、error 0，产物 19MB），本轮文件无新增警告。
- **提交与推送**：源码 commit 与文档 commit 推送 master，SHA / 远端校验 / 云端「Build APK」触发结果见本地 `reports/round155/`（未入库）；凭证未落盘。
- **待确认**：真机点按新按钮弹出菜单的定位/滚动、TalkBack 播报、与长按一致性（沙箱无 GUI）。

---

## 第一百五十四轮：禁用态菜单项补齐读屏按钮语义（本次）

> 审计前序 clickable 扫描盲区——条件式 clickable 的禁用态。全仓唯一一处 `then(if (enabled) clickable else Modifier)`（`SongActionMenu.MenuRow`）禁用态无语义，TalkBack 当普通文本，补 `Role.Button` + `Disabled` 语义。本轮改 1 个源码文件（+23/−1，含 import 与注释），纯 a11y 语义补齐，零新增依赖、未升级、未改锁文件。

- **可访问性**：`MenuRow(enabled=false)` 从无语义节点变为「Role.Button + Disabled」节点，TalkBack 可播报「按钮，已禁用」，覆盖「清除链接缓存」（无缓存）、「不喜欢这首歌」（已不喜欢）两处置灰项；用底层 `set(SemanticsProperties.Disabled, Unit)` 避开依赖同名函数 `disabled()` 的符号歧义。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：零视觉改动，置灰仍由 `contentColor`（`animateColorAsState`）承担，颜色/字号/间距/圆角/阴影/字体/深浅色/响应式一律不变；不新增动画，reduceMotion 降级原样保留；`semantics{}` 为组合期标记、无逐帧开销。
- **功能差异对比结论**：以 v1.9.4 为基准复核（重点音源导入/使用、搜索全链路），前 153 轮已对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动前/后）；首次编译因 `disabled` 符号歧义失败，改用底层 key 后 `compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 33s`（6 tasks 全 executed，error 0）、`assembleRelease --offline` `BUILD SUCCESSFUL in 52s`（48 tasks、error 0，产物 19MB），本轮文件无新增警告。
- **提交与推送**：源码 commit 与文档 commit 推送 master，SHA / 远端校验 / 云端「Build APK」触发结果见本地 `reports/round154/`（未入库）；凭证未落盘。
- **待确认**：真机 TalkBack 对禁用项播报文案、启用态播报未回退、点按禁用项仍无操作（沙箱无 GUI）。

---

## 第一百五十三轮：评论配图占位框补齐统一按压反馈

> 全仓按压反馈一致性审计（48 处 `.clickable`）后，补齐最后一处遗漏：`CommentPicture` 的「显示图片/重试」占位框此前是唯一「有 role/onClickLabel 却系统方角涟漪、按下无缩放」的可点元素。本轮改 1 个源码文件（+19/−0，含 import 与出处注释），纯交互手感一致性修复，零新增依赖、未升级、未改锁文件。

- **UI / 动效**：`TrackCover.kt`（`CommentPicture`）占位框新增 3 个局部状态（`picInteraction`/`picPressed`/`picScale`），`graphicsLayer` 做 0.98 卡片档缩放（置于 `border`/`clip` 之前使整框含虚线边一起收缩，只动 transform 不触发布局），`clickable` 补 `interactionSource` 与 `indication=null`（去系统方角涟漪）；复用函数内已有 `reduceMotion` 在减弱动效时静帧降级。幅度与缓动用现有 `Motion.press()` token，不新增魔法数字语义。
- **可访问性 / 深色模式 / 响应式 / 性能**：`role=Role.Button` 与 `onClickLabel`（显示/重试评论图片）原样保留，读屏语义不变；无硬编码颜色，沿用主题语义色，深浅色自动适配；仅局部占位框、不改布局结构；`animateFloatAsState` 仅按压时变化、静止无逐帧调度。
- **功能差异对比结论**：以 v1.9.4 为基准逐项复核（重点音源导入/使用、搜索全链路），前 152 轮已对齐，本轮无新增低风险功能缺口。另一处裸点击 `PlayerScreen.kt:1439` 歌词文本行属点字跳转、已叠加高亮动画，有意保留。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动前/后）；首次编译因漏加 import 失败，补 `MutableInteractionSource`/`collectIsPressedAsState`/`Motion` 三个 import 后，`compileReleaseKotlin --rerun-tasks`（BUILD SUCCESSFUL in 37s，6 tasks fully executed，error 0）、`assembleRelease --offline`（BUILD SUCCESSFUL in 51s，48 tasks，error 0，产物 19MB），无新增警告（均为历史遗留）。
- **提交与推送**：源码 commit `61a04f0516266b0153abc948c925f0880eca4479` 已推送 master，`git ls-remote` 与 GitHub API 双校远端 SHA 一致；云端「Build APK」Run `49182875426`（head `61a04f0`）由推送自动触发（查询时 in_progress，最终以 Actions 页面为准）。
- **待确认**：真机按压缩放观感与回弹、TalkBack 播报 `onClickLabel`、减弱动效静帧仍可点（沙箱无 GUI）。

---

## 第一百五十二轮：歌词定位跳转按钮补齐统一按压反馈（本次）

> 据实执行上一轮「装饰性 Text 读屏语义审计」建议（全仓 12 处含符号 Text 均为有语义文案，除已修复的封面 ♪ 外无遗漏），随后定位播放页唯一残留裸 clickable 的图标按钮——showPlayLine「跳转到该句歌词」圆形按钮无按压缩放、未去系统方角涟漪，与同页图标按钮手感不一致。本轮改 1 个源码文件（+20/−1，含出处注释），纯交互动效一致性修复，零新增依赖、未升级、未改锁文件。

- **UI / 动效**：`PlayerScreen.kt`（`LyricView`）定位跳转按钮新增 3 个局部状态（`jumpInteraction`/`jumpPressed`/`jumpScale`），`graphicsLayer` 做 0.88 缩放（与同页 `PlayerIconButton` 同档，置于 clip/background 之前使整圆底色+图标一起收缩，只动 transform 不触发布局），`clickable` 补 `interactionSource` 与 `indication=null`（去系统涟漪）；复用 `LyricView` 已有的 `reduceMotion` 参数，系统「移除动画」时退化为静帧。缩放幅度与缓动用项目现有 `Motion.press()` token，不新增魔法数字语义。
- **可访问性 / 深色模式 / 响应式 / 性能**：`Role.Button` 与 `onClickLabel="跳转到该句歌词"` 原样保留，读屏语义不变；无硬编码颜色，沿用 `MiuixTheme.colorScheme.primary`，深浅色自动适配；仅局部按钮、不改布局结构，缩放不影响测量排版；`animateFloatAsState` 仅按压时变化、静止无逐帧调度，`LazyColumn` 滚动不重排。
- **功能差异对比结论**：以 v1.9.4 为基准复核全量设置键（含 `list.isShowSource/isShowAlbumName/isShowInterval` 三键的设置开关与 6 处列表生效）、歌曲菜单、音源导入使用、搜索全链路、deeplink 8 动作、迷你条与播放设置弹窗，前 151 轮已逐项对齐，本轮无新增低风险功能缺口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动后），括号平衡 `300/300`/`781/781`；本地 `compileReleaseKotlin --offline --no-daemon`（JDK 20 + Android SDK）`BUILD SUCCESSFUL in 47s`（6 tasks，1 executed），`error:` 计数 0，无新增警告。
- **提交与推送**：源码 commit `efffa48b2472e381b9d767641170bce63230c37f` 已推送 master，`git ls-remote` 远端 SHA 一致；云端「Build APK」Run `49177871337`（head `efffa48`）由推送自动触发（静态自检 success，最终结论见 `reports/round152/`）；凭证未落盘。
- **待确认**：真机按压缩放观感与回弹、系统「移除动画」下静帧仍可跳转、TalkBack 播报（沙箱无 GUI）。

---

## 第一百五十一轮：清除封面占位音符读屏语义，消除逐张封面「♪」朗读（本次）

> 据实核对源码发现历史报告描述与代码不符的 a11y 遗漏：`TrackCover.kt:243` 占位音符 `Text("♪")` 未清除语义，封面成功时 alpha=0 仍留组合树，TalkBack 对每张封面朗读「♪」；而图片本体已 `contentDescription=null`。本轮改 1 个源码文件（+8/−1，含出处注释），纯 a11y 语义收口，零新增依赖、未升级、未改锁文件。

- **可访问性**：占位音符 `Modifier` 链末尾追加 `.clearAndSetSemantics {}`，从无障碍树移除该纯装饰节点，与图片 `contentDescription=null` 语义一致且更彻底（同时清除 Text 自动携带的 text 语义）；歌曲信息由外层列表项/详情页 Text 承载，用户信息不丢失。此前第 20261130-0100 轮报告称「均为装饰性元素、contentDescription=null」，实际只给 Image 设了 null、Miuix Text 无该参数被漏掉，本轮据实补齐。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：无任何颜色、字号、间距、圆角、阴影、字体、布局、组件结构改动；淡入仍 180ms（`MotionIconFadeMs`）、`graphicsLayer` 只动 alpha 不触发布局；`clearAndSetSemantics` 为组合期语义标记，无逐帧开销/协程/IO，低端机零影响。
- **功能差异对比结论**：以 v1.9.4 为基准复核全量设置键、歌曲菜单、音源导入使用、搜索链路、deeplink 8 动作、迷你条与播放设置弹窗，前 150 轮已逐项对齐，无新增低风险功能缺口；本轮为 a11y 语义收口。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后）；本地 `assembleRelease`（JDK 20 + Android SDK，`--offline`）`BUILD SUCCESSFUL in 52s`（48 tasks，8 executed），`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 1m`（6 tasks 全 executed），`error:` 计数 0，无新增警告。
- **提交与推送**：源码 commit `f41415a4d67f941ab4c4d4ad2e5948e7cf7f5ada`；云端「Build APK」由推送自动触发；远端 SHA 校验、push 结果与云端构建结论见 `reports/round151/`；凭证未落盘。
- **待确认**：真机 TalkBack 下逐张封面不再朗读「♪」、正常淡入未回退、外层列表项合并语义播报未受影响（沙箱无 GUI）。

---

## 第一百五十轮：GlassDialog 入场减弱动效首帧即终态，消除弹窗空帧闪烁（本次）

> 延续第 148/149 轮「入场淡入首帧即终态」范式，定位全站最后一处遗漏：`Glass.kt:270` 的 `GlassDialog.shown` 仍 `mutableStateOf(false)`，减弱动效时首帧 scrim=0、面板 invisible 空一帧再瞬现。本轮改 1 个源码文件（+5/−2，含出处注释），纯动效降级一致性修复，零新增依赖、未升级、未改锁文件。

- **动效 / 可访问性**：`shown` 初值改为 `mutableStateOf(noAnim)`（`noAnim=animationsDisabled()`= `LocalReduceMotion.current`，上移到 `shown` 之前），减弱动效时首帧 scrimAlpha=1f、面板 visible=true 且 scaleIn initialScale=1f、窗口 alpha=1f 四处同时到位，消除「先空一帧再瞬现」闪烁；正常动效路径（noAnim=false）完全不变。逐条核对 `shown` 只参与入场可见门，退出由 `closing` 独立驱动，入场/退出对称性保持。
- **UI / 视觉 / 深色模式 / 响应式 / 性能**：无任何颜色、字号、间距、圆角、阴影、布局、组件结构改动；时长（160/100/120ms）、缓动、缩放幅度、窗口 alpha 0.25 基数、关闭延迟均不变；只动 scale/alpha 不触发布局；零新增协程/网络/I/O/偏好键/依赖，减弱动效下少一次无意义状态翻转重组。
- **功能差异对比结论**：以 v1.9.4 为基准复核全量设置键、歌曲菜单、音源导入使用、搜索链路、deeplink 8 动作、迷你条与播放设置弹窗，前 149 轮已逐项对齐，无新增低风险功能缺口；本轮为动效降级一致性修复。其余高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/下载、`sourceNameType` 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位）按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/rebase 后）；会话中 `git rebase 78c201a` 同步前序第 149 轮（无冲突）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 59s`（48 tasks，8 executed），`compileReleaseKotlin --rerun-tasks` rebase 后 `BUILD SUCCESSFUL in 32s`（6 tasks 全 executed），`error:` 计数 0，无新增警告。
- **提交与推送**：源码 commit `ea53a20080c2f4f0170a6af5337c6868a24196ac`；云端「Build APK」Run `49163904798`（head `ea53a20`）；远端 SHA 校验、push 结果与云端构建结论见 `reports/round150/`；凭证未落盘。
- **待确认**：真机系统「移除动画」下弹窗首帧无空态闪烁、正常淡入与取消/返回退出观感未回退、TalkBack 播报未实测（沙箱无 GUI）。

---

## 第一百四十九轮：歌单详情头部/音源安全警示入场淡入的减弱动效首帧闪烁修复（本次）

> 对照第 148 轮确立的全站入场淡入正确范式（`mutableStateOf(reduceMotion)` + `LaunchedEffect`），移植版仍有 2 处遗漏初值恒为 `false`，减弱动效时首帧先透明/invisible 一帧再经 `tween(0)` 到位，可见闪烁。本轮改 2 个源码文件（各 1 行实质改动 + 注释），纯动效降级一致性修复，零新增依赖、未升级、未改锁文件。

- **动效 / 可访问性**：`SongListDetailScreen.kt:358` 角标渐显 `appeared`、`SourceScreen.kt:224` 音源安全警示 `noteAppeared` 初值 `mutableStateOf(false)` → `mutableStateOf(reduceMotion)`。减弱动效时从组合第一帧即为终态（可见/alpha=1f），首帧无闪烁；正常动效下仍走原 `MotionBaseMs` / `MotionFastMs` 淡入。时长、缓动曲线、`graphicsLayer` 只动 alpha 不触发布局、`fadeIn` spec、读屏语义一律不变。
- **UI / 深色模式 / 响应式 / 性能**：无任何视觉、布局、圆角、间距、配色、字体改动；无硬编码色；未触碰 `Motion.kt`、Glass 采样边界；减弱动效时少一次 `Animatable` 首帧发射，略省逐帧调度；零新增协程/网络/I/O/偏好键/依赖。
- **功能差异对比结论**：以 v1.9.4 为基准复核全量设置键、歌曲菜单、音源导入使用与搜索链路、deeplink、迷你条与播放设置弹窗，前 148 轮已逐项对齐；本轮为动效降级一致性修复，功能层其余差异（`Glass.kt` 弹窗入场初值、sourceNameType 默认值 real vs alias、复制歌名格式、music/songlist deeplink、迷你条长按跳转定位、自动清理已播放列表/蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑）为内核/insets/重依赖/大范围重构或有意取舍，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/编译后）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 2m 7s`（48 tasks，29 executed），`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 32s`（6 tasks 全 executed），`error:` 计数 0，无新增警告（4 条历史遗留）。
- **提交与推送**：源码 commit `fede2458ccbb6da1b7bd466a6535a877ffb17687` 已推送 master；`git ls-remote` 与 GitHub API 三校本地/远端 HEAD 一致；云端「Build APK」Run `49157737675`（head `fede245`）`status=completed` / `conclusion=success`；凭证未落盘。
- **待确认**：真机系统「移除动画」下两处首帧无闪烁、正常淡入未回退、TalkBack 播报未实测（沙箱无 GUI）。

---

## 第一百四十六轮：返回键无障碍 API 去废弃（invisibleToUser → hideFromAccessibility）（本次）

> 对照 Compose 1.11.1 官方废弃提示（`compileReleaseKotlin` 每次产生 `BackIconButton.kt:81 'invisibleToUser()' is deprecated. Use 'hideFromAccessibility()' instead`）：移植版 `BackIconButton.kt` 在 `showBackBtn=false` 时用 `invisibleToUser()` 从无障碍树移除返回键节点，该 API 已废弃。本轮改 1 个源码文件（+5/-2，含出处注释），纯语义 API 平滑替换，零新增依赖、未升级、未改锁文件。

- **可访问性**：`import androidx.compose.ui.semantics.invisibleToUser` → `hideFromAccessibility`，调用点 `.semantics { if (!showBackBtn) hideFromAccessibility() }`。两者语义等价（均把整节点从无障碍树移除，读屏不再播报隐藏的「返回」按钮），后者是 Compose 1.11 推荐 API；不改 `showBackBtn` 分支逻辑、`Role.Button` 语义、`contentDescription="返回"`、48dp 热区与缩放/淡出动效。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：无任何视觉、布局、动效参数改动；无硬编码色；未触碰 `Motion.kt`、Glass 采样边界、`LocalReduceMotion`；零新增协程/网络/I/O/偏好键/依赖，无性能影响。
- **功能差异对比结论**：以 v1.9.4 为基准复核全量设置键、歌曲菜单、音源导入使用与搜索链路，前 145 轮已逐项对齐；本轮为 a11y 去废弃，功能层其余差异（自动清理已播放列表/状态栏高度/蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/首页横滑/文件型与 music/songlist deeplink）为内核/insets/重依赖/大范围重构或有意取舍，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/编译后）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 23s`、`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 32s`（6 tasks 全 executed），`error:` 计数 0；强制重编后 `BackIconButton` 废弃警告 1→0、全仓警告 23→22，确认该警告由本轮消除且无新增。
- **提交与推送**：源码 commit `e2b4a6d`；远端 SHA 校验、push 结果与云端构建结论见 `reports/round146/`；凭证未落盘。
- **待确认**：真机 TalkBack 在 `showBackBtn=false` 时不播报「返回」按钮未实测（沙箱无 GUI；两 API 语义等价，属官方平滑替换）。

---

## 第一百四十一轮：播放错误提示对齐原版「音频加载出错，5 秒后切换下一首」（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 `src/core/init/player/playerEvent.ts:109`（播放出错 `setStatusText(t('player__error'))`，lang `player__error` =「音频加载出错，5 秒后切换下一首」）：移植版 `PlayerRepository.kt:388` 的 `onPlayerError` 此前把 ExoPlayer 原始 `error.message`（英文技术串）抛给 UI，用户看不懂且不知 5 秒后会自动切下一首。本轮改 1 个源码文件（`PlayerRepository.kt` +9/-1，含出处注释），零新增依赖、未升级、未改锁文件、未改 `assets/` 与偏好键，纯展示文案。

- **功能 / 文案对齐**：`onPlayerError` 错误文案由 `error.message ?: "播放失败"` 改为原版 `player__error`「音频加载出错，5 秒后切换下一首」，与同处 `errorNextJob` 真实存在的 `delay(5000)` 自动切歌行为一致。核实：取链失败阶段第 464/580 行两处「获取播放链接失败，可尝试换源」不触发自动切歌（无 `errorNextJob`），保持原样，避免误导用户。
- **UI / 动效 / 深色模式 / 响应式 / 可访问性 / 性能**：纯文案字面量改动，字号/颜色/间距/圆角/阴影一律不变，无硬编码色（走 `MiuixTheme.colorScheme.error`）；无新增动画、未触碰 `Motion.kt` 与 Glass 采样边界；`PlayerScreen` 既有 `liveRegion=Polite` + `contentDescription=err` 读屏语义沿用，新文案中文更易播报；无新协程/网络/常驻开销，切歌链路与 URL 缓存作废逻辑零改动；原始异常仍由 logcat 记录，诊断不受影响。
- **功能差异对比结论**：以 v1.9.4 为基准逐项复核全量设置键、歌曲菜单、音源导入使用与搜索链路，功能层其余差异（自动清理已播放列表/状态栏高度/蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/抽屉位置/下载）为内核/insets/重依赖/大范围重构或有意取舍，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/rebase 后）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 24s`（48 tasks，9 executed）、`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 33s`（6 tasks 全 executed），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `dc9323d`；会话开始时远端已到第 140 轮 `c0e0afe`，本轮 stash/rebase 到最新 HEAD 后提交推送，远端 SHA 校验与云端构建结果见 `reports/round140/`；凭证未落盘。
- **待确认**：真机播放出错时中文提示观感、5 秒自动切歌与提示时序、TalkBack 播报未实测（沙箱无 GUI）。

---

## 第一百四十轮：歌单详情接入下拉刷新对齐原版 handleRefresh（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `src/screens/SonglistDetail/MusicList.tsx:85-118`（在线列表挂 `RefreshControl`，`handleRefresh` 做 page=1 重新拉取、替换列表、置 refreshing 态）：移植版 `SongListDetailScreen.kt` 歌曲列表此前无下拉刷新，只能靠「加载更多」递推或退出重进更新，与榜单详情/歌单广场/搜索结果/评论页（第 93/97/131 轮等已接入）观感不一致。本轮改 1 个源码文件（`SongListDetailScreen.kt` +16/-1，含出处注释），零新增依赖、未升级、未改锁文件、未改 `assets/` 与偏好键，纯交互包裹。

- **功能 / 交互对齐**：用全站公共 `PullRefresh`（material3 `PullToRefreshBox`，零新增依赖）包裹既有 `LazyColumn`，`onRefresh={ load(1) }` 复用本页已有的 `load(next:Int)`——按 `reqId` 守卫丢弃旧请求、`page=1` 替换列表并重写头部，与上游 `handleRefresh` 语义等价。指示器接 Miuix 语义色（深浅色/Monet 自适应，无硬编码色）；旋转回弹由 Material3 驱动、遵循系统动画时长与 `LocalReduceMotion`；`weight(1f)` 移到外层、`LazyColumn` 改 `fillMaxSize()`，与榜单详情范式一致。不改 ViewModel/播放/路由/状态管理/音源协议/Glass 采样边界。
- **UI / 动效 / 深色模式 / 响应式 / 可访问性 / 性能**：字号/颜色/间距/圆角/阴影一律不变，无硬编码色；无新增逐帧动画、未触碰 `Motion.kt` 与 Glass 采样边界；下拉指示器深浅色自适应、随剩余空间自适应；不新增/删减任何读屏语义与热区；刷新复用同一函数与代次守卫，无新协程/网络/常驻开销，无并发竞态。
- **功能差异对比结论**：以 v1.9.4 为基准逐项复核全量设置键、歌曲菜单、音源导入使用与搜索链路，功能层其余差异（自动清理已播放列表/状态栏高度/蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/抽屉位置/下载）为内核/insets/重依赖/大范围重构或有意取舍，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/编译后）；括号平衡 `{}`93/93、`()`200/200；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 45s`（48 tasks，29 executed，19 from cache），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `f5322af` 已推送 master，`git ls-remote` 与 GitHub API 双重校验远端 HEAD 一致 `f5322afc46a0714e509b6586fcd0df1ebe0e4031`；云端「Build APK」Run `48876243709`（head `f5322af`）已触发，结论以 Actions 页面为准；凭证未落盘。
- **待确认**：真机下拉刷新与「加载更多」手势竞态、深浅色指示器观感、TalkBack 播报未实测（沙箱无 GUI）。

---

## 第一百三十九轮：播放设置弹窗定时档位补齐六档对齐顶栏与设置页（本次）

> 功能差异对比复核：原版 v1.9.4 `TimeoutExitEditModal` 提供 15/30/45/60/90/120 六档 + 任意分钟（1-1440）。移植版同一 App 有三个定时入口——播放页顶栏 Timer 快捷弹窗（六档 + 自定义）、设置页定时入口（六档 + 自定义）、播放设置弹窗 `PlayerMoreSettings`（此前仅 15/30/60 三档）。本轮改 1 个源码文件（`PlayerScreen.kt` +7/-2，含出处注释），把最后一处补齐为六档，三处完全一致；零新增依赖、未升级、未改锁文件、未改 `assets/` 与偏好键。

- **功能 / 档位对齐**：`PlayerMoreSettings` 定时档位 `listOf(15, 30, 60)` → `listOf(15, 30, 45, 60, 90, 120)`，用户从「播放设置」入口现可选 45/90/120 分钟；`onTimeout` 回调仍走既有 `viewModel.setTimeoutExit`（底层已支持任意分钟与溢出钳制），自定义分钟仍可从顶栏 Timer / 设置页入口进入。
- **UI / 动效 / 深色模式 / 响应式 / 可访问性 / 性能**：字号/颜色/间距/圆角/阴影一律不变，无硬编码色，走 `MiuixTheme` 语义色；横向可滚动兜底（`horizontalScroll` + `rememberScrollState`）原样保留，窄屏/大字号下七按钮末端「关闭」不被裁切；档位按钮沿用 Miuix `Button` 按压反馈，无新增逐帧动画；不改读屏语义、Glass 采样边界、播放内核、音源协议、路由与状态管理；每个按钮仅一次 `onTimeout` 调用，零额外开销。
- **功能差异对比结论**：对照上游 v1.9.4 全量设置键 / 歌曲菜单 / 音源导入使用与搜索全链路，逐项确认菜单项（播放/稍后播放/加入/复制歌名/歌曲详情/清除链接缓存/不喜欢/换源/评论等）、设置开关（字体大小/定时/简繁/桌面歌词全套/列表显示设置等）、音源在线/文件/剪贴板导入与搜索链路均已对齐；本轮补齐最后一处档位不一致。剩余差异（自动清理已播放列表/状态栏高度/蓝牙歌词/云同步/自动主题/逐字歌词等）为内核/insets/重依赖/大范围重构，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/编译后）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 2m 2s`（48 tasks，9 executed，`error:` 计数 0），产物 19MB；三处档位 grep 复核全部为六档、无残留三档。
- **提交与推送**：源码 commit `fa2a70a` 已推送 master，`git ls-remote`/GitHub API 校验远端 HEAD 一致 `fa2a70a576cf5af28d651b27423a6846a82336c4`；云端「Build APK」Run `48867191837`（head `fa2a70a`）`conclusion=success`（静态自检 + release APK 构建 + artifact 上传均通过）；凭证已清理，未落盘。
- **待确认**：真机从「播放设置」入口选 45/90/120 分钟的定时准确性、窄屏下七按钮横向滚动末端「关闭」可达性、TalkBack 播报未实测（沙箱无 GUI）。

---

## 第一百三十八轮：我的列表搜索空态承接剩余空间对齐收藏页/播放队列（上一轮）

> 复核列表内搜索末态一致性：第 136 轮（收藏页）、第 137 轮（播放队列页）已将搜索无匹配空态修为 `EmptyHint(Modifier.weight(1f))` 承接剩余空间，而 `MyListsScreen.kt` 同类场景仍是裸 `EmptyHint` + 空 `LazyColumn(weight(1f))`——空态被挤在搜索框正下方、下方大片留白。本轮改 1 个源码文件（`MyListsScreen.kt` +13/-2，含出处注释），零新增依赖、未升级、未改锁文件、未改 `assets/` 与偏好键，纯 UI 分支与尺寸约束调整。

- **UI / 视觉层级**：搜索无匹配 / 列表空时 `EmptyHint` 加 `Modifier.weight(1f)` 居中承接剩余空间，空 `LazyColumn` 包进 `else` 分支跳过；与收藏页/播放队列页观感统一，搜索框仍常驻可改词。
- **功能 / 动效 / 深色模式 / 响应式 / 可访问性 / 性能**：不改过滤算法、播放数据、ViewModel、滚动位置记忆、多选底栏、路由、状态管理、播放内核、音源协议与 Glass 采样边界；`EmptyHint` 上浮淡入与 `LocalReduceMotion` 静帧降级原样保留；颜色走 `MiuixTheme.colorScheme` 语义色，无硬编码色，`weight(1f)` 随剩余空间自适应；空态 `liveRegion=Polite` 播报保留；本页空态后有多选底栏，故用 `if/else` 只跳过列表而非 `return@Column`，多选底栏仍常驻；空态时少渲染一个空 LazyColumn，无逐帧开销。
- **功能差异对比结论**：对照上游 v1.9.4 全量设置键/歌曲菜单/音源与搜索链路，逐项确认搜索 clearBtn、音源在线/文件/剪贴板导入、大小/数量上限、删除确认回退、初始化状态等均已对齐，功能层无新增低风险缺口；剩余差异（自动清理已播放列表/状态栏高度/蓝牙歌词/云同步/自动主题/逐字歌词等）为内核/insets/重依赖/大范围重构，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前/后/编译后）；本地 `assembleRelease`（JDK 20 + platform，`--offline`，`ANDROID_HOME=/opt/android-sdk`）`BUILD SUCCESSFUL in 1m 13s`（48 tasks，9 executed），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码提交后推送 master，远端 HEAD 校验一致；云端构建以 Actions 结论为准；凭证未落盘。
- **待确认**：真机搜索无匹配时空态居中观感、清空关键词后列表与滚动位置恢复、TalkBack 空态播报未实测（沙箱无 GUI）。

---

## 第一百三十七轮：播放队列搜索空态承接剩余空间对齐收藏页（上一轮）

> 复核列表内搜索末态一致性：上一轮（第 136 轮）已将「我喜欢」页搜索无匹配空态修为 `EmptyHint(Modifier.weight(1f)) + return@Column`，而播放队列页同类场景仍是裸 `EmptyHint`——只占自身高度、贴在搜索框正下方、下方大片留白。两页结构完全相同。本轮改 1 个源码文件（`PlayQueueScreen.kt` +11/-1，含出处注释），零新增依赖、未升级、未改锁文件、未改 `assets/` 与偏好键，纯 UI 尺寸约束调整。

- **UI / 视觉层级**：播放队列搜索无匹配空态改用 `Modifier.weight(1f)` 承接搜索框下方全部剩余空间，与收藏页/搜索页欢迎语既有观感统一；`return@Column` 原样保留、搜索框位于 `if` 之前仍常驻可改词。
- **功能 / 动效 / 深色模式 / 响应式 / 可访问性 / 性能**：不改过滤算法、播放数据、`PlayQueueViewModel`、路由、状态管理、播放内核、音源协议与 Glass 采样边界；`EmptyHint` 上浮淡入与 `LocalReduceMotion` 静帧降级原样保留；颜色走 `MiuixTheme.colorScheme` 语义色，无硬编码色，`weight(1f)` 随剩余空间自适应、不压缩上方搜索框；空态 `liveRegion=Polite` 播报保留；节点数与动画数不变，仅多一次 `weight` 高度分配，无逐帧开销。
- **功能差异对比结论**：对照上游 v1.9.4 全量设置键/歌曲菜单/音源与搜索链路，精确复核全站动效降级覆盖无遗漏、音源别名全站贯穿，功能层无新增低风险缺口；剩余差异（自动清理已播放列表/状态栏高度/蓝牙歌词/云同步/自动主题/逐字歌词等）为内核/insets/重依赖/大范围重构，按默认策略跳过并记录。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前后）；本地强制重编 `compileReleaseKotlin --rerun-tasks`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 57s`（6 tasks 全 executed）、`assembleRelease` `BUILD SUCCESSFUL in 50s`，`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `f4081ed` 已推送 master，远端 HEAD 校验一致；云端构建以 Actions 结论为准；凭证未落盘。
- **待确认**：真机搜索无匹配时空态居中观感、TalkBack 空态播报未实测（沙箱无 GUI）。

---

## 第一百三十六轮：收藏页搜索无匹配空态居中并收口无效按钮（上一轮）

> 复核列表内搜索末态呈现：上游 `BlankView`/各列表在过滤无结果时给出明确空态；移植版收藏页 `FavoriteScreen.kt` 虽有「没有匹配的歌曲」空态，但 `EmptyHint` 不占剩余空间、分支未收口，仍渲染搜索态下点击无反馈的「播放全部」按钮（`playAll(shown)` 中 `shown` 已过滤为空，空守卫直接 return）与空列表。本轮改 1 个源码文件（`FavoriteScreen.kt` +12/-1，含出处注释），零新增依赖、未升级、未改锁文件、未改 `assets/`，纯 UI 分支调整。

- **UI / 视觉层级**：搜索无匹配时空态改用 `Modifier.weight(1f)` 承接剩余空间并 `return@Column`，与同页库空分支（`EmptyHint + return@Column`）、搜索页欢迎语分支（`EmptyHint(weight=1f) + return@Column`）观感统一；去掉无功能的「播放全部」按钮与空列表。搜索框位于 `if` 之前仍常驻，用户可直接改词。
- **功能 / 动效 / 深色模式 / 响应式 / 可访问性 / 性能**：不改过滤算法 `searchListMusic`、播放数据、`FavoriteViewModel`、路由、状态管理、播放内核、音源协议与 Glass 采样边界；`EmptyHint` 上浮淡入（alpha+6dp，`MotionBaseMs`）与 `LocalReduceMotion` 静帧降级原样保留；颜色走 `MiuixTheme.colorScheme` 语义色，无硬编码色，`weight(1f)` 随剩余空间自适应；空态 `liveRegion=Polite` 播报保留；搜索无匹配时少渲染一个 Row 与空 LazyColumn，节点更少、无逐帧开销。
- **验证**：`scripts/selfcheck.py` 退出码 0（改动前后）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 2m 3s`（48 tasks，29 executed，19 from cache）、强制重编 `compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 43s`（6 tasks 全 executed），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `5b55941` 已推送 master，`git ls-remote` 校验远端 HEAD 一致 `5b55941ef943871d5c7bce73f027ad2c6ee1fa03`，工作区干净、凭证未落盘；云端「Build APK」Run `48648338566`（head `5b55941`）`conclusion=success`（静态自检 + release APK 构建 + artifact 上传均通过）。
- **待确认**：真机搜索无匹配时空态居中观感、清空关键词后列表与滚动位置恢复、TalkBack 空态播报未实测（沙箱无 GUI）。

---

## 第一百三十五轮：首页热搜分区标题对齐原版「热门搜索」（上一轮）

> 复核同源文案一致性：上游 `zh-cn.json:220 search_hot_search` 为「热门搜索」，移植版搜索页引导区标题（第 44 轮前后）已对齐该文案，设置开关也已改「显示热门搜索」，唯独首页 `HomeScreen.kt` 热搜分区标题仍简写为「热搜」，同一概念在同一 App 内出现两种写法。本轮改 1 个源码文件（`HomeScreen.kt` +4/-1，含 3 行出处注释），零新增依赖、未升级、未改锁文件，纯文案对齐：字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义/点击跳转/动效/数据源全部不变，不改搜索/音源导入使用全链路、路由、状态管理、播放内核、音源协议与 Glass 采样边界。

- **文案对齐**：首页热搜分区标题 `Text("热搜")` → `Text("热门搜索")`，与搜索页引导区标题、上游 i18n `search_hot_search` 完全一致；下游榜单/热搜列表、点击跳转 `navigator.push(Screen.Search(word))`、读屏语义、按压与列表动效一律不动。
- **UI / 动效 / 深色模式 / 响应式 / 可访问性 / 性能 / 功能**：字号 `title1`、颜色语义色、间距、布局、动画参数一律不变；无硬编码色；纯静态文案，无运行时开销；不改任何功能。上游首页其实无热搜区块（热搜仅在搜索页），移植版首页热搜为自身设计，本轮不新增/删除该区块，仅统一其标题用词，符合「沿用项目现有设计语言、保守低风险」默认策略。
- **功能差异对比结论**：对照上游 v1.9.4 全量设置键、歌曲菜单、音源导入使用与搜索全链路，功能层无新增低风险缺口；剩余差异（蓝牙歌词/云同步/自动主题/逐字歌词/明暗分设皮肤/首页横滑/抽屉位置/元数据写文件等）仍为内核/重依赖/架构大工程，按默认策略继续跳过。
- **轮次同步**：本会话开始时远端 `master` 已由前序执行推进到第 134 轮（`1a94d61`，含第 134 轮音源 chip 减弱动效降级），本地改动已 `git rebase` 到远端最新 HEAD 并在合并后重新验证，本轮顺延为第 135 轮。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0（改动后、rebase 后各一次）；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）改动后 `BUILD SUCCESSFUL in 1m 39s`、rebase 后 `BUILD SUCCESSFUL in 38s`（均 48 tasks），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `3b99129` 已推送 master，`git ls-remote` 校验远端 HEAD 一致 `3b99129a614affb5baca54f8dd92165c271a7675`；云端「Build APK」Run `48636251873`（head `3b99129`）`conclusion=success`（静态自检 + release APK 构建 + artifact 上传均通过）。
- **待确认**：真机首页「热门搜索」标题在窄屏/大字号下是否与下方榜单标题对齐、四字文案是否换行，未实测（沙箱无 GUI）。

---

## 第一百三十四轮：搜索页音源 chip 恢复滚动接入减弱动效降级（本次）

> 复核全站「减弱动效 / 前庭无障碍」覆盖一致性：`SearchScreen.kt` 的 `LaunchedEffect(selectedSource)` 在冷启动恢复上次搜索音源或用户点选 chip 时用 `sourceRowState.animateScrollToItem(idx)` 把选中项带入可视区。`animateScrollToItem` 是协程动画，**不受 Compose「动画时长缩放」影响**——系统开启「移除动画」时仍会逐帧滑动，与全站前庭无障碍约定冲突。同一仓库的 `PlayQueueScreen.kt`（定位当前歌）与 `PlayerScreen.kt`（歌词自动跟随）同类滚动均已用 `if (reduceMotion) scrollToItem else animateScrollToItem` 短路，唯独此处遗漏。本轮改 1 个源码文件（`SearchScreen.kt` +11/-1，含出处注释），零新增依赖、未升级、未改锁文件，不改音源恢复/切换逻辑、搜索算法/历史/热搜/音源导入使用全链路、路由、状态管理、播放内核、音源协议与 Glass 采样边界。

- **动效 / a11y**：在 Composable 作用域读取一次 `LocalReduceMotion.current`（compositionLocal 不能在 `LaunchedEffect` lambda 内读），减弱动效时改走瞬时 `scrollToItem(idx)`、否则保留 `animateScrollToItem(idx)`；选中项仍被带入可视区，无障碍语义不回退，仅去掉系统「移除动画」下不应残留的逐帧滑动。
- **UI / 深色模式 / 响应式 / 性能 / 功能**：字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义一律不变；无硬编码色；瞬时定位反而少一次逐帧调度，低端机更省；不改任何功能，纯交互降级一致性修复。
- **功能差异对比结论**：对照上游 v1.9.4 全量设置键、歌曲菜单（播放/稍后播放/加入/复制歌名/音乐源详情/清除缓存/不喜欢）、音源导入使用与搜索全链路，功能层无新增低风险缺口；剩余差异（蓝牙歌词/云同步/自动主题/逐字歌词/明暗分设皮肤/首页横滑/抽屉位置/随机清空已播放列表等）仍为内核/重依赖/架构大工程，按默认策略继续跳过。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 44s`（48 tasks，29 executed，19 from cache），`error:`/`e:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `973b700` 与文档同步提交后推送 master，`git ls-remote`/GitHub API 校验远端 HEAD 一致；云端「Build APK」Run `48624671479`（head `973b700b`）`conclusion=success`（静态自检 + release APK 均通过）。
- **待确认**：真机系统开启「移除动画」时音源 chip 恢复/切换是否瞬时到位、无障碍读屏表现未实测（沙箱无 GUI）。

---

## 第一百三十三轮：首页热搜榜排名数字固定宽度列，稳定热搜词对齐（本次）

> 复核首页热搜榜视觉对齐：移植版 `HomeScreen.kt` 热搜排名 `Text` 无显式宽度，1-9 单字符、10+ 双字符，前三名 `body1` 放大、其余 `body2`，导致右侧热搜词左边缘逐行错位、刷新后跳动。上游 `HotSearch.tsx` 为无序号 chip 流式布局、无排名数字，移植版排名列表为自身设计（v1.3.5 起），故保留其形态、仅修排版抖动。本轮改 1 个源码文件（`HomeScreen.kt` +9/-0），零新增依赖、未升级、未改锁文件，不改点击/跳转/读屏/动效、热搜数据源与 ViewModel，不改搜索/音源导入使用全链路、路由、状态管理、播放内核、音源协议与 Glass 采样边界。

- **排版对齐**：排名 `Text` 加 `Modifier.widthIn(min = 24.dp)` + `TextAlign.End` + `maxLines = 1`——固定最小对齐列、数字右端贴齐、防大字号换行；热搜词 `weight(1f)` 起点恒定。用 `widthIn` 而非固定宽度，放大字号时两位数排名可撑开不截断。保留前三名主色/字号放大层级与全部交互逻辑。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义一律不变；颜色走 `MiuixTheme.colorScheme` 语义色；`widthIn`/`TextAlign` 为静态排版参数，无运行时开销。
- **轮次同步**：本会话本地快照原停留第 130 轮，远端已推进到第 132 轮（第 131 轮评论下拉刷新、第 132 轮联想 trim）；本地改动已 rebase 到远端最新 HEAD `e7f9d25` 并在合并后重新验证，本轮顺延为第 133 轮，commit `cf4043f`。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）改动后 `BUILD SUCCESSFUL in 1m 4s`（8 executed）、rebase 后 `BUILD SUCCESSFUL in 41s`（9 executed，合并远端第 131/132 轮改动），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `cf4043f` 已推送 master，`git ls-remote` 校验远端 HEAD 一致 `cf4043f97a6673b64322310031b907e4088e5c4c`，工作区干净、凭证已清理。云端「Build APK」Run `48614987775`（head `cf4043f`）已触发（结论以 Actions 页面为准）。
- **待确认**：真机 1-9/10+ 名混排时热搜词起点是否整齐、刷新后是否还有跳动、大字号下两位数排名是否完整显示、深色/Monet 对比度均未实测（沙箱无 GUI）。

---

## 第一百三十二轮：搜索联想查询 trim 输入对齐原版 onChangeText（上一轮）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `src/screens/Home/Views/Search/HeaderBar/SearchInput.tsx:41`（`onChangeText(text.trim())`，联想查询用 trim 后文本）：移植版 `SearchViewModel.suggest` 此前直接用原始输入文本查联想，用户从聊天/网页复制带首尾空格的关键词时命中不到联想词。本轮改 1 个源码文件（`SearchViewModel.kt` +7/-2，含出处注释），零新增依赖、未升级、未改锁文件，不改搜索算法/历史/热搜/音源导入使用全链路、路由、状态管理、播放内核、音源协议与 Glass 采样边界。

- **交互对齐**：`suggest` 内 `val keyword = text.trim()`，空白判断与 `getSearchTips(keyword, ...)` 均用 trim 后词；输入框显示文本（`textFieldState`）与提交路径 `submitSearch()`（用原始 text）完全不动，250ms 防抖 / 代次号守卫 / kw 联想源 / 联想限高滚动逐字保留。仅规范化联想查询词，正常无空格文本行为零变化。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义一律不变；颜色走 `MiuixTheme.colorScheme` 语义色；`trim()` 为 O(n) 标准库 API、仅输入变化时执行一次，无新增协程/网络/监听，性能影响可忽略。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0；括号平衡 `()164/164`、`{}86/86`；Python 复刻联想 trim 6 组断言 ALL PASS；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 37s`（48 tasks，29 executed，19 from cache），`compileReleaseKotlin --rerun-tasks` `BUILD SUCCESSFUL in 30s`（6 tasks 全 executed），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `86605bf` 已推送 master，GitHub API 校验远端 HEAD 一致 `86605bf12f4e8af35d147c48c67914305da1c5d1`；工作区干净、凭证已清理。云端「Build APK」Run `48428411981`（head `86605bf`）`conclusion=success`（静态自检 + release APK 构建均通过）。
- **待确认**：真机带空格粘贴关键词的联想命中、各输入法空格处理未实测（沙箱无 GUI）；提交路径仍用原始文本（对齐上游 onSubmitEditing 传原文），仅联想查询 trim。

---

## 第一百三十一轮：评论列表接入下拉刷新对齐原版 RefreshControl（上一轮）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `src/screens/Comment/components/List.tsx`（评论 `FlatList` 挂 `RefreshControl`：`refreshing=status=='refreshing'`、`onRefresh` 重拉第一页）：移植版评论页此前只有右上角 `CommentRefreshButton`，列表本身无下拉刷新手势，而 `CommentViewModel.refresh()`（跳过同曲守卫、重置分页、并发重拉热评/最新两 Tab 第一页）与公共 `PullRefresh` 组件均已就绪。本轮改 1 个源码文件（`CommentScreen.kt` +43/-29，含 1 行 import 与出处/意图注释），零新增依赖、未升级、未改锁文件，不改 ViewModel/数据/播放/路由/状态管理/音源协议与 Glass 采样边界。

- **交互对齐**：在评论有内容的 `else` 分支用公共 `PullRefresh`（material3 `PullToRefreshBox`，零新增依赖，指示器接全站 Miuix 主题）包裹既有 `LazyColumn`，`isRefreshing=viewModel.loading`、`onRefresh={ viewModel.refresh() }`——与右上角刷新键同一条已就绪路径，等价于上游下拉重拉第一页。加载中/错误/空态三个分支各有专门提示，不在其上叠加下拉手势，保持既有观感与语义；`LazyColumn` 内部 `items`/`LoadMoreButton`/`RetryHint`/底部留白逐字保留。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：字号/颜色/间距/圆角/阴影/布局/读屏语义一律不变；指示器配色走 `MiuixTheme.colorScheme`（surface 容器 + primary 图标），深浅色与 Monet 取色自适应无硬编码色；下拉旋转/回弹由 Material3 内部动画驱动，遵循系统动画时长缩放与 `LocalReduceMotion` 静帧，无新增逐帧调度、未触碰 `Motion.kt` 与 Glass 采样边界；`fillMaxSize` 占满外层 Box，滚动与下拉手势由容器协调；无新协程/网络/监听，性能影响可忽略。
- **验证**：`python3 scripts/selfcheck.py` 退出码 0；括号平衡；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 41s`（48 tasks，29 executed，19 from cache），`error:` 计数 0，产物 19MB，CommentScreen 编译产物存在。
- **提交与推送**：源码 commit `33a0195` 已推送 master，GitHub API 校验远端 HEAD 一致 `33a019556fbe60c3f7de29c5ef775ec840467197`；工作区干净、凭证已清理。云端「Build APK」Run `48416778072`（head `33a0195`）`conclusion=success`，静态自检与 release APK 构建均在云端通过。
- **待确认**：真机下拉刷新手势、与列表滚动/加载更多的手势竞态、指示器深浅色观感未实测（沙箱无 GUI）；`isRefreshing` 用统一 `loading`（ViewModel 无独立 refreshing 状态），极端竞态下与上游客观略有差异，属保守降级。

---

## 第一百二十九轮：搜索历史上限注释对齐实现并提取具名常量

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `src/store/search/action.ts:53`（`addHistoryWord` 历史上限 15 条）：移植版 `SearchViewModel.recordHistory` 用 `.take(15)` 实现一致，但 4 处注释误写「最多 30 条」，会误导维护者。本轮改 2 个源码文件（`SearchViewModel.kt` +8/-2、`SearchScreen.kt` +3/-3），零新增依赖、未升级、未改锁文件，不改搜索算法/历史落盘/音源导入使用全链路、路由、状态管理、播放内核、音源协议与 Glass 采样边界。

- **注释对齐 + 单一真相来源**：提取 `const val SEARCH_HISTORY_LIMIT = 15`，`recordHistory` 的 `.take(15)` 改用该常量，字段 KDoc 与 3 处 UI 注释「30 条」→「15 条」，UI 注释一处指向 `take(SEARCH_HISTORY_LIMIT)` 明示来源；`SearchScreen.kt` 与 ViewModel 同包可直接引用、无新增 import。消除注释与实现的偏差并防止再次漂移。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：纯注释/常量改动，历史上限数值仍 15、去重/置顶/落盘逻辑逐字不变；字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义一律不变；颜色走 `MiuixTheme.colorScheme` 语义色；`const val` 编译期内联、零运行时开销。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 38s`（48 tasks，29 executed，19 from cache），`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `207bec1` 已推送 master，`git ls-remote` 与 GitHub API 双通道校验远端 HEAD 一致 `207bec1846c524f353deefded98f88e73162b436`，工作区干净、凭证已清理。云端「Build APK」Run `48395581868`（head `207bec1`）触发时 `in_progress`（本地构建已成功为主要保证）。
- **待确认**：真机搜索历史满 15 条时列表滚动/长按删除/深色与读屏观感未实测（沙箱无 GUI）；云端 Run 最终 `conclusion` 以 Actions 页面为准。

---

## 第一百二十八轮：在线导入提交后收起软键盘，避免遮挡错误回显（上一轮）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `ScriptImportOnline.tsx:82-106 handleImport`：成功即 `setVisible(false)` 关窗、失败用 `toast`（浮层不被软键盘遮挡）提示；移植版 `SourceScreen.kt` 失败时保留弹窗并在输入框下方就地回显 `urlImportError`，此前提交未收键盘会挡住错误原因。本轮改 1 个源码文件（`SourceScreen.kt` +8/-0），零新增依赖、未升级、未改锁文件，不改音源导入/使用与搜索全链路、路由、状态管理、播放内核、音源协议、Glass 采样边界。

- **交互对齐**：新增 `LocalSoftwareKeyboardController.current`（Compose Foundation 既有 API），在「导入」按钮 `onClick` 提交前调用 `keyboardController?.hide()`，与上一轮搜索页 `submitSearch` 的 `hide()` 同类交互保持一致，让失败回显/成功状态提交后立即可见。`hide()` 幂等、失败静默、只影响键盘显隐；弹窗自动聚焦、URL 校验、9MB 大小/20 源上限、失败保留 URL 重试、安全警示文案一律不变。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义一律不变；颜色走 `MiuixTheme.colorScheme` 语义色，深浅色与 Monet 取色自适应无硬编码色；无新增动画/协程/I/O/监听，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 30s`（48 tasks，29 executed，19 from cache），产物 19MB。
- **提交与推送**：源码 commit `8921f66`、文档 commit `484bb2b` 均已推送 master，远端 HEAD 校验一致 `484bb2b`，工作区干净、凭证已清理。云端「Build APK」：Run `48382593761`（head `8921f66`）首次 `failure`（插件解析阶段 `org.jetbrains.kotlin.plugin.compose:2.4.21` 未解析到，非源码编译错误、与改动无关），同一源码由文档 commit 触发的 Run `48382763647`（head `484bb2b`）重跑 `completed success`，确认首次为插件仓库瞬时故障。
- **待确认**：真机各输入法下 `hide()` 收键盘时机、失败回显可见性未实测（沙箱无 GUI）；部分第三方输入法可能不响应 `hide()`（Compose 已知限制，失败静默，用户仍可手动收键盘）。

---

## 第一百二十七轮：提交搜索后收起软键盘对齐原版 blur（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `Search/index.tsx:85-92 handleSearch` 提交后 `headerBarRef.blur()` 收起软键盘，移植版 `SearchScreen.kt` 四条提交路径此前均无收键盘处理，提交后软键盘继续遮挡结果。本轮改 1 个源码文件（`SearchScreen.kt` +14/-0），零新增依赖、未升级、未改锁文件，不改搜索算法/联想/历史/音源链路/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **交互对齐**：新增 `LocalSoftwareKeyboardController.current`（Compose Foundation 既有 API），在 `submitSearch()`（右侧按钮 + 软键盘搜索键共用）、联想词、热词、历史词四处 `onClick` 提交前统一 `keyboardController?.hide()`，与上游统一回调 `handleSearch` 的 `blur()` 语义等价。`initialKeyword` 外部跳入自动搜索键盘未弹出，不处理。`hide()` 幂等、失败静默、只影响键盘显隐，不改输入文本与焦点归属；与上一轮 `ImeAction.Search` 天然衔接。
- **UI / 动效 / 深色模式 / 响应式 / 性能 / a11y**：字号/颜色/间距/圆角/阴影/布局/动画参数/读屏语义一律不变；颜色走 `MiuixTheme` 语义色，深浅色与 Monet 取色自适应无硬编码色；无新增动画/协程/I/O/监听，性能影响可忽略；提交后结果不再被键盘遮挡（小屏/大字号改善明显）。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 50s`（`compileReleaseKotlin` 实跑），退出码 0、`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `33c758f`（推送结果与远端 SHA 校验见本轮交付报告 `reports/round127/`）。
- **待确认**：真机各输入法下 `hide()` 收键盘时机、与联想退场动画叠加观感未实测（沙箱无 GUI）；部分第三方输入法可能不响应 `hide()`（Compose 已知限制，失败静默）。

---

## 第一百二十六轮：搜索联想下拉限高+滚动对齐原版 maxHeight（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `SearchTipList/index.tsx styles.container.maxHeight='80%'` + `List.tsx` 可滚动 `FlatList`，移植版搜索联想此前是无上限 `Column`，词多时会无限撑高、把下方热搜/历史/结果挤出屏幕。本轮改 1 个源码文件（`SearchScreen.kt` +36/-18），零新增依赖、未升级、未改锁文件，不改点击回调/词条内容/ViewModel/搜索算法/联想数据源/音源链路/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **响应式/UI**：给联想词外层加 `heightIn(max=320.dp)` + `verticalScroll`，「收起联想」移出滚动区常驻可点；词少时观感零变化，词多时滚动不挤占下方内容。320.dp 为局部保守上限（约 6~7 行），避免引入 `BoxWithConstraints` 百分比测量。
- **动效/深色/响应式/性能/可访问性**：动效参数、语义色深浅自适应、读屏语义一律不变；滚动为系统手势无逐帧动画，与 `LocalReduceMotion` 静帧一致；词条 48dp 热区与 `contentDescription` 保留；无新协程/I/O/监听，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 19s`（`compileReleaseKotlin` 实跑），退出码 0、`error:` 计数 0，产物 19MB。
- **提交与推送**：源码 commit `acf0177` 待推送 master（推送结果与远端 SHA 校验见本轮交付报告 `reports/round126/06_commit_push.md`）。
- **待确认**：真机长联想列表滚动手感与垂落入场动画叠加观感未验证（沙箱无 GUI）。

---

## 第一百二十五轮：搜索框软键盘搜索键对齐原版 onSubmitEditing（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `SearchInput.tsx:62 onSubmitEditing`，移植版搜索框此前只能点右侧按钮、按软键盘搜索/回车键无反应。本轮改 1 个源码文件（`SearchScreen.kt` +25/-9），零新增依赖、未升级、未改锁文件，不改搜索算法/联想/历史/音源链路/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **交互对齐**：抽出 `submitSearch()` 局部函数供右侧按钮与软键盘搜索键共用；`TextField` 补 `keyboardOptions(imeAction=Search)`（IME 显示搜索图标键）与 `onKeyboardAction = KeyboardActionHandler { submitSearch() }`。非空白词先收起联想再走同一个 `viewModel.search` 链路（内含确认即记历史 + 版本锁），空白词不搜索，与原版 `handleSubmit → handleSearch` 行为等价。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：字号/颜色/间距/圆角/阴影/布局/动画参数/交互回调一律不变；颜色走 `MiuixTheme` 语义色，深浅色与 Monet 取色自适应无硬编码色；无新增动画/协程/I/O/监听，`submitSearch()` 仅用户显式触发时执行，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）基线 `BUILD SUCCESSFUL in 38s`、最终 `BUILD SUCCESSFUL in 1m 7s`（`compileReleaseKotlin` 实跑），退出码 0、`error:` 计数 0。
- **提交与推送**：源码 commit `f4af580` 已推送 master（git push 前 5 次 502、第 6 次成功，`74cc300..f4af580`），远端/本地 SHA 经 `git ls-remote` 与 GitHub API 双通道校验一致；凭证已清理无泄露。
- **待确认**：真机各输入法下软键盘「搜索」键的 IME 图标与触发、与联想下拉手势共存未验证（沙箱无 GUI）。

---

## 第一百二十四轮：搜索类型标签「音乐」→「歌曲」对齐上游（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 在「音源导入 / 音源使用 / 搜索」范围内逐项复核：上游 `src/lang/zh-cn.json:221/222` 定义 `search_type_music="歌曲"`、`search_type_songlist="歌单"`（`en-us` Song/Playlist、`zh-tw` 歌曲/歌單），移植版 `SearchScreen.kt:274` 搜索类型切换标签却写作「音乐」，注释也自述「对应原版 音乐/歌单」与上游不符。本轮改 1 个源码文件（`SearchScreen.kt`），零新增依赖、未升级、未改锁文件，不改路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **文案对齐**：`SearchType.MUSIC` 标签「音乐」→「歌曲」，与上游 `search_type_music` 逐字一致；「歌单」标签本就正确保持不变。同步修正出处注释（标明 `zh-cn.json:221/222` 与上、下、繁三语文案）。`FilterChip` 结构、选中态主色胶囊、点击 `viewModel.setType(type)`、`SearchType` 枚举与 `setType` 持久化逻辑全部零改动；老用户除标签两字外观感零变化。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：字号/颜色/间距/圆角/阴影/布局/动画参数/交互回调一律不变；颜色走 `MiuixTheme` 语义色与全站 `FilterChip`，深浅色与 Monet 取色自适应无硬编码色；无新增动画、无逐帧调度、无新协程/I/O/监听，性能影响可忽略。纯 UI 文案改动，不触碰数据解析、搜索算法、音源链路与播放器。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 24s`（48 tasks，9 executed，39 up-to-date），退出码 0、`error:` 计数 0，产物正常。
- **待确认**：真机标签观感与窄屏下两个胶囊的排布未验证（沙箱无 GUI）。

---

## 第一百二十三轮：评论正文/用户名可复制 + 折叠层级间距（本次）

> 承接前几轮评论模块改动后，对上游 `lyswhut/lx-music-mobile` v1.9.4 逐字复核：`CommentText.tsx:39/47` 的正文、`CommentFloor.tsx:73` 的用户名均带 `selectable`（长按可复制），楼中楼每条回复递归复用同一 `CommentText`；移植版 `CommentScreen.kt` 无选中能力，用户只能截图复制。本轮改 1 个源码文件（`CommentScreen.kt` +57/-35，含出处/意图注释），零新增依赖、未升级、未改锁文件，不改评论数据/ViewModel/SDK 桥/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能对齐**：主评论用户名、主评论正文（折叠/展开同一分支）、楼中楼回复整行分别包 `androidx.compose.foundation.text.selection.SelectionContainer`（Compose Foundation 既有 API），用户可长按选中并复制评论文字/昵称。展开/收起键仍在容器外独立点击，截断算法与 Score 计算零改动；无选中需求时视觉零变化。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：按上游 `CommentText.tsx:53` toggle `marginTop=15` 的层级意图，在两处折叠按钮前补 6dp 静态间距（全站 ItemGap 一半的保守折中，不照搬 15dp，避免窄屏过度留白）；字号/颜色/圆角/阴影/布局结构/动画参数/交互回调一律不变；颜色走 `MiuixTheme` 语义色，深浅色与 Monet 取色自适应无硬编码色；`SelectionContainer` 不触发布局重排，只挂选择语义与手势，无新协程/新 I/O/新监听/逐帧调度，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 2m 10s`（48 tasks，28 executed，19 from cache，1 up-to-date），退出码 0，`error:` 计数 0，产物 19MB；云端「Build APK」Run `48141342029`（head `31445dea`）`conclusion=success`。
- **待确认**：真机长按选中与 LazyColumn 滚动的手势共存、系统复制菜单样式、6dp 间距在 1.5x 大字号下的观感未验证（沙箱无 GUI）。

---

## 第一百二十二轮：评论元信息文案对齐原版 + 点赞数读屏语义（本次）

> 承接第一百二十一轮（深层楼中楼递归）后对评论卡片元信息的逐字核对。对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `CommentFloor.tsx:70-78` 与 `zh-cn.json:133`：上游属地走 `t('location', { location })` = **「来自{location}」**，且点赞数行由 `Icon(thumbs-up) + Text(likedCount)` 组成。移植版 `CommentScreen.kt` 侧：属地此前只显示裸值（如「上海」），缺「来自」前缀；点赞数 `Row` 的图标 `contentDescription = null`、整行无语义，读屏只会把 `formatCount` 的结果当孤立数字念出（如「1.2k」），用户不知含义。本轮改 1 个源码文件（`CommentScreen.kt` +15/-3，含出处/意图注释），零新增依赖、未升级、未改锁文件，不改评论数据/ViewModel/SDK 桥/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能/文案对齐**：属地由 `append(it)` 改为 `append("来自").append(it)`，与上游 `location: "来自{location}"` 逐字一致（如「上海」→「来自上海」）；属地为空时零渲染变化。两处均带 `maxLines=1` + 省略，长属地/长文案不撑破行高。
- **可访问性**：点赞数 `Row` 补 `Modifier.semantics(mergeDescendants = true) { contentDescription = "点赞 ${formatCount(likedCount)}" }`，让图标与数字合并为单一读屏节点、只播报一次「点赞 N」，消除此前孤立数字念读；图标仍 `contentDescription=null`（装饰性），视觉零变化。`semantics`/`contentDescription` 均为文件既有 import，零新增符号。
- **UI / 动效 / 深色模式 / 响应式 / 性能**：字号/颜色/间距/圆角/阴影/布局/动画参数/交互回调一律不变；颜色取 `MiuixTheme.colorScheme.onSurfaceVariantSummary`，深浅色与 Monet 取色自适应无硬编码色；无新增动画、无逐帧调度、无新协程/I/O/监听，性能影响可忽略。纯 UI 文案 + a11y 语义层，不改任何数据解析（`BuiltinSdkBridge.parseCommentItem` 的 `location`/`likedCount` 字段原样）、不碰播放与音源链路。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）改动前基线 `BUILD SUCCESSFUL in 1m 22s`、最终代码 `BUILD SUCCESSFUL in 42s`（48 tasks，8 executed，`compileReleaseKotlin` 实跑通过），退出码 0、`error:` 计数 0，产物 19MB；云端构建由推送 master 触发的 GitHub Actions 验证。
- **待确认**：真机 TalkBack 对「点赞 N」播报与属地「来自」前缀的观感、窄屏/大字号下「时间 · 来自属地」单行省略效果未验证（沙箱无 GUI）。

---

## 第一百二十一轮：深层楼中楼回复递归渲染（本次）

> 承接第一百二十轮（楼中楼回复配图）留下的后续项。对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `CommentFloor.tsx:34-48`：上游对 `comment.reply` 每条递归 `<CommentFloor>`，任意深度回复均可见；移植版 SDK 桥 `BuiltinSdkBridge.parseCommentItem` 已递归解析 `reply.reply`，但 UI 层只渲染第一层，深层回复数据全部被丢弃。本轮改 1 个源码文件（`CommentScreen.kt` +58/-29，净 +29 行，含出处注释），零新增依赖、未升级、未改锁文件，不改评论数据/ViewModel/SDK 桥/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能对齐**：抽出公共 `@Composable ReplyList(replies, depth)`，主评论与每层深层回复共用原有「默认 3 条 + 查看全部 N 条回复 / 收起回复」；`ReplyItem(reply, depth)` 在配图之后递归渲染 `reply.reply`，逐层再缩进 12dp（`Dimens.PageH`）与上层回复文字对齐。新增 `MAX_REPLY_LEVELS=3` 限制病态深度（第一层 + 两层嵌套）；无更深层回复时零节点，老用户观感零变化。
- **UI / 动效 / 可访问性 / 性能**：字号/颜色/间距/圆角/阴影/动画参数/交互回调一律不变；颜色走 `MiuixTheme` 语义色与 `Dimens` 记号，深浅色与 Monet 取色自适应无硬编码色；展开/收起沿用全站 `TextActionButton`（48dp 热区、按压缩放、`Role.Button` 读屏语义、`LocalReduceMotion` 静帧），只动 transform 不触发布局；无新协程/新 I/O/新监听，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 34s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过），退出码 0、`error:` 计数 0，产物 19MB。
- **待确认**：3 层嵌套的逐层缩进在窄屏 / 大字号下观感、深层回复展开的读屏播报未做真机验证（沙箱无 GUI）；上游无深度上限而本轮设 3 层上限（保守性能折中，可按需上调常量）；深层回复沿用「默认 3 条 + 展开」而非上游全量展开。

---

## 第一百二十轮：楼中楼回复配图渲染补齐上游递归 images 展示（本次）

> 承接第一百一十九轮（主评论配图渲染）留下的后续项。对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `CommentFloor.tsx:34-48,84-94`——上游对 `comment.reply` 递归调用 `CommentFloor`，因此每条楼中楼回复同样渲染 `comment.images`；移植版 SDK 桥 `BuiltinSdkBridge.kt:658-690` 的 `parseCommentItem` 已递归解析回复的 `images`，`Comment` 模型字段已存在，但 `CommentScreen.kt` 的 `ReplyItem` 只渲染文字，带图回复对用户不可见。本轮改 1 个源码文件（`CommentScreen.kt` +16/-0，含 7 行出处/意图注释），零新增依赖、未升级、未改锁文件，不改评论数据、ViewModel、SDK 桥、路由、状态管理、播放内核、音源协议与 Glass 采样边界。

- **功能对齐**：`ReplyItem` 在折叠/展开键之后按 `reply.images` 逐张渲染 `CommentPicture`（复用主评论同一组件）：默认「显示图片」虚线占位、点击后才加载（省流量，对齐上游 `CommentImage.tsx`）、按原始宽高比 `ContentScale.Fit` 等比缩放、最大高度 260dp；仅用 `Modifier.padding(start = 12.dp)` 与回复文字缩进对齐，避免在 `Row` 中使用 `fillMaxWidth` 撑破父容器。无图回复不渲染任何节点，老用户观感零变化。
- **UI / 动效 / 可访问性 / 性能**：不改字号/颜色/间距/圆角/阴影/布局结构/交互回调；颜色全部取 `MiuixTheme.colorScheme.onSurfaceVariantSummary` 与 `Dimens` 语义记号，深浅色与 Monet 取色自适应无硬编码色；动效仅 `CommentPicture` 既有 alpha 淡入（`MotionIconFadeMs` 180ms）+ `LocalReduceMotion` 静帧，不触发布局；占位与图片带 `Role.Button` 读屏语义与 `contentDescription`，热区 ≥48dp；复用封面 LRU 缓存与并发上限，点击前不发请求，无新协程/新监听，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 35s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过），退出码 0、`error:` 计数 0，产物 19MB。
- **待确认**：真机观感（回复内配图与文字缩进、虚线占位对比度、Monet 深浅色）未验证（沙箱无 GUI）；上游递归渲染更深层的 `reply.reply`（移植版 `ReplyItem` 仍未递归），本轮聚焦已解析且高频的 `reply.images`，列为后续建议；部分音源图片防盗链可能加载失败（沿用「点击重试」占位）。

---

## 第一百一十八轮：音频卸载说明补齐上游关键恢复指引（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `zh-cn.json:349`（`setting_play_audio_offload_tip`）：上游 v1.9.3 后默认关闭音频卸载，并明确告知用户遇到「音频加载出错 / 无法完整播放」时**关闭该选项后需完全重启应用再试**。移植版 `SettingScreen.kt`「启用音频卸载」开关的 summary 此前只说明副作用与「默认关闭」，缺失该恢复指引（`PlayerRepository.kt:183` 注释记录了上游提示但 UI 未呈现）。本轮改 1 个源码文件（+6/-1，含 4 行出处注释），零新增依赖、未升级、未改锁文件，不改任何开关读写/播放器下发/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能/文案对齐**：summary 由「…默认关闭（对齐原版 v1.9.2）」补为「…遇此问题请关闭并重启应用，默认关闭（对齐原版 v1.9.2）」。保留上游唯一可操作的恢复路径（关闭 + 重启，因切换 offload 需重建音频渲染器）。不复刻上游含 `\n\n` 的完整长文案：Miuix `SwitchPreference` 的 summary 走 `BasicComponent` 单行显示，硬换行可能显示异常/截断；改为单行精简表述，长度 65 字仍在设置页 summary 常规可读范围。
- **UI / 动效 / 可访问性 / 性能**：纯文案字面量替换，不改字号/颜色/间距/圆角/阴影/布局/动画参数/交互回调；沿用 Miuix 主题语义色，深浅色与 Monet 取色下无硬编码色；`SwitchPreference` 自带读屏语义，新文案可完整播报，未改 semantics/热区；无新协程/新 I/O/新监听/逐帧调度，性能影响可忽略。
- **对比结论**：上游 v1.9.4 设置键差集中 `alwaysKeepStatusbarHeight`（Miuix Scaffold 默认 `systemBars() union displayCutout()` 已满足）、`useSystemFileSelector`（移植版全面走 SAF）为等价实现；`toggle_source_failed` 与移植版播放器错误提示场景不同（手动换源 vs 自动取链）不套用；`source_alias_all`「聚合大会」因上游应用逻辑已整体注释、当前版本未启用，依据不足不改；其余为高风险（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/抽屉位置/音源更新弹窗/随机清空已播放列表）或有意取舍，功能层无新增低风险缺口。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 39s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过），复核 `error:` 计数 0，产物 19MB。
- **待确认**：65 字新文案在窄屏/1.5x 大字号下的完整显示、读屏播报、深色/Monet 主题观感未做真机验证（沙箱无 GUI）；高风险差异按默认策略继续跳过。

---

## 第一百一十七轮：音源数量 UI 计数对齐仓库常量（本次）

> 承接第一百一十六轮（ViewModel 侧 3 处写死的「20」已统一到 `ApiSourceRepository.MAX_COUNT`）后的全项目排查，定位到音源管理页 UI 最后一处遗漏：`SourceScreen.kt:268`「自定义音源（x/20）」仍把上限写死。本轮改 1 个源码文件（+8/-1，含 1 条 import 与说明注释），零新增依赖、未升级、未改锁文件，不改任何判断分支与 ViewModel/仓库/引擎/播放内核/路由/状态管理结构/Glass 采样边界。

- **功能/文案对齐**：分母由写死的 `20` 改为 `ApiSourceRepository.MAX_COUNT` 插值，与 ViewModel 的导入拦截判断、`MAX_COUNT_TIP` 提示文案同源；数值仍为 20，显示逐字不变（老用户零突变）。这是维护性/一致性收敛，消除「调整上限后 UI 分母失真」的隐患。
- **UI / 动效 / 可访问性 / 性能**：纯等值字面量替换，不改字号/颜色/间距/圆角/阴影/布局结构/动画参数/交互回调；读屏语义、48dp 热区、减弱动效静帧等全站约定零改动；无新协程/新 I/O/新监听，性能影响可忽略；深浅色与 Monet 取色下无硬编码色。
- **对比结论**：对照上游 `lyswhut/lx-music-mobile` v1.9.4 音源导入/使用/搜索全链路与 `zh-cn.json` 520 项文案，`user_api_readme`「源编写说明：」、`user_api_note`、`user_api_remove_tip`、`user_api_empty` 等移植版均已逐字对齐或为已记录的本地化取舍（示例 URL 占位、更新提示短标签、示例空态文案），功能层未发现新的低风险缺口。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 55s`（48 tasks，29 executed），退出码 0、`error:` 计数 0。
- **待确认**：真机观感未验证（沙箱无 GUI）；高风险差异（蓝牙歌词/云同步/自动主题/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑等）按默认策略继续跳过。

---

## 第一百一十六轮：音源数量上限提示对齐原版完整文案（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `UserApiEditModal/ImportBtn.tsx:36` 与 `lang/zh-cn.json:490`（`user_api_max_tip` = "最多只能同时存在 20 个源哦🤪\n想要继续导入的话，请先移除一些旧的源腾出位置吧"），定位到移植版 `SourceViewModel.kt` 把上限提示缩为单行「最多只能添加 20 个自定义音源」，用户看不到「先移除旧源腾位置」的后续指引；且 5 处上限提示中 3 处把「20」写死、与 `ApiSourceRepository.MAX_COUNT` 脱钩。本轮改 1 个源码文件（`SourceViewModel.kt` +15/-4），零新增依赖/未升级/未改锁文件，不改导入/导出/删除/切换任何判断分支与仓库/引擎/播放/路由/状态管理结构/Glass 采样边界。

- **功能/文案对齐**：companion 新增 `MAX_COUNT_TIP`（用 `MAX_COUNT` 插值的两行完整文案，逐字对齐上游），网络导入前置拦截（`importFromUrl`）与文件导入前置拦截（`importFromFile`）的 `setStatus` 改用该常量——页尾 `statusMessage` 为 `maxLines=2` 恰容纳两行、在线导入弹窗错误回显无行数限制，用户能看到原版完整指引；3 处并发兜底校验（`throw IllegalStateException`）的「20」改为 `MAX_COUNT` 插值，保持单行简短（会被 catch 包成「导入失败：…」），消除与常量脱钩的维护隐患。老用户除上限提示更完整外零突变。
- **UI / 动效 / 可访问性 / 性能**：纯文案字面量与等值常量替换，不改字号/颜色/间距/圆角/阴影/布局结构/动画参数/交互回调；新增文案沿用 `liveRegion=Polite` 读屏语义（页尾与弹窗回显 Text 均已具备）；无新协程/新 I/O/新监听，性能影响可忽略；深浅色与 Monet 取色下无硬编码色。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）基线 `BUILD SUCCESSFUL in 54s`（48 tasks，3 executed），改动后 `BUILD SUCCESSFUL in 1m 8s`（48 tasks，8 executed，`compileReleaseKotlin` 实跑通过），两次退出码 0、`error:` 计数 0，产物 19MB。
- **待确认**：两行 emoji 文案在窄屏/1.5x 大字号下页尾 `maxLines=2` 是否完整不截断、在线导入弹窗内回显观感、读屏播报时机未做真机验证（沙箱无 GUI）；此前有意保留的本地化取舍（示例 URL 占位、音源卡「更新提示」短标签）维持不变；其余高风险差异按默认策略继续跳过。

---

## 第一百一十五轮：音源操作结果提示对齐原版 toast 自动淡出（本次）

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `UserApiEditModal/action.ts:5,9`（导入成功/失败用 `toast(...)`，约 3.5s 自动消失），定位到移植版音源页 `SourceViewModel.setStatus()` 把结果写进页尾 `statusMessage` 后无任何自动清除（仅 `switchSource` 成功分支清空），"导入成功：X""导出成功""已删除"等提示永久挂在页尾遮挡列表，与上游瞬时反馈语义不符（源码 `:44` 注释自称"瞬时闪现"与实现不符）。本轮改 1 个源码文件（`SourceViewModel.kt` +25/-5），零新增依赖/未升级/未改锁文件，不改导入/导出/删除/切换业务逻辑与仓库/引擎/播放/路由/状态管理结构/Glass 采样边界。

- **功能**：`setStatus` 内统一加自动消失——结果态 3s 后清空 `statusMessage`（常量 `STATUS_AUTO_DISMISS_MS=3000L` 收在 companion，对齐上游 toast LONG），`statusSeq` 序号防上一条延时任务误清新提示；"正在初始化/下载/读取/导出…"过程态显式 `persistent=true` 保持常驻至被最终结果替换；`message=null` 直接清空不启动定时器（与改动前一致）。老用户除"提示不再永久挂页尾"外零突变。
- **UI / 动效 / 可访问性 / 性能**：无新增动画，清空时复用 `SourceScreen.kt` 既有 `AnimatedVisibility` + `fadeOut(tween(MotionFastMs))` 自然淡出（减弱动效静帧），只动 alpha、不触发布局；保留 `liveRegion=Polite` 读屏语义；每次结果态仅一条 `delay(3000)` 轻量协程（序号比较、无轮询/逐帧），频率极低、开销可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 1m 54s`（48 tasks，10 executed，`compileReleaseKotlin` 实跑通过），复核退出码 0、`error:` 计数 0，产物 19.7MB。
- **待确认**：3s 停留真机观感、读屏播报时机、seq 防串扰在多操作连续触发下的表现、无弹窗回显的失败提示 3s 是否足够（上游同为短 toast）；音源更新弹窗检查（上游走原生桥，高风险）按默认策略跳过；其余高风险差异维持跳过。

---

## 第一百一十四轮：音源/搜索文案对齐原版 + 动效时长记号统一（本次）

> 逐项对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `zh-cn.json` 与 `src/screens/Home/Views/Search/BlankView/{HotSearch.tsx:62,HistorySearch.tsx:82}`、`Setting/settings/Basic/UserApiEditModal/ScriptImportOnline.tsx:29,117`，定位到用户最直接的「搜索」「音源导入」两块仍有 6 处中文文案与上游原文不一致。改 5 个源码文件（+23/-14），全部为文案字面量或等值记号替换，零新增依赖、未升级、未改锁文件，不改 ViewModel/仓库/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能/文案对齐**：搜索引导页标题「热搜」→「热门搜索」（`search_hot_search:220`）、「搜索历史」→「历史搜索」（`search_history_search:219`）；设置开关「显示热搜」→「显示热门搜索」（`:370`）、「显示搜索历史」→「显示历史搜索记录」（`:369`）；音源页「网络导入」按钮与同名弹窗标题→「在线导入」（`user_api_btn_import_online:482`）。各改动处加一行上游出处注释，便于后续维护核对。
- **动效/记号**：`PlayerScreen.kt`（提示条淡入/上浮、缓冲态淡入淡出、歌词定位线/回中按钮入场共 6 处）与 `TrackCover.kt`（封面淡入 1 处）的硬编码 `180` 统一为既有 `MotionIconFadeMs`（值恒为 180，纯记号替换、零数值与视觉变化，覆盖第 69 轮未及处）；TrackCover 补 1 条 `MotionIconFadeMs` import。
- **UI/动效/可访问性/性能**：文案长度变化均在单行标题/开关内，不触发布局重排；字号/颜色/间距/动画参数/交互回调一律不变；减弱动效静帧、48dp 热区、读屏语义等全站约定零改动；无新协程/新 I/O，性能影响可忽略。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0，`--offline`）`BUILD SUCCESSFUL in 2m 26s`（48 tasks，29 executed，`compileReleaseKotlin` 实跑通过），增量复核退出码 0，`app-release.apk` 19.7MB；编译警告均为既有（引擎/解析器 deprecation，与本轮无关）。
- **待确认**：网络导入占位符保留示例 URL（比上游通用提示更能提示格式）、音源卡「更新提示」短标签保留（上游长标签会撑破行内开关布局，已由读屏语义补完整）——两项为有意本地化取舍，真机观感未验证；上游 v1.9.4 其余高风险差异（简繁转换 opencc 重依赖、蓝牙歌词、云同步等）按默认策略继续跳过。
## 第一百一十四轮：全站新建歌单同名确认补齐（本次）

> 承接上一轮《我的列表 → 新建》的同名确认，本轮对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `CreateUserList.tsx:39-42`（任何入口新建歌单，trim 后与 `listState.userList` 同名时 `confirmDialog(list_duplicate_tip)`，取消则不创建）与 `zh-cn.json:61`，定位到两个遗漏入口：`SongActionMenu.kt`「添加到我的列表 → 新建歌单并添加」与 `PlayerScreen.kt` `AddToListDialog`「新建歌单并添加」此前无条件 `create(name)`，同名静默生成重复歌单。两处对称实现（共 +91/-18），零新增依赖/import、未升级、未改锁文件，不改 ViewModel/仓库/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能**：两处入口 trim 后非空且与现有歌单同名 → 先关新建弹窗、弹二次确认「已存在同名列表「X」，是否继续创建并添加？」；取消/外部点击 → 不创建且调用 `onDismiss()` 清空宿主状态；继续创建 → 走共用 `doCreateAndAdd()`（创建同名歌单并写入当前歌曲）；非同名保持原路径、老用户零突变。与原版"确认后仍创建"语义一致。
- **正确性修正**：过程中发现确认弹窗取消路径初版未调用 `onDismiss()`，会因主菜单已关闭（`menuVisible`/`listVisible=false`）导致宿主 `actionTarget`/`showAddToList` 无法清空、弹窗无法再次打开；最终版补齐 `onDismiss()`，与原「取消新建」行为一致。
- **UI / 动效 / 可访问性 / 性能**：复用全站 `GlassDialog`/`Button`，语义色深浅自适应、无硬编码色；无新增动画，先关 `showCreateList` 再置 `pendingCreateName` 避免两层 Dialog 叠加闪烁；抽出 `doCreateAndAdd()` 局部函数消除重复协程代码、保证确认前后落盘一致；按钮沿用读屏语义/48dp 热区，文案含列表名可播报；纯 UI 局部状态 + 一次内存列表名比较（零 I/O），不新增协程/监听器/逐帧调度。
- **验证**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）修复前后各一次均 `BUILD SUCCESSFUL`（最终 `1m 28s`，48 tasks，8 executed，`compileReleaseKotlin` 实跑通过），退出码 0。
- **待确认**：真机两处确认弹窗观感、连点"继续创建"落盘结果、深色/读屏表现未验证；高风险差异按默认策略维持跳过。

---

## 第一百一十三轮：新建歌单同名二次确认

> 对照上游 `lyswhut/lx-music-mobile` v1.9.4 的 `src/components/MusicAddModal/CreateUserList.tsx:39-42`（`handleSubmitEditing`：trim 后非空且与 `listState.userList` 同名时 `confirmDialog({ message: t('list_duplicate_tip') })`，取消则不创建）与 `zh-cn.json:61`（`list_duplicate_tip` = "已存在同名列表，是否继续创建？"），定位到一个明确、有据可查的功能差异：移植版《我的列表 → 新建》此前点「创建」无条件 `viewModel.create(newName.trim())`，仓库 `create` 允许同名（生成随机 id），静默生成第二个同名歌单，用户难以区分、与上游观感不一致。`ANALYSIS.md:315`（第九十五轮）已明确记此点"留待后续"，本轮落实。改 1 个源码文件（`MyListsScreen.kt` +38/-1），零新增依赖/import、未升级、未改锁文件，不改 ViewModel/仓库 create/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能**：新建列表时 trim 后非空且与现有列表同名 → 先弹二次确认「已存在同名列表「X」，是否继续创建？」；取消不创建、继续创建沿用原 `viewModel.create(name)`；非同名保持原路径直接创建、老用户零突变。仓库 `create` 仍允许同名（生成随机 id），与原版"确认后仍创建"语义一致。
- **UI / 动效 / 可访问性 / 性能**：复用全站 `GlassDialog`/`Button`，文案沿用上游 zh-cn 原文，语义色随深浅主题自适应、无硬编码色；无新增动画，点创建先关 `showCreate` 再置 `pendingCreateName` 避免两层 Dialog 叠加闪烁；按钮沿用全站读屏语义/48dp 热区；纯 UI 局部状态 + 一次内存列表名比较（零 I/O、零新协程），确认后沿用原 `create`。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 41s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过），二次增量复跑退出码 0。
- **待确认**：真机确认弹窗观感、连点"继续创建"落盘结果、深色/读屏表现未验证；高风险差异按默认策略维持跳过。

---

## 第一百一十二轮：播放页封面阴影深色主题适配

> 上游 v1.9.4 与移植版功能差异全量比对后，功能层无新增低风险项（设置键差集 19 项均为高风险或等价实现，`togglePlayMethod`≡`playMode`、桌面歌词 position 走独立 prefs，上游各版本修复移植版均已覆盖）。定位到一个客观视觉问题：`PlayerScreen.kt:289` 封面 `spotColor` 一直硬编码黑色，注释却称「深色下用主色光晕」——注释与实现不符，深色下黑斑不可见。本轮改 1 个源码文件（`PlayerScreen.kt` +11/-3），零新增依赖/未升级/未改锁文件，不改布局/动画/播放逻辑/ViewModel/路由/音源协议/Glass 采样边界。

- **功能**：无功能变更；`spotColor` 改为 `if (darkTheme) primary.copy(alpha=0.45f) else Color.Black.copy(alpha=0.55f)`——深色跟随主色光晕、浅色保持中性黑阴影（观感零突变），兑现注释原意。复用作用域内已有的 `darkTheme` 与主题 token。
- **UI / 动效 / 可访问性 / 性能**：只换阴影颜色参数，不改 elevation/shape/圆角/布局；封面淡入/呼吸/切歌过渡及其 `LocalReduceMotion` 降级保持不变；无新增 I/O/协程/逐帧调度/重组热点；颜色取主题语义色，深浅色自适应。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 9s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过）。
- **待确认**：深色主题下封面光晕观感、浅色零突变、与动态背景叠加效果待真机验证；`primary` 高饱和主题下光晕若偏亮可下调 spot alpha（后续低风险可调）；高风险差异按默认策略维持跳过。

---

## 第一百一十一轮：评论折叠省略号次要色对齐原版

> 上游 `CommentText.tsx:40` 折叠省略号用次要色 `c-font-label`，移植版主评论/楼中楼折叠态 `……` 沿用正文色（源码注释与第 109 轮报告均列为待确认视觉降级项）。本轮改 1 个源码文件（`CommentScreen.kt` +29/-13），零新增依赖/未升级/未改锁文件，不改折叠阈值/展开逻辑/评论数据/ViewModel/播放内核/音源协议/Glass 采样边界。

- **功能**：无功能变更；仅把折叠截断标记 `……` 从正文色改为次要色，给"此处被截断"视觉提示。主评论用 `buildAnnotatedString` + `withStyle(SpanStyle(onSurfaceVariantSummary))` 仅给省略号换色；楼中楼整行已是次要色，省略号再淡一档（×0.65 alpha）区分层级。
- **UI / 动效 / 可访问性 / 性能**：纯文本 span 着色，不改字号/行高/换行/行数限制，大字号表现与改动前一致；不新增动画、不触发布局、无逐帧调度，兼容减弱动效；颜色取主题语义色，深浅色自适应；展开/收起按钮读屏语义不变；`buildAnnotatedString` 仅折叠态构建极小对象，无 I/O/协程/重组热点。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 59s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过）。
- **待确认**：`c-font-label` → `onSurfaceVariantSummary` 的 token 映射、楼中楼 0.65 alpha 淡档待真机观感确认；真机省略号颜色/深浅色/读屏未验证；上游 v1.9.4 音频卸载迁移修复移植版无需移植；`isAutoCleanPlayedList` 依赖 RN playedList 状态机无法低风险移植，按默认策略跳过；其余高风险差异维持跳过。

---

## 第一百一十轮：播放队列搜索统一全站强算法 + 搜索回顶

> 播放队列是最后补搜索框的列表页，但搜索仍是仅歌名/歌手 `contains` 的简单匹配，而其余四页已统一到 `searchListMusic`（专辑名/跳字模糊/相似度）。本轮改 1 个源码文件（`PlayQueueScreen.kt` +20/-6），零新增依赖/未升级/未改锁文件，不改 ViewModel/队列数据/播放逻辑/路由/状态管理/音源协议/Glass 采样边界。

- **功能**：`shown` 改为先用 `searchListMusic(queue, keyword)` 求命中集合、再按队列原序输出 `(原始下标, 歌曲)`；补 `LaunchedEffect(keyword) { scrollToItem(0) }` 搜索回顶。队列"按原序、借强算法命中能力"是刻意取舍——index 即上移/下移/移除/播放定位，照搬重排会错位。
- **UI / 动效 / 可访问性 / 性能**：瞬时回顶（非动画），兼容减弱动效、无布局抖动；`remember(queue, keyword)` 缓存、纯内存过滤零 IO；颜色/字号/热区/读屏语义沿用主题与全站组件，深浅色自适应。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 11s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过）。源码 commit `b63e6a6` 已推送 master（第 1-3 次 502、第 4 次成功，远端/本地 SHA 一致）；云端 Run `47552453153` / `47552764163` 均 `conclusion=success`。开始时本地落后远端 2 个提交（并发第 109 轮），已先快进同步。
- **待确认**：队列搜索保留原序（非按相关度重排）待真机产品确认；跳字/专辑名命中、搜索回顶、搜索态下队列操作定位、深浅色与减弱动效表现待真机验证；上游 v1.9.4 音频卸载设置迁移无对应语义无需移植；高风险差异按默认策略跳过。

---

## 第一百零九轮：评论楼中楼「查看全部回复」假入口改为真展开/收起

> `CommentScreen.kt:352-364` 楼中楼回复固定 `take(3)`，其下「查看全部 N 条回复」是主色 `Text` 但无点击、点击无反应——看不到第 4 条及以后回复且是误导性假入口；原版 `CommentFloor.tsx` 全量渲染回复。本轮改 1 个源码文件（+20/-4），零新增依赖/未升级/未改锁文件，不改 ViewModel/数据/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能**：`repliesExpanded` 局部状态驱动「前 3 条 / 全部」切换，假入口 `Text` 换成 `TextActionButton`，文案在「查看全部 N 条回复 / 收起回复」间切换，`contentDescription` 同步播报。
- **UI / 动效 / 可访问性 / 性能**：复用全站 48dp 热区、按压缩放、`Role.Button`、减弱动效静帧；颜色/字号沿用主题语义色与 footnote1，深浅色自适应；展开只渲染内存已有数据，无新增 I/O/协程。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 37s`（48 tasks，29 executed，`compileReleaseKotlin` 实跑通过）。其余见 ANALYSIS.md。
- **待确认**：保留「默认 3 条 + 可展开」而非原版全量渲染；真机点击/滚动/深浅色/读屏未验证；高风险差异按默认策略跳过。

---

## 第一百零八轮：列表内搜索滚动交互统一 + 搜索前位置恢复（本次）

> 全站列表页「列表内搜索」交互此前不一致：「我的列表」搜索时瞬时回顶，而收藏/歌单详情/榜单详情沿用旧滚动位置，过滤后看到结果中段甚至空白；「我的列表」清空搜索后停在结果顶部，丢失搜索前浏览位置（第 106 轮后续建议）。本轮改 4 个源码文件（+39/-4），零新增依赖、未升级、未改锁文件，不改 ViewModel/数据/路由/状态管理/播放器内核/音源协议/Glass 采样边界。

- **功能**：`MyListsScreen.kt` 搜索滚动升级为状态机——非搜索态持续记录 `{首个可见项, 行内偏移}` 恢复点、进入搜索态瞬时回顶、清空时用恢复点还原；`FavoriteScreen.kt` / `SongListDetailScreen.kt` / `BoardDetailScreen.kt` 各补搜索回顶 `LaunchedEffect(keyword)`，与「我的列表」一致。逐项核对上游 v1.9.3 的清缓存、歌词时间标签修复、音源导入/回退、字体大小、桌面歌词、动态背景等均已实现，本轮无新的低风险功能缺口。
- **UI / 动效 / 可访问性 / 性能**：统一用瞬时 `scrollToItem`（非 `animateScrollToItem`），避免过滤重排与逐帧滚动叠加抖动，天然兼容减弱动效；恢复点只存两个 Int、无 I/O、无新协程；不改主题 token/颜色/热区/读屏语义；深浅色自适应；零新增依赖。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 41s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过）。源码 commit `f702a80`（git 智能传输持续 502，改 REST API git-data 通道推送；API 时区规范化导致 API commit SHA 与本地不同，已重建对象使本地精确对齐远端 `f702a80`，tree `0f3ace16`，远端/本地 SHA 双通道校验一致）；凭证已清理、无泄露。
- **待确认**：以「我的列表」回顶为基准补齐三页，属一致性补齐；切歌单场景是否需重置恢复点待真机确认；真机滚动手感与减弱动效表现未验证；高风险差异（蓝牙歌词/云同步/逐字歌词/元数据写文件/明暗分设皮肤/首页横滑/抽屉位置）按默认策略维持跳过。

---

## 第一百零七轮：歌曲操作菜单图标辨识度统一（本次）

> `SongActionMenu` 中两组相邻操作共用同一图标：「下一首播放」与「加入播放队列」都用 `MiuixIcons.Playlist`（`:191/:195`），「移动到其它列表」与「调整位置」都用 `MiuixIcons.Layers`（`:273/:284`）。图标是菜单的首要视觉锚点，同图标让相邻操作难以区分、只能逐字读文案。本轮只改 1 个源码文件（`SongActionMenu.kt` +8/-2），纯图标资源替换 + 说明注释，零新增依赖（两个图标均来自项目已引入的 miuix-icons 0.9.3）、未升级、未改锁文件。

- **功能（视觉辨识度）**：`MenuRow(MiuixIcons.Add, "加入播放队列")`（添加语义，与「添加到我的列表」的 `AddFolder` 同族）；`MenuRow(MiuixIcons.MoveFile, "调整位置")`（列表内挪动语义）。「下一首播放」保留 `Playlist`（队列位置）、「移动到其它列表」保留 `Layers`（跨列表）。改后两组相邻操作图标两两不同。所有点击回调、toast 文案、动画、显隐条件、48dp 热区与读屏语义一律不动。
- **UI / 动效 / 可访问性 / 性能**：纯图标 drawable 替换，不改变菜单结构、动画 token、热区或读屏播报；图标本身随 Miuix 主题 `onSurface` 着色，深浅色自适应；无新增逐帧动画、无布局抖动、无重组热点。原版 ListMenu 为纯文字菜单、无图标，本轮图标语义为移植版自主设计的一致性收敛。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0（含 MiuixIcons 符号 import 检查，`Add`/`MoveFile` 均已 import）；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 36s`（48 tasks，8 executed，`compileReleaseKotlin` 实跑通过）；改动前基线构建同样 `BUILD SUCCESSFUL in 38s`。源码 commit `feaa919` 已推送 master（第 1 次 502、第 2 次成功，`52bfbf5..feaa919`，远端 SHA 经 git 与 API 双通道校验一致）；云端「Build APK」Run `47418699649`（#282，head `feaa919`）`conclusion=success`（约 4 分钟，20:27:02→20:31:05 UTC）。凭证已清理、无泄露。
- **待确认**：真机视觉未验证（沙箱无 GUI）；`Add`/`MoveFile` 两个图标的具体造型以 miuix-icons 0.9.3 为准，如需与某套设计稿完全一致可再微调；高风险差异（蓝牙歌词、云同步、自动主题、写文件、逐字歌词、明暗分设皮肤、首页横滑、抽屉位置、系统文件选择器、状态栏留白、自动清除已播放列表）按默认策略维持跳过。


---

## 第一百零六轮：正式列表页搜索算法统一

> 上游 `searchListMusic` 是全站所有列表共用的搜索算法。移植版此前只有「我的列表」（第 104 轮）升级到该算法，收藏页/歌单详情/榜单详情三个正式列表仍是歌名/歌手的简单 `contains`——专辑名搜不到、跳字输入无结果、相关歌曲不置顶。本轮改 4 个源码文件（新增 `ui/components/ListSearch.kt` +79，三页各改过滤为 1 行调用），零新增依赖、未升级、未改锁文件、未改 ViewModel/队列数据/路由/状态/播放内核/音源协议/Glass 采样边界。

- **功能**：把第 104 轮已验证的 `searchListMusic`/`isSubsequence`/`similarity` 收敛为公共 `ui/components/ListSearch.kt`；收藏页、歌单详情、榜单详情统一调用——歌名/歌手/专辑名分组包含匹配 + Set 去重 + 跳字子序列模糊（`字符.*字符.*`）+ 编辑距离相似度降序。播放队列按第 105 轮决策保持简单匹配（临时队列快速定位）；「我的列表」私有实现保留不动（不触碰已验证文件，内容一致）。
- **UI / 动效 / 可访问性 / 性能**：纯过滤算法改动，UI 结构/动效 token/热区/读屏语义零变化；结果行仍走 `animateListItem()` / `GlassSurface` / Miuix token（深浅色自适应），空结果复用 `EmptyHint`（入场淡入、`LocalReduceMotion` 静帧）。`remember(list, keyword)` 只在必要时重算，相似度 DP 用复用 `IntArray`、零 I/O、零协程。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；算法复刻 6 组断言全过；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 25s`（48 tasks，29 executed，`compileReleaseKotlin` 实跑通过，仅既有 deprecation 警告）；源码 commit `23eef17`。云端「Build APK」与推送结果见 [reports](reports/) 与 README 本轮状态。凭证已清理、无泄露。
- **待确认**：同分模糊顺序经核对上游 `sortInsert`+`reverse` 实为列表原序，与 Kotlin 稳定排序一致（纠正第 104 轮待办）；真机交互未验证；搜索历史上限注释（30 vs 真实 15）为文档偏差、行为正确，保留待确认。


---

# 更新日志

## 第一百零五轮：播放队列补齐列表内搜索（本次）

> 播放队列是全站唯一没有列表内搜索的列表页（收藏/歌单详情/我的列表/榜单详情均已有），也是上一轮报告列出的后续建议。本轮改 1 个源码文件（`PlayQueueScreen.kt` +55/-5），零新增依赖、未升级、未改锁文件、未改 ViewModel/队列数据/路由/状态/播放内核/音源协议/Glass 采样边界。

- **功能**：复用全站同款 `TextFieldState` + 纯本地内存过滤（歌名/歌手 `contains(ignoreCase=true)`）；`shown` 携带完整队列原始下标，`LazyColumn` 改用 `items(shown)`，过滤后播放/上移/下移/移除仍作用于正确曲目；「定位当前播放」在搜索态按可见位置滚动，目标被过滤掉则先清空搜索再定位；空结果显示「没有匹配的歌曲」并保留搜索框。
- **UI / 动效 / 可访问性 / 性能**：复用 Miuix `TextField` 与全站 `EmptyHint`（深浅色自适应、入场淡入、`LocalReduceMotion` 静帧），无逐帧动画/布局抖动/重组热点；`remember(queue, keyword)` 使过滤只在必要时重算。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 1s`（48 tasks，9 executed，APK 19MB，`compileReleaseKotlin` 实跑通过）；源码 commit `9274e53` + docs `0ebef02` 已推送 master（标准 git push 多次 502/超时后成功，远端 SHA 校验一致）；云端「Build APK」Run #278（47395845357，head `9274e53`，含本轮源码改动）`Status Success`（3m56s，产出 APK 15.5MB）；本地 `assembleRelease` `BUILD SUCCESSFUL in 2m 1s`（48 tasks，9 executed，`compileReleaseKotlin` 实跑通过）。凭证已清理、无泄露。提交记录详见 [reports](reports/)。
- **待确认**：过滤字段仅歌名/歌手（与收藏页/歌单详情一致），未引入我的列表的专辑名/跳字模糊/相似度强算法——队列为临时列表，简单包含匹配足够且可预期；如需 1:1 强算法留待后续。


---

## 第一百零四轮：我的列表「列表内搜索」对齐原版算法 + 搜索回顶

> 对照上游 `src/screens/Home/Views/Mylist/MusicList/listAction.ts:76-113` 的 `searchListMusic` 与 `src/utils/common.ts:137-160` 的 `similar`：原版列表内搜索支持歌名/歌手/专辑名三字段包含匹配、跳字子序列模糊匹配与相似度排序；移植版此前仅 `name/singer` 的 `contains(ignoreCase=true)`，专辑名搜不到、跳字输入无结果、结果顺序与原版不同。本轮改 1 个源码文件（`MyListsScreen.kt` +77/-6），零新增依赖、未升级、未改锁文件、未改 ViewModel/持久化/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能（列表内搜索对齐）**：新增同文件私有纯函数 `searchListMusic()`——先按「歌名 → 歌手 → 专辑名」优先级分组命中（Set 去重、保持列表内原序），其余歌曲用 `isSubsequence()` 做「字符按顺序出现」的模糊匹配（等价上游正则 `字符.*字符.*`），再按 `similarity()` 编辑距离相似度降序（1 - 距离/较长串长度，双 IntArray DP、零 I/O）。`shownMusics` 改由 `remember(musics, keyword)` 调用该函数；关键词为空原样返回，老用户零突变。
- **UI / 交互 / 动效**：搜索词变化后 `LaunchedEffect(keyword) { listState.scrollToItem(0) }` 瞬时回到列表顶部，避免就地过滤沿用旧滚动位置看到结果中段或空白；刻意用瞬时定位而非 `animateScrollToItem`，防止逐帧滚动与过滤重排叠加抖动，清空搜索词时不干预以保留「记住列表位置」语义。结果行仍走既有 `animateListItem()`（只动 transform/opacity、`LocalReduceMotion` 静帧）与 `GlassSurface` 48dp 热区；颜色/字号全走 Miuix token，深浅色自适应；无新增动画定义、无逐帧调度、不触碰 Glass 采样边界。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0（首轮发现 KDoc `1)` 编号被括号计数误判，改为 `1.` 后通过）；本地 `assembleRelease`（JDK 20 + platform 37.0）两次 `BUILD SUCCESSFUL`（2m44s / 1m26s，48 tasks，仅既有 deprecation 警告）；源码 commit `2eaf717` + docs commit `07b3806` 已推送 master（push 第 1 次 502、第 2 次成功，`409b53f..07b3806`，远端 HEAD 网页核对 `07b3806f063aaf8bb81d34d63111f62197572ed5` 与本地一致）；云端「Build APK」Run `47385525945`（#275，head `07b3806`）`conclusion=success`（全步骤 success）；本地 `assembleRelease` 两次均 `BUILD SUCCESSFUL`。凭证仅存于本地 git credential store（mode 600）、未入库，`git diff` 敏感词扫描无命中、提交后工作区干净。
- **待确认 / 假设**：模糊结果同相似度时上游 `sortInsert`+`reverse` 等效同分反序，本轮用 Kotlin 稳定排序保持列表原序（差异仅在同分模糊命中可见）；Kotlin `lowercase()` 与 JS `toLowerCase()` 在个别语言字符上略有差异，中文/英文场景一致；真机交互未验证（沙箱无设备），验证命令见 `reports/05_verification.md`；高风险差异（蓝牙歌词、云同步、自动主题、元数据写文件、逐字歌词、明暗分设皮肤、首页横滑、抽屉位置）前几轮已评估并跳过，本轮维持决策。



---

## 第一百零三轮：列表排序补齐专辑降序与音源升/降序（本次）

> 对照上游 `src/screens/Home/Views/Mylist/MyList/ListMusicSort.tsx:25` 的 `fieldNames = ['name','singer','album','time','source']` 与 `utils.ts:24-90` 的 `sortListMusicInfo`（name/singer/source 均按 localeCompare 支持 up/down）：移植版排序对话框缺「专辑降序」与整个「音源」字段。本轮改 1 个源码文件（+10/-0），零新增依赖、未升级、未改锁文件、未改 ViewModel/持久化/路由/状态/播放内核/音源协议/Glass 采样边界。

- **功能**：`MyListsScreen.kt` 排序 `options` 补「专辑 降序」「音源 升序」「音源 降序」三项；`when(opt.key)` 补 `"source" -> musics.sortedBy { it.source }`，按原始 source id 字典序，降序复用既有 `reversed()`。排序结果仍经 `viewModel.setMusics` 写回。
- **UI / 动效 / 可访问性 / 性能**：复用既有 `GlassDialog` + `dialogOptionClickable`（48dp 热区、按压缩放只动 transform、`LocalReduceMotion` 静帧）、Miuix 主题深浅色自适应；无逐帧动画/布局抖动/重组热点，`sortedBy`+`reversed()` 与既有排序同复杂度。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 38s`（48 tasks，9 executed，APK 19MB）；源码 commit `d1933a9` + docs `ff8d44a` 已推送 master（标准 git push 第 1 次成功，远端 SHA 校验一致）；云端「Build APK」Run `47373552956`（head `ff8d44a`）`conclusion=success`。凭证已清理。
- **待确认**：音源按原始 id（kw/wy/kg/mg）排序而非显示别名，与原版一致；如需按别名排序需改 `SourceConst.displayName`，本轮不改。

---


## 第一百零二轮：单曲「移动到其它列表」入口（本次）

> 对照上游 `src/screens/Home/Views/Mylist/MusicList/ListMenu.tsx:76,123`（`{ action: 'move', label: t('move_to') }` → `case 'move': props.onMove(selectInfo)`）：移植版此前只有多选底栏的批量「移动」，单曲长按无入口。本轮改 2 个源码文件（+27/-0），零新增依赖、未升级、未改锁文件、未改路由/状态/播放内核/音源协议/Glass 采样边界。

- **功能**：`SongActionMenu` 新增可选回调 `onMove`，在「添加到我的列表」之后补「移动到其它列表」行（为 null 不显示，6 个其它调用点零变化）；`MyListsScreen` 传入回调，只选中当前这首、设为移动模式、复用既有「移动到」对话框（`targetLists` 已排除当前列表）。与「添加到」的区别：`moveMusics` 先加后删、源列表同步移除。两阶段关闭（先播退出动画、150ms 后回调）沿用「调整位置」同构写法。
- **UI / 动效 / 可访问性**：复用 `MenuRow` + `dialogOptionClickable`（按压缩放只动 transform、48dp 热区、`Role.Button`、`LocalReduceMotion` 静帧），`animateColorAsState` 管颜色过渡，随 Miuix 主题深浅色自适应；`MiuixIcons.Layers` 已 import，零新 import。刻意不置 `selectMode=true` 以免误显示多选底栏，对话框完成后 `exitSelect()` 复位全部状态。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 48s`（48 tasks，9 executed，APK 19MB）；源码 commit `6b88332` + docs `c584911` 已推送 master（第 1 次凭证问题、第 2 次成功，远端 SHA 一致），云端「Build APK」Run `47362226020`（head `c584911`）`conclusion=success`；凭证已清理。
- **待确认**：仅「我的列表」页有单曲移动入口（与原版 MusicList 场景一致，搜索/榜单等无此菜单）；不进入多选模式属保守取舍。

---

## 第一百零一轮：桌面歌词水平位置拖动与持久化

> 对照上游 `src/config/defaultSetting.ts:51-52`、`src/core/desktopLyric.ts:46-47`、`src/core/init/player/lyric.ts:43-47`（拖动后同时持久化 `position.x/y`）：移植版桌面歌词此前仅 Y 可拖动保存、X 固定 `dp(12)`。本轮改 1 个源码文件 `DesktopLyric.kt`（+26/-6），零新增依赖、未升级、未改锁文件、未改路由/状态/播放内核/音源协议/Glass 采样边界。

- **功能**：新增 `KEY_X`/`screenWidthPx`，窗口初始 X 改读 `prefs.getInt(KEY_X, dp(12))` 并按屏宽钳制；`ACTION_DOWN` 记录 rawX/startX，`ACTION_MOVE` 以 rawX/rawY 双轴位移同时更新 `current.x/current.y`（任轴超 4dp 判为拖动，避免斜拖误判轻点），`ACTION_UP` 一次 `edit()` 原子写 x/y；锁定时整段拖动跳过、轻点仍切播放/暂停。
- **UI / 动效 / 可访问性**：拖动只改 `WindowManager.LayoutParams`（transform 语义，无布局重排、无 Compose 重组），无逐帧动画、符合 `LocalReduceMotion`；初始 X 默认 12dp 老用户零突变，双轴各自钳制在 `[0, 屏宽/屏高-窗尺寸]` 保证窗口完整可见；权限/窗口异常沿用 `runCatching` 兜底。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 34s`（48 tasks，APK 19MB）；源码 commit `28385ee` 待推送 master。
- **待确认**：X 钳制上界取「屏宽-窗宽」与原版绝对位置语义略有差异；屏幕旋转后 X 仍按旧屏宽钳制（低频场景保守不引入配置变更监听）；未触发云端 Actions 构建。

---

## 第一百轮：歌词简繁转换 player.isS2t

> 对照上游 `src/config/defaultSetting.ts:34`、`src/core/music/utils.ts:77-105`（buildLyricInfo 统一 langS2T）、`src/core/desktopLyric.ts:53-55`：移植版此前缺失 `player.isS2t` 偏好键、开关与歌词转换链路。本轮改 6 个源码文件（新增 `S2t.kt`，其余 +40/-1），零新增依赖、未改锁文件、未改路由/状态/播放内核/音源协议。

- **功能**：新增 `core/player/S2t.kt` 用 Android 系统 ICU（`Transliterator`，API 24+）简→繁转换，多个 transform id 回退、`runCatching` 降级；`SettingsRepository` 补 `player.isS2t` 键/Flow/setter（默认 false）；`PlayerRepository` 在 `loadLyric` 解析层统一转换并保存 `rawLyricLines`，`setS2t` 开/关即时切繁体或还原简体；`LxApp` 注册偏好监听下发；`SettingViewModel`/`SettingScreen` 在歌词设置区新增「歌词简繁转换」开关。播放页与桌面歌词共享同一份 `state.lyricLines`，天然一致。
- **UI / 动效 / 可访问性**：复用 Miuix `SwitchPreference`（随主题深浅色自适应、标准 48dp 热区与读屏语义）；开关无逐帧动画，符合 `LocalReduceMotion`；文本切换不触发布局动画。`convertLine` 在无变化时复用原对象，避免歌词列表无谓重组。
- **验证与提交**：`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 39s`（48 tasks）；源码 commit `21ba04c` 推送 master（第 1 次 502、第 2 次成功），远端 SHA 校验一致。
- **待确认**：部分裁剪 ROM 的 ICU transform 可用性；繁体字表与原版 `simplify-chinese-main` 的差异；仅歌词转换（歌曲名/歌手不转换，与原版一致）；切换开关时桌面歌词随下一次状态刷新更新（非即时重绘）。

---

## 第九十九轮：楼中楼长回复折叠/展开

> 对照上游 `screens/Comment/components/CommentFloor.tsx:40-43,83`（每条回复递归用 `CommentText`，长回复同样按 160/192 阈值折叠）：移植版 `ReplyItem` 此前仅 `maxLines=2` 硬截断、无展开入口。本轮改 1 个源码文件 `CommentScreen.kt`（+48/-14），复用上轮 `commentFoldIndex` 与全站 `TextActionButton`。零新增依赖、未改锁文件、未改路由/状态/播放内核/音源协议。

- **功能**：`ReplyItem` 用 `remember(reply.text)` 缓存 `foldIndex` 与 `expanded`，长回复按同一阈值折叠并补「……」，右对齐新增「展开回复 / 收起回复」，点击切换全文/截断；短回复保持原样零突变；切换回复后展开态自动复位。
- **UI / 动效 / 可访问性**：复用 `TextActionButton`（48dp 热区、`Motion.press()` 只动 transform、`Role.Button` + `contentDescription`、`LocalReduceMotion` 静帧）；颜色/字号走 Miuix 语义 token，深色自适应；外层 `Column` + 内层 `Row` 保证右对齐与有限宽度测量；文本直接切换不叠层、不触发布局动画；`expand` 为局部状态不触发 ViewModel 重组。
- **验证与提交**：selfcheck 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL in 2m 13s（APK 19.7MB）；源码 commit `fce0a1e` 推送 master（前 3 次 502、第 4 次成功，远端 SHA 一致）；云端「Build APK」Run `47171578462`（head `fce0a1e`）`conclusion=success`。
- **待确认**：回复文案 i18n、省略号次要色、短回复 2 行截断的 1:1 差异、大字号阈值动态调整；高风险差异项按默认策略继续跳过。

---

## 第九十八轮：评论页长评论折叠/展开

> 对照上游 `screens/Comment/components/CommentText.tsx:7-45`：移植版评论正文此前全文直出，长评论会撑满列表。本轮改 1 个源码文件 `CommentScreen.kt`（+62/-2），逐字等价移植阈值算法并复用全站 `TextActionButton` 做展开/收起。零新增依赖、未改锁文件、未改路由/状态/播放内核/音源协议。

- **功能**：`commentFoldIndex()` 复刻上游「视觉长度」（换行 `bCount*24+20`、连续非空重置）计数，`>160` 截断、`>=192` 停算；`CommentItem` 折叠态补「……」并新增右对齐「展开评论/收起评论」，点击切换全文/截断。
- **UI / 动效 / 可访问性**：复用 `TextActionButton`（48dp 热区、`Motion.press()` 只动 transform、`Role.Button`、减弱动效静帧）；颜色/字号走 Miuix 语义 token，深色自适应；文本直接切换不叠层、不触发布局动画；`remember(comment.text)` 缓存、提前返回，零新增逐帧调度。
- **验证与提交**：selfcheck 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL in 1m 56s（APK 19.7MB）；源码 commit `7849b0d` 推送 master（前 4 次 502、第 5 次成功，远端 SHA 一致）；云端「Build APK」Run `47159657559`（head `7849b0d`）`conclusion=success`。
- **待确认**：楼中楼回复折叠、省略号次要色、大字号阈值动态调整；高风险差异项按默认策略继续跳过。

---

## 第九十七轮：音乐/歌单搜索结果补齐下拉刷新

> 对照上游 `lyswhut/lx-music-mobile` `src/screens/Home/Views/Search/MusicList.tsx:55-66`、`SonglistList.tsx:56-66` 的 `handleRefresh`（下拉到第 1 页重新搜索并替换列表）：移植版 `SearchScreen` 的音乐/歌单结果此前无下拉刷新入口。本轮复用第 93 轮已建的公共 `PullRefresh`（material3 `PullToRefreshBox`，零新增依赖、指示器接全站 Miuix 主题），两处结果列表各包一层；新增 `viewModel.refresh()` 用上次搜索的词/源从第 1 页重搜，复用 `requestSeq` 守卫。改 2 个源码文件（`SearchScreen.kt` +25/-2、`SearchViewModel.kt` +10/-0）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 26s`（48 tasks，APK 19.7MB）。零新增依赖、未改锁文件，不改路由/状态结构/播放内核/音源协议/Glass 采样边界。

- **功能（下拉刷新）**：音乐结果与歌单结果两处 `LazyColumn` 下拉即触发 `page=1` 重新搜索并替换列表（对齐原版 `handleRefresh`）；`refresh()` 用 `lastQuery/lastSource`（上次搜索词/源），未搜索过时 no-op；复用既有并发守卫，不新增请求机制。
- **UI / 动效 / 可访问性**：下拉指示器由 Material3 按系统动画时长缩放驱动、「移除动画」时静帧，与全站 `LocalReduceMotion` 一致；`primary/surface` 主题色深浅自适应，无硬编码色与新增逐帧调度；不含 backdrop，不触碰 Glass 采样边界。
- **验证与提交**：selfcheck 退出码 0；本地 `assembleRelease` `BUILD SUCCESSFUL in 2m 26s`（48 tasks，APK 19.7MB）；源码 commit `dfbd0bf` + docs `177c2fd` 已推送 master（`e7383d8..177c2fd`，远端 SHA 校验一致）；云端「Build APK」Run `47150954007`（head `177c2fd9`）`conclusion=success`；凭证已清理。

---

## 第九十六轮：搜索联想新增「收起联想」入口

> 对照上游 `lyswhut/lx-music-mobile` `src/components/SearchTipList/index.tsx` 的 `onPressBg`（点联想覆盖层下方空白即 `setList([])` 收起下拉），移植版联想内嵌于内容 Column（`SearchScreen.kt:303-339`），此前只能点联想词或继续输入关闭，无明确"放弃联想"动作。改 1 个源码文件 `SearchScreen.kt`（+18/-0）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` `BUILD SUCCESSFUL in 59s`（48 tasks）。零新增依赖、未改锁文件，不改布局结构/ViewModel/路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能（收起联想）**：联想卡片末尾常驻一行「收起联想」动作，点击调用既有 `viewModel.clearSuggestions()` 关闭下拉、露出下方热搜/历史/引导页；语义对齐原版 `onPressBg`，下方所有子项点击完全不受影响。
- **UI / 动效 / 可访问性**：复用全站 `TextActionButton`（48dp 热区、`Motion.press()` 按压缩放只动 transform、`Role.Button`、`LocalReduceMotion` 静帧）；`onSurfaceVariantSummary` 语义色 + `footnote1` 字号与词条拉开层级；补 `contentDescription="收起联想"`。深色模式随主题自适应无硬编码色；`fillMaxWidth()` 窄屏自适应。
- **验证与提交**：selfcheck 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL；源码 commit `7110a30` 已标准 `git push` 推送 master（`4e7d3ca..7110a30`，远端 SHA/tree/parent 校验一致，本轮无需 API 降级）；云端构建 Run `47139461516` `conclusion=success`。

---

## 第九十五轮：「添加到歌单」弹窗内直接新建歌单

> 对照上游 `lyswhut/lx-music-mobile` `src/components/MusicAddModal/List.tsx:36-49`（虚线「新建」按钮）与 `CreateUserList.tsx:20-53`（输入名称 → `createUserList`），移植版此前两处「添加到歌单」入口只有"请先在「我的列表」新建"的死提示，用户需退出流程到「我的列表」页建好歌单再回来，路径断裂。改 `SongActionMenu.kt` / `PlayerScreen.kt` 两个源码文件（+130/-2）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` rebase 后完整代码 `BUILD SUCCESSFUL in 1m 9s`（48 tasks）。零新增依赖、未改锁文件，不改路由/状态管理/播放内核/音源协议/Glass 采样边界。

- **功能（弹窗内新建歌单）**：两处「添加到歌单」列表末尾新增「新建歌单并添加」入口；空态文案改为"可在下方直接新建"；点入口先收起当前弹窗（150ms 错峰），再弹 `GlassDialog` + `OutlinedTextField`（singleLine、歌单名称）；点「创建并添加」→ `myListsRepository.create(name)` + `addMusics`，明确提示"已新建「X」并添加歌曲"/"创建失败，请稍后重试"。比原版"仅创建空歌单"少一步（一步完成创建并加入歌曲）。
- **UI / 动效 / 可访问性**：复用全站 `GlassDialog`（淡入+轻微放大、深浅双色 scrim、`MotionFastMs` 退出）与 `MenuRow`/`TextActionButton`（48dp 热区、按压缩放、`Role.Button`、`LocalReduceMotion` 静帧）；无新增动画定义、未改全局 token；输入框/按钮行 `fillMaxWidth()` 窄屏自适应，歌名单行省略；深色模式随主题自适应无硬编码色。
- **验证与提交**：selfcheck 退出码 0（含 rebase 冲突解决后）；本地 `assembleRelease` 两次 BUILD SUCCESSFUL（仅本轮改动 2m41s、rebase 后完整代码 1m9s）；源码 commit `344f120` 已推送 master——git push 端点持续 502，经 Git Data API 降级推送，远端 tree `b7d457e` 与本地内容校验一致；云端构建结果见下方补充。

---

## 第九十四轮：手动换源「音乐来源详情」（本次）

> 对照上游 `lyswhut/lx-music-mobile` `screens/Home/Views/Mylist/MusicList/MusicToggleModal.tsx` 与 `components/OnlineList/listAction.ts` 的「音乐来源详情 / 手动换源」：原版用户可主动从其它平台挑一首同名歌曲替换当前播放源，移植版此前只有取链失败时的**自动** fallback，用户无从比较与选择。本轮仅改 `MusicRepository.kt` / `SongActionMenu.kt` 两个源码文件（+114/-8）；`scripts/selfcheck.py` 退出码 0；本地无 Java，按 `AGENTS.md` 约定不做本地编译；云端「Build APK」Run `46949123858`（head_sha `1378f47…`）`conclusion=success`（静态自检 + 编译 release APK 均 success）。零新增依赖、未改锁文件、不改路由 / 状态管理 / 播放内核 / QuickJS 与音源协议 / Glass 采样边界。

- **功能（手动换源）**：`MusicRepository.findOtherSourceCandidates()` 抽出其它内置源的同名同歌手搜索（去重、上限 20），自动换源复用同一筛选，原取链行为不变；`SongActionMenu` 新增「更换音源」入口与候选面板（搜索中 / 无结果 / 候选列表三态），点候选在队列中替换同一首歌并重新取链播放，歌不在队列时退化为直接播放候选单曲。
- **UI / 动效 / 可访问性**：候选列表复用全站 `GlassDialog` 与 `MenuRow`（48dp 热区、按压缩放、禁用态颜色过渡、读屏语义），新增一条 160ms alpha 淡入，`LocalReduceMotion` 开启时静帧；只动 alpha、不触发布局。本地歌曲不显示该入口；空态与搜索态给出明确文案。
- **验证与假设**：`scripts/selfcheck.py` 退出码 0；云端构建 Run `46949123858` `conclusion=success`；真机换源取链/搜索结果未验证（沙箱无设备）；上游弹窗按来源分页并含「详情 / 播放」双按钮，本轮合并为单列候选（标注来源名）、点行即播，属低风险简化；候选只覆盖五个内置平台，用户音源无搜索能力不适用；替换队列项会重置该曲进度到 0（换源预期）；版本号沿用近轮惯例不变更。

---

## 第九十三轮：列表页补齐「下拉刷新」（本次）

> 对照上游 `lyswhut/lx-music-mobile` 的 `SongList/List.tsx:50-52,70-75` 与 `Leaderboard/MusicList.tsx:60-69`（`RefreshControl` → `handleRefresh(page=1)` 重新拉取并替换列表），移植版歌单广场、榜单详情此前无下拉刷新入口。新增公共组件 `ui/components/PullRefresh.kt`（封装项目已依赖的 `material3:1.9.0` 内置 `PullToRefreshBox`，零新增依赖），并接入两个列表页。共 3 个源码文件（+81/-2）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` 基线 `BUILD SUCCESSFUL in 1m 49s`、改动后 `BUILD SUCCESSFUL in 1m 11s`（48 tasks）。不改版本号/路由/状态管理/播放内核/音源协议/采样边界。

- **功能（下拉刷新）**：两个长列表下拉到阈值触发 `load(1)`，从第一页重新拉取并替换列表，复用既有 `requestId` 代次机制丢弃旧请求、无翻页竞态；空态/首次加载仍走原分支、行为不变。
- **UI / 动效 / 深色模式**：指示器用 material3 `PullToRefreshDefaults.Indicator`，配色接 `MiuixTheme.colorScheme.primary`（图标）/`surface`（容器），深浅色自适应、无硬编码；位移/旋转/回弹由 Material3 内部动画驱动、遵循系统动画时长缩放，减弱动效自动静帧，与全站 `LocalReduceMotion` 语义一致；不含 backdrop，不触碰 Glass 采样边界。
- **验证与假设**：本地编译无新增告警；真机下拉手感/各音源刷新取数未验证（沙箱无设备，命令与预期见 `reports/04_verification.md`）；上游下拉刷新还覆盖评论页等，本轮按小步低风险先落地两个最典型列表，其余可后续推广同一组件；版本号沿用近轮惯例保持不变。

---

## 第九十二轮：歌单广场补齐「打开歌单」入口（本次）

> 对照上游 `lyswhut/lx-music-mobile` `src/screens/Home/Views/SongList/HeaderBar/OpenList/`（`index.tsx:32-55` 顶栏「打开」按钮 + `Modal.tsx:71-108` 输入歌单链接/ID、空值不响应、>500 截断），移植版此前缺失该入口，用户无法按链接/ID 打开歌单。仅修改 `SongListScreen.kt` 一个源码文件（+59/-0）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` `BUILD SUCCESSFUL in 2m 19s`（48 tasks）。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（打开歌单）
- **问题**：原版歌单广场顶栏有「打开」按钮，输入歌单链接或 ID 即可用当前音源直达详情；移植版此前只能从榜单/推荐列表点进，无法按 ID/链接打开。
- **处理**：顶栏新增 `TextActionButton("打开")`；`GlassDialog` + `OutlinedTextField` 输入弹窗，沿用当前 source（原版不支持跨源，`SourceSelector` 在原版已注释）；`trim()` 后非空才跳转、输入上限 500 字、跳转前关闭弹窗并清空输入；沿用 `Screen.SongListDetail` 既有加载链路，链接解析由内置 SDK bundle 负责。
- **文案**：placeholder/label「歌单链接或歌单 ID」；提示按原版 `songlist_open_input_tip` 浓缩三条（跨源/酷狗码/网易 Token 与企鹅公开主页）。

### UI / 动效 / 可访问性
- 复用全站组件：`GlassDialog`（淡入 + 轻微放大进出场、`MotionFastMs` 退出、深浅双色 scrim）、`TextActionButton`（48dp 命中区、`Motion.press()` 0.9 缩放、`Role.Button`、`LocalReduceMotion` 静帧）、material3 `OutlinedTextField`（既有依赖）。
- 未新增动画定义、未改全局 token（`MiuixTheme`/`Dimens`/`Motion`）；弹窗 `fillMaxWidth()` 窄屏自适应；深色模式随主题自适应无硬编码色。

### 验证与提交
- selfcheck 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL（48 tasks，仅既有 deprecation 警告）；commit `81e8c3e` 已推送 master，本地=远端 SHA 一致；云端「Build APK」Run `46932617782`（head_sha `81e8c3e1c64c`）`conclusion=success`（全 12 步骤 success，产物已上传）。

---

## 第九十一轮：我的列表歌曲行尾补齐独立「更多」按钮（本次）

> 逐页对齐在线列表行尾 `dots-vertical` 路线收官（前两轮：搜索页、歌单详情/榜单详情）。对照上游 `lyswhut/lx-music-mobile` `Mylist/MusicList/ListItem.tsx:76-81`（行尾 `dots-vertical`，`handleShowMenu → onShowMenu` 单击直达）做低风险功能对齐。仅修改 `MyListsScreen.kt` 一个源码文件（+8/-0）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` `BUILD SUCCESSFUL in 1m 39s`（48 tasks）。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（行尾更多入口）
- **问题**：原版我的列表歌曲行尾有独立 `dots-vertical` 更多按钮；移植版此前该页仅长按整卡弹菜单、行尾只有一键「移除」，读屏/新用户难发现更多操作入口。
- **处理**：保留删除按钮，最右并列新增共享 `MoreActionIcon(onClick = { actionTarget = music })`，单击直达与长按完全相同的 `SongActionMenu`（共用 `actionTarget`）；整卡点击播放与长按手势不变；`if (!selectMode)` 门禁内，多选态不显示。

### UI / 动效 / 可访问性
- 20dp `MiuixIcons.More`，tint 取 `onSurfaceVariantSummary` 语义色随主题/深色模式自适应。
- 复用共享组件：48dp 热区 + `animateFloatAsState(Motion.press())` 按压缩放（仅 `graphicsLayer` transform，不触发布局）；`LocalReduceMotion` 时静帧。
- `Role.Button` + `contentDescription="更多操作"` 读屏识别；内层 `.clickable` 消费点击不冒泡。

### 验证
- `scripts/selfcheck.py` 退出码 0（改动前/后）；本地 `assembleRelease`（Java 20 + platform 37.0）基线 `BUILD SUCCESSFUL in 57s`、改动后 `BUILD SUCCESSFUL in 1m 39s`（48 tasks）。
- 已 commit `7e5a755` 并推送 master，本地 HEAD = origin/master = 远端 ref = `7e5a755ffaffebd8911cb7e19f107c7f6d017af9`（三处 SHA 一致）。云端「Build APK」Run `46922557856`（head_sha `7e5a755`）`status=completed`、`conclusion=success`，全 12 步骤 success（含 Static self-check、Build release APK、Upload APK artifact）。

### 假设与待确认
- 原版行尾仅「更多」（删除在菜单内）；移植版保留一键删除并并列新增更多，按「不破坏现有功能」未强行对齐上游菜单结构，功能只增不减。
- 上游 `measure()` 把菜单锚到按钮下方，移植版 `GlassDialog` 居中，行为一致、位置不同（全站既定交互）。
- 搜索页私有 `MoreActionIcon` 与共享组件短暂共存，后续可低风险统一；GUI 未执行（无真机），验证命令与预期见 `reports/04_verification.md`。
- 令牌仅经环境变量/凭证助手使用、未入库、remote URL 干净；git HTTPS 用 `http.version=HTTP/1.1` 规避历史 502，一次成功，未伪造结果。

---

## 第九十轮：歌单详情/榜单详情行尾补齐独立「更多」按钮（上一轮）

> 延续逐页对齐在线列表行尾 `dots-vertical` 路线（上轮搜索页）。对照上游 `lyswhut/lx-music-mobile` `OnlineList/ListItem.tsx:32,48-56,79-81`（`handleShowMenu → onShowMenu` 单击直达歌曲操作菜单）做低风险功能对齐。改 3 个源码文件（+78/-0）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` `BUILD SUCCESSFUL in 1m 50s`（48 tasks）。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（行尾更多入口）
- **问题**：原版在线歌曲列表行尾有独立 `dots-vertical` 更多按钮；移植版歌单详情/榜单详情此前仅长按卡片弹菜单、行尾为空，读屏/新用户难发现入口。
- **处理**：新增共享组件 `MoreActionIcon.kt`（从搜索页私有实现逐字提取，零行为变化）；`SongListDetailScreen.kt` / `BoardDetailScreen.kt` 卡片行尾各加 1 个按钮，单击直达与长按相同的 `SongActionMenu`（共用 `actionTarget`）。

### UI / 动效 / 可访问性
- 20dp `MiuixIcons.More`，tint 取 `onSurfaceVariantSummary` 语义色随主题/深色模式自适应。
- 48dp 热区 + `animateFloatAsState(Motion.press())` 按压缩放（仅 `graphicsLayer` transform，不触发布局）；`LocalReduceMotion` 时静帧。
- `Role.Button` + `contentDescription="更多操作"` 读屏识别；内层 `.clickable` 消费点击、不冒泡触发整卡播放。

### 验证
- `scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（Java 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 50s`（48 tasks）。
- 已 commit `2a4f63b` 并推送 master；本地 HEAD = origin/master = 远端 ref = `2a4f63b`（三处 SHA 一致）。因 git HTTPS 全程 502，改经 Git Data API 推送（历史轮次验证过的备选通道），云端「Build APK」Run `46912464719`（head_sha `2a4f63b`）已触发，结论见下方补记。

### 假设与待确认
- 共享组件从搜索页私有实现提取、逐字一致；搜索页仍保留本地私有版本，两处短暂共存（避免触碰已验证文件），后续可低风险统一。
- 上游 `measure()` 把菜单锚到按钮下方，移植版 `GlassDialog` 居中，行为一致、位置不同（全站既定交互）。
- 本轮只对齐歌单详情/榜单详情；我的列表（本地）仍仅长按，留作后续逐页小步对齐。GUI 未执行（无真机），验证命令与预期见 `reports-round90/04_verification.md`。
- 令牌仅经环境变量/凭证助手使用、未入库、remote URL 干净；git HTTPS 502 与 API 422（日期格式）均按任务要求重试/修正后成功，未伪造结果。

---

## 第八十九轮：搜索结果行尾补齐独立「更多」按钮（本次）

> 对照上游 `lyswhut/lx-music-mobile` `OnlineList/ListItem.tsx:32,48-56,79-81`（行尾 `dots-vertical` moreButton，`handleShowMenu → onShowMenu` 单击直达歌曲操作菜单）与 `List.tsx:24,48,190`（透传 `onShowMenu`）做低风险功能对齐。仅修改 `SearchScreen.kt` 一个源码文件（+51/-0）；`scripts/selfcheck.py` 退出码 0；本地两次 `assembleRelease` 均 `BUILD SUCCESSFUL`；云端结果见下。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（行尾更多入口）
- **问题**：原版在线歌曲列表行尾有独立 `dots-vertical` 更多按钮，单击直达歌曲操作菜单；移植版此前在线列表仅长按卡片弹菜单、行尾只有收藏按钮，长按是隐藏手势，读屏/新用户难发现入口。
- **处理**：`SearchResultCard` 增加 `onShowMenu` 回调，行尾收藏按钮后新增 `MoreActionIcon`（`MiuixIcons.More`），单击直达与长按完全相同的 `SongActionMenu`（共用 `actionTarget`），行为一致。

### UI / 动效 / 可访问性
- 20dp 图标、`onSurfaceVariantSummary` 语义色随主题自适应；48dp 热区 + `animateFloatAsState(Motion.press())` 按压缩放（`graphicsLayer` 只动 scaleX/scaleY，不触发布局）；`LocalReduceMotion` 时静帧。
- `Role.Button` + `contentDescription="更多操作"` 读屏识别；内层 `.clickable` 消费点击、不冒泡触发整卡播放（与收藏按钮同机制）。

### 验证
- `scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（Java 20 + platform 37.0）改动后 `BUILD SUCCESSFUL in 1m 45s`、rebase 到最新远端后完整代码 `BUILD SUCCESSFUL in 1m 11s`（48 tasks）。
- 云端「Build APK」Run `46899730535`（`https://github.com/jty657/lx-music-compose/actions/runs/46899730535`），head_sha `d4854e44838b3bad491f42aa19abf9357523e288`，`status=completed`、`conclusion=success`，全 12 步骤 success（含 Static self-check 与 Build release APK），产物 `lingxu-music-apk` 16,241,069 字节。已 commit 并推送 master，远端 SHA 校验一致（本地=ls-remote=API=`d4854e4`）。

### 假设与待确认
- 上游 `measure()` 把菜单锚到按钮下方，移植版 `GlassDialog` 居中，行为一致、位置不同（全站既定交互）。
- 上游行尾仅更多按钮、无收藏；移植版保留「收藏 + 更多」并列，符合「保持现有功能不被破坏」。
- 本轮只对齐搜索页；歌单详情/榜单详情仍仅长按，留作后续逐页小步对齐。GUI 未执行（无真机），验证命令与预期见 `reports/04_verification.md`。
- 推送时 git HTTPS 端点两次 502、API 查询一次 502，均按任务要求重试；`git config --local http.version HTTP/1.1` 规避 502 后推送成功，令牌仅经环境变量/凭证助手使用、未入库、remote URL 干净。

---

## 第八十八轮：我的列表批量添加/移动补数量提示与成功 toast（本次）

> 对照上游 `lyswhut/lx-music-mobile` 的 `MusicMultiAddModal/Title.tsx` 与 `MusicMultiAddModal.tsx:47-71` 做低风险功能对齐。仅修改 `MyListsScreen.kt` 一个源码文件（+11/-1）；`scripts/selfcheck.py` 退出码 0；本地编译 + release 构建均通过；云端构建结果随提交后补记。零新增依赖、未改锁文件、不改路由/状态管理结构/播放内核/音源协议/采样边界。

### 功能（批量操作反馈对齐）
- **问题**：原版目标选择弹窗标题显示「将 N 首歌曲添加到…」，且添加/移动成功后 toast 明确告知；移植版标题仅「添加到/移动到」无数量，选目标后静默关窗退出多选，无成功反馈，用户无从确认是否写入。
- **处理**：标题拼「（${selected.size} 首）」；`dialogOptionClickable` 内在 `scope.launch` 之前先捕获 `moveCount = moved.size`、`targetName = target.name`（避免 `exitSelect()` 清空 `selected` 后取值为 0），落库后复用页内既有 `toast` GlassDialog 反馈「已添加/已移动 N 首到「目标列表名」」。移动模式仍从源列表移除、添加模式保留源列表，落库行为不变。

### UI / 动效 / 可访问性 / 性能
- 标题与 toast 均为纯文案变更，沿用既有 `title1`/`body1` 字号与 GlassDialog 样式，未新增样式变量、组件结构或动画参数。
- toast 复用页内既有对话框（无新增常驻组件），不改变动效；成功反馈本身提升可感知性。性能影响可忽略：仅多两次局部取值与一次字符串赋值，无 IO、无协程新增（复用既有 `scope.launch`）、无额外重组。

### 验证
- `scripts/selfcheck.py` 退出码 0；本地 `compileReleaseKotlin` `BUILD SUCCESSFUL in 1m 3s`；`assembleRelease` `BUILD SUCCESSFUL in 1m 23s`（48 tasks，APK 19,666,087 字节，仅既有 deprecation 警告）。
- 云端「Build APK」两次均 `conclusion=success`：push Run `46713757726`（https://github.com/jty657/lx-music-compose/actions/runs/46713757726）与 `workflow_dispatch` Run `46713769220`（head_sha `4bb52b6`），全 12 步骤 success（含 Static self-check、Build release APK），产物 `lingxu-music-apk` 16,240,740 字节。
- 已 commit 并推送 master：功能 commit `8d2cb98`、文档 commit `4bb52b6`。因 git HTTPS 端点持续 502，改经 GitHub Git Data API 重建同 SHA 对象并更新 ref，远端=本地=`4bb52b6` 校验一致。

### 假设与待确认
- 原版标题数量用主色 `c-primary-font` 强调，移植版为单色 Miuix `Text`，本轮仅把数量并入同色文案，未做单句内双色富文本（避免引入 AnnotatedString 的额外改动），属保守简化。
- toast 文案为中文硬编码，沿用本项目既有全站中文文案约定（原版走 i18n key），未接 i18n。
- 自动聚焦输入框（原版 `MusicPositionModal` 打开后 300ms `input.focus()`）本轮未实施：无真机验证条件下自动弹出软键盘存在遮挡/布局抖动风险，列入后续待确认。

## 第八十七轮：system 分享曲名去空格（本次）

> 对照上游 `lyswhut/lx-music-mobile` `src/utils/tools.ts:337-346` 的 `shareMusic` 做低风险功能对齐。仅修改 `ShareRepository.kt` 一个源码文件（+12/-2）；`scripts/selfcheck.py` 退出码 0；本地编译 + 云端构建均通过（云端首次网络抖动失败、重试成功，详见验证）。零新增依赖、未改锁文件、不改路由/状态管理结构/播放内核/音源协议/采样边界。

### 功能（system 分享文案去空格）
- **问题**：原版 `shareMusic` 的 system 分支 `musicTitle.replace(/\s/g, '')` 去掉曲名模板所有空白字符后再拼详情页链接，clipboard 分支保留原样；移植版两分支共用同一 `text`，system 分享保留了模板空格，与原版观感不一致。
- **处理**：拆出 `detailUrl = songPageUrl(musicInfo)`，clipboard 分支用显式按段拼装的 `text`（`detailUrl` 空时不产生尾随换行，等价原 `trimEnd()`）；新增 `systemText` 对 `musicTitle` 用 `Regex("""\s""")` 去空白后再拼链接，作为 `Intent.EXTRA_TEXT`。`EXTRA_SUBJECT` 与 UI 均不变。

### UI / 动效 / 可访问性 / 性能
- 纯数据处理改动，不涉及任何样式变量、组件结构、动画参数、深色模式、响应式布局与读屏语义。
- 性能影响：一次单行模板字符串的 `replace`，无 IO、无协程、无重组，可忽略；无新增动画，无需减弱动效降级。

### 验证
- `scripts/selfcheck.py` 退出码 0（改动前后各一次）；逻辑复刻 4 组断言全通过。
- 本地 `compileReleaseKotlin` `BUILD SUCCESSFUL in 59s`；`assembleRelease` `BUILD SUCCESSFUL in 1m 12s`（48 tasks，APK 19,666,087 字节）。
- 云端首次 Run `46699767429`（head_sha `d1e1e53`）failure：`Build release APK` 步骤 `UnknownPluginException`（`org.jetbrains.kotlin.plugin.compose:2.4.21` 在 Google/MavenRepo/Gradle Plugin Portal 均无法解析，发生在 `build.gradle.kts line 2`，本轮未触碰）——判定为插件仓库网络抖动，非代码问题（同代码本地编译成功）。按约定重试一次：`workflow_dispatch` Run `46702147847`（https://github.com/jty657/lx-music-compose/actions/runs/46702147847）`conclusion=success`，全 12 步骤 success，产物 `lingxu-music-apk` 16,240,056 字节。已 commit 并推送 master，远端 SHA 校验一致（本地=ls-remote=`d1e1e53`）。

### 假设与待确认
- 原版 system 分享标题用 i18n 文案 `share_card_title_music` / `share_title_music`，移植版 `EXTRA_SUBJECT` 沿用既有 `musicInfo.name`（行为差异，非本轮范围，保守不改）。
- 去空格用 Kotlin `Regex("""\s""")` 对齐原版 `/\s/g`，覆盖空格/Tab/换行等空白；中文歌名中的空格同样会被去除，与原版一致。
- GUI/真机未验证（无模拟器），验证命令与预期见 `reports/04_verification.md`。

## 第八十六轮：网络导入失败保留 URL 可改后重试

> 对照上游 `lyswhut/lx-music-mobile` 设置页音源网络导入 `UserApiEditModal/ScriptImportOnline.tsx:60-92` 的 `handleImport` 做低风险功能对齐。仅修改 `SourceViewModel.kt` / `SourceScreen.kt` 两个源码文件（+88/-33）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL；构建/云端结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理结构/播放内核/音源协议/采样边界/校验下载导入逻辑。

### 功能（网络导入失败就地重试）
- **问题**：原版 `handleImport` 下载失败/脚本过大/URL 无效仅 toast 提示、`return` 不关窗、保留 URL 供改后重试，仅 `handleImportScript` 成功后 `setVisible(false)` 关窗；移植版此前 `SourceScreen.kt` 点「导入」无条件 `showUrlInput=false` + `importUrl=""`，失败信息只经 `SourceViewModel.setStatus` 写到页尾 `statusMessage`，被 Dialog 遮挡不可见，用户必须重新打开、重新粘贴链接。此为 `ANALYSIS.md` 早期记录的待确认缺口。
- **处理**：`importFromUrl(url, onResult: (Boolean, String?) -> Unit = { _, _ -> })` 在无效 URL / 数量上限 / 下载失败 / 导入失败 4 个失败分支回传 `(false, 原因)`，成功分支回传 `(true, null)`；默认空 lambda 保证 `importFromClipboard()` 等其它调用方行为不变。Screen 端仅在 `ok` 时关窗并清空，失败时弹窗保持、URL 原样保留，用户可直接改链接重试。

### UI / 动效 / 可访问性
- 输入框下方新增失败原因 `Text`：`MiuixTheme.colorScheme.error` + `footnote1` + `fillMaxWidth`，沿用卡片内既有设计语言，随明暗主题与系统字号自适应。
- 一次性 alpha 淡入（`fadeIn(tween(if (reduceMotion) 0 else MotionFastMs))`），复用全站静帧降级；只动合成层、不触发布局、不拦截手势；所有 import 均为文件既有，零新增依赖。
- `Modifier.semantics { liveRegion = LiveRegionMode.Polite }`，失败原因礼貌播报（等价原版 toast 的无障碍语义）。
- 「网络导入」按钮打开弹窗、取消、dismiss 时清空 `urlImportError`，避免旧提示残留。

### 验证
- `scripts/selfcheck.py` 退出码 0（改动后 + 提交前各一次）。
- 本地 `assembleRelease`（Java 20 + platform android-37.0）`BUILD SUCCESSFUL in 2m`（48 tasks，29 executed/19 from cache，仅既有 deprecation 警告，APK 19,666,087 字节）。
- 云端 GitHub Actions「Build APK」Run `46688580436`（`https://github.com/jty657/lx-music-compose/actions/runs/46688580436`），head_sha `607033f542d17a86cbfc8f5f486f90908523dd12`，`status=completed`、`conclusion=success`，全 12 步骤 success（含静态自检与 Build release APK），产物 `lingxu-music-apk` 16,240,207 字节。已 commit 并推送 master，远端 SHA 校验一致（本地=ls-remote=`607033f`）。

### 假设与待确认
- 原版失败用 toast（浮层自动消失）；移植版无 toast 组件、不引入新依赖，改为弹窗内常驻错误行，关窗前可见、语义等价但呈现不同。
- 原版 URL scheme 不匹配时清空输入；移植版保留输入并提示「无效的 URL」，更利于就地改正（行为取舍）。
- 剪贴板导入仍走原页尾提示（默认空回调），未一并改造。
- GUI 未执行（无真机），验证命令与预期见 `reports/04_verification.md`。

## 第八十五轮：播放页播放时保持屏幕常亮

> 对照上游 `lyswhut/lx-music-mobile` v1.9.3 播放页 `screenkeepAwake` / `screenUnkeepAwake`（`PlayDetail/Vertical/index.tsx:36-43,46-71`、`Horizontal/index.tsx:25-52`）做低风险功能对齐。仅修改 `PlayerScreen.kt` 一个源码文件（+11/-1）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL；构建/云端结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（播放页屏幕常亮）
- **问题**：原版停留播放页（竖屏歌词页 / 横屏页）期间调用 `screenkeepAwake()` 保持屏幕常亮，切后台或离开页面 `screenUnkeepAwake()` 释放，避免看歌词时熄屏；移植版此前完全缺失该行为，看歌词需频繁点亮屏幕。
- **处理**：播放页根 `BoxWithConstraints` 的 Modifier 链尾加 `.then(if (state.isPlaying) Modifier.keepScreenOn() else Modifier)`。声明式 Modifier 随 `isPlaying` attach/detach，Compose 在离页/切后台时自动释放，无需手动配对唤醒锁或生命周期监听；`keepScreenOn` 为已确认存在于现有 Compose 依赖（`ui-api.jar` 的 `androidx.compose.ui.KeepScreenOnKt`）的顶层扩展，零新增 import 依赖。

### UI / 动效 / 可访问性
- 无颜色、尺寸、圆角、阴影改动；不触发布局、不拦截手势。
- 无新增动画，无需 `prefers-reduced-motion` / `LocalReduceMotion` 降级。
- 不涉及读屏语义变更；屏幕常亮为播放页系统级行为，与 TalkBack 无关。

### 验证
- `scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（Java 20 + platform android-37.0）`BUILD SUCCESSFUL in 1m 29s`（48 tasks，`compileReleaseKotlin`/`assembleRelease` 均 executed）。
- 云端 GitHub Actions「Build APK」Run `46677144058`（`https://github.com/jty657/lx-music-compose/actions/runs/46677144058`），head_sha `29e562080fdfec4fd4525ded3a8ab02317c6e843`，`status=completed`、`conclusion=success`，全 12 步骤 success（含静态自检与 Build release APK），产物 `lingxu-music-apk` 16,238,427 字节（≈16.2MB）。已 commit 并推送 master，远端 SHA 校验一致（本地=API=ls-remote=`29e5620`）。

### 假设与待确认
- 上游常亮由「歌词页激活 / 横屏页进入」驱动（`showLyricRef.current` + 页面可见性），移植版为单页（封面+歌词同屏），采用 `isPlaying` 为门禁：播放时常亮、暂停即熄屏省电。语义接近但非严格等价（上游暂停但停留歌词页仍常亮；本轮暂停即释放）。若需严格「进页即常亮」，可将条件改为无条件 `Modifier.keepScreenOn()`，代价是暂停停留时也常亮、更耗电。
- GUI 未执行（无真机），验证命令与预期见 `reports/04_verification.md`。

## 第八十四轮：音源页补齐原版「当前启用音源初始化状态」常驻标签

> 对照上游 `lyswhut/lx-music-mobile` v1.9.3 设置页音源列表 `Source.tsx:69-90,105`（`useStatus` + `getApiStatus`）做低风险功能对齐。仅修改 `SourceViewModel.kt` / `SourceScreen.kt` 两个源码文件（+39/-0）；`scripts/selfcheck.py` 退出码 0；本地 `assembleRelease` BUILD SUCCESSFUL；构建/云端结果见本轮小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界/切换/导入/删除逻辑。

### 功能（当前启用音源初始化状态）
- **问题**：原版对当前选中的自定义音源常驻显示 `[初始化成功/初始化中/初始化失败]`（`Source.tsx` 的 `getApiStatus`，文案 `lang/zh-cn.json:284-286`）；移植版此前状态只在页尾 `statusMessage` 瞬时闪现，切换完成后无从回看。
- **处理**：`SourceViewModel` 暴露引擎已有的 `status` StateFlow（`apiStatus`，零新增协程/偏好键）；`SourceScreen` 在 `inUse` 自定义音源卡名字下新增 `[状态]` 标签，三态映射与上游逐字等价（`status`→成功 / `message=="initing"`→进行中 / 其余→失败）。

### UI / 动效 / 可访问性
- 成功态取 `colorScheme.primary`、其余取 `onSurfaceVariantSummary`，随主题自适应；`footnote1` 字号、`maxLines=1`，与卡片内 description 行同设计语言，不挤占名称省略空间。
- 无装饰性动效；状态切换经合成层文字更新、不触发布局。
- `contentDescription="音源状态：X"` + `liveRegion=Polite`，初始化结果礼貌播报；仅 `inUse` 渲染，`ApiStatus(false,"")` 初始态在内置源模式下不显示。

### 验证
- `scripts/selfcheck.py` 退出码 0；本地 `assembleRelease`（JDK 20 + platform android-37.0）`BUILD SUCCESSFUL in 2m 44s`（48 tasks，`compileReleaseKotlin`/`assembleRelease` 均 executed）。
- 云端 GitHub Actions「Build APK」Run `46666106715`（head_sha `bda7924036b4`）`conclusion=success`，全 12 步骤 success（含静态自检与 Build release APK），产物 `lingxu-music-apk` 16,238,247 字节（≈16.2MB）。已 commit 并推送 master，远端 SHA 校验一致（本地=API=`bda7924036b4`）。

### 假设与待确认
- 上游标签拼名字后同一行，移植版置名字下方一行（名称行已有省略 + 「✓ 使用中」，同业拥挤）；语义等价、属视觉取舍。
- GUI 未执行（无真机），验证命令与预期见 `reports/04_verification.md`。

## 第八十三轮：音源页补齐原版 user_api_note 恶意脚本安全警示（本次）

> 对照上游 `lyswhut/lx-music-mobile` 音源弹窗 `UserApiEditModal/index.tsx:117-119`（`user_api_note`）做低风险功能/文案对齐。
> 仅修改 `SourceScreen.kt` 一个源码文件（+19/-0）；`scripts/selfcheck.py` 退出码 0；构建结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界/ViewModel/导入逻辑。

### 功能（安全警示）
- **问题**：原版音源弹窗在列表下方常驻 `user_api_note`「提示：虽然我们已经尽可能地隔离了脚本的运行环境，但导入包含恶意行为的脚本仍可能会影响你的系统，请谨慎导入。」（`lang/zh-cn.json:491`）；移植版 `SourceScreen.kt:171` 注释声称对齐 `user_api_readme + FAQ + user_api_note`，但只渲染了 readme 前缀 + FAQ 按钮，漏实现 note——导入第三方脚本时用户看不到恶意脚本风险提示。
- **处理**：在 FAQ 行下方补齐该提示（1:1 文案），`footnote1` 字号 + `onSurfaceVariantSummary` 次要色，与上方 readme 同一设计语言、`fillMaxWidth` 自适应宽度。

### 动效 / 可访问性
- 一次性 alpha 淡入（0→1，`MotionFastMs` 160ms 量级），复用全站 `LocalReduceMotion` 开关：关动画时 `tween(0)` 静帧直达；`AnimatedVisibility + fadeIn` 均为文件既有 import，零新增 import。
- 只动 alpha（合成层）、不触发布局、不拦截手势；`noteAppeared` 用 `remember` + `LaunchedEffect(Unit)` 保证每次进入音源页只淡入一次。

### 假设与待确认
- 文案 1:1 复刻上游简体中文；本项目无多语言框架，与全站其余文案一致采用硬编码中文，未引入 i18n（避免重依赖）。
- 原版该提示为静态常驻文本、无入场动画；本轮加 160ms 一次性淡入属「动效优化」的低风险打磨（纯 alpha、静帧降级），视觉语义不变。若需严格静态可去掉 `AnimatedVisibility` 包裹。
- 高价值差异项（`isS2t` 简繁歌词、蓝牙歌词、`isAgreePact` 协议弹窗、明暗分设皮肤）仍为中高风险或需产品/法务确认，按默认策略跳过并记录（详见 `ANALYSIS.md`）。

### 云端构建
- GitHub Actions「Build APK」Run `46514218735`（`https://github.com/jty657/lx-music-compose/actions/runs/46514218735`），head_sha `e4ffe7a6cfc82deb3b882023686e90dbdcabbfdf`，`status=completed`、`conclusion=success`。
- 全 12 步骤 success：Set up job / Checkout / Set up JDK 21 / Setup Android SDK / Grant execute permission / **Static self-check (Kotlin sources)** / **Build release APK (debug-signed)** / Rename APK / Upload APK artifact / Post Set up JDK 21 / Post Checkout / Complete job。
- 产物 `lingxu-music-apk`（16,235,841 bytes）。本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 26s`（APK 19MB）。
- 提交 `e4ffe7a`（feat 源码）+ 本 docs 提交已推送 master；`git ls-remote` 远端 SHA = API head SHA = 本地 HEAD；推送凭证仅临时用于 URL 嵌令牌，remote 保持干净 https 地址，未写入仓库文件。

---

## 第八十二轮：搜索框补齐一键清除按钮：对齐原版 SearchInput clearBtn（本次）

> 对照上游 `lyswhut/lx-music-mobile` `SearchInput.tsx` / `Input.tsx` 的 `clearBtn` 做低风险功能补齐。
> 仅修改 `SearchScreen.kt` 一个源码文件（+37/-0）；`scripts/selfcheck.py` 退出码 0；
> 构建结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界/ViewModel。

### 功能（一键清除搜索词）
- **问题**：原版搜索输入框非空时右侧显示清除按钮（`Input.tsx:124-127` 的 `clearBtn`，`SearchInput.tsx` 的 `handleClearText` 清空文本并 `onSubmit('')` 回热搜/历史引导页）；移植版此前无该按钮，清空长关键词需长按全选或逐字删除，与原版交互不一致。
- **处理**：Miuix `TextField` 新增 `trailingIcon`：仅 `textFieldState.text.isNotEmpty()` 时渲染 `MiuixIcons.Clear`，点击 `setTextAndPlaceCursorAtEnd("")`。清空后既有 `snapshotFlow { textFieldState.text.toString() }` 监听触发 `viewModel.resetForBlank()` 回到引导页——与原版 `handleClearText → onSubmit('')` 等价，未新增任何状态链或 ViewModel 方法。
- 使用 `trailingIcon` 官方槽位（经 miuix-ui-api 字节码确认签名），避免 `Box` 叠加导致文字被遮挡；图标尺寸 20dp、命中区 48dp（`Dimens.TouchTarget`）。

### 动效 / 可访问性
- 按压反馈复用全站 `Motion.press()` 弹簧（`animateFloatAsState`，target 0.85f→1f，`graphicsLayer` 只动 scaleX/scaleY），与全站图标键手感一致；`LocalReduceMotion` 时不缩放（静帧）。
- `contentDescription="清空搜索词"` + `role = Role.Button`，读屏可识别；`indication = null` 去掉系统涟漪，视觉由自绘缩放反馈承接。

### 假设与待确认
- 原版清除按钮在文本为空时隐藏、非空时显示，本轮 1:1 对齐（`if (text.isNotEmpty())`）。
- 原版 `handleClearText` 额外调用 `onSubmit('')`；移植版通过既有 `snapshotFlow → resetForBlank()` 达成同一结果，无需改动搜索提交链。视觉行为一致，属移植层等价实现。
- 图标取 Miuix 内置 `MiuixIcons.Clear`（项目既有依赖），未引入上游 RN 的图标资源，符合项目设计语言。

### 云端构建
- GitHub Actions「Build APK」Run `46506007725`（`https://github.com/jty657/lx-music-compose/actions/runs/46506007725`），head_sha `3bface079890ab9b0786998be5e5d1859eba25bd`，`status=completed`、`conclusion=success`。
- 全 12 步骤 success：Set up job / Checkout / Set up JDK 21 / Setup Android SDK / Grant execute permission / **Static self-check (Kotlin sources)** / **Build release APK (debug-signed)** / Rename APK / Upload APK artifact / Post Set up JDK 21 / Post Checkout / Complete job。
- 本轮按项目约定（本地容器无 Java）由 GitHub Actions 云端构建；`scripts/selfcheck.py` 静态自检退出码 0。
- 提交 `3bface0`（feat 源码）+ 本 docs 提交已推送 master；推送凭证仅用于 API 调用，未写入仓库配置/文件（remote 保持干净 https 地址）。

---

## 第八十一轮：搜索联想下拉从顶部展开/收起动效对齐原版 SearchTipList

> 对照上游 `lyswhut/lx-music-mobile` `components/SearchTipList/index.tsx` 做低风险动效对齐。
> 仅修改 `SearchScreen.kt` 一个源码文件（+18/-5）；`scripts/selfcheck.py` 退出码 0；
> 构建结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界/ViewModel。

### 动效（联想下拉展开/收起）
- **问题**：移植版搜索联想下拉此前只有 `fadeIn/fadeOut`（纯 alpha），点联想词/清空输入时整块淡出，缺少原版 `handleShow/handleHide` 的「从搜索框下缘垂落展开、向上收起」方向感。
- **处理**：新增 `suggestionScale`（`animateFloatAsState`，target = `showSuggestions ? 1f : 0f`，`tween(suggestionTransitionMs)`）；内容 `Column` 加 `graphicsLayer { scaleY = suggestionScale; transformOrigin = TransformOrigin(0f,0f) }`——置顶缩放等价复刻原版 `translateY=-h/2 + scaleY 0→1`，无需测量高度；叠加在既有淡入淡出之上。
- 只动合成层 transform/alpha、不触发布局；时长沿用 `MotionBaseMs`(240ms，与原版 300ms 同量级、落在 150–300ms 区间)；`LocalReduceMotion` 时 `tween(0)` 静帧；退场沿用 `lastSuggestions` 保留最后一版词条，收起的是真实内容。

### 假设与待确认
- 原版含 `translateY` + `scaleY` 双 transform，本轮用「置顶 scaleY」单变换等价复刻垂落观感，非逐帧 1:1，需产品确认视觉严格度。
- 原版「点击下拉下方空白收起联想」(`onPressBg`) 未实现：移植版联想下拉内嵌于内容 Column（非绝对定位覆盖），加拦截层会牵动下方引导区/结果列表点击，属布局结构调整，按默认策略跳过并记录。
- 时长沿用项目统一 token 240ms 而非上游 300ms，以保持全站动效一致性。

### 云端构建
- GitHub Actions「Build APK」Run `46492951069`（`https://github.com/jty657/lx-music-compose/actions/runs/46492951069`），head_sha `e2f6fc7dd4fca3b2c4974a54e305c444c0023f87`，`status=completed`、`conclusion=success`。
- 全步骤 success：Set up job / Checkout / Set up JDK 21 / Setup Android SDK / Grant execute permission / **Static self-check (Kotlin sources)** / **Build release APK (debug-signed)** / Rename APK / Upload APK artifact / Post 步骤。
- 产物 `lingxu-music-apk`（16,231,378 bytes）已上传。
- 本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 49s`（48 tasks，APK 19MB，仅既有 deprecation 警告）。
- 提交 `e2f6fc7`（feat 源码）+ 本 docs 提交已推送 master；`git ls-remote` 远端 SHA = API head SHA = 本地 HEAD；推送凭证未写入仓库配置/文件（extraheader/URL token 仅临时使用，remote 保持干净 https 地址）。

---

## 第八十轮：歌单详情头部信息对齐（数据已解析却被丢弃）

> 对照上游 `lyswhut/lx-music-mobile` `SonglistDetail/Header.tsx` 做低风险 UI 补齐。
> 仅修改 `SongListDetailScreen.kt` 一个源码文件（+100/-4）；`scripts/selfcheck.py` 退出码 0；
> 构建结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能 / UI（歌单详情头部）
- **问题**：`SongListDetail` 模型已含 `img/desc/author/playCount`，`BuiltinSdkBridge.parseSongListDetail()` 已解析、`MusicRepository` 已原样返回，但 `SongListDetailViewModel.load()` 只回传 `.list`，头部字段在 UI 层被丢弃——详情页顶栏后直接是「播放全部/收藏歌单」，无封面、无简介、无播放量，视觉层级缺失。
- **处理**：ViewModel `load()` 回调 `(List<MusicInfo>, String?)` → `(SongListDetail, String?)`，成功回传完整详情、失败回传空壳；Screen 新增 `listInfo` 状态（仅首屏成功写入，翻页不覆盖）；新增私有 `SongListDetailHeader` 展示 70dp 封面（`TrackCover`）+ 播放量角标（黑底半透明、白字、单行省略）+ 歌单名（单行省略）+ 简介（最多 4 行省略，对齐上游 `numberOfLines=4`）。

### 动效 / 可访问性
- 播放量角标复刻上游 `CountText` 的 opacity 0→1 入场：`animateFloatAsState` + `MotionBaseMs`(240ms) 对齐上游 250ms 量级，只动 alpha（合成层）、不触发布局；`LocalReduceMotion` 时 `tween(0)` 静帧；`remember(info)` 使动画只在首屏数据到位时起播一次、翻页不重播。
- 角标补 `contentDescription="播放量 N"` 读屏语义；标题/简介/播放量均单行或最多 4 行省略，长文本不撑高列表；简介色取 `onSurfaceVariantSummary` 自适应明暗。
- `TrackCover` 复用既有 LRU 缓存/并发门控/淡入，无新增网络请求/协程/IO/偏好键/依赖；头部数据来自首屏已有响应。

### 假设与待确认
- 上游 `CountText` 入场含 translateY 10→0，本轮保守只做 opacity 渐显（纯 alpha、更低风险）；封面圆角沿用项目 `Dimens.CornerS`(8dp) 而非上游 4dp（沿用现有设计语言）。两项为视觉细节，需产品确认是否严格 1:1。
- 高价值差异项（`isS2t` 简繁歌词、蓝牙歌词、`isAgreePact` 协议弹窗、明暗分设皮肤）为中高风险或需产品/法务确认，按默认策略跳过并记录（详见 `ANALYSIS.md`）。

### 云端构建
- GitHub Actions「Build APK」Run `46485659703`（`https://github.com/jty657/lx-music-compose/actions/runs/46485659703`），head_sha `c27cc2d5f7feb6ef0010546cba58ad30f843a9bc`，`status=completed`、`conclusion=success`。
- 全步骤 success：Set up job / Checkout / Set up JDK 21 / Setup Android SDK / Grant execute permission / **Static self-check (Kotlin sources)** / **Build release APK (debug-signed)** / Rename APK / Upload APK artifact / Post 步骤。
- 产物 `lingxu-music-apk` 已上传（Run 产物）。
- 提交 `6c87254`（feat 源码）+ `c27cc2d`（docs 文档）已推送 master；`git ls-remote` 远端 SHA = API head SHA = 本地 HEAD = `c27cc2d`；推送凭证未写入仓库配置/文件（extraheader/URL token 仅临时使用，事后 `git remote set-url` 复位为干净地址）。

---

## 第七十九轮：播放页歌词上下缘渐隐（对齐原版 fadingEdgeLength）

> 对照上游 `lyswhut/lx-music-mobile` 歌词列表 `fadingEdgeLength={100}`（`Vertical/Lyric.tsx:326`）做低风险 UI 对齐。
> 仅修改 `PlayerScreen.kt` 一个源码文件（+35）；`scripts/selfcheck.py` 退出码 0；
> 本地 `assembleRelease`（JDK 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 51s`（48 tasks，APK 19MB，无警告）；
> 云端构建结果见本轮「云端构建」小节。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### UI / 动效（歌词上下缘渐隐）
- 历史多轮以「`Modifier.fadingEdge` 为实验性 API、本地无法编译验证」为由跳过该差异项。本轮改用**稳定 API**：在 `LyricView` 的 `BoxWithConstraints` 内、`LazyColumn` 之上叠加顶部/底部两层 `Box + Brush.verticalGradient` 静态遮罩（`surface → Transparent` / `Transparent → surface`），视觉等价 RN 的 `fadingEdgeLength=100`，不触碰任何实验 API。
- 纯绘制层：无 `pointerInput`/`clickable`，点击与滚动照常穿透到 `LazyColumn`，点歌词跳转、手动回看、自动跟随均不受影响；只覆盖上下缘、中间视区无遮挡。
- 高度 `100.dp.coerceAtMost(maxHeight * 0.25f)`：窄屏/小窗收至 25% 视高以内，避免遮住大半歌词（保守值）。
- 静态视觉遮罩而非动画，无需 `LocalReduceMotion` 降级；底色取 `colorScheme.surface` 自适应明暗，与同页次控制行/播放模式行渐隐语言一致。

### 假设与待确认
- 原版 `fadingEdgeLength=100` 单位为 dp，遮罩取 100dp 对齐；窄屏降级至 25% 视高属保守调整（无现成 token）。
- 静态遮罩无动画，符合 `prefers-reduced-motion`（无需降级）；只动合成层 alpha 绘制，不触发布局、无 IO、无新增协程/偏好键。
- 高价值差异项（`isS2t` 简繁歌词、蓝牙歌词、`isAgreePact` 协议弹窗、明暗分设皮肤）为中高风险或需产品法务确认，按默认策略跳过并记录（详见 `ANALYSIS.md`）。

### 云端构建
- GitHub Actions「Build APK」Run `46470743642`（`https://github.com/jty657/lx-music-compose/actions/runs/46470743642`），head_sha `61ea0edb82bf0e2b11ff537c4ea3c23804f6c70d`，`status=completed`、`conclusion=success`。
- 全步骤 success：Set up job / Checkout / Set up JDK 21 / Setup Android SDK / Grant execute permission / **Static self-check (Kotlin sources)** / **Build release APK (debug-signed)** / Rename APK / Upload APK artifact / Post 步骤。
- 产物 `lingxu-music-apk`，16,228,880 字节（约 16.2MB），未过期。
- 提交 `61ea0edb82bf0e2b11ff537c4ea3c23804f6c70d` 已推送 master；`git ls-remote` 远端 SHA = 本地 SHA = API head SHA = `61ea0ed`；推送凭证未写入仓库配置/文件。

---

## 第七十八轮：评论页功能对齐（Tab 各自总数 + 右上角刷新键）

> 对照上游 `lyswhut/lx-music-mobile` 评论页 `Comment/index.tsx` 做低风险功能补齐，延续上一轮「评论快捷入口」。
> 仅修改 `CommentScreen.kt` / `CommentViewModel.kt` 两个源码文件（+74/-13）；`scripts/selfcheck.py` 退出码 0；
> 本地 `assembleRelease`（Java 20 + platform 37.0）`BUILD SUCCESSFUL in 2m 16s`（48 tasks，仅既有 deprecation 警告）；
> GitHub Actions「Build APK」Run `46462261651`（head_sha `4ab117bc`）`conclusion=success`（全步骤 success，产物 lingxu-music-apk 16.2MB）；已 commit 并推送 master，远端 SHA 校验一致。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（对齐原版 Comment 页）
- **Tab 各自总数**：原版 `tabs` 用 `t('comment_tab_hot', { total: hot ? (hot) : '' })` 在「热门/最新」标签带各自条数，移植版此前仅有一个聚合「共 N 条」。本轮把 `hotTotal`/`newTotal` 暴露为只读 State，标签改为 `热门 (N)` / `最新 (N)`，总数为 0 时不带括号（与原版一致）；聚合 `total` 保留为公开状态兼容。
- **右上角刷新键**：原版右上角常驻 `available_updates` 图标，移植版无。本轮用 `MiuixIcons.Refresh` 补刷新键，点击走 ViewModel 新增的 `refresh()`（跳过「同曲已加载」守卫，强制重新拉取两个 Tab 第一页）。移植版歌曲由路由固定传入，刷新语义适配为「重新拉取当前歌曲」而非原版「切到正在播放的歌」。

### UI / 动效 / 可访问性
- 刷新键复用全站图标键手感：48dp 热区（[Dimens.TouchTarget]）、按压缩放 0.9（[Motion.press]）、无涟漪、`LocalReduceMotion` 静帧降级；`contentDescription="刷新评论"` + `Role.Button` 读屏语义。
- Tab 总数变化由 `mutableStateOf` 精准重组，仅标签文本更新，不触发评论列表重组；移除静态「共 N 条」避免与 Tab 总数语义重复。

### 假设与待确认
- 原版刷新语义为「切到当前正在播放的歌」，移植版歌曲由路由固定传入且评论页为独立 Screen，故适配为「重新拉取当前歌曲」；不切歌、不碰播放/路由/状态管理结构。
- 上游 tab 标签无空格（`热门(12)`），移植版采用 `热门 (12)`（数字前加空格，符合中文排版），语义等价。
- 高价值差异项（`isS2t` 简繁歌词、蓝牙歌词、`isAgreePact` 协议弹窗、明暗分设皮肤）为中高风险或需产品/法务确认，按默认策略跳过并记录。

### 云端构建
- GitHub Actions「Build APK」Run `46462261651`（`https://github.com/jty657/lx-music-compose/actions/runs/46462261651`），head_sha `4ab117bc897b79d5a83eb57e8e4cb6a295f8dfe9`，`status=completed`、`conclusion=success`。
- 全步骤 success：Set up job / Checkout / Set up JDK 21 / Setup Android SDK / Grant execute permission / Static self-check / Build release APK / Rename APK / Upload APK artifact / Post 步骤。
- 产物 `lingxu-music-apk`，16,227,990 字节（约 16.2MB），未过期。
- 提交 `4ab117bc897b79d5a83eb57e8e4cb6a295f8dfe9` 已推送 master；`git ls-remote` 远端 SHA = 本地 SHA，校验一致；推送凭证未写入仓库配置/文件。

---

## 第七十七轮：播放页补齐评论快捷入口 + 次控制行双侧渐隐

> 对照上游 lx-music-mobile 播放页常驻 `CommentBtn` 做低风险功能补齐，并做一处 UI 可发现性打磨。
> 仅修改 `PlayerScreen.kt` 一个源码文件（+45/-4），`scripts/selfcheck.py` 退出码 0；
> 本地 `assembleRelease`（Java 20 + platform 37.0）`BUILD SUCCESSFUL in 1m 51s`；GitHub Actions「Build APK」Run `46447295608`（head_sha `8f330214`）`conclusion=success`（全步骤 success，产物 lingxu-music-apk 16.2MB）；已 commit 并推送 master，远端 SHA 校验一致。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（播放页评论快捷入口）
- 上游横屏 Header / 竖屏 MoreBtn 均常驻 `CommentBtn`（`icon="comment"` → `pushCommentScreen`），移植版此前评论入口仅在歌曲长按菜单里，播放页一步不可达。本轮次控制行（分享与定时之间）新增 `MiuixIcons.Messages` 评论键，点击复用既有 `Screen.Comment` 导航，传参与 `SongActionMenu` 逐字段一致；本地歌曲仍显示入口（对齐上游无条件渲染），由评论页展示「暂无评论」。

### UI / 动效（次控制行双侧渐隐）
- 新增评论键后次控制行共 8 键；新增对称的左侧渐隐（原仅有右侧），`canScrollBackward` 驱动，两侧只在对应方向可滚动时出现、到端头淡出，不常驻遮挡端点按钮。
- 渐隐只动 alpha（合成层）、`derivedStateOf` 精准重组、底色 `colorScheme.surface` 自适应明暗，`LocalReduceMotion` 静帧降级；评论键复用 `PlayerIconButton` 48dp 热区/按压缩放/读屏语义。

### 假设与待确认
- 上游评论入口无条件渲染，本地歌曲入口由评论页展示「暂无评论」；冷启动空态点击无副作用。
- 左侧渐隐底色与同页播放模式行、设置页定时行既有渐隐一致；高价值差异项（`isS2t`/蓝牙歌词/协议弹窗/明暗分设皮肤）为中高风险或需产品法务确认，按默认策略跳过并记录。

---

## 第七十六轮：修复评论模块编译错误 + 不喜欢列表批量编辑（本次）

> 对比上游 lx-music-mobile v1.9.4 做低风险功能补齐，并修复上一提交遗留的阻塞性编译错误。
> 共修改 5 个源码文件（+79/-7），拆为 2 个语义化 commit：`52d37bb`（fix）、`cf688c4`（feat）。
> `scripts/selfcheck.py` 退出码 0；本地 `compileReleaseKotlin`（36s）+ `assembleRelease`（1m25s，APK 19MB）均 `BUILD SUCCESSFUL`；
> 规则解析 Python 复刻 6 组断言全过；GitHub Actions「Build APK」Run `46437021162`（head_sha `cf688c44`）success，产物 `lingxu-music-apk` 已生成。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。已 commit 并推送 master，远端 SHA 校验一致。

### 必要修复（评论模块，commit `52d37bb`）
- 基线 HEAD `540a7d2` 编译失败（云端 Run `46352041149` = failure）：`CommentViewModel` 使用 `by mutableStateOf` 委托却缺 `getValue`/`setValue` import，连锁引发十余处类型错误；`CommentScreen` 把 dp 常量 `ContentMaxWidth` 当 Composable 调用、委托属性 `errorMessage!!` 智能转换失败、`Modifier.animateListItem()` 写法错误。逐项最小修复后基线恢复可构建。

### 功能对齐（不喜欢列表，commit `cf688c4`）
- **多行批量编辑**：原版 `core/dislikeList.ts overwirteDislikeInfo` 是多行文本一次覆盖全部规则，移植版此前仅有单行添加 + 逐条删除。本轮 `DislikeRepository.replaceAll`（去首尾空白/去空行/去单独 @/distinct，复用 Mutex 与原子写盘）+ `SettingViewModel.replaceDislikeRules` + 设置页弹窗多行文本框（进入按当前规则预填）+「批量保存」礼貌提示条数；原交互保留，渐进增强。
- **动效**：批量框入场 alpha 淡入（MotionBaseMs 240ms，合成层、不触发布局），`LocalReduceMotion` 静帧降级；批量保存复用 `TextActionButton`（48dp 热区、按压缩放、读屏语义）。

### 假设与待确认
- 上游 `isAutoCleanPlayedList`/`homePageScroll`/`drawerLayoutPosition`/`sync.enable`/`isS2t`/蓝牙歌词均因架构差异或高风险，按默认策略跳过并记录（详见 `ANALYSIS.md`）。
- 视觉沿用 Miuix 主题变量与 LX Music 交互习惯；零新增依赖、无大范围重构。

## 第七十五轮：热搜 all 多源聚合 + 联想词源固定 kw（本次）

> 功能对齐上游 lx-music-mobile 搜索页两处真实差异，低风险、可回滚。
> 共修改 2 个源码文件（`SearchViewModel.kt` +68/-9、`SearchScreen.kt` +14/-4），`scripts/selfcheck.py` 退出码 0；
> 本地 `compileReleaseKotlin` + `assembleRelease`（JDK 20 + SDK 37.0）均 `BUILD SUCCESSFUL`；
> 词频合并算法 Python 复刻 4 组断言全过；GitHub Actions「Build APK」Run `46304935833`（head_sha `f6f28ec`）`conclusion=success`（全步骤 success，含静态自检、Build release APK、Rename、Upload artifact）。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能对齐（搜索）
- **热搜 `all` 聚合**：上游 `core/hotSearch.ts` 并发取 5 源、按词频合并降序取 `sources*10=50` 条（单源 `slice(0,20)`）；移植版此前把 `all` 降为 kw 单源且仅取 12 条，「全部」热搜明显单一偏少。本轮在 ViewModel 层用现有 `getHotSearch(s)` 并发 5 源、词频合并（同频字典序）、取 50 条；单源取 20 条。加 `hotSeq` 版本锁防切源竞态。
- **联想词源固定 kw**：上游 `store/search/state.ts` 的 `temp_source: 'kw'`（类型被注释为字面量）、`tipListInfo.source: 'kw'`，且仅 kw 源提供 tipSearch 模块；移植版此前把联想源设为当前 chip 源，选 kg/tx/wy/mg 时 bridge 取不到 tipSearch → 联想下拉恒空。本轮把 `tipSource` 固定 kw，与搜索 chip 音源解耦。

### UI / 动效
- 热搜条目由 12 增至 50，单行 `LazyRow` 横向滚动难以纵览，改 `FlowRow` 自动换行（对齐上游 flexWrap），纵占更省；复用整体淡入 `guideAlpha`。
- `FlowRow` 非 LazyList，移除仅限 `LazyItemScope` 的 `animateListItem()`；热搜块整体入场淡入仍保留，减弱动效静帧降级。
- 词频合并为纯内存 O(n) 计算，仅切源/首次进入触发，无 IO、无布局抖动。

### 假设与待确认
- 上游 `setLists` 不滤空串（会显示空白 chip），本轮加 `isNotEmpty()` 防御性过滤；真实 SDK 不返回空词，正常数据下算法与上游完全一致（Python 复刻 4 组断言通过）。
- 上游联想 `temp_source` 为硬编码字面量 'kw'，本轮固定 kw 与之语义对齐；用户音源不提供热搜/联想，沿用既定架构。
- 高价值差异项（`isS2t` 简繁歌词、蓝牙歌词、同步/评论）仍为高风险大工程，按默认策略跳过并记录。

---

## 第七十四轮：播放页次控制行右滑渐隐提示

> 功能已与上游高度对齐（73 轮迭代），本轮按任务要求聚焦一处低风险 UI 可发现性改进。
> 仅修改 1 个源码文件（`PlayerScreen.kt`，+29/-1），`scripts/selfcheck.py` 退出码 0；
> 本地 `assembleRelease`（JDK 20 + SDK 37.0）`BUILD SUCCESSFUL in 2m 11s`；GitHub Actions「Build APK」Run `46299768291`（head_sha `c22ae1a`）`conclusion=success`。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### UI / 动效（次控制行可发现性）
- **问题**：播放页次控制行历史逐步增至 7 键并改为横向可滚动，但无任何「可右滑」提示；窄屏 / 大字号下末尾「播放设置」键被裁切，用户无从得知可滑动（分析报告 B1/D5 待确认项）。
- **修复**：滚动状态提为具名 `actionScrollState`；`Row` 外包 `Box(Modifier.fillMaxWidth())`，叠右侧渐隐层（36×48dp，`Brush.horizontalGradient` 透明→surface，`AnimatedVisibility` + `derivedStateOf canScrollForward`）——只在还能右滑时出现、滚到底淡出，不常驻遮挡末尾设置键。复用同页播放模式行同款成熟模式。
- **降级**：`fadeIn/fadeOut(tween(if (reduceMotion) 0 else MotionFastMs))`，减弱动效静帧降级；只动合成层 alpha，不触发布局；渐隐层无语义、读屏不播报，原 7 键热区与语义不变。

### 假设与待确认
- 渐隐底色取 `colorScheme.surface`，与播放模式行渐隐一致；`theme.dynamicBg` 光晕区仍为 surface 底，无需额外取色。
- 高功能差异项（`isS2t` 简繁歌词、蓝牙歌词、同步/评论）仍为高风险大工程，按默认策略跳过并记录。

---

## 第七十三轮：清除链接缓存功能对齐 + 菜单禁用态动效打磨

> 对照上游 lx-music-mobile v1.9.0「歌曲菜单 → 清除链接缓存」（`utils/data.ts:348 clearMusicUrlByMusic` / `:344 hasMusicUrlByMusic`）做低风险功能对齐，并做一处 UI/动效打磨。
> 共修改 3 个源码文件（+48/-10），`scripts/selfcheck.py` 退出码 0（改动前后各一次）；
> 缓存逻辑 Python 复刻 4 组断言全通过；本地无 Android SDK platform 37，按约定由云端构建，GitHub Actions「Build APK」Run `46294781759`（head_sha `c97181b`）`conclusion=success`（含静态自检、Build release APK 全步骤成功，产物 16.2MB）。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（清除链接缓存实际生效）
- **问题**：上游 v1.9.0 新增「歌曲菜单清理 URL 缓存」（当某首歌拿到错误链接时手动清除、下次重新取链）。移植版菜单按钮虽在，但 `PlayerRepository.clearMusicUrl` 只清队列里的 `meta.filePath`，未清真正被 `getOnlineMusicUrl`（`MusicRepository.kt:243-248`）优先命中的 `MetaCache.urlCache`——清完下次解析仍命中旧链，功能等于无效。`MetaCache.invalidateUrl` 原已存在却无人调用。
- **修复**：`clearMusicUrl(musicId, source)` 补 source 参数，先判 `inQueue || inCache` 决定是否可清，调用 `MetaCache.invalidateUrl(source, musicId)` 清掉 `source|id|` 前缀下各音质档 URL，再清 filePath/current，返回是否清到（与原版一致：无缓存时按钮置灰）。
- **置灰对齐**：新增 `MetaCache.hasUrl(source,id)`（对齐原版 `hasMusicUrlByMusic`，只认未过期项、口径与 `getUrl` 的 TTL 淘汰一致），菜单 `hasCachedUrl` 从只看 filePath 改为 `filePath || hasUrl`——队列无此曲但 urlCache 有命中时不再错误置灰。用 `snapshot().entries` 避免 `get()` 对 LRU 顺序的副作用。

### UI / 动效（菜单禁用态）
- `MenuRow` 禁用态 summary 此前恒用 `onSurfaceVariantSummary`（不置灰），正文已淡、副标题仍亮，视觉层级倒挂；本轮 summary 改用与正文一致的 `contentColor`。
- 可用/禁用态内容色改用 `animateColorAsState` + `tween(if (reduceMotion) 0 else MotionFastMs)` 平滑切换，消除「清除缓存后按钮变灰」的硬切；减弱动效静帧降级。只动 Color（合成层）、不触发布局，热区/按压缩放/读屏语义不变。

### 假设与待确认
- 移植版 URL 缓存为内存 LRU（10 分钟 TTL），冷启动后重新取链，与原版落盘缓存的已知差异（非本轮引入）；如要完全对齐需新增持久化与损坏隔离，属高风险。
- `clearMusicUrl` 只清 URL 缓存与 filePath、不清歌词，对齐原版 `clearMusicUrlByMusic`（仅清 musicUrl）。原版四档 quality 与移植版动态档位不同，但按 `source|id|` 前缀清全部档位语义等价。
- 本地无 Java/Android SDK platform 37，按 `AGENTS.md` 约定不做本地编译；云端构建结果以本轮 Run `46294781759`（success）为准。

---

## 第七十二轮：收藏页列表内搜索 + 封面交叉淡化

> 对照上游 lx-music-mobile v1.9.4「我喜欢」列表 `ListSearchBar` 做低风险功能对齐，并做一处动效打磨。
> 共修改 2 个源码文件（+41/-14），`scripts/selfcheck.py` 退出码 0；
> 本地无 Android SDK platform 37，按约定由云端构建，GitHub Actions「Build APK」Run `46287747557`（head_sha `2a9d922`）`conclusion=success`。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议/采样边界。

### 功能（收藏页列表内搜索）
- **收藏页搜索框**：原版「我喜欢」列表有 `ListSearchBar`（输入即过滤歌名/歌手），移植版收藏页此前无任何列表内过滤，收藏多了只能肉眼找。本轮在收藏非空时于页首补搜索框，复用歌单详情/我的列表/榜单详情三处完全同款实现（`TextFieldState` 全限定 + `keyword` + `remember(favorites, keyword)` 过滤），按歌名/歌手忽略大小写匹配。
- **播放全部跟随过滤**：搜索态下「播放全部」改为播放过滤后的可见列表（原为整库），与用户所见一致；空态区分为「还没有收藏的歌曲」（库空）与「没有匹配的歌曲」（搜索无结果）。

### UI / 动效（封面交叉淡化）
- **消除空封面闪帧**：`TrackCover` 此前图片就绪瞬间把占位音符 `♪` 整体移除，而图片 alpha 仍在 0→1 淡入，中间闪一帧「空封面」。本轮占位音符常驻并按 `1-alpha` 淡出，与图片做纯 alpha 交叉淡化；只动 `graphicsLayer` 的 alpha，不触发布局。
- **修正减弱动效边界**：`alpha.targetValue` 不再把 `reduceMotion` 并入「已显示」，否则图片尚未就绪时占位音符 alpha 会被误置 0 出现空封面；现仅在 `image != null` 时为 1，`reduceMotion` 只决定 `tween(0)` 静帧降级。

### 假设与待确认
- 过滤字段取歌名/歌手，与移植版其它三处列表内搜索一致；原版 `searchListMusic` 还含专辑名与相似度模糊匹配，本轮未引入（避免额外复杂度），如需对齐可后续单独扩展。
- 收藏页搜索为纯本地内存过滤（收藏数据本就在内存 StateFlow），不触发网络/IO；长按菜单、加入列表、移除等既有交互不受影响。
- 本地无 Java Android SDK platform 37，按项目约定不做本地编译；云端构建结果以本轮 Run `46287747557`（success）为准。

---

## 第七十一轮：播放页补齐桌面歌词快捷开关

> 对照上游 lx-music-mobile v1.9.4 播放页 MoreBtn 的 `DesktopLyricBtn`（lyric-on/off 两态）做低风险功能对齐。
> 仅修改 `ui/screens/player/PlayerScreen.kt` 一个源码文件（+36/-2），`scripts/selfcheck.py` 退出码 0；
> 本地无 Android SDK platform 37，按约定由云端构建，GitHub Actions「Build APK」Run `46282935209`（head_sha `18f524c`）`conclusion=success`。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议与采样边界。

### 功能（原版缺失项）
- **播放页桌面歌词快捷开关**：原版 MoreBtn 行常驻桌面歌词开关一键切换 lyric-on/off，移植版此前只在「播放设置」弹窗的开/关胶囊里、路径偏深。本轮在次控制行（收藏/队列同行）补一个常驻图标按钮，开态 `MiuixIcons.NotesFill` + 主色高亮、关态 `MiuixIcons.Notes` 默认色，读屏播报当前状态；开启前检查悬浮窗权限，未授权拉起系统授权页，与设置弹窗同源。复用既有偏好键 `desktopLyricEnabled` 与 `ViewModel.setDesktopLyricEnabled`，零新增偏好/依赖。

### UI / 动效 / 可访问性
- 按钮沿用全站 `PlayerIconButton`：48dp 热区、`Motion.press()` 按压缩放、`LocalReduceMotion` 静帧降级、`animateColorAsState` 高亮平滑切换，`contentDescription` 随开关状态切换。
- 次控制行由 6 键增至 7 键，沿用既有横向可滚动容器，窄屏/大字号不裁切按钮。

### 版本核对与待确认
- 上游 v1.9.4 唯一代码变更为设置迁移版本 2.1→2.2（RN 迁移机制，对 DataStore 不适用）；v1.9.3 歌词时间标签修复已于第 58 轮对齐。
- 简繁转换（需 opencc 重依赖）、蓝牙歌词（涉 Media3 内核回调）、自动清理已播放列表（近伪功能）、同步（涉网络账号）、评论（需 API/登录）经评估为中高风险，按默认策略跳过，待真机/编译条件具备时单独评估。

## 第七十轮：我的列表长按菜单补齐「调整位置」（本次）

> 对照上游 lx-music-mobile v1.9.3 歌单歌曲长按菜单 `changePosition` + `MusicPositionModal` 做低风险功能对齐。
> 仅修改 `ui/components/SongActionMenu.kt` 与 `ui/screens/mylist/MyListsScreen.kt` 两个源码文件（+96/-0），
> `scripts/selfcheck.py` 退出码 0；本地无 Android SDK platform 37，按约定由云端构建，
> GitHub Actions「Build APK」Run `46277033733`（head_sha `509232d`）`conclusion=success`。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议与采样边界。

### 功能（原版缺失项）
- **长按菜单「调整位置」**：原版 `MusicList/ListMenu.tsx` 的 `changePosition` + `MusicPositionModal`（输入 1 起序号 → `updateListMusicPosition(listId, num-1, ids)`）移植版此前无入口，而仓库 `MyListsRepository.moveMusic()` 已实现且零调用。本轮补齐 UI 链路：`SongActionMenu` 新增可选 `onChangePosition` 回调（默认 null，其余 6 个调用点零变化），仅本页传入时显示该菜单行；`MyListsScreen` 新增位置输入弹窗（预填当前序号、1~N 校验 + 错误读屏、数字键盘、两阶段关菜单避免遮罩叠加），`ViewModel.moveMusic` 落盘后回读刷新并轻提示。

### UI / 动效 / 可访问性
- 菜单行用现有 `MiuixIcons.Layers` + `MenuRow`，获得全站一致的 48dp 热区、按压缩放、`Role.Button` 读屏与减弱动效静帧。
- 错误文案 `liveRegion=Polite`；输入框 `singleLine` + 数字键盘；确定按钮 `enabled=inRange` 防无效提交。
- 无新增逐帧动画、无布局抖动；弹窗进出场复用 `GlassDialog` 既有动画与静帧降级。

### 假设与待确认
- 只接单曲长按入口，多选批量改位置未纳入（需改共享菜单数据传递，留后续）；校验比原版更严格（拒绝 0/负数/超界）；版本号保持不变。

---

## 第六十九轮：播放模式切换反馈 + 动效/圆角记号统一

> 对照上游 lx-music-mobile v1.9.2 播放页 `PlayModeBtn` 做低风险功能对齐，并顺手收敛游离记号。
> 共修改 6 个源码文件（+46/-19），`scripts/selfcheck.py` 退出码 0；本地 `compileDebugKotlin` 与 `assembleDebug`（25M APK）均 `BUILD SUCCESSFUL`；GitHub Actions「Build APK」Run `46271775163`（head_sha `39553f3`）`conclusion=success`。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议与采样边界。

### 功能（播放模式切换反馈）
- **切换模式告知当前模式名**：原版 `PlayModeBtn.toggleNextPlayMode()` 切换后 `toast(t(modeName))`，移植版此前只换图标/底色、无文字反馈。本轮把同页 `wrappedTip:Boolean` 泛化为 `hintText:String?`，复用带 `liveRegion=Polite` 的轻提示区，切换模式时显示「已切换：{模式名}」、1.6s 淡出；原「已回到列表开头」反馈保留。零新增组件/协程/偏好键/依赖。

### UI / 动效 / 记号
- **动效 token**：`Motion` 新增 `MotionIconFadeMs=180`，替换 AppRoot 迷你条、播放页主键/次键、搜索页收藏键共 4 处硬编码 180ms Crossfade（等值、零视觉变化），减弱动效静帧降级保持。
- **圆角 token**：`Dimens` 新增 `CornerXS=4dp`，QualityBadge 圆角改用它（等值）。24bit 金色为刻意语义色（区别于「无损」的主题色）保留不变。

### 假设与待确认
- 自动清空已播放列表、自动主题、常驻状态栏高度等上游项本轮评估后未采纳：移植版 ExoPlayer 每次 playQueue 已天然重新洗牌（前者近伪功能），其余需主题定时任务/insets/导航结构改动，不符合低风险原则，记入待确认项。

---

## 第六十八轮：UI/动效/a11y 打磨（读屏语义 + 歌单加载态 + 热区记号）

> 功能已与上游高度对齐（67 轮），本轮聚焦 UI 美观与可访问性低风险打磨。
> 修改 7 个源码文件（+59/-11），`scripts/selfcheck.py` 退出码 0；GitHub Actions「Build APK」Run `46266100792`（head_sha `712838a`）`conclusion=success`。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议与采样边界。

### 可访问性（读屏语义）
- 音源页自定义音源卡补 `Role.Button` + `selected` 选中态，与内置音源卡一致（此前 TalkBack 听不出可点击与哪一项在用）。
- 播放页「已回到列表开头」「缓冲中…」「播放错误」补 `liveRegion=Polite`（错误另补 `contentDescription`）。
- 歌单详情收藏提示、我的列表同步进度、搜索「到底啦~」补 `liveRegion=Polite`（含必要 import）。
- 6 处异步状态反馈统一礼貌播报，避免打断朗读；与全站空态/加载态语言一致。

### UI / 加载态 / 记号
- 歌单广场首次加载（列表空且 loading，此前整块空白）补 `LoadingHint("正在加载歌单…")`，与榜单详情/歌单详情一致。
- 播放队列 5 处硬编码 `48.dp` 触控热区改 `Dimens.TouchTarget`（值同为 48.dp，视觉零变化）。

### 验证
- `scripts/selfcheck.py` 退出码 0（每批修改后 + 最终全量均通过）。
- 云端构建 Run `46266100792` success；已 commit 并 push master，远端 SHA 与本地一致。

## 第六十七轮：播放页补齐定时退出快捷入口 + 定时状态可视化（上一轮）

> 对照上游 lx-music-mobile v1.9.3 播放页 Header 的 `TimeoutExitBtn` 做低风险功能对齐。
> 仅修改 `PlayerScreen.kt` 一个源码文件，`scripts/selfcheck.py` 退出码 0；本地 `compileDebugKotlin` 与 `assembleDebug`（25M APK）均 `BUILD SUCCESSFUL`。
> 零新增依赖、未改锁文件、不改偏好键/路由/状态管理/播放内核/音源协议与采样边界。

### 功能（原版入口缺失）
- **播放页定时退出快捷入口**：原版播放页 Header 常驻定时按钮并实时显示剩余时间，移植版此前定时只藏在「播放设置」弹窗最底部、播放页零状态反馈。本轮在次控制行新增 `Timer` 图标按钮：定时进行中（`timeoutExitRemaining >= 0`）主色高亮 + 读屏播报剩余分钟；点击弹出 `TimeoutShortcutDialog`（6 档 15/30/45/60/90/120 + 自定义 1~1440 内联校验 + 取消 + 剩余时间礼貌读屏），全部复用既有 `viewModel.setTimeoutExit`，不新增偏好键。

### UI / 动效 / 可访问性
- 次控制行由 5 键增至 6 键，改横向可滚动防窄屏/大字号裁切，正常宽度不滚动、观感不变（与播放模式行、设置页定时行同款处理）。
- `PlayerIconButton` 新增可选 `tint` 参数（默认 null，既有尾随 lambda 调用零影响）；激活态主色走 `animateColorAsState`（160ms，减弱动效静帧），只动 color/transform，不触发布局重排。
- 定时弹窗 `GlassDialog` 不用 backdrop（遵守采样边界）；状态文案 `liveRegion=Polite` 与全站空态/加载态一致。

### 假设与待确认
- 原版定时按钮在顶栏，移植版无独立顶栏，故置于次控制行末——语义等价（播放页一键可达），位置为贴合现有布局的取舍。
- 按钮读屏用向上取整分钟，弹窗内用精确 mm:ss（与原版 `formatTime` 一致）。
- 本地工具链齐全，编译/打包均成功；GitHub Actions「Build APK」Run `46224563988`（head_sha `e00e527`）`conclusion=success`，最终权威验证通过。

---

## 第六十六轮：对齐原版分享名称格式 + chip 行动效/读屏打磨

> 对照上游 lx-music-mobile v1.9.3 做低风险功能对齐与 UI/动效打磨。
> 共修改 9 个源码文件，`scripts/selfcheck.py` 退出码 0，分享格式 5 组用例 Python 复刻验证全通过。
> 构建由 GitHub Actions 云端执行。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议与采样边界。

### 功能对齐（分享名称格式）
- **分享名称格式可配置**：原版 `download.fileName`（三档「歌名 - 歌手 / 歌手 - 歌名 / 歌名」）此前移植版完全缺失，分享/复制文案硬编码「歌名 - 歌手」。本轮补齐偏好键 + Flow/setter（默认 `歌名 - 歌手`，老用户零突变）+ 设置页三档循环入口 + `ShareRepository.formatMusicName()`（字面替换，与原版等价）；播放页「分享」与歌曲菜单「分享」两处读取该格式。

### UI / 动效 / 可访问性
- **chip 行动效**：搜索页音源/热搜、歌单页排序/标签共 4 处 chip `LazyRow` 补 `animateListItem()` 淡入，复用全站 180ms token，减弱动效静帧，只动 transform/opacity 不触发布局重排。
- **读屏打磨**：设置页「暂无规则」「暂无日志」两处空态补 `liveRegion=Polite`；音质角标补「音质：无损」语境，避免读屏只念档位名。

### 假设与待确认
- 原版键名 `download.fileName` 实际只用于分享文案拼装，移植版按此语义对齐，不做文件下载命名（无下载功能，不适用）。
- 原版 system 分享去空格、clipboard 保留的差异未处理，移植版两处均保留空格（历史行为）。
- 本地无 Android SDK platform 37，按约定不本地编译；GitHub Actions「Build APK」Run `46219196917` 已成功（`conclusion=success`，head_sha `622c50e`）。

---

## 第六十五轮：播放页补齐「添加到歌单」快捷入口

> 对照上游 lx-music-mobile v1.9.3 播放页 `MusicAddBtn` 做低风险功能补齐。
> 仅修改 `PlayerScreen.kt` 一个源码文件，`scripts/selfcheck.py` 退出码 0；
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、未改锁文件、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐（播放页）
- **添加到歌单快捷入口**：原版播放页标题栏 `MusicAddBtn` 可把当前曲目加入本地歌单，移植版此前播放页只有收藏/队列/分享/设置，加入歌单须退出播放页长按歌曲。本轮在次控制行补「添加到歌单」按钮，点击弹 `GlassDialog` 列本地歌单，复用 `myListsRepository.load / addMusics` 与 `settings.addMusicLocation`（与 `SongActionMenu` 二级面板同构），点选即写入并给结果提示。

### UI / 动效 / 可访问性
- 按钮复用 `PlayerIconButton`（48dp 热区、`Motion.press()` 按压缩放、`Role.Button` 读屏语义、减弱动效静帧），与同页收藏/队列/分享手感一致。
- 歌单项复用 `TextActionButton`，`GlassDialog` 不用 backdrop，遵守采样边界；两阶段提示（先关列表弹窗、150ms 后弹确认）避免两层遮罩叠加闪烁。
- 只动 transform/opacity，无逐帧动画、不触发布局重排。

### 假设与待确认
- 对齐原版「加入已有歌单」高频路径；原版 `MusicAddModal` 的新建歌单/移动能力本轮不做（新建仍在「我的列表」页）。
- 添加位置沿用用户全局设置，不新增强制策略；冷启动空曲目时按钮点击无副作用（与原版一致）。
- 本地无 Java / Android SDK platform 37，按约定不做本地编译，构建结果以 GitHub Actions 为准。

---

## 第六十四轮：对齐原版搜索相关性排序与清空回引导页

> 对照上游 lx-music-mobile v1.9.3 搜索页行为做低风险功能补齐。
> 共修改 2 个源码文件（SearchViewModel / SearchScreen），`scripts/selfcheck.py` 退出码 0；
> 相似度算法已用 Python 复刻原版 `similar()` 逐例比对，9 组用例全部等价。
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、未改锁文件、不改路由/状态管理/播放内核/音源协议。

### 功能对齐（搜索页）
- **聚合搜索相关性排序**：原版 `handleSortList` 对 `all` 聚合结果按 `similar(keyword, 歌名+歌手)` 降序排列，最相关排在前面；移植版此前仅按音源顺序拼接。本轮移植编辑距离 `similarity()`（与 JS 版逐例等价），`search()` 首屏与 `loadMore()` 翻页新页接入排序，单源搜索保持 SDK 原序（与原版 `setList` 一致）。
- **清空搜索词回到引导页**：原版 `handleClearText` → `onSubmit('')` 回到热搜/历史空态；移植版此前清空输入框仍停留在旧结果列表。本轮新增 `resetForBlank()` 重置搜索态、作废在途请求、显式复位 `loading`，文本变空时调用，复用引导页既有淡入动效。

### 动效 / 性能 / 可访问性
- 排序为一次性内存计算（短串编辑距离），无网络请求、无逐帧动画、不触发布局重排；单源与已加载页不重排。
- 清空回引导页复用 160ms 淡入（减弱动效 0ms 静帧），与全站语言一致；`resetForBlank` 避免旧结果回填与卡在加载态。

### 假设与待确认
- 相似度严格照搬原版算法（UTF-16 逐字比较），Float 单精度对排序无实质影响。
- 沿用原版「每页单独排序后追加、不重排已加载页」语义；全局严格有序需更大改动，本轮不做。
- 本地无 Android SDK platform 37，按约定不做本地编译；云端构建结果以推送后 Actions 为准。

---

## 第六十三轮：补齐音频卸载开关，对齐上游 v1.9.2/v1.9.3

> 对照上游 lx-music-mobile v1.9.3 设置项 `player.isEnableAudioOffload` 做低风险功能补齐。
> 共修改 5 个源码文件，`scripts/selfcheck.py` 退出码 0；按项目约定构建由 GitHub Actions 云端执行。
> 零新增依赖、未改锁文件、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐（播放设置）
- **启用音频卸载开关**：上游 v1.9.2 起因部分设备 offload bug 将 `player.isEnableAudioOffload` 改为默认禁用并提供手动开启入口（v1.9.3 CHANGELOG 再次确认），移植版此前完全缺失该键与入口。本轮补齐「偏好键 → ViewModel → 设置页开关 → 独立协程下发 → 播放器应用」整条成熟链路，默认 `false` 与上游 defaultSetting 一致、老用户零突变。

### 播放器 / UI / 可访问性
- **播放器侧**：`PlayerRepository.setEnableAudioOffload` 用 Media3 1.8.0 的 `TrackSelectionParameters.AudioOffloadPreferences`，`buildUpon` 仅覆盖 offload 一项、不改其它轨道选择参数；关闭时显式下发 `DISABLED`，不依赖播放器内部默认值。API 已对照 1.8.0 sources 交叉验证。
- **设置页**：复用 Miuix `SwitchPreference`（按压缩放、读屏语义、减弱动效静帧），summary 精简对齐原版提示（省电 / 部分设备可能加载出错 / 默认关闭）。

### 假设与待确认
- 默认 `false`（禁用）沿用上游最新默认，本开关价值在于「支持设备手动开启省电」而非改变默认播放行为。
- 原版提示关闭后需完全重启应用再试；移植版即时下发、是否需重启由系统决定（详见 ANALYSIS.md）。
- 本地无 Java / Android SDK platform 37，按约定不做本地编译，构建结果以 GitHub Actions 为准。

---

## 第六十二轮：播放设置弹窗补齐歌词进度定位线开关

> 对照上游 lx-music-mobile v1.9.3 播放页 `SettingPopup` 首项 `SettingLyricProgress` 做低风险功能补齐。
> 仅修改 `PlayerScreen.kt` 一个源码文件，`scripts/selfcheck.py` 退出码 0；
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、
> 不触碰 QuickJS 与音源协议。

### 功能对齐（播放设置弹窗）
- **歌词进度定位线开关**：原版播放设置弹窗首项控制「手动滚动歌词时显示逐句虚线定位线 + 时间戳 + 跳转按钮」（偏好 `playDetail.isShowLyricProgressSetting`）。移植版渲染层 `LyricView` 早已实现该定位线，但开关此前只在「设置 → 歌词设置」提供，播放中无法就近切换。本轮在 `PlayerMoreSettings` 歌词设置组内补「歌词进度定位线 开/关」两档 `FilterChip`，直读直写既有偏好，零新增偏好键。

### UI / 动效 / 可访问性
- 复用全站公共组件 `FilterChip`：48dp 热区、按压缩放、选中态渐变、`Role.Button` 读屏语义与「已选中」状态，减弱动效时静帧到位，与同页「歌词对齐 / 桌面歌词 / 锁定歌词位置」交互语言完全一致。
- 不新增逐帧动画、不触发布局重排；不修改 `GlassDialog` 采样边界，`screens/` 下无 `drawBackdrop`，无自采样递归风险。

### 假设与待确认
- 开关与设置页同源（同一 DataStore 偏好），双向即时生效；两处入口并存属有意冗余（就近操作 vs 集中设置），与原版在播放页与设置页均可能提供该项的做法一致。
- 版本号沿用最近轮次惯例保持不变（`versionCode=49` / `1.9.2`），避免无关改动。
- 本地无 Java / Android SDK platform 37，按 `AGENTS.md` 约定不做本地编译；云端构建结果以推送后 Actions 为准。

---

## 第六十一轮：播放倍速一键重置

> 对照上游 lx-music-mobile v1.9.3 播放页倍速设置做低风险功能补齐。仅修改
> `PlayerScreen.kt` 一个源码文件，`scripts/selfcheck.py` 退出码 0；
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、
> 不触碰 QuickJS 与音源协议。

### 功能对齐（播放倍速重置）
- **「重置为 1.0x」按钮**：对齐原版 `SettingPopup/settings/SettingPlaybackRate.tsx` 的 `ButtonPrimary onPress={handleReset}`；播放设置弹窗倍速滑块下新增重置入口，点击置 `localRate=1f` 并调用既有 `viewModel.setPlaybackRate(1f)` 同步播放器速率与偏好，无需手动拖回。

### UI / 动效 / 可访问性
- **复用全站公共按钮**：重置入口用 `TextActionButton`，获得 48dp 热区、`Motion.press` 按压缩放、`Role.Button` 读屏语义与减弱动效静帧降级，与设置页/搜索页/播放队列弹窗交互语言一致。

### 假设与待确认
- 上游 reset 另显式同步独立歌词速率与通知栏元数据；移植版歌词随播放进度驱动、通知栏由 ExoPlayer 承载，无对应独立状态，故仅复用 `setPlaybackRate`。倍速范围沿用移植版 0.5~3.0 不收窄。详见 ANALYSIS.md。

---

## 第六十轮：播放队列定位当前播放 + 弹窗交互统一

> 对照上游 lx-music-mobile v1.9.3 的列表定位交互做低风险补齐。仅修改
> `PlayQueueScreen.kt` 一个源码文件，`scripts/selfcheck.py` 退出码 0；
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、
> 不触碰 QuickJS 与音源协议。

### 功能对齐（列表定位当前播放）
- **播放队列「定位当前播放」按钮**：对齐原版 `Mylist/MusicList/List.tsx` 的 `scrollToIndex(playIndex, viewPosition: 0.3)`；顶栏新增图标按钮，队列较长、当前曲目滚出视口时一键滑回并居中（`offset = -viewportHeight/3`），减弱动效时瞬时到位。

### UI / 动效 / 可访问性
- **清空确认弹窗按钮统一**：裸 `Button` 改为 `TextActionButton`，获得 48dp 热区、按压缩放、`Role.Button` 读屏语义与减弱动效静帧，与设置页/搜索页/播放页弹窗语言一致。
- **listState 作用域提升**：`saveScroll` / `listState` 提到 Composable 顶层，供顶栏按钮与列表共用，不新增状态副本。

### 假设与待确认
- 定位入口放在播放队列页（原版入口在「我的列表」歌曲列表）；Compose `LazyListState` 索引稳定，原版 `handleScrollToIndexFailed` 兜底不适用。版本号沿用最近两轮不变。详见 ANALYSIS.md。

---

## 第五十九轮：音源管理功能对齐与读屏打磨

> 对照上游 lx-music-mobile v1.9.3 的音源导入 / 使用链路做低风险补齐。仅修改
> `SourceScreen.kt` / `SourceViewModel.kt` 两个源码文件，`scripts/selfcheck.py` 退出码 0；
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、
> 不触碰 QuickJS 与音源协议。

### 功能对齐（音源导入 / 使用）
- **网络导入 URL 自动 trim**：对齐原版 `ScriptImportOnline.getText()` 的 `text.trim()`，从聊天/网页复制带首尾空格或换行的链接不再被误判为「无效的 URL」；trim 只作用于请求，不改写用户正在编辑的输入框。
- **删除当前音源后的回退目标**：对齐原版 `UserApiEditModal/List.tsx` 的 `handleRemove`「删当前音源后选一个可用的」：优先回退到首个剩余自定义音源，没有其它自定义音源时回退内置音源首项，最后兜底 `kw`；此前无论原用哪路音源一律跳回 `kw`。

### UI / 动效 / 可访问性
- **导入弹窗自动聚焦输入框 + 网址键盘**：与原版打开弹窗后 300ms 聚焦一致，改用 `KeyboardType.Uri`，手机上更易输入斜杠与域名。
- **状态提示读屏播报**：导入/导出/删除结果加 `liveRegion=Polite`，读屏用户关掉弹窗后也能听到反馈；「更新提示」开关补 `contentDescription`，脱离左侧标签也能听懂操作对象。
- **状态提示淡入淡出**：由硬切改为 160ms alpha 淡变（`MotionFastMs`），只动 opacity 不改布局，系统「减弱动效」时瞬时到位，与全站弹窗/搜索联想语言一致。

### 假设与待确认
- 自动聚焦带 80ms 延时等待 Dialog 完成组合，取焦点失败静默降级（用户仍可手动点击），不同机型软键盘弹出时机略有差异。
- 回退优先级为「剩余自定义音源 → 内置首项 `kw`」，与上游 `find(!disabled)` 的「内置优先」顺序不同：上游公开源码的 `apiSourceInfo` 数组为空、实际回退到首个用户音源；移植版内置源常驻可用，故优先保持用户在自定义音源域的连续使用。若需 100% 逐项对齐内置优先，可再调整。详见 ANALYSIS.md。

---

## 第五十八轮：对齐上游 v1.9.3 歌词时间标签解析 + 跳转热区对齐

> 对照上游 lx-music-mobile v1.9.3（2026-11-28 发布）做低风险「功能差异 + UI/可访问性」打磨。
> 仅修改 `LrcParser.kt` / `PlayerScreen.kt` 两个源码文件，`scripts/selfcheck.py` 退出码 0；
> 按项目约定构建由 GitHub Actions 云端执行，Run 46124204145 已成功（conclusion=success）。
> 零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐（上游 v1.9.3 修复）
- **歌词小数时间标签按百分秒解析**：对齐上游 `LyricPlayer.java` 的修复，非毫秒制 1 位小数由 `*100`
  改为 `*10`（`[00:01.4]` 由 1400ms 修正为 1040ms），2/3 位小数与毫秒制行为不变。此前这类歌词
  逐行高亮整体偏慢。
- **支持 3 段时间标签 `[时:分:秒(.小数)]`**：上游 `timeExp` 支持最多 3 段，移植版正则此前只认
  2 段、带小时的长歌词整行被跳过；新增可选第 3 组并折算为 `分 = 时*60+分`，2 段语义零变化。

### UI / 可访问性
- **歌词跳转按钮热区 44dp → 48dp**：改用 `Dimens.TouchTarget`，对齐全站最小点按热区，
  `Role.Button` / `onClickLabel` 与淡入淡出动效不变。

### 假设与待确认
- 1 位小数「百分秒」语义按上游修复推定；wy 歌单修复（打包 SDK 内）、`player.isEnableAudioOffload`
  设置迁移（移植版无此键）本轮跳过，属高风险/不适用。详见 ANALYSIS.md。

---

## 第五十七轮：歌词手动滚动自动归位 + 加载/空态读屏播报（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 做低风险「功能差异 + 可访问性」打磨。仅修改
> `PlayerScreen.kt` / `EmptyHint.kt` / `LoadingHint.kt` 三个源码文件，`scripts/selfcheck.py` 通过；
> 按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、
> 不触碰 QuickJS 与音源协议。

### 功能对齐（原版缺失项）
- **歌词手动滚动 3s 自动归位**（对齐原版 `Lyric.tsx` 的 `onScrollEndDrag`）：手动滚动歌词后 3 秒无操作、且正在播放时自动把当前行滑回居中，定位线与「回到当前歌词」按钮随之收起。移植版此前回看后必须手动点按钮才归位，观感与原版不一致。用 `manualScrollEpoch` 作为归位计时器 key，连续回看每次按下都重新计时（等价原版 clearTimeout + 重设），切歌/暂停不留过期定时器。

### 可访问性 / 动效
- **加载态/空态读屏播报**：`LoadingHint` / `EmptyHint` 文案加 `liveRegion=Polite`，读屏用户能听到「正在加载…」「暂无歌词」的状态切换，只加语义不改视觉。
- **动效复用既有路径**：归位滚动沿用切歌的 `animateScrollToItem`，减弱动效时瞬时到位；未新增逐帧动画，暂停时不归位，保留静止回看。

### 假设与待确认
- 计时起点在手指按下（原版在抬起），长按拖动时略早，百毫秒级差异；暂停时 `followCurrent` 保持 false，恢复播放瞬间的跟随时机与原版略有差异。详见 ANALYSIS.md。

---

## 第五十六轮：补齐退出应用入口与确认弹窗（v1.9.2，本次）

> 对照原版 lx-music-mobile v1.9.2 做低风险「功能差异」打磨。仅修改
> `SettingsRepository.kt` / `SettingViewModel.kt` / `SettingScreen.kt` 三个源码文件，
> `scripts/selfcheck.py` 通过；按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/
> 状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐（原版缺失项）

- **补齐退出应用入口**（对齐原版 `common.showExitBtn`，默认 true）：移植版此前没有任何退出应用入口。
  新增偏好键 `common.showExitBtn` / Flow / setter 与 ViewModel StateFlow / setter；设置页「基本设置」
  加「显示退出应用按钮」开关，「关于」分区加受控的「退出应用」入口。
- **退出确认弹窗**（对齐原版 `DrawerNav.tsx` 的 `confirmDialog('exit_app_tip')`）：点击入口先弹
  `GlassDialog`，文案「确定要退出应用吗？」与原版 zh-cn 一致；确认后 `finishAffinity()`，
  与 `timeoutExit` 既有退出路径一致，防止误触。

### UI / 动效 / 可访问性

- 开关与入口复用 Miuix `ArrowPreference` / `SwitchPreference`，弹窗复用 `GlassDialog` / `Button`，
  沿用全站主题变量与按压缩放/进出场动效，受 `LocalReduceMotion` 约束；无新依赖、无逐帧布局动画。
- 关闭开关只隐藏「关于」分区一个条目，不影响系统返回键、手势导航与后台播放。

### 假设与待确认

- 移植版为底部导航而非原版抽屉，退出入口放在「设置 → 关于」分区而非抽屉，语义等价但位置不同。
- 默认值取 true 与原版一致（新增的此前不存在的入口默认显示）；如担心老用户突变可改 false。
- 退出走 `finishAffinity()` 与原版 `exitApp('Exit Btn')` 语义相近，与定时退出同一路径。
- 同步 / 评论 / 逐字歌词 / 蓝牙歌词 / Audio Offload / 简繁歌词等经评估为中高风险，本轮跳过。

## 第五十四轮：歌词对齐补齐「居右」档（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 做低风险「功能差异 + UI/动效」打磨。仅修改
> `PlayerScreen.kt` / `SettingScreen.kt` / `SettingViewModel.kt` 三个源码文件，`scripts/selfcheck.py`
> 通过；按项目约定构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、不触碰
> QuickJS 与音源协议。

### 功能对齐（原版缺失项）

- **歌词对齐补齐第三档「居右」**（`PlayerScreen.kt` / `SettingScreen.kt` / `SettingViewModel.kt`）：
  原版 `playDetail.style.align` 支持 `left / center / right` 三档（`SettingLrcAlign.tsx:13-17`），
  移植版此前渲染层用 `centered: Boolean` 只能表达两档、设置页循环也只两档。本轮把 `LyricView`
  参数改为 `align: String` 并映射为 `Alignment.Horizontal`（含 `Alignment.End`），播放页弹窗
  FilterChip 与设置页循环/摘要同步扩为三档。偏好键不变（仍是 `playDetail.style.align`），
  未知/旧值回退 `left`，老用户升级观感零突变。

### UI / 动效

- **放大当前歌词时变换原点随对齐方向走**（`PlayerScreen.kt` 的 `LyricLineRow`）：原点从原来
  「居中 0.5 / 其余 0」扩展为「左 0 / 居中 0.5 / 右 1」，且用 `animateFloatAsState` 平滑过渡
  （纯 `graphicsLayer` 变换，不触发布局），时长复用 `lyricDuration`；**减弱动效时为 0 瞬时到位**。
  避免新增「居右」档下放大文字从错误一侧外溢。
- 三档 FilterChip 复用全站公共组件，自带按压缩放、选中态渐变、48dp 热区与读屏「已选中」语义，
  与搜索页/设置页交互语言一致；无逐帧布局动画。

### 假设与待确认

- 居右档的读屏文案沿用「右对齐」，与「左对齐 / 居中」同一措辞体系；原版为 `play_detail_setting_lrc_align_right`。
- 桌面歌词有独立水平对齐（`desktopLyric.textPosition.x`，已是三档），与播放页内歌词对齐是两个设置，
  本轮只动播放页内歌词，互不干扰。
- 歌词边缘渐隐、进度条缓冲段、自动滚回当前歌词、下拉刷新、逐字歌词、简繁歌词、蓝牙歌词、
  Audio Offload、同步、评论等差异经评估需实验性 API / 改播放内核 / 新依赖 / 中高风险，
  本轮按低风险原则跳过，详见 ANALYSIS.md。

## 第五十三轮：搜索加载态与字号实时预览（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 做低风险「功能差异 + UI/动效」打磨。仅修改
> `SearchScreen.kt` / `SettingScreen.kt` 两个源码文件，`scripts/selfcheck.py` 通过；按项目约定
> 构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### UI / 动效

- **搜索首屏加载态补齐**（`SearchScreen.kt`）：首次搜索空窗期（`loading && !hasMore && 无错误 &&`
  结果/歌单均为空）此前 `musicEmpty` 与歌单空态分支都因 `!loading` 被排除，整块空白像「搜索没反应」。
  现复用全站 `LoadingHint`（三点流水灯，`LocalReduceMotion` 时静帧），拿到结果自然消失；已有旧结果
  时不显示，避免换源/二次搜索列表闪动。
- **字号实时预览**（`SettingScreen.kt`）：字号档位下方加一行主色示例文字「字体大小预览 Aa 聆序音乐」。
  固定基准 `16.sp`，经 `LxTheme` 注入的 `LocalDensity` 随全站 `fontScale` 即时缩放，点档位当帧可见，
  对齐原版 `FontSize.tsx` 的 `SizeText`；纯展示、单行省略、不参与交互。

### 假设与待确认

- 加载提示文案「正在搜索…」为移植版措辞，原版用下拉刷新指示器而非内联提示；语义等价，无命中区变化。
- 预览固定 16.sp 基准仅用于展示缩放比例，不代表正文最终字号；如需与正文一致可改用 `body2` 字号。
- 歌词边缘渐隐、进度条缓冲段、自动滚回当前歌词、下拉刷新等差异经评估需实验性 API / 改播放内核 / 新依赖，
  本轮按低风险原则跳过，详见 ANALYSIS.md。

## 第五十二轮：热搜首帧与联想退场打磨（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 做低风险「功能差异 + UI/动效」打磨。仅修改
> `HomeScreen.kt` / `SearchScreen.kt` 两个源码文件，`scripts/selfcheck.py` 通过；按项目约定
> 构建由 GitHub Actions 云端执行。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### UI / 动效

- **首页热搜首帧不再闪烁**：`isShowHotSearch` 订阅初值 `true` → `false`，与落盘默认和原版
  `defaultSetting` 一致（此前冷启动会先闪出热搜再消失）。
- **搜索联想下拉补齐退场淡出**：改用 `AnimatedVisibility` 统一进出场（`fadeIn`/`fadeOut`，
  `MotionBaseMs` 240ms），只动 alpha；`LocalReduceMotion` 时 0ms 静帧。退场期间保留最后一版
  非空词条，避免淡出空卡片。

### 假设与待确认

- 退场时长沿用全站 240ms；如需更快可改为 `MotionFastMs`（160ms）。
- 本轮为交互打磨而非与原文 1:1；不改联想词点击、热搜点击与读屏语义。
- 横屏独立歌词字号因移植版无横屏歌词布局，未纳入本轮。

## 第五十轮：深色模式隐藏背景（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」低风险补齐。本轮对齐原版
> `theme.hideBgDark`，修改 4 个源码文件，通过 `scripts/selfcheck.py`；构建按约定走 GitHub Actions
> 云端。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能（对齐原版设置项）

- **深色模式隐藏背景**（`theme.hideBgDark`，原版 `themes/index.ts` 在 `isDark && hideBgDark` 时不绘制
  主题背景大图）：移植版此前缺失该键。本轮新增偏好键、Flow、setter（默认 false，与原版一致）、
  ViewModel StateFlow/setter。设置页「基本设置」在「播放页动态背景」开启后追加「深色模式隐藏背景」
  开关；播放页在 `dynamicBg && !(hideBgDark && darkTheme)` 时取封面主色，深色 + 开启时隐藏这层渐变。
  移植版背景是封面主色渐变（原版是主题背景大图），语义等价映射。

### 视觉 / 动效 / 可访问性

- 淡入淡出复用 `dynamicBg` 的 `animateColorAsState` 320ms 通道：`coverTint` 变 null 时 `bgColor`
  平滑过渡到透明，渐变整层淡出，而非在开关切换处硬切；`LocalReduceMotion` 时 0ms 静帧。
- 渐变层仅在 `dynamicBg` 开启时常驻承载动画，透明渐变无可见绘制；开关沿用全站 `SwitchPreference`
  与 Miuix 语义色，无新增主题变量、无逐帧动画、无布局抖动。

### 假设与待确认

- 原版隐藏的是主题皮肤背景大图，移植版无背景图概念，映射为隐藏播放页封面主色渐变；若后续引入
  真正的主题背景图，需把该开关同时接到背景图上。
- 该开关仅在 `dynamicBg=true` 时显示并生效（无背景时开关无意义），原版开关始终可见，交互形态
  略有差异、语义等价；默认值 false 与原版一致，老用户升级零突变。

## 第四十八轮：关于页开源项目入口（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」低风险补齐。本轮对齐原版
> `About.tsx` 缺失的开源地址 / 最新版下载 / 常见问题入口，仅修改 `SettingScreen.kt` 一个源码文件，
> 通过 `scripts/selfcheck.py`；构建按约定走 GitHub Actions 云端。零新增依赖、不改路由/状态管理/
> 播放内核、不触碰 QuickJS 与音源协议。

### 功能（对齐原版「关于」页）

- **开源项目入口**（原版 `settings/About.tsx`）：原版「关于」页给出开源地址、最新版下载、
  常见问题、许可协议等外链，移植版此前只有版本号与设备信息，用户无从查看项目出处与获取帮助。
  本轮在「关于」分区新增「开源项目」入口，弹窗内汇总四条链接（移植版仓库、原版仓库、
  最新版下载、常见问题），点击经系统浏览器打开（复用检查更新的 `ACTION_VIEW` 模式）。

### 视觉 / 交互 / 可访问性

- 复用全站 `ArrowPreference` + `GlassDialog` + `TextActionButton`：入口与设置项同一视觉层级，
  链接按钮自带按压缩放（`Motion.press`）、48dp 命中区、`Role.Button` 读屏语义、
  `LocalReduceMotion` 静帧降级，符合减弱动效与低性能设备约定。
- 每条链接独立 `runCatching`，单个链接无浏览器时不弹窗崩溃、不影响其它项；纯 UI 层改动，
  不读写偏好键、不改任何业务逻辑。

### 假设与待确认

- 外链地址按当前仓库实际地址填写（移植版 `jty657/lx-music-compose`，原版 `lyswhut/lx-music-mobile`）；
  若仓库迁移需同步更新 `aboutLinks`。
- 原版「关于」页的付费免责声明与「许可协议」长文未逐字移植（篇幅大、无现成文案资源），
  本轮以 shorter 说明 + 外链替代，语义等价、风险更低；如需 1:1 文案后续单独评估。

## 第四十七轮：点歌切换列表开关（v1.9.2）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」低风险补齐。本轮对齐原版一个设置项
> `list.isClickPlayList`，修改 5 个源码文件，通过 `scripts/selfcheck.py` 与本地 `assembleDebug`；
> 构建按约定走 GitHub Actions 云端。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能（对齐原版设置项）

- **点歌切换到当前列表**（`list.isClickPlayList`，原版 `settings/List/IsClickPlayList.tsx`）：原版设置项
  「点击列表里的歌曲时自动切换到当前列表播放（仅对「歌单」和「排行榜」有效）」此前移植版缺失。
  本轮新增偏好键、设置页开关，并在歌单详情 / 榜单详情的列表点歌分支接入：
  - **默认开启**：保持移植版既有「点歌即用整个列表作为队列」行为，老用户升级零突变。
  - **关闭**：点歌只播放单曲（`playSingle`），不替换当前播放队列。
  - 「我的列表」收藏不在该开关作用域（与原版一致），保持原样。
- **播放全部修正**（`BoardDetailScreen.kt`）：榜单「播放全部」此前复用点歌方法，开关关闭时会退化为
  单曲；本轮改为始终 `playQueue(queue, 0)`，确保整队列播放不受开关影响。

### 视觉 / 交互 / 可访问性

- 设置开关沿用 Miuix `SwitchPreference` 与全站分区样式，位于「列表设置」区「记住列表位置」之后；
  副标题就近说明两种行为，无新增主题变量、无逐帧动画、无布局抖动。

## 第四十六轮：运行日志查看/清空（v1.9.1）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮新增 1 个源码文件、
> 修改 3 个源码文件，通过 `scripts/selfcheck.py` 静态自检，构建按约定走 GitHub Actions 云端。
> 零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能（原版缺失项）

- **应用内运行日志**（新增 `core/system/AppLog.kt`，对齐原版 `utils/log.ts` 的 getLogs / clearLogs 与
  `settings/Other/Log.tsx` 查看弹窗）：原版把音源脚本 console 与错误日志写入文件，设置页可查看/清空；
  移植版此前只有「记录自定义源日志」开关，日志仅打到 logcat，普通用户无法在机内查看，音源导入/
  搜索失败难以自查。本轮提供纯内存、有上限（最近 300 行）、线程安全（ConcurrentLinkedDeque +
  `@Synchronized` 时间戳格式化的环形缓冲，单行截断 500 字符），零依赖、零落盘、不扩大备份/隐私面。

### 接线（旁路、不碰核心）

- **音源脚本 console**（`ScriptEngineManager.kt`）：`ScriptAction.Log` 分支在原有 `scriptLogEnabled`
  的 logcat 输出之外，把同一条 `runCatching { AppLog.append(...) }` 镜像到缓冲；日志设施异常绝不影响引擎。
- **内置 SDK console**（`BuiltinSdkBridge.kt`）：`setConsole` 的 log/info/warn/error 四个回调经私有
  `mirror()` 旁路写入缓冲，便于查看搜索/取词/取链实际输出；logcat 行为与 SDK 初始化流程零变化。
- **设置页**（`SettingScreen.kt`）：「其他」分区新增「运行日志」入口（副标题带当前条数），点击取一次
  快照打开查看弹窗；弹窗限高 360dp 可滚动、空态有提示，底部「清空」（红色 `TextActionButton`）与
  「完成」。快照式展示避免日志持续写入导致文本跳动；弹窗进场沿用 `GlassDialog` 的 alpha 淡入。

### 视觉 / 动效 / 可访问性

- 复用全站设计语言：`ArrowPreference` 入口、`TextActionButton` 按压反馈（48dp 热区、`Role.Button`
  读屏语义、`LocalReduceMotion` 静帧降级）、`GlassDialog` 统一进出场；未新增主题变量或逐帧动画。
- 限高滚动只影响自身弹窗，不触发布局抖动；长日志在弹窗内滚动，不撑破屏幕。

### 已知差异 / 待确认

- 原版日志落盘并可跨重启保留、含「同步错误日志」开关与网络上报；本轮为内存缓冲、仅本次运行可见、
  重启清空（对应副标题文案已注明）。落盘需新增文件读写与损坏隔离，风险偏高，留待后续单独立项。
- 原版 `getLogs` 按 `----lx log----` 分段并倒序展示；本轮为简单的时间戳单行列表，语义等价但格式不同。

## 第四十五轮：搜索页热搜与历史并列显示（v1.9.0）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮仅
> `SearchScreen.kt` 一个源码文件改动，通过 `scripts/selfcheck.py` 静态自检，构建按约定走 GitHub
> Actions 云端。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **热搜 + 历史并列显示**（`SearchScreen.kt` / 空态引导区）：原版搜索页 `BlankView` 在「显示热搜」
  `search.isShowHotSearch` 或「显示历史」`search.isShowHistorySearch` 任一开启、且输入为空/未搜索/
  无结果时，热搜在上、历史在下并列展示。移植版此前热搜块与历史块是两个各自 `return@Column` 的
  独立分支，历史优先命中后热搜永远不渲染，两开关同开时热搜被吞掉。本轮把两块收拢为一次
  `showHotBlock || showHistoryBlock` 判断、并列渲染：热搜在前（对齐原版 `HotSearch` 位于
  `HistorySearch` 之前），历史在后继续用 `.weight(1f).verticalScroll()` 承载最多 30 条记录。
  两块的原始触发条件逐字保留（`blankNoResults` 仅抽出公共部分），空白结果/空态语义零变化。

### 动效 / 视觉 / 可访问性

- **进场动效统一**：热搜与历史共用一个 `animateFloatAsState`（`MotionBaseMs`，仅动 alpha，不触发
  布局抖动），`LocalReduceMotion` 时 0ms 静帧到位；此前仅热搜有淡入、历史为硬切。
- **并列层级间距**：仅当两块同时显示时，在热搜与历史之间插入 12dp 间距；仅一块显示时不产生多余
  空白，避免单独历史/单独热搜场景出现空档。历史词条的 `historyRowClickable`（按压缩放 + 读屏语义）、
  热搜词条的 `FilterChip`、`TextActionButton`「清空」按钮全部保持不变。

### 已知差异 / 待确认

- 原版历史与热搜同处一个 `ScrollView`，两块均可整体滚动；移植版历史用 `.weight(1f)` 占满剩余空间
  单独滚动、热搜固定在上（横向 `LazyRow`）。两开关同开时的可见性与顺序已对齐，滚动容器结构差异
  为移植版既有布局，本轮未改（避免触碰外层 `Column` 布局与滚动上报逻辑）。
- 未引入长按手势、未改历史 30 条上限与清空逻辑。

### 工程

- 版本 1.8.9 → 1.9.0（versionCode 46 → 47）；README / ANALYSIS 同步。

## 第四十四轮：定时停止支持任意分钟（v1.8.9，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮仅
> `SettingScreen.kt` 一个源码文件改动，通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub
> Actions 云端。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **定时停止自定义分钟**：原版 `TimeoutExitEditModal` 允许输入任意分钟数，移植版此前「定时停止
  播放」弹窗仅提供 15/30/45/60/90/120 六档固定值。本轮在固定档位下方新增「自定义分钟（1-1440）」
  输入框：
  - 数字键盘、单行、`OutlinedTextField` 内联错误提示（`isError` + `supportingText`）；
  - 合法值（1-1440，即 24 小时内）走既有 `viewModel.setTimeoutExit(min)`，底层 `PlayerRepository.
    startTimeoutExit(Int)` 本就支持任意分钟并做 `Long` 运算溢出钳制；
  - 非法输入时「开始定时」按钮不响应，错误就地提示，不额外弹窗、不改动播放状态；
  - 每次打开弹窗清空上次输入（对齐原版每次从空输入开始）。

### 动效 / 交互 / 可访问性

- 「开始定时」复用全站公共 `TextActionButton`：按压缩放（`Motion.press`）、48dp 命中区、
  `Role.Button` 读屏语义、`LocalReduceMotion` 静帧降级，与设置页「删除」规则、搜索页「清空」
  历史同一手感；无新增主题变量、无新增逐帧动画。

### 已知差异 / 待确认

- 自定义分钟上限取 1440（24 小时）为保守约束；原版理论可输入更大值，但超大值在移动端无实际
  意义且受 `setTimeoutExit` 钳制，未放开。如需与原版完全一致（无上限），后续单独评估。
- 原版时间编辑弹窗内含「播完再退」选项，移植版该开关已在弹窗外独立提供（「播完当前歌曲再停」），
  语义等价，未重复放入本弹窗。
- 运行日志查看/清空、自动清理已播放列表、简繁歌词、同步、评论、逐字歌词等差异项风险或依赖偏高，
  本轮未纳入（详见问题清单）。

### 工程

- 版本 1.8.8 → 1.8.9（versionCode 45 → 46）；README / ANALYSIS 同步。

## 第四十三轮：播放页动态背景（theme.dynamicBg）（v1.8.8，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮新增
> 原版 `theme.dynamicBg` 能力（移植版此前完全缺失），改动 5 个源码文件 + 版本号与文档，
> 通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理结构/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐（原版缺失项）

- **播放页动态背景**（`SettingsRepository.kt` / `SettingViewModel.kt` / `SettingScreen.kt` /
  `PlayerScreen.kt` / `TrackCover.kt`）：原版设置 `theme.dynamicBg`（默认 false）会让播放页
  背景跟随当前播放封面主色，移植版此前该偏好完全缺失、播放页背景恒为主题纯色。本轮补齐：
  - 新增偏好键 `theme.dynamicBg` 与 `Flow<Boolean>`（默认 false，与原版 defaultSetting 一致），
    ViewModel 暴露 `StateFlow` 与 setter，设置页「基本设置 → 主题色」下方新增开关；
  - 播放页在内容最底层绘制封面主色的垂直渐变光晕，开关关闭 / 取色失败时整层退化为无操作。
  - **取色复用现有封面缓存链路**（`TrackCover.kt` 的 `rememberCoverBitmap`，96px 小图 + 4bit
    直方图取频次最高色桶 + 跳过近黑近白 + 向中灰降饱和提亮），与播放页大图共享内存缓存与
    并发治理，同一 URL 只解码一次、不产生额外网络请求、不引入任何新依赖。

### 动效 / 视觉 / 可访问性

- **切歌平滑换色**：背景主色经 `animateColorAsState` 320ms 过渡，切歌时不再硬切；减弱动效
  （`LocalReduceMotion`）时时长为 0，一帧到位，符合低性能设备与前庭敏感用户约定。
- 渐变透明度固定 0.18f，配合前景内容的内边距，不影响歌词/控件可读性；深浅主题下取色均向
  中灰靠拢，避免深色封面把背景压得过暗。

### 已知差异 / 待确认

- 原版 dynamicBg 用高斯模糊的封面大图铺满背景，本轮采用「主色渐变光晕」的保守实现：视觉更
  克制、性能开销更低，且能复用既有缓存链路；若需 1:1 复刻模糊背景，需引入额外模糊处理，
  与本项目「不引入重依赖、低风险」约定冲突，留待后续具备真机验证条件时评估。
- 取色用 4bit 直方图近似主色，非精确算法；对色彩极丰富的封面取到的是占比最高色桶，观感稳定
  但可能与视觉「第一眼主色」略有出入，属可接受的保守近似。
- 开关默认关闭，老用户升级后播放页观感零突变；开启后才出现动态背景（与原版默认一致）。

### 工程

- 版本 1.8.7 → 1.8.8（versionCode 44 → 45）；README / ANALYSIS 同步。

## 第四十二轮：播放页歌词位置锁定 + 胶囊交互统一（v1.8.7，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮仅
> `PlayerScreen.kt` 一个源码文件改动，通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub
> Actions 云端。零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **播放页歌词位置锁定快捷入口**（`PlayerScreen.kt` / `PlayerMoreSettings`）：原版播放页
  `MoreBtn/DesktopLyricBtn` 短按切换桌面歌词开关、长按切换位置锁定（`desktopLyric.isLock`），
  移植版此前在播放「更多设置」弹窗只提供开/关，锁定须跳到「设置 → 桌面歌词 → 锁定歌词位置」。
  本轮在开/关胶囊下方就近补「锁定歌词位置 未锁定/已锁定」两档：读既有
  `settings.desktopLyricLocked` Flow，写入走既有 `setDesktopLyricLocked()`，由 LxApp 的 Flow
  监听实时同步给悬浮窗（`DesktopLyric.setLocked`，锁定时禁止拖动、轻点暂停/继续照常）。
  零新增偏好键、零新增 ViewModel 方法。

### 动效 / 视觉 / 可访问性

- **胶囊交互统一**（`PlayerMoreSettings`）：该弹窗的「歌词对齐」「桌面歌词」「锁定歌词位置」
  三组选择项此前是手写裸 `Text` 胶囊（选中态硬切底色、无按压反馈、无减弱动效门控），现统一改用
  全站公共 `FilterChip`——自带按压缩放（0.96，`Motion.press`）、选中态底色渐变（160ms）、
  48dp 命中区、`LocalReduceMotion` 静帧降级与读屏「已选中/未选中」语义，与搜索页 / 设置页
  同一交互语言。无新增主题变量、无逐帧动画，亮/暗主题观感一致。

### 已知差异 / 待确认

- 原版 `DesktopLyricBtn` 为「短按开关 + 长按锁定」复用同一图标，本轮沿用移植版既有的「弹窗内
  显式两档胶囊」形态（可读性更好、易发现），未做长按手势（避免引入 `combinedClickable` 与长按
  判定复杂度）；功能语义与操作入口均已对齐。
- 锁定胶囊与开关同处弹窗，锁定时若桌面歌词未开启不会有可见效果（与原版独立偏好语义一致）。

### 工程

- 版本 1.8.6 → 1.8.7（versionCode 43 → 44）；README / ANALYSIS 同步。

## 第四十一轮：桌面歌词阴影色联动（v1.8.6，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异」的低风险补齐。本轮 1 个源码文件改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐（视觉 / 可访问性）

- **桌面歌词阴影色联动**（`DesktopLyric.kt`）：原版桌面歌词 9 档主题色板中，仅「黑」字档
  （`#000000`）配白色阴影，其余 8 档配 `rgba(0,0,0,0.6)` 黑阴影，用于保证深色透明悬浮窗上黑字
  仍可辨认。移植版此前阴影色写死为 `0xB3000000`（黑），用户选「黑」色歌词时会出现
  「黑字 + 黑阴影」难以看清的可访问性问题。本轮在 `refresh()` 中按当前行颜色（`playedColorOverride
  ?: accentColor`）的相对亮度（Rec.709）推导阴影色：深色字（亮度 < 0.15）用近 70% 白阴影，
  其余沿用历史黑阴影。刷新指纹 `key` 已含颜色状态，改色即时生效；仅调 `setShadowLayer`，
  不重建窗口、不触碰 span 文本与播放内核。

### 动效 / 视觉

- 阴影切换随歌词/颜色刷新一次性重设，无逐帧动画、无布局抖动，符合 `LocalReduceMotion` 与
  低性能设备约定。默认（跟随主题/亮色主题字）继续用黑阴影，老用户升级观感零突变。

### 已知差异 / 待确认

- 判定阈值取 0.15（保守）：纯黑(0)命中白阴影，原版色板其余 8 档（最暗的红 #ff1222 亮度约 0.27）
  均高于阈值、保持黑阴影，与原版 8:1 的表现精确一致。极深非黑自定义色（如深灰）也会走白阴影，
  属合理的可读性增强；如需 100% 复刻原版「仅 #000000 白阴影」，可将判定改为等值比较。
- 本轮未新增独立的 `lyricShadowColor` 偏好键与设置 UI：原版并无独立阴影色选择入口，它是色板
  选择 `lyricPlayedColor` 时联动写入的；联动方案行为与原版一致、改动面更小（单文件、易回滚）。

### 工程

- 版本 1.8.5 → 1.8.6（versionCode 42 → 43）；README / ANALYSIS 同步。

## 第四十轮：播放页桌面歌词快捷开关（v1.8.5，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异」的低风险补齐。本轮改动全部通过
> `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **播放页桌面歌词快捷开关**（`PlayerViewModel.kt` / `PlayerScreen.kt`）：原版播放页 `MoreBtn` 提供
  `DesktopLyricBtn`（短按切换桌面歌词开关），移植版此前只能跳到「设置 → 桌面歌词」操作。本轮在播放
  「更多设置」弹窗内就近补「桌面歌词 开/关」两档胶囊：
  - `PlayerViewModel` 新增 `setDesktopLyricEnabled()`，与 `SettingViewModel` 同一语义（写偏好 + 有权限时
    立即建/拆悬浮窗），复用既有 `DesktopLyric.canShow/start/stop`，零新增偏好键。
  - 弹窗开关读既有 `settings.desktopLyricEnabled` Flow；关闭直接停悬浮窗，开启前检查悬浮窗权限，
    未授权则拉起系统授权页（与设置页同源），避免写入 true 却看不到歌词。

### 动效 / 视觉

- 复用项目既有语言：开/关胶囊与同弹窗「歌词对齐」胶囊同形态（`ChipShape` + 语义色选中态 + `Role.Tab`），
  无新增主题变量、无新增逐帧动画，符合减弱动效与低性能设备约定。

### 已知差异 / 待确认

- 原版 `DesktopLyricBtn` 为「短按切换开关 + 长按切换锁定」，本轮只补核心的短按开关；位置锁定仍可在
  「设置 → 桌面歌词 → 位置锁定」操作（长按入口未做，避免引入 `combinedClickable` 与长按判定复杂度）。
- 授权返回后本弹窗不自动打开开关（设置页有窗口焦点复检会自动开）；用户授权后需再点一次「开启」。
  原因是弹窗内做焦点复检需引入 `DisposableEffect`/`LocalView`，收益低、风险相对高，故按低风险策略略过。

### 工程

- 版本 1.8.4 → 1.8.5（versionCode 41 → 42）；README / ANALYSIS 同步。

## 第三十九轮：桌面歌词垂直对齐 + 播放页歌词设置 + 批量添加（v1.8.4，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **桌面歌词垂直对齐**（`SettingsRepository.kt` / `DesktopLyric.kt` / `LxApp.kt` / `SettingViewModel.kt` / `SettingScreen.kt`）：
  原版 `desktopLyric.textPosition.y`（top/center/bottom，默认 top）此前移植版完全缺失，只有水平 X 对齐。本轮补齐：
  - 新增偏好键与 Flow（默认 top）、setter；`LxApp` 冷启动订阅、独立协程 + catch 同步给原生悬浮窗；
  - `DesktopLyric` 拆分水平/垂直两个 gravity 分量并合成写回两个 TextView，`setTextPositionY()` 实时生效、不重建窗口；
  - 设置页「桌面歌词对齐」下新增「垂直位置」三档胶囊（顶部/居中/底部）。
  - 默认 top 与原版一致；悬浮 TextView 为 WRAP_CONTENT，垂直 gravity 无多余空间可分配，老用户升级观感零突变。
- **播放页就近提供歌词字号/对齐**（`PlayerScreen.kt`）：原版播放页 `SettingPopup` 提供歌词字号与左/居中对齐，
  移植版此前仅在「设置 → 歌词设置」可调。本轮在「更多设置」弹窗内补歌词字号滑块（0.8~1.8，松手落盘）
  与对齐两档胶囊，直读直写既有偏好，不改 ViewModel。
- **我的列表批量添加**（`MyListsScreen.kt`）：原版多选底栏同时有「移动」与「添加」，移植版此前只有「移动」。
  本轮复用「移动到」对话框，新增复制模式：只写入目标列表、源列表保留；ViewModel 新增 `addMusics()`，
  repository 内部已按 id 去重。

### 动效 / 视觉

- 本轮复用项目既有动效语言：设置页垂直位置胶囊沿用 `FilterChip`（按压缩放 0.96 + 选中态渐变 + 减弱动效静帧）；
  播放页歌词对齐胶囊沿用播放模式同款胶囊形态；未新增逐帧动画，符合减弱动效与低性能设备约定。

### 已知差异 / 待确认

- 桌面歌词垂直对齐在单行（WRAP_CONTENT 贴合内容）下与 center 观感无可见差异，主要在多行 + 固定高度场景体现；
  保留该设置以与原版配置键完全对齐。
- 播放页歌词字号/对齐写入经协程落盘，未做节流（低频操作，滑块用本地态只在松手写一次）。

### 工程

- 版本 1.8.3 → 1.8.4（versionCode 40 → 41）；README / ANALYSIS 同步。

## 第三十八轮：未播放歌词颜色（v1.8.3，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **未播放歌词颜色**（`SettingsRepository.kt` / `SettingViewModel.kt` / `DesktopLyric.kt` / `SettingScreen.kt` / `LxApp.kt`）：
  原版 `desktopLyric.style.lyricUnplayColor` 控制桌面歌词后续行（未播放歌词）颜色，移植版此前固定为次要白、无法单独选色。本轮补齐：
  - 新增偏好键 `desktopLyric.style.lyricUnplayColor`（仅接受合法 `#RRGGBB`，损坏值回退 null）与 setter（null 清除覆盖）；
  - 设置页「歌词设置 → 未播放歌词颜色」提供 10 色色板 +「默认」项，两行排布避免窄屏挤压；
  - `DesktopLyric` 新增 `setUnplayColor()`，后续行按所选色渲染；改色只重绘 `TextView` span、不重建窗口、不打断播放；
  - `LxApp` 冷启动订阅新设置，`catch` 隔离损坏偏好。

### 视觉 / 兼容性

- **默认观感不变**：未选色时（null）沿用历史「次要白」后续行，老用户升级零突变；当前行配色（`lyricPlayedColor`）不受影响，两者独立。
- 色值切换纳入歌词刷新指纹但不重建 View；不新增逐帧动画，符合减弱动效与低性能设备约定。

### 工程

- 版本 1.8.2 → 1.8.3（versionCode 39 → 40）；README 同步。

## 第三十七轮：桌面歌词主题色板（v1.8.2，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **桌面歌词主题色板**（`SettingsRepository.kt` / `SettingViewModel.kt` / `DesktopLyric.kt` / `SettingScreen.kt` / `LxApp.kt`）：
  原版 `desktopLyric.style.lyricPlayedColor` 有 9 色色板（`LyricDesktop/Theme.tsx`），移植版此前只跟随主题主色、无法单独选色。本轮补齐：
  - 新增偏好键 `desktopLyric.style.lyricPlayedColor`（仅接受合法 `#RRGGBB`，损坏值回退 null）与 setter（null 清除覆盖）；
  - 设置页「歌词设置 → 桌面歌词对齐 → 歌词颜色」提供原版 9 色色板 + 「跟随主题」默认项，两行排布避免窄屏挤压；
  - `DesktopLyric` 新增 `setPlayedColor()`，当前行歌词（含 ♪）整体按所选色渲染，后续行仍用次要白色体现层级；改色只重绘文本、不重建窗口、不打断播放；
  - `LxApp` 冷启动订阅新设置，`catch` 隔离损坏偏好。

### 视觉 / 兼容性

- **默认观感不变**：未选色时（null）沿用原「主题主色高亮当前行 ♪」行为，老用户升级零突变；选色后由「♪ 单字符着色」扩展为「整行着色」，更贴近原版 playedColor 语义。
- 色值切换纳入歌词刷新指纹但不重建 View；不新增逐帧动画，符合减弱动效与低性能设备约定。

### 工程

- 版本 1.8.1 → 1.8.2（versionCode 38 → 39）；README 同步。

## 第三十六轮：悬浮歌词宽度设置（v1.8.1，上一轮）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **悬浮歌词宽度设置**（`SettingsRepository.kt` / `SettingViewModel.kt` / `DesktopLyric.kt` / `SettingScreen.kt`）：
  原版 `desktopLyric.width`（10~100%，默认 100%）此前移植版完全缺失——悬浮窗宽度固定为
  「屏幕宽 − 24dp」，窄屏/横屏或想让歌词不遮挡两侧内容时无法调整。本轮沿上一轮
  `maxLineNum` 的同一条「DataStore → ViewModel → 原生悬浮窗」链路补齐：
  - 新增 `desktopLyric.width` 偏好键（钳制 10~100，默认 100）与同步 setter；
  - `DesktopLyric` 新增 `widthPercent` 与 `setWidthPercent()`，抽 `computeWidth()` 供启动与实时调整共用，
    窗口已存在时按新百分比 `updateViewLayout` 且保留当前 x/y 位置，不重建窗口、不打断播放；
  - 设置页「歌词设置 → 歌词宽度」新增滑块，拖动即时生效、节流写盘、离开页面补写；
  - `LxApp` 冷启动订阅新设置，偏好损坏时 `catch` 隔离，不拖垮其它初始化。

### 视觉 / 兼容性

- **默认观感不变**：100% 时沿用历史「屏幕宽 − 24dp」内边距（非真正满屏），老用户升级后视觉零突变；
  低于 100% 才按占比计算，最小 160dp 保证歌词可读。
- 宽度变化只改 Window 布局参数，不触发歌词文本重算、不进刷新指纹，零额外逐帧开销。

### 工程

- 版本 1.8.0 → 1.8.1（versionCode 37 → 38）；README 同步。

## 第三十五轮：桌面歌词多行显示（v1.8.0）

> 对照原版 lx-music-mobile v1.9.2 的 `desktopLyric.maxLineNum` 补齐移植版缺失的一项能力。
> 本轮改动全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议；沿现有设置链路实现，可单独回滚。

### 功能对齐

- **桌面歌词多行显示**（原版 `desktopLyric.maxLineNum`，1~8 行，默认 5）：此前移植版悬浮窗固定只显示
  当前行 + 翻译副行，长歌词一次只能看一句；原版按该设置显示从当前行起的连续多行。本轮在
  `SettingsRepository` 新增 `desktopLyric.maxLineNum`（DataStore int key，读取钳制 1~8，默认 5），
  `SettingViewModel` 暴露状态与节流 setter，`SettingScreen` 在「歌词设置 → 单行显示」下方新增
  「显示行数」滑块（即时生效、离开页面补写），`LxApp` 冷启动订阅同步给原生悬浮窗。
- **原生渲染**（`DesktopLyric.kt`）：`refresh` 从当前行起按 `maxLineNum` 拼接连续歌词（跳过空行、
  不足则提前结束），当前行「♪」用主题主色、后续行用次要白 `0xB3FFFFFF` 体现视觉层级；内容指纹
  纳入 `maxLineNum`，保证只改行数也会重排。`mainText.maxLines` 随笔数/单行开关即时更新，「单行显示」
  开启时强制 1 行、此设置暂不生效（summary 有提示）。多行全程只改文本与换行，不重建窗口、
  不触碰播放状态机。

### 工程

- 版本 1.7.7 → 1.8.0（versionCode 36 → 37）；README、ANALYSIS、CHANGELOG 同步。
- 验证：`python3 scripts/selfcheck.py` 通过（exit 0）；云端构建由 GitHub Actions 验证。

## 第三十四轮：记住列表滚动位置（v1.7.7）

> 对照原版 lx-music-mobile v1.9.x 的 `list.isSaveScrollLocation` 补齐移植版完全缺失的一项能力。
> 本轮改动全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议；纯 UI 层实现，可单独回滚。

### 功能对齐

- **记住列表滚动位置**（原版 `list.isSaveScrollLocation`，默认 `true`）：此前从歌单详情、榜单详情、
  歌单广场、我喜欢、我的列表、播放队列返回时总是从顶部开始，长列表要重新滑回原处；原版会停在
  离开时的位置。新增公共组件 `ScrollPositionStore.kt`：按页面 key（含音源/歌单 id 隔离）在进程内
  保存「首个可见项下标 + 行内偏移」，返回再进入时恢复；详情页数据异步到达后补一次滚动，确保
  恢复生效。关闭开关时传 null 走原来的从顶部开始，行为可回退。
- **设置项**：「列表设置 → 记住列表位置」开关（默认开启，与原版默认值一致），一处下发到各列表页，
  不为每个页面增加订阅。

### 工程

- 新增 `ui/components/ScrollPositionStore.kt`；改动 11 个文件，均为小步、可回滚改动。

## 第三十三轮：搜索历史时机 + 到底提示 + 音源删除二次确认（v1.7.7，本次）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **确认搜索即记历史，与请求成败无关**（`SearchViewModel.kt:search`）：原版 `Search/index.tsx:90`
  在 `handleSearch` 中无条件 `addHistoryWord(text)`，无论请求成功、失败或断网都会留存词条。
  移植版此前 `recordHistory(text)` 只写在音乐/歌单两处 `onSuccess` 内，网络异常或音源报错时
  搜索词被丢弃。本轮把记录移到请求发出前无条件执行（内部仍按「显示搜索历史」开关门控，
  并保留去重与 15 条上限），搜索链路、切源重搜与播放逻辑均不变。

### UI / 交互

- **搜索结果到底提示**（`SearchScreen.kt`）：对齐原版 `OnlineList` 的 `list_end`（「到底啦~」）。
  此前 `hasMore=false` 时列表末尾只是静默隐藏加载按钮，用户难以分辨「已加载完」与「加载中断」。
  新增共用组件 `ListEndHint`（次要色 footnote、纯静态、无动画），仅在有结果、无更多、
  非加载中且无错误时展示；音乐与歌单两个结果列表一致，不触发布局抖动或逐帧调度。
- **音源删除二次确认**（`SourceScreen.kt`）：对齐原版 `UserApiEditModal/List.tsx` 的
  `confirmDialog` + `user_api_remove_tip`。此前管理弹窗点「删除」立即移除、误触不可撤销；
  现在先弹确认框并显示音源名（`你真的要移除「xxx」吗？`），确认后才调用原 `delete(id)`，
  删除逻辑本身不变。

### 工程

- 版本 1.7.6 → 1.7.7（versionCode 35 → 36）；README、ANALYSIS、CHANGELOG 同步。
- 验证：`python3 scripts/selfcheck.py` 通过（exit 0）；云端构建由 GitHub Actions 验证。

## 第三十二轮：搜索音源持久化 + 音源 chip 自动滚到选中项（v1.7.6）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **搜索音源冷启动恢复与切源落盘**（`SettingsRepository.kt` / `SearchViewModel.kt` / `SearchScreen.kt`）：
  原版 `utils/data.ts` 的 `getSearchSetting/saveSearchSetting` 除 `search.type` 外还持久化 `search.source`
  （`Search/index.tsx:70` 切源即 `saveSearchSetting({ source })`，冷启动用持久化 source 初始化来源列表）。
  移植版上一轮已补齐 `search.type`，但 `selectedSource` 仍仅 `rememberSaveable` —— 进程被杀后冷启动回到
  「全部」，用户上次选的搜索音源丢失。本轮新增 `search.source` key（默认 `all`），切源即时落盘、冷启动读取
  恢复；恢复值做白名单校验（`all` + 内置源），非法/旧版本自定义源一律回落 `all`，避免选中态落空。搜索链路
  与切源重搜逻辑不变。

### UI / 动效

- **音源 chip 自动滚到选中项**（`SearchScreen.kt`）：恢复的音源（如 wy/mg）在横向 chip 行较靠后，
  此前选中态可能停在可视区外，用户看不到当前音源。给音源 `LazyRow` 绑定 `rememberLazyListState`，
  选中音源变化时 `animateScrollToItem` 平滑滚到该项；走 Motion 语义（Compose 默认 spring），减弱动效
  系统下由平台动画时长缩放统一降级为静帧。无新增依赖、无布局抖动（只滚动容器，不改列表结构）。

### 工程

- 版本 1.7.5 → 1.7.6（versionCode 34 → 35）；README、ANALYSIS、CHANGELOG 同步。
- 验证：`python3 scripts/selfcheck.py` 通过（exit 0）；云端构建由 GitHub Actions 验证。

## 第三十一轮：搜索类型持久化 + 导入上限前置 + 首页副标题省略（v1.7.5，本次）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **搜索类型冷启动恢复**（`SettingsRepository.kt` / `SearchViewModel.kt`）：原版 `utils/data.ts`
  的 `getSearchSetting/saveSearchSetting` 会持久化 `search.type`（音乐/歌单），冷启动恢复。移植版
  此前 `SearchViewModel.searchType` 仅为内存默认值，用户切到「歌单」后重启 App 会回到「音乐」。
  本轮新增 `search.type` DataStore key（默认 `music`），`init` 读取恢复、`setType` 即时写回，
  搜索链路与类型切换逻辑不变。
- **音源导入上限前置拦截**（`SourceViewModel.kt`）：原版 `ImportBtn.tsx` 点导入即校验数量上限。
  移植版此前在网络下载/文件读取**完成后**才 `count()` 校验，达到 20 个上限仍会白跑一次下载/读文件。
  本轮把上限校验前移到下载/读文件之前入口处立即 return，落库前保留原有二次校验（防并发），
  错误文案统一按 `MAX_COUNT` 常量生成。

### UI / 响应式

- **首页入口卡副标题单行省略**（`HomeScreen.kt`）：「本地歌单与收藏」「平台歌单」两处副标题此前
  无 `maxLines`，系统大字号或窄屏下会换行撑高卡片、与相邻卡片不等高。补 `maxLines=1` +
  `TextOverflow.Ellipsis`，与同页「音源管理」副标题的处理保持一致。纯静态裁行，无逐帧开销。

### 工程

- 版本 1.7.4 → 1.7.5（versionCode 33 → 34）；README、ANALYSIS 同步。
- 验证：`python3 scripts/selfcheck.py` 通过；云端构建由 GitHub Actions 验证。

## 第三十轮：播放页状态对齐 + 歌词字号联动（v1.7.4，本次）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检与 `assembleDebug --no-build-cache` 全量编译。
> 零新增依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **播放缓冲状态提示**（`PlayerScreen.kt`）：原版 `Status.tsx` 在播放页显示加载/缓冲文案
  （`player__buffering`「缓冲中...」）。移植版 `state.loading` 早已按 `Player.STATE_BUFFERING`
  维护，但 UI 从未展示——切歌取链接/缓冲时进度条不动、无任何反馈。本轮在错误提示同一位置
  补一行次要色「缓冲中…」状态（与 error 互斥），淡入淡出、减弱动效时静帧到位，只动 alpha 不挤布局。

### UI / 一致性

- **翻译歌词首帧不再闪现**（`PlayerScreen.kt`）：`showLrcTranslation` 的 `collectAsState(initial=...)`
  由 `true` 改为 `false`，与落盘默认（`SettingsRepository`、`defaultSetting.ts` 均为 false）一致，
  消除未改过设置的用户冷启动「先闪出翻译行、DataStore 读到 false 后再熄灭」。
- **罗马音/翻译副行字号随主歌词联动**（`PlayerScreen.kt`）：副行此前固定 `footnote1`，
  用户调大「歌词字号」时主行变大、副行不变，层级失衡。改为 `baseSp * 0.8`（对齐原版
  `Lyric.tsx` 的 `size * 0.8`），字号设置对主副行一致生效。

### 工程

- 版本 1.7.3 → 1.7.4（versionCode 32 → 33）；README 同步。

## 第二十九轮：音源描述/版本格式 + 搜索欢迎语与联想词（v1.7.3）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动
> 全部通过 `scripts/selfcheck.py` 静态自检，构建走 GitHub Actions 云端。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **音源列表展示脚本描述**（`SourceScreen.kt`）：原版 `List.tsx` 在音源名下方单独一行展示
  脚本头部 `@description`。此前移植版的 `ApiSourceRepository.matchInfo` 已解析并入库该字段，
  但 UI 只显示作者+版本，用户在音源列表看不到脚本用途。本轮补一行描述（次要色、最多两行省略）。
- **版本号补 v 前缀**（`SourceScreen.kt`）：原版 `formatVersionName` 对纯数字版本加 `v`
  （如 `1.2.3 → v1.2.3`）。本轮新增同语义的 `formatVersionName`，数字开头补 v，其余原样。
- **搜索页欢迎语**（`SearchScreen.kt`）：原版 `BlankView` 在历史、热搜两个开关都关闭时显示
  「搜我所想~~😉」。移植版此前该场景一路落到空结果列表、整页空白。本轮在初始空白态
  （两开关关 + 未搜索 + 输入空 + 无结果）复用 `EmptyHint` 展示居中引导语，沿用全站空态的
  淡入上浮动效与减弱动效静帧降级。

### UI / 动效 / 可访问性

- **联想词单行截断**（`TextActionButton.kt` / `SearchScreen.kt`）：原版 `TipList` 用
  `numberOfLines={1}`。移植版联想词此前可换行撑高下拉、挤动结果列表。给公共
  `TextActionButton` 增加可选 `maxLines`（默认 `Int.MAX_VALUE`，既有调用方行为完全不变），
  联想词处传 `maxLines = 1` + 尾部省略。只动 Text 的裁行，不触发布局抖动。

### 工程

- 版本 1.7.2 → 1.7.3（versionCode 31 → 32）；README 同步。
- 验证：`python3 scripts/selfcheck.py` 通过；云端构建由 GitHub Actions 验证。

## 第二十八轮：导出音源脚本 + 动效/文案收尾（v1.7.2）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐。本轮改动通过
> `scripts/selfcheck.py` 静态自检与本地 `assembleRelease`（JDK 20 + SDK 37）构建。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **导出自定义音源脚本**（`SourceViewModel.kt` / `SourceScreen.kt`）：对齐原版 `ScriptImportExport` 的导出方向。
  此前移植版只有网络/文件/剪贴板三种**导入**，无法把已导入的脚本导出备份或分享。本轮长按音源弹出的
  对话框由「删除确认」扩展为「管理音源」，提供「导出脚本 / 删除」两个操作；导出走 AndroidX SAF
  `CreateDocument` 选择保存位置，复用仓库既有的 `getScript(id)` 读取脚本文本写入，不再新增数据源或依赖。
  长按读屏标签由「删除音源」改为更准确的「管理音源」，列表提示同步为「长按音源可导出或删除」。

### UI / 动效 / 文案

- **首页热搜列表接入统一列表动效**（`HomeScreen.kt`）：热搜 `LazyColumn` 此前是全站唯一未套
  `animateListItem()` 的列表，刷新时增删/位移为硬切换。接入后与榜单及全站列表一致，减弱动效时静帧到位。
- **桌面歌词对齐标题消歧**（`SettingScreen.kt`）：桌面歌词区块内的分节标题原与主歌词页「歌词对齐」同名，
  改为「桌面歌词对齐」，避免用户误认为是同一设置项。
- **代码整洁**（`AppRoot.kt`）：删除重复的 `toArgb` import。

## 第二十七轮：列表显示设置对齐 + 音质角标去重 + 读屏语义（v1.7.1）

> 对照原版 lx-music-mobile v1.9.2 继续做「功能差异 + UI/动效」的低风险补齐，本轮三批改动均通过
> `scripts/selfcheck.py` 静态自检与本地 `assembleRelease`（JDK 20 + SDK 37）构建。零新增依赖、
> 不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。

### 功能对齐

- **播放队列副标题接入列表显示设置**（`PlayQueueScreen.kt`）：原版 `list.isShowSource / isShowInterval /
  isShowAlbumName` 三项开关此前在收藏页、搜索页、歌单/榜单详情均已生效，唯独播放队列固定显示
  「歌手 · 来源」、无视设置。本轮按收藏页 `FavoriteCard` 同一套 `buildList` 组装逻辑接入三项开关，
  全站列表页显示设置至此完全一致。

### UI / 视觉层级

- **搜索页音质角标去重**（`SearchScreen.kt`）：搜索结果此前在歌名右侧有 `QualityBadge` 角标、副标题下方
  又有一行纯文字音质标签，是全站唯一的「双重音质」展示，多出的一行还撑高卡片、压缩长列表可见条数。
  去重后只保留角标，与收藏/歌单/榜单/我的列表一致。
- **音质角标换源刷新**（`QualityBadge.kt`）：角标档位此前用 `remember(music.id)` 缓存，同一首歌换源后
  id 可能不变、但可用音质会变（如 128k 源切到 flac 源），导致角标停留在旧档位。key 纳入
  `music.source / _qualitys / qualitys`，换源重组时重新判定。

### 可访问性 / 响应式

- **长按读屏语义化**（`SourceScreen.kt` / `SongListScreen.kt` / `MyListsScreen.kt`）：`GlassSurface` 的
  `onLongClickLabel` 默认是「打开歌曲操作」，但音源页长按是删音源、歌单广场是收藏、我的列表是重命名，
  TalkBack 会误播。三处分别传入准确标签（删除音源 / 收藏歌单 / 重命名列表）。
- **音源导入按钮响应式**（`SourceScreen.kt`）：网络/文件/剪贴板三个导入按钮原用固定 `Row`，系统大字号或
  窄屏下「剪贴板导入」被挤出屏幕。改 `LazyRow` + `spacedBy(8.dp)`，与搜索页音源 chip、多选底栏一致，
  超出可横滑、按钮不压缩不裁切。

### 已知差异 / 待确认

- 音源「更新提示」开关当前仅存储状态、未接入实际更新检测（原版 `syncSourceList`）；完整实现需在数据库
  保存脚本来源 URL 并新增网络检测与冲突提示，改动面偏大，本轮未纳入——列为后续待确认项。

### 工程
- 版本 1.7.0 → 1.7.1（versionCode 29 → 30）；README / ANALYSIS 同步。
- 验证：`python3 scripts/selfcheck.py` 通过；`./gradlew assembleRelease --offline` 三批 + 最终构建退出码均为 0。

---

## 第二十六轮：播放缓存 + 元数据缓存 + 音质角标（v1.7.0）

> 对照原版 lx-music-mobile v1.9.2，本轮补三项此前**完全缺失**的能力：播放缓存（离线缓存）、
> 歌词/链接元数据缓存的管理入口、列表音质角标。零新增依赖（`media3-datasource` 本就是
> `media3-exoplayer` 的传递依赖）、不改路由/状态管理/播放状态机、不触碰 QuickJS 与音源协议；
> 全部 `.kt` 改动通过 `scripts/selfcheck.py`，并本地 `assembleRelease`（JDK 20 + SDK 37）验证。

### 功能对齐（原版缺失项）

- **播放缓存**（原版 `player.cacheSize`，新增 `core/player/PlaybackCache.kt`）：移植版此前完全没有
  播放缓存，同一首歌反复播放每次都要回源，弱网/切后台回来常卡在 buffering。本轮用 `SimpleCache` +
  `LeastRecentlyUsedCacheEvictor` + `CacheDataSource` 组成 `cache -> http` 数据源链：
  - 默认 1024 KB（与原版 `'player.cacheSize': '1024'` 一致），档位 关闭 / 1 / 32 / 64 / 128 / 256 / 512 MB；
  - 缓存目录 `<cacheDir>/player`，与封面 HTTP 缓存（`<cacheDir>/http`）分开，可单独清理；
  - 设置页「播放设置 → 播放缓存」显示占用/上限，可切换档位与清空。
  - **关键实现约束**：media3 1.8.0 的 `ExoPlayer` 实例没有 `setMediaSourceFactory`（仅 Builder 有），
    而重建播放器会打断正在播放的歌。因此 ExoPlayer 持有一个**稳定的** `SwitchableDataSourceFactory`，
    内部按当前缓存实例决定是否套缓存层——切换容量只换引用，播放器完全无感。

- **歌词与播放链接缓存**（对齐原版 `utils/data.ts` 的 lyric / musicUrl 缓存，新增 `core/repository/MetaCache.kt`）：
  移植版此前每次切歌都重新取词，且歌词无效时还会触发「五源换源」，最坏单次切歌 6 次网络请求。
  本轮加「源+id」为键的 LRU 缓存（歌词 300 条、链接 200 条，链接 10 分钟过期以避开签名失效）。
  设置页「其他 → 歌词与链接缓存」可查看条数并分别清理。
  - 链接缓存带 10 分钟 TTL；播放报错时自动作废该曲链接缓存，避免「出错→自动下一首→切回来」
    反复拿到同一个失效链接。
  - **已知差异**：原版落盘、迁移跨版本；本轮用内存 LRU（落盘需新增序列化 + 损坏隔离，
    本项目已在该处踩过坑），冷启动后重新取词一次。

- **列表音质角标**（对齐原版 `components/common/Badge` + `OnlineList/ListItem`，新增 `ui/components/QualityBadge.kt`）：
  原版列表在歌名右侧标出 24bit / 无损 / 高品质，玩家扫一眼即可判断结果质量；
  移植版此前完全无此信息，128k 与 flac24bit 显示完全相同。本轮在搜索、收藏、歌单详情、
  我的列表、榜单详情 **5 个列表页**统一接入：判定顺序 `flac24bit > flac/ape > 320k/192k`，
  9sp 小字 + 淡底圆角标签，歌名过长时优先压缩歌名（`weight(1f, fill = false)`），
  无可用音质时不渲染（本地文件、部分用户音源）。

### 工程
- 版本 1.6.0 → 1.7.0（versionCode 28 → 29）；README 同步。
- 验证：`python3 scripts/selfcheck.py` 通过；`./gradlew assembleRelease --offline` 退出码 0。

## 第二十五轮：桌面歌词 + 主题主色 + 歌词阴影（v1.6.0）

> 对照原版 lx-music-mobile v1.9.2 的源码，本轮补两项此前完全缺失的**功能**（桌面歌词、主题色）、
> 一项设置对齐（歌词字体阴影），并打磨一处切歌动效。不引入依赖、不改路由/状态管理与播放内核，
> 不触碰 QuickJS 与音源协议；全部 `.kt` 改动通过 `scripts/selfcheck.py`，并由本地 `assembleRelease`
> 与 GitHub Actions 云端构建双重验证。

### 功能对齐（原版缺失项）
- **桌面歌词悬浮窗**（原版 `desktopLyric.*`，新增 `core/system/DesktopLyric.kt`）：移植版此前完全没有
  悬浮歌词——切到其它应用后只能靠通知栏判断在放什么。本轮用 `WindowManager` + 原生 `TextView` 实现：
  单行歌词 + 翻译副行、主题主色标记「♪」、暂停时整体降到 55% 不透明度；上下拖动移动并记住位置
  （`SharedPreferences`），轻点切换播放/暂停。**不进 Compose 树**：悬浮窗是独立 Window，没有
  `ViewTreeLifecycleOwner`，放 `ComposeView` 需要额外挂 lifecycle/savedstate 所有者，属于为样式引入
  新风险；原生 View 也不会随播放进度触发任何 Compose 重组。
  - 权限：清单补 `SYSTEM_ALERT_WINDOW`；设置页开关在未授权时引导 `ACTION_MANAGE_OVERLAY_PERMISSION`，
    返回后按**窗口焦点变化**复检权限并自动打开开关（不引入 lifecycle-compose 依赖）。
  - 生命周期：只在开关开启且已授权时创建；进程被杀则悬浮窗随之消失，下次打开 App 按开关自动恢复；
    所有窗口操作 `runCatching` 兜底，权限被撤销或 ROM 拒绝时只静默失败，不影响播放。
- **主题主色**（原版 `theme.id` 皮肤体系）：此前只有「跟随系统 / 浅色 / 深色 / 取色」四种**明暗模式**，
  没有任何主色可选。本轮不照搬原版多份色板文件（每套几十个色值，与 Miuix 色彩体系不兼容），
  而是由**一个主色**交给 Miuix 推导整套调色板（明暗两套、语义色全部自动生成，对比度由库保证）：
  默认 / 青绿 / 靛蓝 / 黛紫 / 暖橙 / 绯粉，`default` 即升级前外观；取色模式下用户主色不生效（与原版一致）。

### 设置对齐
- **歌词字体阴影**（原版 `theme.fontShadow`，默认 `false`）：给歌词文字加一层轻投影，浅色封面/壁纸下更清晰。
  只改绘制样式，不改字号与行高，因此不会引起 LazyColumn 重新测量。

### UI / 动效打磨
- **迷你条歌名/歌手切歌淡入**（`ui/AppRoot.kt`）：封面已有 220ms 淡入而文字此前是硬切，缓存命中切歌时
  出现「封面在动、文字已就位」的割裂感；补 200ms 淡入 + 6dp 上浮（仅 alpha/translationY），
  减弱动效时初值即终值、静帧到位。

### 工程
- 版本 1.5.3 → 1.6.0（versionCode 27 → 28）；README 功能表同步。
- 验证：`python3 scripts/selfcheck.py` 通过；本地 `./gradlew assembleRelease --offline` 退出码 0（JDK 20 + SDK 37）；
  云端 `Build APK` 工作流复核。

## 第二十四轮：榜单详情显示设置对齐与歌词空态统一（v1.5.3，本次）

> 对照原版 lx-music-mobile v1.9.2 补齐一项列表显示设置，并统一一处空态语言。不引入依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议；全部 `.kt` 改动通过 `scripts/selfcheck.py`。

### 功能对齐（原版设置项在最后一页生效）
- **榜单详情副标题接入三项列表显示设置**（`ui/screens/board/BoardDetailScreen.kt`）：原版 `list.isShowSource / isShowInterval / isShowAlbumName` 三项开关此前已在收藏页、歌单详情、搜索结果、我的列表四处生效，唯独榜单详情页仍硬编码「歌手 · 来源」。本轮按收藏页 `FavoriteCard` 的 `buildList` 组装方式接入——歌手恒显示，专辑名/来源/时长按需拼接，空片段过滤后不会出现悬空的「 · 」。至此三项设置在全站五个列表页全部生效。

### UI / 动效打磨
- **播放页「暂无歌词」接入统一空态**（`ui/screens/player/PlayerScreen.kt`）：这是全站最后一处裸 `Box + Text` 文字空态。改用公共 `EmptyHint`（居中 + 占位图标 + 上浮淡入入场，减弱动效时静帧），与收藏/队列/歌单/榜单/搜索等页面的空态语言一致。

### 工程
- 版本 1.5.2 → 1.5.3（versionCode 26 → 27）；README 同步。

## 第二十三轮：通知栏封面开关与迷你条封面转场（v1.5.2）

> 对照原版 lx-music-mobile v1.9.2 补齐一项设置功能，并打磨一处封面转场。不引入依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议；全部 `.kt` 改动通过 `scripts/selfcheck.py`。

### 功能对齐（原版缺失项）
- **通知栏/锁屏封面显示开关**（原版 `player.isShowNotificationImage`，默认 `true`；`SettingsRepository` / `SettingViewModel` / `SettingScreen` / `PlayerRepository` / `LxApp`）：此前移植版 `toMediaItem()` 无条件设置 `artworkUri`，用户无法关闭通知栏封面。新增同名设置项（基本设置→播放设置分组，默认 `true` 与原版一致）；关闭后媒体通知与锁屏只显示歌名/歌手，播放页封面不受影响。切换时通过 `replaceMediaItem` 即时刷新当前媒体项 metadata——它保留播放位置与播放/暂停状态、不触发切歌回调，听感无变化；当前项未解析出播放地址时跳过刷新，避免写回空 URI 误报错误。

### UI / 动效打磨
- **迷你条封面切歌淡入**（`ui/AppRoot.kt`）：播放页封面已有 260ms 淡入+缩放，但底部迷你条此前直接硬切封面（缓存命中时尤为突兀）。以歌曲 id 为 key 加 220ms 淡入 + 0.92→1 轻微缩放，与播放页入场语言一致；只动 opacity/scale（transform），不触发布局；减弱动效时静帧到位，无逐帧调度。

### 工程
- 版本 1.5.1 → 1.5.2（versionCode 25 → 26）；README 同步。

## 第二十二轮：我的列表功能对齐（v1.5.1）

> 对照原版 lx-music-mobile v1.9.2 的《我的列表》歌曲行，补齐两处显示层功能：三项列表显示设置（来源/时长/专辑名）在本页生效，以及当前播放曲目的播放态指示。不引入依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议；全部 `.kt` 改动通过 `scripts/selfcheck.py`。

### 功能对齐（原版缺失项）
- **副标题接入三项列表显示设置**（`ui/screens/mylist/MyListsScreen.kt`）：原版《我的列表》歌曲行（`Mylist/MusicList/ListItem.tsx`）会按 `list.isShowAlbumName` 追加专辑名、按 `list.isShowInterval` 显示时长，并受 `list.isShowSource` 控制来源；此前移植版该页副标题固定只有歌手名，用户在设置里的三项开关对本页完全无效。本轮按收藏页 `FavoriteCard` 的 `buildList` 组装方式接入——歌手恒显示，专辑名/来源/时长按需拼接，空片段过滤后不会出现悬空的「 · 」。至此三项设置已在收藏页、歌单详情、搜索结果、我的列表四处全部生效。
- **当前播放曲目指示**（同文件）：原版《我的列表》对正在播放的曲目用 `activeIndex` 高亮；此前移植版每行都是统一的 Play 图标，无法识别当前曲目。本轮复用播放队列页已有的 `PlayingIndicator`——当前曲目显示三条律动音柱（暂停时静帧、减弱动效时静帧），歌名染主色；只订阅 `current?.id` 与 `isPlaying` 两个派生字段，播放进度每秒变化不会触发本页重组。多选态下让位给选中/未选中图标，避免语义冲突。

### 工程
- 版本 1.5.0 → 1.5.1（versionCode 24 → 25）；README 同步。

## 第二十一轮：列表显示设置全站对齐（v1.5.0）

> 对照原版 lx-music-mobile v1.9.2 的 `list.isShowSource / isShowInterval / isShowAlbumName` 三项显示设置，把它们从「仅收藏页生效」补齐到歌单详情页与搜索结果页。不引入依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议；全部 `.kt` 改动通过 `scripts/selfcheck.py`。

### 功能对齐（原版设置项在更多页面生效）
- **歌单详情页 / 搜索结果页副标题**（`ui/screens/songlist/SongListDetailScreen.kt`、`ui/screens/search/SearchScreen.kt`）：此前两页分别固定显示「歌手 · 来源」与「歌手 · 时长」，用户在设置里的「显示歌曲来源 / 显示歌曲时长 / 显示专辑名」三项开关对这两页完全无效。本轮按收藏页 `FavoriteCard` 的既有 `buildList` 组装方式接入三开关——歌手恒显示，专辑名/来源/时长按需拼接，与收藏页行为一致。空片段经 `filter` 过滤，不再出现时长为空时尾部悬空的「 · 」。
- **设置页初值一致性**（`ui/screens/setting/SettingScreen.kt`）：修正 4 处 `collectAsState(initial=...)` 与落盘默认不符导致的首帧闪烁——歌词翻译 `true→false`、显示热搜 `true→false`、显示历史 `true→false`、添加位置 `bottom→top`，均与 `SettingsRepository` 默认值对齐。

### 工程
- 版本 1.4.9 → 1.5.0（versionCode 23 → 24）；README 同步。

## 第二十轮：歌词逐句定位线与拖动滑块反馈（v1.4.9）

> 对照原版 lx-music-mobile v1.9.2 补齐一项播放页功能，并打磨迷你条拖动反馈。不引入依赖、不改路由/状态管理/播放内核、不触碰 QuickJS 与音源协议。全部 `.kt` 改动通过 `scripts/selfcheck.py`，并由本地 `assembleRelease` 实编译通过（云端 Actions 复核）。

### 功能对齐（原版缺失项）
- **歌词逐句定位线**（原版 `playDetail.isShowLyricProgressSetting` + `PlayLine`，`SettingsRepository` / `SettingViewModel` / `SettingScreen` / `PlayerScreen`）：原版在播放页设置里可开启「歌词进度线」——手动滚动歌词时，视线（距顶部 40%）处浮出一条虚线刻度、该句时间戳和一个播放键，点播放键跳到该句。移植版此前无此功能。本轮新增同名设置项（默认 `false`，与原版一致），开启后在 `LyricView` 中由 `LazyListState.layoutInfo` 取视线最近的歌词行，叠加淡入的定位线（180ms，减弱动效时瞬时），点击跳转复用已有 `onSeek` 并恢复自动跟随。只读布局信息、不拦截手势、不增加列表占位项，跟随自动滚动时不显示。

### UI / 动效打磨
- **迷你条进度拖动滑块**（`ui/AppRoot.kt`）：v1.4.8 加入的拖动手势此前只有细线跟随，缺少「正在拖动」的视觉锚点。拖动时现在显示一个 10dp 主色滑块，中心对齐进度点，用 `graphicsLayer` 的 translation + 轻回弹缩放（只动 transform，不改布局）；松手即消失。减弱动效时滑块直接满尺寸出现，无回弹。

### 工程
- 版本 1.4.8 → 1.4.9（versionCode 22 → 23）；README 同步。
- 验证：`python3 scripts/selfcheck.py` 通过；`assembleRelease --offline` 退出码 0；首次编译发现 `drawBehind` lambda 内读取 `MiuixTheme.colorScheme` 的 Compose 作用域错误，已将颜色提到 Composable 作用域后复编通过（详见报告）。

## 第十九轮：迷你条进度条拖动跳转（v1.4.8）

> 本轮对照原版 lx-music-mobile v1.9.2 做一项交互功能对齐：原版 `common.allowProgressBarSeek`。不触碰 QuickJS 引擎、音源协议、播放内核、路由结构与状态管理；复用播放页已有的 `seekTo`，未新增任何依赖。所有 `.kt` 改动通过 `scripts/selfcheck.py` 静态自检，构建由 GitHub Actions 云端验证。

### 功能对齐（原版缺失项）
- **底部迷你条进度条可拖动跳转**（原版 `common.allowProgressBarSeek`，默认 `true`，`SettingsRepository` / `SettingViewModel` / `SettingScreen` / `AppRoot`）：此前迷你条底部进度线纯装饰、不可交互，用户在列表页浏览时若想跳转播放位置必须先进入播放页。本轮给进度线加水平拖动手势——拖动时进度线实时跟随手指，松手才真正 `seekTo`（拖动过程不逐帧跳转）。新增设置开关「进度条可拖动」（默认开启，与原版一致），关闭后行为完全回到改动前。命中区由 2dp 视觉线扩为 16dp 透明容器（视觉线仍贴底 2dp，位置尺寸不变），解决细线难以点中的问题。
- **无障碍与减弱动效**：进度区保留 `progressBarRangeInfo` + 「播放进度」读屏语义；拖动为即时位置反馈，非装饰动画，遵循系统「移除动画」时不引入任何补间。
- 版本 1.4.7 → 1.4.8（versionCode 21 → 22）。

## 第十八轮：歌曲来源名称（原名/别名）对齐（v1.4.7）

> 本轮对照原版 lx-music-mobile v1.9.2 做一项功能对齐：原版 `common.sourceNameType`。不触碰 QuickJS 引擎、音源协议、播放内核、路由结构与状态管理。所有 `.kt` 改动均通过 `scripts/selfcheck.py` 静态自检，并在本地以 AGP 9.4.1 + Gradle 9.7.1 + compileSdk 37 执行 `assembleRelease` 实编译（产物 APK），同时由 GitHub Actions 云端复核。

### 功能对齐（原版缺失项）
- **歌曲来源名称：原名 / 别名切换**（原版 `common.sourceNameType`，`SettingsRepository` / `SettingViewModel` / `SettingScreen` / `LxApp` / `core/model/Models.kt` / `HomeViewModel`）：原版设置里有「歌曲来源名称」开关，可在别名（小蜗音乐、小枸音乐…）与原名（酷我音乐、酷狗音乐…）间切换，移植版此前恒显示原名。新增设置项（基本设置分组，点击循环，与主题/语言同一交互语言），默认 `real`（原名）——保持移植版历史显示，老用户升级后观感不变；原版默认为 `alias`，差异见报告待确认项。
- **响应式实现（10 处调用点零改动）**：`SourceConst` 增加两套显示名映射，并用 Compose `mutableStateOf` 承载当前类型；所有 `displayName()` 调用点均在 Composable 中读取该 State，切换后全站音源名（音源管理/搜索/榜单/歌单/收藏/队列）即时重组刷新。`LxApp` 启动时收集设置同步全局 State（`catch` 兜底防 DataStore 首读损坏）；首页标签改由 `displayName()` 实时读取，不再用缓存字符串。未收录的 `user_api` 源原样返回 id，自定义源名仍走原缓存路径。
- 版本 1.4.6 → 1.4.7（versionCode 20 → 21）。

## 第十七轮：启动直达播放页与音源选中态视觉（v1.4.6，本次）

> 本轮对照原版 lx-music-mobile v1.9.2 做一项功能对齐与一项 UI 打磨，不触碰 QuickJS 引擎、音源协议、播放内核、路由结构与状态管理。所有 `.kt` 改动均通过 `scripts/selfcheck.py` 静态自检，并在本地以 AGP 9.4.1 + Gradle 9.7.1 + compileSdk 37 执行 `assembleRelease` 实编译（产物 APK），同时由 GitHub Actions 云端复核。

### 功能对齐（原版缺失项）
- **启动时打开播放详情页**（原版 `player.startupPushPlayDetailScreen`，`SettingsRepository` / `SettingViewModel` / `SettingScreen` / `AppRoot`）：原版有此开关而移植版缺失。新增设置项（默认 `false`，与原版 `defaultSetting` 一致）；开启后冷启动若检测到上次播放记录，进入根页 Home 时一次性 push 播放页。用 `startupNavDone` 守护只触发一次，且仅在仍停留 Home 时进入，不会覆盖用户已手动导航的状态。上次播放恢复是异步的，故观察 `state.map { current != null }` 待恢复完成后再判定。纯设置/导航层，不改播放逻辑。

### UI / 动效打磨
- **音源选中态整卡高亮**（`ui/screens/source/SourceScreen.kt`）：内置音源与自定义音源的「使用中」项由单一的「✓ 使用中」文字，改为整卡主色淡染（10% 主色）+ 音源名主色，与播放队列「正在播放」、搜索音源 chip 的选中态统一为同一设计语言。切换音源时由 `GlassSurface` 内置的 `animateColorAsState`（160ms）平滑淡变，遵循静帧降级。仅视觉反馈，`switchSource` 逻辑不变。
- 版本 1.4.5 → 1.4.6（versionCode 19 → 20）。

## 第十六轮：触感反馈、弹窗进出场与播放模式可达性（v1.4.5）

> 本轮只做 UI 层交互手感与可达性打磨，不触碰 QuickJS 引擎、音源协议、播放内核、路由结构与状态管理。所有 `.kt` 改动均通过 `scripts/selfcheck.py` 自检，并在本地以 AGP 9.4.1 + Gradle 9.7.1 + compileSdk 37 执行 `assembleRelease` 实机等价编译（产物 APK），非仅云端验证。

### 交互手感
- **列表卡片按压反馈**（`ui/components/Glass.kt`）：`GlassSurface` 补三层反馈 —— 系统涟漪保留、填充色自动加深一档（180ms）、整卡缩到 0.98（spring 回弹，只动 transform 不触发重新布局）。此前全站卡片「按下去毫无变化」，点按是否命中全靠猜。长按同样生效（`collectIsPressedAsState` 覆盖 press 全程）。
- **弹窗退出动画与窗口淡入**（同文件）：`GlassDialog` 点「取消」/返回键/点外部时先播 120ms 退出动画再真正 dismiss（此前是直接消失，与入场动画不对称）；同时关掉系统自带 dim，改由自身 scrim 承担遮罩，并让 Dialog 窗口 alpha 跟随 scrim 进度，消除点「播放设置」时的黑底闪一下。
- **系统「移除动画」降级**：`animationsDisabled()` 读取 `ANIMATOR_DURATION_SCALE`，为 0 时跳过手写的按压缩放与窗口淡入，保证「关掉动画 = 立刻到位」。

### 视觉层级
- **顶栏分隔线**（`GlassTopBar`）：顶栏底部加 1px 分隔线（浅色 4%、深色 8%），解决滚动时内容「贴上」标题区、缺少边界的问题。
- **播放队列当前曲目整卡高亮**（`ui/screens/playqueue/PlayQueueScreen.kt`）：当前曲目由「只把歌名染主色」改为整卡主色淡染 + 主色描边，对齐原版播放列表的「正在播放」底色，长队列中扫视定位更快。
- **首页入口层级**（`ui/screens/home/HomeScreen.kt`）：音源管理卡用主色淡染强调，区分于下方并列的两张功能卡（此前三张卡材质完全一致，看不出主次）。
- **首页加载骨架**（同文件）：榜单加载中由一行小字改为 3 个与真实卡片同高的静态骨架块，避免「空白 → 列表突然出现」的跳变；空态改用统一的 `EmptyHint`。

### 可达性 / 可用性
- **播放模式分段控件**（`ui/screens/player/PlayerScreen.kt`）：5 个长文案（「列表循环播放」「禁用歌曲切换」…）横排总宽超过屏宽，原先的固定 `Row` 没有滚动容器，窄屏或大字号下末尾两项会被裁掉、根本无法选中。改为横向可滚动 + 选中项主色胶囊底，选中态不再只靠文字颜色区分，触控高度也提到约 44dp。

### 修复
- **迷你播放条隐藏判定**（`ui/components/ScrollReporter.kt`）：此前只比较 `firstVisibleItemIndex`，长列表里「点条目前挪半屏」「下拉回弹」这类不动下标的滚动不会被识别，导致播放条该藏不藏或反复闪。改为同时观察行内偏移量，并以 8px 作为抖动阈值。

---

本项目为洛雪音乐 Compose 移植版「聆序」。以下记录基于对全部源码的系统审查所执行的优化与美化。

## 第十五轮：转场方向、列表动效与播放态可视化（v1.4.4）

> 项目定位不变：**同时具备「在线」与「本地」功能的音乐播放器**。本轮只做 UI 层动效与视觉细节的低风险打磨，不触碰 QuickJS 引擎、音源协议、播放内核、路由结构与状态管理，在线/本地双模行为均不变。全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，构建由 GitHub Actions 云端验证。

### 动效 / 交互
- **返回转场方向修正**（`ui/navigation/Navigator.kt` + `ui/AppRoot.kt`）：此前无论前进还是返回，页面都从右侧滑入、向左滑出，按返回时方向感与手势相反。导航器记录最近一次是否为 `pop`，转场据此反向：返回时上一页从左侧滑入、当前页向右滑出；tab 切换与前进仍保持原方向。
- **播放队列当前曲目律动音柱**（新增 `ui/components/PlayingIndicator.kt`）：当前曲目原先只是把 Play 图标染成主色，与普通行差异很弱。改为三条不同周期的音柱表达「正在出声」，暂停时停在半高静帧（不空转动画），并带「正在播放/已暂停」读屏语义。列表中仅当前一行使用。
- **列表增删/排序动画**：搜索结果（音乐/歌单）、收藏、播放队列、我的列表（清单与歌单内）、歌单详情、榜单详情、首页榜单的 `LazyColumn` 条目统一加 `Modifier.animateItem()`，插入/移除/上移下移时平滑让位，不再瞬移（均使用稳定 key）。
- **播放/暂停图标过渡**（`PlayerScreen.kt` / `AppRoot.kt`）：播放页主控与迷你条图标改用 `Crossfade`（180ms），避免同一位置硬切。
- **「回到当前歌词」浮层**（`PlayerScreen.kt`）：手动回看歌词时由突然出现改为淡入 + 轻微上浮（180ms），退出反向。
- **弹窗进场**（`ui/components/Glass.kt`）：`GlassDialog` 增加 scrim 淡入 + 面板 0.94→1 缩放淡入（160–200ms），不再整块「啪」地出现；仍是独立窗口，不涉及 backdrop 采样。
- **玻璃卡片选中态颜色过渡**（同文件）：`GlassSurface` 的填充色走 `animateColorAsState`（180ms），搜索页音源 chip 等选中/取消不再硬切。
- **迷你播放条**（`AppRoot.kt`）：进度线由 500ms 一次的跳格改为等速补间连起来；播放/队列按钮补按压缩放反馈（与播放页一致）。
- **我的列表多选底栏**（`MyListsScreen.kt`）：进入/退出多选时淡入并纵向展开，避免列表突然被顶短；窄屏或大字号下四个按钮横向可滚动，「移除」始终可达。

### 修复 / 可访问性
- **关闭模糊后迷你条无背景**（`AppRoot.kt`）：模糊关闭或系统低于 API 31 时，`drawBackdrop` 分支不生效，而备选分支没有任何背景，歌名/歌手直接压在滚动内容上难以阅读。补近不透明表面色 + 细描边（深色模式用 0xFF1C1C1E），可读性与玻璃态一致。
- **迷你条进度可读屏**（同文件）：进度细线补 `progressBarRangeInfo` 与「播放进度」描述，读屏用户可获知百分比，而非只有装饰线条。
- 版本 1.4.3 → 1.4.4（versionCode 17 → 18），README/ANALYSIS 同步。

## 第十四轮：对照原版 lx-music-mobile v1.9.2 的行为对齐（v1.4.3）

> 本轮以 `lyswhut/lx-music-mobile`（v1.9.2）源码为基准逐模块核对，只改「与原版不一致」之处，不触碰 QuickJS 引擎、assets 脚本与音源协议。每项均标注原版出处。项目定位不变：**同时具备「在线」与「本地」功能的音乐播放器**。

### 默认设置对齐（原版 `src/config/defaultSetting.ts`）
- `list.addMusicLocationType` 默认 **`top`**：此前本项目默认 `bottom`，导致「添加到列表/收藏」落到末尾，与原版相反。
- `player.isShowLyricTranslation` 默认 **`false`**：此前默认 `true`，新装用户会直接看到翻译歌词。
- `search.isShowHotSearch` / `search.isShowHistorySearch` 默认 **`false`**：此前默认 `true`。
- `SettingViewModel` 的 UI 初值同步，避免首帧显示与落盘值不一致。

### 播放器语义对齐
- **定时退出到点退出应用**（原版 `timeoutExit.exit()` → `exitApp`）：此前到点仅 `pause()`。现未开启「播完当前曲再退」时到点 `finishAffinity()` 退出应用；开启时仍等当前曲播完再停。
- **「禁用歌曲切换」模式播完不切歌**（原版 `getNextPlayMusicInfo` 对 `none` 返回 null）：ExoPlayer 在 `REPEAT_MODE_OFF` 下会自动进入下一项，现回退到刚播完的曲目再暂停，不再「跳到下一首后暂停」。
- **播放出错 5 秒后自动切下一首**（原版 `playerEvent.addDelayNextTimeout(5000)` 与 `player__error` 文案）：此前出错仅显示提示并卡在该曲。切歌/清空/释放会取消待执行的自动切歌。
- **播放模式文案**（原版 `lang/zh-cn.json`）：列表循环播放 / 顺序播放 / 随机播放 / 单曲循环播放 / 禁用歌曲切换（第五项原版即「禁用歌曲切换」，并非「单曲播放」）。

### 搜索与规则对齐
- **搜索历史**：上限 30 → **15**（原版 `store/search/action.ts`）；未开启「显示搜索历史」时**不再记录**（原版 `addHistoryWord` 守卫）。
- **不喜欢列表匹配忽略大小写**（原版 `utils/dislikeManage.ts` 统一 `toLocaleLowerCase`）：英文歌名大小写不同也能命中。

### 已确认但本轮未改（高风险/大工程，列入后续）
- 随机播放算法：原版为「每次随机（可重复）+ 记忆上一随机」，本项目用 ExoPlayer shuffle（体验相近、语义不同）。
- 「稍后播放 / 播放历史 / 临时列表」：原版 `tempPlayList`、`playedList`、`LIST_IDS.TEMP`，本项目暂无。
- 备份格式：原版为「列表数组 + 设置 + 不喜欢」结构，与本项目 JSON 不兼容，需专门做导入映射。
- 主题系统、桌面歌词、下载、逐字歌词：原版独有的大功能，需分批移植。
- 版本 1.4.2 → 1.4.3（versionCode 16 → 17）。

## 第十三轮：更新检查可用性修复 + 下载入口（v1.4.2）

> 项目定位不变：**同时具备「在线」与「本地」功能的音乐播放器**。本轮只改更新检查链路与设置页提示，不触碰 QuickJS 引擎、音源协议与 assets 脚本，在线/本地双模行为不受影响。全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，构建由 GitHub Actions 云端验证。

### Bug 修复 / 功能可用性
- **「检查更新」长期失效**（`UpdateRepository.kt`）：更新源此前只有 `releases/latest`，而本仓库以 Actions 产物分发、从未发布 Release，该端点长期 404，用户点「检查更新」永远得到「无法连接更新源」。现改为多源兜底：`releases/latest` → `releases` 列表 → `tags` 列表 → `commits/master`，并对数组响应取首项、从提交信息（如 `v1.4.2: …`）解析版本号；即使没有 Release 也能给出正确的「已是最新 / 有新版本」结论。
- **多源结果取最大版本**（同文件）：不再「首个成功即返回」——Releases 列表首项可能比标签旧，先命中会误报旧版本；改为遍历全部源后按 `compareVersion` 取最大。
- **发现新版本却无下载入口**（`SettingViewModel.kt` / `SettingScreen.kt`）：`downloadUrl` 此前被丢弃，对话框只有一句「好」。现把下载地址透传到 UI，命中新版本时显示「前往下载」按钮，用系统浏览器直开；优先取 Release 资产里的 `.apk` 直链，缺失时回退 Releases 页面。
- 版本 1.4.1 → 1.4.2（versionCode 15 → 16），README 同步。

## 第十二轮：数据一致性与启动健壮性 + 空态组件化（v1.4.1）

> 项目定位不变：**同时具备「在线」与「本地」功能的音乐播放器**。本轮延续低风险原则，不触碰 QuickJS 引擎、音源协议与 assets 脚本，在线聚合搜索/播放与本地歌单/收藏/队列双模行为均不受影响。全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，构建由 GitHub Actions 云端验证。

### Bug 修复 / 正确性
- **备份导入重复 id 会崩溃**（`BackupRepository.kt`）：`favorites` 早已去重，但 `playlists`/`playlistMusics` 仅做白名单过滤未去重；手工编辑或旧版本备份若含重复 id，会以 id 作 LazyColumn 稳定 key 触发 "Duplicate key" 崩溃。补 `distinctBy`（歌单按 id、歌曲按 listId+id）。
- **暂停时删除当前曲目会突然开播**（`PlayerRepository.kt`）：`removeFromQueue` 删当前项走 `playQueue`，而后者无条件 `player.play()`，导致暂停态被破坏。给 `playQueue` 增加 `autoPlay` 参数（默认 true 保持其它调用方行为），删除场景传 `player.playWhenReady` 沿用删除前播放状态。
- **快速连续切歌上次播放状态可能写反**（`PlayerRepository.kt`）：多处 `saveLastPlay()` 并发写同一文件、完成顺序不定，旧状态可能最后落盘导致冷启动恢复错曲目。新增 `lastPlayJob`，每次取消在途写只保留最新一次，`clear`/`release` 一并取消。

### 健壮性
- **启动初始化链一处失败拖垮全局**（`LxApp.kt`）：设置项变化监听（日志开关/音频焦点/倍速/音量）此前嵌在主初始化协程里，前面任一未保护的 `.first()` 读取（DataStore 偏好损坏时首读会抛异常）失败都会让后续监听不注册且表面「正常启动」。改为 4 个独立协程启动并加 `.catch` 兜底；播放模式/上次播放/自动开播等读取逐项 `runCatching` 保护。
- **HTTP 超时无上限**（`HttpClient.kt`）：`fetch` 的自定义 timeout 只有下限，脚本传超大值会让请求长期挂住占住协程与连接池；改为 `coerceIn(1L, 120_000L)` 加上限。

### 美化 / 可维护性 / 可访问性
- **新增公共空态组件 `EmptyHint`**（`ui/components/EmptyHint.kt`）：收藏页、播放队列两处「居中 + 占位图标 + 次要色文案」空态抽取为统一组件，留白收敛为 56dp，消除重复并登记进自检符号表。
- **自定义音源空态**（`SourceScreen.kt`）：零导入时自定义音源列表由一整块空白改为 `EmptyHint`（「还没有自定义音源，点上方按钮导入」），与全站其它列表页一致。
- **收藏页错误提示可关闭**（`FavoriteScreen.kt` / `FavoriteViewModel.kt`）：加入列表失败的常驻红字改为与榜单详情一致的 `GlassDialog`（可关闭），成功时清除错误，新增 `clearError()`。
- **播放队列排序热区达标**（`PlayQueueScreen.kt`）：上移/下移图标点击热区 32dp → 48dp（图标视觉尺寸不变），补齐全站 48dp 无障碍统一的最后一处遗漏。
- **多选态无障碍语义**（`MyListsScreen.kt`）：多选模式下歌曲行图标 `contentDescription` 由 null 改为随选中状态切换「已选中/未选中」，读屏用户可感知。
- 版本 1.4.0 → 1.4.1（versionCode 14 → 15），README/ANALYSIS 同步。

## 第十一轮：正确性与性能综合复审 + 空态/热区美化（v1.4.0）

> 项目定位不变：**同时具备「在线」与「本地」功能的音乐播放器**。本轮在第十轮基础上做覆盖正确性、性能与可访问性的综合复审，坚持低风险原则，不触碰 QuickJS 引擎、音源协议与 assets 脚本，在线/本地双模行为均不受影响。

### Bug 修复 / 正确性
- **搜索空态被历史遮蔽**（`SearchScreen.kt`）：搜索后输入框保留关键词，而历史分支只判结果为空，导致任何无结果搜索都误显「搜索历史」并遮蔽「没有找到相关音乐」空态；补上输入框为空判断。
- **歌单广场错误重复渲染**（`SongListScreen.kt`）：加载失败且列表空时同一句错误文案出现两遍（顶部红字 + 空态 RetryHint），删除顶部红字，统一由 RetryHint 展示。
- **`fetchSync` 支持 PUT/PATCH**（`HttpClient.kt`）：原仅 post 带 body 才构造 RequestBody，音源脚本用 PUT/PATCH 取链/签名会因 body 为 null 抛异常失败；补齐空 body 处理，并与异步 `fetch()` 方法集合复用 `BODY_METHODS` 常量。
- **版本号比较兼容大写 V**（`UpdateRepository.kt`）：`compareVersion` 原只去小写 `v`，`V1.4.0` 会被解析成 0.0.0 误判为旧版；补去 `V`。
- **定时分钟数溢出防护**（`PlayerRepository.kt`）：`minutes * 60` 的 Int 溢出会令定时立即到期、播放被瞬间暂停；改 Long 运算后钳制到 Int 上限。

### 性能
- **在线歌单翻页去重**（`MyListsRepository.kt`）：`pullOnlineMusics` 由 O(N²) 线性判重改为 HashSet O(1) 查重，并去掉批内重复 id。
- **歌单同步/保存查重**（同文件）：`overwriteOnlineMusics`、`saveMusicsLocked` 内按 id 查旧记录由线性扫描改为 `associateBy` 哈希查找。
- **备份恢复写盘合并**（`BackupRepository.kt`）：歌单表恢复由逐条 delete+upsert（O(N) 次全文件写盘）改为一次 `replacePlaylists` 覆盖。

### 健壮性 / 工程
- **「不喜欢」规则落盘一致性**（`DislikeRepository.kt`）：写盘失败不再被静默吞掉造成「界面已保存、重启丢失」，改为落盘成功后才更新内存；临时名加 UUID 防并发覆盖。
- **死代码清理**（`MusicRepository.kt`）：删除未使用的 `sourceMutex`。
- 版本 1.3.9 → 1.4.0（versionCode 13 → 14），README/ANALYSIS 同步；全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，CI 构建验证。

### 美化 / 可访问性
- **空态视觉统一**：播放队列、我的列表清单空态由左对齐裸文字改为居中 + 占位图标 + 次要色文案。
- **首页榜单三态提示**（`HomeScreen.kt`）：加载中显示「正在加载榜单…」，不再空白。
- **搜索错误重试**（`SearchScreen.kt`）：两处重试入口改用公共 `RetryHint`（热区约 44dp + 按压反馈）。
- **热区达标**：设置页「不喜欢」删除、首页热搜榜每行扩至约 48dp。
- **长按删除可发现性**（`SourceScreen.kt`）：自定义音源补「长按音源可删除」提示。

## 第十轮：全站可访问性与空态美化 + 公共组件抽取（v1.3.9）

> 项目定位：**同时具备「在线」与「本地」功能的音乐播放器**。本轮为一次全源码复审后的系统性美化与可访问性打磨，改动全部落在 UI 层的视觉/触控细节与重复的抽取，不涉及播放内核、音源协议与 QuickJS 引擎，在线/本地双模行为均不受影响。

### 美化 / UI 一致性
- **返回键统一公共组件**（新增 `ui/components/BackIconButton.kt`）：此前 6 个二级页（音源/榜单详情/歌单广场/歌单详情/我的列表/播放队列）各自用 `Icon(28dp)` 直接挂 clickable，热区仅 28dp。统一为 `BackIconButton`——图标视觉仍 28dp，点击热区撑到 48dp（Material 无障碍最小目标），语义统一为「返回」，消除 6 处重复代码。
- **空态视觉语言统一**：收藏页「还没有收藏的歌曲」、我的列表列表内空态、榜单详情列表内空态，此前是左对齐一行裸文字，现统一为居中 + 40dp 占位图标 + 次要色文案，与歌单详情/搜索页既有空态一致。
- **榜单详情搜索空态**（`BoardDetailScreen.kt`）：此前榜单非空但搜索关键词无匹配时，`shownMusic` 为空而 `musicList` 非空，不触发空态导致列表一片空白；现新增专属「没有匹配的歌曲」空态 item，并补上与歌单详情一致的「正在加载榜单…」加载提示。

### 可访问性
- **删除/移除图标热区**：收藏页、我的列表（列表内 + 列表清单）、播放队列的删除图标热区由 24dp → 48dp，视觉图标尺寸保持 24dp 不变（外层 Box 承载点击、内层 Icon 居中）。
- **搜索结果收藏按钮**（`SearchScreen.kt`）：收藏/取消收藏图标热区 24dp → 48dp。
- **播放页收藏按钮语义**（`PlayerScreen.kt`）：`contentDescription` 由固定「收藏」改为随状态切换「收藏/取消收藏」，与搜索页一致，读屏用户可感知当前状态。
- **播放页错误恢复**（`PlayerScreen.kt`）：播放失败时的「下一首」文字热区由约 20dp 扩到带圆角裁剪的 44dp 命中区，这是错误态唯一恢复出口，提升可点中率。
- **播放队列「清空」**（`PlayQueueScreen.kt`）：破坏性操作文字热区由约 28dp 扩到 48dp 方形命中区。
- **加载失败重试提示**（新增 `ui/components/RetryHint.kt`）：此前首页/歌单广场/榜单详情/歌单详情四处各写一遍 error 文字 + clickable + padding，热区偏小；统一为 `RetryHint`——error 色 + 圆角裁剪 + 约 44dp 热区。

### 可维护性 / 性能
- **翻页去重统一**（新增 `core/model/ListExt.kt`）：三处列表页此前重复写 `list + result.filterNot { it.id in list.map { x -> x.id } }`，谓词里每次比较都重建 id 集合（O(N·M)）。抽为 `appendDistinctById` 扩展——id 集合只构建一次（O(N+M)），并用 `seen.add` 顺带去掉新批次内部重复 id，避免重复 key 让 LazyColumn 崩溃。
- **清理重复 KDoc**（`core/player/PlayerRepository.kt`）：`LyricLine` 上两行重复注释合并为一行。
- **自检覆盖**（`scripts/selfcheck.py`）：`PROJECT_SYMBOLS` 登记 `BackIconButton` / `RetryHint`，漏 import 也可本地拦截。

### 工程
- 版本 1.3.8 → 1.3.9（versionCode 12 → 13），README/ANALYSIS 同步；全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，CI 构建验证。

## 第九轮：歌词手动回看 + 长音频时长 + 翻页竞态（v1.3.8）

> 项目定位：**同时具备「在线」与「本地」功能的音乐播放器**。本轮改动作用于在线/本地共用的播放页与搜索页，不影响本地数据。

### UI / UX
- **歌词手动回看不被打断**（`ui/screens/player/PlayerScreen.kt`）：此前播放页歌词每切一句就自动滚回当前行，用户上滑回看时被强行拽回，无法阅读。新增跟随开关——手指按下歌词区即暂停自动跟随（用 `pointerInput` 只观察按下、不消费手势，滚动/点击不受影响），浮出「回到当前歌词」按钮一键恢复；点歌词跳转或切歌也自动恢复，恢复时当前行滑回居中。

### 正确性
- **长音频时长显示**（`ui/screens/player/PlayerViewModel.kt`）：`formatTime` 由固定 `MM:SS` 改为超过 1 小时用 `H:MM:SS`，并钳制负毫秒，避免 `75:30` 这类难读值与负值乱码。

### 并发健壮性
- **搜索翻页重复请求**（`ui/screens/search/SearchViewModel.kt`）：`search()`/`loadMore()` 把 `loading=true` 从 launch 内异步执行改为 launch 前同步置位，封住快速连点/换源时的重复翻页竞态窗口；`requestSeq` 版本锁继续丢弃迟到结果。

### 工程
- 版本 1.3.7 → 1.3.8（versionCode 11 → 12），README/ANALYSIS 同步；全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，CI 构建验证。

## 第八轮：定时恢复 + 抗漂移 + 触控热区美化（v1.3.7）

> 项目定位：**同时具备「在线」与「本地」功能的音乐播放器**。以下改动覆盖播放内核与界面，在线/本地双模共用，不影响本地数据。

### 正确性
- **定时停止冷启动恢复**（`LxApp.kt`）：读取持久化的 `timeoutExitMinutes`，重启后自动恢复定时倒计时。语义为「按设定分钟数重新计时」（不跨重启续算绝对时间），避免隔天打开时定时器行为异常。
- **倒计时抗后台漂移**（`core/player/PlayerRepository.kt`）：由「每次 delay 减 1」改为按绝对到期时间 `deadline - now` 重算剩余秒数，App 退到后台被冻结后不再因协程延迟拉长而定时变慢。

### 美化 / 可访问性
- **迷你播放条热区**（`ui/AppRoot.kt`）：播放/队列按钮点击热区 36/28dp → 48dp，外层 Box 承载点击、内层 Icon 保持原尺寸。
- **播放页控制热区**（`ui/screens/player/PlayerScreen.kt`）：`PlayerIconButton` 热区统一 ≥48dp（主播放键 64dp 不变）；次控制间距 28→8dp 保持视觉密度；播放模式标签命中区加大并加圆角裁剪。

### 工程
- 版本 1.3.6 → 1.3.7（versionCode 10 → 11），README/ANALYSIS 同步；全部 `.kt` 改动通过 `scripts/selfcheck.py` 自检，CI 构建验证。

## 第一轮：系统能力对齐 + 全面优化（c918d77）

### 系统能力（对齐原版反编译报告）
- 新增忽略电池优化：申请权限 + 设置页入口，保障后台持续播放
- 新增应用内检查更新：UpdateRepository（version.json / GitHub Releases 双格式解析 + 版本比较）
- 新增设备信息展示：设备名 / 型号 / ABI / 系统版本 / 语言

### 核心层修复
- **播放器**：错误提示不再被状态回调瞬间抹掉；进度轮询仅在播放时进行，避免后台每 500ms 触发全量重组；切歌先清旧封面避免残留；`release()` 补全 job 清理；删除冗余的 shuffle 赋值
- **脚本引擎**：`awaitInit` 失败快速抛错，避免二次超时白等；`destroyScript` 唤醒等待方；用 LAZY 启动消除请求入表竞态；`destroy` 改用 `scope.cancel()` 彻底关闭；安全处理 native call 参数
- **内置 SDK 桥**：`destroy` 取消全部定时器并关闭线程池，避免资源泄漏
- **设置仓库**：用 `runCatching` 修复 `blurRadius` 类型不兼容导致的升级崩溃
- **备份仓库**：拒绝空 / 损坏备份导入，避免误清空用户收藏与歌单

### UI 修复与美化
- 播放页改为全屏沉浸，不再叠加迷你条与底栏
- 播放队列 key 去除 index，避免排序 / 删除后整表重组；上下移箭头图标化
- 搜索页音源按钮加选中态、补搜索空态、结果列表加 weight
- 多个列表页 LazyColumn 加 weight，防止操作栏被挤出
- 封面加载中加音符占位；顶栏深色板色统一

## 第二轮：剩余问题清理（本次）

### UI 体验
- **首页**：修复「有热搜时排行榜被完全屏蔽」——热搜与榜单现在并存，按权重分配空间
- **设置页**：补齐 GlassTopBar，与其它二级页顶栏样式统一
- **弹窗**：GlassDialog 支持纵向滚动，避免选项过多时小屏内容被截断
- **播放页**：暂停时呼吸动画改用有限动画，不再空转重复

### 核心层
- **歌单聚合搜索**：由串行改为并发（与音乐搜索一致），最坏耗时从 5× 单源超时降为单源超时
- **HTTP fetch**：由每次请求新建裸线程改为固定线程池（4 线程），避免高频搜索线程泛滥
- **native call 参数**：改为安全取值，脚本传参异常不再打断 JS 线程

### 数据层
- **损坏文件隔离**：音源列表 / 歌单 JSON 解析失败时，把损坏文件改名备份（`.corrupt.<时间戳>`），避免下次写入把空数据覆盖回原文件造成用户数据无声丢失
- **并发可见性**：给两个加载标志加 `@Volatile`，消除多 IO 线程间的可见性竞态

## 第三轮：全量源码复审 + 数据健壮性 + 性能 + UI 打磨（本次）

本轮对全部源码逐模块复审，除美化外修复了多个此前遗漏的真实缺陷。

### 数据安全（核心 bug 修复）
- **备份导入（严重·数据安全）**：`BackupData.version` 有默认值且旧序列化器未开 `encodeDefaults`，导致「空文件检测」用的 `version<=0` 永远不成立——空 JSON `{}` 会被当作合法备份导入并清空全部收藏与歌单。改为 decode 前先做 JSON 结构校验（必须是对象且含数据键），并开启 `encodeDefaults` 让 `version` 真正落盘；单歌单分享文件同步处理。
- **损坏文件隔离**：`getPlaylistMusics` / `loadFavorites` / `loadSearchHistory` / `loadLastPlay` 原先解析失败静默当空、下次写入覆盖；统一复用 `readJsonOrNull`（解析失败改名 `.corrupt.<时间戳>` 隔离），损坏文件不再被无声覆盖。

### 引擎与网络
- **Promise 等待**：`BuiltinSdkBridge.awaitPromise` 加 `AtomicBoolean` 一次性守卫 + `invokeOnCancellation` 清理，杜绝超时/取消后 JS 回调重复 resume 与 continuation 泄漏；整段包 `runCatching`，SDK 线程异常不再外泄。
- **定时器桥**：`QuickJSEngine` 的 `set_timeout` 参数改为安全取值（`getOrNull` + 类型判断 + 非负钳制）并包 `runCatching`，异常脚本传参不再打断 JS 线程。
- **音质列表**：`MusicRepository` / `ScriptEngineManager` 解析 `qualitys` 时用安全类型转换，遇到非字符串元素不再抛异常中断协程。
- **磁盘缓存**：移除 `Cache.delete()`（会关闭底层 DiskLruCache 导致缓存永久失效），清缓存改为仅 `evictAll()`。

### 播放稳定性
- **队列去重**：`addToQueue` 按歌曲 id 去重，避免「加入播放队列」把已在队列的歌重复加入、造成 LazyColumn 重复 key 崩溃。

### 性能
- **歌词重组隔离**：`LyricView` 改为只接收 `lyricLines / currentIndex / currentId` 等必要参数，而非整个 `PlayState`；播放进度每 500ms 变化不再触发歌词列表全量重组。

### 设置与 UI 美化
- **倍速/音量落盘**：节流写盘补上「离开设置页提交最终值」（pending + DisposableEffect），修复原先 `commit*` 无调用方、最后调整丢失的问题；播放器内设置弹窗滑块统一为 Miuix 风格。
- **分区标题**：设置页分组标题放大一档 + primary 色 + 间距，层次更清晰。
- **图标热区**：播放队列上移/下移图标点击热区从 20dp 扩到 32dp。
- **搜索历史**：改为 `weight + verticalScroll`，最多 30 条历史在小屏上也能完整查看；删除重复间距。
- **代码整洁**：修正 AppRoot 迷你播放条、首页榜单、搜索/音源/榜单/歌单等页面多处编辑残留的缩进错乱；清理收藏页重复 import。

## 第四轮：全量复审（数据安全补漏 + 播放竞态 + 网络与引擎健壮性 + 交互打磨）（本次）

本轮再次对全部源码逐模块复审，修复了前几轮遗漏的若干真实缺陷，并做了多处体验美化。

### 数据安全补漏
- **不喜欢列表损坏隔离**：`DislikeRepository.load` 原先解析失败静默当空，下一次写入会把「空规则 + 新规则」覆盖回损坏文件，用户全部「不喜欢」规则无声丢失。改为解析失败时把文件改名 `.corrupt.<时间戳>` 隔离（与 AppDatabase 同类机制对齐）。
- **列表 id 碰撞**：`MyListsRepository` 三处创建列表的 id 只用毫秒时间戳，同毫秒连续创建/收藏会撞 id 导致列表互相覆盖丢失。改为时间戳 + 随机后缀（与 `ApiSourceRepository` 一致）。
- **在线列表同步条数**：`overwriteOnlineMusics` 返回过滤前的条数，导致进度/提示虚高；改为返回实际写入（过滤后）的条数。

### 播放稳定性
- **切歌保存正确曲目**：`next()/prev()` 原先在 `seekTo` 后立即 `saveLastPlay()`，此刻 `state.current` 仍是切歌前的旧歌，导致冷启动恢复定位到错误的歌。改为在 `onMediaItemTransition`（state 已更新）中统一保存。
- **切歌后旧解析协程误播**：按需解析 URL 的协程仅在 state 更新时校验了歌曲 id，但随后的 `replaceMediaItem/play` 在校验之外，快速切歌时会把旧歌 URI 塞进新歌位置造成误播。把播放器操作一并纳入 id 校验。
- **playQueue 去重与竞态**：在线榜单/歌单可能含重复歌曲 id，直接入队会让以 id 为 key 的队列列表抛 "Duplicate key" 崩溃；入队前按 id 去重并重算下标。同时用 Job 取消上一次未完成的解析，避免快速连点时旧请求后到覆盖用户最新选择。
- **歌词负时间戳**：LRC 的 `offset` 为正且歌词靠前时，`ms-offset` 可能为负，导致第 0 秒就高亮首行；钳制到 0。

### 引擎与网络健壮性
- **HTTP 连接复用**：`HttpClient.fetch` 原先每次请求都 `newBuilder().build()` 新建 client（独立连接池/线程池），高频搜索与封面加载时资源堆积。改为按超时值缓存复用 client。
- **fetch 回调竞态**：`BuiltinSdkBridge.destroy()` 关闭线程池后，仍在途的 fetch 回调直接向已关闭的 executor 提交会抛 `RejectedExecutionException`。新增安全投递守卫，销毁期间的迟到回调安全沉默。

### UI 交互与美化
- **设置滑块回弹**：倍速/音量/模糊强度滑块原先被 `LaunchedEffect` 用节流回写的持久化值回灌，拖动时滑块被拽回旧值产生抖动。改为只用本地值驱动，最终值在离开页面时提交（与播放器内设置弹窗一致）。
- **迷你播放条状态**：`miniBarVisible` 由 `LaunchedEffect` 写回 state 改为 `derivedStateOf` 派生，消除切页瞬间闪旧值与多余重组；tab 切换改用 `Navigator.setRoot()` 一次性重置，避免两次快照变更造成的动画抖动。
- **歌单详情空态**：加载中显示进度提示、无数据时显示空态文案、空列表禁用「播放全部」按钮，用户不再面对空白页或无反馈的点击。
- **搜索页**：移除与列表内重试项重复的顶部错误红字；歌单结果滚动也上报给迷你播放条自动隐藏。
- **收藏页**：删除按钮的 `interactionSource` 改为 `remember` 创建，避免每次重组新建对象丢失按压状态。

## 第五轮：全量复审（数据安全补漏 + 资源治理 + 图标语义 + 交互细节）（2026-11）

本轮再次对全部源码逐模块复审，在已有四轮优化基础上，修复了 3 处静态可确认的遗留缺陷，并做了 UI 图标与交互细节打磨。

### 数据安全
- **新建歌单 id 冲突**：`MyListsRepository.create()` 此前只用毫秒时间戳作 id，与同文件的 `collectSongList` / `collectBoard` 不一致；同毫秒连续新建两个歌单会撞 id、后者覆盖前者导致歌单静默丢失。id 改为「时间戳 + 随机后缀」，三处生成策略统一。
- **不喜欢列表竞态**：`DislikeRepository` 此前无 `loaded` 守卫也无锁，冷启动异步 `load()` 未完成就添加规则会用「空列表 + 新规则」覆盖磁盘已有规则，并发 `add` 也会丢更新。参照 `FavoritesRepository` 引入 `Mutex` + `loaded` 守卫，`load/add/remove` 全部纳入临界区，读取逻辑抽为 `loadLocked()` 复用。

### 资源治理
- **HTTP client 无界增长**：`HttpClient.clientForTimeout()` 以脚本传入的任意 timeout 为 key 缓存 client，每个 client 带独立连接池/线程池；第三方音源用递增 timeout 取链/取词时会无界创建。增加容量上限（8 档），已缓存档位继续复用，新档位达上限后退回默认 client，杜绝资源累积。

### UI 美化与交互
- **首页入口图标语义化**：此前「音源管理 / 我的列表 / 歌单广场」三个入口都用 `Layers` 图标，语义混乱。改为音源管理=`File`、我的列表=`Layers`、歌单广场=`Music`，三个入口一眼可辨（均为项目已依赖图标，无新增依赖）。
- **搜索历史「清空」热区**：仅靠文字高度约 20dp，低于 48dp 可访问性下限；上下各补 10dp padding，手指更易点中。

## 第七轮：全量复审（歌词时序 + 播放竞态 + 重组性能 + 深色模式美化）（v1.3.6，本次）

本轮对全部源码逐模块复审（core 层与 UI 层并行审查），修复 2 处正确性/时序问题、2 处性能热点、2 处并发健壮性问题，并完成多项 UI 美化与工程改进。完整分析见 [ANALYSIS.md](ANALYSIS.md)。

### 正确性 / 时序
- **歌词翻译/罗马音静默不显示**（`LrcParser`）：翻译与罗马音各自解析自身文本的 `[offset:]`，而多数音源只在主歌词带 offset。两者时间轴整体错位，合并时 `translations[line.timeMs]` 全部落空。改为 `parseSingle(lrc, offsetOverride)`，翻译/罗马音继承主歌词 offset，时间轴对齐后翻译/罗马音正常显示。
- **清空队列后被旧请求复活**（`PlayerRepository`）：播放 URL 解析是挂起操作，`clear()`/`release()` 后旧协程仍会回填队列并 `replaceMediaItem`/`play`，甚至操作已释放的播放器。新增 `playGeneration` 代号，playQueue/clear/release 递增并取消在途 job；回填前校验代号，过期结果直接丢弃；clear/release 同步清理 `resolvingIndexes`。

### 性能
- **设置页整页重组**（`SettingScreen`）：原订阅整个 `PlayState`，播放进度每 500ms 更新就让本页几十个 Preference/Slider 全量重组。改为只订阅 `state.map { it.timeoutExitRemaining }`。
- **歌单同步 O(N²) 写盘**（`AppDatabase` / `MyListsRepository`）：`persist` 原逐条 `upsertPlaylist`（每次全量重写 playlist.json），`overwriteOnlineMusics` 又调两次。新增 `replacePlaylists` 一次落盘并合并字段更新，写盘从约 2N 次降为 1 次。

### 稳定性 / 并发
- **原子写临时文件名冲突**（`AppDatabase`）：并发写同一文件的 `.tmp` 会互相覆盖、产生残缺 JSON（进而被判损坏隔离）。临时名加 UUID，最后写入者胜出，保证落盘完整。
- **HTTP client 容量竞态**（`HttpClient`）：自定义超时 client 的 `size>=8` 检查与 `getOrPut` 非原子，并发下可瞬时超上限。纳入 `synchronized` 块。

### UI 美化
- **卡片按压反馈**（`Glass.kt`）：`GlassSurface` 点击从 `indication=null` 改为 `LocalIndication.current`，全 App 卡片获得涟漪反馈，外层 clip 保证不溢出圆角。
- **深色模式启动过渡**（`values-night/themes.xml` + `themes.xml` + `AppRoot`）：新增夜间主题，暗色启动窗口避免白屏闪烁；状态栏图标极性按运行时主题同步，深色主题下图标不再不可读。
- **歌单搜索空态**（`SearchScreen`）：歌单模式无结果不再误显「没有找到相关音乐」，改为专属空态。
- **播放页错误恢复**（`PlayerScreen`）：错误提示由单行截断改为两行，并附「下一首」出口。
- **无效按钮替换**（`PlayerScreen`）：「加入播放队列」对正在播放的歌是空操作，改为「复制歌曲信息」。
- **设置页层级**（`SettingScreen`）：「字体大小」改用分区标题样式，系统能力项补「系统」分区标题。

### 工程
- **CI 静态自检**（`.github/workflows/build.yml`）：构建前先跑 `python3 scripts/selfcheck.py`，提前拦截云端才会暴露的低级错误。

### 版本
- `versionCode` 9 → 10，`versionName` 1.3.5 → 1.3.6。

## 第六轮：全量复审（搜索竞态 + 歌词性能 + 热搜美化）（v1.3.5）

本轮再次对全部源码逐模块复审，修复 1 处并发正确性问题、1 处性能热点，并做了 1 处 UI 美化。完整分析见 [ANALYSIS.md](ANALYSIS.md)。

### 正确性
- **搜索结果竞态**：`SearchViewModel.search()` / `loadMore()` 此前对并发请求无守卫，快速切换关键词或音源时，旧请求可能后到并覆盖当前列表（表现为「搜了 B 却显示 A 的结果」）。引入 `requestSeq` 版本锁，仅最新批次可写回结果、错误与 `loading`，翻页也受同一守卫保护。

### 性能
- **歌词高亮定位**：`PlayState.currentLyricIndex` 由逐行线性扫描改为升序二分查找；进度每 500ms 更新、歌词可达数百行时，定位成本从 O(n) 降为 O(log n)。

### UI 美化
- **热搜榜视觉层级**：首页热搜前三名序号与歌名改用主色强调、字号放大一档，其余名次弱化为次要色，榜单重点更清晰（此前所有名次同色，无视觉重点）。

### 版本
- `versionCode` 8 → 9，`versionName` 1.3.4 → 1.3.5。

## 质量保证

- 所有改动均通过 `scripts/selfcheck.py` 静态自检
- 每次推送均由 GitHub Actions 云端构建验证（本地无 Java 环境，不本地编译）
- 构建产物：APK artifact（约 15 MB）
