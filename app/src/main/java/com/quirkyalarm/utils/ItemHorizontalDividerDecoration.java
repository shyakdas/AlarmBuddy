package com.quirkyalarm.utils;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class ItemHorizontalDividerDecoration extends RecyclerView.ItemDecoration {

    private final int dividerSize;

    public ItemHorizontalDividerDecoration(int mVerticalSpaceHeight) {
        this.dividerSize = mVerticalSpaceHeight;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        if (parent.getChildAdapterPosition(view) != parent.getAdapter().getItemCount() - 1) {
            outRect.right = dividerSize;
        }
    }
}