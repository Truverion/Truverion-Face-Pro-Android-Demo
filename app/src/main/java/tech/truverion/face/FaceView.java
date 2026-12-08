package tech.truverion.face;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.Size;
import android.view.View;
import com.bio.facesdk.FaceBox;

import java.util.List;

public class FaceView extends View {
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String matchedName;
    private boolean lowLiveness;
    private boolean enrollment;
    private Size frameSize;
    private List<FaceBox> faceBoxes;

    public FaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeWidth(2 * getResources().getDisplayMetrics().density);
        outline.setColor(Color.rgb(255, 213, 79));
    }

    public void setFrameSize(Size frameSize) {
        this.frameSize = frameSize;
    }

    public void setFaceBoxes(List<FaceBox> faceBoxes) {
        this.faceBoxes = faceBoxes;
        invalidate();
    }

    public void setMatchState(String name, boolean lowLiveness, boolean enrollment) {
        this.matchedName = name;
        this.lowLiveness = lowLiveness;
        this.enrollment = enrollment;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (frameSize == null || faceBoxes == null) return;

        // Fotoapparat defaults to a centered, cropped preview.
        float scale = Math.max(getWidth() / (float) frameSize.getWidth(),
                getHeight() / (float) frameSize.getHeight());
        float insetX = (getWidth() - frameSize.getWidth() * scale) / 2;
        float insetY = (getHeight() - frameSize.getHeight() * scale) / 2;
        for (FaceBox box : faceBoxes) {
            RectF bounds = new RectF(insetX + box.x1 * scale, insetY + box.y1 * scale,
                    insetX + box.x2 * scale, insetY + box.y2 * scale);
            float density = getResources().getDisplayMetrics().density;
            outline.setColor(matchedName != null ? 0xFF37FF85 : lowLiveness ? 0xFFFF565F :
                    enrollment ? 0xFFFFD54F : 0xFF89F0D8);
            canvas.drawRoundRect(bounds, 10 * density, 10 * density, outline);
            if (matchedName != null) {
                badge.setTextSize(14 * getResources().getDisplayMetrics().scaledDensity);
                String name = android.text.TextUtils.ellipsize(matchedName,
                        new android.text.TextPaint(badge), Math.max(0, getWidth() - 24 * density),
                        android.text.TextUtils.TruncateAt.END).toString();
                float width = badge.measureText(name) + 16 * density;
                float left = Math.max(0, Math.min(bounds.left, getWidth() - width));
                float top = Math.max(0, bounds.top - 28 * density);
                badge.setColor(0xE6095735);
                canvas.drawRoundRect(left, top, left + width, top + 24 * density, 7 * density, 7 * density, badge);
                badge.setColor(Color.WHITE);
                canvas.drawText(name, left + 8 * density, top + 12 * density -
                        (badge.ascent() + badge.descent()) / 2, badge);
            }
        }
    }
}
