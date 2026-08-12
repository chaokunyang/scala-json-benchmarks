package org.apache.fory.benchmark.json

case class MediaContent(
    var media: Media,
    var images: Array[Image]
)

case class Media(
    var uri: String = null,
    var title: String = null,
    var width: Int = 0,
    var height: Int = 0,
    var format: String = null,
    var duration: Long = 0L,
    var size: Long = 0L,
    var bitrate: Int = 0,
    var hasBitrate: Boolean = false,
    var persons: Array[String],
    var player: String = null,
    var copyright: String = null
)

case class Image(
    var uri: String = null,
    var title: String = null,
    var width: Int = 0,
    var height: Int = 0,
    var size: String = null,
    var media: Media = null
)
