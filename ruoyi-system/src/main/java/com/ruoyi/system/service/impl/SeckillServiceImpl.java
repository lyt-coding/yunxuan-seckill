package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.Seckill;
import com.ruoyi.system.domain.SeckillOrder;
import com.ruoyi.system.mapper.SeckillMapper;
import com.ruoyi.system.mapper.SeckillOrderMapper;
import com.ruoyi.system.service.ISeckillService;

@Service
public class SeckillServiceImpl implements ISeckillService {

    private static final Logger log = LoggerFactory.getLogger(SeckillServiceImpl.class);

    private static final String STOCK_KEY = "seckill:stock:";
    private static final String BOUGHT_KEY = "seckill:bought:";
    private static final String STATUS_PENDING = "0";
    private static final String STATUS_PAID = "1";
    private static final String STATUS_CANCELED = "2";

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('SISMEMBER', KEYS[2], ARGV[1]) == 1 then return -1 end " +
            "local stock = redis.call('GET', KEYS[1]) " +
            "if stock == false then return -3 end " +
            "stock = tonumber(stock) " +
            "if stock <= 0 then return -2 end " +
            "redis.call('DECR', KEYS[1]) " +
            "redis.call('SADD', KEYS[2], ARGV[1]) " +
            "return stock - 1",
            Long.class);

    @Autowired
    private SeckillMapper seckillMapper;

    @Autowired
    private SeckillOrderMapper orderMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${seckill.order.expire-minutes:15}")
    private int expireMinutes;

    @PostConstruct
    public void initStock() {
        try {
            syncAllStock();
        } catch (Exception e) {
            log.error("初始化秒杀库存失败", e);
        }
    }

    @Override
    public List<Seckill> selectSeckillList(Seckill seckill) {
        return seckillMapper.selectSeckillList(seckill);
    }

    @Override
    public Seckill selectSeckillById(Long seckillId) {
        return seckillMapper.selectSeckillById(seckillId);
    }

    @Override
    public int insertSeckill(Seckill seckill) {
        if (seckill.getStatus() == null) {
            seckill.setStatus("0");
        }
        int rows = seckillMapper.insertSeckill(seckill);
        if (seckill.getSeckillId() != null) {
            syncStock(seckill.getSeckillId());
        }
        return rows;
    }

    @Override
    public int updateSeckill(Seckill seckill) {
        int rows = seckillMapper.updateSeckill(seckill);
        if (rows > 0) {
            syncStock(seckill.getSeckillId());
        }
        return rows;
    }

    @Override
    public int deleteSeckillById(Long seckillId) {
        int orderCount = orderMapper.countBySeckillAndStatuses(seckillId,
                List.of(STATUS_PENDING, STATUS_PAID, STATUS_CANCELED));
        if (orderCount > 0) {
            throw new ServiceException("该商品已有订单，不能删除，可改为下架");
        }
        int rows = seckillMapper.deleteSeckillById(seckillId);
        if (rows > 0) {
            redisTemplate.delete(STOCK_KEY + seckillId);
            redisTemplate.delete(BOUGHT_KEY + seckillId);
        }
        return rows;
    }

    @Override
    public List<Seckill> selectActiveSeckillList() {
        return seckillMapper.selectActiveSeckillList(new Date());
    }

    @Override
    public SeckillOrder executeSeckill(Long seckillId, Long userId, String userName) {
        Seckill seckill = seckillMapper.selectSeckillById(seckillId);
        if (seckill == null || !"0".equals(seckill.getStatus())) {
            throw new ServiceException("秒杀商品不存在或已下架");
        }
        Date now = new Date();
        if (seckill.getStartTime() != null && now.before(seckill.getStartTime())) {
            throw new ServiceException("秒杀尚未开始");
        }
        if (seckill.getEndTime() != null && now.after(seckill.getEndTime())) {
            throw new ServiceException("秒杀已经结束");
        }

        String stockKey = STOCK_KEY + seckillId;
        String boughtKey = BOUGHT_KEY + seckillId;
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(stockKey))) {
            syncStock(seckillId);
        }

        Long result = redisTemplate.execute(SECKILL_SCRIPT, List.of(stockKey, boughtKey), String.valueOf(userId));
        if (result == null) {
            throw new ServiceException("秒杀服务繁忙，请稍后重试");
        }
        if (result == -1L) {
            throw new ServiceException("您已抢购过该商品，请勿重复提交");
        }
        if (result == -2L) {
            throw new ServiceException("商品已售罄");
        }
        if (result == -3L) {
            syncStock(seckillId);
            throw new ServiceException("秒杀库存初始化中，请稍后重试");
        }

        SeckillOrder order = new SeckillOrder();
        order.setOrderNo(generateOrderNo());
        order.setSeckillId(seckillId);
        order.setUserId(userId);
        order.setUserName(userName);
        order.setAmount(seckill.getPrice() == null ? BigDecimal.ZERO : seckill.getPrice());
        order.setStatus(STATUS_PENDING);
        order.setCreateTime(now);
        order.setExpireTime(new Date(now.getTime() + TimeUnit.MINUTES.toMillis(expireMinutes)));
        try {
            orderMapper.insertOrder(order);
            order.setSeckillName(seckill.getName());
            return order;
        } catch (DuplicateKeyException e) {
            restoreStock(seckillId, userId);
            throw new ServiceException("您已抢购过该商品，请勿重复提交");
        } catch (Exception e) {
            restoreStock(seckillId, userId);
            log.error("创建秒杀订单失败, seckillId={}, userId={}", seckillId, userId, e);
            throw new ServiceException("秒杀失败，请稍后重试");
        }
    }

    @Override
    public List<SeckillOrder> selectOrderList(SeckillOrder query) {
        return orderMapper.selectOrderList(query);
    }

    @Override
    public List<SeckillOrder> selectMyOrders(Long userId) {
        return orderMapper.selectOrdersByUser(userId);
    }

    @Override
    public SeckillOrder payOrder(String orderNo, Long userId, boolean admin) {
        SeckillOrder order = orderMapper.selectOrderByNo(orderNo);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        if (!admin && !order.getUserId().equals(userId)) {
            throw new ServiceException("无权操作该订单");
        }
        if (!STATUS_PENDING.equals(order.getStatus())) {
            throw new ServiceException("订单当前状态不可支付");
        }
        if (order.getExpireTime() != null && order.getExpireTime().before(new Date())) {
            if (orderMapper.cancelOrder(orderNo) > 0) {
                restoreStock(order.getSeckillId(), order.getUserId());
            }
            throw new ServiceException("订单已超时取消");
        }
        if (orderMapper.payOrder(orderNo, new Date()) <= 0) {
            throw new ServiceException("订单状态已变更，请刷新后重试");
        }
        return orderMapper.selectOrderByNo(orderNo);
    }

    @Override
    public void cancelOrder(String orderNo) {
        SeckillOrder order = orderMapper.selectOrderByNo(orderNo);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        if (orderMapper.cancelOrder(orderNo) > 0) {
            restoreStock(order.getSeckillId(), order.getUserId());
        } else {
            throw new ServiceException("只有待支付订单可以取消");
        }
    }

    @Scheduled(fixedDelay = 60_000)
    public void cancelExpiredOrders() {
        List<SeckillOrder> expired = orderMapper.selectExpiredOrders(new Date());
        for (SeckillOrder order : expired) {
            if (orderMapper.cancelOrder(order.getOrderNo()) > 0) {
                restoreStock(order.getSeckillId(), order.getUserId());
                log.info("秒杀订单超时取消, orderNo={}", order.getOrderNo());
            }
        }
    }

    @Override
    public Map<String, Object> dashboard() {
        Date now = new Date();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("goodsCount", seckillMapper.countAll());
        data.put("totalStock", seckillMapper.sumInventory());
        data.put("runningCount", seckillMapper.countRunning(now));
        data.put("pendingOrders", orderMapper.countPending());
        data.put("paidAmount", orderMapper.sumPaidAmount());
        List<Seckill> goods = seckillMapper.selectActiveSeckillList(now);
        data.put("recentGoods", goods.size() > 6 ? goods.subList(0, 6) : goods);
        data.put("recentOrders", orderMapper.selectRecentOrders(5));
        return data;
    }

    @Override
    public void syncAllStock() {
        List<Seckill> list = seckillMapper.selectSeckillList(new Seckill());
        for (Seckill seckill : list) {
            syncStock(seckill.getSeckillId());
        }
        log.info("秒杀库存已同步到 Redis，共 {} 个商品", list.size());
    }

    private void syncStock(Long seckillId) {
        Seckill seckill = seckillMapper.selectSeckillById(seckillId);
        if (seckill == null) {
            redisTemplate.delete(STOCK_KEY + seckillId);
            redisTemplate.delete(BOUGHT_KEY + seckillId);
            return;
        }
        int occupied = orderMapper.countBySeckillAndStatuses(seckillId, List.of(STATUS_PENDING, STATUS_PAID));
        int available = Math.max(0, seckill.getInventory() - occupied);
        redisTemplate.opsForValue().set(STOCK_KEY + seckillId, String.valueOf(available));
        redisTemplate.delete(BOUGHT_KEY + seckillId);
        List<Long> userIds = orderMapper.selectUserIdsBySeckillAndStatuses(seckillId,
                List.of(STATUS_PENDING, STATUS_PAID));
        if (userIds != null && !userIds.isEmpty()) {
            List<String> values = new ArrayList<>(userIds.size());
            for (Long userId : userIds) {
                values.add(String.valueOf(userId));
            }
            redisTemplate.opsForSet().add(BOUGHT_KEY + seckillId, values.toArray(new String[0]));
        }
    }

    private void restoreStock(Long seckillId, Long userId) {
        String stockKey = STOCK_KEY + seckillId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(stockKey))) {
            redisTemplate.opsForValue().increment(stockKey);
        }
        redisTemplate.opsForSet().remove(BOUGHT_KEY + seckillId, String.valueOf(userId));
    }

    private String generateOrderNo() {
        return "YX" + System.currentTimeMillis()
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
