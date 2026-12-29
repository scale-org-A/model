package com.ikas.ai.server.component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.server.module.flow.model.ModelProcNodeType;
import com.ikas.ai.server.module.flow.model.NodeConfigTemplate;
import com.ikas.ai.server.module.flow.service.ModelProcNodeTypeService;
import com.ikas.ai.server.module.flow.service.NodeConfigTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/11/23
 * @Description: TODO
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@Slf4j
public class ModifySourceComponentDecription {
    private final String DESC = "功能描述:\n";
    private final String IN = "输入端口:\n";
    private final String DEFAULT_IN = "- 1个数据集\n" +
            " - 模型文件保存目录\n" +
            " - 模型文件名前缀字符串\n";
    private final String OUT = "输出端口:\n";
    private final String DEFAULT_OUT = "- 1个数据集\n";
    private final String PARAM = "参数:\n";
    private final String REMARK = "备注\n";
    private final String BLANK = "- 无\n";
    private final String ENTER = "\n";
    private final String POINT = "- ";

    @Autowired
    private ModelProcNodeTypeService modelProcNodeTypeService;
    @Autowired
    private NodeConfigTemplateService nodeConfigTemplateService;

    /**
     * id: 37-44,47-106
     */
    @Test
    public void modifyInDev(){
        List<Long> ids = new ArrayList<>();
//        for (long i = 39; i <= 44; i++) {
//            ids.add(i);
//        }
        for (long i = 47; i <= 106; i++) {
            ids.add(i);
        }
//        ids.add(37l);
//        ids.add(38l);

        List<ModelProcNodeType> components = modelProcNodeTypeService.getBaseMapper().selectBatchIds(ids);
        components.stream().filter(component -> component != null).forEach(component -> {
            StringBuilder stringBuilder = new StringBuilder();
            // 功能描述:
            stringBuilder.append(DESC);
            String desc = component.getFunctionDesc() + "\n";
            stringBuilder.append(POINT);
            stringBuilder.append(desc);

            // 输入端口:
            stringBuilder.append(ENTER);
            stringBuilder.append(IN);
            stringBuilder.append(BLANK);

            // 输出端口:
            stringBuilder.append(ENTER);
            stringBuilder.append(OUT);
            stringBuilder.append(BLANK);

            // 参数:
            stringBuilder.append(ENTER);
            stringBuilder.append(PARAM);
            LambdaQueryWrapper<NodeConfigTemplate> queryWrapper = new LambdaQueryWrapper<NodeConfigTemplate>().eq(NodeConfigTemplate::getModelProcNodeTypeId, component.getId());
            List<NodeConfigTemplate> nodeConfigTemplates = nodeConfigTemplateService.getBaseMapper().selectList(queryWrapper);
            nodeConfigTemplates.stream().forEach(config -> {
                stringBuilder.append(POINT);
                String content = config.getParamName() + "：" + config.getParamCnName() + "\n";
                stringBuilder.append(content);
            });

            stringBuilder.append(ENTER);
            stringBuilder.append(REMARK);
            stringBuilder.append(BLANK);

            desc = stringBuilder.toString();
            component.setFunctionDesc(desc);
            modelProcNodeTypeService.updateById(component);
            log.info("id:{},desc:{}",component.getId(),component.getFunctionDesc());
        });
    }
}