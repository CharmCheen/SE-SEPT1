# 功能规格说明

## 1. 核心游戏功能概述

World of Zuul是一个基于文本的冒险游戏，玩家通过文本命令在虚拟世界中探索、交互和解决谜题。本文档详细描述游戏的功能模块和实现计划。

## 2. 命令系统

命令系统是游戏的核心交互机制，允许玩家通过文本命令控制游戏行为。

### 2.1 基础命令

| 命令 | 格式 | 功能描述 |
|------|------|---------|
| go   | go \<direction\> | 向指定方向移动到下一个房间 |
| help | help | 显示帮助信息和可用命令列表 |
| quit | quit | 退出游戏 |

### 2.2 扩展命令

| 命令 | 格式 | 功能描述 |
|------|------|---------|
| look | look | 查看当前房间的详细描述和物品 |
| back | back | 返回上一个访问的房间 |
| take | take \<item\> | 从房间拾取指定物品到背包 |
| drop | drop \<item\> | 从背包放下指定物品到房间 |
| items | items | 显示背包中的物品列表 |
| eat | eat \<item\> | 使用/消耗指定的物品 |

### 2.3 命令处理流程

1. 玩家输入命令文本
2. Parser解析命令和参数
3. CommandController获取对应的命令对象
4. 执行命令对象的execute方法
5. 更新游戏状态并返回反馈

### 2.4 命令系统实现要点

- 统一的ICommand接口确保一致性
- 工厂模式创建命令对象
- 命令参数验证和错误处理
- 支持命令扩展和自定义

## 3. 物品系统

物品系统管理游戏世界中的各种物品，支持玩家与物品交互。

### 3.1 物品属性

- 名称：物品的标识符
- 描述：物品的详细描述
- 重量：物品的重量，影响玩家负重能力
- 特殊效果：某些物品的特殊功能

### 3.2 物品交互功能

- **查看物品**：通过look命令查看房间内物品
- **拾取物品**：通过take命令将物品从房间移到背包
  - 检查重量限制，防止超重
  - 提供成功/失败反馈
- **放下物品**：通过drop命令将物品从背包移到房间
- **使用物品**：通过eat命令使用可消耗物品
  - 特殊物品有独特效果（如增加负重能力）

### 3.3 特殊物品

- **魔法饼干(Magic Cookie)**
  - 效果：增加玩家负重能力
  - 使用方式：`eat cookie`
  - 一次性物品，使用后消失

## 4. 房间与导航系统

房间系统构建游戏世界的空间结构，导航系统支持玩家在房间间移动。

### 4.1 房间属性

- 描述：房间的详细文字描述
- 出口：连接到其他房间的方向和引用
- 物品：房间内包含的物品集合

### 4.2 导航功能

- **基本移动**：使用go命令向指定方向移动
- **位置查看**：使用look命令查看当前房间信息
- **返回功能**：使用back命令返回上一个房间
  - 支持多级返回（连续使用back命令）
  - 维护房间访问历史栈

### 4.3 特殊房间类型

- **传送房间(TransporterRoom)**
  - 功能：玩家进入后会被随机传送到其他房间
  - 实现：重写Room类的getExit方法，返回随机房间
  - 效果：增加游戏的不可预测性和探索性

## 5. 玩家系统

玩家系统管理游戏中玩家的状态、位置、背包和能力。

### 5.1 玩家属性

- 当前位置：玩家所在的房间
- 背包：携带的物品集合
- 负重能力：可携带物品的最大总重量
- 历史记录：访问过的房间历史（用于back命令）

### 5.2 玩家功能

- **背包管理**：
  - 添加物品（take命令）
  - 移除物品（drop命令）
  - 查看物品（items命令）
- **物品交互**：使用物品产生效果（eat命令）
- **位置导航**：在房间间移动（go命令）
- **历史追踪**：记录访问过的房间，支持返回功能

### 5.3 玩家限制

- **负重限制**：玩家能携带的物品总重量有上限
  - 初始值：固定值（如10kg）
  - 可通过特殊物品增加（如魔法饼干）
- **物品数量限制**：背包可容纳的物品数量有上限（可选）

## 6. 功能实现计划

### 6.1 第一阶段：核心系统

1. **重构命令系统**
   - 实现ICommand接口和AbstractCommand基类
   - 使用工厂模式管理命令对象
   - 迁移现有命令（go, help, quit）到新架构

2. **物品系统基础**
   - 实现Item类及其属性
   - 为Room类添加物品管理功能
   - 实现look命令显示房间物品

### 6.2 第二阶段：导航与玩家系统

1. **导航功能增强**
   - 实现back命令及房间历史记录
   - 处理多级返回和异常情况
   - 改进房间描述展示

2. **玩家系统实现**
   - 创建Player类及其属性和功能
   - 实现物品背包和负重限制
   - 添加take和drop命令

### 6.3 第三阶段：特殊功能

1. **特殊物品效果**
   - 实现魔法饼干及eat命令
   - 添加物品使用效果机制
   - 处理物品消耗逻辑

2. **传送房间机制**
   - 实现TransporterRoom类
   - 添加随机传送逻辑
   - 将传送房间集成到游戏地图

### 6.4 第四阶段：优化与扩展（预留）

1. **NPC系统**（可选）
   - 创建NPC基础类和子类
   - 实现对话系统
   - 添加简单任务系统

2. **游戏存档功能**（可选）
   - 设计存档数据结构
   - 实现游戏状态序列化
   - 添加保存和加载命令

## 7. 用户交互示例

### 7.1 基本导航示例

```
You are in the entrance hall of the university.
Exits: north east south west

> go north
You are in the computing lab.
Exits: south east

> look
You are in the computing lab.
This is a lab with computers.
Items in the room:
- a laptop (2.5kg)
- a textbook (1kg)
Exits: south east

> back
You are in the entrance hall of the university.
Exits: north east south west
```

### 7.2 物品交互示例

```
> look
You are in the computing lab.
Items in the room:
- a laptop (2.5kg)
- a textbook (1kg)

> take laptop
You picked up: a laptop (2.5kg)

> take textbook
You picked up: a textbook (1kg)

> items
You are carrying:
- a laptop (2.5kg)
- a textbook (1kg)
Total weight: 3.5kg (max: 10kg)

> drop laptop
You dropped: a laptop

> eat cookie
You ate the cookie. Your carrying capacity increases!
Max weight now: 15kg
```
