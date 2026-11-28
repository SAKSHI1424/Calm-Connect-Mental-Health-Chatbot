// ============================================================================
// All the content of the Resources page lives in this one file.
// To add or change a resource, edit it here. No other file needs to change.
//
// Videos: give either
//   "query"  -> the button opens a YouTube search for those words (always works, always current), or
//   "url"    -> a link to ONE specific video that you have watched and trust.
// Apps and professionals use "url" (must start with https://) and/or "phone".
// ============================================================================
const RESOURCES = {
    checked: "November 2026",

    videos: [
        { category: "breathing", language: "English", title: "Box breathing (4-4-4-4)",
          about: "Breathe in for 4, hold for 4, out for 4, hold for 4. A simple way to slow down when you feel tense.",
          query: "box breathing exercise guided 4-4-4-4" },
        { category: "breathing", language: "English", title: "4-7-8 breathing",
          about: "A slower breath with a long exhale. Many people use it to wind down before sleep.",
          query: "4-7-8 breathing exercise guided" },
        { category: "breathing", language: "English", title: "2-minute breathing for anxiety",
          about: "A very short guided exercise for when you only have a moment.",
          query: "2 minute breathing exercise for anxiety guided" },
        { category: "breathing", language: "English", title: "Pranayama for beginners",
          about: "Traditional yogic breathing such as alternate nostril breathing. Go gently, and stop if you feel dizzy.",
          query: "pranayama for beginners stress relief" },

        { category: "calm", language: "English", title: "5-4-3-2-1 grounding",
          about: "Name things you can see, touch, hear, smell and taste to bring your attention back to the present moment.",
          query: "5-4-3-2-1 grounding technique anxiety" },
        { category: "calm", language: "English", title: "Progressive muscle relaxation",
          about: "Tense and then release each muscle group in turn to let go of tension held in the body.",
          query: "progressive muscle relaxation guided" },
        { category: "calm", language: "English", title: "Guided meditation for anxiety",
          about: "A calm voice talks you through about 10 minutes of slow breathing and settling your thoughts.",
          query: "guided meditation for anxiety 10 minutes" },
        { category: "calm", language: "English", title: "Exam stress relief for students",
          about: "Relaxation and refocusing exercises made for study pressure.",
          query: "exam stress relief guided meditation students" },
        { category: "calm", language: "Hindi", title: "Relaxation and breathing in Hindi",
          about: "Breathing and relaxation exercises explained in Hindi.",
          query: "anxiety relaxation breathing exercise Hindi" },
        { category: "calm", language: "Marathi", title: "Guided meditation in Marathi",
          about: "Relaxation and meditation in Marathi.",
          query: "guided meditation relaxation Marathi" },

        { category: "sleep", language: "English", title: "Guided sleep meditation",
          about: "A slow, gentle voice and a body scan to help you drift off.",
          query: "guided sleep meditation body scan" },
        { category: "sleep", language: "English", title: "Wind-down routine before bed",
          about: "Ideas for calming evenings so sleep comes more easily.",
          query: "how to wind down before bed relaxing routine" }
    ],

    apps: [
        { name: "Smiling Mind", cost: "Free", platforms: "iOS, Android, web",
          about: "A not-for-profit mindfulness app made by psychologists and educators. Meditations from a few minutes up to longer programmes.",
          url: "https://www.smilingmind.com.au/" },
        { name: "Insight Timer", cost: "Free (optional paid upgrade)", platforms: "iOS, Android, web",
          about: "A very large library of free guided meditations and breathing sessions from many teachers, with tracks in several languages.",
          url: "https://insighttimer.com/" },
        { name: "Amaha (formerly InnerHour)", cost: "Free to install, optional purchases", platforms: "iOS, Android",
          about: "A self-care app from an Indian mental health company, with exercises based on cognitive behavioural therapy, mood tracking and courses.",
          url: "https://www.amahahealth.com/" }
    ],

    professionals: [
        { name: "Tele-MANAS", type: "Free helpline", cost: "Free",
          about: "India's government tele-mental-health service. Trained counsellors answer in many languages, 24 hours a day. You can also call 1-800-891-4416.",
          phone: "14416" },
        { name: "iCall (TISS)", type: "Free counselling", cost: "Free",
          about: "Free counselling by trained counsellors over the phone. Check the website for the latest timings.",
          phone: "9152987821", url: "https://icallhelpline.org/" },
        { name: "Amaha", type: "Online therapy and psychiatry", cost: "Paid, fees vary",
          about: "Online sessions with licensed therapists and psychiatrists in English, Hindi and other languages. You can also visit their centres in some cities.",
          url: "https://www.amahahealth.com/" },
        { name: "YourDOST", type: "Online counselling for students", cost: "Free if your college has a tie-up, otherwise paid",
          about: "An online counselling platform that many Indian colleges offer to their students. Ask your college whether it has access.",
          url: "https://yourdost.com/" },
        { name: "Your college counselling cell", type: "On campus", cost: "Usually free",
          about: "Many colleges have a student counsellor. Ask your college office or student welfare team whether yours does." }
    ],

    tips: [
        "Check qualifications. Clinical psychologists in India should be registered with the Rehabilitation Council of India, and psychiatrists are doctors registered with the National Medical Commission.",
        "Ask about fees, session length and the cancellation rules before you book.",
        "Ask how your information is kept private.",
        "The first session is also a chance to see if you feel comfortable. It is fine to try someone else.",
        "Be careful with anyone who promises a quick cure or tells you to stop medicine a doctor prescribed.",
        "If you are in danger or thinking about ending your life, do not wait for an appointment. Call a helpline now."
    ]
};
