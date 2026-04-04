package com.domino.service;

import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 智能分栏文本提取器
 * 支持检测左右分栏布局，并按左->右的视觉顺序重组文本
 */
public class ColumnAwareStripper extends PDFTextStripper {
    private final List<Rectangle2D> imageRegions;
    private final List<TextPosition> textPositions = new ArrayList<>();
    private final float pageWidth;

    public ColumnAwareStripper(List<Rectangle2D> imageRegions, PDRectangle mediaBox) throws IOException {
        super();
        this.imageRegions = imageRegions;
        this.pageWidth = mediaBox.getWidth();
        setSortByPosition(true); // 基础排序，后续会进行二次重排
    }

    @Override
    protected void processTextPosition(TextPosition text) {
        // 1. 过滤图像区域内的文本 (保留原有的过滤逻辑)
        float x = text.getTextMatrix().getTranslateX();
        float y = text.getTextMatrix().getTranslateY();
        float w = text.getWidth();
        float h = text.getHeight();

        boolean overlapsImage = false;
        for (Rectangle2D region : imageRegions) {
            if (region.contains(x + w/2, y + h/2)) {
                overlapsImage = true;
                break;
            }
        }

        if (!overlapsImage) {
            // 2. 收集所有有效文本，暂不输出
            textPositions.add(text);
        }
    }

    /**
     * 重写 writeText，在此处进行分栏重排并输出
     */
    @Override
    protected void writePage() throws IOException {
        if (textPositions.isEmpty()) {
            return;
        }

        // 1. 分析是否为双栏布局
        boolean isTwoColumn = detectTwoColumnLayout(textPositions, pageWidth);

        if (isTwoColumn) {
            // 2. 如果是双栏，按左右分开排序
            List<TextPosition> leftColumn = new ArrayList<>();
            List<TextPosition> rightColumn = new ArrayList<>();
            float midPoint = pageWidth / 2;

            for (TextPosition text : textPositions) {
                if (text.getXDirAdj() < midPoint) {
                    leftColumn.add(text);
                } else {
                    rightColumn.add(text);
                }
            }
            
            // 分别输出左栏和右栏
            processColumn(leftColumn);
            // 插入分栏符或换行，视需求而定
            writeString(System.lineSeparator()); 
            processColumn(rightColumn);
        } else {
            // 3. 单栏布局，直接输出
            processColumn(textPositions);
        }
        
        // 清理缓存，准备下一页
        textPositions.clear();
    }

    private void processColumn(List<TextPosition> columnText) throws IOException {
        // 使用父类的 processTextPosition 逐个处理，复用其行聚合逻辑
        // 但由于父类设计是流式处理，直接调用 processTextPosition 可能会导致内部状态混乱
        // 更安全的方法是：我们自己实现简单的行聚合，或者利用 super.writeString
        
        // 为了简化且复用 PDFBox 强大的行识别，我们可以采用一种 trick：
        // 这里的 writePage 是在 endPage 时调用的。
        // 我们实际上拦截了 processTextPosition 不让父类处理，存到了 list 里。
        // 现在我们按顺序把 list 里的元素“喂”给父类的 super.processTextPosition
        
        for (TextPosition text : columnText) {
            super.processTextPosition(text);
        }
        // 强制刷新当前栏的输出
        super.writePage(); 
    }

    /**
     * 简单的双栏检测算法
     * 统计文本在页面左右两侧的分布，如果中间有明显的空白带，则认为是分栏
     */
    private boolean detectTwoColumnLayout(List<TextPosition> texts, float width) {
        if (texts.isEmpty()) return false;
        
        float mid = width / 2;
        float centerZoneWidth = width * 0.1f; // 中间 10% 区域作为判定区
        float centerLeft = mid - centerZoneWidth / 2;
        float centerRight = mid + centerZoneWidth / 2;

        int centerCrossCount = 0;
        
        for (TextPosition text : texts) {
            float tx = text.getXDirAdj();
            float tw = text.getWidthDirAdj();
            
            // 检查文本是否跨越了中线区域
            if (tx < centerRight && (tx + tw) > centerLeft) {
                centerCrossCount++;
            }
        }
        
        // 如果跨越中线的文本极少（例如少于总行数的 5%），则认为是分栏
        // 这里简单用数量判断
        return centerCrossCount < (texts.size() * 0.05);
    }
}
