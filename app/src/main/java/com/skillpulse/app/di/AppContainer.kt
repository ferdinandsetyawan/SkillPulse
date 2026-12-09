package com.skillpulse.app.di

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.skillpulse.app.data.fake.FakeAuthRepository
import com.skillpulse.app.data.fake.FakeCommunityRepository
import com.skillpulse.app.data.fake.FakeGlossaryRepository
import com.skillpulse.app.data.fake.FakeSettingsRepository
import com.skillpulse.app.data.fake.FakeSkillRepository
import com.skillpulse.app.data.fake.FakeStudyPlanRepository
import com.skillpulse.app.data.local.DataStoreSettingsRepository
import com.skillpulse.app.data.local.RoomCommunityRepository
import com.skillpulse.app.data.local.RoomRetrofitGlossaryRepository
import com.skillpulse.app.data.local.RoomRetrofitSkillRepository
import com.skillpulse.app.data.local.RoomStudyPlanRepository
import com.skillpulse.app.data.local.UserProfileCache
import com.skillpulse.app.data.local.db.SkillPulseDatabase
import com.skillpulse.app.data.remote.NetworkClient
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.FirebaseAuthRepository
import com.skillpulse.app.data.repository.FirestoreCommunityRepository
import com.skillpulse.app.data.repository.FirestoreSkillRepository
import com.skillpulse.app.data.repository.FirestoreStudyPlanRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.SettingsRepository
import com.skillpulse.app.data.repository.SkillRepository
import com.skillpulse.app.data.repository.StudyPlanRepository
import com.skillpulse.app.notifications.StudyReminderScheduler

interface AppContainer {
    val isFirebaseMode: Boolean
    val authRepository: AuthRepository
    val skillRepository: SkillRepository
    val studyPlanRepository: StudyPlanRepository
    val communityRepository: CommunityRepository
    val glossaryRepository: GlossaryRepository
    val settingsRepository: SettingsRepository
}

class FakeAppContainer : AppContainer {
    override val isFirebaseMode: Boolean = false
    private val fakeSkillRepository = FakeSkillRepository()

    override val authRepository: AuthRepository = FakeAuthRepository { profile ->
        when {
            profile == null -> Unit
            profile.uid == "uid_demo" -> fakeSkillRepository.restoreDemoUserProgress()
            !profile.onboardingCompleted -> fakeSkillRepository.resetForNewUser()
        }
    }

    override val skillRepository: SkillRepository = fakeSkillRepository

    override val studyPlanRepository: StudyPlanRepository = FakeStudyPlanRepository {
        fakeSkillRepository.skills.value
    }

    override val communityRepository: CommunityRepository = FakeCommunityRepository()
    override val glossaryRepository: GlossaryRepository = FakeGlossaryRepository()
    override val settingsRepository: SettingsRepository = FakeSettingsRepository()
}

class LocalAppContainer(
    context: Context,
    reminderScheduler: StudyReminderScheduler = StudyReminderScheduler(context.applicationContext)
) : AppContainer {
    private val appContext = context.applicationContext
    private val database = SkillPulseDatabase.getInstance(appContext)
    private val firebaseReady: Boolean = FirebaseApp.getApps(appContext).isNotEmpty()
    override val isFirebaseMode: Boolean = firebaseReady

    private val dataStoreSettings = DataStoreSettingsRepository(appContext)

    private val persistentSkillDelegate = RoomRetrofitSkillRepository(
        progressDao = database.skillProgressDao(),
        cacheDao = database.cacheDao(),
        devToApi = NetworkClient.devToApi,
        settingsRepository = dataStoreSettings
    )

    override val authRepository: AuthRepository = if (firebaseReady) {
        FirebaseAuthRepository(
            auth = FirebaseAuth.getInstance(),
            firestore = FirebaseFirestore.getInstance(),
            cache = UserProfileCache(appContext)
        )
    } else {
        FakeAuthRepository { profile ->
            when {
                profile == null -> Unit
                profile.uid == "uid_demo" -> persistentSkillDelegate.restoreDemoUserProgress()
                !profile.onboardingCompleted -> persistentSkillDelegate.resetForNewUser()
            }
        }
    }

    override val skillRepository: SkillRepository = if (firebaseReady) {
        FirestoreSkillRepository(
            delegate = persistentSkillDelegate,
            firestore = FirebaseFirestore.getInstance(),
            authRepository = authRepository
        )
    } else {
        persistentSkillDelegate
    }

    override val studyPlanRepository: StudyPlanRepository = if (firebaseReady) {
        FirestoreStudyPlanRepository(
            firestore = FirebaseFirestore.getInstance(),
            authRepository = authRepository,
            skillProvider = { persistentSkillDelegate.skills.value }
        )
    } else {
        RoomStudyPlanRepository(
            sessionDao = database.studySessionDao(),
            skillProvider = { persistentSkillDelegate.skills.value },
            reminderScheduler = reminderScheduler,
            remindersEnabledProvider = { dataStoreSettings.studyRemindersEnabled.value },
            settingsRepository = dataStoreSettings
        )
    }

    override val communityRepository: CommunityRepository = if (firebaseReady) {
        FirestoreCommunityRepository(
            firestore = FirebaseFirestore.getInstance(),
            authRepository = authRepository
        )
    } else {
        RoomCommunityRepository(
            communityDao = database.communityDao(),
            settingsRepository = dataStoreSettings
        )
    }

    override val glossaryRepository: GlossaryRepository = RoomRetrofitGlossaryRepository(
        cacheDao = database.cacheDao(),
        dictionaryApi = NetworkClient.freeDictionaryApi,
        wikipediaApi = NetworkClient.wikipediaSummaryApi
    )

    override val settingsRepository: SettingsRepository = dataStoreSettings
}
