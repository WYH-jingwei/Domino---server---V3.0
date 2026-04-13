const PptxGenJS = require('pptxgenjs');
const fs = require('fs');
const path = require('path');

// 创建PPT实例
const pptx = new PptxGenJS();
// 设置为宽屏 16:9
pptx.defineLayout({ name: 'LAYOUT_WIDE', width: 13.33, height: 7.5 });

// 背景图分析和颜色选择
// 从背景图可以看出：
// 1. 主背景为深蓝色/黑色星空
// 2. 底部有蓝色网格和线条元素
// 3. 整体科技感强，适合使用蓝色系作为主色调

// 提取的主要颜色
const colors = {
  primary: '#0A1929', // 深蓝黑色背景
  secondary: '#1E3A8A', // 深蓝色
  accent: '#3B82F6', // 亮蓝色
  light: '#93C5FD', // 浅蓝色
  text: '#FFFFFF', // 白色文字
  textSecondary: '#E2E8F0' // 浅灰色文字
};

// 创建标题幻灯片
const titleSlide = pptx.addSlide();
titleSlide.background = {
  color: colors.primary
};

// 添加星星效果
for (let i = 0; i < 50; i++) {
  const x = Math.random() * 12;
  const y = Math.random() * 7.5;
  const size = Math.random() * 3 + 1;
  const opacity = Math.random() * 0.8 + 0.2;
  
  titleSlide.addShape('ellipse', {
    x: x, y: y, w: size/100, h: size/100,
    fill: { color: 'FFFFFF', opacity: opacity }
  });
}

// 添加标题文本，使用合适的颜色确保可读性
titleSlide.addText('项目标题', {
  x: 0.5, y: 2, w: 12, h: 2,
  fontSize: 36,
  fontFace: 'Arial',
  color: colors.text,
  bold: true,
  align: 'center'
});

titleSlide.addText('副标题或描述', {
  x: 0.5, y: 4, w: 12, h: 1.5,
  fontSize: 20,
  fontFace: 'Arial',
  color: colors.textSecondary,
  align: 'center'
});

// 创建内容幻灯片
const contentSlide = pptx.addSlide();
contentSlide.background = {
  color: colors.primary
};

// 添加星星效果
for (let i = 0; i < 50; i++) {
  const x = Math.random() * 12;
  const y = Math.random() * 7.5;
  const size = Math.random() * 3 + 1;
  const opacity = Math.random() * 0.8 + 0.2;
  
  contentSlide.addShape('ellipse', {
    x: x, y: y, w: size/100, h: size/100,
    fill: { color: 'FFFFFF', opacity: opacity }
  });
}

// 添加内容文本，使用合适的颜色
contentSlide.addText('内容标题', {
  x: 0.5, y: 1, w: 12, h: 1.5,
  fontSize: 24,
  fontFace: 'Arial',
  color: colors.text,
  bold: true
});

contentSlide.addText('• 内容项 1\n• 内容项 2\n• 内容项 3', {
  x: 0.5, y: 3, w: 12, h: 3,
  fontSize: 18,
  fontFace: 'Arial',
  color: colors.textSecondary,
  bullet: true
});

// 创建一个使用主图颜色的形状，展示颜色选择
const colorSlide = pptx.addSlide();
colorSlide.background = {
  color: colors.primary
};

// 添加星星效果
for (let i = 0; i < 50; i++) {
  const x = Math.random() * 12;
  const y = Math.random() * 7.5;
  const size = Math.random() * 3 + 1;
  const opacity = Math.random() * 0.8 + 0.2;
  
  colorSlide.addShape('ellipse', {
    x: x, y: y, w: size/100, h: size/100,
    fill: { color: 'FFFFFF', opacity: opacity }
  });
}

colorSlide.addText('主图颜色选择', {
  x: 0.5, y: 1, w: 12, h: 1.5,
  fontSize: 24,
  fontFace: 'Arial',
  color: colors.text,
  bold: true
});

// 添加颜色块展示
const colorBlocks = [
  { color: colors.primary, label: '主背景色' },
  { color: colors.secondary, label: '次要背景色' },
  { color: colors.accent, label: '强调色' },
  { color: colors.light, label: '浅色' },
  { color: colors.text, label: '主文字色' },
  { color: colors.textSecondary, label: '次要文字色' }
];

colorBlocks.forEach((block, index) => {
  const row = Math.floor(index / 3);
  const col = index % 3;
  const x = 1 + col * 3.5;
  const y = 3 + row * 2;
  
  // 添加颜色块
  colorSlide.addShape('rect', {
    x: x, y: y, w: 3, h: 1.5,
    fill: { color: block.color }
  });
  
  // 添加标签
  colorSlide.addText(block.label, {
    x: x, y: y + 1.6, w: 3, h: 0.5,
    fontSize: 14,
    fontFace: 'Arial',
    color: colors.text,
    align: 'center'
  });
});

// 保存PPT
pptx.writeFile({ fileName: 'color-analysis.pptx' })
  .then(() => {
    console.log('PPT生成成功：color-analysis.pptx');
    console.log('\n颜色分析结果：');
    console.log('主背景色:', colors.primary);
    console.log('次要背景色:', colors.secondary);
    console.log('强调色:', colors.accent);
    console.log('浅色:', colors.light);
    console.log('主文字色:', colors.text);
    console.log('次要文字色:', colors.textSecondary);
    console.log('\n颜色选择理由：');
    console.log('1. 主背景色采用深蓝色/黑色，与原背景图的星空效果保持一致');
    console.log('2. 强调色使用亮蓝色，与底部网格线条元素相呼应');
    console.log('3. 文字使用白色和浅灰色，确保在深色背景上的可读性');
    console.log('4. 整体颜色方案科技感强，符合项目的技术主题');
  })
  .catch(err => {
    console.error('PPT生成失败:', err);
  });
