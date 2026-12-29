package com.ikas.ai.resourcecenter.module.datasource.model;

import com.ikas.ai.resourcecenter.module.datasource.enums.ShareAuthenticationMode;
import lombok.Data;

@Data
public class ShareTokenDTO {

    private String shareId;

    private String sceneId;

    private String id;

    private String authorizedToken;

    private ShareAuthenticationMode authenticationMode;

    private String authenticationCode;

    private String username;

    private String password;

    public static ShareTokenDTO create(String token) {
        ShareTokenDTO shareToken = new ShareTokenDTO();
        shareToken.authorizedToken = token;
        return shareToken;
    }

}
