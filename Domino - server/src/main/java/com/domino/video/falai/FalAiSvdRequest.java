package com.domino.video.falai;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FalAiSvdRequest {
    @JsonProperty("image_url")
    private String imageUrl;
    
    @JsonProperty("motion_bucket_id")
    private Integer motionBucketId = 127;
    
    @JsonProperty("fps")
    private Integer fps = 6;

    public FalAiSvdRequest() {}

    public FalAiSvdRequest(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getMotionBucketId() {
        return motionBucketId;
    }

    public void setMotionBucketId(Integer motionBucketId) {
        this.motionBucketId = motionBucketId;
    }

    public Integer getFps() {
        return fps;
    }

    public void setFps(Integer fps) {
        this.fps = fps;
    }
}
