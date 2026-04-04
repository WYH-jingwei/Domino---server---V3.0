package com.domino.video.comfyui;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ComfyUiPromptResponse {
    @JsonProperty("prompt_id")
    private String promptId;
    private Integer number;

    public String getPromptId() {
        return promptId;
    }

    public void setPromptId(String promptId) {
        this.promptId = promptId;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}

