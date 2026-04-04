package com.domino.video.comfyui;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "video.generation.comfyui")
public class ComfyUiProperties {
    private String baseUrl = "http://localhost:8188";
    private int requestTimeoutMs = 600000;
    private String workflowTemplateLocation = "";
    private WorkflowPointerMapping pointerMapping = new WorkflowPointerMapping();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public int getRequestTimeoutMs() {
        return requestTimeoutMs;
    }

    public void setRequestTimeoutMs(int requestTimeoutMs) {
        this.requestTimeoutMs = requestTimeoutMs;
    }

    public String getWorkflowTemplateLocation() {
        return workflowTemplateLocation;
    }

    public void setWorkflowTemplateLocation(String workflowTemplateLocation) {
        this.workflowTemplateLocation = workflowTemplateLocation;
    }

    public WorkflowPointerMapping getPointerMapping() {
        return pointerMapping;
    }

    public void setPointerMapping(WorkflowPointerMapping pointerMapping) {
        this.pointerMapping = pointerMapping;
    }
}

