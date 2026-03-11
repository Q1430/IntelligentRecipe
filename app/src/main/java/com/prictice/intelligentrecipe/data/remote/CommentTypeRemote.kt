package com.prictice.intelligentrecipe.data.remote

import com.google.gson.annotations.SerializedName
import com.prictice.intelligentrecipe.domain.model.CommentTarget

//这是为了让 Retrofit 知道怎么把对象变成后端认识的字符串。
val CommentTarget.remoteType:String
    get() = when(this){

        is CommentTarget.RecipeTarget -> "RECIPE"

        is CommentTarget.PostTarget -> "POST"

    }