package com.ruoyi.web.controller.seckill;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.Seckill;
import com.ruoyi.system.service.ISeckillService;

@RestController
@RequestMapping("/seckill/goods")
public class SeckillGoodsController extends BaseController {

    @Autowired
    private ISeckillService seckillService;

    @PreAuthorize("@ss.hasPermi('seckill:goods:list')")
    @GetMapping("/list")
    public TableDataInfo list(Seckill seckill) {
        startPage();
        List<Seckill> list = seckillService.selectSeckillList(seckill);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('seckill:goods:list')")
    @GetMapping("/{seckillId}")
    public AjaxResult getInfo(@PathVariable Long seckillId) {
        return success(seckillService.selectSeckillById(seckillId));
    }

    @PreAuthorize("@ss.hasPermi('seckill:goods:add')")
    @Log(title = "秒杀商品", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Seckill seckill) {
        return toAjax(seckillService.insertSeckill(seckill));
    }

    @PreAuthorize("@ss.hasPermi('seckill:goods:edit')")
    @Log(title = "秒杀商品", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Seckill seckill) {
        return toAjax(seckillService.updateSeckill(seckill));
    }

    @PreAuthorize("@ss.hasPermi('seckill:goods:remove')")
    @Log(title = "秒杀商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{seckillId}")
    public AjaxResult remove(@PathVariable Long seckillId) {
        return toAjax(seckillService.deleteSeckillById(seckillId));
    }
}
