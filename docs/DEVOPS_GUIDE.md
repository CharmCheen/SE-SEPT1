# DevOps指南

## 1. CI/CD流程设计与实现

本文档详细描述项目的持续集成和持续部署流程，确保软件交付过程的自动化、一致性和可靠性。

### 1.1 CI/CD流水线概览

项目通过GitHub Actions构建完整的CI/CD流水线，实现代码提交、构建、测试和部署的自动化：

```
代码提交 → 自动构建 → 代码检查 → 单元测试 → 集成测试 → 测试覆盖率分析 → 制品构建 → 文档生成 → 部署
```

### 1.2 主要工作流

#### 1.2.1 开发验证工作流 (Development Validation)

触发条件：向任何分支推送代码或创建Pull Request

```yaml
name: Development Validation

on:
  push:
    branches: '*'
  pull_request:
    branches: [ 'develop', 'master' ]

jobs:
  validate:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK
        uses: actions/setup-java@v2
        with:
          java-version: '8'
          distribution: 'adopt'
      - name: Build with Maven
        run: mvn -B package --file pom.xml
      - name: Run Checkstyle
        run: mvn checkstyle:check
      - name: Run Tests
        run: mvn test
      - name: Analyze test coverage
        run: mvn jacoco:report
      - name: Upload coverage report
        uses: actions/upload-artifact@v2
        with:
          name: coverage-report
          path: target/site/jacoco/
```

#### 1.2.2 发布工作流 (Release Workflow)

触发条件：合并到master分支或创建版本标签

```yaml
name: Release Workflow

on:
  push:
    branches: [ 'master' ]
    tags:
      - 'v*'

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK
        uses: actions/setup-java@v2
        with:
          java-version: '8'
          distribution: 'adopt'
      - name: Build with Maven
        run: mvn -B package --file pom.xml
      - name: Run all tests
        run: mvn verify
      - name: Generate JavaDoc
        run: mvn javadoc:javadoc
      - name: Create release
        if: startsWith(github.ref, 'refs/tags/')
        uses: softprops/action-gh-release@v1
        with:
          files: |
            target/*.jar
            target/site/apidocs/
```

### 1.3 质量门禁配置

```yaml
# GitHub仓库设置中的分支保护规则
branches:
  - name: master
    protection:
      required_status_checks:
        strict: true
        contexts: ['validate']
      required_pull_request_reviews:
        required_approving_review_count: 1
      restrictions: null
  - name: develop
    protection:
      required_status_checks:
        strict: true
        contexts: ['validate']
      required_pull_request_reviews:
        required_approving_review_count: 1
      restrictions: null
```

## 2. GitHub项目管理配置

### 2.1 Issue模板

为提高Issue质量和一致性，项目配置了以下Issue模板：

#### 2.1.1 功能需求模板

```markdown
---
name: 功能需求
about: 提出新功能或改进建议
labels: enhancement
---

## 功能描述
简明描述所需的功能

## 用户场景
描述用户如何使用此功能

## 验收标准
- [ ] 标准1
- [ ] 标准2

## 额外信息
任何其他相关信息
```

#### 2.1.2 Bug报告模板

```markdown
---
name: Bug报告
about: 报告代码缺陷或问题
labels: bug
---

## 问题描述
简明扼要地描述Bug

## 复现步骤
1. 第一步
2. 第二步
3. ...

## 预期行为
描述期望的行为

## 实际行为
描述实际发生的行为

## 环境信息
- Java版本:
- 操作系统:
- 其他相关信息:
```

### 2.2 项目看板配置

项目使用GitHub Projects看板管理工作流：

```
Backlog → To Do → In Progress → In Review → Done
```

每个栏目设置自动化规则：

- **Backlog**: 新创建的未分配Issue
- **To Do**: 已分配但未开始的Issue
- **In Progress**: 有关联分支或PR的Issue
- **In Review**: 有打开状态PR的Issue
- **Done**: 关闭的Issue和合并的PR

### 2.3 标签系统

#### 2.3.1 类型标签
- `feature`: 新功能开发
- `bug`: 缺陷修复
- `doc`: 文档更新
- `refactor`: 代码重构
- `test`: 测试相关

#### 2.3.2 优先级标签
- `priority:high`: 高优先级
- `priority:medium`: 中优先级
- `priority:low`: 低优先级

#### 2.3.3 组件标签
- `component:ui`: UI相关
- `component:core`: 核心游戏逻辑
- `component:command`: 命令系统
- `component:item`: 物品系统
- `component:room`: 房间系统

## 3. Maven配置指南

### 3.1 基础Maven配置

项目的pom.xml核心配置示例：

```xml
<project>
  <modelVersion>4.0.0</modelVersion>
  
  <groupId>cn.edu.whut.sept</groupId>
  <artifactId>zuul</artifactId>
  <version>1.0-SNAPSHOT</version>
  
  <properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <maven.compiler.source>1.8</maven.compiler.source>
    <maven.compiler.target>1.8</maven.compiler.target>
    <junit.version>5.8.2</junit.version>
  </properties>
  
  <dependencies>
    <!-- JUnit依赖 -->
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter-api</artifactId>
      <version>${junit.version}</version>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter-engine</artifactId>
      <version>${junit.version}</version>
      <scope>test</scope>
    </dependency>
  </dependencies>
</project>
```

