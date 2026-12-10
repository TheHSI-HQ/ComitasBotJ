package cloud.thehsi.ComitasBotJ.Discord.Voice;

import cloud.thehsi.ComitasBotJ.API.Discord.Voice.UnsupportedAudioFormatException;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InternalAudioSourceTest {
    static byte[] wav(byte[] samples, AudioFormat format) throws IOException {
        AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(samples), format, samples.length / format.getFrameSize());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        AudioSystem.write(stream, AudioFileFormat.Type.WAVE, out);
        return out.toByteArray();
    }

    /**
     * A minimal Ogg Opus stream, one page per packet (the CRC isn't checked)
     */
    static byte[] ogg(List<byte[]> audioPackets) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] head = ByteBuffer.allocate(19).order(ByteOrder.LITTLE_ENDIAN)
                .put("OpusHead".getBytes(StandardCharsets.US_ASCII)).put((byte) 1).put((byte) 2)
                .putShort((short) 312).putInt(48_000).putShort((short) 0).put((byte) 0).array();
        page(out, head, 0, 0);
        page(out, "OpusTags\0\0\0\0\0\0\0\0".getBytes(StandardCharsets.US_ASCII), 0, 1);
        long granule = 312;
        for (int i = 0; i < audioPackets.size(); i++) {
            granule += 960;
            page(out, audioPackets.get(i), granule, i + 2);
        }
        return out.toByteArray();
    }

    private static void page(ByteArrayOutputStream out, byte[] packet, long granule, int sequence) {
        ByteBuffer header = ByteBuffer.allocate(27).order(ByteOrder.LITTLE_ENDIAN)
                .put("OggS".getBytes(StandardCharsets.US_ASCII)).put((byte) 0).put((byte) 0)
                .putLong(granule).putInt(1).putInt(sequence).putInt(0).put((byte) 1);
        out.writeBytes(header.array());
        out.write(packet.length); // a single lacing value, packets are shorter than 255 bytes
        out.writeBytes(packet);
    }

    @Test
    void convertsMonoWavToStereo48k() throws IOException {
        // 1 second of 16 kHz mono, a constant value is easy to check after the conversion
        byte[] samples = new byte[16_000 * 2];
        for (int i = 0; i < samples.length; i += 2) {
            samples[i] = 0x12;
            samples[i + 1] = 0x34;
        }
        byte[] wav = wav(samples, new AudioFormat(16_000, 16, 1, true, true));

        InternalAudioSource source = InternalAudioSource.decode("tone.wav", wav);

        assertFalse(source.isOpus());
        assertEquals("WAVE", source.getFormat());
        assertEquals(Duration.ofSeconds(1), source.getDuration());
        assertEquals(50, source.frameCount());

        byte[] frame = source.frame(10);
        assertEquals(InternalAudioSource.FRAME_BYTES, frame.length);
        // Both channels carry the mono sample, big endian
        assertArrayEquals(new byte[]{0x12, 0x34, 0x12, 0x34}, new byte[]{frame[0], frame[1], frame[2], frame[3]});
    }

    @Test
    void convertsLittleEndianStereoWithoutResampling() throws IOException {
        byte[] samples = new byte[48_000 / 50 * 4];
        for (int i = 0; i < samples.length; i += 4) {
            samples[i] = 0x01;     // left, little endian 0x0201
            samples[i + 1] = 0x02;
            samples[i + 2] = 0x03; // right, little endian 0x0403
            samples[i + 3] = 0x04;
        }
        InternalAudioSource source = InternalAudioSource.decode("stereo.wav", wav(samples, new AudioFormat(48_000, 16, 2, true, false)));

        assertEquals(1, source.frameCount());
        byte[] frame = source.frame(0);
        assertArrayEquals(new byte[]{0x02, 0x01, 0x04, 0x03}, new byte[]{frame[0], frame[1], frame[2], frame[3]});
    }

    @Test
    void padsTheLastFrameWithSilence() throws IOException {
        // 30 ms, one and a half frames
        byte[] samples = new byte[48_000 * 4 * 30 / 1000];
        java.util.Arrays.fill(samples, (byte) 1);
        InternalAudioSource source = InternalAudioSource.decode("short.wav", wav(samples, new AudioFormat(48_000, 16, 2, true, true)));

        assertEquals(2, source.frameCount());
        byte[] last = source.frame(1);
        assertEquals(1, last[0]);
        assertEquals(0, last[last.length - 1]);
    }

    @Test
    void passesOggOpusThrough() {
        byte[] packet = {0x08, 1, 2, 3}; // TOC: config 1 (20 ms), one frame
        InternalAudioSource source = InternalAudioSource.decode("voice.ogg", ogg(List.of(packet, packet, packet)));

        assertTrue(source.isOpus());
        assertEquals(3, source.frameCount());
        assertEquals(Duration.ofMillis(60), source.getDuration());
        assertArrayEquals(packet, source.frame(2));
    }

    @Test
    void rejectsOpusFramesOtherThan20ms() {
        byte[] packet = {0x18, 1, 2, 3}; // TOC: config 3 (60 ms)
        UnsupportedAudioFormatException e = assertThrows(UnsupportedAudioFormatException.class,
                () -> InternalAudioSource.decode("long.ogg", ogg(List.of(packet))));
        assertTrue(e.getMessage().contains("20 ms"), e.getMessage());
    }

    @Test
    void rejectsUnknownFormats() {
        assertThrows(UnsupportedAudioFormatException.class,
                () -> InternalAudioSource.decode("song.mp3", "ID3 not really an mp3".getBytes(StandardCharsets.US_ASCII)));
    }
}
