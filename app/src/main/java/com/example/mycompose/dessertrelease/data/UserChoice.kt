package com.example.mycompose.dessertrelease.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class UserChoice(
    val release: String? = null
)

object UserChoiceSerializer : Serializer<UserChoice> {

    override val defaultValue = UserChoice()

    override suspend fun readFrom(input: InputStream): UserChoice {
        try {
            return Json.decodeFromString(
                UserChoice.serializer(),
                input.readBytes().decodeToString()
            )
        } catch (serialization: SerializationException) {
            throw CorruptionException("Unable to read UserChoice", serialization)
        }
    }

    override suspend fun writeTo(t: UserChoice, output: OutputStream) {
        output.write(
            Json.encodeToString(UserChoice.serializer(), t).encodeToByteArray()
        )
    }
}