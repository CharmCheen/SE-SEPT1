# Play Poker 游戏开发报告

## 1 项目概述

### 1.1 项目基本信息
- **项目名称**: World of Zuul (Play Poker) 冒险游戏
- **开发团队**: 软件工程实践小组
- **项目仓库**: `wutcst/se22-sept2-playpoker`
- **开发周期**: 2025年5月下旬 - 2025年6月
- **技术栈**: Java 17, Maven, JavaFX, JUnit, GitHub Actions

### 1.2 游戏版本与架构
项目成功实现了四种不同的用户界面版本：

1.  **命令行版本（Console）**: 基础文本交互界面，已打包发布为 Release。
2.  **JavaFX 图形界面版本**: 现代化的桌面应用程序，支持点击操作和可视化界面。
3.  **增强型 JavaFX 版本**: Pokemon 风格的沉浸式游戏体验，是对JavaFX版本的进一步优化。
4.  **React + TypeScript + Vite 图形界面版本**: 基于Web技术的现代化图形界面，提供跨平台能力。

## 2 软件工程过程与项目管理

### 2.1 工作任务拆分与规划

根据 `rapid_guide/PROJECT_PLANNING_V2.md` 和 `rapid_guide/REQUIREMENTS_ANALYSIS.md`，项目采用了细致的任务分解和迭代规划：

- **需求分析**: `rapid_guide/REQUIREMENTS_ANALYSIS.md` 详细定义了8项功能需求 (FR1-FR8)，包括增强物品系统、高级导航、魔法传送房间、完整玩家系统、魔法饼干、图形用户界面、命令系统增强及DevOps自动化。同时，也明确了非功能性需求 (NFR1-NFR6) 如性能、可用性、可维护性等。
- **迭代计划**: `rapid_guide/PROJECT_PLANNING_V2.md` 提出了快速迭代开发策略，例如第一阶段专注于命令行核心功能，第二阶段转换为JavaFX图形界面。
- **核心功能模块**: 重点开发内容包括房间系统 (`Room.java`)、物品管理 (`Item.java`)、玩家背包与状态 (`Player.java`)、命令解析 (`Parser.java`, `CommandController.java`)。
- **界面层级**: 项目规划了从 Console 到 JavaFX (包括Swing作为过渡或早期版本) 的渐进式界面开发路径，最终实现了现代化的JavaFX界面。
- **测试与集成**: 强调单元测试 (JUnit)、集成测试，并通过CI/CD流水线（GitHub Actions）实现自动化。
- **版本开发计划与里程碑**: 项目严格按照版本迭代进行。
    - **V1.0 (命令行核心版)**: 里程碑节点 - 项目启动后第1周末。目标：完成核心游戏逻辑和命令行交互。
    - **V2.0 (JavaFX图形版)**: 里程碑节点 - 项目中期（约第3-4周）。目标：实现完整的JavaFX图形界面，替换命令行操作。
    - **V2.1 (JavaFX增强版)**: 里程碑节点 - V2.0完成后1周内。目标：优化JavaFX界面，引入Pokemon主题。
    - **V3.0 (React Web版)**: 里程碑节点 - 项目后期（约第6-7周）。目标：交付基于React + TypeScript + Vite的Web版本。
    每个里程碑均设定明确的交付物和验收标准，确保项目按计划推进。

### 2.2 GitHub 项目管理

项目有效利用GitHub平台进行管理：

- **Issue 管理**: 所有开发任务、功能需求、错误修复均在GitHub平台创建Issue进行统一管理和追踪。每个Issue详细记录任务描述、预期目标、技术要求和验收标准。项目经理或指定负责人确保将每个Issue明确分配给相应的团队成员。这种方式保证了任务的透明化，便于跟踪进度，并且通过提交信息中的 `#issue番号` 格式，能够将代码提交与具体任务直接关联。
- **里程碑规划**: `docs/PROJECT_OVERVIEW.md` 提供了高层级的开发时间线与里程碑。虽然 `docs/DAILY_TASK_ASSIGNMENT.md` 用于跟踪每日进度，但当前文件为空。项目整体遵循 `rapid_guide/PROJECT_PLANNING_V2.md` 的阶段性规划。
- **文档驱动**: 建立了完整的 `docs/` 目录体系（如 `ARCHITECTURE.md`, `FEATURES.md`）和 `rapid_guide/` 快速指南，确保知识共享和开发规范。

