package com.domino.video.prompt;

import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PromptBuilder {
    private static final Pattern CHINESE_TOKEN = Pattern.compile("[\\u4e00-\\u9fa5]{2,6}");

    public String buildPositivePrompt(String pageText, String style, String globalConsistencyHint) {
        String safeText = pageText == null ? "" : pageText.trim();
        String safeStyle = style == null ? "" : style.trim();

        String styleHint = switch (safeStyle.toLowerCase()) {
            case "realistic" -> "cinematic, realistic lighting, natural motion";
            case "minimalist" -> "minimalist, clean shapes, flat colors";
            case "educational" -> "educational illustration, clear composition";
            case "cartoon" -> "storybook cartoon, soft shading, warm color palette";
            default -> "storybook illustration, warm color palette, soft shading";
        };

        String tokens = String.join(", ", extractChineseTokens(safeText));
        String textHint = safeText.isBlank() ? "" : ("story beat: " + safeText);
        String tokenHint = tokens.isBlank() ? "" : ("keywords: " + tokens);

        StringBuilder sb = new StringBuilder();
        sb.append(styleHint).append(", ");
        sb.append("smooth camera movement, gentle motion, consistent characters, ");
        sb.append("high quality, coherent scene, ");
        if (globalConsistencyHint != null && !globalConsistencyHint.isBlank()) {
            sb.append("character reference: ").append(globalConsistencyHint).append(", ");
        }
        if (!textHint.isBlank()) sb.append(textHint).append(", ");
        if (!tokenHint.isBlank()) sb.append(tokenHint).append(", ");
        sb.append("no flicker, no distortion");
        return sb.toString();
    }

    public String defaultNegativePrompt(String customNegative) {
        String base = "low quality, blurry, deformed, bad anatomy, extra limbs, text, watermark, logo, flicker";
        if (customNegative == null || customNegative.isBlank()) return base;
        return base + ", " + customNegative.trim();
    }

    private Set<String> extractChineseTokens(String text) {
        Set<String> tokens = new LinkedHashSet<>();
        if (text == null || text.isBlank()) return tokens;
        Matcher matcher = CHINESE_TOKEN.matcher(text);
        while (matcher.find()) {
            tokens.add(matcher.group());
            if (tokens.size() >= 12) break;
        }
        return tokens;
    }
}
