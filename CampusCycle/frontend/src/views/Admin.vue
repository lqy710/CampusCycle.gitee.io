<template>
  <div class="admin-container">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="200px">
        <el-menu
          :default-active="activeMenu"
          class="admin-menu"
          @select="handleMenuSelect"
          background-color="#ffffff"
          text-color="#6B7280"
          active-text-color="#ff7a00"
          :default-openeds="['dashboard']"
        >
          <el-menu-item index="dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="products">
            <el-icon><Goods /></el-icon>
            <span>商品审核</span>
          </el-menu-item>
          <el-menu-item index="product-management">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="categories">
            <el-icon><Collection /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="settings">
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main>
        <div v-if="activeMenu === 'dashboard'">
          <div class="page-header">
            <h2>校园闲置管理后台</h2>
            <p>实时监控平台运营数据，高效管理用户和商品</p>
          </div>
          
          <!-- 快捷操作卡片 -->
          <div class="quick-actions">
            <el-card class="quick-card" shadow="hover">
              <div class="quick-content">
                <div class="quick-icon"><CircleCheck /></div>
                <div class="quick-info">
                  <div class="quick-title">快速审核商品</div>
                  <div class="quick-desc">处理待审核商品，提升审核效率</div>
                </div>
              </div>
              <el-button type="primary" @click="activeMenu = 'products'" round>
                <el-icon><Check /></el-icon>
                立即处理
              </el-button>
            </el-card>
            
            <el-card class="quick-card" shadow="hover">
              <div class="quick-content">
                <div class="quick-icon user-icon"><User /></div>
                <div class="quick-info">
                  <div class="quick-title">用户管理</div>
                  <div class="quick-desc">查看用户信息，管理用户状态</div>
                </div>
              </div>
              <el-button type="primary" @click="activeMenu = 'users'" round>
                <el-icon><User /></el-icon>
                管理用户
              </el-button>
            </el-card>
            
            <el-card class="quick-card" shadow="hover">
              <div class="quick-content">
                <div class="quick-icon chart-icon"><Document /></div>
                <div class="quick-info">
                  <div class="quick-title">数据报表</div>
                  <div class="quick-desc">生成详细数据报表，支持导出</div>
                </div>
              </div>
              <el-button type="primary" round>
                <el-icon><Document /></el-icon>
                生成报表
              </el-button>
            </el-card>
            
            <el-card class="quick-card" shadow="hover">
              <div class="quick-content">
                <div class="quick-icon setting-icon"><Setting /></div>
                <div class="quick-info">
                  <div class="quick-title">系统设置</div>
                  <div class="quick-desc">配置平台参数，优化系统性能</div>
                </div>
              </div>
              <el-button type="primary" @click="activeMenu = 'settings'" round>
                <el-icon><Setting /></el-icon>
                进入设置
              </el-button>
            </el-card>
          </div>
          
          <!-- 关键指标趋势 -->
          <el-card class="metrics-card" shadow="hover" border-radius="12px">
            <template #header>
              <div class="card-header">
                <span class="card-title">关键指标趋势</span>
                <div class="card-actions">
                  <el-button size="small" plain @click="exportMetricsData" type="primary">
                    <el-icon><Download /></el-icon>
                    导出数据
                  </el-button>
                  <el-button size="small" plain @click="loadMetrics" type="primary">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                </div>
              </div>
            </template>
            
            <div class="metrics-chart-container" v-if="metrics.length > 0">
              <div ref="metricsChart" class="metrics-chart"></div>
            </div>
            <div v-else class="loading-state">
              <el-skeleton :rows="5" animated />
            </div>
          </el-card>
          
          <!-- 最近活动 -->
          <el-card class="activity-card" shadow="hover" border-radius="12px">
            <template #header>
              <div class="card-header">
                <span class="card-title">最近活动</span>
                <div class="card-actions">
                  <el-tabs v-model="activityTab" size="small" type="card">
                    <el-tab-pane label="全部" name="all"></el-tab-pane>
                    <el-tab-pane label="用户" name="user"></el-tab-pane>
                    <el-tab-pane label="商品" name="product"></el-tab-pane>
                    <el-tab-pane label="交易" name="transaction"></el-tab-pane>
                    <el-tab-pane label="系统" name="system"></el-tab-pane>
                  </el-tabs>
                  <el-button size="small" plain @click="loadRecentActivities" type="primary">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                </div>
              </div>
            </template>
            
            <div class="activity-list" v-if="recentActivities.length > 0">
              <div 
                class="activity-item" 
                v-for="activity in filteredActivities" 
                :key="activity.id"
              >
                <div :class="['activity-icon', `${activity.type}-icon`]">
                  <component :is="getActivityIcon(activity.type)" />
                </div>
                <div class="activity-content">
                  <div class="activity-title">{{ activity.title }}</div>
                  <div class="activity-desc">{{ activity.description }}</div>
                  <div class="activity-time">{{ activity.formattedTime }}</div>
                </div>
              </div>
            </div>
            <div v-else class="loading-state">
              <el-skeleton :rows="8" animated />
            </div>
          </el-card>
        </div>
        
        <div v-else-if="activeMenu === 'users'">
          <div class="page-header">
            <h2>用户管理</h2>
            <p>包含用户账户信息，支持批量操作</p>
          </div>
          
          <!-- 统计卡片 -->
          <div class="stats-cards">
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ userStats.totalUsers.toLocaleString() }}</div>
                  <div class="stat-label">总用户数</div>
                </div>
                <div class="stat-icon user-icon">
                  <User />
                </div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">+12.5% 较上月</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ userStats.todayNewUsers }}</div>
                  <div class="stat-label">今日新增</div>
                </div>
                <div class="stat-icon new-icon">
                  <ArrowUpBold />
                </div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">+8.2% 较昨日</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ userStats.activeUsers.toLocaleString() }}</div>
                  <div class="stat-label">活跃用户</div>
                </div>
                <div class="stat-icon active-icon">
                  <CircleCheck /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">+15.3% 较上月</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ userStats.disabledUsers }}</div>
                  <div class="stat-label">禁用用户</div>
                </div>
                <div class="stat-icon disabled-icon">
                  <CircleClose /></div>
              </div>
              <div class="stat-change warning">
                <span class="change-text">需要关注</span>
              </div>
            </el-card>
          </div>
          
          <!-- 搜索和筛选 -->
          <div class="search-filter users-search-filter">
            <el-input
              v-model="searchQuery"
              placeholder="搜索用户名、学号、邮箱或手机号"
              clearable
              class="search-input"
              size="large"
            >
              <template #prefix>
                <el-icon class="search-icon"><Search /></el-icon>
              </template>
            </el-input>
            
            <el-select 
              v-model="userStatusFilter" 
              placeholder="全部状态" 
              clearable
              size="large"
              class="filter-select"
              style="margin-left: 16px;"
            >
              <el-option label="正常" value="1" />
              <el-option label="禁用" value="0" />
            </el-select>
            
            <el-select 
              v-model="userRoleFilter" 
              placeholder="全部角色" 
              clearable
              size="large"
              class="filter-select"
              style="margin-left: 16px;"
            >
              <el-option label="学生" value="USER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
            
            <div class="filter-actions" style="margin-left: auto;">
              <el-button 
                type="primary" 
                plain 
                size="large"
                @click="exportUsers"
                :icon="Document"
                round
                style="margin-right: 8px;"
              >
                导出用户
              </el-button>
              <el-button 
                type="primary" 
                size="large"
                :icon="Refresh"
                round
                style="margin-right: 8px;"
              >
                刷新
              </el-button>
              <el-button 
                type="primary" 
                size="large"
                :icon="Plus"
                @click="showAddUserDialog"
                round
              >
                新增用户
              </el-button>
            </div>
          </div>
          
          <!-- 批量操作 -->
          <div class="batch-operation" v-if="selectedUsers.length > 0">
            <span>{{ selectedUsers.length }} 个用户被选中</span>
            <el-button type="primary" plain round style="margin-left: 16px;">批量应用</el-button>
            <el-button type="danger" plain round style="margin-left: 8px;">批量禁用</el-button>
            <el-button type="danger" round style="margin-left: 8px;">批量删除</el-button>
            <el-button type="default" round style="margin-left: 8px;" @click="selectedUsers = []">取消选择</el-button>
          </div>
          
          <!-- 用户表格 -->
          <el-table 
            :data="users" 
            style="width: 100%"
            stripe
            highlight-current-row
            :row-class-name="tableRowClassName"
            @selection-change="handleUserSelectionChange"
            @row-click="handleRowClick"
            class="users-table"
            size="default"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="avatar" label="头像" width="80">
              <template #default="scope">
                <el-avatar :size="40" :src="scope.row.avatar || ''">
                  {{ scope.row.username?.charAt(0) || 'U' }}
                </el-avatar>
              </template>
            </el-table-column>
            <el-table-column prop="username" label="姓名" />
            <el-table-column prop="studentId" label="学号" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.role === 'ADMIN' ? 'success' : 'primary'" effect="light">
                  {{ scope.row.role === 'ADMIN' ? '管理员' : '学生' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template #default="scope">
                <el-tag 
                  :class="['status-tag', `status-${scope.row.status === 1 ? 'enabled' : 'disabled'}`]"
                  :type="scope.row.status === 1 ? 'success' : 'danger'"
                  size="small"
                  effect="light"
                >
                  {{ scope.row.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="注册时间" width="180" />
            <el-table-column label="操作" min-width="120" align="center">
              <template #default="scope">
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="showEditUserDialog(scope.row)"
                  style="margin-right: 4px;"
                  circle
                  title="编辑"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button 
                  :type="scope.row.status === 1 ? 'warning' : 'success'" 
                  size="small" 
                  @click="scope.row.status === 1 ? disableUser(scope.row.id) : enableUser(scope.row.id)"
                  circle
                  style="margin-right: 4px;"
                  :title="scope.row.status === 1 ? '禁用' : '启用'"
                >
                  <el-icon><SwitchButton /></el-icon>
                </el-button>
                <el-button 
                  type="danger" 
                  size="small" 
                  @click="deleteUser(scope.row.id, scope.row.username)"
                  circle
                  title="删除"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 用户详情对话框 -->
          <el-dialog
            v-model="userDetailDialogVisible"
            title="用户详情"
            width="500px"
          >
            <el-descriptions :column="2" border>
              <el-descriptions-item label="用户ID">{{ currentUserDetail.id }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ currentUserDetail.username }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ currentUserDetail.email }}</el-descriptions-item>
              <el-descriptions-item label="手机号">{{ currentUserDetail.phone }}</el-descriptions-item>
              <el-descriptions-item label="角色">{{ currentUserDetail.role }}</el-descriptions-item>
              <el-descriptions-item label="状态">{{ currentUserDetail.status === 1 ? '启用' : '禁用' }}</el-descriptions-item>
              <el-descriptions-item label="创建时间" :span="2">{{ currentUserDetail.createdAt }}</el-descriptions-item>
              <el-descriptions-item label="更新时间" :span="2">{{ currentUserDetail.updatedAt }}</el-descriptions-item>
            </el-descriptions>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="userDetailDialogVisible = false">关闭</el-button>
                <el-button type="primary" @click="showEditUserDialog(currentUserDetail)">编辑</el-button>
              </span>
            </template>
          </el-dialog>

          <!-- 编辑用户对话框 -->
          <el-dialog
            v-model="editUserDialogVisible"
            title="编辑用户"
            width="500px"
          >
            <el-form :model="editingUser" :rules="userRules" ref="editUserForm">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="editingUser.username" placeholder="请输入用户名" :disabled="true" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="editingUser.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="editingUser.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="角色" prop="role">
                <el-select v-model="editingUser.role" placeholder="请选择角色">
                  <el-option label="普通用户" value="USER"></el-option>
                  <el-option label="管理员" value="ADMIN"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-switch v-model="editingUser.status" :active-value="1" :inactive-value="0" />
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="editUserDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitEditUser">确认</el-button>
              </span>
            </template>
          </el-dialog>
          
          <!-- 新增用户对话框 -->
          <el-dialog
            v-model="addUserDialogVisible"
            title="新增用户"
            width="500px"
          >
            <el-form :model="newUser" :rules="userRules" ref="addUserForm">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="newUser.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="newUser.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="newUser.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="角色" prop="role">
                <el-select v-model="newUser.role" placeholder="请选择角色">
                  <el-option label="普通用户" value="USER"></el-option>
                  <el-option label="管理员" value="ADMIN"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-switch v-model="newUser.status" :active-value="1" :inactive-value="0" />
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="addUserDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitAddUser">确认</el-button>
              </span>
            </template>
          </el-dialog>
          
          <!-- 用户详情抽屉 -->
          <el-drawer
            v-model="userDetailDrawerVisible"
            title="用户详情"
            direction="rtl"
            size="500px"
            :with-header="true"
          >
            <div class="user-detail-drawer">
              <div class="user-detail-header">
                <el-avatar :size="80" :src="selectedUser?.avatar || ''" class="user-avatar">
                  {{ selectedUser?.username?.charAt(0) || 'U' }}
                </el-avatar>
                <div class="user-detail-info">
                  <h3 class="user-name">{{ selectedUser?.username || '未知用户' }}</h3>
                  <div class="user-meta">
                    <el-tag :type="selectedUser?.role === 'ADMIN' ? 'success' : 'primary'" class="role-tag">
                      {{ selectedUser?.role === 'ADMIN' ? '管理员' : '学生' }}
                    </el-tag>
                    <el-tag 
                      :class="['status-tag', `status-${selectedUser?.status === 1 ? 'enabled' : 'disabled'}`]"
                      :type="selectedUser?.status === 1 ? 'success' : 'danger'"
                    >
                      {{ selectedUser?.status === 1 ? '正常' : '禁用' }}
                    </el-tag>
                  </div>
                </div>
              </div>
              
              <el-descriptions :column="1" border class="user-detail-descriptions">
                <el-descriptions-item label="用户ID">{{ currentUserDetail.id }}</el-descriptions-item>
                <el-descriptions-item label="姓名">{{ currentUserDetail.username }}</el-descriptions-item>
                <el-descriptions-item label="学号">{{ currentUserDetail.studentId || '未知' }}</el-descriptions-item>
                <el-descriptions-item label="邮箱">{{ currentUserDetail.email }}</el-descriptions-item>
                <el-descriptions-item label="手机号">{{ currentUserDetail.phone }}</el-descriptions-item>
                <el-descriptions-item label="角色">{{ currentUserDetail.role === 'ADMIN' ? '管理员' : '学生' }}</el-descriptions-item>
                <el-descriptions-item label="状态">{{ currentUserDetail.status === 1 ? '启用' : '禁用' }}</el-descriptions-item>
                <el-descriptions-item label="注册时间">{{ currentUserDetail.createdAt }}</el-descriptions-item>
                <el-descriptions-item label="更新时间">{{ currentUserDetail.updatedAt }}</el-descriptions-item>
              </el-descriptions>
              
              <div class="user-detail-actions">
                <el-button type="primary" @click="showEditUserDialog(selectedUser)">
                  <el-icon><Edit /></el-icon>
                  编辑用户
                </el-button>
                <el-button 
                  :type="selectedUser?.status === 1 ? 'warning' : 'success'"
                  @click="selectedUser?.status === 1 ? disableUser(selectedUser.id) : enableUser(selectedUser.id)"
                >
                  <el-icon><SwitchButton /></el-icon>
                  {{ selectedUser?.status === 1 ? '禁用' : '启用' }}
                </el-button>
                <el-button type="danger" @click="resetUserPassword(selectedUser.id)">
                  <el-icon><Key /></el-icon>
                  重置密码
                </el-button>
              </div>
            </div>
          </el-drawer>
        </div>
        
        <!-- 商品审核页面 -->
        <div v-else-if="activeMenu === 'products'">
          <div class="page-header">
            <h2>商品审核</h2>
            <p>审核用户发布的闲置商品，确保内容合规、图片清晰、价格合理</p>
          </div>
          
          <!-- 统计卡片 -->
          <div class="stats-cards">
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ productStats.pending }}</div>
                  <div class="stat-label">待审核商品</div>
                </div>
                <div class="stat-icon pending-icon">
                  <Clock /></div>
              </div>
              <div class="stat-change warning">
                <span class="change-text">需要尽快处理</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ productStats.approved }}</div>
                  <div class="stat-label">已通过</div>
                </div>
                <div class="stat-icon approved-icon">
                  <Check /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">本月 +1</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ productStats.rejected }}</div>
                  <div class="stat-label">已拒绝</div>
                </div>
                <div class="stat-icon rejected-icon">
                  <Close /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">本月 +2</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ productStats.total }}</div>
                  <div class="stat-label">全部商品</div>
                </div>
                <div class="stat-icon total-icon">
                  <Goods /></div>
              </div>
              <div class="stat-change">
                <span class="change-text">全部商品</span>
              </div>
            </el-card>
          </div>
          
          <!-- 搜索和筛选 -->
          <div class="search-filter">
            <el-input
              v-model="productSearchQuery"
              placeholder="搜索商品名称、描述或发布人"
              clearable
              class="search-input"
              size="large"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            
            <el-select v-model="productCategoryFilter" placeholder="全部分类" clearable size="large" style="margin-left: 16px;">
              <el-option label="全部分类" value="" />
              <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
            </el-select>
            
            <el-select v-model="productStatusFilter" placeholder="状态" clearable size="large" style="margin-left: 16px;">
              <el-option label="待审核" value="0" />
              <el-option label="已通过" value="1" />
              <el-option label="已拒绝" value="-1" />
            </el-select>
            
            <div style="margin-left: auto;">
              <el-button type="primary" plain @click="handleBatchApprove" round style="margin-right: 8px;">
                <el-icon><Check /></el-icon>
                批量通过
              </el-button>
              <el-button type="danger" plain @click="handleBatchReject" round style="margin-right: 8px;">
                <el-icon><Close /></el-icon>
                批量拒绝
              </el-button>
              <el-button type="primary" @click="handleRefreshProducts" round>
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </div>
          
          <!-- 批量操作 -->
          <div class="batch-operation" v-if="selectedProducts.length > 0">
            <span>{{ selectedProducts.length }} 个商品被选中</span>
            <el-button type="primary" @click="handleBatchApprove">批量通过</el-button>
            <el-button type="danger" @click="handleBatchReject">批量拒绝</el-button>
            <el-button type="default" @click="selectedProducts = []">取消选择</el-button>
          </div>
          
          <!-- 商品状态切换标签页 -->
          <div class="product-tabs">
            <el-tabs v-model="activeProductTab" @tab-change="handleProductTabChange">
              <el-tab-pane label="待审核" name="pending"></el-tab-pane>
              <el-tab-pane label="已通过" name="approved"></el-tab-pane>
              <el-tab-pane label="已拒绝" name="rejected"></el-tab-pane>
              <el-tab-pane label="全部商品" name="all"></el-tab-pane>
            </el-tabs>
          </div>
          
          <!-- 商品卡片列表 -->
          <div class="product-cards">
            <el-card 
              v-for="product in filteredProducts" 
              :key="product.id"
              class="product-card"
              shadow="hover"
              border-radius="12px"
            >
              <template #header>
                <div class="product-card-header">
                  <div class="product-status">
                    <el-tag 
                      :class="['status-tag', `status-${product.status === 1 ? 'approved' : product.status === -1 ? 'rejected' : 'pending'}`]"
                      :type="product.status === 1 ? 'success' : product.status === -1 ? 'danger' : 'warning'"
                      size="small"
                      effect="light"
                    >
                      {{ product.status === 1 ? '已通过' : product.status === -1 ? '已拒绝' : '待审核' }}
                    </el-tag>
                  </div>
                  <div class="product-checkbox">
                    <el-checkbox :model-value="selectedProductIds.includes(product.id)" :label="product.id" @change="handleProductCheckboxChange"></el-checkbox>
                  </div>
                </div>
              </template>
              
              <div class="product-content">
                <div class="product-image-section">
                  <el-image
                    v-if="product.image"
                    :src="product.image.startsWith('http') ? product.image : product.image"
                    :alt="product.name"
                    class="product-card-image"
                    fit="cover"
                    preview-teleported
                    :zoom-rate="1.2"
                    :initial-index="0"
                    :preview-src-list="[product.image.startsWith('http') ? product.image : product.image]"
                    @error="handleImageError($event, product)"
                  >
                    <template #error>
                      <div class="product-no-image">
                        <el-icon><Goods /></el-icon>
                        <span>图片加载失败</span>
                      </div>
                    </template>
                  </el-image>
                  <div v-else class="product-no-image">
                    <el-icon><Goods /></el-icon>
                    <span>无图片</span>
                  </div>
                </div>
                
                <div class="product-info-section">
                  <h3 class="product-title">{{ product.name }}</h3>
                  <p class="product-desc">{{ product.description }}</p>
                  
                  <div class="product-meta">
                    <div class="meta-item">
                      <el-icon><User /></el-icon>
                      <span>{{ product.userName || '未知用户' }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Document /></el-icon>
                      <span>{{ product.studentId || '未知学号' }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Collection /></el-icon>
                      <span>{{ product.categoryName || '无分类' }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Calendar /></el-icon>
                      <span>{{ product.createdAt }}</span>
                    </div>
                  </div>
                  
                  <div class="product-price">
                    <span class="price-text">¥{{ product.price }}</span>
                  </div>
                </div>
              </div>
              
              <template #footer>
                <div class="product-actions">
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="showProductDetail(product.id)"
                    :icon="View"
                    circle
                    style="margin-right: 4px;"
                    title="查看详情"
                  >
                  </el-button>
                  <el-button 
                    type="success" 
                    size="small" 
                    @click="approveProduct(product.id)"
                    :icon="Check"
                    circle
                    style="margin-right: 4px;"
                    title="通过"
                  >
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="rejectProduct(product.id)"
                    :icon="Close"
                    circle
                    title="拒绝"
                  >
                  </el-button>
                </div>
              </template>
            </el-card>
          </div>
        </div>

        <div v-else-if="activeMenu === 'categories'">
          <div class="page-header">
            <h2>分类管理</h2>
            <p>管理商品分类体系，支持多层分类、拖拽排序、图标设置，优化商品组织架构</p>
          </div>
          
          <!-- 统计卡片 -->
          <div class="stats-cards">
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ categoryStats.total }}</div>
                  <div class="stat-label">分类总数</div>
                </div>
                <div class="stat-icon category-icon">
                  <Collection /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">+12 本月新增</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ categoryStats.productTotal }}</div>
                  <div class="stat-label">商品总数</div>
                </div>
                <div class="stat-icon goods-icon">
                  <Goods /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">+124 本月新增</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ categoryStats.enabled }}</div>
                  <div class="stat-label">启用分类</div>
                </div>
                <div class="stat-icon enabled-icon">
                  <CircleCheck /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">+8.9% 使用率</span>
              </div>
            </el-card>
            
            <el-card class="stat-card" shadow="hover" border-radius="12px">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ categoryStats.disabled }}</div>
                  <div class="stat-label">禁用分类</div>
                </div>
                <div class="stat-icon disabled-icon">
                  <CircleClose /></div>
              </div>
              <div class="stat-change warning">
                <span class="change-text">需要关注</span>
              </div>
            </el-card>
          </div>
          
          <!-- 搜索和筛选 -->
          <div class="search-filter">
            <el-input
              v-model="categorySearchQuery"
              placeholder="搜索分类名称或描述"
              clearable
              class="search-input"
              size="large"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            
            <div style="margin-left: auto; display: flex; gap: 8px;">
              <el-button type="primary" @click="showAddCategoryDialog" round>
                <el-icon><Plus /></el-icon>
                添加分类
              </el-button>
              <el-button type="primary" plain round @click="categoryViewMode = 'tree'">
                <el-icon><Grid /></el-icon>
                树形视图
              </el-button>
              <el-button type="primary" plain round @click="categoryViewMode = 'table'">
                <el-icon><List /></el-icon>
                列表视图
              </el-button>
              <el-button type="primary" @click="handleRefreshCategories" round>
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </div>
          

          
          <!-- 分类树形视图 -->
          <el-card v-if="categoryViewMode === 'tree'" class="category-tree-card" shadow="hover">
            <el-tree
              :data="categoryTreeData"
              :props="categoryTreeProps"
              node-key="id"
              :expand-on-click-node="false"
              :default-expand-all="true"
            >
              <template #default="{ node, data }">
                <div class="tree-node-content">
                  <div class="node-main">
                    <el-icon class="node-icon"><Collection /></el-icon>
                    <span class="node-name">{{ data.name }}</span>
                  </div>
                  <div class="node-meta">
                    <span class="node-count">{{ data.productCount || 0 }} 个商品</span>
                    <el-tag :type="data.status === 1 ? 'success' : 'danger'" size="small">
                      {{ data.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </div>
                  <div class="node-actions">
                    <el-button 
                      type="primary" 
                      size="small" 
                      @click="showEditCategoryDialog(data)"
                      circle
                      title="编辑"
                    >
                      <el-icon><Edit /></el-icon>
                    </el-button>
                    <el-button 
                      :type="data.status === 1 ? 'warning' : 'success'" 
                      size="small" 
                      @click="toggleCategoryStatus(data)"
                      circle
                      :title="data.status === 1 ? '禁用' : '启用'"
                    >
                      <el-icon><SwitchButton /></el-icon>
                    </el-button>
                    <el-button 
                      type="danger" 
                      size="small" 
                      @click="deleteCategory(data.id)"
                      circle
                      title="删除"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
              </template>
            </el-tree>
          </el-card>
          
          <!-- 分类列表视图 -->
          <el-table v-else :data="categories" style="width: 100%" stripe>
            <el-table-column prop="name" label="分类名称" min-width="180">
              <template #default="scope">
                <div class="category-item">
                  <el-icon class="category-icon-small"><Collection /></el-icon>
                  <span class="category-name">{{ scope.row.name }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="分类描述" min-width="250" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="180" />
            <el-table-column label="操作" min-width="180">
              <template #default="scope">
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="showEditCategoryDialog(scope.row)"
                  circle
                  title="编辑"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button 
                  :type="scope.row.status === 1 ? 'warning' : 'success'" 
                  size="small" 
                  @click="toggleCategoryStatus(scope.row)"
                  circle
                  :title="scope.row.status === 1 ? '禁用' : '启用'"
                >
                  <el-icon><SwitchButton /></el-icon>
                </el-button>
                <el-button 
                  type="danger" 
                  size="small" 
                  @click="deleteCategory(scope.row.id)"
                  circle
                  title="删除"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 添加分类对话框 -->
          <el-dialog
            v-model="addCategoryDialogVisible"
            title="添加分类"
            width="500px"
          >
            <el-form :model="newCategory" :rules="categoryRules" ref="addCategoryForm">
              <el-form-item label="分类名称" prop="name">
                <el-input v-model="newCategory.name" placeholder="请输入分类名称" />
              </el-form-item>
              <el-form-item label="分类描述" prop="description">
                <el-input v-model="newCategory.description" type="textarea" placeholder="请输入分类描述" />
              </el-form-item>
              <el-form-item label="父分类">
                <el-select v-model="newCategory.parentId" placeholder="请选择父分类">
                  <el-option label="无父分类" value=""></el-option>
                  <el-option 
                    v-for="category in categories" 
                    :key="category.id" 
                    :label="category.name" 
                    :value="category.id"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="排序">
                <el-input-number v-model="newCategory.sort" :min="0" />
              </el-form-item>
              <el-form-item label="状态">
                <el-switch v-model="newCategory.status" :active-value="1" :inactive-value="0" />
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="addCategoryDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="addCategory">确认</el-button>
              </span>
            </template>
          </el-dialog>
          
          <!-- 编辑分类对话框 -->
          <el-dialog
            v-model="editCategoryDialogVisible"
            title="编辑分类"
            width="500px"
          >
            <el-form :model="editingCategory" :rules="categoryRules" ref="editCategoryForm">
              <el-form-item label="分类名称" prop="name">
                <el-input v-model="editingCategory.name" placeholder="请输入分类名称" />
              </el-form-item>
              <el-form-item label="分类描述" prop="description">
                <el-input v-model="editingCategory.description" type="textarea" placeholder="请输入分类描述" />
              </el-form-item>
              <el-form-item label="父分类">
                <el-select v-model="editingCategory.parentId" placeholder="请选择父分类">
                  <el-option label="无父分类" value=""></el-option>
                  <!-- 禁用自身及其所有子分类作为父分类 -->
                  <el-option 
                    v-for="category in categories" 
                    :key="category.id" 
                    :label="category.name" 
                    :value="category.id"
                    :disabled="getDisabledCategoryIds(editingCategory.id).includes(category.id)"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="排序">
                <el-input-number v-model="editingCategory.sort" :min="0" />
              </el-form-item>
              <el-form-item label="状态">
                <el-switch v-model="editingCategory.status" :active-value="1" :inactive-value="0" />
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="editCategoryDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="updateCategory">确认</el-button>
              </span>
            </template>
          </el-dialog>
        </div>
        
        <!-- 系统设置 -->
        <div v-else-if="activeMenu === 'settings'">
          <div class="page-header">
            <h2>系统设置</h2>
            <p>配置平台参数，优化系统性能，管理权限和分类</p>
          </div>
          
          <!-- 系统设置标签页 -->
          <div class="settings-tabs">
            <el-tabs v-model="activeSettingTab" type="card" class="system-settings-tabs">
              <!-- 基本设置 -->
              <el-tab-pane label="基本设置" name="basic">
                <div class="settings-card">
                  <h3 class="settings-section-title">平台基本信息</h3>
                  <p class="settings-section-desc">配置平台的基本信息，包括名称、描述、联系方式等</p>
                  <el-form :model="settingsForm" :rules="settingsRules" ref="settingsFormRef" label-width="150px" class="settings-form">
                    <el-card class="form-card" shadow="hover" border-radius="12px">
                      <template #header>
                        <div class="card-header">
                          <span class="card-title">平台信息</span>
                        </div>
                      </template>
                      <el-form-item label="平台名称" prop="platformName">
                        <el-input v-model="settingsForm.platformName" placeholder="请输入平台名称" size="large" />
                      </el-form-item>
                      <el-form-item label="平台描述" prop="platformDescription">
                        <el-input v-model="settingsForm.platformDescription" type="textarea" placeholder="请输入平台描述" :rows="4" size="large" />
                      </el-form-item>
                      <el-form-item label="联系邮箱" prop="contactEmail">
                        <el-input v-model="settingsForm.contactEmail" placeholder="请输入联系邮箱" size="large" />
                      </el-form-item>
                      <el-form-item label="联系电话" prop="contactPhone">
                        <el-input v-model="settingsForm.contactPhone" placeholder="请输入联系电话" size="large" />
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="saveSettings" round>
                          <el-icon><Check /></el-icon>
                          保存设置
                        </el-button>
                      </el-form-item>
                    </el-card>
                    
                    <el-card class="form-card" shadow="hover" border-radius="12px">
                      <template #header>
                        <div class="card-header">
                          <span class="card-title">系统配置</span>
                        </div>
                      </template>
                      <el-form-item label="商品审核开关">
                        <el-switch v-model="settingsForm.productReviewEnabled" size="large" />
                      </el-form-item>
                      <el-form-item label="新用户审核开关">
                        <el-switch v-model="settingsForm.newUserReviewEnabled" size="large" />
                      </el-form-item>
                      <el-form-item label="默认商品分类">
                        <el-select v-model="settingsForm.defaultCategory" placeholder="请选择默认商品分类" size="large">
                          <el-option label="数码产品" value="1" />
                          <el-option label="图书文具" value="2" />
                          <el-option label="服装鞋帽" value="3" />
                        </el-select>
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="saveSettings" round>
                          <el-icon><Check /></el-icon>
                          保存设置
                        </el-button>
                      </el-form-item>
                    </el-card>
                  </el-form>
                </div>
              </el-tab-pane>
              
              <!-- 分类管理 -->
              <el-tab-pane label="分类管理" name="categories">
                <div class="settings-card">
                  <h3 class="settings-section-title">分类管理</h3>
                  <p class="settings-section-desc">管理商品分类，支持拖拽调整顺序和层级</p>
                  <div class="category-management">
                    <el-card class="form-card" shadow="hover">
                      <template #header>
                        <div class="card-header">
                          <span class="card-title">分类树形结构</span>
                          <div class="card-actions">
                            <el-button type="primary" :icon="Plus" size="large" @click="showAddCategoryDialog">添加分类</el-button>
                          </div>
                        </div>
                      </template>
                      <div class="category-tree-container">
                        <el-tree
                          :data="categoryTreeData"
                          :props="categoryTreeProps"
                          node-key="id"
                          :default-expand-all="true"
                          :expand-on-click-node="false"
                          draggable
                          :allow-drop="allowDrop"
                          @node-drop="handleNodeDrop"
                          class="custom-category-tree"
                        >
                          <template #default="{ node, data }">
                            <div class="tree-node-content">
                              <el-icon class="node-drag-icon"><Rank /></el-icon>
                              <div class="node-main">
                                <el-icon class="node-icon"><Collection /></el-icon>
                                <span class="node-name">{{ node.label }}</span>
                              </div>
                              <div class="node-meta">
                                <span class="node-count">{{ data.productCount || 0 }} 个商品</span>
                                <el-tag :type="data.status === 1 ? 'success' : 'danger'" size="small">
                                  {{ data.status === 1 ? '启用' : '禁用' }}
                                </el-tag>
                              </div>
                              <div class="node-actions">
                                <el-button 
                                  type="primary" 
                                  size="small" 
                                  @click="showEditCategoryDialog(data)"
                                  circle
                                >
                                  <el-icon><Edit /></el-icon>
                                </el-button>
                                <el-button 
                                  :type="data.status === 1 ? 'warning' : 'success'" 
                                  size="small" 
                                  @click="toggleCategoryStatus(data)"
                                  circle
                                >
                                  <el-icon><SwitchButton /></el-icon>
                                </el-button>
                                <el-button 
                                  type="danger" 
                                  size="small" 
                                  @click="deleteCategory(data.id)"
                                  circle
                                >
                                  <el-icon><Delete /></el-icon>
                                </el-button>
                              </div>
                            </div>
                          </template>
                        </el-tree>
                      </div>
                    </el-card>
                    
                    <!-- 添加分类对话框 -->
                    <el-dialog
                      v-model="addCategoryDialogVisible"
                      title="添加分类"
                      width="500px"
                    >
                      <el-form :model="newCategory" :rules="categoryRules" ref="addCategoryForm">
                        <el-form-item label="分类名称" prop="name">
                          <el-input v-model="newCategory.name" placeholder="请输入分类名称" />
                        </el-form-item>
                        <el-form-item label="分类描述" prop="description">
                          <el-input v-model="newCategory.description" type="textarea" placeholder="请输入分类描述" />
                        </el-form-item>
                        <el-form-item label="父分类">
                          <el-select v-model="newCategory.parentId" placeholder="请选择父分类">
                            <el-option label="无父分类" value=""></el-option>
                            <el-option 
                              v-for="category in categories" 
                              :key="category.id" 
                              :label="category.name" 
                              :value="category.id"
                            ></el-option>
                          </el-select>
                        </el-form-item>
                        <el-form-item label="排序">
                          <el-input-number v-model="newCategory.sort" :min="0" />
                        </el-form-item>
                        <el-form-item label="状态">
                          <el-switch v-model="newCategory.status" :active-value="1" :inactive-value="0" />
                        </el-form-item>
                      </el-form>
                      <template #footer>
                        <span class="dialog-footer">
                          <el-button @click="addCategoryDialogVisible = false">取消</el-button>
                          <el-button type="primary" @click="addCategory">确认</el-button>
                        </span>
                      </template>
                    </el-dialog>
                    
                    <!-- 编辑分类对话框 -->
                    <el-dialog
                      v-model="editCategoryDialogVisible"
                      title="编辑分类"
                      width="500px"
                    >
                      <el-form :model="editingCategory" :rules="categoryRules" ref="editCategoryForm">
                        <el-form-item label="分类名称" prop="name">
                          <el-input v-model="editingCategory.name" placeholder="请输入分类名称" />
                        </el-form-item>
                        <el-form-item label="分类描述" prop="description">
                          <el-input v-model="editingCategory.description" type="textarea" placeholder="请输入分类描述" />
                        </el-form-item>
                        <el-form-item label="父分类">
                          <el-select v-model="editingCategory.parentId" placeholder="请选择父分类">
                            <el-option label="无父分类" value=""></el-option>
                            <el-option 
                              v-for="category in categories" 
                              :key="category.id" 
                              :label="category.name" 
                              :value="category.id"
                              :disabled="isSubCategory(category.id, editingCategory.id)"
                            ></el-option>
                          </el-select>
                        </el-form-item>
                        <el-form-item label="排序">
                          <el-input-number v-model="editingCategory.sort" :min="0" />
                        </el-form-item>
                        <el-form-item label="状态">
                          <el-switch v-model="editingCategory.status" :active-value="1" :inactive-value="0" />
                        </el-form-item>
                      </el-form>
                      <template #footer>
                        <span class="dialog-footer">
                          <el-button @click="editCategoryDialogVisible = false">取消</el-button>
                          <el-button type="primary" @click="updateCategory">确认</el-button>
                        </span>
                      </template>
                    </el-dialog>
                  </div>
                </div>
              </el-tab-pane>
              
              <!-- 权限管理 -->
              <el-tab-pane label="权限管理" name="permissions">
                <div class="settings-card">
                  <h3 class="settings-section-title">权限管理</h3>
                  <p class="settings-section-desc">管理系统角色和权限分配</p>
                  <div class="permission-management">
                    <el-card class="form-card" shadow="hover">
                      <template #header>
                        <div class="card-header">
                          <span class="card-title">角色管理</span>
                          <div class="card-actions">
                            <el-button type="primary" :icon="Plus" size="large" @click="showAddRoleDialog">添加角色</el-button>
                          </div>
                        </div>
                      </template>
                      <el-table :data="roles" style="width: 100%" stripe class="roles-table">
                        <el-table-column prop="id" label="ID" width="80" />
                        <el-table-column prop="name" label="角色名称" />
                        <el-table-column prop="description" label="角色描述" min-width="200" />
                        <el-table-column prop="status" label="状态" width="100">
                          <template #default="scope">
                            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                              {{ scope.row.status === 1 ? '启用' : '禁用' }}
                            </el-tag>
                          </template>
                        </el-table-column>
                        <el-table-column label="操作" width="120" align="center">
                          <template #default="scope">
                            <el-button type="primary" size="small" @click="editRole(scope.row)" circle style="margin-right: 4px;" title="编辑">
                              <el-icon><Edit /></el-icon>
                            </el-button>
                            <el-button type="danger" size="small" @click="deleteRole(scope.row.id)" circle title="删除">
                              <el-icon><Delete /></el-icon>
                            </el-button>
                          </template>
                        </el-table-column>
                      </el-table>
                    </el-card>
                    
                    <el-card class="form-card" shadow="hover" v-if="selectedRole">
                      <template #header>
                        <div class="card-header">
                          <span class="card-title">权限分配 - {{ selectedRole.name }}</span>
                        </div>
                      </template>
                      <div class="permission-assignment">
                        <el-checkbox-group v-model="selectedPermissions" class="permission-checkboxes">
                          <el-checkbox v-for="permission in permissions" :key="permission.id" :label="permission.id" class="permission-checkbox-item">
                            <div class="permission-item">
                              <span class="permission-name">{{ permission.name }}</span>
                              <span class="permission-desc">{{ permission.description }}</span>
                            </div>
                          </el-checkbox>
                        </el-checkbox-group>
                      </div>
                    </el-card>
                  </div>
                </div>
              </el-tab-pane>
              
              <!-- 系统日志 -->
              <el-tab-pane label="系统日志" name="logs">
                <div class="settings-card">
                  <h3 class="settings-section-title">系统日志</h3>
                  <p class="settings-section-desc">查看系统操作日志和错误日志</p>
                  <div class="logs-management">
                    <el-card class="form-card" shadow="hover">
                      <template #header>
                        <div class="card-header">
                          <span class="card-title">日志查询</span>
                        </div>
                      </template>
                      <div class="logs-filters">
                        <el-input
                          v-model="logSearchQuery"
                          placeholder="搜索日志内容"
                          clearable
                          class="log-search-input"
                          size="large"
                        >
                          <template #prefix>
                            <el-icon><Search /></el-icon>
                          </template>
                        </el-input>
                        <el-select v-model="logTypeFilter" placeholder="日志类型" clearable size="large" @change="searchLogs">
                          <el-option label="全部" value="" />
                          <el-option label="操作日志" value="operation" />
                          <el-option label="错误日志" value="error" />
                          <el-option label="系统日志" value="system" />
                        </el-select>
                        <el-date-picker
                          v-model="logDateRange"
                          type="daterange"
                          range-separator="至"
                          start-placeholder="开始日期"
                          end-placeholder="结束日期"
                          format="YYYY-MM-DD HH:mm:ss"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          size="large"
                          @change="searchLogs"
                        ></el-date-picker>
                        <el-button type="primary" :icon="Search" size="large" @click="searchLogs">查询</el-button>
                      </div>
                      <el-table :data="logs" style="width: 100%" stripe class="logs-table" v-loading="logLoading">
                        <el-table-column prop="id" label="ID" width="80" />
                        <el-table-column prop="logType" label="类型" width="120">
                          <template #default="scope">
                            <el-tag :type="getLogTypeTagType(scope.row.logType)">
                              {{ getLogTypeName(scope.row.logType) }}
                            </el-tag>
                          </template>
                        </el-table-column>
                        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
                        <el-table-column prop="userName" label="操作用户" width="120" />
                        <el-table-column prop="createdAt" label="创建时间" width="180" />
                        <el-table-column prop="ip" label="IP地址" width="120" show-overflow-tooltip />
                      </el-table>
                      <div class="logs-pagination">
                        <el-pagination
                          v-model:current-page="logPage"
                          v-model:page-size="logPageSize"
                          :total="logTotal"
                          :page-sizes="[10, 20, 50, 100]"
                          layout="total, sizes, prev, pager, next, jumper"
                          @size-change="handleLogSizeChange"
                          @current-change="handleLogCurrentChange"
                          size="large"
                        ></el-pagination>
                      </div>
                    </el-card>
                  </div>
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>
          
          <!-- 保存按钮 -->
          <div class="settings-save-section">
            <el-button type="primary" size="large" @click="saveSettings" :icon="Check" class="save-button">
              保存设置
            </el-button>
            <el-button type="default" size="large" @click="resetSettings" :icon="Refresh" class="reset-button">
              重置
            </el-button>
          </div>
        </div>
        
        <!-- 商品管理页面 -->
        <div v-else-if="activeMenu === 'product-management'">
          <div class="page-header">
            <h2>商品管理</h2>
            <p>管理所有商品，包括添加、编辑、删除商品</p>
          </div>
          
          <!-- 统计卡片 -->
          <div class="stats-cards">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-info">
                  <div class="stat-number">{{ allProducts.length }}</div>
                  <div class="stat-label">全部商品</div>
                </div>
                <div class="stat-icon goods-icon">
                  <Goods /></div>
              </div>
              <div class="stat-change">
                <el-icon class="trend-up"><ArrowUp /></el-icon>
                <span class="change-text">共 {{ allProducts.length }} 件商品</span>
              </div>
            </el-card>
          </div>
          
          <!-- 搜索和筛选 -->
          <div class="search-filter">
            <el-input
              v-model="productManagementSearchQuery"
              placeholder="搜索商品名称或描述"
              clearable
              class="search-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            
            <el-select v-model="productManagementCategoryFilter" placeholder="全部分类" clearable>
              <el-option label="全部分类" value="" />
              <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
            </el-select>
            
            <el-select v-model="productManagementStatusFilter" placeholder="商品状态" clearable>
              <el-option label="全部" value="" />
              <el-option label="待审核" value="0" />
              <el-option label="已通过" value="1" />
              <el-option label="已拒绝" value="-1" />
            </el-select>
            
            <el-button type="primary" @click="showAddProductDialog">
              <el-icon><Plus /></el-icon>
              添加商品
            </el-button>
            <el-button type="default" @click="loadAllProducts">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
          
          <!-- 视图切换和批量操作 -->
          <div class="product-management-header">
            <div class="view-toggle">
              <el-radio-group v-model="productViewMode" size="large" @change="handleViewModeChange">
                <el-radio-button value="table" :icon="Grid">
                  表格视图
                </el-radio-button>
                <el-radio-button value="card" :icon="List">
                  卡片视图
                </el-radio-button>
              </el-radio-group>
            </div>
            
            <!-- 批量操作区域 -->
            <div class="batch-operations" v-if="selectedProductManagementIds.length > 0">
              <span class="selected-count">{{ selectedProductManagementIds.length }} 个商品已选择</span>
              <el-button type="primary" size="default" @click="handleBatchApproval">
                <el-icon><Check /></el-icon>
                批量通过
              </el-button>
              <el-button type="warning" size="default" @click="handleBatchRejection">
                <el-icon><Close /></el-icon>
                批量拒绝
              </el-button>
              <el-button type="danger" size="default" @click="handleBatchDelete">
                <el-icon><Delete /></el-icon>
                批量删除
              </el-button>
              <el-button type="default" size="default" @click="selectedProductManagementIds = []">
                取消选择
              </el-button>
            </div>
          </div>
          
          <!-- 商品列表 - 表格视图 -->
          <el-card class="product-management-card" shadow="hover" v-if="productViewMode === 'table'">
            <el-table 
              :data="filteredProductManagementList" 
              style="width: 100%" 
              stripe
              :row-class-name="tableRowClassName"
              highlight-current-row
              @selection-change="handleProductManagementSelectionChange"
            >
              <el-table-column type="selection" width="60" />
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="image" label="图片" width="120" align="center">
                <template #default="scope">
                  <el-image
                    v-if="scope.row.image"
                    :src="scope.row.image"
                    :alt="scope.row.name"
                    fit="cover"
                    style="width: 60px; height: 60px; border-radius: 8px; cursor: pointer;"
                    @click="showProductQuickPreview(scope.row)"
                    preview-teleported
                    :preview-src-list="[scope.row.image]"
                  >
                    <template #error>
                      <div class="product-no-image-small">
                        <el-icon><Goods /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <div v-else class="product-no-image-small" @click="showProductQuickPreview(scope.row)">
                    <el-icon><Goods /></el-icon>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="商品名称" min-width="220" show-overflow-tooltip>
                <template #default="scope">
                  <span class="product-name-link" @click="showProductQuickPreview(scope.row)">{{ scope.row.name }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="price" label="价格" width="100" align="center">
                <template #default="scope">
                  <span class="price-text">¥{{ scope.row.price }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="categoryName" label="分类" width="120" align="center" show-overflow-tooltip />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag 
                    :class="['status-tag', `status-${scope.row.status === 1 ? 'approved' : scope.row.status === -1 ? 'rejected' : 'pending'}`]"
                    :type="scope.row.status === 1 ? 'success' : scope.row.status === -1 ? 'danger' : 'warning'"
                    size="small"
                    effect="dark"
                  >
                    {{ scope.row.status === 1 ? '已通过' : scope.row.status === -1 ? '已拒绝' : '待审核' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="160" align="center" />
              <el-table-column label="操作" min-width="180" align="center">
                <template #default="scope">
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="showProductDetail(scope.row.id)"
                    :icon="View"
                    circle
                    style="margin-right: 6px;"
                    title="查看详情"
                  >
                  </el-button>
                  <el-button 
                    type="warning" 
                    size="small" 
                    @click="showEditProductDialog(scope.row)"
                    :icon="Edit"
                    circle
                    style="margin-right: 6px;"
                    title="编辑"
                  >
                  </el-button>
                  <el-button 
                    :type="scope.row.status === 1 ? 'warning' : 'success'" 
                    size="small" 
                    @click="toggleProductStatus(scope.row)"
                    :icon="scope.row.status === 1 ? Close : Check"
                    circle
                    style="margin-right: 6px;"
                    :title="scope.row.status === 1 ? '下架' : '上架'"
                  >
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="handleDeleteProduct(scope.row.id)"
                    :icon="Delete"
                    circle
                    title="删除"
                  >
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="productManagementCurrentPage"
                v-model:page-size="productManagementPageSize"
                :page-sizes="[10, 20, 50, 100]"
                :total="filteredProductManagementList.length"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleProductManagementSizeChange"
                @current-change="handleProductManagementCurrentChange"
                class="custom-pagination"
              />
            </div>
          </el-card>
          
          <!-- 商品列表 - 卡片视图 -->
          <div class="product-cards" v-else>
            <el-card 
              v-for="product in filteredProductManagementList" 
              :key="product.id"
              class="product-card"
              shadow="hover"
            >
              <template #header>
                <div class="product-card-header">
                  <div class="product-status">
                    <el-tag 
                      :class="['status-tag', `status-${product.status === 1 ? 'approved' : product.status === -1 ? 'rejected' : 'pending'}`]"
                      :type="product.status === 1 ? 'success' : product.status === -1 ? 'danger' : 'warning'"
                      size="large"
                      effect="dark"
                    >
                      <el-icon :class="{
                        'mr-1': true,
                        'status-icon': true
                      }">
                        <Check v-if="product.status === 1" />
                        <Close v-else-if="product.status === -1" />
                        <Clock v-else />
                      </el-icon>
                      {{ product.status === 1 ? '已通过' : product.status === -1 ? '已拒绝' : '待审核' }}
                    </el-tag>
                  </div>
                  <div class="product-checkbox">
                    <el-checkbox :model-value="selectedProductManagementIds.includes(product.id)" :label="product.id" @change="handleProductManagementCheckboxChange(product)"></el-checkbox>
                  </div>
                </div>
              </template>
              
              <div class="product-content">
                <div class="product-image-section">
                  <el-image
                    v-if="product.image"
                    :src="product.image.startsWith('http') ? product.image : product.image"
                    :alt="product.name"
                    class="product-card-image"
                    fit="cover"
                    preview-teleported
                    :zoom-rate="1.2"
                    :initial-index="0"
                    :preview-src-list="[product.image.startsWith('http') ? product.image : product.image]"
                    @click="showProductQuickPreview(product)"
                    @error="handleImageError($event, product)"
                  >
                    <template #error>
                      <div class="product-no-image">
                        <el-icon><Goods /></el-icon>
                        <span>图片加载失败</span>
                      </div>
                    </template>
                  </el-image>
                  <div v-else class="product-no-image" @click="showProductQuickPreview(product)">
                    <el-icon><Goods /></el-icon>
                    <span>无图片</span>
                  </div>
                </div>
                
                <div class="product-info-section">
                  <h3 class="product-title" @click="showProductQuickPreview(product)">{{ product.name }}</h3>
                  <p class="product-desc">{{ product.description }}</p>
                  
                  <div class="product-meta">
                    <div class="meta-item">
                      <el-icon><User /></el-icon>
                      <span>{{ product.userName || '未知用户' }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Collection /></el-icon>
                      <span>{{ product.categoryName || '无分类' }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Calendar /></el-icon>
                      <span>{{ product.createdAt }}</span>
                    </div>
                  </div>
                  
                  <div class="product-price">
                    <span class="price-text">¥{{ product.price }}</span>
                  </div>
                </div>
              </div>
              
              <template #footer>
                <div class="product-actions" style="display: flex; gap: 8px; justify-content: center; padding: 12px; background: #f8fafc; border-top: 1px solid #e2e8f0; margin: 0 -12px -12px; border-radius: 0 0 12px 12px; width: 100%; box-sizing: border-box;">
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="showProductDetail(product.id)"
                    :icon="View"
                    circle
                    style="flex: 1; max-width: 100px;"
                    title="查看详情"
                  >
                  </el-button>
                  <el-button 
                    type="warning" 
                    size="small" 
                    @click="showEditProductDialog(product)"
                    :icon="Edit"
                    circle
                    style="flex: 1; max-width: 100px;"
                    title="编辑"
                  >
                  </el-button>
                  <el-button 
                    :type="product.status === 1 ? 'warning' : 'success'" 
                    size="small" 
                    @click="toggleProductStatus(product)"
                    :icon="product.status === 1 ? Close : Check"
                    circle
                    style="flex: 1; max-width: 100px;"
                    :title="product.status === 1 ? '下架' : '上架'"
                  >
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="handleDeleteProduct(product.id)"
                    :icon="Delete"
                    circle
                    style="flex: 1; max-width: 100px;"
                    title="删除"
                  >
                  </el-button>
                </div>
              </template>
            </el-card>
          </div>
          
          <!-- 商品快速预览对话框 -->
          <el-dialog
            v-model="productQuickPreviewVisible"
            title="商品快速预览"
            width="800px"
          >
            <div class="quick-preview-content">
              <div class="preview-image-section">
                <el-image
                  v-if="currentPreviewProduct.image"
                  :src="currentPreviewProduct.image.startsWith('http') ? currentPreviewProduct.image : `/uploads${currentPreviewProduct.image}`"
                  :alt="currentPreviewProduct.name"
                  fit="contain"
                  style="width: 100%; height: 400px;"
                  @error="handleImageError($event, currentPreviewProduct)"
                ></el-image>
                <div v-else class="preview-no-image">
                  <el-icon><Goods /></el-icon>
                  <span>无商品图片</span>
                </div>
              </div>
              <div class="preview-info-section">
                <h2 class="preview-title">{{ currentPreviewProduct.name }}</h2>
                <div class="preview-price">¥{{ currentPreviewProduct.price }}</div>
                <div class="preview-meta">
                  <div class="meta-item">
                    <el-icon><Collection /></el-icon>
                    <span>{{ currentPreviewProduct.categoryName || '无分类' }}</span>
                  </div>
                  <div class="meta-item">
                    <el-icon><Calendar /></el-icon>
                    <span>{{ currentPreviewProduct.createdAt }}</span>
                  </div>
                  <div class="meta-item">
                    <el-icon><User /></el-icon>
                    <span>{{ currentPreviewProduct.userName || '未知用户' }}</span>
                  </div>
                </div>
                <div class="preview-status">
                  <el-tag :type="currentPreviewProduct.status === 1 ? 'success' : currentPreviewProduct.status === -1 ? 'danger' : 'warning'">
                    {{ currentPreviewProduct.status === 1 ? '已通过' : currentPreviewProduct.status === -1 ? '已拒绝' : '待审核' }}
                  </el-tag>
                </div>
                <div class="preview-description">
                  <h3>商品描述</h3>
                  <p>{{ currentPreviewProduct.description || '暂无描述' }}</p>
                </div>
              </div>
            </div>
            <template #footer>
              <div class="preview-actions">
                <el-button @click="productQuickPreviewVisible = false">关闭</el-button>
                <el-button type="primary" @click="showEditProductDialog(currentPreviewProduct)">编辑商品</el-button>
              </div>
            </template>
          </el-dialog>
          
          <!-- 添加商品对话框 -->
          <el-dialog
            v-model="addProductDialogVisible"
            title="添加商品"
            width="600px"
          >
            <el-form :model="newProduct" :rules="productRules" ref="addProductForm">
              <el-form-item label="商品图片">
                <el-upload
                  v-model:file-list="newProductImageList"
                  class="avatar-uploader"
                  action=""
                  :auto-upload="false"
                  :limit="5"
                  :on-change="handleNewProductImageChange"
                  :on-remove="handleNewProductImageRemove"
                  list-type="picture-card"
                >
                  <el-icon><Plus /></el-icon>
                  <template #tip>
                    <div class="el-upload__tip">最多上传5张图片，第一张将作为主图</div>
                  </template>
                </el-upload>
              </el-form-item>
              <el-form-item label="商品名称" prop="name">
                <el-input v-model="newProduct.name" placeholder="请输入商品名称" />
              </el-form-item>
              <el-form-item label="商品描述" prop="description">
                <el-input v-model="newProduct.description" type="textarea" placeholder="请输入商品描述" :rows="4" />
              </el-form-item>
              <el-form-item label="商品价格" prop="price">
                <el-input-number v-model="newProduct.price" :min="0" :step="0.01" placeholder="请输入商品价格" />
              </el-form-item>
              <el-form-item label="原价">
                <el-input-number v-model="newProduct.originalPrice" :min="0" :step="0.01" placeholder="请输入原价（可选）" />
              </el-form-item>
              <el-form-item label="商品分类" prop="categoryId">
                <el-select v-model="newProduct.categoryId" placeholder="请选择商品分类" style="width: 100%">
                  <el-option 
                    v-for="category in categories" 
                    :key="category.id" 
                    :label="category.name" 
                    :value="category.id"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="新旧程度" prop="newDegree">
                <el-select v-model="newProduct.newDegree" placeholder="请选择新旧程度" style="width: 100%">
                  <el-option label="全新" value="全新" />
                  <el-option label="九成新" value="九成新" />
                  <el-option label="八成新" value="八成新" />
                  <el-option label="七成新" value="七成新" />
                  <el-option label="六成新" value="六成新" />
                  <el-option label="五成新及以下" value="五成新及以下" />
                </el-select>
              </el-form-item>
              <el-form-item label="商品状态">
                <el-select v-model="newProduct.status" placeholder="请选择商品状态" style="width: 100%">
                  <el-option label="待审核" value="0" />
                  <el-option label="已通过" value="1" />
                  <el-option label="已拒绝" value="-1" />
                </el-select>
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="addProductDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="handleAddProduct">确认</el-button>
              </span>
            </template>
          </el-dialog>
          
          <!-- 编辑商品对话框 -->
          <el-dialog
            v-model="editProductDialogVisible"
            title="编辑商品"
            width="600px"
          >
            <el-form :model="editingProduct" :rules="productRules" ref="editProductForm">
              <el-form-item label="商品图片">
                <el-upload
                  v-model:file-list="editProductImageList"
                  class="avatar-uploader"
                  action=""
                  :auto-upload="false"
                  :limit="5"
                  :on-change="handleEditProductImageChange"
                  :on-remove="handleEditProductImageRemove"
                  list-type="picture-card"
                >
                  <el-icon><Plus /></el-icon>
                  <template #tip>
                    <div class="el-upload__tip">最多上传5张图片，第一张将作为主图</div>
                  </template>
                </el-upload>
              </el-form-item>
              <el-form-item label="商品名称" prop="name">
                <el-input v-model="editingProduct.name" placeholder="请输入商品名称" />
              </el-form-item>
              <el-form-item label="商品描述" prop="description">
                <el-input v-model="editingProduct.description" type="textarea" placeholder="请输入商品描述" :rows="4" />
              </el-form-item>
              <el-form-item label="商品价格" prop="price">
                <el-input-number v-model="editingProduct.price" :min="0" :step="0.01" placeholder="请输入商品价格" />
              </el-form-item>
              <el-form-item label="原价">
                <el-input-number v-model="editingProduct.originalPrice" :min="0" :step="0.01" placeholder="请输入原价（可选）" />
              </el-form-item>
              <el-form-item label="商品分类" prop="categoryId">
                <el-select v-model="editingProduct.categoryId" placeholder="请选择商品分类" style="width: 100%">
                  <el-option 
                    v-for="category in categories" 
                    :key="category.id" 
                    :label="category.name" 
                    :value="category.id"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="新旧程度" prop="newDegree">
                <el-select v-model="editingProduct.newDegree" placeholder="请选择新旧程度" style="width: 100%">
                  <el-option label="全新" value="全新" />
                  <el-option label="九成新" value="九成新" />
                  <el-option label="八成新" value="八成新" />
                  <el-option label="七成新" value="七成新" />
                  <el-option label="六成新" value="六成新" />
                  <el-option label="五成新及以下" value="五成新及以下" />
                </el-select>
              </el-form-item>
              <el-form-item label="商品状态">
                <el-select v-model="editingProduct.status" placeholder="请选择商品状态" style="width: 100%">
                  <el-option label="待审核" value="0" />
                  <el-option label="已通过" value="1" />
                  <el-option label="已拒绝" value="-1" />
                </el-select>
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="editProductDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="handleEditProduct">确认</el-button>
              </span>
            </template>
          </el-dialog>
        </div>
        
        <!-- 添加分类对话框 -->
        <el-dialog
          v-model="addCategoryDialogVisible"
          title="添加分类"
          width="500px"
        >
          <el-form :model="newCategory" :rules="categoryRules" ref="addCategoryForm">
            <el-form-item label="分类名称" prop="name">
              <el-input v-model="newCategory.name" placeholder="请输入分类名称" />
            </el-form-item>
            <el-form-item label="分类描述" prop="description">
              <el-input v-model="newCategory.description" type="textarea" placeholder="请输入分类描述" />
            </el-form-item>
            <el-form-item label="父分类">
              <el-select v-model="newCategory.parentId" placeholder="请选择父分类">
                <el-option label="无父分类" value=""></el-option>
                <el-option 
                  v-for="category in categories" 
                  :key="category.id" 
                  :label="category.name" 
                  :value="category.id"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="newCategory.sort" :min="0" />
            </el-form-item>
            <el-form-item label="状态">
              <el-switch v-model="newCategory.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="addCategoryDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="addCategory">确认</el-button>
            </span>
          </template>
        </el-dialog>
        
        <!-- 编辑分类对话框 -->
        <el-dialog
          v-model="editCategoryDialogVisible"
          title="编辑分类"
          width="500px"
        >
          <el-form :model="editingCategory" :rules="categoryRules" ref="editCategoryForm">
            <el-form-item label="分类名称" prop="name">
              <el-input v-model="editingCategory.name" placeholder="请输入分类名称" />
            </el-form-item>
            <el-form-item label="分类描述" prop="description">
              <el-input v-model="editingCategory.description" type="textarea" placeholder="请输入分类描述" />
            </el-form-item>
            <el-form-item label="父分类">
              <el-select v-model="editingCategory.parentId" placeholder="请选择父分类">
                <el-option label="无父分类" value=""></el-option>
                <el-option 
                  v-for="category in categories" 
                  :key="category.id" 
                  :label="category.name" 
                  :value="category.id"
                  :disabled="isSubCategory(category.id, editingCategory.id)"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="editingCategory.sort" :min="0" />
            </el-form-item>
            <el-form-item label="状态">
              <el-switch v-model="editingCategory.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="editCategoryDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="updateCategory">确认</el-button>
            </span>
          </template>
        </el-dialog>
        
        <!-- 商品详情对话框 -->
        <el-dialog
          v-model="productDetailDialogVisible"
          title="商品详情"
          width="600px"
        >
          <el-descriptions :column="1" border>
            <el-descriptions-item label="商品名称">{{ currentProductDetail.name }}</el-descriptions-item>
            <el-descriptions-item label="商品描述">{{ currentProductDetail.description }}</el-descriptions-item>
            <el-descriptions-item label="商品价格">{{ currentProductDetail.price }}元</el-descriptions-item>
            <el-descriptions-item label="原价">{{ currentProductDetail.originalPrice ? currentProductDetail.originalPrice + '元' : '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="商品分类">{{ currentProductDetail.categoryName }}</el-descriptions-item>
            <el-descriptions-item label="新旧程度">{{ currentProductDetail.newDegree || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="商品状态">
              <el-tag v-if="currentProductDetail.status === 1" type="success">已通过</el-tag>
              <el-tag v-else-if="currentProductDetail.status === 2" type="danger">已拒绝</el-tag>
              <el-tag v-else type="warning">待审核</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="商品图片">
              <el-image
                v-if="currentProductDetail.image"
                :src="currentProductDetail.image"
                fit="contain"
                style="width: 100%; height: 200px;"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon class="el-icon--error"><Warning /></el-icon>
                    <span>图片加载失败</span>
                  </div>
                </template>
              </el-image>
              <span v-else>无图片</span>
            </el-descriptions-item>
          </el-descriptions>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="productDetailDialogVisible = false">关闭</el-button>
            </span>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as XLSX from 'xlsx'
import { 
  User, Goods, Collection, Plus, ArrowUp, CircleCheck, CircleClose, 
  ArrowUpBold, Clock, Check, Close, Search, View, Edit, SwitchButton,
  Delete, Refresh, Grid, List, HomeFilled, Money, Setting, Document,
  Warning, ChatDotRound, Calendar, Key, Rank, Download
} from '@element-plus/icons-vue'
import * as adminApi from '../api/admin'
import { useProductStore } from '../stores/product'

// 产品状态管理
const productStore = useProductStore()

// 检查一个分类是否是另一个分类的子分类
const isSubCategory = (parentId, childId) => {
  // 找到父分类
  const parent = categories.value.find(cat => cat.id === parentId)
  if (!parent) return false
  if (parent.id === childId) return true
  
  // 递归检查所有子分类
  for (const category of categories.value) {
    if (category.parentId === parent.id && isSubCategory(category.id, childId)) {
      return true
    }
  }
  return false
}

// 计算编辑时应该禁用的分类ID
const getDisabledCategoryIds = (currentId) => {
  const disabledIds = [currentId]
  
  // 递归获取所有子分类ID
  const addChildrenIds = (parentId) => {
    for (const category of categories.value) {
      if (category.parentId === parentId) {
        disabledIds.push(category.id)
        addChildrenIds(category.id)
      }
    }
  }
  
  addChildrenIds(currentId)
  return disabledIds
}

// 当前激活的菜单
const activeMenu = ref('users')

// 用户数据
const users = ref([])

// 用户统计数据
const userStats = ref({
  totalUsers: 0,
  todayNewUsers: 0,
  activeUsers: 0,
  disabledUsers: 0
})

// 商品数据
const pendingProducts = ref([])
const approvedProducts = ref([])
const rejectedProducts = ref([])
const allProducts = ref([])
const activeProductTab = ref('pending')

// 商品统计数据
const productStats = ref({
  pending: 0,
  approved: 0,
  rejected: 0,
  total: 0
})

// 分类数据
const categories = ref([])

// 分类统计数据
const categoryStats = ref({
  total: 0,
  productTotal: 0,
  enabled: 0,
  disabled: 0
})

// 搜索和筛选变量
const searchQuery = ref('')
const userStatusFilter = ref(null)
const userRoleFilter = ref(null)
const productSearchQuery = ref('')
const productCategoryFilter = ref('')
const productStatusFilter = ref('')
const categorySearchQuery = ref('')

// 多选相关变量
const selectedUsers = ref([])
const selectedProducts = ref([])
const selectedProductIds = ref([])

// 活动标签页
const activityTab = ref('all')

// 关键指标数据
const metrics = ref([])
const metricsChart = ref(null)
let chartInstance = null

// 最近活动数据
const recentActivities = ref([])

// 分类视图模式
const categoryViewMode = ref('tree')

// 分类树数据
const categoryTreeData = ref([])

// 分类树配置
const categoryTreeProps = {
  children: 'children',
  label: 'name'
}

// 处理商品复选框变化
const handleProductCheckboxChange = () => {
  // 根据选中的ID更新selectedProducts数组
  selectedProducts.value = filteredProducts.value.filter(product => {
    return selectedProductIds.value.includes(product.id)
  })
}

// 处理图片加载失败
const handleImageError = (event, product) => {
  console.log('Image load error for product:', product.id, 'image:', product.image)
  // 可以在这里添加额外的错误处理逻辑，比如记录日志、替换为默认图片等
}

// 过滤后的商品列表（根据当前标签页）
const filteredProducts = computed(() => {
  switch (activeProductTab.value) {
    case 'pending':
      return pendingProducts.value
    case 'approved':
      return approvedProducts.value
    case 'rejected':
      return rejectedProducts.value
    case 'all':
      return allProducts.value
    default:
      return pendingProducts.value
  }
})

// 处理商品标签页切换
const handleProductTabChange = (tabName) => {
  activeProductTab.value = tabName
  selectedProducts.value = []
  selectedProductIds.value = []
  
  // 根据标签页加载对应数据
  if (tabName === 'pending' && pendingProducts.value.length === 0) {
    loadPendingProducts()
  } else if (tabName === 'approved' && approvedProducts.value.length === 0) {
    loadApprovedProducts()
  } else if (tabName === 'rejected' && rejectedProducts.value.length === 0) {
    loadRejectedProducts()
  } else if (tabName === 'all' && allProducts.value.length === 0) {
    loadAllProducts()
  }
}

// 转换分类数据为树形结构
const convertCategoriesToTree = (categories) => {
  const categoryMap = {};
  const rootCategories = [];
  
  // 首先构建分类映射表
  categories.forEach(category => {
    categoryMap[category.id] = { ...category, children: [] };
  });
  
  // 然后构建树形结构
  categories.forEach(category => {
    if (!category.parentId) {
      // 根分类
      rootCategories.push(categoryMap[category.id]);
    } else {
      // 子分类，添加到父分类的children数组中
      if (categoryMap[category.parentId]) {
        categoryMap[category.parentId].children.push(categoryMap[category.id]);
      }
    }
  });
  
  return rootCategories;
}

// 用户详情对话框
const userDetailDialogVisible = ref(false)
// 编辑用户对话框
const editUserDialogVisible = ref(false)
// 新增用户对话框
const addUserDialogVisible = ref(false)

// 用户表单验证规则
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 新增用户表单数据
const newUser = ref({
  username: '',
  email: '',
  phone: '',
  role: 'USER',
  status: 1
})

// 商品详情对话框
const productDetailDialogVisible = ref(false)

// 当前商品详情
const currentProductDetail = reactive({
  id: null,
  name: '',
  description: '',
  price: 0,
  image: '',
  newDegree: '',
  category: {
    id: null,
    name: ''
  },
  categoryName: '',
  status: 0
})

// 当前用户详情
const currentUserDetail = reactive({
  id: null,
  username: '',
  email: '',
  phone: '',
  role: '',
  status: 1,
  createdAt: '',
  updatedAt: ''
})

// 用户详情抽屉
const userDetailDrawerVisible = ref(false)
const selectedUser = ref(null)

// 编辑用户表单数据
const editingUser = reactive({
  id: null,
  username: '',
  email: '',
  phone: '',
  role: 'USER',
  status: 1
})



// 表单引用
const editUserForm = ref(null)
const addUserForm = ref(null)

// 添加分类对话框
const addCategoryDialogVisible = ref(false)
// 编辑分类对话框
const editCategoryDialogVisible = ref(false)

// 添加分类表单数据
const newCategory = reactive({
  name: '',
  description: '',
  parentId: '',
  sort: 0,
  status: 1
})

// 编辑分类表单数据
const editingCategory = reactive({
  id: null,
  name: '',
  description: '',
  parentId: '',
  sort: 0,
  status: 1
})

// 分类表单验证规则
const categoryRules = reactive({
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 30, message: '分类名称长度在 2 到 30 个字符', trigger: 'blur' }
  ]
})

// 表单引用
const addCategoryForm = ref(null)
const editCategoryForm = ref(null)

// 商品管理相关变量
// 搜索和筛选变量
const productManagementSearchQuery = ref('')
const productManagementCategoryFilter = ref('')
const productManagementStatusFilter = ref('')

// 视图切换
const productViewMode = ref('table') // 'table' or 'card'

// 批量操作
const selectedProductManagementIds = ref([])

// 分页
const productManagementCurrentPage = ref(1)
const productManagementPageSize = ref(10)

// 商品快速预览
const productQuickPreviewVisible = ref(false)
const currentPreviewProduct = reactive({
  id: null,
  name: '',
  description: '',
  price: 0,
  image: '',
  categoryName: '',
  status: 0,
  createdAt: '',
  userName: ''
})

// 添加商品对话框
const addProductDialogVisible = ref(false)
// 编辑商品对话框
const editProductDialogVisible = ref(false)

// 新增商品表单数据
const newProduct = reactive({
  name: '',
  description: '',
  price: 0,
  originalPrice: null,
  categoryId: '',
  status: 0,
  newDegree: ''
})

// 新增商品图片列表
const newProductImageList = ref([])
const newProductImageFiles = ref([])

// 编辑商品表单数据
const editingProduct = reactive({
  id: null,
  name: '',
  description: '',
  price: 0,
  originalPrice: null,
  categoryId: '',
  status: 0,
  newDegree: ''
})

// 编辑商品图片列表
const editProductImageList = ref([])
const editProductImageFiles = ref([])
const deleteExistingImage = ref(false)

// 商品表单验证规则
const productRules = reactive({
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 100, message: '商品名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' },
    { min: 5, max: 500, message: '商品描述长度在 5 到 500 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '商品价格必须大于 0', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ]
})

// 表单引用
const addProductForm = ref(null)
const editProductForm = ref(null)

// 显示添加商品对话框
const showAddProductDialog = () => {
  // 重置表单
  newProduct.name = ''
  newProduct.description = ''
  newProduct.price = 0
  newProduct.categoryId = ''
  newProduct.status = 0
  newProductImageList.value = []
  newProductImageFile.value = null
  addProductForm.value?.resetFields()
  addProductDialogVisible.value = true
}

// 显示编辑商品对话框
const showEditProductDialog = (product) => {
  // 填充表单数据
  editingProduct.id = product.id
  editingProduct.name = product.name
  editingProduct.description = product.description
  editingProduct.price = product.price
  editingProduct.categoryId = product.categoryId
  editingProduct.newDegree = product.newDegree
  editingProduct.originalPrice = product.originalPrice
  editingProduct.status = product.status
  
  // 处理图片
  editProductImageList.value = []
  editProductImageFiles.value = []
  deleteExistingImage.value = false
  
  // 检查是否有images数组（多张图片）
  if (product.images && product.images.length > 0) {
    // 处理多张图片
    editProductImageList.value = product.images.map(image => ({
      url: image.startsWith('http') ? image : image
    }))
  } else if (product.image) {
    // 处理单个图片（兼容旧数据）
    editProductImageList.value = [{ url: product.image.startsWith('http') ? product.image : product.image }]
  }
  
  editProductDialogVisible.value = true
}

// 处理新增商品图片变化
const handleNewProductImageChange = (file, fileList) => {
  // 保存所有已选择的图片文件
  newProductImageFiles.value = fileList.map(item => item.raw).filter(Boolean)
}

// 处理新增商品图片删除
const handleNewProductImageRemove = (file, fileList) => {
  // 更新剩余的图片文件列表
  newProductImageFiles.value = fileList.map(item => item.raw).filter(Boolean)
}

// 处理编辑商品图片变化
const handleEditProductImageChange = (file, fileList) => {
  // 只保存新选择的图片文件（有raw属性的），现有图片不需要重新上传
  editProductImageFiles.value = fileList.map(item => item.raw).filter(Boolean)
}

// 处理编辑商品图片删除
const handleEditProductImageRemove = (file, fileList) => {
  // 检查是否删除了所有图片（包括现有图片和新选择的图片）
  deleteExistingImage.value = fileList.length === 0
  
  // 只保存新选择的图片文件（有raw属性的）
  editProductImageFiles.value = fileList.map(item => item.raw).filter(Boolean)
}

// 添加商品
const handleAddProduct = async () => {
  try {
    await addProductForm.value.validate()
    
    const productData = {
      name: newProduct.name,
      description: newProduct.description,
      price: newProduct.price,
      categoryId: newProduct.categoryId,
      newDegree: newProduct.newDegree,
      originalPrice: newProduct.originalPrice,
      status: newProduct.status
    }
    
    await adminApi.createProduct(productData, newProductImageFiles.value)
    ElMessage.success('商品添加成功')
    
    // 关闭对话框
    addProductDialogVisible.value = false
    // 刷新商品列表
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('商品添加失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 编辑商品
const handleEditProduct = async () => {
  try {
    await editProductForm.value.validate()
    
    const productData = {
      name: editingProduct.name,
      description: editingProduct.description,
      price: editingProduct.price,
      categoryId: editingProduct.categoryId,
      newDegree: editingProduct.newDegree,
      originalPrice: editingProduct.originalPrice,
      status: editingProduct.status
    }
    
    await adminApi.updateProduct(editingProduct.id, productData, editProductImageFiles.value, deleteExistingImage.value)
    ElMessage.success('商品编辑成功')
    
    // 关闭对话框
    editProductDialogVisible.value = false
    // 刷新商品列表
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('商品编辑失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 删除商品
const handleDeleteProduct = async (productId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.deleteProduct(productId)
    ElMessage.success('商品删除成功')
    
    // 刷新商品列表
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('商品删除失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 过滤后的商品管理列表
const filteredProductManagementList = computed(() => {
  let filteredList = allProducts.value
  
  // 按名称或描述搜索
  if (productManagementSearchQuery.value) {
    const query = productManagementSearchQuery.value.toLowerCase()
    filteredList = filteredList.filter(product => 
      product.name.toLowerCase().includes(query) || 
      product.description.toLowerCase().includes(query)
    )
  }
  
  // 按分类筛选
  if (productManagementCategoryFilter.value) {
    filteredList = filteredList.filter(product => 
      product.categoryId === productManagementCategoryFilter.value
    )
  }
  
  // 按状态筛选
  if (productManagementStatusFilter.value !== '') {
    filteredList = filteredList.filter(product => 
      product.status === parseInt(productManagementStatusFilter.value)
    )
  }
  
  return filteredList
})

// 处理菜单选择
const handleMenuSelect = (index) => {
  console.log('Menu clicked:', index)
  activeMenu.value = index
  console.log('activeMenu updated to:', activeMenu.value)
  if (index === 'users') {
    loadUsers()
  } else if (index === 'products') {
    activeProductTab.value = 'pending'
    loadPendingProducts()
    loadApprovedProducts()
    loadRejectedProducts()
    loadAllProducts()
    loadCategories() // 加载分类数据，用于筛选
  } else if (index === 'product-management') {
    loadAllProducts()
    loadCategories() // 加载分类数据，用于筛选
  } else if (index === 'categories') {
    loadCategories()
  } else if (index === 'dashboard') {
    loadMetrics()
    loadRecentActivities()
  } else if (index === 'settings') {
    // 系统设置页面，加载分类数据、系统日志和系统设置
    loadCategories()
    loadLogs()
    loadSystemSettings()
  }
}

// 页面初始化时加载数据
onMounted(() => {
  if (activeMenu.value === 'users') {
    loadUsers()
  }
})

// 处理用户选择变化
const handleUserSelectionChange = (selection) => {
  selectedUsers.value = selection
}

// 处理商品选择变化
const handleProductSelectionChange = (selection) => {
  selectedProducts.value = selection
}

// 批量通过商品
const handleBatchApprove = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedProducts.value.length} 个商品吗？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 批量处理通过
    for (const product of selectedProducts.value) {
      await adminApi.approveProduct(product.id)
    }
    
    ElMessage.success(`成功通过 ${selectedProducts.value.length} 个商品`)
    selectedProducts.value = []
    // 刷新相关列表
    loadPendingProducts()
    loadApprovedProducts()
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('批量通过失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 批量拒绝商品
const handleBatchReject = async () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要拒绝选中的 ${selectedProducts.value.length} 个商品吗？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 批量处理拒绝
    for (const product of selectedProducts.value) {
      await adminApi.rejectProduct(product.id)
    }
    
    ElMessage.success(`成功拒绝 ${selectedProducts.value.length} 个商品`)
    selectedProducts.value = []
    // 刷新相关列表
    loadPendingProducts()
    loadRejectedProducts()
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('批量拒绝失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 刷新商品列表
const handleRefreshProducts = () => {
  switch (activeProductTab.value) {
    case 'pending':
      loadPendingProducts()
      break
    case 'approved':
      loadApprovedProducts()
      break
    case 'rejected':
      loadRejectedProducts()
      break
    case 'all':
      loadAllProducts()
      break
    default:
      loadPendingProducts()
  }
  ElMessage.success('商品列表已刷新')
}

// 刷新分类列表
const handleRefreshCategories = () => {
  loadCategories()
  ElMessage.success('分类列表已刷新')
}

// 加载用户统计数据
const loadUserStats = async () => {
  try {
    const response = await adminApi.getUserStats()
    userStats.value = response
  } catch (error) {
    ElMessage.error('加载用户统计数据失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载用户列表
const loadUsers = async () => {
  try {
    // 准备参数，确保只传递有效的值
    const params = {
      search: searchQuery.value || undefined,
      status: userStatusFilter.value !== null ? Number(userStatusFilter.value) : undefined,
      role: userRoleFilter.value || undefined
    }
    
    const response = await adminApi.getAllUsers(params.search, params.status, params.role)
    users.value = response
    await loadUserStats() // 加载用户统计数据
  } catch (error) {
    ElMessage.error('加载用户列表失败: ' + (error.response?.data?.message || error.message))
  }
}

// 监听搜索和筛选条件变化，自动重新加载用户列表
watch([searchQuery, userStatusFilter, userRoleFilter], () => {
  loadUsers()
})

// 更新商品统计数据
const updateProductStats = () => {
  productStats.value.pending = pendingProducts.value.length
  productStats.value.approved = approvedProducts.value.length
  productStats.value.rejected = rejectedProducts.value.length
  // 商品总数从分类统计中获取，确保与分类管理页面的商品总数一致
  productStats.value.total = categoryStats.value.productTotal
}

// 加载待审核商品
const loadPendingProducts = async () => {
  try {
    const response = await adminApi.getPendingProducts()
    pendingProducts.value = response || []
    updateProductStats()
  } catch (error) {
    ElMessage.error('加载待审核商品失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载已通过商品
const loadApprovedProducts = async () => {
  try {
    const response = await adminApi.getApprovedProducts()
    approvedProducts.value = response || []
    updateProductStats()
  } catch (error) {
    ElMessage.error('加载已通过商品失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载已拒绝商品
const loadRejectedProducts = async () => {
  try {
    const response = await adminApi.getRejectedProducts()
    rejectedProducts.value = response || []
    updateProductStats()
  } catch (error) {
    ElMessage.error('加载已拒绝商品失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载全部商品
const loadAllProducts = async () => {
  try {
    const response = await adminApi.getAllProducts()
    allProducts.value = response || []
    updateProductStats()
  } catch (error) {
    ElMessage.error('加载全部商品失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const response = await adminApi.getAllCategories()
    categories.value = response
    // 转换为树形结构
    categoryTreeData.value = convertCategoriesToTree(response)
    
    // 计算分类统计数据
    const totalCategories = response.length
    const enabledCategories = response.filter(cat => cat.status === 1).length
    const disabledCategories = response.filter(cat => cat.status === 0).length
    
    // 计算商品总数（假设每个分类有productCount字段）
    const totalProducts = response.reduce((sum, cat) => {
      return sum + (cat.productCount || 0)
    }, 0)
    
    // 更新统计数据
    categoryStats.value = {
      total: totalCategories,
      productTotal: totalProducts,
      enabled: enabledCategories,
      disabled: disabledCategories
    }
  } catch (error) {
    ElMessage.error('加载分类列表失败: ' + (error.response?.data?.message || error.message))
  }
}

// 初始化或更新图表
const initMetricsChart = () => {
  if (!metricsChart.value) return
  
  // 如果图表实例已存在，先销毁
  if (chartInstance) {
    chartInstance.dispose()
  }
  
  // 创建图表实例
  chartInstance = echarts.init(metricsChart.value)
  
  // 准备图表数据
  const metricNames = metrics.value.map(metric => metric.name)
  const todayValues = metrics.value.map(metric => parseFloat(metric.todayValue.replace(/[^\d.-]/g, '')) || 0)
  const thisMonthValues = metrics.value.map(metric => parseFloat(metric.thisMonthValue.replace(/[^\d.-]/g, '')) || 0)
  
  // 配置项
  const option = {
    title: {
      text: '关键指标对比',
      left: 'center',
      textStyle: {
        fontSize: 14,
        fontWeight: 'normal'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['今日', '本月'],
      top: 30,
      left: 'center'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: metricNames,
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [
      {
        name: '今日',
        type: 'bar',
        data: todayValues,
        itemStyle: {
          color: '#67C23A'
        }
      },
      {
        name: '本月',
        type: 'bar',
        data: thisMonthValues,
        itemStyle: {
          color: '#409EFF'
        }
      }
    ]
  }
  
  // 设置图表配置
  chartInstance.setOption(option)
}

// 加载关键指标数据
const loadMetrics = async () => {
  try {
    const response = await adminApi.getMetrics()
    metrics.value = response
    
    // 数据加载完成后，初始化或更新图表
    nextTick(() => {
      initMetricsChart()
    })
  } catch (error) {
    ElMessage.error('加载关键指标数据失败: ' + (error.response?.data?.message || error.message))
  }
}

// 导出关键指标数据
const exportMetricsData = () => {
  if (metrics.value.length === 0) {
    ElMessage.warning('没有数据可以导出')
    return
  }
  
  try {
    // 准备导出数据
    const exportData = metrics.value.map(metric => {
      return {
        '指标名称': metric.name,
        '今日值': metric.todayValue,
        '昨日值': metric.yesterdayValue,
        '本月值': metric.thisMonthValue,
        '上月值': metric.lastMonthValue
      }
    })
    
    // 创建工作簿和工作表
    const worksheet = XLSX.utils.json_to_sheet(exportData)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, '关键指标数据')
    
    // 生成文件名，包含当前日期
    const date = new Date()
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const filename = `关键指标数据_${year}${month}${day}.xlsx`
    
    // 导出文件
    XLSX.writeFile(workbook, filename)
    
    ElMessage.success('数据导出成功')
  } catch (error) {
    ElMessage.error('数据导出失败: ' + error.message)
  }
}

// 导出用户数据
const exportUsers = () => {
  if (users.value.length === 0) {
    ElMessage.warning('没有用户数据可以导出')
    return
  }
  
  try {
    // 准备导出数据
    const exportData = users.value.map(user => {
      return {
        '用户ID': user.id,
        '姓名': user.username,
        '学号': user.studentId,
        '邮箱': user.email,
        '手机号': user.phone,
        '角色': user.role === 'ADMIN' ? '管理员' : '学生',
        '状态': user.status === 1 ? '正常' : '禁用',
        '注册时间': user.createdAt,
        '更新时间': user.updatedAt
      }
    })
    
    // 创建工作簿和工作表
    const worksheet = XLSX.utils.json_to_sheet(exportData)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, '用户数据')
    
    // 生成文件名，包含当前日期
    const date = new Date()
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const filename = `用户数据_${year}${month}${day}.xlsx`
    
    // 导出文件
    XLSX.writeFile(workbook, filename)
    
    ElMessage.success('用户数据导出成功')
  } catch (error) {
    ElMessage.error('用户数据导出失败: ' + error.message)
  }
}

// 监听窗口大小变化，调整图表大小
const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

// 组件挂载时添加窗口大小监听
onMounted(() => {
  window.addEventListener('resize', handleResize)
  
  // 如果是首页，加载数据
  if (activeMenu.value === 'dashboard') {
    loadMetrics()
    loadRecentActivities()
  }
})

// 组件卸载时清理
const cleanup = () => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
}

// 监听组件卸载
import { onUnmounted } from 'vue'
onUnmounted(cleanup)

// 加载最近活动数据
const loadRecentActivities = async () => {
  try {
    const response = await adminApi.getRecentActivities()
    recentActivities.value = response
  } catch (error) {
    ElMessage.error('加载最近活动数据失败: ' + (error.response?.data?.message || error.message))
  }
}

// 禁用用户
const disableUser = async (userId) => {
  try {
    await ElMessageBox.confirm('确定要禁用该用户吗？', '禁用用户确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.disableUser(userId)
    ElMessage.success('用户已禁用')
    // 更新本地状态
    const user = users.value.find(u => u.id === userId)
    if (user) {
      user.status = 0
    }
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('禁用用户失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 启用用户
const enableUser = async (userId) => {
  try {
    await ElMessageBox.confirm('确定要启用该用户吗？', '启用用户确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.enableUser(userId)
    ElMessage.success('用户已启用')
    // 更新本地状态
    const user = users.value.find(u => u.id === userId)
    if (user) {
      user.status = 1
    }
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('启用用户失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 重置用户密码
const resetUserPassword = async (userId) => {
  try {
    await ElMessageBox.confirm('确定要重置该用户的密码吗？重置后密码将变为123456', '重置密码确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.resetUserPassword(userId)
    ElMessage.success('用户密码已重置为123456')
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('重置密码失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 查看用户详情
const showUserDetail = async (userId) => {
  try {
    const response = await adminApi.getUserDetail(userId)
    Object.assign(currentUserDetail, response)
    userDetailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取用户详情失败: ' + (error.response?.data?.message || error.message))
  }
}

// 显示编辑用户对话框
const showEditUserDialog = (user) => {
  if (editUserForm.value) {
    editUserForm.value.resetFields()
  }
  Object.assign(editingUser, user)
  editUserDialogVisible.value = true
}

// 显示新增用户对话框
const showAddUserDialog = () => {
  if (addUserForm.value) {
    addUserForm.value.resetFields()
  }
  // 重置表单数据
  newUser.value = {
    username: '',
    email: '',
    phone: '',
    role: 'USER',
    status: 1
  }
  addUserDialogVisible.value = true
}

// 提交新增用户
const submitAddUser = async () => {
  if (!addUserForm.value) return
  try {
    await addUserForm.value.validate()
    await adminApi.createUser(newUser.value)
    ElMessage.success('用户创建成功')
    addUserDialogVisible.value = false
    loadUsers() // 重新加载用户列表
  } catch (error) {
    if (error.name === 'Error') {
      // 表单验证失败，不显示错误提示
      return
    }
    ElMessage.error('创建用户失败: ' + (error.response?.data?.message || error.message))
  }
}

// 提交编辑用户
const submitEditUser = async () => {
  if (!editUserForm.value) return
  try {
    await editUserForm.value.validate()
    await adminApi.updateUser(editingUser.id, editingUser)
    ElMessage.success('用户信息更新成功')
    editUserDialogVisible.value = false
    loadUsers() // 重新加载用户列表
  } catch (error) {
    if (error.name === 'Error') {
      // 表单验证失败，不显示错误提示
      return
    }
    ElMessage.error('更新用户信息失败: ' + (error.response?.data?.message || error.message))
  }
}

// 处理行点击，显示用户详情抽屉
const handleRowClick = async (row) => {
  try {
    const response = await adminApi.getUserDetail(row.id)
    Object.assign(currentUserDetail, response)
    selectedUser.value = row
    userDetailDrawerVisible.value = true
  } catch (error) {
    ElMessage.error('获取用户详情失败: ' + (error.response?.data?.message || error.message))
  }
}

// 删除用户
const deleteUser = async (userId, username) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户「${username}」吗？`, '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminApi.deleteUser(userId)
    ElMessage.success('用户已删除')
    loadUsers() // 重新加载用户列表
  } catch (error) {
    if (error.name === 'Cancel') {
      // 用户取消删除，不显示错误提示
      return
    }
    ElMessage.error('删除用户失败: ' + (error.response?.data?.message || error.message))
  }
}

// 重置用户密码
const resetPassword = async (userId) => {
  try {
    await ElMessageBox.confirm('确定要将该用户的密码重置为123456吗？', '重置密码确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminApi.resetUserPassword(userId)
    ElMessage.success('用户密码已重置为123456')
  } catch (error) {
    if (error.name === 'Cancel') {
      // 用户取消操作，不显示错误提示
      return
    }
    ElMessage.error('重置用户密码失败: ' + (error.response?.data?.message || error.message))
  }
}

// 审核通过商品
const approveProduct = async (productId) => {
  try {
    await adminApi.approveProduct(productId)
    ElMessage.success('商品审核通过')
    // 刷新相关列表
    loadPendingProducts()
    loadApprovedProducts()
    loadAllProducts()
  } catch (error) {
    ElMessage.error('审核商品失败: ' + (error.response?.data?.message || error.message))
  }
}

// 拒绝商品
const rejectProduct = async (productId) => {
  try {
    await adminApi.rejectProduct(productId)
    ElMessage.success('商品已被拒绝')
    // 刷新相关列表
    loadPendingProducts()
    loadRejectedProducts()
    loadAllProducts()
  } catch (error) {
    ElMessage.error('拒绝商品失败: ' + (error.response?.data?.message || error.message))
  }
}

// 查看商品详情
const showProductDetail = async (productId) => {
  try {
    // 使用productStore获取商品详情
    const product = await productStore.getProductById(productId)
    
    // 检查返回的数据格式
    const productData = product?.data || product
    
    // 更新当前商品详情
    Object.assign(currentProductDetail, {
      id: productData.id,
      name: productData.name,
      description: productData.description,
      price: productData.price,
      originalPrice: productData.originalPrice,
      image: productData.image,
      newDegree: productData.newDegree,
      category: productData.category,
      categoryName: productData.categoryName || (productData.category?.name || '无分类'),
      status: productData.status
    })
    
    // 显示对话框
    productDetailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取商品详情失败: ' + (error.response?.data?.message || error.message))
  }
}

// 显示添加分类对话框
const showAddCategoryDialog = () => {
  // 重置表单数据
  newCategory.name = ''
  newCategory.description = ''
  newCategory.parentId = ''
  newCategory.sort = 0
  newCategory.status = 1
  
  // 重置表单验证状态
  if (addCategoryForm.value) {
    addCategoryForm.value.resetFields()
  }
  
  addCategoryDialogVisible.value = true
}

// 显示编辑分类对话框
const showEditCategoryDialog = (category) => {
  // 填充表单数据
  editingCategory.id = category.id
  editingCategory.name = category.name
  editingCategory.description = category.description
  editingCategory.parentId = category.parentId || '' // 将null转换为空字符串以便正确显示
  editingCategory.sort = category.sort
  editingCategory.status = category.status
  
  // 重置表单验证状态
  if (editCategoryForm.value) {
    editCategoryForm.value.resetFields()
  }
  
  editCategoryDialogVisible.value = true
}

// 添加分类
const addCategory = async () => {
  // 验证表单
  await addCategoryForm.value.validate(async (valid) => {
    if (valid) {
      try {
        // 处理parentId为空的情况
        const categoryData = { ...newCategory }
        if (categoryData.parentId === '') {
          categoryData.parentId = null
        }
        
        await adminApi.createCategory(categoryData)
        ElMessage.success('分类添加成功')
        
        // 关闭对话框并刷新列表
        addCategoryDialogVisible.value = false
        loadCategories()
      } catch (error) {
        ElMessage.error('添加分类失败: ' + (error.response?.data?.message || error.message))
      }
    }
  })
}

// 更新分类
const updateCategory = async () => {
  // 验证表单
  await editCategoryForm.value.validate(async (valid) => {
    if (valid) {
      try {
        // 处理parentId为空的情况
        const categoryData = { ...editingCategory }
        if (categoryData.parentId === '') {
          categoryData.parentId = null
        }
        
        await adminApi.updateCategory(categoryData.id, categoryData)
        ElMessage.success('分类更新成功')
        
        // 关闭对话框并刷新列表
        editCategoryDialogVisible.value = false
        loadCategories()
      } catch (error) {
        ElMessage.error('更新分类失败: ' + (error.response?.data?.message || error.message))
      }
    }
  })
}

// 删除分类
const deleteCategory = async (categoryId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.deleteCategory(categoryId)
    ElMessage.success('分类删除成功')
    
    // 刷新列表
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除分类失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 切换分类状态
const toggleCategoryStatus = async (category) => {
  try {
    const newStatus = category.status === 1 ? 0 : 1
    await adminApi.updateCategory(category.id, {
      ...category,
      status: newStatus
    })
    ElMessage.success('分类状态已更新')
    
    // 更新本地状态
    category.status = newStatus
  } catch (error) {
    ElMessage.error('更新分类状态失败: ' + (error.response?.data?.message || error.message))
  }
}

// 组件挂载时加载数据
onMounted(() => {
  activeMenu.value = 'dashboard'
  loadMetrics()
  loadRecentActivities()
})

// 过滤活动数据
const filteredActivities = computed(() => {
  if (activityTab.value === 'all') {
    return recentActivities.value
  }
  return recentActivities.value.filter(activity => activity.type === activityTab.value)
})

// 根据活动类型获取图标
const getActivityIcon = (type) => {
  switch (type) {
    case 'user':
      return User
    case 'product':
      return Goods
    case 'transaction':
      return Money
    case 'system':
      return Setting
    default:
      return User
  }
}

// 商品管理相关方法

// 表格行样式
const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 0 ? 'row-even' : 'row-odd'
}

// 视图切换
const handleViewModeChange = () => {
  // 视图切换时重置选择
  selectedProductManagementIds.value = []
}

// 商品选择变化
const handleProductManagementSelectionChange = (selection) => {
  selectedProductManagementIds.value = selection.map(item => item.id)
}

// 商品复选框变化
const handleProductManagementCheckboxChange = (product) => {
  // 根据选中的ID更新selectedProductIds数组
  selectedProductManagementIds.value = filteredProductManagementList.value.filter(p => {
    return selectedProductManagementIds.value.includes(p.id)
  }).map(p => p.id)
}

// 商品状态切换
const toggleProductStatus = async (product) => {
  try {
    const newStatus = product.status === 1 ? -1 : 1
    await adminApi.updateProduct(product.id, {
      ...product,
      status: newStatus
    })
    ElMessage.success('商品状态已更新')
    
    // 更新本地状态
    product.status = newStatus
  } catch (error) {
    ElMessage.error('更新商品状态失败: ' + (error.response?.data?.message || error.message))
  }
}

// 批量通过
const handleBatchApproval = async () => {
  if (selectedProductManagementIds.value.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量通过选中的 ${selectedProductManagementIds.value.length} 个商品吗？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 批量处理通过
    for (const productId of selectedProductManagementIds.value) {
      await adminApi.approveProduct(productId)
    }
    
    ElMessage.success(`成功通过 ${selectedProductManagementIds.value.length} 个商品`)
    selectedProductManagementIds.value = []
    // 刷新商品列表
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('批量通过失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 批量拒绝
const handleBatchRejection = async () => {
  if (selectedProductManagementIds.value.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量拒绝选中的 ${selectedProductManagementIds.value.length} 个商品吗？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 批量处理拒绝
    for (const productId of selectedProductManagementIds.value) {
      await adminApi.rejectProduct(productId)
    }
    
    ElMessage.success(`成功拒绝 ${selectedProductManagementIds.value.length} 个商品`)
    selectedProductManagementIds.value = []
    // 刷新商品列表
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('批量拒绝失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedProductManagementIds.value.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量删除选中的 ${selectedProductManagementIds.value.length} 个商品吗？此操作不可恢复！`, '批量删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    })
    
    // 批量处理删除
    for (const productId of selectedProductManagementIds.value) {
      await adminApi.deleteProduct(productId)
    }
    
    ElMessage.success(`成功删除 ${selectedProductManagementIds.value.length} 个商品`)
    selectedProductManagementIds.value = []
    // 刷新商品列表
    loadAllProducts()
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('批量删除失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 分页相关方法
const handleProductManagementSizeChange = (size) => {
  productManagementPageSize.value = size
  productManagementCurrentPage.value = 1
}

const handleProductManagementCurrentChange = (current) => {
  productManagementCurrentPage.value = current
}

// 商品快速预览
const showProductQuickPreview = (product) => {
  Object.assign(currentPreviewProduct, product)
  productQuickPreviewVisible.value = true
}

// 系统设置相关变量
// 当前激活的设置标签页
const activeSettingTab = ref('basic')

// 设置表单数据
const settingsForm = reactive({
  platformName: '校园闲置平台',
  platformDescription: '一个专注于校园闲置物品交易的平台',
  contactEmail: 'admin@example.com',
  contactPhone: '13800138000',
  productReviewEnabled: true,
  newUserReviewEnabled: false,
  defaultCategory: '1'
})

// 加载系统设置
const loadSystemSettings = async () => {
  try {
    const response = await adminApi.getAllSystemSettings()
    
    // 将返回的设置映射到表单中
    if (response && Array.isArray(response)) {
      const settingsMap = response.reduce((map, setting) => {
        map[setting.configKey] = setting.configValue
        return map
      }, {})
      
      // 更新表单数据
      settingsForm.platformName = settingsMap['platform.name'] || '校园闲置平台'
      settingsForm.platformDescription = settingsMap['platform.description'] || '一个专注于校园闲置物品交易的平台'
      settingsForm.contactEmail = settingsMap['platform.contact.email'] || 'admin@example.com'
      settingsForm.contactPhone = settingsMap['platform.contact.phone'] || '13800138000'
      settingsForm.productReviewEnabled = settingsMap['system.product.review.enabled'] === '1'
      settingsForm.newUserReviewEnabled = settingsMap['system.new.user.review.enabled'] === '1'
      settingsForm.defaultCategory = settingsMap['system.default.category'] || '1'
    }
  } catch (error) {
    console.error('加载系统设置失败:', error)
    ElMessage.error('加载系统设置失败: ' + (error.response?.data?.message || error.message || '未知错误'))
  }
}

// 设置表单验证规则
const settingsRules = {
  platformName: [
    { required: true, message: '请输入平台名称', trigger: 'blur' },
    { min: 2, max: 50, message: '平台名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  contactEmail: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

// 表单引用
const settingsFormRef = ref(null)

// 角色管理相关变量
const roles = ref([
  { id: 1, name: '超级管理员', description: '拥有系统所有权限', status: 1 },
  { id: 2, name: '管理员', description: '拥有商品管理和用户管理权限', status: 1 },
  { id: 3, name: '普通用户', description: '普通用户权限', status: 1 }
])

const permissions = ref([
  { id: 1, name: '商品管理', description: '管理商品信息' },
  { id: 2, name: '用户管理', description: '管理用户信息' },
  { id: 3, name: '权限管理', description: '管理角色和权限' },
  { id: 4, name: '系统设置', description: '管理系统配置' },
  { id: 5, name: '日志管理', description: '查看系统日志' }
])

const selectedRole = ref(null)
const selectedPermissions = ref([1, 2])

// 日志管理相关变量
const logs = ref([])
const logPage = ref(1)
const logPageSize = ref(10)
const logTotal = ref(0)
const logLoading = ref(false)

const logSearchQuery = ref('')
const logTypeFilter = ref('')
const logDateRange = ref([])

// 加载系统日志
const loadLogs = async (page = 1, size = 10) => {
  logLoading.value = true
  try {
    const params = {
      page: page - 1, // 转换为后端需要的0-based页码
      size,
      keyword: logSearchQuery.value || undefined,
      logType: logTypeFilter.value || undefined
    }
    
    if (logDateRange.value && logDateRange.value.length === 2) {
      params.startTime = formatDateForApi(logDateRange.value[0])
      params.endTime = formatDateForApi(logDateRange.value[1])
    }
    
    const response = await adminApi.getSystemLogs(params)
    
    // 检查响应数据结构（响应拦截器已处理ResponseResult格式，直接返回Page对象）
    if (response && response.content) {
      // 直接返回Page对象的情况
      logs.value = response.content || []
      logTotal.value = response.totalElements || 0
    } else {
      // 响应格式不符合预期
      logs.value = []
      logTotal.value = 0
    }
    
    logPage.value = page // 保持前端为1-based页码
    logPageSize.value = size
    
    // 可选：添加调试信息
    console.log('日志加载成功:', { logs: logs.value.length, total: logTotal.value })
  } catch (error) {
    console.error('加载日志失败:', error)
    logs.value = []
    logTotal.value = 0
    ElMessage.error('加载日志失败: ' + (error.response?.data?.message || error.message || '未知错误'))
  } finally {
    logLoading.value = false
  }
}

// 格式化日期为API需要的格式
const formatDateForApi = (date) => {
  if (!(date instanceof Date)) {
    date = new Date(date)
  }
  return date.toISOString().slice(0, 19).replace('T', ' ')
}

// 保存设置
const saveSettings = async () => {
  try {
    // 准备系统配置数据
    const systemConfigs = [
      { configKey: 'platform.name', configValue: settingsForm.platformName, configName: '平台名称', configType: 'string', status: 1 },
      { configKey: 'platform.description', configValue: settingsForm.platformDescription, configName: '平台描述', configType: 'string', status: 1 },
      { configKey: 'platform.contact.email', configValue: settingsForm.contactEmail, configName: '联系邮箱', configType: 'string', status: 1 },
      { configKey: 'platform.contact.phone', configValue: settingsForm.contactPhone, configName: '联系电话', configType: 'string', status: 1 },
      { configKey: 'system.product.review.enabled', configValue: settingsForm.productReviewEnabled ? '1' : '0', configName: '商品审核开关', configType: 'boolean', status: 1 },
      { configKey: 'system.new.user.review.enabled', configValue: settingsForm.newUserReviewEnabled ? '1' : '0', configName: '新用户审核开关', configType: 'boolean', status: 1 },
      { configKey: 'system.default.category', configValue: settingsForm.defaultCategory, configName: '默认商品分类', configType: 'string', status: 1 }
    ]
    
    // 调用API保存设置
    await adminApi.batchSaveSystemSettings(systemConfigs)
    
    ElMessage.success('系统设置已保存')
  } catch (error) {
    ElMessage.error('保存设置失败: ' + (error.response?.data?.message || error.message || '未知错误'))
  }
}

// 重置设置
const resetSettings = async () => {
  try {
    await ElMessageBox.confirm('确定要重置系统设置吗？', '重置设置确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 重置表单数据
    Object.assign(settingsForm, {
      platformName: '校园闲置平台',
      platformDescription: '一个专注于校园闲置物品交易的平台',
      contactEmail: 'admin@example.com',
      contactPhone: '13800138000',
      productReviewEnabled: true,
      newUserReviewEnabled: false,
      defaultCategory: '1'
    })
    
    ElMessage.success('系统设置已重置')
  } catch (error) {
    if (error.name !== 'Cancel') {
      ElMessage.error('重置设置失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 角色管理相关方法
const showAddRoleDialog = () => {
  ElMessage.info('添加角色功能待实现')
}

const editRole = (role) => {
  selectedRole.value = role
  ElMessage.info('编辑角色功能待实现')
}

const deleteRole = (roleId) => {
  ElMessageBox.confirm('确定要删除该角色吗？', '删除角色确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    roles.value = roles.value.filter(role => role.id !== roleId)
    ElMessage.success('角色已删除')
  }).catch(() => {
    // 用户取消删除
  })
}

// 日志管理相关方法
const searchLogs = () => {
  loadLogs(1) // 从第1页开始搜索
}

// 处理日志分页大小变化
const handleLogSizeChange = (newSize) => {
  loadLogs(1, newSize) // 重置为第1页
}

// 处理日志当前页变化
const handleLogCurrentChange = (newPage) => {
  loadLogs(newPage, logPageSize.value) // 直接使用1-based页码
}

const getLogTypeTagType = (type) => {
  switch (type) {
    case 'operation':
      return 'primary'
    case 'error':
      return 'danger'
    case 'system':
      return 'success'
    default:
      return 'info'
  }
}

const getLogTypeName = (type) => {
  switch (type) {
    case 'operation':
      return '操作日志'
    case 'error':
      return '错误日志'
    case 'system':
      return '系统日志'
    default:
      return '未知日志'
  }
}

// 分类拖拽相关方法
const allowDrop = (draggingNode, dropNode, type) => {
  // 只允许在同级或子级之间拖拽
  return type !== 'inner' || draggingNode.level < dropNode.level
}

const handleNodeDrop = (draggingNode, dropNode, dropType, ev) => {
  ElMessage.success('分类拖拽功能待实现')
}
</script>

<style scoped>
.admin-container {
  height: calc(100vh - 60px); /* 减去导航栏高度 */
  display: flex;
}

.el-container {
  height: 100%;
  width: 100%;
}

/* 侧边栏样式 */
.el-aside {
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  box-shadow: 2px 0 20px rgba(0, 0, 0, 0.15);
  border-right: none;
}

.admin-menu {
  height: 100%;
  background: transparent;
  border-right: none;
  color: white;
}

.admin-menu .el-menu-item {
  color: rgba(255, 255, 255, 0.95);
  height: 60px;
  line-height: 60px;
  padding-left: 24px !important;
  margin: 8px 16px;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: transparent;
  border: none;
  position: relative;
  overflow: hidden;
  font-weight: 500;
  font-size: 15px;
}

.admin-menu .el-menu-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: -1;
}

.admin-menu .el-menu-item:hover {
  color: white;
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

.admin-menu .el-menu-item:hover::before {
  opacity: 0.1;
}

.admin-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  box-shadow: 0 6px 20px rgba(255, 122, 0, 0.4);
  transform: translateX(4px);
  font-weight: 600;
}

.admin-menu .el-menu-item.is-active::before {
  opacity: 1;
}

.admin-menu .el-menu-item i {
  color: rgba(255, 255, 255, 0.95);
  margin-right: 16px;
  font-size: 20px;
  transition: all 0.3s ease;
}

.admin-menu .el-menu-item:hover i {
  color: white;
  transform: scale(1.1);
}

.admin-menu .el-menu-item.is-active i {
  color: white;
  transform: scale(1.1);
}

.admin-menu .el-menu-item::after {
  display: none;
}

/* 主内容区样式 */
.el-main {
  background-color: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
  padding: 32px;
  overflow-y: auto;
}

/* 页面头部 */
.page-header {
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e2e8f0;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

/* 统计卡片容器 */
.stats-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 32px;
  flex-wrap: wrap;
}

/* 统计卡片样式 */
.stat-card {
  flex: 1;
  min-width: 240px;
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  overflow: hidden;
  position: relative;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #ff7a00 0%, #ff9533 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.12);
}

.stat-card:hover::before {
  opacity: 1;
}

/* 卡片内容布局 */
.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 12px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
  line-height: 1.2;
  transition: all 0.3s ease;
}

.stat-card:hover .stat-number {
  transform: scale(1.08);
}

.stat-label {
  font-size: 15px;
  color: #64748b;
  font-weight: 600;
  text-transform: capitalize;
}

/* 统计图标 */
.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #fff;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.stat-card:hover .stat-icon {
  transform: scale(1.15) rotate(8deg);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

.user-icon {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.new-icon {
  background: linear-gradient(135deg, #ff9533 0%, #ffad66 100%);
}

.active-icon {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.disabled-icon {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
}

.pending-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
}

.approved-icon {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

.rejected-icon {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
}

.total-icon {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.category-icon {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.goods-icon {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.enabled-icon {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

/* 统计变化 */
.stat-change {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #10B981;
  font-weight: 500;
  padding: 6px 12px;
  background-color: rgba(16, 185, 129, 0.1);
  border-radius: 20px;
  align-self: flex-start;
  transition: all 0.3s ease;
  gap: 4px;
}

.stat-card:hover .stat-change {
  transform: translateX(4px);
}

.stat-change.warning {
  color: #F59E0B;
  background-color: rgba(245, 158, 11, 0.1);
}

.trend-up {
  margin-right: 4px;
  font-size: 12px;
}

.change-text {
  font-size: 12px;
}

/* 搜索筛选区域 */
.search-filter {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
  padding: 20px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.search-filter:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.search-input {
  width: 320px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.search-input:focus-within {
  box-shadow: 0 4px 16px rgba(79, 70, 229, 0.25);
  border-color: #4f46e5;
}

.search-filter .el-select {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.search-filter .el-select:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-color: #4f46e5;
}

/* 统一按钮样式 */
.el-button {
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.15);
  border: none;
  padding: 10px 20px;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.el-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.el-button:active {
  transform: translateY(-1px);
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.15);
}

/* 主要按钮样式 - 使用前台紫色渐变 */
.el-button[type="primary"] {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  color: white;
}

.el-button[type="primary"]:hover {
  background: linear-gradient(135deg, #4338ca 0%, #8b5cf6 100%);
  box-shadow: 0 6px 20px rgba(79, 70, 229, 0.4);
}

/* 成功按钮样式 */
.el-button[type="success"] {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  color: white;
}

.el-button[type="success"]:hover {
  background: linear-gradient(135deg, #059669 0%, #22c55e 100%);
  box-shadow: 0 6px 20px rgba(16, 185, 129, 0.4);
}

/* 危险按钮样式 */
.el-button[type="danger"] {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
  color: white;
}

.el-button[type="danger"]:hover {
  background: linear-gradient(135deg, #dc2626 0%, #fca5a5 100%);
  box-shadow: 0 6px 20px rgba(239, 68, 68, 0.4);
}

/* 警告按钮样式 */
.el-button[type="warning"] {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
  color: white;
}

.el-button[type="warning"]:hover {
  background: linear-gradient(135deg, #d97706 0%, #f59e0b 100%);
  box-shadow: 0 6px 20px rgba(245, 158, 11, 0.4);
}

/* 默认按钮样式 */
.el-button[type="default"] {
  background: linear-gradient(135deg, #64748b 0%, #94a3b8 100%);
  color: #ffffff;
}

.el-button[type="default"]:hover {
  background: linear-gradient(135deg, #475569 0%, #64748b 100%);
  box-shadow: 0 6px 20px rgba(100, 116, 139, 0.4);
}

/* 普通按钮样式 */
.el-button--plain {
  background: transparent;
  border: 2px solid #4f46e5;
  color: #4f46e5;
  box-shadow: none;
}

.el-button--plain:hover {
  background: rgba(79, 70, 229, 0.1);
  border-color: #7c3aed;
  color: #7c3aed;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.2);
}

/* 批量操作区域 */
.batch-operation {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border: 2px solid #4f46e5;
  border-radius: 12px;
  color: #4f46e5;
  box-shadow: 0 4px 16px rgba(79, 70, 229, 0.15);
  transition: all 0.3s ease;
}

.batch-operation:hover {
  box-shadow: 0 8px 24px rgba(79, 70, 229, 0.25);
  transform: translateY(-2px);
}

.batch-operation span {
  font-weight: 700;
  font-size: 16px;
}

/* 表格样式 */
.el-table {
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  margin-bottom: 24px;
  border: none;
}

.el-table__header-wrapper th {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  font-weight: 700;
  color: #303133;
  border-bottom: 3px solid #e2e8f0;
  height: 60px;
  font-size: 15px;
  transition: all 0.3s ease;
}

.el-table__body-wrapper td {
  border-bottom: 1px solid #f1f5f9;
  height: 64px;
  font-size: 14px;
  transition: all 0.3s ease;
}

.el-table__body tr:hover {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.el-table__body tr.current-row {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
}

.row-even {
  background-color: #f8fafc;
}

.row-odd {
  background-color: #ffffff;
}

/* 输入框和表单元素样式 */
.el-input__wrapper,
.el-select__wrapper {
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 2px solid transparent;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%) padding-box, 
              linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%) border-box;
}

.el-input__wrapper:hover,
.el-select__wrapper:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  border-color: rgba(79, 70, 229, 0.3);
}

.el-input__wrapper.is-focus,
.el-select__wrapper.is-focus {
  box-shadow: 0 6px 24px rgba(79, 70, 229, 0.25);
  border-color: #4f46e5;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%) padding-box, 
              linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%) border-box;
}

/* 输入框前缀图标 */
.el-input__prefix {
  color: #94a3b8;
  transition: all 0.3s ease;
}

.el-input__wrapper.is-focus .el-input__prefix {
  color: #4f46e5;
  transform: scale(1.1);
}

/* 文本域样式 */
.el-textarea__inner {
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 2px solid transparent;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%) padding-box, 
              linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%) border-box;
  resize: vertical;
  min-height: 120px;
}

.el-textarea__inner:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  border-color: rgba(79, 70, 229, 0.3);
}

.el-textarea__inner:focus {
  box-shadow: 0 6px 24px rgba(79, 70, 229, 0.25);
  border-color: #4f46e5;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%) padding-box, 
              linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%) border-box;
}

/* 选择器下拉菜单 */
:deep(.el-select-dropdown) {
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.16);
  border: none;
  overflow: hidden;
}

:deep(.el-select-dropdown__item) {
  transition: all 0.3s ease;
  padding: 12px 16px;
  font-size: 14px;
}

:deep(.el-select-dropdown__item:hover) {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  color: #4f46e5;
  transform: translateX(4px);
}

:deep(.el-select-dropdown__item.selected) {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  color: #4f46e5;
  font-weight: 600;
}

/* 复选框样式 */
:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  border-color: #4f46e5;
}

:deep(.el-checkbox__input.is-checked+.el-checkbox__label) {
  color: #4f46e5;
  font-weight: 600;
}

:deep(.el-checkbox__input:hover .el-checkbox__inner) {
  border-color: #7c3aed;
}

/* 标签样式 */
.el-tag {
  border-radius: 16px;
  font-weight: 600;
  padding: 4px 12px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}

.el-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.16);
}

/* 状态标签样式 */
.status-tag {
  font-weight: 600;
  font-size: 13px;
  padding: 6px 14px;
  border-radius: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.15);
}

.status-tag:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.status-enabled {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  color: white;
}

.status-disabled {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
  color: white;
}

.status-pending {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
  color: white;
}

.status-approved {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  color: white;
}

.status-rejected {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
  color: white;
}

.status-icon {
  font-size: 14px;
  vertical-align: middle;
  margin-right: 6px;
}

/* 用户表格特殊样式 */
.users-table .el-table-column--selection {
  width: 60px;
}

.users-table .el-avatar {
  transition: all 0.3s ease;
  cursor: pointer;
}

.users-table .el-avatar:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 状态标签样式 */
.status-tag {
  font-weight: 500;
  font-size: 13px;
  padding: 4px 12px;
  border-radius: 16px;
  transition: all 0.3s ease;
}

.status-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.status-icon {
  font-size: 14px;
  vertical-align: middle;
}

.status-enabled {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
}

.status-disabled {
  background: linear-gradient(135deg, #EF4444 0%, #F87171 100%);
}

/* 用户搜索筛选区域 */
.users-search-filter {
  padding: 24px;
  gap: 20px;
}

.users-search-filter .filter-select {
  min-width: 150px;
}

.users-search-filter .filter-actions {
  display: flex;
  gap: 12px;
}

/* 用户详情抽屉样式 */
.user-detail-drawer {
  padding: 0 20px 20px 20px;
}

.user-detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 20px;
}

.user-avatar {
  border: 4px solid #e0f2fe;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.user-name {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
}

.user-meta {
  display: flex;
  gap: 12px;
  align-items: center;
}

.role-tag {
  font-size: 13px;
  padding: 4px 12px;
  border-radius: 16px;
  font-weight: 500;
}

.user-detail-descriptions {
  margin-bottom: 24px;
}

.user-detail-descriptions .el-descriptions__label {
  font-weight: 600;
  color: #606266;
  background-color: #fafafa;
}

.user-detail-descriptions .el-descriptions__content {
  color: #303133;
}

.user-detail-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.user-detail-actions .el-button {
  border-radius: 8px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
}

.user-detail-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

/* 操作按钮样式 */
.el-dropdown {
  font-weight: 500;
}

.el-dropdown-menu__item {
  font-size: 13px;
  padding: 8px 16px;
  transition: all 0.3s ease;
}

.el-dropdown-menu__item:hover {
  background-color: #e0f2fe;
  color: #3B82F6;
}

.el-dropdown-menu__item .el-icon {
  margin-right: 8px;
  font-size: 14px;
}

.el-dropdown-menu__item--divided {
  border-top-color: #f0f0f0;
}

/* 搜索图标样式 */
.search-icon {
  color: #909399;
  font-size: 18px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  /* 用户搜索筛选区域响应式 */
  .users-search-filter {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .users-search-filter .search-input {
    width: 100%;
  }
  
  .users-search-filter .filter-select {
    width: 100%;
  }
  
  .users-search-filter .filter-actions {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  /* 搜索筛选区域响应式 */
  .search-filter {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .search-input {
    width: 100%;
  }
  
  /* 统计卡片响应式 */
  .stats-cards {
    gap: 16px;
  }
  
  .stat-card {
    min-width: 220px;
  }
  
  /* 表格响应式 */
  .el-table {
    font-size: 13px;
  }
  
  .el-table__header-wrapper th,
  .el-table__body-wrapper td {
    padding: 0 8px;
  }
  
  /* 商品管理响应式 */
  .product-management-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
  
  .view-toggle,
  .batch-operations {
    width: 100%;
    justify-content: center;
  }
}

@media (max-width: 992px) {
  /* 主内容区响应式 */
  .el-main {
    padding: 20px;
  }
  
  /* 统计卡片响应式 */
  .stats-cards {
    flex-direction: column;
  }
  
  .stat-card {
    width: 100%;
  }
  
  /* 商品卡片响应式 */
  .product-content {
    flex-direction: column;
    gap: 16px;
  }
  
  .product-image-section {
    flex: 0 0 auto;
    width: 100%;
    text-align: center;
  }
  
  .product-card-image,
  .product-no-image {
    width: 200px;
    height: 200px;
    margin: 0 auto;
  }
  
  /* 表单卡片响应式 */
  .form-card .card-header {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .form-card .card-actions {
    justify-content: center;
  }
  
  /* 分类树形结构响应式 */
  .category-tree-container {
    padding: 16px;
  }
  
  .tree-node-content {
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .node-actions {
    margin-left: auto;
  }
}

@media (max-width: 768px) {
  /* 侧边栏响应式 */
  .el-aside {
    width: 64px !important;
  }
  
  .admin-menu .el-menu-item {
    padding: 0 20px !important;
    justify-content: center;
  }
  
  .admin-menu .el-menu-item span {
    display: none;
  }
  
  .admin-menu .el-menu-item i {
    margin-right: 0;
  }
  
  /* 主内容区响应式 */
  .el-main {
    padding: 16px;
  }
  
  /* 页面头部响应式 */
  .page-header {
    margin-bottom: 20px;
  }
  
  .page-header h2 {
    font-size: 20px;
  }
  
  /* 批量操作区域响应式 */
  .batch-operation {
    flex-wrap: wrap;
    gap: 12px;
  }
  
  /* 商品管理响应式 */
  .product-actions {
    flex-direction: column;
  }
  
  .product-actions .el-button {
    width: 100%;
  }
  
  /* 设置卡片响应式 */
  .settings-card {
    padding: 20px;
  }
  
  .settings-section-title {
    font-size: 18px;
  }
  
  /* 表单元素响应式 */
  .el-form-item {
    margin-bottom: 20px;
  }
  
  .el-input__wrapper,
  .el-select__wrapper {
    font-size: 14px;
  }
  
  /* 按钮响应式 */
  .el-button {
    padding: 8px 16px;
    font-size: 13px;
  }
}

@media (max-width: 576px) {
  /* 管理容器响应式 */
  .admin-container {
    height: 100vh;
  }
  
  /* 侧边栏响应式 */
  .el-aside {
    position: fixed;
    left: 0;
    top: 60px;
    height: calc(100vh - 60px);
    z-index: 100;
  }
  
  /* 主内容区响应式 */
  .el-main {
    padding: 12px;
    margin-left: 64px;
  }
  
  /* 统计卡片响应式 */
  .stat-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .stat-icon {
    align-self: flex-end;
  }
  
  /* 表格响应式 */
  .el-table {
    border-radius: 8px;
  }
  
  /* 商品卡片响应式 */
  .product-card {
    margin-bottom: 16px;
  }
  
  .product-card-header {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  /* 树形节点响应式 */
  .tree-node-content {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .node-actions {
    justify-content: center;
    margin-left: 0;
  }
  
  /* 表单卡片响应式 */
  .form-card {
    margin-bottom: 20px;
  }
  
  .form-card .card-header {
    padding: 16px;
  }
  
  .form-card .card-actions {
    flex-wrap: wrap;
  }
}

/* 系统设置页面样式 */
/* 标签页样式 */
.settings-tabs {
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  overflow: hidden;
}

.system-settings-tabs {
  background-color: #ffffff;
  border: none;
}

.system-settings-tabs .el-tabs__header {
  border-bottom: 2px solid #f0f0f0;
  background-color: #fafafa;
}

.system-settings-tabs .el-tabs__nav {
  height: 60px;
  line-height: 60px;
}

.system-settings-tabs .el-tabs__item {
  font-size: 16px;
  font-weight: 500;
  color: #606266;
  margin-right: 40px;
  padding: 0 10px;
  transition: all 0.3s ease;
}

.system-settings-tabs .el-tabs__item:hover {
  color: #3B82F6;
}

.system-settings-tabs .el-tabs__item.is-active {
  color: #1E40AF;
  font-weight: 600;
}

.system-settings-tabs .el-tabs__active-bar {
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
  height: 3px;
  border-radius: 3px;
}

/* 设置卡片样式 */
.settings-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  padding: 28px;
  margin-bottom: 28px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.settings-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  border-color: #cbd5e1;
}

.settings-section-title {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #303133 0%, #4f46e5 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 12px 0;
  transition: all 0.3s ease;
}

.settings-card:hover .settings-section-title {
  transform: translateX(6px);
}

.settings-section-desc {
  font-size: 15px;
  color: #64748b;
  margin: 0 0 28px 0;
  line-height: 1.6;
}

/* 表单样式 */
.settings-form {
  background-color: transparent;
}

.form-card {
  border: none;
  margin-bottom: 28px;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  position: relative;
}

.form-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #4f46e5 0%, #7c3aed 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.form-card:hover {
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.16);
  transform: translateY(-6px);
}

.form-card:hover::before {
  opacity: 1;
}

.form-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  border-bottom: 1px solid #cbd5e1;
}

.form-card .card-title {
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, #303133 0%, #4f46e5 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
  transition: all 0.3s ease;
}

.form-card:hover .card-title {
  transform: translateX(4px);
}

.form-card .card-actions {
  display: flex;
  gap: 12px;
}

.form-card .card-actions .el-button {
  border-radius: 10px;
  font-weight: 600;
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.15);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.form-card .card-actions .el-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.25);
}

/* 商品管理卡片样式 */
.product-management-card {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-management-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #4f46e5 0%, #7c3aed 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.product-management-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.16);
}

.product-management-card:hover::before {
  opacity: 1;
}

/* 分类树形结构样式 */
.category-tree-container {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  padding: 24px;
  border-radius: 12px;
  overflow: auto;
  max-height: 500px;
  box-shadow: inset 0 2px 8px rgba(0, 0, 0, 0.08);
}

.custom-category-tree {
  background-color: transparent;
}

.custom-category-tree .el-tree-node {
  margin: 12px 0;
}

.tree-node-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
}

.tree-node-content:hover {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-3px);
  border-color: #93c5fd;
}

.node-drag-icon {
  color: #94a3b8;
  cursor: move;
  font-size: 18px;
  transition: all 0.3s ease;
}

.node-drag-icon:hover {
  color: #4f46e5;
  transform: scale(1.2);
}

.node-main {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.node-icon {
  color: #4f46e5;
  font-size: 20px;
  transition: all 0.3s ease;
}

.tree-node-content:hover .node-icon {
  transform: rotate(15deg);
}

.node-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  transition: all 0.3s ease;
}

.tree-node-content:hover .node-name {
  color: #4f46e5;
  transform: translateX(4px);
}

.node-meta {
  display: flex;
  align-items: center;
  gap: 16px;
}

.node-count {
  font-size: 13px;
  color: #64748b;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  padding: 4px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.tree-node-content:hover .node-count {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #3b82f6;
  font-weight: 600;
}

.node-actions {
  display: flex;
  gap: 10px;
}

.node-actions .el-button {
  padding: 6px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.node-actions .el-button:hover {
  transform: scale(1.15);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.16);
}

.form-card .el-form-item {
  margin-bottom: 24px;
}

.form-card .el-form-item__label {
  font-weight: 500;
  color: #606266;
  font-size: 14px;
}

.form-card .el-input__wrapper,
.form-card .el-select__wrapper {
  border-radius: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid #dcdfe6;
}

.form-card .el-input__wrapper:hover,
.form-card .el-select__wrapper:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  border-color: #c6e2ff;
}

.form-card .el-input__wrapper.is-focus,
.form-card .el-select__wrapper.is-focus {
  box-shadow: 0 4px 12px rgba(30, 64, 175, 0.25);
  border-color: #3B82F6;
}

.form-card .el-textarea__inner {
  border-radius: 8px;
  resize: vertical;
  min-height: 120px;
}

/* 分类树形结构样式 */
.category-tree-container {
  background-color: #fafafa;
  padding: 20px;
  border-radius: 8px;
  overflow: auto;
  max-height: 500px;
}

.custom-category-tree {
  background-color: transparent;
}

.custom-category-tree .el-tree-node {
  margin: 8px 0;
}

.tree-node-content {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  background-color: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.tree-node-content:hover {
  background-color: #f0f9ff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.node-drag-icon {
  color: #909399;
  cursor: move;
  font-size: 16px;
  transition: all 0.3s ease;
}

.node-drag-icon:hover {
  color: #3B82F6;
  transform: scale(1.1);
}

.node-main {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.node-icon {
  color: #3B82F6;
  font-size: 16px;
}

.node-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.node-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.node-count {
  font-size: 12px;
  color: #909399;
  background-color: #f5f7fa;
  padding: 2px 8px;
  border-radius: 10px;
}

.node-actions {
  display: flex;
  gap: 8px;
}

.node-actions .el-button {
  padding: 4px;
  transition: all 0.3s ease;
}

.node-actions .el-button:hover {
  transform: scale(1.1);
}

/* 权限管理样式 */
.permission-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.roles-table {
  margin-bottom: 0;
}

.permission-assignment {
  background-color: #fafafa;
  padding: 20px;
  border-radius: 8px;
}

.permission-checkboxes {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
}

.permission-checkbox-item {
  background-color: #ffffff;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.permission-checkbox-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.permission-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.permission-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.permission-desc {
  font-size: 12px;
  color: #909399;
}

/* 日志管理样式 */
.logs-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.logs-filters {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.log-search-input {
  min-width: 300px;
}

.logs-table {
  margin-bottom: 0;
}

/* 保存按钮样式 */
.settings-save-section {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  padding: 24px;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  margin-top: 24px;
}

.save-button,
.reset-button {
  font-size: 16px;
  font-weight: 600;
  padding: 12px 32px;
  border-radius: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border: none;
}

.save-button {
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
}

.save-button:hover {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(30, 64, 175, 0.3);
}

.reset-button {
  background: linear-gradient(135deg, #64748b 0%, #94a3b8 100%);
  color: #ffffff;
}

.reset-button:hover {
  background: linear-gradient(135deg, #94a3b8 0%, #cbd5e1 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .system-settings-tabs .el-tabs__nav {
    flex-wrap: nowrap;
    overflow-x: auto;
  }
  
  .system-settings-tabs .el-tabs__item {
    margin-right: 20px;
  }
  
  .permission-checkboxes {
    grid-template-columns: 1fr;
  }
  
  .logs-filters {
    flex-direction: column;
    align-items: stretch;
  }
  
  .log-search-input {
    min-width: auto;
  }
  
  .settings-save-section {
    flex-direction: column;
  }
  
  .save-button,
  .reset-button {
    width: 100%;
  }
}

/* 分类拖拽视觉反馈 */
.el-tree__drop-indicator {
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
  height: 2px;
  border-radius: 2px;
}

.el-tree__drop-indicator::before {
  content: none;
}

.custom-category-tree .el-tree-node__content {
  height: auto;
  padding: 0;
}

.custom-category-tree .el-tree-node__expand-icon {
  font-size: 14px;
  color: #909399;
}

.custom-category-tree .el-tree-node__expand-icon.expanded {
  color: #3B82F6;
}

/* 商品项样式 */
.product-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.product-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-description {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 分类项样式 */
.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-icon-small {
  color: #67c23a;
  font-size: 16px;
}

.category-name {
  font-weight: 500;
}

/* 价格样式 */
.price-text {
  color: #f56c6c;
  font-weight: 600;
}

/* 操作按钮样式 */
.el-table .el-button {
  margin-right: 8px;
  margin-bottom: 4px;
}

/* 商品管理页面样式 */
.product-management-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  gap: 16px;
  flex-wrap: wrap;
  padding: 20px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
}

.view-toggle {
  display: flex;
  gap: 12px;
  align-items: center;
}

.view-toggle .el-radio-group {
  background: #ffffff;
  border-radius: 12px;
  padding: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.view-toggle .el-radio-button__inner {
  border: none;
  background: transparent;
  color: #64748b;
  font-weight: 600;
  transition: all 0.3s ease;
  border-radius: 8px;
}

.view-toggle .el-radio-button__inner:hover {
  color: #1E40AF;
  background: #eff6ff;
}

.view-toggle .el-radio-button.is-active .el-radio-button__inner {
  color: #ffffff;
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
  box-shadow: 0 4px 12px rgba(30, 64, 175, 0.25);
}

/* 批量操作样式 */
.batch-operations {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border: 2px solid #3B82F6;
  border-radius: 12px;
  color: #1E40AF;
  box-shadow: 0 4px 12px rgba(30, 64, 175, 0.15);
  transition: all 0.3s ease;
}

.batch-operations:hover {
  box-shadow: 0 6px 16px rgba(30, 64, 175, 0.25);
}

.selected-count {
  font-weight: 700;
  font-size: 16px;
}

/* 表格样式优化 */
.product-management-card {
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  overflow: hidden;
}

.el-table {
  background: transparent;
  border-radius: 12px;
  overflow: hidden;
}

.el-table__header-wrapper th {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  font-weight: 700;
  color: #1E40AF;
  border-bottom: 2px solid #3B82F6;
  font-size: 14px;
  padding: 16px 0;
}

.el-table__body-wrapper tr {
  transition: all 0.3s ease;
}

.el-table__body-wrapper tr:nth-child(even) {
  background: #f8fafc;
}

.el-table__body-wrapper tr:hover {
  background: #eff6ff;
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(30, 64, 175, 0.15);
}

.el-table__body-wrapper td {
  border-bottom: 1px solid #e2e8f0;
  padding: 16px 0;
  font-size: 14px;
  color: #475569;
}

.product-name-link {
  color: #1E40AF;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.3s ease;
}

.product-name-link:hover {
  color: #3B82F6;
  text-decoration: underline;
}

.product-no-image-small {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  border-radius: 8px;
  color: #94a3b8;
  cursor: pointer;
  transition: all 0.3s ease;
}

.product-no-image-small:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
  padding: 16px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.custom-pagination {
  --el-pagination-background-color: transparent;
  --el-pagination-page-size-options-hover-bg-color: #eff6ff;
  --el-pagination-item-bg-color: transparent;
  --el-pagination-item-active-bg-color: #1E40AF;
  --el-pagination-item-active-color: #ffffff;
  --el-pagination-hover-color: #3B82F6;
}

.custom-pagination .el-pagination__sizes .el-input__wrapper {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.custom-pagination .el-pagination__prev, 
.custom-pagination .el-pagination__next {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.custom-pagination .el-pagination__prev:hover, 
.custom-pagination .el-pagination__next:hover {
  background: #eff6ff;
  color: #1E40AF;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 商品快速预览样式 */
.quick-preview-content {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

@media (max-width: 768px) {
  .quick-preview-content {
    flex-direction: column;
  }
}

.preview-image-section {
  flex: 1;
  min-width: 300px;
  background: #f8fafc;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.preview-no-image {
  width: 100%;
  height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e2e8f0 0%, #cbd5e1 100%);
  border-radius: 8px;
  color: #64748b;
}

.preview-no-image .el-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.preview-info-section {
  flex: 1;
  min-width: 300px;
}

.preview-title {
  font-size: 24px;
  font-weight: 700;
  color: #1E40AF;
  margin-bottom: 16px;
}

.preview-price {
  font-size: 32px;
  font-weight: 700;
  color: #f56c6c;
  margin-bottom: 20px;
}

.preview-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  border-left: 3px solid #3B82F6;
}

.preview-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.preview-meta .el-icon {
  color: #3B82F6;
  font-size: 18px;
}

.preview-status {
  margin-bottom: 24px;
}

.preview-description {
  background: #f8fafc;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.preview-description h3 {
  margin-top: 0;
  color: #1E40AF;
  margin-bottom: 12px;
}

.preview-description p {
  color: #64748b;
  line-height: 1.6;
  margin: 0;
}

.preview-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

/* 商品卡片样式（商品管理页面） */
.product-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(500px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.product-card {
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  overflow: hidden;
}

.product-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.16);
}

.product-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 0 16px;
}

.product-checkbox {
  margin-left: auto;
}

.product-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin: 16px 0;
}

.product-image-section {
  position: relative;
  width: 100%;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  cursor: pointer;
  transition: all 0.3s ease;
}

.product-card:hover .product-image-section {
  transform: scale(1.03);
}

.product-card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.3s ease;
}

.product-no-image {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

.product-no-image .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #cbd5e1;
}

.product-info-section {
  flex: 1;
  min-width: 0;
  padding: 0 16px;
}

.product-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 12px 0;
  color: #1E40AF;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
  transition: color 0.3s ease;
  cursor: pointer;
}

.product-card:hover .product-title {
  color: #3B82F6;
}

.product-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 16px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  line-height: 1.5;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
  border-left: 3px solid #3B82F6;
}

.meta-item {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #475569;
  font-weight: 500;
}

.meta-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
  color: #3B82F6;
}

.product-price {
  margin-top: auto;
  padding: 12px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 8px;
  display: inline-block;
  margin-bottom: 12px;
}

.price-text {
  font-size: 24px;
  font-weight: 700;
  color: #92400e;
}

.product-card .product-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  padding: 0 16px 16px;
  width: 100%;
  box-sizing: border-box;
}

.product-card .product-actions .el-button {
  width: 100%;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: none;
  font-size: 14px;
  padding: 10px 16px;
  white-space: nowrap;
  overflow: visible;
}

.product-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.product-actions .el-button[type="primary"] {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.product-actions .el-button[type="warning"] {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
}

.product-actions .el-button[type="danger"] {
  background: linear-gradient(135deg, #EF4444 0%, #F87171 100%);
}

.product-actions .el-button[type="success"] {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
}

.product-card .product-actions .el-button:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.product-card .product-actions .el-button:active {
  transform: translateY(0) scale(0.98);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 状态标签样式 */
.status-tag {
  border-radius: 20px;
  font-weight: 600;
  font-size: 14px;
  padding: 8px 16px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.status-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.status-icon {
  margin-right: 6px;
  font-size: 16px;
  vertical-align: middle;
}

.status-approved {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
  border-color: #10B981;
}

.status-rejected {
  background: linear-gradient(135deg, #EF4444 0%, #F87171 100%);
  border-color: #EF4444;
}

.status-pending {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
  border-color: #F59E0B;
}

.mr-1 {
  margin-right: 4px;
}

/* 圆角按钮 */
.el-button--circle {
  padding: 8px;
}

/* 响应式设计 */
@media screen and (max-width: 1200px) {
  .stats-cards {
    gap: 16px;
  }
  
  .stat-card {
    min-width: 220px;
  }
  
  .quick-actions {
    gap: 16px;
  }
  
  .quick-card {
    min-width: 260px;
  }
  
  .product-cards {
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
  }
  
  .search-input {
    width: 280px;
  }
}

@media screen and (max-width: 992px) {
  .el-main {
    padding: 24px;
  }
  
  .search-input {
    width: 240px;
  }
  
  .stats-cards {
    flex-direction: column;
  }
  
  .stat-card {
    min-width: auto;
  }
  
  .quick-actions {
    grid-template-columns: 1fr;
  }
  
  .metrics-chart-container {
    height: 350px;
  }
  
  .activity-item {
    padding: 16px;
  }
  
  .product-cards {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
  }
  
  .search-filter {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .search-input {
    width: auto;
  }
  
  .batch-operation {
    flex-wrap: wrap;
    gap: 12px;
  }
  
  .product-actions {
    flex-direction: column;
    gap: 8px;
  }
}

@media screen and (max-width: 768px) {
  .el-main {
    padding: 16px;
  }
  
  .page-header {
    margin-bottom: 24px;
    padding-bottom: 12px;
  }
  
  .page-header h2 {
    font-size: 20px;
  }
  
  .search-filter {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    padding: 16px;
  }
  
  .search-input {
    width: auto;
  }
  
  .stats-cards {
    gap: 16px;
    margin-bottom: 24px;
  }
  
  .stat-card {
    min-width: auto;
    border-radius: 12px;
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
    font-size: 24px;
  }
  
  .quick-actions {
    gap: 16px;
    margin-bottom: 24px;
  }
  
  .metrics-card {
    margin-bottom: 24px;
  }
  
  .metrics-chart-container {
    height: 300px;
    padding: 12px;
  }
  
  .activity-list {
    gap: 12px;
  }
  
  .activity-item {
    padding: 14px;
    border-radius: 8px;
  }
  
  .activity-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
    margin-right: 12px;
  }
  
  .activity-title {
    font-size: 14px;
  }
  
  .activity-desc {
    font-size: 13px;
  }
  
  /* 商品审核页面特定响应式样式 */
  .product-cards {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .product-card {
    border-radius: 12px;
  }
  
  .product-image-section {
    height: 180px;
  }
  
  .product-title {
    font-size: 16px;
  }
  
  .product-meta {
    padding: 10px;
  }
  
  .product-price {
    padding: 10px;
  }
  
  .price-text {
    font-size: 20px;
  }
  
  .product-tabs .el-tabs {
    padding: 4px;
  }
  
  .product-tabs .el-tabs__item {
    padding: 8px 16px;
    font-size: 13px;
  }
  
  .status-tag {
    font-size: 12px;
    padding: 6px 12px;
  }
}

@media screen and (max-width: 480px) {
  .el-main {
    padding: 12px;
  }
  
  .stat-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .stat-icon {
    align-self: center;
  }
  
  .stat-change {
    align-self: center;
  }
  
  .quick-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 12px;
  }
  
  .quick-icon {
    margin-right: 0;
  }
}

/* 快捷操作样式 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.quick-card {
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  overflow: hidden;
}

.quick-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

.quick-content {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 4px;
}

.quick-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-right: 20px;
  box-shadow: 0 6px 16px rgba(30, 64, 175, 0.25);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.quick-card:hover .quick-icon {
  transform: scale(1.1) rotate(5deg);
}

.quick-icon.user-icon {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.25);
}

.quick-icon.chart-icon {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
  box-shadow: 0 6px 16px rgba(16, 185, 129, 0.25);
}

.quick-icon.setting-icon {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
  box-shadow: 0 6px 16px rgba(245, 158, 11, 0.25);
}

.quick-info {
  flex: 1;
}

.quick-title {
  font-size: 18px;
  font-weight: 600;
  color: #1E40AF;
  margin-bottom: 6px;
  transition: all 0.3s ease;
}

.quick-card:hover .quick-title {
  color: #3B82F6;
}

.quick-desc {
  font-size: 14px;
  color: #64748b;
  line-height: 1.5;
}

.quick-card .el-button {
  border-radius: 8px;
  padding: 8px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
  box-shadow: 0 4px 12px rgba(30, 64, 175, 0.3);
}

.quick-card .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(30, 64, 175, 0.4);
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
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
  color: #303133;
}

.card-actions {
  display: flex;
  gap: 8px;
}

/* 关键指标趋势样式 */
.metrics-card {
  margin-bottom: 32px;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.metrics-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.metrics-chart-container {
  position: relative;
  height: 450px;
  width: 100%;
  padding: 16px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  margin-top: 16px;
}

.metrics-chart {
  width: 100%;
  height: 100%;
}

.metrics-table {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.metric-row {
  display: grid;
  grid-template-columns: 120px repeat(4, 1fr) 80px;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #e2e8f0;
  background: #ffffff;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.metric-row:last-child {
  border-bottom: none;
}

.metric-row:hover {
  background: #f8fafc;
  transform: translateX(4px);
}

.metric-name {
  font-size: 14px;
  color: #475569;
  font-weight: 600;
}

.metric-value {
  font-size: 16px;
  font-weight: 700;
  color: #1E40AF;
  text-align: center;
}

.metric-trend {
  font-size: 14px;
  font-weight: 600;
  text-align: center;
}

.metric-trend.positive {
  color: #10B981;
}

.metric-trend.negative {
  color: #EF4444;
}

/* 分类视图切换样式 */
.category-views {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-bottom: 24px;
}

/* 商品标签页样式 */
.product-tabs {
  margin-bottom: 24px;
}

.product-tabs .el-tabs {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  padding: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
}

.product-tabs .el-tabs__nav {
  margin: 0;
}

.product-tabs .el-tabs__item {
  border-radius: 8px;
  font-weight: 600;
  color: #64748b;
  margin: 0 4px;
  transition: all 0.3s ease;
  padding: 10px 20px;
}

.product-tabs .el-tabs__item:hover {
  color: #1E40AF;
  background: #eff6ff;
}

.product-tabs .el-tabs__item.is-active {
  color: #ffffff;
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
  box-shadow: 0 2px 8px rgba(30, 64, 175, 0.3);
}

.product-tabs .el-tabs__active-bar {
  display: none;
}

/* 分类树卡片样式 */
.category-tree-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

/* 树节点样式 */
.tree-node-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 8px 0;
}

.node-main {
  display: flex;
  align-items: center;
  flex: 1;
}

.node-icon {
  margin-right: 8px;
  color: #409eff;
  font-size: 16px;
}

.node-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.node-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0 16px;
}

.node-count {
  font-size: 13px;
  color: #909399;
}

.node-actions {
  display: flex;
  gap: 8px;
}

/* 商品卡片列表样式 */
.product-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.product-card {
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  overflow: hidden;
}

/* 商品审核页面操作按钮样式 */
.product-card .product-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
  padding: 12px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
  margin: 0 -12px -12px;
  border-radius: 0 0 12px 12px;
}

.product-card .product-actions .el-button {
  flex: 1;
  max-width: 100px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: none;
  height: 36px;
}

.product-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.16);
}

.product-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 0 4px;
}

.product-checkbox {
  margin-left: auto;
}

/* 状态标签样式 */
.status-tag {
  border-radius: 20px;
  font-weight: 600;
  font-size: 14px;
  padding: 8px 16px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.status-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.status-icon {
  margin-right: 6px;
  font-size: 16px;
  vertical-align: middle;
}

.status-approved {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
  border-color: #10B981;
}

.status-rejected {
  background: linear-gradient(135deg, #EF4444 0%, #F87171 100%);
  border-color: #EF4444;
}

.status-pending {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
  border-color: #F59E0B;
}

.mr-1 {
  margin-right: 4px;
}

.product-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin: 16px 0;
}

.product-image-section {
  position: relative;
  width: 100%;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  cursor: pointer;
  transition: all 0.3s ease;
}

.product-card:hover .product-image-section {
  transform: scale(1.03);
}

.product-card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.3s ease;
}

.product-no-image {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

.product-no-image .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #cbd5e1;
}

.product-info-section {
  flex: 1;
  min-width: 0;
  padding: 0 4px;
}

.product-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 12px 0;
  color: #1E40AF;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
  transition: color 0.3s ease;
}

.product-card:hover .product-title {
  color: #3B82F6;
}

.product-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 16px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  line-height: 1.5;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
  border-left: 3px solid #3B82F6;
}

.meta-item {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #475569;
  font-weight: 500;
}

.meta-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
  color: #3B82F6;
}

.product-price {
  margin-top: auto;
  padding: 12px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 8px;
  display: inline-block;
  margin-bottom: 12px;
}

.price-text {
  font-size: 24px;
  font-weight: 700;
  color: #92400e;
}

.product-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
  padding: 12px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
  margin: 0 -12px -12px;
  border-radius: 0 0 12px 12px;
}

.product-actions .el-button {
  flex: 1;
  max-width: 100px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: none;
  height: 36px;
}

.product-actions .el-button[type="primary"] {
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
}

.product-actions .el-button[type="success"] {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
}

.product-actions .el-button[type="danger"] {
  background: linear-gradient(135deg, #EF4444 0%, #F87171 100%);
}

.product-actions .el-button:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.product-actions .el-button:active {
  transform: translateY(0) scale(0.98);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.product-actions .el-button[type="primary"]:hover {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
}

.product-actions .el-button[type="success"]:hover {
  background: linear-gradient(135deg, #34D399 0%, #6EE7B7 100%);
}

.product-actions .el-button[type="danger"]:hover {
  background: linear-gradient(135deg, #F87171 0%, #FCA5A5 100%);
}

/* 最近活动样式 */
.activity-card {
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 最近活动标签页样式 */
.card-actions .el-tabs {
  height: 32px;
}

.card-actions .el-tabs__nav {
  height: 32px;
}

.card-actions .el-tabs__item {
  height: 32px;
  line-height: 32px;
  padding: 0 16px;
  font-size: 13px;
  box-sizing: border-box;
}

.card-actions .el-tabs__item.is-active {
  height: 32px;
  line-height: 32px;
}

.activity-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 8px 0;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  padding: 20px;
  background-color: #ffffff;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e2e8f0;
}

.activity-item:hover {
  background-color: #f8fafc;
  transform: translateX(6px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.activity-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  margin-right: 20px;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.activity-icon.user-icon {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
}

.activity-icon.approve-icon {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
}

.activity-icon.publish-icon {
  background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
}

.activity-icon.transaction-icon {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
}

.activity-icon.system-icon {
  background: linear-gradient(135deg, #6B7280 0%, #9CA3AF 100%);
}

.activity-icon.warning-icon {
  background: linear-gradient(135deg, #EF4444 0%, #F87171 100%);
}

.activity-icon.feedback-icon {
  background: linear-gradient(135deg, #8B5CF6 0%, #A78BFA 100%);
}

.activity-icon.offline-icon {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: 16px;
  font-weight: 600;
  color: #1E40AF;
  margin-bottom: 6px;
  line-height: 1.3;
}

.activity-desc {
  font-size: 14px;
  color: #475569;
  margin-bottom: 10px;
  line-height: 1.5;
}

.activity-time {
  font-size: 13px;
  color: #94A3B8;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.activity-time::before {
  content: "•";
  color: #CBD5E1;
  font-size: 16px;
  line-height: 1;
}

/* 滚动条样式 */
.el-main::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

.el-main::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.el-main::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

.el-main::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 加载状态样式 */
.loading-state {
  padding: 20px;
}

/* 关键指标趋势 */
.metrics-table {
  width: 100%;
}

.metric-row {
  display: flex;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  align-items: center;
}

.metric-row:last-child {
  border-bottom: none;
}

.metric-name {
  width: 120px;
  font-weight: 600;
  color: #303133;
  margin-right: 24px;
}

.metric-value {
  flex: 1;
  text-align: center;
  font-size: 16px;
  color: #606266;
}

.metric-trend {
  width: 80px;
  text-align: right;
  font-weight: 600;
  font-size: 14px;
}

.metric-trend.positive {
  color: #67c23a;
}

.metric-trend.negative {
  color: #f56c6c;
}

.metric-trend.neutral {
  color: #909399;
}

/* 活动卡片样式 */
.activity-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.activity-item:hover {
  background-color: #f0f2f5;
  transform: translateX(4px);
}

.activity-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  margin-right: 16px;
  flex-shrink: 0;
}

.activity-icon.user-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.activity-icon.product-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.activity-icon.transaction-icon {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.activity-icon.system-icon {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.activity-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
  line-height: 1.4;
}

.activity-time {
  font-size: 12px;
  color: #909399;
}
</style>