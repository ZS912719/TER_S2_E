package com.pacman.engine.ai.social;

import java.util.ArrayList;
import java.util.List;

public class SocialBoard {
    private final List<SocialSignal> signals = new ArrayList<>();

    public void emit(SocialSignal signal) {
        signals.add(signal);
    }

    public List<SocialSignal> getSignals() {
        return List.copyOf(signals);
    }

    public void update(float delta) {
        List<SocialSignal> updated = new ArrayList<>();

        for (SocialSignal signal : signals) {
            SocialSignal next = signal.tick(delta);
            if (next.isAlive()) {
                updated.add(next);
            }
        }

        signals.clear();
        signals.addAll(updated);
    }

    public void clear() {
        signals.clear();
    }
}