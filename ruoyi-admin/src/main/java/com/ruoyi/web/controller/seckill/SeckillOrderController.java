package com.ruoyi.web.controller.seckill;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SeckillOrder;
import com.ruoyi.system.service.ISeckillService;

@RestController
@RequestMapping("/seckill/order")
public class SeckillOrderController extends BaseController {

    @Autowired
    private ISeckillService seckillService;

    @PreAuthorize("@ss.hasPermi('seckill:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(SeckillOrder query) {
        startPage();
        List<SeckillOrder> list = seckillService.selectOrderList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('seckill:order:cancel')")
    @Log(title = "秒杀订单", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel/{orderNo}")
    public AjaxResult cancel(@PathVariable String orderNo) {
        seckillService.cancelOrder(orderNo);
        return success();
    }
}
