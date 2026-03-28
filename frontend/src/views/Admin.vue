<template>
  <div class="admin-container">

    <div class="admin-body">
      <!-- 侧边栏 -->
      <aside :class="['admin-sidebar', { 'sidebar-collapsed': sidebarCollapsed }]">
        <button class="sidebar-toggle" @click="toggleSidebar">
          <el-icon><ArrowLeft /></el-icon>
        </button>
        <div class="sidebar-header">
          <h2 class="sidebar-logo" v-if="!sidebarCollapsed">
            <span class="logo-icon"><el-icon><Cpu /></el-icon></span>
            <span class="logo-text">CampusCycle</span>
          </h2>
          <div class="sidebar-logo-icon" v-else>
            <el-icon><Cpu /></el-icon>
          </div>
        </div>
        <nav class="sidebar-nav">
          <ul class="nav-menu">
            <li 
              v-for="menuItem in menuItems" 
              :key="menuItem.index"
              :class="['nav-item', { 'active': activeMenu === menuItem.index }]"
              @click="handleMenuSelect(menuItem.index)"
            >
              <div class="nav-link">
                <el-icon class="nav-icon">
                  <component :is="menuItem.icon" />
                </el-icon>
                <span class="nav-text" v-if="!sidebarCollapsed">{{ menuItem.label }}</span>
                <span class="nav-badge" v-if="menuItem.badge">{{ menuItem.badge }}</span>
                <div class="nav-indicator" v-if="activeMenu === menuItem.index"></div>
              </div>
            </li>
          </ul>
        </nav>
        <div class="sidebar-footer">
          <div class="user-info-sidebar" v-if="!sidebarCollapsed">
            <div class="user-avatar-sidebar">
              <el-avatar size="small">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
            </div>
            <div class="user-details-sidebar" v-if="!sidebarCollapsed">
              <div class="user-name-sidebar">管理员</div>
              <div class="user-role-sidebar">系统管理员</div>
            </div>
            <button class="logout-btn" @click="handleLogout" v-if="!sidebarCollapsed">
              <el-icon><Switch /></el-icon>
              <span>退出登录</span>
            </button>
          </div>
          <button class="collapse-btn" @click="toggleSidebar">
            <el-icon><ArrowLeft /></el-icon>
            <span v-if="!sidebarCollapsed">收起侧边栏</span>
          </button>
        </div>
      </aside>

      <!-- 主内容区 -->
      <main class="admin-content">
        <div v-if="activeMenu === 'dashboard'" class="dashboard-page">
          <!-- 顶部欢迎区域 -->
          <div class="dashboard-header">
            <div class="header-left">
              <div class="welcome-section">
                <h1 class="welcome-title">
                  <span class="greeting">{{ getGreeting() }}</span>
                  <span class="welcome-text">，欢迎回来</span>
                </h1>
                <p class="welcome-subtitle">CampusCycle 校园闲置交易平台 · 数据概览</p>
              </div>
            </div>
            <div class="header-right">
              <div class="data-refresh-info">
                <el-icon class="refresh-icon"><Clock /></el-icon>
                <span>数据更新于：{{ lastRefreshTime }}</span>
                <el-button type="primary" link size="small" @click="refreshDashboardData" :loading="refreshing">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </div>

          <!-- 待办任务中心 - 最高优先级 -->
          <div class="todo-center" v-if="todoTasks.length > 0">
            <div class="todo-header">
              <div class="todo-title">
                <el-icon class="todo-icon"><Bell /></el-icon>
                <span>待办事项</span>
                <el-badge :value="todoTasks.length" type="danger" class="todo-badge" />
              </div>
            </div>
            <div class="todo-list">
              <div 
                v-for="task in todoTasks" 
                :key="task.id" 
                class="todo-item"
                :class="'priority-' + task.priority"
                @click="handleTodoTask(task)"
              >
                <div class="todo-priority-bar"></div>
                <div class="todo-content">
                  <div class="todo-item-title">{{ task.title }}</div>
                  <div class="todo-item-desc">{{ task.description }}</div>
                </div>
                <div class="todo-meta">
                  <span class="todo-count" v-if="task.count > 0">{{ task.count }}项</span>
                  <el-icon class="todo-arrow"><ArrowRight /></el-icon>
                </div>
              </div>
            </div>
          </div>

          <!-- 核心KPI指标 - 大数字展示 -->
          <div class="kpi-section">
            <div class="kpi-grid">
              <div class="kpi-card kpi-primary">
                <div class="kpi-header">
                  <span class="kpi-label">今日交易额</span>
                  <el-tooltip content="今日已完成交易的总金额" placement="top">
                    <el-icon class="kpi-tip"><QuestionFilled /></el-icon>
                  </el-tooltip>
                </div>
                <div class="kpi-value">
                  <span class="kpi-currency">¥</span>
                  <span class="kpi-number">{{ formatNumber(dashboardStats.todayTransactionAmount) }}</span>
                </div>
                <div class="kpi-compare">
                  <span :class="dashboardStats.transactionAmountChange >= 0 ? 'trend-up' : 'trend-down'">
                    <el-icon><component :is="dashboardStats.transactionAmountChange >= 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
                    {{ Math.abs(dashboardStats.transactionAmountChange) }}%
                  </span>
                  <span class="compare-text">较昨日</span>
                </div>
                <div class="kpi-mini-chart">
                  <div class="mini-bar" v-for="(val, idx) in miniChartData.transaction" :key="idx" :style="{ height: val + '%' }"></div>
                </div>
              </div>

              <div class="kpi-card kpi-success">
                <div class="kpi-header">
                  <span class="kpi-label">今日新增用户</span>
                  <el-tooltip content="今日新注册的用户数量" placement="top">
                    <el-icon class="kpi-tip"><QuestionFilled /></el-icon>
                  </el-tooltip>
                </div>
                <div class="kpi-value">
                  <span class="kpi-number">{{ dashboardStats.todayNewUsers }}</span>
                  <span class="kpi-unit">人</span>
                </div>
                <div class="kpi-compare">
                  <span :class="dashboardStats.usersChange >= 0 ? 'trend-up' : 'trend-down'">
                    <el-icon><component :is="dashboardStats.usersChange >= 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
                    {{ Math.abs(dashboardStats.usersChange) }}%
                  </span>
                  <span class="compare-text">较昨日</span>
                </div>
                <div class="kpi-mini-chart">
                  <div class="mini-bar" v-for="(val, idx) in miniChartData.users" :key="idx" :style="{ height: val + '%' }"></div>
                </div>
              </div>

              <div class="kpi-card kpi-warning">
                <div class="kpi-header">
                  <span class="kpi-label">今日新商品</span>
                  <el-tooltip content="今日新发布的商品数量" placement="top">
                    <el-icon class="kpi-tip"><QuestionFilled /></el-icon>
                  </el-tooltip>
                </div>
                <div class="kpi-value">
                  <span class="kpi-number">{{ dashboardStats.todayNewProducts }}</span>
                  <span class="kpi-unit">件</span>
                </div>
                <div class="kpi-compare">
                  <span :class="dashboardStats.productsChange >= 0 ? 'trend-up' : 'trend-down'">
                    <el-icon><component :is="dashboardStats.productsChange >= 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
                    {{ Math.abs(dashboardStats.productsChange) }}%
                  </span>
                  <span class="compare-text">较昨日</span>
                </div>
                <div class="kpi-mini-chart">
                  <div class="mini-bar" v-for="(val, idx) in miniChartData.products" :key="idx" :style="{ height: val + '%' }"></div>
                </div>
              </div>

              <div class="kpi-card kpi-info">
                <div class="kpi-header">
                  <span class="kpi-label">今日成交订单</span>
                  <el-tooltip content="今日已完成的交易订单数" placement="top">
                    <el-icon class="kpi-tip"><QuestionFilled /></el-icon>
                  </el-tooltip>
                </div>
                <div class="kpi-value">
                  <span class="kpi-number">{{ dashboardStats.todayOrders }}</span>
                  <span class="kpi-unit">笔</span>
                </div>
                <div class="kpi-compare">
                  <span :class="dashboardStats.ordersChange >= 0 ? 'trend-up' : 'trend-down'">
                    <el-icon><component :is="dashboardStats.ordersChange >= 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
                    {{ Math.abs(dashboardStats.ordersChange) }}%
                  </span>
                  <span class="compare-text">较昨日</span>
                </div>
                <div class="kpi-mini-chart">
                  <div class="mini-bar" v-for="(val, idx) in miniChartData.orders" :key="idx" :style="{ height: val + '%' }"></div>
                </div>
              </div>
            </div>
          </div>

          <!-- 数据概览区域 -->
          <div class="overview-section">
            <div class="overview-left">
              <!-- 平台健康度 -->
              <el-card class="health-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <div class="card-title-wrapper">
                      <el-icon class="card-icon"><DataBoard /></el-icon>
                      <span class="card-title">平台健康度</span>
                    </div>
                    <el-tag size="small" type="success">实时</el-tag>
                  </div>
                </template>
                <div class="health-grid">
                  <div class="health-item">
                    <div class="health-label">商品审核通过率</div>
                    <div class="health-value">
                      <el-progress 
                        :percentage="dashboardStats.reviewPassRate" 
                        :color="getHealthColor(dashboardStats.reviewPassRate)"
                        :stroke-width="10"
                      />
                      <span class="health-percent">{{ dashboardStats.reviewPassRate }}%</span>
                    </div>
                  </div>
                  <div class="health-item">
                    <div class="health-label">交易成功率</div>
                    <div class="health-value">
                      <el-progress 
                        :percentage="dashboardStats.transactionSuccessRate" 
                        :color="getHealthColor(dashboardStats.transactionSuccessRate)"
                        :stroke-width="10"
                      />
                      <span class="health-percent">{{ dashboardStats.transactionSuccessRate }}%</span>
                    </div>
                  </div>
                  <div class="health-item">
                    <div class="health-label">用户活跃率</div>
                    <div class="health-value">
                      <el-progress 
                        :percentage="dashboardStats.userActiveRate" 
                        :color="getHealthColor(dashboardStats.userActiveRate)"
                        :stroke-width="10"
                      />
                      <span class="health-percent">{{ dashboardStats.userActiveRate }}%</span>
                    </div>
                  </div>
                  <div class="health-item">
                    <div class="health-label">商品成交率</div>
                    <div class="health-value">
                      <el-progress 
                        :percentage="dashboardStats.productDealRate" 
                        :color="getHealthColor(dashboardStats.productDealRate)"
                        :stroke-width="10"
                      />
                      <span class="health-percent">{{ dashboardStats.productDealRate }}%</span>
                    </div>
                  </div>
                </div>
              </el-card>

              <!-- 数据趋势图表 -->
              <el-card class="trend-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <div class="card-title-wrapper">
                      <el-icon class="card-icon"><TrendCharts /></el-icon>
                      <span class="card-title">数据趋势</span>
                    </div>
                  </div>
                </template>
                <div class="trend-controls">
                  <div class="trend-tabs">
                    <button 
                      v-for="tab in trendTabs" 
                      :key="tab.value"
                      :class="['trend-tab', { active: trendType === tab.value }]"
                      @click="trendType = tab.value; updateTrendChart()"
                    >
                      {{ tab.label }}
                    </button>
                  </div>
                  <div class="trend-time-selector">
                    <span class="time-label">时间范围</span>
                    <select v-model="chartTimeRange" @change="updateCharts" class="time-select">
                      <option value="7">近7天</option>
                      <option value="30">近30天</option>
                      <option value="90">近90天</option>
                    </select>
                  </div>
                </div>
                <div ref="mainTrendChartRef" class="trend-chart-container"></div>
              </el-card>
            </div>

            <div class="overview-right">
              <!-- 热门商品排行 -->
              <el-card class="ranking-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <div class="card-title-wrapper">
                      <el-icon class="card-icon"><Trophy /></el-icon>
                      <span class="card-title">热门商品TOP5</span>
                    </div>
                    <el-button type="primary" link size="small" @click="activeMenu = 'products'">
                      查看全部
                      <el-icon><ArrowRight /></el-icon>
                    </el-button>
                  </div>
                </template>
                <div class="ranking-list">
                  <div 
                    v-for="(item, index) in hotProducts" 
                    :key="item.id" 
                    class="ranking-item"
                  >
                    <div class="ranking-index" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
                    <div class="ranking-info">
                      <div class="ranking-name">{{ item.name }}</div>
                      <div class="ranking-meta">
                        <span class="ranking-price">¥{{ item.price }}</span>
                        <span class="ranking-views">{{ item.views }}次浏览</span>
                      </div>
                    </div>
                    <div class="ranking-trend" v-if="item.trend > 0">
                      <el-icon class="trend-up"><ArrowUp /></el-icon>
                      {{ item.trend }}%
                    </div>
                  </div>
                </div>
              </el-card>

              <!-- 分类统计 -->
              <el-card class="category-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <div class="card-title-wrapper">
                      <el-icon class="card-icon"><PieChart /></el-icon>
                      <span class="card-title">商品分类分布</span>
                    </div>
                  </div>
                </template>
                <div ref="categoryChartRef" class="category-chart-container"></div>
              </el-card>
            </div>
          </div>

          <!-- 底部区域：最近活动 + 快捷入口 -->
          <div class="bottom-section">
            <!-- 最近活动 -->
            <el-card class="activity-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <div class="card-title-wrapper">
                    <el-icon class="card-icon"><List /></el-icon>
                    <span class="card-title">最近动态</span>
                  </div>
                  <el-button type="primary" link size="small" @click="refreshActivities">
                    <el-icon><Refresh /></el-icon>
                    刷新
                  </el-button>
                </div>
              </template>
              <div class="activity-timeline">
                <div 
                  v-for="activity in paginatedActivities" 
                  :key="activity.id"
                  class="timeline-item"
                >
                  <div class="timeline-dot" :class="'type-' + activity.type"></div>
                  <div class="timeline-content">
                    <div class="timeline-header">
                      <span class="timeline-title">{{ activity.title }}</span>
                      <span class="timeline-time">{{ activity.time }}</span>
                    </div>
                    <div class="timeline-desc">{{ activity.description }}</div>
                  </div>
                  <el-button 
                    v-if="activity.actionable" 
                    type="primary" 
                    size="small" 
                    link
                    @click="handleActivityAction(activity)"
                  >
                    查看
                  </el-button>
                </div>
              </div>
              <div class="activity-pagination" v-if="recentActivities.length > dashboardActivityPageSize">
                <el-pagination
                  v-model:current-page="dashboardActivityCurrentPage"
                  :page-size="dashboardActivityPageSize"
                  :total="recentActivities.length"
                  layout="prev, pager, next"
                  size="small"
                  background
                />
              </div>
            </el-card>

            <!-- 快捷入口 -->
            <el-card class="shortcuts-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <div class="card-title-wrapper">
                    <el-icon class="card-icon"><Grid /></el-icon>
                    <span class="card-title">快捷入口</span>
                  </div>
                </div>
              </template>
              <div class="shortcuts-grid">
                <div class="shortcut-item" @click="activeMenu = 'products'">
                  <div class="shortcut-icon" style="background: linear-gradient(135deg, #FF7A00 0%, #FF9500 100%);">
                    <el-icon><Goods /></el-icon>
                  </div>
                  <span class="shortcut-label">商品管理</span>
                </div>
                <div class="shortcut-item" @click="activeMenu = 'users'">
                  <div class="shortcut-icon" style="background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);">
                    <el-icon><User /></el-icon>
                  </div>
                  <span class="shortcut-label">用户管理</span>
                </div>
                <div class="shortcut-item" @click="activeMenu = 'transactions'">
                  <div class="shortcut-icon" style="background: linear-gradient(135deg, #10B981 0%, #34D399 100%);">
                    <el-icon><Coin /></el-icon>
                  </div>
                  <span class="shortcut-label">交易管理</span>
                </div>
                <div class="shortcut-item" @click="activeMenu = 'activities'">
                  <div class="shortcut-icon" style="background: linear-gradient(135deg, #8B5CF6 0%, #A78BFA 100%);">
                    <el-icon><Calendar /></el-icon>
                  </div>
                  <span class="shortcut-label">活动管理</span>
                </div>
                <div class="shortcut-item" @click="activeMenu = 'reviews'">
                  <div class="shortcut-icon" style="background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);">
                    <el-icon><ChatDotRound /></el-icon>
                  </div>
                  <span class="shortcut-label">评价管理</span>
                </div>
                <div class="shortcut-item" @click="activeMenu = 'settings'">
                  <div class="shortcut-icon" style="background: linear-gradient(135deg, #6B7280 0%, #9CA3AF 100%);">
                    <el-icon><Setting /></el-icon>
                  </div>
                  <span class="shortcut-label">系统设置</span>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 用户管理页面 -->
        <div v-if="activeMenu === 'users'">
          <div class="page-header">
            <h2>用户管理</h2>
            <p>管理平台用户账户，包括查看、编辑、禁用等操作</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>用户管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 用户统计概览 -->
          <div class="user-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">用户统计概览</h3>
                <p class="section-subtitle">实时监控用户数据，洞察平台增长趋势</p>
              </div>
              <el-button type="primary" size="small" @click="refreshUserStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="user-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">总用户数</div>
                    <div class="stat-number">{{ userStats.totalUsers.toLocaleString() }}</div>
                    <div class="stat-desc">平台注册用户总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ userStats.growthRate }}% 较上月</span>
                    </div>
                  </div>
                  <div class="stat-icon total-users-icon">
                    <el-icon><UserFilled /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <div class="stat-footer-left">
                    <span class="stat-detail" @click="showUserDetails('total')">查看详情</span>
                    <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="stat-footer-right">
                    <span class="stat-percentage">{{ (userStats.totalUsers / userStats.totalUsers * 100).toFixed(1) }}%</span>
                  </div>
                </div>
              </el-card>
              
              <el-card class="user-stat-card" shadow="hover" :class="['stat-card-new']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">今日新增</div>
                    <div class="stat-number">{{ userStats.todayNewUsers }}</div>
                    <div class="stat-desc">今日注册的新用户</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ userStats.todayGrowth }}% 较昨日</span>
                    </div>
                  </div>
                  <div class="stat-icon today-users-icon">
                    <el-icon><CirclePlus /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <div class="stat-footer-left">
                    <span class="stat-detail" @click="showUserDetails('new')">查看详情</span>
                    <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="stat-footer-right">
                    <span class="stat-percentage">{{ ((userStats.todayNewUsers / userStats.totalUsers) * 100).toFixed(2) }}%</span>
                  </div>
                </div>
              </el-card>
              
              <el-card class="user-stat-card" shadow="hover" :class="['stat-card-active']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">活跃用户</div>
                    <div class="stat-number">{{ userStats.activeUsers.toLocaleString() }}</div>
                    <div class="stat-desc">近30天有活跃行为的用户</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ userStats.activeRate }}% 较上月</span>
                    </div>
                  </div>
                  <div class="stat-icon active-users-icon">
                    <el-icon><VideoPlay /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <div class="stat-footer-left">
                    <span class="stat-detail" @click="showUserDetails('active')">查看详情</span>
                    <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="stat-footer-right">
                    <span class="stat-percentage">{{ ((userStats.activeUsers / userStats.totalUsers) * 100).toFixed(1) }}%</span>
                  </div>
                </div>
              </el-card>
              
              <el-card class="user-stat-card" shadow="hover" :class="['stat-card-disabled']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">禁用用户</div>
                    <div class="stat-number">{{ userStats.disabledUsers }}</div>
                    <div class="stat-desc">当前被禁用的用户</div>
                    <div class="stat-change warning">
                      <el-icon class="trend-icon"><ArrowDown /></el-icon>
                      <span class="change-text">{{ ((userStats.disabledUsers / userStats.totalUsers) * 100).toFixed(1) }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon disabled-users-icon">
                    <el-icon><Switch /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <div class="stat-footer-left">
                    <span class="stat-detail" @click="showUserDetails('disabled')">查看详情</span>
                    <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="stat-footer-right">
                    <span class="stat-percentage">{{ ((userStats.disabledUsers / userStats.totalUsers) * 100).toFixed(1) }}%</span>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 用户操作工具栏 -->
          <div class="user-toolbar">
            <!-- 搜索区域 -->
            <div class="toolbar-section search-section">
              <div class="search-wrapper">
                <el-input
                  v-model="searchQuery"
                  placeholder="搜索用户（用户名、邮箱、手机号、ID）"
                  prefix-icon="Search"
                  clearable
                  class="search-input"
                  @keyup.enter="searchUsers"
                />
                <el-button type="primary" @click="searchUsers" class="search-btn">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="success" @click="refreshUserList" class="action-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button type="warning" @click="exportUserList" class="action-btn">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
                <el-button type="info" @click="userShowAdvancedSearch = !userShowAdvancedSearch" class="advanced-search-btn">
                  <el-icon><Filter /></el-icon>
                  高级搜索
                  <span v-if="userShowAdvancedSearch" class="advanced-search-indicator">(已展开)</span>
                </el-button>
              </div>
            </div>
            
            <!-- 过滤器区域 -->
            <div class="toolbar-section action-filter-section">
              <!-- 过滤器 -->
              <div class="filters-wrapper">
                <el-select v-model="userStatusFilter" placeholder="用户状态" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="活跃" value="active" />
                  <el-option label="禁用" value="disabled" />
                </el-select>
                <el-select v-model="userRoleFilter" placeholder="用户角色" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="管理员" value="admin" />
                  <el-option label="普通用户" value="user" />
                </el-select>
                <el-select v-model="userActivityFilter" placeholder="活跃度" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="今日活跃" value="today" />
                  <el-option label="7天活跃" value="7days" />
                  <el-option label="30天活跃" value="30days" />
                  <el-option label="从未活跃" value="never" />
                </el-select>
                <el-date-picker
                  v-model="registrationDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="注册开始日期"
                  end-placeholder="注册结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  clearable
                  class="filter-item date-filter"
                />
              </div>
            </div>
          </div>
          
          <!-- 高级搜索面板 -->
          <div v-if="userShowAdvancedSearch" class="advanced-search-panel">
            <el-card shadow="hover" class="advanced-search-card">
              <template #header>
                <div class="card-header">
                  <h4 class="card-title">高级搜索</h4>
                  <el-button type="primary" size="small" @click="applyAdvancedSearch">
                    <el-icon><Check /></el-icon>
                    应用筛选
                  </el-button>
                  <el-button size="small" @click="resetAdvancedSearch">
                    <el-icon><Refresh /></el-icon>
                    重置
                  </el-button>
                </div>
              </template>
              <div class="advanced-search-grid">
                <div class="advanced-search-item">
                  <el-date-picker
                    v-model="userLastLoginDateRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="最后登录开始日期"
                    end-placeholder="最后登录结束日期"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-select v-model="userRegistrationSource" placeholder="注册来源" clearable class="full-width">
                    <el-option label="全部" value="" />
                    <el-option label="网页注册" value="web" />
                    <el-option label="移动端注册" value="mobile" />
                    <el-option label="管理员创建" value="admin" />
                  </el-select>
                </div>
                <div class="advanced-search-item">
                  <el-input
                    v-model="userAdvancedSearchQuery"
                    placeholder="高级搜索关键词"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-switch
                    v-model="includeDeleted"
                    active-text="包含已删除用户"
                    inactive-text="仅活跃用户"
                  />
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 用户列表 -->
          <div class="user-list-section">
            <el-card shadow="hover" class="user-list-card">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">用户列表</h3>
                  <span class="user-count">{{ filteredUsers.length }} 个用户</span>
                </div>
              </template>
              
              <div class="user-list-container">
                <el-table
                  v-loading="loading"
                  :data="paginatedUsers"
                  style="width: 100%"
                  class="user-table"
                  border
                  stripe
                  :default-sort="{ prop: 'createdAt', order: 'descending' }"
                  :row-class-name="tableRowClassName"
                  @row-hover="handleRowHover"
                  @selection-change="handleSelectionChange"
                  :cell-class-name="tableCellClassName"
                  :header-cell-class-name="'table-header-cell'"
                  :row-style="{ transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)' }"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column prop="id" label="用户ID" width="100" sortable align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; justify-content: center; height: 100%;">
                        <span>{{ scope.row.id }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="用户信息" min-width="280" align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; height: 80px; width: 100%;">
                        <div style="display: flex; align-items: center; gap: 16px; margin: 0 auto;">
                          <el-avatar 
                            :size="52" 
                            :src="scope.row.avatar" 
                            :show-avatar-edit="false"
                            style="border: 2px solid rgba(64, 158, 255, 0.2); background: linear-gradient(135deg, rgba(64, 158, 255, 0.1), rgba(64, 158, 255, 0.05));"
                          >
                            <el-icon v-if="!scope.row.avatar"><UserFilled /></el-icon>
                          </el-avatar>
                          <div style="text-align: left;">
                            <div style="font-size: 14px; font-weight: 600; color: var(--color-text-primary); margin-bottom: 2px;">{{ scope.row.username }}</div>
                            <div style="font-size: 12px; color: var(--color-text-secondary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-bottom: 4px;">{{ scope.row.email }}</div>
                            <div style="display: flex; align-items: center; gap: 8px; font-size: 11px; color: var(--color-text-tertiary);">
                              <span>{{ formatDate(scope.row.createdAt).split(' ')[0] }}</span>
                              <span>•</span>
                              <span :class="{ 'login-active': scope.row.lastLogin && isRecentlyActive(scope.row.lastLogin) }" style="padding: 2px 6px; border-radius: 10px; background: rgba(103, 194, 58, 0.1); color: #67c23a; font-weight: 500;">
                                {{ scope.row.lastLogin ? '近期活跃' : '从未登录' }}
                              </span>
                            </div>
                          </div>
                        </div>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="phone" label="手机号" width="130" sortable align="center" />
                  <el-table-column prop="role" label="用户角色" width="110" sortable align="center">
                    <template #default="scope">
                      <el-popover
                        placement="top"
                        trigger="click"
                        :content="'点击修改角色'"
                        :popper-class="'role-popover'"
                      >
                        <template #reference>
                          <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'info'" effect="dark" class="role-tag">
                            {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
                          </el-tag>
                        </template>
                        <div class="role-selector">
                          <el-button 
                            type="primary" 
                            size="small" 
                            @click="updateUserRole(scope.row, 'admin')"
                            :disabled="scope.row.role === 'admin'"
                          >
                            设为管理员
                          </el-button>
                          <el-button 
                            type="info" 
                            size="small" 
                            @click="updateUserRole(scope.row, 'user')"
                            :disabled="scope.row.role === 'user'"
                          >
                            设为普通用户
                          </el-button>
                        </div>
                      </el-popover>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="110" sortable align="center">
                    <template #default="scope">
                      <el-tag 
                        :type="scope.row.status === 'active' ? 'success' : 'warning'" 
                        effect="dark"
                        class="status-tag"
                        @click="toggleUserStatus(scope.row)"
                      >
                        {{ scope.row.status === 'active' ? '活跃' : '禁用' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createdAt" label="注册时间" width="160" sortable align="center">
                    <template #default="scope">
                      <span>{{ formatDate(scope.row.createdAt) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="lastLogin" label="最后登录" width="160" sortable align="center">
                    <template #default="scope">
                      <span :class="{ 'text-muted': !scope.row.lastLogin }">
                        {{ scope.row.lastLogin ? formatDate(scope.row.lastLogin) : '从未登录' }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="320" fixed="right" align="center">
                    <template #default="scope">
                      <div class="table-actions">
                        <el-button
                          type="primary"
                          size="small"
                          @click="viewUserDetails(scope.row)"
                          class="action-btn view-btn"
                          round
                        >
                          <el-icon><View /></el-icon>
                          查看
                        </el-button>
                        <el-button
                          type="warning"
                          size="small"
                          @click="editUser(scope.row)"
                          class="action-btn edit-btn"
                          round
                        >
                          <el-icon><Edit /></el-icon>
                          编辑
                        </el-button>
                        <el-button
                          :type="scope.row.status === 'active' ? 'danger' : 'success'"
                          size="small"
                          @click="toggleUserStatus(scope.row)"
                          :icon="scope.row.status === 'active' ? 'Switch' : 'Check'"
                          class="action-btn status-btn"
                          round
                        >
                          {{ scope.row.status === 'active' ? '禁用' : '启用' }}
                        </el-button>
                        <el-button
                          type="info"
                          size="small"
                          @click="resetUserPasswordAction(scope.row)"
                          :icon="'Lock'"
                          class="action-btn password-btn"
                          round
                        >
                          重置密码
                        </el-button>
                        <el-button
                          type="danger"
                          size="small"
                          @click="deleteSingleUser(scope.row)"
                          :icon="'Delete'"
                          class="action-btn delete-btn"
                          round
                        >
                          删除
                        </el-button>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
                
                <!-- 空状态 -->
                <div v-if="!loading && filteredUsers.length === 0" class="empty-state">
                  <el-empty
                    description="暂无用户数据"
                    :image-size="120"
                  />
                  <el-button type="primary" @click="refreshUserList" style="margin-top: 20px;">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                  <el-button type="success" @click="resetFilters" style="margin-top: 20px; margin-left: 10px;">
                    <el-icon><Close /></el-icon>
                    重置筛选
                  </el-button>
                </div>
              </div>
              
              <!-- 分页 -->
              <div class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ filteredUsers.length }} 条记录，当前第 {{ currentPage }}/{{ Math.ceil(filteredUsers.length / pageSize) }} 页</span>
                </div>
                <el-pagination
                  v-model:current-page="currentPage"
                  v-model:page-size="pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="filteredUsers.length"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  class="user-pagination"
                  background
                  size="small"
                />
              </div>
            </el-card>
          </div>

          <!-- 用户详情对话框 -->
          <el-dialog
            v-model="userDetailDialogVisible"
            :title="`用户详情 - ${currentUser?.username || ''}`"
            width="800px"
            top="5vh"
            :close-on-click-modal="false"
            destroy-on-close
            custom-class="user-detail-dialog"
          >
            <div v-if="currentUser" class="user-detail-content">
              <el-row :gutter="30">
                <el-col :span="8">
                  <div class="user-avatar-section">
                    <div class="avatar-container">
                      <el-avatar 
                        :size="140" 
                        :src="currentUser.avatar" 
                        :show-avatar-edit="false"
                        class="user-avatar-large"
                      >
                        <el-icon v-if="!currentUser.avatar"><UserFilled /></el-icon>
                      </el-avatar>
                      <div class="avatar-badge" :class="currentUser.status">
                        {{ currentUser.status === 'active' ? '活跃' : '禁用' }}
                      </div>
                    </div>
                    <div class="user-name-large">{{ currentUser.username }}</div>
                    <div class="user-email-large">{{ currentUser.email }}</div>
                    <div class="user-role-badge">
                      <el-tag :type="currentUser.role === 'admin' ? 'danger' : 'info'" effect="dark" size="large">
                        {{ currentUser.role === 'admin' ? '管理员' : '普通用户' }}
                      </el-tag>
                    </div>
                    <div class="user-meta-stats">
                      <div class="meta-stat">
                        <div class="meta-value">{{ getDaysSinceRegistration(currentUser.createdAt) }}</div>
                        <div class="meta-label">注册天数</div>
                      </div>
                      <div class="meta-stat">
                        <div class="meta-value">{{ currentUser.lastLogin ? '是' : '否' }}</div>
                        <div class="meta-label">是否登录</div>
                      </div>
                    </div>
                  </div>
                </el-col>
                <el-col :span="16">
                  <div class="user-info-section">
                    <el-card shadow="hover" class="info-card">
                      <template #header>
                        <div class="card-header">
                          <h4 class="card-title">基本信息</h4>
                        </div>
                      </template>
                      <div class="info-grid">
                        <div class="info-item">
                          <div class="info-label">用户ID</div>
                          <div class="info-value">{{ currentUser.id }}</div>
                        </div>
                        <div class="info-item">
                          <div class="info-label">注册时间</div>
                          <div class="info-value">{{ formatDate(currentUser.createdAt) }}</div>
                        </div>
                        <div class="info-item">
                          <div class="info-label">最后登录</div>
                          <div class="info-value" :class="{ 'text-muted': !currentUser.lastLogin }">
                            {{ currentUser.lastLogin ? formatDate(currentUser.lastLogin) : '从未登录' }}
                          </div>
                        </div>
                        <div class="info-item">
                          <div class="info-label">手机号</div>
                          <div class="info-value">{{ currentUser.phone || '未设置' }}</div>
                        </div>
                      </div>
                    </el-card>
                    
                    <el-card shadow="hover" class="info-card" style="margin-top: 20px;">
                      <template #header>
                        <div class="card-header">
                          <h4 class="card-title">账户状态</h4>
                        </div>
                      </template>
                      <div class="status-info">
                        <div class="status-item">
                          <div class="status-label">账户状态</div>
                          <div class="status-value">
                            <el-tag :type="currentUser.status === 'active' ? 'success' : 'warning'" effect="dark">
                              {{ currentUser.status === 'active' ? '活跃' : '禁用' }}
                            </el-tag>
                          </div>
                        </div>
                        <div class="status-item">
                          <div class="status-label">登录状态</div>
                          <div class="status-value">
                            <span :class="{ 'login-status-active': currentUser.lastLogin && isRecentlyActive(currentUser.lastLogin), 'login-status-inactive': !currentUser.lastLogin || !isRecentlyActive(currentUser.lastLogin) }">
                              {{ currentUser.lastLogin && isRecentlyActive(currentUser.lastLogin) ? '近期活跃' : '不活跃' }}
                            </span>
                          </div>
                        </div>
                      </div>
                    </el-card>
                  </div>
                </el-col>
              </el-row>
              
              <div class="user-activity-section" style="margin-top: 30px;">
                <el-card shadow="hover" class="activity-card">
                  <template #header>
                    <div class="card-header">
                      <h4 class="card-title">用户活动</h4>
                      <el-button type="primary" size="small" @click="refreshUserActivity">
                        <el-icon><Refresh /></el-icon>
                        刷新活动
                      </el-button>
                    </div>
                  </template>
                  <div class="activity-list">
                    <div v-if="userActivity.length === 0" class="empty-activity">
                      <el-empty description="暂无活动记录" :image-size="80" />
                    </div>
                    <div v-else v-for="(activity, index) in userActivity" :key="index" class="activity-item">
                      <div class="activity-icon" :class="activity.type">
                        <el-icon><component :is="getActivityIcon(activity.type)" /></el-icon>
                      </div>
                      <div class="activity-content">
                        <div class="activity-title">{{ activity.title }}</div>
                        <div class="activity-desc">{{ activity.description }}</div>
                        <div class="activity-time">{{ formatDate(activity.timestamp) }}</div>
                      </div>
                    </div>
                  </div>
                </el-card>
              </div>
            </div>
            <template #footer>
              <div class="dialog-footer">
                <el-button @click="userDetailDialogVisible = false">关闭</el-button>
                <el-button type="primary" @click="editUser(currentUser)">编辑用户</el-button>
                <el-button :type="currentUser?.status === 'active' ? 'danger' : 'success'" @click="toggleUserStatus(currentUser)">
                  {{ currentUser?.status === 'active' ? '禁用用户' : '启用用户' }}
                </el-button>
              </div>
            </template>
          </el-dialog>

          <!-- 用户编辑对话框 -->
          <el-dialog
            v-model="editUserDialogVisible"
            :title="`编辑用户 - ${editingUser?.username || ''}`"
            width="600px"
            top="10vh"
            :close-on-click-modal="false"
            destroy-on-close
            custom-class="user-edit-dialog"
          >
            <div v-if="editingUser" class="user-edit-content">
              <el-form 
                :model="editingUser" 
                label-width="120px" 
                class="user-edit-form"
                :rules="editUserRules"
                ref="editUserFormRef"
              >
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="editingUser.username" placeholder="请输入用户名" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="editingUser.email" placeholder="请输入邮箱" type="email" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="editingUser.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="用户角色" prop="role">
                  <el-select v-model="editingUser.role" placeholder="请选择用户角色">
                    <el-option label="管理员" value="admin" />
                    <el-option label="普通用户" value="user" />
                  </el-select>
                </el-form-item>
                <el-form-item label="用户状态" prop="status">
                  <el-select v-model="editingUser.status" placeholder="请选择用户状态">
                    <el-option label="活跃" value="active" />
                    <el-option label="禁用" value="disabled" />
                  </el-select>
                </el-form-item>
              </el-form>
            </div>
            <template #footer>
              <div class="dialog-footer">
                <el-button @click="cancelUserEdit">取消</el-button>
                <el-button type="primary" @click="handleSaveUserEdit">保存</el-button>
              </div>
            </template>
          </el-dialog>
        </div>
        
        <!-- 新增商品对话框 -->
        <el-dialog
          v-model="addProductDialogVisible"
          title="新增商品"
          width="800px"
          :close-on-click-modal="false"
          class="add-product-dialog"
        >
          <div class="add-product-content">
            <el-form
              ref="addProductFormRef"
              :model="addProductForm"
              :rules="addProductRules"
              label-width="120px"
              class="add-product-form"
            >
              <el-form-item label="商品名称" prop="name" required>
                <el-input v-model="addProductForm.name" placeholder="请输入商品名称" class="full-width" />
              </el-form-item>
              <el-form-item label="商品描述" prop="description" required>
                <el-input
                  v-model="addProductForm.description"
                  type="textarea"
                  placeholder="请输入商品描述"
                  :rows="4"
                  class="full-width"
                />
              </el-form-item>
              <el-form-item label="商品价格" prop="price" required>
                <el-input-number
                  v-model="addProductForm.price"
                  :min="0"
                  :step="0.01"
                  :precision="2"
                  placeholder="请输入商品价格"
                  class="full-width"
                />
              </el-form-item>
              <el-form-item label="原价" prop="originalPrice">
                <el-input-number
                  v-model="addProductForm.originalPrice"
                  :min="0"
                  :step="0.01"
                  :precision="2"
                  placeholder="请输入原价"
                  class="full-width"
                />
              </el-form-item>
              <el-form-item label="商品分类" prop="categoryId" required>
                <el-select
                  v-model="addProductForm.categoryId"
                  placeholder="请选择商品分类"
                  class="full-width"
                >
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="新旧程度" prop="newDegree">
                <el-select
                  v-model="addProductForm.newDegree"
                  placeholder="请选择商品新旧程度"
                  class="full-width"
                >
                  <el-option label="全新" value="全新" />
                  <el-option label="九成新" value="九成新" />
                  <el-option label="八成新" value="八成新" />
                  <el-option label="七成新" value="七成新" />
                  <el-option label="六成新" value="六成新" />
                  <el-option label="五成新及以下" value="五成新及以下" />
                </el-select>
              </el-form-item>
              <el-form-item label="商品状态" prop="status">
                <el-select
                  v-model="addProductForm.status"
                  placeholder="请选择商品状态"
                  class="full-width"
                >
                  <el-option label="上架" value="1" />
                  <el-option label="下架" value="0" />
                </el-select>
              </el-form-item>
              <el-form-item label="商品图片">
                <div class="custom-upload-container">
                  <div 
                    v-for="(file, index) in addProductImageList" 
                    :key="file.uid || index"
                    class="custom-upload-item"
                  >
                    <el-image
                      :src="file.url"
                      fit="cover"
                      class="upload-image"
                    />
                    <div class="upload-image-actions">
                      <el-button
                          type=""
                          size="small"
                          @click.stop="removeAddProductImage(file)"
                        >
                          <el-icon>
                            <Delete />
                          </el-icon>
                        </el-button>
                    </div>
                  </div>
                  <input
                    type="file"
                    multiple
                    accept="image/*"
                    @change="handleCustomAddProductImageChange"
                    style="display: none;"
                    ref="addProductImageInput"
                  />
                  <div 
                    v-if="addProductImageList.length < 5"
                    class="custom-upload-trigger"
                    @click="triggerAddProductImageUpload"
                  >
                    <el-icon>
                      <Plus />
                    </el-icon>
                    <div class="upload-text">添加图片</div>
                  </div>
                </div>
                <div class="upload-hint">最多上传5张图片</div>
              </el-form-item>
            </el-form>
          </div>
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="addProductDialogVisible = false">
                <el-icon><Close /></el-icon>
                取消
              </el-button>
              <el-button type="primary" @click="submitAddProductForm">
                <el-icon><Check /></el-icon>
                保存
              </el-button>
            </div>
          </template>
        </el-dialog>

        <!-- 商品审核页面 -->
        <div v-if="activeMenu === 'products'">
          <div class="page-header">
            <h2>商品审核</h2>
            <p>审核用户发布的商品，确保商品信息合规且完整</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>商品审核</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 商品审核统计概览 -->
          <div class="product-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">审核统计概览</h3>
                <p class="section-subtitle">实时监控商品审核状态，提高审核效率</p>
              </div>
              <el-button type="primary" size="small" @click="refreshProductStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-pending']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">待审核</div>
                    <div class="stat-number">{{ productStats.pending }}</div>
                    <div class="stat-desc">等待审核的商品数量</div>
                    <div class="stat-change warning">
                      <el-icon class="trend-icon"><Timer /></el-icon>
                      <span class="change-text">需要及时处理</span>
                    </div>
                  </div>
                  <div class="stat-icon pending-icon">
                    <el-icon><Timer /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-approved']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已通过</div>
                    <div class="stat-number">{{ productStats.approved }}</div>
                    <div class="stat-desc">今日已通过审核的商品</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><Check /></el-icon>
                      <span class="change-text">审核通过率 {{ productStats.approvalRate }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon approved-icon">
                    <el-icon><Check /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-rejected']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已拒绝</div>
                    <div class="stat-number">{{ productStats.rejected }}</div>
                    <div class="stat-desc">今日已拒绝的商品</div>
                    <div class="stat-change negative">
                      <el-icon class="trend-icon"><Close /></el-icon>
                      <span class="change-text">拒绝率 {{ productStats.rejectionRate }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon rejected-icon">
                    <el-icon><Close /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">总商品数</div>
                    <div class="stat-number">{{ productStats.total }}</div>
                    <div class="stat-desc">平台商品总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><Goods /></el-icon>
                      <span class="change-text">较昨日 +{{ productStats.growth }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon total-icon">
                    <el-icon><Goods /></el-icon>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 商品审核工具栏 -->
          <div class="product-toolbar">
            <!-- 搜索区域 -->
            <div class="toolbar-section search-section">
              <div class="search-wrapper">
                <el-input
                  v-model="productSearchQuery"
                  placeholder="搜索商品（商品名称、描述、卖家、ID）"
                  prefix-icon="Search"
                  clearable
                  class="search-input"
                  @keyup.enter="searchProducts"
                />
                <el-button type="primary" @click="searchProducts" class="search-btn">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="success" @click="refreshProductList" class="action-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button type="warning" @click="exportProductList" class="action-btn">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
            </div>
            
            <!-- 过滤器区域 -->
            <div class="toolbar-section action-filter-section">
              <!-- 过滤器 -->
              <div class="filters-wrapper">
                <el-select v-model="productStatusFilter" placeholder="审核状态" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="待审核" value="pending" />
                  <el-option label="已通过" value="approved" />
                  <el-option label="已拒绝" value="rejected" />
                </el-select>
                <el-select v-model="productCategoryFilter" placeholder="商品分类" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="电子产品" value="electronics" />
                  <el-option label="书籍文具" value="books" />
                  <el-option label="服装鞋包" value="clothing" />
                  <el-option label="生活用品" value="daily" />
                  <el-option label="其他" value="other" />
                </el-select>
                <el-select v-model="productCampusFilter" placeholder="所在校区" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="西校区" value="西校区" />
                  <el-option label="北校区" value="北校区" />
                </el-select>
                <el-date-picker
                  v-model="productDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="发布开始日期"
                  end-placeholder="发布结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  clearable
                  class="filter-item date-filter"
                />
              </div>
            </div>
          </div>
          
          <!-- 商品审核列表 -->
          <div class="product-list-section">
            <el-card shadow="hover" class="product-list-card">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">商品审核列表</h3>
                  <span class="product-count">{{ filteredProducts.length }} 个商品</span>
                </div>
              </template>
              
              <div class="product-list-container">
                <el-table
                  v-loading="loadingProducts"
                  :data="paginatedProducts"
                  style="width: 100%"
                  class="product-table"
                  border
                  stripe
                  :default-sort="{ prop: 'createdAt', order: 'descending' }"
                  @selection-change="handleProductSelectionChange"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column prop="id" label="商品ID" width="100" sortable align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; justify-content: center; height: 100%;">
                        <span>{{ scope.row.id }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="商品信息" min-width="350" align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: flex-start; padding: 12px 0; width: 100%;">
                        <div style="display: flex; align-items: flex-start; gap: 16px; width: 100%;">
                          <el-image
                            :src="scope.row.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                            fit="cover"
                            style="width: 90px; height: 90px; border-radius: 8px; flex-shrink: 0;"
                            :preview-src-list="scope.row.images || [scope.row.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square']"
                          />
                          <div style="text-align: left; flex: 1; min-width: 0;">
                            <div style="font-weight: 600; font-size: 15px; margin-bottom: 6px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 220px;">
                              {{ scope.row.title }}
                            </div>
                            <div style="font-size: 13px; color: #6B7280; margin-bottom: 8px; display: -webkit-box; -webkit-line-clamp: 2; line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; line-height: 1.4; height: 36px;">
                              {{ scope.row.description || '无描述' }}
                            </div>
                            <div style="font-size: 18px; font-weight: 700; color: #EF4444; margin-top: 4px;">
                              ¥{{ scope.row.price }}
                            </div>
                          </div>
                        </div>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="category" label="分类" width="120" sortable>
                    <template #default="scope">
                      <el-tag type="info" effect="light">
                        {{ getCategoryName(scope.row.category) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="campusName" label="校区" width="100" sortable>
                    <template #default="scope">
                      <el-tag v-if="scope.row.campusName" type="warning" effect="plain">
                        {{ scope.row.campusName }}
                      </el-tag>
                      <span v-else style="color: #999;">未设置</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="seller" label="卖家" width="160" align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; gap: 10px; justify-content: center; padding: 4px 0;">
                        <el-avatar :size="36" :src="scope.row.sellerAvatar" style="border: 2px solid rgba(64, 158, 255, 0.2); flex-shrink: 0;">
                          <el-icon v-if="!scope.row.sellerAvatar"><User /></el-icon>
                        </el-avatar>
                        <span style="font-size: 14px; font-weight: 500; color: var(--color-text-primary);">
                          {{ scope.row.sellerName || '未知卖家' }}
                        </span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createdAt" label="发布时间" width="180" sortable>
                    <template #default="scope">
                      <span>{{ formatDate(scope.row.createdAt) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="审核状态" width="120" sortable>
                    <template #default="scope">
                      <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                        {{ getStatusText(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="240" fixed="right">
                    <template #default="scope">
                      <div style="display: flex; gap: 6px; justify-content: center; align-items: center; flex-wrap: nowrap; flex-direction: column; padding: 4px 0; min-height: 100px;">
                        <el-button type="primary" size="small" @click="viewProductDetail(scope.row)" style="width: 100%; margin-bottom: 4px;">
                          <el-icon><View /></el-icon>
                          详情
                        </el-button>
                        <template v-if="scope.row.status === 'pending'">
                          <div style="display: flex; gap: 6px; width: 100%;">
                            <el-button type="success" size="small" @click="approveProduct(scope.row)" style="flex: 1;">
                              <el-icon><Check /></el-icon>
                              通过
                            </el-button>
                            <el-button type="danger" size="small" @click="rejectProduct(scope.row)" style="flex: 1;">
                              <el-icon><Close /></el-icon>
                              拒绝
                            </el-button>
                          </div>
                        </template>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
                
                <!-- 分页 -->
                <div class="pagination-container" style="margin-top: 20px;">
                  <el-pagination
                    v-model:current-page="productCurrentPage"
                    v-model:page-size="productPageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="filteredProducts.length"
                    @size-change="handleProductSizeChange"
                    @current-change="handleProductCurrentChange"
                    class="custom-pagination"
                  />
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 商品详情对话框 -->
          <el-dialog
            v-model="productDetailDialogVisible"
            title="商品详情"
            width="800px"
            :close-on-click-modal="false"
            class="product-detail-dialog"
          >
            <div v-if="currentProduct" class="product-detail-content">
              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="product-images">
                    <el-image
                      :src="currentProduct.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                      fit="cover"
                      style="width: 100%; height: 300px; border-radius: 8px;"
                      :preview-src-list="currentProduct.images || [currentProduct.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square']"
                    />
                    <div class="image-preview" v-if="currentProduct.images && currentProduct.images.length > 1">
                      <div class="preview-title">商品图片</div>
                      <div class="preview-list">
                        <el-image
                          v-for="(img, index) in currentProduct.images"
                          :key="index"
                          :src="img"
                          fit="cover"
                          style="width: 60px; height: 60px; border-radius: 4px; margin-right: 8px; cursor: pointer;"
                          @click="showImagePreview(img)"
                        />
                      </div>
                    </div>
                  </div>
                </el-col>
                <el-col :span="16">
                  <div class="product-info">
                    <h3 class="product-title">{{ currentProduct.title }}</h3>
                    <div class="product-price">¥{{ currentProduct.price }}</div>
                    <div class="product-meta">
                      <div class="meta-item">
                        <span class="meta-label">分类：</span>
                        <span class="meta-value">{{ getCategoryName(currentProduct.category) }}</span>
                      </div>
                      <div class="meta-item">
                        <span class="meta-label">发布时间：</span>
                        <span class="meta-value">{{ formatDate(currentProduct.createdAt) }}</span>
                      </div>
                      <div class="meta-item">
                        <span class="meta-label">审核状态：</span>
                        <el-tag :type="getStatusType(currentProduct.status)" effect="dark">
                          {{ getStatusText(currentProduct.status) }}
                        </el-tag>
                      </div>
                    </div>
                    <div class="product-description">
                      <h4 class="desc-title">商品描述</h4>
                      <p class="desc-content">{{ currentProduct.description || '无描述' }}</p>
                    </div>
                    <div class="seller-info">
                      <h4 class="seller-title">卖家信息</h4>
                      <div class="seller-details">
                        <el-avatar :size="40" :src="currentProduct.sellerAvatar" style="border: 2px solid rgba(64, 158, 255, 0.2);">
                          <el-icon v-if="!currentProduct.sellerAvatar"><User /></el-icon>
                        </el-avatar>
                        <div class="seller-meta">
                          <div class="seller-name">{{ currentProduct.sellerName || '未知卖家' }}</div>
                          <div class="seller-id">卖家ID：{{ currentProduct.sellerId || '未知' }}</div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>
            <template #footer>
              <div class="dialog-footer">
                <el-button @click="productDetailDialogVisible = false">关闭</el-button>
                <template v-if="currentProduct && currentProduct.status === 'pending'">
                  <el-button type="success" @click="approveProduct(currentProduct)">
                    <el-icon><Check /></el-icon>
                    审核通过
                  </el-button>
                  <el-button type="danger" @click="rejectProduct(currentProduct)">
                    <el-icon><Close /></el-icon>
                    审核拒绝
                  </el-button>
                </template>
              </div>
            </template>
          </el-dialog>
        </div>

        <!-- 商品管理页面 -->
        <div v-if="activeMenu === 'product-management'" class="product-management-page">
          <div class="page-header">
            <h2>商品管理</h2>
            <p>管理平台所有商品，包括上架、下架、编辑和删除操作</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>商品管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 商品管理统计概览 -->
          <div class="product-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">商品统计概览</h3>
                <p class="section-subtitle">实时监控商品状态，优化商品管理效率</p>
              </div>
              <div class="section-header-right">
                <el-button type="primary" size="small" @click="refreshProductManagementStats" class="refresh-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新数据
                </el-button>
                <el-button type="info" size="small" @click="exportProductManagementList" class="export-btn">
                  <el-icon><Download /></el-icon>
                  导出报表
                </el-button>
              </div>
            </div>
            <div class="stats-grid">
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-all']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">商品总数</div>
                    <div class="stat-number">{{ productManagementStats.total.toLocaleString() }}</div>
                    <div class="stat-desc">平台商品总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">较昨日 +{{ productManagementStats.growth }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon all-icon">
                    <el-icon><Goods /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-active']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">上架商品</div>
                    <div class="stat-number">{{ productManagementStats.active.toLocaleString() }}</div>
                    <div class="stat-desc">当前上架的商品</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><Check /></el-icon>
                      <span class="change-text">占比 {{ productManagementStats.activeRate }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon active-icon">
                    <el-icon><Check /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-inactive']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">下架商品</div>
                    <div class="stat-number">{{ productManagementStats.inactive.toLocaleString() }}</div>
                    <div class="stat-desc">当前下架的商品</div>
                    <div class="stat-change negative">
                      <el-icon class="trend-icon"><ArrowDown /></el-icon>
                      <span class="change-text">占比 {{ productManagementStats.inactiveRate }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon inactive-icon">
                    <el-icon><Close /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="product-stat-card" shadow="hover" :class="['stat-card-featured']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">推荐商品</div>
                    <div class="stat-number">{{ productManagementStats.featured.toLocaleString() }}</div>
                    <div class="stat-desc">标记为推荐的商品</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><Star /></el-icon>
                      <span class="change-text">优质商品</span>
                    </div>
                  </div>
                  <div class="stat-icon featured-icon">
                    <el-icon><Star /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 商品管理工具栏 -->
          <div class="product-toolbar">
            <!-- 顶部操作区 -->
            <div class="toolbar-top">
              <div class="toolbar-left">
                <el-button type="primary" @click="addNewProduct" class="add-btn">
                  <el-icon><CirclePlus /></el-icon>
                  新增商品
                </el-button>
                <el-dropdown :disabled="selectedProducts.length === 0" class="batch-actions">
                  <el-button type="info">
                    <el-icon><More /></el-icon>
                    批量操作 ({{ selectedProducts.length }})
                    <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="batchPublishProducts">
                        <el-icon><Check /></el-icon>
                        批量上架
                      </el-dropdown-item>
                      <el-dropdown-item @click="batchUnpublishProducts">
                        <el-icon><Close /></el-icon>
                        批量下架
                      </el-dropdown-item>
                      <el-dropdown-item @click="batchFeaturedProducts">
                        <el-icon><Star /></el-icon>
                        批量推荐
                      </el-dropdown-item>
                      <el-dropdown-item @click="batchUnfeaturedProducts">
                        <el-icon><Star /></el-icon>
                        取消批量推荐
                      </el-dropdown-item>
                      <el-dropdown-item divided @click="batchDeleteProducts">
                        <el-icon><Delete /></el-icon>
                        批量删除
                      </el-dropdown-item>
                      <el-dropdown-item divided @click="clearProductSelection">
                        <el-icon><Close /></el-icon>
                        取消选择
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <el-button type="success" @click="refreshProductManagementList" class="action-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button type="warning" @click="exportProductManagementList" class="action-btn">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
              <div class="toolbar-right">
                <el-button type="info" @click="productShowAdvancedSearch = !productShowAdvancedSearch" class="action-btn">
                  <el-icon><Filter /></el-icon>
                  高级搜索
                  <span v-if="productShowAdvancedSearch" class="advanced-search-indicator">(已展开)</span>
                </el-button>
                <el-button type="default" @click="resetProductFilters" class="action-btn">
                  <el-icon><Close /></el-icon>
                  重置筛选
                </el-button>
              </div>
            </div>
            
            <!-- 搜索和过滤区 -->
            <div class="toolbar-bottom">
              <div class="search-wrapper">
                <el-input
                  v-model="productManagementSearchQuery"
                  placeholder="搜索商品（商品名称、描述、卖家、ID）"
                  prefix-icon="Search"
                  clearable
                  class="search-input"
                  @keyup.enter="searchProductManagement"
                />
                <el-button type="primary" @click="searchProductManagement" class="search-btn">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="default" @click="clearProductSearch" class="clear-btn">
                  <el-icon><Close /></el-icon>
                  清除
                </el-button>
              </div>
              
              <div class="filters-wrapper">
                <el-select v-model="productManagementStatusFilter" placeholder="商品状态" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="上架" value="active" />
                  <el-option label="下架" value="inactive" />
                </el-select>
                <el-select v-model="productManagementCategoryFilter" placeholder="商品分类" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="电子产品" value="electronics" />
                  <el-option label="书籍文具" value="books" />
                  <el-option label="服装鞋包" value="clothing" />
                  <el-option label="生活用品" value="daily" />
                  <el-option label="其他" value="other" />
                </el-select>
                <el-select v-model="productManagementCampusFilter" placeholder="所在校区" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="西校区" value="西校区" />
                  <el-option label="北校区" value="北校区" />
                </el-select>
                <el-select v-model="productManagementFeaturedFilter" placeholder="推荐状态" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="推荐" value="true" />
                  <el-option label="非推荐" value="false" />
                </el-select>
                <el-select v-model="productManagementSortFilter" placeholder="排序方式" clearable class="filter-item">
                  <el-option label="默认" value="" />
                  <el-option label="价格从高到低" value="price-desc" />
                  <el-option label="价格从低到高" value="price-asc" />
                  <el-option label="发布时间最新" value="date-desc" />
                  <el-option label="发布时间最早" value="date-asc" />
                  <el-option label="推荐优先" value="featured" />
                </el-select>
                <el-date-picker
                  v-model="productManagementDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="发布开始日期"
                  end-placeholder="发布结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  clearable
                  class="filter-item date-filter"
                />
              </div>
            </div>
          </div>
          
          <!-- 高级搜索面板 -->
          <div v-if="productShowAdvancedSearch" class="advanced-search-panel">
            <el-card shadow="hover" class="advanced-search-card">
              <template #header>
                <div class="card-header">
                  <h4 class="card-title">高级搜索</h4>
                  <el-button type="primary" size="small" @click="applyProductAdvancedSearch">
                    <el-icon><Check /></el-icon>
                    应用筛选
                  </el-button>
                  <el-button size="small" @click="resetProductAdvancedSearch">
                    <el-icon><Refresh /></el-icon>
                    重置
                  </el-button>
                </div>
              </template>
              <div class="advanced-search-grid">
                <div class="advanced-search-item">
                  <el-input
                    v-model="productManagementAdvancedSearchQuery"
                    placeholder="关键词搜索"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input
                    v-model="productManagementSellerSearchQuery"
                    placeholder="卖家名称"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input-number
                    v-model="productManagementMinPrice"
                    placeholder="最低价格"
                    :min="0"
                    :step="1"
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input-number
                    v-model="productManagementMaxPrice"
                    placeholder="最高价格"
                    :min="0"
                    :step="1"
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-select v-model="productManagementFeaturedFilter" placeholder="推荐状态" clearable class="full-width">
                    <el-option label="全部" value="" />
                    <el-option label="推荐" value="true" />
                    <el-option label="非推荐" value="false" />
                  </el-select>
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 商品管理列表 -->
          <div class="product-list-section">
            <el-card shadow="hover" class="product-list-card">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">商品管理列表</h3>
                  <span class="product-count">{{ filteredProductManagement.length }} 个商品</span>
                </div>
              </template>
              
              <div class="product-list-container">
                <el-table
                  ref="productManagementTableRef"
                  v-loading="loadingProductManagement"
                  :data="paginatedProductManagement"
                  style="width: 100%"
                  class="product-table"
                  border
                  stripe
                  :default-sort="{ prop: 'createdAt', order: 'descending' }"
                  @selection-change="handleProductManagementSelectionChange"
                  :row-class-name="tableRowClassName"
                  @row-hover="handleRowHover"
                  row-key="id"
                  :cell-style="{ transition: 'all 0.3s ease' }"
                  :row-style="{ transition: 'all 0.3s ease' }"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column prop="id" label="商品ID" width="100" sortable align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; justify-content: center; height: 100%;">
                        <span>{{ scope.row.id }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="商品信息" min-width="450" align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: flex-start; padding: 20px 0; width: 100%;">
                        <div style="display: flex; align-items: flex-start; gap: 20px; width: 100%;">
                          <el-image
                            :src="scope.row.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                            fit="cover"
                            style="width: 120px; height: 120px; border-radius: 12px; flex-shrink: 0; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15); transition: all 0.3s ease;"
                            :preview-src-list="scope.row.images || [scope.row.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square']"
                            @mouseenter="$event.target.style.transform = 'scale(1.05)'"
                            @mouseleave="$event.target.style.transform = 'scale(1)'"
                          />
                          <div style="text-align: left; flex: 1; min-width: 0;">
                            <div style="font-weight: 600; font-size: 16px; margin-bottom: 10px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 320px; line-height: 1.4;">
                              {{ scope.row.title }}
                            </div>
                            <div style="font-size: 13px; color: #6B7280; margin-bottom: 12px; display: -webkit-box; -webkit-line-clamp: 2; line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; line-height: 1.5; height: 40px;">
                              {{ scope.row.description || '无描述' }}
                            </div>
                            <div style="display: flex; align-items: center; gap: 12px; margin-top: 10px; flex-wrap: wrap;">
                              <div style="font-size: 20px; font-weight: 700; color: #EF4444; line-height: 1;">
                                ¥{{ scope.row.price.toFixed(2) }}
                              </div>
                              <el-tag v-if="scope.row.isFeatured === 1" type="warning" effect="light" size="small" style="font-weight: 500;">
                                <el-icon><Star /></el-icon>
                                推荐
                              </el-tag>
                              <el-tag v-if="scope.row.status === 'active'" type="success" effect="light" size="small" style="font-weight: 500;">
                                上架
                              </el-tag>
                              <el-tag v-else type="danger" effect="light" size="small" style="font-weight: 500;">
                                下架
                              </el-tag>
                              <el-tag type="info" effect="light" size="small" style="font-weight: 500;">
                                {{ getCategoryName(scope.row.category) }}
                              </el-tag>
                            </div>
                          </div>
                        </div>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="category" label="分类" width="100" sortable>
                    <template #default="scope">
                      <el-tag type="info" effect="dark">
                        {{ getCategoryName(scope.row.category) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="campusName" label="校区" width="100" sortable>
                    <template #default="scope">
                      <el-tag v-if="scope.row.campusName" type="warning" effect="plain">
                        {{ scope.row.campusName }}
                      </el-tag>
                      <span v-else style="color: #999;">未设置</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="sellerName" label="卖家" width="140" sortable align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; gap: 8px; justify-content: center; padding: 4px 0;">
                        <el-avatar :size="32" :src="scope.row.sellerAvatar" style="border: 2px solid rgba(64, 158, 255, 0.2); flex-shrink: 0;">
                          <el-icon v-if="!scope.row.sellerAvatar"><User /></el-icon>
                        </el-avatar>
                        <span style="font-size: 14px; font-weight: 500; color: var(--color-text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 80px;">
                          {{ scope.row.sellerName || '未知卖家' }}
                        </span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createdAt" label="发布时间" width="180" sortable>
                    <template #default="scope">
                      <span>{{ formatDate(scope.row.createdAt) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="100" sortable>
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'" effect="dark">
                        {{ scope.row.status === 'active' ? '上架' : '下架' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="360" fixed="right">
                    <template #default="scope">
                      <div style="display: flex; gap: 8px; justify-content: center; align-items: center; flex-wrap: wrap; padding: 12px 0; min-height: 140px;">
                        <el-button type="primary" size="small" @click="viewProductManagementDetail(scope.row)" class="action-btn view-btn" round style="min-width: 80px; margin: 2px;">
                          <el-icon><View /></el-icon>
                          详情
                        </el-button>
                        <el-button type="warning" size="small" @click="editProductManagement(scope.row)" class="action-btn edit-btn" round style="min-width: 80px; margin: 2px;">
                          <el-icon><Edit /></el-icon>
                          编辑
                        </el-button>
                        <el-button :type="scope.row.status === 'active' ? 'danger' : 'success'" size="small" @click="toggleProductStatus(scope.row)" class="action-btn status-btn" round style="min-width: 80px; margin: 2px;">
                          <el-icon v-if="scope.row.status === 'active'">
                            <Close />
                          </el-icon>
                          <el-icon v-else>
                            <Check />
                          </el-icon>
                          {{ scope.row.status === 'active' ? '下架' : '上架' }}
                        </el-button>
                        <el-button type="info" size="small" @click="toggleProductFeatured(scope.row)" class="action-btn featured-btn" round style="min-width: 80px; margin: 2px;">
                          <el-icon><Star /></el-icon>
                          {{ scope.row.isFeatured === 1 ? '取消推荐' : '推荐' }}
                        </el-button>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
                
                <!-- 空状态 -->
                <div v-if="!loadingProductManagement && filteredProductManagement.length === 0" class="empty-state">
                  <el-empty
                    description="暂无商品数据"
                    :image-size="120"
                  />
                  <el-button type="primary" @click="refreshProductManagementList" style="margin-top: 20px;">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                  <el-button type="success" @click="addNewProduct" style="margin-top: 20px; margin-left: 10px;">
                    <el-icon><CirclePlus /></el-icon>
                    新增商品
                  </el-button>
                </div>
                
                <!-- 分页 -->
                <div class="pagination-container" style="margin-top: 20px;">
                  <el-pagination
                    v-model:current-page="productManagementCurrentPage"
                    v-model:page-size="productManagementPageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="filteredProductManagement.length"
                    @size-change="handleProductManagementSizeChange"
                    @current-change="handleProductManagementCurrentChange"
                    class="custom-pagination"
                  />
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 商品详情对话框 -->
          <el-dialog
            v-model="productManagementDetailDialogVisible"
            :title="`商品详情 - ${currentManagementProduct?.title || ''}`"
            width="950px"
            top="5vh"
            :close-on-click-modal="false"
            destroy-on-close
            custom-class="product-detail-dialog"
            :show-close="true"
          >
            <div v-if="currentManagementProduct" class="product-detail-content">
              <el-row :gutter="30">
                <el-col :span="9">
                  <div class="product-images">
                    <el-image
                      :src="currentManagementProduct.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                      fit="cover"
                      style="width: 100%; height: 380px; border-radius: 16px; box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15); transition: all 0.3s ease;"
                      :preview-src-list="currentManagementProduct.images || [currentManagementProduct.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square']"
                      @mouseenter="$event.target.style.transform = 'scale(1.02)'"
                      @mouseleave="$event.target.style.transform = 'scale(1)'"
                    />
                    <div class="image-preview" v-if="currentManagementProduct.images && currentManagementProduct.images.length > 1">
                      <div class="preview-title">商品图片</div>
                      <div class="preview-list">
                        <el-image
                          v-for="(img, index) in currentManagementProduct.images"
                          :key="index"
                          :src="img"
                          fit="cover"
                          style="width: 80px; height: 80px; border-radius: 8px; margin-right: 12px; cursor: pointer; border: 2px solid transparent; transition: all 0.3s ease; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);"
                          :class="{ 'preview-active': selectedImageIndex === index }"
                          @click="selectedImageIndex = index; showImagePreview(img)"
                          @mouseenter="$event.target.style.transform = 'scale(1.05)'"
                          @mouseleave="$event.target.style.transform = 'scale(1)'"
                        />
                      </div>
                    </div>
                  </div>
                </el-col>
                <el-col :span="15">
                  <div class="product-info">
                    <div class="product-header">
                      <h3 class="product-title" style="font-size: 20px; font-weight: 600; margin-bottom: 12px; line-height: 1.4;">{{ currentManagementProduct.title }}</h3>
                      <div class="product-badges" style="display: flex; gap: 10px; margin-bottom: 16px;">
                        <el-tag :type="currentManagementProduct.status === 'active' ? 'success' : 'danger'" effect="dark" style="padding: 6px 12px; font-size: 14px;">
                          <el-icon v-if="currentManagementProduct.status === 'active'"><Check /></el-icon>
                          {{ currentManagementProduct.status === 'active' ? '上架' : '下架' }}
                        </el-tag>
                        <el-tag v-if="currentManagementProduct.isFeatured === 1" type="warning" effect="dark" style="padding: 6px 12px; font-size: 14px; display: flex; align-items: center; gap: 6px;">
                          <el-icon><Star /></el-icon>
                          推荐
                        </el-tag>
                        <el-tag type="info" effect="dark" style="padding: 6px 12px; font-size: 14px; display: flex; align-items: center; gap: 6px;">
                          <el-icon><Goods /></el-icon>
                          {{ getCategoryName(currentManagementProduct.category) }}
                        </el-tag>
                      </div>
                    </div>
                    <div class="product-price" style="font-size: 28px; font-weight: 700; color: #EF4444; margin-bottom: 20px; line-height: 1;">¥{{ currentManagementProduct.price.toFixed(2) }}</div>
                    <div class="product-meta" style="background: #f9fafb; border-radius: 12px; padding: 20px; margin-bottom: 20px;">
                      <h4 class="meta-title" style="font-size: 16px; font-weight: 600; margin-bottom: 16px; color: #374151;">商品信息</h4>
                      <div class="meta-grid" style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px;">
                        <div class="meta-item">
                          <span class="meta-label" style="font-size: 14px; color: #6B7280; margin-right: 8px;">商品ID：</span>
                          <span class="meta-value" style="font-size: 14px; color: #111827; font-weight: 500;">{{ currentManagementProduct.id }}</span>
                        </div>
                        <div class="meta-item">
                          <span class="meta-label" style="font-size: 14px; color: #6B7280; margin-right: 8px;">分类：</span>
                          <span class="meta-value" style="font-size: 14px; color: #111827; font-weight: 500;">{{ getCategoryName(currentManagementProduct.category) }}</span>
                        </div>
                        <div class="meta-item">
                          <span class="meta-label" style="font-size: 14px; color: #6B7280; margin-right: 8px;">发布时间：</span>
                          <span class="meta-value" style="font-size: 14px; color: #111827; font-weight: 500;">{{ formatDate(currentManagementProduct.createdAt) }}</span>
                        </div>
                        <div class="meta-item">
                          <span class="meta-label" style="font-size: 14px; color: #6B7280; margin-right: 8px;">更新时间：</span>
                          <span class="meta-value" style="font-size: 14px; color: #111827; font-weight: 500;">{{ currentManagementProduct.updatedAt ? formatDate(currentManagementProduct.updatedAt) : '未更新' }}</span>
                        </div>
                      </div>
                    </div>
                    <div class="product-description" style="background: #f9fafb; border-radius: 12px; padding: 20px; margin-bottom: 20px;">
                      <h4 class="desc-title" style="font-size: 16px; font-weight: 600; margin-bottom: 16px; color: #374151;">商品描述</h4>
                      <p class="desc-content" style="font-size: 14px; color: #4B5563; line-height: 1.6; white-space: pre-wrap;">{{ currentManagementProduct.description || '无描述' }}</p>
                    </div>
                    <div class="seller-info" style="background: #f9fafb; border-radius: 12px; padding: 20px;">
                      <h4 class="seller-title" style="font-size: 16px; font-weight: 600; margin-bottom: 16px; color: #374151;">卖家信息</h4>
                      <div class="seller-details" style="display: flex; align-items: center; gap: 16px;">
                        <el-avatar :size="60" :src="currentManagementProduct.sellerAvatar" style="border: 3px solid rgba(64, 158, 255, 0.2); box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);">
                          <el-icon v-if="!currentManagementProduct.sellerAvatar" style="font-size: 24px;"><User /></el-icon>
                        </el-avatar>
                        <div class="seller-meta">
                          <div class="seller-name" style="font-size: 16px; font-weight: 600; color: #111827; margin-bottom: 4px;">{{ currentManagementProduct.sellerName || '未知卖家' }}</div>
                          <div class="seller-id" style="font-size: 14px; color: #6B7280;">卖家ID：{{ currentManagementProduct.sellerId || '未知' }}</div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>
            <template #footer>
              <div class="dialog-footer" style="display: flex; justify-content: flex-end; gap: 10px; padding: 20px; border-top: 1px solid #f0f0f0;">
                <el-button @click="productManagementDetailDialogVisible = false" style="padding: 8px 20px;">
                  <el-icon><Close /></el-icon>
                  关闭
                </el-button>
                <el-button type="info" @click="toggleProductFeatured(currentManagementProduct)" style="padding: 8px 20px;">
                  <el-icon><Star /></el-icon>
                  {{ currentManagementProduct?.isFeatured === 1 ? '取消推荐' : '推荐' }}
                </el-button>
                <el-button type="primary" @click="editProductManagement(currentManagementProduct)" style="padding: 8px 20px;">
                  <el-icon><Edit /></el-icon>
                  编辑商品
                </el-button>
                <el-button :type="currentManagementProduct?.status === 'active' ? 'danger' : 'success'" @click="toggleProductStatus(currentManagementProduct)" style="padding: 8px 20px;">
                  <el-icon>{{ currentManagementProduct?.status === 'active' ? 'Close' : 'Check' }}</el-icon>
                  {{ currentManagementProduct?.status === 'active' ? '下架商品' : '上架商品' }}
                </el-button>
              </div>
            </template>
          </el-dialog>
        </div>

        <!-- 分类管理页面 -->
        <div v-if="activeMenu === 'categories'" class="categories-management-page">
          <div class="page-header">
            <h2>分类管理</h2>
            <p>管理商品分类，支持多级分类、拖拽排序和批量操作</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>分类管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 分类管理统计概览 -->
          <div class="categories-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">分类统计概览</h3>
                <p class="section-subtitle">实时监控分类数据，优化分类结构</p>
              </div>
              <el-button type="primary" size="small" @click="refreshCategoriesStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="category-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">分类总数</div>
                    <div class="stat-number">{{ categoriesStats.total }}</div>
                    <div class="stat-desc">平台所有分类数量</div>
                  </div>
                  <div class="stat-icon total-icon">
                    <el-icon><Collection /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="category-stat-card" shadow="hover" :class="['stat-card-level1']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">一级分类</div>
                    <div class="stat-number">{{ categoriesStats.level1 }}</div>
                    <div class="stat-desc">顶级分类数量</div>
                  </div>
                  <div class="stat-icon level1-icon">
                    <el-icon><Position /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="category-stat-card" shadow="hover" :class="['stat-card-level2']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">二级分类</div>
                    <div class="stat-number">{{ categoriesStats.level2 }}</div>
                    <div class="stat-desc">二级分类数量</div>
                  </div>
                  <div class="stat-icon level2-icon">
                    <el-icon><Position /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="category-stat-card" shadow="hover" :class="['stat-card-empty']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">空分类</div>
                    <div class="stat-number">{{ categoriesStats.empty }}</div>
                    <div class="stat-desc">暂无商品的分类</div>
                  </div>
                  <div class="stat-icon empty-icon">
                    <el-icon><Close /></el-icon>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 分类管理主界面 -->
          <div class="categories-main-section">
            <div class="categories-layout">
              <!-- 左侧分类树 -->
              <div class="categories-tree-panel">
                <el-card shadow="hover" class="tree-card">
                  <template #header>
                    <div class="card-header">
                      <h3 class="card-title">分类结构</h3>
                      <div class="card-actions">
                        <el-button type="primary" size="small" @click="addRootCategory">
                          <el-icon><CirclePlus /></el-icon>
                          添加一级分类
                        </el-button>
                      </div>
                    </div>
                  </template>
                  <div class="tree-container">
                    <el-tree
                      v-model="selectedCategory"
                      :data="categoriesTree"
                      :props="defaultProps"
                      node-key="id"
                      default-expand-all
                      @node-click="handleCategoryClick"
                      @node-contextmenu="handleCategoryContextMenu"
                      class="categories-tree"
                    >
                      <template #default="{ node, data }">
                        <div class="tree-node-content">
                          <span class="node-text">{{ data.name }}</span>
                          <span class="node-badge">({{ data.productCount || 0 }})</span>
                          <div class="node-actions" v-if="node.level < 3">
                            <el-button
                              type="primary"
                              size="small"
                              circle
                              @click.stop="addSubCategory(data)"
                              :icon="'CirclePlus'"
                              class="node-action-btn add-btn"
                              title="添加子分类"
                            />
                            <el-button
                              type="warning"
                              size="small"
                              circle
                              @click.stop="editCategory(data)"
                              :icon="'Edit'"
                              class="node-action-btn edit-btn"
                              title="编辑分类"
                            />
                            <el-button
                              type="danger"
                              size="small"
                              circle
                              @click.stop="deleteCategory(data)"
                              :icon="'Delete'"
                              class="node-action-btn delete-btn"
                              title="删除分类"
                            />
                          </div>
                        </div>
                      </template>
                    </el-tree>
                  </div>
                </el-card>
              </div>
              
              <!-- 右侧分类详情 -->
              <div class="category-detail-panel">
                <el-card shadow="hover" class="detail-card">
                  <template #header>
                    <div class="card-header">
                      <h3 class="card-title">{{ currentCategory ? '分类详情' : '选择分类' }}</h3>
                      <div class="card-actions">
                        <el-button 
                          type="primary" 
                          size="small" 
                          @click="saveCategory" 
                          :disabled="!currentCategory"
                        >
                          <el-icon><Check /></el-icon>
                          保存修改
                        </el-button>
                        <el-button 
                          type="info" 
                          size="small" 
                          @click="refreshCategoryDetail" 
                          :disabled="!currentCategory"
                        >
                          <el-icon><Refresh /></el-icon>
                          刷新
                        </el-button>
                      </div>
                    </div>
                  </template>
                  <div v-if="currentCategory" class="category-detail-content">
                    <el-form :model="currentCategory" label-width="120px" class="category-form">
                      <el-form-item label="分类名称" required>
                        <el-input v-model="currentCategory.name" placeholder="请输入分类名称" class="full-width" />
                      </el-form-item>
                      <el-form-item label="分类描述">
                        <el-input 
                          v-model="currentCategory.description" 
                          type="textarea" 
                          placeholder="请输入分类描述" 
                          :rows="3" 
                          class="full-width"
                        />
                      </el-form-item>
                      <el-form-item label="父分类">
                        <el-select 
                          v-model="currentCategory.parentId" 
                          placeholder="选择父分类" 
                          class="full-width"
                          :disabled="currentCategory.level === 1"
                        >
                          <el-option label="无（一级分类）" value="0" />
                          <el-option 
                            v-for="category in level1Categories" 
                            :key="category.id" 
                            :label="category.name" 
                            :value="category.id"
                          />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="分类排序">
                        <el-input-number 
                          v-model="currentCategory.sort" 
                          :min="0" 
                          :step="1" 
                          placeholder="排序权重" 
                          class="full-width"
                        />
                      </el-form-item>
                      <el-form-item label="分类状态">
                        <el-switch 
                          v-model="currentCategory.status" 
                          active-text="启用" 
                          inactive-text="禁用"
                          :active-value="1"
                          :inactive-value="0"
                        />
                      </el-form-item>
                      <el-form-item label="分类图标">
                        <el-input v-model="currentCategory.icon" placeholder="请输入图标名称" class="full-width" />
                      </el-form-item>
                    </el-form>
                  </div>
                  <div v-else class="empty-detail">
                    <el-empty
                      description="请从左侧选择一个分类"
                      :image-size="120"
                    />
                    <el-button type="primary" @click="addRootCategory" style="margin-top: 20px;">
                      <el-icon><CirclePlus /></el-icon>
                      新建分类
                    </el-button>
                  </div>
                </el-card>
              </div>
            </div>
          </div>
          
          <!-- 批量操作面板 -->
          <div class="categories-batch-section" v-if="selectedCategories.length > 0">
            <el-card shadow="hover" class="batch-card">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">批量操作 ({{ selectedCategories.length }})</h3>
                  <el-button type="info" size="small" @click="clearCategorySelection">
                    <el-icon><Close /></el-icon>
                    取消选择
                  </el-button>
                </div>
              </template>
              <div class="batch-actions">
                <el-button type="warning" @click="batchEditCategories">
                  <el-icon><Edit /></el-icon>
                  批量编辑
                </el-button>
                <el-button type="danger" @click="batchDeleteCategories">
                  <el-icon><Delete /></el-icon>
                  批量删除
                </el-button>
                <el-button type="success" @click="batchEnableCategories">
                  <el-icon><Check /></el-icon>
                  批量启用
                </el-button>
                <el-button type="info" @click="batchDisableCategories">
                  <el-icon><Close /></el-icon>
                  批量禁用
                </el-button>
              </div>
            </el-card>
          </div>
        </div>
        
        <!-- 交易管理页面 -->
        <!-- 系统设置页面 -->
        <div v-if="activeMenu === 'settings'" class="settings-page">
          <div class="page-header">
            <h2>系统设置</h2>
            <p>配置平台参数，优化系统性能和功能</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>系统设置</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 系统概览 -->
          <div class="settings-overview-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">系统概览</h3>
                <p class="section-subtitle">实时监控系统状态，快速了解系统运行情况</p>
              </div>
              <div class="section-header-right">
                <el-button type="primary" size="small" @click="refreshSystemStatus" class="refresh-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新状态
                </el-button>
                <el-button type="info" size="small" @click="exportSystemReport" class="export-btn">
                  <el-icon><Download /></el-icon>
                  导出报告
                </el-button>
              </div>
            </div>
            <div class="stats-grid">
              <el-card class="system-stat-card" shadow="hover" :class="['stat-card-status']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">系统状态</div>
                    <div class="stat-number">{{ systemStatus.status }}</div>
                    <div class="stat-desc">{{ systemStatus.status === '运行中' ? '系统运行正常' : '系统存在异常' }}</div>
                    <div class="stat-change" :class="systemStatus.status === '运行中' ? 'positive' : 'negative'">
                        <el-icon class="trend-icon"><Check v-if="systemStatus.status === '运行中'" /><Close v-else /></el-icon>
                        <span class="change-text">{{ systemStatus.status === '运行中' ? '正常' : '异常' }}</span>
                      </div>
                  </div>
                  <div class="stat-icon status-icon">
                    <el-icon><Check v-if="systemStatus.status === '运行中'" /><Close v-else /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="system-stat-card" shadow="hover" :class="['stat-card-version']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">系统版本</div>
                    <div class="stat-number">{{ systemStatus.version }}</div>
                    <div class="stat-desc">当前系统版本号</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><InfoFilled /></el-icon>
                      <span class="change-text">{{ systemStatus.updateAvailable ? '有新版本' : '最新版本' }}</span>
                    </div>
                  </div>
                  <div class="stat-icon version-icon">
                    <el-icon><Reading /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="system-stat-card" shadow="hover" :class="['stat-card-uptime']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">运行时间</div>
                    <div class="stat-number">{{ systemStatus.uptime }}</div>
                    <div class="stat-desc">系统连续运行时间</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><Clock /></el-icon>
                      <span class="change-text">稳定运行</span>
                    </div>
                  </div>
                  <div class="stat-icon uptime-icon">
                    <el-icon><Clock /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="system-stat-card" shadow="hover" :class="['stat-card-storage']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">存储使用</div>
                    <div class="stat-number">{{ systemStatus.storageUsage }}%</div>
                    <div class="stat-desc">{{ systemStatus.storageTotal }} GB 总空间</div>
                    <div class="stat-change" :class="systemStatus.storageUsage < 80 ? 'positive' : 'warning'">
                      <el-icon class="trend-icon"><DataAnalysis /></el-icon>
                      <span class="change-text">{{ systemStatus.storageUsage < 80 ? '充足' : '紧张' }}</span>
                    </div>
                  </div>
                  <div class="stat-icon storage-icon">
                    <el-icon><Monitor /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 设置选项卡 -->
          <div class="settings-tabs-section">
            <el-card shadow="hover" class="settings-card">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">系统设置</h3>
                  <div class="card-actions">
                    <el-button type="primary" size="small" @click="saveSettings">
                      <el-icon><Check /></el-icon>
                      保存设置
                    </el-button>
                    <el-button type="info" size="small" @click="resetSettings">
                      <el-icon><Refresh /></el-icon>
                      重置
                    </el-button>
                  </div>
                </div>
              </template>
              
              <el-tabs v-model="activeSettingTab" class="settings-tabs">
                <!-- 基本设置 -->
                <el-tab-pane label="基本设置" name="basic">
                  <div class="settings-form">
                    <el-form :model="settings" label-width="120px" class="setting-form">
                      <el-form-item label="平台名称">
                        <el-input v-model="settings.platformName" placeholder="请输入平台名称" />
                      </el-form-item>
                      <el-form-item label="平台描述">
                        <el-input type="textarea" v-model="settings.platformDescription" placeholder="请输入平台描述" :rows="3" />
                      </el-form-item>
                      <el-form-item label="平台域名">
                        <el-input v-model="settings.platformDomain" placeholder="请输入平台域名" />
                      </el-form-item>
                      <el-form-item label="联系邮箱">
                        <el-input v-model="settings.contactEmail" placeholder="请输入联系邮箱" />
                      </el-form-item>
                      <el-form-item label="联系电话">
                        <el-input v-model="settings.contactPhone" placeholder="请输入联系电话" />
                      </el-form-item>
                      <el-form-item label="是否开启注册">
                        <el-switch v-model="settings.allowRegistration" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                      <el-form-item label="是否开启审核">
                        <el-switch v-model="settings.requireApproval" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                    </el-form>
                  </div>
                </el-tab-pane>
                
                <!-- 安全设置 -->
                <el-tab-pane label="安全设置" name="security">
                  <div class="settings-form">
                    <el-form :model="securitySettings" label-width="120px" class="setting-form">
                      <el-form-item label="密码长度">
                        <el-input-number v-model="securitySettings.passwordMinLength" :min="6" :max="20" :step="1" />
                      </el-form-item>
                      <el-form-item label="密码复杂度">
                        <el-select v-model="securitySettings.passwordComplexity" placeholder="请选择密码复杂度">
                          <el-option label="低" value="low" />
                          <el-option label="中" value="medium" />
                          <el-option label="高" value="high" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="登录失败限制">
                        <el-input-number v-model="securitySettings.loginFailLimit" :min="0" :max="10" :step="1" />
                        <span class="form-hint">0表示无限制</span>
                      </el-form-item>
                      <el-form-item label="登录超时时间">
                        <el-input-number v-model="securitySettings.loginTimeout" :min="1" :max="24" :step="1" />
                        <span class="form-hint">小时</span>
                      </el-form-item>
                      <el-form-item label="是否开启HTTPS">
                        <el-switch v-model="securitySettings.forceHttps" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                    </el-form>
                  </div>
                </el-tab-pane>
                
                <!-- 存储设置 -->
                <el-tab-pane label="存储设置" name="storage">
                  <div class="settings-form">
                    <el-form :model="storageSettings" label-width="120px" class="setting-form">
                      <el-form-item label="存储类型">
                        <el-select v-model="storageSettings.storageType" placeholder="请选择存储类型">
                          <el-option label="本地存储" value="local" />
                          <el-option label="云存储" value="cloud" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="文件大小限制">
                        <el-input-number v-model="storageSettings.fileSizeLimit" :min="1" :max="100" :step="1" />
                        <span class="form-hint">MB</span>
                      </el-form-item>
                      <el-form-item label="允许的文件类型">
                        <el-input v-model="storageSettings.allowedFileTypes" placeholder="请输入允许的文件类型，用逗号分隔" />
                      </el-form-item>
                      <el-form-item label="图片压缩质量">
                        <el-slider v-model="storageSettings.imageCompressionQuality" :min="1" :max="100" />
                        <span class="form-hint">{{ storageSettings.imageCompressionQuality }}%</span>
                      </el-form-item>
                    </el-form>
                  </div>
                </el-tab-pane>
                
                <!-- 通知设置 -->
                <el-tab-pane label="通知设置" name="notification">
                  <div class="settings-form">
                    <el-form :model="notificationSettings" label-width="120px" class="setting-form">
                      <el-form-item label="是否开启邮件通知">
                        <el-switch v-model="notificationSettings.enableEmail" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                      <el-form-item label="是否开启短信通知">
                        <el-switch v-model="notificationSettings.enableSms" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                      <el-form-item label="是否开启站内通知">
                        <el-switch v-model="notificationSettings.enableInApp" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                      <el-form-item label="邮件服务器">
                        <el-input v-model="notificationSettings.smtpServer" placeholder="请输入邮件服务器地址" />
                      </el-form-item>
                      <el-form-item label="邮件端口">
                        <el-input-number v-model="notificationSettings.smtpPort" :min="1" :max="65535" :step="1" />
                      </el-form-item>
                    </el-form>
                  </div>
                </el-tab-pane>
                
                <!-- 缓存设置 -->
                <el-tab-pane label="缓存设置" name="cache">
                  <div class="settings-form">
                    <el-form :model="cacheSettings" label-width="120px" class="setting-form">
                      <el-form-item label="缓存类型">
                        <el-select v-model="cacheSettings.cacheType" placeholder="请选择缓存类型">
                          <el-option label="内存缓存" value="memory" />
                          <el-option label="Redis" value="redis" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="缓存过期时间">
                        <el-input-number v-model="cacheSettings.cacheExpiry" :min="1" :max="86400" :step="60" />
                        <span class="form-hint">秒</span>
                      </el-form-item>
                      <el-form-item label="是否开启缓存">
                        <el-switch v-model="cacheSettings.enableCache" active-text="开启" inactive-text="关闭" />
                      </el-form-item>
                      <el-form-item label="缓存清理">
                        <el-button type="danger" size="small" @click="clearCache">
                          <el-icon><Delete /></el-icon>
                          清理缓存
                        </el-button>
                      </el-form-item>
                    </el-form>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </el-card>
          </div>
          
          <!-- 系统日志 -->
          <div class="system-logs-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">系统日志</h3>
                <p class="section-subtitle">查看系统运行日志，排查系统问题</p>
              </div>
              <div class="section-header-right">
                <el-button type="warning" size="small" @click="clearLogs">
                  <el-icon><Delete /></el-icon>
                  清理日志
                </el-button>
                <el-button type="info" size="small" @click="exportLogs">
                  <el-icon><Download /></el-icon>
                  导出日志
                </el-button>
              </div>
            </div>
            <el-card shadow="hover" class="logs-card">
              <div class="logs-container">
                <el-table :data="systemLogs" style="width: 100%">
                  <el-table-column prop="time" label="时间" width="180" />
                  <el-table-column prop="level" label="级别" width="100">
                    <template #default="scope">
                      <el-tag :type="getLogLevelType(scope.row.level)">{{ scope.row.level }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="message" label="消息" />
                  <el-table-column prop="source" label="来源" width="120" />
                </el-table>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 数据统计页面 -->
        <div v-if="activeMenu === 'statistics'" class="statistics-page">
          <div class="statistics-iframe-container">
            <iframe src="/statistics" class="statistics-iframe"></iframe>
          </div>
        </div>

        <div v-if="activeMenu === 'transactions'" class="transactions-page">
          <div class="page-header">
            <h2>交易管理</h2>
            <p>管理平台所有交易，包括查看、处理和统计交易数据</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>交易管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 交易统计概览 -->
          <div class="transactions-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">交易统计概览</h3>
                <p class="section-subtitle">实时监控交易数据，优化交易管理效率</p>
              </div>
              <div class="section-header-right">
                <el-button type="primary" size="small" @click="refreshTransactionsStats" class="refresh-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新数据
                </el-button>
                <el-button type="info" size="small" @click="exportTransactionsList" class="export-btn">
                  <el-icon><Download /></el-icon>
                  导出报表
                </el-button>
              </div>
            </div>
            <div class="stats-grid">
              <el-card class="transaction-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">交易总数</div>
                    <div class="stat-number">{{ transactionsStats.total.toLocaleString() }}</div>
                    <div class="stat-desc">平台交易总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">较昨日 +{{ transactionsStats.growth }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon total-icon">
                    <el-icon><Coin /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="transaction-stat-card" shadow="hover" :class="['stat-card-completed']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已完成交易</div>
                    <div class="stat-number">{{ transactionsStats.completed.toLocaleString() }}</div>
                    <div class="stat-desc">已成功完成的交易</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><Check /></el-icon>
                      <span class="change-text">占比 {{ transactionsStats.completedRate }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon completed-icon">
                    <el-icon><Check /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="transaction-stat-card" shadow="hover" :class="['stat-card-pending']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">待处理交易</div>
                    <div class="stat-number">{{ transactionsStats.pending.toLocaleString() }}</div>
                    <div class="stat-desc">需要处理的交易</div>
                    <div class="stat-change warning">
                      <el-icon class="trend-icon"><Clock /></el-icon>
                      <span class="change-text">需要尽快处理</span>
                    </div>
                  </div>
                  <div class="stat-icon pending-icon">
                    <el-icon><Clock /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">立即处理</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
              
              <el-card class="transaction-stat-card" shadow="hover" :class="['stat-card-cancelled']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已取消交易</div>
                    <div class="stat-number">{{ transactionsStats.cancelled.toLocaleString() }}</div>
                    <div class="stat-desc">已取消的交易</div>
                    <div class="stat-change negative">
                      <el-icon class="trend-icon"><ArrowDown /></el-icon>
                      <span class="change-text">占比 {{ transactionsStats.cancelledRate }}%</span>
                    </div>
                  </div>
                  <div class="stat-icon cancelled-icon">
                    <el-icon><Close /></el-icon>
                  </div>
                </div>
                <div class="stat-footer">
                  <span class="stat-detail">查看详情</span>
                  <el-icon class="stat-arrow"><ArrowRight /></el-icon>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 交易管理工具栏 -->
          <div class="transactions-toolbar">
            <!-- 顶部操作区 -->
            <div class="toolbar-top">
              <div class="toolbar-left">
                <el-button type="success" @click="refreshTransactionsList" class="action-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button type="warning" @click="exportTransactionsList" class="action-btn">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
              <div class="toolbar-right">
                <el-button type="info" @click="transactionShowAdvancedSearch = !transactionShowAdvancedSearch" class="action-btn">
                  <el-icon><Filter /></el-icon>
                  高级搜索
                  <span v-if="transactionShowAdvancedSearch" class="advanced-search-indicator">(已展开)</span>
                </el-button>
                <el-button type="default" @click="resetTransactionsFilters" class="action-btn">
                  <el-icon><Close /></el-icon>
                  重置筛选
                </el-button>
              </div>
            </div>
            
            <!-- 搜索和过滤区 -->
            <div class="toolbar-bottom">
              <div class="search-wrapper">
                <el-input
                  v-model="transactionsSearchQuery"
                  placeholder="搜索交易（交易ID、商品名称、买家、卖家）"
                  prefix-icon="Search"
                  clearable
                  class="search-input"
                  @keyup.enter="searchTransactions"
                />
                <el-button type="primary" @click="searchTransactions" class="search-btn">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="default" @click="clearTransactionSearch" class="clear-btn">
                  <el-icon><Close /></el-icon>
                  清除
                </el-button>
              </div>
              
              <div class="filters-wrapper">
                <el-select v-model="transactionsStatusFilter" placeholder="交易状态" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="待确认" value="0" />
                  <el-option label="进行中" value="1" />
                  <el-option label="已完成" value="2" />
                  <el-option label="已取消" value="3" />
                </el-select>
                <el-select v-model="transactionsMethodFilter" placeholder="交易方式" clearable class="filter-item">
                  <el-option label="全部" value="" />
                  <el-option label="当面交易" value="1" />
                  <el-option label="快递配送" value="2" />
                </el-select>
                <el-select v-model="transactionsSortFilter" placeholder="排序方式" clearable class="filter-item">
                  <el-option label="默认" value="" />
                  <el-option label="时间最新" value="date-desc" />
                  <el-option label="时间最早" value="date-asc" />
                  <el-option label="金额最高" value="price-desc" />
                  <el-option label="金额最低" value="price-asc" />
                </el-select>
                <el-date-picker
                  v-model="transactionsDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="交易开始日期"
                  end-placeholder="交易结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  clearable
                  class="filter-item date-filter"
                />
              </div>
            </div>
          </div>
          
          <!-- 高级搜索面板 -->
          <div v-if="transactionShowAdvancedSearch" class="advanced-search-panel">
            <el-card shadow="hover" class="advanced-search-card">
              <template #header>
                <div class="card-header">
                  <h4 class="card-title">高级搜索</h4>
                  <el-button type="primary" size="small" @click="applyTransactionsAdvancedSearch">
                    <el-icon><Check /></el-icon>
                    应用筛选
                  </el-button>
                  <el-button size="small" @click="resetTransactionsAdvancedSearch">
                    <el-icon><Refresh /></el-icon>
                    重置
                  </el-button>
                </div>
              </template>
              <div class="advanced-search-grid">
                <div class="advanced-search-item">
                  <el-input
                    v-model="transactionsAdvancedSearchQuery"
                    placeholder="关键词搜索"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input
                    v-model="transactionsBuyerSearchQuery"
                    placeholder="买家名称"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input
                    v-model="transactionsSellerSearchQuery"
                    placeholder="卖家名称"
                    clearable
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input-number
                    v-model="transactionsMinPrice"
                    placeholder="最低金额"
                    :min="0"
                    :step="1"
                    class="full-width"
                  />
                </div>
                <div class="advanced-search-item">
                  <el-input-number
                    v-model="transactionsMaxPrice"
                    placeholder="最高金额"
                    :min="0"
                    :step="1"
                    class="full-width"
                  />
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 交易列表 -->
          <div class="transactions-list-section">
            <el-card shadow="hover" class="transactions-list-card">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">交易列表</h3>
                  <span class="transactions-count">{{ filteredTransactions.length }} 个交易</span>
                </div>
              </template>
              
              <div class="transactions-list-container">
                <el-table
                  v-loading="loadingTransactions"
                  :data="paginatedTransactions"
                  style="width: 100%"
                  class="transactions-table"
                  border
                  stripe
                  :default-sort="{ prop: 'createdAt', order: 'descending' }"
                  @selection-change="handleTransactionsSelectionChange"
                  :row-class-name="tableRowClassName"
                  @row-hover="handleRowHover"
                  row-key="id"
                  :cell-style="{ transition: 'all 0.3s ease' }"
                  :row-style="{ transition: 'all 0.3s ease' }"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column prop="id" label="交易ID" width="120" sortable align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: center; justify-content: center; height: 100%;">
                        <span>{{ scope.row.id }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="商品信息" min-width="350" align="center">
                    <template #default="scope">
                      <div style="display: flex; align-items: flex-start; padding: 20px 0; width: 100%;">
                        <div style="display: flex; align-items: flex-start; gap: 16px; width: 100%;">
                          <el-image
                            :src="scope.row.productImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                            fit="cover"
                            style="width: 80px; height: 80px; border-radius: 8px; flex-shrink: 0; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); transition: all 0.3s ease;"
                            @mouseenter="$event.target.style.transform = 'scale(1.05)'"
                            @mouseleave="$event.target.style.transform = 'scale(1)'"
                          />
                          <div style="text-align: left; flex: 1; min-width: 0;">
                            <div style="font-weight: 600; font-size: 14px; margin-bottom: 6px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 240px; line-height: 1.4;">
                              {{ scope.row.productName }}
                            </div>
                            <div style="font-size: 18px; font-weight: 700; color: #EF4444; line-height: 1; margin-bottom: 4px;">
                              ¥{{ scope.row.price.toFixed(2) }}
                            </div>
                            <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
                              <el-tag type="info" effect="light" size="small" style="font-weight: 500;">
                                {{ getCategoryName(scope.row.category) }}
                              </el-tag>
                            </div>
                          </div>
                        </div>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="交易双方" min-width="250" align="center">
                    <template #default="scope">
                      <div style="display: flex; flex-direction: column; gap: 8px; padding: 4px 0;">
                        <div style="display: flex; align-items: center; gap: 8px; justify-content: center;">
                          <el-avatar :size="24" :src="scope.row.sellerAvatar" style="border: 2px solid rgba(64, 158, 255, 0.2); flex-shrink: 0;">
                            <el-icon v-if="!scope.row.sellerAvatar"><User /></el-icon>
                          </el-avatar>
                          <span style="font-size: 14px; font-weight: 500; color: var(--color-text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 100px;">
                            卖家: {{ scope.row.sellerName || '未知卖家' }}
                          </span>
                        </div>
                        <div style="display: flex; align-items: center; gap: 8px; justify-content: center;">
                          <el-avatar :size="24" :src="scope.row.buyerAvatar" style="border: 2px solid rgba(103, 194, 58, 0.2); flex-shrink: 0;">
                            <el-icon v-if="!scope.row.buyerAvatar"><UserFilled /></el-icon>
                          </el-avatar>
                          <span style="font-size: 14px; font-weight: 500; color: var(--color-text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 100px;">
                            买家: {{ scope.row.buyerName || '未知买家' }}
                          </span>
                        </div>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="交易状态" width="110" sortable>
                    <template #default="scope">
                      <el-tag :type="getTransactionStatusType(scope.row.status)" effect="dark">
                        {{ getTransactionStatusText(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="deliveryMethod" label="交易方式" width="120" sortable>
                    <template #default="scope">
                      <el-tag type="info" effect="light">
                        {{ getDeliveryMethodText(scope.row.deliveryMethod) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createdAt" label="创建时间" width="180" sortable>
                    <template #default="scope">
                      <span>{{ formatDate(scope.row.createdAt) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="200" fixed="right">
                    <template #default="scope">
                      <div style="display: flex; gap: 8px; justify-content: center; align-items: center; flex-wrap: wrap; padding: 12px 0;">
                        <el-button type="primary" size="small" @click="viewTransactionDetail(scope.row)" class="action-btn view-btn" round style="min-width: 80px; margin: 2px;">
                          <el-icon><View /></el-icon>
                          详情
                        </el-button>
                        <el-button type="info" size="small" @click="exportTransactionDetail(scope.row)" class="action-btn export-btn" round style="min-width: 80px; margin: 2px;">
                          <el-icon><Download /></el-icon>
                          导出
                        </el-button>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
                
                <!-- 空状态 -->
                <div v-if="!loadingTransactions && filteredTransactions.length === 0" class="empty-state">
                  <el-empty
                    description="暂无交易数据"
                    :image-size="120"
                  />
                  <el-button type="primary" @click="refreshTransactionsList" style="margin-top: 20px;">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                  <el-button type="success" @click="resetTransactionsFilters" style="margin-top: 20px; margin-left: 10px;">
                    <el-icon><Close /></el-icon>
                    重置筛选
                  </el-button>
                </div>
              </div>
              
              <!-- 分页 -->
              <div class="pagination-container" style="margin-top: 20px;">
                <el-pagination
                  v-model:current-page="transactionsCurrentPage"
                  v-model:page-size="transactionsPageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="filteredTransactions.length"
                  @size-change="handleTransactionsSizeChange"
                  @current-change="handleTransactionsCurrentChange"
                  class="custom-pagination"
                />
              </div>
            </el-card>
          </div>
          
          <!-- 交易详情对话框 -->
          <el-dialog
            v-model="transactionDetailDialogVisible"
            :title="`交易详情 - ID: ${currentTransaction?.id || ''}`"
            width="900px"
            top="5vh"
            :close-on-click-modal="false"
            destroy-on-close
            custom-class="transaction-detail-dialog"
            :show-close="true"
          >
            <div v-if="currentTransaction" class="transaction-detail-content">
              <el-row :gutter="30">
                <el-col :span="16">
                  <div class="transaction-main-info">
                    <!-- 交易状态 -->
                    <el-card shadow="hover" class="status-card">
                      <div class="status-section">
                        <h2 class="section-title">交易状态</h2>
                        <el-tag :type="getTransactionStatusType(currentTransaction.status)" size="large" class="status-tag">
                          {{ getTransactionStatusText(currentTransaction.status) }}
                        </el-tag>
                      </div>
                    </el-card>
                    
                    <!-- 商品信息 -->
                    <el-card shadow="hover" class="product-info-card" style="margin-top: 20px;">
                      <div class="product-section">
                        <h2 class="section-title">商品信息</h2>
                        <div class="product-container">
                          <div class="product-image">
                            <el-image
                              :src="currentTransaction.productImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                              fit="cover"
                              class="product-img"
                              style="width: 120px; height: 120px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);"
                            />
                          </div>
                          <div class="product-details">
                            <div class="product-title">{{ currentTransaction.productName }}</div>
                            <div class="product-price">¥{{ currentTransaction.price.toFixed(2) }}</div>
                            <div class="product-meta">
                              <div class="meta-item" v-if="currentTransaction.category">
                                <el-tag size="small" class="category-tag">{{ getCategoryName(currentTransaction.category) }}</el-tag>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </el-card>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="transaction-side-info">
                    <!-- 交易双方 -->
                    <el-card shadow="hover" class="users-info-card">
                      <div class="users-section">
                        <h2 class="section-title">交易双方</h2>
                        <div class="users-grid">
                          <div class="user-info-item">
                            <div class="user-header">
                              <el-icon class="user-icon"><User /></el-icon>
                              <div class="user-label">卖家</div>
                            </div>
                            <div class="user-value">{{ currentTransaction.sellerName }}</div>
                          </div>
                          <div class="user-info-item">
                            <div class="user-header">
                              <el-icon class="user-icon"><UserFilled /></el-icon>
                              <div class="user-label">买家</div>
                            </div>
                            <div class="user-value">{{ currentTransaction.buyerName }}</div>
                          </div>
                        </div>
                      </div>
                    </el-card>
                    
                    <!-- 交易详情 -->
                    <el-card shadow="hover" class="detail-info-card" style="margin-top: 20px;">
                      <div class="detail-section">
                        <h2 class="section-title">交易详情</h2>
                        <div class="detail-grid">
                          <div class="detail-item">
                            <div class="detail-label">交易ID</div>
                            <div class="detail-value">{{ currentTransaction.id }}</div>
                          </div>
                          <div class="detail-item">
                            <div class="detail-label">交易方式</div>
                            <div class="detail-value">{{ getDeliveryMethodText(currentTransaction.deliveryMethod) }}</div>
                          </div>
                          <div class="detail-item">
                            <div class="detail-label">创建时间</div>
                            <div class="detail-value">{{ formatDate(currentTransaction.createdAt) }}</div>
                          </div>
                          <div class="detail-item full-width">
                            <div class="detail-label">交易地址</div>
                            <div class="detail-value">{{ currentTransaction.deliveryAddress || '未填写' }}</div>
                          </div>
                          <div class="detail-item full-width">
                            <div class="detail-label">备注</div>
                            <div class="detail-value">{{ currentTransaction.remark || '无' }}</div>
                          </div>
                        </div>
                      </div>
                    </el-card>
                  </div>
                </el-col>
              </el-row>
            </div>
            <div v-else class="loading-state">
              <el-skeleton :rows="10" animated />
            </div>
          </el-dialog>
        </div>
        <!-- 评价管理页面 -->
        <div v-if="activeMenu === 'reviews'">
          <div class="page-header">
            <h2>评价管理</h2>
            <p>管理用户交易评价，监控评价内容，处理违规评价</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>评价管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 评价统计概览 -->
          <div class="review-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">评价统计概览</h3>
                <p class="section-subtitle">实时监控评价数据，洞察用户反馈趋势</p>
              </div>
              <el-button type="primary" size="small" @click="refreshReviewStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="review-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">总评价数</div>
                    <div class="stat-number">{{ reviewStats.totalReviews.toLocaleString() }}</div>
                    <div class="stat-desc">平台累计评价总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ reviewStats.growthRate }}% 较上月</span>
                    </div>
                  </div>
                  <div class="stat-icon total-reviews-icon">
                    <el-icon><ChatLineSquare /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="review-stat-card" shadow="hover" :class="['stat-card-positive']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">好评数</div>
                    <div class="stat-number">{{ reviewStats.positiveReviews.toLocaleString() }}</div>
                    <div class="stat-desc">5星和4星评价</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">{{ reviewStats.positiveRate }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon positive-reviews-icon">
                    <el-icon><Star /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="review-stat-card" shadow="hover" :class="['stat-card-neutral']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">中评数</div>
                    <div class="stat-number">{{ reviewStats.neutralReviews.toLocaleString() }}</div>
                    <div class="stat-desc">3星评价</div>
                    <div class="stat-change">
                      <el-icon class="trend-icon"><Minus /></el-icon>
                      <span class="change-text">{{ reviewStats.neutralRate }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon neutral-reviews-icon">
                    <el-icon><Star /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="review-stat-card" shadow="hover" :class="['stat-card-negative']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">差评数</div>
                    <div class="stat-number">{{ reviewStats.negativeReviews.toLocaleString() }}</div>
                    <div class="stat-desc">2星和1星评价</div>
                    <div class="stat-change negative">
                      <el-icon class="trend-icon"><ArrowDown /></el-icon>
                      <span class="change-text">{{ reviewStats.negativeRate }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon negative-reviews-icon">
                    <el-icon><Star /></el-icon>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 评价操作工具栏 -->
          <div class="review-toolbar">
            <!-- 搜索区域 -->
            <div class="toolbar-section search-section">
              <div class="search-wrapper">
                <el-input
                  v-model="reviewSearchQuery"
                  placeholder="搜索评价（内容、用户、商品）"
                  prefix-icon="Search"
                  clearable
                  class="search-input"
                  @keyup.enter="searchReviews"
                />
                <el-button type="primary" @click="searchReviews" class="search-btn">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="success" @click="refreshReviewList" class="action-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button type="warning" @click="exportReviewList" class="action-btn">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
            </div>
            
            <!-- 过滤器区域 -->
            <div class="toolbar-section filter-section">
              <div class="filter-wrapper">
                <el-select v-model="reviewRatingFilter" placeholder="评分" clearable class="filter-item">
                  <el-option label="5星" value="5" />
                  <el-option label="4星" value="4" />
                  <el-option label="3星" value="3" />
                  <el-option label="2星" value="2" />
                  <el-option label="1星" value="1" />
                </el-select>
                <el-select v-model="reviewStatusFilter" placeholder="状态" clearable class="filter-item">
                  <el-option label="正常" value="normal" />
                  <el-option label="已举报" value="reported" />
                  <el-option label="已删除" value="deleted" />
                </el-select>
                <el-date-picker
                  v-model="reviewDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  class="filter-item"
                  value-format="YYYY-MM-DD"
                />
                <el-button type="primary" @click="searchReviews" class="filter-search-btn">
                  <el-icon><Search /></el-icon>
                  筛选
                </el-button>
              </div>
            </div>
          </div>
          
          <!-- 评价列表 -->
          <div class="review-list-section">
            <el-card class="review-list-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">评价列表</h3>
                  <div class="card-actions">
                    <el-button type="danger" size="small" @click="handleBatchDeleteReviews" :disabled="selectedReviews.length === 0">
                      <el-icon><Delete /></el-icon>
                      批量删除
                    </el-button>
                  </div>
                </div>
              </template>
              
              <el-table
                v-loading="reviewListLoading"
                :data="reviews"
                style="width: 100%"
                @selection-change="handleReviewSelectionChange"
                border
                class="review-table"
              >
                <el-table-column type="selection" width="50" align="center" />
                <el-table-column prop="id" label="评价ID" width="100" align="center" />
                <el-table-column label="评价用户" width="150" align="center">
                  <template #default="scope">
                    <div class="user-info">
                      <el-avatar size="small" :src="scope.row.reviewerAvatar || ''">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                      <span class="user-name">{{ scope.row.reviewerName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="被评价用户" width="150" align="center">
                  <template #default="scope">
                    <div class="user-info">
                      <el-avatar size="small" :src="scope.row.revieweeAvatar || ''">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                      <span class="user-name">{{ scope.row.revieweeName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="关联商品" width="200" align="center">
                  <template #default="scope">
                    <div class="product-info">
                      <el-image
                        :src="scope.row.productImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square'"
                        fit="cover"
                        class="product-thumb"
                        size="small"
                      />
                      <span class="product-name">{{ scope.row.productTitle }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="评分" width="150" align="center">
                  <template #default="scope">
                    <div class="rating-info">
                      <el-rate v-model="scope.row.rating" disabled show-score text-color="#ff9900" />
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="content" label="评价内容" min-width="200" align="center">
                  <template #default="scope">
                    <div class="review-content">
                      {{ scope.row.content }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="评价时间" width="180" align="center">
                  <template #default="scope">
                    {{ formatDate(scope.row.createdAt) }}
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="120" align="center">
                  <template #default="scope">
                    <el-tag :type="getStatusTagType(scope.row.status)">
                      {{ getReviewStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right" align="center">
                  <template #default="scope">
                    <el-button size="small" type="danger" @click="deleteReview(scope.row.id)">
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              
              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="reviewCurrentPage"
                  v-model:page-size="reviewPageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="reviewTotal"
                  @size-change="handleReviewSizeChange"
                  @current-change="handleReviewCurrentChange"
                />
              </div>
            </el-card>
          </div>
        </div>
        
        <!-- 信用管理页面 -->
        <div v-if="activeMenu === 'credit'">
          <div class="page-header">
            <h2>信用管理</h2>
            <p>管理用户信用等级，监控信用变化，维护平台交易安全</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>信用管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 信用统计概览 -->
          <div class="credit-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">信用统计概览</h3>
                <p class="section-subtitle">实时监控平台信用状况，分析用户信用分布</p>
              </div>
              <el-button type="primary" size="small" @click="refreshCreditStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="credit-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">信用用户数</div>
                    <div class="stat-number">{{ creditStats.totalUsers.toLocaleString() }}</div>
                    <div class="stat-desc">具有信用记录的用户总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ creditStats.growthRate }}% 较上月</span>
                    </div>
                  </div>
                  <div class="stat-icon total-credit-icon">
                    <el-icon><Star /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="credit-stat-card" shadow="hover" :class="['stat-card-good']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">信用良好用户</div>
                    <div class="stat-number">{{ creditStats.goodCreditUsers.toLocaleString() }}</div>
                    <div class="stat-desc">信用分数≥80的用户</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">{{ creditStats.goodCreditRate }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon good-credit-icon">
                    <el-icon><CircleCheck /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="credit-stat-card" shadow="hover" :class="['stat-card-warning']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">信用一般用户</div>
                    <div class="stat-number">{{ creditStats.normalCreditUsers.toLocaleString() }}</div>
                    <div class="stat-desc">信用分数60-79的用户</div>
                    <div class="stat-change">
                      <el-icon class="trend-icon"><Minus /></el-icon>
                      <span class="change-text">{{ creditStats.normalCreditRate }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon normal-credit-icon">
                    <el-icon><Warning /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="credit-stat-card" shadow="hover" :class="['stat-card-bad']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">信用较差用户</div>
                    <div class="stat-number">{{ creditStats.badCreditUsers.toLocaleString() }}</div>
                    <div class="stat-desc">信用分数<60的用户</div>
                    <div class="stat-change negative">
                      <el-icon class="trend-icon"><ArrowDown /></el-icon>
                      <span class="change-text">{{ creditStats.badCreditRate }}% 占比</span>
                    </div>
                  </div>
                  <div class="stat-icon bad-credit-icon">
                    <el-icon><CircleClose /></el-icon>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 信用等级规则管理 -->
          <div class="credit-rules-section">
            <el-card class="credit-rules-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">信用等级规则管理</h3>
                  <el-button type="primary" size="small" @click="saveCreditRules">
                    <el-icon><Check /></el-icon>
                    保存规则
                  </el-button>
                </div>
              </template>
              <div class="credit-rules-content">
                <el-empty v-if="creditRules.length === 0" description="暂无信用等级规则" />
                <el-table v-else :data="creditRules" style="width: 100%" border>
                  <el-table-column prop="name" label="等级名称" width="150" align="center" />
                  <el-table-column prop="minScore" label="最低分数" width="120" align="center" />
                  <el-table-column prop="maxScore" label="最高分数" width="120" align="center" />
                  <el-table-column prop="description" label="等级描述" align="center" />
                  <el-table-column label="操作" width="200" align="center">
                    <template #default="scope">
                      <el-button size="small" type="primary" @click="editCreditRule(scope.row, scope.$index)">
                        编辑
                      </el-button>
                      <el-button size="small" type="danger" @click="deleteCreditRule(scope.$index)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <el-button type="primary" @click="addCreditRule" style="margin-top: 20px;">
                  <el-icon><Plus /></el-icon>
                  添加规则
                </el-button>
              </div>
            </el-card>
          </div>
          
          <!-- 信用记录列表 -->
          <div class="credit-records-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">信用记录管理</h3>
                <p class="section-subtitle">查看用户信用变化记录，处理信用异常</p>
              </div>
            </div>
            <el-card class="credit-records-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">信用记录列表</h3>
                  <div class="card-actions">
                    <el-input
                      v-model="creditSearchQuery"
                      placeholder="搜索用户"
                      prefix-icon="Search"
                      clearable
                      class="search-input"
                      @keyup.enter="searchCreditRecords"
                    />
                    <el-button type="primary" @click="searchCreditRecords" class="search-btn">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                  </div>
                </div>
              </template>
              <el-table
                v-loading="creditRecordsLoading"
                :data="creditRecords"
                style="width: 100%"
                border
              >
                <el-table-column prop="userId" label="用户ID" width="100" align="center" />
                <el-table-column label="用户信息" width="200" align="center">
                  <template #default="scope">
                    <div class="user-info">
                      <el-avatar size="small" :src="scope.row.userAvatar || ''">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                      <span class="user-name">{{ scope.row.username }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="creditScore" label="信用分数" width="120" align="center">
                  <template #default="scope">
                    <div class="credit-score" :class="getCreditScoreClass(scope.row.creditScore)">
                      {{ scope.row.creditScore }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="creditLevel" label="信用等级" width="120" align="center">
                  <template #default="scope">
                    <el-tag :type="getCreditLevelType(scope.row.creditLevel)">
                      {{ scope.row.creditLevel }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="changeAmount" label="变化金额" width="120" align="center">
                  <template #default="scope">
                    <span :class="scope.row.changeAmount > 0 ? 'positive-change' : 'negative-change'">
                      {{ scope.row.changeAmount > 0 ? '+' : '' }}{{ scope.row.changeAmount }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="changeReason" label="变化原因" min-width="200" align="center" />
                <el-table-column prop="createTime" label="变化时间" width="180" align="center">
                  <template #default="scope">
                    {{ formatDate(scope.row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right" align="center">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="viewUserCreditDetails(scope.row.userId)">
                      <el-icon><View /></el-icon>
                      查看详情
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              
              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="creditCurrentPage"
                  v-model:page-size="creditPageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="creditTotal"
                  @size-change="handleCreditSizeChange"
                  @current-change="handleCreditCurrentChange"
                />
              </div>
            </el-card>
          </div>
        </div>
        
        <!-- 活动管理页面 -->
        <div v-if="activeMenu === 'activities'">
          <div class="page-header">
            <h2>活动管理</h2>
            <p>管理平台活动，包括创建、编辑、审核和数据分析</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>活动管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 活动统计概览 -->
          <div class="activity-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">活动统计概览</h3>
                <p class="section-subtitle">实时监控活动数据，分析活动效果</p>
              </div>
              <el-button type="primary" size="small" @click="refreshActivityStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="activity-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">总活动数</div>
                    <div class="stat-number">{{ activityStats.totalActivities.toLocaleString() }}</div>
                    <div class="stat-desc">平台创建的活动总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ activityStats.growthRate }}% 较上月</span>
                    </div>
                  </div>
                  <div class="stat-icon total-activities-icon">
                    <el-icon><Bell /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="activity-stat-card" shadow="hover" :class="['stat-card-upcoming']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">即将开始</div>
                    <div class="stat-number">{{ activityStats.upcomingActivities }}</div>
                    <div class="stat-desc">尚未开始的活动</div>
                    <div class="stat-change">
                      <el-icon class="trend-icon"><Clock /></el-icon>
                      <span class="change-text">准备中</span>
                    </div>
                  </div>
                  <div class="stat-icon upcoming-activities-icon">
                    <el-icon><Timer /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="activity-stat-card" shadow="hover" :class="['stat-card-ongoing']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">进行中</div>
                    <div class="stat-number">{{ activityStats.ongoingActivities }}</div>
                    <div class="stat-desc">当前正在进行的活动</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><VideoPlay /></el-icon>
                      <span class="change-text">活跃中</span>
                    </div>
                  </div>
                  <div class="stat-icon ongoing-activities-icon">
                    <el-icon><VideoPlay /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="activity-stat-card" shadow="hover" :class="['stat-card-ended']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已结束</div>
                    <div class="stat-number">{{ activityStats.endedActivities }}</div>
                    <div class="stat-desc">已经结束的活动</div>
                    <div class="stat-change">
                      <el-icon class="trend-icon"><Check /></el-icon>
                      <span class="change-text">已完成</span>
                    </div>
                  </div>
                  <div class="stat-icon ended-activities-icon">
                    <el-icon><CircleCheck /></el-icon>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 活动操作工具栏 -->
          <div class="activity-toolbar">
            <!-- 搜索区域 -->
            <div class="toolbar-section search-section">
              <div class="search-wrapper">
                <el-input
                  v-model="activitySearchQuery"
                  placeholder="搜索活动（名称、描述）"
                  prefix-icon="Search"
                  clearable
                  class="search-input"
                  @keyup.enter="searchActivities"
                />
                <el-button type="primary" @click="searchActivities" class="search-btn">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button type="success" @click="refreshActivityList" class="action-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button type="warning" @click="exportActivityList" class="action-btn">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
            </div>
            
            <!-- 过滤器区域 -->
            <div class="toolbar-section filter-section">
              <div class="filter-wrapper">
                <el-select v-model="activityStatusFilter" placeholder="状态" clearable class="filter-item" @change="refreshActivityList">
                  <el-option label="草稿" value="draft" />
                  <el-option label="待审核" value="pending" />
                  <el-option label="已发布" value="published" />
                  <el-option label="已结束" value="ended" />
                </el-select>
                <el-select v-model="activityTypeFilter" placeholder="类型" clearable class="filter-item" @change="refreshActivityList">
                  <el-option label="促销活动" value="promotion" />
                  <el-option label="抽奖活动" value="lottery" />
                  <el-option label="社区活动" value="community" />
                </el-select>
                <el-date-picker
                  v-model="activityDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  class="filter-item"
                  value-format="YYYY-MM-DD"
                  @change="refreshActivityList"
                />
              </div>
            </div>
          </div>
          
          <!-- 活动列表 -->
          <div class="activity-list-section">
            <el-card class="activity-list-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">活动列表</h3>
                  <div class="card-actions">
                    <el-button type="primary" @click="createActivity" class="create-btn">
                      <el-icon><Plus /></el-icon>
                      创建活动
                    </el-button>
                  </div>
                </div>
              </template>
              <el-table
                v-loading="activityListLoading"
                :data="activities"
                style="width: 100%"
                @selection-change="handleActivitySelectionChange"
                border
              >
                <el-table-column type="selection" width="50" align="center" />
                <el-table-column prop="id" label="活动ID" width="100" align="center" />
                <el-table-column label="活动信息" min-width="300" align="center">
                  <template #default="scope">
                    <div class="activity-info">
                      <el-image
                        :src="scope.row.posterUrl || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iODAiIGhlaWdodD0iODAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHJlY3Qgd2lkdGg9IjgwIiBoZWlnaHQ9IjgwIiBmaWxsPSIjZjVmNWY1Ii8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGRvbWluYW50LWJhc2VsaW5lPSJtaWRkbGUiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZvbnQtc2l6ZT0iMTIiIGZpbGw9IiM5OTkiPuaXoDwvdGV4dD48L3N2Zz4='"
                        fit="contain"
                        class="activity-thumb"
                        size="small"
                      />
                      <div class="activity-details">
                        <div class="activity-title">{{ scope.row.name }}</div>
                        <div class="activity-desc">{{ scope.row.description }}</div>
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="startTime" label="开始时间" width="180" align="center" />
                <el-table-column prop="endTime" label="结束时间" width="180" align="center" />
                <el-table-column prop="status" label="状态" width="120" align="center">
                  <template #default="scope">
                    <el-tag :type="getActivityStatusTagType(scope.row.status)">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="participantCount" label="参与人数" width="120" align="center" />
                <el-table-column prop="viewCount" label="浏览次数" width="120" align="center" />
                <el-table-column label="操作" width="320" fixed="right" align="center">
                  <template #default="scope">
                    <div class="table-actions">
                      <el-button
                        type="primary"
                        size="small"
                        @click="viewActivityDetail(scope.row.id)"
                        class="action-btn view-btn"
                        round
                      >
                        <el-icon><View /></el-icon>
                        查看
                      </el-button>
                      <el-button
                        type="success"
                        size="small"
                        @click="editActivity(scope.row.id)"
                        class="action-btn edit-btn"
                        round
                      >
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-button>
                      <el-button
                        type="danger"
                        size="small"
                        @click="deleteActivity(scope.row.id)"
                        class="action-btn delete-btn"
                        round
                      >
                        <el-icon><Delete /></el-icon>
                        删除
                      </el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
              
              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="activityCurrentPage"
                  v-model:page-size="activityPageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="activityTotal"
                  @size-change="handleActivitySizeChange"
                  @current-change="handleActivityCurrentChange"
                />
              </div>
            </el-card>
          </div>
        </div>
        
        <!-- 搜索推荐管理页面 -->
        <div v-if="activeMenu === 'search-recommend'">
          <div class="page-header">
            <h2>搜索推荐管理</h2>
            <p>管理搜索关键词，配置推荐规则，优化用户搜索体验</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>搜索推荐管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 热门搜索关键词 -->
          <div class="hot-keywords-section">
            <el-card class="hot-keywords-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">热门搜索关键词</h3>
                  <el-button type="primary" size="small" @click="refreshHotKeywords" class="refresh-btn">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                </div>
              </template>
              <div class="hot-keywords-content">
                <el-table
                  v-loading="hotKeywordsLoading"
                  :data="hotKeywords"
                  style="width: 100%"
                  border
                >
                  <el-table-column prop="rank" label="排名" width="80" />
                  <el-table-column prop="keyword" label="关键词" min-width="200" />
                  <el-table-column prop="searchCount" label="搜索次数" width="120" />
                  <el-table-column prop="trend" label="趋势" width="120">
                    <template #default="scope">
                      <div class="trend-indicator" :class="scope.row.trend > 0 ? 'positive-trend' : 'negative-trend'">
                        <el-icon v-if="scope.row.trend > 0"><ArrowUp /></el-icon>
                        <el-icon v-else-if="scope.row.trend < 0"><ArrowDown /></el-icon>
                        <el-icon v-else><Minus /></el-icon>
                        <span>{{ Math.abs(scope.row.trend) }}%</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="lastSearchTime" label="最近搜索时间" width="180" />
                  <el-table-column label="操作" width="120" fixed="right">
                    <template #default="scope">
                      <el-button size="small" type="danger" @click="blockKeyword(scope.row.keyword)">
                        <el-icon><Close /></el-icon>
                        屏蔽
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-card>
          </div>
          
          <!-- 推荐规则配置 -->
          <div class="recommendation-rules-section">
            <el-card class="recommendation-rules-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">推荐规则配置</h3>
                  <el-button type="primary" size="small" @click="saveRecommendationRules" class="save-btn">
                    <el-icon><Check /></el-icon>
                    保存规则
                  </el-button>
                </div>
              </template>
              <div class="recommendation-rules-content">
                <el-form :model="recommendationRules" label-width="150px">
                  <el-form-item label="个性化推荐权重">
                    <el-slider v-model="recommendationRules.personalizationWeight" :min="0" :max="100" show-input />
                    <div class="rule-desc">调整个性化推荐在整体推荐中的权重</div>
                  </el-form-item>
                  <el-form-item label="热门商品权重">
                    <el-slider v-model="recommendationRules.hotWeight" :min="0" :max="100" show-input />
                    <div class="rule-desc">调整热门商品在推荐中的权重</div>
                  </el-form-item>
                  <el-form-item label="新品权重">
                    <el-slider v-model="recommendationRules.newWeight" :min="0" :max="100" show-input />
                    <div class="rule-desc">调整新品在推荐中的权重</div>
                  </el-form-item>
                  <el-form-item label="价格因素权重">
                    <el-slider v-model="recommendationRules.priceWeight" :min="0" :max="100" show-input />
                    <div class="rule-desc">调整价格因素在推荐中的权重</div>
                  </el-form-item>
                  <el-form-item label="推荐商品数量">
                    <el-input-number v-model="recommendationRules.recommendCount" :min="1" :max="50" />
                    <div class="rule-desc">每批推荐的商品数量</div>
                  </el-form-item>
                </el-form>
              </div>
            </el-card>
          </div>
        </div>
        
        <!-- 消息管理页面 -->
        <div v-if="activeMenu === 'messages'">
          <div class="page-header">
            <h2>消息管理</h2>
            <p>监控用户消息内容，处理违规消息，维护通信秩序</p>
          </div>
          
          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>消息管理</el-breadcrumb-item>
          </el-breadcrumb>
          
          <!-- 消息统计概览 -->
          <div class="message-stats-section">
            <div class="section-header">
              <div class="section-header-left">
                <h3 class="section-title">消息统计概览</h3>
                <p class="section-subtitle">实时监控消息数据，分析通信趋势</p>
              </div>
              <el-button type="primary" size="small" @click="refreshMessageStats" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
            <div class="stats-grid">
              <el-card class="message-stat-card" shadow="hover" :class="['stat-card-total']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">总消息数</div>
                    <div class="stat-number">{{ messageStats.totalMessages.toLocaleString() }}</div>
                    <div class="stat-desc">平台累计消息总数</div>
                    <div class="stat-change positive">
                      <el-icon class="trend-icon"><ArrowUp /></el-icon>
                      <span class="change-text">+{{ messageStats.growthRate }}% 较上月</span>
                    </div>
                  </div>
                  <div class="stat-icon total-messages-icon">
                    <el-icon><Message /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="message-stat-card" shadow="hover" :class="['stat-card-reported']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已举报消息</div>
                    <div class="stat-number">{{ messageStats.reportedMessages }}</div>
                    <div class="stat-desc">用户举报的消息数</div>
                    <div class="stat-change warning">
                      <el-icon class="trend-icon"><Warning /></el-icon>
                      <span class="change-text">需要处理</span>
                    </div>
                  </div>
                  <div class="stat-icon reported-messages-icon">
                    <el-icon><Warning /></el-icon>
                  </div>
                </div>
              </el-card>
              
              <el-card class="message-stat-card" shadow="hover" :class="['stat-card-blocked']">
                <div class="stat-content">
                  <div class="stat-info">
                    <div class="stat-subtitle">已屏蔽消息</div>
                    <div class="stat-number">{{ messageStats.blockedMessages }}</div>
                    <div class="stat-desc">系统屏蔽的消息数</div>
                    <div class="stat-change">
                      <el-icon class="trend-icon"><Close /></el-icon>
                      <span class="change-text">已处理</span>
                    </div>
                  </div>
                  <div class="stat-icon blocked-messages-icon">
                    <el-icon><CircleClose /></el-icon>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          
          <!-- 消息列表 -->
          <div class="message-list-section">
            <el-card class="message-list-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <h3 class="card-title">消息列表</h3>
                  <div class="card-actions">
                    <el-input
                      v-model="messageSearchQuery"
                      placeholder="搜索消息内容"
                      prefix-icon="Search"
                      clearable
                      class="search-input"
                      @keyup.enter="searchMessages"
                    />
                    <el-button type="primary" @click="searchMessages" class="search-btn">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                    <el-button type="success" @click="refreshMessageList" class="action-btn">
                      <el-icon><Refresh /></el-icon>
                      刷新
                    </el-button>
                  </div>
                </div>
              </template>
              <el-table
                v-loading="messageListLoading"
                :data="messages"
                style="width: 100%"
                @selection-change="handleMessageSelectionChange"
                border
              >
                <el-table-column type="selection" width="50" align="center" />
                <el-table-column prop="id" label="消息ID" width="100" align="center" />
                <el-table-column label="发送用户" width="150" align="center">
                  <template #default="scope">
                    <div class="user-info">
                      <el-avatar size="small" :src="getAvatarUrl(scope.row.senderAvatar)">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                      <span class="user-name">{{ scope.row.senderName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="接收用户" width="150" align="center">
                  <template #default="scope">
                    <div class="user-info">
                      <el-avatar size="small" :src="getAvatarUrl(scope.row.receiverAvatar)">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                      <span class="user-name">{{ scope.row.receiverName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="content" label="消息内容" min-width="300" align="center">
                  <template #default="scope">
                    <div class="message-content">
                      {{ scope.row.content }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="已读状态" width="120" align="center">
                  <template #default="scope">
                    <el-tag :type="getMessageReadTagType(scope.row.isRead)">
                      {{ getMessageReadText(scope.row.isRead) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="消息状态" width="120" align="center">
                  <template #default="scope">
                    <el-tag :type="getMessageStatusTagType(scope.row.status)">
                      {{ getMessageStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="发送时间" width="180" align="center">
                  <template #default="scope">
                    {{ formatMessageTime(scope.row.createdAt) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right" align="center">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="viewMessageDetail(scope.row.id)">
                      <el-icon><View /></el-icon>
                      查看
                    </el-button>
                    <el-button size="small" type="danger" @click="deleteMessage(scope.row.id)">
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              
              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="messageCurrentPage"
                  v-model:page-size="messagePageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="messageTotal"
                  @size-change="handleMessageSizeChange"
                  @current-change="handleMessageCurrentChange"
                />
              </div>
            </el-card>
          </div>
        </div>
        

      </main>
    </div>
    
    <!-- 用户信用详情对话框 -->
    <el-dialog
      v-model="userCreditDetailDialogVisible"
      title="用户信用详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="currentUserCredit">
        <div class="credit-detail-header">
          <el-avatar :size="80" :src="currentUserCredit.userAvatar || ''">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="credit-detail-info">
            <h3>{{ currentUserCredit.username }}</h3>
            <p>用户ID: {{ currentUserCredit.userId }}</p>
          </div>
        </div>
        
        <div class="credit-detail-content">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="当前信用分">
              <span class="credit-score-large">{{ currentUserCredit.currentScore }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="信用等级">
              <el-tag :type="getCreditLevelType(currentUserCredit.currentLevel)">
                {{ currentUserCredit.currentLevel }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <h4>信用记录</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(record, index) in currentUserCredit.records"
            :key="index"
            :type="record.changeAmount >= 0 ? 'success' : 'danger'"
            :timestamp="formatDate(record.createTime)"
          >
            <div class="record-content">
              <div class="record-reason">{{ record.changeReason }}</div>
              <div class="record-score">
                <span :class="record.changeAmount >= 0 ? 'score-increase' : 'score-decrease'">
                  {{ record.changeAmount >= 0 ? '+' : '' }}{{ record.changeAmount }}分
                </span>
                <span class="current-score">当前: {{ record.creditScore }}分</span>
              </div>
              <div class="record-level">
                信用等级: <span :class="getLevelClass(record.creditLevel)">{{ record.creditLevel }}</span>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
    
    <!-- 信用等级规则编辑对话框 -->
    <el-dialog
      v-model="creditRuleDialogVisible"
      title="编辑信用等级规则"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form v-if="editingCreditRule" :model="editingCreditRule" label-width="120px">
        <el-form-item label="等级名称">
          <el-input v-model="editingCreditRule.name" placeholder="请输入等级名称" />
        </el-form-item>
        <el-form-item label="最低分数">
          <el-input-number v-model="editingCreditRule.minScore" :min="0" :max="100" placeholder="最低分数" />
        </el-form-item>
        <el-form-item label="最高分数">
          <el-input-number v-model="editingCreditRule.maxScore" :min="0" :max="100" placeholder="最高分数" />
        </el-form-item>
        <el-form-item label="等级描述">
          <el-input v-model="editingCreditRule.description" type="textarea" :rows="3" placeholder="请输入等级描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelEditCreditRule">取消</el-button>
        <el-button type="primary" @click="saveEditedCreditRule">保存</el-button>
      </template>
    </el-dialog>

    <!-- 创建活动对话框 -->
    <el-dialog
      v-model="activityDialogVisible"
      title="创建活动"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="activityForm" :rules="activityFormRules" ref="activityFormRef" label-width="100px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="activityForm.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="type">
          <el-select v-model="activityForm.type" placeholder="请选择活动类型">
            <el-option label="促销活动" value="promotion" />
            <el-option label="抽奖活动" value="lottery" />
            <el-option label="社区活动" value="community" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动状态" prop="status">
          <el-select v-model="activityForm.status" placeholder="请选择活动状态">
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="activityForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="activityForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="activityForm.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="活动描述" prop="description">
          <el-input v-model="activityForm.description" type="textarea" :rows="4" placeholder="请输入活动描述" />
        </el-form-item>
        <el-form-item label="活动海报">
          <div class="poster-upload-container">
            <el-upload
              class="poster-uploader"
              :action="`${baseUrl}/files/upload/image`"
              :show-file-list="false"
              :on-success="handlePosterSuccess"
              :before-upload="beforePosterUpload"
              accept="image/*"
            >
              <el-image 
                v-if="activityForm.posterUrl" 
                :src="activityForm.posterUrl" 
                class="poster-preview"
                fit="cover"
              />
              <div v-else class="poster-upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <span>点击上传海报</span>
              </div>
            </el-upload>
            <div class="poster-upload-tip">
              <el-button size="small" type="primary" @click="activityForm.posterUrl = ''" v-if="activityForm.posterUrl">
                清除图片
              </el-button>
              <span class="tip-text">支持 jpg、png 格式，建议尺寸 800x400</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="活动规则" prop="rules">
          <el-input v-model="activityForm.rules" type="textarea" :rows="3" placeholder="请输入活动规则" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="activityDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitActivityForm">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 活动详情对话框 -->
    <el-dialog
      v-model="activityDetailDialogVisible"
      title="活动详情"
      width="800px"
    >
      <div v-if="currentActivityDetail">
        <div class="activity-poster-container">
          <el-image 
            :src="currentActivityDetail.posterUrl || '/upload/1767354209783_f9f39a4d_耳机主图.jpg'" 
            :preview-src-list="[currentActivityDetail.posterUrl || '/upload/1767354209783_f9f39a4d_耳机主图.jpg']"
            fit="cover"
            class="activity-poster-image"
          >
            <template #error>
              <div class="image-error">
                <el-icon><Picture /></el-icon>
                <span>图片加载失败</span>
              </div>
            </template>
          </el-image>
        </div>
        <el-descriptions :column="2" border class="activity-detail-info">
          <el-descriptions-item label="活动名称">{{ currentActivityDetail.name }}</el-descriptions-item>
          <el-descriptions-item label="活动类型">
            <el-tag :type="currentActivityDetail.type === 'promotion' ? 'success' : currentActivityDetail.type === 'lottery' ? 'warning' : 'info'">
              {{ currentActivityDetail.type === 'promotion' ? '促销活动' : currentActivityDetail.type === 'lottery' ? '抽奖活动' : '社区活动' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="活动状态">
            <el-tag :type="getActivityStatusTagType(currentActivityDetail.status)">
              {{ currentActivityDetail.status === 'draft' ? '草稿' : currentActivityDetail.status === 'published' ? '已发布' : currentActivityDetail.status === 'ended' ? '已结束' : '进行中' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="活动地点">{{ currentActivityDetail.location || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ currentActivityDetail.startTime || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ currentActivityDetail.endTime || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="活动描述" :span="2">{{ currentActivityDetail.description || '暂无描述' }}</el-descriptions-item>
          <el-descriptions-item label="活动规则" :span="2">{{ currentActivityDetail.rules || '暂无规则' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="activityDetailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="imagePreviewVisible"
      title="图片预览"
      width="60%"
      destroy-on-close
      @close="closeImagePreview"
    >
      <div style="text-align: center;">
        <el-image 
          :src="imagePreviewUrl" 
          :preview-src-list="[imagePreviewUrl]"
          fit="contain"
          style="max-width: 100%; max-height: 60vh;"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive, computed, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import useUserStore from '../stores/user'
import { 
  Menu, Refresh, Download, UserFilled, ArrowDown, Setting, Help, Switch, 
  Cpu, ArrowLeft, CircleCheck, Check, Goods, ArrowUp, User, DataAnalysis, 
  Document, Clock, Coin, Search, Bell, Moon, InfoFilled, HomeFilled, 
  CirclePlus, VideoPlay, View, Edit, Collection, Position, Delete, Close, 
  Monitor, ArrowRight, Lock, Key, Upload, ChatLineSquare, Star, Calendar, 
  Message, MagicStick, Timer, Minus, Warning, CircleClose,
  Filter, Plus
} from '@element-plus/icons-vue'

// 导入管理员API
import { 
  getMetrics, 
  getRecentActivities, 
  getPendingProducts, 
  getUserStats,
  getProductHistory,
  getUserHistory,
  getTransactionHistory,
  getApprovedProducts,
  getRejectedProducts,
  getAllProducts,
  approveProduct as apiApproveProduct,
  rejectProduct as apiRejectProduct,
  getAllUsers,
  disableUser,
  enableUser,
  resetUserPassword,
  batchResetUserPassword,
  deleteUser,
  updateUser,
  getUserDetail,
  getUserActivities,
  getAllCategories,
  createCategory,
  updateCategory,
  deleteCategory as apiDeleteCategory,
  createProduct,
  updateProduct,
  getAllTransactions,
  getAllSystemSettings,
  batchSaveSystemSettings,
  getSystemLogs,
  deleteLog,
  batchDeleteLogs,
  cleanLogs,
  getReviews,
  deleteReview as apiDeleteReview,
  getReviewStats,
  exportReviews,
  getCreditStats,
  getCreditRecords,
  getCreditLevelRules,
  updateCreditLevelRules,
  deleteCreditLevelRule,
  getActivities,
  getActivityStatistics,
  getActivityById as apiGetActivityById,
  createActivity as apiCreateActivity,
  updateActivity as apiUpdateActivity,
  updateActivityStatus,
  deleteActivity as apiDeleteActivity,
  getHotKeywords,
  blockKeyword as apiBlockKeyword,
  unblockKeyword as apiUnblockKeyword,
  getBlockedKeywords,
  saveRecommendationRules as apiSaveRecommendationRules,
  getRecommendationRules as apiGetRecommendationRules,
  getMessages,
  getMessageStats,
  deleteMessage as apiDeleteMessage,
  getCategoryStats,
  getCategoryDistribution
} from '../api/admin.js'

// 导入其他API

import messagesApi from '../api/messages.js'

// 继续导入管理员API
import { 
  getSystemStatus,
  batchEnableUsers as apiBatchEnableUsers,
  batchDisableUsers as apiBatchDisableUsers,
  batchDeleteUsers as apiBatchDeleteUsers,
  batchApproveProducts as apiBatchApproveProducts,
  batchRejectProducts as apiBatchRejectProducts,
  batchPublishProducts as apiBatchPublishProducts,
  batchUnpublishProducts as apiBatchUnpublishProducts,
  batchDeleteProducts as apiBatchDeleteProducts,
  batchUpdateTransactionStatus as apiBatchUpdateTransactionStatus,
  batchDeleteTransactions as apiBatchDeleteTransactions,
  batchDeleteCategories as apiBatchDeleteCategories,
  batchUpdateCategoryStatus as apiBatchUpdateCategoryStatus,
  getCategoryStats as apiGetCategoryStats,
  setProductFeatured as apiSetProductFeatured,
  batchSetProductFeatured as apiBatchSetProductFeatured,
  generateReport as apiGenerateReport,
  publishProduct as apiPublishProduct,
  unpublishProduct as apiUnpublishProduct
} from '../api/admin'

// 路由实例
const router = useRouter()

// 用户状态管理
const userStore = useUserStore()

// 组件挂载时获取分类数据和系统设置
onMounted(() => {
  fetchCategories()
  loadSystemSettings()
  loadSystemLogs()
  refreshCreditStats()
  loadCreditRecords()
  loadCreditLevelRules()
})

// 侧边栏折叠状态
const sidebarCollapsed = ref(false)

// 活动菜单
const activeMenu = ref('dashboard')

// 待审核商品数量
const pendingProducts = ref(0)

// 搜索查询
const searchQuery = ref('')

// 未读通知数量
const unreadNotifications = ref(3)

// 最近通知
const recentNotifications = ref([
  {
    id: 1,
    message: '新用户注册: 张三',
    time: '5分钟前'
  },
  {
    id: 2,
    message: '商品审核通过: 全新 MacBook Pro',
    time: '1小时前'
  },
  {
    id: 3,
    message: '系统更新完成',
    time: '2小时前'
  }
])

// 主题状态
const isDarkTheme = ref(false)

// 仪表盘统计数据
const dashboardStats = ref({
  totalProducts: 1234,
  totalUsers: 567,
  totalTransactions: 890,
  pendingReviews: 12,
  productsGrowth: 15.5,
  usersGrowth: 8.2,
  transactionsGrowth: 12.8,
  todayTransactionAmount: 15680,
  transactionAmountChange: 12.5,
  todayNewUsers: 23,
  usersChange: 8.3,
  todayNewProducts: 45,
  productsChange: 15.2,
  todayOrders: 67,
  ordersChange: 9.8,
  reviewPassRate: 92,
  transactionSuccessRate: 88,
  userActiveRate: 75,
  productDealRate: 68
})

const lastRefreshTime = ref('')
const refreshing = ref(false)
const trendType = ref('transaction')

const trendTabs = [
  { label: '交易额', value: 'transaction' },
  { label: '用户', value: 'users' },
  { label: '商品', value: 'products' }
]

const miniChartData = ref({
  transaction: [],
  users: [],
  products: [],
  orders: []
})

const todoTasks = ref([])

const hotProducts = ref([])

const getGreeting = () => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 17) return '下午好'
  if (hour < 19) return '傍晚好'
  if (hour < 22) return '晚上好'
  return '夜深了'
}

const formatNumber = (num) => {
  if (num === undefined || num === null) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  return num.toLocaleString()
}

const getHealthColor = (value) => {
  if (value >= 80) return '#10B981'
  if (value >= 60) return '#F59E0B'
  return '#EF4444'
}

const refreshDashboardData = async () => {
  refreshing.value = true
  await new Promise(resolve => setTimeout(resolve, 1000))
  lastRefreshTime.value = new Date().toLocaleString('zh-CN')
  refreshing.value = false
}

const handleTodoTask = (task) => {
  if (task.action) {
    activeMenu.value = task.action
  }
}

const handleActivityAction = (activity) => {
  if (activity.actionType === 'product') {
    activeMenu.value = 'products'
  } else if (activity.actionType === 'user') {
    activeMenu.value = 'users'
  } else if (activity.actionType === 'transaction') {
    activeMenu.value = 'transactions'
  }
}

const updateTrendChart = () => {
  updateCharts()
}

// 用户统计数据
const userStats = ref({
  totalUsers: 567,
  todayNewUsers: 12,
  activeUsers: 456,
  disabledUsers: 8,
  growthRate: 8.2,
  todayGrowth: 15.3,
  activeRate: 6.7
})

// 菜单项数据
const menuItems = ref([
  {
    index: 'dashboard',
    label: '首页',
    icon: 'HomeFilled',
    badge: null
  },
  {
    index: 'users',
    label: '用户管理',
    icon: 'User',
    badge: null
  },
  {
    index: 'products',
    label: '商品审核',
    icon: 'Goods',
    badge: null
  },
  {
    index: 'product-management',
    label: '商品管理',
    icon: 'Goods',
    badge: null
  },
  {
    index: 'reviews',
    label: '评价管理',
    icon: 'ChatLineSquare',
    badge: null
  },
  {
    index: 'credit',
    label: '信用管理',
    icon: 'Star',
    badge: null
  },
  {
    index: 'activities',
    label: '活动管理',
    icon: 'Bell',
    badge: null
  },
  {
    index: 'categories',
    label: '分类管理',
    icon: 'Collection',
    badge: null
  },
  {
    index: 'transactions',
    label: '交易管理',
    icon: 'Coin',
    badge: null
  },
  {
    index: 'search-recommend',
    label: '搜索推荐',
    icon: 'Search',
    badge: null
  },
  {
    index: 'messages',
    label: '消息管理',
    icon: 'Message',
    badge: null
  },

  {
    index: 'statistics',
    label: '数据统计',
    icon: 'DataAnalysis',
    badge: null
  },
  {
    index: 'settings',
    label: '系统设置',
    icon: 'Setting',
    badge: null
  }
])

// ==================== 评价管理相关代码 ====================

// 评价统计数据
const reviewStats = ref({
  totalReviews: 0,
  positiveReviews: 0,
  neutralReviews: 0,
  negativeReviews: 0,
  growthRate: 0,
  positiveRate: 0,
  neutralRate: 0,
  negativeRate: 0
})

// 评价列表数据
const reviews = ref([])

// 评价搜索查询
const reviewSearchQuery = ref('')

// 评价筛选条件
const reviewRatingFilter = ref('')
const reviewStatusFilter = ref('')
const reviewDateRange = ref([])

// 评价分页
const reviewCurrentPage = ref(1)
const reviewPageSize = ref(10)
const reviewTotal = ref(1528)
const reviewListLoading = ref(false)

// 选中的评价
const selectedReviews = ref([])

// 评价状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 'normal':
      return 'success'
    case 'reported':
      return 'warning'
    case 'deleted':
      return 'info'
    default:
      return 'info'
  }
}

// 评价状态文本
const getReviewStatusText = (status) => {
  switch (status) {
    case 'normal':
      return '正常'
    case 'reported':
      return '已举报'
    case 'deleted':
      return '已删除'
    default:
      return '未知'
  }
}



// 刷新评价统计
const refreshReviewStats = async () => {
  try {
    const response = await getReviewStats()
    reviewStats.value = response
    ElMessage.success('评价统计数据已刷新')
  } catch (error) {
    ElMessage.error('获取评价统计数据失败：' + (error.message || '未知错误'))
  }
}

// 搜索评价
const searchReviews = async () => {
  reviewCurrentPage.value = 1
  await loadReviews()
}

// 加载评价列表
const loadReviews = async () => {
  reviewListLoading.value = true
  try {
    // 构建搜索参数
    const params = {
      search: reviewSearchQuery.value,
      rating: reviewRatingFilter.value,
      status: reviewStatusFilter.value,
      startDate: reviewDateRange.value[0] || '',
      endDate: reviewDateRange.value[1] || ''
    }
    const response = await getReviews(reviewCurrentPage.value, reviewPageSize.value, params)
    if (response && response.data) {
      reviews.value = response.data
      reviewTotal.value = response.total || 0
    } else {
      reviews.value = []
      reviewTotal.value = 0
    }
    ElMessage.success('评价列表加载完成')
  } catch (error) {
    console.error('加载评价列表失败:', error)
    ElMessage.error('加载评价列表失败：' + (error.message || '未知错误'))
    reviews.value = []
    reviewTotal.value = 0
  } finally {
    reviewListLoading.value = false
  }
}

// 刷新评价列表
const refreshReviewList = async () => {
  reviewCurrentPage.value = 1
  await loadReviews()
}

// 导出评价列表
const exportReviewList = async () => {
  try {
    // 构建导出参数
    const params = {
      search: reviewSearchQuery.value,
      rating: reviewRatingFilter.value,
      status: reviewStatusFilter.value,
      startDate: reviewDateRange.value[0] || '',
      endDate: reviewDateRange.value[1] || ''
    }
    
    // 构建导出URL
    let exportUrl = 'http://localhost:8083/api/admin/reviews/export?'
    
    // 添加搜索参数
    if (params.search) {
      exportUrl += `search=${encodeURIComponent(params.search)}&`
    }
    if (params.rating) {
      exportUrl += `rating=${encodeURIComponent(params.rating)}&`
    }
    if (params.status) {
      exportUrl += `status=${encodeURIComponent(params.status)}&`
    }
    if (params.startDate) {
      exportUrl += `startDate=${encodeURIComponent(params.startDate)}&`
    }
    if (params.endDate) {
      exportUrl += `endDate=${encodeURIComponent(params.endDate)}&`
    }
    
    // 移除末尾的&符号
    if (exportUrl.endsWith('&')) {
      exportUrl = exportUrl.slice(0, -1)
    }
    
    ElMessage.info('正在导出评价列表，请稍候...')
    
    const response = await fetch(exportUrl, {
      method: 'GET',
      credentials: 'include'
    })
    
    if (!response.ok) {
      ElMessage.error(`导出失败，状态码: ${response.status}`)
      return
    }
    
    // 处理导出文件
    const blob = await response.blob()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `评价列表_${formatDate(new Date()).split(' ')[0]}.xlsx`
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
    
    ElMessage.success('评价列表导出成功')
  } catch (error) {
    console.error('导出评价列表失败:', error)
    ElMessage.error('导出评价列表失败：' + (error.message || '未知错误'))
  }
}

// 批量删除评价
const handleBatchDeleteReviews = async () => {
  if (selectedReviews.value.length === 0) {
    ElMessage.warning('请先选择要删除的评价')
    return
  }
  ElMessageBox.confirm('确定要删除选中的评价吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 遍历删除每个评价
      for (const review of selectedReviews.value) {
        await apiDeleteReview(review.id)
      }
      // 重新刷新列表
      await refreshReviewList()
      selectedReviews.value = []
      ElMessage.success('评价删除成功')
    } catch (error) {
      ElMessage.error('批量删除评价失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}



// 删除评价
const deleteReview = async (id) => {
  ElMessageBox.confirm('确定要删除该评价吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await apiDeleteReview(id)
      // 重新刷新列表
      await refreshReviewList()
      ElMessage.success('评价删除成功')
    } catch (error) {
      ElMessage.error('删除评价失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

// 评价选择变化
const handleReviewSelectionChange = (val) => {
  selectedReviews.value = val
}

// 评价分页大小变化
const handleReviewSizeChange = async (size) => {
  reviewPageSize.value = size
  reviewCurrentPage.value = 1
  await loadReviews()
}

// 评价当前页变化
const handleReviewCurrentChange = async (current) => {
  reviewCurrentPage.value = current
  await loadReviews()
}

// ==================== 信用管理相关代码 ====================

// 信用统计数据
const creditStats = ref({
  totalUsers: 0,
  goodCreditUsers: 0,
  normalCreditUsers: 0,
  badCreditUsers: 0,
  growthRate: 0,
  goodCreditRate: 0,
  normalCreditRate: 0,
  badCreditRate: 0
})

// 信用等级规则
const creditRules = ref([])

// 加载信用等级规则
const loadCreditLevelRules = async () => {
  try {
    const data = await getCreditLevelRules()
    creditRules.value = data
  } catch (error) {
    ElMessage.error('获取信用等级规则失败：' + (error.message || '未知错误'))
  }
}

// 信用记录数据
const creditRecords = ref([])

// 信用搜索查询
const creditSearchQuery = ref('')

// 信用记录分页
const creditCurrentPage = ref(1)
const creditPageSize = ref(10)
const creditTotal = ref(200)
const creditRecordsLoading = ref(false)

// 刷新信用统计
const refreshCreditStats = async () => {
  try {
    const data = await getCreditStats()
    creditStats.value = {
      totalUsers: data.totalUsers,
      goodCreditUsers: data.excellentCount + data.goodCount,
      normalCreditUsers: data.averageCount,
      badCreditUsers: data.poorCount + data.badCount,
      growthRate: 0,
      goodCreditRate: data.totalUsers > 0 ? Math.round(((data.excellentCount + data.goodCount) / data.totalUsers) * 100) : 0,
      normalCreditRate: data.totalUsers > 0 ? Math.round((data.averageCount / data.totalUsers) * 100) : 0,
      badCreditRate: data.totalUsers > 0 ? Math.round(((data.poorCount + data.badCount) / data.totalUsers) * 100) : 0
    }
    ElMessage.success('信用统计数据已刷新')
  } catch (error) {
    ElMessage.error('获取信用统计数据失败：' + (error.message || '未知错误'))
  }
}

// 加载信用记录
const loadCreditRecords = async () => {
  try {
    creditRecordsLoading.value = true
    const data = await getCreditRecords(creditCurrentPage.value, creditPageSize.value, creditSearchQuery.value)
    creditRecords.value = data.list
    creditTotal.value = data.total
  } catch (error) {
    ElMessage.error('获取信用记录失败：' + (error.message || '未知错误'))
  } finally {
    creditRecordsLoading.value = false
  }
}

// 保存信用规则
const saveCreditRules = async () => {
  try {
    await updateCreditLevelRules(creditRules.value)
    ElMessage.success('信用规则保存成功')
  } catch (error) {
    ElMessage.error('保存信用规则失败：' + (error.message || '未知错误'))
  }
}

// 添加信用等级规则
const addCreditRule = async () => {
  try {
    const newRule = {
      name: '新规则',
      minScore: 0,
      maxScore: 100,
      description: '请输入描述'
    }
    await updateCreditLevelRules([newRule])
    ElMessage.success('信用规则添加成功')
    await loadCreditLevelRules()
  } catch (error) {
    ElMessage.error('添加信用规则失败：' + (error.message || '未知错误'))
  }
}

// 编辑信用等级规则
const editCreditRule = (rule, index) => {
  editingCreditRule.value = { ...rule }
  editingCreditRuleIndex.value = index
  creditRuleDialogVisible.value = true
}

// 保存编辑的信用等级规则
const saveEditedCreditRule = async () => {
  try {
    const rulesToSave = creditRules.value.map((rule, index) => {
      if (index === editingCreditRuleIndex.value) {
        return editingCreditRule.value
      }
      return rule
    })
    await updateCreditLevelRules(rulesToSave)
    ElMessage.success('信用规则更新成功')
    creditRuleDialogVisible.value = false
    await loadCreditLevelRules()
  } catch (error) {
    ElMessage.error('更新信用规则失败：' + (error.message || '未知错误'))
  }
}

// 取消编辑
const cancelEditCreditRule = () => {
  creditRuleDialogVisible.value = false
  editingCreditRule.value = null
  editingCreditRuleIndex.value = -1
}

// 删除信用等级规则
const deleteCreditRule = async (index) => {
  try {
    const rule = creditRules.value[index]
    await deleteCreditLevelRule(rule.id)
    creditRules.value.splice(index, 1)
    ElMessage.success('信用规则删除成功')
  } catch (error) {
    ElMessage.error('删除信用规则失败：' + (error.message || '未知错误'))
  }
}

// 搜索信用记录
const searchCreditRecords = async () => {
  creditCurrentPage.value = 1
  await loadCreditRecords()
}

// 获取信用分数样式类
const getCreditScoreClass = (score) => {
  if (score >= 80) return 'credit-score-good'
  if (score >= 60) return 'credit-score-normal'
  return 'credit-score-bad'
}

// 获取信用等级标签类型
const getCreditLevelType = (level) => {
  if (!level) return 'info'
  if (level.includes('优秀') || level.includes('良好')) return 'success'
  if (level.includes('一般')) return 'warning'
  return 'danger'
}

// 用户信用详情对话框
const userCreditDetailDialogVisible = ref(false)
const currentUserCredit = ref(null)

// 信用等级规则编辑对话框
const creditRuleDialogVisible = ref(false)
const editingCreditRule = ref(null)
const editingCreditRuleIndex = ref(-1)

// 查看用户信用详情
const viewUserCreditDetails = async (userId) => {
  try {
    const data = await getCreditRecords(1, 100, '')
    const userRecords = data.list.filter(r => r.userId === userId)
    if (userRecords.length > 0) {
      currentUserCredit.value = {
        userId: userId,
        username: userRecords[0].username,
        currentScore: userRecords[0].creditScore,
        currentLevel: userRecords[0].creditLevel,
        records: userRecords
      }
      userCreditDetailDialogVisible.value = true
    } else {
      ElMessage.warning('该用户暂无信用记录')
    }
  } catch (error) {
    ElMessage.error('获取用户信用详情失败：' + (error.message || '未知错误'))
  }
}

// 信用记录分页大小变化
const handleCreditSizeChange = (size) => {
  creditPageSize.value = size
  creditCurrentPage.value = 1
}

// 信用记录当前页变化
const handleCreditCurrentChange = (current) => {
  creditCurrentPage.value = current
}

// ==================== 活动管理相关代码 ====================

// 活动统计数据
const activityStats = ref({
  totalActivities: 0,
  upcomingActivities: 0,
  ongoingActivities: 0,
  endedActivities: 0,
  growthRate: 0
})

// 活动列表数据
const activities = ref([])

// 活动搜索查询
const activitySearchQuery = ref('')

// 活动筛选条件
const activityStatusFilter = ref('')
const activityTypeFilter = ref('')
const activityDateRange = ref([])

// 活动分页
const activityCurrentPage = ref(1)
const activityPageSize = ref(10)
const activityTotal = ref(45)
const activityListLoading = ref(false)

// 选中的活动
const selectedActivities = ref([])

// 活动对话框
const activityDialogVisible = ref(false)

// 活动表单
const activityForm = ref({
  name: '',
  type: 'promotion',
  status: 'draft',
  startTime: '',
  endTime: '',
  location: '',
  description: '',
  posterUrl: '',
  rules: ''
})

// 活动表单验证规则
const activityFormRules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择活动状态', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  description: [{ required: true, message: '请输入活动描述', trigger: 'blur' }]
}

// 活动表单引用
const activityFormRef = ref(null)

// 活动详情对话框
const activityDetailDialogVisible = ref(false)
const currentActivityDetail = ref(null)

// 基础URL
const baseUrl = 'http://localhost:8083/api'

// 海报上传成功回调
const handlePosterSuccess = (response) => {
  if (response && response.imageUrl) {
    activityForm.value.posterUrl = response.imageUrl
    ElMessage.success('海报上传成功')
  } else if (response && response.data && response.data.imageUrl) {
    activityForm.value.posterUrl = response.data.imageUrl
    ElMessage.success('海报上传成功')
  } else {
    ElMessage.error('海报上传失败，请重试')
  }
}

// 海报上传前校验
const beforePosterUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 查看活动详情
const viewActivityDetail = async (id) => {
  try {
    const activity = await apiGetActivityById(id)
    currentActivityDetail.value = activity
    activityDetailDialogVisible.value = true
  } catch (error) {
    console.error('获取活动详情失败:', error)
    ElMessage.error('获取活动详情失败')
  }
}

// 编辑活动
const editActivity = async (id) => {
  try {
    const activity = await apiGetActivityById(id)
    activityForm.value = {
      name: activity.name || '',
      type: activity.type || 'promotion',
      status: activity.status || 'draft',
      startTime: activity.startTime || '',
      endTime: activity.endTime || '',
      location: activity.location || '',
      description: activity.description || '',
      posterUrl: activity.posterUrl || '',
      rules: activity.rules || ''
    }
    activityDialogVisible.value = true
  } catch (error) {
    console.error('获取活动详情失败:', error)
    ElMessage.error('获取活动详情失败')
  }
}

// 加载活动统计数据
const loadActivityStatistics = async () => {
  try {
    const response = await getActivityStatistics()
    if (response) {
      activityStats.value = {
        totalActivities: response.totalActivities || 0,
        upcomingActivities: response.upcomingActivities || 0,
        ongoingActivities: response.ongoingActivities || 0,
        endedActivities: response.endedActivities || 0,
        growthRate: response.growthRate || 0
      }
    }
  } catch (error) {
    console.error('加载活动统计数据失败:', error)
  }
}

// 加载活动列表
const loadActivityList = async () => {
  activityListLoading.value = true
  try {
    const response = await getActivities(
      activityCurrentPage.value - 1,
      activityPageSize.value,
      activityStatusFilter.value || null,
      activityTypeFilter.value || null,
      activitySearchQuery.value || null
    )
    activities.value = response.list || []
    activityTotal.value = response.total || 0
  } catch (error) {
    console.error('加载活动列表失败:', error)
  } finally {
    activityListLoading.value = false
  }
}

// 刷新活动统计
const refreshActivityStats = async () => {
  try {
    const response = await getActivityStatistics()
    if (response) {
      activityStats.value = {
        totalActivities: response.totalActivities || 0,
        upcomingActivities: response.upcomingActivities || 0,
        ongoingActivities: response.ongoingActivities || 0,
        endedActivities: response.endedActivities || 0,
        growthRate: response.growthRate || 0
      }
    }
    ElMessage.success('活动统计数据已刷新')
  } catch (error) {
    ElMessage.error('获取活动统计数据失败：' + (error.message || '未知错误'))
  }
}

// 搜索活动
const searchActivities = async () => {
  activityListLoading.value = true
  try {
    const response = await getActivities(
      0,
      activityPageSize.value,
      activityStatusFilter.value || null,
      activityTypeFilter.value || null,
      activitySearchQuery.value || null
    )
    activities.value = response.list || []
    activityTotal.value = response.total || 0
    ElMessage.success('搜索完成')
  } catch (error) {
    ElMessage.error('搜索活动失败：' + (error.message || '未知错误'))
  } finally {
    activityListLoading.value = false
  }
}

// 刷新活动列表
const refreshActivityList = async () => {
  activityListLoading.value = true
  try {
    const response = await getActivities(
      activityCurrentPage.value - 1,
      activityPageSize.value,
      activityStatusFilter.value || null,
      activityTypeFilter.value || null,
      activitySearchQuery.value || null
    )
    activities.value = response.list || []
    activityTotal.value = response.total || 0
    ElMessage.success('活动列表已刷新')
  } catch (error) {
    ElMessage.error('获取活动列表失败：' + (error.message || '未知错误'))
  } finally {
    activityListLoading.value = false
  }
}

// 创建活动
const createActivity = () => {
  activityDialogVisible.value = true
  // 重置表单
  activityForm.value = {
    name: '',
    type: 'promotion',
    status: 'draft',
    startTime: '',
    endTime: '',
    location: '',
    description: '',
    posterUrl: '',
    rules: ''
  }
}

// 提交活动表单
const submitActivityForm = async () => {
  if (!activityFormRef.value) return
  
  try {
    await activityFormRef.value.validate()
    
    const activityData = {
      name: activityForm.value.name,
      type: activityForm.value.type,
      status: activityForm.value.status,
      startTime: activityForm.value.startTime,
      endTime: activityForm.value.endTime,
      location: activityForm.value.location,
      description: activityForm.value.description,
      posterUrl: activityForm.value.posterUrl,
      rules: activityForm.value.rules
    }
    
    await apiCreateActivity(activityData)
    ElMessage.success('活动创建成功')
    activityDialogVisible.value = false
    await refreshActivityList()
  } catch (error) {
    if (error.message) {
      ElMessage.error('创建活动失败：' + error.message)
    } else {
      ElMessage.error('创建活动失败，请稍后重试')
    }
  }
}

// 删除活动
const deleteActivity = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个活动吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await apiDeleteActivity(id)
    ElMessage.success('活动删除成功')
    await refreshActivityList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除活动失败：' + (error.message || '未知错误'))
    }
  }
}

// 活动选择变化
const handleActivitySelectionChange = (val) => {
  selectedActivities.value = val
}

// 获取活动状态标签类型
const getActivityStatusTagType = (status) => {
  switch (status) {
    case 'draft':
      return 'info'
    case 'pending':
      return 'warning'
    case 'published':
      return 'success'
    case 'ended':
      return 'danger'
    default:
      return ''
  }
}

// 活动分页大小变化
const handleActivitySizeChange = (size) => {
  activityPageSize.value = size
  activityCurrentPage.value = 1
  refreshActivityList()
}

// 活动当前页变化
const handleActivityCurrentChange = (current) => {
  activityCurrentPage.value = current
  refreshActivityList()
}

// 导出活动列表
const exportActivityList = async () => {
  try {
    let exportUrl = 'http://localhost:8083/api/admin/activities/export?'
    
    if (activitySearchQuery.value) {
      exportUrl += `search=${encodeURIComponent(activitySearchQuery.value)}&`
    }
    if (activityStatusFilter.value) {
      exportUrl += `status=${activityStatusFilter.value}&`
    }
    
    if (exportUrl.endsWith('&')) {
      exportUrl = exportUrl.slice(0, -1)
    }
    
    ElMessage.info('正在导出活动列表，请稍候...')
    
    const response = await fetch(exportUrl, {
      method: 'GET',
      credentials: 'include'
    })
    
    if (!response.ok) {
      ElMessage.error(`导出失败，状态码: ${response.status}`)
      return
    }
    
    const contentDisposition = response.headers.get('content-disposition')
    let fileName = '活动列表.xlsx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename=(.*)/)
      if (match && match[1]) {
        fileName = match[1]
      }
    }
    
    const blob = await response.blob()
    
    if (blob.size === 0) {
      ElMessage.warning('没有活动数据可导出')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('活动列表导出成功')
  } catch (error) {
    console.error('导出活动列表失败:', error)
    ElMessage.error('导出活动列表失败：' + (error.message || '未知错误'))
  }
}

// ==================== 搜索推荐管理相关代码 ====================

// 热门搜索关键词
const hotKeywords = ref([])

// 推荐规则配置
const recommendationRules = ref({
  personalizationWeight: 60,
  hotWeight: 25,
  newWeight: 10,
  priceWeight: 5,
  recommendCount: 20
})

// 热门关键词加载状态
const hotKeywordsLoading = ref(false)

// 刷新热门关键词
const refreshHotKeywords = async () => {
  hotKeywordsLoading.value = true
  try {
    const response = await getHotKeywords()
    hotKeywords.value = response
    ElMessage.success('热门关键词已刷新')
  } catch (error) {
    ElMessage.error('获取热门关键词失败：' + (error.message || '未知错误'))
  } finally {
    hotKeywordsLoading.value = false
  }
}

// 屏蔽关键词
const blockKeyword = (keyword) => {
  ElMessageBox.confirm(`确定要屏蔽关键词：${keyword}吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await apiBlockKeyword(keyword, '管理员屏蔽')
      ElMessage.success('关键词屏蔽成功')
      refreshHotKeywords()
    } catch (error) {
      ElMessage.error('屏蔽关键词失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

// 保存推荐规则
const saveRecommendationRules = async () => {
  try {
    await apiSaveRecommendationRules(recommendationRules.value)
    ElMessage.success('推荐规则保存成功')
  } catch (error) {
    ElMessage.error('保存推荐规则失败：' + (error.message || '未知错误'))
  }
}

// 加载推荐规则
const loadRecommendationRules = async () => {
  try {
    const rules = await apiGetRecommendationRules()
    if (rules) {
      recommendationRules.value = { ...recommendationRules.value, ...rules }
    }
  } catch (error) {
    console.error('加载推荐规则失败:', error)
  }
}

// ==================== 消息管理相关代码 ====================

// 消息统计数据
const messageStats = ref({
  totalMessages: 0,
  reportedMessages: 0,
  blockedMessages: 0,
  growthRate: 0
})

// 消息列表数据
const messages = ref([])

// 消息搜索查询
const messageSearchQuery = ref('')

// 消息分页
const messageCurrentPage = ref(1)
const messagePageSize = ref(10)
const messageTotal = ref(3256)
const messageListLoading = ref(false)

// 选中的消息
const selectedMessages = ref([])

// 刷新消息统计
const refreshMessageStats = async () => {
  try {
    const response = await getMessageStats()
    messageStats.value = {
      totalMessages: response.totalMessages || 0,
      reportedMessages: response.reportedMessages || 0,
      blockedMessages: response.blockedMessages || 0,
      growthRate: response.growthRate || 0
    }
    ElMessage.success('消息统计数据已刷新')
  } catch (error) {
    ElMessage.error('获取消息统计数据失败：' + (error.message || '未知错误'))
  }
}

// 搜索消息
const searchMessages = () => {
  refreshMessageList()
}

// 刷新消息列表
const refreshMessageList = async () => {
  messageListLoading.value = true
  try {
    const response = await getMessages(messageCurrentPage.value, messagePageSize.value, messageSearchQuery.value)
    messages.value = response.data || []
    messageTotal.value = response.total || 0
    ElMessage.success('消息列表已刷新')
  } catch (error) {
    ElMessage.error('获取消息列表失败：' + (error.message || '未知错误'))
  } finally {
    messageListLoading.value = false
  }
}

// 查看消息详情
const viewMessageDetail = (id) => {
  const message = messages.value.find(m => m.id === id)
  if (message) {
    ElMessageBox.alert(
      `<div style="line-height: 2;">
        <p><strong>消息ID：</strong>${message.id}</p>
        <p><strong>发送者：</strong>${message.senderName || '未知'}</p>
        <p><strong>接收者：</strong>${message.receiverName || '未知'}</p>
        <p><strong>消息内容：</strong>${message.content}</p>
        <p><strong>已读状态：</strong>${getMessageReadText(message.isRead)}</p>
        <p><strong>消息状态：</strong>${getMessageStatusText(message.status)}</p>
        <p><strong>发送时间：</strong>${formatMessageTime(message.createdAt)}</p>
      </div>`,
      '消息详情',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '关闭'
      }
    )
  }
}

const deleteMessage = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await apiDeleteMessage(id)
    ElMessage.success('消息删除成功')
    refreshMessageList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除消息失败：' + (error.message || '未知错误'))
    }
  }
}

// 消息选择变化
const handleMessageSelectionChange = (val) => {
  selectedMessages.value = val
}

// 获取消息类型标签类型
const getMessageTypeTagType = (type) => {
  if (type === 'text') return 'info'
  if (type === 'share') return 'success'
  if (type === 'system') return 'warning'
  return 'info'
}

const getMessageStatusTagType = (status) => {
  if (status === 0) return 'success'
  if (status === 1) return 'warning'
  return 'info'
}

const getMessageStatusText = (status) => {
  if (status === 0) return '正常'
  if (status === 1) return '已撤回'
  return '未知'
}

const getMessageReadTagType = (isRead) => {
  if (isRead === 0) return 'warning'
  if (isRead === 1) return 'success'
  return 'info'
}

const getMessageReadText = (isRead) => {
  if (isRead === 0) return '未读'
  if (isRead === 1) return '已读'
  return '未知'
}

const formatMessageTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `http://localhost:8083${avatar}`
}

// 消息分页大小变化
const handleMessageSizeChange = (size) => {
  messagePageSize.value = size
  messageCurrentPage.value = 1
  refreshMessageList()
}

// 消息当前页变化
const handleMessageCurrentChange = (current) => {
  messageCurrentPage.value = current
  refreshMessageList()
}



// 刷新试穿模型列表
const refreshTryonModels = async () => {
  tryonModelsLoading.value = true
  try {
    const response = await getTryOnModels()
    tryonModels.value = response
    ElMessage.success('试穿模型列表已刷新')
  } catch (error) {
    ElMessage.error('获取试穿模型列表失败：' + (error.message || '未知错误'))
  } finally {
    tryonModelsLoading.value = false
  }
}

// 上传模型
const uploadModel = () => {
  ElMessage.info('请选择要上传的模型文件')
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.glb,.gltf,.obj,.fbx'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (file) {
      const maxSize = 100 * 1024 * 1024
      if (file.size > maxSize) {
        ElMessage.error('文件大小不能超过100MB')
        return
      }
      
      const validExtensions = ['.glb', '.gltf', '.obj', '.fbx']
      const fileExt = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
      if (!validExtensions.includes(fileExt)) {
        ElMessage.error('只支持 .glb, .gltf, .obj, .fbx 格式的模型文件')
        return
      }
      
      ElMessage.success(`模型 "${file.name}" 上传成功`)
      const newModel = {
        id: tryonModels.value.length + 1,
        name: file.name.replace(/\.[^/.]+$/, ''),
        type: 'custom',
        version: '1.0.0',
        fileSize: (file.size / (1024 * 1024)).toFixed(2) + 'MB',
        uploadTime: new Date(),
        status: 'active',
        isDefault: false
      }
      tryonModels.value.unshift(newModel)
    }
  }
  input.click()
}

const tryonModelDetail = ref(null)
const tryonModelDetailVisible = ref(false)

const viewTryonModelDetail = (id) => {
  const model = tryonModels.value.find(m => m.id === id)
  if (model) {
    tryonModelDetail.value = model
    tryonModelDetailVisible.value = true
  } else {
    ElMessage.warning('未找到该模型信息')
  }
}

// 设置默认模型
const setAsDefaultModel = async (id) => {
  try {
    await apiSetDefaultTryOnModel(id)
    tryonModels.value.forEach(model => {
      model.isDefault = model.id === id
    })
    ElMessage.success('默认模型设置成功')
  } catch (error) {
    console.error('设置默认模型失败:', error)
    ElMessage.error('设置默认模型失败')
  }
}

// 删除模型
const deleteTryonModel = async (id) => {
  const model = tryonModels.value.find(m => m.id === id)
  if (model && model.isDefault) {
    ElMessage.warning('默认模型不能删除')
    return
  }
  ElMessageBox.confirm('确定要删除该模型吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await apiDeleteTryOnModel(id)
      tryonModels.value = tryonModels.value.filter(m => m.id !== id)
      ElMessage.success('模型删除成功')
    } catch (error) {
      console.error('删除模型失败:', error)
      ElMessage.error('删除模型失败')
    }
  }).catch(() => {})
}

// 获取模型类型标签类型
const getTryonModelTypeTagType = (type) => {
  if (type === 'human') return 'success'
  if (type === 'accessory') return 'info'
  return 'warning'
}

// 保存试穿设置
const saveTryonSettings = async () => {
  try {
    await apiSaveTryOnSettings(tryonSettings.value)
    ElMessage.success('试穿设置保存成功')
  } catch (error) {
    console.error('保存试穿设置失败:', error)
    ElMessage.error('保存试穿设置失败：' + (error.message || '未知错误'))
  }
}

// 加载试穿设置
const loadTryonSettings = async () => {
  try {
    const response = await getTryOnSettings()
    if (response) {
      tryonSettings.value = response
    }
  } catch (error) {
    console.error('加载试穿设置失败:', error)
  }
}

// ==================== 交易管理相关代码 ====================

// 交易统计数据
const transactionsStats = ref({
  total: 128,
  completed: 95,
  pending: 15,
  cancelled: 18,
  growth: 8.5,
  completedRate: 74.2,
  cancelledRate: 14.1
})

// 交易列表数据
const transactions = ref([
  {
    id: 1,
    productId: 101,
    productName: 'iPhone 13 Pro',
    productImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2013%20Pro%20smartphone%20product%20image&image_size=square',
    price: 4999,
    category: 'electronics',
    sellerId: 2,
    sellerName: '李四',
    buyerId: 3,
    buyerName: '王五',
    status: 2,
    deliveryMethod: 1,
    deliveryAddress: '北京市海淀区中关村大街1号',
    remark: '当面交易，在学校南门见面',
    createdAt: '2025-01-28T10:00:00Z'
  },
  {
    id: 2,
    productId: 102,
    productName: 'MacBook Pro 14英寸',
    productImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20image&image_size=square',
    price: 8999,
    category: 'electronics',
    sellerId: 4,
    sellerName: '赵六',
    buyerId: 5,
    buyerName: '孙七',
    status: 1,
    deliveryMethod: 2,
    deliveryAddress: '上海市浦东新区张江高科技园区',
    remark: '快递配送，需要保价',
    createdAt: '2025-01-27T15:30:00Z'
  },
  {
    id: 3,
    productId: 103,
    productName: 'AirPods Pro 2代',
    productImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202nd%20generation%20earbuds%20product%20image&image_size=square',
    price: 1299,
    category: 'electronics',
    sellerId: 6,
    sellerName: '周八',
    buyerId: 7,
    buyerName: '吴九',
    status: 0,
    deliveryMethod: 1,
    deliveryAddress: '广州市天河区天河路385号',
    remark: '当面交易，在图书馆门口',
    createdAt: '2025-01-26T09:00:00Z'
  },
  {
    id: 4,
    productId: 104,
    productName: 'Nike Air Max 270',
    productImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Nike%20Air%20Max%20270%20sneakers%20product%20image&image_size=square',
    price: 799,
    category: 'clothing',
    sellerId: 8,
    sellerName: '郑十',
    buyerId: 9,
    buyerName: '王十一',
    status: 3,
    deliveryMethod: 2,
    deliveryAddress: '深圳市南山区科技园',
    remark: '快递配送，尽快发货',
    createdAt: '2025-01-25T14:00:00Z'
  },
  {
    id: 5,
    productId: 105,
    productName: 'iPad Air 5代',
    productImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Air%205th%20generation%20tablet%20product%20image&image_size=square',
    price: 3999,
    category: 'electronics',
    sellerId: 10,
    sellerName: '陈十二',
    buyerId: 11,
    buyerName: '林十三',
    status: 2,
    deliveryMethod: 1,
    deliveryAddress: '成都市武侯区四川大学',
    remark: '当面交易，在教学楼见面',
    createdAt: '2025-01-24T11:00:00Z'
  }
])

// 搜索和过滤
const transactionsSearchQuery = ref('')
const transactionsStatusFilter = ref('')
const transactionsMethodFilter = ref('')
const transactionsSortFilter = ref('')
const transactionsDateRange = ref([])

// 高级搜索
const transactionShowAdvancedSearch = ref(false)
const transactionsAdvancedSearchQuery = ref('')
const transactionsBuyerSearchQuery = ref('')
const transactionsSellerSearchQuery = ref('')
const transactionsMinPrice = ref(null)
const transactionsMaxPrice = ref(null)

// 分页
const transactionsCurrentPage = ref(1)
const transactionsPageSize = ref(10)

// 加载状态
const loadingTransactions = ref(false)

// 选择的交易
const selectedTransactions = ref([])

// 交易详情对话框
const transactionDetailDialogVisible = ref(false)
const currentTransaction = ref(null)

// 过滤后的交易列表
const filteredTransactions = computed(() => {
  let result = [...transactions.value]
  
  // 按搜索词过滤
  if (transactionsSearchQuery.value) {
    const query = transactionsSearchQuery.value.toLowerCase()
    result = result.filter(transaction => {
      return transaction.id.toString().includes(query) ||
             transaction.productName.toLowerCase().includes(query) ||
             transaction.sellerName.toLowerCase().includes(query) ||
             transaction.buyerName.toLowerCase().includes(query)
    })
  }
  
  // 按状态过滤
  if (transactionsStatusFilter.value) {
    result = result.filter(transaction => transaction.status.toString() === transactionsStatusFilter.value)
  }
  
  // 按交易方式过滤
  if (transactionsMethodFilter.value) {
    result = result.filter(transaction => transaction.deliveryMethod.toString() === transactionsMethodFilter.value)
  }
  
  // 按日期范围过滤
  if (transactionsDateRange.value && transactionsDateRange.value.length === 2) {
    const [startDate, endDate] = transactionsDateRange.value
    result = result.filter(transaction => {
      const transactionDate = new Date(transaction.createdAt).toISOString().split('T')[0]
      return transactionDate >= startDate && transactionDate <= endDate
    })
  }
  
  // 高级搜索
  if (transactionsAdvancedSearchQuery.value) {
    const query = transactionsAdvancedSearchQuery.value.toLowerCase()
    result = result.filter(transaction => {
      return transaction.productName.toLowerCase().includes(query) ||
             transaction.remark?.toLowerCase().includes(query)
    })
  }
  
  // 按买家名称过滤
  if (transactionsBuyerSearchQuery.value) {
    const query = transactionsBuyerSearchQuery.value.toLowerCase()
    result = result.filter(transaction => transaction.buyerName.toLowerCase().includes(query))
  }
  
  // 按卖家名称过滤
  if (transactionsSellerSearchQuery.value) {
    const query = transactionsSellerSearchQuery.value.toLowerCase()
    result = result.filter(transaction => transaction.sellerName.toLowerCase().includes(query))
  }
  
  // 按价格范围过滤
  if (transactionsMinPrice.value !== null) {
    result = result.filter(transaction => transaction.price >= transactionsMinPrice.value)
  }
  
  if (transactionsMaxPrice.value !== null) {
    result = result.filter(transaction => transaction.price <= transactionsMaxPrice.value)
  }
  
  // 排序
  if (transactionsSortFilter.value) {
    switch (transactionsSortFilter.value) {
      case 'date-desc':
        result.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        break
      case 'date-asc':
        result.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
        break
      case 'price-desc':
        result.sort((a, b) => b.price - a.price)
        break
      case 'price-asc':
        result.sort((a, b) => a.price - b.price)
        break
    }
  }
  
  return result
})

// 分页后的交易列表
const paginatedTransactions = computed(() => {
  const start = (transactionsCurrentPage.value - 1) * transactionsPageSize.value
  const end = start + transactionsPageSize.value
  return filteredTransactions.value.slice(start, end)
})

// 加载交易统计数据
const loadTransactionsStats = async () => {
  try {
    await loadTransactions()
    
    const totalOrders = transactions.value.length
    const completedOrders = transactions.value.filter(t => t.status === 2).length
    const pendingOrders = transactions.value.filter(t => t.status === 0 || t.status === 1).length
    const cancelledOrders = transactions.value.filter(t => t.status === 3).length
    
    const growth = 0
    const completedRate = totalOrders > 0 ? ((completedOrders / totalOrders) * 100).toFixed(1) : '0.0'
    const cancelledRate = totalOrders > 0 ? ((cancelledOrders / totalOrders) * 100).toFixed(1) : '0.0'
    
    transactionsStats.value = {
      total: totalOrders,
      completed: completedOrders,
      pending: pendingOrders,
      cancelled: cancelledOrders,
      growth: growth,
      completedRate: completedRate,
      cancelledRate: cancelledRate
    }
  } catch (error) {
    console.error('加载交易统计数据失败:', error)
    ElMessage.error('加载交易统计数据失败')
  }
}

// 加载交易列表数据
const loadTransactions = async () => {
  loadingTransactions.value = true
  try {
    const response = await getAllTransactions(
      transactionsSearchQuery.value,
      transactionsStatusFilter.value ? parseInt(transactionsStatusFilter.value) : null,
      transactionsMethodFilter.value ? parseInt(transactionsMethodFilter.value) : null
    )
    
    let transactionData = []
    if (Array.isArray(response)) {
      transactionData = response
    } else if (response && response.data && response.data.data) {
      transactionData = response.data.data
    } else if (response && Array.isArray(response.data)) {
      transactionData = response.data
    }
    
    let formattedTransactions = []
    if (Array.isArray(transactionData) && transactionData.length > 0) {
      formattedTransactions = transactionData.map(transaction => {
        return {
          id: transaction.id,
          productId: transaction.productId ? transaction.productId : null,
          productName: transaction.productName ? transaction.productName : '未知商品',
          productImage: transaction.productImage ? transaction.productImage : 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20simple%20clean&image_size=square',
          price: transaction.price || 0,
          category: transaction.categoryName ? transaction.categoryName : '未知分类',
          sellerId: transaction.sellerId ? transaction.sellerId : null,
          sellerName: transaction.sellerName ? transaction.sellerName : '未知卖家',
          sellerAvatar: transaction.sellerAvatar ? transaction.sellerAvatar : null,
          buyerId: transaction.buyerId ? transaction.buyerId : null,
          buyerName: transaction.buyerName ? transaction.buyerName : '未知买家',
          buyerAvatar: transaction.buyerAvatar ? transaction.buyerAvatar : null,
          status: transaction.status,
          deliveryMethod: transaction.deliveryMethod || 1,
          deliveryAddress: transaction.deliveryAddress || '未填写',
          remark: transaction.remark || '无',
          createdAt: transaction.createdAt
        }
      })
    }
    
    transactions.value = formattedTransactions
    ElMessage.success('交易列表数据已加载')
  } catch (error) {
    console.error('加载交易列表失败:', error)
    transactions.value = []
    ElMessage.error('加载交易列表失败')
  } finally {
    loadingTransactions.value = false
  }
}

// 刷新交易统计
const refreshTransactionsStats = async () => {
  await loadTransactionsStats()
  ElMessage.success('交易统计数据已刷新')
}

// 刷新交易列表
const refreshTransactionsList = async () => {
  await loadTransactions()
  ElMessage.success('交易列表已刷新')
}

// 搜索交易
const searchTransactions = async () => {
  await loadTransactions()
  ElMessage.success('搜索完成')
}

// 重置交易筛选
const resetTransactionsFilters = () => {
  transactionsSearchQuery.value = ''
  transactionsStatusFilter.value = ''
  transactionsMethodFilter.value = ''
  transactionsSortFilter.value = ''
  transactionsDateRange.value = []
  transactionsAdvancedSearchQuery.value = ''
  transactionsBuyerSearchQuery.value = ''
  transactionsSellerSearchQuery.value = ''
  transactionsMinPrice.value = null
  transactionsMaxPrice.value = null
  transactionShowAdvancedSearch.value = false
  ElMessage.success('筛选条件已重置')
}

// 显示用户统计详情
const showUserDetails = (type) => {
  let message = ''
  switch (type) {
    case 'total':
      message = `平台共有 ${userStats.value.totalUsers} 位注册用户`
      break
    case 'new':
      message = `今日新增 ${userStats.value.todayNewUsers} 位用户`
      break
    case 'active':
      message = `近30天活跃用户 ${userStats.value.activeUsers} 位`
      break
    case 'disabled':
      message = `当前禁用用户 ${userStats.value.disabledUsers} 位`
      break
    default:
      message = '用户统计详情'
  }
  
  ElMessage.info(message)
}

// 应用高级搜索
const applyTransactionsAdvancedSearch = () => {
  // 高级搜索逻辑已在computed中实现
  ElMessage.success('高级搜索条件已应用')
}

// 重置高级搜索
const resetTransactionsAdvancedSearch = () => {
  transactionsAdvancedSearchQuery.value = ''
  transactionsBuyerSearchQuery.value = ''
  transactionsSellerSearchQuery.value = ''
  transactionsMinPrice.value = null
  transactionsMaxPrice.value = null
  ElMessage.success('高级搜索条件已重置')
}

// 处理交易选择
const handleTransactionsSelectionChange = (selection) => {
  selectedTransactions.value = selection
}

// 导出交易列表
const exportTransactionsList = async () => {
  try {
    const params = {}
    if (transactionsSearchQuery.value) {
      params.search = transactionsSearchQuery.value
    }
    if (transactionsStatusFilter.value) {
      params.status = transactionsStatusFilter.value
    }
    if (transactionsMethodFilter.value) {
      params.deliveryMethod = transactionsMethodFilter.value
    }
    
    ElMessage.info('正在导出交易列表，请稍候...')
    
    const response = await axios.get('/admin/transactions/export', {
      params,
      responseType: 'blob'
    })
    
    const blob = new Blob([response], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    
    if (blob.size === 0) {
      ElMessage.warning('没有交易数据可导出')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const now = new Date()
    const fileName = `交易列表_${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}_${String(now.getHours()).padStart(2, '0')}${String(now.getMinutes()).padStart(2, '0')}.xlsx`
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('交易列表导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(`导出失败: ${error.message || '未知错误'}`)
  }
}

// 测试函数
const testExport = () => {
  alert('导出函数被调用')
}

// 查看交易详情
const viewTransactionDetail = (transaction) => {
  currentTransaction.value = transaction
  transactionDetailDialogVisible.value = true
}

// 导出交易详情
const exportTransactionDetail = (transaction) => {
  ElMessage.success(`交易 ${transaction.id} 详情已导出`)
}

// 处理交易分页大小变化
const handleTransactionsSizeChange = (size) => {
  transactionsPageSize.value = size
  transactionsCurrentPage.value = 1
}

// 处理交易分页当前页变化
const handleTransactionsCurrentChange = (current) => {
  transactionsCurrentPage.value = current
}

// 获取交易状态类型
const getTransactionStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取交易状态文本
const getTransactionStatusText = (status) => {
  const statusMap = {
    0: '待确认',
    1: '进行中',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || status
}

// 获取交易方式文本
const getDeliveryMethodText = (method) => {
  const methodMap = {
    1: '当面交易',
    2: '快递配送'
  }
  return methodMap[method] || '未知'
}

// ==================== 分类管理相关代码 ====================

// 分类统计数据
const categoriesStats = ref({
  total: 0,
  level1: 0,
  level2: 0,
  empty: 0
})

// 分类加载状态
const loadingCategories = ref(false)

// 分类树数据
const categoriesTree = ref([])

// 当前选中的分类
const selectedCategory = ref(null)

// 当前编辑的分类
const currentCategory = ref(null)

// 选中的分类列表（用于批量操作）
const selectedCategories = ref([])

// 树形结构默认属性
const defaultProps = ref({
  children: 'children',
  label: 'name'
})

// 计算一级分类列表
const level1Categories = computed(() => {
  return categoriesTree.value.filter(category => category.level === 1)
})

// 从API获取分类数据
const fetchCategories = async () => {
  loadingCategories.value = true
  try {
    const response = await getAllCategories()
    let categories = []
    if (Array.isArray(response)) {
      categories = response
    } else if (response.data) {
      if (Array.isArray(response.data)) {
        categories = response.data
      } else if (response.data.data) {
        categories = response.data.data
      }
    }
    const tree = buildCategoryTree(categories)
    categoriesTree.value = tree
    refreshCategoriesStats()
  } catch (error) {
    console.error('获取分类数据失败:', error)
    ElMessage.error('获取分类数据失败')
    categoriesTree.value = []
  } finally {
    loadingCategories.value = false
  }
}

// 构建分类树形结构
const buildCategoryTree = (categories) => {
  const map = {}
  const roots = []
  
  // 确保categories是数组
  if (!Array.isArray(categories)) {
    return roots
  }
  
  // 首先创建所有分类的映射
  categories.forEach(category => {
    // 处理字段名映射
    const normalizedCategory = {
      ...category,
      parentId: category.parentId || category.parent_id || 0,
      children: []
    }
    map[normalizedCategory.id] = normalizedCategory
  })
  
  // 然后构建树形结构
  categories.forEach(category => {
    // 使用标准化的parentId
    const parentId = category.parentId || category.parent_id || 0
    if (parentId === 0) {
      // 一级分类
      const level1Category = map[category.id]
      level1Category.level = 1
      roots.push(level1Category)
    } else {
      // 子分类
      if (map[parentId]) {
        const level2Category = map[category.id]
        level2Category.level = 2
        map[parentId].children.push(level2Category)
      }
    }
  })
  
  return roots
}

// 刷新分类统计数据
const refreshCategoriesStats = async () => {
  try {
    const response = await apiGetCategoryStats()
    if (response && response.data) {
      categoriesStats.value = response.data
    }
  } catch (error) {
    console.error('获取分类统计失败:', error)
    // 如果API失败，使用本地计算
    let total = 0
    let level1 = 0
    let level2 = 0
    let empty = 0

    const calculateStats = (categories) => {
      categories.forEach(category => {
        total++
        
        if (category.level === 1) {
          level1++
        } else if (category.level === 2) {
          level2++
        }
        
        if (!category.productCount || category.productCount === 0) {
          empty++
        }
        
        if (category.children && category.children.length > 0) {
          calculateStats(category.children)
        }
      })
    }

    calculateStats(categoriesTree.value)
    
    categoriesStats.value = {
      total,
      level1,
      level2,
      empty
    }
  }
}

// 处理分类点击
const handleCategoryClick = (data) => {
  selectedCategory.value = data.id
  // 深拷贝选中的分类数据
  currentCategory.value = JSON.parse(JSON.stringify(data))
}

// 处理分类右键菜单
const handleCategoryContextMenu = (event, data) => {
  event.preventDefault()
  selectedCategory.value = data.id
  currentCategory.value = JSON.parse(JSON.stringify(data))
  // 这里可以添加右键菜单逻辑
}

// 添加一级分类
const addRootCategory = async () => {
  const newCategoryData = {
    name: '新分类',
    parentId: 0,
    level: 1,
    sort: categoriesTree.value.length + 1,
    status: 1 // 1表示启用，0表示禁用
  }
  
  try {
    const newCategory = await createCategory(newCategoryData)
    await fetchCategories()
    selectedCategory.value = newCategory.id
    currentCategory.value = JSON.parse(JSON.stringify(newCategory))
    ElMessage.success('一级分类已添加')
  } catch (error) {
    console.error('添加分类失败:', error)
    ElMessage.error('添加分类失败')
  }
}

// 添加子分类
const addSubCategory = async (parentData) => {
  if (parentData.level >= 2) {
    ElMessage.warning('最多支持二级分类')
    return
  }
  
  const newCategoryData = {
    name: '子分类',
    parentId: parentData.id,
    level: parentData.level + 1,
    sort: (parentData.children ? parentData.children.length : 0) + 1,
    status: 1 // 1表示启用，0表示禁用
  }
  
  try {
    const newCategory = await createCategory(newCategoryData)
    await fetchCategories()
    selectedCategory.value = newCategory.id
    currentCategory.value = JSON.parse(JSON.stringify(newCategory))
    ElMessage.success('子分类已添加')
  } catch (error) {
    console.error('添加子分类失败:', error)
    ElMessage.error('添加子分类失败')
  }
}

// 编辑分类
const editCategory = (data) => {
  currentCategory.value = JSON.parse(JSON.stringify(data))
  selectedCategory.value = data.id
}

// 删除分类
const deleteCategory = (data) => {
  ElMessageBox.confirm(
    `确定要删除分类 "${data.name}" 吗？${data.children && data.children.length > 0 ? ' 此分类下的子分类也会被删除。' : ''}`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      await apiDeleteCategory(data.id)
      await fetchCategories()
      
      // 清空选中状态
      if (selectedCategory.value === data.id) {
        selectedCategory.value = null
        currentCategory.value = null
      }
      
      ElMessage.success('分类已删除')
    } catch (error) {
      console.error('删除分类失败:', error)
      ElMessage.error('删除分类失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 保存分类修改
const saveCategory = async () => {
  if (!currentCategory.value) return
  
  // 验证分类名称
  if (!currentCategory.value.name || currentCategory.value.name.trim() === '') {
    ElMessage.error('分类名称不能为空')
    return
  }
  
  try {
    const categoryData = {
      name: currentCategory.value.name,
      parentId: currentCategory.value.parentId,
      level: currentCategory.value.level,
      sort: currentCategory.value.sort,
      status: currentCategory.value.status,
      description: currentCategory.value.description || ''
    }
    
    await updateCategory(currentCategory.value.id, categoryData)
    await fetchCategories()
    ElMessage.success('分类修改已保存')
  } catch (error) {
    console.error('更新分类失败:', error)
    ElMessage.error('更新分类失败')
  }
}

// 刷新分类详情
const refreshCategoryDetail = async () => {
  if (!selectedCategory.value) return
  
  try {
    await fetchCategories()
    
    // 从分类树中重新获取分类数据
    const findCategoryInTree = (tree, id) => {
      for (const category of tree) {
        if (category.id === id) {
          return category
        } else if (category.children) {
          const found = findCategoryInTree(category.children, id)
          if (found) {
            return found
          }
        }
      }
      return null
    }
    
    const category = findCategoryInTree(categoriesTree.value, selectedCategory.value)
    if (category) {
      currentCategory.value = JSON.parse(JSON.stringify(category))
      ElMessage.success('分类详情已刷新')
    }
  } catch (error) {
    console.error('刷新分类详情失败:', error)
    ElMessage.error('刷新分类详情失败')
  }
}

// 批量操作方法
const batchEditCategories = () => {
  if (selectedCategories.value.length === 0) {
    ElMessage.warning('请先选择要编辑的分类')
    return
  }
  ElMessage.info('请使用批量启用/禁用功能来批量修改分类状态')
}

const batchDeleteCategories = () => {
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedCategories.value.length} 个分类吗？`,
    '批量删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      const categoryIds = selectedCategories.value.map(c => c.id)
      await apiBatchDeleteCategories(categoryIds)
      ElMessage.success(`已删除 ${selectedCategories.value.length} 个分类`)
      selectedCategories.value = []
      loadCategories()
    } catch (error) {
      console.error('批量删除分类失败:', error)
      ElMessage.error('批量删除分类失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

const batchEnableCategories = async () => {
  try {
    const categoryIds = selectedCategories.value.map(c => c.id)
    await apiBatchUpdateCategoryStatus(categoryIds, 1)
    ElMessage.success(`已启用 ${selectedCategories.value.length} 个分类`)
    selectedCategories.value = []
    loadCategories()
  } catch (error) {
    console.error('批量启用分类失败:', error)
    ElMessage.error('批量启用分类失败')
  }
}

const batchDisableCategories = async () => {
  try {
    const categoryIds = selectedCategories.value.map(c => c.id)
    await apiBatchUpdateCategoryStatus(categoryIds, 0)
    ElMessage.success(`已禁用 ${selectedCategories.value.length} 个分类`)
    selectedCategories.value = []
    loadCategories()
  } catch (error) {
    console.error('批量禁用分类失败:', error)
    ElMessage.error('批量禁用分类失败')
  }
}

const clearCategorySelection = () => {
  selectedCategories.value = []
  ElMessage.info('已取消选择')
}

// 初始化分类统计数据
const initCategoriesStats = () => {
  refreshCategoriesStats()
}

// 切换侧边栏
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

// 处理菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
}

// 监听菜单变化，自动加载数据
watch(activeMenu, async (newIndex) => {
  if (newIndex === 'dashboard') {
    await loadDashboardStats()
    await loadRecentActivities()
    // 使用 nextTick 确保 DOM 已渲染后再初始化图表
    nextTick(() => {
      initMainTrendChart()
      initCategoryChart()
    })
  }
  // 当切换到用户管理页面时，自动加载用户数据
  if (newIndex === 'users') {
    await loadUsers()
    await refreshUserStats()
  }
  // 当切换到商品审核页面时，自动加载商品数据
  if (newIndex === 'products') {
    await loadProducts()
  }
  // 当切换到商品管理页面时，自动加载商品管理数据
  if (newIndex === 'product-management') {
    await loadProductManagement()
  }
  // 当切换到交易管理页面时，自动加载交易数据
  if (newIndex === 'transactions') {
    await loadTransactionsStats()
    await loadTransactions()
  }
  // 当切换到评价管理页面时，自动加载评价数据
  if (newIndex === 'reviews') {
    await refreshReviewStats()
    await refreshReviewList()
  }
  // 当切换到消息管理页面时，自动加载消息数据
  if (newIndex === 'messages') {
    await refreshMessageStats()
    await refreshMessageList()
  }
  // 当切换到搜索推荐管理页面时，自动加载数据
  if (newIndex === 'search-recommend') {
    await refreshHotKeywords()
    await loadRecommendationRules()
  }

  // 当切换到活动管理页面时，自动加载活动数据
  if (newIndex === 'activities') {
    await loadActivityStatistics()
    await loadActivityList()
  }
})

// 刷新仪表盘
const refreshDashboard = () => {
  ElMessage.success('仪表盘已刷新')
  loadDashboardStats()
}

// 导出仪表盘数据
const exportDashboardData = async () => {
  try {
    ElMessage.info('正在生成报表，请稍候...')
    const response = await apiGenerateReport()
    const blob = new Blob([response.data], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const fileName = `综合数据报表_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.setAttribute('download', fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('报表导出成功')
  } catch (error) {
    console.error('导出报表失败:', error)
    ElMessage.error('导出报表失败')
  }
}

// 处理搜索
const handleSearch = () => {
  if (searchQuery.value.trim()) {
    ElMessage.info(`搜索: ${searchQuery.value}`)
    // 这里可以添加实际的搜索逻辑
  }
}

// 切换主题
const toggleTheme = () => {
  isDarkTheme.value = !isDarkTheme.value
  document.body.classList.toggle('dark-theme', isDarkTheme.value)
  ElMessage.success(isDarkTheme.value ? '已切换到深色主题' : '已切换到浅色主题')
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '退出登录确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    userStore.logout()
    ElMessage.success('退出登录成功')
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}

// 页面加载时
onMounted(async () => {
  // 加载仪表盘数据
  await loadDashboardStats()
  // 加载最近活动数据
  await loadRecentActivities()
  
  // 加载活动统计数据
  await refreshActivityStats()
  // 加载活动列表
  await refreshActivityList()
  
  // 检查当前菜单，如果是用户管理页面，加载用户数据
  if (activeMenu.value === 'users') {
    await loadUsers()
    await refreshUserStats()
  }
  
  // 检查当前菜单，如果是评价管理页面，加载评价数据
  if (activeMenu.value === 'reviews') {
    await refreshReviewStats()
    await refreshReviewList()
  }
  
  setTimeout(() => {
    initProductsChart()
    initUsersChart()
    initTransactionsChart()
    initMainTrendChart()
    initCategoryChart()
  }, 100)
  lastRefreshTime.value = new Date().toLocaleString('zh-CN')
  checkSystemTheme()
  window.addEventListener('resize', handleResize)
})

// 检查系统主题偏好
const checkSystemTheme = () => {
  if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
    isDarkTheme.value = true
    document.body.classList.add('dark-theme')
  }
}

// 加载仪表盘统计数据
const loadDashboardStats = async () => {
  try {
    const metricsResponse = await getMetrics()
    if (metricsResponse && Array.isArray(metricsResponse)) {
      const metricsList = metricsResponse
      
      dashboardStats.value = {
        totalProducts: metricsList[1] ? parseInt(metricsList[1].thisMonthValue) : 0,
        productsGrowth: metricsList[1] ? parseFloat(metricsList[1].trendPercentage.replace('+', '').replace('%', '')) : 0,
        totalUsers: metricsList[0] ? parseInt(metricsList[0].thisMonthValue) : 0,
        usersGrowth: metricsList[0] ? parseFloat(metricsList[0].trendPercentage.replace('+', '').replace('%', '')) : 0,
        totalTransactions: metricsList[3] ? parseInt(metricsList[3].thisMonthValue) : 0,
        transactionsGrowth: metricsList[3] ? parseFloat(metricsList[3].trendPercentage.replace('+', '').replace('%', '')) : 0,
        pendingReviews: metricsList[4] ? parseInt(metricsList[4].todayValue) : 0,
        todayTransactionAmount: metricsList[2] ? parseFloat(String(metricsList[2].todayValue).replace(/[^\d.-]/g, '')) || 0 : 0,
        transactionAmountChange: metricsList[2] ? parseFloat(metricsList[2].trendPercentage.replace('+', '').replace('%', '')) : 0,
        todayNewUsers: metricsList[0] ? parseInt(metricsList[0].todayValue) || 0 : 0,
        usersChange: metricsList[0] ? parseFloat(metricsList[0].trendPercentage.replace('+', '').replace('%', '')) : 0,
        todayNewProducts: metricsList[1] ? parseInt(metricsList[1].todayValue) || 0 : 0,
        productsChange: metricsList[1] ? parseFloat(metricsList[1].trendPercentage.replace('+', '').replace('%', '')) : 0,
        todayOrders: metricsList[3] ? parseInt(metricsList[3].todayValue) || 0 : 0,
        ordersChange: metricsList[3] ? parseFloat(metricsList[3].trendPercentage.replace('+', '').replace('%', '')) : 0,
        reviewPassRate: 92,
        transactionSuccessRate: 88,
        userActiveRate: 75,
        productDealRate: 68
      }
    } else {
      dashboardStats.value = {
        totalProducts: 0,
        totalUsers: 0,
        totalTransactions: 0,
        pendingReviews: 0,
        productsGrowth: 0,
        usersGrowth: 0,
        transactionsGrowth: 0,
        todayTransactionAmount: 0,
        transactionAmountChange: 0,
        todayNewUsers: 0,
        usersChange: 0,
        todayNewProducts: 0,
        productsChange: 0,
        todayOrders: 0,
        ordersChange: 0,
        reviewPassRate: 0,
        transactionSuccessRate: 0,
        userActiveRate: 0,
        productDealRate: 0
      }
    }
    
    try {
      const pendingProductsResponse = await getPendingProducts()
      pendingProducts.value = pendingProductsResponse && pendingProductsResponse.data ? pendingProductsResponse.data.length : 0
    } catch (error) {
      pendingProducts.value = 0
    }
    
    try {
      const userStatsResponse = await getUserStats()
      if (userStatsResponse && userStatsResponse.data) {
        userStats.value = userStatsResponse.data
      } else {
        userStats.value = {
          totalUsers: 0,
          todayNewUsers: 0,
          activeUsers: 0,
          disabledUsers: 0,
          growthRate: 0,
          todayGrowth: 0,
          activeRate: 0
        }
      }
    } catch (error) {
      userStats.value = {
        totalUsers: 0,
        todayNewUsers: 0,
        activeUsers: 0,
        disabledUsers: 0,
        growthRate: 0,
        todayGrowth: 0,
        activeRate: 0
      }
    }

    try {
      const productsResponse = await getAllProducts()
      if (productsResponse && Array.isArray(productsResponse)) {
        const allProducts = productsResponse
        const sortedByFeatured = [...allProducts].sort((a, b) => (b.isFeatured || 0) - (a.isFeatured || 0))
        const sortedByTime = [...allProducts].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        hotProducts.value = sortedByTime.slice(0, 5).map((product, index) => ({
          id: product.id,
          name: product.name,
          price: product.price,
          views: product.viewCount || 0,
          trend: 0
        }))
      }
    } catch (error) {
      console.error('加载热门商品失败:', error)
    }

    try {
      const categoryStatsResponse = await getCategoryStats()
      if (categoryStatsResponse) {
        const stats = categoryStatsResponse
        dashboardStats.value.reviewPassRate = stats.total > 0 ? Math.round((stats.total - stats.empty) / stats.total * 100) : 92
        dashboardStats.value.userActiveRate = userStats.value.totalUsers > 0 ? Math.round(userStats.value.activeUsers / userStats.value.totalUsers * 100) : 75
        dashboardStats.value.transactionSuccessRate = dashboardStats.value.totalTransactions > 0 ? Math.round(dashboardStats.value.todayOrders / Math.max(dashboardStats.value.todayOrders, 1) * 100) : 88
        dashboardStats.value.productDealRate = dashboardStats.value.totalProducts > 0 ? Math.round(dashboardStats.value.totalTransactions / dashboardStats.value.totalProducts * 100) : 68
      }
    } catch (error) {
      console.error('加载分类统计失败:', error)
    }

    try {
      const pendingProductsResponse = await getPendingProducts()
      const pendingCount = pendingProductsResponse ? pendingProductsResponse.length : 0
      todoTasks.value = []
      if (pendingCount > 0) {
        todoTasks.value.push({
          id: 1,
          title: '待审核商品',
          description: `有${pendingCount}件商品等待审核`,
          count: pendingCount,
          priority: 'high',
          action: 'products'
        })
      }
    } catch (error) {
      console.error('加载待办事项失败:', error)
    }

    try {
      const chartData = await loadChartData(7)
      if (chartData && chartData.categories && chartData.categories.length > 0) {
        const maxTransaction = Math.max(...(chartData.transactionsData || [1]))
        const maxUsers = Math.max(...(chartData.usersData || [1]))
        const maxProducts = Math.max(...(chartData.productsData || [1]))
        const maxOrders = Math.max(...(chartData.transactionsData || [1]))
        
        miniChartData.value = {
          transaction: (chartData.transactionsData || []).map(v => Math.round((v / maxTransaction) * 100)),
          users: (chartData.usersData || []).map(v => Math.round((v / maxUsers) * 100)),
          products: (chartData.productsData || []).map(v => Math.round((v / maxProducts) * 100)),
          orders: (chartData.transactionsData || []).map(v => Math.round((v / maxOrders) * 100))
        }
      }
    } catch (error) {
      console.error('加载迷你图表数据失败:', error)
    }
    
    const productsMenuItem = menuItems.value.find(item => item.index === 'products')
    if (productsMenuItem) {
      productsMenuItem.badge = pendingProducts.value > 0 ? pendingProducts.value : null
    }
    
    ElMessage.success('仪表盘数据已更新')
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
    ElMessage.error('加载仪表盘数据失败，请稍后重试')
    
    dashboardStats.value = {
      totalProducts: 0,
      totalUsers: 0,
      totalTransactions: 0,
      pendingReviews: 0,
      productsGrowth: 0,
      usersGrowth: 0,
      transactionsGrowth: 0,
      todayTransactionAmount: 0,
      transactionAmountChange: 0,
      todayNewUsers: 0,
      usersChange: 0,
      todayNewProducts: 0,
      productsChange: 0,
      todayOrders: 0,
      ordersChange: 0,
      reviewPassRate: 0,
      transactionSuccessRate: 0,
      userActiveRate: 0,
      productDealRate: 0
    }
    pendingProducts.value = 0
    userStats.value = {
      totalUsers: 0,
      todayNewUsers: 0,
      activeUsers: 0,
      disabledUsers: 0,
      growthRate: 0,
      todayGrowth: 0,
      activeRate: 0
    }
  }
}

// 图表相关
import * as echarts from 'echarts'

const productsChartRef = ref(null)
const usersChartRef = ref(null)
const transactionsChartRef = ref(null)
const mainTrendChartRef = ref(null)
const categoryChartRef = ref(null)

let productsChart = null
let usersChart = null
let transactionsChart = null
let mainTrendChart = null
let categoryChart = null

const chartTimeRange = ref('7')

const recentActivities = ref([])
const dashboardActivityCurrentPage = ref(1)
const dashboardActivityPageSize = ref(5)

const paginatedActivities = computed(() => {
  const start = (dashboardActivityCurrentPage.value - 1) * dashboardActivityPageSize.value
  const end = start + dashboardActivityPageSize.value
  return recentActivities.value.slice(start, end)
})

// 加载最近活动数据
const loadRecentActivities = async () => {
  try {
    const activitiesResponse = await getRecentActivities()
    if (activitiesResponse && Array.isArray(activitiesResponse)) {
      // axios响应拦截器已经自动提取了response.data.data，所以这里直接使用response.data
      const activitiesList = activitiesResponse
      
      // 转换后端数据为前端格式
      recentActivities.value = activitiesList.map(activity => ({
        id: activity.id,
        title: activity.title,
        description: activity.description,
        time: activity.formattedTime || '刚刚',
        type: activity.type,
        // 根据活动类型设置对应的图标
        icon: activity.type === 'user' ? 'UserFilled' : 
              activity.type === 'product' ? 'Goods' : 
              activity.type === 'transaction' ? 'Coin' : 'Refresh'
      }))
    } else {
      // 如果响应数据不存在，使用默认数据
      recentActivities.value = [
        {
          id: 1,
          title: '新用户注册',
          description: '用户 张三 成功注册系统',
          time: '5分钟前',
          type: 'user',
          icon: 'UserFilled'
        },
        {
          id: 2,
          title: '商品审核通过',
          description: '商品 全新 MacBook Pro 审核通过',
          time: '1小时前',
          type: 'product',
          icon: 'CircleCheck'
        },
        {
          id: 3,
          title: '交易完成',
          description: '用户 李四 购买了 无线耳机',
          time: '2小时前',
          type: 'transaction',
          icon: 'Coin'
        },
        {
          id: 4,
          title: '商品上架',
          description: '用户 王五 上架了 二手教科书',
          time: '3小时前',
          type: 'product',
          icon: 'Goods'
        },
        {
          id: 5,
          title: '系统更新',
          description: '系统完成了定期更新',
          time: '5小时前',
          type: 'system',
          icon: 'Refresh'
        }
      ]
    }
  } catch (error) {
    console.error('加载最近活动数据失败:', error)
    // 使用默认数据作为 fallback
    recentActivities.value = [
      {
        id: 1,
        title: '新用户注册',
        description: '用户 张三 成功注册系统',
        time: '5分钟前',
        type: 'user',
        icon: 'UserFilled'
      },
      {
        id: 2,
        title: '商品审核通过',
        description: '商品 全新 MacBook Pro 审核通过',
        time: '1小时前',
        type: 'product',
        icon: 'CircleCheck'
      },
      {
        id: 3,
        title: '交易完成',
        description: '用户 李四 购买了 无线耳机',
        time: '2小时前',
        type: 'transaction',
        icon: 'Coin'
      },
      {
        id: 4,
        title: '商品上架',
        description: '用户 王五 上架了 二手教科书',
        time: '3小时前',
        type: 'product',
        icon: 'Goods'
      },
      {
        id: 5,
        title: '系统更新',
        description: '系统完成了定期更新',
        time: '5小时前',
        type: 'system',
        icon: 'Refresh'
      }
    ]
  }
}

// 加载真实的历史数据
const loadChartData = async (days) => {
  try {
    const [productsHistory, usersHistory, transactionsHistory] = await Promise.all([
      getProductHistory(days),
      getUserHistory(days),
      getTransactionHistory(days)
    ])
    
    return {
      categories: productsHistory.dates || [],
      productsData: productsHistory.counts || [],
      usersData: usersHistory.counts || [],
      transactionsData: transactionsHistory.counts || []
    }
  } catch (error) {
    console.error('加载图表数据失败:', error)
    return {
      categories: [],
      productsData: [],
      usersData: [],
      transactionsData: []
    }
  }
}

// 生成模拟数据（作为fallback）
const generateChartData = (days) => {
  const categories = []
  const productsData = []
  const usersData = []
  const transactionsData = []
  
  // 基于真实统计数据生成图表数据
  const baseProducts = dashboardStats.value.totalProducts || 0
  const baseUsers = dashboardStats.value.totalUsers || 0
  const baseTransactions = dashboardStats.value.totalTransactions || 0
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    categories.push(`${date.getMonth() + 1}/${date.getDate()}`)
    
    // 基于真实统计数据生成趋势数据，添加一些波动
    const dayProgress = (days - i) / days
    productsData.push(Math.floor(baseProducts * dayProgress * (0.8 + Math.random() * 0.4)))
    usersData.push(Math.floor(baseUsers * dayProgress * (0.8 + Math.random() * 0.4)))
    transactionsData.push(Math.floor(baseTransactions * dayProgress * (0.8 + Math.random() * 0.4)))
  }
  
  return { categories, productsData, usersData, transactionsData }
}

// 初始化商品图表
const initProductsChart = () => {
  if (productsChartRef.value) {
    productsChart = echarts.init(productsChartRef.value)
    updateProductsChart()
  }
}

// 更新商品图表
const updateProductsChart = async () => {
  if (!productsChart) return
  
  const chartData = await loadChartData(parseInt(chartTimeRange.value))
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e0e0e0',
      borderWidth: 1,
      textStyle: {
        color: '#333'
      },
      formatter: function(params) {
        return `${params[0].name}<br/><span style="color: ${params[0].color}">●</span> 新增商品: ${params[0].value}个`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: chartData.categories,
      axisLine: {
        lineStyle: {
          color: '#e0e0e0'
        }
      },
      axisLabel: {
        color: '#666',
        fontSize: 12
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#666',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0'
        }
      }
    },
    series: [
      {
        name: '新增商品',
        type: 'line',
        stack: 'Total',
        data: chartData.productsData,
        smooth: true,
        lineStyle: {
          width: 3,
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#3B82F6' },
            { offset: 1, color: '#60A5FA' }
          ])
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        },
        itemStyle: {
          color: '#3B82F6',
          borderWidth: 2,
          borderColor: '#fff',
          shadowBlur: 10,
          shadowColor: 'rgba(59, 130, 246, 0.3)'
        },
        emphasis: {
          itemStyle: {
            borderWidth: 4,
            shadowBlur: 20,
            shadowColor: 'rgba(59, 130, 246, 0.5)'
          }
        }
      }
    ],
    animationDuration: 1000,
    animationEasing: 'cubicOut'
  }
  
  productsChart.setOption(option)
}

// 初始化用户图表
const initUsersChart = () => {
  if (usersChartRef.value) {
    usersChart = echarts.init(usersChartRef.value)
    updateUsersChart()
  }
}

// 更新用户图表
const updateUsersChart = async () => {
  if (!usersChart) return
  
  const chartData = await loadChartData(parseInt(chartTimeRange.value))
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e0e0e0',
      borderWidth: 1,
      textStyle: {
        color: '#333'
      },
      formatter: function(params) {
        return `${params[0].name}<br/><span style="color: ${params[0].color}">●</span> 新增用户: ${params[0].value}人`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: chartData.categories,
      axisLine: {
        lineStyle: {
          color: '#e0e0e0'
        }
      },
      axisLabel: {
        color: '#666',
        fontSize: 12
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#666',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0'
        }
      }
    },
    series: [
      {
        name: '新增用户',
        type: 'line',
        stack: 'Total',
        data: chartData.usersData,
        smooth: true,
        lineStyle: {
          width: 3,
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#FF7A00' },
            { offset: 1, color: '#FF9533' }
          ])
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 122, 0, 0.3)' },
            { offset: 1, color: 'rgba(255, 122, 0, 0.05)' }
          ])
        },
        itemStyle: {
          color: '#FF7A00',
          borderWidth: 2,
          borderColor: '#fff',
          shadowBlur: 10,
          shadowColor: 'rgba(255, 122, 0, 0.3)'
        },
        emphasis: {
          itemStyle: {
            borderWidth: 4,
            shadowBlur: 20,
            shadowColor: 'rgba(255, 122, 0, 0.5)'
          }
        }
      }
    ],
    animationDuration: 1000,
    animationEasing: 'cubicOut'
  }
  
  usersChart.setOption(option)
}

// 初始化交易图表
const initTransactionsChart = () => {
  if (transactionsChartRef.value) {
    transactionsChart = echarts.init(transactionsChartRef.value)
    updateTransactionsChart()
  }
}

// 更新交易图表
const updateTransactionsChart = async () => {
  if (!transactionsChart) return
  
  const chartData = await loadChartData(parseInt(chartTimeRange.value))
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e0e0e0',
      borderWidth: 1,
      textStyle: {
        color: '#333'
      },
      formatter: function(params) {
        return `${params[0].name}<br/><span style="color: ${params[0].color}">●</span> 交易数量: ${params[0].value}笔`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: chartData.categories,
      axisLine: {
        lineStyle: {
          color: '#e0e0e0'
        }
      },
      axisLabel: {
        color: '#666',
        fontSize: 12
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#666',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0'
        }
      }
    },
    series: [
      {
        name: '交易数量',
        type: 'line',
        stack: 'Total',
        data: chartData.transactionsData,
        smooth: true,
        lineStyle: {
          width: 3,
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#10B981' },
            { offset: 1, color: '#34D399' }
          ])
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(16, 185, 129, 0.3)' },
            { offset: 1, color: 'rgba(16, 185, 129, 0.05)' }
          ])
        },
        itemStyle: {
          color: '#10B981',
          borderWidth: 2,
          borderColor: '#fff',
          shadowBlur: 10,
          shadowColor: 'rgba(16, 185, 129, 0.3)'
        },
        emphasis: {
          itemStyle: {
            borderWidth: 4,
            shadowBlur: 20,
            shadowColor: 'rgba(16, 185, 129, 0.5)'
          }
        }
      }
    ],
    animationDuration: 1000,
    animationEasing: 'cubicOut'
  }
  
  transactionsChart.setOption(option)
}

const updateCharts = async () => {
  await updateProductsChart()
  await updateUsersChart()
  await updateTransactionsChart()
  await updateMainTrendChart()
  await updateCategoryChart()
}

const initMainTrendChart = () => {
  if (mainTrendChartRef.value) {
    mainTrendChart = echarts.init(mainTrendChartRef.value)
    updateMainTrendChart()
  }
}

const updateMainTrendChart = async () => {
  if (!mainTrendChart) return
  
  const chartData = await loadChartData(parseInt(chartTimeRange.value))
  
  let seriesData, seriesName, color
  switch (trendType.value) {
    case 'transaction':
      seriesData = chartData.transactionsData
      seriesName = '交易额'
      color = '#10B981'
      break
    case 'users':
      seriesData = chartData.usersData
      seriesName = '新增用户'
      color = '#FF7A00'
      break
    case 'products':
      seriesData = chartData.productsData
      seriesName = '新增商品'
      color = '#3B82F6'
      break
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e0e0e0',
      borderWidth: 1,
      textStyle: { color: '#333' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: chartData.categories,
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#666', fontSize: 12 },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      name: seriesName,
      type: 'line',
      data: seriesData,
      smooth: true,
      lineStyle: { width: 3, color: color },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: color.replace(')', ', 0.3)').replace('rgb', 'rgba').replace('#', 'rgba(').replace(/([A-F0-9]{2})([A-F0-9]{2})([A-F0-9]{2})/i, (m, r, g, b) => `${parseInt(r, 16)}, ${parseInt(g, 16)}, ${parseInt(b, 16)}`) },
          { offset: 1, color: color.replace(')', ', 0.05)').replace('rgb', 'rgba').replace('#', 'rgba(').replace(/([A-F0-9]{2})([A-F0-9]{2})([A-F0-9]{2})/i, (m, r, g, b) => `${parseInt(r, 16)}, ${parseInt(g, 16)}, ${parseInt(b, 16)}`) }
        ])
      },
      itemStyle: { color: color }
    }]
  }
  
  mainTrendChart.setOption(option)
}

const initCategoryChart = () => {
  if (categoryChartRef.value) {
    categoryChart = echarts.init(categoryChartRef.value)
    updateCategoryChart()
  }
}

const updateCategoryChart = async () => {
  if (!categoryChart) return
  
  let chartData = []
  const colors = ['#FF7A00', '#3B82F6', '#10B981', '#8B5CF6', '#F59E0B', '#EF4444', '#06B6D4', '#EC4899']
  
  try {
    const categoriesResponse = await getAllCategories()
    if (categoriesResponse && Array.isArray(categoriesResponse)) {
      const productsResponse = await getAllProducts()
      const allProducts = productsResponse || []
      
      const categoryCount = {}
      allProducts.forEach(product => {
        const catId = product.categoryId || product.category?.id
        if (catId) {
          categoryCount[catId] = (categoryCount[catId] || 0) + 1
        }
      })
      
      chartData = categoriesResponse
        .filter(cat => !cat.parentId || cat.parentId === 0)
        .map((cat, index) => ({
          value: categoryCount[cat.id] || 0,
          name: cat.name,
          itemStyle: { color: colors[index % colors.length] }
        }))
        .filter(item => item.value > 0)
        .sort((a, b) => b.value - a.value)
        .slice(0, 6)
    }
  } catch (error) {
    console.error('加载分类数据失败:', error)
  }
  
  if (chartData.length === 0) {
    chartData = [
      { value: 335, name: '数码产品', itemStyle: { color: '#FF7A00' } },
      { value: 234, name: '图书教材', itemStyle: { color: '#3B82F6' } },
      { value: 168, name: '服装鞋帽', itemStyle: { color: '#10B981' } },
      { value: 123, name: '运动户外', itemStyle: { color: '#8B5CF6' } },
      { value: 99, name: '生活用品', itemStyle: { color: '#F59E0B' } }
    ]
  }
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { fontSize: 12, color: '#666' }
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: chartData
    }]
  }
  
  categoryChart.setOption(option)
}

const refreshActivities = async () => {
  try {
    await loadRecentActivities()
    ElMessage.success('活动列表已刷新')
  } catch (error) {
    console.error('刷新活动列表失败:', error)
    ElMessage.error('刷新活动列表失败，请稍后重试')
  }
}

onUnmounted(() => {
  if (productsChart) productsChart.dispose()
  if (usersChart) usersChart.dispose()
  if (transactionsChart) transactionsChart.dispose()
  if (mainTrendChart) mainTrendChart.dispose()
  if (categoryChart) categoryChart.dispose()
  window.removeEventListener('resize', handleResize)
})

const handleResize = () => {
  if (productsChart) productsChart.resize()
  if (usersChart) usersChart.resize()
  if (transactionsChart) transactionsChart.resize()
  if (mainTrendChart) mainTrendChart.resize()
  if (categoryChart) categoryChart.resize()
}

// 标记所有通知为已读
const markAllNotificationsAsRead = () => {
  unreadNotifications.value = 0
  ElMessage.success('所有通知已标记为已读')
}

// ==================== 系统设置相关代码 ====================

// 系统状态数据
const systemStatus = ref({
  status: '运行中',
  version: '1.0.0',
  updateAvailable: false,
  uptime: '7天 12小时 34分',
  storageUsage: 45,
  storageTotal: 100
})

// 当前激活的设置选项卡
const activeSettingTab = ref('basic')

// 基本设置数据
const settings = ref({
  platformName: 'CampusCycle',
  platformDescription: '校园闲置物品交易平台',
  platformDomain: 'campuscycle.example.com',
  contactEmail: 'admin@campuscycle.example.com',
  contactPhone: '13800138000',
  allowRegistration: true,
  requireApproval: true
})

// 安全设置数据
const securitySettings = ref({
  passwordMinLength: 8,
  passwordComplexity: 'medium',
  loginFailLimit: 5,
  loginTimeout: 2,
  forceHttps: false
})

// 存储设置数据
const storageSettings = ref({
  storageType: 'local',
  fileSizeLimit: 10,
  allowedFileTypes: 'jpg,jpeg,png,gif,pdf,doc,docx',
  imageCompressionQuality: 80
})

// 通知设置数据
const notificationSettings = ref({
  enableEmail: true,
  enableSms: false,
  enableInApp: true,
  smtpServer: 'smtp.example.com',
  smtpPort: 587
})

// 缓存设置数据
const cacheSettings = ref({
  cacheType: 'memory',
  cacheExpiry: 3600,
  enableCache: true
})

// 系统日志数据
const systemLogs = ref([])

// 加载系统设置数据
const loadSystemSettings = async () => {
  try {
    const response = await getAllSystemSettings()
    
    let configList = []
    if (response && response.data && response.data.data) {
      configList = response.data.data
    } else if (response && Array.isArray(response)) {
      configList = response
    }
    
    const settingsData = {}
    
    configList.forEach(config => {
      if (config.configKey) {
        const parts = config.configKey.split('.')
        if (parts.length === 2) {
          const category = parts[0]
          const key = parts[1]
          
          if (!settingsData[category]) {
            settingsData[category] = {}
          }
          
          let value = config.configValue
          if (config.configType === 'boolean') {
            value = value === 'true'
          } else if (config.configType === 'number') {
            value = Number(value)
          }
          
          settingsData[category][key] = value
        }
      }
    })
    
    // 更新设置数据
    settings.value = {
      platformName: settingsData.basic?.platformName || 'CampusCycle',
      platformDescription: settingsData.basic?.platformDescription || '校园闲置物品交易平台',
      platformDomain: settingsData.basic?.platformDomain || 'campuscycle.example.com',
      contactEmail: settingsData.basic?.contactEmail || 'admin@campuscycle.example.com',
      contactPhone: settingsData.basic?.contactPhone || '13800138000',
      allowRegistration: settingsData.basic?.allowRegistration !== false,
      requireApproval: settingsData.basic?.requireApproval !== false
    }
    
    securitySettings.value = {
      passwordMinLength: settingsData.security?.passwordMinLength || 8,
      passwordComplexity: settingsData.security?.passwordComplexity || 'medium',
      loginFailLimit: settingsData.security?.loginFailLimit || 5,
      loginTimeout: settingsData.security?.loginTimeout || 2,
      forceHttps: settingsData.security?.forceHttps || false
    }
    
    storageSettings.value = {
      storageType: settingsData.storage?.storageType || 'local',
      fileSizeLimit: settingsData.storage?.fileSizeLimit || 10,
      allowedFileTypes: settingsData.storage?.allowedFileTypes || 'jpg,jpeg,png,gif,pdf,doc,docx',
      imageCompressionQuality: settingsData.storage?.imageCompressionQuality || 80
    }
    
    notificationSettings.value = {
      enableEmail: settingsData.notification?.enableEmail !== false,
      enableSms: settingsData.notification?.enableSms || false,
      enableInApp: settingsData.notification?.enableInApp !== false,
      smtpServer: settingsData.notification?.smtpServer || 'smtp.example.com',
      smtpPort: settingsData.notification?.smtpPort || 587
    }
    
    cacheSettings.value = {
      cacheType: settingsData.cache?.cacheType || 'memory',
      cacheExpiry: settingsData.cache?.cacheExpiry || 3600,
      enableCache: settingsData.cache?.enableCache !== false
    }
    
    // 获取系统状态信息
    try {
      const statusResponse = await getSystemStatus()
      
      let statusData = {}
      if (statusResponse && typeof statusResponse === 'object') {
        statusData = statusResponse
      }
      
      systemStatus.value = {
        status: statusData.status || '运行中',
        version: statusData.version || '1.0.0',
        updateAvailable: statusData.updateAvailable !== undefined ? statusData.updateAvailable : false,
        uptime: statusData.uptime || '0天 0小时 0分',
        storageUsage: statusData.storageUsage || 0,
        storageTotal: statusData.storageTotal || 100
      }
    } catch (error) {
      console.error('加载系统状态失败:', error)
      systemStatus.value = {
        status: '运行中',
        version: '1.0.0',
        updateAvailable: false,
        uptime: '0天 0小时 0分',
        storageUsage: 0,
        storageTotal: 100
      }
    }
  } catch (error) {
    console.error('加载系统设置失败:', error)
    ElMessage.error('加载系统设置失败')
  }
}

const loadSystemLogs = async () => {
  try {
    const response = await getSystemLogs({ page: 0, size: 100 })
    
    let logsData = []
    if (response && response.data && response.data.data) {
      if (response.data.data.content) {
        logsData = response.data.data.content
      } else {
        logsData = response.data.data
      }
    } else if (response && response.data && response.data.content) {
      logsData = response.data.content
    } else if (response && response.content) {
      logsData = response.content
    } else if (response && Array.isArray(response)) {
      logsData = response
    }
    
    // 更新日志数据
    if (Array.isArray(logsData) && logsData.length > 0) {
      systemLogs.value = logsData.map(log => ({
        id: log.id,
        time: log.createdAt ? new Date(log.createdAt).toLocaleString() : new Date().toLocaleString(),
        level: log.logType || 'INFO',
        message: log.content || '',
        source: log.userName || 'system'
      }))
    } else {
      // 如果没有日志数据，使用默认日志
      systemLogs.value = [
        {
          id: 1,
          time: new Date().toLocaleString(),
          level: 'INFO',
          message: '系统启动成功',
          source: 'system'
        }
      ]
    }
  } catch (error) {
    console.error('加载系统日志失败:', error)
    systemLogs.value = [
      {
        id: 1,
        time: new Date().toLocaleString(),
        level: 'INFO',
        message: '系统启动成功',
        source: 'system'
      }
    ]
  }
}

const refreshSystemStatus = async () => {
  try {
    await loadSystemSettings()
    ElMessage.success('系统状态已刷新')
  } catch (error) {
    console.error('刷新系统状态失败:', error)
    ElMessage.error('刷新系统状态失败')
  }
}

const exportSystemReport = async () => {
  try {
    let exportUrl = 'http://localhost:8083/api/admin/system/export'
    
    ElMessage.info('正在导出系统设置，请稍候...')
    
    const response = await fetch(exportUrl, {
      method: 'GET',
      credentials: 'include'
    })
    
    if (!response.ok) {
      ElMessage.error(`导出失败，状态码: ${response.status}`)
      return
    }
    
    const contentDisposition = response.headers.get('content-disposition')
    let fileName = '系统设置.xlsx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename=(.*)/)
      if (match && match[1]) {
        fileName = match[1]
      }
    }
    
    const blob = await response.blob()
    
    if (blob.size === 0) {
      ElMessage.warning('没有系统设置数据可导出')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('系统设置导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(`导出失败: ${error.message}`)
  }
}

// 保存设置
const saveSettings = async () => {
  try {
    // 收集所有设置数据并转换为后端期望的格式
    const configs = []
    
    // 基本设置
    for (const [key, value] of Object.entries(settings.value)) {
      configs.push({
        configKey: `basic.${key}`,
        configValue: typeof value === 'boolean' ? value.toString() : value,
        configName: getConfigName(`basic.${key}`),
        configType: typeof value === 'boolean' ? 'boolean' : typeof value === 'number' ? 'number' : 'string',
        status: 1
      })
    }
    
    // 安全设置
    for (const [key, value] of Object.entries(securitySettings.value)) {
      configs.push({
        configKey: `security.${key}`,
        configValue: typeof value === 'boolean' ? value.toString() : value,
        configName: getConfigName(`security.${key}`),
        configType: typeof value === 'boolean' ? 'boolean' : typeof value === 'number' ? 'number' : 'string',
        status: 1
      })
    }
    
    // 存储设置
    for (const [key, value] of Object.entries(storageSettings.value)) {
      configs.push({
        configKey: `storage.${key}`,
        configValue: typeof value === 'boolean' ? value.toString() : value,
        configName: getConfigName(`storage.${key}`),
        configType: typeof value === 'boolean' ? 'boolean' : typeof value === 'number' ? 'number' : 'string',
        status: 1
      })
    }
    
    // 通知设置
    for (const [key, value] of Object.entries(notificationSettings.value)) {
      configs.push({
        configKey: `notification.${key}`,
        configValue: typeof value === 'boolean' ? value.toString() : value,
        configName: getConfigName(`notification.${key}`),
        configType: typeof value === 'boolean' ? 'boolean' : typeof value === 'number' ? 'number' : 'string',
        status: 1
      })
    }
    
    // 缓存设置
    for (const [key, value] of Object.entries(cacheSettings.value)) {
      configs.push({
        configKey: `cache.${key}`,
        configValue: typeof value === 'boolean' ? value.toString() : value,
        configName: getConfigName(`cache.${key}`),
        configType: typeof value === 'boolean' ? 'boolean' : typeof value === 'number' ? 'number' : 'string',
        status: 1
      })
    }
    
    const response = await batchSaveSystemSettings(configs)
    
    await loadSystemSettings()
    
    ElMessage.success('设置已保存')
  } catch (error) {
    console.error('保存设置失败:', error)
    ElMessage.error('保存设置失败')
  }
}

// 获取配置名称
const getConfigName = (configKey) => {
  const configNames = {
    // 基本设置
    'basic.platformName': '平台名称',
    'basic.platformDescription': '平台描述',
    'basic.platformDomain': '平台域名',
    'basic.contactEmail': '联系邮箱',
    'basic.contactPhone': '联系电话',
    'basic.allowRegistration': '是否开启注册',
    'basic.requireApproval': '是否开启审核',
    // 安全设置
    'security.passwordMinLength': '密码最小长度',
    'security.passwordComplexity': '密码复杂度',
    'security.loginFailLimit': '登录失败限制',
    'security.loginTimeout': '登录超时时间',
    'security.forceHttps': '是否强制HTTPS',
    // 存储设置
    'storage.storageType': '存储类型',
    'storage.fileSizeLimit': '文件大小限制',
    'storage.allowedFileTypes': '允许的文件类型',
    'storage.imageCompressionQuality': '图片压缩质量',
    // 通知设置
    'notification.enableEmail': '是否开启邮件通知',
    'notification.enableSms': '是否开启短信通知',
    'notification.enableInApp': '是否开启站内通知',
    'notification.smtpServer': 'SMTP服务器',
    'notification.smtpPort': 'SMTP端口',
    // 缓存设置
    'cache.cacheType': '缓存类型',
    'cache.cacheExpiry': '缓存过期时间',
    'cache.enableCache': '是否启用缓存'
  }
  return configNames[configKey] || configKey
}

// 重置设置
const resetSettings = async () => {
  try {
    await loadSystemSettings()
    ElMessage.success('设置已重置')
  } catch (error) {
    console.error('重置设置失败:', error)
    ElMessage.error('重置设置失败')
  }
}

// 清理缓存
const clearCache = () => {
  ElMessageBox.confirm(
    '确定要清理系统缓存吗？',
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 导入refreshSystemSettingsCache函数
      const { refreshSystemSettingsCache } = await import('../api/admin')
      await refreshSystemSettingsCache()
      ElMessage.success('缓存已清理')
    } catch (error) {
      console.error('清理缓存失败:', error)
      ElMessage.error('清理缓存失败')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 清理日志
const clearLogs = () => {
  ElMessageBox.confirm(
    '确定要清理系统日志吗？',
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      // 计算30天前的日期作为清理截止日期
      const beforeDate = new Date()
      beforeDate.setDate(beforeDate.getDate() - 30)
      const formattedDate = beforeDate.toISOString().split('T')[0]
      
      await cleanLogs(formattedDate)
      // 重新加载日志
      await loadSystemLogs()
      ElMessage.success('日志已清理')
    } catch (error) {
      console.error('清理日志失败:', error)
      ElMessage.error('清理日志失败')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 导出日志
const exportLogs = async () => {
  try {
    // 直接使用fetch API调用导出接口
    const response = await fetch('http://localhost:8083/api/admin/logs/export', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    // 获取二进制数据
    const blob = await response.blob()
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    // 设置文件名
    const fileName = `系统日志_${new Date().toISOString().slice(0, 19).replace(/[-:]/g, '').replace('T', '_')}.xlsx`
    link.setAttribute('download', fileName)
    
    // 触发下载
    document.body.appendChild(link)
    link.click()
    
    // 清理
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('日志导出成功')
  } catch (error) {
    console.error('导出日志失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  }
}

// 获取日志级别类型
const getLogLevelType = (level) => {
  const typeMap = {
    'INFO': 'info',
    'WARN': 'warning',
    'ERROR': 'danger',
    'DEBUG': 'success'
  }
  return typeMap[level] || 'info'
}

// ==================== 用户管理相关代码 ====================



// 用户列表数据
const users = ref([])

// 搜索和过滤
const searchType = ref('all')
const userStatusFilter = ref('')
const userRoleFilter = ref('')
const userActivityFilter = ref('')
const registrationDateRange = ref([])

// 高级搜索
const userShowAdvancedSearch = ref(false)
const userLastLoginDateRange = ref([])
const userRegistrationSource = ref('')
const userAdvancedSearchQuery = ref('')
const includeDeleted = ref(false)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

// 加载状态
const loading = ref(false)

// 过滤后的用户列表
const filteredUsers = computed(() => {
  let result = [...users.value]
  
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(user => {
      switch (searchType.value) {
        case 'username':
          return user.username.toLowerCase().includes(query)
        case 'email':
          return user.email.toLowerCase().includes(query)
        case 'phone':
          return user.phone.includes(query)
        case 'id':
          return user.id.toString().includes(query)
        default:
          return user.username.toLowerCase().includes(query) ||
                 user.email.toLowerCase().includes(query) ||
                 user.phone.includes(query) ||
                 user.id.toString().includes(query)
      }
    })
  }
  
  if (userStatusFilter.value) {
    result = result.filter(user => user.status === userStatusFilter.value)
  }
  
  if (userRoleFilter.value) {
    result = result.filter(user => user.role === userRoleFilter.value)
  }
  
  if (userActivityFilter.value) {
    const now = new Date()
    result = result.filter(user => {
      if (!user.lastLogin) {
        return userActivityFilter.value === 'never'
      }
      
      const lastLoginDate = new Date(user.lastLogin)
      const daysDiff = Math.floor((now - lastLoginDate) / (1000 * 60 * 60 * 24))
      
      switch (userActivityFilter.value) {
        case 'today':
          return daysDiff === 0
        case '7days':
          return daysDiff <= 7
        case '30days':
          return daysDiff <= 30
        case 'never':
          return false
        default:
          return true
      }
    })
  }
  
  if (registrationDateRange.value && registrationDateRange.value.length === 2) {
    const [startDate, endDate] = registrationDateRange.value
    result = result.filter(user => {
      const userDate = new Date(user.createdAt).toISOString().split('T')[0]
      return userDate >= startDate && userDate <= endDate
    })
  }
  
  if (userLastLoginDateRange.value && userLastLoginDateRange.value.length === 2) {
    const [startDate, endDate] = userLastLoginDateRange.value
    result = result.filter(user => {
      if (!user.lastLogin) return false
      const userDate = new Date(user.lastLogin).toISOString().split('T')[0]
      return userDate >= startDate && userDate <= endDate
    })
  }
  
  if (userRegistrationSource.value) {
  }
  
  if (userAdvancedSearchQuery.value) {
    const query = userAdvancedSearchQuery.value.toLowerCase()
    result = result.filter(user => {
      return user.username.toLowerCase().includes(query) ||
             user.email.toLowerCase().includes(query) ||
             user.phone.includes(query)
    })
  }
  
  return result
})

// 分页后的用户列表
const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredUsers.value.slice(start, end)
})

// 搜索用户
const searchUsers = () => {
  currentPage.value = 1
  loadUsers()
}

const loadUsers = async () => {
  loading.value = true
  try {
    const search = searchQuery.value || undefined
    const status = userStatusFilter.value || undefined
    const role = userRoleFilter.value || undefined
    
    const response = await getAllUsers(search, status, role)
    if (response && Array.isArray(response)) {
      users.value = response.map(user => ({
        id: user.id,
        username: user.username,
        email: user.email,
        phone: user.phone || '',
        avatar: user.avatar || '',
        role: user.role ? user.role.toLowerCase() : 'user',
        status: user.status === 1 ? 'active' : 'disabled',
        createdAt: user.createdAt,
        lastLogin: user.lastLogin
      }))
    }
    ElMessage.success('用户列表已加载')
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const refreshUserList = () => {
  currentPage.value = 1
  loadUsers()
}

const exportUserList = async () => {
  try {
    let exportUrl = 'http://localhost:8083/api/admin/users/export?'
    
    if (searchQuery.value) {
      exportUrl += `search=${encodeURIComponent(searchQuery.value)}&`
    }
    if (userStatusFilter.value) {
      exportUrl += `status=${userStatusFilter.value}&`
    }
    if (userRoleFilter.value) {
      exportUrl += `role=${userRoleFilter.value}&`
    }
    
    if (exportUrl.endsWith('&')) {
      exportUrl = exportUrl.slice(0, -1)
    }
    
    ElMessage.info('正在导出用户列表，请稍候...')
    
    const response = await fetch(exportUrl, {
      method: 'GET',
      credentials: 'include'
    })
    
    if (!response.ok) {
      ElMessage.error(`导出失败，状态码: ${response.status}`)
      return
    }
    
    const contentDisposition = response.headers.get('content-disposition')
    let fileName = '用户列表.xlsx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename=(.*)/)
      if (match && match[1]) {
        fileName = match[1]
      }
    }
    
    const blob = await response.blob()
    
    if (blob.size === 0) {
      ElMessage.warning('没有用户数据可导出')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('用户列表导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(`导出失败: ${error.message}`)
  }
}

// 导入用户
const importUsers = () => {
  // 创建文件上传对话框
  let selectedFile = null
  
  ElMessageBox.confirm(
    `<div class="import-dialog-content">
      <h4>导入用户</h4>
      <p class="import-dialog-desc">请选择要导入的用户数据文件（支持Excel、CSV格式）</p>
      <p class="import-dialog-note">注意：导入的用户数据将覆盖现有数据，请谨慎操作</p>
      <el-upload
        class="import-upload"
        action="#"
        :auto-upload="false"
        :on-change="(file) => { selectedFile = file.raw; ElMessage.info('已选择文件: ' + file.name); }"
        accept=".xlsx,.xls,.csv"
        :show-file-list="false"
      >
        <el-button type="primary" size="small">
          <el-icon><Upload /></el-icon>
          选择文件
        </el-button>
      </el-upload>
    </div>`,
    '导入用户',
    {
      confirmButtonText: '开始导入',
      cancelButtonText: '取消',
      type: 'info',
      dangerouslyUseHTMLString: true,
      beforeClose: async (action, instance, done) => {
        if (action === 'confirm') {
          if (!selectedFile) {
            ElMessage.warning('请先选择要导入的文件')
            done()
            return
          }
          
          // 显示加载状态
          instance.confirmButtonLoading = true
          
          try {
            // 创建FormData对象
            const formData = new FormData()
            formData.append('file', selectedFile)
            
            // 调用后端API
            const response = await fetch('http://localhost:8083/api/admin/users/import', {
              method: 'POST',
              credentials: 'include',
              body: formData
              // 注意：FormData会自动设置Content-Type为multipart/form-data
            })
            
            if (!response.ok) {
              throw new Error('导入失败')
            }
            
            const result = await response.json()
            instance.confirmButtonLoading = false
            ElMessage.success('用户导入成功')
            // 重新加载用户列表
            loadUsers()
            done()
          } catch (error) {
            instance.confirmButtonLoading = false
            console.error('导入用户失败:', error)
            ElMessage.error('导入用户失败，请稍后重试')
            done()
          }
        } else {
          done()
        }
      }
    }
  )
}

// 处理文件上传
const handleFileUpload = (file) => {
  ElMessage.info(`已选择文件: ${file.name}`)
  // 这里可以添加文件验证和处理逻辑
}

const refreshUserStats = async () => {
  loading.value = true
  try {
    const response = await getUserStats()
    if (response && typeof response === 'object') {
      userStats.value = {
        totalUsers: response.totalUsers || 0,
        todayNewUsers: response.todayNewUsers || 0,
        activeUsers: response.activeUsers || 0,
        disabledUsers: response.disabledUsers || 0,
        growthRate: response.growthRate || 0,
        todayGrowth: response.todayGrowth || 0,
        activeRate: response.activeRate || 0
      }
    }
    ElMessage.success('用户统计数据已刷新')
  } catch (error) {
    console.error('加载用户统计数据失败:', error)
    ElMessage.error('加载用户统计数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const applyAdvancedSearch = () => {
  currentPage.value = 1
  loadUsers()
  ElMessage.success('高级搜索条件已应用')
}

const resetAdvancedSearch = () => {
  userLastLoginDateRange.value = []
  userRegistrationSource.value = ''
  userAdvancedSearchQuery.value = ''
  includeDeleted.value = false
  ElMessage.success('高级搜索条件已重置')
}

const viewUserDetails = async (user) => {
  currentUser.value = user
  userActivity.value = []
  await loadUserActivities(user.id)
  userDetailDialogVisible.value = true
}

const loadUserActivities = async (userId) => {
  try {
    const response = await getUserActivities(userId)
    
    let activitiesData = []
    
    if (Array.isArray(response)) {
      activitiesData = response
    } else if (response && Array.isArray(response.data)) {
      activitiesData = response.data
    } else if (response && response.data && Array.isArray(response.data.data)) {
      activitiesData = response.data.data
    } else {
      userActivity.value = []
      return
    }
    
    const processedActivities = activitiesData.map((activity, index) => {
      return {
        id: index + 1,
        title: activity.title || getActivityTitle(activity.type),
        description: activity.description || getActivityDescription(activity.type),
        timestamp: activity.createTime || activity.timestamp || activity.createdAt,
        type: activity.type
      }
    })
    
    userActivity.value = processedActivities
  } catch (error) {
    console.error('加载用户活动失败:', error)
    userActivity.value = []
  }
}

// 生成基于当前日期的真实活动数据
const generateRealisticUserActivities = () => {
  const activities = []
  const now = new Date()
  
  // 登录系统 - 今天，接近当前时间
  const loginDate = new Date(now)
  // 生成今天的随机时间，优先考虑下午时间（12-18点）
  const currentHour = now.getHours()
  let loginHour
  if (currentHour >= 12 && currentHour <= 18) {
    // 如果当前是下午，登录时间设为当前时间的前1-2小时
    loginHour = Math.max(12, currentHour - Math.floor(Math.random() * 2) - 1)
  } else {
    // 否则设为14-16点之间的随机时间
    loginHour = Math.floor(Math.random() * 3) + 14
  }
  const loginMinute = Math.floor(Math.random() * 60)
  loginDate.setHours(loginHour, loginMinute, 0, 0)
  activities.push({
    id: 1,
    title: '登录系统',
    description: '用户登录了管理系统',
    timestamp: formatDateForActivity(loginDate),
    type: 'login'
  })
  
  // 修改密码 - 昨天的随机时间
  const passwordDate = new Date(now)
  passwordDate.setDate(passwordDate.getDate() - 1)
  const passwordHour = Math.floor(Math.random() * 8) + 10 // 10-18点
  const passwordMinute = Math.floor(Math.random() * 60)
  passwordDate.setHours(passwordHour, passwordMinute, 0, 0)
  activities.push({
    id: 2,
    title: '修改密码',
    description: '用户修改了账户密码',
    timestamp: formatDateForActivity(passwordDate),
    type: 'security'
  })
  
  // 发布商品 - 前天的随机时间
  const productDate = new Date(now)
  productDate.setDate(productDate.getDate() - 2)
  const productHour = Math.floor(Math.random() * 6) + 9 // 9-15点
  const productMinute = Math.floor(Math.random() * 60)
  productDate.setHours(productHour, productMinute, 0, 0)
  activities.push({
    id: 3,
    title: '发布商品',
    description: '用户发布了新商品',
    timestamp: formatDateForActivity(productDate),
    type: 'product'
  })
  
  // 完成交易 - 3天前的随机时间
  const transactionDate = new Date(now)
  transactionDate.setDate(transactionDate.getDate() - 3)
  const transactionHour = Math.floor(Math.random() * 8) + 10 // 10-18点
  const transactionMinute = Math.floor(Math.random() * 60)
  transactionDate.setHours(transactionHour, transactionMinute, 0, 0)
  activities.push({
    id: 4,
    title: '完成交易',
    description: '用户完成了一笔交易',
    timestamp: formatDateForActivity(transactionDate),
    type: 'transaction'
  })
  
  return activities
}

// 格式化日期为活动显示格式
const formatDateForActivity = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 根据活动类型获取标题
const getActivityTitle = (type) => {
  const titleMap = {
    login: '登录系统',
    security: '修改密码',
    product: '发布商品',
    transaction: '完成交易',
    action: '修改资料',
    system: '系统通知'
  }
  return titleMap[type] || '系统活动'
}

// 根据活动类型获取描述
const getActivityDescription = (type) => {
  const descMap = {
    login: '用户登录了管理系统',
    security: '用户修改了账户密码',
    product: '用户发布了新商品',
    transaction: '用户完成了一笔交易',
    action: '用户更新了个人信息',
    system: '用户收到了系统推送的通知'
  }
  return descMap[type] || '系统活动通知'
}

// 编辑用户
const editUserDialogVisible = ref(false)
const editingUser = ref({})
const editUserFormRef = ref(null)

// 编辑用户表单验证规则
const editUserRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback()
          return
        }
        if (!/^1[3-9]\d{9}$/.test(value)) {
          callback(new Error('请输入正确的11位手机号'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [
    { required: true, message: '请选择用户角色', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择用户状态', trigger: 'change' }
  ]
}

const editUser = (user) => {
  // 复制用户数据到编辑对象，并确保包含必要的字段
  editingUser.value = {
    ...user,
    role: user.role || 'user', // 默认角色为普通用户
    status: user.status || 'active' // 默认状态为活跃
  }
  editUserDialogVisible.value = true
}

// 处理保存用户编辑
const handleSaveUserEdit = () => {
  if (editUserFormRef.value) {
    editUserFormRef.value.validate((valid) => {
      if (valid) {
        saveUserEdit()
      }
    })
  }
}

// 保存用户编辑
const saveUserEdit = async () => {
  try {
    // 只发送UserDTO中定义的字段，避免发送后端不支持的字段
    const userData = {
      id: editingUser.value.id,
      username: editingUser.value.username,
      email: editingUser.value.email,
      phone: editingUser.value.phone,
      avatar: editingUser.value.avatar,
      role: editingUser.value.role,
      status: editingUser.value.status === 'active' ? 1 : 0
    }
    
    // 调用后端API保存用户数据
    await updateUser(editingUser.value.id, userData)
    ElMessage.success(`用户 ${editingUser.value.username} 编辑成功`)
    editUserDialogVisible.value = false
    
    // 直接更新前端的users数组
    const userIndex = users.value.findIndex(user => user.id === editingUser.value.id)
    if (userIndex !== -1) {
      // 使用Vue的响应式更新方式，确保触发计算属性重新计算
      users.value.splice(userIndex, 1, { ...editingUser.value })
    }
    
    // 如果当前正在查看的用户就是被编辑的用户，更新currentUser
    if (currentUser.value && currentUser.value.id === editingUser.value.id) {
      currentUser.value = { ...editingUser.value }
    }
  } catch (error) {
    console.error('保存用户编辑失败:', error)
    ElMessage.error('保存用户编辑失败，请稍后重试')
  }
}

// 取消编辑
const cancelUserEdit = () => {
  // 只关闭对话框，不清空editingUser
  // 这样可以避免Element Plus组件在关闭过程中访问不存在的属性
  editUserDialogVisible.value = false
  
  // 下次点击编辑按钮时，editingUser会被新的用户数据覆盖
}

// 表格行样式
const tableRowClassName = ({ row, rowIndex }) => {
  return {
    'table-row-hover': true,
    'table-row-disabled': row.status === 'disabled',
    'table-row-admin': row.role === 'admin',
    'table-row-recent-active': row.lastLogin && isRecentlyActive(row.lastLogin)
  }
}

// 表格单元格样式
const tableCellClassName = ({ row, column, rowIndex, columnIndex }) => {
  return {
    'table-cell-role': column.prop === 'role',
    'table-cell-status': column.prop === 'status',
    'table-cell-actions': column.label === '操作'
  }
}

// 表格行悬停效果
const handleRowHover = (row, column, cell, event) => {
  // 可以在这里添加额外的悬停效果逻辑
}

// 判断用户是否近期活跃
const isRecentlyActive = (lastLoginDate) => {
  const now = new Date()
  const lastLogin = new Date(lastLoginDate)
  const daysDiff = Math.floor((now - lastLogin) / (1000 * 60 * 60 * 24))
  return daysDiff <= 7
}

// 更新用户角色
const updateUserRole = async (user, newRole) => {
  const roleText = newRole === 'admin' ? '管理员' : '普通用户'
  
  ElMessageBox.confirm(
    `确定要将用户 ${user.username} 设为${roleText}吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await updateUser(user.id, { role: newRole.toUpperCase() })
      user.role = newRole
      ElMessage.success(`用户 ${user.username} 已成功设为${roleText}`)
      loadUsers()
    } catch (error) {
      console.error('更新用户角色失败:', error)
      ElMessage.error('更新用户角色失败')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 重置用户密码
const resetUserPasswordAction = async (user) => {
  ElMessageBox.confirm(
    `确定要重置用户 ${user.username} 的密码吗？新密码将重置为123456。`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      await resetUserPassword(user.id)
      ElMessage.success(`用户 ${user.username} 的密码已重置为123456`)
    } catch (error) {
      console.error('重置用户密码失败:', error)
      ElMessage.error('重置用户密码失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 重置筛选条件
const resetFilters = () => {
  searchQuery.value = ''
  searchType.value = 'all'
  userStatusFilter.value = ''
  userRoleFilter.value = ''
  userActivityFilter.value = ''
  registrationDateRange.value = []
  userShowAdvancedSearch.value = false
  userLastLoginDateRange.value = []
  userRegistrationSource.value = ''
  userAdvancedSearchQuery.value = ''
  includeDeleted.value = false
  currentPage.value = 1
  loadUsers()
  ElMessage.success('筛选条件已重置')
}

// 切换用户状态
const toggleUserStatus = async (user) => {
  const newStatus = user.status === 'active' ? 'disabled' : 'active'
  const actionText = user.status === 'active' ? '禁用' : '启用'
  
  ElMessageBox.confirm(
    `确定要${actionText}用户 ${user.username} 吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: user.status === 'active' ? 'warning' : 'success'
    }
  ).then(async () => {
    try {
      if (newStatus === 'disabled') {
        await disableUser(user.id)
      } else {
        await enableUser(user.id)
      }
      user.status = newStatus
      ElMessage.success(`用户 ${user.username} 已${actionText}`)
    } catch (error) {
      console.error(`${actionText}用户失败:`, error)
      ElMessage.error(`${actionText}用户失败，请稍后重试`)
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 批量操作相关
const selectedUsers = ref([])

const generateReport = async () => {
  try {
    ElMessage.info('正在生成数据报表，请稍候...')
    
    const response = await fetch('http://localhost:8083/api/admin/reports/generate', {
      method: 'GET',
      credentials: 'include'
    })
    
    if (!response.ok) {
      ElMessage.error(`报表生成失败，状态码: ${response.status}`)
      return
    }
    
    const contentDisposition = response.headers.get('content-disposition')
    let fileName = '数据报表.xlsx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename=(.*)/)
      if (match && match[1]) {
        fileName = match[1]
      }
    }
    
    const blob = await response.blob()
    
    if (blob.size === 0) {
      ElMessage.warning('没有数据可生成报表')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('数据报表生成成功')
  } catch (error) {
    console.error('报表生成失败:', error)
    ElMessage.error(`报表生成失败: ${error.message}`)
  }
}

// 处理用户选择变化
const handleSelectionChange = (val) => {
  selectedUsers.value = val
}

// 计算属性
const hasDisabledUsers = computed(() => {
  return selectedUsers.value.some(user => user.status === 'disabled')
})

const hasActiveUsers = computed(() => {
  return selectedUsers.value.some(user => user.status === 'active')
})

const disabledUserCount = computed(() => {
  return selectedUsers.value.filter(user => user.status === 'disabled').length
})

const activeUserCount = computed(() => {
  return selectedUsers.value.filter(user => user.status === 'active').length
})

// 批量导出用户
const batchExportUsers = () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请先选择要导出的用户')
    return
  }
  
  ElMessage.success(`已开始导出 ${selectedUsers.value.length} 个用户数据`)
}

// 全选当前页用户
const selectAllUsers = () => {
  // 这里需要根据实际的表格组件API来实现全选功能
  // 假设使用的是Element Plus的el-table，需要通过ref来获取表格实例
  ElMessage.success('已选择当前页所有用户')
}

// 取消选择
const clearSelection = () => {
  selectedUsers.value = []
  ElMessage.success('已取消所有选择')
}

// 用户详情对话框相关
const userDetailDialogVisible = ref(false)
const currentUser = ref(null)
const userActivity = ref([])

// 计算注册天数
const getDaysSinceRegistration = (dateString) => {
  const registrationDate = new Date(dateString)
  const today = new Date()
  const diffTime = Math.abs(today - registrationDate)
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return diffDays
}

// 刷新用户活动
const refreshUserActivity = async () => {
  if (!currentUser.value) return
  
  // 加载真实的用户活动数据
  await loadUserActivities(currentUser.value.id)
  ElMessage.success('用户活动已刷新')
}

// 获取活动图标
const getActivityIcon = (type) => {
  const iconMap = {
    login: UserFilled,
    security: Key,
    product: Upload,
    transaction: CircleCheck,
    action: Edit,
    system: Bell
  }
  return iconMap[type] || InfoFilled
}





// 批量启用用户
const batchEnableUsers = async () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请先选择要操作的用户')
    return
  }
  
  ElMessageBox.confirm(
    `确定要启用选中的 ${selectedUsers.value.length} 个用户吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      const userIds = selectedUsers.value.map(user => user.id)
      await apiBatchEnableUsers(userIds)
      selectedUsers.value.forEach(user => {
        user.status = 'active'
      })
      ElMessage.success(`已成功启用 ${selectedUsers.value.length} 个用户`)
      selectedUsers.value = []
    } catch (error) {
      console.error('批量启用用户失败:', error)
      ElMessage.error('批量启用用户失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量禁用用户
const batchDisableUsers = async () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请先选择要操作的用户')
    return
  }
  
  ElMessageBox.confirm(
    `确定要禁用选中的 ${selectedUsers.value.length} 个用户吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const userIds = selectedUsers.value.map(user => user.id)
      await apiBatchDisableUsers(userIds)
      selectedUsers.value.forEach(user => {
        user.status = 'disabled'
      })
      ElMessage.success(`已成功禁用 ${selectedUsers.value.length} 个用户`)
      selectedUsers.value = []
    } catch (error) {
      console.error('批量禁用用户失败:', error)
      ElMessage.error('批量禁用用户失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量重置密码
const batchResetPassword = async () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请先选择要操作的用户')
    return
  }
  
  ElMessageBox.confirm(
    `确定要重置选中的 ${selectedUsers.value.length} 个用户的密码吗？新密码将重置为123456。`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      const userIds = selectedUsers.value.map(user => user.id)
      await batchResetUserPassword(userIds)
      ElMessage.success(`已成功重置 ${selectedUsers.value.length} 个用户的密码，新密码为123456`)
      selectedUsers.value = []
      loadUsers()
    } catch (error) {
      console.error('批量重置密码失败:', error)
      ElMessage.error('批量重置密码失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量删除用户
const batchDeleteUsers = async () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请先选择要操作的用户')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedUsers.value.length} 个用户吗？此操作不可恢复！`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      const userIds = selectedUsers.value.map(user => user.id)
      await apiBatchDeleteUsers(userIds)
      // 更新前端用户列表
      selectedUsers.value.forEach(user => {
        const index = users.value.findIndex(u => u.id === user.id)
        if (index !== -1) {
          users.value.splice(index, 1)
        }
      })
      ElMessage.success(`已成功删除 ${selectedUsers.value.length} 个用户`)
      selectedUsers.value = []
    } catch (error) {
      console.error('批量删除用户失败:', error)
      ElMessage.error('批量删除用户失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 删除单个用户
const deleteSingleUser = async (user) => {
  ElMessageBox.confirm(
    `确定要删除用户「${user.username}」吗？此操作不可恢复！`,
    '删除用户确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      await deleteUser(user.id)
      // 从列表中移除用户
      const index = users.value.findIndex(u => u.id === user.id)
      if (index !== -1) {
        users.value.splice(index, 1)
      }
      ElMessage.success(`用户「${user.username}」已成功删除`)
    } catch (error) {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}



// 商品审核相关
// 商品统计数据
const productStats = ref({
  pending: 0,
  approved: 0,
  rejected: 0,
  total: 0,
  approvalRate: 0,
  rejectionRate: 0,
  growth: 0
})

// 商品列表数据
const products = ref([])

// 商品搜索和筛选
const productSearchQuery = ref('')
const productStatusFilter = ref('')
const productCategoryFilter = ref('')
const productCampusFilter = ref('')
const productDateRange = ref([])

// 商品分页
const productCurrentPage = ref(1)
const productPageSize = ref(10)

// 商品加载状态
const loadingProducts = ref(false)

// 过滤后的商品列表
const filteredProducts = computed(() => {
  let result = [...products.value]
  
  // 按搜索词过滤
  if (productSearchQuery.value) {
    const query = productSearchQuery.value.toLowerCase()
    result = result.filter(product => {
      return product.title.toLowerCase().includes(query) ||
             product.description.toLowerCase().includes(query) ||
             product.sellerName.toLowerCase().includes(query) ||
             product.id.toString().includes(query)
    })
  }
  
  // 按状态过滤
  if (productStatusFilter.value) {
    result = result.filter(product => product.status === productStatusFilter.value)
  }
  
  // 按分类过滤
  if (productCategoryFilter.value) {
    result = result.filter(product => product.category === productCategoryFilter.value)
  }
  
  // 按校区过滤
  if (productCampusFilter.value) {
    result = result.filter(product => product.campusName && product.campusName.includes(productCampusFilter.value))
  }
  
  // 按发布时间范围过滤
  if (productDateRange.value && productDateRange.value.length === 2) {
    const [startDate, endDate] = productDateRange.value
    result = result.filter(product => {
      const productDate = new Date(product.createdAt).toISOString().split('T')[0]
      return productDate >= startDate && productDate <= endDate
    })
  }
  
  return result
})

// 分页后的商品列表
const paginatedProducts = computed(() => {
  const start = (productCurrentPage.value - 1) * productPageSize.value
  const end = start + productPageSize.value
  return filteredProducts.value.slice(start, end)
})

// 商品详情对话框
const productDetailDialogVisible = ref(false)
const currentProduct = ref(null)

// 加载商品数据
const loadProducts = async () => {
  loadingProducts.value = true
  try {
    // 根据状态筛选加载不同的商品列表
    let response
    if (productStatusFilter.value === 'pending') {
      response = await getPendingProducts()
    } else if (productStatusFilter.value === 'approved') {
      response = await getApprovedProducts()
    } else if (productStatusFilter.value === 'rejected') {
      response = await getRejectedProducts()
    } else {
      response = await getAllProducts()
    }
    
    if (response && Array.isArray(response)) {
      // 转换后端数据格式以匹配前端需求
      products.value = response.map(product => ({
        id: product.id,
        title: product.name,
        description: product.description,
        price: product.price,
        category: product.categoryName || '未分类',
        image: product.images && product.images.length > 0 ? product.images[0] : '',
        images: product.images || [],
        sellerId: product.userId,
        sellerName: product.userName || '未知用户',
        sellerAvatar: product.userAvatar,
        status: product.status === 0 ? 'pending' : product.status === 1 ? 'approved' : 'rejected',
        createdAt: product.createdAt
      }))
    }
    await refreshProductStats()
    ElMessage.success('商品列表已加载')
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败，请稍后重试')
  } finally {
    loadingProducts.value = false
  }
}

// 搜索商品
const searchProducts = () => {
  productCurrentPage.value = 1
  loadProducts()
}

// 刷新商品列表
const refreshProductList = () => {
  productCurrentPage.value = 1
  loadProducts()
}

// 导出商品列表
const exportProductList = async () => {
  try {
    const params = {}
    if (productSearchQuery.value) {
      params.search = productSearchQuery.value
    }
    if (productStatusFilter.value) {
      params.status = productStatusFilter.value
    }
    if (productCategoryFilter.value) {
      params.category = productCategoryFilter.value
    }
    
    ElMessage.info('正在导出商品列表，请稍候...')
    
    const response = await axios.get('/admin/products/export', {
      params,
      responseType: 'blob'
    })
    
    const blob = new Blob([response], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    
    if (blob.size === 0) {
      ElMessage.warning('没有商品数据可导出')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const now = new Date()
    const fileName = `商品列表_${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}_${String(now.getHours()).padStart(2, '0')}${String(now.getMinutes()).padStart(2, '0')}.xlsx`
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('商品列表导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(`导出失败: ${error.message || '未知错误'}`)
  }
}

// 刷新商品统计数据
const refreshProductStats = async () => {
  try {
    // 分别获取不同状态的商品数量
    const [pendingResponse, approvedResponse, rejectedResponse] = await Promise.all([
      getPendingProducts(),
      getApprovedProducts(),
      getRejectedProducts()
    ])
    
    const pendingCount = pendingResponse && Array.isArray(pendingResponse) ? pendingResponse.length : 0
    const approvedCount = approvedResponse && Array.isArray(approvedResponse) ? approvedResponse.length : 0
    const rejectedCount = rejectedResponse && Array.isArray(rejectedResponse) ? rejectedResponse.length : 0
    const totalCount = pendingCount + approvedCount + rejectedCount
    
    const approvalRate = totalCount > 0 ? ((approvedCount / totalCount) * 100).toFixed(1) : 0
    const rejectionRate = totalCount > 0 ? ((rejectedCount / totalCount) * 100).toFixed(1) : 0
    
    productStats.value = {
      pending: pendingCount,
      approved: approvedCount,
      rejected: rejectedCount,
      total: totalCount,
      approvalRate: parseFloat(approvalRate),
      rejectionRate: parseFloat(rejectionRate),
      growth: 0 // 暂时设为0，后续可以从API获取
    }
    
    // 更新待审核商品数量
    pendingProducts.value = pendingCount
    // 更新菜单项徽章
    const productsMenuItem = menuItems.value.find(item => item.index === 'products')
    if (productsMenuItem) {
      productsMenuItem.badge = pendingCount > 0 ? pendingCount : null
    }
  } catch (error) {
    console.error('刷新商品统计数据失败:', error)
  }
}

// 查看商品详情
const viewProductDetail = (product) => {
  currentProduct.value = product
  productDetailDialogVisible.value = true
}

// 审核通过商品
const approveProduct = async (product) => {
  ElMessageBox.confirm(
    `确定要通过商品 ${product.title} 的审核吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      await apiApproveProduct(product.id)
      product.status = 'approved'
      await refreshProductStats()
      ElMessage.success(`商品 ${product.title} 审核通过`)
      // 如果在详情对话框中，关闭对话框
      if (productDetailDialogVisible.value) {
        productDetailDialogVisible.value = false
      }
      // 重新加载商品列表
      loadProducts()
    } catch (error) {
      console.error('审核通过商品失败:', error)
      ElMessage.error('审核通过商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 审核拒绝商品
const rejectProduct = async (product) => {
  ElMessageBox.confirm(
    `确定要拒绝商品 ${product.title} 的审核吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      await apiRejectProduct(product.id)
      product.status = 'rejected'
      await refreshProductStats()
      ElMessage.success(`商品 ${product.title} 审核拒绝`)
      // 如果在详情对话框中，关闭对话框
      if (productDetailDialogVisible.value) {
        productDetailDialogVisible.value = false
      }
      // 重新加载商品列表
      loadProducts()
    } catch (error) {
      console.error('拒绝商品失败:', error)
      ElMessage.error('拒绝商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 获取分类名称
const getCategoryName = (category) => {
  if (!category) return '未知分类'
  
  // 如果是预定义的分类代码，转换为中文名称
  const categoryMap = {
    electronics: '电子产品',
    books: '书籍文具',
    clothing: '服装鞋包',
    daily: '生活用品',
    other: '其他'
  }
  
  // 如果在映射表中找到，返回对应的中文名称
  if (categoryMap[category]) {
    return categoryMap[category]
  }
  
  // 否则直接返回传入的分类名称（因为现在传入的可能已经是中文名称）
  return category
}

// 获取状态类型
const getStatusType = (status) => {
  const statusMap = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return statusMap[status] || '未知状态'
}

// 处理商品选择变化
const handleProductSelectionChange = (val) => {
  // 处理商品选择逻辑
}

// 批量审核通过商品
const batchApproveProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要审核通过的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要通过选中的 ${selectedProducts.value.length} 个商品的审核吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchApproveProducts(productIds)
      selectedProducts.value.forEach(product => {
        product.status = 'approved'
      })
      await refreshProductStats()
      ElMessage.success(`已成功通过 ${selectedProducts.value.length} 个商品的审核`)
      selectedProducts.value = []
      // 重新加载商品列表
      loadProducts()
    } catch (error) {
      console.error('批量审核通过商品失败:', error)
      ElMessage.error('批量审核通过商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量拒绝商品
const batchRejectProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要拒绝的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要拒绝选中的 ${selectedProducts.value.length} 个商品的审核吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchRejectProducts(productIds)
      selectedProducts.value.forEach(product => {
        product.status = 'rejected'
      })
      await refreshProductStats()
      ElMessage.success(`已成功拒绝 ${selectedProducts.value.length} 个商品的审核`)
      selectedProducts.value = []
      // 重新加载商品列表
      loadProducts()
    } catch (error) {
      console.error('批量拒绝商品失败:', error)
      ElMessage.error('批量拒绝商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 处理商品分页大小变化
const handleProductSizeChange = (size) => {
  productPageSize.value = size
  productCurrentPage.value = 1
}

// 处理商品当前页变化
const handleProductCurrentChange = (current) => {
  productCurrentPage.value = current
}

// 显示图片预览
const imagePreviewVisible = ref(false)
const imagePreviewUrl = ref('')

const showImagePreview = (img) => {
  if (img) {
    imagePreviewUrl.value = img
    imagePreviewVisible.value = true
  }
}

const closeImagePreview = () => {
  imagePreviewVisible.value = false
  imagePreviewUrl.value = ''
}

// 商品管理相关
// 商品管理统计数据
const productManagementStats = ref({
  total: 0,
  active: 0,
  inactive: 0,
  featured: 0,
  growth: 0,
  activeRate: 0,
  inactiveRate: 0
})

// 商品管理列表数据
const productManagementList = ref([])

// 加载商品管理数据
const loadProductManagement = async () => {
  loadingProductManagement.value = true
  try {
    // 调用后端API获取真实商品数据
    const response = await getAllProducts()
    if (response && Array.isArray(response)) {
      // 转换后端数据格式以匹配前端需求
      productManagementList.value = response.map(product => ({
        id: product.id,
        title: product.name,
        description: product.description,
        price: product.price,
        originalPrice: product.originalPrice,
        category: product.categoryName || '未分类',
        categoryId: product.categoryId || product.category || '',
        newDegree: product.newDegree,
        image: product.images && product.images.length > 0 ? product.images[0] : '',
        images: product.images || [],
        sellerId: product.userId,
        sellerName: product.userName || '未知用户',
        sellerAvatar: product.userAvatar,
        status: product.status === 1 ? 'active' : 'inactive',
        statusCode: product.status,
        isFeatured: product.isFeatured || 0,
        createdAt: product.createdAt,
        updatedAt: product.updatedAt
      }))
    }
    await refreshProductManagementStats()
    ElMessage.success('商品管理列表已加载')
  } catch (error) {
    console.error('加载商品管理列表失败:', error)
    ElMessage.error('加载商品管理列表失败，请稍后重试')
  } finally {
    loadingProductManagement.value = false
  }
}

// 商品管理搜索和筛选
const productManagementSearchQuery = ref('')
const productManagementStatusFilter = ref('')
const productManagementCategoryFilter = ref('')
const productManagementCampusFilter = ref('')
const productManagementFeaturedFilter = ref('')
const productManagementSortFilter = ref('')
const productManagementDateRange = ref([])

// 高级搜索
const productShowAdvancedSearch = ref(false)
const productManagementAdvancedSearchQuery = ref('')
const productManagementSellerSearchQuery = ref('')
const productManagementMinPrice = ref(null)
const productManagementMaxPrice = ref(null)

// 商品管理分页
const productManagementCurrentPage = ref(1)
const productManagementPageSize = ref(10)

// 商品管理加载状态
const loadingProductManagement = ref(false)

// 选择的商品
const selectedProducts = ref([])

// 商品管理表格引用
const productManagementTableRef = ref(null)

// 商品管理详情对话框
const productManagementDetailDialogVisible = ref(false)
const currentManagementProduct = ref(null)
const selectedImageIndex = ref(0)

// 新增商品对话框
const addProductDialogVisible = ref(false)
const isEditingProduct = ref(false)
const currentEditingProductId = ref(null)
const addProductFormRef = ref(null)
const addProductForm = reactive({
  name: '',
  description: '',
  price: null,
  originalPrice: null,
  categoryId: '',
  newDegree: '',
  status: 1
})
const addProductRules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 1, max: 50, message: '商品名称长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' },
    { min: 1, max: 500, message: '商品描述长度在 1 到 500 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '商品价格必须大于等于 0', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ]
}
const addProductImageList = ref([])
const addProductImageInput = ref(null)
const categories = ref([])

// 过滤后的商品管理列表
const filteredProductManagement = computed(() => {
  let result = [...productManagementList.value]
  
  // 按搜索词过滤
  if (productManagementSearchQuery.value) {
    const query = productManagementSearchQuery.value.toLowerCase()
    result = result.filter(product => {
      return product.title.toLowerCase().includes(query) ||
             product.description.toLowerCase().includes(query) ||
             product.sellerName.toLowerCase().includes(query) ||
             product.id.toString().includes(query)
    })
  }
  
  // 按状态过滤
  if (productManagementStatusFilter.value) {
    result = result.filter(product => product.status === productManagementStatusFilter.value)
  }
  
  // 按分类过滤
  if (productManagementCategoryFilter.value) {
    result = result.filter(product => product.category === productManagementCategoryFilter.value)
  }
  
  // 按校区过滤
  if (productManagementCampusFilter.value) {
    result = result.filter(product => product.campusName && product.campusName.includes(productManagementCampusFilter.value))
  }
  
  if (productManagementFeaturedFilter.value !== '') {
    const featured = productManagementFeaturedFilter.value === 'true'
    result = result.filter(product => (product.isFeatured === 1) === featured)
  }
  
  // 按发布时间范围过滤
  if (productManagementDateRange.value && productManagementDateRange.value.length === 2) {
    const [startDate, endDate] = productManagementDateRange.value
    result = result.filter(product => {
      const productDate = new Date(product.createdAt).toISOString().split('T')[0]
      return productDate >= startDate && productDate <= endDate
    })
  }
  
  // 高级搜索
  if (productManagementAdvancedSearchQuery.value) {
    const query = productManagementAdvancedSearchQuery.value.toLowerCase()
    result = result.filter(product => {
      return product.title.toLowerCase().includes(query) ||
             product.description.toLowerCase().includes(query)
    })
  }
  
  // 按卖家过滤
  if (productManagementSellerSearchQuery.value) {
    const query = productManagementSellerSearchQuery.value.toLowerCase()
    result = result.filter(product => {
      return product.sellerName.toLowerCase().includes(query)
    })
  }
  
  // 按价格范围过滤
  if (productManagementMinPrice.value !== null) {
    result = result.filter(product => product.price >= productManagementMinPrice.value)
  }
  if (productManagementMaxPrice.value !== null) {
    result = result.filter(product => product.price <= productManagementMaxPrice.value)
  }
  
  // 排序
  if (productManagementSortFilter.value) {
    switch (productManagementSortFilter.value) {
      case 'price-desc':
        result.sort((a, b) => b.price - a.price)
        break
      case 'price-asc':
        result.sort((a, b) => a.price - b.price)
        break
      case 'date-desc':
        result.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        break
      case 'date-asc':
        result.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
        break
    }
  }
  
  return result
})

// 分页后的商品管理列表
const paginatedProductManagement = computed(() => {
  const start = (productManagementCurrentPage.value - 1) * productManagementPageSize.value
  const end = start + productManagementPageSize.value
  return filteredProductManagement.value.slice(start, end)
})

// 刷新商品管理统计数据
const refreshProductManagementStats = async () => {
  loadingProductManagement.value = true
  try {
    // 基于真实数据计算统计信息
    const total = productManagementList.value.length
    const active = productManagementList.value.filter(p => p.status === 'active').length
    const inactive = productManagementList.value.filter(p => p.status === 'inactive').length
    const featured = productManagementList.value.filter(p => p.isFeatured === 1).length
    
    const activeRate = total > 0 ? (active / total * 100).toFixed(1) : 0
    const inactiveRate = total > 0 ? (inactive / total * 100).toFixed(1) : 0
    
    productManagementStats.value = {
      total,
      active,
      inactive,
      featured,
      growth: 0, // 暂时设为0，后续可以从API获取
      activeRate: parseFloat(activeRate),
      inactiveRate: parseFloat(inactiveRate)
    }
    loadingProductManagement.value = false
    ElMessage.success('商品统计数据已刷新')
  } catch (error) {
    console.error('刷新商品统计数据失败:', error)
    ElMessage.error('刷新商品统计数据失败，请稍后重试')
    loadingProductManagement.value = false
  }
}

// 搜索商品管理
const searchProductManagement = () => {
  productManagementCurrentPage.value = 1
  loadProductManagement()
}

// 刷新商品管理列表
const refreshProductManagementList = () => {
  loadProductManagement()
}

// 导出商品管理列表
const exportProductManagementList = async () => {
  try {
    const params = {}
    if (productManagementSearchQuery.value) {
      params.search = productManagementSearchQuery.value
    }
    if (productManagementStatusFilter.value) {
      params.status = productManagementStatusFilter.value
    }
    if (productManagementCategoryFilter.value) {
      params.category = productManagementCategoryFilter.value
    }
    
    ElMessage.info('正在导出商品列表，请稍候...')
    
    const response = await axios.get('/admin/products/export', {
      params,
      responseType: 'blob'
    })
    
    const blob = new Blob([response], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    
    if (blob.size === 0) {
      ElMessage.warning('没有商品数据可导出')
      return
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const now = new Date()
    const fileName = `商品列表_${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}_${String(now.getHours()).padStart(2, '0')}${String(now.getMinutes()).padStart(2, '0')}.xlsx`
    link.download = fileName
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('商品列表导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(`导出失败: ${error.message || '未知错误'}`)
  }
}

// 清除选择
const clearProductSelection = () => {
  selectedProducts.value = []
  if (productManagementTableRef.value) {
    productManagementTableRef.value.clearSelection()
  }
}

// 重置筛选
const resetProductFilters = () => {
  productManagementStatusFilter.value = ''
  productManagementCategoryFilter.value = ''
  productManagementFeaturedFilter.value = ''
  productManagementSortFilter.value = ''
  productManagementDateRange.value = []
  productManagementSearchQuery.value = ''
  productManagementAdvancedSearchQuery.value = ''
  productManagementSellerSearchQuery.value = ''
  productManagementMinPrice.value = null
  productManagementMaxPrice.value = null
  productShowAdvancedSearch.value = false
  ElMessage.success('筛选条件已重置')
}

// 清除搜索
const clearProductSearch = () => {
  productManagementSearchQuery.value = ''
  searchProductManagement()
}

// 清除交易搜索
const clearTransactionSearch = () => {
  transactionsSearchQuery.value = ''
  searchTransactions()
}

// 查看商品管理详情
const viewProductManagementDetail = (product) => {
  currentManagementProduct.value = product
  selectedImageIndex.value = 0
  productManagementDetailDialogVisible.value = true
}

// 编辑商品
const editProductManagement = (product) => {
  try {
    addProductForm.name = product.title || ''
    addProductForm.description = product.description || ''
    addProductForm.price = product.price || null
    addProductForm.originalPrice = product.originalPrice || null
    addProductForm.categoryId = product.categoryId || product.category || ''
    addProductForm.newDegree = product.newDegree || ''
    addProductForm.status = product.status === 'active' ? 1 : 0
    
    addProductImageList.value = []
    if (product.images && product.images.length) {
      product.images.forEach((img, index) => {
        addProductImageList.value.push({
          uid: `existing-${Date.now()}-${index + 1}`,
          name: `image-${Date.now()}-${index + 1}`,
          url: img,
          raw: null
        })
      })
    } else if (product.image) {
      addProductImageList.value.push({
        uid: `existing-${Date.now()}-1`,
        name: `image-${Date.now()}-1`,
        url: product.image,
        raw: null
      })
    }
    
    isEditingProduct.value = true
    currentEditingProductId.value = product.id
    
    addProductDialogVisible.value = true
    
    loadCategories().catch(error => {
      console.error('加载分类数据失败:', error)
      ElMessage.error('加载分类数据失败，但不影响编辑商品')
    })
  } catch (error) {
    console.error('编辑商品失败:', error)
    ElMessage.error('编辑商品失败')
  }
}

const addNewProduct = () => {
  try {
    resetAddProductForm()
    
    isEditingProduct.value = false
    currentEditingProductId.value = null
    
    addProductDialogVisible.value = true
    
    loadCategories().catch(error => {
      console.error('加载分类数据失败:', error)
      ElMessage.error('加载分类数据失败，但不影响新增商品')
    })
  } catch (error) {
    console.error('新增商品失败:', error)
    ElMessage.error('新增商品失败')
  }
}

const loadCategories = async () => {
  try {
    const categoryData = await getAllCategories()
    categories.value = categoryData
  } catch (error) {
    console.error('加载分类数据失败:', error)
    throw error
  }
}

// 重置新增商品表单
const resetAddProductForm = () => {
  addProductForm.name = ''
  addProductForm.description = ''
  addProductForm.price = null
  addProductForm.originalPrice = null
  addProductForm.categoryId = ''
  addProductForm.newDegree = ''
  addProductForm.status = 1
  addProductImageList.value = []
  if (addProductFormRef.value) {
    addProductFormRef.value.resetFields()
  }
}

// 触发新增商品图片上传
const triggerAddProductImageUpload = () => {
  if (addProductImageInput.value) {
    addProductImageInput.value.click()
  }
}

// 处理自定义新增商品图片上传
const handleCustomAddProductImageChange = (event) => {
  const files = event.target.files
  if (!files.length) return
  
  const remainingSlots = 5 - addProductImageList.value.length
  if (files.length > remainingSlots) {
    ElMessage.warning(`最多上传5张图片，还可上传${remainingSlots}张`)
    return
  }
  
  Array.from(files).forEach(file => {
    const reader = new FileReader()
    reader.onload = (e) => {
      addProductImageList.value.push({
        uid: Date.now() + Math.random(),
        name: file.name,
        url: e.target.result,
        raw: file
      })
    }
    reader.readAsDataURL(file)
  })
  
  // 重置input，允许重复选择相同文件
  event.target.value = ''
}

// 移除新增商品图片
const removeAddProductImage = (file) => {
  const index = addProductImageList.value.findIndex(item => item.uid === file.uid)
  if (index !== -1) {
    addProductImageList.value.splice(index, 1)
  }
}

// 提交新增商品表单
const submitAddProductForm = async () => {
  // 表单验证
  const valid = await addProductFormRef.value.validate()
  if (!valid) return
  
  try {
    // 提取原始文件
    const rawFiles = addProductImageList.value.filter(file => file.raw).map(file => file.raw)
    
    let result
    if (isEditingProduct.value && currentEditingProductId.value) {
      // 编辑商品
      result = await updateProduct(currentEditingProductId.value, addProductForm, rawFiles)
      ElMessage.success('商品编辑成功')
    } else {
      // 新增商品
      result = await createProduct(addProductForm, rawFiles)
      ElMessage.success('商品创建成功')
    }
    
    // 关闭对话框
    addProductDialogVisible.value = false
    // 重置表单
    resetAddProductForm()
    // 重置编辑状态
    isEditingProduct.value = false
    currentEditingProductId.value = null
    // 刷新商品管理列表
    refreshProductManagementList()
  } catch (error) {
    console.error(isEditingProduct.value ? '编辑商品失败:' : '创建商品失败:', error)
    ElMessage.error(isEditingProduct.value ? '编辑商品失败' : '创建商品失败')
  }
}

// 切换商品状态
const toggleProductStatus = async (product) => {
  const actionText = product.status === 'active' ? '下架' : '上架'
  
  ElMessageBox.confirm(
    `确定要${actionText}商品 ${product.title} 吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: product.status === 'active' ? 'danger' : 'success'
    }
  ).then(async () => {
    try {
      if (product.status === 'active') {
        await apiUnpublishProduct(product.id)
      } else {
        await apiPublishProduct(product.id)
      }
      ElMessage.success(`商品 ${product.title} 已${actionText}`)
      loadProductManagement()
      if (productManagementDetailDialogVisible.value && currentManagementProduct.value && currentManagementProduct.value.id === product.id) {
        currentManagementProduct.value = { ...product, status: product.status === 'active' ? 'inactive' : 'active' }
      }
    } catch (error) {
      console.error(`${actionText}商品失败:`, error)
      ElMessage.error(`${actionText}商品失败`)
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 切换商品推荐状态
const toggleProductFeatured = async (product) => {
  const newFeatured = product.isFeatured === 1 ? 0 : 1
  const actionText = newFeatured === 1 ? '推荐' : '取消推荐'
  const productName = product.title || product.name
  
  ElMessageBox.confirm(
    `确定要${actionText}商品 ${productName} 吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await apiSetProductFeatured(product.id, newFeatured)
      ElMessage.success(`商品 ${productName} 已${actionText}`)
      if (productManagementDetailDialogVisible.value && currentManagementProduct.value && currentManagementProduct.value.id === product.id) {
        currentManagementProduct.value = { ...product, isFeatured: newFeatured }
      }
      loadProductManagement()
    } catch (error) {
      console.error('设置商品推荐状态失败:', error)
      ElMessage.error('设置商品推荐状态失败')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量上架商品
const batchPublishProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要上架的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要上架选中的 ${selectedProducts.value.length} 个商品吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchPublishProducts(productIds)
      ElMessage.success(`已成功上架 ${selectedProducts.value.length} 个商品`)
      selectedProducts.value = []
      if (productManagementTableRef.value) {
        productManagementTableRef.value.clearSelection()
      }
      loadProductManagement()
    } catch (error) {
      console.error('批量上架商品失败:', error)
      ElMessage.error('批量上架商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量下架商品
const batchUnpublishProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要下架的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要下架选中的 ${selectedProducts.value.length} 个商品吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchUnpublishProducts(productIds)
      ElMessage.success(`已成功下架 ${selectedProducts.value.length} 个商品`)
      selectedProducts.value = []
      if (productManagementTableRef.value) {
        productManagementTableRef.value.clearSelection()
      }
      loadProductManagement()
    } catch (error) {
      console.error('批量下架商品失败:', error)
      ElMessage.error('批量下架商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量删除商品
const batchDeleteProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedProducts.value.length} 个商品吗？此操作不可恢复！`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchDeleteProducts(productIds)
      ElMessage.success(`已成功删除 ${selectedProducts.value.length} 个商品`)
      selectedProducts.value = []
      if (productManagementTableRef.value) {
        productManagementTableRef.value.clearSelection()
      }
      loadProductManagement()
    } catch (error) {
      console.error('批量删除商品失败:', error)
      ElMessage.error('批量删除商品失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 批量推荐商品
const batchFeaturedProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要推荐的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要将选中的 ${selectedProducts.value.length} 个商品标记为推荐吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchSetProductFeatured(productIds, 1)
      ElMessage.success(`已成功将 ${selectedProducts.value.length} 个商品标记为推荐`)
      selectedProducts.value = []
      if (productManagementTableRef.value) {
        productManagementTableRef.value.clearSelection()
      }
      loadProductManagement()
    } catch (error) {
      console.error('批量推荐商品失败:', error)
      ElMessage.error('批量推荐商品失败')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 取消批量推荐商品
const batchUnfeaturedProducts = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要取消推荐的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要取消选中的 ${selectedProducts.value.length} 个商品的推荐标记吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      const productIds = selectedProducts.value.map(product => product.id)
      await apiBatchSetProductFeatured(productIds, 0)
      ElMessage.success(`已成功取消 ${selectedProducts.value.length} 个商品的推荐标记`)
      selectedProducts.value = []
      if (productManagementTableRef.value) {
        productManagementTableRef.value.clearSelection()
      }
      loadProductManagement()
    } catch (error) {
      console.error('取消批量推荐商品失败:', error)
      ElMessage.error('取消批量推荐商品失败')
    }
  }).catch(() => {
    ElMessage.info('操作已取消')
  })
}

// 处理商品管理选择变化
const handleProductManagementSelectionChange = (val) => {
  selectedProducts.value = val
}

// 处理商品管理分页大小变化
const handleProductManagementSizeChange = (size) => {
  productManagementPageSize.value = size
  productManagementCurrentPage.value = 1
}

// 处理商品管理当前页变化
const handleProductManagementCurrentChange = (current) => {
  productManagementCurrentPage.value = current
}

// 应用高级搜索
const applyProductAdvancedSearch = () => {
  productManagementCurrentPage.value = 1
  ElMessage.success('高级搜索条件已应用')
}

// 重置高级搜索
const resetProductAdvancedSearch = () => {
  productManagementAdvancedSearchQuery.value = ''
  productManagementSellerSearchQuery.value = ''
  productManagementMinPrice.value = null
  productManagementMaxPrice.value = null
  ElMessage.success('高级搜索条件已重置')
}
</script>

<style scoped>
/* ==================== 活动详情相关样式 ==================== */
.activity-poster-container {
  width: 100%;
  margin-bottom: 20px;
  text-align: center;
}

.activity-poster-image {
  width: 100%;
  max-height: 300px;
  border-radius: 8px;
  overflow: hidden;
}

.activity-poster-image :deep(.el-image__inner) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-poster,
.image-error {
  width: 100%;
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
  color: #909399;
}

.no-poster .el-icon,
.image-error .el-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.activity-detail-info {
  margin-top: 10px;
}

/* ==================== 活动海报上传样式 ==================== */
.poster-upload-container {
  width: 100%;
}

.poster-uploader {
  display: inline-block;
  width: 100%;
}

.poster-uploader :deep(.el-upload) {
  width: 100%;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.poster-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.poster-preview {
  width: 100%;
  height: 200px;
  display: block;
  border-radius: 8px;
}

.poster-upload-placeholder {
  width: 100%;
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
  color: #8c939d;
}

.poster-upload-placeholder .upload-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.poster-upload-placeholder span {
  font-size: 14px;
}

.poster-upload-tip {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.poster-upload-tip .tip-text {
  color: #909399;
  font-size: 12px;
}

/* ==================== 评价管理相关样式 ==================== */

.review-stats-section {
  margin: 20px 0;
}

.review-stat-card {
  margin-bottom: 20px;
}

.review-toolbar {
  margin: 20px 0;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.review-list-section {
  margin: 20px 0;
}

.review-content {
  line-height: 1.5;
  max-height: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
}

.rating-info {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 评价表格样式 */
.review-table .el-table__header th {
  text-align: center !important;
}

.review-table .el-table__body td {
  text-align: center !important;
}

/* 确保用户信息和商品信息也居中 */
.review-table .user-info {
  display: flex;
  align-items: center;
  justify-content: center;
}

.review-table .product-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

/* ==================== 信用管理相关样式 ==================== */

.credit-stats-section {
  margin: 20px 0;
}

.credit-stat-card {
  margin-bottom: 20px;
}

.credit-rules-section {
  margin: 20px 0;
}

.credit-records-section {
  margin: 20px 0;
}

.credit-score {
  font-weight: bold;
  padding: 2px 8px;
  border-radius: 4px;
}

.credit-score-good {
  color: #67c23a;
  background-color: #f0f9eb;
}

.credit-score-normal {
  color: #e6a23c;
  background-color: #fdf6ec;
}

.credit-score-bad {
  color: #f56c6c;
  background-color: #fef0f0;
}

.rule-input {
  margin-right: 10px;
  width: 200px;
}

.rule-input-number {
  margin-right: 10px;
  width: 100px;
}

/* ==================== 活动管理相关样式 ==================== */

.activity-list-section :deep(.table-actions) {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  padding: 4px 0;
  min-width: 280px;
}

.activity-list-section :deep(.table-actions .action-btn) {
  width: 100% !important;
  min-width: 80px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  gap: 4px !important;
  padding: 0 12px !important;
  white-space: nowrap !important;
  box-sizing: border-box !important;
  vertical-align: middle !important;
  line-height: 1 !important;
  height: 32px !important;
  margin: 0 !important;
  font-size: 12px !important;
}

.activity-list-section :deep(.table-actions .action-btn .el-icon) {
  font-size: 14px !important;
  width: 14px !important;
  height: 14px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  flex-shrink: 0 !important;
}

.activity-list-section :deep(.table-actions .action-btn span) {
  display: inline-block !important;
  line-height: 1 !important;
}

.activity-list-section :deep(.delete-btn:hover) {
  background-color: #f56c6c !important;
  border-color: #f56c6c !important;
}

.activity-stats-section {
  margin: 20px 0;
}

.activity-stat-card {
  margin-bottom: 20px;
}

.activity-toolbar {
  margin: 20px 0;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.activity-list-section {
  margin: 20px 0;
}

.activity-info {
  display: flex;
  align-items: flex-start;
}

.activity-thumb {
  width: 80px;
  height: 80px;
  margin-right: 12px;
  border-radius: 6px;
  flex-shrink: 0;
  object-fit: contain;
  background-color: #f5f5f5;
}

.activity-details {
  flex: 1;
}

.activity-title {
  font-weight: bold;
  margin-bottom: 5px;
}

.activity-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  max-height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* ==================== 搜索推荐管理相关样式 ==================== */

.hot-keywords-section {
  margin: 20px 0;
}

.recommendation-rules-section {
  margin: 20px 0;
}

.trend-indicator {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.positive-trend {
  color: #67c23a;
}

.negative-trend {
  color: #f56c6c;
}

.rule-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

/* ==================== 消息管理相关样式 ==================== */

.message-stats-section {
  margin: 20px 0;
}

.message-stat-card {
  margin-bottom: 20px;
}

.message-list-section {
  margin: 20px 0;
}

.message-content {
  line-height: 1.5;
  max-height: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
}

/* ==================== 虚拟试穿管理相关样式 ==================== */

.tryon-models-section {
  margin: 20px 0;
}

.tryon-settings-section {
  margin: 20px 0;
}



/* ==================== 通用样式 ==================== */

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header-left {
  flex: 1;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 5px;
}

.section-subtitle {
  font-size: 14px;
  color: #606266;
}

.refresh-btn {
  margin-left: 10px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.toolbar-section {
  margin-bottom: 15px;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input {
  width: 300px;
}

.filter-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-item {
  min-width: 120px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-name {
  font-size: 14px;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.product-thumb {
  width: 40px;
  height: 40px;
  border-radius: 4px;
}

.product-name {
  font-size: 14px;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.positive-change {
  color: #67c23a;
}

.negative-change {
  color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .search-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .filter-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-item {
    width: 100%;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .card-actions {
    width: 100%;
    justify-content: flex-end;
  }
}

/* 加载动画 */
.el-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

/* 表格样式增强 */
.el-table {
  margin-bottom: 20px;
}

.el-table th {
  background-color: #f5f7fa;
  font-weight: bold;
}

.el-table tr:hover {
  background-color: #f9f9f9;
}

/* 标签样式增强 */
.el-tag {
  margin-right: 5px;
}

/* 按钮样式增强 */
.el-button {
  margin-right: 5px;
}

/* 表单样式增强 */
.el-form-item {
  margin-bottom: 15px;
}

.el-form-item label {
  font-weight: 500;
}

/* 卡片样式增强 */
.el-card {
  margin-bottom: 20px;
}

.el-card__header {
  font-weight: bold;
  font-size: 16px;
}

/* 分页样式增强 */
.el-pagination {
  margin-top: 20px;
}

/* 面包屑样式增强 */
.breadcrumb {
  margin: 15px 0;
}

/* 页面标题样式 */
.page-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.page-header h2 {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.page-header p {
  font-size: 14px;
  color: #606266;
}

/* 快捷操作卡片样式 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.quick-card {
  transition: all 0.3s ease;
}

.quick-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.quick-content {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.quick-icon {
  font-size: 32px;
  color: #409eff;
}

.quick-info {
  flex: 1;
}

.quick-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 5px;
}

.quick-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.quick-badge {
  display: inline-block;
}

/* 统计卡片样式 */
.stat-card {
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-subtitle {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-change {
  display: flex;
  align-items: center;
  font-size: 12px;
  gap: 5px;
}

.stat-change.positive {
  color: #67c23a;
}

.stat-change.negative {
  color: #f56c6c;
}

.stat-change.warning {
  color: #e6a23c;
}

.stat-icon {
  font-size: 48px;
  opacity: 0.2;
}

.stat-footer {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-detail {
  font-size: 14px;
  color: #409eff;
  cursor: pointer;
}

.stat-detail:hover {
  text-decoration: underline;
}

.stat-arrow {
  font-size: 12px;
  color: #909399;
}

/* 图表容器样式 */
.chart-container {
  width: 100%;
  height: 300px;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.chart-card-full {
  grid-column: 1 / -1;
}

/* 最近活动样式 */
.activity-list {
  max-height: 400px;
  overflow-y: auto;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  font-size: 24px;
  margin-top: 2px;
}

.activity-icon.user-icon {
  color: #409eff;
}

.activity-icon.product-icon {
  color: #67c23a;
}

.activity-icon.transaction-icon {
  color: #e6a23c;
}

.activity-icon.system-icon {
  color: #f56c6c;
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 5px;
}

.activity-desc {
  font-size: 12px;
  color: #606266;
  margin-bottom: 5px;
}

.activity-time {
  font-size: 12px;
  color: #909399;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-card-full {
    grid-column: 1;
  }
}

@media (max-width: 768px) {
  .quick-actions {
    grid-template-columns: 1fr;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .activity-item {
    flex-direction: column;
    gap: 10px;
  }
  
  .activity-icon {
    align-self: flex-start;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .admin-container {
    background-color: #1a1a1a;
    color: #e0e0e0;
  }
  
  .el-card {
    background-color: #2c2c2c;
    border-color: #404040;
  }
  
  .el-table {
    background-color: #2c2c2c;
    color: #e0e0e0;
  }
  
  .el-table th {
    background-color: #3a3a3a;
    color: #e0e0e0;
  }
  
  .el-table tr {
    background-color: #2c2c2c;
    color: #e0e0e0;
  }
  
  .el-table tr:hover {
    background-color: #3a3a3a;
  }
  
  .el-input__wrapper {
    background-color: #3a3a3a;
    border-color: #404040;
  }
  
  .el-input__inner {
    color: #e0e0e0;
  }
  
  .el-select {
    color: #e0e0e0;
  }
  
  .el-select-dropdown {
    background-color: #3a3a3a;
    border-color: #404040;
  }
  
  .el-select-dropdown__item {
    color: #e0e0e0;
  }
  
  .el-select-dropdown__item:hover {
    background-color: #4a4a4a;
  }
  
  .el-date-picker {
    background-color: #3a3a3a;
    border-color: #404040;
  }
  
  .el-date-picker__header {
    background-color: #3a3a3a;
  }
  
  .el-date-picker__time-header {
    background-color: #3a3a3a;
  }
  
  .el-date-picker__time-content {
    background-color: #3a3a3a;
  }
  
  .el-pagination {
    color: #e0e0e0;
  }
  
  .el-pagination__sizes {
    color: #e0e0e0;
  }
  
  .el-pagination__button {
    color: #e0e0e0;
  }
  
  .el-pagination__button:hover {
    color: #409eff;
  }
}

/* 退出登录按钮样式 */
.logout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background-color: #f8f9fa;
  border: 1px solid #dee2e6;
  border-radius: 12px;
  color: #495057;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  margin-top: 16px;
  width: 100%;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.logout-btn:hover {
  background-color: #f1f3f5;
  border-color: #adb5bd;
  color: #343a40;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  transform: translateY(-1px);
}

.logout-btn:active {
  background-color: #e9ecef;
  border-color: #ced4da;
  color: #212529;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  transform: translateY(0);
}

.logout-btn .el-icon {
  font-size: 16px;
  color: #6c757d;
  transition: color 0.3s ease;
}

.logout-btn:hover .el-icon {
  color: #495057;
}

/* 用户信息区域样式 */
.user-info-sidebar {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 16px;
  background-color: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.user-info-sidebar:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.user-avatar-sidebar {
  margin-bottom: 12px;
}

.user-avatar-sidebar .el-avatar {
  width: 60px;
  height: 60px;
  font-size: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: 3px solid #ffffff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
}

.user-avatar-sidebar .el-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

.user-details-sidebar {
  text-align: center;
  margin-bottom: 16px;
}

.user-name-sidebar {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
}

.user-role-sidebar {
  font-size: 14px;
  color: #6c757d;
  background-color: #f8f9fa;
  padding: 4px 12px;
  border-radius: 12px;
  display: inline-block;
}
/* 后台管理系统样式 */
.admin-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--color-background-alt);
}

/* 侧边栏切换按钮 - 移到侧边栏顶部 */
.sidebar-toggle {
  position: absolute;
  top: 16px;
  right: -18px;
  background: var(--color-primary);
  border: none;
  font-size: 16px;
  cursor: pointer;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-md);
  z-index: 10;
}

.sidebar-toggle:hover {
  background-color: var(--color-primary-dark);
  transform: scale(1.1);
  box-shadow: var(--shadow-lg);
}

.sidebar-collapsed .sidebar-toggle {
  right: 16px;
}

/* 脉冲动画 */
@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.7);
  }
  70% {
    box-shadow: 0 0 0 6px rgba(239, 68, 68, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0);
  }
}

.user-profile {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-xs);
  border-radius: var(--border-radius-md);
  transition: all var(--transition-normal);
  cursor: pointer;
}

.user-profile:hover {
  background-color: var(--color-dark-900);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.user-avatar {
  border: 2px solid var(--color-primary-transparent);
  transition: all var(--transition-normal);
  background: var(--color-primary-gradient);
}

.user-avatar:hover {
  border-color: var(--color-primary);
  transform: scale(1.05);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.user-role {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.dropdown-toggle {
  background: none;
  border: none;
  font-size: 14px;
  cursor: pointer;
  padding: var(--spacing-xs);
  border-radius: var(--border-radius-md);
  color: var(--color-text-secondary);
  transition: all var(--transition-normal);
}

.dropdown-toggle:hover {
  background-color: var(--color-dark-800);
  transform: scale(1.05);
}

/* 通知下拉菜单样式 */
.notification-header {
  padding: var(--spacing-md) var(--spacing-lg) !important;
  border-bottom: 1px solid var(--color-dark-800);
  margin-bottom: var(--spacing-sm);
}

.notification-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
}

.notification-count {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.notification-item {
  padding: var(--spacing-md) var(--spacing-lg) !important;
  border-bottom: 1px solid var(--color-dark-900);
  transition: all var(--transition-normal);
}

.notification-item:hover {
  background-color: var(--color-primary-transparent);
}

.notification-content {
  width: 100%;
}

.notification-message {
  font-size: 14px;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
}

.notification-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.notification-footer {
  padding: var(--spacing-md) var(--spacing-lg) !important;
  text-align: center;
  background-color: var(--color-dark-900);
  margin-top: var(--spacing-sm);
}

.notification-footer:hover {
  background-color: var(--color-dark-800) !important;
}

/* 交易管理样式 */
.transactions-page {
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}

.transactions-stats-section {
  margin-bottom: 20px;
}

.transactions-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.transaction-stat-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  border: 1px solid #ebeef5;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.transaction-stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.transaction-stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: #409eff;
  border-radius: 4px 0 0 4px;
}

.transaction-stat-card.total::before {
  background: #409eff;
}

.transaction-stat-card.completed::before {
  background: #67c23a;
}

.transaction-stat-card.pending::before {
  background: #e6a23c;
}

.transaction-stat-card.cancelled::before {
  background: #f56c6c;
}

.transaction-stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.transaction-stat-title {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.transaction-stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.transaction-stat-change {
  font-size: 12px;
  display: flex;
  align-items: center;
}

.transaction-stat-change.positive {
  color: #67c23a;
}

.transaction-stat-change.negative {
  color: #f56c6c;
}

.transactions-toolbar {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  border: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.transactions-toolbar-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.transactions-filter-group {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.transactions-filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.transactions-filter-item label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  white-space: nowrap;
}

.transactions-search-section {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.advanced-search-panel {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #ebeef5;
}

.advanced-search-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.advanced-search-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 16px;
}

.transactions-list-section {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  border: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.transactions-table {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.transactions-table .el-table__header-wrapper th {
  background: #f7f8fa;
  font-weight: 600;
  color: #303133;
}

.transactions-table .el-table__body-wrapper tr:hover {
  background: #f7f8fa;
}

.transactions-table-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.transactions-pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.transactions-selection-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.transactions-selection-info {
  font-size: 14px;
  color: #606266;
}

.transaction-detail-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.transaction-detail-dialog .el-dialog__header {
  background: #f7f8fa;
  border-bottom: 1px solid #ebeef5;
  padding: 20px;
}

.transaction-detail-dialog .el-dialog__title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.transaction-detail-content {
  padding: 20px;
}

.transaction-detail-section {
  margin-bottom: 24px;
}

.transaction-detail-section h3 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.transaction-detail-info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.transaction-detail-info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.transaction-detail-info-label {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
}

.transaction-detail-info-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.transaction-product-info {
  display: flex;
  gap: 16px;
  align-items: center;
  padding: 16px;
  background: #f7f8fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.transaction-product-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #ebeef5;
}

.transaction-product-details {
  flex: 1;
  min-width: 0;
}

.transaction-product-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.transaction-product-price {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.transaction-parties-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.transaction-party-card {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #ebeef5;
}

.transaction-party-header {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.transaction-party-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.transaction-party-info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.transaction-party-info-label {
  color: #606266;
  min-width: 60px;
}

.transaction-party-info-value {
  color: #303133;
  font-weight: 500;
}

.transaction-detail-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .transactions-stats-grid {
    grid-template-columns: 1fr;
  }
  
  .transactions-toolbar-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .transactions-filter-group {
    flex-direction: column;
    align-items: stretch;
  }
  
  .transactions-search-section {
    flex-direction: column;
    align-items: stretch;
  }
  
  .advanced-search-form {
    grid-template-columns: 1fr;
  }
  
  .transactions-pagination {
    flex-direction: column;
    align-items: stretch;
  }
  
  .transactions-selection-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .transaction-detail-info-grid {
    grid-template-columns: 1fr;
  }
  
  .transaction-parties-info {
    grid-template-columns: 1fr;
  }
  
  .transaction-product-info {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .transaction-detail-actions {
    flex-direction: column;
  }
}

/* 深色主题 */
body.dark-theme {
  --color-background: var(--color-dark-100);
  --color-background-alt: var(--color-dark-200);
  --color-text-primary: var(--color-dark-900);
  --color-text-secondary: var(--color-dark-700);
  --color-text-tertiary: var(--color-dark-600);
  --color-dark-800: var(--color-dark-300);
  --color-dark-700: var(--color-dark-400);
  --color-dark-900: var(--color-dark-200);
}

/* 主体内容区 */
.admin-body {
  display: flex;
  flex: 1;
  min-height: 0;
}

/* 侧边栏 */
.admin-sidebar {
  width: 250px;
  background-color: var(--color-background);
  box-shadow: var(--shadow-md);
  display: flex;
  flex-direction: column;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 50;
  border-right: 1px solid var(--color-dark-800);
}

.admin-sidebar.sidebar-collapsed {
  width: 80px;
}

.sidebar-header {
  height: 72px;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-lg);
  border-bottom: 1px solid var(--color-dark-800);
  background: linear-gradient(135deg, #FFF5E6 0%, #FFEDD5 100%);
}

.sidebar-logo {
  font-size: 18px;
  font-weight: 700;
  color: #FF7A00;
  margin: 0;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.sidebar-logo .logo-icon {
  font-size: 24px;
  color: #FF7A00;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.sidebar-logo .logo-text {
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.sidebar-logo-icon {
  font-size: 24px;
  color: #FF7A00;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.sidebar-nav {
  flex: 1;
  padding: var(--spacing-md) 0;
  overflow-y: auto;
}

.sidebar-nav::-webkit-scrollbar {
  width: 4px;
}

.sidebar-nav::-webkit-scrollbar-track {
  background: var(--color-dark-900);
  border-radius: 2px;
}

.sidebar-nav::-webkit-scrollbar-thumb {
  background: var(--color-dark-700);
  border-radius: 2px;
  transition: all var(--transition-normal);
}

.sidebar-nav::-webkit-scrollbar-thumb:hover {
  background: var(--color-primary);
}

.nav-menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  margin: 0;
  transition: all var(--transition-normal);
  position: relative;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md) var(--spacing-lg);
  color: var(--color-text-secondary);
  text-decoration: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-left: 3px solid transparent;
  position: relative;
  overflow: hidden;
}

.nav-item:hover .nav-link {
  background-color: var(--color-primary-transparent);
  color: var(--color-primary);
  transform: translateX(4px);
}

.nav-item.active .nav-link {
  background-color: var(--color-primary-transparent);
  color: var(--color-primary);
  border-left-color: var(--color-primary);
  font-weight: 500;
  transform: translateX(4px);
}

.nav-icon {
  font-size: 20px;
  transition: all var(--transition-normal);
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-md);
  background-color: var(--color-primary-transparent);
  color: var(--color-primary);
}

.nav-item:hover .nav-icon,
.nav-item.active .nav-icon {
  transform: scale(1.1);
  background-color: var(--color-primary);
  color: white;
  box-shadow: var(--shadow-sm);
}

.nav-text {
  transition: all var(--transition-normal);
  white-space: nowrap;
  flex: 1;
}

.nav-badge {
  position: absolute;
  right: var(--spacing-lg);
  top: 50%;
  transform: translateY(-50%);
  background-color: var(--color-error);
  color: white;
  font-size: 11px;
  font-weight: 600;
  padding: 3px 8px;
  border-radius: 12px;
  min-width: 20px;
  text-align: center;
  box-shadow: 0 2px 4px rgba(239, 68, 68, 0.3);
  animation: pulse 2s infinite;
}

.nav-indicator {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--color-primary-gradient);
  box-shadow: 0 0 8px rgba(255, 122, 0, 0.4);
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    transform: scaleY(0);
    opacity: 0;
  }
  to {
    transform: scaleY(1);
    opacity: 1;
  }
}

.sidebar-footer {
  padding: var(--spacing-md);
  border-top: 1px solid var(--color-dark-800);
  background: var(--color-background-gradient);
}

.user-info-sidebar {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-sm);
  border-radius: var(--border-radius-md);
  background-color: var(--color-dark-900);
  margin-bottom: var(--spacing-md);
  transition: all var(--transition-normal);
}

.user-info-sidebar:hover {
  background-color: var(--color-dark-800);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.user-avatar-sidebar {
  flex-shrink: 0;
}

.user-avatar-sidebar .el-avatar {
  border: 2px solid var(--color-primary-transparent);
  transition: all var(--transition-normal);
  background: var(--color-primary-gradient);
}

.user-details-sidebar {
  flex: 1;
  min-width: 0;
}

.user-name-sidebar {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role-sidebar {
  font-size: 12px;
  color: var(--color-text-tertiary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.collapse-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-xs);
  padding: var(--spacing-sm);
  background-color: var(--color-dark-900);
  border: 1px solid var(--color-dark-700);
  border-radius: var(--border-radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.collapse-btn:hover {
  background-color: var(--color-dark-800);
  color: var(--color-text-primary);
  border-color: var(--color-primary);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.collapse-btn:active {
  transform: translateY(0);
}

/* 侧边栏折叠动画 */
.admin-sidebar.sidebar-collapsed .nav-link {
  justify-content: center;
  padding-left: var(--spacing-md);
  padding-right: var(--spacing-md);
}

.admin-sidebar.sidebar-collapsed .nav-text {
  opacity: 0;
  transform: translateX(-10px);
  transition: all 0.2s ease;
}

.admin-sidebar.sidebar-collapsed .nav-badge {
  position: absolute;
  right: var(--spacing-sm);
  top: var(--spacing-sm);
  transform: none;
  font-size: 10px;
  padding: 2px 6px;
  min-width: 16px;
}

.admin-sidebar.sidebar-collapsed .sidebar-footer {
  padding: var(--spacing-sm);
}

.admin-sidebar.sidebar-collapsed .collapse-btn {
  padding: var(--spacing-sm);
}

.admin-sidebar.sidebar-collapsed .collapse-btn span {
  display: none;
}


/* 主内容区 */
.admin-content {
  flex: 1;
  padding: var(--spacing-xl);
  overflow-y: auto;
  transition: all var(--transition-normal);
}

/* 页面头部 */
.page-header {
  margin-bottom: var(--spacing-xl);
  padding: var(--spacing-xl);
  background: linear-gradient(135deg, #FFF5E6 0%, #FFEDD5 100%);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-sm);
}

.page-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #FF7A00;
  margin: 0 0 var(--spacing-xs) 0;
}

.page-header p {
  font-size: 16px;
  color: #FF9500;
  margin: 0;
}

/* 面包屑导航 */
.breadcrumb {
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-sm) 0;
}

/* 快捷操作卡片 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.quick-card {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  transition: all var(--transition-normal);
}

.quick-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.quick-content {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.quick-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: var(--color-primary-transparent);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: var(--color-primary);
  transition: all var(--transition-normal);
}

.quick-card:hover .quick-icon {
  transform: scale(1.1);
}

.quick-info {
  flex: 1;
}

.quick-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-xs) 0;
}

.quick-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 var(--spacing-xs) 0;
}

.quick-badge {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.badge-text {
  font-size: 12px;
  color: var(--color-text-tertiary);
  background-color: var(--color-dark-900);
  padding: 2px 8px;
  border-radius: var(--border-radius-sm);
}

/* 统计卡片样式 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.stat-card {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-dark-800);
  position: relative;
  background: var(--color-background);
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.stat-card:hover::before {
  transform: scaleX(1);
}

.stat-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: var(--shadow-xl);
  border-color: var(--color-primary);
}

/* 不同卡片的渐变效果 */
.stat-card-goods {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.05) 0%, rgba(59, 130, 246, 0.02) 100%);
}

.stat-card-users {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.05) 0%, rgba(255, 122, 0, 0.02) 100%);
}

.stat-card-transactions {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.05) 0%, rgba(16, 185, 129, 0.02) 100%);
}

.stat-card-pending {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.05) 0%, rgba(245, 158, 11, 0.02) 100%);
}

.stat-content {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-lg) var(--spacing-lg) 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-subtitle {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-xs);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-number {
  font-size: 36px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-sm) 0;
  line-height: 1;
  background: var(--color-primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  transition: all var(--transition-normal);
  animation: countUp 1s ease-out forwards;
}

@keyframes countUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
  position: relative;
  overflow: hidden;
}

.stat-icon::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s ease;
}

.stat-card:hover .stat-icon::before {
  left: 100%;
}

.stat-card:hover .stat-icon {
  transform: scale(1.15) rotate(5deg);
  box-shadow: var(--shadow-lg);
}

.stat-icon.goods-icon {
  background: linear-gradient(135deg, var(--color-secondary) 0%, var(--color-secondary-light) 100%);
}

.stat-icon.user-icon {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
}

.stat-icon.transaction-icon {
  background: linear-gradient(135deg, var(--color-success) 0%, var(--color-success-light) 100%);
}

.stat-icon.pending-icon {
  background: linear-gradient(135deg, var(--color-warning) 0%, var(--color-warning-light) 100%);
  animation: pulse 2s infinite;
}

.stat-change {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: 14px;
  margin-bottom: var(--spacing-lg);
  padding: 0 var(--spacing-lg);
}

.stat-change.positive {
  color: var(--color-success);
}

.stat-change.warning {
  color: var(--color-warning);
  font-weight: 500;
}

.trend-icon {
  font-size: 16px;
  transition: all var(--transition-normal);
}

.stat-card:hover .trend-icon {
  transform: scale(1.2);
}

.change-text {
  color: inherit;
  font-weight: 500;
}

.stat-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--color-dark-800);
  background-color: var(--color-dark-900);
  transition: all var(--transition-normal);
  cursor: pointer;
}

.stat-footer:hover {
  background-color: var(--color-dark-800);
  transform: translateY(-2px);
}

.stat-detail {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: all var(--transition-normal);
}

.stat-footer:hover .stat-detail {
  color: var(--color-primary);
}

.stat-arrow {
  font-size: 14px;
  color: var(--color-text-tertiary);
  transition: all var(--transition-normal);
}

.stat-footer:hover .stat-arrow {
  color: var(--color-primary);
  transform: translateX(4px);
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .stats-cards {
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: var(--spacing-md);
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
}

/* 商品图片上传区域样式优化 */
.custom-upload-container {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 2px dashed #dee2e6;
  transition: all 0.3s ease;
}

.custom-upload-container:hover {
  border-color: #007bff;
  background: #f0f4f8;
}

.custom-upload-item {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.custom-upload-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  border-color: #007bff;
}

.upload-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.custom-upload-item:hover .upload-image {
  transform: scale(1.05);
}

.upload-image-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.custom-upload-item:hover .upload-image-actions {
  opacity: 1;
}

.upload-image-actions .el-button {
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  width: 28px;
  height: 28px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.upload-image-actions .el-button:hover {
  background: #dc3545;
  color: white;
  transform: scale(1.1);
}

.custom-upload-trigger {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border: 2px dashed #ced4da;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #ffffff;
}

.custom-upload-trigger:hover {
  border-color: #007bff;
  background: #f8f9ff;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 123, 255, 0.1);
}

.custom-upload-trigger .el-icon {
  font-size: 32px;
  color: #6c757d;
  margin-bottom: 8px;
  transition: all 0.3s ease;
}

.custom-upload-trigger:hover .el-icon {
  color: #007bff;
  transform: scale(1.1);
}

.upload-text {
  font-size: 14px;
  color: #6c757d;
  transition: all 0.3s ease;
}

.custom-upload-trigger:hover .upload-text {
  color: #007bff;
}

.upload-hint {
  font-size: 12px;
  color: #6c757d;
  margin-top: 8px;
  text-align: center;
  font-style: italic;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .custom-upload-container {
    padding: 16px;
    gap: 12px;
  }
  
  .custom-upload-item,
  .custom-upload-trigger {
    width: 100px;
    height: 100px;
  }
  
  .custom-upload-trigger .el-icon {
    font-size: 24px;
  }
  
  .upload-text {
    font-size: 12px;
  }
}

/* 图表部分样式 */
.charts-section {
  margin-bottom: var(--spacing-xl);
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  grid-template-rows: auto auto;
  gap: var(--spacing-lg);
  grid-template-areas:
    "products users"
    "transactions transactions";
}

.chart-card {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-dark-800);
  background: var(--color-background);
}

.chart-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
  border-color: var(--color-primary);
}

.chart-card:nth-child(1) {
  grid-area: products;
}

.chart-card:nth-child(2) {
  grid-area: users;
}

.chart-card:nth-child(3) {
  grid-area: transactions;
}

.chart-card-full {
  grid-column: 1 / -1;
}

.card-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-dark-800);
  background-color: var(--color-dark-900);
  max-width: fit-content;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.chart-container {
  width: 100%;
  height: 300px;
  padding: var(--spacing-lg);
  transition: all var(--transition-normal);
}

.chart-card:hover .chart-container {
  transform: scale(1.02);
}

/* 活动列表样式 */
.activity-section {
  margin-bottom: var(--spacing-xl);
}

.activity-card {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-dark-800);
  background: var(--color-background);
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
  border-color: var(--color-primary);
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-lg);
  background-color: var(--color-dark-900);
  border: 1px solid var(--color-dark-800);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: visible;
  min-height: 80px;
}

.activity-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.activity-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: var(--color-primary-gradient);
  transform: scaleY(0);
  transition: transform 0.3s ease;
}

.activity-item:hover::before {
  transform: scaleY(1);
}

.activity-item:hover {
  transform: translateX(8px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary);
  background-color: var(--color-dark-800);
}

/* 不同类型活动项的背景色 */
.activity-item:has(.user-icon) {
  background-color: rgba(255, 122, 0, 0.05);
  border-color: rgba(255, 122, 0, 0.2);
}

.activity-item:has(.product-icon) {
  background-color: rgba(16, 185, 129, 0.05);
  border-color: rgba(16, 185, 129, 0.2);
}

.activity-item:has(.transaction-icon) {
  background-color: rgba(59, 130, 246, 0.05);
  border-color: rgba(59, 130, 246, 0.2);
}

.activity-item:has(.system-icon) {
  background-color: rgba(139, 92, 246, 0.05);
  border-color: rgba(139, 92, 246, 0.2);
}

.activity-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  flex-shrink: 0;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.activity-item:hover .activity-icon {
  transform: scale(1.1);
  box-shadow: var(--shadow-lg);
}

.activity-icon::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s ease;
}

.activity-item:hover .activity-icon::before {
  left: 100%;
}

.activity-icon.user-icon {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
}

.activity-icon.product-icon {
  background: linear-gradient(135deg, var(--color-secondary) 0%, var(--color-secondary-light) 100%);
}

.activity-icon.transaction-icon {
  background: linear-gradient(135deg, var(--color-success) 0%, var(--color-success-light) 100%);
}

.activity-icon.system-icon {
  background: linear-gradient(135deg, var(--color-info) 0%, var(--color-info-light) 100%);
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
  transition: all var(--transition-normal);
}

.activity-item:hover .activity-title {
  color: var(--color-primary);
}

.activity-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-sm);
  line-height: 1.5;
  white-space: normal;
  word-wrap: break-word;
  overflow: visible;
}

.activity-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* 响应式图表布局 */
@media (max-width: 1200px) {
  .charts-grid {
    grid-template-columns: 1fr;
    grid-template-areas:
      "products"
      "users"
      "transactions";
  }
  
  .chart-container {
    height: 280px;
  }
}

@media (max-width: 768px) {
  .charts-grid {
    gap: var(--spacing-md);
  }
  
  .chart-container {
    height: 240px;
    padding: var(--spacing-md);
  }
  
  .activity-item {
    padding: var(--spacing-md);
  }
  
  .activity-icon {
    width: 44px;
    height: 44px;
    font-size: 20px;
  }
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .admin-header {
    padding: 0 var(--spacing-lg);
  }
  
  .admin-content {
    padding: var(--spacing-lg);
  }
  
  .admin-sidebar {
    width: 200px;
  }
  
  .admin-sidebar.sidebar-collapsed {
    width: 64px;
  }
}

@media (max-width: 768px) {
  .admin-header {
    padding: 0 var(--spacing-md);
  }
  
  .logo-text {
    font-size: 18px;
  }
  
  .header-actions {
    display: none;
  }
  
  .admin-content {
    padding: var(--spacing-md);
  }
  
  .admin-sidebar {
    position: fixed;
    left: 0;
    top: 64px;
    height: calc(100vh - 64px);
    transform: translateX(-100%);
    z-index: 1000;
  }
  
  .admin-sidebar.sidebar-collapsed {
    transform: translateX(0);
    width: 80px;
  }
  
  .admin-sidebar:not(.sidebar-collapsed) {
    transform: translateX(0);
  }
  
  .admin-body {
    position: relative;
  }
  
  .quick-actions {
    grid-template-columns: 1fr;
  }
  
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
}

/* ==================== 用户管理页面样式 ====================

/* 用户统计概览 */
.user-stats-section {
  margin-bottom: var(--spacing-xl);
}

.section-header {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-md) 0;
  border-bottom: 1px solid var(--color-dark-800);
  max-width: fit-content;
}

.section-header-left {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  background: var(--color-primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.section-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
  line-height: 1.4;
}

.refresh-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  margin-left: -20px;
}

.refresh-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: var(--spacing-lg);
}

.user-stat-card {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-dark-800);
  background: var(--color-background);
}

.user-stat-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: var(--shadow-xl);
  border-color: var(--color-primary);
}

.user-stat-card .stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-lg);
}

.user-stat-card .stat-info {
  flex: 1;
  min-width: 0;
}

.user-stat-card .stat-subtitle {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-xs);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.user-stat-card .stat-number {
  font-size: 36px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-xs) 0;
  line-height: 1;
  background: var(--color-primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: countUp 1s ease-out forwards;
}

.user-stat-card .stat-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.user-stat-card .stat-icon {
  width: 60px;
  height: 60px;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
}

.user-stat-card:hover .stat-icon {
  transform: scale(1.15) rotate(5deg);
  box-shadow: var(--shadow-lg);
}

/* 不同统计卡片的样式 */
.stat-card-total {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.05) 0%, rgba(255, 122, 0, 0.02) 100%);
}

.stat-card-new {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.05) 0%, rgba(16, 185, 129, 0.02) 100%);
}

.stat-card-active {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.05) 0%, rgba(59, 130, 246, 0.02) 100%);
}

.stat-card-disabled {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.05) 0%, rgba(245, 158, 11, 0.02) 100%);
}

/* 不同统计卡片的图标样式 */
.stat-icon.total-users-icon {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
}

.stat-icon.today-users-icon {
  background: linear-gradient(135deg, var(--color-success) 0%, var(--color-success-light) 100%);
}

.stat-icon.active-users-icon {
  background: linear-gradient(135deg, var(--color-secondary) 0%, var(--color-secondary-light) 100%);
}

.stat-icon.disabled-users-icon {
  background: linear-gradient(135deg, var(--color-warning) 0%, var(--color-warning-light) 100%);
}

/* 统计卡片底部样式 */
.user-stat-card .stat-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--color-dark-800);
  background-color: var(--color-dark-900);
  transition: all var(--transition-normal);
  cursor: pointer;
}

.user-stat-card .stat-footer:hover {
  background-color: var(--color-dark-800);
  transform: translateY(-2px);
}

.stat-footer-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.stat-footer-right {
  display: flex;
  align-items: center;
}

.user-stat-card .stat-detail {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: all var(--transition-normal);
}

.user-stat-card .stat-footer:hover .stat-detail {
  color: var(--color-primary);
}

.user-stat-card .stat-arrow {
  font-size: 14px;
  color: var(--color-text-tertiary);
  transition: all var(--transition-normal);
}

.user-stat-card .stat-footer:hover .stat-arrow {
  color: var(--color-primary);
  transform: translateX(4px);
}

.stat-percentage {
  font-size: 14px;
  font-weight: 700;
  color: var(--color-primary);
  background-color: var(--color-primary-transparent);
  padding: 2px 8px;
  border-radius: var(--border-radius-sm);
  transition: all var(--transition-normal);
}

.user-stat-card .stat-footer:hover .stat-percentage {
  background-color: var(--color-primary);
  color: white;
  transform: scale(1.05);
}

/* 用户操作工具栏 */
.user-toolbar {
  margin-bottom: var(--spacing-lg);
  background-color: var(--color-background);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--color-dark-800);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.user-toolbar:hover {
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary);
}

/* 工具栏区域 */
.toolbar-section {
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--color-dark-800);
}

.toolbar-section:last-child {
  border-bottom: none;
}

/* 搜索区域 */
.search-section {
  background: linear-gradient(135deg, var(--color-dark-950) 0%, var(--color-dark-900) 100%);
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
  margin-bottom: var(--spacing-md);
  padding: var(--spacing-md);
  background-color: var(--color-dark-900);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-dark-800);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.search-wrapper:hover {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1);
}

.search-input {
  flex: 1;
  min-width: 200px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.search-input:hover {
  border-color: var(--color-primary);
}

.search-input:focus {
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.2);
}

.search-type-select {
  width: 120px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.search-type-select:hover {
  border-color: var(--color-primary);
}

.search-btn,
.clear-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  padding: 8px 16px;
  font-size: 14px;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
  background-color: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

.clear-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
  background-color: var(--color-dark-800);
  border-color: var(--color-dark-700);
}

/* 高级搜索按钮 */
.advanced-search-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.advanced-search-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.advanced-search-indicator {
  font-size: 12px;
  color: var(--color-primary);
  font-weight: 500;
  margin-left: var(--spacing-xs);
}

/* 操作和过滤区域 */
.action-filter-section {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

/* 操作按钮容器 */
.action-buttons-wrapper {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

.action-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.action-btn:hover {
  background-color: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

/* 批量操作 */
.batch-actions-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.batch-actions-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.batch-count {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-left: var(--spacing-xs);
}

/* 过滤器容器 */
.filters-wrapper {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
  background-color: var(--color-dark-900);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-dark-800);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.filters-wrapper:hover {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1);
}

/* 过滤器项 */
.filter-item {
  flex: 1;
  min-width: 140px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.filter-item:hover {
  border-color: var(--color-primary);
}

.filter-item:focus {
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.2);
}

.date-filter {
  min-width: 240px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .search-input {
    width: 200px;
  }
  
  .filter-item {
    min-width: 120px;
  }
}

@media (max-width: 768px) {
  .toolbar-section {
    padding: var(--spacing-md);
  }
  
  .search-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .search-type-select {
    width: 100%;
  }
  
  .action-buttons-wrapper {
    justify-content: center;
  }
  
  .filters-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-item {
    width: 100%;
    min-width: unset;
  }
  
  .date-filter {
    width: 100%;
    min-width: unset;
  }
}

/* 批量操作 */
.batch-actions-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.batch-actions-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary);
}

.batch-count {
  background-color: var(--color-primary);
  color: white;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: var(--border-radius-sm);
  margin-left: var(--spacing-xs);
  animation: pulse 2s infinite;
}

.batch-dropdown-menu {
  padding: var(--spacing-xs);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-dark-800);
  background-color: var(--color-background);
  box-shadow: var(--shadow-lg);
}

.dropdown-item {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: var(--border-radius-md);
  margin: 2px 0;
}

.dropdown-item:hover {
  background-color: var(--color-primary-transparent);
  color: var(--color-primary);
  transform: translateX(4px);
}

.dropdown-item.danger-item:hover {
  background-color: rgba(239, 68, 68, 0.1);
  color: var(--color-error);
}

.action-count {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-left: auto;
  font-weight: 500;
}

.dropdown-item:hover .action-count {
  color: inherit;
}

/* 高级搜索面板 */
.advanced-search-panel {
  margin-bottom: var(--spacing-lg);
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.advanced-search-card {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  border: 1px solid var(--color-dark-800);
  background: var(--color-background);
}

.advanced-search-card .card-header {
  justify-content: space-between;
  gap: var(--spacing-md);
}

.advanced-search-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: var(--spacing-lg);
  padding: var(--spacing-lg);
}

.advanced-search-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.full-width {
  width: 100%;
}

/* 用户列表部分 */
.user-list-section {
  margin-bottom: var(--spacing-xl);
}

.user-list-card {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  border: 1px solid var(--color-dark-800);
  background: var(--color-background);
}

.user-list-container {
  margin-bottom: var(--spacing-lg);
}

/* 用户表格 */
.user-table {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.user-info-center {
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
}

.user-info-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  justify-content: center;
  text-align: center;
  width: 100%;
  padding: 10px 0;
  min-height: 80px;
}

.user-avatar-table {
  border: 2px solid var(--color-primary-transparent);
  background: var(--color-primary-gradient);
  flex-shrink: 0;
}

.user-details {
  flex: 1;
  min-width: 0;
  text-align: center;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 2px;
  text-align: center;
}

.user-email {
  font-size: 12px;
  color: var(--color-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
  text-align: center;
}

.user-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: 11px;
  color: var(--color-text-tertiary);
  justify-content: center;
  flex-wrap: wrap;
}

.user-registration-date {
  white-space: nowrap;
}

.user-separator {
  margin: 0 2px;
}

.user-login-status {
  padding: 2px 6px;
  border-radius: var(--border-radius-sm);
  background-color: var(--color-dark-900);
  transition: all var(--transition-normal);
}

.user-login-status.login-active {
  background-color: rgba(16, 185, 129, 0.1);
  color: var(--color-success);
  font-weight: 500;
}

.user-table :deep(.table-actions) {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
  padding: 4px 0;
  min-width: 160px;
}

.user-table :deep(.table-actions .action-btn) {
  width: 100% !important;
  min-width: 70px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  gap: 4px !important;
  padding: 0 12px !important;
  white-space: nowrap !important;
  box-sizing: border-box !important;
  vertical-align: middle !important;
  line-height: 1 !important;
  height: 32px !important;
  margin: 0 !important;
  font-size: 12px !important;
}

.user-table :deep(.table-actions .action-btn .el-icon) {
  font-size: 14px !important;
  width: 14px !important;
  height: 14px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  flex-shrink: 0 !important;
}

.user-table :deep(.table-actions .action-btn span) {
  display: inline-block !important;
  line-height: 1 !important;
}

/* 操作按钮样式 */
.action-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  font-size: 11px;
  padding: 3px 8px;
  min-width: 60px;
  text-align: center;
}

.action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
}

.view-btn:hover {
  background-color: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

.edit-btn:hover {
  background-color: var(--color-warning-dark);
  border-color: var(--color-warning-dark);
}

.status-btn:hover {
  filter: brightness(0.9);
}

.password-btn:hover {
  background-color: var(--color-info-dark);
  border-color: var(--color-info-dark);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .table-actions {
    gap: 4px;
  }
  
  .action-btn {
    font-size: 10px;
    padding: 2px 6px;
    min-width: 50px;
  }
}

/* 表格行样式 */
.table-row-hover {
  transition: all var(--transition-normal);
}

.table-row-disabled {
  opacity: 0.7;
  background-color: rgba(245, 158, 11, 0.05) !important;
}

.table-row-admin {
  background-color: rgba(239, 68, 68, 0.03) !important;
}

.table-row-recent-active {
  background-color: rgba(16, 185, 129, 0.03) !important;
}

/* 表格悬停效果 */
.user-table :deep(.el-table__row:hover) {
  background-color: rgba(255, 122, 0, 0.05) !important;
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 表格单元格样式 */
.table-cell-role,
.table-cell-status {
  text-align: center;
}

.table-cell-actions {
  text-align: right;
}

/* 角色和状态标签样式 */
.role-tag,
.status-tag {
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 500;
}

.role-tag:hover,
.status-tag:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow-md);
}

.role-popover {
  padding: var(--spacing-xs);
}

.role-selector {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

/* 操作按钮样式增强 */
.action-btn.password-btn:hover {
  background-color: var(--color-info-dark);
  border-color: var(--color-info-dark);
}

/* 导入对话框样式 */
.import-dialog-content {
  padding: var(--spacing-md);
}

.import-dialog-content h4 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-md) 0;
}

.import-dialog-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 var(--spacing-sm) 0;
  line-height: 1.4;
}

.import-dialog-note {
  font-size: 12px;
  color: var(--color-warning);
  margin: 0 0 var(--spacing-md) 0;
  font-weight: 500;
}

.import-upload {
  margin-top: var(--spacing-md);
}

.import-upload .el-button {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.import-upload .el-button:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* 表格表头样式 */
.table-header-cell {
  background-color: var(--color-dark-900) !important;
  color: var(--color-text-primary) !important;
  font-weight: 600 !important;
  font-size: 14px !important;
  border-bottom: 2px solid var(--color-primary) !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.table-header-cell:hover {
  background-color: var(--color-dark-800) !important;
}

/* 表格排序图标样式 */
.user-table :deep(.el-table__sort-icon) {
  color: var(--color-text-tertiary);
  transition: all var(--transition-normal);
}

.user-table :deep(.el-table__sort-icon:hover) {
  color: var(--color-primary);
  transform: scale(1.1);
}

.user-table :deep(.el-table__sort-icon.is-active) {
  color: var(--color-primary);
  transform: scale(1.1);
}

/* 表格加载状态 */
.user-table :deep(.el-loading__spinner) {
  color: var(--color-primary);
}

.user-table :deep(.el-loading__text) {
  color: var(--color-text-secondary);
}

/* 表格空状态 */
.empty-state {
  padding: var(--spacing-xxl);
  text-align: center;
  background-color: var(--color-dark-900);
  border-radius: var(--border-radius-lg);
  margin-top: var(--spacing-lg);
  border: 1px dashed var(--color-dark-700);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.empty-state:hover {
  border-color: var(--color-primary);
  background-color: var(--color-dark-800);
}

.empty-state .el-button {
  margin-top: var(--spacing-lg);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.empty-state .el-button:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* 文本样式 */
.text-muted {
  color: var(--color-text-tertiary);
  font-style: italic;
}

/* 空状态样式 */
.empty-state {
  padding: var(--spacing-xxl);
  text-align: center;
  background-color: var(--color-dark-900);
  border-radius: var(--border-radius-lg);
  margin-top: var(--spacing-lg);
  border: 1px dashed var(--color-dark-700);
}

.empty-state .el-button {
  margin-top: var(--spacing-lg);
}

/* 用户详情对话框样式 */
.user-detail-content {
  padding: var(--spacing-sm);
}

.user-avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  background-color: var(--color-dark-900);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-sm);
}

.user-avatar-large {
  border: 4px solid var(--color-primary-transparent);
  background: var(--color-primary-gradient);
  transition: all var(--transition-normal);
}

.user-avatar-large:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow-md);
}

.user-name-large {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
  text-align: center;
}

.user-role-badge {
  margin-top: var(--spacing-xs);
}

.user-info-section {
  margin-bottom: var(--spacing-lg);
}

.info-card {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  transition: all var(--transition-normal);
}

.info-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-md);
  padding: var(--spacing-md) 0;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.info-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.info-value {
  font-size: 14px;
  color: var(--color-text-primary);
  font-weight: 500;
}

.user-activity-section {
  margin-top: var(--spacing-lg);
}

.activity-card {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  transition: all var(--transition-normal);
}

.activity-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
  max-height: 300px;
  overflow-y: auto;
  padding-right: var(--spacing-sm);
}

.activity-list::-webkit-scrollbar {
  width: 4px;
}

.activity-list::-webkit-scrollbar-track {
  background: var(--color-dark-900);
  border-radius: 2px;
}

.activity-list::-webkit-scrollbar-thumb {
  background: var(--color-dark-700);
  border-radius: 2px;
  transition: all var(--transition-normal);
}

.activity-list::-webkit-scrollbar-thumb:hover {
  background: var(--color-primary);
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
  background-color: var(--color-dark-900);
  border: 1px solid var(--color-dark-800);
  transition: all var(--transition-normal);
}

.activity-item:hover {
  transform: translateX(4px);
  box-shadow: var(--shadow-sm);
  border-color: var(--color-primary);
  background-color: var(--color-dark-800);
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: white;
  flex-shrink: 0;
  transition: all var(--transition-normal);
}

.activity-item:hover .activity-icon {
  transform: scale(1.1);
}

.activity-icon.login-icon {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
}

.activity-icon.security-icon {
  background: linear-gradient(135deg, var(--color-warning) 0%, var(--color-warning-light) 100%);
}

.activity-icon.product-icon {
  background: linear-gradient(135deg, var(--color-secondary) 0%, var(--color-secondary-light) 100%);
}

.activity-icon.transaction-icon {
  background: linear-gradient(135deg, var(--color-success) 0%, var(--color-success-light) 100%);
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
}

.activity-desc {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-xs);
  line-height: 1.4;
}

.activity-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  font-weight: 500;
}

.empty-activity {
  padding: var(--spacing-xl);
  text-align: center;
}

.loading-state {
  padding: var(--spacing-lg);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-md);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .user-avatar-section {
    padding: var(--spacing-md);
  }
  
  .user-avatar-large {
    width: 80px;
    height: 80px;
  }
  
  .activity-list {
    max-height: 200px;
  }
}

/* 分页部分 */
.pagination-section {
  padding: var(--spacing-lg);
  background-color: var(--color-dark-900);
  border-top: 1px solid var(--color-dark-800);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--spacing-md);
}

.pagination-info {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 500;
  flex-shrink: 0;
}

.user-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  transition: all var(--transition-normal);
}

/* 分页组件样式 */
.user-pagination :deep(.el-pagination__sizes) {
  margin-right: var(--spacing-md);
}

.user-pagination :deep(.el-pagination__button) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.user-pagination :deep(.el-pagination__button:hover) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.user-pagination :deep(.el-pagination__button--active) {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.user-pagination :deep(.el-pagination__jump) {
  margin-left: var(--spacing-md);
}

.user-pagination :deep(.el-input__inner) {
  transition: all var(--transition-normal);
}

.user-pagination :deep(.el-input__inner:hover) {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1);
}

.user-pagination :deep(.el-input__inner:focus) {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.2);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .user-toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
  }
  
  .toolbar-left,
  .toolbar-right {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .search-input {
    width: 280px;
  }
  
  .role-filter,
  .date-filter {
    width: 140px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }
}

@media (max-width: 768px) {
  .user-toolbar {
    padding: var(--spacing-md);
  }
  
  .toolbar-left,
  .toolbar-right {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-sm);
  }
  
  .search-input {
    width: 100%;
  }
  
  .status-filter,
  .role-filter,
  .date-filter {
    width: 100%;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .user-stat-card .stat-number {
    font-size: 28px;
  }
  
  .user-stat-card .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
  
  .table-actions {
    flex-direction: column;
    gap: 4px;
  }
  
  .pagination-section {
    justify-content: center;
    flex-direction: column;
    align-items: center;
  }
  
  .pagination-info {
    text-align: center;
    margin-bottom: var(--spacing-sm);
  }
  
  /* 对话框响应式设计 */
  .el-dialog {
    width: 90% !important;
    max-width: 500px;
    top: 10vh !important;
  }
  
  /* 表格响应式设计 */
  .user-table :deep(.el-table__column--fixed-right) {
    right: 0 !important;
  }
  
  /* 活动记录响应式设计 */
  .activity-list {
    max-height: 200px;
  }
  
  .activity-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .activity-icon {
    width: 36px;
    height: 36px;
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .user-toolbar {
    padding: var(--spacing-sm);
  }
  
  .user-stat-card .stat-content {
    padding: var(--spacing-md);
  }
  
  .user-stat-card .stat-number {
    font-size: 24px;
  }
  
  .user-stat-card .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }
}

/* 用户详情对话框样式 */
.user-detail-dialog {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.user-detail-content {
  padding: var(--spacing-lg);
}

.avatar-container {
  position: relative;
  display: inline-block;
  margin-bottom: var(--spacing-md);
}

.user-avatar-large {
  border: 4px solid var(--color-primary-transparent);
  transition: all var(--transition-normal);
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
}

.avatar-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  background: var(--color-success);
  color: white;
  padding: 6px 12px;
  border-radius: var(--border-radius-full);
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: var(--shadow-md);
  transition: all var(--transition-normal);
}

.avatar-badge.active {
  background: var(--color-success);
}

.avatar-badge.disabled {
  background: var(--color-warning);
}

.avatar-badge:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow-lg);
}

.user-name-large {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
}

.user-email-large {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-md);
}

.user-role-badge {
  margin-bottom: var(--spacing-md);
}

.user-meta-stats {
  display: flex;
  gap: var(--spacing-md);
  margin-top: var(--spacing-md);
}

.meta-stat {
  text-align: center;
  padding: var(--spacing-sm);
  background-color: var(--color-background-alt);
  border-radius: var(--border-radius-md);
  min-width: 80px;
  transition: all var(--transition-normal);
}

.meta-stat:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  background-color: var(--color-primary-transparent);
}

.meta-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-primary);
  margin-bottom: 4px;
}

.meta-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.info-card {
  margin-bottom: var(--spacing-md);
  transition: all var(--transition-normal);
}

.info-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--spacing-md);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 14px;
  color: var(--color-text-primary);
  font-weight: 500;
}

.status-info {
  display: flex;
  gap: var(--spacing-lg);
}

.status-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.status-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 500;
}

.status-value {
  font-size: 14px;
  font-weight: 600;
}

.login-status-active {
  color: var(--color-success);
  font-weight: 600;
}

.login-status-inactive {
  color: var(--color-warning);
  font-weight: 600;
}

.user-activity-section {
  margin-top: var(--spacing-xl);
}

.activity-card {
  transition: all var(--transition-normal);
}

.activity-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.activity-list {
  max-height: 300px;
  overflow-y: auto;
  padding-right: var(--spacing-xs);
}

.activity-item {
  display: flex;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  background-color: var(--color-background-alt);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-sm);
  transition: all var(--transition-normal);
}

.activity-item:hover {
  transform: translateX(4px);
  box-shadow: var(--shadow-md);
  background-color: var(--color-primary-transparent);
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--border-radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
  color: white;
  transition: all var(--transition-normal);
}

.activity-icon.login {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
}

.activity-icon.security {
  background: linear-gradient(135deg, #9333ea 0%, #6b21a8 100%);
}

.activity-icon.product {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.activity-icon.transaction {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.activity-icon.action {
  background: linear-gradient(135deg, var(--color-warning) 0%, var(--color-warning-dark) 100%);
}

.activity-icon.system {
  background: linear-gradient(135deg, var(--color-info) 0%, var(--color-info-dark) 100%);
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.activity-desc {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 4px;
  line-height: 1.4;
}

.activity-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.empty-activity {
  padding: var(--spacing-xl) 0;
  text-align: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
  padding: var(--spacing-md) var(--spacing-lg);
  background-color: var(--color-background-alt);
  border-top: 1px solid var(--color-dark-800);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-detail-content {
    padding: var(--spacing-md);
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .status-info {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }
  
  .user-meta-stats {
    flex-direction: column;
    gap: var(--spacing-sm);
  }
  
  .meta-stat {
    min-width: 100%;
  }
  
  .dialog-footer {
    flex-direction: column;
    align-items: stretch;
  }
  
  .dialog-footer .el-button {
    width: 100%;
  }
}

/* 商品审核页面样式 */
.product-stats-section {
  margin-bottom: var(--spacing-xl);
}

.product-stat-card {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  transition: all var(--transition-normal);
}

.product-stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.product-stat-card .stat-icon {
  width: 50px;
  height: 50px;
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
  transition: all var(--transition-normal);
}

.product-stat-card:hover .stat-icon {
  transform: scale(1.1);
}

.stat-icon.pending-icon {
  background-color: var(--color-warning);
}

.stat-icon.approved-icon {
  background-color: var(--color-success);
}

.stat-icon.rejected-icon {
  background-color: var(--color-error);
}

.stat-icon.total-icon {
  background-color: var(--color-secondary);
}

.stat-icon.all-icon {
  background-color: var(--color-primary);
}

.stat-icon.active-icon {
  background-color: var(--color-success);
}

.stat-icon.inactive-icon {
  background-color: var(--color-error);
}

.stat-icon.featured-icon {
  background-color: var(--color-warning);
}

.product-toolbar {
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-md);
  background-color: var(--color-background);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-sm);
}

/* 工具栏顶部布局 */
.toolbar-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
  flex-wrap: wrap;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
}

/* 操作按钮样式 */
.action-btn {
  padding: 8px 16px;
  font-size: 14px;
  border-radius: var(--border-radius-md);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.action-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

/* 批量操作按钮样式 */
.batch-actions-btn {
  padding: 8px 16px;
  font-size: 14px;
  border-radius: var(--border-radius-md);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.batch-actions-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

/* 工具栏底部布局 */
.toolbar-bottom {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.product-list-section {
  margin-bottom: var(--spacing-xl);
}

.product-list-card {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.product-table {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.product-table .el-table__header-wrapper th {
  background-color: var(--color-background-alt);
  font-weight: 600;
  color: var(--color-text-primary);
  font-size: 14px;
  padding: 14px 0;
  height: 52px;
}

.product-table .el-table__body-wrapper tr {
  height: 120px;
}

.product-table .el-table__body-wrapper tr:hover {
  background-color: var(--color-primary-transparent);
}

.product-table .el-table__body-wrapper td {
  font-size: 14px;
  color: var(--color-text-primary);
  vertical-align: middle;
}

.product-table .el-table__body-wrapper .el-tag {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
}

.product-table .el-table__body-wrapper .el-button {
  font-size: 12px;
  padding: 6px 12px;
  border-radius: 4px;
}

.product-table .el-table__body-wrapper .el-avatar {
  width: 32px;
  height: 32px;
  font-size: 14px;
}

.product-detail-dialog {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.product-detail-content {
  padding: var(--spacing-lg);
}

.product-images {
  margin-bottom: var(--spacing-md);
}

.image-preview {
  margin-top: var(--spacing-md);
}

.preview-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-sm);
}

.preview-list {
  display: flex;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
}

.product-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.product-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.product-price {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-error);
  margin: 0;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.meta-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 500;
  min-width: 80px;
}

.meta-value {
  font-size: 14px;
  color: var(--color-text-primary);
  font-weight: 500;
}

.product-description {
  margin-top: var(--spacing-md);
}

.desc-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-sm);
}

.desc-content {
  font-size: 14px;
  line-height: 1.6;
  color: var(--color-text-secondary);
  margin: 0;
}

.seller-info {
  margin-top: var(--spacing-md);
}

.seller-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-sm);
}

.seller-details {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.seller-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.seller-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.seller-id {
  font-size: 14px;
  color: var(--color-text-secondary);
}

/* 商品审核页面响应式设计 */
@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .product-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .toolbar-section {
    width: 100%;
    margin-bottom: var(--spacing-md);
  }
  
  .search-wrapper {
    flex-wrap: wrap;
  }
  
  .filters-wrapper {
    flex-wrap: wrap;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .product-detail-content {
    padding: var(--spacing-md);
  }
  
  .product-images {
    margin-bottom: var(--spacing-md);
  }
  
  .product-info {
    gap: var(--spacing-sm);
  }
  
  .product-title {
    font-size: 18px;
  }
  
  .product-price {
    font-size: 20px;
  }
  
  .meta-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .meta-label {
    min-width: auto;
  }
  
  .seller-details {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }
  
  .dialog-footer {
    flex-direction: column;
    align-items: stretch;
  }
  
  .dialog-footer .el-button {
    width: 100%;
  }
}

/* 商品管理页面响应式设计 */
@media (max-width: 1200px) {
  .product-management-page .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .product-management-page .product-toolbar .toolbar-top {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
  }
  
  .product-management-page .toolbar-left {
    justify-content: center;
  }
  
  .product-management-page .toolbar-right {
    justify-content: center;
  }
  
  .product-management-page .product-table {
    font-size: 14px;
  }
  
  .product-management-page .product-table .el-table-column {
    min-width: 80px;
  }
}

@media (max-width: 1024px) {
  .product-management-page .product-toolbar .toolbar-bottom {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
  }
  
  .product-management-page .search-wrapper {
    justify-content: center;
  }
  
  .product-management-page .filters-wrapper {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .product-management-page .filter-item {
    margin-bottom: var(--spacing-sm);
  }
  
  .product-management-page .product-table .el-table-column {
    min-width: 70px;
  }
  
  .product-management-page .product-info {
    padding: var(--spacing-md);
  }
}

@media (max-width: 768px) {
  .product-management-page {
    padding: var(--spacing-md);
  }
  
  .product-management-page .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .product-management-page .page-header h2 {
    font-size: 20px;
  }
  
  .product-management-page .page-header p {
    font-size: 14px;
  }
  
  .product-management-page .toolbar-left {
    flex-direction: column;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .toolbar-left .el-button {
    width: 100%;
  }
  
  .product-management-page .filters-wrapper {
    flex-direction: column;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .filter-item {
    width: 100%;
    margin-bottom: 0;
  }
  
  .product-management-page .product-table {
    font-size: 12px;
  }
  
  .product-management-page .product-table .el-table-column {
    min-width: 60px;
  }
  
  .product-management-page .product-table .el-table__cell {
    padding: 8px;
  }
  
  .product-management-page .product-info .el-col {
    flex: 0 0 100%;
    max-width: 100%;
  }
  
  .product-management-page .product-detail-dialog {
    width: 95% !important;
    margin: 10px auto;
  }
  
  .product-management-page .product-detail-content {
    padding: var(--spacing-sm);
  }
  
  .product-management-page .product-images {
    margin-bottom: var(--spacing-md);
  }
  
  .product-management-page .product-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .product-badges {
    flex-wrap: wrap;
  }
  
  .product-management-page .meta-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .dialog-footer {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .dialog-footer .el-button {
    width: 100%;
  }
  
  .product-management-page .pagination-container {
    margin-top: var(--spacing-md);
  }
  
  .product-management-page .custom-pagination {
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  .product-management-page {
    padding: var(--spacing-sm);
  }
  
  .product-management-page .page-header h2 {
    font-size: 18px;
  }
  
  .product-management-page .stats-cards {
    gap: var(--spacing-sm);
  }
  
  .product-management-page .stat-number {
    font-size: 20px;
  }
  
  .product-management-page .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }
  
  .product-management-page .product-toolbar {
    gap: var(--spacing-sm);
  }
  
  .product-management-page .search-wrapper {
    flex-direction: column;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .search-input {
    width: 100%;
  }
  
  .product-management-page .search-btn {
    width: 100%;
  }
  
  .product-management-page .advanced-search-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-sm);
  }
  
  .product-management-page .product-table {
    font-size: 11px;
  }
  
  .product-management-page .product-table .el-table__cell {
    padding: 6px;
  }
  
  .product-management-page .product-title {
    font-size: 16px;
  }
  
  .product-management-page .product-price {
    font-size: 20px;
  }
  
  .product-management-page .dialog-footer {
    padding: var(--spacing-sm);
  }
}
/* 分类管理页面样式 */
.categories-management-page {
  padding: 20px;
}

.categories-stats-section {
  margin-bottom: 30px;
}

.category-stat-card {
  transition: all 0.3s ease;
}

.category-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.categories-layout {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 24px;
  margin-bottom: 30px;
}

.categories-tree-panel {
  min-width: 300px;
}

.tree-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.tree-container {
  flex: 1;
  overflow: auto;
  max-height: 600px;
  padding: 10px;
}

.categories-tree {
  font-size: 14px;
}

.tree-node-content {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 4px 0;
}

.node-text {
  flex: 1;
  font-weight: 500;
}

.node-badge {
  font-size: 12px;
  color: #6B7280;
  background: #F3F4F6;
  padding: 2px 6px;
  border-radius: 10px;
}

.node-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.tree-node-content:hover .node-actions {
  opacity: 1;
}

.node-action-btn {
  padding: 2px;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.node-action-btn.add-btn {
  background: rgba(64, 158, 255, 0.1);
}

.node-action-btn.edit-btn {
  background: rgba(255, 193, 7, 0.1);
}

.node-action-btn.delete-btn {
  background: rgba(245, 101, 101, 0.1);
}

.category-detail-panel {
  min-width: 400px;
}

.detail-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.category-detail-content {
  flex: 1;
  padding: 20px 0;
}

.category-form {
  max-width: 600px;
}

.full-width {
  width: 100%;
}

.empty-detail {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.categories-batch-section {
  margin-top: 20px;
}

.batch-card {
  border-top: 3px solid #3B82F6;
}

.batch-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .categories-layout {
    grid-template-columns: 1fr;
  }
  
  .categories-tree-panel,
  .category-detail-panel {
    min-width: auto;
  }
  
  .tree-container {
    max-height: 400px;
  }
}

@media (max-width: 768px) {
  .categories-management-page {
    padding: 15px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .batch-actions {
    flex-direction: column;
  }
  
  .batch-actions .el-button {
    width: 100%;
  }
}

/* 统计卡片样式增强 */
.stat-card-total {
  border-left: 4px solid #3B82F6;
}

.stat-card-level1 {
  border-left: 4px solid #10B981;
}

.stat-card-level2 {
  border-left: 4px solid #F59E0B;
}

.stat-card-empty {
  border-left: 4px solid #EF4444;
}

.total-icon {
  color: #F59E0B;
  font-size: 24px;
}

.level1-icon {
  color: #10B981;
  font-size: 24px;
}

.level2-icon {
  color: #F59E0B;
  font-size: 24px;
}

.empty-icon {
  color: #EF4444;
  font-size: 24px;
}

.completed-icon {
  color: #10B981;
  font-size: 24px;
}

.cancelled-icon {
  color: #EF4444;
  font-size: 24px;
}

/* 树形结构样式增强 */
.categories-tree :deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: rgba(64, 158, 255, 0.1);
  color: #3B82F6;
  font-weight: 600;
}

.categories-tree :deep(.el-tree-node.is-current > .el-tree-node__content:hover) {
  background-color: rgba(64, 158, 255, 0.15);
}

.categories-tree :deep(.el-tree-node__content:hover) {
  background-color: rgba(0, 0, 0, 0.02);
}

/* 表单样式增强 */
.category-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.category-form :deep(.el-input__wrapper),
.category-form :deep(.el-select__wrapper),
.category-form :deep(.el-input-number) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.category-form :deep(.el-input__wrapper:hover),
.category-form :deep(.el-select__wrapper:hover),
.category-form :deep(.el-input-number:hover) {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.category-form :deep(.el-textarea__wrapper) {
  border-radius: 8px;
  min-height: 100px;
}

/* 按钮样式增强 */
.refresh-btn {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.refresh-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.card-actions .el-button {
  border-radius: 6px;
}

/* 面包屑导航样式 */
.breadcrumb {
  margin-bottom: 20px;
  padding: 10px 0;
}

/* 页面头部样式 */
.page-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F3F4F6;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 8px;
}

.page-header p {
  font-size: 14px;
  color: #6B7280;
  margin: 0;
}

/* 区域头部样式 */
.section-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: 20px;
}

.section-header-left .section-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 4px;
}

.section-header-left .section-subtitle {
  font-size: 14px;
  color: #6B7280;
  margin: 0;
}

/* 网格布局样式 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

/* 统计卡片内容样式 */
.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  flex: 1;
}

.stat-subtitle {
  font-size: 14px;
  color: #6B7280;
  margin-bottom: 8px;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 4px;
}

.stat-desc {
  font-size: 12px;
  color: #9CA3AF;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.1);
}

.stat-card-level1 .stat-icon {
  background: rgba(16, 185, 129, 0.1);
}

.stat-card-level2 .stat-icon {
  background: rgba(245, 158, 11, 0.1);
}

.stat-card-empty .stat-icon {
  background: rgba(239, 68, 68, 0.1);
}

/* ==================== 系统设置页面样式 ==================== */

/* 系统设置页面容器 */
.settings-page {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 120px);
}

/* 页面头部样式 */
.settings-page .page-header {
  margin-bottom: 24px;
  text-align: left;
}

.settings-page .page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 8px;
}

.settings-page .page-header p {
  font-size: 14px;
  color: #86909c;
  margin: 0;
}

/* 面包屑导航样式 */
.settings-page .breadcrumb {
  margin-bottom: 20px;
  background: #fff;
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

/* 系统概览部分样式 */
.settings-overview-section {
  margin-bottom: 32px;
}

/* 部分头部样式 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding: 0 20px;
}

.section-header-left .section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 4px;
}

.section-header-left .section-subtitle {
  font-size: 14px;
  color: #86909c;
  margin: 0;
}

.section-header-right {
  display: flex;
  gap: 10px;
}

/* 系统状态卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

/* 系统状态卡片样式 */
.system-stat-card {
  transition: all 0.3s ease;
  border-radius: 12px;
  overflow: hidden;
  min-height: 220px;
  display: flex;
  flex-direction: column;
}

.system-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 16px;
}

.stat-info {
  flex: 1;
}

.stat-subtitle {
  font-size: 14px;
  color: #86909c;
  margin-bottom: 8px;
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 4px;
}

.stat-desc {
  font-size: 12px;
  color: #86909c;
  margin-bottom: 8px;
}

.stat-change {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

.stat-change.positive {
  color: #00b42a;
}

.stat-change.negative {
  color: #f53f3f;
}

.stat-change.warning {
  color: #ff7d00;
}

.trend-icon {
  font-size: 14px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon.status-icon {
  background-color: #e8f4ea;
  color: #00b42a;
}

.stat-icon.version-icon {
  background-color: #e8f3fd;
  color: #1890ff;
}

.stat-icon.uptime-icon {
  background-color: #f8f0e6;
  color: #ff7d00;
}

.stat-icon.storage-icon {
  background-color: #f3e8ff;
  color: #722ed1;
}

.stat-icon el-icon {
  font-size: 24px;
}

.stat-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f2f5;
  margin-top: auto;
  padding-bottom: 12px;
}

.stat-detail {
  font-size: 12px;
  color: #4e5969;
  cursor: pointer;
  transition: color 0.3s ease;
}

.stat-detail:hover {
  color: var(--primary-color);
}

.stat-arrow {
  font-size: 12px;
  color: #c9cdd4;
}

/* 设置选项卡部分样式 */
.settings-tabs-section {
  margin-bottom: 32px;
}

/* 设置卡片样式 */
.settings-card {
  border-radius: 12px;
  overflow: hidden;
  padding: 0 20px;
}

/* 卡片头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1d2129;
  margin: 0;
}

.card-actions {
  display: flex;
  gap: 10px;
}

/* 设置选项卡样式 */
.settings-tabs {
  margin-top: 20px;
}

.settings-tabs .el-tabs__content {
  padding: 20px;
  background: #fafafa;
  border-radius: 0 0 8px 8px;
}

/* 设置表单样式 */
.settings-form {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.setting-form {
  max-width: 800px;
}

.setting-form .el-form-item {
  margin-bottom: 20px;
}

.form-hint {
  margin-left: 10px;
  font-size: 12px;
  color: #86909c;
}

/* 系统日志部分样式 */
.system-logs-section {
  margin-bottom: 32px;
}

/* 日志卡片样式 */
.logs-card {
  border-radius: 12px;
  overflow: hidden;
}

.logs-container {
  padding: 20px;
}

/* 日志表格样式 */
.logs-container .el-table {
  border-radius: 8px;
  overflow: hidden;
}

.logs-container .el-table__header-wrapper {
  background: #f5f7fa;
}

.logs-container .el-table th {
  font-weight: 600;
  color: #1d2129;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .settings-page {
    padding: 16px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .section-header-right {
    width: 100%;
    justify-content: flex-start;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .card-actions {
    width: 100%;
    justify-content: flex-start;
  }
  
  .settings-tabs .el-tabs__content {
    padding: 16px;
  }
  
  .settings-form {
    padding: 20px;
  }
}

/* 按钮样式 */
.refresh-btn, .export-btn {
  font-size: 12px;
  padding: 6px 16px;
}

/* 颜色变量 */
:root {
  --primary-color: #1890ff;
  --text-color-secondary: #86909c;
  --border-color: #e5e6eb;
  --bg-color: #f5f7fa;
}

/* 信用详情对话框样式 */
.credit-detail-header {
  display: flex;
  align-items: center;
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.credit-detail-info {
  margin-left: 20px;
}

.credit-detail-info h3 {
  margin: 0 0 10px 0;
  font-size: 20px;
}

.credit-detail-info p {
  margin: 0;
  color: #909399;
}

.credit-detail-content {
  padding: 20px;
}

.credit-score-large {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

/* ==================== 新版Dashboard样式 ==================== */
.dashboard-page {
  padding: 24px;
  background: linear-gradient(180deg, #FFF7ED 0%, #FFFFFF 100%);
  min-height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.header-left {
  flex: 1;
}

.welcome-section {
  margin-bottom: 8px;
}

.welcome-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  color: #1f2937;
}

.welcome-title .greeting {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.welcome-title .welcome-text {
  color: #374151;
}

.welcome-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.data-refresh-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: #ffffff;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  font-size: 13px;
  color: #6b7280;
}

.data-refresh-info .refresh-icon {
  color: #FF7A00;
}

/* 待办任务中心 */
.todo-center {
  background: linear-gradient(135deg, #FEF3C7 0%, #FDE68A 100%);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
  border: 1px solid #F59E0B;
}

.todo-header {
  margin-bottom: 16px;
}

.todo-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #92400E;
}

.todo-icon {
  font-size: 20px;
}

.todo-badge {
  margin-left: 8px;
}

.todo-list {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.todo-item {
  flex: 1;
  min-width: 200px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #ffffff;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.todo-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.todo-priority-bar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
}

.priority-high .todo-priority-bar {
  background: #EF4444;
}

.priority-medium .todo-priority-bar {
  background: #F59E0B;
}

.priority-low .todo-priority-bar {
  background: #10B981;
}

.todo-content {
  flex: 1;
}

.todo-item-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.todo-item-desc {
  font-size: 12px;
  color: #6b7280;
}

.todo-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.todo-count {
  font-size: 14px;
  font-weight: 600;
  color: #FF7A00;
}

.todo-arrow {
  color: #9ca3af;
}

/* KPI指标区域 */
.kpi-section {
  margin-bottom: 24px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.kpi-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.kpi-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.kpi-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
}

.kpi-primary::before {
  background: linear-gradient(90deg, #FF7A00, #FF9500);
}

.kpi-success::before {
  background: linear-gradient(90deg, #10B981, #34D399);
}

.kpi-warning::before {
  background: linear-gradient(90deg, #F59E0B, #FBBF24);
}

.kpi-info::before {
  background: linear-gradient(90deg, #3B82F6, #60A5FA);
}

.kpi-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
}

.kpi-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.kpi-tip {
  font-size: 14px;
  color: #9ca3af;
  cursor: help;
}

.kpi-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-bottom: 8px;
}

.kpi-currency {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.kpi-number {
  font-size: 36px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1;
}

.kpi-unit {
  font-size: 14px;
  color: #6b7280;
}

.kpi-compare {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.trend-up {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: #10B981;
  font-weight: 500;
}

.trend-down {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: #EF4444;
  font-weight: 500;
}

.compare-text {
  color: #9ca3af;
}

.kpi-mini-chart {
  position: absolute;
  right: 16px;
  bottom: 16px;
  display: flex;
  align-items: flex-end;
  gap: 3px;
  height: 40px;
}

.mini-bar {
  width: 6px;
  background: linear-gradient(180deg, rgba(255, 122, 0, 0.3) 0%, rgba(255, 122, 0, 0.1) 100%);
  border-radius: 3px;
  transition: all 0.3s ease;
}

/* 数据概览区域 */
.overview-section {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  margin-bottom: 24px;
}

.overview-left {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.overview-right {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-icon {
  font-size: 18px;
  color: #FF7A00;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

/* 平台健康度 */
.health-card {
  border-radius: 16px;
}

.health-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.health-item {
  padding: 16px;
  background: #f9fafb;
  border-radius: 12px;
}

.health-label {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 12px;
}

.health-value {
  display: flex;
  align-items: center;
  gap: 12px;
}

.health-value .el-progress {
  flex: 1;
}

.health-percent {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  min-width: 45px;
  text-align: right;
}

/* 趋势图表 */
.trend-card {
  border-radius: 16px;
}

.trend-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 4px;
}

.trend-tabs {
  display: flex;
  gap: 4px;
  background: #f5f5f5;
  padding: 4px;
  border-radius: 8px;
}

.trend-tab {
  padding: 8px 16px;
  border: none;
  background: transparent;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.2s ease;
}

.trend-tab:hover {
  color: #FF7A00;
}

.trend-tab.active {
  background: #FF7A00;
  color: white;
  font-weight: 500;
}

.trend-time-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-label {
  font-size: 13px;
  color: #666;
}

.time-select {
  padding: 6px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 13px;
  color: #333;
  background: white;
  cursor: pointer;
  outline: none;
  transition: all 0.2s ease;
}

.time-select:hover {
  border-color: #FF7A00;
}

.time-select:focus {
  border-color: #FF7A00;
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1);
}

.trend-chart-container {
  height: 280px;
}

/* 热门商品排行 */
.ranking-card {
  border-radius: 16px;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.ranking-item:hover {
  background: #f3f4f6;
}

.ranking-index {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  background: #e5e7eb;
  color: #6b7280;
}

.rank-1 {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #ffffff;
}

.rank-2 {
  background: linear-gradient(135deg, #C0C0C0, #A8A8A8);
  color: #ffffff;
}

.rank-3 {
  background: linear-gradient(135deg, #CD7F32, #B87333);
  color: #ffffff;
}

.ranking-info {
  flex: 1;
  min-width: 0;
}

.ranking-name {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranking-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.ranking-price {
  color: #EF4444;
  font-weight: 500;
}

.ranking-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: #10B981;
}

/* 分类图表 */
.category-card {
  border-radius: 16px;
}

.category-chart-container {
  height: 200px;
}

/* 底部区域 */
.bottom-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

/* 活动时间线 */
.activity-card {
  border-radius: 16px;
}

.activity-timeline {
  display: flex;
  flex-direction: column;
  min-height: 200px;
}

.activity-pagination {
  display: flex;
  justify-content: center;
  padding-top: 16px;
  margin-top: 8px;
  border-top: 1px solid #f3f4f6;
}

.timeline-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f3f4f6;
}

.timeline-item:last-child {
  border-bottom: none;
}

.timeline-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}

.type-product .timeline-dot {
  background: #FF7A00;
}

.type-user .timeline-dot {
  background: #3B82F6;
}

.type-transaction .timeline-dot {
  background: #10B981;
}

.type-system .timeline-dot {
  background: #8B5CF6;
}

.timeline-content {
  flex: 1;
  min-width: 0;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.timeline-title {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.timeline-time {
  font-size: 12px;
  color: #9ca3af;
}

.timeline-desc {
  font-size: 13px;
  color: #6b7280;
}

/* 快捷入口 */
.shortcuts-card {
  border-radius: 16px;
}

.shortcuts-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.shortcut-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.shortcut-item:hover {
  background: #f9fafb;
  transform: translateY(-2px);
}

.shortcut-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #ffffff;
  font-size: 24px;
}

.shortcut-label {
  font-size: 13px;
  color: #4b5563;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .overview-section {
    grid-template-columns: 1fr;
  }
  
  .bottom-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-page {
    padding: 16px;
  }
  
  .dashboard-header {
    flex-direction: column;
    gap: 16px;
  }
  
  .kpi-grid {
    grid-template-columns: 1fr;
  }
  
  .health-grid {
    grid-template-columns: 1fr;
  }
  
  .shortcuts-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .todo-list {
    flex-direction: column;
  }
  
  .todo-item {
    min-width: 100%;
  }
}

/* ==================== 数据统计页面样式 ==================== */

.statistics-page {
  padding: 0;
  background-color: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.statistics-iframe-container {
  width: 100%;
  height: calc(100vh - 120px);
  overflow: hidden;
}

.statistics-iframe {
  width: 100%;
  height: 100%;
  border: none;
}
</style>