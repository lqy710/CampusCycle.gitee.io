package com.campuscycle.init;

import com.campuscycle.entity.Category;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.User;
import com.campuscycle.entity.SearchHistory;
import com.campuscycle.entity.Message;
import com.campuscycle.repository.CategoryRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.repository.SearchHistoryRepository;
import com.campuscycle.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Random;

/**
 * 数据初始化类，在应用启动时填充测试数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.campuscycle.repository.UserCreditRepository userCreditRepository;

    @Autowired
    private com.campuscycle.repository.CreditRecordRepository creditRecordRepository;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        // 初始化分类数据
        initializeCategories();

        // 初始化用户数据（只创建admin用户，不创建测试用户）
        initializeUsersOnlyAdmin();

        // 为现有用户创建信用记录
        initializeUserCredits();

        // 初始化商品数据
        initializeProducts();

        // 初始化搜索历史数据
        initializeSearchHistory();

        // 初始化消息数据
        initializeMessages();
    }

    private void initializeCategories() {
        // 一级分类
        Map<String, String> mainCategories = new HashMap<>();
        mainCategories.put("电子数码", "手机、电脑、平板等电子设备");
        mainCategories.put("图书文具", "各类图书、文具用品");
        mainCategories.put("运动户外", "运动器材、户外装备");
        mainCategories.put("服装鞋包", "衣服、鞋子、包包");
        mainCategories.put("生活用品", "生活日用品");
        mainCategories.put("美妆护肤", "美容护肤产品");
        
        // 二级分类
        Map<String, List<String>> subCategories = new HashMap<>();
        subCategories.put("电子数码", Arrays.asList("手机", "电脑", "平板", "耳机", "充电宝", "键盘", "鼠标", "显示器"));
        subCategories.put("图书文具", Arrays.asList("教材", "教辅", "小说", "文具", "笔记本"));
        subCategories.put("运动户外", Arrays.asList("篮球", "足球", "羽毛球", "自行车", "滑板"));
        subCategories.put("服装鞋包", Arrays.asList("T恤", "牛仔裤", "运动鞋", "背包"));
        subCategories.put("生活用品", Arrays.asList("水杯", "台灯", "收纳盒"));
        subCategories.put("美妆护肤", Arrays.asList("洗面奶", "面膜", "护肤品"));
        
        // 获取现有分类
        List<Category> existingCategories = categoryRepository.findAll();
        Map<String, Category> existingCategoryMap = new HashMap<>();
        for (Category category : existingCategories) {
            existingCategoryMap.put(category.getName(), category);
        }
        
        // 创建一级分类
        Map<String, Category> mainCategoryMap = new HashMap<>();
        int sort = 1;
        for (Map.Entry<String, String> entry : mainCategories.entrySet()) {
            String categoryName = entry.getKey();
            if (!existingCategoryMap.containsKey(categoryName)) {
                // 一级分类不存在，创建新的
                Category category = new Category();
                category.setName(categoryName);
                category.setDescription(entry.getValue());
                category.setParentId(null);
                category.setSort(sort++);
                category.setStatus(1);
                category.setCreatedAt(new Date());
                category.setUpdatedAt(new Date());
                mainCategoryMap.put(categoryName, categoryRepository.save(category));
            } else {
                mainCategoryMap.put(categoryName, existingCategoryMap.get(categoryName));
            }
        }
        
        sort = 1;
        for (Map.Entry<String, List<String>> entry : subCategories.entrySet()) {
            String mainCategoryName = entry.getKey();
            Category mainCategory = mainCategoryMap.get(mainCategoryName);
            if (mainCategory != null) {
                for (String subCategoryName : entry.getValue()) {
                    boolean subCategoryExists = false;
                    for (Category category : existingCategories) {
                        if (category.getName().equals(subCategoryName) && category.getParentId() != null && category.getParentId().equals(mainCategory.getId())) {
                            subCategoryExists = true;
                            break;
                        }
                    }
                    
                    if (!subCategoryExists) {
                        Category subCategory = new Category();
                        subCategory.setName(subCategoryName);
                        subCategory.setDescription(subCategoryName);
                        subCategory.setParentId(mainCategory.getId());
                        subCategory.setSort(sort++);
                        subCategory.setStatus(1);
                        subCategory.setCreatedAt(new Date());
                        subCategory.setUpdatedAt(new Date());
                        categoryRepository.save(subCategory);
                    }
                }
            }
        }
        
        logger.info("Category data initialization completed");
    }


    
    private void initializeUsersOnlyAdmin() {
        Optional<User> adminOptional = userRepository.findByUsername("admin");
        User adminUser;
        
        if (adminOptional.isPresent()) {
            adminUser = adminOptional.get();
            adminUser.setPassword(passwordEncoder.encode("123456"));
            adminUser.setRole("ADMIN");
            adminUser.setStatus(1);
            adminUser.setEmail("admin@example.com");
            adminUser.setUpdatedAt(new Date());
            userRepository.save(adminUser);
        } else {
            adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("123456"));
            adminUser.setEmail("admin@example.com");
            adminUser.setAvatar("");
            adminUser.setRole("ADMIN");
            adminUser.setStatus(1);
            adminUser.setCreatedAt(new Date());
            adminUser.setUpdatedAt(new Date());
            userRepository.save(adminUser);
        }
        logger.info("Admin account initialized");
    }

    private void initializeUserCredits() {
        List<User> allUsers = userRepository.findAll();
        
        for (User user : allUsers) {
            com.campuscycle.entity.UserCredit userCredit = userCreditRepository.findByUserId(user.getId());
            if (userCredit == null) {
                userCredit = new com.campuscycle.entity.UserCredit();
                userCredit.setUserId(user.getId());
                userCredit.setCurrentScore(100);
                userCredit.setCurrentLevel("优秀");
                userCredit.setLastUpdateTime(new Date());
                userCredit.setTotalEvaluations(0);
                userCredit.setPositiveEvaluations(0);
                userCredit.setNegativeEvaluations(0);
                userCredit = userCreditRepository.save(userCredit);
                
                com.campuscycle.entity.CreditRecord creditRecord = new com.campuscycle.entity.CreditRecord();
                creditRecord.setUser(user);
                creditRecord.setCreditScore(userCredit.getCurrentScore());
                creditRecord.setCreditLevel(userCredit.getCurrentLevel());
                creditRecord.setChangeReason("系统初始化：默认信用分");
                creditRecord.setChangeAmount(0);
                creditRecord.setCreateTime(new Date());
                creditRecordRepository.save(creditRecord);
            }
        }
        
        logger.info("User credit data initialization completed");
    }

    private void initializeSearchHistory() {
        if (searchHistoryRepository.count() > 0) {
            logger.info("Search history already exists, skipping initialization");
            return;
        }

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            return;
        }

        for (User user : users) {
            SearchHistory history1 = new SearchHistory();
            history1.setUser(user);
            history1.setKeyword("iPhone");
            searchHistoryRepository.save(history1);

            SearchHistory history2 = new SearchHistory();
            history2.setUser(user);
            history2.setKeyword("篮球鞋");
            searchHistoryRepository.save(history2);

            SearchHistory history3 = new SearchHistory();
            history3.setUser(user);
            history3.setKeyword("教材");
            searchHistoryRepository.save(history3);
        }
        logger.info("Search history data initialization completed");
    }

    private void initializeMessages() {
        if (messageRepository.count() > 0) {
            logger.info("Messages already exist, skipping initialization");
            return;
        }

        List<User> users = userRepository.findAll();
        if (users.size() < 2) {
            return;
        }

        User user1 = users.get(0);
        User user2 = users.get(1);

        Message message1 = new Message();
        message1.setSender(user1);
        message1.setReceiver(user2);
        message1.setContent("你好，请问你的iPhone还在吗？");
        message1.setIsRead(0);
        messageRepository.save(message1);

        Message message2 = new Message();
        message2.setSender(user2);
        message2.setReceiver(user1);
        message2.setContent("还在的，你要吗？");
        message2.setIsRead(1);
        messageRepository.save(message2);

        Message message3 = new Message();
        message3.setSender(user1);
        message3.setReceiver(user2);
        message3.setContent("多少钱？");
        message3.setIsRead(0);
        messageRepository.save(message3);

        Message message4 = new Message();
        message4.setSender(user2);
        message4.setReceiver(user1);
        message4.setContent("500块，可以小刀");
        message4.setIsRead(1);
        messageRepository.save(message4);
        logger.info("Message data initialization completed");
    }

    private void initializeProducts() {
        if (productRepository.count() > 0) {
            logger.info("Products already exist, skipping initialization");
            return;
        }

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            logger.info("No users found, skipping product initialization");
            return;
        }

        List<Category> allCategories = categoryRepository.findAll();
        Map<String, Category> categoryMap = new HashMap<>();
        for (Category category : allCategories) {
            categoryMap.put(category.getName(), category);
        }

        User adminUser = users.get(0);
        Random random = new Random();
        List<Product> products = new ArrayList<>();

        // 电子数码类商品
        Product[][] digitalProducts = {
            {createProduct("iPhone 14 Pro 256G 暗紫色", "使用一年，成色很好，无划痕，配件齐全", 4999.0, 5999.0, "九成新", "手机", categoryMap, adminUser, random)},
            {createProduct("MacBook Pro 14寸 M2芯片", "入手半年，几乎全新，送保护壳和键盘膜", 12999.0, 14999.0, "九成新", "电脑", categoryMap, adminUser, random)},
            {createProduct("iPad Air 5 256G WiFi版", "自用iPad，保护很好，送Apple Pencil二代", 3299.0, 4799.0, "九成新", "平板", categoryMap, adminUser, random)},
            {createProduct("AirPods Pro 2代", "使用三个月，降噪效果很好，配件齐全", 1299.0, 1899.0, "九成新", "耳机", categoryMap, adminUser, random)},
            {createProduct("小米充电宝 20000mAh", "全新未拆封，支持快充", 89.0, 129.0, "全新", "充电宝", categoryMap, adminUser, random)},
            {createProduct("机械键盘 罗技G610", "青轴，使用一年，手感很好", 299.0, 499.0, "八成新", "键盘", categoryMap, adminUser, random)},
            {createProduct("罗技MX Master 3鼠标", "旗舰办公鼠标，人体工学设计", 399.0, 699.0, "九成新", "鼠标", categoryMap, adminUser, random)},
            {createProduct("戴尔27寸4K显示器", "专业设计显示器，色彩准确", 1999.0, 2999.0, "八成新", "显示器", categoryMap, adminUser, random)},
        };

        // 图书文具类商品
        Product[][] bookProducts = {
            {createProduct("高等数学同济第七版上下册", "考研必备，有少量笔记", 35.0, 60.0, "八成新", "教材", categoryMap, adminUser, random)},
            {createProduct("考研英语真题黄皮书", "2024版，全新未使用", 45.0, 68.0, "全新", "教辅", categoryMap, adminUser, random)},
            {createProduct("三体全集 精装版", "刘慈欣科幻巨著，收藏佳品", 68.0, 98.0, "全新", "小说", categoryMap, adminUser, random)},
            {createProduct("百乐钢笔礼盒装", "送人自用皆宜，书写流畅", 89.0, 128.0, "全新", "文具", categoryMap, adminUser, random)},
            {createProduct("无印良品笔记本A5", "优质纸张，适合书写", 25.0, 45.0, "全新", "笔记本", categoryMap, adminUser, random)},
        };

        // 运动户外类商品
        Product[][] sportsProducts = {
            {createProduct("斯伯丁篮球 室内外通用", "使用几次，手感很好", 129.0, 199.0, "九成新", "篮球", categoryMap, adminUser, random)},
            {createProduct("阿迪达斯足球 官方比赛用球", "全新未使用，正品保证", 199.0, 299.0, "全新", "足球", categoryMap, adminUser, random)},
            {createProduct("尤尼克斯羽毛球拍套装", "双拍+球包，入门级", 158.0, 258.0, "八成新", "羽毛球", categoryMap, adminUser, random)},
            {createProduct("捷安特山地车 ATX720", "骑行500公里，保养很好", 1599.0, 2199.0, "八成新", "自行车", categoryMap, adminUser, random)},
            {createProduct("专业滑板 初学者入门", "使用几次，适合新手", 199.0, 329.0, "九成新", "滑板", categoryMap, adminUser, random)},
        };

        // 服装鞋包类商品
        Product[][] clothingProducts = {
            {createProduct("优衣库纯棉T恤 白色L码", "全新带吊牌，买大了", 49.0, 79.0, "全新", "T恤", categoryMap, adminUser, random)},
            {createProduct("Levi's牛仔裤 501经典款", "穿过几次，版型很好", 199.0, 599.0, "八成新", "牛仔裤", categoryMap, adminUser, random)},
            {createProduct("耐克Air Max运动鞋 42码", "正品保证，穿着舒适", 499.0, 899.0, "八成新", "运动鞋", categoryMap, adminUser, random)},
            {createProduct("北面双肩包 大容量", "户外旅行必备，防水面料", 299.0, 499.0, "九成新", "背包", categoryMap, adminUser, random)},
        };

        // 生活用品类商品
        Product[][] lifeProducts = {
            {createProduct("膳魔师保温杯 500ml", "保温效果好，无异味", 129.0, 199.0, "九成新", "水杯", categoryMap, adminUser, random)},
            {createProduct("小米台灯 护眼版", "无频闪，多档调节", 79.0, 149.0, "八成新", "台灯", categoryMap, adminUser, random)},
            {createProduct("宜家收纳盒 三件套", "桌面整理神器", 39.0, 69.0, "全新", "收纳盒", categoryMap, adminUser, random)},
        };

        // 美妆护肤类商品
        Product[][] beautyProducts = {
            {createProduct("芙丽芳丝洗面奶", "温和不刺激，敏感肌适用", 59.0, 99.0, "全新", "洗面奶", categoryMap, adminUser, random)},
            {createProduct("可复美面膜 5片装", "医美面膜，修复敏感肌", 79.0, 128.0, "全新", "面膜", categoryMap, adminUser, random)},
            {createProduct("科颜氏高保湿面霜", "正品保证，保湿效果好", 199.0, 300.0, "八成新", "护肤品", categoryMap, adminUser, random)},
        };

        // 添加所有商品到列表
        for (Product[] productArray : digitalProducts) {
            for (Product product : productArray) {
                if (product != null) products.add(product);
            }
        }
        for (Product[] productArray : bookProducts) {
            for (Product product : productArray) {
                if (product != null) products.add(product);
            }
        }
        for (Product[] productArray : sportsProducts) {
            for (Product product : productArray) {
                if (product != null) products.add(product);
            }
        }
        for (Product[] productArray : clothingProducts) {
            for (Product product : productArray) {
                if (product != null) products.add(product);
            }
        }
        for (Product[] productArray : lifeProducts) {
            for (Product product : productArray) {
                if (product != null) products.add(product);
            }
        }
        for (Product[] productArray : beautyProducts) {
            for (Product product : productArray) {
                if (product != null) products.add(product);
            }
        }

        // 保存所有商品
        productRepository.saveAll(products);
        logger.info("Product data initialization completed, created {} products", products.size());
    }

    private Product createProduct(String name, String description, double price, double originalPrice, 
                                  String newDegree, String categoryName, Map<String, Category> categoryMap, 
                                  User user, Random random) {
        Category category = categoryMap.get(categoryName);
        if (category == null) {
            return null;
        }

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        // 随机决定是否设置原价（用于降价商品）
        if (random.nextBoolean()) {
            product.setOriginalPrice(originalPrice);
        }
        product.setCategory(category);
        product.setUser(user);
        product.setStatus(1); // 在售中
        product.setNewDegree(newDegree);
        product.setViewCount(random.nextInt(500) + 10); // 随机浏览量
        product.setStock(1);
        product.setLocked(0);
        product.setIsFeatured(random.nextInt(10) < 3 ? 1 : 0); // 30%概率为推荐商品
        product.setTransactionMethod("当面交易");
        product.setSellerType("个人卖家");
        product.setCreatedAt(new Date(System.currentTimeMillis() - random.nextInt(30) * 24 * 60 * 60 * 1000L)); // 随机创建时间（最近30天内）
        product.setUpdatedAt(new Date());
        
        return product;
    }

}
