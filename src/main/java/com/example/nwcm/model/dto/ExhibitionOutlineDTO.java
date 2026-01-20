package com.example.nwcm.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ExhibitionOutlineDTO {
    @JsonProperty("展示大纲")
    private List<Level1Content> outline;
}

