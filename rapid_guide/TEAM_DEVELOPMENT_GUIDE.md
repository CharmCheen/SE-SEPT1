# 三人团队开发指南

## 🚀 快速启动指南

### 环境准备
1. **安装必要工具**:
   - JDK 17+
   - Maven 3.8+
   - Git
   - IDE (推荐IntelliJ IDEA或Eclipse)

2. **克隆项目**:
   ```bash
   git clone <repository-url>
   cd se22-sept2-playpoker
   ```

3. **构建项目**:
   ```bash
   mvn clean compile
   mvn test
   ```

## 👥 团队成员具体任务

### 成员A: 项目经理 + 前端开发

#### 分支管理
```bash
# 创建并切换到GUI增强分支
git checkout -b feature/gui-enhancement
```

#### 主要开发任务

##### 1. SwingView界面完善
**文件位置**: `src/main/java/cn/edu/whut/sept/zuul/view/SwingView.java`

**任务清单**:
- [ ] 优化界面布局和美观度
- [ ] 添加房间信息显示面板
- [ ] 实现背包物品可视化显示
- [ ] 添加命令快捷按钮
- [ ] 实现实时重量显示

**代码示例**:
```java
// 在SwingView中添加重量显示
private void updateWeightDisplay(double current, double max) {
    String weightText = String.format("负重: %.1f/%.1f kg", current, max);
    weightLabel.setText(weightText);
    
    // 设置颜色警告
    if (current > max * 0.8) {
        weightLabel.setForeground(Color.RED);
    } else if (current > max * 0.6) {
        weightLabel.setForeground(Color.ORANGE);
    } else {
        weightLabel.setForeground(Color.BLACK);
    }
}
```

##### 2. 视图切换功能增强
**文件位置**: `src/main/java/cn/edu/whut/sept/zuul/controller/commands/SwitchViewCommand.java`

**任务清单**:
- [ ] 改进视图切换逻辑
- [ ] 添加切换确认对话框
- [ ] 实现状态同步机制
- [ ] 优化切换性能

##### 3. 用户体验优化
- [ ] 添加游戏帮助系统
- [ ] 实现命令历史记录
- [ ] 优化错误提示信息
- [ ] 添加游戏设置选项

#### 测试任务
- [ ] 编写SwingView单元测试
- [ ] 创建GUI集成测试
- [ ] 进行用户体验测试

---

### 成员B: 后端架构师 + 核心开发

#### 分支管理
```bash
# 创建主要功能分支
git checkout -b feature/player-system
git checkout -b feature/room-enhancement  
git checkout -b feature/magic-items
```

#### 主要开发任务

##### 1. Player系统完善
**文件位置**: `src/main/java/cn/edu/whut/sept/zuul/model/entity/Player.java`

**任务清单**:
- [ ] 完善背包重量计算逻辑
- [ ] 实现魔法饼干效果
- [ ] 优化房间历史记录
- [ ] 添加玩家统计信息

**代码实现要点**:
```java
public class Player {
    private double maxWeight;
    private double currentWeight;
    private int magicCookiesEaten;
    
    public boolean eatMagicCookie(MagicCookie cookie) {
        if (inventory.contains(cookie)) {
            inventory.remove(cookie);
            maxWeight += cookie.getWeightBonus();
            magicCookiesEaten++;
            currentWeight -= cookie.getWeight();
            return true;
        }
        return false;
    }
    
    public boolean canCarryWeight(double weight) {
        return currentWeight + weight <= maxWeight;
    }
}
```

##### 2. Room系统增强
**文件位置**: `src/main/java/cn/edu/whut/sept/zuul/model/entity/Room.java`

**任务清单**:
- [ ] 实现无限物品存储
- [ ] 优化物品查找性能
- [ ] 添加房间特殊属性
- [ ] 实现房间状态保存

**新增TransportRoom类**:
```java
public class TransportRoom extends Room {
    private List<Room> possibleDestinations;
    private Random random = new Random();
    
    public Room getRandomDestination() {
        if (possibleDestinations.isEmpty()) {
            return this;
        }
        int index = random.nextInt(possibleDestinations.size());
        return possibleDestinations.get(index);
    }
}
```

##### 3. 魔法物品系统
**文件位置**: `src/main/java/cn/edu/whut/sept/zuul/model/entity/MagicCookie.java`

**任务清单**:
- [ ] 创建MagicCookie类
- [ ] 实现随机生成逻辑
- [ ] 添加eat命令处理
- [ ] 设计能力提升机制

##### 4. 命令系统扩展
**文件位置**: `src/main/java/cn/edu/whut/sept/zuul/controller/commands/`

