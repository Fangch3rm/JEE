package com.aiinterview.voice.integration.isi;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static com.aiinterview.common.web.ApiErrors.invalid;

final class FfmpegPcmConverter {
    static final int RATE = 16000;
    private static final Map<String, String> DEMUXERS = Map.of(
            "audio/webm", "matroska",
            "audio/ogg", "ogg",
            "audio/mp4", "mov",
            "audio/wav", "wav",
            "audio/x-wav", "wav");

    private final String executable;
    private final int maxSeconds;

    FfmpegPcmConverter(String executable) {
        this(executable, 60);
    }

    FfmpegPcmConverter(String executable, int maxSeconds) {
        this.executable = executable;
        this.maxSeconds = maxSeconds;
    }

    byte[] convert(Resource recording, String mediaType) {
        if (recording == null) throw invalid("请先上传录音");
        String normalizedType = mediaType == null ? "" : mediaType.split(";", 2)[0].strip().toLowerCase(Locale.ROOT);
        String demuxer = DEMUXERS.get(normalizedType);
        if (demuxer == null) throw invalid("这段录音的格式不支持转写");
        if ("audio/wav".equals(normalizedType) || "audio/x-wav".equals(normalizedType)) {
            byte[] directPcm = readStandardPcmWav(recording);
            if (directPcm != null) return directPcm;
        }
        Path tempInput = null;
        Path pcm = null;
        Process child = null;
        try {
            Path input;
            if (recording.isFile()) {
                input = recording.getFile().toPath().toAbsolutePath();
            } else {
                tempInput = Files.createTempFile("training-asr-input-", ".audio");
                try (InputStream stream = recording.getInputStream()) {
                    Files.copy(stream, tempInput, StandardCopyOption.REPLACE_EXISTING);
                }
                input = tempInput.toAbsolutePath();
            }
            pcm = Files.createTempFile("training-asr-", ".pcm");
            try {
                // Decode one extra second to detect overlong recordings without sending partial answers.
                child = new ProcessBuilder(executable, "-nostdin", "-loglevel", "error", "-y",
                        "-protocol_whitelist", "file", "-f", demuxer, "-i", input.toString(),
                        "-map", "0:a:0", "-t", Integer.toString(maxSeconds + 1), "-ac", "1", "-ar", Integer.toString(RATE),
                        "-c:a", "pcm_s16le", "-f", "s16le", pcm.toString())
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            } catch (IOException error) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "无法启动 FFmpeg，请检查 TRAINING_FFMPEG_PATH 或系统 PATH");
            }
            if (!child.waitFor(15, TimeUnit.SECONDS)) {
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "录音转换超时，可用原录音重试");
            }
            long size = Files.size(pcm);
            if (child.exitValue() != 0 || size < 2) throw invalid("无法解码录音，请重新录音或手动填写");
            if (size > RATE * 2L * maxSeconds) {
                throw invalid("当前转写最多支持 " + maxSeconds + " 秒，原录音仍可回放，请缩短录音或手动填写");
            }
            return Files.readAllBytes(pcm);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "录音转换已中断，可用原录音重试");
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "录音转换文件读取或写入失败");
        } finally {
            if (child != null && child.isAlive()) {
                child.destroyForcibly();
                try {
                    child.waitFor(2, TimeUnit.SECONDS);
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                }
            }
            deleteTemp(tempInput);
            deleteTemp(pcm);
        }
    }

    private static void deleteTemp(Path file) {
        if (file == null) return;
        try {
            Files.deleteIfExists(file);
        } catch (IOException error) {
            LoggerFactory.getLogger(FfmpegPcmConverter.class).warn("Failed to remove temporary ASR audio");
        }
    }

    private byte[] readStandardPcmWav(Resource recording) {
        try (var input = recording.getInputStream()) {
            byte[] wav = input.readAllBytes();
            if (wav.length < 44 || !ascii(wav, 0, "RIFF") || !ascii(wav, 8, "WAVE")) {
                throw invalid("WAV 录音格式无效");
            }
            ByteBuffer data = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
            int format = -1;
            int channels = -1;
            int sampleRate = -1;
            int bits = -1;
            int pcmOffset = -1;
            int pcmLength = -1;
            int offset = 12;
            while (offset + 8 <= wav.length) {
                int size = (int) Integer.toUnsignedLong(data.getInt(offset + 4));
                long end = (long) offset + 8 + size;
                if (end > wav.length) throw invalid("WAV 录音数据不完整");
                if (ascii(wav, offset, "fmt ")) {
                    if (size < 16) throw invalid("WAV 音频参数无效");
                    format = Short.toUnsignedInt(data.getShort(offset + 8));
                    channels = Short.toUnsignedInt(data.getShort(offset + 10));
                    sampleRate = data.getInt(offset + 12);
                    bits = Short.toUnsignedInt(data.getShort(offset + 22));
                } else if (ascii(wav, offset, "data")) {
                    pcmOffset = offset + 8;
                    pcmLength = size;
                }
                offset = (int) end + (size & 1);
            }
            if (format != 1 || channels != 1 || sampleRate != RATE || bits != 16 || pcmOffset < 0 || pcmLength <= 0) {
                return null;
            }
            if (pcmLength % 2 != 0) throw invalid("WAV PCM 数据长度无效");
            if (pcmLength > RATE * 2L * maxSeconds) {
                throw invalid("当前转写最多支持 " + maxSeconds + " 秒，原录音仍可回放，请缩短录音或手动填写");
            }
            return Arrays.copyOfRange(wav, pcmOffset, pcmOffset + pcmLength);
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "WAV 录音读取失败");
        }
    }

    private static boolean ascii(byte[] input, int offset, String value) {
        return offset >= 0 && offset + value.length() <= input.length
                && value.equals(new String(input, offset, value.length(), StandardCharsets.US_ASCII));
    }
}
