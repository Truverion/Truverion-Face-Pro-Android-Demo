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
            canvas.drawRect(bounds, outline);
        }
    }
}
