package com.skillpulse.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skillpulse.app.di.AppContainer
import com.skillpulse.app.ui.components.BottomNavTab
import com.skillpulse.app.ui.components.SkillPulseBottomNavBar
import com.skillpulse.app.ui.screens.auth.AuthViewModel
import com.skillpulse.app.ui.screens.auth.SignInScreen
import com.skillpulse.app.ui.screens.auth.SignUpScreen
import com.skillpulse.app.ui.screens.exercise.ExerciseScreen
import com.skillpulse.app.ui.screens.exercise.ExerciseViewModel
import com.skillpulse.app.ui.screens.home.HomeScreen
import com.skillpulse.app.ui.screens.home.HomeViewModel
import com.skillpulse.app.ui.screens.introquiz.IntroQuizQuestionScreen
import com.skillpulse.app.ui.screens.introquiz.IntroQuizResultScreen
import com.skillpulse.app.ui.screens.introquiz.IntroQuizViewModel
import com.skillpulse.app.ui.screens.introquiz.IntroQuizWelcomeScreen
import com.skillpulse.app.ui.screens.learn.LearnScreen
import com.skillpulse.app.ui.screens.learn.LearnViewModel
import com.skillpulse.app.ui.screens.lesson.LessonDetailScreen
import com.skillpulse.app.ui.screens.lesson.LessonDetailViewModel
import com.skillpulse.app.ui.screens.overview.SkillOverviewScreen
import com.skillpulse.app.ui.screens.overview.SkillOverviewViewModel
import com.skillpulse.app.ui.screens.search.SearchMode
import com.skillpulse.app.ui.screens.search.SearchScreen
import com.skillpulse.app.ui.screens.search.SearchViewModel
import com.skillpulse.app.ui.screens.settings.EditProfileScreen
import com.skillpulse.app.ui.screens.settings.MyBookmarksScreen
import com.skillpulse.app.ui.screens.settings.MyCommentsScreen
import com.skillpulse.app.ui.screens.settings.SettingsScreen
import com.skillpulse.app.ui.screens.settings.SettingsViewModel
import com.skillpulse.app.ui.screens.splash.SplashScreen
import com.skillpulse.app.ui.screens.studyplan.StudyPlanScreen
import com.skillpulse.app.ui.screens.studyplan.StudyPlanViewModel

object Routes {
    const val Splash = "splash"
    const val SignIn = "signin"
    const val SignUp = "signup"
    const val IntroWelcome = "intro_welcome"
    const val IntroQuestions = "intro_questions"
    const val IntroResult = "intro_result"
    const val Home = "home"
    const val Learn = "learn"
    const val Search = "search"
    const val Settings = "settings"
    const val StudyPlan = "study_plan"
    const val EditProfile = "edit_profile"
    const val MyComments = "my_comments"
    const val MyBookmarks = "my_bookmarks"

    fun overview(skillId: String) = "overview/$skillId"
    fun lesson(skillId: String, lessonId: String, page: Int = 1) =
        "lesson/$skillId/$lessonId?page=$page"
    fun exercise(skillId: String, exerciseId: String) = "exercise/$skillId/$exerciseId"
}

