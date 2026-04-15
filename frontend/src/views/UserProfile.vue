<template>
  <div class="user-profile">
    <div class="profile-layout">
      <!-- 左侧边栏 -->
      <aside class="profile-sidebar">
        <!-- 用户信息卡片 -->
        <div class="user-card">
          <div class="avatar-container">
            <div class="user-avatar-wrapper" @click="handleAvatarClick">
      <el-avatar 
        :size="100" 
        class="user-avatar"
        :src="userInfo.avatar ? userInfo.avatar : null"
      >
        {{ !userInfo.avatar && userInfo.username ? userInfo.username.charAt(0).toUpperCase() : '' }}
      </el-avatar>
      <div class="avatar-overlay" v-if="isCurrentUser">
        <span class="overlay-icon"><Camera /></span>
        <span class="overlay-text">更换头像</span>
      </div>
    </div>
          </div>
          
          <h3 class="user-name">{{ userInfo.username }}</h3>
          <span class="user-role">普通用户</span>
          
          <!-- 信用等级 -->
          <div class="credit-level" v-if="creditInfo.currentLevel">
            <el-avatar 
              :size="32" 
              :class="getCreditLevelClass(creditInfo.currentLevel)"
            >
              {{ creditInfo.currentLevel.charAt(0) }}
            </el-avatar>
            <span class="credit-level-text">{{ creditInfo.currentLevel }} ({{ creditInfo.currentScore }}分)</span>
          </div>
          
          <!-- 用户统计 -->
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-number">{{ products.length }}</span>
              <span class="stat-label">发布商品</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ reviews.length }}</span>
              <span class="stat-label">评价数量</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ userInfo.fanCount || 0 }}</span>
              <span class="stat-label">粉丝</span>
            </div>
          </div>
          
          <!-- 操作按钮区域 -->
          <div class="action-buttons">
            <!-- 编辑资料按钮 -->
            <el-button 
              v-if="isCurrentUser" 
              link
              class="edit-profile-btn"
              @click="activeTab = 'settings'"
            >
              编辑资料
            </el-button>
            <!-- 关注/取消关注按钮 -->
            <el-button 
              v-else
              :type="isFollowing ? 'default' : 'primary'"
              :class="['follow-btn', { 'active': isFollowing }]"
              @click="toggleFollow"
            >
              {{ isFollowing ? '已关注' : '关注' }}
            </el-button>
          </div>
        </div>
        
        <!-- 导航菜单 -->
        <nav class="profile-nav">
          <a 
            class="nav-item" 
            :class="{ active: activeTab === 'my-products' }" 
            @click="activeTab = 'my-products'"
          >
            <span class="nav-icon"><Box /></span>
            {{ isCurrentUser ? '我的商品' : '商品' }}
          </a>
          <!-- 只有当前用户可以查看我的预定 -->
          <a 
            v-if="isCurrentUser"
            class="nav-item" 
            :class="{ active: activeTab === 'my-reservations' }" 
            @click="activeTab = 'my-reservations'"
          >
            <span class="nav-icon"><Clock /></span>
            我的预定
          </a>
          <!-- 只有当前用户可以查看交易记录 -->
          <a 
            v-if="isCurrentUser"
            class="nav-item" 
            :class="{ active: activeTab === 'my-transactions' }" 
            @click="activeTab = 'my-transactions'"
          >
            <span class="nav-icon"><ShoppingCart /></span>
            我的交易
          </a>
          <!-- 只有当前用户可以查看收藏 -->
          <a 
            v-if="isCurrentUser"
            class="nav-item" 
            :class="{ active: activeTab === 'my-favorites' }" 
            @click="activeTab = 'my-favorites'"
          >
            <span class="nav-icon"><StarFilled /></span>
            我的收藏
          </a>
          <!-- 只有当前用户可以查看活动 -->
          <a 
            v-if="isCurrentUser"
            class="nav-item" 
            :class="{ active: activeTab === 'my-activities' }" 
            @click="activeTab = 'my-activities'"
          >
            <span class="nav-icon"><Calendar /></span>
            我的活动
          </a>
          <a 
            class="nav-item" 
            :class="{ active: activeTab === 'my-reviews' }" 
            @click="activeTab = 'my-reviews'"
          >
            <span class="nav-icon"><Star /></span>
            {{ isCurrentUser ? '我的评价' : '评价' }}
          </a>
          <!-- 信用管理入口 -->
          <a 
            v-if="isCurrentUser"
            class="nav-item" 
            :class="{ active: activeTab === 'credit' }" 
            @click="activeTab = 'credit'"
          >
            <span class="nav-icon"><Star /></span>
            信用管理
          </a>
          <!-- 只有当前用户可以查看个人设置 -->
          <a 
            v-if="isCurrentUser" 
            class="nav-item" 
            :class="{ active: activeTab === 'settings' }" 
            @click="activeTab = 'settings'"
          >
            <span class="nav-icon"><Setting /></span>
            个人设置
          </a>
        </nav>
      </aside>
      
      <!-- 右侧主内容区 -->
      <main class="profile-main">
        <!-- 内容头部 -->
        <div class="content-header">
          <h2 class="content-title">{{ tabTitle }}</h2>
          <div class="content-actions">
            <el-button 
              v-if="activeTab === 'my-products' && isCurrentUser" 
              type="primary" 
              @click="$router.push('/publish')"
            >
              <el-icon><Plus /></el-icon>发布新商品
            </el-button>
          </div>
        </div>
        
        <!-- 内容区域 -->
        <div class="content-body">
          <!-- 我的商品 -->
          <div v-if="activeTab === 'my-products'" class="tab-panel">
            <!-- 状态筛选 -->
            <div class="status-filters">
              <span 
                v-for="filter in productStatusFilters" 
                :key="filter.value"
                class="status-filter"
                :class="{ active: productFilter === filter.value }"
                @click="productFilter = filter.value"
              >
                {{ filter.label }}
              </span>
            </div>
            
            <!-- 商品管理表格 -->
            <div class="products-table">
              <!-- 表格头部 -->
              <div class="table-header">
                <div class="header-item" style="width: 50%;">商品信息</div>
                <div class="header-item" style="width: 15%;">状态</div>
                <div class="header-item" style="width: 15%;">价格</div>
                <div class="header-item" style="width: 20%;">操作</div>
              </div>
              
              <!-- 商品列表 -->
              <div class="table-body">
                <div 
                  v-for="product in filteredProducts" 
                  :key="product.id"
                  class="product-row"
                >
                  <div class="product-info">
                    <div class="product-image">
                      <el-image
                        :src="product.image || ''"
                        fit="cover"
                        lazy
                        :fallback="''"
                        class="product-img"
                      ></el-image>
                    </div>
                    <div class="product-details">
                      <h4 class="product-title">{{ product.name || '未命名商品' }}</h4>
                      <p class="product-desc">{{ product.description || '暂无描述' }}</p>
                      <div class="product-meta">
                        <span class="product-date">{{ formatDate(product.createdAt || new Date()) }}</span>
                      </div>
                    </div>
                  </div>
                  
                  <div class="product-status">
                    <span 
                      class="status-badge"
                      :class="getStatusClass(product.status)"
                    >
                      {{ getProductStatusText(product.status) }}
                    </span>
                  </div>
                  
                  <div class="product-price">¥{{ product.price || 0 }}</div>
                  
                  <div class="product-actions" v-if="isCurrentUser">
                    <!-- 已预订状态：卖家可以确认交易 -->
                    <button 
                      v-if="product.status === 2"
                      class="action-btn confirm"
                      @click="handleConfirmReservation(product.id)"
                      title="确认交易"
                    >
                      <el-icon><Check /></el-icon>确认交易
                    </button>
                    <!-- 交易中状态：卖家可以完成交易 -->
                    <button 
                      v-if="product.status === 3"
                      class="action-btn complete"
                      @click="handleCompleteReservation(product.id)"
                      title="完成交易"
                    >
                      <el-icon><Check /></el-icon>完成交易
                    </button>
                    <!-- 可交易状态：编辑和删除 -->
                    <template v-if="product.status === 1">
                      <button 
                        class="action-btn edit"
                        @click="editProduct(product.id)"
                        title="编辑商品"
                      >
                        <el-icon><Edit /></el-icon>编辑
                      </button>
                      <button 
                        class="action-btn delete"
                        @click="deleteProduct(product.id)"
                        title="删除商品"
                      >
                        <el-icon><Delete /></el-icon>删除
                      </button>
                    </template>
                  </div>
                </div>
                
                <!-- 空状态 -->
                <div v-if="filteredProducts.length === 0" class="empty-state">
                  <div class="empty-content">
                    <div class="empty-icon">📦</div>
                    <div class="empty-title">暂无商品</div>
                    <div class="empty-desc">您还没有发布任何商品，点击下方按钮发布新商品吧！</div>
                    <el-button 
                      v-if="isCurrentUser"
                      type="primary" 
                      @click="$router.push('/publish')"
                      class="primary-btn"
                      style="margin-top: 16px;"
                    >
                      <el-icon><Plus /></el-icon>发布新商品
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 我的预定 -->
          <div v-else-if="activeTab === 'my-reservations'" class="tab-panel">
            <div class="reservations-list" v-loading="reservationsLoading">
              <div 
                v-for="reservation in myReservations" 
                :key="reservation.id"
                class="reservation-card"
                @click="$router.push(`/product/${reservation.product.id}`)"
              >
                <div class="reservation-product">
                  <el-image
                    :src="reservation.product.images?.[0] || ''"
                    fit="cover"
                    class="product-image"
                  >
                    <template #error>
                      <div class="no-image-placeholder"></div>
                    </template>
                  </el-image>
                  <div class="product-info">
                    <div class="product-title">{{ reservation.product.title }}</div>
                    <div class="product-price">¥{{ reservation.product.price }}</div>
                    <div class="reservation-time">预定时间: {{ formatDate(reservation.createdAt) }}</div>
                  </div>
                </div>
                <div class="reservation-status">
                  <span 
                    class="status-badge"
                    :class="getReservationStatusClass(reservation.status)"
                  >
                    {{ getReservationStatusText(reservation.status) }}
                  </span>
                </div>
                <div class="reservation-actions">
                  <!-- 待确认状态：买家可以取消预定 -->
                  <button 
                    v-if="reservation.status === 0"
                    class="action-btn cancel"
                    @click.stop="handleCancelReservation(reservation.product.id)"
                  >
                    取消预定
                  </button>
                  <!-- 交易中状态：买家可以完成交易 -->
                  <button 
                    v-if="reservation.status === 1"
                    class="action-btn complete"
                    @click.stop="handleCompleteReservation(reservation.product.id)"
                  >
                    完成交易
                  </button>
                </div>
              </div>
              
              <!-- 空状态 -->
              <div v-if="myReservations.length === 0 && !reservationsLoading" class="empty-state">
                <div class="empty-content">
                  <div class="empty-icon">📋</div>
                  <div class="empty-title">暂无预定</div>
                  <div class="empty-desc">您还没有预定任何商品，去逛逛看吧！</div>
                  <el-button 
                    type="primary" 
                    @click="$router.push('/')"
                    class="primary-btn"
                    style="margin-top: 16px;"
                  >
                    去逛逛
                  </el-button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 我的交易 -->
          <div v-else-if="activeTab === 'my-transactions'" class="tab-panel">
            <!-- 状态筛选 -->
            <div class="status-filters">
              <span 
                v-for="filter in transactionStatusFilters" 
                :key="filter.value"
                class="status-filter"
                :class="{ active: transactionFilter === filter.value }"
                @click="transactionFilter = filter.value"
              >
                {{ filter.label }}
              </span>
            </div>
            
            <!-- 订单列表 -->
            <div class="orders-list">
              <div 
                v-for="transaction in filteredTransactions" 
                :key="transaction.id"
                class="order-card"
              >
                <!-- 订单头部 -->
                <div class="order-header">
                  <div class="order-info">
                    <span class="order-id">订单号: {{ transaction.id }}</span>
                    <span class="order-date">{{ formatDate(transaction.createdAt) }}</span>
                  </div>
                  <span 
                    class="order-status"
                    :class="getOrderStatusClass(transaction.status)"
                  >
                    {{ getStatusText(transaction.status) }}
                  </span>
                </div>
                
                <!-- 订单商品 -->
                <div class="order-product">
                  <div class="product-image">
                      <el-image
                        :src="transaction.productImage || ''"
                        fit="cover"
                        lazy
                        :fallback="''"
                      >
                        <template #error>
                          <div class="no-image-placeholder"></div>
                        </template>
                      </el-image>
                    </div>
                    <div class="product-details">
                      <h4 class="product-title">{{ transaction.productName || '未知商品' }}</h4>
                    <div class="product-specs">
                      <span>单价: ¥{{ transaction.price }}</span>
                    </div>
                    <div class="product-meta">
                      <span class="user-info">
                        <template v-if="transaction.buyerId === userInfo.id">
                          卖家: <span class="clickable" @click="goToUserProfile(transaction.sellerId)">
                            {{ transaction.sellerName || '未知' }}
                          </span>
                        </template>
                        <template v-else>
                          买家: <span class="clickable" @click="goToUserProfile(transaction.buyerId)">
                            {{ transaction.buyerName || '未知' }}
                          </span>
                        </template>
                      </span>
                    </div>
                  </div>
                </div>
                
                <!-- 订单底部 -->
                <div class="order-footer">
                  <div class="order-total">总计: ¥{{ transaction.price }}</div>
                  <div class="order-actions">
                    <el-button size="small" type="primary" @click="viewTransaction(transaction.id)">
                      详情
                    </el-button>
                    
                    <!-- 待确认状态 (0) -->
                    <template v-if="transaction.status === 0">
                      <!-- 卖家操作：确认或取消 -->
                      <template v-if="transaction.sellerId === userInfo.id">
                        <el-button
                          size="small"
                          type="success"
                          @click="confirmTransaction(transaction.id)"
                        >
                          确认交易
                        </el-button>
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                      
                      <!-- 买家操作：只能取消 -->
                      <template v-else-if="transaction.buyerId === userInfo.id">
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                    </template>
                    
                    <!-- 进行中状态 (1) -->
                    <template v-else-if="transaction.status === 1">
                      <!-- 卖家操作：标记已完成 -->
                      <template v-if="transaction.sellerId === userInfo.id">
                        <el-button
                          size="small"
                          type="success"
                          @click="markAsCompleted(transaction.id)"
                        >
                          标记已完成
                        </el-button>
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                      
                      <!-- 买家操作：标记已完成 -->
                      <template v-else-if="transaction.buyerId === userInfo.id">
                        <el-button
                          size="small"
                          type="success"
                          @click="markAsCompleted(transaction.id)"
                        >
                          确认收货
                        </el-button>
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                    </template>
                  </div>
                </div>
              </div>
              
              <!-- 空状态 -->
              <div v-if="filteredTransactions.length === 0" class="empty-state">
                <el-empty description="暂无交易记录"></el-empty>
              </div>
            </div>
          </div>
          
          <!-- 我的评价 -->
          <div v-else-if="activeTab === 'my-reviews'" class="tab-panel">
            <!-- 评价网格 -->
            <div class="reviews-grid">
              <div
                v-for="review in reviews"
                :key="review.id"
                class="review-card"
              >
                <div class="review-header">
                  <div class="review-info">
                    <span class="review-type">{{ review.reviewerId === userInfo.id ? '我评价的' : '评价我的' }}</span>
                    <span class="review-date">{{ formatDate(review.createdAt) }}</span>
                  </div>
                  <el-rate
                    v-model="review.rating"
                    disabled
                    class="review-rating"
                  ></el-rate>
                </div>
                <div class="review-content">{{ review.content }}</div>
                <div class="review-meta">
                  <span class="product-info">
                    商品: <a @click="$router.push(`/product/${review.productId}`)" class="product-link">{{ review.productTitle || '未知商品' }}</a>
                  </span>
                  <span class="user-info">
                    <template v-if="review.reviewerId === userInfo.id">
                      评价对象: <span class="user-link clickable">{{ review.revieweeName }}</span>
                    </template>
                    <template v-else>
                      评价者: <span class="user-link clickable">{{ review.reviewerName }}</span>
                    </template>
                  </span>
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <div v-if="reviews.length === 0" class="empty-state">
              <div class="empty-content">
                <div class="empty-icon">⭐</div>
                <div class="empty-title">暂无评价记录</div>
                <div class="empty-desc">还没有评价记录，去交易并评价商品吧！</div>
              </div>
            </div>
          </div>
          
          <!-- 个人设置 -->
          <div v-else-if="activeTab === 'settings'" class="tab-panel">
            <div class="settings-section">
              <h3 class="section-title">基本信息</h3>
              <el-form :model="profileForm" label-width="120px" class="settings-form">
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" disabled class="form-input"></el-input>
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="profileForm.email" class="form-input"></el-input>
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="profileForm.phone" class="form-input"></el-input>
                </el-form-item>
              </el-form>
            </div>
            
            <div class="settings-section">
              <h3 class="section-title">修改密码</h3>
              <el-form :model="profileForm" label-width="120px" class="settings-form">
                <el-form-item label="旧密码">
                  <el-input v-model="profileForm.oldPassword" type="password" class="form-input"></el-input>
                </el-form-item>
                <el-form-item label="新密码">
                  <el-input v-model="profileForm.newPassword" type="password" class="form-input"></el-input>
                </el-form-item>
                <el-form-item label="确认新密码">
                  <el-input v-model="profileForm.confirmPassword" type="password" class="form-input"></el-input>
                </el-form-item>
              </el-form>
            </div>
            
            <div class="form-actions">
              <el-button type="primary" @click="updateProfile" class="primary-btn">保存修改</el-button>
              <el-button @click="resetForm" class="secondary-btn">重置</el-button>
            </div>
          </div>
          
          <!-- 信用管理 -->
          <div v-else-if="activeTab === 'credit'" class="tab-panel">
            <CreditManagement 
              :creditInfo="creditInfo"
              :creditRecords="creditRecords"
              :creditRules="creditRules"
              @page-change="handleCreditPageChange"
            />
          </div>
          
          <!-- 我的收藏 -->
          <div v-else-if="activeTab === 'my-favorites'" class="tab-panel">
            <!-- 收藏列表 -->
            <div class="favorites-grid">
              <div
                v-for="favorite in favorites"
                :key="favorite.id"
                class="favorite-card"
              >
                <div class="favorite-image">
                  <img
                    :src="favorite.image || favorite.images?.[0] || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMjAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='"
                    alt="商品图片"
                    class="favorite-img"
                    @error="(e) => { e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMjAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg==' }"
                  >
                </div>
                <div class="favorite-info">
                  <div class="favorite-title">{{ favorite.name || favorite.title }}</div>
                  <div class="favorite-price">¥{{ favorite.price }}</div>
                  <div class="favorite-meta">
                    <span class="category">{{ favorite.categoryName }}</span>
                    <span class="time">{{ formatDate(favorite.createdAt) }}</span>
                  </div>
                </div>
                <div class="favorite-actions">
                  <el-button
                    type="primary"
                    @click="$router.push(`/product/${favorite.id}`)"
                    size="small"
                  >
                    查看详情
                  </el-button>
                  <el-button
                    type="danger"
                    @click="removeFavorite(favorite.id)"
                    size="small"
                  >
                    取消收藏
                  </el-button>
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <div v-if="favorites.length === 0 && !favoritesLoading" class="empty-state">
              <div class="empty-content">
                <div class="empty-icon">⭐</div>
                <div class="empty-title">暂无收藏记录</div>
                <div class="empty-desc">还没有收藏商品，去浏览商品并收藏感兴趣的商品吧！</div>
                <el-button 
                  type="primary" 
                  @click="$router.push('/')"
                  class="primary-btn"
                >
                  去浏览商品
                </el-button>
              </div>
            </div>
          </div>
          
          <!-- 我的活动 -->
          <div v-else-if="activeTab === 'my-activities'" class="tab-panel">
            <!-- 活动列表 -->
            <div class="activities-list">
              <div
                v-for="activity in userActivities"
                :key="activity.id"
                class="activity-card"
              >
                <div class="activity-header">
                  <h4 class="activity-title">{{ activity.name }}</h4>
                  <span class="activity-status" :class="getActivityStatusClass(activity.status)">{{ activity.statusText }}</span>
                </div>
                <div class="activity-content">
                  <div class="activity-info">
                    <span class="info-item"><el-icon><Calendar /></el-icon> {{ formatDate(activity.startTime) }}</span>
                    <span class="info-item"><el-icon><Location /></el-icon> {{ activity.location || '线上' }}</span>
                  </div>
                  <div class="activity-description">{{ activity.description }}</div>
                </div>
                <div class="activity-actions">
                  <el-button
                    type="primary"
                    @click="$router.push(`/activity/${activity.id}`)"
                    size="small"
                  >
                    查看详情
                  </el-button>
                  <el-button
                    v-if="activity.status === 'ongoing'"
                    type="success"
                    @click="participateActivity(activity.id)"
                    size="small"
                  >
                    {{ activity.participated ? '已参与' : '立即参与' }}
                  </el-button>
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <div v-if="userActivities.length === 0 && !activitiesLoading" class="empty-state">
              <div class="empty-content">
                <div class="empty-icon">📅</div>
                <div class="empty-title">暂无活动记录</div>
                <div class="empty-desc">还没有参与任何活动，去浏览并参与感兴趣的活动吧！</div>
                <el-button 
                  type="primary" 
                  @click="$router.push('/activities')"
                  class="primary-btn"
                >
                  浏览活动
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
    
    <!-- 隐藏的文件上传input -->
    <input 
      ref="fileInput" 
      type="file" 
      accept="image/*" 
      style="display: none;" 
      @change="handleFileUpload"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useRouter } from 'vue-router'
