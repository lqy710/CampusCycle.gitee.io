package com.campuscycle.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.*;

@Slf4j
@Service
public class AiDescriptionService {

    @Value("${ai.zhipuai.enabled:false}")
    private boolean zhipuaiEnabled;

    @Value("${ai.zhipuai.api-key:}")
    private String zhipuaiApiKey;

    @Value("${ai.zhipuai.api-url:https://open.bigmodel.cn/api/paas/v4/chat/completions}")
    private String zhipuaiApiUrl;

    @Value("${ai.zhipuai.image-model:glm-4v}")
    private String zhipuaiImageModel;

    @Value("${ai.zhipuai.text-model:glm-4}")
    private String zhipuaiTextModel;

    private RestTemplate restTemplate;
    private ObjectMapper objectMapper;



    @Data
    private static class ZhipuaiMessage {
        private String role;
        private String content;
        private List<Map<String, Object>> images;
    }

    @Data
    private static class ZhipuaiRequest {
        private String model;
        private List<ZhipuaiMessage> messages;
        private double temperature = 0.7;
        private int max_tokens = 1000;
    }

    @Data
    private static class ZhipuaiChoice {
        private ZhipuaiMessage message;
        private String finish_reason;
    }

    @Data
    private static class ZhipuaiUsage {
        private int prompt_tokens;
        private int completion_tokens;
        private int total_tokens;
    }

    @Data
    private static class ZhipuaiResponse {
        private String id;
        private String object;
        private long created;
        private String model;
        private List<ZhipuaiChoice> choices;
        private ZhipuaiUsage usage;
    }
    
    @PostConstruct
    public void init() {
        // 初始化HTTP客户端，添加超时配置
        this.restTemplate = new RestTemplate(getClientHttpRequestFactory());
        this.objectMapper = new ObjectMapper();

        if (zhipuaiEnabled && !zhipuaiApiKey.isEmpty()) {
            log.info("智谱AI功能已启用，将优先使用智谱AI API");
        } else {
            log.info("使用智能规则生成器生成描述");
        }
    }
    
