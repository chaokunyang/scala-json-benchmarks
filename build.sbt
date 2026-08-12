ThisBuild / scalaVersion := "3.8.4"
ThisBuild / organization := "org.apache.fory.benchmark"
ThisBuild / version := "1.0-SNAPSHOT"

lazy val root = (project in file("."))
  .enablePlugins(JmhPlugin)
  .settings(
    name := "scala-json-benchmarks",
    libraryDependencies ++= Seq(
      "org.apache.fory" % "fory-json" % "1.6.0",
      "com.github.plokhotnyuk.jsoniter-scala" %% "jsoniter-scala-core" % "2.40.1",
      "com.github.plokhotnyuk.jsoniter-scala" %% "jsoniter-scala-macros" % "2.40.1" % Provided,
      "com.fasterxml.jackson.module" %% "jackson-module-scala" % "2.22.1",
      "org.scalameta" %% "munit" % "1.3.5" % Test
    ),
    Test / fork := true,
    Test / javaOptions += "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
    Jmh / javaOptions += "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED"
  )
