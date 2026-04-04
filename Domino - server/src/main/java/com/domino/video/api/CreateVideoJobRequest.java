package com.domino.video.api;

import java.util.ArrayList;
import java.util.List;

public class CreateVideoJobRequest {
    /** 绘本文本（无 shots 时与空镜头任务配合走 Mock 管线） */
    private String text;
    private String style;
    private Integer seconds;
    private String quality;
    private Integer seed;
    private Integer steps;
    private Double cfg;
    private Integer width;
    private Integer height;
    private Integer fps;
    private String provider;
    private List<VideoShotRequest> shots = new ArrayList<>();

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public Integer getSeconds() {
        return seconds;
    }

    public void setSeconds(Integer seconds) {
        this.seconds = seconds;
    }

    public String getQuality() {
        return quality;
    }

    public void setQuality(String quality) {
        this.quality = quality;
    }

    public Integer getSeed() {
        return seed;
    }

    public void setSeed(Integer seed) {
        this.seed = seed;
    }

    public Integer getSteps() {
        return steps;
    }

    public void setSteps(Integer steps) {
        this.steps = steps;
    }

    public Double getCfg() {
        return cfg;
    }

    public void setCfg(Double cfg) {
        this.cfg = cfg;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getFps() {
        return fps;
    }

    public void setFps(Integer fps) {
        this.fps = fps;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public List<VideoShotRequest> getShots() {
        return shots;
    }

    public void setShots(List<VideoShotRequest> shots) {
        this.shots = shots == null ? new ArrayList<>() : shots;
    }
}

