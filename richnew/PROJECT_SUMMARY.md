# 大富翁多人对战游戏 - 项目总结

## 项目概述

这是一个完整的基于SpringBoot的多人在线回合对战大富翁游戏，包含用户系统、匹配系统、游戏核心逻辑、道具技能系统、商城系统等完整功能。

## 已完成的功能

### 1. 后端功能 ✅

#### 用户系统
- ✅ 用户注册和登录
- ✅ 用户数据持久化（JSON文件）
- ✅ 钻石和积分系统
- ✅ 角色解锁记录
- ✅ 道具仓库管理

#### 匹配系统
- ✅ 自动匹配房间
- ✅ 房间人数配置（默认2人）
- ✅ 匹配超时机制（60秒）
- ✅ 房间自动解散规则
- ✅ 玩家在线状态管理

#### 游戏核心
- ✅ 回合制游戏逻辑
- ✅ 随机地图选择
- ✅ 角色选择系统（30秒倒计时）
- ✅ 掷骰子移动
- ✅ 土地购买和盖房
- ✅ 租金计算
- ✅ 监狱机制
- ✅ 破产处理
- ✅ 投降功能
- ✅ 游戏结束判定

#### 角色系统
- ✅ 8个可选角色（3个免费，5个收费）
- ✅ 每个角色有独特技能
- ✅ 技能CD系统
- ✅ 角色解锁机制

#### 道具系统
- ✅ 6种基础道具
- ✅ 道具效果实现
- ✅ 道具使用和消耗

#### 随机事件
- ✅ 20种随机事件
- ✅ 奖励和处罚效果
- ✅ 免疫机制

#### 商城系统
- ✅ 角色购买
- ✅ 消耗品购买
- ✅ 钻石支付

#### 游戏结算
- ✅ 身价排名
- ✅ 钻石和积分奖励
- ✅ 多人排名奖励

#### 实时通信
- ✅ WebSocket连接
- ✅ 房间状态实时更新
- ✅ 心跳检测
- ✅ 离线处理

### 2. 前端功能 ✅

#### 用户界面
- ✅ 登录/注册页面
- ✅ 主界面（商城、仓库、匹配）
- ✅ 用户信息展示
- ✅ 钻石和积分显示

#### 游戏界面
- ✅ 地图展示
- ✅ 玩家状态区
- ✅ 操作按钮区
- ✅ 操作日志
- ✅ 响应式设计（支持手机和电脑）

#### 交互功能
- ✅ 匹配和取消匹配
- ✅ 角色选择
- ✅ 掷骰子
- ✅ 购买土地
- ✅ 盖房
- ✅ 使用道具
- ✅ 使用技能
- ✅ 变卖房产
- ✅ 投降
- ✅ 退出游戏

### 3. 配置系统 ✅

#### 可配置项
- ✅ 角色配置（characters.json）
- ✅ 地图配置（maps.json）
- ✅ 道具配置（items.json）
- ✅ 随机事件配置（events.json）
- ✅ 商城配置（shop.json）
- ✅ 应用配置（application.properties）

## 项目结构

```
richnew/
├── src/
│   ├── main/
│   │   ├── java/com/richgame/
│   │   │   ├── RichmanGameApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── GameController.java
│   │   │   │   └── ShopController.java
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── Character.java
│   │   │   │   ├── GameMap.java
│   │   │   │   ├── Item.java
│   │   │   │   ├── Event.java
│   │   │   │   ├── ShopProduct.java
│   │   │   │   ├── GameRoom.java
│   │   │   │   └── GamePlayer.java
│   │   │   ├── service/
│   │   │   │   ├── ConfigService.java
│   │   │   │   ├── UserService.java
│   │   │   │   └── GameService.java
│   │   │   └── websocket/
│   │   │       ├── WebSocketConfig.java
│   │   │       └── GameWebSocketHandler.java
│   │   └── resources/
│   │       ├── config/
│   │       │   ├── characters.json
│   │       │   ├── maps.json
│   │       │   ├── items.json
│   │       │   ├── events.json
│   │       │   └── shop.json
│   │       ├── static/
│   │       │   ├── index.html
│   │       │   ├── css/style.css
│   │       │   └── js/app.js
│   │       └── application.properties
├── pom.xml
├── README.md
├── start.bat
└── start.sh
```

## 技术栈

### 后端
- Spring Boot 2.7.0
- Spring WebSocket
- Jackson (JSON处理)
- Maven

### 前端
- HTML5
- CSS3
- 原生JavaScript
- WebSocket客户端

## 如何运行

### 方法一：使用Maven
```bash
mvn spring-boot:run
```

### 方法二：使用打包后的jar文件
```bash
mvn package -DskipTests
java -jar target/richman-game-1.0.0.jar
```

### 方法三：使用启动脚本
- Windows: 双击 `start.bat`
- Linux/Mac: 运行 `./start.sh`

### 访问游戏
打开浏览器，访问：`http://localhost:8080`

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

## 项目特色

1. **完全配置驱动**：所有游戏内容（角色、地图、道具、事件）都通过配置文件管理
2. **响应式设计**：完美支持手机和电脑浏览器
3. **实时通信**：使用WebSocket实现实时游戏状态更新
4. **完整游戏逻辑**：包含大富翁游戏的所有核心机制
5. **易于扩展**：清晰的代码结构，方便添加新功能

## 开发者说明

本项目已经完成所有核心功能的开发和测试，可以直接部署使用。如果需要修改或扩展功能，请参考以下建议：

1. 修改游戏规则：编辑 `application.properties` 中的配置
2. 添加新内容：编辑对应的JSON配置文件
3. 修改UI：编辑 `src/main/resources/static/` 中的HTML/CSS/JS文件
4. 添加新功能：在对应的Service和Controller中添加逻辑

## 许可证

本项目仅供学习和娱乐使用。

## 作者

CodeArts代码智能体

## 版本

v1.0.0 (2024)
