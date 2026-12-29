package com.ikas.ai.resourcecenter.module.template.enums;

import com.ikas.ai.resourcecenter.module.template.model.dto.SerializeEnumDto;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author li.hexian
 */

public enum TemplateType {
    AITrainingTemplate("AI训练模板", 1),
    AIInferenceTemplate("AI推理模板", 2),
    SpecialityKnowlageTemplate("专家知识模板", 3),
    MixTemplate("混合模板", 4),
    DateProcessTemplate("数据处理模板", 5);

    String description;
    Integer number;

    TemplateType(String description, Integer number) {
        this.description = description;
        this.number = number;
    }

    public static List<SerializeEnumDto> getTemplateTypes() {
        ArrayList<SerializeEnumDto> types = new ArrayList<>();
        for (TemplateType type:
                TemplateType.values()) {
            types.add(new SerializeEnumDto().setNumber(type.number).setDescription(type.description));
        }
        return types;
    }

    public Integer getNumber(){
        return this.number;
    }

    public static String getDescription(Integer number){
        for (TemplateType type:
                TemplateType.values()) {
            if (number.equals(type.number)) {
                return type.description;
            }
        }
        return null;
    }

    public static boolean CheckContain(Integer number){
        boolean flag = false;
        for (TemplateType type:
                TemplateType.values()) {
            if (number.equals(type.number)) {
                flag = true;
            }
        }
        return flag;
    }
}