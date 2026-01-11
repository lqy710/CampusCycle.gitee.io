package com.campuscycle.init;

import com.campuscycle.entity.Category;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.User;
import com.campuscycle.repository.CategoryRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 数据初始化类，在应用启动时填充测试数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 初始化分类数据
        initializeCategories();

        // 初始化用户数据
        initializeUsers();

        // 初始化产品数据
        initializeProducts();
    }

    private void initializeCategories() {
        if (categoryRepository.count() == 0) {
            String[] categoryNames = {"电子数码", "图书文具", "运动户外", "服装鞋包", "生活用品", "美妆护肤"};
            String[] categoryDescriptions = {
                    "手机、电脑、平板等电子设备",
                    "各类图书、文具用品",
                    "运动器材、户外装备",
                    "衣服、鞋子、包包",
                    "生活日用品",
                    "美容护肤产品"
            };

            for (int i = 0; i < categoryNames.length; i++) {
                Category category = new Category();
                category.setName(categoryNames[i]);
                category.setDescription(categoryDescriptions[i]);
                category.setParentId(null);
                category.setSort(i + 1);
                category.setStatus(1);
                category.setCreatedAt(new Date());
                category.setUpdatedAt(new Date());
                categoryRepository.save(category);
            }
            logger.info("Category data initialized");
        }
    }

    private void initializeUsers() {
        if (userRepository.count() == 0) {
            // 创建指定的普通用户
            String[] usernames = {"lqy", "wen", "wlh", "林秋颜", "zjx"};
            
            for (String username : usernames) {
                User user = new User();
                user.setUsername(username);
                // 所有密码都设置为123456
                user.setPassword(passwordEncoder.encode("123456"));
                user.setEmail(username + "@example.com");
                user.setAvatar("");
                user.setRole("USER");
                user.setStatus(1);
                user.setCreatedAt(new Date());
                user.setUpdatedAt(new Date());
                userRepository.save(user);
            }
            
            logger.info("User data initialized");
        }
        
        // 确保admin用户存在且密码正确
        Optional<User> adminOptional = userRepository.findByUsername("admin");
        User adminUser;
        
        if (adminOptional.isPresent()) {
            // 如果存在，更新密码和角色
            adminUser = adminOptional.get();
            adminUser.setPassword(passwordEncoder.encode("123456"));
            adminUser.setRole("ADMIN");
            adminUser.setStatus(1);
            adminUser.setEmail("admin@example.com");
            adminUser.setUpdatedAt(new Date());
            userRepository.save(adminUser);
            logger.info("Admin account updated");
        } else {
            // 如果不存在，创建新的admin用户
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
            logger.info("Admin account created");
        }
    }

    private void initializeProducts() {
        if (productRepository.count() == 0) {
            // 获取已创建的分类
            var categories = categoryRepository.findAll();
            // 获取所有普通用户
            List<User> users = userRepository.findAll();
            // 过滤掉管理员用户，只保留普通用户
            List<User> nonAdminUsers = users.stream()
                    .filter(u -> !"ADMIN".equals(u.getRole()))
                    .collect(java.util.stream.Collectors.toList());

            if (!categories.isEmpty() && !nonAdminUsers.isEmpty()) {
                String[] productTitles = {
                        "小米13手机", "MacBook Pro笔记本", "Nike运动鞋", "考研英语词汇",
                        "篮球", "羽毛球拍", "牛仔裤", "T恤", "背包", "水杯",
                        "洗面奶", "面膜", "耳机", "充电宝", "鼠标",
                        "键盘", "显示器", "台灯", "自行车", "滑板"
                };

                String[] productImages = {
                        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400",
                        "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400",
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400",
                        "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400",
                        "https://images.unsplash.com/photo-1534224039826-c7a0eda0e6b3?w=400",
                        "https://images.unsplash.com/photo-1622279457486-62dcc4a431d6?w=400",
                        "https://images.unsplash.com/photo-1542272454315-4c01d7abdf4a?w=400",
                        "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400",
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400",
                        "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400",
                        "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400",
                        "https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400",
                        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400",
                        "https://images.unsplash.com/photo-1583394838336-acd977736f90?w=400",
                        "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400",
                        "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=400",
                        "https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=400",
                        "https://images.unsplash.com/photo-1453614512568-c4024d13c247?w=400",
                        "https://images.unsplash.com/photo-1558981359-219dfd4df4d8?w=400",
                        "https://images.unsplash.com/photo-1499793983690-e29da59ef1c2?w=400"
                };

                int productIndex = 0;
                for (String title : productTitles) {
                    Product product = new Product();
                    product.setName(title);
                    product.setDescription(title + "的详细描述，这是一个测试产品。");
                    product.setPrice(ThreadLocalRandom.current().nextDouble(10, 1000));
                    product.setImage(productImages[productIndex]);
                    // 随机分配分类
                    product.setCategory(categories.get(ThreadLocalRandom.current().nextInt(categories.size())));
                    // 随机分配普通用户
                    product.setUser(nonAdminUsers.get(ThreadLocalRandom.current().nextInt(nonAdminUsers.size())));
                    
                    // 设置商品状态，主要为已通过状态，少量为已售出和待审核
                if (productIndex < 15) {
                    product.setStatus(1); // 已通过状态（可交易）
                } else if (productIndex < 18) {
                    product.setStatus(2); // 已售出状态
                } else {
                    product.setStatus(0); // 待审核状态
                }
                    
                    product.setCreatedAt(new Date());
                    product.setUpdatedAt(new Date());
                    productRepository.save(product);
                    productIndex++;
                }
                logger.info("Product data initialized");
            }
        }
    }
}