import axios from 'axios'
import useUserStore from '../stores/user'
import useProductStore from '../stores/product'
import { useFavoriteStore } from '../stores/favorite'
import * as userApi from '../api/user'  // 导入用户API
import * as reviewApi from '../api/reviews'  // 导入评价API
import * as transactionApi from '../api/transactions'  // 导入交易API
import { Camera, User, ChatDotRound, Phone, Calendar, Plus, Edit, Delete, Box, ShoppingCart, Star, StarFilled, Setting, InfoFilled, Document, DocumentChecked, Location, Clock, Check } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElRate } from 'element-plus'
import CreditManagement from '../components/CreditManagement.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const productStore = useProductStore()
const favoriteStore = useFavoriteStore()

// 文件上传引用
const fileInput = ref(null)

// 数据
const userInfo = ref({
  id: '',
  username: '',
  email: '',
  phone: '',
  createdAt: '',
  avatar: ''
})
const activeTab = ref('my-products')
const isCurrentUser = ref(false)
const isFollowing = ref(false)

// 商品相关
const products = ref([])
const productFilter = ref('all')
const productStatusFilters = ref([
  { label: '全部商品', value: 'all' },
  { label: '可交易', value: 'available' },
  { label: '已预订', value: 'reserved' },
  { label: '交易中', value: 'trading' },
  { label: '已售出', value: 'sold' }
])

