# ModernUI-GTNH - Player Changelog

This file is written for players. It is used by the in-game changelog, GitHub
Release notes and the CurseForge file page. The detailed developer history is
kept in `CHANGELOG.md`.

## [2.1.2] - 2027-01-01

### English

#### Fixed

- The enchanting table's galactic runes are no longer replaced by ModernUI's normal font.
- Opening Options > Controls no longer crashes on mouse release when Angelica is installed; ModernUI's zoom key binding is now created only after the Angelica check.

### 中文

#### 修复

- 附魔台的银河字母符文不再被 ModernUI 普通字体替换。
- 安装 Angelica 时，打开 选项 > 控制 后松开鼠标不再崩溃；ModernUI 的缩放按键只在确认没有 Angelica 后才创建。

## [2.1.1] - 2026-12-19

### English

#### Improved

- Zoom now uses Angelica's zoom behavior: bind a key in Controls, hold it to zoom, scroll to change magnification from 1x to 64x, and release the key or open a GUI to reset. ModernUI's zoom is disabled automatically when Angelica is installed.

### 中文

#### 改进

- 缩放改用 Angelica 同款逻辑：在“控制”中绑定按键后按住缩放，滚轮可调 1x-64x 倍率，松开按键或打开界面自动重置。检测到 Angelica 时自动停用 ModernUI 缩放。

## [2.1.0] - 2026-12-05

### English

#### Improved

- Fast mouse-wheel scrolling now actually speeds up; a single slow notch still moves one step.
- MiniMOTD gradients on 1.7.10 no longer have oversized gaps between characters.
- Dark blue, blue, dark green and green text are easier to tell apart.
- Italic text, including Chinese italic, is pre-warmed during loading so it no longer appears one glyph at a time.
- The settings screen now follows ModernUI's shell: a full-height navigation rail flush to the screen edge, a top tab bar that spans the content area, and 3dp outlined cards. The home page has no top bar or main scrollbar; only the changelog card scrolls, and the copyright stays pinned to the bottom. Hover descriptions use ModernUI's light inverse-surface tooltip.
- Server MOTDs keep MiniMOTD's native gradient when the client version cannot be detected, and the server list now carries complete mod information.

#### Fixed

- The first MOTD shown for each server no longer causes a long rendering pause.
- The loading-screen font warm-up no longer freezes the game for several seconds or leaves UI text blank. Common glyphs are prepared before the menu opens, and expensive italic faces load in the background.
- English text shadows no longer sit on top of the glyphs; the default shadow offset is back to one GUI pixel.
- Chinese italic text now reuses the warmed upright glyphs with a shear instead of generating each italic glyph separately.
- Modern clients (1.16+) receive the MiniMOTD RGB gradient again. The server no longer lets the status response exceed the packet size limit and silently fall back to the old 16-colour MOTD.

### 中文

#### 改进

- 快速滚动鼠标滚轮时现在会真正加速；缓慢滚动一格仍然只移动一步。
- 修复 1.7.10 下 MiniMOTD 渐变文字字符间距过大的问题。
- 深蓝色、蓝色、深绿色、绿色现在更容易区分。
- 斜体文字（包括中文斜体）会在加载阶段预先准备，不再一个字一个字慢慢出现。
- 设置界面现在采用 ModernUI 的页面结构：导航栏贴左并铺满整个高度，顶部标签栏铺满右侧内容区，卡片使用 3dp 描边。主页不显示顶栏和主滚动条，只有更新内容卡片可滚动，版权信息固定在底部；鼠标悬停描述改为 ModernUI 的浅色反色提示框。
- 无法识别客户端版本时，服务端不再覆盖 MiniMOTD 原生渐变；服务器列表的模组信息也补全了。

#### 修复

- 每个服务器第一次显示 MOTD 时不再长时间卡顿。
- 加载界面的字体预热不再导致游戏卡死数秒或让界面文字空白；常用字形会在菜单打开前准备好，昂贵的斜体字面改为后台加载。
- 英文文字的阴影不再和字形重合；默认阴影偏移恢复为 1 个 GUI 像素。
- 中文斜体现在复用已预热的正体字形并做倾斜，不再为每个汉字单独生成斜体字形。
- 现代客户端（1.16+）重新可以显示 MiniMOTD 的 RGB 渐变；服务端不再让状态响应超过数据包大小限制而退回旧的 16 色 MOTD。

## [2.0.2] - 2026-11-28

### English

#### Highlights

- The settings screen has been cleaned up and returned to a simpler layout, so the most-used options are easier to find.
- The home page now has a colorful gradient title, clickable project links and a changelog you can scroll.
- Sliders have a cleaner ModernUI-style look, and you can type an exact value in the box on the right.
- The settings screen now scales with your screen resolution. The 2420x1668 layout keeps its original size.
- Fewer bundled font files means a smaller download. Bold text is generated automatically.

#### Fixed

- The changelog now shows only the language selected in Minecraft and wraps correctly inside its card.
- Text on the home page no longer runs past the card edges.
- The copyright line stays at the bottom of the home page.
- Smooth scrolling now keeps its momentum, so faster wheel movement scrolls farther.
- Forge startup warning screens are no longer hidden by the loading screen.
- The key-binding list keeps working with the mouse wheel after you search.
- Server MOTD/TPS options were removed from the client settings. MiniMOTD's own config is now the only MOTD source.

### 中文

#### 重点

- 设置界面重新整理，回到更简单的三栏布局，常用选项更容易找到。
- 主页加入了彩色渐变标题、可点击的项目链接，以及可以滚动的更新日志。
- 滑条换成了更清爽的 ModernUI 风格，右侧可以直接输入精确数值。
- 设置界面会跟随屏幕分辨率缩放；在 2420x1668 下保持原来的大小。
- 内置字体文件减少，模组体积更小；粗体文字会自动生成。

#### 修复

- 更新日志现在只显示 Minecraft 当前选择的语言，并且会在卡片内正确换行。
- 主页文字不再超出卡片边缘。
- 版权信息固定显示在主页底部。
- 平滑滚动保留了惯性，滚轮滚得越快，滚动距离越远。
- Forge 启动时的警告/询问界面不再被加载画面遮住。
- 按键列表在搜索过滤后仍然可以用滚轮滚动。
- 客户端设置中不再显示服务端 MOTD/TPS 选项，MOTD 统一由 MiniMOTD 自己的配置管理。