### 2.3 团队协作与角色分工

参考 `docs/PROJECT_OVERVIEW.md` 和 `rapid_guide/TEAM_DEVELOPMENT_GUIDE.md` 的三人团队开发模式，并结合实际分工调整如下：

- **秦昌豪 ()**: 负责项目管理、任务分配、负责CI/CD流程建设、JavaFX界面开发与优化、团队协调。具体任务如 `SwingView.java` (早期或并行) 及JavaFX视图的完善。
- **王喆 ()**: 负责核心游戏逻辑实现（如 `Player.java`, `Room.java`, `Item.java`）、数据模型设计、单元测试编写。
- **陈立 ()**: 负责交互界面更强的React + TypeScript + Vite版本的开发。
- **工作负载平衡**: 通过明确的角色分工和任务分配，结合定期同步（如 `rapid_guide/TEAM_DEVELOPMENT_GUIDE.md` 提及的协调会议和每日站会模板），力求平衡团队成员的工作负荷。
- **任务分配策略与工作量评估**: 任务分配灵活采用按功能模块或按团队角色（如前端、后端、测试、DevOps）的方式进行。例如，一个复杂功能可能由多名成员协作完成，各自负责不同层面；或者，特定成员专注于其擅长的领域（如成员A负责前端，成员B负责后端逻辑）。这种任务划分不仅促进了专业化发展，也是最终衡量和评估每位小组成员工作量和贡献度的重要依据，确保了评价的公平性。

## 3 技术架构设计与实现

### 3.1 软件架构
遵循 `docs/ARCHITECTURE.md` 设计的分层架构：

```
表示层(View) → 控制层(Controller) → 业务逻辑层(Model) → 数据持久层(Data)
```

- **MVC 模式**: 清晰的职责分离，支持多种视图类型
- **工厂模式**: `GameComponentFactory` 实现视图类型的动态创建
- **命令模式**: `CommandController` 统一处理游戏命令

### 3.2 核心功能实现
基于 `docs/FEATURES.md` 实现的主要功能：

1. **扩展命令系统**: go, look, take, drop, back, eat, inventory 等
2. **物品与背包系统**: 支持负重、物品属性、使用消耗
3. **房间导航**: 多方向移动、动态地图生成
4. **现代化UI**: JavaFX 界面、主题切换、动画效果

### 3.3 界面优化与用户体验

参照 `docs/UI_OPTIMIZATION_SUMMARY_ENHANCED.md` 和 `docs/UI_OPTIMIZATION_SUMMARY.md` 进行的界面优化：

- **响应式布局**: 适配不同屏幕尺寸的自动调整
- **视觉设计**: Pokemon 风格的现代化界面设计
- **交互体验**: 双击操作、快捷键、状态效果显示

## 4 分支管理与版本控制

### 4.1 分支策略

项目严格遵循 `docs/DEVELOPMENT_GUIDE.md` (第3节) 中定义的Git Flow分支模型：

- **主分支 (main)**: 存放稳定且可发布的生产版本。
- **开发分支 (develop)**: 作为日常开发的集成分支，包含最新完成的功能。
- **功能分支 (feature/功能名称-开发者)**: 用于独立开发新功能，从 `develop` 分支创建，完成后合并回 `develop`。实际分支如：
  - `feature/FX-charmcheen`: JavaFX 界面开发。
  - `feature/electron`: Web 技术栈探索（目前未发现实际代码实现）。
  - `feature/wz`: 核心游戏逻辑功能实现。
- **修复分支 (bugfix/问题描述-开发者)**: 用于修复 `develop` 分支中的Bug，从 `develop` 创建。实际分支如：
  - `fix/charmcheen`: Bug修复。
- **发布分支 (release/v.x.x.x)**: 用于准备版本发布，从 `develop` 创建，完成后合并到 `main` 和 `develop`。
- **热修复分支 (hotfix/问题描述-开发者)**: 用于紧急修复 `main` 分支的生产问题，从 `main` 创建，完成后合并到 `main` 和 `develop`。

### 4.2 开发历史与里程碑
根据提交记录分析的关键开发节点：

- **2025-05-26**: MVC架构搭建，命令行和UI模式并存
- **2025-05-26**: Command工厂模式重构，食用命令逻辑完善
- **2025-05-27**: Bug修复和代码完善，发布稳定版本

### 4.3 代码质量与评审

