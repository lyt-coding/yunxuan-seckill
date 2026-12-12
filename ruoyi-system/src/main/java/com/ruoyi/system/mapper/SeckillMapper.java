package com.ruoyi.system.mapper;

import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.Seckill;

public interface SeckillMapper {
    List<Seckill> selectSeckillList(Seckill seckill);

    Seckill selectSeckillById(Long seckillId);

    List<Seckill> selectActiveSeckillList(@Param("now") Date now);

    int insertSeckill(Seckill seckill);

    int updateSeckill(Seckill seckill);

    int deleteSeckillById(Long seckillId);

    int countAll();

    long sumInventory();

    int countRunning(@Param("now") Date now);
}
