# 游戏图片资源需求文档

本文档详细描述了现代化宝可梦风格游戏界面所需的所有图片资源。请按照以下规格准备图片资源。

## 📁 资源文件夹结构

```
src/main/resources/images/
├── characters/          # 角色相关图片
├── rooms/              # 房间背景图片
├── ui/                 # UI界面元素
├── items/              # 物品图标
├── effects/            # 特效图片
└── sounds/             # 音效文件（可选）
```

## 🎮 角色图片 (characters/)

### 玩家角色
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `player_avatar.png` | 80x80px | PNG | 玩家头像（带透明背景） |
| `player_idle.png` | 80x80px | PNG | 角色静止状态精灵 |
| `player_down.png` | 80x80px | PNG | 角色向下走动画 |
| `player_up.png` | 80x80px | PNG | 角色向上走动画 |
| `player_left.png` | 80x80px | PNG | 角色向左走动画 |
| `player_right.png` | 80x80px | PNG | 角色向右走动画 |

### 建议风格
- 像素艺术或卡通风格
- 明亮温暖的色调
- 清晰的轮廓线
- 透明背景
- 可爱友好的外观

## 🏠 房间背景 (rooms/)

### 基础房间
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `default.png` | 800x600px | PNG/JPG | 默认房间背景 |
| `office.png` | 800x600px | PNG/JPG | 办公室场景 |
| `laboratory.png` | 800x600px | PNG/JPG | 实验室场景 |
| `theater.png` | 800x600px | PNG/JPG | 剧院/演出厅 |
| `tavern.png` | 800x600px | PNG/JPG | 酒馆/休息区 |
| `grassland.png` | 800x600px | PNG/JPG | 草原/户外场景 |

### 扩展房间
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `forest.png` | 800x600px | PNG/JPG | 森林场景 |
| `cave.png` | 800x600px | PNG/JPG | 洞穴场景 |
| `castle.png` | 800x600px | PNG/JPG | 城堡内部 |
| `beach.png` | 800x600px | PNG/JPG | 海滩场景 |
| `mountain.png` | 800x600px | PNG/JPG | 山脉场景 |
| `dungeon.png` | 800x600px | PNG/JPG | 地牢场景 |
| `library.png` | 800x600px | PNG/JPG | 图书馆 |
| `garden.png` | 800x600px | PNG/JPG | 花园场景 |

### 背景设计要求
- 分辨率：至少800x600px，建议1920x1080px
- 格式：PNG（支持透明）或高质量JPG
- 风格：宝可梦风格的卡通背景
- 色彩：鲜艳但不刺眼，温馨友好
- 细节：丰富的环境细节，但不影响角色显示
- 透视：适合俯视角度的2.5D效果

## 🎨 UI界面元素 (ui/)

### 图标系列
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `heart.png` | 32x32px | PNG | 生命值图标 |
| `star.png` | 32x32px | PNG | 经验值图标 |
| `coin.png` | 32x32px | PNG | 金币图标 |
| `bag.png` | 32x32px | PNG | 背包图标 |
| `sword.png` | 32x32px | PNG | 攻击力图标 |
| `shield.png` | 32x32px | PNG | 防御力图标 |
| `potion.png` | 32x32px | PNG | 药水图标 |
| `menu.png` | 32x32px | PNG | 菜单图标 |

### 按钮元素
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `button_normal.png` | 120x40px | PNG | 普通按钮背景 |
| `button_hover.png` | 120x40px | PNG | 按钮悬停效果 |
| `button_pressed.png` | 120x40px | PNG | 按钮按下效果 |
| `direction_arrow.png` | 60x60px | PNG | 方向箭头按钮 |

### 界面装饰
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `panel_bg.png` | 可拉伸 | PNG | 面板背景纹理 |
| `frame_border.png` | 可拉伸 | PNG | 边框装饰 |
| `health_bar_bg.png` | 200x20px | PNG | 血条背景 |
| `health_bar_fill.png` | 200x20px | PNG | 血条填充 |
| `exp_bar_bg.png` | 200x15px | PNG | 经验条背景 |
| `exp_bar_fill.png` | 200x15px | PNG | 经验条填充 |

## 📦 物品图标 (items/)

