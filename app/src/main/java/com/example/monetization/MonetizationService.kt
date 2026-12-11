package com.example.monetization

import com.example.game.RewardType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AdOverlayState {
    data object Hidden : AdOverlayState
    data class RewardedPreview(
        val rewardType: RewardType,
        val onRewardEarned: () -> Unit
    ) : AdOverlayState

    data class InterstitialPreview(
        val levelNumber: Int,
        val onDismissed: () -> Unit
    ) : AdOverlayState
}

/**
 * Clean monetization abstraction ready to swap for Google AdMob SDK calls.
 */
interface MonetizationService {
    val adOverlayState: StateFlow<AdOverlayState>
    fun showRewardedAd(rewardType: RewardType, onRewardEarned: () -> Unit)
    fun showInterstitialAd(completedLevelCount: Int, onDismissed: () -> Unit)
    fun shouldTriggerInterstitial(completedLevelCount: Int): Boolean
    fun dismissOverlay(grantReward: Boolean)
}

/**
 * Simulated test monetization wrapper displaying clean AdMob-ready preview modals.
 */
class SimulatedMonetizationService : MonetizationService {

    companion object {
        const val INTERSTITIAL_CADENCE = 3
        const val EXTRA_LIFE_COIN_COST = 50
        const val HINT_COIN_COST = 30
        const val NUDGE_COIN_COST = 40
    }

    private val _adOverlayState = MutableStateFlow<AdOverlayState>(AdOverlayState.Hidden)
    override val adOverlayState: StateFlow<AdOverlayState> = _adOverlayState.asStateFlow()

    override fun showRewardedAd(rewardType: RewardType, onRewardEarned: () -> Unit) {
        _adOverlayState.value = AdOverlayState.RewardedPreview(
            rewardType = rewardType,
            onRewardEarned = onRewardEarned
        )
    }

    override fun showInterstitialAd(completedLevelCount: Int, onDismissed: () -> Unit) {
        _adOverlayState.value = AdOverlayState.InterstitialPreview(
            levelNumber = completedLevelCount,
            onDismissed = onDismissed
        )
    }

    override fun shouldTriggerInterstitial(completedLevelCount: Int): Boolean =
        completedLevelCount > 0 && completedLevelCount % INTERSTITIAL_CADENCE == 0

    override fun dismissOverlay(grantReward: Boolean) {
        val current = _adOverlayState.value
        _adOverlayState.value = AdOverlayState.Hidden
        when (current) {
            is AdOverlayState.RewardedPreview -> {
                if (grantReward) current.onRewardEarned()
            }
            is AdOverlayState.InterstitialPreview -> {
                current.onDismissed()
            }
            AdOverlayState.Hidden -> Unit
        }
    }
}
