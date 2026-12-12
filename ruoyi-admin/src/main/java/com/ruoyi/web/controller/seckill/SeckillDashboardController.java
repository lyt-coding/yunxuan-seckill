package com.ruoyi.web.controller.seckill;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.ISeckillService;

@RestController
@RequestMapping("/seckill")
public class SeckillDashboardController extends BaseController {

    @Autowired
    private ISeckillService seckillService;

    @PreAuthorize("@ss.hasPermi('seckill:order:list')")
    @GetMapping("/dashboard")
    public AjaxResult dashboard() {
        return success(seckillService.dashboard());
    }
}
