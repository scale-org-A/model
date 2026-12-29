
package com.ikas.ai.exception;

import cn.hutool.core.util.StrUtil;
import com.ikas.ai.utils.MessageUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: BusinessException
 * @Description: 业务异常类, 使用场景:程序并未出现执行异常情况,人为抛出异常信息。
 * 例如：登录功能,账号不存在或密码错误时,可抛出一个业务异常,自定义异常信息
 * @date 2021/10/22 16:29
 */
@Getter
@AllArgsConstructor
public class BusinessException extends RuntimeException {
    /**
     * @Fields serialVersionUID :
     */
    private static final long serialVersionUID = 1L;

    private String code;
    /**
     * 错误码对应的参数
     */
    private Object[] args;

    /**
     * 错误消息
     */
    private String message;

    public BusinessException(String message) {
        super();
        this.message = message;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }

    @Override
    public String getMessage() {
        String message = null;
        if (StrUtil.isNotBlank(code)) {
            message = MessageUtils.message(code, args);
        }
        if (message == null) {
            message = this.message;
        }
        return message;
    }
}
