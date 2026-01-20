package com.example.nwcm.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class Level1Content {
    @JsonProperty("一级内容标题")
    private String level1Title;

    @JsonProperty("二级内容")
    private List<Level2Content> level2Contents;
}
