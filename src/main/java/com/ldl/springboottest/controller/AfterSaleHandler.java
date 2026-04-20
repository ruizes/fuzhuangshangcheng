package com.ldl.springboottest.controller;

import com.ldl.springboottest.entity.AfterSale;
import com.ldl.springboottest.entity.Commodity;
import com.ldl.springboottest.entity.Order_Detail;
import com.ldl.springboottest.entity.Orders;
import com.ldl.springboottest.repository.AfterSaleRepository;
import com.ldl.springboottest.repository.CommodityRepository;
import com.ldl.springboottest.repository.Order_DetailRepository;
import com.ldl.springboottest.repository.OrdersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/aftersale")
public class AfterSaleHandler {

    @Autowired
    private AfterSaleRepository afterSaleRepository;
    @Autowired
    private Order_DetailRepository order_detailRepository;
    @Autowired
    private OrdersRepository ordersRepository;
    @Autowired
    private CommodityRepository commodityRepository;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @PostMapping("/apply")
    public String applyAfterSale(@RequestBody Map<String, String> map) {
        String orderDetailIdStr = map.get("orderDetailId");
        String afterSaleType = map.get("afterSaleType");
        String applyReason = map.get("applyReason");
        String applyAmount = map.get("applyAmount");

        if (orderDetailIdStr == null || orderDetailIdStr.isEmpty()) {
            return "error: orderDetailId is required";
        }

        Integer orderDetailId = Integer.parseInt(orderDetailIdStr);

        List<AfterSale> existingAfterSales = afterSaleRepository.findByorderDetailId(orderDetailId);
        for (AfterSale as : existingAfterSales) {
            if (!as.getAfterSaleStatus().equals("已完成") && !as.getAfterSaleStatus().equals("已关闭")) {
                return "error: 该订单已有进行中的售后申请";
            }
        }

        Order_Detail order_detail = order_detailRepository.findById(orderDetailId).orElse(null);
        if (order_detail == null) {
            return "error: orderDetail not found";
        }

        String orderStatus = order_detail.getCommoditystatus();
        if (!orderStatus.equals("已支付") && !orderStatus.equals("已发货") && !orderStatus.equals("已收货")) {
            return "error: 该订单状态不支持申请售后";
        }

        Orders order = ordersRepository.findByonumber(order_detail.getOrderonumber()).get(0);
        
        Commodity commodity = commodityRepository.findById(order_detail.getCommoditycnumber()).orElse(null);
        String storeName = (commodity != null) ? commodity.getStorename() : "";

        AfterSale afterSale = new AfterSale();
        afterSale.setOrderDetailId(orderDetailId);
        afterSale.setOrderOnumber(order_detail.getOrderonumber());
        afterSale.setUserUnumber(order.getUserunumber());
        afterSale.setStoreName(storeName);
        
        afterSale.setAfterSaleType(afterSaleType);
        afterSale.setAfterSaleStatus("待商家审核");
        afterSale.setApplyReason(applyReason);
        afterSale.setApplyAmount(applyAmount != null ? applyAmount : order_detail.getOrdercommoditycount());
        afterSale.setApplyTime(sdf.format(new Date()));

        afterSale.setCommodityName(order_detail.getCommodityname());
        afterSale.setCommodityPrice(order_detail.getCommoditypriceforone());
        afterSale.setCommodityCount(order_detail.getCommoditycount());
        afterSale.setCommodityColor(order_detail.getCommoditycolor());
        afterSale.setCommoditySize(order_detail.getCommoditysize());

        AfterSale saved = afterSaleRepository.save(afterSale);
        if (saved != null) {
            return "success:" + saved.getAfterSaleId();
        } else {
            return "error";
        }
    }

