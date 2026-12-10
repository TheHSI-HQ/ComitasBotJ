package cloud.thehsi.ComitasBotJ.Discord.Voice;

import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class InternalRecordingTest {
    static byte[] frame(byte value) {
        byte[] frame = new byte[InternalAudioSource.FRAME_BYTES];
        Arrays.fill(frame, value);
        return frame;
    }

    @Test
    void stopsAtTheMaximumDuration() {
        InternalRecording recording = new InternalRecording(null, Duration.ofMillis(100), null);

        for (int i = 0; i < 10; i++)
            recording.append(frame((byte) 1));

        assertFalse(recording.isRecording());
        assertEquals(5 * InternalAudioSource.FRAME_BYTES, recording.toPcm().length);
        assertEquals(Duration.ofMillis(100), recording.getDuration());
    }

    @Test
    void ignoresAudioAfterStopping() {
        InternalRecording recording = new InternalRecording(null, Duration.ofMinutes(1), null);
        recording.append(frame((byte) 3));
        recording.stop();
        recording.append(frame((byte) 4));

        assertEquals(InternalAudioSource.FRAME_BYTES, recording.toPcm().length);
    }

    @Test
    void writesAPlayableWav() throws Exception {
        InternalRecording recording = new InternalRecording(null, Duration.ofMinutes(1), null);
        recording.append(frame((byte) 3));

        byte[] wav = recording.toWav();
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new ByteArrayInputStream(wav))) {
            assertEquals(48_000, stream.getFormat().getSampleRate());
            assertEquals(2, stream.getFormat().getChannels());
            assertEquals(InternalAudioSource.FRAME_BYTES / 4, stream.getFrameLength());
        }
        // A recording can be played again
        assertEquals(1, InternalAudioSource.decode("recording.wav", wav).frameCount());
    }
}
