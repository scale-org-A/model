package com.ikas.ai.server.module.filesystem.service;

import com.ikas.ai.server.module.model.model.dto.ModelLibraryVO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.Assert;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
class ModelFileServiceTest {

    @Autowired
    private ModelFileService modelFileService;

    @Test
    void initModelLibraryPath() {
        String path = modelFileService.initModelLibraryPath(999L);
        log.info("HDFS path: {}", path);
        Assert.notNull(path, "initModelLibraryPath is null");
    }

    @Test
    void queryModelLibrary() {
        List<ModelLibraryVO> modelLibraryVOS = modelFileService.queryModelLibrary(12L);
        for (ModelLibraryVO modelLibraryVO : modelLibraryVOS) {
            System.out.println(modelLibraryVO);
        }

    }

    @Test
    void downLoadModelLibrary() {
    }

    @Test
    void uploadModelFile() {
    }

    @Test
    void deleteModelFile() {
    }
}