package me.misa198.airmedy.bitchord.party

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Empty local default for BitChord's optional Listen Together presentation. */
object ListenTogether {
    enum class Health { CHECKING, ONLINE, OFFLINE }

    data class State(
        val inParty: Boolean = false,
        val controlsLocked: Boolean = false,
        val members: List<PartyMember> = emptyList(),
        val you: PartyMember? = null,
        val code: String? = null,
    )

    private val mutableState = MutableStateFlow(State())
    val state: StateFlow<State> = mutableState.asStateFlow()
}