    /**
     * 配置HTTP客户端的超时设置
     */
    private ClientHttpRequestFactory getClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 设置连接超时为10秒
        factory.setConnectTimeout(10000);
        // 设置读取超时为120秒，图片识别需要更长时间
        factory.setReadTimeout(120000);
        return factory;
    }

    public String generate(String category, String condition, String basicDesc) {
        // AI功能已通过zhipuaiEnabled和zhipuaiApiKey控制，无需单独检查aiEnabled

        boolean aiCallAttempted = false;
        boolean aiCallSuccess = false;
        
        if (zhipuaiEnabled && !zhipuaiApiKey.isEmpty()) {
            try {
                log.info("开始使用智谱AI生成描述...");
                
                String zhipuaiResult = generateWithZhipuai(category, condition, basicDesc);
                aiCallAttempted = true;
                
                if (zhipuaiResult != null && !zhipuaiResult.isEmpty()) {
                    log.info("智谱AI生成成功，返回AI生成的描述");
                    aiCallSuccess = true;
                    return zhipuaiResult;
                } else {
                    log.warn("智谱AI返回结果为空，将使用智能规则生成器");
                }
            } catch (org.springframework.web.client.ResourceAccessException e) {
                log.warn("智谱AI调用超时或连接失败，将使用智能规则生成器: {}", e.getMessage());
                aiCallAttempted = true;
            } catch (Exception e) {
                log.error("智谱AI生成失败，将使用智能规则生成器: {}", e.getMessage());
                aiCallAttempted = true;
            }
        }

        if (!aiCallAttempted) {
            log.info("AI未启用，直接使用智能规则生成器");
        } else if (!aiCallSuccess) {
            log.info("AI调用失败，使用智能规则生成器生成描述");
        }
        
        return generateWithRules(category, condition, basicDesc);
    }

    private String generateWithZhipuai(String category, String condition, String basicDesc) throws Exception {
        String prompt = buildPrompt(category, condition, basicDesc);
        
        ZhipuaiRequest request = new ZhipuaiRequest();
        request.setModel(zhipuaiTextModel);
        
        ZhipuaiMessage message = new ZhipuaiMessage();
        message.setRole("user");
        message.setContent(prompt);
        request.setMessages(List.of(message));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + zhipuaiApiKey);
        
        HttpEntity<ZhipuaiRequest> httpEntity = new HttpEntity<>(request, headers);
        
        ResponseEntity<ZhipuaiResponse> responseEntity = restTemplate.postForEntity(zhipuaiApiUrl, httpEntity, ZhipuaiResponse.class);
        
        if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
            ZhipuaiResponse zhipuaiResponse = responseEntity.getBody();
            if (zhipuaiResponse.getChoices() != null && !zhipuaiResponse.getChoices().isEmpty()) {
                String content = zhipuaiResponse.getChoices().get(0).getMessage().getContent();
                return content.trim();
            }
        }
        
        return null;
    }



    private String generateWithRules(String category, String condition, String basicDesc) {
        Random random = new Random();
        String safeCategory = category != null ? category : "商品";
        String safeCondition = condition != null ? condition : "二手";
        
        // 提取核心商品名称，避免直接使用长文本
        String coreProductName = extractCoreProductName(basicDesc);
        String safeBasicDesc = coreProductName != null && !coreProductName.isEmpty() ? coreProductName : "优质商品";

        List<String> templates = getDescriptionTemplates(safeCategory, safeCondition);
        String template = templates.get(random.nextInt(templates.size()));

        return String.format(template, safeBasicDesc, safeCondition);
    }

    private List<String> getDescriptionTemplates(String category, String condition) {
        List<String> templates = new ArrayList<>();

        String categoryLower = category.toLowerCase();
        String conditionLower = condition.toLowerCase();

        // 基础模板库
        Map<String, List<String>> categoryTemplates = new HashMap<>();
        categoryTemplates.put("book", Arrays.asList(
                "%s，%s，内容完整，笔记清晰，适合学习复习",
                "%s，%s，无涂画无破损，性价比超高",
                "%s，%s，经典教材，知识全面，值得拥有",
                "%s，%s，正版图书，保存完好，助力学业",
                "%s，%s，重点标注清晰，考试复习好帮手",
                "%s，%s，学科必备，内容详实，价格亲民"
        ));
        
        categoryTemplates.put("electronic", Arrays.asList(
                "%s，%s，功能完好，运行流畅，学生必备",
                "%s，%s，性能强劲，外观精美，物超所值",
                "%s，%s，配件齐全，电池耐用，性价比高",
                "%s，%s，无拆无修，原装正品，放心购买",
                "%s，%s，反应迅速，适合学习娱乐，价格实惠",
                "%s，%s，保养良好，功能正常，学生党首选"
        ));
        
        categoryTemplates.put("clothing", Arrays.asList(
                "%s，%s，款式时尚，质量上乘，价格实惠",
                "%s，%s，干净整洁，尺码标准，适合学生",
                "%s，%s，品牌正品，潮流设计，值得入手",
                "%s，%s，面料舒适，做工精细，穿着舒适",
                "%s，%s，百搭款式，适合各种场合，性价比高",
                "%s，%s，版型修身，时尚大方，学生必备"
        ));
        
        categoryTemplates.put("sports", Arrays.asList(
                "%s，%s，功能齐全，结实耐用，锻炼好帮手",
                "%s，%s，轻便实用，适合宿舍使用",
                "%s，%s，品牌正品，性能稳定，健身必备",
                "%s，%s，材质优良，使用顺手，运动好搭档",
                "%s，%s，设计合理，安全可靠，性价比高"
        ));
        
        categoryTemplates.put("daily", Arrays.asList(
                "%s，%s，实用方便，质量可靠，生活好帮手",
                "%s，%s，干净整洁，功能完好，物美价廉",
                "%s，%s，宿舍神器，节省空间，提升生活品质",
                "%s，%s，经久耐用，设计贴心，学生必备",
                "%s，%s，实用性强，价格实惠，值得拥有"
        ));
        
        categoryTemplates.put("stationery", Arrays.asList(
                "%s，%s，书写流畅，做工精细，适合学习使用",
                "%s，%s，质量可靠，手感舒适，学生必备",
                "%s，%s，设计精美，使用顺手，性价比高",
                "%s，%s，品质优良，书写清晰，学习好帮手",
                "%s，%s，材质优质，耐用实用，适合日常使用",
                "%s，%s，外观精致，功能完备，值得选购"
        ));
        
        categoryTemplates.put("general", Arrays.asList(
                "%s，%s，质量保证，价格实惠，欢迎选购",
                "%s，%s，功能完好，外观良好，性价比高",
                "%s，%s，实用性强，适合学生使用",
                "%s，%s，保存完好，功能正常，值得购买",
                "%s，%s，性价比超高，适合校园生活",
                "%s，%s，品质优良，价格亲民，学生首选"
        ));
        
        // 成色模板
        Map<String, List<String>> conditionTemplates = new HashMap<>();
        conditionTemplates.put("new", Arrays.asList(
                "%s，全新未使用，原装正品，品质保证",
                "%s，全新包装，功能完美，超值优惠",
                "%s，全新入手，闲置转让，价格美丽",
                "%s，全新未拆封，正品保障，性价比高"
        ));
        
        conditionTemplates.put("9new", Arrays.asList(
                "%s，九成新，几乎全新，成色极佳",
                "%s，九成新，使用痕迹少，性价比超高",
                "%s，九成新，保养良好，几乎无磨损",
                "%s，九成新，功能完美，外观靓丽"
        ));
        
        conditionTemplates.put("8new", Arrays.asList(
                "%s，八成新，功能完好，价格实惠",
                "%s，八成新，正常使用痕迹，物有所值",
                "%s，八成新，性价比高，实用性强",
                "%s，八成新，功能正常，外观尚可"
        ));
        
        // 分类匹配 - 先检查更具体的分类
        if (categoryLower.contains("电子") || categoryLower.contains("手机") || categoryLower.contains("电脑")) {
            templates.addAll(categoryTemplates.get("electronic"));
        } else if (categoryLower.contains("衣") || categoryLower.contains("鞋") || categoryLower.contains("包")) {
            templates.addAll(categoryTemplates.get("clothing"));
        } else if (categoryLower.contains("运动") || categoryLower.contains("健身")) {
            templates.addAll(categoryTemplates.get("sports"));
        } else if (categoryLower.contains("生活") || categoryLower.contains("日用")) {
            templates.addAll(categoryTemplates.get("daily"));
        } else if (categoryLower.contains("文具") || categoryLower.contains("办公") || categoryLower.contains("铅笔") || categoryLower.contains("笔")) {
            templates.addAll(categoryTemplates.get("stationery"));
        } else if (categoryLower.contains("书") || categoryLower.contains("图书") || categoryLower.contains("教材")) {
            templates.addAll(categoryTemplates.get("book"));
        } else {
            templates.addAll(categoryTemplates.get("general"));
        }
        
        // 成色匹配
        if (conditionLower.contains("全新")) {
            templates.addAll(conditionTemplates.get("new"));
        } else if (conditionLower.contains("九成") || conditionLower.contains("9成")) {
            templates.addAll(conditionTemplates.get("9new"));
        } else if (conditionLower.contains("八成") || conditionLower.contains("8成")) {
            templates.addAll(conditionTemplates.get("8new"));
        }
        
        // 通用增强模板
        templates.addAll(Arrays.asList(
                "%s，%s，校园闲置转让，价格实惠，欢迎咨询",
                "%s，%s，学生自用，保养精心，性价比高",
                "%s，%s，适合大学生使用，功能齐全，价格美丽",
                "%s，%s，闲置处理，物美价廉，先到先得",
                "%s，%s，品质可靠，学生首选，值得信赖"
        ));

        return templates;
    }



    private String buildPrompt(String category, String condition, String basicDesc) {
        return String.format(
                "请详细描述%s类商品，%s新，针对大学生群体，突出商品的实用性、性价比、外观特点和使用场景，要求70-80字，语言生动吸引人。商品：%s",
                category != null ? category : "通用",
                condition != null ? condition : "未知",
                basicDesc != null ? basicDesc : ""
        );
    }
    
    /**
     * 提取核心商品名称，避免直接使用长文本作为模板参数
     */
    private String extractCoreProductName(String basicDesc) {
        if (basicDesc == null || basicDesc.isEmpty()) {
            return null;
        }
        
        // 如果文本较短，直接使用
        if (basicDesc.length() <= 50) {
            return basicDesc;
        }
        
        // 清理文本，去除特殊字符
        String cleanedText = basicDesc.replaceAll("[\\s\\r\\n]+", " ").trim();
        
        // 特别处理开头为"这是一支"、"这是一个"等描述
        if (cleanedText.startsWith("这是一支")) {
            return extractAfterPrefix(cleanedText, "这是一支");
        } else if (cleanedText.startsWith("这是一个")) {
            return extractAfterPrefix(cleanedText, "这是一个");
        } else if (cleanedText.startsWith("这是一本")) {
            return extractAfterPrefix(cleanedText, "这是一本");
        } else if (cleanedText.startsWith("这是一台")) {
            return extractAfterPrefix(cleanedText, "这是一台");
        }
        
        // 按标点符号分割，取第一部分
        String[] parts = cleanedText.split("[，,。.！!？?；;：:]");
        if (parts.length > 0 && !parts[0].isEmpty()) {
            return parts[0];
        }
        
        // 按空格分割，取前几个词
        String[] words = cleanedText.split(" ");
        if (words.length == 0) {
            return null;
        }
        
        // 取前3个词作为核心名称
        int endIndex = Math.min(3, words.length);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < endIndex; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(words[i]);
        }
        
        return sb.toString();
    }
    
    /**
     * 提取前缀后的核心内容
     */
    private String extractAfterPrefix(String text, String prefix) {
        String afterPrefix = text.substring(prefix.length()).trim();
        // 按标点符号分割，取第一部分
        String[] parts = afterPrefix.split("[，,。.！!？?；;：:]");
        if (parts.length > 0 && !parts[0].isEmpty()) {
            return parts[0];
        }
        // 按空格分割，取前2个词
        String[] words = afterPrefix.split(" ");
        if (words.length == 0) {
            return null;
        }
        int endIndex = Math.min(2, words.length);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < endIndex; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(words[i]);
        }
        return sb.toString();
    }


    
    /**
     * 商品图片识别结果类
     */
    @Data
    public static class ProductRecognitionResult {
        private String name;
        private String category;
        private String description;
    }
    
    /**
     * 识别商品图片，返回商品名称和类别
     * @param imageBytes 图片字节数组
     * @return 商品识别结果
     * @throws Exception 识别失败时抛出异常
     */
    public ProductRecognitionResult recognizeProductImage(byte[] imageBytes) throws Exception {
        log.info("开始使用AI识别商品图片...");
        
        try {
            if (zhipuaiEnabled && !zhipuaiApiKey.isEmpty()) {
                log.info("使用智谱AI识别商品图片...");
                return recognizeProductImageWithZhipuai(imageBytes);
            } else {
                throw new IllegalStateException("AI功能已禁用");
            }
        } catch (Exception e) {
            log.error("AI图片识别失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    private ProductRecognitionResult recognizeProductImageWithZhipuai(byte[] imageBytes) throws Exception {
        String base64Image = java.util.Base64.getEncoder().encodeToString(imageBytes);
        
        // 构建正确的GLM-4V请求格式
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", zhipuaiImageModel);
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 1000);
        
        // 构建messages
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        
        // 构建content，包含文本和图片
        List<Map<String, Object>> content = new ArrayList<>();
        
        // 添加文本提示
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", "请严格识别这张图片中的商品，只返回JSON格式，包含name和category字段，例如：{\"name\": \"苹果手机\", \"category\": \"电子数码\"}。类别必须从以下列表中选择：电子数码、图书文具、运动户外、服装鞋包、生活用品、美妆护肤。如果是书籍、课本、教材、笔记本等，类别必须是'图书文具'。请仔细观察图片特征，绝对不要返回'未知'或'其他'。");
        content.add(textContent);
        
        // 添加图片
        Map<String, Object> imageContent = new HashMap<>();
        imageContent.put("type", "image_url");
        Map<String, String> imageUrl = new HashMap<>();
        imageUrl.put("url", "data:image/jpeg;base64," + base64Image);
        imageContent.put("image_url", imageUrl);
        content.add(imageContent);
        
        message.put("content", content);
        messages.add(message);
        requestBody.put("messages", messages);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + zhipuaiApiKey);
        
        HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(zhipuaiApiUrl, httpEntity, String.class);
        
        if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
            String responseBody = responseEntity.getBody();
            log.info("智谱AI图片识别响应: {}", responseBody);
            
            Map<String, Object> result = objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {});
            Object choicesObj = result.get("choices");
            
            if (choicesObj instanceof List<?>) {
                List<?> choicesList = (List<?>) choicesObj;
                if (!choicesList.isEmpty()) {
                    Object choiceObj = choicesList.get(0);
                    if (choiceObj instanceof Map<?, ?>) {
                        Map<?, ?> choice = (Map<?, ?>) choiceObj;
                        Object messageObj = choice.get("message");
                        if (messageObj instanceof Map<?, ?>) {
                            Map<?, ?> responseMessage = (Map<?, ?>) messageObj;
                            Object contentObj = responseMessage.get("content");
                            if (contentObj instanceof String) {
                                String responseContent = (String) contentObj;
                                log.info("智谱AI图片识别结果: {}", responseContent);
                                
                                return parseRecognitionResult(responseContent);
                            }
                        }
                    }
                }
            }
        }
        
        throw new Exception("智谱AI图片识别失败");
    }



    private ProductRecognitionResult parseRecognitionResult(String aiResponse) throws Exception {
        ProductRecognitionResult recognitionResult = new ProductRecognitionResult();
        
        int jsonStart = aiResponse.indexOf("{");
        int jsonEnd = aiResponse.lastIndexOf("}") + 1;
        log.info("JSON起始位置: {}, 结束位置: {}", jsonStart, jsonEnd);
        
        if (jsonStart != -1 && jsonEnd != -1) {
            String jsonPart = aiResponse.substring(jsonStart, jsonEnd);
            log.info("提取的JSON部分: {}", jsonPart);
            
            Map<String, String> jsonMap = objectMapper.readValue(jsonPart, new TypeReference<Map<String, String>>() {});
            log.info("解析后的JSON Map: {}", jsonMap);
            
            String productName = jsonMap.getOrDefault("name", "");
            recognitionResult.setName(productName);
            log.info("AI识别的商品名称: {}", productName);
            
            String aiCategory = jsonMap.getOrDefault("category", "");
            log.info("AI返回的分类: {}", aiCategory);
            
            String lowerProductName = productName.toLowerCase();
            log.info("开始根据商品名称'{}'和AI返回分类'{}'匹配最终分类", lowerProductName, aiCategory);
            
            // 优先根据商品名称确定分类，确保准确性
            if (lowerProductName.contains("手机") || lowerProductName.contains("电脑") || lowerProductName.contains("平板") || 
                lowerProductName.contains("耳机") || lowerProductName.contains("电子") || lowerProductName.contains("数码") ||
                lowerProductName.contains("watch") || lowerProductName.contains("watch")) {
                recognitionResult.setCategory("电子数码");
                log.info("根据商品名称匹配到分类: 电子数码");
            } else if (lowerProductName.contains("书") || lowerProductName.contains("课本") || lowerProductName.contains("教材") || 
                       lowerProductName.contains("书籍") || lowerProductName.contains("笔记本") || lowerProductName.contains("本子") ||
                       lowerProductName.contains("笔") || lowerProductName.contains("文具")) {
                recognitionResult.setCategory("图书文具");
                log.info("根据商品名称匹配到分类: 图书文具");
            } else if (lowerProductName.contains("衣服") || lowerProductName.contains("鞋") || lowerProductName.contains("包") || 
                       lowerProductName.contains("服装") || lowerProductName.contains("服饰")) {
                recognitionResult.setCategory("服装鞋包");
                log.info("根据商品名称匹配到分类: 服装鞋包");
            } else if (lowerProductName.contains("运动") || lowerProductName.contains("健身") || lowerProductName.contains("球") || 
                       lowerProductName.contains("户外") || lowerProductName.contains("体育")) {
                recognitionResult.setCategory("运动户外");
                log.info("根据商品名称匹配到分类: 运动户外");
            } else if (lowerProductName.contains("生活") || lowerProductName.contains("日用") || lowerProductName.contains("家居") || 
                       lowerProductName.contains("用品") || lowerProductName.contains("日常")) {
                recognitionResult.setCategory("生活用品");
                log.info("根据商品名称匹配到分类: 生活用品");
            } else if (lowerProductName.contains("化妆品") || lowerProductName.contains("美妆") || lowerProductName.contains("护肤") ||
                       lowerProductName.contains("化妆") || lowerProductName.contains("美容")) {
                recognitionResult.setCategory("美妆护肤");
                log.info("根据商品名称匹配到分类: 美妆护肤");
            } else if (aiCategory != null && !aiCategory.trim().isEmpty() && !aiCategory.toLowerCase().contains("未知") && !aiCategory.toLowerCase().contains("其他")) {
                // 如果商品名称无法匹配，且AI返回有效分类，则使用AI返回的分类
                recognitionResult.setCategory(aiCategory);
                log.info("使用AI返回的分类: {}", aiCategory);
            } else {
                // 无法匹配分类，使用默认分类
                recognitionResult.setCategory("图书文具");
                log.info("无法匹配分类，使用默认分类: 图书文具");
            }
            
            log.info("AI图片识别成功，返回AI生成的结果");
            return recognitionResult;
        } else {
            log.warn("AI返回的结果不是JSON格式，尝试直接解析: {}", aiResponse);
            recognitionResult.setName(aiResponse);
            
            String responseLower = aiResponse.toLowerCase();
            if (responseLower.contains("电子") || responseLower.contains("手机") || responseLower.contains("电脑")) {
                recognitionResult.setCategory("电子数码");
            } else if (responseLower.contains("书") || responseLower.contains("课本") || responseLower.contains("教材") || 
                       responseLower.contains("书籍") || responseLower.contains("笔记本") || responseLower.contains("本子") ||
                       responseLower.contains("book")) {
                recognitionResult.setCategory("图书文具");
            } else if (responseLower.contains("运动") || responseLower.contains("健身")) {
                recognitionResult.setCategory("运动户外");
            } else if (responseLower.contains("衣服") || responseLower.contains("鞋") || responseLower.contains("包")) {
                recognitionResult.setCategory("服装鞋包");
            } else if (responseLower.contains("生活") || responseLower.contains("日用")) {
                recognitionResult.setCategory("生活用品");
            } else if (responseLower.contains("化妆品") || responseLower.contains("美妆") || responseLower.contains("护肤")) {
                recognitionResult.setCategory("美妆护肤");
            } else {
                recognitionResult.setCategory("图书文具");
            }
            
            log.info("AI图片识别成功，返回直接解析的结果");
            return recognitionResult;
        }
    }
}