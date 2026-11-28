package com.example.calmconnect.service;

import com.example.calmconnect.dto.Helpline;

import java.util.List;

/**
 * The helpline list, in one place. The chatbot uses it for crisis replies and the
 * pages load it from /api/helplines. Check these numbers now and then, they can change.
 */
public final class Helplines {

    public static final List<Helpline> ALL = List.of(
            new Helpline("Tele-MANAS (Government of India)", "14416",
                    "Free and confidential mental health support in many languages. Also reachable on 1-800-891-4416.",
                    "24 hours, every day"),
            new Helpline("iCall (TISS)", "9152987821",
                    "Free counselling over the phone from trained counsellors. See icallhelpline.org for the latest timings.",
                    "Monday to Saturday"),
            new Helpline("Emergency services", "112",
                    "If you or someone else is in immediate danger.",
                    "24 hours, every day"));

    private Helplines() {}
}
