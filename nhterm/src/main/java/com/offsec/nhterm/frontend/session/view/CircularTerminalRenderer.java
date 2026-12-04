package com.offsec.nhterm.frontend.session.view;

import android.graphics.Canvas;

import com.offsec.nhterm.backend.TerminalEmulator;
import com.offsec.nhterm.backend.TerminalRow;
import com.offsec.nhterm.backend.TerminalBuffer;
import com.offsec.nhterm.backend.TextStyle;
import com.offsec.nhterm.backend.WcWidth;

final class CircularTerminalRenderer {

    private static final class SourceRow {

        final int row;
        final boolean[] boundaries;
        int used;

        SourceRow(int row, int columns) {
            this.row = row;
            boundaries = new boolean[columns + 1];
            boundaries[0] = true;
        }
    }

    private SourceRow inspectRow(
            TerminalEmulator emulator, int row) {

        int columns = emulator.mColumns;
        SourceRow result = new SourceRow(row, columns);

        TerminalBuffer screen = emulator.getScreen();

        TerminalRow line = screen.allocateFullLineIfNecessary(
                screen.externalToInternalRow(row));

        char[] text = line.mText;
        int limit = Math.min(text.length, line.getSpaceUsed());

        int column = 0;
        int index = 0;

        while (column < columns && index < limit) {

            int cp = Character.codePointAt(text, index, limit);
            int width = WcWidth.width(cp);

            index += Character.charCount(cp);

            if (width <= 0) continue;

            int next = Math.min(columns, column + width);

            if (cp != 32) {
                result.used = next;
            }

            result.boundaries[next] = true;
            column = next;
        }

        while (column < columns) {
            result.boundaries[++column] = true;
        }

        for (int c = 0; c < columns; c++) {
            long style = line.getStyle(c);

            if (TextStyle.decodeBackColor(style)
                    != TextStyle.COLOR_INDEX_BACKGROUND
                    || (TextStyle.decodeEffect(style)
                    & TextStyle.CHARACTER_ATTRIBUTE_INVERSE) != 0) {

                result.used = Math.max(result.used, c + 1);
            }
        }

        if (row == emulator.getCursorRow()) {
            result.used = Math.max(
                    result.used, emulator.getCursorCol() + 1);
        }

        result.used = Math.min(columns, result.used);

        while (result.used < columns
                && !result.boundaries[result.used]) {
            result.used++;
        }

        return result;
    }

    boolean render(
            TerminalEmulator emulator,
            TerminalRenderer renderer,
            Canvas canvas,
            int topRow,
            int viewWidth,
            int viewHeight,
            CircularTerminalGeometry geometry) {

        final float cellWidth = renderer.mFontWidth;
        final int rowHeight = renderer.mFontLineSpacing;

        if (cellWidth <= 0 || rowHeight <= 0) return false;

        int endRow = topRow + emulator.mRows;

        while (topRow == 0 && endRow > topRow + 1
                && inspectRow(emulator, endRow - 1).used == 0) {
            endRow--;
        }

        java.util.ArrayList<VisualSlot> slots =
                new java.util.ArrayList<>();

        for (int top = 0;
                top + rowHeight <= viewHeight;
                top += rowHeight) {

            float bottom = top + rowHeight;

            float left = Math.max(0f,
                    geometry.left(top, bottom)) + cellWidth;

            float right = Math.min(viewWidth,
                    geometry.right(top, bottom)) - cellWidth;

            int capacity = (int) Math.floor(
                    (right - left) / cellWidth);

            if (capacity >= 2) {
                slots.add(new VisualSlot(
                        top, bottom, left, capacity));
            }
        }

        java.util.ArrayList<VisualSlice> slices =
                new java.util.ArrayList<>();

        int row = topRow;
        int column = 0;
        SourceRow current = inspectRow(emulator, row);

        // Preserve the original forward layout when it fits.
        for (VisualSlot slot : slots) {

            int used = Math.max(1, current.used);
            int end = Math.min(used, column + slot.capacity);

            while (end > column
                    && !current.boundaries[end]) {
                end--;
            }

            if (end <= column) continue;

            slices.add(new VisualSlice(
                    slot, row, column, end));

            column = end;

            if (column >= used) {
                row++;

                if (row >= endRow) break;

                current = inspectRow(emulator, row);
                column = 0;
            }
        }

        // Overflow while following live output:
        // reserve visible space for the newest content first.
        if (topRow == 0 && row < endRow) {

            slices.clear();

            row = endRow - 1;
            current = inspectRow(emulator, row);
            column = Math.max(1, current.used);

            for (int i = slots.size() - 1; i >= 0; i--) {

                VisualSlot slot = slots.get(i);

                int start = Math.max(
                        0, column - slot.capacity);

                while (start < column
                        && !current.boundaries[start]) {
                    start++;
                }

                if (start >= column) continue;

                slices.add(new VisualSlice(
                        slot, row, start, column));

                column = start;

                if (column == 0) {
                    row--;

                    if (row < topRow) break;

                    current = inspectRow(emulator, row);
                    column = Math.max(1, current.used);
                }
            }

            java.util.Collections.reverse(slices);
        }

        // Never draw outside the terminal viewport.
        int viewportSave = canvas.save();
        canvas.clipRect(0, 0, viewWidth, viewHeight);

        for (VisualSlice slice : slices) {

            VisualSlot slot = slice.slot;

            int saved = canvas.save();

            canvas.clipRect(
                    slot.left, slot.top,
                    slot.left
                            + (slice.end - slice.start) * cellWidth,
                    slot.bottom);

            canvas.translate(
                    slot.left - slice.start * cellWidth, 0f);

            renderer.renderSingleRow(
                    emulator, canvas, slice.row, slot.bottom);

            canvas.restoreToCount(saved);
        }

        canvas.restoreToCount(viewportSave);

        return true;
    }

    private static final class VisualSlot {

        final float top;
        final float bottom;
        final float left;
        final int capacity;

        VisualSlot(float top, float bottom,
                   float left, int capacity) {
            this.top = top;
            this.bottom = bottom;
            this.left = left;
            this.capacity = capacity;
        }
    }

    private static final class VisualSlice {

        final VisualSlot slot;
        final int row;
        final int start;
        final int end;

        VisualSlice(VisualSlot slot, int row,
                    int start, int end) {
            this.slot = slot;
            this.row = row;
            this.start = start;
            this.end = end;
        }
    }
}
