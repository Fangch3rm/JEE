package com.aiinterview.voice.integration.isi;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FfmpegPcmConverterTest {
    @Test
    void readsStandardPcmWavWithoutStartingFfmpeg() {
        byte[] pcm = {1, 2, 3, 4};
        var converter = new FfmpegPcmConverter("ffmpeg-that-does-not-exist");

        byte[] result = converter.convert(new ByteArrayResource(wav(pcm)), "audio/wav");

        assertThat(result).containsExactly(pcm);
    }

    @Test
    void rejectsTruncatedWavChunks() {
        byte[] wav = wav(new byte[] {1, 2});
        ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN).putInt(40, 12);

        assertThatThrownBy(() -> new FfmpegPcmConverter("unused")
                .convert(new ByteArrayResource(wav), "audio/wav"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("WAV 录音数据不完整");
    }

    private static byte[] wav(byte[] pcm) {
        ByteBuffer wav = ByteBuffer.allocate(44 + pcm.length).order(ByteOrder.LITTLE_ENDIAN);
        text(wav, "RIFF");
        wav.putInt(36 + pcm.length);
        text(wav, "WAVE");
        text(wav, "fmt ");
        wav.putInt(16);
        wav.putShort((short) 1);
        wav.putShort((short) 1);
        wav.putInt(FfmpegPcmConverter.RATE);
        wav.putInt(FfmpegPcmConverter.RATE * 2);
        wav.putShort((short) 2);
        wav.putShort((short) 16);
        text(wav, "data");
        wav.putInt(pcm.length);
        wav.put(pcm);
        return wav.array();
    }

    private static void text(ByteBuffer target, String value) {
        target.put(value.getBytes(StandardCharsets.US_ASCII));
    }
}
