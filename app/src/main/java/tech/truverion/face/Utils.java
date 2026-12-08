package tech.truverion.face;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.media.ExifInterface;

import com.bio.facesdk.FaceBox;

import java.io.IOException;
import java.io.InputStream;

public class Utils {

    public static Bitmap cropFace(Bitmap src, FaceBox faceBox) {
        int centerX = (faceBox.x1 + faceBox.x2) / 2;
        int centerY = (faceBox.y1 + faceBox.y2) / 2;
        int cropWidth = (int)((faceBox.x2 - faceBox.x1) * 1.4f);

        int cropX1 = centerX - cropWidth / 2;
        int cropY1 = centerY - cropWidth / 2;
        int cropX2 = centerX + cropWidth / 2;
        int cropY2 = centerY + cropWidth / 2;
        if(cropX1 < 0) cropX1 = 0;
        if(cropX2 >= src.getWidth()) cropX2 = src.getWidth() - 1;
        if(cropY1 < 0) cropY1 = 0;
        if(cropY2 >= src.getHeight()) cropY2 = src.getHeight() - 1;


        int cropScaleWidth = 200;
        int cropScaleHeight = 200;
        float scaleWidth = ((float) cropScaleWidth) / (cropX2 - cropX1 + 1);
        float scaleHeight = ((float) cropScaleHeight) / (cropY2 - cropY1 + 1);

        final Matrix m = new Matrix();

        m.setScale(1.0f, 1.0f);
        m.postScale(scaleWidth, scaleHeight);
        final Bitmap cropped = Bitmap.createBitmap(src, cropX1, cropY1, (cropX2 - cropX1 + 1), (cropY2 - cropY1 + 1), m,
                true /* filter */);
        return cropped;
    }

    public static Bitmap getCorrectlyOrientedImage(Context context, Uri photoUri) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream image = context.getContentResolver().openInputStream(photoUri)) {
            BitmapFactory.decodeStream(image, null, options);
        }
        if (options.outWidth < 1 || options.outHeight < 1) throw new IOException("Unreadable photo");
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 2560) {
            options.inSampleSize *= 2;
        }
        options.inJustDecodeBounds = false;
        Bitmap bitmap;
        try (InputStream image = context.getContentResolver().openInputStream(photoUri)) {
            bitmap = BitmapFactory.decodeStream(image, null, options);
        }
        if (bitmap == null) throw new IOException("Unreadable photo");

        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream image = context.getContentResolver().openInputStream(photoUri)) {
            if (image != null) {
                orientation = new ExifInterface(image).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (IOException ignored) {
            // Some image formats do not carry EXIF orientation.
        }

        Matrix transform = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                transform.setScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                transform.setRotate(180);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                transform.setScale(1, -1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                transform.setRotate(90);
                transform.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                transform.setRotate(90);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                transform.setRotate(-90);
                transform.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                transform.setRotate(-90);
                break;
            default:
                return bitmap;
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), transform, true);
    }
}
