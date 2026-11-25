package com.eventhub.app.viewmodel

import androidx.lifecycle.ViewModel
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.Event
import com.eventhub.app.domain.model.EventCategory
import com.eventhub.app.domain.model.TicketType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EventViewModel : ViewModel() {

    val allEvents: StateFlow<List<Event>> = EventHubRepository.events

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(EventCategory.ALL)
    val selectedCategory: StateFlow<EventCategory> = _selectedCategory.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: EventCategory) {
        _selectedCategory.value = category
    }

    fun getFilteredEvents(): List<Event> {
        val query = searchQuery.value.lowercase()
        val category = selectedCategory.value

        return allEvents.value.filter { event ->
            val matchesQuery = event.title.lowercase().contains(query) ||
                    event.venue.lowercase().contains(query) ||
                    event.description.lowercase().contains(query)
            val matchesCategory = (category == EventCategory.ALL || event.category == category)
            matchesQuery && matchesCategory
        }
    }

    fun getEventById(eventId: String): Event? {
        return EventHubRepository.getEventById(eventId)
    }

    fun getTicketTypesForEvent(eventId: String): List<TicketType> {
        return EventHubRepository.getTicketTypesForEvent(eventId)
    }
}
