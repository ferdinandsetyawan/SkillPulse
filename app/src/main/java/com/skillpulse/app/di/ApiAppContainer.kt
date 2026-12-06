package com.skillpulse.app.di

import android.content.Context
import com.skillpulse.app.data.local.InMemoryGlossaryCache
import com.skillpulse.app.data.remote.api.RetrofitClient
import com.skillpulse.app.data.repository.ApiSkillRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.LocalSettingRepository
import com.skillpulse.app.data.repository.RealGlossaryRepository
import com.skillpulse.app.data.repository.SettingsRepository
import com.skillpulse.app.data.repository.SkillRepository

class ApiAppContainer(
    context: Context,
    private val fake: AppContainer = FakeAppContainer()
) : AppContainer by fake {
    override val skillRepository: SkillRepository = ApiSkillRepository(
        delegate = fake.skillRepository,
        devToApi = RetrofitClient.devToApi
    )

    override val glossaryRepository: GlossaryRepository = RealGlossaryRepository(
        dictionaryApi = RetrofitClient.dictionaryApi,
        wikipediaApi = RetrofitClient.wikipediaApi,
        cache = InMemoryGlossaryCache()
    )

    override val settingsRepository: SettingsRepository = LocalSettingRepository(context.applicationContext)
}