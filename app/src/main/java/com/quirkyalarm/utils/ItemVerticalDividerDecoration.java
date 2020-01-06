package com.quirkyalarm.utils;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class ItemVerticalDividerDecoration extends RecyclerView.ItemDecoration {

    private final int dividerSize;
    private Drawable mDivider = null;

    /**
     *
     * @param mVerticalSpaceHeight in pixels
     */
    public ItemVerticalDividerDecoration(int mVerticalSpaceHeight) {
        this.dividerSize = mVerticalSpaceHeight;
    }

    public ItemVerticalDividerDecoration(Drawable mDivider) {
        this.mDivider = mDivider;
        dividerSize = DimensUtils.convertDpToPixel(1);
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        if (parent.getChildAdapterPosition(view) != parent.getAdapter().getItemCount() - 1) {
            outRect.bottom = dividerSize;
        }
    }

    @Override
    public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
        if (mDivider != null) {
            drawVertical(c, parent);
        } else
            super.onDraw(c, parent, state);
    }

    private void drawVertical(Canvas c, RecyclerView parent) {
        final int left = parent.getPaddingLeft();
        final int right = parent.getWidth() - parent.getPaddingRight();

        final int childCount = parent.getChildCount();
        for (int i = 0; i < childCount; i++) {
            final View child = parent.getChildAt(i);
            final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child
                    .getLayoutParams();
            final int top = child.getBottom() + params.bottomMargin;
            final int bottom = top + dividerSize;
            mDivider.setBounds(left, top, right, bottom);
            mDivider.draw(c);
        }
    }
}