package com.domino.video.job;

public class VideoJobOutput {
    private String fileName;
    private String contentType;
    private String localPath;

    public VideoJobOutput() {
    }

    public VideoJobOutput(String fileName, String contentType, String localPath) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.localPath = localPath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }
}

