package com.example.nwcm.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public
class Achievement {
    @JsonProperty("成果标题")
    private String title;

    @JsonProperty("成果简介")
    private String introduction;

    @JsonProperty("展示形式")
    private String displayType;

    @JsonProperty("提供单位")
    private String provider;

    @JsonProperty("联系人和联系方式")
    private String contactInfo;
}
