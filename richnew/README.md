# 大富翁多人对战游戏

一个基于SpringBoot的多人在线回合对战大富翁游戏。

## 功能特点

### 1. 用户系统
- 用户注册和登录
- 钻石和积分系统
- 角色解锁和道具仓库

### 2. 游戏匹配
- 自动匹配房间
- 房间人数配置（默认2人）
- 匹配超时机制（60秒）
- 房间解散规则

### 3. 角色系统
- 8个可选角色（3个免费，5个收费）
- 每个角色有独特技能
- 技能CD系统
- 角色可以通过钻石购买解锁

### 4. 地图系统
- 配置文件驱动的地图系统
- 支持5种格子类型：
  - 起点：经过获得金钱
  - 土地：可购买、盖房、收租
  - 道具点：随机获得道具
  - 随机事件点：触发随机事件
  - 监狱：停留一回合

### 5. 游戏玩法
- 回合制游戏
- 掷骰子移动
- 购买土地和盖房
- 使用道具和技能
- 投降机制
- 破产处理

### 6. 道具系统
- 6种基础道具
- 道具效果多样
- 可以通过商城购买

### 7. 随机事件
- 20种随机事件
- 奖励和处罚
- 可通过配置文件扩展

### 8. 商城系统
- 角色购买
- 消耗品购买
- 钻石支付

### 9. 游戏结算
- 身价排名
- 钻石和积分奖励
- 多人排名奖励

## 技术栈

### 后端
- Spring Boot 2.7.0
- WebSocket
- Jackson (JSON处理)
- Lombok

### 前端
- HTML5
- CSS3
- 原生JavaScript
- WebSocket客户端

## 项目结构

```
richnew/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/richgame/
│   │   │       ├── RichmanGameApplication.java  # 主应用类
│   │   │       ├── controller/                  # 控制器
│   │   │       ├── model/                       # 数据模型
│   │   │       ├── service/                     # 服务层
│   │   │       └── websocket/                   # WebSocket配置
│   │   └── resources/
│   │       ├── config/                          # 配置文件
│   │       │   ├── characters.json              # 角色配置
│   │       │   ├── maps.json                    # 地图配置
│   │       │   ├── items.json                   # 道具配置
│   │       │   ├── events.json                  # 事件配置
│   │       │   └── shop.json                    # 商城配置
│   │       ├── static/                          # 静态资源
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   ├── js/
│   │       │   │   └── app.js
│   │       │   └── index.html
│   │       └── application.properties           # 应用配置
└── pom.xml
```

## 配置说明

### application.properties

```properties
# 服务器端口
server.port=8080

# 游戏配置
game.max-players=2              # 最大玩家数
game.match-timeout=60000        # 匹配超时时间（毫秒）
game.turn-timeout=30000         # 回合超时时间（毫秒）
game.max-turns=50               # 最大回合数
game.house-cost=1000            # 盖房费用
game.rent-rate=0.1              # 租金比例
game.start-money=1000           # 起点奖励

# 文件存储路径
file.storage.path=./data
```

## 如何运行

### 前置要求
- JDK 8 或更高版本
- Maven 3.6 或更高版本

### 运行步骤

1. 克隆或下载项目到本地

2. 进入项目目录
```bash
cd richnew
```

3. 使用Maven编译项目
```bash
mvn clean package
```

4. 运行应用
```bash
mvn spring-boot:run
```

或者运行打包后的jar文件：
```bash
java -jar target/richman-game-1.0.0.jar
```

5. 访问游戏
打开浏览器，访问：`http://localhost:8080`

## 游戏玩法

### 开始游戏
1. 注册新账号或使用现有账号登录
2. 在主界面点击"开始匹配"
3. 等待其他玩家加入或超时自动开始
4. 选择角色（30秒倒计时）
5. 游戏开始！

### 游戏操作
- **掷骰子**：移动角色
- **购买土地**：购买无主之地
- **盖房**：在自己的土地上盖房增加租金
- **使用道具**：使用手中的道具
- **使用技能**：使用角色技能（CD为0时可使用）
- **变卖房产**：变卖土地获取50%价值
- **投降**：主动退出游戏

### 获胜条件
- 成为唯一未破产的玩家
- 或在最大回合数结束时身价最高

## 自定义配置

### 添加新角色
编辑 `src/main/resources/config/characters.json`

### 添加新地图
编辑 `src/main/resources/config/maps.json`

### 添加新道具
编辑 `src/main/resources/config/items.json`

### 添加新事件
编辑 `src/main/resources/config/events.json`

### 添加新商品
编辑 `src/main/resources/config/shop.json`

## 注意事项

1. 用户数据存储在 `./data/users.json` 文件中
2. 游戏房间数据存储在内存中，服务器重启后丢失
3. 建议使用Chrome或Firefox浏览器获得最佳体验
4. 手机和电脑浏览器均可正常访问

## 开发说明

### 添加新功能
1. 在对应的配置文件中添加配置
2. 在后端添加相应的处理逻辑
3. 在前端添加相应的UI和交互

### 修改游戏规则
1. 修改 `application.properties` 中的配置
2. 修改相应的配置文件
3. 重启应用使配置生效

## 许可证

本项目仅供学习和娱乐使用。

## 作者

CodeArts代码智能体

## 更新日志

### v1.0.0 (2024)
- 初始版本发布
- 实现基础游戏功能
- 支持多人在线对战
- 响应式界面设计
