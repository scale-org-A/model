package com.ikas.ai.server.module.project.model.dto;


import lombok.Data;

@Data
public class ModelProjectUpdateDTO {

    private Long id;
    private String name;
    private String description;
    private String imgUrl;
}
