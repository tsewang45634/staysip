package com.example.staysip.repository

import android.net.Uri
import android.content.Context

interface CommonRepo {
    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (String?) -> Unit
    )


    fun getFileNameFromUri(
        context : Context ,
        uri : Uri): String?


}
