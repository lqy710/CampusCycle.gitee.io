<template>
  <view class="privacy-page">
    <view class="page-container">
      <view class="header-section">
        <view class="back-button" @click="goBack">
          <text class="back-icon">←</text>
        </view>
        <text class="page-title">隐私政策</text>
      </view>
      
      <scroll-view class="content-section" scroll-y>
        <view class="content-card">
          <view class="content-header">
            <text class="content-title">隐私政策</text>
            <text class="content-subtitle">最后更新：2025年1月1日</text>
          </view>
          
          <view class="content-body">
            <view class="section">
              <text class="section-title">1. 引言</text>
              <text class="section-content">
                CampusCycle（以下简称"我们"）致力于保护用户的隐私和个人信息。本隐私政策说明了我们如何收集、使用、存储和保护您的个人信息，以及您享有的权利。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">2. 我们收集的信息</text>
              <text class="section-content">
                我们可能收集以下类型的信息：
              </text>
              <text class="section-content">
                • 个人识别信息：姓名、手机号、邮箱地址等
              </text>
              <text class="section-content">
                • 账户信息：用户名、密码（加密存储）
              </text>
              <text class="section-content">
                • 交易信息：购买、出售、交易历史等
              </text>
              <text class="section-content">
                • 设备信息：设备型号、操作系统版本、IP地址等
              </text>
              <text class="section-content">
                • 使用信息：浏览历史、搜索记录、使用时间等
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">3. 信息使用方式</text>
              <text class="section-content">
                我们使用收集的信息用于以下目的：
              </text>
              <text class="section-content">
                • 提供和维护服务
              </text>
              <text class="section-content">
                • 处理交易和订单
              </text>
              <text class="section-content">
                • 发送重要通知和更新
              </text>
              <text class="section-content">
                • 改进我们的服务和用户体验
              </text>
              <text class="section-content">
                • 预防欺诈和保护账户安全
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">4. 信息共享</text>
              <text class="section-content">
                我们不会向第三方出售您的个人信息。在以下情况下，我们可能会共享您的信息：
              </text>
              <text class="section-content">
                • 获得您的明确同意
              </text>
              <text class="section-content">
                • 遵守法律法规要求
              </text>
              <text class="section-content">
                • 保护我们的权利、财产或安全
              </text>
              <text class="section-content">
                • 与我们的关联公司和服务提供商共享（他们必须保密）
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">5. 数据安全</text>
              <text class="section-content">
                我们采取以下安全措施保护您的信息：
              </text>
              <text class="section-content">
                • 数据加密存储
              </text>
              <text class="section-content">
                • 访问控制和身份验证
              </text>
              <text class="section-content">
                • 定期安全审计
              </text>
              <text class="section-content">
                • 网络安全防护措施
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">6. 您的权利</text>
              <text class="section-content">
                您有权：
              </text>
              <text class="section-content">
                • 访问和查看您的个人信息
              </text>
              <text class="section-content">
                • 请求更正不准确的信息
              </text>
              <text class="section-content">
                • 请求删除您的个人信息
              </text>
              <text class="section-content">
                • 限制信息的处理
              </text>
              <text class="section-content">
                • 撤回同意
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">7. 数据保留</text>
              <text class="section-content">
                我们会在必要的时间内保留您的个人信息，以完成我们收集信息的目的，或遵守法律法规要求。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">8. 儿童隐私</text>
              <text class="section-content">
                我们的服务不面向13岁以下的儿童。如果我们发现我们收集了13岁以下儿童的个人信息，我们会立即删除这些信息。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">9. 政策更新</text>
              <text class="section-content">
                我们可能会不时更新本隐私政策。当我们进行重大更改时，我们会通过应用通知或电子邮件通知您。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">10. 联系我们</text>
              <text class="section-content">
                如果您对本隐私政策有任何问题或 concerns，请通过以下方式联系我们：
              </text>
              <text class="section-content">
                • 邮箱：privacy@campuscycle.com
              </text>
              <text class="section-content">
                • 电话：400-123-4567
              </text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
const goBack = () => {
  uni.navigateBack()
}
</script>

<style scoped>
.privacy-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #FFF9F5 0%, #FFFFFF 100%);
  padding: 32rpx 24rpx;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.page-container {
  max-width: 680rpx;
  margin: 0 auto;
}

.header-section {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
  padding-top: 20rpx;
}

.back-button {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 32rpx;
}

.back-icon {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.page-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  flex: 1;
}

.content-section {
  min-height: 600rpx;
}

.content-card {
  background: white;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
  padding: 40rpx 32rpx;
}

.content-header {
  text-align: center;
  margin-bottom: 40rpx;
  padding-bottom: 24rpx;
  border-bottom: 2rpx solid #F3F4F6;
}

.content-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 12rpx;
  display: block;
}

.content-subtitle {
  font-size: 22rpx;
  color: #6B7280;
  display: block;
}

.content-body {
  line-height: 1.6;
}

.section {
  margin-bottom: 36rpx;
}

.section-title {
  font-size: 26rpx;
  font-weight: 600;
  color: #111827;
  margin-bottom: 16rpx;
  display: block;
  padding-left: 16rpx;
  border-left: 4rpx solid #FF7A00;
}

.section-content {
  font-size: 24rpx;
  color: #4B5563;
  margin-bottom: 12rpx;
  display: block;
  text-align: justify;
  line-height: 1.6;
}

.section-content:last-child {
  margin-bottom: 0;
}
</style>