// 我的预定相关
const myReservations = ref([])
const reservationsLoading = ref(false)

// 交易相关
const transactions = ref([])
const transactionFilter = ref('all')
const transactionStatusFilters = ref([
  { label: '全部交易', value: 'all' },
  { label: '我买到的', value: 'buying' },
  { label: '我卖出的', value: 'selling' }
])

// 评价相关
const reviews = ref([])
const reviewsLoading = ref(false)

// 收藏相关
const favorites = ref([])
const favoritesLoading = ref(false)

// 活动相关
const userActivities = ref([])
const activitiesLoading = ref(false)

// 信用相关
const creditInfo = ref({
  currentScore: 80,
  currentLevel: '良好',
  lastUpdateTime: new Date(),
  totalEvaluations: 0,
  positiveEvaluations: 0,
  negativeEvaluations: 0,
  positiveRate: 0
})
const creditRecords = ref([])
const creditRules = ref([
  {
    minScore: 90,
    maxScore: 100,
    level: '优秀',
    description: '信用极好，值得信赖'
  },
  {
    minScore: 80,
    maxScore: 89,
    level: '良好',
    description: '信用良好，交易安全'
  },
  {
    minScore: 60,
    maxScore: 79,
    level: '一般',
    description: '信用一般，建议谨慎交易'
  },
  {
    minScore: 40,
    maxScore: 59,
    level: '较差',
    description: '信用较差，需注意交易风险'
  },
  {
    minScore: 0,
    maxScore: 39,
    level: '差',
    description: '信用极差，建议避免交易'
  }
])

