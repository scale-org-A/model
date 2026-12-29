package com.ikas.ai.auth.controller;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.dto.SysDepartQueryDTO;
import com.ikas.ai.auth.model.dto.UserDepartDTO;
import com.ikas.ai.auth.model.vo.SysDepartTreeVO;
import com.ikas.ai.auth.model.vo.SysDepartUserTreeVO;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.auth.model.vo.DepartIdModel;
import com.ikas.ai.auth.service.DepartService;
import com.ikas.ai.auth.service.SysUserService;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.handle.JsonResult;
import com.tangzc.mpe.bind.Binder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 部门表 前端控制器
 * @author dbh
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/sys/depart")
public class DepartController extends BaseController {

	@Resource
	private DepartService sysDepartService;
	@Resource
	private SysUserService sysUserService;

	/**
	 * 获取部门列表
	 */
	@GetMapping("/pageQuery")
	@Pageable(sortBy = "departOrder")
	//@SaCheckPermission(value = {"system:dept:query"})
	public JsonResult pageQuery(SysDepartQueryDTO sysDepart) {
		List<SysDepartTreeVO> depts = sysDepartService.pageQuery(sysDepart);
		return JsonResult.ok(depts);
	}

	/**
	 * 根据部门id获取用户信息
	 * @param deptId 部门id
	 * @param queryParam 用户名或者 姓名 或者手机号 或者邮箱
	 * @return
	 */
	@Pageable
	@GetMapping("/getUsersByDepartId")
	public JsonResult getUsersByDepartId(@RequestParam(name = "deptId") String deptId,
										 @RequestParam(name = "queryParam", required = false) String queryParam) {
		List<SysUser> sysUsers = sysDepartService.queryUserByDepId(deptId,queryParam);
		return JsonResult.ok(sysUsers);
	}

	/**
	 * 部门批量关联用户设置
	 * @return
	 */
	@PostMapping("/setUserDepart")
	public String setUserDepart(@RequestBody @Valid UserDepartDTO userDepartDTO){
		sysDepartService.setUserDepart(userDepartDTO);
		return JsonResult.success();
	}

	/**
	 * 获取租户下所有部门列表, 返回树形结构
	 * @return
	 */
	@GetMapping("/selectAll")
	public String selectAll(){
		//查询列表数据
		List<SysDepartTreeVO> list = sysDepartService.queryTreeList();
		return JsonResult.success(list);
	}

	/**
	 * 获取租户下部门列表叶子节点挂在用户数据, 返回树形结构
	 * @return
	 */
	@GetMapping("/getDepartList")
	public String getDepartList(){
		//查询列表数据
		List<SysDepartUserTreeVO> list = sysDepartService.queryDepartUserTreeList();
		return JsonResult.success(list);
	}

