package org.knightingal.flow1000.client.beans

import kotlinx.serialization.Serializable

@Serializable
data class AlbumConfig(
  val id: Long,
  val name: String,
  val sourcePath: String,
  val coverSection: Flow1000Section,
  val baseUrl: String,
  val encrypted: Boolean,
  val preLoadPicSections: List<PicSectionBean>
)
