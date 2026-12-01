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

        int row = topRow;
        int column = 0;
        SourceRow current = inspectRow(emulator, row);

        for (float top = 0;
                top + rowHeight <= viewHeight;
                top += rowHeight) {

            float bottom = top + rowHeight;

            float left = Math.max(0f,
                    geometry.left(top, bottom)) + cellWidth;

            float right = Math.min(viewWidth,
                    geometry.right(top, bottom)) - cellWidth;

            int capacity = (int) Math.floor(
                    (right - left) / cellWidth);

            if (capacity < 2) continue;

            int used = Math.max(1, current.used);

            int end = Math.min(used, column + capacity);

            while (end > column
                    && !current.boundaries[end]) {
                end--;
            }

            if (end <= column) continue;

            int saved = canvas.save();

            canvas.clipRect(
                    left, top,
                    left + (end - column) * cellWidth,
                    bottom);

            canvas.translate(
                    left - column * cellWidth, 0f);

            renderer.renderSingleRow(
                    emulator, canvas, row, bottom);

            canvas.restoreToCount(saved);

            column = end;

            if (column >= used) {
                row++;

                if (row >= endRow) return true;

                current = inspectRow(emulator, row);
                column = 0;
            }
        }

        return true;
    }
}
