package com.example.spliteasy.util;

import android.graphics.Bitmap;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import java.util.HashMap;

public class Qr {
    public static Bitmap makeQr(String text, int size) throws Exception {
        HashMap<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 1);
        var matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        for(int x=0;x<size;x++){
            for(int y=0;y<size;y++){
                bmp.setPixel(x,y, matrix.get(x,y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }
        return bmp;
    }
}
