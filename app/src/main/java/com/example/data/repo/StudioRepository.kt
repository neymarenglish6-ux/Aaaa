package com.example.data.repo

import com.example.data.db.JobDao
import com.example.data.db.JobEntity
import com.example.data.db.ProjectDao
import com.example.data.db.ProjectEntity
import com.example.data.db.ReportDao
import com.example.data.db.ReportEntity
import com.example.data.db.TemplateDao
import com.example.data.db.TemplateEntity
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserProfileState
import kotlinx.coroutines.flow.Flow

class StudioRepository(
    private val templateDao: TemplateDao,
    private val projectDao: ProjectDao,
    private val jobDao: JobDao,
    private val reportDao: ReportDao,
    private val preferences: UserPreferences,
) {
    val templates: Flow<List<TemplateEntity>> = templateDao.observeAll()
    val projects: Flow<List<ProjectEntity>> = projectDao.observeAll()
    val jobs: Flow<List<JobEntity>> = jobDao.observeAll()
    val reports: Flow<List<ReportEntity>> = reportDao.observeAll()
    val userProfile: Flow<UserProfileState> = preferences.profileFlow

    suspend fun saveProject(project: ProjectEntity) = projectDao.upsert(project)
    suspend fun getProject(id: String): ProjectEntity? = projectDao.getById(id)
    suspend fun deleteProject(id: String) = projectDao.deleteById(id)

    suspend fun addTemplate(template: TemplateEntity) = templateDao.insert(template)
    suspend fun deleteTemplate(id: String) = templateDao.deleteById(id)

    suspend fun upsertJob(job: JobEntity) = jobDao.upsert(job)
    suspend fun updateJobStatus(id: String, status: String, message: String, progress: Int) =
        jobDao.updateStatus(id, status, message, progress)
    suspend fun deleteJob(id: String) = jobDao.deleteById(id)

    suspend fun submitReport(report: ReportEntity) = reportDao.insert(report)
    suspend fun resolveReport(id: String) = reportDao.updateStatus(id, "RESOLVED")
    suspend fun deleteReport(id: String) = reportDao.deleteById(id)

    suspend fun toggleFavorite(templateId: String) = preferences.toggleFavorite(templateId)
    suspend fun adjustCredits(delta: Int) = preferences.adjustCredits(delta)
    suspend fun updateDisplayName(name: String) = preferences.updateDisplayName(name)
    suspend fun setPlan(plan: String) = preferences.setPlan(plan)
    suspend fun setAdminUnlocked(unlocked: Boolean) = preferences.setAdminUnlocked(unlocked)
    suspend fun setVideoProviderLabel(provider: String) = preferences.setVideoProviderLabel(provider)
}
