package com.ikas.ai.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.common.model.SysPosition;
import com.ikas.ai.auth.model.vo.SysPositionLevelVO;
import com.ikas.ai.auth.service.PositionService;
import com.ikas.ai.enums.JsonResultType;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: 职务表
 * @Author: dbh
 */
@Slf4j
@RestController
@RequestMapping("/sys/position")
public class PositionController extends BaseController {

    @Resource
    private PositionService sysPositionService;

    /**
     * 分页列表查询
     * @param sysPosition
     * @return
     */
//    @AutoLog(value = "职务表-分页列表查询")
    @GetMapping(value = "/pageQuery")
    @Pageable(sortBy = "create_time",sortType = "desc")
    public JsonResult pageQuery(SysPosition sysPosition) {
        JsonResult result = new JsonResult();
        List<SysPosition> pageList = sysPositionService.pageQuery(sysPosition);
        result.add(pageList);
        return result;
    }

    /**
     * 查询职级树结果
     * @return
     */
    @GetMapping("/queryPostLevelTreeList")
    public String queryPostLevelTreeList(){
         List<SysPositionLevelVO> list = sysPositionService.queryPostLevelTreeList();
        return JsonResult.success(list);
    }

    /**
     * 获取职务列表
     * @return
     */
    @GetMapping("/getPostList")
    public String getPostList(@RequestParam(value = "departId") Long departId){
        List<SysPosition> list = sysPositionService.queryPostList(departId);
        return JsonResult.success(list);
    }

    /**
     * 添加
     *
     * @param sysPosition
     * @return
     */
//    @AutoLog(value = "职务表-添加")
    @PostMapping(value = "/saveOrUpdate")
    public JsonResult saveOrUpdate(@RequestBody SysPosition sysPosition) {
        JsonResult result = new JsonResult();
        try {
            Long.valueOf(sysPosition.getPostRank());
        } catch (Exception e){
            result.setType(JsonResultType.ERROR);
            result.setMessage("不能选择根节点职级");
            return result;
        }
        try {
            if(sysPosition.getId() != null){
                SysPosition sysPositionEntity = sysPositionService.getById(sysPosition.getId());
                if (sysPositionEntity == null) {
                    result.setType(JsonResultType.ERROR);
                    result.setMessage("未找到对应实体");
                } else {
                    //sysPosition.setUpdateBy(getUserName());
                    //sysPosition.setUpdateTime(new Date());
                    sysPositionService.updateById(sysPosition);
                }
            }else {
                //sysPosition.setCreateBy(getUserName());
                //sysPosition.setCreateTime(new Date());
                sysPositionService.save(sysPosition);
                result.success("添加成功！");
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            result.setType(JsonResultType.ERROR);
            result.setMessage("操作失败");
        }
        return result;
    }


    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "职务表-通过id删除")
    @DeleteMapping(value = "/delete")
    public JsonResult delete(@RequestParam(name = "id", required = true) String id) {
        JsonResult result = new JsonResult();
        try {
            sysPositionService.removeById(id);
        } catch (Exception e) {
            log.error("删除失败", e.getMessage());
            result.setType(JsonResultType.ERROR);
            return result.error("删除失败!");
        }
        return JsonResult.ok("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
//    @AutoLog(value = "职务表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public JsonResult deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        JsonResult result = new JsonResult();
        if (ids == null || "".equals(ids.trim())) {
            result.setType(JsonResultType.ERROR);
            result.setMessage("参数不识别！");
        } else {
            this.sysPositionService.removeByIds(Arrays.asList(ids.split(",")));
        }
        return result;
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "职务表-通过id查询")
    @GetMapping(value = "/queryById")
    public JsonResult queryById(@RequestParam(name = "id", required = true) String id) {
        JsonResult result = new JsonResult();
        SysPosition sysPosition = sysPositionService.getById(id);
        if (sysPosition == null) {
            result.setType(JsonResultType.ERROR);
            result.setMessage("未找到对应实体");
        } else {
            result.add(sysPosition);
        }
        return result;
    }


    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
   /* @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public JsonResult importExcel(HttpServletRequest request, HttpServletResponse response)throws IOException {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        // 错误信息
        List<String> errorMessage = new ArrayList<>();
        int successLines = 0, errorLines = 0;
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            // 获取上传文件对象
            MultipartFile model = entity.getValue();
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                List<Object>  listSysPositions = ExcelImportUtil.importExcel(model.getInputStream(), SysPosition.class, params);
                List<String> list = ImportExcelUtil.importDateSave(listSysPositions, PositionService.class, errorMessage,CommonConstant.SQL_INDEX_UNIQ_CODE);
                errorLines+=list.size();
                successLines+=(listSysPositions.size()-errorLines);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return JsonResult.error("文件导入失败:" + e.getMessage());
            } finally {
                try {
                    model.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return ImportExcelUtil.imporReturnRes(errorLines,successLines,errorMessage);
    }*/

    /**
     * 通过code查询
     *
     * @param code
     * @return
     */
//    @AutoLog(value = "职务表-通过code查询")
    @GetMapping(value = "/queryByCode")
    public JsonResult queryByCode(@RequestParam(name = "code", required = true) String code) {
        JsonResult result = new JsonResult();
        QueryWrapper<SysPosition> queryWrapper = new QueryWrapper<SysPosition>();
        queryWrapper.eq("code",code);
        SysPosition sysPosition = sysPositionService.getOne(queryWrapper);
        if (sysPosition == null) {
            result.setType(JsonResultType.ERROR);
            result.setMessage("未找到对应实体");
        } else {
            result.add(sysPosition);
        }
        return result;
    }
}
