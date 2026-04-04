package com.domino.service;

import org.apache.pdfbox.contentstream.PDFStreamEngine;
import org.apache.pdfbox.contentstream.operator.DrawObject;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.contentstream.operator.state.Concatenate;
import org.apache.pdfbox.contentstream.operator.state.Restore;
import org.apache.pdfbox.contentstream.operator.state.Save;
import org.apache.pdfbox.contentstream.operator.state.SetMatrix;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ImageRegionDetector extends PDFStreamEngine {
    private final List<Rectangle2D> imageRegions = new ArrayList<>();

    public ImageRegionDetector() throws IOException {
        addOperator(new DrawObject());
        addOperator(new SetMatrix());
        addOperator(new Concatenate());
        addOperator(new Save());
        addOperator(new Restore());
    }

    @Override
    protected void processOperator(Operator operator, List<COSBase> operands) throws IOException {
        String operation = operator.getName();
        if ("Do".equals(operation)) {
            COSName objectName = (COSName) operands.get(0);
            PDXObject xobject = getResources().getXObject(objectName);
            if (xobject instanceof PDImageXObject) {
                Matrix ctm = getGraphicsState().getCurrentTransformationMatrix();
                // 简单的边界框计算（假设没有旋转或仅有简单缩放/平移）
                // 图像在PDF中通常被映射到 1x1 的单位正方形，然后通过CTM变换到页面位置
                // 因此图像的左下角是 (0,0)，右上角是 (1,1)
                
                // 变换四个角点以获得页面上的边界
                float x = ctm.getTranslateX();
                float y = ctm.getTranslateY();
                float w = ctm.getScaleX();
                float h = ctm.getScaleY();
                
                // 注意：PDF坐标系原点在左下角，而Java AWT Rectangle2D通常也是左下角或左上角取决于上下文
                // PDFBox TextPosition的坐标也是PDF坐标系
                
                imageRegions.add(new Rectangle2D.Float(x, y, w, h));
            } else if (xobject instanceof PDFormXObject) {
                PDFormXObject form = (PDFormXObject) xobject;
                showForm(form);
            }
        } else {
            super.processOperator(operator, operands);
        }
    }

    public List<Rectangle2D> getImageRegions() {
        return imageRegions;
    }
}
