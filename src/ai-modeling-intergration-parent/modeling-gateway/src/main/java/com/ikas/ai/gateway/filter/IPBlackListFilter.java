package com.ikas.ai.gateway.filter;

import com.ikas.ai.gateway.util.ServletUtils;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 黑名单过滤器【过滤ip地址】
 * @author dbh
 */
@Component
public class IPBlackListFilter extends AbstractGatewayFilterFactory<IPBlackListFilter.Config> {

    @Override
    public String name() {
        return "IPBlackListFilter";
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // 获取客户端ip,判断是否在黑名单中，如果在就拒绝访问，不在就放行
            ServerHttpRequest request = exchange.getRequest();
            ServerHttpResponse response = exchange.getResponse();
            // 从request对象中获取客户端ip
            String clientIp = request.getRemoteAddress().getHostString();
            // 判断客户端ip是否在黑名单中
            if (config.matchBlacklist(clientIp)){
                // 拒绝访问，返回
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return ServletUtils.webFluxResponseWriter(exchange.getResponse(), "请求IP:" + clientIp + "在黑名单中，不允许访问");
            }
            // 合法请求，放行
            return chain.filter(exchange);
        };
    }

    public IPBlackListFilter() {
        super(Config.class);
    }

    public static class Config {
        private List<String> blacklistUrl;

        private List<Pattern> blacklistUrlPattern = new ArrayList<>();

        /**
         * 匹配ip地址
         * @param url
         * @return
         */
        public boolean matchBlacklist(String url) {
            return blacklistUrlPattern.isEmpty() ? false : blacklistUrlPattern.stream().filter(p -> p.matcher(url).find()).findAny().isPresent();
        }

        public List<String> getBlacklistUrl() {
            return blacklistUrl;
        }

        /**
         * 自定义添加黑名单ip
         * @param blacklistUrl
         */
        public void setBlacklistUrl(List<String> blacklistUrl) {
            this.blacklistUrl = blacklistUrl;
            this.blacklistUrlPattern.clear();
            this.blacklistUrl.forEach(url -> {
                this.blacklistUrlPattern.add(Pattern.compile(url.replaceAll("\\*\\*", "(.*?)"), Pattern.CASE_INSENSITIVE));
            });
        }
    }

}
