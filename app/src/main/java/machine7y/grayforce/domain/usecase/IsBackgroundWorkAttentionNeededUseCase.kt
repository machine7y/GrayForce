package machine7y.grayforce.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.SettingsRepository

class IsBackgroundWorkAttentionNeededUseCase @Inject constructor(
    private val getBackgroundWorkStatusUseCase: GetBackgroundWorkStatusUseCase,
    private val settingsRepository: SettingsRepository,
) : BaseNoParamUseCase<Boolean>() {

    override suspend fun execute(): Boolean =
        getBackgroundWorkStatusUseCase().isAttentionNeeded(settingsRepository.backgroundWorkInfoViewedFlow().first())
}
