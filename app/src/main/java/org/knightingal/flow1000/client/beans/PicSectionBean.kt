package org.knightingal.flow1000.client.beans

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Entity
@Serializable
data class PicSectionBean (
    @SerializedName("name")
    var name: String,

    @PrimaryKey
    @SerializedName("index")
    var id: Long = 0,

    var exist: Int = 0,

    var mtime: String? = null,
    var cover: String? = null,
    var coverWidth: Int = 0,
    var coverHeight: Int = 0,

    var album: String? = null,

    var clientStatus: ClientStatus
) {
    enum class ClientStatus {
        NONE,
        PENDING,
        LOCAL
    }
}