**需要实现的命令**:
- [ ] EatCommand (吃物品)
- [ ] 优化TakeCommand (拾取物品)
- [ ] 优化DropCommand (丢弃物品)
- [ ] 增强LookCommand (查看详情)

#### 测试任务
- [ ] Player类完整单元测试
- [ ] Room系统功能测试
- [ ] 命令执行逻辑测试
- [ ] 物品系统集成测试

---

### 成员C: DevOps工程师 + 测试负责人

#### 分支管理
```bash
# 创建构建优化分支
git checkout -b feature/build-optimization
```

#### 主要开发任务

##### 1. Maven配置优化
**文件位置**: `pom.xml`

**任务清单**:
- [ ] 完善依赖管理
- [ ] 配置测试插件
- [ ] 添加代码覆盖率插件
- [ ] 设置打包配置

**Maven配置示例**:
```xml
<build>
    <plugins>
        <!-- JaCoCo代码覆盖率 -->
        <plugin>
            <groupId>org.jacoco</groupId>
            <artifactId>jacoco-maven-plugin</artifactId>
            <version>0.8.8</version>
            <executions>
                <execution>
                    <goals>
                        <goal>prepare-agent</goal>
                    </goals>
                </execution>
                <execution>
                    <id>report</id>
                    <phase>test</phase>
                    <goals>
                        <goal>report</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
        
        <!-- 可执行JAR打包 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-shade-plugin</artifactId>
            <version>3.4.1</version>
            <executions>
                <execution>
                    <phase>package</phase>
                    <goals>
                        <goal>shade</goal>
                    </goals>
                    <configuration>
                        <transformers>
                            <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                <mainClass>cn.edu.whut.sept.zuul.Main</mainClass>
                            </transformer>
                        </transformers>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

##### 2. GitHub Actions配置
**文件位置**: `.github/workflows/`

**任务清单**:
- [ ] 创建CI工作流
- [ ] 配置自动化测试
- [ ] 设置代码质量检查
- [ ] 实现自动化构建

**CI工作流示例**:
```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Cache Maven dependencies
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
    
    - name: Run tests
      run: mvn clean test
    
    - name: Generate test report
      run: mvn surefire-report:report
    
    - name: Upload coverage reports
      run: mvn jacoco:report
```

##### 3. 测试框架完善
**任务清单**:
- [ ] 创建测试基类和工具
- [ ] 设置Mockito框架
- [ ] 建立测试数据工厂
- [ ] 实现集成测试套件

**测试工具类示例**:
```java
public class TestDataFactory {
    public static Player createTestPlayer() {
        Room startRoom = createTestRoom("Test Room");
        return new Player(startRoom, 100);
    }
    
    public static Room createTestRoom(String description) {
        Room room = new Room(description);
        room.addItem(new Item("test-item", "Test item", 5));
        return room;
    }
    
    public static Item createTestItem(String name, double weight) {
        return new Item(name, "Test " + name, weight);
    }
}
```

##### 4. 代码质量保证
**任务清单**:
- [ ] 配置Checkstyle规则
- [ ] 设置SpotBugs检查
- [ ] 实现代码覆盖率监控
- [ ] 建立质量门禁

#### 测试任务
- [ ] 编写综合集成测试
- [ ] 实现性能基准测试
- [ ] 创建端到端测试
- [ ] 监控测试覆盖率

## 🔄 协作工作流

### 日常开发流程

#### 1. 开始新功能开发
```bash
# 同步最新代码
git checkout develop
git pull origin develop

# 创建功能分支
git checkout -b feature/your-feature-name

# 开始开发...
```

#### 2. 提交代码
```bash
# 添加变更
git add .

# 提交代码 (遵循提交规范)
git commit -m "feat(player): add weight limit validation

- Implement weight calculation for inventory
- Add weight limit validation in addItem method  
- Update UI to show weight status

Closes #123"

