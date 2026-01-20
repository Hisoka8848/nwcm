package com.example.nwcm.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class Level2Content {
    @JsonProperty("二级内容标题")
    private String level2Title;

    @JsonProperty("三级内容")
    private List<Level3Content> level3Contents;
}
