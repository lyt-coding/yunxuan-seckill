package com.ruoyi.system.mapper;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SeckillOrder;

public interface SeckillOrderMapper {
    int insertOrder(SeckillOrder order);

    SeckillOrder selectOrderByNo(String orderNo);

    SeckillOrder selectBySeckillAndUser(@Param("seckillId") Long seckillId, @Param("userId") Long userId);

    List<SeckillOrder> selectOrderList(SeckillOrder query);

    List<SeckillOrder> selectOrdersByUser(@Param("userId") Long userId);

    List<SeckillOrder> selectExpiredOrders(@Param("now") Date now);

    int payOrder(@Param("orderNo") String orderNo, @Param("payTime") Date payTime);

    int cancelOrder(@Param("orderNo") String orderNo);

    int countBySeckillAndStatuses(@Param("seckillId") Long seckillId, @Param("statuses") List<String> statuses);

    List<Long> selectUserIdsBySeckillAndStatuses(@Param("seckillId") Long seckillId, @Param("statuses") List<String> statuses);

    int countPending();

    BigDecimal sumPaidAmount();

    List<SeckillOrder> selectRecentOrders(@Param("limit") int limit);
}
