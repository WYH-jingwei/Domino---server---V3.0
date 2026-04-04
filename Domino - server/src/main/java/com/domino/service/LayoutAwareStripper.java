package com.domino.service;

import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.util.List;

public class LayoutAwareStripper extends PDFTextStripper {
    private final List<Rectangle2D> imageRegions;

    public LayoutAwareStripper(List<Rectangle2D> imageRegions) throws IOException {
        super();
        this.imageRegions = imageRegions;
        // 按位置排序，确保文本流连贯
        setSortByPosition(true); 
    }

    @Override
    protected void processTextPosition(TextPosition text) {
        // 使用原始文本矩阵坐标 (PDF User Space, Origin at Bottom-Left)
        // 以匹配 ImageRegionDetector 提取的图像坐标
        float x = text.getTextMatrix().getTranslateX();
        float y = text.getTextMatrix().getTranslateY();
        
        // 粗略估计文本宽高 (注意：Height在TextMatrix中可能不直观，这里用TextPosition的宽高作为近似)
        // TextPosition.getHeight() 是字体大小
        float w = text.getWidth();
        float h = text.getHeight();

        // 简单的点/矩形碰撞检测
        boolean overlapsImage = false;
        for (Rectangle2D region : imageRegions) {
            // 检查文本中心点是否在图像区域内
            // 注意：PDF坐标系Y轴向上，所以矩形判定逻辑不变 (x, y, w, h)
            if (region.contains(x + w/2, y + h/2)) {
                overlapsImage = true;
                break;
            }
        }

        if (!overlapsImage) {
            super.processTextPosition(text);
        }
    }
}
