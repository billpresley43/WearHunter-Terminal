package com.offsec.nhterm.ui.wear;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import android.text.TextUtils;

import androidx.appcompat.widget.ActionMenuView;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Comparator;

public class WearCompactToolbar extends MaterialToolbar {

    public WearCompactToolbar(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    private int dp(float value) {
        return Math.round(value *
            getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onLayout(
            boolean changed, int l, int t, int r, int b) {

        super.onLayout(changed, l, t, r, b);

        if (getNavigationIcon() != null) return;

        ActionMenuView actions = null;
        TextView titleView = null;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);

            if (child instanceof ActionMenuView) {
                actions = (ActionMenuView) child;
            } else if (child instanceof TextView &&
                    TextUtils.equals(
                        ((TextView) child).getText(), getTitle())) {
                titleView = (TextView) child;
            }
        }

        if (actions == null) return;

        ArrayList<View> buttons = new ArrayList<>();

        for (int i = 0; i < actions.getChildCount(); i++) {
            View button = actions.getChildAt(i);
            if (button.getVisibility() == View.VISIBLE)
                buttons.add(button);
        }

        if (buttons.size() != 2) return;

        buttons.sort(Comparator.comparingInt(View::getLeft));

        int width = dp(36);
        int height = getHeight();
        int center = getWidth() / 2;
        int start = center - width / 2;

        if (start < 0 ||
                start + width * 2 > getWidth()) return;

        actions.layout(start, 0,
            start + width * 2, height);

        for (int i = 0; i < 2; i++) {
            View button = buttons.get(i);

            button.measure(
                MeasureSpec.makeMeasureSpec(
                    width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(
                    height, MeasureSpec.EXACTLY));

            button.layout(i * width, 0,
                (i + 1) * width, height);
        }

        if (titleView != null) {
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);

            int left = dp(16);
            int available = Math.max(
                1, start - left - dp(2));

            titleView.measure(
                MeasureSpec.makeMeasureSpec(
                    available, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(
                    height, MeasureSpec.AT_MOST));

            int titleHeight = titleView.getMeasuredHeight();
            int top = (height - titleHeight) / 2;

            titleView.layout(left, top,
                left + available, top + titleHeight);
        }
    }
}
