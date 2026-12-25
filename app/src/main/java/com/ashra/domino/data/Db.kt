package com.ashra.domino.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Friend::class, Session::class, Team::class, Player::class, Round::class, Item::class, Order::class, Payment::class], version = 2, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): AppDao
    companion object {
        @Volatile private var db: AppDb? = null
        fun get(c: Context) = db ?: synchronized(this) {
            db ?: Room.databaseBuilder(c.applicationContext, AppDb::class.java, "ashra.db").addMigrations(V1_2).build().also { db = it }
        }
    }
}

// v1 never wrote to Player/Round/Order/Payment/Item, so they are recreated. Friend and Session keep their rows.
private val V1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        fun table(name: String, cols: String) {
            db.execSQL("DROP TABLE IF EXISTS `$name`")
            db.execSQL("CREATE TABLE `$name` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, $cols)")
        }
        fun index(t: String, c: String) = db.execSQL("CREATE INDEX `index_${t}_$c` ON `$t` (`$c`)")
        fun fk(c: String, t: String, onDelete: String = "CASCADE") =
            "FOREIGN KEY(`$c`) REFERENCES `$t`(`id`) ON UPDATE NO ACTION ON DELETE $onDelete"
        db.execSQL("UPDATE Friend SET name = name || ' (' || id || ')' WHERE id NOT IN (SELECT MIN(id) FROM Friend GROUP BY name)")
        db.execSQL("CREATE UNIQUE INDEX `index_Friend_name` ON `Friend` (`name`)")
        db.execSQL("ALTER TABLE Session ADD COLUMN isTeams INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE Session ADD COLUMN target INTEGER NOT NULL DEFAULT 0")
        table("Team", "`sessionId` INTEGER NOT NULL, `number` INTEGER NOT NULL, ${fk("sessionId", "Session")}")
        index("Team", "sessionId")
        table("Player", "`sessionId` INTEGER NOT NULL, `name` TEXT NOT NULL, `teamId` INTEGER, ${fk("sessionId", "Session")}, ${fk("teamId", "Team")}")
        index("Player", "sessionId"); index("Player", "teamId")
        table("Round", "`sessionId` INTEGER NOT NULL, `playerId` INTEGER, `teamId` INTEGER, `points` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, ${fk("sessionId", "Session")}, ${fk("playerId", "Player")}, ${fk("teamId", "Team")}")
        index("Round", "sessionId"); index("Round", "playerId"); index("Round", "teamId")
        table("Item", "`name` TEXT NOT NULL, `price` INTEGER NOT NULL")
        table("orders", "`sessionId` INTEGER NOT NULL, `person` TEXT NOT NULL, `itemId` INTEGER, `itemName` TEXT NOT NULL, `unitPrice` INTEGER NOT NULL, `quantity` INTEGER NOT NULL, ${fk("sessionId", "Session")}, ${fk("itemId", "Item", "SET NULL")}")
        index("orders", "sessionId"); index("orders", "itemId")
        table("Payment", "`sessionId` INTEGER NOT NULL, `person` TEXT NOT NULL, `amount` INTEGER NOT NULL, ${fk("sessionId", "Session")}")
        index("Payment", "sessionId")
    }
}
