package com.brainwallet.domain

import android.content.Context
import com.brainwallet.data.model.Language
import com.brainwallet.data.repository.MessagingTopicRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import org.koin.core.annotation.Single
import timber.log.Timber

@Single
class MessagingTopicUseCase(
    private val context: Context,
    private val messagingTopicRepository: MessagingTopicRepository,
    private val firebaseMessagingOverride: FirebaseMessaging? = null,
) {
    private val firebaseMessaging: FirebaseMessaging? by lazy {
        firebaseMessagingOverride ?: runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseMessaging.getInstance()
            } else {
                null
            }
        }.onFailure {
            Timber.w(it, "FirebaseMessaging unavailable; topic subscription disabled")
        }.getOrNull()
    }

    fun initialize() {
        val topics = messagingTopicRepository.getCurrentTopics()
        subscribeToTopics(topics)
    }

    fun subscribeByLanguage(newLanguage: Language) {
        val currentTopics = messagingTopicRepository.getCurrentTopics()
        unsubscribeFromTopics(currentTopics)
        val newTopics = messagingTopicRepository.getTopicsByLanguage(newLanguage)
        subscribeToTopics(newTopics)
    }

    private fun subscribeToTopics(topics: List<String>) {
        val client = firebaseMessaging ?: return
        topics.forEach { topic ->
            client.subscribeToTopic(topic)
        }
    }

    private fun unsubscribeFromTopics(topics: List<String>) {
        val client = firebaseMessaging ?: return
        topics.forEach { topic ->
            client.unsubscribeFromTopic(topic)
        }
    }
}
