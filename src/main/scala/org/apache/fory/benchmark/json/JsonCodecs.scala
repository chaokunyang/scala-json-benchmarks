package org.apache.fory.benchmark.json

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.scala.DefaultScalaModule
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import org.apache.fory.json.ForyJson

object JsonCodecs:
  val foryJson: ForyJson = ForyJson.builder().build()

  given JsonValueCodec[MediaContent] = JsonCodecMaker.make[MediaContent]

  val jacksonMapper: ObjectMapper =
    ObjectMapper()
      .registerModule(DefaultScalaModule)
      .setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL)

  def mediaContentEquals(left: MediaContent, right: MediaContent): Boolean =
    mediaEquals(left.media, right.media) && left.images.sameElements(right.images)

  private def mediaEquals(left: Media, right: Media): Boolean =
    left.uri == right.uri &&
      left.title == right.title &&
      left.width == right.width &&
      left.height == right.height &&
      left.format == right.format &&
      left.duration == right.duration &&
      left.size == right.size &&
      left.bitrate == right.bitrate &&
      left.hasBitrate == right.hasBitrate &&
      left.persons.sameElements(right.persons) &&
      left.player == right.player &&
      left.copyright == right.copyright
