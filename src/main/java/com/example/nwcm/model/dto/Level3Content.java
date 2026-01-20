package com.example.nwcm.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public
class Level3Content {
    @JsonProperty("三级内容标题")
    private String level3Title;

    @JsonProperty("成果列表")
    private List<Achievement> achievements;
}
