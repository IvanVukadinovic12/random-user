package com.randomuser.app.data.network.interceptors

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.randomuser.app.core.constants.ErrorMessages
import com.randomuser.app.domain.errors.NoConnectivityException
import okhttp3.Interceptor
import okhttp3.Response

class ConnectivityInterceptor(
    private val connectivityManager: ConnectivityManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        return if (isConnected()) {

            chain.proceed(chain.request())

        } else throw NoConnectivityException(ErrorMessages.NO_INTERNET_CONNECTION)
    }

    private fun isConnected(): Boolean {

        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            ?: return false

        return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
               && networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
