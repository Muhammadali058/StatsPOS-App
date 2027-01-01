package com.graphees.statspos.utils

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.graphees.statspos.domain.models.main.Branches
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Response

object DB {
    var isOnlineMode = true
    var branches: List<Branches> = emptyList()

    const val MAIN_HOST = "http://192.168.1.6:8000"
//    const val MAIN_HOST = "https://api.statspos.com"
        var socketUrl = "http://192.168.1.6:8100"
//    var socketUrl = "http://ws.statspos.com"


    var HOST = MAIN_HOST
    var API = "${HOST}/api/"

    // Token of the user login, sent with every request to the server of the shop
    var token = ""

    // true: the server refused the token, so the login screen opens
    val loginExpired = MutableStateFlow(false)

    fun setBaseUrl(host: String) {
        HOST = host
        API = "${host}/api/"
    }

    fun setWebSocketUrl(baseUrl: String) {
        try {
            if(baseUrl.contains("statspos.com", ignoreCase = true)){
                socketUrl = baseUrl.replace("c-", "w-")
            }else {
                val urls = baseUrl.split(":")
                socketUrl = "${urls[0]}:${urls[1]}:5100"
            }
        }catch (e: Exception){}
    }

    fun addParams(jsonObject: JsonObject): JsonObject {
        jsonObject.addProperty("clientId", HP.clientId)
        jsonObject.addProperty("branchId", HP.branchId)
        return jsonObject
    }

    fun getJsonObject(jsonObject: Any): JsonObject {
        val body = Gson().toJsonTree(jsonObject).asJsonObject
        return body
    }
}

sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val error: String?) : Resource<T>()
    data class Information<T>(val message: String?, val data: JsonObject?) : Resource<T>()
}

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<T>
): Resource<T> {
    return try {
        val response = apiCall()

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(body)
            } else {
                Resource.Error("Empty response body")
            }
        } else {
            // The login has expired. Only the first refused request opens the login screen
            val sentToken = response.raw().request.header("Authorization")
            if (response.code() == 401 && sentToken == "Bearer ${DB.token}") {
                DB.token = ""
                DB.loginExpired.value = true
            }

            val errorBodyString = response.errorBody()?.string()
            val jsonObject = Gson().fromJson(errorBodyString, JsonObject::class.java)

            if (jsonObject.get("type").asString == ("e")) {
                Resource.Error(jsonObject.get("message").asString)
            } else {
                Resource.Information(
                    message = jsonObject.get("message").asString,
                    data = if (jsonObject.has("data")) jsonObject.get("data").asJsonObject else null
                )
            }
        }
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Network error")
    }
}