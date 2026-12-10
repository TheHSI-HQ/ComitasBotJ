package cloud.thehsi.ComitasBotJ.Discord.Channel;

import cloud.thehsi.ComitasBotJ.API.Discord.Channel.StageChannel;
import cloud.thehsi.ComitasBotJ.API.Discord.Exceptions.MemberNotInVoiceException;
import cloud.thehsi.ComitasBotJ.API.Discord.Stage.StageInstance;
import cloud.thehsi.ComitasBotJ.API.Discord.User.Member;
import cloud.thehsi.ComitasBotJ.App.DebugLogging;
import cloud.thehsi.ComitasBotJ.Discord.Stage.InternalStageInstance;
import cloud.thehsi.ComitasBotJ.Discord.User.InternalMember;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class InternalStageChannel extends InternalVoiceChannel implements StageChannel {
    @NotNull
    public final net.dv8tion.jda.api.entities.channel.concrete.StageChannel stageChannel;

    public InternalStageChannel(@NotNull net.dv8tion.jda.api.entities.channel.concrete.StageChannel channel) {
        super(channel);
        this.stageChannel = channel;
    }

    @Override
    public @Nullable StageInstance getStageInstance() {
        DebugLogging.action();
        net.dv8tion.jda.api.entities.StageInstance instance = stageChannel.getStageInstance();
        return instance == null ? null : new InternalStageInstance(instance);
    }

    @Override
    public @NotNull StageInstance startStage(@NotNull String topic) {
        DebugLogging.action(topic);
        if (stageChannel.getStageInstance() != null)
            throw new IllegalStateException("The stage is live already");
        return new InternalStageInstance(stageChannel.createStageInstance(topic).complete());
    }

    @Override
    public @NotNull List<Member> getSpeakers() {
        DebugLogging.action();
        return stageChannel.getMembers().stream()
                .filter(member -> member.getVoiceState() != null && !member.getVoiceState().isSuppressed())
                .map(member -> (Member) new InternalMember(member))
                .toList();
    }

    @Override
    public @NotNull List<Member> getAudience() {
        DebugLogging.action();
        return stageChannel.getMembers().stream()
                .filter(member -> member.getVoiceState() == null || member.getVoiceState().isSuppressed())
                .map(member -> (Member) new InternalMember(member))
                .toList();
    }

    @Override
    public @NotNull List<Member> getRequestsToSpeak() {
        DebugLogging.action();
        return stageChannel.getMembers().stream()
                .map(net.dv8tion.jda.api.entities.Member::getVoiceState)
                .filter(Objects::nonNull)
                .filter(state -> state.getRequestToSpeakTimestamp() != null)
                .sorted(Comparator.comparing(GuildVoiceState::getRequestToSpeakTimestamp, Comparator.nullsLast(OffsetDateTime::compareTo)))
                .map(state -> (Member) new InternalMember(state.getMember()))
                .toList();
    }

    @Override
    public void approveSpeaker(@NotNull Member member) {
        DebugLogging.action(member);
        GuildVoiceState state = voiceStateIn(member);
        if (state.getRequestToSpeakTimestamp() != null) state.approveSpeaker().complete();
        else state.inviteSpeaker().complete();
    }

    @Override
    public void moveToAudience(@NotNull Member member) {
        DebugLogging.action(member);
        voiceStateIn(member).declineSpeaker().complete();
    }

    @Override
    public void requestToSpeak() {
        DebugLogging.action();
        stageChannel.requestToSpeak().complete();
    }

    @Override
    public void cancelRequestToSpeak() {
        DebugLogging.action();
        stageChannel.cancelRequestToSpeak().complete();
    }

    @NotNull
    private GuildVoiceState voiceStateIn(@NotNull Member member) {
        if (!(member instanceof InternalMember internal))
            throw new IllegalArgumentException("Member was not created by Comitas");
        net.dv8tion.jda.api.entities.Member current = stageChannel.getGuild().getMemberById(internal.member.getIdLong());
        GuildVoiceState state = current == null ? null : current.getVoiceState();
        if (state == null || state.getChannel() == null || state.getChannel().getIdLong() != stageChannel.getIdLong())
            throw new MemberNotInVoiceException(internal.member.getUser().getName() + " isn't connected to " + stageChannel.getName());
        return state;
    }
}
