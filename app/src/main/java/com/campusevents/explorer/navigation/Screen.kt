package com.campusevents.explorer.navigation

sealed class Screen(val route: String) {
    object Home           : Screen("home")
    object Bookmarks      : Screen("bookmarks")
    object Recommendations: Screen("recommendations")
    object TeamFinder     : Screen("team_finder")

    object EventDetail : Screen("event_detail/{eventId}") {
        const val ARG_EVENT_ID = "eventId"
        fun createRoute(id: Int) = "event_detail/$id"
    }
    object AddEvent : Screen("add_event")
    object EditEvent : Screen("edit_event/{eventId}") {
        const val ARG_EVENT_ID = "eventId"
        fun createRoute(id: Int) = "edit_event/$id"
    }
    object TeamFinderForEvent : Screen("team_finder/{eventId}/{eventTitle}") {
        const val ARG_EVENT_ID    = "eventId"
        const val ARG_EVENT_TITLE = "eventTitle"
        fun createRoute(id: Int, title: String) =
            "team_finder/${id}/${java.net.URLEncoder.encode(title, "UTF-8")}"
    }
}
