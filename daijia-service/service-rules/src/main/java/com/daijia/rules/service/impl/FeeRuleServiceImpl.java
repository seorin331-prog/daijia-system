package com.daijia.rules.service.impl;

import com.daijia.rules.dto.FeeRuleRequestDTO;
import com.daijia.rules.dto.FeeRuleResponseDTO;
import com.daijia.rules.service.FeeRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 纯Java计费规则实现（与Drools规则逻辑一致）
 */
@Slf4j
@Service
public class FeeRuleServiceImpl implements FeeRuleService {

    private static final BigDecimal BASE_FEE        = new BigDecimal("30.00");
    private static final BigDecimal BASE_DISTANCE   = new BigDecimal("3.00");
    private static final BigDecimal PRICE_PER_KM    = new BigDecimal("3.00");
    private static final BigDecimal WAITING_FREE_MIN = new BigDecimal("5");
    private static final BigDecimal PRICE_WAIT_MIN  = new BigDecimal("1.00");
    private static final BigDecimal LONG_THRESHOLD  = new BigDecimal("50.00");
    private static final BigDecimal PRICE_LONG_KM   = new BigDecimal("0.50");
    private static final BigDecimal NIGHT_FEE       = new BigDecimal("5.00");

    @Override
    public FeeRuleResponseDTO calculateFee(FeeRuleRequestDTO request) {
        BigDecimal distance = request.getActualDistance() != null
                ? request.getActualDistance() : BigDecimal.ZERO;
        int waitMin = request.getWaitingMinute() != null ? request.getWaitingMinute() : 0;
        int hour = request.getStartHour() != null ? request.getStartHour() : LocalDateTime.now().getHour();

        FeeRuleResponseDTO resp = new FeeRuleResponseDTO();

        // 规则1: 基础起步费（包含3km内）
        resp.setBaseFee(BASE_FEE);

        // 规则2: 超出3km里程费（每公里3元）
        if (distance.compareTo(BASE_DISTANCE) > 0) {
            BigDecimal distFee = distance.subtract(BASE_DISTANCE)
                    .multiply(PRICE_PER_KM)
                    .setScale(2, RoundingMode.HALF_UP);
            resp.setDistanceFee(distFee);
        }

        // 规则3: 等候费（超过5分钟，1元/分钟）
        if (waitMin > 5) {
            BigDecimal waitFee = new BigDecimal(waitMin - 5)
                    .setScale(2, RoundingMode.HALF_UP);
            resp.setWaitingFee(waitFee);
        }

        // 规则4: 远途附加费（超过50km，每公里加0.5元）
        if (distance.compareTo(LONG_THRESHOLD) > 0) {
            BigDecimal longFee = distance.subtract(LONG_THRESHOLD)
                    .multiply(PRICE_LONG_KM)
                    .setScale(2, RoundingMode.HALF_UP);
            resp.setLongDistanceFee(longFee);
        }

        // 规则5: 夜间附加费（23:00-06:00，固定加价5元）
        if (hour >= 23 || hour < 6) {
            resp.setNightFee(NIGHT_FEE);
        }

        // 规则6: 汇总总金额
        BigDecimal total = resp.getBaseFee()
                .add(resp.getDistanceFee())
                .add(resp.getWaitingFee())
                .add(resp.getLongDistanceFee())
                .add(resp.getNightFee())
                .setScale(2, RoundingMode.HALF_UP);
        resp.setTotalAmount(total);
        resp.setPayAmount(total);

        log.info("计费结算: distance={}km, wait={}min, total={}元", distance, waitMin, total);
        return resp;
    }

    @Override
    public FeeRuleResponseDTO estimateFee(BigDecimal estimateDistance, Integer estimateMinute) {
        FeeRuleRequestDTO request = FeeRuleRequestDTO.builder()
                .actualDistance(estimateDistance)
                .waitingMinute(0)
                .startHour(LocalDateTime.now().getHour())
                .build();
        return calculateFee(request);
    }
}
