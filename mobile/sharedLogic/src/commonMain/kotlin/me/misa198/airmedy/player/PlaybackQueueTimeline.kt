package me.misa198.airmedy.player

import kotlin.random.Random

/** Persistent three-tier identity used by Music's native queue and BitChord's queue presentation. */
enum class PlaybackQueueTier { USER_QUEUE, CONTEXT, AUTOPLAY }

/** Index permutation and target produced by a semantic queue jump. */
data class PlaybackQueueJumpPlan(
    val isPureSeek: Boolean,
    val newOrderIndices: List<Int>,
    val newTargetIndex: Int,
    val promoteTargetToContext: Boolean = false,
)

/**
 * BitChord's user insertion rule: Play Next leads the upcoming user block;
 * Add to Queue follows existing user entries but stays ahead of context and autoplay.
 */
internal fun findPlaybackUserQueueInsertionIndex(
    tiers: List<PlaybackQueueTier>,
    currentIndex: Int,
    isNext: Boolean,
): Int {
    if (tiers.isEmpty()) return 0
    val start = (currentIndex + 1).coerceIn(0, tiers.size)
    if (isNext) return start
    for (index in start until tiers.size) {
        if (tiers[index] != PlaybackQueueTier.USER_QUEUE) return index
    }
    return tiers.size
}

/**
 * BitChord's semantic jump rules, adapted to Music's track-ID queue.
 * Backward/same-row seeks keep the timeline; forward jumps preserve, prune or
 * promote entries according to their tiers rather than merely moving a cursor.
 */
internal fun computePlaybackQueueJumpOrder(
    tiers: List<PlaybackQueueTier>,
    currentIndex: Int,
    targetIndex: Int,
): PlaybackQueueJumpPlan? {
    if (currentIndex !in tiers.indices || targetIndex !in tiers.indices) return null
    if (targetIndex <= currentIndex) {
        return PlaybackQueueJumpPlan(
            isPureSeek = true,
            newOrderIndices = tiers.indices.toList(),
            newTargetIndex = targetIndex,
        )
    }

    return when (tiers[targetIndex]) {
        PlaybackQueueTier.CONTEXT -> {
            val crossedUserQueue = (currentIndex + 1 until targetIndex).filter {
                tiers[it] == PlaybackQueueTier.USER_QUEUE
            }
            if (crossedUserQueue.isEmpty()) {
                PlaybackQueueJumpPlan(true, tiers.indices.toList(), targetIndex)
            } else {
                val precedingHistory = (0..currentIndex).toList()
                val bypassedContext = (currentIndex + 1 until targetIndex).filter {
                    tiers[it] == PlaybackQueueTier.CONTEXT
                }
                val followingUserQueue = (targetIndex + 1 until tiers.size).filter {
                    tiers[it] == PlaybackQueueTier.USER_QUEUE
                }
                val followingContext = (targetIndex + 1 until tiers.size).filter {
                    tiers[it] == PlaybackQueueTier.CONTEXT
                }
                val followingAutoplay = (targetIndex + 1 until tiers.size).filter {
                    tiers[it] == PlaybackQueueTier.AUTOPLAY
                }
                val order = precedingHistory + bypassedContext + targetIndex +
                    crossedUserQueue + followingUserQueue + followingContext + followingAutoplay
                PlaybackQueueJumpPlan(
                    isPureSeek = false,
                    newOrderIndices = order,
                    newTargetIndex = precedingHistory.size + bypassedContext.size,
                )
            }
        }
        PlaybackQueueTier.USER_QUEUE -> {
            val history = (0..currentIndex).toList()
            val subsequentUserQueue = (targetIndex + 1 until tiers.size).filter {
                tiers[it] == PlaybackQueueTier.USER_QUEUE
            }
            val upcomingContext = (currentIndex + 1 until tiers.size).filter {
                tiers[it] == PlaybackQueueTier.CONTEXT
            }
            val upcomingAutoplay = (currentIndex + 1 until tiers.size).filter {
                tiers[it] == PlaybackQueueTier.AUTOPLAY
            }
            PlaybackQueueJumpPlan(
                isPureSeek = false,
                newOrderIndices = history + targetIndex + subsequentUserQueue + upcomingContext + upcomingAutoplay,
                newTargetIndex = history.size,
            )
        }
        PlaybackQueueTier.AUTOPLAY -> {
            val history = (0..currentIndex).toList()
            val preservedUserQueue = (currentIndex + 1 until tiers.size).filter {
                tiers[it] == PlaybackQueueTier.USER_QUEUE
            }
            val subsequentAutoplay = (targetIndex + 1 until tiers.size).filter {
                tiers[it] == PlaybackQueueTier.AUTOPLAY
            }
            PlaybackQueueJumpPlan(
                isPureSeek = false,
                newOrderIndices = history + targetIndex + preservedUserQueue + subsequentAutoplay,
                newTargetIndex = history.size,
                promoteTargetToContext = true,
            )
        }
    }
}

/** Shuffle context and autoplay independently while keeping the listener's own queue pinned. */
internal fun shuffledPlaybackUpcomingOrder(
    upcoming: List<PlaybackQueueTier>,
    random: Random,
): List<Int> {
    val user = upcoming.indices.filter { upcoming[it] == PlaybackQueueTier.USER_QUEUE }
    val context = upcoming.indices.filter { upcoming[it] == PlaybackQueueTier.CONTEXT }
    val autoplay = upcoming.indices.filter { upcoming[it] == PlaybackQueueTier.AUTOPLAY }
    return user + avoidIdentityPlaybackShuffle(context, context.shuffled(random)) +
        avoidIdentityPlaybackShuffle(autoplay, autoplay.shuffled(random))
}

private fun avoidIdentityPlaybackShuffle(original: List<Int>, shuffled: List<Int>): List<Int> {
    if (original.size <= 1 || shuffled != original) return shuffled
    return shuffled.drop(1) + shuffled.first()
}
