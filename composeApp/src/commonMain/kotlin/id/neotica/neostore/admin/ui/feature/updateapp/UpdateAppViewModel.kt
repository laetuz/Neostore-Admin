package id.neotica.neostore.admin.ui.feature.updateapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.neotica.neostore.admin.domain.model.UpdateAppRequest
import id.neotica.neostore.admin.domain.remote.CategoriesRepository
import id.neotica.neostore.admin.domain.remote.FileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UpdateAppViewModel(
    private val repo: FileRepository,
    private val categoriesRepo: CategoriesRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(UpdateAppUiState())
    val uiState = _uiState.asStateFlow()

    init { loadCategories() }

    fun loadCategories() = viewModelScope.launch {
        categoriesRepo.getCategories().onSuccess { cats ->
            _uiState.update { it.copy(categories = cats) }
        }
    }

    fun setPackageName(packageName: String) = _uiState.update { it.copy(packageName = packageName) }
    fun setTitle(title: String) = _uiState.update { it.copy(title = title) }
    fun setDescription(description: String) = _uiState.update { it.copy(description = description) }
    fun setCategorySlug(slug: String?) = _uiState.update { it.copy(categorySlug = slug) }
    fun addSecondaryCategory(slug: String?) {
        if (slug == null) return
        _uiState.update { it.copy(secondaryCategorySlugs = (it.secondaryCategorySlugs + slug).distinct()) }
    }
    fun removeSecondaryCategory(slug: String) = _uiState.update {
        it.copy(secondaryCategorySlugs = it.secondaryCategorySlugs - slug)
    }
    fun setIconUrl(iconUrl: String) = _uiState.update { it.copy(iconUrl = iconUrl) }
    fun setDeveloper(developer: String) = _uiState.update { it.copy(developer = developer) }
    fun setGithubRepo(githubRepo: String) = _uiState.update { it.copy(githubRepo = githubRepo) }

    fun clear() {
        _uiState.update { UpdateAppUiState() }
        loadCategories()
    }

    fun getAppDetail() = viewModelScope.launch {
        val response = repo.getAppDetail(_uiState.value.packageName)

        response.onSuccess { data ->
            val categories = _uiState.value.categories
            val matching = categories.firstOrNull { it.slug.equals(data.category, ignoreCase = true) }
            _uiState.update { it.copy(
                isLoading = false,
                title = data.title,
                description = data.description ?: "",
                categorySlug = matching?.slug ?: data.category,
                secondaryCategorySlugs = data.categories,
                iconUrl = data.iconUrl ?: "",
                developer = data.developer ?: "",
                githubRepo = data.githubRepo ?: ""
            ) }
        }
            .onFailure { error ->
                _uiState.update { it.copy(isLoading = false, statusMessage = "Failed: $error") }
            }
    }

    fun updateApp() {
        val currentState = _uiState.value

        if (currentState.isLoading || currentState.packageName.isBlank() || currentState.title.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Please fill in Package Name and Title!") }
            return
        }

        _uiState.update { it.copy(statusMessage = "Updating app...") }

        viewModelScope.launch {
            val updateAppRequest = UpdateAppRequest(
                title = currentState.title,
                description = currentState.description,
                category = currentState.categorySlug ?: "",
                categories = currentState.secondaryCategorySlugs,
                iconUrl = currentState.iconUrl,
                developer = currentState.developer.ifBlank { null },
                githubRepo = currentState.githubRepo.ifBlank { null }
            )

            val updateResult = repo.updateApp(currentState.packageName, updateAppRequest)

            updateResult.onSuccess {
                _uiState.update { it.copy(isLoading = false, statusMessage = "Updated.") }
            }.onFailure { error -> _uiState.update { it.copy(isLoading = false, statusMessage = "Failed updating app: $error") } }
        }
    }
}