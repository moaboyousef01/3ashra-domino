package com.ashra.domino.data

import androidx.room.*
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.ForeignKey.Companion.SET_NULL

@Entity(indices = [Index("name", unique = true)])
data class Friend(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)
@Entity data class Session(@PrimaryKey(autoGenerate = true) val id: Long = 0, val startedAt: Long, val endedAt: Long? = null,
    val isTeams: Boolean = false, val target: Int = 0)

// Domino: no money fields.
@Entity(foreignKeys = [ForeignKey(Session::class, ["id"], ["sessionId"], onDelete = CASCADE)], indices = [Index("sessionId")])
data class Team(@PrimaryKey(autoGenerate = true) val id: Long = 0, val sessionId: Long, val number: Int)
@Entity(foreignKeys = [ForeignKey(Session::class, ["id"], ["sessionId"], onDelete = CASCADE), ForeignKey(Team::class, ["id"], ["teamId"], onDelete = CASCADE)],
    indices = [Index("sessionId"), Index("teamId")])
data class Player(@PrimaryKey(autoGenerate = true) val id: Long = 0, val sessionId: Long, val name: String, val teamId: Long? = null)
@Entity(foreignKeys = [ForeignKey(Session::class, ["id"], ["sessionId"], onDelete = CASCADE), ForeignKey(Player::class, ["id"], ["playerId"], onDelete = CASCADE), ForeignKey(Team::class, ["id"], ["teamId"], onDelete = CASCADE)],
    indices = [Index("sessionId"), Index("playerId"), Index("teamId")])
data class Round(@PrimaryKey(autoGenerate = true) val id: Long = 0, val sessionId: Long, val playerId: Long?, val teamId: Long?, val points: Int, val createdAt: Long)

// Money in piasters; no link to domino tables.
@Entity data class Item(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val price: Long)
@Entity(tableName = "orders", foreignKeys = [ForeignKey(Session::class, ["id"], ["sessionId"], onDelete = CASCADE), ForeignKey(Item::class, ["id"], ["itemId"], onDelete = SET_NULL)],
    indices = [Index("sessionId"), Index("itemId")])
data class Order(@PrimaryKey(autoGenerate = true) val id: Long = 0, val sessionId: Long, val person: String, val itemId: Long?, val itemName: String, val unitPrice: Long, val quantity: Int)
@Entity(foreignKeys = [ForeignKey(Session::class, ["id"], ["sessionId"], onDelete = CASCADE)], indices = [Index("sessionId")])
data class Payment(@PrimaryKey(autoGenerate = true) val id: Long = 0, val sessionId: Long, val person: String, val amount: Long)
