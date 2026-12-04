package net.lanternmc.avmwandmod.staff;

public final class StaffFeedbackBus {
    private static StaffFeedback client = StaffFeedback.NONE;

    private StaffFeedbackBus() {
    }

    public static void setClient(StaffFeedback feedback) {
        client = feedback == null ? StaffFeedback.NONE : feedback;
    }

    public static void play(StaffBeat beat) {
        client.play(beat);
    }
}
