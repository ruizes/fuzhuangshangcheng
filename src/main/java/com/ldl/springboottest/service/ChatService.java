package com.ldl.springboottest.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldl.springboottest.entity.*;
import com.ldl.springboottest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;
    @Autowired
    private ChatSessionRepository chatSessionRepository;
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    @Autowired
    private CommodityRepository commodityRepository;
    @Autowired
    private OrdersRepository ordersRepository;
    @Autowired
    private Order_DetailRepository order_detailRepository;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private List<KnowledgeBase> cachedKnowledge = null;
    private Map<String, List<Commodity>> cachedRecommendations = new HashMap<>();

    private void initKnowledgeBase() {
        if (cachedKnowledge != null && !cachedKnowledge.isEmpty()) {
            return;
        }
        
        cachedKnowledge = new ArrayList<>();
        
        addKnowledge("问候", "你好|您好|hi|hello|在吗", 
                "您好！我是智能客服小衣，很高兴为您服务！😊\n\n" +
                "我可以帮您：\n" +
                "1️⃣ 推荐合适的衣服\n" +
                "2️⃣ 查询订单状态\n" +
                "3️⃣ 处理售后问题\n" +
                "4️⃣ 解答常见问题\n\n" +
                "请问有什么可以帮您的吗？");
        
        addKnowledge("问候", "谢谢|感谢|多谢", 
                "不客气！很高兴能帮到您！如果还有其他问题，随时告诉我哦~ 😊");
        
        addKnowledge("问候", "再见|拜拜|再见了|88", 
                "好的，祝您生活愉快！期待下次为您服务！👋");
        
        addKnowledge("商品推荐", "推荐|衣服|服装|推荐一下|帮我选|买什么|想买", 
                "好的！让我为您推荐一些热门商品~ 🌟\n\n" +
                "✨ 温馨提示：您可以告诉我您的需求，比如：\n" +
                "• \"我想买一件连衣裙\"\n" +
                "• \"推荐一件外套\"\n" +
                "• \"有什么新款吗？\"");
        
        addKnowledge("商品推荐", "连衣裙|裙子", 
                "为您推荐几款漂亮的连衣裙~ 👗\n\n" +
                "🌸 碎花设计感连衣裙\n" +
                "   价格：¥607 | 品牌：PRICH\n\n" +
                "🌸 气质碎花大码真丝连衣裙\n" +
                "   价格：¥289 | 品牌：执着真丝\n\n" +
                "🌸 海军风翻领连衣裙\n" +
                "   价格：¥158 | 店铺：怡情姿旗舰店\n\n" +
                "您喜欢哪一款呢？或者告诉我您的具体需求~");
        
        addKnowledge("商品推荐", "外套|西装|西服|上衣", 
                "为您推荐几款时尚外套~ 🧥\n\n" +
                "✨ 千鸟格羊毛西服\n" +
                "   价格：¥399 | 店铺：怡情姿旗舰店\n\n" +
                "✨ 复古极简中长款西装\n" +
                "   价格：¥638 | 品牌：Z老板 ZIA ZHANG\n\n" +
                "✨ 格子小西装女\n" +
                "   价格：¥72 | 店铺：侃侃衣诚旗舰店\n\n" +
                "这些款式很受欢迎哦~ 需要我帮您查看更多细节吗？");
        
        addKnowledge("商品推荐", "新款|新品|最新|最近", 
                "我们最近上架了很多新款！让我为您介绍几款热门新品~ ✨\n\n" +
                "🌟 新款推荐：\n\n" +
                "1️⃣ PRICH夏季新款气质连衣裙\n" +
                "   修身显瘦，碎花设计，非常适合夏季穿着！\n\n" +
                "2️⃣ 思洛町春季英伦风西服\n" +
                "   千鸟格设计，修身收腰，职场必备！\n\n" +
                "3️⃣ 短款夹克衫女\n" +
                "   宽松BF风，连帽设计，休闲时尚！\n\n" +
                "您对哪种类型的服装比较感兴趣呢？");
        
        addKnowledge("商品推荐", "便宜|实惠|性价比|打折|促销", 
                "为您推荐几款性价比很高的商品~ 💰\n\n" +
                "💝 超值推荐：\n\n" +
                "1️⃣ 格子小西装女\n" +
                "   原价：¥298 | 现价：¥72\n" +
                "   折扣力度很大哦！\n\n" +
                "2️⃣ 粉色格子西装\n" +
                "   原价：¥168 | 现价：¥63\n" +
                "   韩版小个子必备！\n\n" +
                "3️⃣ 海军风翻领连衣裙\n" +
                "   价格：¥158\n" +
                "   法式复古风，气质满满！\n\n" +
                "这些都是热卖商品，库存有限，先到先得哦~");
        
        addKnowledge("商品推荐", "尺码|尺寸|大小|码数", 
                "关于尺码问题，我来为您解答~ 📏\n\n" +
                "📐 尺码参考：\n\n" +
                "• 女装常见尺码：S、M、L、XL、XXL、3XL\n" +
                "• 具体尺码请参考商品详情页的尺码表\n\n" +
                "💡 选购建议：\n\n" +
                "1️⃣ 测量您的胸围、腰围、肩宽等数据\n" +
                "2️⃣ 对比商品详情页的尺码表\n" +
                "3️⃣ 如果您喜欢宽松，可以选大一码\n" +
                "4️⃣ 不确定的话，可以咨询我们的人工客服\n\n" +
                "您想了解哪个商品的尺码信息呢？");
        
        addKnowledge("商品推荐", "颜色|款式|哪个好|选哪个", 
                "选择颜色和款式是很个人的事情呢~ 让我给您一些建议~ 🎨\n\n" +
                "🌈 颜色选择建议：\n\n" +
                "• 黑色：经典百搭，显瘦必备\n" +
                "• 白色：清新干净，夏季首选\n" +
                "• 粉色：温柔甜美，减龄神器\n" +
                "• 蓝色：优雅气质，显白利器\n" +
                "• 格子：复古时尚，永不过时\n\n" +
                "👗 款式选择建议：\n\n" +
                "• 日常通勤：简约大气款式\n" +
                "• 约会聚会：甜美可爱款式\n" +
                "• 职场办公：干练利落款式\n\n" +
                "您更看重什么场合穿着呢？或者告诉我您的穿衣风格~");
        
        addKnowledge("订单查询", "订单|我的订单|查订单|订单状态", 
                "好的，让我来帮您查询订单~ 📦\n\n" +
                "您可以告诉我：\n" +
                "• 订单编号（如：20210510114634）\n" +
                "• 或者告诉我您想查询什么状态的订单\n\n" +
                "订单状态说明：\n" +
                "🔴 未支付 - 订单已创建，等待付款\n" +
                "🟡 已支付 - 付款成功，等待发货\n" +
                "🟢 已发货 - 商品已发出，配送中\n" +
                "✅ 已收货 - 商品已送达\n" +
                "💬 已评价 - 订单已完成评价\n\n" +
                "您想查询哪个订单呢？");
        
        addKnowledge("订单查询", "20210510114634|20210511214248|20210513105058", 
                "好的，让我为您查询这个订单~ 🔍\n\n" +
                "💡 提示：您可以直接告诉我订单号，或者告诉我订单号里的数字，我来帮您查询！\n\n" +
                "如果您不确定订单号，可以：\n" +
                "• 说\"查看我的所有订单\"\n" +
                "• 说\"查看已发货订单\"\n" +
                "• 说\"查看待收货订单\"");
        
        addKnowledge("订单查询", "所有订单|全部订单|我的所有", 
                "好的！让我为您说明如何查询所有订单~ 📋\n\n" +
                "您可以在个人中心查看所有订单，或者告诉我您的用户账号，我来帮您查询！\n\n" +
                "💡 您也可以按状态筛选：\n" +
                "• \"查看未支付订单\"\n" +
                "• \"查看已支付订单\"\n" +
                "• \"查看已发货订单\"\n" +
                "• \"查看已收货订单\"\n\n" +
                "您的用户账号是什么呢？或者您想查看哪种状态的订单？");
        
        addKnowledge("售后问题", "售后|退款|退货|换货|申请售后", 
                "好的，我来为您解答售后相关问题~ 🛠️\n\n" +
                "📋 售后类型：\n\n" +
                "1️⃣ 仅退款\n" +
                "   - 商品问题无需退货\n" +
                "   - 申请后等待商家审核\n\n" +
                "2️⃣ 退货退款\n" +
                "   - 需要将商品寄回\n" +
                "   - 商家确认收货后退款\n\n" +
                "3️⃣ 换货\n" +
                "   - 将商品寄回\n" +
                "   - 商家重新发货\n\n" +
                "💡 售后流程：\n" +
                "用户申请 → 商家审核 → 用户退货(如需要) → 商家收货 → 退款/换货\n\n" +
                "如果商家拒绝，您还可以申诉哦！\n\n" +
                "您具体遇到了什么问题呢？");
        
        addKnowledge("售后问题", "怎么申请|如何申请|申请步骤", 
                "让我来告诉您如何申请售后~ 📝\n\n" +
                "📋 申请步骤：\n\n" +
                "1️⃣ 找到您的订单\n" +
                "   - 在订单列表中找到需要售后的订单\n\n" +
                "2️⃣ 点击申请售后\n" +
                "   - 选择售后类型：仅退款/退货退款/换货\n\n" +
                "3️⃣ 填写申请信息\n" +
                "   - 填写申请原因\n" +
                "   - 填写申请退款金额\n\n" +
                "4️⃣ 提交申请\n" +
                "   - 等待商家审核\n\n" +
                "⏰ 处理时效：\n" +
                "• 商家通常会在24小时内处理\n" +
                "• 如果超时未处理，系统会自动处理\n\n" +
                "您现在是想申请售后吗？我可以帮您查询是否有可以申请售后的订单~");
        
        addKnowledge("售后问题", "审核|等待审核|商家处理", 
                "关于审核等待的问题~ ⏳\n\n" +
                "📋 审核流程：\n\n" +
                "1️⃣ 等待商家审核\n" +
                "   - 状态：待商家审核\n" +
                "   - 商家会在规定时间内处理\n\n" +
                "2️⃣ 审核结果\n" +
                "   - ✅ 同意：进入下一步\n" +
                "   - ❌ 拒绝：您可以申请申诉\n\n" +
                "💡 注意事项：\n\n" +
                "• 如果商家超时未处理，系统会自动处理\n" +
                "• 如果商家拒绝，您可以在售后详情页申请申诉\n" +
                "• 申诉需要填写详细的申诉原因\n\n" +
                "您的售后申请现在是什么状态呢？");
        
        addKnowledge("售后问题", "申诉|投诉|商家拒绝|不同意", 
                "很抱歉让您遇到了这样的问题！😔\n\n" +
                "📋 申诉流程：\n\n" +
                "1️⃣ 申请申诉\n" +
                "   - 在售后详情页点击\"申诉\"\n" +
                "   - 填写详细的申诉原因\n\n" +
                "2️⃣ 平台处理\n" +
                "   - 管理员会审核您的申诉\n" +
                "   - 根据双方提供的信息做出判断\n\n" +
                "3️⃣ 处理结果\n" +
                "   - ✅ 支持用户：继续售后流程\n" +
                "   - ❌ 支持商家：关闭售后申请\n\n" +
                "💡 申诉建议：\n\n" +
                "• 提供清晰的问题描述\n" +
                "• 准备好相关证据（如照片、聊天记录等）\n" +
                "• 保持理性沟通\n\n" +
                "您的申诉已经提交了吗？需要我帮您查看申诉状态吗？");
        
        addKnowledge("物流问题", "物流|快递|发货|配送|什么时候到", 
                "让我来为您解答物流相关问题~ 🚚\n\n" +
                "📦 发货时间：\n\n" +
                "• 现货商品：24小时内发货\n" +
                "• 预售商品：按照页面说明时间发货\n" +
                "• 特殊商品：可能需要更长时间\n\n" +
                "📍 配送时间：\n\n" +
                "• 同城：1-2天\n" +
                "• 省内：2-3天\n" +
                "• 跨省：3-5天\n" +
                "• 偏远地区：5-7天\n\n" +
                "🔍 查询物流：\n\n" +
                "• 可以在订单详情页查看物流信息\n" +
                "• 复制物流单号到快递公司官网查询\n" +
                "• 如果物流异常，请联系客服\n\n" +
                "您的订单是已发货状态吗？需要我帮您查询订单状态吗？");
        
        addKnowledge("物流问题", "收到货|确认收货|已送达", 
                "很高兴您收到商品了！🎉\n\n" +
                "📋 收货后建议：\n\n" +
                "1️⃣ 检查商品\n" +
                "   - 检查商品是否完好\n" +
                "   - 检查尺码、颜色是否正确\n" +
                "   - 检查是否有质量问题\n\n" +
                "2️⃣ 确认收货\n" +
                "   - 如果商品没问题，可以点击确认收货\n" +
                "   - 确认收货后，款项会转给卖家\n\n" +
                "3️⃣ 评价商品\n" +
                "   - 您的评价对其他买家很有帮助\n" +
                "   - 真实的评价可以帮助我们改进\n\n" +
                "💡 如果商品有问题：\n\n" +
                "• 7天内可以申请无理由退换\n" +
                "• 质量问题可以申请售后\n" +
                "• 联系客服获取帮助\n\n" +
                "商品还满意吗？有任何问题都可以告诉我哦~");
        
        addKnowledge("支付问题", "支付|付款|钱|支付方式|怎么付", 
                "让我来为您解答支付相关问题~ 💳\n\n" +
                "💳 支持的支付方式：\n\n" +
                "• 微信支付\n" +
                "• 支付宝\n" +
                "• 银行卡支付\n" +
                "• 平台余额支付\n\n" +
                "🔒 支付安全：\n\n" +
                "• 所有支付都经过加密处理\n" +
                "• 您的支付信息不会被泄露\n" +
                "• 遇到异常请立即联系客服\n\n" +
                "⚠️ 支付异常处理：\n\n" +
                "1️⃣ 支付失败\n" +
                "   - 检查网络连接\n" +
                "   - 检查余额是否充足\n" +
                "   - 稍后重试\n\n" +
                "2️⃣ 重复扣款\n" +
                "   - 保存支付凭证\n" +
                "   - 联系客服处理\n\n" +
                "您在支付时遇到了什么问题吗？");
        
        addKnowledge("账户问题", "账号|账户|登录|注册|密码", 
                "让我来为您解答账户相关问题~ 👤\n\n" +
                "🔐 登录问题：\n\n" +
                "1️⃣ 忘记密码\n" +
                "   - 点击\"忘记密码\"\n" +
                "   - 通过手机号或邮箱找回\n\n" +
                "2️⃣ 账号锁定\n" +
                "   - 多次输错密码会锁定\n" +
                "   - 联系客服解锁\n\n" +
                "📝 注册问题：\n\n" +
                "• 使用手机号注册\n" +
                "• 接收验证码验证\n" +
                "• 设置登录密码\n\n" +
                "🔒 账户安全：\n\n" +
                "• 定期修改密码\n" +
                "• 不要在公共设备上保存密码\n" +
                "• 注意识别钓鱼网站\n\n" +
                "您遇到了什么账户问题呢？");
        
        addKnowledge("常见问题", "你们|商家|店铺|客服", 
                "您好！让我为您介绍一下我们~ 🏪\n\n" +
                "🏢 关于我们：\n\n" +
                "我们是一个专业的服装商城平台，汇聚了众多优质商家！\n\n" +
                "👗 合作品牌/店铺：\n\n" +
                "• 怡情姿旗舰店 - 专注女装，品质保证\n" +
                "• 侃侃衣诚旗舰店 - 性价比首选\n" +
                "• PRICH官方旗舰店 - 高端女装品牌\n" +
                "• 还有更多优质商家等您发现！\n\n" +
                "💝 我们的承诺：\n\n" +
                "• 正品保障，假一赔十\n" +
                "• 7天无理由退换\n" +
                "• 专业客服团队\n" +
                "• 快速发货\n\n" +
                "有什么我可以帮您的吗？");
        
        addKnowledge("常见问题", "帮助|教程|怎么操作|不会用", 
                "别担心，让我来帮助您！🤝\n\n" +
                "📖 新手教程：\n\n" +
                "1️⃣ 浏览商品\n" +
                "   - 首页推荐热门商品\n" +
                "   - 分类导航浏览\n" +
                "   - 搜索框搜索\n\n" +
                "2️⃣ 加入购物车\n" +
                "   - 选择颜色、尺码\n" +
                "   - 点击加入购物车\n" +
                "   - 可在购物车统一结算\n\n" +
                "3️⃣ 下单支付\n" +
                "   - 选择收货地址\n" +
                "   - 选择支付方式\n" +
                "   - 确认订单信息\n" +
                "   - 完成支付\n\n" +
                "4️⃣ 等待收货\n" +
                "   - 关注物流信息\n" +
                "   - 收到货后检查\n" +
                "   - 确认收货并评价\n\n" +
                "💡 有任何问题，随时问我！\n\n" +
                "您现在想做什么呢？");
        
        addKnowledge("其他", "*", 
                "抱歉，我暂时无法理解您的问题。😅\n\n" +
                "您可以尝试这样问我：\n\n" +
                "👗 购物相关：\n" +
                "• \"推荐一件连衣裙\"\n" +
                "• \"有什么新款？\"\n" +
                "• \"这件衣服有什么尺码？\"\n\n" +
                "📦 订单相关：\n" +
                "• \"我的订单在哪里？\"\n" +
                "• \"订单什么时候发货？\"\n" +
                "• \"怎么查物流？\"\n\n" +
                "🛠️ 售后相关：\n" +
                "• \"怎么申请退款？\"\n" +
                "• \"商家拒绝了怎么办？\"\n" +
                "• \"怎么申诉？\"\n\n" +
                "或者您可以直接描述您遇到的问题，我会尽力帮助您！😊");
    }

    private void addKnowledge(String category, String keywords, String answer) {
        KnowledgeBase kb = new KnowledgeBase();
        kb.setCategory(category);
        kb.setKeywords(keywords);
        kb.setAnswer(answer);
        kb.setPriority(10);
        kb.setStatus("启用");
        kb.setCreateTime(sdf.format(new Date()));
        cachedKnowledge.add(kb);
    }

    public ChatSession getOrCreateSession(String userUnumber) {
        Optional<ChatSession> existingSession = chatSessionRepository.findByuserUnumberAndStatus(userUnumber, "进行中");
        
        if (existingSession.isPresent()) {
            return existingSession.get();
        }

        ChatSession session = new ChatSession();
        session.setUserUnumber(userUnumber);
        session.setStatus("进行中");
        session.setCreateTime(sdf.format(new Date()));
        session.setLastMessageTime(sdf.format(new Date()));
        session.setUnreadCount("0");
        session.setSource("网页");
        
        return chatSessionRepository.save(session);
    }

    public ChatMessage saveMessage(Integer sessionId, String sender, String senderType, 
            String content, String messageType) {
        
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSender(sender);
        message.setSenderType(senderType);
        message.setContent(content);
        message.setMessageType(messageType);
        message.setCreateTime(sdf.format(new Date()));
        
        return chatMessageRepository.save(message);
    }

    public String processUserMessage(String userUnumber, String userMessage) {
        initKnowledgeBase();
        
        ChatSession session = getOrCreateSession(userUnumber);
        
        saveMessage(session.getSessionId(), userUnumber, "用户", userMessage, "文本");
        
        String response = generateResponse(userMessage, userUnumber);
        
        ChatMessage botMessage = saveMessage(session.getSessionId(), "智能客服", "系统", response, "文本");
        
        session.setLastMessageTime(sdf.format(new Date()));
        session.setLastMessage(response.length() > 50 ? response.substring(0, 50) + "..." : response);
        chatSessionRepository.save(session);
        
        return response;
    }

    private String generateResponse(String userMessage, String userUnumber) {
        String lowerMessage = userMessage.toLowerCase();
        
        if (hasSpecificProductKeyword(userMessage)) {
            return generateRecommendationResponse(userMessage);
        }
        
        for (KnowledgeBase kb : cachedKnowledge) {
            if (!"启用".equals(kb.getStatus())) continue;
            
            String[] keywords = kb.getKeywords().split("\\|");
            for (String keyword : keywords) {
                if (lowerMessage.contains(keyword.toLowerCase())) {
                    if ("订单查询".equals(kb.getCategory()) && isOrderNumber(userMessage)) {
                        return queryOrderByNumber(userMessage);
                    }
                    if ("商品推荐".equals(kb.getCategory())) {
                        if (containsRecommendationKeywords(lowerMessage)) {
                            return generateRecommendationResponse(userMessage);
                        }
                    }
                    return kb.getAnswer();
                }
            }
        }
        
        if (containsRecommendationKeywords(lowerMessage)) {
            return generateRecommendationResponse(userMessage);
        }
        
        if (containsOrderKeywords(lowerMessage)) {
            return processOrderQuery(userMessage, userUnumber);
        }
        
        for (KnowledgeBase kb : cachedKnowledge) {
            if ("其他".equals(kb.getCategory())) {
                return kb.getAnswer();
            }
        }
        
        return "抱歉，我暂时无法理解您的问题。您可以尝试问我关于商品、订单或售后的问题~";
    }
    
    private boolean hasSpecificProductKeyword(String message) {
        String lowerMessage = message.toLowerCase();
        String[] specificKeywords = {"连衣裙", "裙子", "外套", "西装", "西服", "上衣", 
                "新款", "新品", "便宜", "实惠", "性价比", "打折", "促销",
                "T恤", "裤子", "衬衫", "毛衣", "针织衫", "大衣", "风衣", "夹克"};
        
        boolean hasSpecific = false;
        for (String kw : specificKeywords) {
            if (lowerMessage.contains(kw)) {
                hasSpecific = true;
                break;
            }
        }
        
        return hasSpecific;
    }

    private boolean isOrderNumber(String message) {
        return message.matches(".*\\d{12,}.*");
    }

    private String queryOrderByNumber(String orderNumber) {
        try {
            String actualNumber = orderNumber.replaceAll("[^\\d]", "");
            List<Orders> orders = ordersRepository.findByonumber(actualNumber);
            
            if (orders.isEmpty()) {
                return "抱歉，没有找到订单号为 " + actualNumber + " 的订单。请确认订单号是否正确~";
            }
            
            Orders order = orders.get(0);
            List<Order_Detail> details = order_detailRepository.findByorderonumber(order.getOnumber());
            
            StringBuilder sb = new StringBuilder();
            sb.append("📋 订单信息：\n\n");
            sb.append("🔢 订单号：").append(order.getOnumber()).append("\n");
            sb.append("📅 下单时间：").append(order.getCreatedtime()).append("\n");
            sb.append("💰 订单金额：¥").append(order.getOcost()).append("\n");
            sb.append("📍 收货地址：").append(order.getUseraddress()).append("\n");
            sb.append("👤 收货人：").append(order.getConsigneename());
            sb.append(" (").append(order.getPhonenumber()).append(")\n\n");
            
            sb.append("📦 订单商品：\n");
            for (Order_Detail detail : details) {
                sb.append("\n• ").append(detail.getCommodityname()).append("\n");
                sb.append("  颜色：").append(detail.getCommoditycolor());
                sb.append(" | 尺码：").append(detail.getCommoditysize());
                sb.append(" | 数量：").append(detail.getCommoditycount()).append("\n");
                sb.append("  状态：").append(getStatusEmoji(detail.getCommoditystatus())).append(" ").append(detail.getCommoditystatus());
                sb.append(" | 金额：¥").append(detail.getOrdercommoditycount()).append("\n");
            }
            
            sb.append("\n\n💡 您可以：\n");
            sb.append("• 查看物流信息\n");
            sb.append("• 申请售后\n");
            sb.append("• 确认收货\n");
            sb.append("• 评价商品\n\n");
            sb.append("还有什么我可以帮您的吗？");
            
            return sb.toString();
            
        } catch (Exception e) {
            return "查询订单时出现错误，请稍后重试~";
        }
    }

    private String getStatusEmoji(String status) {
        Map<String, String> emojiMap = new HashMap<>();
        emojiMap.put("未支付", "🔴");
        emojiMap.put("已支付", "🟡");
        emojiMap.put("已发货", "🟢");
        emojiMap.put("已收货", "✅");
        emojiMap.put("已评价", "💬");
        return emojiMap.getOrDefault(status, "📋");
    }

    private boolean containsRecommendationKeywords(String message) {
        String[] keywords = {"连衣裙", "裙子", "外套", "西装", "西服", "上衣", 
                "新款", "新品", "便宜", "实惠", "性价比", "好看", "漂亮", "时尚", "潮流"};
        for (String kw : keywords) {
            if (message.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private String generateRecommendationResponse(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();
        
        try {
            List<Commodity> allCommodities = commodityRepository.findAll();
            if (allCommodities == null || allCommodities.isEmpty()) {
                return "抱歉，暂时没有找到合适的推荐商品。请稍后再来看看~";
            }
            
            List<Commodity> availableCommodities = new ArrayList<>();
            for (Commodity c : allCommodities) {
                if (c != null && "已通过".equals(c.getCstatus())) {
                    availableCommodities.add(c);
                }
            }
            
            if (availableCommodities.isEmpty()) {
                return "抱歉，暂时没有找到合适的推荐商品。请稍后再来看看~";
            }
            
            String detectedType = detectSimpleProductType(lowerMessage);
            List<Commodity> matched = new ArrayList<>();
            
            if (detectedType != null) {
                for (Commodity c : availableCommodities) {
                    if (c.getCname() != null && matchSimpleType(c.getCname().toLowerCase(), detectedType)) {
                        matched.add(c);
                    }
                }
            }
            
            List<Commodity> toShow;
            if (!matched.isEmpty()) {
                toShow = matched;
            } else {
                toShow = availableCommodities;
            }
            
            List<Commodity> shuffled = new ArrayList<>(toShow);
            Collections.shuffle(shuffled);
            
            int count = Math.min(3, shuffled.size());
            
            StringBuilder sb = new StringBuilder();
            
            if (detectedType != null) {
                sb.append("✨ 为您推荐几款").append(getSimpleTypeName(detectedType)).append("：\n\n");
            } else {
                sb.append("✨ 为您推荐以下热门商品：\n\n");
            }
            
            for (int i = 0; i < count; i++) {
                Commodity c = shuffled.get(i);
                sb.append(i + 1).append("️⃣ ");
                if (c.getCname() != null && !c.getCname().isEmpty()) {
                    sb.append(c.getCname());
                } else {
                    sb.append("精选商品");
                }
                sb.append("\n");
                
                sb.append("   💰 价格：¥");
                if (c.getCnowprice() != null && !c.getCnowprice().isEmpty()) {
                    sb.append(c.getCnowprice());
                } else {
                    sb.append("咨询客服");
                }
                
                if (c.getColdprice() != null && !c.getColdprice().isEmpty() 
                        && !c.getColdprice().equals(c.getCnowprice())) {
                    sb.append(" (原价：¥").append(c.getColdprice()).append(")");
                }
                sb.append("\n");
                
                sb.append("   🏪 店铺：");
                if (c.getStorename() != null && !c.getStorename().isEmpty()) {
                    sb.append(c.getStorename());
                } else {
                    sb.append("品牌店铺");
                }
                sb.append("\n");
                
                sb.append("   📊 销量：");
                if (c.getCsales() != null && !c.getCsales().isEmpty()) {
                    sb.append(c.getCsales());
                } else {
                    sb.append("热销中");
                }
                sb.append("件\n\n");
            }
            
            if (detectedType == null) {
                sb.append("💡 您可以告诉我具体想要什么类型的衣服，比如：\n");
                sb.append("• \"推荐一件连衣裙\"\n");
                sb.append("• \"我想要一件外套\"\n");
                sb.append("• \"有什么好看的上衣？\"\n");
            } else {
                sb.append("💡 您可以点击商品查看详情，或者告诉我更具体的需求~");
            }
            
            return sb.toString();
            
        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉，推荐商品时出现了问题。请稍后再试~";
        }
    }
    
    private String detectSimpleProductType(String message) {
        if (message.contains("连衣裙") || message.contains("裙子")) {
            return "连衣裙";
        }
        if (message.contains("外套") || message.contains("西装") || message.contains("西服") 
                || message.contains("上衣") || message.contains("夹克") || message.contains("风衣") 
                || message.contains("大衣") || message.contains("小西装")) {
            return "外套";
        }
        if (message.contains("t恤") || message.contains("体恤")) {
            return "T恤";
        }
        if (message.contains("裤子") || message.contains("牛仔裤") || message.contains("休闲裤")) {
            return "裤子";
        }
        if (message.contains("衬衫") || message.contains("衬衣")) {
            return "衬衫";
        }
        if (message.contains("毛衣") || message.contains("针织衫") || message.contains("线衣")) {
            return "毛衣";
        }
        if (message.contains("新款") || message.contains("新品")) {
            return "新款";
        }
        if (message.contains("便宜") || message.contains("实惠") || message.contains("性价比")
                || message.contains("打折") || message.contains("促销")) {
            return "优惠";
        }
        return null;
    }
    
    private boolean matchSimpleType(String productNameLower, String type) {
        if ("连衣裙".equals(type)) {
            return productNameLower.contains("连衣裙") || productNameLower.contains("裙子");
        }
        if ("外套".equals(type)) {
            return productNameLower.contains("外套") || productNameLower.contains("西装") 
                    || productNameLower.contains("西服") || productNameLower.contains("上衣")
                    || productNameLower.contains("夹克") || productNameLower.contains("风衣")
                    || productNameLower.contains("大衣") || productNameLower.contains("小西装");
        }
        if ("T恤".equals(type)) {
            return productNameLower.contains("t恤") || productNameLower.contains("体恤");
        }
        if ("裤子".equals(type)) {
            return productNameLower.contains("裤子") || productNameLower.contains("牛仔裤") 
                    || productNameLower.contains("休闲裤");
        }
        if ("衬衫".equals(type)) {
            return productNameLower.contains("衬衫") || productNameLower.contains("衬衣");
        }
        if ("毛衣".equals(type)) {
            return productNameLower.contains("毛衣") || productNameLower.contains("针织衫") 
                    || productNameLower.contains("线衣");
        }
        if ("新款".equals(type)) {
            return productNameLower.contains("新款") || productNameLower.contains("新品");
        }
        if ("优惠".equals(type)) {
            return true;
        }
        return productNameLower.contains(type);
    }
    
    private String getSimpleTypeName(String type) {
        if ("连衣裙".equals(type)) return "漂亮的连衣裙";
        if ("外套".equals(type)) return "时尚上衣/外套";
        if ("T恤".equals(type)) return "休闲T恤";
        if ("裤子".equals(type)) return "舒适裤子";
        if ("衬衫".equals(type)) return "简约衬衫";
        if ("毛衣".equals(type)) return "温暖毛衣";
        if ("新款".equals(type)) return "新款商品";
        if ("优惠".equals(type)) return "优惠商品";
        return "精选商品";
    }

    private boolean containsOrderKeywords(String message) {
        String[] keywords = {"订单", "发货", "收货", "支付", "付款", "物流", "快递", "订单号", "待付款", "待发货", "待收货"};
        for (String kw : keywords) {
            if (message.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private String processOrderQuery(String userMessage, String userUnumber) {
        String lowerMessage = userMessage.toLowerCase();
        
        if (lowerMessage.contains("未支付") || lowerMessage.contains("待付款")) {
            return getOrdersByStatus(userUnumber, "未支付");
        } else if (lowerMessage.contains("已支付") || lowerMessage.contains("待发货")) {
            return getOrdersByStatus(userUnumber, "已支付");
        } else if (lowerMessage.contains("已发货") || lowerMessage.contains("待收货")) {
            return getOrdersByStatus(userUnumber, "已发货");
        } else if (lowerMessage.contains("已收货") || lowerMessage.contains("待评价")) {
            return getOrdersByStatus(userUnumber, "已收货");
        } else if (lowerMessage.contains("所有") || lowerMessage.contains("全部")) {
            return getAllUserOrders(userUnumber);
        }
        
        for (KnowledgeBase kb : cachedKnowledge) {
            if ("订单查询".equals(kb.getCategory())) {
                return kb.getAnswer();
            }
        }
        
        return "好的，让我来帮您处理订单相关问题~";
    }

    private String getOrdersByStatus(String userUnumber, String status) {
        try {
            List<Orders> orders = ordersRepository.findByuserunumber(userUnumber);
            
            if (orders.isEmpty()) {
                return "您还没有任何订单哦~ 快去逛逛吧！🛍️";
            }
            
            List<Order_Detail> filteredDetails = new ArrayList<>();
            
            for (Orders order : orders) {
                List<Order_Detail> details = order_detailRepository.findByorderonumber(order.getOnumber());
                for (Order_Detail detail : details) {
                    if (status.equals(detail.getCommoditystatus())) {
                        filteredDetails.add(detail);
                    }
                }
            }
            
            if (filteredDetails.isEmpty()) {
                return "您暂时没有" + status + "的订单~";
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("📋 您的").append(status).append("订单：\n\n");
            
            int index = 1;
            for (Order_Detail detail : filteredDetails) {
                sb.append(index).append("️⃣ ").append(detail.getCommodityname()).append("\n");
                sb.append("   🔢 订单号：").append(detail.getOrderonumber()).append("\n");
                sb.append("   💰 金额：¥").append(detail.getOrdercommoditycount()).append("\n");
                sb.append("   📦 颜色：").append(detail.getCommoditycolor());
                sb.append(" | 尺码：").append(detail.getCommoditysize());
                sb.append(" | 数量：").append(detail.getCommoditycount()).append("\n\n");
                index++;
            }
            
            sb.append("💡 您可以：\n");
            if ("未支付".equals(status)) {
                sb.append("• 继续支付\n");
                sb.append("• 取消订单\n");
            } else if ("已支付".equals(status)) {
                sb.append("• 提醒商家发货\n");
                sb.append("• 申请退款\n");
            } else if ("已发货".equals(status)) {
                sb.append("• 查看物流\n");
                sb.append("• 确认收货\n");
            } else if ("已收货".equals(status)) {
                sb.append("• 申请售后\n");
                sb.append("• 评价商品\n");
            }
            
            sb.append("\n需要我帮您做什么呢？");
            
            return sb.toString();
            
        } catch (Exception e) {
            return "查询订单时出现错误，请稍后重试~";
        }
    }

    private String getAllUserOrders(String userUnumber) {
        try {
            List<Orders> orders = ordersRepository.findByuserunumber(userUnumber);
            
            if (orders.isEmpty()) {
                return "您还没有任何订单哦~ 快去逛逛吧！🛍️";
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("📋 您的所有订单（共").append(orders.size()).append("个）：\n\n");
            
            int index = 1;
            for (Orders order : orders) {
                List<Order_Detail> details = order_detailRepository.findByorderonumber(order.getOnumber());
                
                sb.append(index).append("️⃣ 订单号：").append(order.getOnumber()).append("\n");
                sb.append("   📅 下单时间：").append(order.getCreatedtime()).append("\n");
                sb.append("   💰 订单金额：¥").append(order.getOcost()).append("\n");
                sb.append("   📦 商品：\n");
                
                for (Order_Detail detail : details) {
                    sb.append("      • ").append(detail.getCommodityname()).append("\n");
                    sb.append("        状态：").append(getStatusEmoji(detail.getCommoditystatus()));
                    sb.append(" ").append(detail.getCommoditystatus()).append("\n");
                }
                sb.append("\n");
                index++;
            }
            
            sb.append("💡 您可以告诉我订单号，我来帮您查看详情~");
            
            return sb.toString();
            
        } catch (Exception e) {
            return "查询订单时出现错误，请稍后重试~";
        }
    }

    public List<ChatMessage> getSessionMessages(Integer sessionId) {
        return chatMessageRepository.findBysessionIdOrderByCreateTimeAsc(sessionId);
    }

    public void endSession(Integer sessionId) {
        Optional<ChatSession> sessionOpt = chatSessionRepository.findById(sessionId);
        if (sessionOpt.isPresent()) {
            ChatSession session = sessionOpt.get();
            session.setStatus("已结束");
            chatSessionRepository.save(session);
        }
    }
}