# 推送到远程
git push origin feature/your-feature-name
```

#### 3. 创建Pull Request
1. 在GitHub上创建PR
2. 填写PR模板
3. 请求代码审查
4. 等待CI检查通过
5. 合并到develop分支

### 代码审查清单

#### 功能性检查
- [ ] 功能是否按需求正确实现
- [ ] 边界条件是否考虑完全
- [ ] 错误处理是否恰当
- [ ] 性能是否满足要求

#### 代码质量检查  
- [ ] 代码风格是否一致
- [ ] 命名是否清晰明确
- [ ] 注释是否充分有用
- [ ] 重复代码是否消除

#### 测试质量检查
- [ ] 测试用例是否充分
- [ ] 测试覆盖率是否达标
- [ ] 测试是否稳定可靠
- [ ] 集成测试是否通过

## 📅 具体时间安排

### 第1周 (项目启动)

#### 周一-周二: 环境搭建
**所有成员**:
- [ ] 搭建开发环境
- [ ] 熟悉现有代码
- [ ] 创建个人开发分支

#### 周三-周四: 任务启动  
**成员A**: 开始GUI界面设计
**成员B**: 开始Player系统分析
**成员C**: 开始Maven配置优化

#### 周五: 第一次协调会议
- 同步进度
- 解决环境问题
- 确认下周计划

### 第2周 (核心开发)

#### 成员A任务
- [ ] 周一-周二: SwingView界面布局设计
- [ ] 周三-周四: 实现基础GUI功能
- [ ] 周五: GUI功能测试和调试

#### 成员B任务
- [ ] 周一-周二: Player类重量系统实现
- [ ] 周三-周四: take/drop命令优化
- [ ] 周五: 物品系统测试

#### 成员C任务
- [ ] 周一-周二: GitHub Actions基础配置
- [ ] 周三-周四: Maven插件配置
- [ ] 周五: CI流程测试

### 第3-4周 (功能扩展)
继续按分工推进核心功能，每周五进行进度同步和问题解决。

### 第5-6周 (集成优化)
开始分支合并和集成测试，重点解决冲突和兼容性问题。

### 第7-8周 (最终完善)
最终测试、文档完善、项目交付准备。

## 🆘 常见问题解决

### Git相关问题

#### 合并冲突解决
```bash
# 当出现合并冲突时
git status
# 手动解决冲突文件
git add .
git commit -m "resolve merge conflicts"
```

#### 同步develop分支
```bash
# 在功能分支中同步最新的develop
git checkout develop
git pull origin develop
git checkout feature/your-branch
git merge develop
```

### 构建问题

#### Maven依赖问题
```bash
# 清理并重新构建
mvn clean
mvn dependency:resolve
mvn compile
```

#### 测试失败问题
```bash
# 运行特定测试
mvn test -Dtest=PlayerTest
# 跳过测试进行构建
mvn compile -DskipTests
```

### 开发环境问题

#### IDE配置
- 确保JDK版本正确 (17+)
- 导入Maven项目
- 设置代码格式化规则
- 配置Git集成

#### 依赖管理
- 使用Maven管理所有依赖
- 不要手动添加JAR文件
- 遇到依赖冲突及时沟通

## 📋 每日站会模板

### 会议时间
每天上午10:00，时长15分钟

### 会议内容
每位成员回答三个问题：

1. **昨天完成了什么？**
   - 具体完成的任务
   - 代码提交情况
   - 遇到的问题

2. **今天计划做什么？**
   - 当日主要任务
   - 预期完成时间
   - 需要的支持

3. **有什么阻碍或问题？**
   - 技术难题
   - 依赖等待
   - 需要协助的地方

### 会议记录模板
```
日期: 2025-XX-XX
参与人员: 成员A, 成员B, 成员C

成员A:
- 昨天: 完成SwingView布局设计
- 今天: 实现物品显示面板
- 问题: GUI布局适配问题需要帮助

成员B:  
- 昨天: 实现Player重量计算
- 今天: 开发take命令增强功能
- 问题: 无

成员C:
- 昨天: 配置GitHub Actions
- 今天: 设置测试覆盖率检查  
- 问题: Maven插件版本兼容性问题

决定事项:
- 成员A的布局问题周三下午讨论解决
- 所有人周五前完成当前冲刺任务
```

## 🎯 成功验收标准

### 每个功能的验收标准

#### Player系统 (成员B)
- [ ] 玩家可以携带物品，总重量有限制
- [ ] 超重时无法拾取新物品，有明确提示
- [ ] inventory命令显示所有物品和重量信息
- [ ] 测试覆盖率 > 85%

#### GUI系统 (成员A)  
- [ ] 界面美观且功能完整
- [ ] 支持鼠标和键盘操作
- [ ] 实时显示房间和玩家状态
- [ ] 可与控制台模式无缝切换

#### DevOps系统 (成员C)
- [ ] 自动化构建成功率 > 95%
- [ ] 代码覆盖率整体 > 80%
- [ ] 所有代码质量检查通过
- [ ] 可自动生成可执行JAR文件

### 项目整体验收
- [ ] 所有8个主要功能正常工作
- [ ] 用户可以完整体验游戏流程
- [ ] 代码质量和测试标准达标
- [ ] 文档完整且准确

---

**记住**: 这是一个团队项目，沟通比代码更重要！遇到问题及时沟通，互相帮助，共同成功！