### 基础物品
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `key.png` | 32x32px | PNG | 钥匙 |
| `book.png` | 32x32px | PNG | 书籍 |
| `apple.png` | 32x32px | PNG | 苹果/食物 |
| `gem.png` | 32x32px | PNG | 宝石 |
| `scroll.png` | 32x32px | PNG | 卷轴 |
| `lantern.png` | 32x32px | PNG | 灯笼 |
| `chest.png` | 32x32px | PNG | 宝箱 |
| `crystal.png` | 32x32px | PNG | 水晶 |

### 装备物品
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `sword_basic.png` | 32x32px | PNG | 基础剑 |
| `armor_basic.png` | 32x32px | PNG | 基础盔甲 |
| `ring.png` | 32x32px | PNG | 戒指 |
| `amulet.png` | 32x32px | PNG | 护身符 |
| `boots.png` | 32x32px | PNG | 靴子 |
| `gloves.png` | 32x32px | PNG | 手套 |

## ✨ 特效图片 (effects/)

### 动画特效
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `sparkle.png` | 64x64px | PNG | 闪光特效 |
| `levelup.png` | 128x128px | PNG | 升级特效 |
| `pickup.png` | 48x48px | PNG | 拾取物品特效 |
| `magic_circle.png` | 100x100px | PNG | 魔法阵特效 |
| `explosion.png` | 96x96px | PNG | 爆炸特效 |

### 粒子效果
| 文件名 | 尺寸 | 格式 | 描述 |
|--------|------|------|------|
| `particle_star.png` | 16x16px | PNG | 星星粒子 |
| `particle_glow.png` | 24x24px | PNG | 发光粒子 |
| `particle_leaf.png` | 20x20px | PNG | 叶子粒子 |
| `particle_snow.png` | 12x12px | PNG | 雪花粒子 |

## 🎵 音效文件 (sounds/) - 可选

### 界面音效
| 文件名 | 格式 | 描述 |
|--------|------|------|
| `button_click.wav` | WAV | 按钮点击音效 |
| `item_pickup.wav` | WAV | 拾取物品音效 |
| `level_up.wav` | WAV | 升级音效 |
| `menu_open.wav` | WAV | 菜单打开音效 |
| `footstep.wav` | WAV | 脚步声 |

### 背景音乐
| 文件名 | 格式 | 描述 |
|--------|------|------|
| `bgm_menu.mp3` | MP3 | 菜单背景音乐 |
| `bgm_game.mp3` | MP3 | 游戏背景音乐 |
| `bgm_battle.mp3` | MP3 | 战斗音乐 |

## 🎨 设计指导原则

### 整体风格
- **色彩方案**：明亮、温暖、友好的色调
- **艺术风格**：卡通、像素艺术或手绘风格
- **一致性**：所有资源保持统一的艺术风格
- **可读性**：确保在游戏界面中清晰可见

### 技术要求
- **文件格式**：PNG格式（支持透明度），JPG格式（背景图）
- **色彩深度**：32位RGBA（PNG），24位RGB（JPG）
- **压缩**：适当压缩以优化加载性能
- **命名**：使用小写字母和下划线，避免特殊字符

### 分辨率建议
- **小图标**：32x32px 或 64x64px
- **角色精灵**：80x80px 到 120x120px
- **UI元素**：根据界面需求调整
- **背景图**：800x600px 到 1920x1080px

## 📋 实现优先级

### 第一阶段（核心功能）
1. `player_avatar.png` - 玩家头像
2. `player_idle.png` - 角色精灵
3. `default.png` - 默认房间背景
4. `heart.png`, `bag.png` - 基础UI图标
5. 基础房间背景（office, lab, theater, tavern, grassland）

### 第二阶段（增强体验）
1. 角色移动动画精灵
2. 扩展房间背景
3. 完整的UI图标集
4. 基础物品图标

### 第三阶段（完善细节）
1. 特效图片
2. 粒子效果
3. 音效文件
4. 高级UI元素

## 🛠️ 使用说明

1. **准备资源**：按照上述规格准备所有图片文件
2. **文件放置**：将文件放在对应的资源文件夹中
3. **文件命名**：严格按照文档中的文件名命名
4. **测试运行**：运行游戏测试资源加载是否正常
5. **调整优化**：根据实际效果调整图片的色彩和细节

## 📞 技术支持

如果在准备资源时遇到问题，请检查：
- 文件路径是否正确
- 文件名是否完全匹配
- 图片格式是否支持
- 文件是否损坏

资源加载失败时，游戏会自动使用文本或颜色替代，确保基本功能正常运行。