    @PostMapping("/audit/{afterSaleId}")
    public String auditAfterSale(@PathVariable("afterSaleId") Integer afterSaleId, @RequestBody Map<String, String> map) {
        String auditResult = map.get("auditResult");
        String rejectReason = map.get("rejectReason");

        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        if (!afterSale.getAfterSaleStatus().equals("待商家审核")) {
            return "error: 该售后申请状态不允许审核";
        }

        afterSale.setAuditTime(sdf.format(new Date()));

        if ("同意".equals(auditResult)) {
            String afterSaleType = afterSale.getAfterSaleType();
            if ("仅退款".equals(afterSaleType)) {
                afterSale.setAfterSaleStatus("待商家打款");
            } else if ("退货退款".equals(afterSaleType)) {
                afterSale.setAfterSaleStatus("待用户退货");
            } else if ("换货".equals(afterSaleType)) {
                afterSale.setAfterSaleStatus("待用户退货");
            }
        } else if ("拒绝".equals(auditResult)) {
            afterSale.setAfterSaleStatus("商家已拒绝");
            afterSale.setRejectReason(rejectReason);
        } else {
            return "error: invalid auditResult";
        }

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @PostMapping("/submitLogistics/{afterSaleId}")
    public String submitLogistics(@PathVariable("afterSaleId") Integer afterSaleId, @RequestBody Map<String, String> map) {
        String logisticsNo = map.get("logisticsNo");

        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        if (!afterSale.getAfterSaleStatus().equals("待用户退货")) {
            return "error: 该售后申请状态不允许提交物流";
        }

        afterSale.setReturnLogisticsNo(logisticsNo);
        afterSale.setReturnTime(sdf.format(new Date()));
        afterSale.setAfterSaleStatus("待商家收货");

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @PostMapping("/confirmReceive/{afterSaleId}")
    public String confirmReceive(@PathVariable("afterSaleId") Integer afterSaleId) {
        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        if (!afterSale.getAfterSaleStatus().equals("待商家收货")) {
            return "error: 该售后申请状态不允许确认收货";
        }

        afterSale.setReceiveTime(sdf.format(new Date()));
        
        String afterSaleType = afterSale.getAfterSaleType();
        if ("退货退款".equals(afterSaleType)) {
            afterSale.setAfterSaleStatus("待商家打款");
        } else if ("换货".equals(afterSaleType)) {
            afterSale.setAfterSaleStatus("已完成");
        }

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @PostMapping("/confirmRefund/{afterSaleId}")
    public String confirmRefund(@PathVariable("afterSaleId") Integer afterSaleId) {
        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        if (!afterSale.getAfterSaleStatus().equals("待商家打款")) {
            return "error: 该售后申请状态不允许打款";
        }

        afterSale.setRefundTime(sdf.format(new Date()));
        afterSale.setAfterSaleStatus("已完成");

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @PostMapping("/appeal/{afterSaleId}")
    public String submitAppeal(@PathVariable("afterSaleId") Integer afterSaleId, @RequestBody Map<String, String> map) {
        String appealReason = map.get("appealReason");

        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        if (!afterSale.getAfterSaleStatus().equals("商家已拒绝")) {
            return "error: 仅商家拒绝的售后申请可申诉";
        }

        afterSale.setAppealReason(appealReason);
        afterSale.setAppealStatus("申诉中");
        afterSale.setAfterSaleStatus("申诉中");

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @PostMapping("/handleAppeal/{afterSaleId}")
    public String handleAppeal(@PathVariable("afterSaleId") Integer afterSaleId, @RequestBody Map<String, String> map) {
        String appealResult = map.get("appealResult");
        String appealHandler = map.get("appealHandler");

        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        if (!"申诉中".equals(afterSale.getAppealStatus())) {
            return "error: 该售后申请状态不允许处理申诉";
        }

        afterSale.setAppealResult(appealResult);
        afterSale.setAppealHandleTime(sdf.format(new Date()));
        afterSale.setAppealHandler(appealHandler);
        afterSale.setAppealStatus("已处理");

        if ("支持用户".equals(appealResult)) {
            String afterSaleType = afterSale.getAfterSaleType();
            if ("仅退款".equals(afterSaleType)) {
                afterSale.setAfterSaleStatus("待商家打款");
            } else if ("退货退款".equals(afterSaleType)) {
                afterSale.setAfterSaleStatus("待用户退货");
            } else if ("换货".equals(afterSaleType)) {
                afterSale.setAfterSaleStatus("待用户退货");
            }
        } else if ("支持商家".equals(appealResult)) {
            afterSale.setAfterSaleStatus("已关闭");
        }

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @PostMapping("/cancel/{afterSaleId}")
    public String cancelAfterSale(@PathVariable("afterSaleId") Integer afterSaleId) {
        AfterSale afterSale = afterSaleRepository.findById(afterSaleId).orElse(null);
        if (afterSale == null) {
            return "error: afterSale not found";
        }

        String status = afterSale.getAfterSaleStatus();
        if (!status.equals("待商家审核") && !status.equals("待用户退货")) {
            return "error: 该售后申请状态不允许取消";
        }

        afterSale.setAfterSaleStatus("已关闭");

        AfterSale saved = afterSaleRepository.save(afterSale);
        return saved != null ? "success" : "error";
    }

    @GetMapping("/findById/{afterSaleId}")
    public AfterSale findById(@PathVariable("afterSaleId") Integer afterSaleId) {
        return afterSaleRepository.findById(afterSaleId).orElse(null);
    }

    @GetMapping("/findByUser/{userUnumber}")
    public List<AfterSale> findByUser(@PathVariable("userUnumber") String userUnumber) {
        return afterSaleRepository.findByuserUnumber(userUnumber);
    }

    @GetMapping("/findByUserAndStatus/{userUnumber}/{status}")
    public List<AfterSale> findByUserAndStatus(@PathVariable("userUnumber") String userUnumber, @PathVariable("status") String status) {
        return afterSaleRepository.findByuserUnumberAndAfterSaleStatus(userUnumber, status);
    }

    @GetMapping("/findByStore/{storeName}")
    public List<AfterSale> findByStore(@PathVariable("storeName") String storeName) {
        return afterSaleRepository.findBystoreName(storeName);
    }

    @GetMapping("/findByStoreAndStatus/{storeName}/{status}")
    public List<AfterSale> findByStoreAndStatus(@PathVariable("storeName") String storeName, @PathVariable("status") String status) {
        return afterSaleRepository.findBystoreNameAndAfterSaleStatus(storeName, status);
    }

    @GetMapping("/findByOrderDetail/{orderDetailId}")
    public List<AfterSale> findByOrderDetail(@PathVariable("orderDetailId") Integer orderDetailId) {
        return afterSaleRepository.findByorderDetailId(orderDetailId);
    }

    @GetMapping("/findByOrder/{orderOnumber}")
    public List<AfterSale> findByOrder(@PathVariable("orderOnumber") String orderOnumber) {
        return afterSaleRepository.findByorderOnumber(orderOnumber);
    }
}
