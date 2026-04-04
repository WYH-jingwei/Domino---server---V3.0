package com.domino.video.comfyui;

public class ComfyUiFileRef {
    private String filename;
    private String subfolder;
    private String type;

    public ComfyUiFileRef() {
    }

    public ComfyUiFileRef(String filename, String subfolder, String type) {
        this.filename = filename;
        this.subfolder = subfolder;
        this.type = type;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getSubfolder() {
        return subfolder;
    }

    public void setSubfolder(String subfolder) {
        this.subfolder = subfolder;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