// 个人设置表单
const profileForm = ref({
  username: '',
  email: '',
  phone: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 计算属性
const filteredProducts = computed(() => {
  if (productFilter.value === 'all') {
    return products.value
  }
  const statusMap = {
    'available': 1,
    'reserved': 2,
    'trading': 3,
    'sold': 4
  }
  return products.value.filter(product => product.status === statusMap[productFilter.value])
})

const filteredTransactions = computed(() => {
  if (transactionFilter.value === 'all') {
    return transactions.value
  }
  return transactions.value.filter(transaction => 
    transactionFilter.value === 'buying' 
      ? transaction.buyerId === userInfo.value.id 
      : transaction.sellerId === userInfo.value.id
  )
})

// 标签页标题
const tabTitle = computed(() => {
  const titles = {
    'my-products': isCurrentUser.value ? '我的商品' : '商品',
    'my-reservations': '我的预定',
    'my-transactions': '我的交易',
    'my-favorites': '我的收藏',
    'my-activities': '我的活动',
    'my-reviews': isCurrentUser.value ? '我的评价' : '评价',
    'credit': '信用管理',
    'settings': '个人设置'
  }
  return titles[activeTab.value] || '个人中心'
})

// 预定状态相关方法
const getReservationStatusClass = (status) => {
  switch (status) {
    case 0: return 'status-pending' // 待确认
    case 1: return 'status-trading' // 交易中
    case 2: return 'status-completed' // 已完成
    case 3: return 'status-cancelled' // 已取消
    default: return ''
  }
}

const getReservationStatusText = (status) => {
  const statusMap = {
    0: '待确认',
    1: '交易中',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || '未知状态'
}

// 加载我的预定列表
const loadMyReservations = async () => {
  if (!isCurrentUser.value) return
  
  reservationsLoading.value = true
  try {
    const response = await axios.get('/reservations/my')
    myReservations.value = response || []
  } catch (error) {
    console.error('加载预定列表失败:', error)
    ElMessage.error('加载预定列表失败')
  } finally {
    reservationsLoading.value = false
  }
}

// 卖家确认交易
const handleConfirmReservation = async (productId) => {
  try {
    await ElMessageBox.confirm('确认要与买家进行交易吗？确认后商品将进入交易中状态。', '确认交易', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await axios.post(`/reservations/${productId}/confirm`)
    ElMessage.success('已确认交易，商品进入交易中状态')
    
    // 刷新商品列表
    await loadUserProducts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认交易失败:', error)
      ElMessage.error(error.response?.data?.message || '确认交易失败')
    }
  }
}

// 完成交易
const handleCompleteReservation = async (productId) => {
  try {
    await ElMessageBox.confirm('确认要完成交易吗？完成后商品将标记为已售出。', '完成交易', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await axios.post(`/reservations/${productId}/complete`)
    ElMessage.success('交易已完成')
    
    // 刷新商品列表和预定列表
    await loadUserProducts()
    await loadMyReservations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成交易失败:', error)
      ElMessage.error(error.response?.data?.message || '完成交易失败')
    }
  }
}

// 买家取消预定
const handleCancelReservation = async (productId) => {
  try {
    await ElMessageBox.confirm('确定要取消预定吗？', '取消预定', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/reservations/product/${productId}`)
    ElMessage.success('已取消预定')
    
    // 刷新预定列表
    await loadMyReservations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预定失败:', error)
      ElMessage.error(error.response?.data?.message || '取消预定失败')
    }
  }
}

// 方法
// 检查关注状态
const checkFollowStatus = async () => {
  // 只有当前不是自己且用户已登录时才检查关注状态
  if (isCurrentUser.value || !userInfo.value.id) {
    return
  }
  
  // 先获取当前用户信息，确保isLoggedIn状态的准确性
  await userStore.getUserInfo()
  
  if (!userStore.isLoggedIn) {
    return
  }
  
  try {
    // 调用后端API检查关注状态
    const response = await axios.get(`/api/follows/check/${userInfo.value.id}`)
    // 由于axios拦截器已经处理了响应，直接使用response
    isFollowing.value = response || false
  } catch (error) {
    // 输出错误日志以便调试
    console.error('检查关注状态失败:', error)
    // 错误处理，例如设置默认状态
    isFollowing.value = false
  }
}

// 关注/取消关注用户
const toggleFollow = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    // 跳转到登录页面
    router.push('/login')
    return
  }
  
  if (!userInfo.value.id) {
    ElMessage.error('用户ID不存在')
    return
  }
  
  try {
    // 确保userInfo.value.id是数字类型
    const followedId = parseInt(userInfo.value.id)
    if (isNaN(followedId)) {
      ElMessage.error('用户ID格式错误')
      return
    }
    
    if (isFollowing.value) {
      // 取消关注
      await axios.post(`/api/follows/unfollow/${followedId}`)
      isFollowing.value = false
      ElMessage.success('已取消关注')
    } else {
      // 关注
      await axios.post(`/api/follows/follow/${followedId}`)
      isFollowing.value = true
      ElMessage.success('关注成功')
    }
    
    // 重新加载用户信息，更新粉丝数量
    await loadUserInfo()
  } catch (error) {
    // 输出详细错误日志以便调试
    console.error('关注/取消关注失败:', error)
    console.error('错误配置:', error.config)
    if (error.response) {
      console.error('错误响应:', error.response)
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
      console.error('响应头:', error.response.headers)
    } else if (error.request) {
      console.error('错误请求:', error.request)
    } else {
      console.error('错误消息:', error.message)
    }
    // 根据错误类型显示不同的提示信息
    if (error.response) {
      // 服务器返回错误状态码
      if (error.response.status === 401) {
        ElMessage.error('请先登录')
        // 跳转到登录页面
        router.push('/login')
      } else {
        // 显示具体的错误信息
        const errorMessage = error.response.data?.message || '操作失败'
        ElMessage.error(errorMessage)
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      ElMessage.error('网络错误，请求未收到响应')
    } else {
      // 请求配置错误
      ElMessage.error('请求配置错误: ' + error.message)
    }
  }
}

const loadUserInfo = async () => {
  // 获取当前用户信息
  const currentUser = await userStore.getUserInfo()
  if (!currentUser) {
    return
  }
  
  // 获取URL中的用户ID
  const userId = route.params.id
  
  if (userId) {
    // 查看指定用户资料
    try {
      const user = await userApi.getUserById(userId)
      userInfo.value = user
      // 如果URL中的ID与当前用户ID匹配，则设置为当前用户
      isCurrentUser.value = currentUser.id === user.id
      // 更新表单数据
      profileForm.value.username = user.username
      profileForm.value.email = user.email
      profileForm.value.phone = user.phone || ''
      
      // 检查关注状态
      await checkFollowStatus()
    } catch (error) {
      console.error('获取用户信息失败:', error)
      ElMessage.error('获取用户信息失败')
    }
  } else {
    // 查看当前用户资料
    userInfo.value = currentUser
    profileForm.value.username = currentUser.username
    profileForm.value.email = currentUser.email
    profileForm.value.phone = currentUser.phone || ''
    isCurrentUser.value = true
  }
}

const loadUserProducts = async () => {
  try {
    if (userInfo.value.id) {
      if (isCurrentUser.value) {
        // 获取当前用户的商品列表
        const result = await productStore.getUserProducts()
        products.value = result
      } else {
        // 获取指定用户的商品列表，调用专门的API端点
        const response = await axios.get(`/products/user/${userInfo.value.id}`)
        // 处理响应数据
        let productList = []
        if (Array.isArray(response)) {
          productList = response
        } else if (response.list) {
          productList = response.list
        }
        products.value = productList
      }
    }
  } catch (error) {
    console.error('加载用户商品失败:', error)
  }
}

const loadTransactions = async () => {
  // 只在查看当前用户资料时加载交易列表
  if (isCurrentUser.value) {
    try {
      // 注意：响应拦截器已经将response处理为直接返回数据，所以直接使用response
      const response = await transactionApi.getTransactionList()
      const transactionsList = response.data
      
      // 为每个交易获取商品详情，包括图片信息
      for (const transaction of transactionsList) {
        try {
          // 获取商品详情
          const product = await productStore.getProductById(transaction.productId)
          if (product) {
            // 将商品图片信息添加到交易对象中
            transaction.productImage = product.images && product.images.length > 0 ? product.images[0] : ''
          }
        } catch (error) {
          console.error(`获取商品${transaction.productId}详情失败:`, error)
          transaction.productImage = ''
        }
      }
      
      transactions.value = transactionsList
    } catch (error) {
      console.error('加载交易列表失败:', error)
      ElMessage.error('加载交易列表失败')
    }
  } else {
    // 查看其他用户资料时，交易列表为空
    transactions.value = []
  }
}

// 更新交易状态
const updateTransactionStatus = async (transactionId, newStatus) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, newStatus)
    ElMessage.success('交易状态更新成功')
    // 重新加载交易列表
    loadTransactions()
  } catch (error) {
    console.error('更新交易状态失败:', error)
    ElMessage.error('更新交易状态失败')
  }
}

// 确认交易 - 卖家操作，将状态从0改为1
const confirmTransaction = async (transactionId) => {
  await updateTransactionStatus(transactionId, 1)
}

// 取消交易 - 将状态改为3
const cancelTransaction = async (transactionId) => {
  await updateTransactionStatus(transactionId, 3)
}

// 标记交易已完成 - 将状态改为2
const markAsCompleted = async (transactionId) => {
  await updateTransactionStatus(transactionId, 2)
}

const updateProfile = async () => {
  // 验证表单
  if (profileForm.value.newPassword && profileForm.value.newPassword !== profileForm.value.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }

  try {
    // 准备要更新的数据，包含当前头像信息
    const updateData = {
      id: userInfo.value.id,
      username: profileForm.value.username,
      email: profileForm.value.email,
      phone: profileForm.value.phone,
      avatar: userInfo.value.avatar  // 保留当前头像
    }

    // 如果有新密码，则调用修改密码接口
    if (profileForm.value.newPassword && profileForm.value.oldPassword) {
      try {
        await userApi.updateUserPassword(profileForm.value.oldPassword, profileForm.value.newPassword)
        ElMessage.success('密码已更新')
        // 密码更新成功后，清除密码输入框
        profileForm.value.oldPassword = ''
        profileForm.value.newPassword = ''
        profileForm.value.confirmPassword = ''
      } catch (passwordError) {
        ElMessage.error('密码更新失败: ' + (passwordError.message || passwordError.response?.data?.message))
        return // 密码更新失败则不继续更新其他信息
      }
    }

    // 调用store中的更新方法
    await userStore.updateUserInfo(updateData)
    
    // 更新本地用户信息
    await loadUserInfo()
    
    ElMessage.success('个人信息已更新')
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新个人信息失败: ' + (error.message || error.response?.data?.message))
  }
}

const resetForm = () => {
  profileForm.value.email = userInfo.value.email
  profileForm.value.phone = userInfo.value.phone || ''
  profileForm.value.oldPassword = ''
  profileForm.value.newPassword = ''
  profileForm.value.confirmPassword = ''
}

const editProduct = (productId) => {
  router.push(`/edit-product/${productId}`)
}

const deleteProduct = async (productId) => {
  ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 获取用户token
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.error('请先登录')
        return
      }
      
      // 调用store中的删除方法
      await productStore.deleteProduct(productId, token)
      ElMessage.success('商品已删除')
      loadUserProducts() // 重新加载商品列表
    } catch (error) {
      ElMessage.error('删除商品失败: ' + error.message)
    }
  }).catch(() => {})
}

const viewTransaction = (transactionId) => {
  router.push({
    path: `/transaction/${transactionId}`,
    query: { from: 'profile' }
  })
}

const goToUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

const confirmPayment = (transactionId) => {
  ElMessage.success('付款成功')
  loadTransactions()
}

const confirmDelivery = (transactionId) => {
  ElMessage.success('发货成功')
  loadTransactions()
}

const handleAvatarClick = () => {
  if (fileInput.value) {
    fileInput.value.click()
  }
}

const triggerFileUpload = () => {
  if (fileInput.value) {
    fileInput.value.click()
  }
}

const handleFileUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) {
    return
  }

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }

  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }

  try {
    const formData = new FormData()
    formData.append('avatar', file)

    await userStore.uploadUserAvatar(formData)
    
    await loadUserInfo()
    
    ElMessage.success('头像上传成功')
    
    event.target.value = ''
  } catch (error) {
    ElMessage.error('上传头像失败: ' + (error.response?.data?.message || error.message))
  }
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'primary',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待确认',
    1: '进行中',
    2: '已完成',
    3: '已取消'
  }
  return textMap[status] || '未知状态'
}

// 获取商品状态类名
const getStatusClass = (status) => {
  switch (status) {
    case 0: return 'status-pending' // 待审核
    case 1: return 'status-available' // 可交易
    case 2: return 'status-reserved' // 已预订
    case 3: return 'status-trading' // 交易中
    case 4: return 'status-sold' // 已售出
    case 5: return 'status-offline' // 已下架
    default: return ''
  }
}

// 获取商品状态文本
const getProductStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '可交易',
    2: '已预订',
    3: '交易中',
    4: '已售出',
    5: '已下架'
  }
  return statusMap[status] || '未知状态'
}

// 获取订单状态类名
const getOrderStatusClass = (status) => {
  switch (status) {
    case 0: return 'status-waiting-confirmation'
    case 1: return 'status-in-progress'
    case 2: return 'status-completed'
    case 3: return 'status-cancelled'
    default: return ''
  }
}

// 信用相关方法
const loadCreditInfo = async () => {
  try {
    if (userInfo.value.id) {
      // 调用信用API获取信用信息（移除重复的/api/前缀）
      const response = await axios.get(`/credit/user/${userInfo.value.id}`)
      // 由于axios拦截器已经处理了响应，直接使用response
      creditInfo.value = response || {}
    }
  } catch (error) {
    console.error('加载信用信息失败:', error)
    // 保持默认值
  }
}

const loadCreditRecords = async (page = 1, size = 10) => {
  try {
    if (userInfo.value.id) {
      // 调用信用API获取信用记录（移除重复的/api/前缀）
      const response = await axios.get(`/credit/records/${userInfo.value.id}`, {
        params: { page, size }
      })
      // 由于axios拦截器已经处理了响应，直接使用response
      creditRecords.value = response?.list || []
    }
  } catch (error) {
    console.error('加载信用记录失败:', error)
    creditRecords.value = []
  }
}

const handleCreditPageChange = (pagination) => {
  loadCreditRecords(pagination.page, pagination.size)
}

const getCreditLevelClass = (level) => {
  switch (level) {
    case '优秀': return 'credit-level-excellent'
    case '良好': return 'credit-level-good'
    case '一般': return 'credit-level-average'
    case '较差': return 'credit-level-poor'
    case '差': return 'credit-level-bad'
    default: return ''
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString()
}

// 评价相关方法
const loadUserReviews = async () => {
  reviewsLoading.value = true
  try {
    if (userInfo.value.id) {
      // 根据用户ID获取评价列表
      const response = await reviewApi.getUserReviews(userInfo.value.id)
      // 由于axios响应拦截器已经直接返回了response.data，所以response已经是评价列表本身
      reviews.value = Array.isArray(response) ? response : []
    } else {
      reviews.value = []
    }
  } catch (error) {
    console.error('加载用户评价失败:', error)
    ElMessage.error('加载用户评价失败')
  } finally {
    reviewsLoading.value = false
  }
}

// 收藏相关方法
const loadUserFavorites = async () => {
  favoritesLoading.value = true
  try {
    if (userInfo.value.id && isCurrentUser.value) {
      // 获取用户的收藏列表
      const response = await favoriteStore.fetchFavorites()
      favorites.value = response || []
    } else {
      favorites.value = []
    }
  } catch (error) {
    console.error('加载用户收藏失败:', error)
    ElMessage.error('加载用户收藏失败')
  } finally {
    favoritesLoading.value = false
  }
}

// 取消收藏
const removeFavorite = async (productId) => {
  try {
    const success = await favoriteStore.removeFavorite(productId)
    if (success) {
      ElMessage.success('已取消收藏')
      // 重新加载收藏列表
      loadUserFavorites()
    }
  } catch (error) {
    console.error('取消收藏失败:', error)
    ElMessage.error('取消收藏失败')
  }
}

// 加载用户活动参与记录
const loadUserActivities = async () => {
  activitiesLoading.value = true
  try {
    if (userInfo.value.id && isCurrentUser.value) {
      const response = await axios.get('/activities/user/participated')
      const activities = Array.isArray(response) ? response : []
      
      userActivities.value = activities.map(activity => ({
        id: activity.id,
        name: activity.name,
        startTime: activity.startTime,
        location: activity.location || '线上',
        description: activity.description || '',
        status: activity.status,
        statusText: getActivityStatusText(activity.status),
        participated: true
      }))
    } else {
      userActivities.value = []
    }
  } catch (error) {
    console.error('加载用户活动失败:', error)
    userActivities.value = []
  } finally {
    activitiesLoading.value = false
  }
}

const getActivityStatusText = (status) => {
  const statusMap = {
    'ongoing': '进行中',
    'upcoming': '即将开始',
    'ended': '已结束'
  }
  return statusMap[status] || status
}

const participateActivity = async (activityId) => {
  try {
    await axios.post(`/activities/${activityId}/participate`)
    ElMessage.success('参与活动成功')
    await loadUserActivities()
  } catch (error) {
    console.error('参与活动失败:', error)
    ElMessage.error('参与活动失败')
  }
}

// 获取活动状态类名
const getActivityStatusClass = (status) => {
  switch (status) {
    case 'ongoing': return 'status-ongoing'
    case 'upcoming': return 'status-upcoming'
    case 'ended': return 'status-ended'
    default: return ''
  }
}

// 监听路由变化
watch(
  () => route.params.id,
  async (newId, oldId) => {
    await loadUserInfo()
    // 重新加载相关数据
    if (userInfo.value.id) {
      await Promise.all([
        loadUserProducts(),
        loadUserReviews(),
        loadCreditInfo()
      ])
      // 只有当前用户才加载交易记录、信用记录、收藏、活动和预定
      if (isCurrentUser.value) {
        await Promise.all([
          loadTransactions(),
          loadCreditRecords(),
          loadUserFavorites(),
          loadUserActivities(),
          loadMyReservations()
        ])
      }
      // 如果是查看其他用户，确保当前标签页是商品页
      if (!isCurrentUser.value && (activeTab.value === 'my-transactions' || activeTab.value === 'my-reservations')) {
        activeTab.value = 'my-products'
      }
    }
  },
  { immediate: true }
)

// 监听路由路径变化（处理从/user/:id到/profile的跳转）
watch(
  () => route.path,
  async (newPath, oldPath) => {
    // 当从/user/:id跳转到/profile，或从/profile跳转到/user/:id时，重新加载用户信息
    const isProfilePath = newPath === '/profile'
    const wasOtherUserPath = oldPath && oldPath.match(/^\/user\/\d+$/)
    const isOtherUserPath = newPath.match(/^\/user\/\d+$/)
    const wasProfilePath = oldPath === '/profile'
    
    if ((wasOtherUserPath && isProfilePath) || (wasProfilePath && isOtherUserPath)) {
      await loadUserInfo()
      // 重新加载相关数据
      if (userInfo.value.id) {
      await Promise.all([
        loadUserProducts(),
        loadUserReviews(),
        loadCreditInfo()
      ])
      // 只有当前用户才加载交易记录、信用记录、收藏、活动和预定
      if (isCurrentUser.value) {
        await Promise.all([
          loadTransactions(),
          loadCreditRecords(),
          loadUserFavorites(),
          loadUserActivities(),
          loadMyReservations()
        ])
      }
        // 如果是查看其他用户，确保当前标签页是商品页
        if (!isCurrentUser.value && (activeTab.value === 'my-transactions' || activeTab.value === 'my-reservations')) {
          activeTab.value = 'my-products'
        }
      }
    }
  }
)

// 生命周期
onMounted(async () => {
  await loadUserInfo()
  // 只有在用户信息加载成功后才加载其他数据
  if (userInfo.value.id) {
    // 加载商品、评价和信用信息
    await Promise.all([
      loadUserProducts(),
      loadUserReviews(),
      loadCreditInfo()
    ])
    // 只有当前用户才加载交易记录、信用记录、收藏和预定
    if (isCurrentUser.value) {
      await Promise.all([
        loadTransactions(),
        loadCreditRecords(),
        loadUserFavorites(),
        loadMyReservations()
      ])
    }
    // 如果是查看其他用户，确保当前标签页是商品页
    if (!isCurrentUser.value && (activeTab.value === 'my-transactions' || activeTab.value === 'my-reservations')) {
      activeTab.value = 'my-products'
    }
  }
})
</script>

<style scoped>
/* CSS变量定义，与其他已优化页面保持一致 */
:root {
  --color-primary: #ff7a00;
  --color-primary-dark: #e66a00;
  --color-primary-gradient: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  --color-text-primary: #1F2937;
  --color-text-secondary: #6B7280;
  --color-text-inverse: #FFFFFF;
  --color-dark-600: #E5E7EB;
  --color-dark-700: #D1D5DB;
  --color-dark-800: #9CA3AF;
  --color-dark-900: #6B7280;
  --color-error: #EF4444;
  --color-error-transparent: rgba(239, 68, 68, 0.1);
  --color-primary-transparent: rgba(255, 122, 0, 0.1);
  --border-radius-sm: 8px;
  --border-radius-md: 10px;
  --border-radius-lg: 12px;
  --border-radius-xl: 16px;
  --border-radius-2xl: 20px;
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 16px;
  --spacing-lg: 24px;
  --spacing-xl: 32px;
  --spacing-2xl: 40px;
  --spacing-3xl: 56px;
  --shadow-sm: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  --shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  --shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  --shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  --shadow-2xl: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  --transition-normal: 0.3s ease;
  --transition-slow: 0.5s ease;
}

/* 通用样式 */
.clickable {
  color: var(--color-primary);
  cursor: pointer;
  text-decoration: underline;
}

.clickable:hover {
  color: var(--color-primary-dark);
}

/* 全局样式 */
.user-profile {
  background-color: #F9FAFB;
  min-height: calc(100vh - 140px);
  padding: var(--spacing-2xl) var(--spacing-md);
}

/* 页面过渡动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 页面布局 */
.profile-layout {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  gap: var(--spacing-2xl);
  align-items: flex-start;
  animation: fadeInUp 0.6s ease-out forwards;
}

/* 左侧导航栏 */
.profile-sidebar {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}

/* 用户信息卡片 */
.user-card {
  background: white;
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  padding: var(--spacing-2xl);
  text-align: center;
  margin-bottom: var(--spacing-lg);
  backdrop-filter: blur(15px);
  position: relative;
  overflow: hidden;
  border: 1px solid var(--color-dark-600);
}

.user-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-normal);
}

.user-card:hover::before {
  transform: scaleX(1);
}

/* 头像容器 */
.avatar-container {
  position: relative;
  margin-bottom: var(--spacing-lg);
}

/* 头像包装 */
.user-avatar-wrapper {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.user-avatar {
  background: var(--color-primary-gradient);
  font-size: 48px;
  color: var(--color-text-inverse);
  transition: transform var(--transition-normal);
}

.user-avatar-wrapper:hover .user-avatar {
  transform: scale(1.05);
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.3);
}

/* 头像悬停遮罩 */
.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition-normal);
  color: var(--color-text-inverse);
  backdrop-filter: blur(5px);
}

.user-avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.overlay-icon {
  font-size: 20px;
  margin-bottom: var(--spacing-xs);
}

.overlay-text {
  font-size: 12px;
  font-weight: 500;
}

/* 用户名称 */
.user-name {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-sm);
  margin-top: 0;
  letter-spacing: -0.5px;
}

/* 用户身份 */
.user-role {
  display: inline-block;
  background: var(--color-primary-transparent);
  color: var(--color-primary);
  padding: var(--spacing-xs) var(--spacing-md);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: var(--spacing-lg);
}

/* 用户统计 */
.user-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
  padding: var(--spacing-md) 0;
  border-top: 1px solid var(--color-dark-700);
  border-bottom: 1px solid var(--color-dark-700);
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-primary);
  display: block;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-secondary);
  display: block;
  margin-top: var(--spacing-xs);
}

/* 操作按钮区域 */
.action-buttons {
  margin-top: var(--spacing-lg);
  display: flex;
  gap: var(--spacing-md);
  flex-direction: column;
}

/* 编辑资料按钮 */
.edit-profile-btn {
  width: 100%;
  padding: var(--spacing-md);
  background: transparent;
  border: 2px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--border-radius-md);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.edit-profile-btn:hover {
  background: var(--color-primary);
  color: var(--color-text-inverse);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 关注按钮 */
.follow-btn {
  width: 100%;
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.follow-btn.active {
  background: #67c23a;
  border-color: #67c23a;
  color: var(--color-text-inverse);
}

.follow-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 信用等级 */
.credit-level {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin: var(--spacing-md) 0;
  padding: var(--spacing-sm);
  background: var(--color-primary-transparent);
  border-radius: var(--border-radius-md);
}

.credit-level-text {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-primary);
}

/* 信用等级样式 */
.credit-level-excellent {
  background-color: #67C23A;
  color: white;
}

.credit-level-good {
  background-color: #409EFF;
  color: white;
}

.credit-level-average {
  background-color: #E6A23C;
  color: white;
}

.credit-level-poor {
  background-color: #F56C6C;
  color: white;
}

.credit-level-bad {
  background-color: #909399;
  color: white;
}

/* 收藏相关样式 */
.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--spacing-lg);
}

.favorite-card {
  background: white;
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-md);
  overflow: hidden;
  transition: all var(--transition-normal);
  border: 1px solid var(--color-dark-600);
}

.favorite-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.favorite-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background-color: var(--color-dark-700);
}

.favorite-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.favorite-card:hover .favorite-img {
  transform: scale(1.05);
}

.favorite-info {
  padding: var(--spacing-md);
}

.favorite-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-sm);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.favorite-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-primary);
  margin-bottom: var(--spacing-sm);
}

.favorite-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-md);
}

.favorite-meta .category {
  font-size: 12px;
  color: var(--color-text-secondary);
  background: var(--color-dark-600);
  padding: 2px 8px;
  border-radius: 12px;
}

.favorite-meta .time {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.favorite-actions {
  padding: 0 var(--spacing-md) var(--spacing-md);
  display: flex;
  gap: var(--spacing-sm);
}

.favorite-actions .el-button {
  flex: 1;
}


/* 导航菜单 */
.profile-nav {
  background: white;
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
  border: 1px solid var(--color-dark-600);
}

/* 菜单项 */
.nav-item {
  display: flex;
  align-items: center;
  padding: var(--spacing-lg);
  color: var(--color-text-secondary);
  text-decoration: none;
  border-left: 4px solid transparent;
  transition: all var(--transition-normal);
  position: relative;
  font-weight: 500;
  font-size: 15px;
  gap: var(--spacing-md);
}

.nav-item:hover {
  background: #F9FAFB;
  color: var(--color-primary);
  border-left-color: var(--color-primary);
  transform: translateX(4px);
}

.nav-item.active {
  background: linear-gradient(90deg, var(--color-primary-transparent) 0%, rgba(255, 122, 0, 0.05) 100%);
  color: var(--color-primary);
  border-left-color: var(--color-primary);
  font-weight: 600;
  transform: translateX(4px);
}

.nav-icon {
  width: 20px;
  text-align: center;
  font-size: 18px;
  flex-shrink: 0;
  transition: color var(--transition-normal);
}

/* 右侧主内容区 */
.profile-main {
  flex: 1;
  background: white;
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  padding: var(--spacing-3xl);
  border: 1px solid var(--color-dark-600);
  backdrop-filter: blur(15px);
  position: relative;
  overflow: hidden;
  animation: slideInRight 0.6s ease-out forwards;
  animation-delay: 0.2s;
  opacity: 0;
}

.profile-main::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--color-primary-gradient);
}

/* 内容头部 */
.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-xl);
  padding-bottom: var(--spacing-lg);
  border-bottom: 1px solid var(--color-dark-700);
}

/* 内容标题 */
.content-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.5px;
}

/* 内容操作按钮 */
.content-actions .el-button {
  padding: var(--spacing-sm) var(--spacing-xl);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.content-actions .el-button:hover {
  background: var(--color-primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 标签面板 */
.tab-panel {
  animation: fadeInUp 0.5s ease;
  animation-fill-mode: both;
}

/* 标签切换动画 */
.tab-panel-enter-active,
.tab-panel-leave-active {
  transition: all 0.5s ease;
}

.tab-panel-enter-from,
.tab-panel-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

/* 元素进入动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 加载动画 */
@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

/* 悬停动画增强 */
.nav-item {
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.nav-item::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: 0;
  width: 100%;
  height: 3px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-normal);
  transform-origin: left;
}

.nav-item:hover::after,
.nav-item.active::after {
  transform: scaleX(1);
}

/* 按钮点击动画 */
.primary-btn:active,
.secondary-btn:active,
.action-btn:active,
.order-btn:active {
  transform: translateY(0);
  transition: transform 0.1s ease;
}

/* 平滑滚动 */
html {
  scroll-behavior: smooth;
}

/* 骨架屏动画 */
.skeleton {
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: loading 1.5s infinite;
}

@keyframes loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 状态筛选器 */
.status-filters {
  display: flex;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-xl);
  flex-wrap: wrap;
  padding: var(--spacing-md);
  background: var(--color-dark-600);
  border-radius: var(--border-radius-lg);
}

.status-filter {
  padding: var(--spacing-sm) var(--spacing-xl);
  background: white;
  color: var(--color-text-secondary);
  border-radius: var(--border-radius-md);
  font-size: 14px;
  cursor: pointer;
  transition: all var(--transition-normal);
  user-select: none;
  font-weight: 500;
  border: 1px solid var(--color-dark-700);
}

.status-filter:hover {
  background: var(--color-primary-transparent);
  color: var(--color-primary);
  border-color: var(--color-primary);
  transform: translateY(-2px);
}

.status-filter.active {
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
  border-color: var(--color-primary);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 商品管理表格 */
.products-table {
  background: white;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  transition: box-shadow var(--transition-normal);
}

.products-table:hover {
  box-shadow: var(--shadow-lg);
}

/* 表格头部 */
.table-header {
  display: flex;
  background: linear-gradient(135deg, var(--color-primary-transparent) 0%, rgba(255, 122, 0, 0.05) 100%);
  padding: var(--spacing-lg);
  font-weight: 600;
  color: var(--color-text-primary);
  border-bottom: 2px solid var(--color-primary-transparent);
}

/* 表格头部项目 */
.header-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  letter-spacing: 0.5px;
  justify-content: flex-start;
}

/* 商品行 */
.product-row {
  display: flex;
  align-items: center;
  padding: var(--spacing-xl);
  border-bottom: 1px solid var(--color-dark-600);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
  background: white;
}

.product-row:last-child {
  border-bottom: none;
}

.product-row::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: var(--color-primary-gradient);
  transform: scaleY(0);
  transition: transform var(--transition-normal);
}

.product-row:hover {
  background: linear-gradient(90deg, var(--color-primary-transparent) 0%, rgba(255, 122, 0, 0.05) 100%);
  transform: translateX(8px);
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.15);
}

.product-row:hover::before {
  transform: scaleY(1);
}

/* 商品信息 */
.product-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  width: 50%;
  flex-shrink: 0;
}

/* 商品图片 */
.product-image {
  width: 70px;
  height: 70px;
  border-radius: var(--border-radius-md);
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
  border: 2px solid var(--color-dark-600);
  transition: all var(--transition-normal);
}

.product-row:hover .product-image {
  border-color: var(--color-primary);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.product-row:hover .product-image img {
  transform: scale(1.1);
}

/* 商品详情 */
.product-details {
  flex: 1;
  min-width: 0;
}

/* 商品标题 */
.product-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-xs) 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--transition-normal);
  text-decoration: none;
}

.product-row:hover .product-title {
  color: var(--color-primary);
  text-decoration: underline;
}

/* 商品描述 */
.product-desc {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0 0 var(--spacing-sm) 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 商品元数据 */
.product-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

/* 商品价格 */
.product-price {
  width: 15%;
  flex-shrink: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--color-primary);
  transition: color var(--transition-normal);
  text-shadow: 0 1px 2px rgba(255, 122, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

.product-row:hover .product-price {
  color: var(--color-primary-dark);
}

/* 商品日期 */
.product-date {
  font-size: 13px;
  color: var(--color-dark-800);
}

/* 商品状态 */
.product-status {
  width: 15%;
  flex-shrink: 0;
  display: flex;
  justify-content: flex-start;
}

/* 状态徽章 */
.status-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  transition: all var(--transition-normal);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status-available {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.2) 100%);
  color: #10B981;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.status-pending {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1) 0%, rgba(245, 158, 11, 0.2) 100%);
  color: #F59E0B;
  border: 1px solid rgba(245, 158, 11, 0.3);
}

.status-sold {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 122, 0, 0.2) 100%);
  color: #ff7a00;
  border: 1px solid rgba(255, 122, 0, 0.3);
}

.status-reserved {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.2) 100%);
  color: #3B82F6;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.status-trading {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.1) 0%, rgba(139, 92, 246, 0.2) 100%);
  color: #8B5CF6;
  border: 1px solid rgba(139, 92, 246, 0.3);
}

.status-offline {
  background: linear-gradient(135deg, rgba(107, 114, 128, 0.1) 0%, rgba(107, 114, 128, 0.2) 100%);
  color: #6B7280;
  border: 1px solid rgba(107, 114, 128, 0.3);
}

.status-completed {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.2) 100%);
  color: #10B981;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.status-cancelled {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1) 0%, rgba(239, 68, 68, 0.2) 100%);
  color: #EF4444;
  border: 1px solid rgba(239, 68, 68, 0.3);
}

.product-row:hover .status-badge {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 商品操作按钮组 */
.product-actions {
  width: 20%;
  flex-shrink: 0;
  display: flex;
  gap: 12px;
}

/* 操作按钮 */
.action-btn {
  width: 85px;
  height: 38px;
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  cursor: pointer;
  transition: all var(--transition-normal);
  font-size: 14px;
  font-weight: 500;
  border: 1px solid transparent;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.action-btn.edit {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 122, 0, 0.2) 100%);
  color: #ff7a00;
  border-color: rgba(255, 122, 0, 0.3);
}

.action-btn.edit:hover {
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
  border-color: var(--color-primary);
}

.action-btn.delete {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1) 0%, rgba(239, 68, 68, 0.2) 100%);
  color: #EF4444;
  border-color: rgba(239, 68, 68, 0.3);
}

.action-btn.delete:hover {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  color: var(--color-text-inverse);
  border-color: #EF4444;
}

.action-btn.confirm {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.2) 100%);
  color: #3B82F6;
  border-color: rgba(59, 130, 246, 0.3);
}

.action-btn.confirm:hover {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: var(--color-text-inverse);
  border-color: #3B82F6;
}

.action-btn.complete {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.2) 100%);
  color: #10B981;
  border-color: rgba(16, 185, 129, 0.3);
}

.action-btn.complete:hover {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  color: var(--color-text-inverse);
  border-color: #10B981;
}

.action-btn.cancel {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1) 0%, rgba(239, 68, 68, 0.2) 100%);
  color: #EF4444;
  border-color: rgba(239, 68, 68, 0.3);
}

.action-btn.cancel:hover {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  color: var(--color-text-inverse);
  border-color: #EF4444;
}

/* 预定列表 */
.reservations-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 预定卡片 */
.reservation-card {
  background: white;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  gap: 20px;
  cursor: pointer;
}

.reservation-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-primary);
}

.reservation-product {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.reservation-product .product-image {
  width: 80px;
  height: 80px;
  border-radius: var(--border-radius-md);
  overflow: hidden;
}

.reservation-product .product-info {
  flex: 1;
}

.reservation-product .product-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.reservation-product .product-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-primary);
  margin-bottom: 4px;
}

.reservation-product .reservation-time {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.reservation-status {
  flex-shrink: 0;
}

.reservation-actions {
  flex-shrink: 0;
  display: flex;
  gap: 12px;
}

/* 订单列表 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 订单卡片 */
.order-card {
  background: white;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.order-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-normal);
}

.order-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.order-card:hover::before {
  transform: scaleX(1);
}

/* 订单头部 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 2px solid var(--color-dark-600);
  background: linear-gradient(135deg, var(--color-primary-transparent) 0%, rgba(255, 122, 0, 0.02) 100%);
  padding: var(--spacing-lg);
  margin: -24px -24px var(--spacing-lg) -24px;
}

/* 订单信息 */
.order-info {
  display: flex;
  gap: var(--spacing-xl);
}

.order-id {
  font-weight: 700;
  color: var(--color-text-primary);
  font-size: 14px;
  letter-spacing: 0.5px;
}

.order-date {
  font-size: 13px;
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

/* 订单状态 */
.order-status {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  transition: all var(--transition-normal);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status-waiting-confirmation {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1) 0%, rgba(245, 158, 11, 0.2) 100%);
  color: #F59E0B;
  border: 1px solid rgba(245, 158, 11, 0.3);
}

.status-in-progress {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.2) 100%);
  color: #3B82F6;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.status-completed {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.2) 100%);
  color: #10B981;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.status-cancelled {
  background: linear-gradient(135deg, rgba(107, 114, 128, 0.1) 0%, rgba(107, 114, 128, 0.2) 100%);
  color: #6B7280;
  border: 1px solid rgba(107, 114, 128, 0.3);
}

/* 订单商品 */
.order-product {
  display: flex;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  align-items: center;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0) 0%, rgba(255, 255, 255, 0.5) 100%);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
  transition: all var(--transition-normal);
}

.order-product:hover {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.02) 0%, rgba(255, 122, 0, 0.05) 100%);
  transform: translateX(4px);
}

/* 订单商品图片 */
.order-product .product-image {
  width: 90px;
  height: 90px;
  border-radius: var(--border-radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-md);
  border: 2px solid var(--color-dark-600);
  transition: all var(--transition-normal);
}

.order-product:hover .product-image {
  border-color: var(--color-primary);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 商品图片 */
.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.order-product:hover .product-img {
  transform: scale(1.05);
}

/* 无图片占位符样式 */
.no-image-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: var(--border-radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 32px;
}

/* 订单商品详情 */
.order-product .product-details {
  flex: 1;
}

/* 商品规格 */
.product-specs {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-xs);
  display: flex;
  gap: var(--spacing-lg);
}

/* 订单底部 */
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-dark-600);
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.02) 0%, rgba(255, 122, 0, 0.05) 100%);
  padding: var(--spacing-lg);
  margin: var(--spacing-lg) -24px -24px -24px;
}

/* 订单总价 */
.order-total {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-primary);
  text-shadow: 0 1px 2px rgba(255, 122, 0, 0.1);
}

/* 订单操作 */
.order-actions {
  display: flex;
  gap: var(--spacing-md);
}

/* 订单按钮 */
.order-btn {
  padding: var(--spacing-xs) var(--spacing-md);
  border-radius: var(--border-radius-sm);
  font-size: 13px;
  font-weight: 500;
  transition: all var(--transition-normal);
}

.order-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 评价网格 */
.reviews-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--spacing-xl);
  margin-top: var(--spacing-lg);
}

/* 评价卡片 */
.review-card {
  background: white;
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  padding: var(--spacing-xl);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.review-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-normal);
}

.review-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-xl);
}

.review-card:hover::before {
  transform: scaleX(1);
}

/* 评价头部 */
.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-md);
  background: linear-gradient(135deg, var(--color-primary-transparent) 0%, rgba(255, 122, 0, 0.02) 100%);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-sm);
}

/* 评价信息 */
.review-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  flex: 1;
}

/* 评价类型 */
.review-type {
  font-weight: 600;
  color: var(--color-text-primary);
  font-size: 14px;
  padding: 4px 12px;
  background: var(--color-primary-transparent);
  border-radius: 12px;
  border: 1px solid var(--color-primary);
}

/* 评价日期 */
.review-date {
  color: var(--color-text-secondary);
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 评价评分 */
.review-rating {
  color: #FFB800;
}

/* 评价内容 */
.review-content {
  color: var(--color-text-secondary);
  line-height: 1.7;
  margin-bottom: var(--spacing-lg);
  font-size: 14px;
  background: rgba(255, 255, 255, 0.7);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-sm);
  min-height: 80px;
}

/* 评价元数据 */
.review-meta {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  color: var(--color-text-secondary);
  font-size: 13px;
  padding-top: var(--spacing-md);
  border-top: 2px solid var(--color-dark-600);
}

/* 评价链接 */
.product-link {
  color: var(--color-primary);
  text-decoration: none;
  transition: all var(--transition-normal);
  font-weight: 500;
}

.product-link:hover {
  color: var(--color-primary-dark);
  text-decoration: underline;
}

/* 用户链接 */
.user-link {
  color: var(--color-primary);
  transition: all var(--transition-normal);
  font-weight: 500;
}

.user-link:hover {
  color: var(--color-primary-dark);
  text-decoration: underline;
}

/* 设置表单 */
.settings-section {
  background: white;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-xl);
  margin-bottom: var(--spacing-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  transition: transform var(--transition-normal), box-shadow var(--transition-normal);
}

.settings-section:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-lg) 0;
  padding-bottom: var(--spacing-md);
  border-bottom: 2px solid var(--color-primary-transparent);
}

.settings-form {
  max-width: 100%;
  background: transparent;
  padding: 0;
  border-radius: 0;
  box-shadow: none;
}

.form-input {
  border-radius: var(--border-radius-md);
  border: 1px solid var(--color-dark-700);
  padding: var(--spacing-sm) var(--spacing-md);
  font-size: 14px;
  transition: all var(--transition-normal);
  background: white;
}

.form-input:hover {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-transparent);
}

.form-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-transparent);
  outline: none;
}

.form-input:disabled {
  background: var(--color-dark-600);
  color: var(--color-dark-800);
  border-color: var(--color-dark-700);
}

.form-actions {
  background: white;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  display: flex;
  gap: var(--spacing-lg);
  justify-content: flex-end;
}

.primary-btn {
  padding: var(--spacing-sm) var(--spacing-xl);
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.primary-btn:hover {
  background: var(--color-primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

.secondary-btn {
  padding: var(--spacing-sm) var(--spacing-xl);
  background: transparent;
  border: 2px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--border-radius-md);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.secondary-btn:hover {
  background: var(--color-primary);
  color: var(--color-text-inverse);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-md);
  padding: var(--spacing-3xl);
}

.empty-icon {
  font-size: 64px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-20px);
  }
  60% {
    transform: translateY(-10px);
  }
}

.empty-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.empty-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  text-align: center;
  margin: 0;
  max-width: 400px;
  line-height: 1.6;
}

/* 响应式设计 - 平板端 */
@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
    gap: var(--spacing-lg);
  }
  
  .profile-sidebar {
    width: 100%;
    flex-direction: row;
    gap: var(--spacing-lg);
    align-items: stretch;
  }
  
  .user-card {
    flex: 1;
    margin-bottom: 0;
  }
  
  .profile-nav {
    flex: 1;
  }
  
  .profile-main {
    padding: var(--spacing-xl);
  }
  
  .reviews-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-lg);
  }
  
  .product-row {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
    padding: var(--spacing-lg);
  }
  
  .product-info {
    width: 100%;
  }
  
  .product-status {
    width: 100%;
    justify-content: flex-start;
  }
  
  .product-price {
    width: 100%;
    justify-content: flex-start;
  }
  
  .product-actions {
    width: 100%;
    justify-content: flex-start;
  }
  
  .order-header {
    flex-direction: column;
    gap: var(--spacing-md);
    align-items: flex-start;
  }
  
  .order-product {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .product-specs {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .table-header {
    display: none;
  }
}

/* 响应式设计 - 移动端 */
@media (max-width: 480px) {
  .user-profile {
    padding: var(--spacing-lg) var(--spacing-md);
    min-height: calc(100vh - 120px);
  }
  
  .profile-sidebar {
    flex-direction: column;
  }
  
  .profile-main {
    padding: var(--spacing-lg);
  }
  
  .content-header {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
    text-align: center;
  }
  
  .content-actions {
    justify-content: center;
  }
  
  .reviews-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-lg);
  }
  
  .status-filters {
    justify-content: center;
    flex-wrap: wrap;
    gap: var(--spacing-sm);
  }
  
  .filter-btn {
    padding: var(--spacing-xs) var(--spacing-md);
    font-size: 14px;
  }
  
  .order-header {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-sm);
    text-align: center;
  }
  
  .order-info {
    justify-content: center;
    flex-wrap: wrap;
    gap: var(--spacing-md);
  }
  
  .order-product {
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: var(--spacing-md);
  }
  
  .order-footer {
    flex-direction: column;
    gap: var(--spacing-md);
    align-items: center;
    padding: var(--spacing-md);
    margin: var(--spacing-md) -16px -16px -16px;
  }
  
  .order-actions {
    justify-content: center;
    flex-wrap: wrap;
    gap: var(--spacing-sm);
  }
  
  .order-btn {
    flex: 1;
    min-width: 120px;
  }
  
  .settings-form {
    display: flex;
    flex-direction: column;
    gap: var(--spacing-md);
  }
  
  .settings-form .el-form-item {
    margin-bottom: 0;
  }
  
  .settings-form .el-form-item__label {
    width: 100px;
  }
  
  .form-actions {
    flex-direction: column;
    gap: var(--spacing-md);
  }
  
  .primary-btn, .secondary-btn {
    width: 100%;
  }
}

/* 响应式设计 - 小屏幕手机 */
@media (max-width: 320px) {
  .user-profile {
    padding: var(--spacing-md) var(--spacing-sm);
  }
  
  .profile-main {
    padding: var(--spacing-md);
  }
  
  .profile-nav {
    overflow-x: auto;
  }
  
  .nav-item {
    white-space: nowrap;
    padding: var(--spacing-sm) var(--spacing-md);
  }
  
  .content-title {
    font-size: 20px;
  }
  
  .settings-form {
    padding: var(--spacing-md);
  }
  
  .settings-form .el-form-item__label {
    width: 80px;
    font-size: 14px;
  }
  
  .order-product .product-image {
    width: 80px;
    height: 80px;
  }
  
  .order-total {
    font-size: 18px;
  }
  
  .action-btn {
    width: 60px;
    font-size: 13px;
  }
}

/* 活动列表样式 */
.activities-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xl);
}

/* 活动卡片 */
.activity-card {
  background: white;
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-dark-600);
  padding: var(--spacing-xl);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.activity-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-normal);
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.activity-card:hover::before {
  transform: scaleX(1);
}

/* 活动头部 */
.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 2px solid var(--color-primary-transparent);
}

/* 活动标题 */
.activity-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  flex: 1;
  margin-right: var(--spacing-md);
  transition: color var(--transition-normal);
}

.activity-card:hover .activity-title {
  color: var(--color-primary);
}

/* 活动状态 */
.activity-status {
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-md);
  font-size: 12px;
  font-weight: 600;
  transition: all var(--transition-normal);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 活动状态样式 */
.status-ongoing {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.2) 100%);
  color: #10B981;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.status-upcoming {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.2) 100%);
  color: #3B82F6;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.status-ended {
  background: linear-gradient(135deg, rgba(107, 114, 128, 0.1) 0%, rgba(107, 114, 128, 0.2) 100%);
  color: #6B7280;
  border: 1px solid rgba(107, 114, 128, 0.3);
}

/* 活动内容 */
.activity-content {
  margin-bottom: var(--spacing-lg);
}

/* 活动信息 */
.activity-info {
  display: flex;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-md);
  font-size: 14px;
  color: var(--color-text-secondary);
}

.info-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: color var(--transition-normal);
}

.activity-card:hover .info-item {
  color: var(--color-primary);
}

/* 活动描述 */
.activity-description {
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: var(--spacing-md);
}

/* 活动操作 */
.activity-actions {
  display: flex;
  gap: var(--spacing-md);
  justify-content: flex-end;
}

/* 响应式设计 - 活动卡片 */
@media (max-width: 768px) {
  .activity-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-md);
  }
  
  .activity-info {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }
  
  .activity-actions {
    align-self: flex-end;
  }
}
</style>