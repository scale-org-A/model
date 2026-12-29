package com.ikas.ai.server.module.model.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.model.dao.ModelDao;
import com.ikas.ai.server.module.model.model.entity.Model;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ModelService extends ServiceImpl<ModelDao, Model> {


}
