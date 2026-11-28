package com.example.calmconnect.service;

import com.example.calmconnect.dto.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A rule-based chatbot. It works in three steps:
 *   1. Safety first: if the message looks like a crisis, return helplines and nothing else.
 *   2. Otherwise find the first "intent" (anxiety, stress, sadness, ...) whose keywords appear in the message.
 *   3. Reply with one of that intent's supportive messages plus a few wellness tips.
 * It uses no AI service and nothing is stored: chat text never reaches the database.
 */
@Service
public class ChatbotService {

    private record Intent(String name, List<String> keywords, List<String> replies, List<String> tips) {}

    private static final String CRISIS_REPLY =
            "I'm really sorry you are in so much pain, and I'm glad you told me. You deserve support from a real "
          + "person right now, and you don't have to face this alone. Please contact one of these free helplines. "
          + "They are there to listen. If you are in immediate danger, call 112 now. If you can, tell someone you "
          + "trust how you are feeling and ask them to stay with you.";

    private static final List<String> FALLBACK_REPLIES = List.of(
            "Thank you for telling me. Can you share a little more about how you are feeling?",
            "I'm listening. What has been on your mind the most today?",
            "I'd like to understand better. Is it stress, sleep, sadness, or something else?");

    private final CrisisDetector crisisDetector;
    private final List<Intent> intents;

    public ChatbotService(CrisisDetector crisisDetector) {
        this.crisisDetector = crisisDetector;
        this.intents = buildIntents();
    }

    public ChatResponse respond(String message) {
        // Step 1: safety
        if (crisisDetector.isCrisis(message)) {
            return new ChatResponse(CRISIS_REPLY, List.of(), true, Helplines.ALL);
        }

        // Step 2: find the first matching intent (the list order is the priority order)
        String padded = " " + normalize(message) + " ";
        for (Intent intent : intents) {
            if (matches(padded, intent.keywords())) {
                // Step 3: reply + up to 3 random tips
                return new ChatResponse(pick(intent.replies()), pickTips(intent.tips(), 3), false, List.of());
            }
        }
        return new ChatResponse(pick(FALLBACK_REPLIES), List.of(), false, List.of());
    }

    // ---------- matching helpers ----------

