package com.domino.video;

import com.domino.video.comfyui.ComfyUiShotSpec;
import com.domino.video.comfyui.ComfyUiWorkflowBuilder;
import com.domino.video.comfyui.WorkflowPointerMapping;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ComfyUiWorkflowBuilderTest {
    @Test
    void shouldFillPointers() {
        ObjectMapper mapper = new ObjectMapper();
        ComfyUiWorkflowBuilder builder = new ComfyUiWorkflowBuilder(mapper);

        String template = """
                {
                  "10": { "inputs": { "text": "" } },
                  "11": { "inputs": { "seed": 0, "steps": 20, "cfg": 7.0 } },
                  "12": { "inputs": { "width": 832, "height": 480, "frames": 48, "fps": 12 } },
                  "13": { "inputs": { "image": "" } }
                }
                """;

        WorkflowPointerMapping mapping = new WorkflowPointerMapping();
        mapping.setPositivePromptPointer("/10/inputs/text");
        mapping.setSeedPointer("/11/inputs/seed");
        mapping.setStepsPointer("/11/inputs/steps");
        mapping.setCfgPointer("/11/inputs/cfg");
        mapping.setWidthPointer("/12/inputs/width");
        mapping.setHeightPointer("/12/inputs/height");
        mapping.setFramesPointer("/12/inputs/frames");
        mapping.setFpsPointer("/12/inputs/fps");
        mapping.setImageNamePointer("/13/inputs/image");

        ComfyUiShotSpec spec = new ComfyUiShotSpec();
        spec.setPositivePrompt("hello");
        spec.setSeed(123);
        spec.setSteps(30);
        spec.setCfg(6.5);
        spec.setWidth(1024);
        spec.setHeight(576);
        spec.setFrames(60);
        spec.setFps(15);
        spec.setImageName("input.png");

        var prompt = builder.buildPromptFromTemplate(template, mapping, spec);
        assertEquals("hello", prompt.at("/10/inputs/text").asText());
        assertEquals(123, prompt.at("/11/inputs/seed").asInt());
        assertEquals(30, prompt.at("/11/inputs/steps").asInt());
        assertEquals(6.5, prompt.at("/11/inputs/cfg").asDouble());
        assertEquals(1024, prompt.at("/12/inputs/width").asInt());
        assertEquals(576, prompt.at("/12/inputs/height").asInt());
        assertEquals(60, prompt.at("/12/inputs/frames").asInt());
        assertEquals(15, prompt.at("/12/inputs/fps").asInt());
        assertEquals("input.png", prompt.at("/13/inputs/image").asText());
    }
}

