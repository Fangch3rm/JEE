package com.aiinterview.voice.integration.isi;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FfmpegPcmConverterTest {
    @TempDir
    Path tempDir;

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

    @Test
    void convertsInMemoryByteArrayResourceViaTemporaryFileAndCleansUp() throws Exception {
        Path logFile = tempDir.resolve("ffmpeg.log");
        Path fakeFfmpeg = createFakeFfmpeg(tempDir, logFile, false);
        byte[] wav = sampleWav((byte) 0x2a, (byte) 0x55);

        byte[] pcm = new FfmpegPcmConverter(fakeFfmpeg.toString(), 60)
                .convert(new ByteArrayResource(wav), "audio/wav");

        assertThat(pcm).isEqualTo(wav);
        List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
        assertThat(lines).hasSize(1);
        String[] parts = lines.get(0).trim().split("\\|", 2);
        assertThat(parts).hasSize(2);
        assertThat(parts[0]).isEqualTo("wav");
        assertThat(Files.exists(Path.of(parts[1]))).isFalse();
    }

    @Test
    void acceptsAudioXWavAndMediaTypeParametersForInMemoryAudio() throws Exception {
        Path logFile = tempDir.resolve("ffmpeg-xwav.log");
        Path fakeFfmpeg = createFakeFfmpeg(tempDir, logFile, false);
        byte[] wav = sampleWav((byte) 0x10, (byte) 0x20);

        byte[] pcm = new FfmpegPcmConverter(fakeFfmpeg.toString(), 60)
                .convert(new ByteArrayResource(wav), "audio/x-wav; codecs=1");

        assertThat(pcm).isEqualTo(wav);
        String[] parts = Files.readAllLines(logFile, StandardCharsets.UTF_8).get(0).trim().split("\\|", 2);
        assertThat(parts[0]).isEqualTo("wav");
        assertThat(Files.exists(Path.of(parts[1]))).isFalse();
    }

    @Test
    void usesOriginalFilePathDirectlyForFileSystemResourceWithoutDeletingIt() throws Exception {
        Path logFile = tempDir.resolve("ffmpeg-file.log");
        Path fakeFfmpeg = createFakeFfmpeg(tempDir, logFile, false);
        Path source = tempDir.resolve("recording.wav");
        byte[] wav = sampleWav((byte) 0x33, (byte) 0x44);
        Files.write(source, wav);

        byte[] pcm = new FfmpegPcmConverter(fakeFfmpeg.toString(), 60)
                .convert(new FileSystemResource(source), "audio/wav");

        assertThat(pcm).isEqualTo(wav);
        String[] parts = Files.readAllLines(logFile, StandardCharsets.UTF_8).get(0).trim().split("\\|", 2);
        assertThat(parts[0]).isEqualTo("wav");
        assertThat(Path.of(parts[1])).isEqualTo(source.toAbsolutePath());
        assertThat(Files.exists(source)).isTrue();
    }

    @Test
    void deletesTemporaryInputFileEvenWhenFfmpegFails() throws Exception {
        Path logFile = tempDir.resolve("ffmpeg-fail.log");
        Path fakeFfmpeg = createFakeFfmpeg(tempDir, logFile, true);
        byte[] wav = sampleWav((byte) 0x01, (byte) 0x02);

        assertThatThrownBy(() -> new FfmpegPcmConverter(fakeFfmpeg.toString(), 60)
                .convert(new ByteArrayResource(wav), "audio/wav"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(error -> assertThat(((ResponseStatusException) error).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));

        String[] parts = Files.readAllLines(logFile, StandardCharsets.UTF_8).get(0).trim().split("\\|", 2);
        assertThat(parts[0]).isEqualTo("wav");
        assertThat(Files.exists(Path.of(parts[1]))).isFalse();
    }

    static Path createFakeFfmpeg(Path dir, Path logFile, boolean fail) throws IOException {
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        String logPath = logFile.toAbsolutePath().toString();
        if (windows) {
            Path script = dir.resolve(fail ? "fake-ffmpeg-fail.cmd" : "fake-ffmpeg.cmd");
            String body = """
                    @echo off
                    setlocal
                    set "DEMUXER="
                    set "INPUT="
                    set "OUTPUT="
                    :loop
                    if "%%~1"=="" goto done
                    if "%%~1"=="-f" goto flag_f
                    if "%%~1"=="-i" goto flag_i
                    set "OUTPUT=%%~1"
                    shift
                    goto loop
                    :flag_f
                    if not defined DEMUXER set "DEMUXER=%%~2"
                    shift
                    shift
                    goto loop
                    :flag_i
                    set "INPUT=%%~2"
                    shift
                    shift
                    goto loop
                    :done
                    if not exist "%%INPUT%%" exit /b 2
                    >> "%s" echo %%DEMUXER%%^|%%INPUT%%
                    %s
                    """.formatted(logPath, fail ? "exit /b 1" : "copy /y /b \"%INPUT%\" \"%OUTPUT%\" >nul\r\nexit /b %ERRORLEVEL%");
            Files.writeString(script, body.replace("\n", "\r\n"), StandardCharsets.UTF_8);
            return script.toAbsolutePath();
        }
        Path script = dir.resolve(fail ? "fake-ffmpeg-fail.sh" : "fake-ffmpeg.sh");
        String body = """
                #!/bin/sh
                demuxer=""
                input=""
                output=""
                while [ "$#" -gt 0 ]; do
                  if [ "$1" = "-f" ] && [ -z "$demuxer" ]; then
                    demuxer="$2"
                    shift 2
                  elif [ "$1" = "-i" ]; then
                    input="$2"
                    shift 2
                  else
                    output="$1"
                    shift
                  fi
                done
                [ -f "$input" ] || exit 2
                printf '%%s|%%s\\n' "$demuxer" "$input" >> "%s"
                %s
                """.formatted(logPath, fail ? "exit 1" : "cp \"$input\" \"$output\"");
        Files.writeString(script, body, StandardCharsets.UTF_8);
        script.toFile().setExecutable(true);
        return script.toAbsolutePath();
    }

    static byte[] sampleWav(byte low, byte high) {
        return sampleWav(44100, low, high);
    }

    static byte[] sampleWav(int sampleRate, byte low, byte high) {
        int sampleCount = 160;
        int dataSize = sampleCount * 2;
        ByteBuffer header = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN);
        header.put("RIFF".getBytes(StandardCharsets.US_ASCII));
        header.putInt(36 + dataSize);
        header.put("WAVE".getBytes(StandardCharsets.US_ASCII));
        header.put("fmt ".getBytes(StandardCharsets.US_ASCII));
        header.putInt(16);
        header.putShort((short) 1);
        header.putShort((short) 1);
        header.putInt(sampleRate);
        header.putInt(sampleRate * 2);
        header.putShort((short) 2);
        header.putShort((short) 16);
        header.put("data".getBytes(StandardCharsets.US_ASCII));
        header.putInt(dataSize);
        for (int i = 0; i < sampleCount; i++) {
            header.put(low);
            header.put(high);
        }
        return header.array();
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
