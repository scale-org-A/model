package com.ikas.ai.resourcecenter.module.authorization.service;

import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizationDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizedDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationRecordsVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationResultVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizedVO;

import java.util.List;

public interface MyAuthorizationService {

    List<MyAuthorizationResultVO> list(MyAuthorizationDTO myAuthorizationDTO);

    List<MyAuthorizedVO> listAuthorized(MyAuthorizedDTO myAuthorizedDTO);

    List<MyAuthorizationRecordsVO> records(Long objectId, String type);

}
