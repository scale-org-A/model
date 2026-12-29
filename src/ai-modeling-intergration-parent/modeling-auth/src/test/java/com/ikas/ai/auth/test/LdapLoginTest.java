package com.ikas.ai.auth.test;

import com.alibaba.fastjson.JSON;
import com.ikas.ai.auth.config.LdapProperties;
import com.ikas.ai.auth.model.ladp.LdapUser;
import com.ikas.ai.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.query.SearchScope;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @Description: ldap登录测试
 * @Author: qi.yilai
 * @Date: 2024/6/27 10:14
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class LdapLoginTest {

    @Resource
    private LdapTemplate ldapTemplate;

    @Resource
    private LdapProperties properties;

    @Test
    public void testLdapLogin() throws Exception {
        boolean flag = authenticate("tang.xuandong", "123456");
        log.info("登录result = {}", flag);
        if (flag) {
            LdapUser ldapUser = getUserInfo("tang.xuandong", "123456");
            log.info("ldap user = {}", JSON.toJSONString(ldapUser));
        }
    }

    private boolean authenticate(String username, String password) {
        try {
            String[] filters = StringUtils.split(properties.getUserFilter(), ",");
            for (String filter : filters) {
                boolean result = ldapTemplate.authenticate("",String.format(filter, username), password);
                if (result) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("登录失败", e);
            return false;
        }
    }

    private LdapUser getUserInfo(String username, String password) {
        LdapQuery query = LdapQueryBuilder.query()
                // 查询的时候base携带了ou，base传空字符串，查询是基于 properties.getBase() + 当前base条件
                .base("")
                .searchScope(SearchScope.SUBTREE)
                .where("cn")
                .is(username);
        List<LdapUser> users = ldapTemplate.search(query, (AttributesMapper<LdapUser>) attributes -> {
            LdapUser user = new LdapUser();
            user.setUsername(attributes.get("cn").get().toString());
            user.setPassword(password);
            user.setAddress(Objects.nonNull(attributes.get("homepostaladdress")) ? attributes.get("homepostaladdress").get().toString() : "");
            user.setEmail(Objects.nonNull(attributes.get("mail")) ? attributes.get("mail").get().toString() : "");
            user.setPhone(Objects.nonNull(attributes.get("mobile")) ? attributes.get("mobile").get().toString() : "");
            return user;
        });
        if (users.isEmpty()) {
            throw new BusinessException("LDAP用户不存在");
        }
        return users.get(0);
    }
}
