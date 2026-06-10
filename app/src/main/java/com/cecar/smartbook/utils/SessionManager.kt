package com.cecar.smartbook.utils

object SessionManager {

    var onSessionExpired:
            (() -> Unit)? = null
}