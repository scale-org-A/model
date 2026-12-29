package com.ikas.ai.gateway.handler;

import cn.hutool.core.util.IdUtil;
import com.google.code.kaptcha.Producer;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.gateway.base.AjaxResult;
import com.ikas.ai.gateway.config.properties.CaptchaProperties;
import com.ikas.ai.gateway.util.EncryptUtil;
import com.ikas.ai.gateway.util.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 验证码实现处理
 * @author dbh
 */
@Component
public class ValidateCodeHandler implements HandlerFunction<ServerResponse> {


    /**
     * 验证码key前缀
     */
    public final static String CAPTCHA_KEY = "captcha:";

    @Resource
    private Producer producer;
    @Resource
    private CaptchaProperties captchaProperties;

    @Override
    public Mono<ServerResponse> handle(ServerRequest serverRequest) {
        AjaxResult ajax;
        try {
            ajax = this.createCapcha(serverRequest);
        } catch (RuntimeException | IOException e) {
            return Mono.error(e);
        }
        return ServerResponse.status(HttpStatus.OK).body(BodyInserters.fromValue(ajax));
    }

    /**
     * 生成验证码
     */
    public AjaxResult createCapcha(ServerRequest serverRequest) throws IOException, RuntimeException {
        AjaxResult ajax = AjaxResult.success();
        boolean captchaOnOff = captchaProperties.getEnabled();
        ajax.put("captchaOnOff", captchaOnOff);
        if (!captchaOnOff) {
            return ajax;
        }
        //清除上一次的验证码
        String cuid = serverRequest.queryParam("uuid").orElse("");
        if(StringUtils.isNotBlank(cuid) && RedisUtil.haskey(CAPTCHA_KEY + cuid)){
            RedisUtil.del(CAPTCHA_KEY + cuid);
        }
        // 保存验证码信息
        String uuid = IdUtil.simpleUUID();
        String verifyKey = CAPTCHA_KEY + uuid;

        String capStr = null, code = null;

        // 生成验证码
        capStr = code = producer.createText();
        BufferedImage image = producer.createImage(capStr);

        RedisUtil.set(verifyKey, code, captchaProperties.getExpireTime(), TimeUnit.MINUTES);
        // 转换流信息写出
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpg", os);
        } catch (IOException e) {
            return AjaxResult.error(e.getMessage());
        }
        ajax.put("uuid", uuid);
        String base64Img = EncryptUtil.base64Encode(os.toByteArray());
        ajax.put("img", "data:image/gif;base64," + base64Img);
        return ajax;
    }

    /**
     * 校验验证码
     */
    public void checkCapcha(String code, String uuid) throws RuntimeException {
        if (StringUtils.isBlank(code)) {
            throw new RuntimeException("验证码不能为空");
        }
        if (StringUtils.isBlank(uuid)) {
            throw new RuntimeException("验证码UUID不能为空");
        }
        String verifyKey = CAPTCHA_KEY + uuid;
        Object captcha = RedisUtil.get(verifyKey);
        if(Objects.isNull(captcha)){
            throw new RuntimeException("验证码已失效");
        }
        //清除验证码
        RedisUtil.del(verifyKey);
        //TODO ikas作为测试使用 生产环境需删除
        if (!code.equalsIgnoreCase(captcha.toString()) && !"ikas".equalsIgnoreCase(code)) {
            throw new RuntimeException("验证码错误");
        }
    }
}
