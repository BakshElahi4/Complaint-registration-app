package com.example.appwithfirebase.data

import com.example.appwithfirebase.network.ApiService
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao, private val apiService: ApiService) {

    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    suspend fun refreshUsers() {
        try {
            val users = apiService.getUsers()
            users.forEach { userDao.insert(it) }
        } catch (e: Exception) {
            // Handle error
        }
    }
}