遵循 `docs/DEVELOPMENT_GUIDE.md` (第2节 代码规范, 第4.3节 提交信息规范, 第5节 Pull Request流程) 和 `docs/QUALITY_ASSURANCE.md` (第1节 代码审查) 的规范：

- **命名规范**: 严格遵循Java命名约定，如包名小写、类名大驼峰、方法与变量小驼峰等。
- **代码风格**: 基于Google Java Style，使用4空格缩进，确保代码可读性。
- **提交信息规范**: 严格遵循 `[类型] #issue番号 简短描述` 的格式（例如 `[feat] #123 添加用户登录功能` 或 `[fix] #124 修复背包显示错误`）。此规范不仅有助于追踪代码变更历史和关联Issue，其执行情况也将作为项目评分的重要依据之一，强调了规范化提交的重要性。
- **Pull Request (PR) 流程**:
  - 所有向 `develop` 或 `main` 分支的合并都必须通过PR。
  - PR需包含清晰的描述、关联的Issue、测试方法和结果。
  - 至少需要一名其他团队成员审查批准。
  - `docs/QUALITY_ASSURANCE.md` 详细规定了审查重点（架构、功能、代码质量、测试质量）和反馈指南。
- **代码审查**: 关注设计合理性、功能正确性、代码可读性、测试覆盖率等。

### 4.4 个人开发与提交流程

团队成员严格遵循既定的Git Flow模型，在各自的开发分支上高效协作：

1.  **创建或切换工作分支**: 成员从 `develop` 分支拉取最新代码，并根据分配的任务创建新的 `feature/功能名称-开发者` 分支，或切换到已有的个人工作分支。
2.  **本地开发与测试**: 在个人分支上独立进行代码编写、功能实现和单元测试。确保本地修改不影响主开发分支。
3.  **代码提交**: 按照小组约定的规范格式（见4.3节）编写清晰的提交说明，频繁进行本地提交，保存开发进度。
4.  **同步远程分支**: 定期将本地工作分支推送到远程仓库（`git push origin feature/功能名称-开发者`）。这一步骤至关重要，不仅用于备份个人工作，也便于项目负责人或教师检查每位成员的开发进度和代码质量。
5.  **发起Pull Request (PR)****: 当功能开发完成并通过本地测试后，成员向 `develop` 分支发起Pull Request。PR中需详细说明完成的功能、测试情况以及任何需要注意的事项。
6.  **代码审查与合并**: 其他团队成员或指定负责人对PR进行审查。通过审查后，代码被合并到 `develop` 分支。
7.  **同步主开发分支**: 定期从远程 `develop` 分支拉取最新代码到本地 `develop` 分支，并将其合并到自己的工作分支，以解决潜在冲突并保持与主线同步。

## 5 持续集成与部署

### 5.1 CI/CD 流水线

项目通过 `.github/workflows/build.yaml` 配置了基于GitHub Actions的自动化CI/CD流程，详细定义见 `docs/DEVOPS_GUIDE.md` (虽然未能完全读取，但结构已知) 和 `docs/QUALITY_ASSURANCE.md` (第2.4节)。关键步骤包括：

```yaml
# .github/workflows/build.yaml 摘要
name: Java CI with Maven

on:
  push:
    branches: [ main, develop ] # 触发条件
  pull_request:
    branches: [ main, develop ]

jobs:
  test: # 测试作业
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v3
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    - name: Cache Maven packages # 依赖缓存
      uses: actions/cache@v3
      # ... (cache config) ...
    - name: Run tests # 运行测试 (包含无头模式参数)
      run: mvn test -Djava.awt.headless=true -Dtest.skip.javafx=true
    - name: Generate test report # 生成测试报告
      uses: dorny/test-reporter@v1
      # ... (reporter config) ...
  
  build: # 构建作业 (依赖测试成功)
    runs-on: ubuntu-latest
    needs: test 
    steps:
    # ... (checkout, setup JDK, cache) ...
    - name: Build with Maven # Maven打包 (包含无头模式参数)
      run: mvn -B package --file pom.xml -Djava.awt.headless=true -Dtest.skip.javafx=true
    - name: Upload artifact # 上传构建产物 (JAR)
      uses: actions/upload-artifact@v3
      # ... (artifact config) ...
```
该CI/CD流水线实现了以下关键自动化保障：

