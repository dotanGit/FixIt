package com.example.fixit.model.profanity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixit.base.RemoteConfigManager
import com.example.fixit.data.repository.profanity.RemoteProfanityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfanityViewModel : ViewModel() {

    fun checkProfanity(text: String, callback: (ProfanityResponse) -> Unit) {
        if (RemoteConfigManager.getProfanityApiKey().isEmpty()) {
            RemoteConfigManager.fetch {
                doCheck(text, callback)
            }
        } else {
            doCheck(text, callback)
        }
    }

    private fun doCheck(text: String, callback: (ProfanityResponse) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = RemoteProfanityRepository.Companion.shared.checkText(text)
            withContext(Dispatchers.Main) {
                callback(result)
            }
        }
    }
}