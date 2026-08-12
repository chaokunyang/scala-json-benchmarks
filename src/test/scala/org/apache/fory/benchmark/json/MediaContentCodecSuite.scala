package org.apache.fory.benchmark.json

import java.nio.charset.StandardCharsets

import com.github.plokhotnyuk.jsoniter_scala.core.readFromArray
import com.github.plokhotnyuk.jsoniter_scala.core.readFromString
import com.github.plokhotnyuk.jsoniter_scala.core.writeToArray
import com.github.plokhotnyuk.jsoniter_scala.core.writeToString

class MediaContentCodecSuite extends munit.FunSuite:
  import JsonCodecs.given

  private val jsonString =
    val stream = getClass.getClassLoader.getResourceAsStream("data/eishay.json")
    try String(stream.readAllBytes(), StandardCharsets.UTF_8)
    finally stream.close()
  private val expected = readFromString[MediaContent](jsonString)

  private def assertMediaContentEquals(actual: MediaContent): Unit =
    assert(JsonCodecs.mediaContentEquals(actual, expected))

  test("all codecs round trip MediaContent"):
    val foryString = JsonCodecs.foryJson.toJson(expected)
    val foryBytes = JsonCodecs.foryJson.toJsonBytes(expected)
    assertMediaContentEquals(JsonCodecs.foryJson.fromJson(foryString, classOf[MediaContent]))
    assertMediaContentEquals(JsonCodecs.foryJson.fromJson(foryBytes, classOf[MediaContent]))

    assertMediaContentEquals(readFromString[MediaContent](writeToString(expected)))
    assertMediaContentEquals(readFromArray[MediaContent](writeToArray(expected)))

    val jacksonString = JsonCodecs.jacksonMapper.writeValueAsString(expected)
    val jacksonBytes = JsonCodecs.jacksonMapper.writeValueAsBytes(expected)
    assertMediaContentEquals(
      JsonCodecs.jacksonMapper.readValue(jacksonString, classOf[MediaContent])
    )
    assertMediaContentEquals(
      JsonCodecs.jacksonMapper.readValue(jacksonBytes, classOf[MediaContent])
    )