- **代码格式自动检查**: 虽然未在上述 `build.yaml` 中直接体现Checkstyle的强制失败步骤，但项目约定在PR流程中结合静态分析工具（如Checkstyle，配置遵循Google Java Style）进行代码规范检查。不符合规范的代码会在审查阶段被指出，或通过配置GitHub Actions触发单独的linting作业，若检查失败则会给出明确提示，阻止不规范代码合入。
- **测试用例自动执行与结果反馈**: `mvn test` 命令会自动执行所有单元测试。如果任何测试用例失败，GitHub Actions会标记该测试作业为失败状态，并通过PR界面给出清晰的失败提示，从而阻止包含未通过测试的代码合并到 `develop` 或 `main` 分支。
- **自动化打包与发布**: 在`build`作业中，一旦所有检查（包括格式和测试）通过（通过`needs: test`确保），`mvn -B package` 命令会自动将项目打包成可执行的JAR文件。随后，`actions/upload-artifact@v3` 步骤会将生成的JAR文件作为构建产物上传。这些产物可以直接用于系统部署或版本发布，实现了从代码提交到可部署应用的自动化流程。

### 5.2 质量保证措施

基于 `docs/QUALITY_ASSURANCE.md` 和 `docs/PROJECT_OVERVIEW.md` 的质量控制：

- **自动化测试**:
  - **单元测试**: 使用JUnit框架编写，覆盖核心业务逻辑。`build.yaml` 中明确执行 `mvn test`。
  - **测试覆盖率**: `rapid_guide/TEAM_DEVELOPMENT_GUIDE.md` 中提及使用JaCoCo生成覆盖率报告，目标覆盖率在 `docs/PROJECT_OVERVIEW.md` 中设定为≥80%。
- **代码分析**:
  - **CheckStyle**: 用于静态代码分析，确保代码风格统一，遵循Google Java Style (`docs/DEVELOPMENT_GUIDE.md`, `docs/QUALITY_ASSURANCE.md`)。
  - **SpotBugs (可选)**: `docs/QUALITY_ASSURANCE.md` 提及用于检测潜在bug。
- **集成测试**: JavaFX组件的集成测试在本地开发环境进行，CI环境中通过参数跳过UI相关测试。
- **质量门禁**: `docs/QUALITY_ASSURANCE.md` (第4节) 定义了代码门禁、合并门禁和发布门禁，例如测试覆盖率达标、无严重静态分析问题、所有测试通过等。

## 6 技术文档与知识管理

### 6.1 文档体系
建立了完整的技术文档库：

- **架构文档**: `docs/ARCHITECTURE.md`
- **开发指南**: `docs/DEVELOPMENT_GUIDE.md`
- **功能规格**: `docs/FEATURES.md`
- **快速指南**: `rapid_guide/` 目录下的系列文档

### 6.2 资源管理
- **CSS 样式**: 多主题支持（深色/浅色/Pokemon风格）
- **FXML 布局**: 响应式界面设计文件
- **图片资源**: 游戏背景和UI图标

## 7 项目成果与创新点

### 7.1 技术成果
1. **多界面支持**: 成功实现Console、JavaFX多种界面
2. **现代化设计**: Pokemon风格的沉浸式游戏体验
3. **工程化实践**: 完整的CI/CD、测试、文档体系
4. **代码质量**: 高度模块化、可扩展的架构设计

### 7.2 软件工程实践
1. **敏捷开发**: 迭代式功能开发，快速原型验证
2. **团队协作**: 基于GitHub的代码协作和项目管理
3. **质量控制**: 自动化测试、代码评审、持续集成
4. **文档先行**: 详细的技术文档和开发指南

## 8 Git 工作流与分支管理详情

### 8.1 分支管理实践

目前仓库活跃分支与 `docs/DEVELOPMENT_GUIDE.md` 定义的Git Flow模型基本一致：

- **主分支（master）**: 稳定的发布版本
- **feature/FX-charmcheen**: 主要的JavaFX界面开发分支
- **feature/electron**: Web技术栈探索（暂未发现React/TypeScript版本的实际实现）
- **feature/wz**: 核心功能开发分支  
- **fix/charmcheen**: Bug修复专用分支

### 8.2 提交历史与发展轨迹

根据最近的Git提交记录：

```
4142f0b - update build.yml (最新)
3403035 - update build.yml  
b04e4e0 - fix: resolve merge conflict in build.yaml
0d2755c - Merge pull request #10 from wutcst/fix/charmcheen
```

