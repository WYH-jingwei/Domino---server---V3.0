package cn.edu.zut.storyanimation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TextAnimationRequest {

    @NotBlank(message = "文本内容不能为空")
    @Size(max = 10000, message = "文本长度不能超过10000字符")
    private String text;

    @NotNull(message = "动画风格不能为空")
    private AnimationStyle style;

    private AnimationQuality quality = AnimationQuality.MEDIUM;

    private boolean includeSubtitles = true;

    private boolean loop = false;

    private Integer duration;

    private Integer fps = 30;

    private String backgroundColor = "#ffffff";

    private String textColor = "#000000";

    private List<String> customKeywords;

    public enum AnimationStyle {
        CARTOON,
        REALISTIC,
        MINIMALIST,
        EDUCATIONAL
    }

    public enum AnimationQuality {
        HIGH,
        MEDIUM,
        LOW
    }
}
