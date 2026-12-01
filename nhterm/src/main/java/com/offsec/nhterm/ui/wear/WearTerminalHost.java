package com.offsec.nhterm.ui.wear;

import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.offsec.nhterm.frontend.session.view.TerminalView;

public final class WearTerminalHost
        implements WearKeyboardPanel.Host {

    public interface ActiveTerminal {
        TerminalView getTerminalView();
    }

    private final ActiveTerminal activeTerminal;
    private final Runnable hideAction;

    public WearTerminalHost(
        ActiveTerminal activeTerminal,
        Runnable hideAction
    ) {
        this.activeTerminal = activeTerminal;
        this.hideAction = hideAction;
    }

    @Override
    public InputConnection getInputConnection() {

        TerminalView terminal =
            activeTerminal.getTerminalView();

        if (terminal == null) return null;

        if (terminal.getCurrentSession() == null) {
            return null;
        }

        if (terminal.getCurrentSession()
                .getEmulator() == null) {
            return null;
        }

        return terminal.onCreateInputConnection(
            new EditorInfo()
        );
    }

    @Override
    public void hideKeyboard() {
        hideAction.run();
    }
}
