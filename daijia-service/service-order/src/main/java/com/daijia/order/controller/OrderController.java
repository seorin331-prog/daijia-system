package com.daijia.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daijia.common.result.Result;
import com.daijia.common.utils.UserContext;
import com.daijia.order.dto.*;
import com.daijia.order.entity.OrderInfo;
import com.daijia.order.service.OrderBillService;
import com.daijia.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 订单管理接口
 */
@Tag(name = "订单管理", description = "订单创建/查询/操作")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderBillService orderBillService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Operation(summary = "乘客下单")
    @PostMapping("/create")
    public Result<OrderInfo> createOrder(@Valid @RequestBody CreateOrderDTO dto) {
        dto.setPassengerId(UserContext.getUserId());
        return Result.ok(orderService.createOrder(dto));
    }

    @Operation(summary = "司机抢单")
    @PostMapping("/{orderId}/grab")
    public Result<Boolean> grabOrder(@PathVariable Long orderId) {
        return Result.ok(orderService.grabOrder(orderId, UserContext.getUserId()));
    }

    @Operation(summary = "司机到达起点确认")
    @PostMapping("/{orderId}/arrived")
    public Result<Void> driverArrived(@PathVariable Long orderId) {
        orderService.driverArrived(orderId, UserContext.getUserId());
        return Result.ok();
    }

    @Operation(summary = "开始代驾（录入车辆信息）")
    @PostMapping("/{orderId}/start-driving")
    public Result<Void> startDriving(@PathVariable Long orderId,
                                      @Valid @RequestBody StartDrivingDTO dto) {
        orderService.startDriving(orderId, UserContext.getUserId(), dto);
        return Result.ok();
    }

    @Operation(summary = "结束代驾")
    @PostMapping("/{orderId}/end-driving")
    public Result<OrderBillDTO> endDriving(@PathVariable Long orderId,
                                            @Valid @RequestBody EndDrivingDTO dto) {
        return Result.ok(orderService.endDriving(orderId, UserContext.getUserId(), dto));
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId,
                                    @RequestParam(defaultValue = "乘客主动取消") String cancelReason) {
        orderService.cancelOrder(orderId, UserContext.getUserId(), cancelReason);
        return Result.ok();
    }

    @Operation(summary = "查询订单详情（基础）")
    @GetMapping("/{orderId}")
    public Result<OrderInfo> getOrderDetail(@PathVariable Long orderId) {
        return Result.ok(orderService.getById(orderId));
    }

    @Operation(summary = "查询订单详情（富结构，含账单+司机位置）")
    @GetMapping("/{orderId}/detail")
    public Result<OrderDetailVO> getOrderDetailRich(@PathVariable Long orderId) {
        OrderInfo order = orderService.getById(orderId);
        if (order == null) return Result.fail("订单不存在");

        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setPayStatus(order.getPayStatus());
        vo.setStartLocation(order.getStartLocation());
        vo.setEndLocation(order.getEndLocation());
        vo.setEstimateDistance(order.getEstimateDistance());
        vo.setEstimateMinute(order.getEstimateMinute());
        vo.setEstimateAmount(order.getEstimateAmount());
        vo.setActualDistance(order.getActualDistance());
        vo.setActualAmount(order.getActualAmount());
        vo.setCarPlate(order.getCarPlate());
        vo.setCarBrand(order.getCarBrand());
        vo.setDriverId(order.getDriverId());
        vo.setCreateTime(order.getCreateTime());

        // 司机信息（接单后填充）
        if (order.getDriverId() != null) {
            OrderDetailVO.DriverInfo driverInfo = new OrderDetailVO.DriverInfo();
            driverInfo.setNickname("司机");
            driverInfo.setScore(5.0);
            driverInfo.setTotalOrder(0);
            driverInfo.setCarPlate(order.getCarPlate());
            driverInfo.setCarBrand(order.getCarBrand());
            vo.setDriverInfo(driverInfo);

            // 司机实时位置（从Redis读取）
            try {
                String locKey = "daijia:driver:location:" + order.getDriverId();
                Map<Object, Object> locMap = redisTemplate.opsForHash().entries(locKey);
                if (!locMap.isEmpty() && locMap.get("lng") != null && locMap.get("lat") != null) {
                    vo.setDriverLng(Double.parseDouble(String.valueOf(locMap.get("lng"))));
                    vo.setDriverLat(Double.parseDouble(String.valueOf(locMap.get("lat"))));
                }
            } catch (Exception ignored) {}
        }

        // 账单明细（完成后填充）
        if (order.getOrderStatus() != null && order.getOrderStatus() >= 5) {
            OrderBillDTO bill = orderBillService.getBillByOrderId(orderId);
            if (bill != null) {
                OrderDetailVO.BillInfo billInfo = new OrderDetailVO.BillInfo();
                billInfo.setBaseFee(bill.getBaseFee());
                billInfo.setDistanceFee(bill.getDistanceFee());
                billInfo.setWaitingFee(bill.getWaitingFee());
                billInfo.setLongDistanceFee(bill.getLongDistanceFee());
                billInfo.setNightFee(bill.getNightFee());
                billInfo.setPayAmount(bill.getPayAmount() != null ? bill.getPayAmount() : order.getActualAmount());
                billInfo.setActualDistance(bill.getActualDistance());
                vo.setBill(billInfo);
            }
        }

        return Result.ok(vo);
    }

    @Operation(summary = "发起支付（演示模式，无需真实微信商户）")
    @PostMapping("/{orderId}/pay")
    public Result<java.util.HashMap<String, Object>> initiatePayment(@PathVariable Long orderId) {
        OrderInfo order = orderService.getById(orderId);
        if (order == null) return Result.fail("订单不存在");
        String outTradeNo = "DJ" + System.currentTimeMillis()
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        java.util.HashMap<String, Object> params = new java.util.HashMap<>();
        params.put("appId", "wx27d9f5ca6f069588");
        params.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("nonceStr", UUID.randomUUID().toString().replace("-", ""));
        params.put("packageStr", "prepay_id=wx_demo_" + System.currentTimeMillis());
        params.put("signType", "RSA");
        params.put("paySign", "DEMO_SIGN_" + outTradeNo);
        return Result.ok(params);
    }

    @Operation(summary = "演示支付确认（直接标记已支付）")
    @PostMapping("/{orderId}/demo-pay")
    public Result<Void> demoPay(@PathVariable Long orderId) {
        OrderInfo order = orderService.getById(orderId);
        if (order == null) return Result.fail("订单不存在");
        if (order.getPayStatus() != null && order.getPayStatus() == 1) return Result.ok();
        order.setPayStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setPayType(1);
        orderService.updateById(order);
        return Result.ok();
    }

    @Operation(summary = "乘客订单列表")
    @GetMapping("/passenger/list")
    public Result<IPage<OrderInfo>> passengerOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(orderService.passengerOrderList(UserContext.getUserId(), page, size));
    }

    @Operation(summary = "司机订单列表")
    @GetMapping("/driver/list")
    public Result<IPage<OrderInfo>> driverOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(orderService.driverOrderList(UserContext.getUserId(), page, size));
    }

    @Operation(summary = "管理员订单列表（所有订单）")
    @GetMapping("/list")
    public Result<IPage<OrderInfo>> adminOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getIsDeleted, 0)
                .like(orderNo != null && !orderNo.isEmpty(), OrderInfo::getOrderNo, orderNo)
                .eq(orderStatus != null, OrderInfo::getOrderStatus, orderStatus)
                .orderByDesc(OrderInfo::getCreateTime);

        return Result.ok(orderService.page(new Page<>(page, size), wrapper));
    }

    @Operation(summary = "管理员取消订单")
    @PutMapping("/{orderId}/cancel")
    public Result<Void> adminCancelOrder(@PathVariable Long orderId,
                                          @RequestParam(defaultValue = "管理员取消") String reason) {
        OrderInfo order = orderService.getById(orderId);
        if (order != null) {
            orderService.cancelOrder(orderId, order.getPassengerId(), reason);
        }
        return Result.ok();
    }

    @Operation(summary = "导出订单Excel")
    @GetMapping("/export")
    public void exportOrders(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer orderStatus,
            HttpServletResponse response) throws Exception {

        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getIsDeleted, 0)
                .like(orderNo != null && !orderNo.isEmpty(), OrderInfo::getOrderNo, orderNo)
                .eq(orderStatus != null, OrderInfo::getOrderStatus, orderStatus)
                .orderByDesc(OrderInfo::getCreateTime)
                .last("LIMIT 10000");

        java.util.List<OrderInfo> orders = orderService.list(wrapper);

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook =
                     new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("订单列表");
            org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
            String[] headers = {"订单编号", "乘客ID", "司机ID", "起点", "终点",
                    "实际里程(km)", "实付金额(元)", "订单状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);

            for (int i = 0; i < orders.size(); i++) {
                OrderInfo o = orders.get(i);
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(o.getOrderNo() != null ? o.getOrderNo() : "");
                row.createCell(1).setCellValue(o.getPassengerId() != null ? o.getPassengerId() : 0L);
                row.createCell(2).setCellValue(o.getDriverId() != null ? o.getDriverId() : 0L);
                row.createCell(3).setCellValue(o.getStartLocation() != null ? o.getStartLocation() : "");
                row.createCell(4).setCellValue(o.getEndLocation() != null ? o.getEndLocation() : "");
                row.createCell(5).setCellValue(o.getActualDistance() != null ? o.getActualDistance().doubleValue() : 0);
                row.createCell(6).setCellValue(o.getActualAmount() != null ? o.getActualAmount().doubleValue() : 0);
                row.createCell(7).setCellValue(o.getOrderStatus() != null ? o.getOrderStatus() : 0);
                row.createCell(8).setCellValue(o.getCreateTime() != null ? o.getCreateTime().toString() : "");
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=orders.xlsx");
            workbook.write(response.getOutputStream());
        }
    }
}
