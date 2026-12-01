package com.offsec.nhterm.ui.wear;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class WearKeyboardPanel {

    public interface Host {
        InputConnection getInputConnection();
        void hideKeyboard();
    }

    private final Context context;
    private final Host host;

    public WearKeyboardPanel(Context context, Host host) {
        this.context = context;
        this.host = host;
    }


    private LinearLayout panel;
    private static final int PAGE_LETTERS = 0;
    private static final int PAGE_NUMBERS = 1;
    private static final int PAGE_SYMBOLS = 2;

    private int page = PAGE_LETTERS;
    private boolean shift = false;
    private boolean capsLock = false;
    private boolean ctrl = false;
    private int width;
    private int rowHeight;

    private final int background =
        Color.rgb(21,25,30);

    private final int normalKey =
        Color.rgb(42,53,65);

    private final int functionKey =
        Color.rgb(30,83,65);

    private final int activeKey =
        Color.rgb(30,145,100);

    public View createView() {

        if (panel != null) return panel;

        width = context.getResources()
            .getDisplayMetrics().widthPixels;

        rowHeight = Math.round(width * 0.105f);

        panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setBackgroundColor(background);

        panel.setPadding(
            0,
            Math.round(width * 0.01f),
            0,
            Math.round(width * 0.10f)
        );

        render();

        return panel;
    }

    public void reset(boolean restarting) {

        ctrl = false;
        shift = false;
        if (!restarting) capsLock = false;
        page = PAGE_LETTERS;

        if (panel != null) render();
    }

    private void render() {

        panel.removeAllViews();

        addRow(
            new String[]{
                "Ctrl","Esc","Tab","↑","↓","↵"
            },
            0.86f,
            true
        );

        int compactHeight = rowHeight * 3 / 4;
        int lastHeight = rowHeight * 3 - compactHeight * 3;

        if (page == PAGE_LETTERS) {

            addLetters("qwertyuiop", 0.96f);
            addLetters("asdfghjkl", 0.91f);
            addLetters(
                (capsLock ? "⇪" : "⇧") + "zxcvbnm",
                0.82f
            );

        } else if (page == PAGE_NUMBERS) {

            addRow(new String[]{"7", "8", "9"}, 0.96f, false, compactHeight);
            addRow(new String[]{"4", "5", "6"}, 0.96f, false, compactHeight);
            addRow(new String[]{"1", "2", "3"}, 0.91f, false, compactHeight);
            addRow(new String[]{"-", "0", "."}, 0.82f, false, lastHeight);

        } else {

            addRow(new String[]{"!", "@", "#", "$", "%", "^", "&", "*"}, 0.96f, false, compactHeight);
            addRow(new String[]{"(", ")", "[", "]", "{", "}", "<", ">"}, 0.96f, false, compactHeight);
            addRow(new String[]{"'", "\"", "`", "~", "/", "\\", "|", "_"}, 0.91f, false, compactHeight);
            addRow(new String[]{"-", "+", "=", ".", ",", ":", ";", "?"}, 0.82f, false, lastHeight);

        }

        LinearLayout bottom = makeRow(0.60f);
        float cell = width * 0.60f / 6f;

        addKey(bottom, "⌄", 1, true, cell);

        if (page != PAGE_LETTERS) {
            addKey(bottom, "ABC", 1, true, cell);
        }

        if (page != PAGE_NUMBERS) {
            addKey(bottom, "123", 1, true, cell);
        }

        if (page != PAGE_SYMBOLS) {
            addKey(bottom, "!#?", 1, true, cell);
        }

        addKey(bottom, "space", 2, false, cell * 2);
        addKey(bottom, "⌫", 1, false, cell);
    }

    private LinearLayout makeRow(float fraction) {
        return makeRow(fraction, rowHeight);
    }

    private LinearLayout makeRow(
        float fraction,
        int height
    ) {

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);

        panel.addView(
            row,
            new LinearLayout.LayoutParams(
                Math.round(width * fraction),
                height
            )
        );

        return row;
    }

    private void addLetters(
        String letters,
        float fraction
    ) {
        String[] labels =
            new String[letters.length()];

        for (int i = 0; i < letters.length(); i++) {

            char c = letters.charAt(i);

            labels[i] = String.valueOf(
                (shift || capsLock)
                ? Character.toUpperCase(c)
                : c
            );
        }

        addRow(labels, fraction, false);
    }

    private void addRow(
        String[] labels,
        float fraction,
        boolean function
    ) {
        addRow(labels, fraction, function, rowHeight);
    }

    private void addRow(
        String[] labels,
        float fraction,
        boolean function,
        int height
    ) {

        LinearLayout row = makeRow(fraction, height);

        float cellWidth =
            width * fraction / labels.length;

        for (String label : labels) {
            addKey(
                row, label, 1,
                function, cellWidth
            );
        }
    }

    private void addKey(
        LinearLayout row,
        final String label,
        float weight,
        boolean function,
        float cellWidth
    ) {

        final boolean shiftKey =
            label.equals("⇧") || label.equals("⇪");

        final String alternate = secondary(label);

        TextView button = new TextView(context) {

            private final android.graphics.Paint labelPaint =
                new android.graphics.Paint(
                    android.graphics.Paint.ANTI_ALIAS_FLAG |
                    android.graphics.Paint.SUBPIXEL_TEXT_FLAG
                );

            private final android.graphics.Rect bounds =
                new android.graphics.Rect();

            @Override
            protected void onDraw(android.graphics.Canvas canvas) {

                if (alternate == null) {
                    super.onDraw(canvas);
                    return;
                }

                labelPaint.setTypeface(getTypeface());

                labelPaint.setTextAlign(
                    android.graphics.Paint.Align.CENTER
                );

                float primarySize = getTextSize();

                drawLabel(
                    canvas,
                    alternate,
                    primarySize * 0.56f,
                    Color.rgb(220,234,245),
                    getHeight() * 0.23f
                );

                drawLabel(
                    canvas,
                    label,
                    primarySize,
                    Color.WHITE,
                    getHeight() * 0.65f
                );
            }

            private void drawLabel(
                android.graphics.Canvas canvas,
                String value,
                float size,
                int color,
                float centerY
            ) {
                labelPaint.setTextSize(size);
                labelPaint.setColor(color);

                labelPaint.getTextBounds(
                    value, 0, value.length(), bounds
                );

                float baseline =
                    centerY - (bounds.top + bounds.bottom) / 2f;

                baseline = Math.max(
                    1f - bounds.top,
                    Math.min(
                        baseline,
                        getHeight() - 1f - bounds.bottom
                    )
                );

                canvas.drawText(
                    value,
                    getWidth() / 2f,
                    baseline,
                    labelPaint
                );
            }
        };
        button.setText(label);

        if (label.equals("⌄")) {
            button.setContentDescription(
                "Hide keyboard"
            );
        }
        if (shiftKey) {
            button.setContentDescription(
                capsLock
                ? "Caps Lock on. Tap to unlock."
                : "Shift. Hold for Caps Lock."
            );
        }

        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setIncludeFontPadding(false);
        button.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        button.setPadding(0,0,0,0);

        float textSize = Math.min(
            row.getLayoutParams().height * 0.52f,
            cellWidth * 1.4f /
                Math.max(1,label.length())
        );

        button.setTextSize(
            TypedValue.COMPLEX_UNIT_PX,
            textSize
        );

        button.setTextColor(
            function
            ? Color.WHITE
            : Color.WHITE
        );

        int fill =
            (function || shiftKey)
            ? functionKey : normalKey;

        if (
            (label.equals("Ctrl") && ctrl) ||
            (shiftKey && (shift || capsLock))
        ) {
            fill = activeKey;
        }

        GradientDrawable shape =
            new GradientDrawable();

        shape.setColor(fill);
        shape.setCornerRadius(width * 0.012f);

        GradientDrawable pressedShape =
            new GradientDrawable();

        pressedShape.setColor(Color.rgb(65,180,135));
        pressedShape.setCornerRadius(width * 0.012f);

        android.graphics.drawable.StateListDrawable states =
            new android.graphics.drawable.StateListDrawable();

        states.addState(
            new int[]{android.R.attr.state_pressed},
            pressedShape
        );

        states.addState(new int[]{}, shape);

        button.setBackground(states);

        if (alternate != null) {

            String display =
                alternate + "\n" + label;

            SpannableString styled =
                new SpannableString(display);

            styled.setSpan(
                new RelativeSizeSpan(0.56f),
                0, alternate.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            styled.setSpan(
                new ForegroundColorSpan(
                    Color.rgb(220,234,245)
                ),
                0, alternate.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            button.setSingleLine(false);
            button.setMaxLines(2);
            button.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            button.setLineSpacing(0,0.72f);
            button.setPadding(0,0,0,0);

            button.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                textSize * 0.94f
            );

            button.setText(styled);

            button.setContentDescription(
                label + ", hold for " + alternate
            );
        }

        int margin = Math.max(
            1, Math.round(width * 0.005f)
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                weight
            );

        params.setMargins(
            margin,margin,margin,margin
        );

        row.addView(button, params);

        button.setOnClickListener(
            new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(
                        android.view.HapticFeedbackConstants.KEYBOARD_TAP
                    );

                    emit(label);
                }
            }
        );

        if (shiftKey) {

            button.setOnLongClickListener(
                new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        capsLock = !capsLock;
                        shift = false;
                        render();

                        return true;
                    }
                }
            );

        } else if (alternate != null) {

            button.setOnLongClickListener(
                new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {

                        emit(alternate);

                        // Consume the long press.
                        // Prevent the ordinary click.
                        return true;
                    }
                }
            );
        }
    }


    private String secondary(String label) {

        if (page != PAGE_LETTERS || label.length() != 1) {
            return null;
        }

        char c = Character.toLowerCase(
            label.charAt(0)
        );

        String[] letters = {
            "qwertyuiop",
            "asdfghjkl",
            "zxcvbnm"
        };

        String[] alternatives = {
            "1234567890",
            "<;=$'\"&*>",
            "-_/|.:\\"
        };

        for (int row = 0; row < letters.length; row++) {

            int index = letters[row].indexOf(c);

            if (index >= 0) {
                return String.valueOf(
                    alternatives[row].charAt(index)
                );
            }
        }

        return null;
    }

    private void sendDownUpKeyEvents(
        InputConnection connection,
        int keyCode
    ) {
        long now = SystemClock.uptimeMillis();

        connection.sendKeyEvent(
            new KeyEvent(
                now, now,
                KeyEvent.ACTION_DOWN,
                keyCode, 0, 0
            )
        );

        connection.sendKeyEvent(
            new KeyEvent(
                now,
                SystemClock.uptimeMillis(),
                KeyEvent.ACTION_UP,
                keyCode, 0, 0
            )
        );
    }

    private void emit(String key) {

        switch (key) {

            case "⌄":
                host.hideKeyboard();
                return;

            case "ABC":
                page = PAGE_LETTERS;
                shift = false;
                render();
                return;

            case "123":
                page = PAGE_NUMBERS;
                shift = false;
                render();
                return;

            case "!#?":
                page = PAGE_SYMBOLS;
                shift = false;
                render();
                return;

            case "⇧":
            case "⇪":
                if (capsLock) {
                    capsLock = false;
                    shift = false;
                } else {
                    shift = !shift;
                }

                render();
                return;

            case "Ctrl":
                ctrl = !ctrl;
                render();
                return;
        }

        InputConnection connection =
            host.getInputConnection();

        if (connection == null) return;

        if (ctrl && key.length() == 1) {

            char c = Character.toLowerCase(
                key.charAt(0)
            );

            if (c >= 'a' && c <= 'z') {

                int code =
                    KeyEvent.KEYCODE_A + c - 'a';

                long now = SystemClock.uptimeMillis();

                connection.sendKeyEvent(
                    new KeyEvent(
                        now, now,
                        KeyEvent.ACTION_DOWN,
                        code, 0,
                        KeyEvent.META_CTRL_ON
                    )
                );

                connection.sendKeyEvent(
                    new KeyEvent(
                        now,
                        SystemClock.uptimeMillis(),
                        KeyEvent.ACTION_UP,
                        code, 0,
                        KeyEvent.META_CTRL_ON
                    )
                );

                ctrl = false;
                shift = false;
                render();
                return;
            }
        }

        switch (key) {

            case "⌫":
                connection.deleteSurroundingText(1,0);
                break;

            case "space":
                connection.commitText(" ",1);
                break;

            case "↵":
                sendDownUpKeyEvents(
                    connection,
                    KeyEvent.KEYCODE_ENTER
                );
                host.hideKeyboard();
                break;

            case "Esc":
                sendDownUpKeyEvents(
                    connection,
                    KeyEvent.KEYCODE_ESCAPE
                );
                break;

            case "Tab":
                sendDownUpKeyEvents(
                    connection,
                    KeyEvent.KEYCODE_TAB
                );
                break;

            case "↑":
                sendDownUpKeyEvents(
                    connection,
                    KeyEvent.KEYCODE_DPAD_UP
                );
                break;

            case "↓":
                sendDownUpKeyEvents(
                    connection,
                    KeyEvent.KEYCODE_DPAD_DOWN
                );
                break;

            default:
                connection.commitText(key,1);
        }

        boolean consumeShift =
            shift &&
            key.length() == 1 &&
            Character.isLetter(key.charAt(0));

        if (consumeShift || ctrl) {
            if (consumeShift) shift = false;
            ctrl = false;
            render();
        }
    }
}
