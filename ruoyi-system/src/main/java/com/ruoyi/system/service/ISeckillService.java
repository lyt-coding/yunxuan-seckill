package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.Seckill;
import com.ruoyi.system.domain.SeckillOrder;

public interface ISeckillService {

    List<Seckill> selectSeckillList(Seckill seckill);

    Seckill selectSeckillById(Long seckillId);

    int insertSeckill(Seckill seckill);

    int updateSeckill(Seckill seckill);

    int deleteSeckillById(Long seckillId);

    List<Seckill> selectActiveSeckillList();

    SeckillOrder executeSeckill(Long seckillId, Long userId, String userName);

    List<SeckillOrder> selectOrderList(SeckillOrder query);

    List<SeckillOrder> selectMyOrders(Long userId);

    SeckillOrder payOrder(String orderNo, Long userId, boolean admin);

    void cancelOrder(String orderNo);

    Map<String, Object> dashboard();

    void syncAllStock();
}
