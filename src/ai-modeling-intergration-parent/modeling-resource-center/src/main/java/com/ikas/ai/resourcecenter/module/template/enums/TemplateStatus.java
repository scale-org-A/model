package com.ikas.ai.resourcecenter.module.template.enums;

import com.ikas.ai.resourcecenter.module.template.model.dto.SerializeEnumDto;

import java.util.ArrayList;
import java.util.List;

/**
 * @author li.hexian
 */

public enum TemplateStatus {
    Examining("待审核",0),
    Examined("审核通过",1),
    NotPass("审核不通过",2);

    String description;
    Integer number;

    TemplateStatus(String description,Integer number){
        this.description = description;
        this.number = number;
    }

    public static List<SerializeEnumDto> getTemplateStatus() {
        ArrayList<SerializeEnumDto> types = new ArrayList<>();
        for (TemplateStatus type:
                TemplateStatus.values()) {
            types.add(new SerializeEnumDto().setNumber(type.number).setDescription(type.description));
        }
        return types;
    }

    public Integer getNumber(){
        return this.number;
    }

    public static boolean CheckContain(Integer number){
        boolean flag = false;
        for (TemplateStatus status:
                TemplateStatus.values()) {
            if (number.equals(status.number)) {
                flag = true;
            }
        }
        return flag;
    }
}
