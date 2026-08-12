package org.apache.fory.benchmark.json

import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

import com.github.plokhotnyuk.jsoniter_scala.core.readFromArray
import com.github.plokhotnyuk.jsoniter_scala.core.readFromString
import com.github.plokhotnyuk.jsoniter_scala.core.writeToArray
import com.github.plokhotnyuk.jsoniter_scala.core.writeToString
import org.openjdk.jmh.annotations.Benchmark
import org.openjdk.jmh.annotations.BenchmarkMode
import org.openjdk.jmh.annotations.Fork
import org.openjdk.jmh.annotations.Measurement
import org.openjdk.jmh.annotations.Mode
import org.openjdk.jmh.annotations.OutputTimeUnit
import org.openjdk.jmh.annotations.Scope
import org.openjdk.jmh.annotations.Setup
import org.openjdk.jmh.annotations.State
import org.openjdk.jmh.annotations.Threads
import org.openjdk.jmh.annotations.Warmup

@State(Scope.Thread)
class BenchmarkState:
  import JsonCodecs.given

  var mediaContent: MediaContent = null
  var jsonString: String = null
  var jsonBytes: Array[Byte] = null

  @Setup
  def setup(): Unit =
    jsonString = readResource()
    jsonBytes = jsonString.getBytes(StandardCharsets.UTF_8)
    mediaContent = readFromString[MediaContent](jsonString)

    verifyDecoded("Fory JSON string", JsonCodecs.foryJson.fromJson(jsonString, classOf[MediaContent]))
    verifyDecoded("Fory JSON bytes", JsonCodecs.foryJson.fromJson(jsonBytes, classOf[MediaContent]))
    verifyDecoded("jsoniter-scala string", readFromString[MediaContent](jsonString))
    verifyDecoded("jsoniter-scala bytes", readFromArray[MediaContent](jsonBytes))
    verifyDecoded(
      "Jackson Scala string",
      JsonCodecs.jacksonMapper.readValue(jsonString, classOf[MediaContent])
    )
    verifyDecoded(
      "Jackson Scala bytes",
      JsonCodecs.jacksonMapper.readValue(jsonBytes, classOf[MediaContent])
    )

    verifyRoundTrip(
      "Fory JSON",
      JsonCodecs.foryJson.fromJson(
        JsonCodecs.foryJson.toJson(mediaContent),
        classOf[MediaContent]
      )
    )
    verifyRoundTrip(
      "jsoniter-scala",
      readFromArray[MediaContent](writeToArray(mediaContent))
    )
    verifyRoundTrip(
      "Jackson Scala",
      JsonCodecs.jacksonMapper.readValue(
        JsonCodecs.jacksonMapper.writeValueAsBytes(mediaContent),
        classOf[MediaContent]
      )
    )

  private def verifyDecoded(library: String, decoded: MediaContent): Unit =
    require(
      JsonCodecs.mediaContentEquals(decoded, mediaContent),
      s"$library produced different MediaContent"
    )

  private def verifyRoundTrip(library: String, decoded: MediaContent): Unit =
    verifyDecoded(library, decoded)

  private def readResource(): String =
    val stream = Option(getClass.getClassLoader.getResourceAsStream("data/eishay.json"))
      .getOrElse(throw IllegalStateException("Missing data/eishay.json"))
    try String(stream.readAllBytes(), StandardCharsets.UTF_8)
    finally stream.close()

@BenchmarkMode(Array(Mode.Throughput))
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 2)
@Measurement(iterations = 5, time = 2)
@Fork(1)
@Threads(1)
class MediaContentBenchmark:
  import JsonCodecs.given

  @Benchmark
  def foryToJsonBytes(state: BenchmarkState): Array[Byte] =
    JsonCodecs.foryJson.toJsonBytes(state.mediaContent)

  @Benchmark
  def jsoniterToJsonBytes(state: BenchmarkState): Array[Byte] =
    writeToArray(state.mediaContent)

  @Benchmark
  def jacksonToJsonBytes(state: BenchmarkState): Array[Byte] =
    JsonCodecs.jacksonMapper.writeValueAsBytes(state.mediaContent)

  @Benchmark
  def foryToJsonString(state: BenchmarkState): String =
    JsonCodecs.foryJson.toJson(state.mediaContent)

  @Benchmark
  def jsoniterToJsonString(state: BenchmarkState): String =
    writeToString(state.mediaContent)

  @Benchmark
  def jacksonToJsonString(state: BenchmarkState): String =
    JsonCodecs.jacksonMapper.writeValueAsString(state.mediaContent)

  @Benchmark
  def foryFromJsonBytes(state: BenchmarkState): MediaContent =
    JsonCodecs.foryJson.fromJson(state.jsonBytes, classOf[MediaContent])

  @Benchmark
  def jsoniterFromJsonBytes(state: BenchmarkState): MediaContent =
    readFromArray[MediaContent](state.jsonBytes)

  @Benchmark
  def jacksonFromJsonBytes(state: BenchmarkState): MediaContent =
    JsonCodecs.jacksonMapper.readValue(state.jsonBytes, classOf[MediaContent])

  @Benchmark
  def foryFromJsonString(state: BenchmarkState): MediaContent =
    JsonCodecs.foryJson.fromJson(state.jsonString, classOf[MediaContent])

  @Benchmark
  def jsoniterFromJsonString(state: BenchmarkState): MediaContent =
    readFromString[MediaContent](state.jsonString)

  @Benchmark
  def jacksonFromJsonString(state: BenchmarkState): MediaContent =
    JsonCodecs.jacksonMapper.readValue(state.jsonString, classOf[MediaContent])
