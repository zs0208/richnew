// 游戏应用
class RichmanGame {
    constructor() {
        this.currentUser = null;
        this.currentRoom = null;
        this.selectedCharacter = null;
        this.ws = null;
        this.heartbeatInterval = null;
        this.gameRefreshInterval = null;
        this.turnTimerInterval = null;
        this.turnTimeLeft = 30;
        this.isMyTurn = false; // 添加标记，防止重复启动倒计时
        // 自动检测API地址 - 关键修复！
        this.apiBase = `${window.location.origin}/api`;

        // 等待DOM完全加载
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', () => this.init());
        } else {
            this.init();
        }
    }

    init() {
        console.log('RichmanGame 初始化开始');
        console.log(`API基础地址: ${this.apiBase}`);
        this.bindEvents();
        this.checkSession();
        console.log('RichmanGame 初始化完成');
    }

    bindEvents() {
        console.log('开始绑定事件');

        // 登录表单 - 使用多种方式绑定事件
        const loginForm = document.getElementById('login-form');
        const loginBtn = document.getElementById('login-btn');

        if (loginForm) {
            console.log('找到登录表单');

            // 方法1: 表单提交事件
            loginForm.addEventListener('submit', (e) => {
                e.preventDefault();
                console.log('登录表单submit事件触发');
                this.login();
            });

            // 方法2: 按钮点击事件
            if (loginBtn) {
                console.log('找到登录按钮');

                // click事件
                loginBtn.addEventListener('click', (e) => {
                    e.preventDefault();
                    console.log('登录按钮click事件触发');
                    this.login();
                });

                // touchstart事件（移动端）
                loginBtn.addEventListener('touchstart', (e) => {
                    e.preventDefault();
                    console.log('登录按钮touchstart事件触发');
                    this.login();
                });
            }
        } else {
            console.error('未找到登录表单');
        }

        // 注册表单
        const registerForm = document.getElementById('register-form');
        const registerBtn = document.getElementById('register-btn');

        if (registerForm) {
            console.log('找到注册表单');

            // 方法1: 表单提交事件
            registerForm.addEventListener('submit', (e) => {
                e.preventDefault();
                console.log('注册表单submit事件触发');
                this.register();
            });

            // 方法2: 按钮点击事件
            if (registerBtn) {
                console.log('找到注册按钮');

                // click事件
                registerBtn.addEventListener('click', (e) => {
                    e.preventDefault();
                    console.log('注册按钮click事件触发');
                    this.register();
                });

                // touchstart事件（移动端）
                registerBtn.addEventListener('touchstart', (e) => {
                    e.preventDefault();
                    console.log('注册按钮touchstart事件触发');
                    this.register();
                });
            }
        } else {
            console.error('未找到注册表单');
        }

        // 切换到注册页面
        const showRegisterBtn = document.getElementById('show-register');
        if (showRegisterBtn) {
            showRegisterBtn.addEventListener('click', (e) => {
                e.preventDefault();
                console.log('切换到注册页面');
                this.showPage('register-page');
            });
        }

        // 切换到登录页面
        const showLoginBtn = document.getElementById('show-login');
        if (showLoginBtn) {
            showLoginBtn.addEventListener('click', (e) => {
                e.preventDefault();
                console.log('切换到登录页面');
                this.showPage('login-page');
            });
        }

        // 退出登录
        const logoutBtn = document.getElementById('logout-btn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', () => {
                console.log('退出登录');
                this.logout();
            });
        }

        // 导航标签
        document.querySelectorAll('.nav-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const tab = btn.dataset.tab;
                console.log('切换到标签:', tab);
                this.switchTab(tab);
            });
        });

        // 开始匹配
        const startMatchBtn = document.getElementById('start-match-btn');
        if (startMatchBtn) {
            startMatchBtn.addEventListener('click', () => {
                console.log('开始匹配');
                this.startMatch();
            });
        }

        // 取消匹配
        const cancelMatchBtn = document.getElementById('cancel-match-btn');
        if (cancelMatchBtn) {
            cancelMatchBtn.addEventListener('click', () => {
                console.log('取消匹配');
                this.cancelMatch();
            });
        }

        // 游戏操作按钮
        this.bindGameEvents();

        // 模态框关闭
        document.querySelectorAll('.close-modal').forEach(closeBtn => {
            closeBtn.addEventListener('click', (e) => {
                const modal = e.target.closest('.modal');
                modal.classList.remove('show');
                modal.classList.add('hidden');
            });
        });

        // 点击模态框外部关闭
        window.addEventListener('click', (e) => {
            if (e.target.classList.contains('modal')) {
                e.target.classList.remove('show');
                e.target.classList.add('hidden');
            }
        });

        console.log('事件绑定完成');
    }

    bindGameEvents() {
        const rollDiceBtn = document.getElementById('roll-dice-btn');
        if (rollDiceBtn) {
            rollDiceBtn.addEventListener('click', () => this.rollDice());
        }

        const buyLandBtn = document.getElementById('buy-land-btn');
        if (buyLandBtn) {
            buyLandBtn.addEventListener('click', () => this.buyLand());
        }

        const buildHouseBtn = document.getElementById('build-house-btn');
        if (buildHouseBtn) {
            buildHouseBtn.addEventListener('click', () => this.buildHouse());
        }

        const useItemBtn = document.getElementById('use-item-btn');
        if (useItemBtn) {
            useItemBtn.addEventListener('click', () => this.showItemSelection());
        }

        const useSkillBtn = document.getElementById('use-skill-btn');
        if (useSkillBtn) {
            useSkillBtn.addEventListener('click', () => this.showSkillTargetSelection());
        }

        const sellLandBtn = document.getElementById('sell-land-btn');
        if (sellLandBtn) {
            sellLandBtn.addEventListener('click', () => this.sellLand());
        }

        const surrenderBtn = document.getElementById('surrender-btn');
        if (surrenderBtn) {
            surrenderBtn.addEventListener('click', () => this.surrender());
        }

        const exitGameBtn = document.getElementById('exit-game-btn');
        if (exitGameBtn) {
            exitGameBtn.addEventListener('click', () => this.exitGame());
        }
    }

    async checkSession() {
        console.log('检查会话');
        const username = localStorage.getItem('username');
        if (username) {
            try {
                const response = await fetch(`${this.apiBase}/auth/user/${username}`);
                if (response.ok) {
                    const user = await response.json();
                    this.currentUser = user;
                    this.showMainPage();
                }
            } catch (error) {
                console.error('检查会话失败:', error);
            }
        }
    }

    async login() {
        console.log('=== 开始登录流程 ===');

        const usernameInput = document.getElementById('login-username');
        const passwordInput = document.getElementById('login-password');

        console.log('DOM元素检查:', {
            usernameInput: !!usernameInput,
            passwordInput: !!passwordInput
        });

        if (!usernameInput || !passwordInput) {
            console.error('找不到登录输入框');
            this.showMessage('页面加载错误，请刷新页面');
            return;
        }

        const username = usernameInput.value;
        const password = passwordInput.value;

        console.log('输入值:', { username, passwordLength: password ? password.length : 0 });

        if (!username || !password) {
            console.warn('用户名或密码为空');
            this.showMessage('用户名和密码不能为空');
            return;
        }

        console.log('发送登录请求...');

        try {
            const response = await fetch(`${this.apiBase}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            console.log('登录响应状态:', response.status);

            const data = await response.json();
            console.log('登录响应数据:', data);

            if (data.success) {
                this.currentUser = data;
                localStorage.setItem('username', username);
                this.showMainPage();
                this.showMessage('登录成功！');
            } else {
                this.showMessage(data.message || '登录失败');
            }
        } catch (error) {
            console.error('登录错误:', error);
            this.showMessage('网络错误，请稍后重试');
        }

        console.log('=== 登录流程结束 ===');
    }

    async register() {
        console.log('=== 开始注册流程 ===');

        const usernameInput = document.getElementById('register-username');
        const passwordInput = document.getElementById('register-password');
        const confirmPasswordInput = document.getElementById('register-confirm-password');

        console.log('DOM元素检查:', {
            usernameInput: !!usernameInput,
            passwordInput: !!passwordInput,
            confirmPasswordInput: !!confirmPasswordInput
        });

        if (!usernameInput || !passwordInput || !confirmPasswordInput) {
            console.error('找不到注册输入框');
            this.showMessage('页面加载错误，请刷新页面');
            return;
        }

        const username = usernameInput.value;
        const password = passwordInput.value;
        const confirmPassword = confirmPasswordInput.value;

        console.log('输入值:', { username, passwordLength: password ? password.length : 0 });

        if (!username || !password || !confirmPassword) {
            console.warn('有字段为空');
            this.showMessage('所有字段都必须填写');
            return;
        }

        if (password !== confirmPassword) {
            console.warn('密码不匹配');
            this.showMessage('两次密码不一致');
            return;
        }

        console.log('发送注册请求...');

        try {
            const response = await fetch(`${this.apiBase}/auth/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            console.log('注册响应状态:', response.status);

            const data = await response.json();
            console.log('注册响应数据:', data);

            if (data.success) {
                this.showMessage('注册成功！请登录');
                this.showPage('login-page');
            } else {
                this.showMessage(data.message || '注册失败');
            }
        } catch (error) {
            console.error('注册错误:', error);
            this.showMessage('网络错误，请稍后重试');
        }

        console.log('=== 注册流程结束 ===');
    }

    logout() {
        this.currentUser = null;
        this.currentRoom = null;
        localStorage.removeItem('username');
        this.closeWebSocket();
        this.showPage('login-page');
    }

    showPage(pageId) {
        console.log('显示页面:', pageId);
        document.querySelectorAll('.page').forEach(page => page.classList.remove('active'));
        const targetPage = document.getElementById(pageId);
        if (targetPage) {
            targetPage.classList.add('active');
        } else {
            console.error('未找到页面:', pageId);
        }
    }

    showMainPage() {
        this.showPage('main-page');
        this.updateUserInfo();
        this.loadShop();
        this.loadInventory();

        // 重置匹配界面状态
        document.getElementById('matching-status').classList.add('hidden');
        document.getElementById('match-buttons').classList.remove('hidden');
        document.getElementById('character-selection').classList.add('hidden');
        document.getElementById('character-selection').classList.remove('active');

        // 停止角色选择倒计时
        this.stopCharacterSelectionTimer();
    }

    updateUserInfo() {
        if (this.currentUser) {
            const userNameEl = document.getElementById('user-name');
            const userDiamondsEl = document.getElementById('user-diamonds');
            const userPointsEl = document.getElementById('user-points');

            if (userNameEl) userNameEl.textContent = this.currentUser.username;
            if (userDiamondsEl) userDiamondsEl.textContent = this.currentUser.diamonds;
            if (userPointsEl) userPointsEl.textContent = this.currentUser.points;
        }
    }

    switchTab(tab) {
        document.querySelectorAll('.nav-btn').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.tab === tab);
        });

        document.querySelectorAll('.tab-content').forEach(content => {
            content.classList.remove('active');
        });
        const targetTab = document.getElementById(`${tab}-tab`);
        if (targetTab) {
            targetTab.classList.add('active');
        }
    }

    async loadShop() {
        try {
            const [charactersRes, productsRes] = await Promise.all([
                fetch(`${this.apiBase}/shop/characters`),
                fetch(`${this.apiBase}/shop/products`)
            ]);

            const characters = await charactersRes.json();
            const products = await productsRes.json();

            this.renderShop(characters, products);
        } catch (error) {
            console.error('加载商城失败:', error);
        }
    }

    renderShop(characters, products) {
        const shopList = document.getElementById('shop-list');
        if (!shopList) return;

        shopList.innerHTML = '';

        characters.filter(c => c.purchaseType === 'paid').forEach(character => {
            const item = document.createElement('div');
            item.className = 'shop-item';
            item.innerHTML = `
                <h3>${character.name}</h3>
                <p class="description">${character.skill.description}</p>
                <p class="price">💎 ${character.price}</p>
                <button class="btn btn-primary" onclick="game.buyCharacter(${character.id})">购买</button>
            `;
            shopList.appendChild(item);
        });

        products.forEach(product => {
            const item = document.createElement('div');
            item.className = 'shop-item';
            item.innerHTML = `
                <h3>${product.name}</h3>
                <p class="description">${product.description}</p>
                <p class="price">💎 ${product.price}</p>
                <button class="btn btn-primary" onclick="game.buyProduct(${product.id})">购买</button>
            `;
            shopList.appendChild(item);
        });
    }

    loadInventory() {
        const inventoryList = document.getElementById('inventory-list');
        if (!inventoryList) return;

        inventoryList.innerHTML = '';

        if (this.currentUser && this.currentUser.inventory) {
            fetch(`${this.apiBase}/shop/items`)
                .then(res => res.json())
                .then(items => {
                    this.currentUser.inventory.forEach(itemId => {
                        const item = items.find(i => i.id === itemId);
                        if (item) {
                            const div = document.createElement('div');
                            div.className = 'inventory-item';
                            div.innerHTML = `
                                <h4>${item.name}</h4>
                                <p class="description">${item.description}</p>
                            `;
                            inventoryList.appendChild(div);
                        }
                    });
                });
        }
    }

    async buyCharacter(characterId) {
        try {
            const response = await fetch(`${this.apiBase}/shop/buy-character`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    characterId
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('购买成功！');
                this.loadShop();
                this.updateUserInfo();
            } else {
                this.showMessage(data.message || '购买失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('购买角色错误:', error);
        }
    }

    async buyProduct(productId) {
        try {
            const response = await fetch(`${this.apiBase}/shop/buy-product`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    productId
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('购买成功！');
                this.loadShop();
                this.updateUserInfo();
                this.loadInventory();
            } else {
                this.showMessage(data.message || '购买失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('购买商品错误:', error);
        }
    }

    async startMatch() {
        try {
            const response = await fetch(`${this.apiBase}/game/match`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username: this.currentUser.username })
            });

            const data = await response.json();

            if (data.success) {
                this.currentRoom = data;
                this.showMatchingStatus();
                this.connectWebSocket();
            } else {
                this.showMessage(data.message || '匹配失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('匹配错误:', error);
        }
    }

    async cancelMatch() {
        try {
            const response = await fetch(`${this.apiBase}/game/cancel-match`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username: this.currentUser.username })
            });

            const data = await response.json();

            if (data.success) {
                this.currentRoom = null;
                this.hideMatchingStatus();
                this.closeWebSocket();
            } else {
                this.showMessage(data.message || '取消匹配失败');
            }
        } catch (error) {
            console.error('取消匹配错误:', error);
        }
    }

    showMatchingStatus() {
        document.getElementById('matching-status').classList.remove('hidden');
        document.getElementById('match-buttons').classList.add('hidden');
    }

    hideMatchingStatus() {
        document.getElementById('matching-status').classList.add('hidden');
        document.getElementById('match-buttons').classList.remove('hidden');
    }

    connectWebSocket() {
        const wsUrl = `${window.location.origin.replace('http', 'ws')}/ws/game?username=${this.currentUser.username}`;
        this.ws = new WebSocket(wsUrl);

        this.ws.onopen = () => {
            console.log('WebSocket连接已建立');
            this.startHeartbeat();
        };

        this.ws.onmessage = (event) => {
            const data = JSON.parse(event.data);
            this.handleWebSocketMessage(data);
        };

        this.ws.onerror = (error) => {
            console.error('WebSocket错误:', error);
        };

        this.ws.onclose = () => {
            console.log('WebSocket连接已关闭');
            this.stopHeartbeat();
        };
    }

    closeWebSocket() {
        if (this.ws) {
            this.ws.close();
            this.ws = null;
        }
        this.stopHeartbeat();
    }

    startHeartbeat() {
        this.heartbeatInterval = setInterval(() => {
            if (this.ws && this.ws.readyState === WebSocket.OPEN) {
                this.ws.send(JSON.stringify({
                    type: 'heartbeat',
                    username: this.currentUser.username
                }));
            }
        }, 30000);
    }

    stopHeartbeat() {
        if (this.heartbeatInterval) {
            clearInterval(this.heartbeatInterval);
            this.heartbeatInterval = null;
        }
    }

    handleWebSocketMessage(data) {
        switch (data.type) {
            case 'room_update':
                this.handleRoomUpdate(data.room);
                break;
            case 'heartbeat':
                break;
        }
    }

    handleRoomUpdate(room) {
        this.currentRoom = room;

        if (room.status === 'MATCHING') {
            document.getElementById('current-players').textContent = room.players.length;
        } else if (room.status === 'CHARACTER_SELECTION') {
            // 只在第一次进入角色选择时启动倒计时
            if (!document.getElementById('character-selection').classList.contains('active')) {
                this.showCharacterSelection();
                document.getElementById('character-selection').classList.add('active');
            }
            // 更新角色选择状态
            this.updateCharacterSelectionStatus(room);
        } else if (room.status === 'PLAYING') {
            // 停止倒计时
            this.stopCharacterSelectionTimer();
            document.getElementById('character-selection').classList.remove('active');
            this.showGamePage();
        } else if (room.status === 'ENDED') {
            this.stopCharacterSelectionTimer();
            this.showGameEnd(room);
        }
    }

    updateCharacterSelectionStatus(room) {
        // 更新已选择角色的玩家显示
        const players = room.players;
        const allSelected = players.every(p => p.character !== null);

        if (allSelected && players.length >= 2) {
            console.log('所有玩家都已选择角色');
            this.showMessage('所有玩家都已选择角色，即将开始游戏...');
        }
    }

    showCharacterSelection() {
        console.log('显示角色选择页面');
        document.getElementById('matching-status').classList.add('hidden');
        document.getElementById('character-selection').classList.remove('hidden');

        // 检查是否已经渲染过角色列表
        if (document.getElementById('character-list').children.length > 0) {
            console.log('角色列表已存在，跳过渲染');
            // 只启动倒计时
            this.startCharacterSelectionTimer();
            return;
        }

        // 开始倒计时
        this.startCharacterSelectionTimer();

        fetch(`${this.apiBase}/shop/characters`)
            .then(res => res.json())
            .then(characters => {
                console.log('加载角色列表:', characters.length);
                const characterList = document.getElementById('character-list');
                characterList.innerHTML = '';

                characters.forEach(character => {
                    const isOwned = this.currentUser.unlockedCharacters.includes(character.id) ||
                                   character.purchaseType === 'free';

                    const card = document.createElement('div');
                    card.className = `character-card ${character.purchaseType}`;
                    card.dataset.characterId = character.id;

                    // 使用emoji作为角色头像
                    const avatarEmoji = this.getCharacterEmoji(character.name);

                    card.innerHTML = `
                        <div class="avatar">${avatarEmoji}</div>
                        <h3>${character.name}</h3>
                        <p class="skill">${character.skill.description}</p>
                        <p class="price">${isOwned ? '已拥有' : `💎 ${character.price}`}</p>
                    `;

                    if (isOwned) {
                        card.addEventListener('click', () => this.selectCharacter(character.id));
                        card.style.cursor = 'pointer';
                    } else {
                        card.style.opacity = '0.5';
                        card.style.cursor = 'not-allowed';
                    }

                    characterList.appendChild(card);
                });

                console.log('角色列表渲染完成');
            });
    }

    startCharacterSelectionTimer() {
        // 如果倒计时已经在运行，不要重新启动
        if (this.characterSelectionTimer) {
            console.log('倒计时已在运行，跳过');
            return;
        }

        console.log('启动倒计时');
        let timeLeft = 30;
        const timerElement = document.getElementById('character-selection-timer');

        if (timerElement) {
            timerElement.textContent = `剩余时间: ${timeLeft}秒`;
        }

        this.characterSelectionTimer = setInterval(() => {
            timeLeft--;
            if (timerElement) {
                timerElement.textContent = `剩余时间: ${timeLeft}秒`;
            }

            if (timeLeft <= 0) {
                this.stopCharacterSelectionTimer();
                this.autoSelectCharacter();
            }
        }, 1000);
    }

    stopCharacterSelectionTimer() {
        if (this.characterSelectionTimer) {
            clearInterval(this.characterSelectionTimer);
            this.characterSelectionTimer = null;
        }
    }

    async autoSelectCharacter() {
        console.log('自动选择角色');
        // 自动选择第一个免费角色
        try {
            const response = await fetch(`${this.apiBase}/shop/characters`);
            const characters = await response.json();

            const freeCharacter = characters.find(c => c.purchaseType === 'free');
            if (freeCharacter) {
                await this.selectCharacter(freeCharacter.id);
            }
        } catch (error) {
            console.error('自动选择角色失败:', error);
        }
    }

    async selectCharacter(characterId) {
        // 不要停止倒计时，让它继续运行直到30秒结束或所有玩家都选择
        console.log('选择角色:', characterId);

        // 添加选中样式
        const cards = document.querySelectorAll('.character-card');
        cards.forEach(card => {
            if (parseInt(card.dataset.characterId) === characterId) {
                card.classList.add('selected');
                card.style.border = '3px solid #667eea';
                card.style.transform = 'scale(1.05)';
            } else {
                card.classList.remove('selected');
                card.style.border = '';
                card.style.transform = '';
            }
        });

        try {
            const response = await fetch(`${this.apiBase}/game/select-character`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    characterId
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('角色选择成功！等待其他玩家或倒计时结束...');
                console.log('角色选择成功');
            } else {
                this.showMessage(data.message || '角色选择失败');
                console.error('角色选择失败:', data.message);
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('选择角色错误:', error);
        }
    }

    showGamePage() {
        this.showPage('game-page');
        document.getElementById('character-selection').classList.add('hidden');

        if (this.currentRoom) {
            this.renderGame();
            // 启动游戏状态自动刷新
            this.startGameRefresh();
        }
    }

    startGameRefresh() {
        // 清除之前的刷新定时器
        this.stopGameRefresh();

        // 每2秒刷新一次游戏状态
        this.gameRefreshInterval = setInterval(() => {
            this.refreshGame();
        }, 2000);
    }

    stopGameRefresh() {
        if (this.gameRefreshInterval) {
            clearInterval(this.gameRefreshInterval);
            this.gameRefreshInterval = null;
        }
    }

    async refreshGame() {
        try {
            const response = await fetch(`${this.apiBase}/game/room/${this.currentUser.username}`);
            if (response.ok) {
                const room = await response.json();
                // 只在房间状态变化时更新
                if (JSON.stringify(this.currentRoom) !== JSON.stringify(room)) {
                    this.currentRoom = room;
                    this.renderGame();
                }
            }
        } catch (error) {
            console.error('刷新游戏状态错误:', error);
        }
    }

    renderGame() {
        const room = this.currentRoom;
        document.getElementById('game-turn').textContent = room.currentTurn;
        document.getElementById('game-map-name').textContent = room.map.name;

        this.renderMap();
        this.renderPlayers();
        this.renderLogs();
        this.updateActionButtons();
    }

    renderMap() {
        const mapContainer = document.getElementById('game-map');
        mapContainer.innerHTML = '';

        this.currentRoom.map.cells.forEach(cell => {
            const cellDiv = document.createElement('div');
            cellDiv.className = `map-cell ${cell.type}`;
            cellDiv.dataset.index = cell.index;

            const icon = this.getCellIcon(cell.type);
            cellDiv.innerHTML = `
                <div class="cell-icon">${icon}</div>
                <div class="cell-name">${cell.name}</div>
                ${cell.price ? `<div class="cell-price">💰${cell.price}</div>` : ''}
            `;

            this.currentRoom.players.forEach(player => {
                if (player.position === cell.index && !player.isBankrupt && !player.hasSurrendered) {
                    const marker = document.createElement('div');
                    marker.className = 'player-marker';
                    marker.textContent = player.character ? player.character.name[0] : '?';
                    cellDiv.appendChild(marker);
                }
            });

            mapContainer.appendChild(cellDiv);
        });
    }

    getCellIcon(type) {
        const icons = {
            'start': '🏁',
            'land': '🏠',
            'item': '🎁',
            'random_event': '❓',
            'jail': '🔒'
        };
        return icons[type] || '📍';
    }

    renderPlayers() {
        const playerStatus = document.getElementById('player-status');
        playerStatus.innerHTML = '';

        this.currentRoom.players.forEach(player => {
            const isCurrentPlayer = this.currentRoom.players[this.currentRoom.currentPlayerIndex].username === player.username;

            const card = document.createElement('div');
            card.className = `player-card ${isCurrentPlayer ? 'current' : ''} ${!player.isOnline ? 'offline' : ''}`;

            // 角色头像 emoji
            const avatarEmoji = player.character ? this.getCharacterEmoji(player.character.name) : '?';

            const itemsHtml = player.items.map(item =>
                `<span class="item-badge">${item.name}</span>`
            ).join('');

            card.innerHTML = `
                <div class="player-header">
                    <div class="avatar">${avatarEmoji}</div>
                    <div class="player-info">
                        <h4>${player.username}</h4>
                        <div class="status">
                            ${player.character ? `<span class="character-name">${player.character.name}</span>` : ''}
                            ${player.isBankrupt ? '💀 破产' : player.hasSurrendered ? '🏳️ 投降' : player.isInJail ? '🔒 监狱' : '🎮 在游戏中'}
                            ${!player.isOnline ? ' (离线)' : ''}
                        </div>
                    </div>
                </div>
                <div class="stats">
                    <span>💰 金钱: ${player.money}</span>
                    <span>💎 身价: ${this.calculateNetWorth(player)}</span>
                    <span>🏠 土地: ${player.lands.length}</span>
                    <span>📍 位置: ${player.position}</span>
                </div>
                ${player.character ? `
                    <div class="skill-info">
                        <p>⚡ ${player.character.skill.name}: ${player.character.skill.description}</p>
                        <p class="skill-cd">CD: ${player.skillCd} 回合</p>
                    </div>
                ` : ''}
                <div class="items">${itemsHtml}</div>
            `;

            playerStatus.appendChild(card);
        });
    }

    getCharacterEmoji(characterName) {
        const emojiMap = {
            '阿强': '💪',
            '阿帅': '😎',
            '阿兰': '🌸',
            '左慈': '🧙',
            '刘禅': '👑',
            '刘备': '🤴',
            '张辽': '⚔️',
            '吕布': '🔥'
        };
        return emojiMap[characterName] || '👤';
    }

    calculateNetWorth(player) {
        let landValue = 0;
        player.lands.forEach(land => {
            landValue += land.basePrice + (land.houseLevel * 1000);
        });
        return player.money + landValue;
    }

    renderLogs() {
        const logsContainer = document.getElementById('game-logs');
        logsContainer.innerHTML = `<h3>操作日志 (第 ${this.currentRoom.currentTurn} 回合)</h3>`;

        this.currentRoom.actionLogs.forEach(log => {
            const entry = document.createElement('div');
            entry.className = 'log-entry';
            entry.textContent = log;
            logsContainer.appendChild(entry);
        });

        logsContainer.scrollTop = logsContainer.scrollHeight;
    }

    updateActionButtons() {
        const currentPlayer = this.currentRoom.players[this.currentRoom.currentPlayerIndex];
        const isMyTurn = currentPlayer.username === this.currentUser.username;
        const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);

        if (!myPlayer) {
            console.error('找不到当前玩家');
            return;
        }

        const canAct = isMyTurn && !myPlayer.isBankrupt && !myPlayer.hasSurrendered && !myPlayer.isInJail;

        // 掷骰子按钮
        const rollDiceBtn = document.getElementById('roll-dice-btn');
        if (rollDiceBtn) {
            rollDiceBtn.disabled = !isMyTurn || myPlayer.isBankrupt || myPlayer.hasSurrendered || myPlayer.isInJail;
            rollDiceBtn.textContent = isMyTurn && !myPlayer.isInJail ? '🎲 掷骰子' : '⏸️ 等待中';
        }

        // 购买土地按钮 - 只有在无主之地才能购买
        const buyLandBtn = document.getElementById('buy-land-btn');
        if (buyLandBtn) {
            const currentCell = this.currentRoom.map.cells[myPlayer.position];
            const canBuyLand = canAct && currentCell.type === 'land' && !currentCell.owner;
            buyLandBtn.disabled = !canBuyLand;
        }

        // 盖房按钮 - 只有在自己的土地上才能盖房
        const buildHouseBtn = document.getElementById('build-house-btn');
        if (buildHouseBtn) {
            const currentCell = this.currentRoom.map.cells[myPlayer.position];
            const canBuildHouse = canAct && currentCell.type === 'land' &&
                                currentCell.owner === myPlayer.username;
            buildHouseBtn.disabled = !canBuildHouse;
        }

        // 使用道具按钮
        const useItemBtn = document.getElementById('use-item-btn');
        if (useItemBtn) {
            useItemBtn.disabled = !canAct || myPlayer.items.length === 0;
            useItemBtn.textContent = `🎒 使用道具 (${myPlayer.items.length})`;
        }

        // 使用技能按钮
        const useSkillBtn = document.getElementById('use-skill-btn');
        if (useSkillBtn) {
            // 技能在任何时候都可以使用（只要CD为0）
            useSkillBtn.disabled = myPlayer.skillCd > 0 || myPlayer.isBankrupt || myPlayer.hasSurrendered;
            useSkillBtn.textContent = myPlayer.skillCd > 0 ? `⚡ 技能 (CD:${myPlayer.skillCd})` : '⚡ 使用技能';
        }

        // 变卖房产按钮
        const sellLandBtn = document.getElementById('sell-land-btn');
        if (sellLandBtn) {
            sellLandBtn.disabled = !canAct || myPlayer.lands.length === 0;
        }

        // 结束回合按钮
        const endTurnBtn = document.getElementById('end-turn-btn');
        if (endTurnBtn) {
            endTurnBtn.disabled = !canAct;
        }

        // 投降按钮
        const surrenderBtn = document.getElementById('surrender-btn');
        if (surrenderBtn) {
            surrenderBtn.disabled = myPlayer.isBankrupt || myPlayer.hasSurrendered;
        }

        // 显示当前回合提示
        if (isMyTurn) {
            // 只有回合状态变化时才启动倒计时
            if (!this.isMyTurn) {
                this.showMessage(`轮到你了！当前回合: ${this.currentRoom.currentTurn}`, 'info');
                this.startTurnTimer();
                this.isMyTurn = true;
            }
        } else {
            // 回合状态变化，停止倒计时
            if (this.isMyTurn) {
                this.stopTurnTimer();
                this.isMyTurn = false;
            }
        }
    }

    startTurnTimer() {
        // 停止之前的倒计时
        this.stopTurnTimer();

        this.turnTimeLeft = 30;
        const timerElement = document.getElementById('turn-timer');
        if (timerElement) {
            timerElement.textContent = this.turnTimeLeft;
        }

        this.turnTimerInterval = setInterval(() => {
            this.turnTimeLeft--;
            if (timerElement) {
                timerElement.textContent = this.turnTimeLeft;
            }

            if (this.turnTimeLeft <= 0) {
                this.stopTurnTimer();
                // 倒计时结束，自动掷骰子
                if (this.currentRoom && this.currentRoom.status === 'PLAYING') {
                    const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);
                    const currentPlayer = this.currentRoom.players[this.currentRoom.currentPlayerIndex];
                    if (currentPlayer.username === this.currentUser.username) {
                        console.log('倒计时结束，自动掷骰子');
                        this.rollDice();
                    }
                }
            }
        }, 1000);
    }

    stopTurnTimer() {
        if (this.turnTimerInterval) {
            clearInterval(this.turnTimerInterval);
            this.turnTimerInterval = null;
        }
        // 重置倒计时显示
        const timerElement = document.getElementById('turn-timer');
        if (timerElement) {
            timerElement.textContent = '30';
        }
    }

    async rollDice() {
        try {
            const response = await fetch(`${this.apiBase}/game/roll-dice`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username: this.currentUser.username })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage(`掷出了 ${data.diceValue} 点！`);
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '掷骰子失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('掷骰子错误:', error);
        }
    }

    async buyLand() {
        const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);
        const cell = this.currentRoom.map.cells[myPlayer.position];

        try {
            const response = await fetch(`${this.apiBase}/game/buy-land`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    cellIndex: cell.index
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('购买土地成功！');
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '购买土地失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('购买土地错误:', error);
        }
    }

    async buildHouse() {
        const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);
        const cell = this.currentRoom.map.cells[myPlayer.position];

        try {
            const response = await fetch(`${this.apiBase}/game/build-house`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    cellIndex: cell.index
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('盖房成功！');
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '盖房失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('盖房错误:', error);
        }
    }

    showItemSelection() {
        console.log('showItemSelection 被调用');

        const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);
        if (!myPlayer) {
            console.error('找不到当前玩家');
            this.showMessage('找不到当前玩家');
            return;
        }

        console.log('当前玩家道具数量:', myPlayer.items.length);

        const itemList = document.getElementById('item-selection-list');
        if (!itemList) {
            console.error('找不到道具列表容器');
            return;
        }

        itemList.innerHTML = '';

        if (myPlayer.items.length === 0) {
            itemList.innerHTML = '<p>没有可用道具</p>';
        } else {
            myPlayer.items.forEach(item => {
                const div = document.createElement('div');
                div.className = 'selection-item';
                div.innerHTML = `<strong>${item.name}</strong>: ${item.description}`;
                div.style.cursor = 'pointer';

                // 检查道具是否需要目标
                const needsTarget = this.itemNeedsTarget(item.type);
                console.log(`道具 ${item.name} (type: ${item.type}) 需要目标:`, needsTarget);

                if (needsTarget) {
                    div.addEventListener('click', () => {
                        console.log('选择需要目标的道具:', item.name);
                        document.getElementById('item-modal').classList.remove('show');
                        this.showItemTargetSelection(item.id);
                    });
                } else {
                    div.addEventListener('click', () => {
                        console.log('选择道具:', item.name);
                        this.useItem(item.id);
                    });
                }

                itemList.appendChild(div);
            });
        }

        const modal = document.getElementById('item-modal');
        console.log('道具模态框:', modal);
        modal.classList.remove('hidden');
        modal.classList.add('show');
        console.log('道具模态框已显示');
    }

    itemNeedsTarget(itemType) {
        // 不需要目标的道具类型
        const noTargetItems = ['control_dice'];
        return !noTargetItems.includes(itemType);
    }

    showItemTargetSelection(itemId) {
        console.log('showItemTargetSelection 被调用, itemId:', itemId);

        const targetList = document.getElementById('skill-target-list');
        if (!targetList) {
            console.error('找不到目标列表元素');
            return;
        }

        targetList.innerHTML = '';

        let targetCount = 0;
        this.currentRoom.players.forEach(player => {
            if (!player.isBankrupt && !player.hasSurrendered && player.username !== this.currentUser.username) {
                const div = document.createElement('div');
                div.className = 'selection-item';
                div.innerHTML = `<strong>${player.username}</strong> - 金钱: ${player.money}`;
                div.style.cursor = 'pointer';
                div.addEventListener('click', () => this.useItem(itemId, player.username));
                targetList.appendChild(div);
                targetCount++;
            }
        });

        console.log('可用目标数量:', targetCount);

        if (targetCount === 0) {
            this.showMessage('没有可用的目标玩家');
            return;
        }

        const modal = document.getElementById('skill-target-modal');
        console.log('道具目标模态框:', modal);
        modal.classList.remove('hidden');
        modal.classList.add('show');
        console.log('道具目标模态框已显示');
    }

    async useItem(itemId, targetUsername = null) {
        document.getElementById('item-modal').classList.remove('show');
        document.getElementById('item-modal').classList.add('hidden');
        document.getElementById('skill-target-modal').classList.remove('show');
        document.getElementById('skill-target-modal').classList.add('hidden');

        try {
            const response = await fetch(`${this.apiBase}/game/use-item`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    itemId: itemId,
                    targetUsername: targetUsername
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('道具使用成功！');
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '道具使用失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('使用道具错误:', error);
        }
    }

    showSkillTargetSelection() {
        console.log('showSkillTargetSelection 被调用');

        const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);

        if (!myPlayer) {
            console.error('找不到当前玩家');
            this.showMessage('找不到当前玩家');
            return;
        }

        if (!myPlayer.character) {
            console.error('玩家没有选择角色');
            this.showMessage('没有选择角色');
            return;
        }

        const skillName = myPlayer.character.skill.name;
        console.log('技能名称:', skillName);

        const needsTarget = this.skillNeedsTarget(skillName);
        console.log('是否需要目标:', needsTarget);

        if (!needsTarget) {
            // 不需要目标的技能,直接使用
            console.log('技能不需要目标,直接使用');
            this.useSkill(null);
            return;
        }

        // 需要目标的技能,显示目标选择界面
        const targetList = document.getElementById('skill-target-list');
        if (!targetList) {
            console.error('找不到目标列表元素');
            return;
        }

        targetList.innerHTML = '';

        let targetCount = 0;
        this.currentRoom.players.forEach(player => {
            if (!player.isBankrupt && !player.hasSurrendered && player.username !== this.currentUser.username) {
                const div = document.createElement('div');
                div.className = 'selection-item';
                div.innerHTML = `<strong>${player.username}</strong> - 金钱: ${player.money}`;
                div.style.cursor = 'pointer';
                div.addEventListener('click', () => this.useSkill(player.username));
                targetList.appendChild(div);
                targetCount++;
            }
        });

        console.log('可用目标数量:', targetCount);

        if (targetCount === 0) {
            this.showMessage('没有可用的目标玩家');
            return;
        }

        const modal = document.getElementById('skill-target-modal');
        console.log('技能目标模态框:', modal);
        modal.classList.remove('hidden');
        modal.classList.add('show');
        console.log('技能目标模态框已显示');
    }

    skillNeedsTarget(skillName) {
        // 不需要目标的技能
        const noTargetSkills = ['房产原价售'];
        return !noTargetSkills.includes(skillName);
    }

    async useSkill(targetUsername) {
        document.getElementById('skill-target-modal').classList.remove('show');
        document.getElementById('skill-target-modal').classList.add('hidden');

        try {
            const response = await fetch(`${this.apiBase}/game/use-skill`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    targetUsername: targetUsername
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('技能使用成功！');
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '技能使用失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('使用技能错误:', error);
        }
    }

    async sellLand() {
        const myPlayer = this.currentRoom.players.find(p => p.username === this.currentUser.username);

        if (myPlayer.lands.length === 0) {
            this.showMessage('没有土地可变卖');
            return;
        }

        const land = myPlayer.lands[0];

        try {
            const response = await fetch(`${this.apiBase}/game/sell-land`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    username: this.currentUser.username,
                    cellIndex: land.cellIndex
                })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('变卖土地成功！');
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '变卖土地失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('变卖土地错误:', error);
        }
    }

    async surrender() {
        if (!confirm('确定要投降吗？')) {
            return;
        }

        try {
            const response = await fetch(`${this.apiBase}/game/surrender`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username: this.currentUser.username })
            });

            const data = await response.json();

            if (data.success) {
                this.showMessage('已投降');
                await this.refreshGame();
            } else {
                this.showMessage(data.message || '投降失败');
            }
        } catch (error) {
            this.showMessage('网络错误，请稍后重试');
            console.error('投降错误:', error);
        }
    }

    exitGame() {
        if (!confirm('确定要退出游戏吗？')) {
            return;
        }

        // 停止所有定时器
        this.stopGameRefresh();
        this.stopHeartbeat();
        this.stopTurnTimer();
        this.stopCharacterSelectionTimer();
        this.closeWebSocket();

        this.currentRoom = null;
        this.showMainPage();
    }

    async refreshGame() {
        try {
            const response = await fetch(`${this.apiBase}/game/room/${this.currentUser.username}`);
            if (response.ok) {
                const room = await response.json();
                this.currentRoom = room;
                this.renderGame();
            }
        } catch (error) {
            console.error('刷新游戏状态错误:', error);
        }
    }

    showGameEnd(room) {
        // 停止所有定时器
        this.stopGameRefresh();
        this.stopHeartbeat();
        this.stopTurnTimer();
        this.closeWebSocket();

        // 停止角色选择倒计时
        this.stopCharacterSelectionTimer();

        let message = '游戏结束！\n\n最终排名：\n';
        room.players
            .filter(p => !p.isBankrupt && !p.hasSurrendered)
            .sort((a, b) => this.calculateNetWorth(b) - this.calculateNetWorth(a))
            .forEach((player, index) => {
                message += `${index + 1}. ${player.username} - 身价: ${this.calculateNetWorth(player)}\n`;
            });

        alert(message);
        this.showMainPage();
    }

    showMessage(message) {
        const modal = document.getElementById('modal');
        document.getElementById('modal-title').textContent = '提示';
        document.getElementById('modal-body').textContent = message;
        modal.classList.remove('hidden');
        modal.classList.add('show');

        setTimeout(() => {
            modal.classList.remove('show');
            modal.classList.add('hidden');
        }, 3000);
    }
}

// 初始化游戏
console.log('开始初始化游戏应用');
const game = new RichmanGame();
console.log('游戏应用初始化完成');
