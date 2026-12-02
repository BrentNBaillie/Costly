package com.example.costly

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.UUID

data class ItemRecord(
    val id: String,
    val itemNameId: String,
    val itemName: String,
    val price: Double,
    val quantity: Double,
    val unit: String,
    val storeNameId: String,
    val storeName: String,
    val locationId: String,
    val locationName: String,
    val details: String
)

class CostlyContext(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS item_names (" +
                    "id TEXT PRIMARY KEY, " +
                    "name TEXT NOT NULL UNIQUE)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS store_names (" +
                    "id TEXT PRIMARY KEY, " +
                    "name TEXT NOT NULL UNIQUE)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS locations (" +
                    "id TEXT PRIMARY KEY, " +
                    "name TEXT NOT NULL UNIQUE)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS items (" +
                    "id TEXT PRIMARY KEY, " +
                    "item_name_id TEXT NOT NULL, " +
                    "price REAL NOT NULL, " +
                    "quantity REAL NOT NULL, " +
                    "unit TEXT NOT NULL, " +
                    "store_name_id TEXT NOT NULL, " +
                    "location_id TEXT NOT NULL, " +
                    "details TEXT NOT NULL DEFAULT '', " +
                    "FOREIGN KEY (item_name_id) REFERENCES item_names(id), " +
                    "FOREIGN KEY (store_name_id) REFERENCES store_names(id), " +
                    "FOREIGN KEY (location_id) REFERENCES locations(id))"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("PRAGMA foreign_keys = OFF")
        onCreate(db)
        for (v in (oldVersion + 1)..newVersion) {
            when (v) {
                2 -> {
                    ensureIdColumn(db, "item_names")
                    ensureIdColumn(db, "store_names")
                    ensureIdColumn(db, "locations")
                    ensureIdColumn(db, "items")
                }
                3 -> {
                    ensureDetailsColumn(db, "items")
                }
            }
        }
        db.execSQL("PRAGMA foreign_keys = ON")
    }

    private fun ensureIdColumn(db: SQLiteDatabase, table: String) {
        val hasId = db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            val nameIdx = cursor.getColumnIndex("name")
            var found = false
            while (cursor.moveToNext()) {
                if (nameIdx >= 0 && cursor.getString(nameIdx) == "id") {
                    found = true
                    break
                }
            }
            found
        }
        if (!hasId) {
            db.execSQL("ALTER TABLE $table ADD COLUMN id TEXT")
        }
        db.rawQuery("SELECT rowid, id FROM $table WHERE id IS NULL OR id = ''", null).use { cursor ->
            while (cursor.moveToNext()) {
                val rowId = cursor.getLong(0)
                val newId = UUID.randomUUID().toString()
                val values = ContentValues().apply { put("id", newId) }
                db.update(table, values, "rowid = ?", arrayOf(rowId.toString()))
            }
        }
    }

    private fun ensureDetailsColumn(db: SQLiteDatabase, table: String) {
        val hasDetails = db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            val nameIdx = cursor.getColumnIndex("name")
            var found = false
            while (cursor.moveToNext()) {
                if (nameIdx >= 0 && cursor.getString(nameIdx) == "details") {
                    found = true
                    break
                }
            }
            found
        }
        if (!hasDetails) {
            db.execSQL("ALTER TABLE $table ADD COLUMN details TEXT NOT NULL DEFAULT ''")
        }
    }

    fun insertItemName(name: String): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("name", name.trim())
        }
        writableDatabase.insertOrThrow("item_names", null, values)
        return id
    }

    fun getAllItemNames(): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery("SELECT id, name FROM item_names ORDER BY name ASC", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(cursor.getString(0) to cursor.getString(1))
            }
        }
        return result
    }

    fun updateItemName(id: String, name: String): Int {
        val values = ContentValues().apply {
            put("name", name.trim())
        }
        return writableDatabase.update("item_names", values, "id = ?", arrayOf(id))
    }

    fun deleteItemName(id: String): Int {
        return writableDatabase.delete("item_names", "id = ?", arrayOf(id))
    }

    fun insertStoreName(name: String): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("name", name.trim())
        }
        writableDatabase.insertOrThrow("store_names", null, values)
        return id
    }

    fun getAllStoreNames(): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery("SELECT id, name FROM store_names ORDER BY name ASC", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(cursor.getString(0) to cursor.getString(1))
            }
        }
        return result
    }

    fun updateStoreName(id: String, name: String): Int {
        val values = ContentValues().apply {
            put("name", name.trim())
        }
        return writableDatabase.update("store_names", values, "id = ?", arrayOf(id))
    }

    fun deleteStoreName(id: String): Int {
        return writableDatabase.delete("store_names", "id = ?", arrayOf(id))
    }

    fun insertLocation(name: String): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("name", name.trim())
        }
        writableDatabase.insertOrThrow("locations", null, values)
        return id
    }

    fun getAllLocations(): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery("SELECT id, name FROM locations ORDER BY name ASC", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(cursor.getString(0) to cursor.getString(1))
            }
        }
        return result
    }

    fun updateLocation(id: String, name: String): Int {
        val values = ContentValues().apply {
            put("name", name.trim())
        }
        return writableDatabase.update("locations", values, "id = ?", arrayOf(id))
    }

    fun deleteLocation(id: String): Int {
        return writableDatabase.delete("locations", "id = ?", arrayOf(id))
    }

    fun insertItem(
        itemNameId: String,
        price: Double,
        quantity: Double,
        unit: String,
        storeNameId: String,
        locationId: String,
        details: String = ""
    ): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("item_name_id", itemNameId)
            put("price", price)
            put("quantity", quantity)
            put("unit", unit.trim())
            put("store_name_id", storeNameId)
            put("location_id", locationId)
            put("details", details.trim())
        }
        writableDatabase.insertOrThrow("items", null, values)
        return id
    }

    fun getAllItems(): List<ItemRecord> {
        val result = mutableListOf<ItemRecord>()
        val sql = """
            SELECT i.id, i.item_name_id, n.name, i.price, i.quantity, i.unit,
                   i.store_name_id, s.name, i.location_id, l.name, i.details
            FROM items i
            INNER JOIN item_names n ON i.item_name_id = n.id
            INNER JOIN store_names s ON i.store_name_id = s.id
            INNER JOIN locations l ON i.location_id = l.id
            ORDER BY n.name ASC
        """.trimIndent()

        readableDatabase.rawQuery(sql, null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ItemRecord(
                        id = cursor.getString(0),
                        itemNameId = cursor.getString(1),
                        itemName = cursor.getString(2),
                        price = cursor.getDouble(3),
                        quantity = cursor.getDouble(4),
                        unit = cursor.getString(5),
                        storeNameId = cursor.getString(6),
                        storeName = cursor.getString(7),
                        locationId = cursor.getString(8),
                        locationName = cursor.getString(9),
                        details = cursor.getString(10).orEmpty()
                    )
                )
            }
        }
        return result
    }

    fun updateItem(
        id: String,
        itemNameId: String,
        price: Double,
        quantity: Double,
        unit: String,
        storeNameId: String,
        locationId: String,
        details: String = ""
    ): Int {
        val values = ContentValues().apply {
            put("item_name_id", itemNameId)
            put("price", price)
            put("quantity", quantity)
            put("unit", unit.trim())
            put("store_name_id", storeNameId)
            put("location_id", locationId)
            put("details", details.trim())
        }
        return writableDatabase.update("items", values, "id = ?", arrayOf(id))
    }

    fun deleteItem(id: String): Int {
        return writableDatabase.delete("items", "id = ?", arrayOf(id))
    }

    companion object {
        private const val DB_NAME = "costly.db"
        private const val DB_VERSION = 3
    }
}