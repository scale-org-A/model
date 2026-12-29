package com.ikas.ai.resourcecenter.module.template.enums;

import com.ikas.ai.resourcecenter.module.template.model.dto.SerializeEnumDto;

import java.util.ArrayList;
import java.util.List;

/**
 * @author li.hexian
 */
public enum TemplateFromWhere {
    LoadFromOuter("外部导入",1),
    ConstructedByPlatform("平台构建",2);

    String description;
    Integer number;

    TemplateFromWhere(String description, Integer number){
        this.description = description;
        this.number = number;
    }

    public static List<SerializeEnumDto> getTemplateFroms() {
        ArrayList<SerializeEnumDto> types = new ArrayList<>();
        for (TemplateFromWhere from:
                TemplateFromWhere.values()) {
            types.add(new SerializeEnumDto().setNumber(from.number).setDescription(from.description));
        }
        return types;
    }

    public Integer getNumber(){
        return this.number;
    }
    public static boolean CheckContain(Integer number){
        boolean flag = false;
        for (TemplateFromWhere from:
                TemplateFromWhere.values()) {
            if (number.equals(from.number)) {
                flag = true;
            }
        }
        return flag;
    }
}
