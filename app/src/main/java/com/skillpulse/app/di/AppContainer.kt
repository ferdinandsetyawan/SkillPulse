package com.skillpulse.app.di

import com.skillpulse.app.data.fake.FakeAuthRepository
import com.skillpulse.app.data.fake.FakeCommunityRepository
import com.skillpulse.app.data.fake.FakeGlossaryRepository
import com.skillpulse.app.data.fake.FakeSettingsRepository
import com.skillpulse.app.data.fake.FakeSkillRepository
import com.skillpulse.app.data.fake.FakeStudyPlanRepository
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.SettingsRepository
import com.skillpulse.app.data.repository.SkillRepository
import com.skillpulse.app.data.repository.StudyPlanRepository

interface AppContainer {
    val authRepository: AuthRepository
    val skillRepository: SkillRepository
    val studyPlanRepository: StudyPlanRepository
    val communityRepository: CommunityRepository
    val glossaryRepository: GlossaryRepository
    val settingsRepository: SettingsRepository
}

class FakeAppContainer : AppContainer {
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
