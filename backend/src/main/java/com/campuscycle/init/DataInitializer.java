package com.campuscycle.init;

import com.campuscycle.entity.Category;
import com.campuscycle.entity.User;
import com.campuscycle.entity.SearchHistory;
import com.campuscycle.entity.Message;
import com.campuscycle.repository.CategoryRepository;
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

    @Override
    public void run(String... args) throws Exception {
        // 初始化分类数据
        initializeCategories();

        // 初始化用户数据（只创建admin用户，不创建测试用户）
        initializeUsersOnlyAdmin();

        // 为现有用户创建信用记录
        initializeUserCredits();

        // 初始化搜索历史数据
        initializeSearchHistory();

        // 初始化消息数据
        initializeMessages();

        // 不初始化产品数据，避免生成测试数据
        // initializeProducts();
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

}
