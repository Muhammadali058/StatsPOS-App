package com.graphees.statspos.presentation.viewmodels.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graphees.statspos.domain.models.main.Branches
import com.graphees.statspos.domain.models.main.Clients
import com.graphees.statspos.utils.LocalDataStore
import com.graphees.statspos.utils.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocalDataViewModel @Inject constructor(
    private var dataStore: LocalDataStore
) : ViewModel() {

    // Wait until the client, branch and other settings are saved on the phone
    suspend fun waitUntilSaved() {
        dataStore.waitUntilSaved()
    }

    // clientId
    fun getClientId(): Flow<Int> {
        return dataStore.getClientId()
    }

    fun getIsOnline(): Flow<Boolean> {
        return dataStore.getIsOnline()
    }

    fun getBranches(): Flow<List<Branches>> {
        return dataStore.getBranches()
    }

    fun setClient(client: Clients, branches: List<Branches>){
        viewModelScope.launch {
            dataStore.setClient(client, branches)
        }
    }

    fun setClientId(clientId: Int){
        viewModelScope.launch {
            dataStore.setClientId(clientId)
        }
    }

    fun setIsOnline(isOnline: Boolean){
        viewModelScope.launch {
            dataStore.setIsOnline(isOnline)
        }
    }


    // baseUrl
    fun getBaseUrl(): Flow<String> {
        return dataStore.getBaseUrl()
    }

    fun setBaseUrl(value: String){
        viewModelScope.launch {
            dataStore.setBaseUrl(value)
        }
    }

    // Login Info
    fun saveLoginInfo(remember: Boolean, username: String, password: String) {
        viewModelScope.launch {
            dataStore.setRemember(remember)
            dataStore.setUsername(username)
            dataStore.setPassword(password)
        }
    }

    fun getLoginInfo(onSuccess:(Boolean, String, String) -> Unit) {
        viewModelScope.launch {
            val remember = dataStore.getRemember().first() ?: false
            val username = dataStore.getUsername().first() ?: ""
            val password = dataStore.getPassword().first() ?: ""

            onSuccess(remember, username, password)
        }
    }

    // theme
    fun getTheme(): Flow<ThemeMode> {
        return dataStore.getTheme()
    }

    fun setTheme(value: ThemeMode){
        viewModelScope.launch {
            dataStore.setTheme(value)
        }
    }

}