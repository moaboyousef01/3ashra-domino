package com.ashra.domino.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

fun cleanName(s: String) = s.trim().replace(Regex("\\s+"), " ")

@Dao interface AppDao {
    @Query("SELECT * FROM Friend ORDER BY name") fun friends(): Flow<List<Friend>>
    // -1 / 0 means the name already exists.
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(friend: Friend): Long
    @Update(onConflict = OnConflictStrategy.IGNORE) suspend fun rename(friend: Friend): Int
    @Delete suspend fun delete(friend: Friend)

    @Query("SELECT * FROM Session ORDER BY startedAt DESC") fun sessions(): Flow<List<Session>>
    @Query("SELECT * FROM Session WHERE id = :id") fun session(id: Long): Flow<Session?>
    @Query("SELECT * FROM Player WHERE sessionId = :id ORDER BY id") fun players(id: Long): Flow<List<Player>>
    @Query("SELECT * FROM Team WHERE sessionId = :id") fun teams(id: Long): Flow<List<Team>>
    @Insert suspend fun insert(session: Session): Long
    @Insert suspend fun insert(team: Team): Long
    @Insert suspend fun insert(player: Player)

    @Query("SELECT * FROM Round WHERE sessionId = :id ORDER BY createdAt, id") fun rounds(id: Long): Flow<List<Round>>
    // Writes succeed only while the round's session is still open.
    @Query("INSERT INTO Round (sessionId, playerId, teamId, points, createdAt) SELECT :sessionId, :playerId, :teamId, :points, :now FROM Session WHERE id = :sessionId AND endedAt IS NULL")
    suspend fun addRound(sessionId: Long, playerId: Long?, teamId: Long?, points: Int, now: Long)
    @Query("UPDATE Round SET playerId = :playerId, teamId = :teamId, points = :points WHERE id = :id AND sessionId = :sessionId AND sessionId IN (SELECT id FROM Session WHERE endedAt IS NULL)")
    suspend fun editRound(id: Long, sessionId: Long, playerId: Long?, teamId: Long?, points: Int)
    @Query("DELETE FROM Round WHERE id = :id AND sessionId = :sessionId AND sessionId IN (SELECT id FROM Session WHERE endedAt IS NULL)")
    suspend fun deleteRound(id: Long, sessionId: Long)
    @Query("UPDATE Session SET endedAt = :now WHERE id = :id AND endedAt IS NULL") suspend fun end(id: Long, now: Long)

    /** picks: player name to team number (1 or 2). */
    @Transaction suspend fun start(isTeams: Boolean, target: Int, picks: List<Pair<String, Int>>): Long {
        val id = insert(Session(startedAt = System.currentTimeMillis(), isTeams = isTeams, target = target))
        val teams = if (isTeams) listOf(1, 2).associateWith { insert(Team(sessionId = id, number = it)) } else emptyMap()
        picks.forEach { (name, team) -> insert(Player(sessionId = id, name = name, teamId = teams[team])) }
        return id
    }
}
