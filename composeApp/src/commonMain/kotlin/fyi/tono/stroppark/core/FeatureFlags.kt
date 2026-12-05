package fyi.tono.stroppark.core

/** Compile-time switches for features that are built but not shipped. */
object FeatureFlags {
  /**
   * The standalone chargers feature (tab, map layer, Android Auto tab, OCM sync).
   * Off until live availability data exists; garage chargers are shown on parking instead.
   */
  const val CHARGERS = false
}
