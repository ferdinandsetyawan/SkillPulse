package com.skillpulse.app.data.fake

import com.skillpulse.app.data.model.Article
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.EnrolledSkillProgress
import com.skillpulse.app.data.model.Exercise
import com.skillpulse.app.data.model.ExerciseQuestion
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.model.IntroQuizOption
import com.skillpulse.app.data.model.IntroQuizQuestion
import com.skillpulse.app.data.model.Lesson
import com.skillpulse.app.data.model.LessonPage
import com.skillpulse.app.data.model.RecentActivity
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.model.SkillCategory
import com.skillpulse.app.data.model.StudyItemType
import com.skillpulse.app.data.model.StudySession
import java.time.LocalDate
import java.time.LocalTime

object IntroQuizScorer {
    fun recommendSkills(
        selectedOptions: Map<String, IntroQuizOption>,
        allSkills: List<Skill>
    ): List<Skill> {
        val categoryScores = mutableMapOf<SkillCategory, Int>().withDefault { 0 }
        selectedOptions.values.forEach { option ->
            option.categoryWeights.forEach { (category, weight) ->
                categoryScores[category] = categoryScores.getValue(category) + weight
            }
        }
        return allSkills
            .sortedWith(
                compareByDescending<Skill> { categoryScores.getValue(it.category) }
                    .thenByDescending { it.isTrending }
                    .thenByDescending { it.lessons.size }
            )
            .take(3)
    }
}

object SeedData {

    val introQuizQuestions: List<IntroQuizQuestion> = listOf(
        IntroQuizQuestion(
            id = "iq_1",
            number = 1,
            prompt = "What is your main reason for learning a new skill?",
            options = listOf(
                IntroQuizOption(
                    id = "iq_1_a",
                    text = "Prepare for college coursework",
                    categoryWeights = mapOf(SkillCategory.Programming to 2, SkillCategory.DataAi to 2)
                ),
                IntroQuizOption(
                    id = "iq_1_b",
                    text = "Prepare for a new career role",
                    categoryWeights = mapOf(SkillCategory.Programming to 2, SkillCategory.UiUxDesign to 2)
                ),
                IntroQuizOption(
                    id = "iq_1_c",
                    text = "Explore my personal interests",
                    categoryWeights = mapOf(SkillCategory.UiUxDesign to 2, SkillCategory.CareerSoftSkills to 1)
                ),
                IntroQuizOption(
                    id = "iq_1_d",
                    text = "Improve skills for my current job",
                    categoryWeights = mapOf(SkillCategory.CareerSoftSkills to 2, SkillCategory.DataAi to 1)
                )
            )
        ),
        IntroQuizQuestion(
            id = "iq_2",
            number = 2,
            prompt = "Which activity sounds most interesting to you?",
            options = listOf(
                IntroQuizOption(
                    id = "iq_2_a",
                    text = "Building Android apps and writing code",
                    categoryWeights = mapOf(SkillCategory.Programming to 4)
                ),
                IntroQuizOption(
                    id = "iq_2_b",
                    text = "Designing interfaces and user flows",
                    categoryWeights = mapOf(SkillCategory.UiUxDesign to 4)
                ),
                IntroQuizOption(
                    id = "iq_2_c",
                    text = "Querying databases and analyzing metrics",
                    categoryWeights = mapOf(SkillCategory.DataAi to 4)
                ),
                IntroQuizOption(
                    id = "iq_2_d",
                    text = "Presenting ideas and managing schedules",
                    categoryWeights = mapOf(SkillCategory.CareerSoftSkills to 4)
                )
            )
        ),
        IntroQuizQuestion(
            id = "iq_3",
            number = 3,
            prompt = "What is your current experience level?",
            options = listOf(
                IntroQuizOption(
                    id = "iq_3_a",
                    text = "Complete beginner starting from scratch",
                    categoryWeights = mapOf(SkillCategory.UiUxDesign to 1, SkillCategory.CareerSoftSkills to 1)
                ),
                IntroQuizOption(
                    id = "iq_3_b",
                    text = "I know the basics and want structured practice",
                    categoryWeights = mapOf(SkillCategory.Programming to 2, SkillCategory.DataAi to 1)
                ),
                IntroQuizOption(
                    id = "iq_3_c",
                    text = "Comfortable with fundamentals and ready for scenarios",
                    categoryWeights = mapOf(SkillCategory.Programming to 2, SkillCategory.DataAi to 2)
                )
            )
        ),
        IntroQuizQuestion(
            id = "iq_4",
            number = 4,
            prompt = "How much time can you dedicate each day?",
            options = listOf(
                IntroQuizOption(
                    id = "iq_4_a",
                    text = "10 to 15 minutes during breaks",
                    categoryWeights = mapOf(SkillCategory.CareerSoftSkills to 2)
                ),
                IntroQuizOption(
                    id = "iq_4_b",
                    text = "20 to 30 minutes in the evening",
                    categoryWeights = mapOf(SkillCategory.UiUxDesign to 2, SkillCategory.DataAi to 1)
                ),
                IntroQuizOption(
                    id = "iq_4_c",
                    text = "45 minutes or more for deep focus",
                    categoryWeights = mapOf(SkillCategory.Programming to 2, SkillCategory.DataAi to 2)
                )
            )
        ),
        IntroQuizQuestion(
            id = "iq_5",
            number = 5,
            prompt = "Which learning outcome matters most right now?",
            options = listOf(
                IntroQuizOption(
                    id = "iq_5_a",
                    text = "Ship a working technical project",
                    categoryWeights = mapOf(SkillCategory.Programming to 3)
                ),
                IntroQuizOption(
                    id = "iq_5_b",
                    text = "Create clear, usable screen designs",
                    categoryWeights = mapOf(SkillCategory.UiUxDesign to 3)
                ),
                IntroQuizOption(
                    id = "iq_5_c",
                    text = "Make decisions backed by clean data",
                    categoryWeights = mapOf(SkillCategory.DataAi to 3)
                ),
                IntroQuizOption(
                    id = "iq_5_d",
                    text = "Communicate clearly with teams and clients",
                    categoryWeights = mapOf(SkillCategory.CareerSoftSkills to 3)
                )
            )
        )
    )

