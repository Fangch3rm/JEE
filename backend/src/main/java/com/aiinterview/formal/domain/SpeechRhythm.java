package com.aiinterview.formal.domain;

import java.util.List;

/**
 * Explainable measurements calculated from a single submitted answer recording.
 * These values describe recorded speech activity only; they do not infer emotion,
 * confidence, accent, or any other personal characteristic.
 */
public record SpeechRhythm(boolean available, long questionToSpeechMs, long recordingMs,
                           long effectiveSpeechMs, long silenceMs, List<Pause> longPauses,
                           int fillerCount, int score, String suggestion) {
    public SpeechRhythm {
        longPauses = longPauses == null ? List.of() : List.copyOf(longPauses);
    }

    public record Pause(long startMs, long endMs) {
        public long durationMs() {
            return Math.max(0, endMs - startMs);
        }
    }

    public static SpeechRhythm unavailable() {
        return new SpeechRhythm(false, 0, 0, 0, 0, List.of(), 0, 0,
                "当前录音格式未生成节奏分析，不影响原有内容评分。");
    }
}