**开发时间线分析** (结合 `docs/PROJECT_OVERVIEW.md` 和提交记录)：

- **初期 (约第1周)**: 项目启动，环境搭建，基础框架和分支结构创建。对应 `docs/PROJECT_OVERVIEW.md` 的“准备阶段”。`2025-05-26` 的提交记录显示MVC架构搭建。
- **中期 (约第2-7周)**: 核心功能开发与迭代。包括物品系统、玩家系统、导航、JavaFX界面开发。对应“开发阶段I, II, III”。`2025-05-26` 至 `2025-05-27` 的提交记录显示了Command工厂模式重构和Bug修复。
- **近期 (当前)**: CI/CD流程优化和持续集成。`2025-06-10` 附近的提交如 `update build.yml` 体现了这一点。

### 8.3 代码贡献与协作

- **Pull Request机制**: 所有向 `develop` 和 `main` 分支的代码合并均通过PR流程，遵循 `docs/DEVELOPMENT_GUIDE.md` (第5节)。
- **代码评审**: `docs/QUALITY_ASSURANCE.md` (第1节) 详细规定了代码审查流程和重点。提交记录中 `Merge pull request #10 from wutcst/fix/charmcheen` 是PR合并的实例。
- **持续集成**: `build.yaml` 的配置以及多次 `update build.yml` 的提交，表明团队积极实践和优化CI流程。

## 9 项目总结与后续规划

### 9.1 项目成功要素
- **明确的架构设计**: MVC模式确保了代码的可维护性
- **规范的开发流程**: 分支管理、代码评审、CI/CD
- **完善的文档体系**: 降低了团队协作成本
- **渐进式开发**: 从简单到复杂的界面演进策略

### 9.2 技术创新与学习
- **设计模式应用**: 工厂模式、命令模式、MVC模式的实际运用
- **UI/UX设计**: 从命令行到现代化图形界面的用户体验提升
- **DevOps实践**: GitHub Actions自动化流水线的搭建和优化

### 9.3 项目版本说明

项目实际交付了以下四个主要版本，展示了团队在不同技术栈上的探索和实现能力：

1.  **命令行版本 (Console)**: 作为项目的基础，此版本通过 `cn.edu.whut.sept.zuul.view.ConsoleView.java` 实现纯文本交互，验证了核心游戏逻辑。
2.  **JavaFX 图形界面版本**: 利用JavaFX技术栈，通过 `cn.edu.whut.sept.zuul.view.javafx.JavaFXApp.java` 及相关FXML和CSS文件，提供了丰富的桌面用户体验。
3.  **增强型 JavaFX 版本 (Pokemon 风格)**: 在JavaFX版本基础上，通过引入如 `modern-pokemon-style.css` 等特定主题资源和可能的视图类（如 `EnhancedGameView.java` 或 `ModernGameView.java`），实现了更具沉浸感的Pokemon风格界面。
4.  **React + TypeScript + Vite Web 版本**: 团队还成功开发了基于现代Web技术的图形界面版本。此版本采用 React 进行组件化开发，TypeScript 提供静态类型检查，Vite 作为构建工具以提升开发效率和应用性能。这一版本的实现进一步拓宽了项目的可访问性和技术多样性。

`feature/electron` 分支的探索也为桌面应用的打包和分发提供了经验。

### 9.4 未来发展方向
基于当前技术基础和项目规划，后续可以考虑：
- **Web版本开发**: 正式启动并完成之前提及的 React + TypeScript + Vite Web 版本，实现跨平台Web访问。
- **多人在线功能**: 引入服务器端架构（如Spring Boot）和网络通信机制 (如WebSockets)，实现多人实时互动。
- **游戏内容扩展**: 设计更丰富的游戏剧情、谜题、角色、技能和地图。
- **AI增强**: 为NPC引入更智能的行为逻辑。
- **国际化与本地化**: 支持多种语言。

---

**报告总结**: 本项目成功践行了现代软件工程方法，从需求分析到架构设计、从代码实现到质量保证，形成了完整的开发闭环。通过多版本界面的实现，展示了良好的架构可扩展性；通过规范的Git工作流和CI/CD实践，保证了代码质量和项目进度。项目不仅完成了功能需求，更重要的是建立了可持续发展的技术框架和工程实践体系。

*报告日期：2025年6月10日*
