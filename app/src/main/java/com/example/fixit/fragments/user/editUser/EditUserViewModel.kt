package com.example.fixit.fragments.user.editUser

import androidx.lifecycle.ViewModel
import com.example.fixit.base.Completion
import com.example.fixit.data.models.Model
import com.example.fixit.data.repository.users.UserRepository
import com.example.fixit.model.user.User
import com.google.firebase.auth.FirebaseUser

class EditUserViewModel : ViewModel() {

    fun getCurrentUser(): FirebaseUser? = Model.shared.getCurrentUserSync()

    fun loadUser(userId: String, callback: (User?) -> Unit) {
        UserRepository.shared.getUserById(userId, callback)
    }

    fun updateUser(user: User, completion: Completion) {
        UserRepository.shared.updateUserProfile(user, completion)
    }
}

