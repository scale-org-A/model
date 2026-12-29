package com.ikas.ai.resourcecenter.module.authorization.dao;

import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizationDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizedDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationResultVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizedVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface MyAuthorizationDao {

    List<MyAuthorizationResultVO> list(MyAuthorizationDTO myAuthorizationDTO);

    List<MyAuthorizationVO> records(@Param("objectId") Long objectId,@Param("type") String type);

    List<MyAuthorizedVO> listAuthorized(MyAuthorizedDTO myAuthorizedDTO);

}
