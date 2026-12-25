
package com.ftf.artagi.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.ftf.artagi.model.Player;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SquadPitchView extends View {

    public interface OnSlotClickListener {
        void onSlotClick(int position);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final List<Player> players = new ArrayList<>();
    private final List<String> roles = new ArrayList<>();
    private final List<float[]> coordinates = new ArrayList<>();
    private final List<Bitmap> portraits = new ArrayList<>();

    private OnSlotClickListener listener;

    private String formation = "4-3-3";

    private final int RED = 0xFFC90020;
    private final int BLACK = 0xFF191919;
    private final int BEIGE = 0xFFF8F3E8;
    private final int WHITE = 0xFFFFFFFF;

    public SquadPitchView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public SquadPitchView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setOnSlotClickListener(OnSlotClickListener listener) {
        this.listener = listener;
    }

    public void setFormation(String formation) {

        if (formation == null || formation.trim().isEmpty()) {
            formation = "4-3-3";
        }

        this.formation = formation;

        players.clear();
        roles.clear();
        coordinates.clear();
        portraits.clear();

        roles.add("GK");
        players.add(null);
        portraits.add(null);
        coordinates.add(new float[]{0.50f, 0.91f});

        try {

            String[] lines = formation.split("-");

            for (int line = 0; line < lines.length; line++) {

                int count = Integer.parseInt(lines[line]);

                if (count <= 0 || count > 5) {
                    throw new IllegalArgumentException();
                }

                for (int j = 0; j < count; j++) {

                    String role;

                    if (line == 0) {
                        role = "DEF";
                    } else if (line == lines.length - 1) {
                        role = "FWD";
                    } else {
                        role = "MID";
                    }

                    roles.add(role);
                    players.add(null);
                    portraits.add(null);

                    float x = (j + 1f) / (count + 1f);

                    float y = 0.73f -
                            (0.60f * line /
                                    Math.max(1, lines.length - 1));

                    coordinates.add(new float[]{x, y});
                }
            }

        } catch (Exception e) {

            formation = "4-3-3";
            setFormation("4-3-3");
            return;
        }

        invalidate();
    }

    public void assignPlayer(int slot, Player player) {

        if (slot >= 0 && slot < players.size()) {

            players.set(slot, player);

            portraits.set(slot, loadPortrait(player));

            invalidate();
        }
    }

    public Player getPlayer(int slot) {
        return players.get(slot);
    }

    public int getSlotCount() {
        return players.size();
    }

    public String getRole(int slot) {
        return roles.get(slot);
    }

    public String getFormation() {
        return formation;
    }

    private Bitmap loadPortrait(Player player) {

        if (player == null || player.getPhotoUri() == null
                || player.getPhotoUri().trim().isEmpty()) {
            return null;
        }

        try {

            Uri uri = Uri.parse(player.getPhotoUri());

            try (InputStream stream =
                         getContext().getContentResolver()
                                 .openInputStream(uri)) {

                if (stream != null) {
                    return BitmapFactory.decodeStream(stream);
                }
            }

        } catch (Exception e) {
            android.util.Log.e(
                    "SquadPitchView",
                    "Unable to load player portrait",
                    e
            );
        }

        return null;
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();

        if (width <= 0 || height <= 0) return;

        // GRASS

        paint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < 8; i++) {

            paint.setColor(
                    i % 2 == 0 ? 0xFF39833A : 0xFF2D7331
            );

            canvas.drawRect(
                    i * width / 8f,
                    0,
                    (i + 1) * width / 8f,
                    height,
                    paint
            );
        }

        // FIELD MARKINGS

        paint.setColor(WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);

        canvas.drawRect(
                width * 0.06f,
                height * 0.035f,
                width * 0.94f,
                height * 0.965f,
                paint
        );

        canvas.drawLine(
                width * 0.06f,
                height * 0.5f,
                width * 0.94f,
                height * 0.5f,
                paint
        );

        canvas.drawCircle(
                width * 0.5f,
                height * 0.5f,
                width * 0.12f,
                paint
        );

        canvas.drawRect(
                width * 0.28f,
                height * 0.035f,
                width * 0.72f,
                height * 0.19f,
                paint
        );

        canvas.drawRect(
                width * 0.39f,
                height * 0.035f,
                width * 0.61f,
                height * 0.105f,
                paint
        );

        canvas.drawRect(
                width * 0.28f,
                height * 0.81f,
                width * 0.72f,
                height * 0.965f,
                paint
        );

        canvas.drawRect(
                width * 0.39f,
                height * 0.895f,
                width * 0.61f,
                height * 0.965f,
                paint
        );

        // PLAYER PORTRAITS

        float radius = Math.min(
                width * 0.065f,
                height * 0.045f
        );

        for (int i = 0; i < coordinates.size(); i++) {

            float x = coordinates.get(i)[0] * width;
            float y = coordinates.get(i)[1] * height;

            drawPlayer(
                    canvas,
                    x,
                    y,
                    radius,
                    players.get(i),
                    roles.get(i),
                    portraits.get(i)
            );
        }
    }

    private void drawPlayer(Canvas canvas,
                            float x,
                            float y,
                            float radius,
                            Player player,
                            String role,
                            Bitmap bitmap) {

        // CIRCULAR IMAGE

        paint.setColor(BEIGE);
        paint.setStyle(Paint.Style.FILL);

        canvas.drawCircle(x, y, radius, paint);

        if (bitmap != null && !bitmap.isRecycled()) {

            int save = canvas.save();

            Path path = new Path();

            path.addCircle(
                    x,
                    y,
                    radius - 3,
                    Path.Direction.CW
            );

            canvas.clipPath(path);

            paint.setStyle(Paint.Style.FILL);
            paint.setFilterBitmap(true);

            android.graphics.RectF destination =
                    new android.graphics.RectF(
                            x - radius,
                            y - radius,
                            x + radius,
                            y + radius
                    );

            canvas.drawBitmap(
                    bitmap,
                    null,
                    destination,
                    paint
            );

            canvas.restoreToCount(save);

        } else {

            paint.setColor(BLACK);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(radius * 0.55f);

            canvas.drawText(
                    role,
                    x,
                    y + radius * 0.20f,
                    paint
            );
        }

        // RED BORDER

        paint.setColor(RED);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4f);

        canvas.drawCircle(x, y, radius, paint);

        paint.setStyle(Paint.Style.FILL);

        // SHIRT NUMBER BADGE

        if (player != null) {

            float badgeRadius = radius * 0.48f;

            float bx = x + radius * 0.72f;
            float by = y - radius * 0.72f;

            paint.setColor(RED);

            canvas.drawCircle(
                    bx,
                    by,
                    badgeRadius,
                    paint
            );

            paint.setColor(WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(radius * 0.55f);

            canvas.drawText(
                    String.valueOf(player.getShirtNumber()),
                    bx,
                    by + radius * 0.19f,
                    paint
            );
        }

        // PLAYER NAME

        paint.setColor(WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(Math.max(11f, radius * 0.55f));
        paint.setFakeBoldText(true);

        String name = player != null
                ? player.getName()
                : role;

        if (name == null) name = role;

        if (name.length() > 16) {
            name = name.substring(0, 14) + "...";
        }

        canvas.drawText(
                name,
                x,
                y + radius + 17,
                paint
        );

        paint.setFakeBoldText(false);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (listener == null) {
            return super.onTouchEvent(event);
        }

        if (event.getAction() == MotionEvent.ACTION_UP) {

            float bestDistance = Float.MAX_VALUE;
            int selected = -1;

            for (int i = 0; i < coordinates.size(); i++) {

                float x = coordinates.get(i)[0] * getWidth();
                float y = coordinates.get(i)[1] * getHeight();

                float dx = event.getX() - x;
                float dy = event.getY() - y;

                float distance = dx * dx + dy * dy;

                if (distance < bestDistance) {
                    bestDistance = distance;
                    selected = i;
                }
            }

            float touchRadius = Math.min(
                    getWidth() * 0.14f,
                    getHeight() * 0.10f
            );

            if (selected >= 0 &&
                    bestDistance < touchRadius * touchRadius) {

                listener.onSlotClick(selected);
                performClick();

                return true;
            }
        }

        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
