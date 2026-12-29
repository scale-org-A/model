package com.ikas.ai;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.MessageResolver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Constructor;
import java.util.Optional;


/**
 * Controller公共组件
 */
@Slf4j
@RestController
public abstract class BaseController {


	public void checkBlank(String param, String msg) {
		if (StringUtils.isBlank(param)) {
			tr(BusinessException.class, StringUtils.isBlank(msg) ? "error.param.empty" : msg);
		}
	}

	private void tr(Class<? extends BusinessException> clz, String messageCode, String... codes) throws RuntimeException {
		BusinessException ex;
		try {
			String msg = MessageResolver.getMessages(messageCode, (Object[]) codes);
			Constructor<? extends BusinessException> constructor = clz.getConstructor(String.class);
			ex = constructor.newInstance(msg);
		} catch (Exception e) {
			ex = new BusinessException(messageCode);
		}
		throw ex;
	}

	/**
	 * 获取用户信息
	 * @return
	 */
	protected SysUser getUser() {
		// 获取当前登录用户ID
		Object loginId = StpUtil.getLoginId();
		if (loginId == null) {
			throw new BusinessException("用户未登录");
		}
		// 获取当前登录用户信息
		Object obj = StpUtil.getTokenSession().get(GlobalConstants.LOGIN_USER_KEY);
		if(obj == null){
			throw new BusinessException("获取用户信息失败");
		}
		SysUser sysUser = (SysUser) obj;
		return sysUser;
	}

	/**
	 * 获取当前用户租户id
	 * @return
	 */
	protected Long getTenantId(){
		Long tenantId = StpUtil.getTokenSession().getLong(GlobalConstants.LOGIN_USER_TENANT_ID);
		return tenantId;
	}

	/**
	 * 获取用户id主键
	 * @return
	 */
	protected Long getUserId() {
		Long userId = SaHolder.getStorage().getLong(GlobalConstants.USER_ID_KEY);
		return userId;
	}

	/**
	 * 获取登录用户名
	 * @return
	 */
	protected String getUserName() {
		return StpUtil.getTokenSession().getString(GlobalConstants.USER_NAME_KEY);
	}


	/**
	 * 获取token
	 * @return
	 */
	protected String getToken(){
		return StpUtil.getTokenValue();
	}



}
