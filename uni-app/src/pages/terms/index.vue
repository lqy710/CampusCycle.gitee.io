<template>
  <view class="terms-page">
    <view class="page-container">
      <view class="header-section">
        <view class="back-button" @click="goBack">
          <text class="back-icon">←</text>
        </view>
        <text class="page-title">用户协议</text>
      </view>
      
      <scroll-view class="content-section" scroll-y>
        <view class="content-card">
          <view class="content-header">
            <text class="content-title">用户协议</text>
            <text class="content-subtitle">最后更新：2025年1月1日</text>
          </view>
          
          <view class="content-body">
            <view class="section">
              <text class="section-title">1. 协议接受</text>
              <text class="section-content">
                欢迎使用CampusCycle（以下简称"我们"）的服务。通过注册、登录或使用我们的服务，您同意遵守本用户协议的所有条款和条件。如果您不同意本协议，请不要使用我们的服务。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">2. 账户注册</text>
              <text class="section-content">
                您必须：
              </text>
              <text class="section-content">
                • 至少13岁以上
              </text>
              <text class="section-content">
                • 提供真实、准确、完整的信息
              </text>
              <text class="section-content">
                • 维护和更新您的账户信息
              </text>
              <text class="section-content">
                • 对您账户的所有活动负责
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">3. 用户权利</text>
              <text class="section-content">
                作为CampusCycle用户，您有权：
              </text>
              <text class="section-content">
                • 浏览和搜索商品
              </text>
              <text class="section-content">
                • 发布闲置物品
              </text>
              <text class="section-content">
                • 购买商品
              </text>
              <text class="section-content">
                • 与其他用户交流
              </text>
              <text class="section-content">
                • 参与校园活动
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">4. 用户义务</text>
              <text class="section-content">
                您同意：
              </text>
              <text class="section-content">
                • 遵守所有适用的法律法规
              </text>
              <text class="section-content">
                • 不发布违法、有害、欺诈或侵犯他人权利的内容
              </text>
              <text class="section-content">
                • 不滥用或破坏我们的服务
              </text>
              <text class="section-content">
                • 尊重其他用户
              </text>
              <text class="section-content">
                • 遵守交易规则和流程
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">5. 交易规则</text>
              <text class="section-content">
                • 商品信息必须真实、准确、完整
              </text>
              <text class="section-content">
                • 交易双方应当诚信交易
              </text>
              <text class="section-content">
                • 交易过程中应当注意安全
              </text>
              <text class="section-content">
                • 交易完成后应当及时确认
              </text>
              <text class="section-content">
                • 如有纠纷，应当通过平台协商解决
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">6. 服务内容</text>
              <text class="section-content">
                我们提供以下服务：
              </text>
              <text class="section-content">
                • 闲置物品交易平台
              </text>
              <text class="section-content">
                • 校园活动发布和参与
              </text>
              <text class="section-content">
                • 用户之间的即时通讯
              </text>
              <text class="section-content">
                • 交易保障和纠纷处理
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">7. 知识产权</text>
              <text class="section-content">
                • 我们的服务和内容受版权、商标和其他知识产权法律保护
              </text>
              <text class="section-content">
                • 您不得复制、修改、分发或商业使用我们的内容
              </text>
              <text class="section-content">
                • 您对您发布的内容负责，并保证拥有相应的权利
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">8. 服务变更</text>
              <text class="section-content">
                • 我们可能会不时修改、暂停或终止服务
              </text>
              <text class="section-content">
                • 我们会尽最大努力提前通知重大变更
              </text>
              <text class="section-content">
                • 我们保留随时修改本协议的权利
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">9. 免责声明</text>
              <text class="section-content">
                • 我们不对用户之间的交易纠纷负责
              </text>
              <text class="section-content">
                • 我们不对服务的可用性和可靠性做任何保证
              </text>
              <text class="section-content">
                • 我们不对因使用服务而产生的损失负责
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">10. 终止</text>
              <text class="section-content">
                • 您可以随时注销您的账户
              </text>
              <text class="section-content">
                • 我们可以因违反本协议而终止您的账户
              </text>
              <text class="section-content">
                • 账户终止后，您将失去对账户的访问权
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">11. 法律适用</text>
              <text class="section-content">
                本协议受中国法律管辖。任何争议应当通过友好协商解决，协商不成的，应当提交至有管辖权的人民法院诉讼解决。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">12. 联系我们</text>
              <text class="section-content">
                如果您对本协议有任何问题，请通过以下方式联系我们：
              </text>
              <text class="section-content">
                • 邮箱：support@campuscycle.com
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
.terms-page {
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