### 3.2 插件配置

#### 3.2.1 编译插件

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-compiler-plugin</artifactId>
      <version>3.8.1</version>
      <configuration>
        <source>1.8</source>
        <target>1.8</target>
      </configuration>
    </plugin>
  </plugins>
</build>
```

#### 3.2.2 测试插件

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>2.22.2</version>
</plugin>
```

#### 3.2.3 代码风格检查插件

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-checkstyle-plugin</artifactId>
  <version>3.1.2</version>
  <configuration>
    <configLocation>checkstyle.xml</configLocation>
    <encoding>UTF-8</encoding>
    <consoleOutput>true</consoleOutput>
    <failsOnError>true</failsOnError>
  </configuration>
</plugin>
```

#### 3.2.4 测试覆盖率插件

```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <version>0.8.7</version>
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
```

### 3.3 构建生命周期配置

完整的构建生命周期配置：

```xml
<build>
  <plugins>
    <!-- 编译插件 -->
    <!-- 测试插件 -->
    <!-- 代码风格插件 -->
    <!-- 覆盖率插件 -->
    
    <!-- 打包插件 -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-jar-plugin</artifactId>
      <version>3.2.0</version>
      <configuration>
        <archive>
          <manifest>
            <addClasspath>true</addClasspath>
            <classpathPrefix>lib/</classpathPrefix>
            <mainClass>cn.edu.whut.sept.zuul.Main</mainClass>
          </manifest>
        </archive>
      </configuration>
    </plugin>
    
    <!-- JavaDoc插件 -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-javadoc-plugin</artifactId>
      <version>3.3.0</version>
      <configuration>
        <encoding>UTF-8</encoding>
        <charset>UTF-8</charset>
        <docencoding>UTF-8</docencoding>
      </configuration>
      <executions>
        <execution>
          <id>attach-javadocs</id>
          <goals>
            <goal>jar</goal>
          </goals>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

## 4. 开发环境配置

### 4.1 开发者环境设置指南

1. **安装必要软件**
   - JDK 8或更高版本
   - Git
   - Maven
   - IntelliJ IDEA或Eclipse

2. **IDE插件安装**
   - CheckStyle插件
   - Maven插件
   - Git集成

3. **代码风格配置**
   - 导入CheckStyle配置文件
   - 配置IDE的格式化设置

4. **Git配置**
   - 设置用户名和邮箱
   ```
   git config --global user.name "你的名字"
   git config --global user.email "你的邮箱"
   ```
   - 设置行尾处理
   ```
   git config --global core.autocrlf input
   ```

### 4.2 项目启动配置

1. **克隆仓库**
   ```
   git clone <repository-url>
   cd se22-sept2-playpoker
   ```

2. **构建项目**
   ```
   mvn clean install
   ```

3. **运行测试**
   ```
   mvn test
   ```

4. **运行应用**
   ```
   mvn exec:java -Dexec.mainClass="cn.edu.whut.sept.zuul.Main"
   ```

## 5. 发布与部署流程

### 5.1 版本控制策略

项目采用语义化版本控制(Semantic Versioning)：

- 格式：`MAJOR.MINOR.PATCH`
  - **MAJOR**：不兼容的API变更
  - **MINOR**：向后兼容的功能性新增
  - **PATCH**：向后兼容的缺陷修复

### 5.2 版本发布步骤

1. **准备发布**
   - 从develop分支创建release分支
   ```
   git checkout -b release/x.y.z develop
   ```
   - 更新版本号和文档

2. **测试验证**
   - 运行完整测试套件
   ```
   mvn verify
   ```
   - 修复发现的问题

3. **完成发布**
   - 合并到master分支
   ```
   git checkout master
   git merge --no-ff release/x.y.z
   git tag -a vX.Y.Z -m "版本X.Y.Z发布"
   ```
   - 合并回develop分支
   ```
   git checkout develop
   git merge --no-ff release/x.y.z
   ```
   - 删除release分支
   ```
   git branch -d release/x.y.z
   ```

4. **发布制品**
   - 推送标签触发自动化发布
   ```
   git push origin master
   git push origin develop
   git push origin --tags
   ```

### 5.3 发布制品

发布过程生成以下制品：

1. **可执行JAR文件**
   - 包含所有依赖的独立可执行文件

2. **API文档**
   - 自动生成的JavaDoc文档

3. **发布说明**
   - 版本变更列表
   - 新功能描述
   - 修复的问题

### 5.4 部署注意事项

- 确保目标环境有Java运行时
- 验证部署后的应用功能正常
- 保存每个版本的部署包作为历史记录

## 6. 监控与反馈

### 6.1 项目指标监控

1. **代码质量指标**
   - 测试覆盖率趋势
   - 代码风格违规数量
   - 发现的Bug数量和严重程度

2. **流程效率指标**
   - PR合并时间
   - Issue解决速度
   - 构建成功率

### 6.2 指标收集与展示

- 使用GitHub Actions生成报告
- 定期审查报告并总结
- 将关键指标整合到项目仪表盘

### 6.3 持续改进策略

1. 定期团队回顾会议
2. 收集开发过程中的问题和建议
3. 持续优化流程和工具
4. 更新文档和最佳实践