	/**
	 * 查询数据 查出我的部门,并以树结构数据格式响应给前端
	 * @return
	 */
	@GetMapping(value = "/queryMyDeptTreeList")
	public JsonResult queryMyDeptTreeList() {
		JsonResult  result = JsonResult.ok();
		SysUser user = getUser();
		try {
			if(ObjectUtil.isNotEmpty(user.getUserIdentity()) && user.getUserIdentity().equals(2)){
				Long departId = user.getOrgId();
				if(departId != null){
					List<SysDepartTreeVO> list = sysDepartService.queryMyDeptTreeList(departId);
					result.add(list);
				}
				result.add(2);
			} else {
				result.add(1);
			}
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return result;
	}

	/**
	 * 查询数据 查出所有部门,并以树结构数据格式响应给前端
	 * @param ids 主键集合
	 * @return
	 */
	@GetMapping(value = "/queryTreeList")
	public JsonResult queryTreeList(@RequestParam(name = "ids", required = false) List<Long> ids) {
		List<SysDepartTreeVO> resultList = null;
		if(ObjectUtil.isNotEmpty(ids)){
			resultList = sysDepartService.queryTreeList(ids);
		} else {
			resultList = sysDepartService.queryTreeList();
		}
		return JsonResult.ok(resultList);
	}

	/**
	 * 异步查询部门list
	 * @param parentId 父节点 异步加载时传递
	 * @param ids 前端回显是传递
	 * @param primaryKey 主键字段（id或者orgCode）
	 * @return
	 */
	@GetMapping(value = "/queryDepartTreeSync")
	public JsonResult queryDepartTreeSync(@RequestParam(name = "pid", required = false) String parentId, @RequestParam(name = "ids", required = false) String ids, @RequestParam(name = "primaryKey", required = false) String primaryKey) {
		JsonResult result = new JsonResult();
		try {
			List<SysDepartTreeVO> list = sysDepartService.queryTreeListByPid(parentId,ids, primaryKey);
			result.add(list);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return result;
	}

	/**
	 * 获取某个部门的所有父级部门的ID
	 * @param departId 根据departId查
	 * @param orgCode  根据orgCode查，departId和orgCode必须有一个不为空
	 */
	@GetMapping("/queryAllParentId")
	public JsonResult queryParentIds(@RequestParam(name = "departId", required = false) String departId,
									 @RequestParam(name = "orgCode", required = false) String orgCode) {
		try {
			JSONObject data;
			if (ObjectUtil.isNotEmpty(departId)) {
				data = sysDepartService.queryAllParentIdByDepartId(departId);
			} else if (ObjectUtil.isNotEmpty(orgCode)) {
				data = sysDepartService.queryAllParentIdByOrgCode(orgCode);
			} else {
				return JsonResult.error("departId 和 orgCode 不能都为空！");
			}
			return JsonResult.ok(data);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return JsonResult.error(e.getMessage());
		}
	}
	/**
	 * 添加新数据 添加用户新建的部门对象数据,并保存到数据库
	 * @param sysDepart
	 * @return
	 */
	@PostMapping(value = "/add")
	public String add(@RequestBody @Valid SysDepart sysDepart) {
		try {
			sysDepartService.saveDepartData(sysDepart);
			return JsonResult.success("添加成功！");
		} catch (Exception e) {
			log.error(e.getMessage(),e);
			return JsonResult.fail("操作失败, " + e.getMessage());
		}
	}

	/**
	 * 获取部门详情
	 * @param id
	 * @return
	 */
	@GetMapping("/get/{id}")
	public String getDepartInfo(@PathVariable("id") Long id){
		SysDepart sysDepart = sysDepartService.getById(id);
		Assert.notNull(sysDepart, "数据不存在");
		Assert.isTrue(sysDepart.getTenantId().equals(getTenantId()), "非法操作");
		Binder.bind(sysDepart);
		return JsonResult.success(sysDepart);
	}

	/**
	 * 编辑数据 编辑部门的部分数据,并保存到数据库
	 * @param sysDepart
	 * @return
	 */
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public JsonResult edit(@RequestBody @Valid SysDepart sysDepart) {
		sysDepartService.updateDepartDataById(sysDepart);
		return JsonResult.ok();
	}

	/**
	 * 启用、禁用操作
	 * @param id
	 * @param isActive
	 * @return
	 */
	@GetMapping("/isActive/{id}")
	public JsonResult isActive(@PathVariable("id")Long id, Boolean isActive){
		sysDepartService.isActive(id, isActive);
		return JsonResult.ok();
	}

	
	 /**
     *  通过id删除, 支持批量删除
    * @param ids
    * @return
    */
   @DeleteMapping(value = "/delete")
   public JsonResult delete(@RequestParam List<Long> ids) {
	   sysDepartService.delete(ids);
	   return JsonResult.ok();
   }


	/**
	 * 批量删除 根据前端请求的多个ID,对数据库执行删除相关部门数据的操作
	 * @param ids
	 * @return
	 */
	@DeleteMapping(value = "/deleteBatch")
	public JsonResult deleteBatch(@RequestParam(name = "ids") List<Long> ids) {
		Assert.notEmpty(ids,"参数不合法");
		this.sysDepartService.deleteBatchWithChildren(ids);
		return JsonResult.ok();
	}

	/**
	 * 查询数据 添加或编辑页面对该方法发起请求,以树结构形式加载所有部门的名称,方便用户的操作
	 * @return
	 */
	@GetMapping(value = "/queryIdTree")
	public JsonResult queryIdTree() {
		JsonResult result = new JsonResult();
		try {
			List<DepartIdModel> list = sysDepartService.queryDepartIdTreeList();
			result.add(list);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return result;
	}
	 
	/**
	 * <p>
	 * 部门搜索功能方法,根据关键字模糊搜索相关部门
	 * </p>
	 * 
	 * @param keyWord
	 * @return
	 */
	@GetMapping(value = "/searchBy")
	public JsonResult searchBy(@RequestParam(name = "keyWord", required = true) String keyWord, @RequestParam(name = "myDeptSearch", required = false) String myDeptSearch) {
		JsonResult result = new JsonResult();
		//部门查询，myDeptSearch为1时为我的部门查询，登录用户为上级时查只查负责部门下数据
		SysUser user = getUser();
		Long departIds = null;
		if(ObjectUtil.isNotEmpty(user.getUserIdentity()) && user.getUserIdentity().equals(2)){
			departIds = user.getOrgId();
		}
		List<SysDepartTreeVO> treeList = this.sysDepartService.searchByKeyWord(keyWord,myDeptSearch,departIds);
		if (treeList == null || treeList.size() == 0) {
			result.setMessage("未查询匹配数据！");
			return result;
		}
		result.add(treeList);
		return result;
	}


    /**
     * 通过excel导入数据
	 * 部门导入方案1: 通过机构编码来计算出部门的父级ID,维护上下级关系;
	 * 部门导入方案2: 你也可以改造下程序,机构编码直接导入,先不设置父ID;全部导入后,写一个sql,补下父ID;
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresRoles({"admin"})
    /*@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	@CacheEvict(value= {CacheConstant.SYS_DEPARTS_CACHE,CacheConstant.SYS_DEPART_IDS_CACHE}, allEntries=true)
    public JsonResult importExcel(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		List<String> errorMessageList = new ArrayList<>();
		List<SysDepart> listSysDeparts = null;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            // 获取上传文件对象
            MultipartFile model = entity.getValue();
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
            	// orgCode编码长度
            	int codeLength = YouBianCodeUtil.ZHANWEI_LENGTH;
                listSysDeparts = ExcelImportUtil.importExcel(model.getInputStream(), SysDepart.class, params);
                //按长度排序
                Collections.sort(listSysDeparts, new Comparator<SysDepart>() {
                    @Override
					public int compare(SysDepart arg0, SysDepart arg1) {
                    	return arg0.getOrgCode().length() - arg1.getOrgCode().length();
                    }
                });

                int num = 0;
                for (SysDepart sysDepart : listSysDeparts) {
                	String orgCode = sysDepart.getOrgCode();
                	if(orgCode.length() > codeLength) {
                		String parentCode = orgCode.substring(0, orgCode.length()-codeLength);
                		QueryWrapper<SysDepart> queryWrapper = new QueryWrapper<SysDepart>();
                		queryWrapper.eq("org_code", parentCode);
                		try {
                		SysDepart parentDept = sysDepartService.getOne(queryWrapper);
                		if(!parentDept.equals(null)) {
							sysDepart.setParentId(parentDept.getId());
						} else {
							sysDepart.setParentId("");
						}
                		}catch (Exception e) {
                			//没有查找到parentDept
                		}
                	}else{
                		sysDepart.setParentId("");
					}
                    //update-begin---author:liusq   Date:20210223  for：批量导入部门以后，不能追加下一级部门 #2245------------
					sysDepart.setOrgType(sysDepart.getOrgCode().length()/codeLength+"");
                    //update-end---author:liusq   Date:20210223  for：批量导入部门以后，不能追加下一级部门 #2245------------
					sysDepart.setDelFlag(CommonConstant.DEL_FLAG_0.toString());
                    //update-begin---author:wangshuai ---date:20220105  for：[JTC-363]部门导入 机构类别没有时导入失败，赋默认值------------
					if(ObjectUtil.isEmpty(sysDepart.getOrgCategory())){
					    sysDepart.setOrgCategory("1");
                    }
                    //update-end---author:wangshuai ---date:20220105  for：[JTC-363]部门导入 机构类别没有时导入失败，赋默认值------------
					ImportExcelUtil.importDateSaveOne(sysDepart, ISysDepartService.class, errorMessageList, num, CommonConstant.SQL_INDEX_UNIQ_DEPART_ORG_CODE);
					num++;
                }
				//清空部门缓存
				Set keys3 = redisTemplate.keys(CacheConstant.SYS_DEPARTS_CACHE + "*");
				Set keys4 = redisTemplate.keys(CacheConstant.SYS_DEPART_IDS_CACHE + "*");
				redisTemplate.delete(keys3);
				redisTemplate.delete(keys4);
				return ImportExcelUtil.imporReturnRes(errorMessageList.size(), listSysDeparts.size() - errorMessageList.size(), errorMessageList);
            } catch (Exception e) {
                log.error(e.getMessage(),e);
                return JsonResult.error("文件导入失败:"+e.getMessage());
            } finally {
                try {
                    model.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return JsonResult.error("文件导入失败！");
    }*/


	/**
	 * 查询所有部门信息
	 * @return
	 */
	@GetMapping("/listAll")
	public JsonResult listAll(@RequestParam(name = "id", required = false) String id) {
		JsonResult result = new JsonResult();
		LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
		query.orderByAsc(SysDepart::getOrgCode);
		if(ObjectUtil.isNotEmpty(id)){
			String[] arr = id.split(",");
			query.in(SysDepart::getId,arr);
		}
		List<SysDepart> ls = this.sysDepartService.list(query);
		result.add(ls);
		return result;
	}
	/**
	 * 查询数据 查出所有部门,并以树结构数据格式响应给前端
	 * @return
	 */
	@RequestMapping(value = "/queryTreeByKeyWord", method = RequestMethod.GET)
	public JsonResult queryTreeByKeyWord(@RequestParam(name = "keyWord", required = false) String keyWord) {
		JsonResult result = new JsonResult();
		try {
			Map<String,Object> map=new HashMap(5);
			List<SysDepartTreeVO> list = sysDepartService.queryTreeByKeyWord(keyWord);
			//根据keyWord获取用户信息
			LambdaQueryWrapper<SysUser> queryUser = new LambdaQueryWrapper<SysUser>();
			queryUser.ne(SysUser::getStatus,2);
			queryUser.and(i -> i.like(SysUser::getUserName, keyWord).or().like(SysUser::getRealName, keyWord));
			List<SysUser> sysUsers = this.sysUserService.list(queryUser);
			map.put("userList",sysUsers);
			map.put("departList",list);
			result.add(map);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return result;
	}

	/**
	 * 根据部门编码获取部门信息
	 * @param orgCode
	 * @return
	 */
	@GetMapping("/getDepartName")
	public JsonResult getDepartName(@RequestParam(name = "orgCode") String orgCode) {
		LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
		query.eq(SysDepart::getOrgCode, orgCode);
		query.eq(SysDepart::getTenantId, getTenantId());
		SysDepart sysDepart = sysDepartService.getOne(query);
		return JsonResult.ok(sysDepart);
	}


	/**
	 * 获取负责人列表信息，注意只查询账号未禁用的用户, 排除admin账号
	 * @return
	 */
	@GetMapping("/queryDirectorUserList")
	public String queryDirectorUserList(){
		QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("id","user_name","real_name")
				.ne("user_name", TokenConstants.ADMIN)
				.eq("tenant_id", getTenantId())
				.eq("status", GlobalConstants.STATUS_1);
		List<SysUser> userList = sysUserService.list(queryWrapper);
		return JsonResult.success(userList);
	}


}
