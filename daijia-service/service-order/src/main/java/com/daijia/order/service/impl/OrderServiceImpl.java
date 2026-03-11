package com.daijia.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daijia.common.enums.OrderStatus;
import com.daijia.common.exception.BusinessException;
import com.daijia.common.result.ResultCode;
import com.daijia.common.utils.OrderNoUtil;
import com.daijia.order.dto.*;
import com.daijia.order.entity.OrderInfo;
import com.daijia.order.mapper.OrderInfoMapper;
import com.daijia.order.mq.OrderMessageProducer;
import com.daijia.order.service.OrderBillService;
import com.daijia.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 订单服务实现 - 核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate           stringRedisTemplate;
    private final RedissonClient                redissonClient;
    private final OrderMessageProducer          messageProducer;
    private final OrderBillService              orderBillService;

    private static final String ORDER_LOCK_PREFIX       = "daijia:order:lock:";
    private static final String PASSENGER_CURRENT_ORDER = "daijia:order:passenger:current:";
    private static final String DRIVER_CURRENT_ORDER    = "daijia:order:driver:current:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrder(CreateOrderDTO dto) {
        Long passengerId = dto.getPassengerId();
        String currentOrderKey = PASSENGER_CURRENT_ORDER + passengerId;
        Object existOrder = redisTemplate.opsForValue().get(currentOrderKey);
        if (existOrder != null) throw new BusinessException(ResultCode.REPEAT_ORDER);

        OrderInfo order = new OrderInfo();
        order.setOrderNo(OrderNoUtil.generate());
        order.setPassengerId(passengerId);
        order.setStartLocation(dto.getStartLocation());
        order.setEndLocation(dto.getEndLocation());
        order.setEstimateDistance(dto.getEstimateDistance());
        order.setEstimateMinute(dto.getEstimateMinute());
        order.setEstimateAmount(dto.getEstimateAmount());
        order.setOrderStatus(OrderStatus.WAITING_ACCEPT.getCode());
        order.setPayStatus(0);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        this.save(order);

        // 存储坐标到 Redis，供调度服务查询（30分钟有效期，用StringRedisTemplate避免JSON序列化问题）
        String coordsKey = "daijia:order:coords:" + order.getId();
        stringRedisTemplate.opsForValue().set(coordsKey, dto.getStartLng() + "," + dto.getStartLat(), 30, TimeUnit.MINUTES);

        redisTemplate.opsForValue().set(currentOrderKey, order.getId(), 30, TimeUnit.MINUTES);
        messageProducer.sendOrderDispatch(order.getId(), order.getOrderNo(),
                dto.getStartLng(), dto.getStartLat());
        log.info("订单创建成功: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean grabOrder(Long orderId, Long driverId) {
        String lockKey = ORDER_LOCK_PREFIX + orderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean locked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!locked) throw new BusinessException(ResultCode.ORDER_GRAB_FAIL);

            OrderInfo order = this.getById(orderId);
            if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
            if (!OrderStatus.WAITING_ACCEPT.getCode().equals(order.getOrderStatus()))
                throw new BusinessException(ResultCode.ORDER_GRAB_FAIL);

            order.setDriverId(driverId);
            order.setOrderStatus(OrderStatus.ACCEPTED.getCode());
            order.setUpdateTime(LocalDateTime.now());
            this.updateById(order);

            redisTemplate.opsForValue().set(DRIVER_CURRENT_ORDER + driverId, orderId, 8, TimeUnit.HOURS);
            messageProducer.sendOrderAccepted(orderId, driverId, order.getPassengerId());
            log.info("司机[{}]抢单成功: orderId={}", driverId, orderId);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("抢单超时，请重试");
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void driverArrived(Long orderId, Long driverId) {
        OrderInfo order = getOrderAndValidate(orderId, driverId, OrderStatus.ACCEPTED);
        order.setOrderStatus(OrderStatus.DRIVER_ARRIVED.getCode());
        order.setDriverArriveTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);
        messageProducer.sendDriverArrived(orderId, order.getPassengerId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startDriving(Long orderId, Long driverId, StartDrivingDTO dto) {
        OrderInfo order = getOrderAndValidate(orderId, driverId, OrderStatus.DRIVER_ARRIVED);
        order.setOrderStatus(OrderStatus.DRIVING.getCode());
        order.setCarPlate(dto.getCarPlate());
        order.setCarBrand(dto.getCarBrand());
        order.setServiceStartTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);
        messageProducer.sendDrivingStarted(orderId, order.getPassengerId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderBillDTO endDriving(Long orderId, Long driverId, EndDrivingDTO dto) {
        OrderInfo order = getOrderAndValidate(orderId, driverId, OrderStatus.DRIVING);
        order.setOrderStatus(OrderStatus.FINISHED.getCode());
        order.setServiceEndTime(LocalDateTime.now());
        order.setActualDistance(dto.getActualDistance());
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);

        redisTemplate.delete(DRIVER_CURRENT_ORDER + driverId);
        OrderBillDTO bill = orderBillService.calculateAndSaveBill(order, dto);
        messageProducer.sendOrderFinished(orderId, order.getPassengerId(), bill.getPayAmount());
        log.info("代驾结束: orderId={}, payAmount={}元", orderId, bill.getPayAmount());
        return bill;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long passengerId, String cancelReason) {
        OrderInfo order = this.getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        // passengerId 为 null 时为系统/管理员调用，跳过乘客归属校验
        if (passengerId != null && !order.getPassengerId().equals(passengerId))
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (order.getOrderStatus() >= OrderStatus.DRIVING.getCode())
            throw new BusinessException("代驾中不可取消");

        order.setOrderStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelReason(cancelReason);
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);

        redisTemplate.delete(PASSENGER_CURRENT_ORDER + passengerId);
        if (order.getDriverId() != null) {
            redisTemplate.delete(DRIVER_CURRENT_ORDER + order.getDriverId());
            messageProducer.sendOrderCancelled(orderId, order.getDriverId());
        }
    }

    @Override
    public List<OrderDispatchQueryDTO> getWaitingOrders() {
        List<OrderInfo> orders = this.list(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderStatus, OrderStatus.WAITING_ACCEPT.getCode()));
        return orders.stream().map(o -> {
            OrderDispatchQueryDTO dto = new OrderDispatchQueryDTO();
            dto.setId(o.getId());
            dto.setOrderNo(o.getOrderNo());
            dto.setPassengerId(o.getPassengerId());
            dto.setStartLocation(o.getStartLocation());
            dto.setEndLocation(o.getEndLocation());
            dto.setEstimateDistance(o.getEstimateDistance());
            dto.setEstimateAmount(o.getEstimateAmount());
            dto.setOrderStatus(o.getOrderStatus());
            dto.setCreateTime(o.getCreateTime());
            // 从 Redis 读取坐标（用StringRedisTemplate，避免JSON序列化问题）
            String coordsStr = stringRedisTemplate.opsForValue().get("daijia:order:coords:" + o.getId());
            if (coordsStr != null) {
                String[] parts = coordsStr.split(",");
                if (parts.length == 2) {
                    try {
                        dto.setStartLng(Double.parseDouble(parts[0]));
                        dto.setStartLat(Double.parseDouble(parts[1]));
                    } catch (NumberFormatException e) {
                        log.warn("坐标解析失败 orderId={}, coords={}", o.getId(), coordsStr);
                    }
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Long> getTimeoutOrderIds(int seconds) {
        return this.baseMapper.selectTimeoutOrderIds(seconds);
    }

    @Override
    public List<Long> getPendingSharingOrderIds() {
        return this.baseMapper.selectPendingSharingOrderIds();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayStatus(Long orderId, Integer payStatus, String wxTransactionId) {
        OrderInfo order = this.getById(orderId);
        if (order == null) return;
        order.setPayStatus(payStatus);
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);
        // 清除乘客当前订单缓存
        redisTemplate.delete(PASSENGER_CURRENT_ORDER + order.getPassengerId());
    }

    @Override
    public Long getDriverIdByOrderId(Long orderId) {
        OrderInfo order = this.getById(orderId);
        return order != null ? order.getDriverId() : null;
    }

    @Override
    public IPage<OrderInfo> passengerOrderList(Long passengerId, Integer page, Integer size) {
        return this.page(new Page<>(page, size), new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getPassengerId, passengerId)
                .orderByDesc(OrderInfo::getCreateTime));
    }

    @Override
    public IPage<OrderInfo> driverOrderList(Long driverId, Integer page, Integer size) {
        return this.page(new Page<>(page, size), new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getDriverId, driverId)
                .orderByDesc(OrderInfo::getCreateTime));
    }

    private OrderInfo getOrderAndValidate(Long orderId, Long driverId, OrderStatus expectedStatus) {
        OrderInfo order = this.getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!driverId.equals(order.getDriverId())) throw new BusinessException(ResultCode.FORBIDDEN);
        if (!expectedStatus.getCode().equals(order.getOrderStatus()))
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        return order;
    }
}
