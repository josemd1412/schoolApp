package com.mypackage.uei_app.data;

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map



class EmailStorage(
    private val dataStore : DataStore<Preferences>
){
    private val EMAIL_KEY = stringPreferencesKey("email")

    suspend fun saveEmail(email : String){
        dataStore.edit { preferences -> preferences[EMAIL_KEY] = email }
    }

    fun observeEmail(): Flow<String?> = dataStore.data
        .map { prefs -> prefs[EMAIL_KEY] }
        .distinctUntilChanged()

    suspend fun clearEmail() {
        dataStore.edit { preferences -> preferences.remove(EMAIL_KEY) }
    }

    suspend fun getStoredEmail(): String? =
        dataStore.data.map { prefs -> prefs[EMAIL_KEY] }.first()

}
