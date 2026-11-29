package fyi.tono.stroppark.fakes

import fyi.tono.stroppark.core.utils.CrashReporter

class FakeCrashReporter: CrashReporter {
  val recordedExceptions = mutableListOf<Throwable>()

  override fun recordException(throwable: Throwable) {
    recordedExceptions += throwable
    println("$throwable")
  }

  override fun log(message: String) {
    println(message)
  }

  override fun setCustomKey(key: String, value: String) {
    println("$key: $value")
  }
}
