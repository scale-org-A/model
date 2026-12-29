package com.ikas.ai.auth.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.common.constant.GlobalConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * @author dbh
 */
@Slf4j
@Component
public class CheckTenantStateHandler {


    @Resource
    private SysTenantService sysTenantService;

    /**
     * 每天晚上凌晨三点执行租户检查操作
     */
    @Scheduled(cron = "0 3 * * * *")
    private void execute(){
        long currentTimeMillis = System.currentTimeMillis();
        LambdaQueryWrapper<SysTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTenant::getStatus, GlobalConstants.STATUS_1);
        List<SysTenant> list = sysTenantService.list(queryWrapper);
        list.forEach(item -> {
            Date expireTime = item.getExpireTime();
            long expireTimeTime = expireTime.getTime();
            //过期禁用
            if(expireTimeTime <= currentTimeMillis){
                item.setStatus(GlobalConstants.STATUS_2);
                sysTenantService.updateById(item);
            }
        });
        log.info("租户过期检查完毕,花费时间: " + (System.currentTimeMillis() - currentTimeMillis) + "ms");
    }

}
