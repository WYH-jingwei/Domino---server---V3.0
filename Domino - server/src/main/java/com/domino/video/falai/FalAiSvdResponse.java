package com.domino.video.falai;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FalAiSvdResponse {
    @JsonProperty("video")
    private VideoFile video;

    public static class VideoFile {
        @JsonProperty("url")
        private String url;
        
        @JsonProperty("content_type")
        private String contentType;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }

    public VideoFile getVideo() {
        return video;
    }

    public void setVideo(VideoFile video) {
        this.video = video;
    }
}