    // lower-case, keep only letters, digits, apostrophes and spaces
    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase(Locale.ROOT)
                .replace('\u2019', '\'')
                .replaceAll("[^a-z0-9' ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Whole-word / whole-phrase match. The padding spaces stop "hi" from matching inside "this".
    private static boolean matches(String paddedText, List<String> keywords) {
        for (String keyword : keywords) {
            if (paddedText.contains(" " + keyword + " ")) {
                return true;
            }
        }
        return false;
    }

    private static String pick(List<String> options) {
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }

    private static List<String> pickTips(List<String> tips, int count) {
        List<String> copy = new ArrayList<>(tips);
        Collections.shuffle(copy, ThreadLocalRandom.current());
        return new ArrayList<>(copy.subList(0, Math.min(count, copy.size())));
    }

    // ---------- the chatbot's knowledge ----------
    // The ORDER matters: the first intent that matches wins, so feelings come before greetings.

    private static List<Intent> buildIntents() {
        List<Intent> list = new ArrayList<>();

        list.add(new Intent("anxiety",
                List.of("anxious", "anxiety", "nervous", "panic", "panicking", "panicky", "worried", "worry",
                        "worrying", "overthinking", "scared", "afraid", "restless", "on edge"),
                List.of("That sounds really uncomfortable. Anxiety can make everything feel urgent, but it does pass. Let's slow things down together.",
                        "I'm sorry you are feeling this way. Your body is on high alert right now, and a few calming steps can help it settle.",
                        "Thank you for sharing that. Feeling anxious is hard, and you are not alone in it."),
                List.of("Box breathing: breathe in for 4 seconds, hold for 4, breathe out for 4, hold for 4. Repeat 4 times.",
                        "5-4-3-2-1 grounding: name 5 things you can see, 4 you can touch, 3 you can hear, 2 you can smell and 1 you can taste.",
                        "Write your worries down, then circle only the ones you can act on today.",
                        "Breathe out for longer than you breathe in: in for 4, out for 6.",
                        "Take a slow walk and notice your footsteps and your surroundings.")));

        list.add(new Intent("stress",
                List.of("stress", "stressed", "stressful", "stressing", "pressure", "overwhelmed", "exam", "exams",
                        "deadline", "deadlines", "assignment", "assignments", "burnout", "burnt out", "burned out",
                        "workload", "study", "studying", "studies"),
                List.of("Feeling overwhelmed is very common, especially with exams and deadlines. You don't have to solve everything at once.",
                        "That sounds like a lot to carry. Let's make it smaller, one step at a time.",
                        "I'm sorry things feel so heavy right now. Taking small steps can make a big difference."),
                List.of("Break the work into 3 small tasks and start with the easiest one.",
                        "Try 25 minutes of focused work followed by a 5 minute break (the Pomodoro method).",
                        "Drink some water and stretch your neck and shoulders for a minute.",
                        "Write a short list of what must be done today and let the rest wait.",
                        "Ask a classmate, teacher or friend for help. Sharing the load makes it lighter.")));

        list.add(new Intent("sadness",
                List.of("sad", "sadness", "unhappy", "depressed", "depression", "crying", "cry", "tearful", "empty",
                        "numb", "hopeless", "worthless", "miserable", "upset", "heartbroken", "grief", "grieving",
                        "feeling down", "feel down", "so down", "feeling low", "feel low", "so low", "really low",
                        "not happy", "not good", "not okay", "not ok", "not fine", "not great", "not well"),
                List.of("I'm sorry you are feeling low. Thank you for telling me. Your feelings matter, and you don't have to go through this alone.",
                        "That sounds painful. I'm here with you, and it's okay to take things slowly.",
                        "Thank you for trusting me with that. Hard days happen, and they do not last forever."),
                List.of("Send a short message to someone you trust. You don't have to explain everything.",
                        "Step outside for 10 minutes. Daylight and gentle movement can lift your mood a little.",
                        "Do one small kind thing for yourself: a warm drink, a shower, or a song you like.",
                        "Write down three things, however small, that went okay today.",
                        "If you have felt low for more than two weeks, please consider talking to a counsellor.")));

        list.add(new Intent("loneliness",
                List.of("lonely", "loneliness", "alone", "isolated", "no friends", "left out", "homesick", "miss home"),
                List.of("Feeling lonely is painful, and it is more common than people admit. I'm glad you said it out loud.",
                        "I'm sorry you are feeling alone. Reaching out, even in a small way, can help.",
                        "Thank you for sharing that. You matter, and connection can start with one small step."),
                List.of("Message or call one person today, even just to say hello.",
                        "Spend a little time in a shared space like the library or canteen. Being around people can help.",
                        "Join a club or activity that matches something you enjoy.",
                        "Call a family member or an old friend you have not spoken to for a while.")));

        list.add(new Intent("anger",
                List.of("angry", "anger", "furious", "frustrated", "frustrating", "irritated", "annoyed", "mad", "rage"),
                List.of("It makes sense to feel frustrated sometimes. Let's help that energy settle before it takes over.",
                        "That sounds really annoying. Taking a pause can help you respond the way you want to.",
                        "Thank you for telling me. Strong feelings need a safe place to go."),
                List.of("Pause before you reply or react. Count to ten while breathing slowly.",
                        "Breathe out for longer than you breathe in: in for 4, out for 6.",
                        "Go for a brisk walk to let the energy out.",
                        "Write down what you feel without sending it to anyone.")));

        list.add(new Intent("sleep",
                List.of("sleep", "sleepless", "insomnia", "tired", "exhausted", "fatigue", "fatigued", "awake", "nightmares"),
                List.of("Poor sleep makes everything harder. Let's look at a few gentle things that can help.",
                        "I'm sorry you are so tired. Rest is important, and small habits can improve it.",
                        "Not sleeping well is draining. Let's try to make your evenings calmer."),
                List.of("Keep a fixed bedtime and wake-up time, even on weekends.",
                        "Put your phone away 30 minutes before bed.",
                        "Avoid tea, coffee and energy drinks late in the day.",
                        "Write tomorrow's to-do list before bed so your mind can let go.",
                        "4-7-8 breathing: breathe in for 4, hold for 7, breathe out slowly for 8.")));

        list.add(new Intent("happy",
                List.of("happy", "excited", "proud", "relieved", "feeling better", "feel better", "feeling good",
                        "feel good", "feeling great", "feel great", "grateful", "thankful", "doing well", "went well"),
                List.of("That's lovely to hear. I'm really glad you are feeling good.",
                        "That is wonderful. Moments like this are worth noticing.",
                        "Great news! Thank you for sharing it with me."),
                List.of("Write down what made today good so you can repeat it.",
                        "Share the good news with someone close to you.",
                        "Take a moment to notice and enjoy how this feels.")));

        list.add(new Intent("thanks",
                List.of("thanks", "thank you", "thankyou", "thx", "helpful"),
                List.of("You're welcome. I'm here whenever you want to talk.",
                        "I'm glad it helped. Take care of yourself.",
                        "Anytime. You can come back and chat whenever you like."),
                List.of()));

        list.add(new Intent("bye",
                List.of("bye", "goodbye", "see you", "see ya", "good night", "gtg", "talk later"),
                List.of("Take care of yourself. You are welcome back anytime.",
                        "Goodbye for now. Be kind to yourself today.",
                        "See you soon. Remember to drink some water and rest."),
                List.of()));

        list.add(new Intent("tips",
                List.of("tip", "tips", "advice", "suggest", "suggestion", "suggestions", "what should i do",
                        "help me", "any ideas", "wellness"),
                List.of("Here are a few gentle things that many people find helpful.",
                        "Happy to share some ideas. Pick whichever feels easiest right now.",
                        "Small steps count. Here are some simple ideas."),
                List.of("Drink a glass of water and have something to eat. Your body affects your mood.",
                        "Take a 10 minute walk, ideally outside in daylight.",
                        "Box breathing: in for 4, hold for 4, out for 4, hold for 4. Repeat 4 times.",
                        "Message a friend or family member just to say hello.",
                        "Write down three things you are grateful for, however small.",
                        "Take a short break from your phone and look away from screens for 10 minutes.",
                        "Try to keep a regular sleep schedule this week.",
                        "Stretch your body for two minutes. Tension often hides in the neck and shoulders.")));

        list.add(new Intent("identity",
                List.of("who are you", "what are you", "are you real", "are you a bot", "are you human", "what can you do"),
                List.of("I'm Calm Connect, a supportive chatbot. I'm not a therapist or a doctor, but I can listen, share simple wellness tips, and point you to helplines. For anything serious, please talk to a professional."),
                List.of()));

        list.add(new Intent("greeting",
                List.of("hi", "hii", "hiii", "hello", "hey", "heyy", "hola", "namaste", "yo", "sup",
                        "good morning", "good afternoon", "good evening"),
                List.of("Hi, I'm glad you are here. How are you feeling today?",
                        "Hello! This is a calm place to talk. What is on your mind?",
                        "Hey there. Take your time. How has your day been?"),
                List.of()));

        return list;
    }
}
