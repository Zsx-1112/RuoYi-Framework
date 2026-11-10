package com.ruoyi.aiedu.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.util.StringUtils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 二维码生成工具（服务端出图，前端直接展示 base64）。
 *
 * <p>PC 端没有引入二维码库，扫码支付由后端把 {@code code_url} 渲染成 PNG，
 * 前端拿到就能显示，也避免多端各写一套渲染逻辑。</p>
 *
 * @author ruoyi
 */
public final class AiQrCodeUtils {

    private static final int DEFAULT_SIZE = 240;
    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;

    private AiQrCodeUtils() {
    }

    /**
     * 生成 PNG 二维码并返回 Base64（不含 data URI 前缀）。
     *
     * @param content 二维码内容
     * @param size    边长（像素）
     * @return Base64 编码的 PNG
     */
    public static String toPngBase64(String content, int size) {
        if (!StringUtils.hasText(content)) {
            throw new ServiceException("二维码内容为空");
        }
        int side = size > 0 ? size : DEFAULT_SIZE;
        try {
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, side, side,
                    Map.of(EncodeHintType.CHARACTER_SET, "UTF-8", EncodeHintType.MARGIN, 1));
            BufferedImage image = new BufferedImage(matrix.getWidth(), matrix.getHeight(),
                    BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < matrix.getWidth(); x++) {
                for (int y = 0; y < matrix.getHeight(); y++) {
                    image.setRGB(x, y, matrix.get(x, y) ? BLACK : WHITE);
                }
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "png", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception ex) {
            throw new ServiceException("二维码生成失败: " + ex.getMessage());
        }
    }
}
