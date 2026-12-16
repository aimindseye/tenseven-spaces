package io.github.aimindseye.tenseven.spaces.core

/**
 * Every line TenSeven Spaces shows, in English, by string resource name. res/values/strings.xml repeats
 * them (SpacesTextTest keeps the two equal) and res/values-<lang>/strings.xml translates them.
 * Single capital letters in hints (F, R, Y, N) name keyboard keys.
 */
object SpacesText {
    val EN: Map<String, String> =
        mapOf(
            "work_space" to "Work space",
            "work" to "Work",
            "intro" to
                "Keep work apps apart from yours: their own data, accounts and notifications, with a briefcase " +
                "badge. You own the Work space; no company manager is involved.",
            "make" to "Make a Work space",
            "making" to "Android is making the Work space. This takes a minute.",
            "not_allowed" to
                "This phone cannot make a Work space now. A Work space or a phone manager may " +
                "already be in charge.",
            "cancelled" to "No Work space was made.",
            "ready" to
                "Your Work space is ready. Add the apps you use for work: each gets its own copy " +
                "with its own data.",
            "paused" to "Work apps are paused. Turn them on from quick settings or your launcher to add apps.",
            "no_apps" to "Every app you have is already in Work.",
            "remove" to "Remove Work space",
            "remove_confirm" to
                "Remove the Work space with every work app and its data? Y removes it, N keeps it.",
            "yes" to "Yes",
            "no" to "No",
            "options" to "Work space options",
            "option_copy" to "Copy from work apps into personal apps",
            "option_share" to "Share from personal apps into work apps",
            "option_screenshots" to "Screenshots of work apps",
            "option_connected" to "Work apps connected to personal",
            "allowed" to "Allowed",
            "blocked" to "Blocked",
            "work_lock" to "Work lock",
            "work_lock_about" to
                "A separate PIN, pattern or password for work apps, asked when you open them " +
                "after the phone was locked.",
            "options_failed" to "Android did not accept that change.",
            "setup_step" to "Step %1\$s of %2\$s",
            "welcome_title" to "A separate space for work",
            "welcome_body" to
                "Android makes a work profile on this phone. Work apps get their own copy, their own accounts " +
                "and a briefcase badge, and you can pause them when you are off. There is no company manager " +
                "(MDM): only you change or remove it.",
            "appearance" to "Appearance",
            "appearance_tenseven" to "TenSeven",
            "appearance_tenseven_detail" to "Black with the blue accent, like the other TenSeven apps.",
            "appearance_phone" to "Phone theme",
            "appearance_phone_detail" to "Uses your phone's colours and its light or dark setting.",
            "apps_defaults" to
                "Play Store and Gmail are on in Work. Open the Gmail with the briefcase, add your work account " +
                "there, then remove it from your personal Gmail.",
            "next" to "Next",
            "finish" to "Finish",
            "setup_hint" to "Enter continues · Up and Down choose · Back returns",
            "setup_again" to "Run setup again",
            "make_title" to "Make the Work space",
            "ready_title" to "Work space is ready",
            "look_body" to "How TenSeven Spaces looks. You can change it later.",
            "make_body" to "Android shows its own screens next. Tap through them; it takes about a minute.",
            "make_defaults" to "Play Store and Gmail are turned on in Work for you.",
            "ready_next" to
                "Next, choose which of your apps also go into Work. That screen opens inside Work, with the " +
                "briefcase.",
            "add_apps" to "Add work apps",
            "back" to "Back",
            "welcome_hint" to "Enter continues · Back leaves",
            "make_hint" to "Enter makes it · Back returns",
            "ready_hint" to "Enter adds apps · F finishes · Back returns",
            "open_failed" to
                "The Work space did not open. If this keeps happening, remove the work profile in Settings and " +
                "run setup again.",
            "opens_in_work" to "Opens inside Work",
            "home_hint" to "Up and Down choose · Enter opens · Back leaves",
            "inside_work" to "Inside Work",
            "in_work_count" to "Apps in Work: %1\$d",
            "work_hint" to "Up and Down choose · Enter opens or changes · R removes · Back leaves",
            "add_body" to "Pick every app you want in Work. Each gets its own copy with its own data.",
            "suggested" to "Suggested",
            "all_apps" to "All apps",
            "add_n" to "Add %1\$d to Work",
            "add_hint" to "Up and Down choose · Space ticks · Enter adds · Back leaves",
            "added_title" to "Added to Work",
            "added_one" to "Added",
            "not_added" to "Could not be added",
            "on_play" to "Tap to install from the work Play Store",
            "copy_wait" to "Confirm the install Android shows",
            "added_body" to "They are in your app list with the briefcase badge.",
            "add_more" to "Add more",
            "done" to "Done",
            "personal_list_failed" to
                "Your personal apps could not be listed, so only the phone's own apps are shown.",
            "crash_title" to "TenSeven Spaces closed unexpectedly last time.",
            "crash_copy" to "Copy the crash report",
            "crash_copied" to "Crash report copied. Paste it to send it.",
        )

    val t = AppTexts(EN)
}
