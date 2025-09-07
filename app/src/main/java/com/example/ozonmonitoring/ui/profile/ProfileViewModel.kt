package com.example.ozonmonitoring.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.ozonmonitoring.data.model.User
import com.example.ozonmonitoring.data.repository.MonitoringRepository

class ProfileViewModel : ViewModel() {

    private val repository = MonitoringRepository

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _updateResult = MutableLiveData<Pair<Boolean, String?>>()
    val updateResult: LiveData<Pair<Boolean, String?>> = _updateResult

    fun fetchUserData() {
        repository.getUserData {
            _user.postValue(it)
        }
    }

    // Fungsi ini dipanggil dari dialog ganti password di Fragment
    fun reauthenticateAndChangePassword(oldPass: String, newPass: String) {
        repository.reauthenticateAndChangePassword(oldPass, newPass) { isSuccess, message ->
            _updateResult.postValue(Pair(isSuccess, message))
        }
    }
    fun updateUserName(newName: String) {
        repository.updateUserName(newName) { isSuccess, message ->
            _updateResult.postValue(Pair(isSuccess, message))
        }
    }
}