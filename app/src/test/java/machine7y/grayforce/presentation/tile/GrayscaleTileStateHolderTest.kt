package machine7y.grayforce.presentation.tile

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.usecase.SwitchGrayscaleUseCase
import org.junit.Test

private const val USE_CASE_TIMEOUT_MILLIS = 1L

@OptIn(ExperimentalCoroutinesApi::class)
class GrayscaleTileStateHolderTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val switchGrayscaleUseCase = mockk<SwitchGrayscaleUseCase>()

    // The real device setting. The observer reports a change only when a test emits it, like a late onChange.
    private var isSettingEnabled = false
    private val observedGrayscaleFlow = MutableSharedFlow<Boolean>()

    @Test
    fun `observed setting change updates tile`() = runTest {
        stubDevice()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(createHolder(), tileActiveList)

        observedGrayscaleFlow.emit(true)

        assertThat(tileActiveList).containsExactly(false, true).inOrder()
    }

    @Test
    fun `click shows target state before switch runs`() = runTest {
        stubDevice()
        stubSwitchTogglesSetting()
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()

        assertThat(tileActiveList).containsExactly(false, true).inOrder()
        coVerify(exactly = 0) { switchGrayscaleUseCase() }
    }

    @Test
    fun `click keeps target state without flashing old one when observer reports change after switch`() = runTest {
        stubDevice()
        stubSwitchTogglesSetting()
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        runCurrent()
        observedGrayscaleFlow.emit(true)

        assertThat(tileActiveList).containsExactly(false, true).inOrder()
    }

    @Test
    fun `click rolls back when switch throws`() = runTest {
        stubDevice()
        coEvery { switchGrayscaleUseCase() } throws SecurityException("permission revoked")
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        runCurrent()

        assertThat(tileActiveList).containsExactly(false, true, false).inOrder()
    }

    @Test
    fun `click rolls back when switch leaves setting unchanged`() = runTest {
        stubDevice()
        coJustRun { switchGrayscaleUseCase() }
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        runCurrent()

        assertThat(tileActiveList).containsExactly(false, true, false).inOrder()
    }

    @Test
    fun `click rolls back when switch times out`() = runTest {
        stubDevice()
        stubSwitchTimesOut()
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        runPastUseCaseTimeout()

        assertThat(tileActiveList).containsExactly(false, true, false).inOrder()
    }

    @Test
    fun `switch completes without cancellation when use case times out`() = runTest {
        stubDevice()
        stubSwitchTimesOut()
        val applicationScope = createApplicationScope()
        val holder = createHolder(applicationScope)

        holder.onClick()
        val switchJob = applicationScope.coroutineContext.job.children.single()
        runPastUseCaseTimeout()

        assertThat(switchJob.isCompleted).isTrue()
        assertThat(switchJob.isCancelled).isFalse()
    }

    @Test
    fun `switch rethrows cancellation from use case`() = runTest {
        stubDevice()
        coEvery { switchGrayscaleUseCase() } throws CancellationException("cancelled")
        val applicationScope = createApplicationScope()
        val holder = createHolder(applicationScope)

        holder.onClick()
        val switchJob = applicationScope.coroutineContext.job.children.single()
        runCurrent()

        assertThat(switchJob.isCancelled).isTrue()
    }

    @Test
    fun `click is ignored while switch is in progress`() = runTest {
        stubDevice()
        stubSwitchTogglesSetting()
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        holder.onClick()
        runCurrent()

        assertThat(tileActiveList).containsExactly(false, true).inOrder()
        coVerify(exactly = 1) { switchGrayscaleUseCase() }
    }

    @Test
    fun `click after finished switch starts new switch`() = runTest {
        stubDevice()
        stubSwitchTogglesSetting()
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        runCurrent()
        holder.onClick()
        runCurrent()

        assertThat(tileActiveList).containsExactly(false, true, false).inOrder()
        coVerify(exactly = 2) { switchGrayscaleUseCase() }
    }

    @Test
    fun `click targets opposite of real setting when tile shows stale state`() = runTest {
        stubDevice()
        coJustRun { switchGrayscaleUseCase() }
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)
        isSettingEnabled = true

        holder.onClick()

        assertThat(tileActiveList).containsExactly(false)
    }

    @Test
    fun `click is ignored without permission`() = runTest {
        stubDevice(hasPermission = false)
        val holder = createHolder()
        val tileActiveList = mutableListOf<Boolean>()
        subscribe(holder, tileActiveList)

        holder.onClick()
        runCurrent()

        assertThat(tileActiveList).containsExactly(false)
        coVerify(exactly = 0) { switchGrayscaleUseCase() }
    }

    @Test
    fun `tile is inactive without permission when grayscale is enabled`() = runTest {
        stubDevice(hasPermission = false)
        isSettingEnabled = true
        val tileActiveList = mutableListOf<Boolean>()

        subscribe(createHolder(), tileActiveList)

        assertThat(tileActiveList).containsExactly(false)
    }

    @Test
    fun `new subscriber sees target state while switch started before panel closed is in progress`() = runTest {
        stubDevice()
        coEvery { switchGrayscaleUseCase() } coAnswers { awaitCancellation() }
        val holder = createHolder()
        val firstSubscription = subscribe(holder)
        holder.onClick()
        runCurrent()
        firstSubscription.cancel()
        val tileActiveList = mutableListOf<Boolean>()

        subscribe(holder, tileActiveList)

        assertThat(tileActiveList).containsExactly(true)
    }

    @Test
    fun `new subscriber sees setting changed while nobody observed it`() = runTest {
        stubDevice()
        val holder = createHolder()
        subscribe(holder).cancel()
        isSettingEnabled = true
        val tileActiveList = mutableListOf<Boolean>()

        subscribe(holder, tileActiveList)

        assertThat(tileActiveList).containsExactly(true)
    }

    private fun stubDevice(hasPermission: Boolean = true) {
        every { deviceSettingsRepository.hasWriteSecureSettingsPermission() } returns hasPermission
        every { deviceSettingsRepository.isGrayscaleEnabled() } answers { isSettingEnabled }
        every { deviceSettingsRepository.grayscaleEnabledFlow() } returns observedGrayscaleFlow
    }

    private fun stubSwitchTogglesSetting() {
        coEvery { switchGrayscaleUseCase() } coAnswers { isSettingEnabled = !isSettingEnabled }
    }

    private fun stubSwitchTimesOut() {
        coEvery { switchGrayscaleUseCase() } coAnswers { withTimeout(USE_CASE_TIMEOUT_MILLIS) { awaitCancellation() } }
    }

    private fun TestScope.runPastUseCaseTimeout() {
        runCurrent()
        advanceTimeBy(USE_CASE_TIMEOUT_MILLIS)
        runCurrent()
    }

    /**
     * Background work on the test scheduler: a switch stays queued until runCurrent, so a test sees the state before
     * it runs. advanceUntilIdle of the test scope skips background work, so delays are passed with advanceTimeBy.
     */
    private fun TestScope.createApplicationScope() =
        CoroutineScope(backgroundScope.coroutineContext + SupervisorJob(backgroundScope.coroutineContext.job))

    private fun TestScope.createHolder(applicationScope: CoroutineScope = createApplicationScope()) =
        GrayscaleTileStateHolder(
            deviceSettingsRepository = deviceSettingsRepository,
            switchGrayscaleUseCase = switchGrayscaleUseCase,
            applicationScope = applicationScope,
        )

    private fun TestScope.subscribe(
        holder: GrayscaleTileStateHolder,
        tileActiveList: MutableList<Boolean> = mutableListOf(),
    ): Job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        holder.tileActiveFlow().toList(tileActiveList)
    }
}
