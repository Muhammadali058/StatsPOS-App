package com.graphees.statspos.data.repository.main

import com.google.gson.JsonObject
import com.graphees.statspos.data.remote.main.ClientsApi
import com.graphees.statspos.domain.models.main.AppSubscription
import com.graphees.statspos.domain.models.main.Clients
import com.graphees.statspos.domain.repository.main.ClientsRepository
import com.graphees.statspos.utils.DB
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.Resource
import com.graphees.statspos.utils.safeApiCall
import javax.inject.Inject

class ClientsRepositoryImpl @Inject constructor(
    private val api: ClientsApi
) : ClientsRepository {
    override suspend fun clientLogin(body: JsonObject): Resource<JsonObject> =
        safeApiCall { api.clientLogin(body) }

    override suspend fun clientSignup(body: JsonObject): Resource<JsonObject>  = safeApiCall { api.clientSignup(body) }

    override suspend fun isClientContactExists(contact: String): Resource<JsonObject> {
        val body = JsonObject().apply {
            addProperty("contact", contact)
        }

        return safeApiCall {
            api.isClientContactExists(
                body
            )
        }
    }

    override suspend fun getBranches(clientId: Int): Resource<JsonObject> {
        val body = JsonObject().apply {
            addProperty("clientId", clientId)
        }

        return safeApiCall {
            api.getBranches(
                body
            )
        }
    }

    override suspend fun getClientData(clientId: Int): Resource<JsonObject> {
        val body = JsonObject().apply {
            addProperty("id", clientId)
        }

        return safeApiCall {
            api.getClientData(
                body
            )
        }
    }

    override suspend fun updateShoppingAppFCMToken(fcmToken:String): Resource<JsonObject> {
        val body = JsonObject().apply {
            addProperty("id", HP.branchId)
            addProperty("fcmToken", fcmToken)
        }

        return safeApiCall {
            api.updateFCMToken(
                body
            )
        }
    }

    override suspend fun cancelAppSubscription(id: Int): Resource<JsonObject> {
        val body = JsonObject().apply {
            addProperty("id", id)
        }
        return safeApiCall {
            api.cancelAppSubscription(body)
        }
    }
}
