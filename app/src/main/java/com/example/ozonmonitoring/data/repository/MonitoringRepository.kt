package com.example.ozonmonitoring.data.repository

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage


object MonitoringRepository {
    private val database = Firebase.database
    private val auth = FirebaseAuth.getInstance()
    private val currentDataRef = database.getReference("monitoring/current")
    private val historyDataRef = database.getReference("monitoring/history")
    private val usersDataRef = database.getReference("users")
    private val storage = Firebase.storage
    private val storageRef = storage.reference

    fun getCurrentData(): LiveData<MonitoringData> {
        val liveData = MutableLiveData<MonitoringData>()
        currentDataRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // DIUBAH: Menggunakan cara baru yang tidak deprecated
                liveData.postValue(snapshot.getValue(MonitoringData::class.java))
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("DBError", "Failed to read current data.", error.toException())
            }
        })
        return liveData
    }

    fun getHistoryData(startTime: Long, endTime: Long): LiveData<List<MonitoringData>> {
        val liveData = MutableLiveData<List<MonitoringData>>()
        val query: Query = historyDataRef.orderByChild("timestamp")
            .startAt(startTime.toDouble())
            .endAt(endTime.toDouble())

        query.get().addOnSuccessListener { snapshot ->
            val dataList = mutableListOf<MonitoringData>()
            snapshot.children.forEach { child ->
                // DIUBAH: Menggunakan cara baru yang tidak deprecated
                child.getValue(MonitoringData::class.java)?.let { dataList.add(it) }
            }
            liveData.postValue(dataList)
        }.addOnFailureListener {
            Log.e("DBError", "Failed to read history data.", it)
            liveData.postValue(emptyList())
        }
        return liveData
    }

    fun registerUser(user: User, password: String, onResult: (Boolean, Exception?) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email!!, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    usersDataRef.child(firebaseUser!!.uid).setValue(user)
                        .addOnCompleteListener { dbTask ->
                            if (dbTask.isSuccessful) {
                                onResult(true, null)
                            } else {
                                onResult(false, dbTask.exception)
                            }
                        }
                } else {
                    onResult(false, task.exception)
                }
            }
    }

    fun getUserData(onResult: (User?) -> Unit) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            usersDataRef.child(userId).get().addOnSuccessListener {
                onResult(it.getValue(User::class.java))
            }.addOnFailureListener {
                onResult(null)
            }
        } else {
            onResult(null)
        }
    }

    // Di dalam object MonitoringRepository
// Hapus fungsi changeUserPassword() yang lama

    fun reauthenticateAndChangePassword(oldPass: String, newPass: String, onResult: (Boolean, String?) -> Unit) {
        val user = auth.currentUser
        if (user == null || user.email == null) {
            onResult(false, "User tidak ditemukan.")
            return
        }

        // 1. Buat kredensial dengan password lama untuk re-autentikasi
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(user.email!!, oldPass)

        // 2. Lakukan re-autentikasi
        user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
            if (reauthTask.isSuccessful) {
                // 3. Jika berhasil, baru ganti password dengan yang baru
                user.updatePassword(newPass).addOnCompleteListener { updateTask ->
                    if (updateTask.isSuccessful) {
                        onResult(true, "Password berhasil diperbarui.")
                    } else {
                        onResult(false, updateTask.exception?.message)
                    }
                }
            } else {
                onResult(false, "Password lama salah.")
            }
        }
    }

    fun loginUser(email: String, password: String, onResult: (Boolean, Exception?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception)
                }
            }
    }

    fun updateUserName(newName: String, onResult: (Boolean, String?) -> Unit) {
        val userId = auth.currentUser?.uid ?: return // Ambil UID
        if (userId == null) {
            onResult(false, "User tidak ditemukan.")
            return
        }

        usersDataRef.child(userId).child("fullName").setValue(newName)
            .addOnSuccessListener {
                onResult(true, "Nama berhasil diperbarui.")
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.message)
            }
    }
}