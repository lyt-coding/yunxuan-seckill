package com.ruoyi.web.controller.seckill;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.Seckill;
import com.ruoyi.system.domain.SeckillOrder;
import com.ruoyi.system.service.ISeckillService;

@RestController
@RequestMapping("/seckill/mall")
public class SeckillMallController extends BaseController {

    @Autowired
    private ISeckillService seckillService;

    @PreAuthorize("@ss.hasPermi('seckill:hall:view')")
    @GetMapping("/list")
    public AjaxResult list() {
        List<Seckill> list = seckillService.selectActiveSeckillList();
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('seckill:hall:view')")
    @GetMapping("/detail/{seckillId}")
    public AjaxResult detail(@PathVariable Long seckillId) {
        return success(seckillService.selectSeckillById(seckillId));
    }

    @PreAuthorize("@ss.hasPermi('seckill:hall:view')")
    @PostMapping("/execute/{seckillId}")
    public AjaxResult execute(@PathVariable Long seckillId) {
        SeckillOrder order = seckillService.executeSeckill(seckillId,
                SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return success(order);
    }

    @PreAuthorize("@ss.hasPermi('seckill:myOrder:list')")
    @GetMapping("/myOrders")
    public AjaxResult myOrders() {
        return success(seckillService.selectMyOrders(SecurityUtils.getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('seckill:myOrder:pay')")
    @PostMapping("/pay/{orderNo}")
    public AjaxResult pay(@PathVariable String orderNo) {
        return success(seckillService.payOrder(orderNo, SecurityUtils.getUserId(), false));
    }
}
