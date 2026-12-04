package net.lanternmc.avmwandmod.staff;

/**
 * Client-only presentation hook. The dedicated server keeps the no-op implementation.
 */
public interface StaffFeedback {
    StaffFeedback NONE = beat -> {
    };

    void play(StaffBeat beat);
}