@Composable
fun SkillPulseNavGraph(
    container: AppContainer
) {
    val navController = rememberNavController()
    val currentUser by container.authRepository.currentUser.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topLevelRoutes = setOf(Routes.Home, Routes.Learn, Routes.Search, Routes.Settings)
    val showBottomBar = currentRoute in topLevelRoutes

    val introQuizViewModel: IntroQuizViewModel = viewModel(
        factory = IntroQuizViewModel.factory(
            authRepository = container.authRepository,
            skillRepository = container.skillRepository
        )
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(
            authRepository = container.authRepository,
            communityRepository = container.communityRepository,
            settingsRepository = container.settingsRepository
        )
    )
    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.factory(
            skillRepository = container.skillRepository,
            glossaryRepository = container.glossaryRepository,
            communityRepository = container.communityRepository
        )
    )

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.Home) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                SkillPulseBottomNavBar(
                    currentRoute = currentRoute ?: Routes.Home,
                    onTabSelected = { tab ->
                        when (tab) {
                            BottomNavTab.Home -> navigateTopTab(Routes.Home)
                            BottomNavTab.Learn -> navigateTopTab(Routes.Learn)
                            BottomNavTab.Search -> navigateTopTab(Routes.Search)
                            BottomNavTab.Settings -> navigateTopTab(Routes.Settings)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Routes.Splash
            ) {
                composable(Routes.Splash) {
                    SplashScreen(
                        currentUser = currentUser,
                        onNavigateToSignIn = {
                            navController.navigate(Routes.SignIn) {
                                popUpTo(Routes.Splash) { inclusive = true }
                            }
                        },
                        onNavigateToIntroQuiz = {
                            navController.navigate(Routes.IntroWelcome) {
                                popUpTo(Routes.Splash) { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            navController.navigate(Routes.Home) {
                                popUpTo(Routes.Splash) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.SignIn) {
                    val vm: AuthViewModel = viewModel(
                        factory = AuthViewModel.factory(container.authRepository)
                    )
                    SignInScreen(
                        viewModel = vm,
                        isFirebaseMode = container.isFirebaseMode,
                        onSignedIn = { user ->
                            val target = if (user.onboardingCompleted) Routes.Home else Routes.IntroWelcome
                            if (target == Routes.IntroWelcome) {
                                introQuizViewModel.reset()
                            }
                            navController.navigate(target) {
                                popUpTo(Routes.SignIn) { inclusive = true }
                            }
                        },
                        onNavigateToSignUp = {
                            navController.navigate(Routes.SignUp)
                        }
                    )
                }

                composable(Routes.SignUp) {
                    val vm: AuthViewModel = viewModel(
                        factory = AuthViewModel.factory(container.authRepository)
                    )
                    SignUpScreen(
                        viewModel = vm,
                        isFirebaseMode = container.isFirebaseMode,
                        onSignedUp = { user ->
                            val target = if (user.onboardingCompleted) Routes.Home else Routes.IntroWelcome
                            if (target == Routes.IntroWelcome) {
                                introQuizViewModel.reset()
                            }
                            navController.navigate(target) {
                                popUpTo(Routes.SignIn) { inclusive = true }
                            }
                        },
                        onNavigateToSignIn = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.IntroWelcome) {
                    IntroQuizWelcomeScreen(
                        viewModel = introQuizViewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.Home) {
                                    popUpTo(Routes.IntroWelcome) { inclusive = true }
                                }
                            }
                        },
                        onStartQuiz = { navController.navigate(Routes.IntroQuestions) },
                        onSkipToHome = {
                            navController.navigate(Routes.Home) {
                                popUpTo(Routes.IntroWelcome) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.IntroQuestions) {
                    IntroQuizQuestionScreen(
                        viewModel = introQuizViewModel,
                        onBack = { navController.popBackStack() },
                        onQuizCompleted = { navController.navigate(Routes.IntroResult) }
                    )
                }

                composable(Routes.IntroResult) {
                    IntroQuizResultScreen(
                        viewModel = introQuizViewModel,
                        onOpenSkillOverview = { skillId ->
                            navController.navigate(Routes.Home) {
                                popUpTo(Routes.IntroWelcome) { inclusive = true }
                            }
                            navController.navigate(Routes.overview(skillId))
                        },
                        onBrowseAllSkills = {
                            navController.navigate(Routes.Home) {
                                popUpTo(Routes.IntroWelcome) { inclusive = true }
                            }
                            navigateTopTab(Routes.Search)
                        },
                        onGoHome = {
                            navController.navigate(Routes.Home) {
                                popUpTo(Routes.IntroWelcome) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.Home) {
                    val vm: HomeViewModel = viewModel(
                        factory = HomeViewModel.factory(
                            authRepository = container.authRepository,
                            skillRepository = container.skillRepository,
                            studyPlanRepository = container.studyPlanRepository
                        )
                    )
                    HomeScreen(
                        viewModel = vm,
                        onSeeAllStudyPlan = { navController.navigate(Routes.StudyPlan) },
                        onOpenLesson = { skillId, lessonId ->
                            navController.navigate(Routes.lesson(skillId, lessonId))
                        },
                        onOpenExercise = { skillId, exerciseId ->
                            navController.navigate(Routes.exercise(skillId, exerciseId))
                        },
                        onBrowseSkills = {
                            searchViewModel.setMode(SearchMode.Skills)
                            navigateTopTab(Routes.Search)
                        }
                    )
                }

                composable(Routes.Learn) {
                    val vm: LearnViewModel = viewModel(
                        factory = LearnViewModel.factory(container.skillRepository)
                    )
                    LearnScreen(
                        viewModel = vm,
                        onOpenLesson = { skillId, lessonId ->
                            navController.navigate(Routes.lesson(skillId, lessonId))
                        },
                        onOpenExercise = { skillId, exerciseId ->
                            navController.navigate(Routes.exercise(skillId, exerciseId))
                        },
                        onBrowseAllSkills = {
                            searchViewModel.setMode(SearchMode.Skills)
                            navigateTopTab(Routes.Search)
                        }
                    )
                }

                composable(Routes.Search) {
                    SearchScreen(
                        viewModel = searchViewModel,
                        onOpenSkillOverview = { skillId ->
                            navController.navigate(Routes.overview(skillId))
                        }
                    )
                }

                composable(
                    route = "overview/{skillId}",
                    arguments = listOf(navArgument("skillId") { type = NavType.StringType })
                ) { entry ->
                    val skillId = entry.arguments?.getString("skillId") ?: ""
                    val vm: SkillOverviewViewModel = viewModel(
                        factory = SkillOverviewViewModel.factory(
                            skillId = skillId,
                            authRepository = container.authRepository,
                            skillRepository = container.skillRepository,
                            communityRepository = container.communityRepository
                        )
                    )
                    SkillOverviewScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onNavigateToLearn = {
                            navController.navigate(Routes.Learn) {
                                popUpTo(Routes.Home) { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(
                    route = "lesson/{skillId}/{lessonId}?page={page}",
                    arguments = listOf(
                        navArgument("skillId") { type = NavType.StringType },
                        navArgument("lessonId") { type = NavType.StringType },
                        navArgument("page") {
                            type = NavType.IntType
                            defaultValue = 1
                        }
                    )
                ) { entry ->
                    val skillId = entry.arguments?.getString("skillId") ?: ""
                    val lessonId = entry.arguments?.getString("lessonId") ?: ""
                    val initialPage = entry.arguments?.getInt("page") ?: 1
                    val vm: LessonDetailViewModel = viewModel(
                        factory = LessonDetailViewModel.factory(
                            skillId = skillId,
                            lessonId = lessonId,
                            initialPageNumber = initialPage,
                            authRepository = container.authRepository,
                            skillRepository = container.skillRepository,
                            communityRepository = container.communityRepository,
                            glossaryRepository = container.glossaryRepository
                        )
                    )
                    LessonDetailScreen(
                        viewModel = vm,
                        onExitToLearn = { navController.popBackStack() }
                    )
                }

                composable(
                    route = "exercise/{skillId}/{exerciseId}",
                    arguments = listOf(
                        navArgument("skillId") { type = NavType.StringType },
                        navArgument("exerciseId") { type = NavType.StringType }
                    )
                ) { entry ->
                    val skillId = entry.arguments?.getString("skillId") ?: ""
                    val exerciseId = entry.arguments?.getString("exerciseId") ?: ""
                    val vm: ExerciseViewModel = viewModel(
                        factory = ExerciseViewModel.factory(
                            skillId = skillId,
                            exerciseId = exerciseId,
                            skillRepository = container.skillRepository
                        )
                    )
                    ExerciseScreen(
                        viewModel = vm,
                        onExitToLearn = { navController.popBackStack() }
                    )
                }

                composable(Routes.StudyPlan) {
                    val vm: StudyPlanViewModel = viewModel(
                        factory = StudyPlanViewModel.factory(
                            studyPlanRepository = container.studyPlanRepository,
                            skillRepository = container.skillRepository
                        )
                    )
                    StudyPlanScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onOpenLesson = { skillId, lessonId ->
                            navController.navigate(Routes.lesson(skillId, lessonId))
                        },
                        onOpenExercise = { skillId, exerciseId ->
                            navController.navigate(Routes.exercise(skillId, exerciseId))
                        }
                    )
                }

                composable(Routes.Settings) {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        onEditProfile = { navController.navigate(Routes.EditProfile) },
                        onMyComments = { navController.navigate(Routes.MyComments) },
                        onMyBookmarks = { navController.navigate(Routes.MyBookmarks) },
                        onLoggedOut = {
                            introQuizViewModel.reset()
                            navController.navigate(Routes.SignIn) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.EditProfile) {
                    EditProfileScreen(
                        viewModel = settingsViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.MyComments) {
                    MyCommentsScreen(
                        viewModel = settingsViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSkillOverview = { skillId ->
                            navController.navigate(Routes.overview(skillId))
                        },
                        onOpenLesson = { skillId, lessonId ->
                            navController.navigate(Routes.lesson(skillId, lessonId))
                        }
                    )
                }

                composable(Routes.MyBookmarks) {
                    MyBookmarksScreen(
                        viewModel = settingsViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenLessonPage = { skillId, lessonId, page ->
                            navController.navigate(Routes.lesson(skillId, lessonId, page))
                        },
                        onOpenGlossarySearch = {
                            searchViewModel.setMode(SearchMode.Glossary)
                            navController.navigate(Routes.Search) {
                                popUpTo(Routes.Home) { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    }
}
