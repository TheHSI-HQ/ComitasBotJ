package cloud.thehsi.ComitasBotJ.Discord.Voice;

import net.dv8tion.jda.api.entities.User;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.List;

import static cloud.thehsi.ComitasBotJ.Discord.Voice.InternalRecordingTest.frame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VoiceMixerTest {
    private static final int FRAME = InternalAudioSource.FRAME_BYTES;

    private static byte[] sample(short value) {
        byte[] frame = new byte[FRAME];
        for (int i = 0; i < FRAME; i += 2) {
            frame[i] = (byte) (value >> 8);
            frame[i + 1] = (byte) value;
        }
        return frame;
    }

    private static User user(long id) {
        return (User) Proxy.newProxyInstance(User.class.getClassLoader(), new Class<?>[]{User.class}, (proxy, method, args) ->
                switch (method.getName()) {
                    case "getIdLong" -> id;
                    case "getName" -> "user" + id;
                    case "hashCode" -> Long.hashCode(id);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    void burstsPlayOutWithoutGaps() {
        VoiceMixer mixer = new VoiceMixer();
        InternalRecording recording = new InternalRecording(user(1), Duration.ofMinutes(1), null);
        List<InternalRecording> recordings = List.of(recording);

        // Five frames arrive in two bursts, with ticks between them
        mixer.receive(1, frame((byte) 1));
        mixer.receive(1, frame((byte) 2));
        mixer.tick(recordings);                  // buffering, 2 of 3 frames
        mixer.receive(1, frame((byte) 3));
        mixer.tick(recordings);                  // 1
        mixer.receive(1, frame((byte) 4));
        mixer.receive(1, frame((byte) 5));
        for (int i = 0; i < 4; i++) mixer.tick(recordings); // 2 3 4 5

        byte[] pcm = recording.toPcm();
        assertEquals(6 * FRAME, pcm.length);
        assertEquals(0, pcm[0]);                 // the jitter buffer filling up
        for (int i = 1; i <= 5; i++)
            assertEquals(i, pcm[i * FRAME], "frame " + i);
    }

    @Test
    void silenceKeepsTheRecordingGoing() {
        VoiceMixer mixer = new VoiceMixer();
        InternalRecording channel = new InternalRecording(null, Duration.ofMillis(200), null);

        // Nobody speaks, the recording still ends after its duration
        for (int i = 0; i < 20; i++) mixer.tick(List.of(channel));

        assertFalse(channel.isRecording());
        assertEquals(10 * FRAME, channel.toPcm().length);
    }

    @Test
    void userRecordingsOnlyGetTheirUser() {
        VoiceMixer mixer = new VoiceMixer();
        InternalRecording one = new InternalRecording(user(1), Duration.ofMinutes(1), null);
        InternalRecording two = new InternalRecording(user(2), Duration.ofMinutes(1), null);

        for (int i = 0; i < 3; i++) mixer.receive(1, frame((byte) 7));
        mixer.tick(List.of(one, two));

        assertEquals(7, one.toPcm()[0]);
        assertEquals(0, two.toPcm()[0]);
    }

    @Test
    void channelRecordingsMixEveryone() {
        VoiceMixer mixer = new VoiceMixer();
        InternalRecording channel = new InternalRecording(null, Duration.ofMinutes(1), null);

        for (int i = 0; i < 3; i++) {
            mixer.receive(1, sample((short) 1000));
            mixer.receive(2, sample((short) 2000));
        }
        mixer.tick(List.of(channel));

        byte[] pcm = channel.toPcm();
        assertEquals(3000, (short) ((pcm[0] << 8) | (pcm[1] & 0xFF)));
    }

    @Test
    void mixingClips() {
        byte[] mixed = VoiceMixer.mix(List.of(sample(Short.MAX_VALUE), sample((short) 1000)));
        assertEquals(Short.MAX_VALUE, (short) ((mixed[0] << 8) | (mixed[1] & 0xFF)));
    }
}
