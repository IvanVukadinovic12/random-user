package com.randomuser.app.data.network

class UrlProvider : UrlProviderInterface {

    override fun randomUserBaseUrl(): String {
        return "https://randomuser.me/"
    }
}