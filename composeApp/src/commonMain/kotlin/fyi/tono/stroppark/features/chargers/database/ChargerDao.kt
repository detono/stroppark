package fyi.tono.stroppark.features.chargers.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Stays under SQLite's bound-parameter limit on older builds (999). */
private const val SQLITE_MAX_VARIABLES = 900

@Dao
interface ChargerDao {
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStations(stations: List<StationEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertConnectors(connectors: List<ConnectorEntity>)

  @Query("SELECT * FROM stations")
  fun getStations(): Flow<List<StationEntity>>

  @Query("SELECT * FROM connectors WHERE stationId = :stationId")
  fun getConnectorsForStation(stationId: Long): Flow<List<ConnectorEntity>>

  @Query("DELETE FROM stations")
  suspend fun clearStations()

  @Query("DELETE FROM connectors")
  suspend fun clearConnectors()

  @Query("DELETE FROM connectors WHERE stationId IN (:stationIds)")
  suspend fun deleteConnectorsForStations(stationIds: List<Long>)

  @Transaction
  suspend fun clearAndInsert(stations: List<StationEntity>, connectors: List<ConnectorEntity>) {
    clearConnectors()
    clearStations()
    insert(stations, connectors)
  }

  /**
   * Upserts stations and replaces their connectors. Connector ids are auto-generated,
   * so REPLACE never conflicts: the old rows must be deleted or they accumulate per sync.
   */
  @Transaction
  suspend fun insert(stations: List<StationEntity>, connectors: List<ConnectorEntity>) {
    stations.map { it.id }
      .chunked(SQLITE_MAX_VARIABLES)
      .forEach { deleteConnectorsForStations(it) }
    insertStations(stations)
    insertConnectors(connectors)
  }

  @Transaction
  @Query("SELECT * FROM stations")
  fun getStationsWithConnectors(): Flow<List<StationWithConnectors>>

  @Query("SELECT value FROM sync_metadata WHERE meta_key = 'last_synced_at'")
  suspend fun getLastSyncedAt(): String?

  @Query("INSERT OR REPLACE INTO sync_metadata (meta_key, value) VALUES ('last_synced_at', :value)")
  suspend fun setLastSyncedAt(value: String)
}