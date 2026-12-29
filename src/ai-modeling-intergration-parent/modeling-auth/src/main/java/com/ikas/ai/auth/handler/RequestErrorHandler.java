package com.ikas.ai.auth.handler;

import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.handle.JsonResult;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class RequestErrorHandler extends BasicErrorController {

    public RequestErrorHandler(ServerProperties serverProperties) {
        super(new DefaultErrorAttributes(), serverProperties.getError());
    }

    @Override
    public ResponseEntity<Map<String, Object>> error(HttpServletRequest request) {
        Map<String, Object> body = getErrorAttributes(request, ErrorAttributeOptions.of(ErrorAttributeOptions.Include.MESSAGE));
        HttpStatus status = getStatus(request);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put(GlobalConstants.JSON_RESULT_CODE, status.value());
        if (status.value() == HttpStatus.NOT_FOUND.value()) {
            map.put(JsonResult.TAGMSG, "访问路径:["+request.getServletPath()+"]有误，请核对接口地址");
        } else {
            map.put(JsonResult.TAGMSG, String.format("%s %s, %s", body.get("path"), body.get("error"), body.get("message")));
        }
        return new ResponseEntity(map, status);
    }
}