    val skills: List<Skill> = listOf(
        // 1. Programming (Full)
        Skill(
            id = "skill_kotlin",
            title = "Kotlin Fundamentals",
            badgeCode = "KT",
            category = SkillCategory.Programming,
            description = "Learn Kotlin syntax, null safety, data classes, and coroutines used in modern Android development. Complete all three lessons to open the scenario exercise.",
            isTrending = true,
            articleTag = "kotlin",
            glossaryTerms = listOf("Kotlin", "Null safety", "Coroutine", "Lambda"),
            lessons = listOf(
                Lesson(
                    id = "kt_l1",
                    skillId = "skill_kotlin",
                    order = 1,
                    title = "Lesson 1 - Null Safety & Types",
                    topic = "Variables, val vs var, and Nullable Types",
                    durationMinutes = 15,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Immutable References with val",
                            summaryPoint = "Prefer val over var whenever a variable does not need reassignment.",
                            body = "Kotlin separates read-only references (val) from mutable ones (var). Declaring values with val keeps state predictable across functions and reduces accidental mutations in UI code.",
                            keyTerms = listOf("Kotlin")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Nullable vs Non-Null Types",
                            summaryPoint = "A String cannot hold null unless explicitly declared as String?.",
                            body = "In Java, any object reference can be null and cause a NullPointerException at runtime. Kotlin moves that check to compile time: String forbids null, while String? tells the compiler to enforce safe handling.",
                            keyTerms = listOf("Null safety")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Safe Calls and Elvis Operator",
                            summaryPoint = "Combine ?. with ?: to provide a safe fallback value in one expression.",
                            body = "Use user?.bio?.trim() to run calls only when the receiver is not null. Pair it with the Elvis operator (?:) to supply a default value, such as user?.bio ?: \"No bio provided\".",
                            keyTerms = listOf("Null safety")
                        ),
                        LessonPage(
                            pageNumber = 4,
                            subtopic = "Avoid Unchecked !! Assertions",
                            summaryPoint = "Reserve !! only for cases where a crash on null is strictly intended.",
                            body = "The not-null assertion operator (!!) bypasses Kotlin's safety checks and throws an exception if the value is null. In Android apps reading network or database responses, safe calls and early returns keep screens stable.",
                            keyTerms = listOf("Null safety", "Kotlin")
                        )
                    )
                ),
                Lesson(
                    id = "kt_l2",
                    skillId = "skill_kotlin",
                    order = 2,
                    title = "Lesson 2 - Data Classes & Collections",
                    topic = "Modeling App State Cleanly",
                    durationMinutes = 15,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Concise Models with data class",
                            summaryPoint = "data class generates equals(), hashCode(), toString(), and copy().",
                            body = "Model API responses and UI state with Kotlin data classes. The generated equals() compares field values rather than memory addresses, which Compose uses to skip unnecessary recompositions.",
                            keyTerms = listOf("Kotlin")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Updating State with copy()",
                            summaryPoint = "Use state.copy(isLoading = true) instead of mutating fields in place.",
                            body = "When holding UI state inside a StateFlow, calling copy() produces a new immutable snapshot while keeping unchanged fields intact. This prevents half-updated states from reaching the screen.",
                            keyTerms = listOf("Kotlin")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Filtering and Mapping Lists",
                            summaryPoint = "Chain filter, map, and sortedBy for readable collection transforms.",
                            body = "Kotlin standard library functions such as filter { it.isTrending } and map { it.title } replace verbose loops. Keep chains short so another developer can scan the transformation in seconds.",
                            keyTerms = listOf("Lambda")
                        ),
                        LessonPage(
                            pageNumber = 4,
                            subtopic = "Trailing Lambda Syntax",
                            summaryPoint = "Move the last lambda parameter outside parentheses for clean DSLs.",
                            body = "When a function takes a lambda as its final argument, Kotlin lets you write list.filter { it.isNotEmpty() }. Jetpack Compose uses this convention for Column, Button, and LazyColumn builders.",
                            keyTerms = listOf("Lambda")
                        )
                    )
                ),
                Lesson(
                    id = "kt_l3",
                    skillId = "skill_kotlin",
                    order = 3,
                    title = "Lesson 3 - Coroutines & StateFlow",
                    topic = "Asynchronous Work on Android",
                    durationMinutes = 20,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Why Main Thread Must Stay Free",
                            summaryPoint = "Network and database calls belong off the Android main thread.",
                            body = "Android draws UI frames on the main thread every 16ms. Running slow I/O work there freezes scrolling and can trigger an Application Not Responding (ANR) dialog.",
                            keyTerms = listOf("Coroutine")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Suspend Functions and Dispatchers",
                            summaryPoint = "Use Dispatchers.IO for network or disk I/O and Main for UI state.",
                            body = "A suspend function pauses without blocking a thread. Wrap Retrofit or Room calls inside withContext(Dispatchers.IO), then return the parsed result safely to the ViewModel.",
                            keyTerms = listOf("Coroutine")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Structured Concurrency with viewModelScope",
                            summaryPoint = "Tasks launched in viewModelScope cancel automatically when cleared.",
                            body = "Instead of tracking raw threads manually, launch coroutines inside viewModelScope.launch. When the user leaves the screen permanently, pending jobs cancel cleanly and avoid memory leaks.",
                            keyTerms = listOf("Coroutine")
                        ),
                        LessonPage(
                            pageNumber = 4,
                            subtopic = "Exposing State with StateFlow",
                            summaryPoint = "Keep MutableStateFlow private and expose read-only StateFlow.",
                            body = "Inside a ViewModel, update _uiState with new values and expose val uiState: StateFlow<UiState> = _uiState.asStateFlow(). Screens collect it safely with collectAsStateWithLifecycle().",
                            keyTerms = listOf("Coroutine", "Kotlin")
                        )
                    )
                )
            ),
            exercises = listOf(
                Exercise(
                    id = "kt_ex1",
                    skillId = "skill_kotlin",
                    order = 1,
                    title = "Exercise 1 - Android Kotlin Scenarios",
                    durationMinutes = 10,
                    requiredLessonIds = listOf("kt_l1", "kt_l2", "kt_l3"),
                    questions = listOf(
                        ExerciseQuestion(
                            id = "kt_q1",
                            title = "Null Safety Handling",
                            scenario = "You receive a UserDto from Retrofit where the bio field can be null. Calling bio!!.trim() crashed on a test account. What is the safest replacement?",
                            options = listOf(
                                "Keep !! and wrap the entire screen in try-catch",
                                "Use safe call ?. with Elvis ?: default text",
                                "Change the variable type from String? to Any",
                                "Suppress null warnings in Android Studio"
                            ),
                            correctIndex = 1,
                            explanation = "Safe call (user.bio?.trim()) avoids invoking trim() on null, and Elvis (?: \"\") supplies a safe fallback without crashing."
                        ),
                        ExerciseQuestion(
                            id = "kt_q2",
                            title = "Immutable UI State",
                            scenario = "Your Compose screen does not recompose when you update a field inside a mutable list held in StateFlow. How should you update the state?",
                            options = listOf(
                                "Keep mutating the same list reference directly",
                                "Expose MutableStateFlow as public to the screen",
                                "Emit a new state instance using data class copy()",
                                "Force recomposition by restarting the Activity"
                            ),
                            correctIndex = 2,
                            explanation = "StateFlow compares object equality to emit updates. Using copy() with a new immutable list produces a distinct snapshot that triggers recomposition."
                        ),
                        ExerciseQuestion(
                            id = "kt_q3",
                            title = "Coroutine Dispatcher Choice",
                            scenario = "A ViewModel runs a large Room database query on Dispatchers.Main inside viewModelScope, causing frame drops while scrolling. What should change?",
                            options = listOf(
                                "Move the query inside withContext(Dispatchers.IO)",
                                "Increase the coroutine delay before querying",
                                "Replace viewModelScope with GlobalScope",
                                "Run the query inside onCreateView"
                            ),
                            correctIndex = 0,
                            explanation = "Dispatchers.IO uses a shared thread pool sized for blocking disk and network I/O, keeping the main thread free for UI rendering."
                        ),
                        ExerciseQuestion(
                            id = "kt_q4",
                            title = "Lifecycle-Safe Coroutine Scope",
                            scenario = "A developer launched a network call with GlobalScope.launch inside a detail screen. Even after the user pressed Back, the task kept running and updated old references. Which scope prevents this?",
                            options = listOf(
                                "GlobalScope with Thread.sleep",
                                "viewModelScope tied to the ViewModel lifecycle",
                                "A raw java.lang.Thread started in the button click",
                                "RunBlocking on the main thread"
                            ),
                            correctIndex = 1,
                            explanation = "viewModelScope follows structured concurrency and automatically cancels pending coroutines in onCleared() when the screen leaves the back stack."
                        ),
                        ExerciseQuestion(
                            id = "kt_q5",
                            title = "Clean Collection Transform",
                            scenario = "You need only the titles of trending skills sorted alphabetically from List<Skill> for a dropdown menu. Which expression is clearest?",
                            options = listOf(
                                "Create three mutable arrays and swap elements manually",
                                "skills.filter { it.isTrending }.sortedBy { it.title }.map { it.title }",
                                "Convert the list to a single comma string then split it",
                                "Call toString() on the raw Skill objects"
                            ),
                            correctIndex = 1,
                            explanation = "Chaining filter, sortedBy, and map expresses the exact intent concisely without mutable intermediate variables."
                        )
                    )
                )
            )
        ),

        // 2. Programming (Starter with 2 lessons + 3 questions)
        Skill(
            id = "skill_git",
            title = "Git & Collaboration",
            badgeCode = "GIT",
            category = SkillCategory.Programming,
            description = "Practice clean commit history, feature branching, pull requests, and resolving merge conflicts in team Android repositories.",
            isTrending = false,
            articleTag = "git",
            glossaryTerms = listOf("Git", "Pull request", "Merge conflict"),
            lessons = listOf(
                Lesson(
                    id = "git_l1",
                    skillId = "skill_git",
                    order = 1,
                    title = "Lesson 1 - Branches & Commits",
                    topic = "Isolating Features Safely",
                    durationMinutes = 12,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Why Work on Feature Branches",
                            summaryPoint = "Keep main deployable by building each task on a dedicated branch.",
                            body = "Creating a short-lived branch such as feat/study-plan lets you commit work in progress without breaking builds for teammates.",
                            keyTerms = listOf("Git")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Writing Clear Commit Messages",
                            summaryPoint = "State what changed and why in one short imperative line.",
                            body = "Messages like 'Add StudyPlan delete confirmation dialog' tell reviewers the exact change at a glance, unlike 'fix stuff' or 'update'.",
                            keyTerms = listOf("Git")
                        )
                    )
                ),
                Lesson(
                    id = "git_l2",
                    skillId = "skill_git",
                    order = 2,
                    title = "Lesson 2 - Pull Requests & Conflicts",
                    topic = "Reviewing Code Together",
                    durationMinutes = 12,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Focused Pull Requests",
                            summaryPoint = "Smaller PRs get faster, more thorough code reviews.",
                            body = "Group related changes into one pull request with a brief summary and test notes so teammates can verify behavior quickly.",
                            keyTerms = listOf("Pull request")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Resolving Merge Conflicts Calmly",
                            summaryPoint = "Inspect both markers (HEAD and incoming) before removing conflict tags.",
                            body = "A merge conflict happens when two branches edit the same lines. Read both versions, keep the combined logic needed by both features, and run tests before committing the merge.",
                            keyTerms = listOf("Merge conflict")
                        )
                    )
                )
            ),
            exercises = listOf(
                Exercise(
                    id = "git_ex1",
                    skillId = "skill_git",
                    order = 1,
                    title = "Exercise 1 - Team Git Scenarios",
                    durationMinutes = 6,
                    requiredLessonIds = listOf("git_l1", "git_l2"),
                    questions = listOf(
                        ExerciseQuestion(
                            id = "git_q1",
                            title = "Feature Branching",
                            scenario = "You are starting work on the Glossary tab while main is being prepared for a demo today. Where should you commit your code?",
                            options = listOf(
                                "Push incomplete commits directly to main",
                                "Create a new branch such as feat/glossary-tab",
                                "Zip the folder and email it instead of using Git",
                                "Delete main and rename your local folder"
                            ),
                            correctIndex = 1,
                            explanation = "A feature branch isolates experimental changes so main stays stable for the demo."
                        ),
                        ExerciseQuestion(
                            id = "git_q2",
                            title = "Handling a Merge Conflict",
                            scenario = "After pulling main into your branch, Android Studio marks strings.xml with <<<<<<< HEAD and >>>>>>> main. What should you do?",
                            options = listOf(
                                "Force push your branch to overwrite main",
                                "Commit the file with the conflict markers still inside",
                                "Review both sections, keep the needed strings, remove markers, and test build",
                                "Delete strings.xml completely"
                            ),
                            correctIndex = 2,
                            explanation = "Combining both needed entries and removing conflict markers ensures XML compiles and no teammate's strings are lost."
                        ),
                        ExerciseQuestion(
                            id = "git_q3",
                            title = "Pull Request Hygiene",
                            scenario = "Your PR mixes a UI bug fix, three new screens, and unrelated formatting across 40 files. Teammates hesitate to review it. What improves this?",
                            options = listOf(
                                "Split unrelated work into smaller focused pull requests",
                                "Add more files to make one giant commit",
                                "Merge without review",
                                "Remove the PR description"
                            ),
                            correctIndex = 0,
                            explanation = "Small, focused pull requests make changes easier to verify and reduce merge conflicts."
                        )
                    )
                )
            )
        ),

        // 3. UI/UX Design (Full)
        Skill(
            id = "skill_uiux",
            title = "UI/UX Design Foundations",
            badgeCode = "UX",
            category = SkillCategory.UiUxDesign,
            description = "Master visual hierarchy, wireframing, usability heuristics, and accessible color contrast for mobile apps.",
            isTrending = true,
            articleTag = "ux",
            glossaryTerms = listOf("Wireframe", "Usability", "Design system", "Heuristic"),
            lessons = listOf(
                Lesson(
                    id = "ux_l1",
                    skillId = "skill_uiux",
                    order = 1,
                    title = "Lesson 1 - Visual Hierarchy & Wireframes",
                    topic = "Guiding Attention on Small Screens",
                    durationMinutes = 14,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "One Primary Focal Point",
                            summaryPoint = "Every mobile screen needs one clear primary action or takeaway.",
                            body = "When every button uses the same bold fill color, users hesitate. Use one filled primary CTA for the main action and outlined or text buttons for secondary choices.",
                            keyTerms = listOf("Usability")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Low-Fidelity Wireframes First",
                            summaryPoint = "Test flow and information priority before picking final colors.",
                            body = "A wireframe strips away decoration to expose layout gaps early. Checking whether a user understands where to tap in grayscale prevents costly redesigns after coding begins.",
                            keyTerms = listOf("Wireframe")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Spacing as Structure",
                            summaryPoint = "Consistent 8dp spacing groups related items and separates sections.",
                            body = "Use tighter spacing (4dp to 8dp) between a label and its input field, and wider spacing (16dp to 24dp) between distinct sections so users parse the screen effortlessly.",
                            keyTerms = listOf("Design system")
                        ),
                        LessonPage(
                            pageNumber = 4,
                            subtopic = "Comfortable Touch Targets",
                            summaryPoint = "Keep interactive buttons and icons at least 48dp by 48dp.",
                            body = "Small tap targets cause mis-taps on phones, especially near screen edges. Wrapping compact icons inside a 48dp IconButton keeps the visual clean while staying easy to tap.",
                            keyTerms = listOf("Usability")
                        )
                    )
                ),
                Lesson(
                    id = "ux_l2",
                    skillId = "skill_uiux",
                    order = 2,
                    title = "Lesson 2 - Usability Heuristics",
                    topic = "Preventing User Confusion",
                    durationMinutes = 15,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Visibility of System Status",
                            summaryPoint = "Always show loading, saved, or error feedback right away.",
                            body = "Users should never wonder if a tap registered. Show progress indicators while fetching API data, inline validation on invalid fields, and clear confirmation after saving.",
                            keyTerms = listOf("Heuristic")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Error Prevention and Confirmation",
                            summaryPoint = "Ask for confirmation before destructive actions like Delete Account.",
                            body = "Irreversible actions deserve a confirmation dialog that states what will be removed. Clear recovery paths build trust and prevent accidental data loss.",
                            keyTerms = listOf("Heuristic", "Usability")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Consistency Across Screens",
                            summaryPoint = "Reuse the same header navigation, card radius, and icon meanings.",
                            body = "If a back chevron always returns one step and an X icon exits a multi-page lesson, keep that convention identical on every detail screen.",
                            keyTerms = listOf("Design system")
                        ),
                        LessonPage(
                            pageNumber = 4,
                            subtopic = "Designing Empty and Error States",
                            summaryPoint = "An empty list should explain what to do next.",
                            body = "When a search finds zero skills or a user has not enrolled yet, display a helpful empty state with a single button that takes them directly to the catalog.",
                            keyTerms = listOf("Usability")
                        )
                    )
                ),
                Lesson(
                    id = "ux_l3",
                    skillId = "skill_uiux",
                    order = 3,
                    title = "Lesson 3 - Contrast & Design Systems",
                    topic = "Readable Typography and Tokens",
                    durationMinutes = 14,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "WCAG AA Color Contrast",
                            summaryPoint = "Keep normal body text at a contrast ratio of at least 4.5:1.",
                            body = "Pale text on pastel backgrounds looks delicate on desktop monitors but becomes unreadable outdoors on phones. Darken button fills or text colors until both Light and Dark themes pass contrast checks.",
                            keyTerms = listOf("Design system", "Usability")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Color Roles Over Random Hex Codes",
                            summaryPoint = "Map surface, primary, outline, and error roles once in a Theme.",
                            body = "Defining semantic color tokens lets the whole app switch cleanly between Light Mode and Dark Mode without hunting through individual screen files.",
                            keyTerms = listOf("Design system")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Specific Action Labels on Buttons",
                            summaryPoint = "Replace vague labels like 'Submit' or 'Click Here' with exact actions.",
                            body = "Labels such as 'Save Schedule', 'Complete Lesson', and 'Add to My Skills' tell the user what happens next before they even tap.",
                            keyTerms = listOf("Usability")
                        ),
                        LessonPage(
                            pageNumber = 4,
                            subtopic = "Light and Dark Theme Parity",
                            summaryPoint = "Test every sheet, input field, and card in both color modes.",
                            body = "Hardcoding Color.White on a card breaks readability when Dark Mode turns text white. Always pair surface and onSurface tokens from MaterialTheme.colorScheme.",
                            keyTerms = listOf("Design system")
                        )
                    )
                )
            ),
            exercises = listOf(
                Exercise(
                    id = "ux_ex1",
                    skillId = "skill_uiux",
                    order = 1,
                    title = "Exercise 1 - Real UI/UX Decisions",
                    durationMinutes = 10,
                    requiredLessonIds = listOf("ux_l1", "ux_l2", "ux_l3"),
                    questions = listOf(
                        ExerciseQuestion(
                            id = "ux_q1",
                            title = "Contrast Accessibility",
                            scenario = "Your pill button uses white text on a very light lavender (#C4B5FD) background, and testers struggle to read it in sunlight. What is the best fix?",
                            options = listOf(
                                "Reduce the font size so less text shows",
                                "Darken the button background or use dark text to meet 4.5:1 contrast",
                                "Remove the button text and use only an arrow",
                                "Add a heavy drop shadow behind white text"
                            ),
                            correctIndex = 1,
                            explanation = "Adjusting the background/foreground contrast ratio to at least 4.5:1 fixes readability across lighting conditions without sacrificing the lavender brand tone."
                        ),
                        ExerciseQuestion(
                            id = "ux_q2",
                            title = "Destructive Action Safety",
                            scenario = "In Settings, tapping 'Delete Account' immediately erases the user's profile without warning. Which heuristic does this violate?",
                            options = listOf(
                                "Error prevention and user control",
                                "Aesthetic minimalism",
                                "Infinite scrolling performance",
                                "Gesture-only navigation"
                            ),
                            correctIndex = 0,
                            explanation = "Irreversible actions need a clear confirmation dialog so users do not lose data from an accidental tap."
                        ),
                        ExerciseQuestion(
                            id = "ux_q3",
                            title = "Empty State Guidance",
                            scenario = "A brand-new user opens the Learning Hub before adding any skills and sees a blank white screen. How should you improve it?",
                            options = listOf(
                                "Fill the screen with fake placeholder skills",
                                "Show an empty state message with a 'Browse All Skills' button",
                                "Hide the Learn tab completely from the navbar",
                                "Show a spinning loader forever"
                            ),
                            correctIndex = 1,
                            explanation = "An honest empty state explains why the hub is empty and gives one direct path to enroll in a skill."
                        ),
                        ExerciseQuestion(
                            id = "ux_q4",
                            title = "Dark Mode Compatibility",
                            scenario = "When switching the app to Dark Mode, one card still has background Color.White while its text turned light grey, making text invisible. What caused this?",
                            options = listOf(
                                "The card hardcoded Color.White instead of MaterialTheme.colorScheme.surface",
                                "Dark Mode requires disabling all cards",
                                "Jetpack Compose cannot render cards in dark mode",
                                "The font family was SansSerif"
                            ),
                            correctIndex = 0,
                            explanation = "Using semantic tokens like MaterialTheme.colorScheme.surface ensures surfaces and text adapt together across Light and Dark modes."
                        ),
                        ExerciseQuestion(
                            id = "ux_q5",
                            title = "Clear Button Copy",
                            scenario = "On the Study Plan creation sheet, the final button currently says 'Proceed'. Users are unsure if it opens another step or saves immediately. What is a clearer label?",
                            options = listOf(
                                "Click",
                                "Save Schedule",
                                "Next Level",
                                "Submit Data"
                            ),
                            correctIndex = 1,
                            explanation = "'Save Schedule' states the exact outcome of tapping the button."
                        )
                    )
                )
            )
        ),

        // 4. UI/UX Design (Starter)
        Skill(
            id = "skill_figma",
            title = "Figma Prototyping Basics",
            badgeCode = "FIG",
            category = SkillCategory.UiUxDesign,
            description = "Learn how components, auto layout, and interactive flows in Figma speed up handoff to Android Compose developers.",
            isTrending = false,
            articleTag = "design",
            glossaryTerms = listOf("Prototype", "Auto layout", "Component"),
            lessons = listOf(
                Lesson(
                    id = "fig_l1",
                    skillId = "skill_figma",
                    order = 1,
                    title = "Lesson 1 - Components & Auto Layout",
                    topic = "Reusable UI Building Blocks",
                    durationMinutes = 12,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Thinking in Components",
                            summaryPoint = "Build buttons, headers, and cards once as reusable components.",
                            body = "When a button lives as a main component in Figma, updating its corner radius updates every screen across the file, mirroring Compose reusable composables.",
                            keyTerms = listOf("Component")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Responsive Frames with Auto Layout",
                            summaryPoint = "Auto layout behaves like Row and Column padding in Jetpack Compose.",
                            body = "Applying horizontal and vertical auto layout keeps spacing consistent when text grows or wraps on narrower Android phones.",
                            keyTerms = listOf("Auto layout", "Prototype")
                        )
                    )
                )
            ),
            exercises = emptyList()
        ),

        // 5. Data & AI (Full)
        Skill(
            id = "skill_sql",
            title = "SQL & Data Analytics",
            badgeCode = "SQL",
            category = SkillCategory.DataAi,
            description = "Write accurate SELECT queries, joins, aggregations, and normalized schemas used in Room databases and backend analytics.",
            isTrending = true,
            articleTag = "sql",
            glossaryTerms = listOf("SQL", "Primary key", "Database normalization", "Join"),
            lessons = listOf(
                Lesson(
                    id = "sql_l1",
                    skillId = "skill_sql",
                    order = 1,
                    title = "Lesson 1 - Filtering & Sorting Data",
                    topic = "SELECT, WHERE, and ORDER BY",
                    durationMinutes = 14,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Selecting Only Needed Columns",
                            summaryPoint = "List explicit columns instead of SELECT * in production queries.",
                            body = "Fetching only required columns reduces memory usage and keeps query contracts stable even when tables gain new columns later.",
                            keyTerms = listOf("SQL")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Filtering Rows with WHERE",
                            summaryPoint = "Combine conditions with AND, OR, and parameterized inputs.",
                            body = "Always bind user search terms through parameters (such as Room @Query(':term')) instead of concatenating raw strings to avoid SQL injection.",
                            keyTerms = listOf("SQL")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Ordering and Limiting Results",
                            summaryPoint = "Use ORDER BY ... DESC LIMIT N for recent activity feeds.",
                            body = "Sorting and limiting inside SQL lets the database return just the top 5 recent exercises instead of loading thousands of rows into memory.",
                            keyTerms = listOf("SQL")
                        )
                    )
                ),
                Lesson(
                    id = "sql_l2",
                    skillId = "skill_sql",
                    order = 2,
                    title = "Lesson 2 - Keys & Table Relationships",
                    topic = "Primary Keys, Foreign Keys, and Joins",
                    durationMinutes = 16,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Uniqueness with Primary Keys",
                            summaryPoint = "Every row needs a unique, non-null Primary Key.",
                            body = "A primary key such as skill_id or session_id ensures Room and relational databases can look up, update, or delete one exact record reliably.",
                            keyTerms = listOf("Primary key")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Avoiding Duplicate Data via Normalization",
                            summaryPoint = "Store parent details once and reference them via foreign keys.",
                            body = "Instead of duplicating a skill's full description on every lesson row, store skill_id as a foreign key so updates happen in one place.",
                            keyTerms = listOf("Database normalization")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "Combining Tables with JOIN",
                            summaryPoint = "INNER JOIN matches related rows; LEFT JOIN keeps unmatched left rows.",
                            body = "Use LEFT JOIN when listing all enrolled skills alongside completed counts so skills with zero completed lessons still appear in the dashboard.",
                            keyTerms = listOf("Join")
                        )
                    )
                ),
                Lesson(
                    id = "sql_l3",
                    skillId = "skill_sql",
                    order = 3,
                    title = "Lesson 3 - Aggregation & Grouping",
                    topic = "COUNT, AVG, GROUP BY, and HAVING",
                    durationMinutes = 15,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Summarizing Rows with COUNT and AVG",
                            summaryPoint = "COUNT(column) ignores NULLs while COUNT(*) counts all rows.",
                            body = "Aggregate functions summarize student progress across exercises, such as calculating average quiz scores or counting completed lessons per category.",
                            keyTerms = listOf("SQL")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Grouping Metrics with GROUP BY",
                            summaryPoint = "Every non-aggregated column in SELECT must appear in GROUP BY.",
                            body = "Grouping by category reveals how many lessons learners finished in Programming versus UI/UX Design.",
                            keyTerms = listOf("SQL")
                        ),
                        LessonPage(
                            pageNumber = 3,
                            subtopic = "WHERE vs HAVING",
                            summaryPoint = "WHERE filters rows before grouping; HAVING filters groups after.",
                            body = "Use WHERE to exclude draft exercises first, then HAVING COUNT(*) >= 3 to find active skills with at least three completions.",
                            keyTerms = listOf("SQL")
                        )
                    )
                )
            ),
            exercises = listOf(
                Exercise(
                    id = "sql_ex1",
                    skillId = "skill_sql",
                    order = 1,
                    title = "Exercise 1 - SQL Analytics Scenarios",
                    durationMinutes = 10,
                    requiredLessonIds = listOf("sql_l1", "sql_l2", "sql_l3"),
                    questions = listOf(
                        ExerciseQuestion(
                            id = "sql_q1",
                            title = "Safe Search Parameters",
                            scenario = "You are writing a Room DAO query to filter cached glossary terms by user input. How should you pass the search text?",
                            options = listOf(
                                "Concatenate the input directly with + inside the SQL string",
                                "Use a bound parameter (:query) in Room @Query",
                                "Disable primary keys on the table",
                                "Fetch the entire table on every keystroke without WHERE"
                            ),
                            correctIndex = 1,
                            explanation = "Bound parameters prevent malformed input or SQL injection from altering the query structure."
                        ),
                        ExerciseQuestion(
                            id = "sql_q2",
                            title = "Choosing the Right JOIN",
                            scenario = "Your query joins enrolled_skills with completed_lessons using INNER JOIN, and newly enrolled skills with 0 completed lessons vanished from the screen. Which join fixes this?",
                            options = listOf(
                                "CROSS JOIN",
                                "LEFT JOIN from enrolled_skills to completed_lessons",
                                "DELETE JOIN",
                                "Remove the primary key"
                            ),
                            correctIndex = 1,
                            explanation = "LEFT JOIN preserves every row in enrolled_skills even when there are no matching completed lessons yet."
                        ),
                        ExerciseQuestion(
                            id = "sql_q3",
                            title = "WHERE vs HAVING",
                            scenario = "You want to list only categories whose average exercise score is at least 80%. Which clause filters the aggregated AVG(score)?",
                            options = listOf(
                                "WHERE AVG(score) >= 80",
                                "ORDER BY AVG(score) >= 80",
                                "HAVING AVG(score) >= 80 after GROUP BY category",
                                "LIMIT 80"
                            ),
                            correctIndex = 2,
                            explanation = "Aggregate conditions cannot go in WHERE because rows are not grouped yet; HAVING filters after GROUP BY."
                        ),
                        ExerciseQuestion(
                            id = "sql_q4",
                            title = "Preventing Update Anomalies",
                            scenario = "A table stores both lesson title and the full skill description on every row. Updating a skill description requires editing 10 rows. What fixes this design?",
                            options = listOf(
                                "Normalize by moving skill details to a skills table linked by skill_id",
                                "Duplicate the table three times",
                                "Remove all columns except description",
                                "Store JSON inside every primary key"
                            ),
                            correctIndex = 0,
                            explanation = "Normalizing shared attributes into a parent table ensures updates happen in one row without inconsistency."
                        ),
                        ExerciseQuestion(
                            id = "sql_q5",
                            title = "Primary Key Rule",
                            scenario = "When importing study sessions into a local SQLite table, two sessions collide because both used the current minute as the primary key. What makes a valid primary key?",
                            options = listOf(
                                "Any nullable text field",
                                "A unique, non-null identifier such as a generated UUID or auto-increment ID",
                                "The user's first name",
                                "The duration in minutes"
                            ),
                            correctIndex = 1,
                            explanation = "A primary key must uniquely identify every row and never be null or duplicated."
                        )
                    )
                )
            )
        ),

        // 6. Data & AI (Starter)
        Skill(
            id = "skill_prompt",
            title = "Prompt Engineering Basics",
            badgeCode = "AI",
            category = SkillCategory.DataAi,
            description = "Write structured instructions, context constraints, and verification steps when working with large language models.",
            isTrending = false,
            articleTag = "ai",
            glossaryTerms = listOf("Large language model", "Prompt engineering", "Token"),
            lessons = listOf(
                Lesson(
                    id = "pr_l1",
                    skillId = "skill_prompt",
                    order = 1,
                    title = "Lesson 1 - Clear Context & Constraints",
                    topic = "Getting Reliable Structured Output",
                    durationMinutes = 10,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Specify Role, Task, and Format",
                            summaryPoint = "Ambiguous prompts produce generic answers.",
                            body = "Include who the audience is, what constraints apply (word count, schema, tone), and ask for concrete examples rather than broad summaries.",
                            keyTerms = listOf("Prompt engineering", "Large language model")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Verify Facts Independently",
                            summaryPoint = "Treat generated claims as drafts until checked against primary sources.",
                            body = "Models predict probable tokens rather than checking live facts. Always verify code, API endpoints, and citations before shipping.",
                            keyTerms = listOf("Token")
                        )
                    )
                )
            ),
            exercises = emptyList()
        ),

        // 7. Career & Soft Skills (Starter with 2 lessons + 3 questions)
        Skill(
            id = "skill_speaking",
            title = "Public Speaking & Presentation",
            badgeCode = "SPK",
            category = SkillCategory.CareerSoftSkills,
            description = "Structure technical project demos and presentations clearly for lecturers, clients, and teammates.",
            isTrending = true,
            articleTag = "career",
            glossaryTerms = listOf("Storytelling", "Rhetoric", "Elevator pitch"),
            lessons = listOf(
                Lesson(
                    id = "spk_l1",
                    skillId = "skill_speaking",
                    order = 1,
                    title = "Lesson 1 - Structuring a Demo Pitch",
                    topic = "Problem, Solution, and Live Proof",
                    durationMinutes = 10,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Lead with the User Problem",
                            summaryPoint = "Explain why the app exists before showing technical details.",
                            body = "Start your project presentation with one real problem your target users face, then demonstrate the exact screen that solves it.",
                            keyTerms = listOf("Elevator pitch")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Keep Slides Scannable",
                            summaryPoint = "Use short bullets and architecture diagrams instead of dense paragraphs.",
                            body = "Listeners cannot read long paragraphs and listen to your voice at the same time. Put key points on screen and speak the explanation.",
                            keyTerms = listOf("Storytelling")
                        )
                    )
                ),
                Lesson(
                    id = "spk_l2",
                    skillId = "skill_speaking",
                    order = 2,
                    title = "Lesson 2 - Handling Q&A Confidently",
                    topic = "Pacing and Clear Answers",
                    durationMinutes = 10,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Answer Directly First",
                            summaryPoint = "State yes, no, or the core reason in your first sentence.",
                            body = "When an examiner asks why you chose Retrofit over raw HttpURLConnection, answer directly with type safety and Gson conversion, then add details.",
                            keyTerms = listOf("Rhetoric")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Rehearse Fallbacks Before Live Demos",
                            summaryPoint = "Record a backup demo video in case campus Wi-Fi drops.",
                            body = "Offline caching and a pre-recorded backup clip keep your presentation calm even when external networks fail.",
                            keyTerms = listOf("Storytelling")
                        )
                    )
                )
            ),
            exercises = listOf(
                Exercise(
                    id = "spk_ex1",
                    skillId = "skill_speaking",
                    order = 1,
                    title = "Exercise 1 - Presentation Scenarios",
                    durationMinutes = 6,
                    requiredLessonIds = listOf("spk_l1", "spk_l2"),
                    questions = listOf(
                        ExerciseQuestion(
                            id = "spk_q1",
                            title = "Opening a Project Demo",
                            scenario = "You have 5 minutes to present SkillPulse to your lecturer. How should you spend the first 45 seconds?",
                            options = listOf(
                                "Read every dependency line in build.gradle.kts",
                                "State the SDG 4 learning problem, target users, and show the core app flow",
                                "Apologize repeatedly before starting",
                                "Skip the problem statement completely"
                            ),
                            correctIndex = 1,
                            explanation = "Leading with the user problem and SDG alignment frames why every technical choice matters."
                        ),
                        ExerciseQuestion(
                            id = "spk_q2",
                            title = "Slide Readability",
                            scenario = "Your slide on MVVM architecture currently has a 140-word paragraph. What makes it clearer?",
                            options = listOf(
                                "Shrink the font to 8pt so more text fits",
                                "Replace the paragraph with a 3-layer diagram and 3 short bullet points",
                                "Read the 140 words word-for-word",
                                "Change the background to bright neon"
                            ),
                            correctIndex = 1,
                            explanation = "Visual diagrams let the audience grasp relationships instantly while you explain the details aloud."
                        ),
                        ExerciseQuestion(
                            id = "spk_q3",
                            title = "Answering Technical Questions",
                            scenario = "The reviewer asks why you added public REST APIs alongside Cloud Firestore. How should you reply?",
                            options = listOf(
                                "Respond with 'I am not sure, maybe just because'",
                                "Answer directly: Firestore stores user progress, while Retrofit fetches live Glossary and Further Reading data",
                                "Change the topic to colors",
                                "Say Firebase is a REST API"
                            ),
                            correctIndex = 1,
                            explanation = "A direct, specific answer proves you understand separation of responsibilities between database and API integration."
                        )
                    )
                )
            )
        ),

        // 8. Career & Soft Skills (Starter)
        Skill(
            id = "skill_timemanagement",
            title = "Time Management & Productivity",
            badgeCode = "TM",
            category = SkillCategory.CareerSoftSkills,
            description = "Build realistic study schedules using timeblocking, focused intervals, and priority matrices.",
            isTrending = false,
            articleTag = "productivity",
            glossaryTerms = listOf("Pomodoro Technique", "Timeblocking", "Eisenhower Matrix"),
            lessons = listOf(
                Lesson(
                    id = "tm_l1",
                    skillId = "skill_timemanagement",
                    order = 1,
                    title = "Lesson 1 - Timeblocking Study Sessions",
                    topic = "Turning Goals into Calendar Slots",
                    durationMinutes = 10,
                    pages = listOf(
                        LessonPage(
                            pageNumber = 1,
                            subtopic = "Schedule Specific Lessons, Not Vague Wishes",
                            summaryPoint = "Assign a concrete lesson and 20-minute slot instead of 'study later'.",
                            body = "Writing '16:00 Kotlin Lesson 1' on your Study Plan removes decision fatigue when the reminder arrives.",
                            keyTerms = listOf("Timeblocking", "Pomodoro Technique")
                        ),
                        LessonPage(
                            pageNumber = 2,
                            subtopic = "Separate Urgent from Important",
                            summaryPoint = "Protect daily slots for important long-term skill building.",
                            body = "Use the Eisenhower Matrix to spot tasks that are urgent but low-impact so your daily study habit does not get crowded out.",
                            keyTerms = listOf("Eisenhower Matrix")
                        )
                    )
                )
            ),
            exercises = emptyList()
        )
    )

    val glossaryTerms: List<GlossaryTerm> = listOf(
        GlossaryTerm(
            term = "Kotlin",
            phonetic = "/ˈkɒt.lɪn/",
            partOfSpeech = "proper noun",
            shortDescription = "Statically typed programming language for Android and JVM",
            definition = "Kotlin is a modern, statically typed programming language developed by JetBrains and officially preferred by Google for Android app development.",
            example = "We wrote the SkillPulse ViewModels in Kotlin using StateFlow.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Kotlin_(programming_language)"
        ),
        GlossaryTerm(
            term = "Null safety",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Type system protection against null reference errors",
            definition = "Null safety is a language feature that distinguishes nullable types (String?) from non-nullable types (String) at compile time to prevent NullPointerException crashes.",
            example = "Using ?. and ?: enforces null safety when reading optional API fields.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Null_safety"
        ),
        GlossaryTerm(
            term = "Coroutine",
            phonetic = "/ˌkɔː.ruːˈtiːn/",
            partOfSpeech = "noun",
            shortDescription = "Lightweight suspendable unit of asynchronous computation",
            definition = "A coroutine is a concurrency design pattern in Kotlin that lets asynchronous tasks suspend and resume without blocking the main UI thread.",
            example = "Launch network requests inside viewModelScope to keep scrolling responsive.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Coroutine"
        ),
        GlossaryTerm(
            term = "Lambda",
            phonetic = "/ˈlæm.də/",
            partOfSpeech = "noun",
            shortDescription = "Anonymous function passed directly as an expression",
            definition = "A lambda expression is an unnamed function treated as a value, commonly passed to collection operators like filter or Jetpack Compose UI builders.",
            example = "skills.filter { it.isTrending } passes a lambda predicate.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Anonymous_function"
        ),
        GlossaryTerm(
            term = "Wireframe",
            phonetic = "/ˈwaɪə.freɪm/",
            partOfSpeech = "noun",
            shortDescription = "Skeletal blueprint of a screen layout",
            definition = "A website or mobile wireframe is a visual guide that represents the structural layout, navigation flow, and content priority of a screen before styling.",
            example = "Review the Exercise wireframe before writing Compose layouts.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Website_wireframe"
        ),
        GlossaryTerm(
            term = "Usability",
            phonetic = "/ˌjuː.zəˈbɪl.ə.ti/",
            partOfSpeech = "noun",
            shortDescription = "Ease with which people can use an interface effectively",
            definition = "Usability measures how easily, accurately, and satisfactorily users can complete tasks in an application without confusion.",
            example = "Clear error messages improve form usability.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Usability"
        ),
        GlossaryTerm(
            term = "Design system",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Shared collection of tokens, typography, and components",
            definition = "A design system is a documented set of reusable UI components, color tokens, and spacing guidelines shared between designers and engineers.",
            example = "SkillPulseTheme defines consistent light and dark tokens across screens.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Design_system"
        ),
        GlossaryTerm(
            term = "Heuristic",
            phonetic = "/hjʊəˈrɪs.tɪk/",
            partOfSpeech = "noun",
            shortDescription = "Practical rule of thumb for evaluating interface quality",
            definition = "In UX design, a usability heuristic is a broad design principle, such as visibility of system status or error prevention, used to spot interface issues.",
            example = "Adding a Delete confirmation satisfies the error-prevention heuristic.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Heuristic_evaluation"
        ),
        GlossaryTerm(
            term = "SQL",
            phonetic = "/ˌɛs.kjuːˈɛl/",
            partOfSpeech = "noun",
            shortDescription = "Structured Query Language for relational databases",
            definition = "SQL (Structured Query Language) is a domain-specific language used to define schemas, insert records, and query data in relational databases like SQLite and PostgreSQL.",
            example = "Room compiles SQL queries at build time to catch syntax errors early.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/SQL"
        ),
        GlossaryTerm(
            term = "Primary key",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Unique identifier column for every row in a table",
            definition = "A primary key is a column or combination of columns whose values uniquely identify each record in a relational database table and never accept null.",
            example = "Each bookmark row uses bookmarkId as its primary key.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Primary_key"
        ),
        GlossaryTerm(
            term = "Database normalization",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Structuring tables to reduce duplication and anomalies",
            definition = "Database normalization organizes columns and tables in a relational database to minimize data redundancy and protect integrity during updates.",
            example = "Separating skills and lessons into two linked tables follows normalization.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Database_normalization"
        ),
        GlossaryTerm(
            term = "Join",
            phonetic = "/dʒɔɪn/",
            partOfSpeech = "noun",
            shortDescription = "SQL operation combining rows from related tables",
            definition = "A JOIN clause combines columns from two or more tables based on a related key column, such as matching lessons to their parent skill.",
            example = "Use LEFT JOIN to keep skills that have zero completed lessons.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Join_(SQL)"
        ),
        GlossaryTerm(
            term = "Git",
            phonetic = "/ɡɪt/",
            partOfSpeech = "proper noun",
            shortDescription = "Distributed version control system for tracking code changes",
            definition = "Git tracks changes across source code files, enabling developers to branch, merge, and collaborate safely on software projects.",
            example = "Commit each completed screen cleanly to your Git branch.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Git"
        ),
        GlossaryTerm(
            term = "Pull request",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Proposal to merge a branch after teammate code review",
            definition = "A pull request lets contributors present proposed code changes from a feature branch for inspection, discussion, and automated checks before merging.",
            example = "Open a small pull request for the Study Plan screen.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Distributed_version_control#Pull_requests"
        ),
        GlossaryTerm(
            term = "Merge conflict",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Competing edits on the same lines across two branches",
            definition = "A merge conflict occurs when Git cannot automatically reconcile two branches that modified the same lines or deleted a modified file.",
            example = "Resolve conflict markers and run tests before finalizing the merge.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Merge_(version_control)"
        ),
        GlossaryTerm(
            term = "Prototype",
            phonetic = "/ˈprəʊ.tə.taɪp/",
            partOfSpeech = "noun",
            shortDescription = "Interactive early model used to test design flows",
            definition = "A prototype is an interactive simulation of a product screen flow used to validate navigation and usability before full engineering.",
            example = "Clickable Figma prototypes confirm whether users find the bookmark icon.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Software_prototyping"
        ),
        GlossaryTerm(
            term = "Auto layout",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Dynamic frame sizing rule based on content and spacing",
            definition = "Auto layout automatically adjusts container padding, spacing, and alignment when inner text or child elements resize.",
            example = "Auto layout frames translate cleanly to Compose Row and Column.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Figma"
        ),
        GlossaryTerm(
            term = "Component",
            phonetic = "/kəmˈpəʊ.nənt/",
            partOfSpeech = "noun",
            shortDescription = "Reusable UI element shared across multiple screens",
            definition = "A UI component encapsulates layout, styling, and behavior into a single reusable unit such as a button, card, or navigation bar.",
            example = "SkillPulseTextField is a shared component across Sign In and Edit Profile.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Component-based_software_engineering"
        ),
        GlossaryTerm(
            term = "Large language model",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Neural network trained on text to generate and parse language",
            definition = "A large language model (LLM) is a machine learning model trained on broad text corpora to summarize, answer questions, and generate structured text.",
            example = "Always verify code generated by a large language model.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Large_language_model"
        ),
        GlossaryTerm(
            term = "Prompt engineering",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Structuring instructions to guide model output quality",
            definition = "Prompt engineering is the practice of writing clear context, constraints, and examples so an AI model returns accurate and well-formatted output.",
            example = "Specifying output format and constraints improves prompt engineering results.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Prompt_engineering"
        ),
        GlossaryTerm(
            term = "Token",
            phonetic = "/ˈtəʊ.kən/",
            partOfSpeech = "noun",
            shortDescription = "Subword unit processed by language models",
            definition = "In natural language processing, a token is a piece of text (a word, part of a word, or punctuation mark) used to measure model context and input length.",
            example = "Concise prompts consume fewer tokens and stay within context limits.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Lexical_analysis#Token"
        ),
        GlossaryTerm(
            term = "Storytelling",
            phonetic = "/ˈstɔː.riˌtel.ɪŋ/",
            partOfSpeech = "noun",
            shortDescription = "Organizing facts into a clear problem-to-outcome narrative",
            definition = "In presentations, storytelling structures technical facts around a real user problem, the actions taken, and the measured outcome.",
            example = "Use storytelling in your demo video to connect SDG 4 with the app features.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Storytelling"
        ),
        GlossaryTerm(
            term = "Rhetoric",
            phonetic = "/ˈret.ər.ɪk/",
            partOfSpeech = "noun",
            shortDescription = "Art of clear and persuasive speaking or writing",
            definition = "Rhetoric is the craft of organizing arguments, evidence, and tone so an audience understands and remembers your point.",
            example = "Supporting claims with live app behavior strengthens presentation rhetoric.",
            sourceLabel = "Dictionary",
            referenceUrl = "https://en.wikipedia.org/wiki/Rhetoric"
        ),
        GlossaryTerm(
            term = "Elevator pitch",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Concise 30-second summary of a product and its value",
            definition = "An elevator pitch is a brief explanation that communicates what a project does, who it serves, and why it matters in under a minute.",
            example = "Open your project defense with a clear 30-second elevator pitch.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Elevator_pitch"
        ),
        GlossaryTerm(
            term = "Pomodoro Technique",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Study method alternating 25-minute focus blocks with short breaks",
            definition = "The Pomodoro Technique breaks study sessions into focused 25-minute intervals separated by 5-minute breaks to sustain concentration.",
            example = "Pair a 20-minute Kotlin lesson with one focused study block.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Pomodoro_Technique"
        ),
        GlossaryTerm(
            term = "Timeblocking",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Reserving fixed calendar hours for specific tasks",
            definition = "Timeblocking assigns concrete tasks to dedicated slots on a calendar rather than leaving an unscheduled to-do list.",
            example = "SkillPulse Study Plan implements daily timeblocking for lessons.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Timeblocking"
        ),
        GlossaryTerm(
            term = "Eisenhower Matrix",
            phonetic = null,
            partOfSpeech = "noun",
            shortDescription = "Four-quadrant grid separating urgent from important tasks",
            definition = "The Eisenhower Matrix categorizes tasks by urgency and importance so important long-term learning is scheduled before low-value interruptions.",
            example = "Place exam study and skill building in the Important quadrant.",
            sourceLabel = "Wikipedia",
            referenceUrl = "https://en.wikipedia.org/wiki/Time_management#The_Eisenhower_Method"
        )
    )

    val articlesByTag: Map<String, List<Article>> = mapOf(
        "kotlin" to listOf(
            Article("art_kt_1", "Kotlin Null Safety Patterns for Android UI", "Android Community", 5, "kotlin", "https://dev.to/t/kotlin"),
            Article("art_kt_2", "StateFlow and Coroutines in ViewModels", "Mobile Dev Notes", 6, "kotlin", "https://developer.android.com/kotlin/coroutines"),
            Article("art_kt_3", "Writing Clean Data Classes in Kotlin", "Kotlin Weekly", 4, "kotlin", "https://kotlinlang.org/docs/data-classes.html")
        ),
        "ux" to listOf(
            Article("art_ux_1", "Practical Color Contrast Checks for Mobile", "UI Craft", 4, "ux", "https://dev.to/t/ux"),
            Article("art_ux_2", "Designing Empty, Loading, and Error States", "Product Notes", 5, "ux", "https://m3.material.io/foundations"),
            Article("art_ux_3", "Wireframing Mobile Flows Before Coding", "Design Basics", 4, "ux", "https://dev.to/t/design")
        ),
        "sql" to listOf(
            Article("art_sql_1", "Understanding LEFT JOIN with Real Examples", "Data Journal", 5, "sql", "https://dev.to/t/sql"),
            Article("art_sql_2", "Database Normalization Explained Simply", "Backend Field Guide", 6, "sql", "https://dev.to/t/database"),
            Article("art_sql_3", "Writing Safe Queries in Android Room", "Android Data", 5, "sql", "https://developer.android.com/training/data-storage/room")
        ),
        "git" to listOf(
            Article("art_git_1", "Resolving Git Merge Conflicts Step by Step", "Dev Workflow", 4, "git", "https://dev.to/t/git"),
            Article("art_git_2", "Writing Clear Commit Messages", "Team Engineering", 3, "git", "https://dev.to/t/github")
        ),
        "design" to listOf(
            Article("art_des_1", "Auto Layout to Jetpack Compose Spacing", "Design Systems", 4, "design", "https://dev.to/t/design")
        ),
        "ai" to listOf(
            Article("art_ai_1", "Structured Prompting for Code Review", "Engineering Notes", 5, "ai", "https://dev.to/t/ai")
        ),
        "career" to listOf(
            Article("art_car_1", "How to Demo a Software Project Clearly", "Tech Speaking", 4, "career", "https://dev.to/t/career")
        ),
        "productivity" to listOf(
            Article("art_pro_1", "Timeblocking for Student Developers", "Focus Habits", 4, "productivity", "https://dev.to/t/productivity")
        )
    )

    fun initialEnrolledProgress(): Map<String, EnrolledSkillProgress> = mapOf(
        "skill_kotlin" to EnrolledSkillProgress(
            skillId = "skill_kotlin",
            completedLessonIds = setOf("kt_l1", "kt_l2"),
            passedExerciseIds = emptySet(),
            lessonCurrentPage = mapOf("kt_l1" to 4, "kt_l2" to 4, "kt_l3" to 1)
        ),
        "skill_uiux" to EnrolledSkillProgress(
            skillId = "skill_uiux",
            completedLessonIds = setOf("ux_l1"),
            passedExerciseIds = emptySet(),
            lessonCurrentPage = mapOf("ux_l1" to 4, "ux_l2" to 1)
        )
    )

    fun initialRecentActivities(): List<RecentActivity> = listOf(
        RecentActivity(
            id = "ra_1",
            skillId = "skill_kotlin",
            skillTitle = "Kotlin Fundamentals",
            itemId = "kt_l2",
            itemTitle = "Lesson 2 - Data Classes & Collections",
            itemType = StudyItemType.Lesson,
            completedLabel = "Completed recently"
        ),
        RecentActivity(
            id = "ra_2",
            skillId = "skill_uiux",
            skillTitle = "UI/UX Design Foundations",
            itemId = "ux_l1",
            itemTitle = "Lesson 1 - Visual Hierarchy & Wireframes",
            itemType = StudyItemType.Lesson,
            completedLabel = "Completed 2 days ago"
        ),
        RecentActivity(
            id = "ra_3",
            skillId = "skill_kotlin",
            skillTitle = "Kotlin Fundamentals",
            itemId = "kt_l1",
            itemTitle = "Lesson 1 - Null Safety & Types",
            itemType = StudyItemType.Lesson,
            completedLabel = "Completed 3 days ago"
        )
    )

    fun initialStudySessions(): List<StudySession> {
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val nextWeek = today.plusDays(3)
        return listOf(
            StudySession(
                id = "ss_1",
                skillId = "skill_kotlin",
                skillTitle = "Kotlin Fundamentals",
                itemId = "kt_l3",
                itemTitle = "Lesson 3 - Coroutines & StateFlow",
                itemType = StudyItemType.Lesson,
                durationMinutes = 20,
                date = today,
                time = LocalTime.of(16, 0)
            ),
            StudySession(
                id = "ss_2",
                skillId = "skill_uiux",
                skillTitle = "UI/UX Design Foundations",
                itemId = "ux_l2",
                itemTitle = "Lesson 2 - Usability Heuristics",
                itemType = StudyItemType.Lesson,
                durationMinutes = 15,
                date = today,
                time = LocalTime.of(19, 0)
            ),
            StudySession(
                id = "ss_3",
                skillId = "skill_kotlin",
                skillTitle = "Kotlin Fundamentals",
                itemId = "kt_ex1",
                itemTitle = "Exercise 1 - Android Kotlin Scenarios",
                itemType = StudyItemType.Exercise,
                durationMinutes = 10,
                date = tomorrow,
                time = LocalTime.of(16, 0)
            ),
            StudySession(
                id = "ss_4",
                skillId = "skill_sql",
                skillTitle = "SQL & Data Analytics",
                itemId = "sql_l1",
                itemTitle = "Lesson 1 - Filtering & Sorting Data",
                itemType = StudyItemType.Lesson,
                durationMinutes = 14,
                date = nextWeek,
                time = LocalTime.of(18, 30)
            )
        )
    }

    fun initialComments(currentUid: String, currentName: String): List<Comment> = listOf(
        Comment(
            id = "c_1",
            targetType = CommentTargetType.Skill,
            targetId = "skill_kotlin",
            targetTitle = "Kotlin Fundamentals",
            parentCommentId = null,
            userId = "user_nadia",
            userName = "Nadia Putri",
            content = "The safe call and Elvis operator examples made Retrofit null handling much clearer.",
            timestampLabel = "2 days ago",
            skillId = "skill_kotlin"
        ),
        Comment(
            id = "c_2",
            targetType = CommentTargetType.Skill,
            targetId = "skill_kotlin",
            targetTitle = "Kotlin Fundamentals",
            parentCommentId = "c_1",
            userId = "user_rafi",
            userName = "Rafi Pratama",
            content = "Agreed, pairing ?. with ?: avoided several crashes in my RecyclerView adapter.",
            timestampLabel = "1 day ago",
            skillId = "skill_kotlin"
        ),
        Comment(
            id = "c_3",
            targetType = CommentTargetType.Lesson,
            targetId = "kt_l1",
            targetTitle = "Kotlin Fundamentals · Lesson 1",
            parentCommentId = null,
            userId = currentUid,
            userName = currentName,
            content = "Reminder for myself: prefer val by default and avoid !! when parsing API responses.",
            timestampLabel = "1 day ago",
            skillId = "skill_kotlin",
            lessonId = "kt_l1"
        ),
        Comment(
            id = "c_4",
            targetType = CommentTargetType.Skill,
            targetId = "skill_uiux",
            targetTitle = "UI/UX Design Foundations",
            parentCommentId = null,
            userId = "user_nadia",
            userName = "Nadia Putri",
            content = "Checking contrast in sunlight caught two unreadable pastel labels in my prototype.",
            timestampLabel = "3 days ago",
            skillId = "skill_uiux"
        )
    )

    fun initialBookmarks(): List<BookmarkNote> = listOf(
        BookmarkNote(
            id = "bm_kt_l1_3",
            skillId = "skill_kotlin",
            skillTitle = "Kotlin Fundamentals",
            badgeCode = "KT",
            lessonId = "kt_l1",
            lessonTitle = "Lesson 1 - Null Safety & Types",
            pageNumber = 3,
            totalPages = 4,
            note = "Use user?.bio ?: \"No bio provided\" for safe fallback values in Compose UI."
        ),
        BookmarkNote(
            id = "bm_ux_l3_1",
            skillId = "skill_uiux",
            skillTitle = "UI/UX Design Foundations",
            badgeCode = "UX",
            lessonId = "ux_l3",
            lessonTitle = "Lesson 3 - Contrast & Design Systems",
            pageNumber = 1,
            totalPages = 4,
            note = "Maintain at least 4.5:1 contrast for body text across Light and Dark themes."
        )
    )
}
