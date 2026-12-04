// CostlyContext.kt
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

data class SavedList(
    val id: String,
    val name: String,
    val itemCount: Int,
    val isFavorite: Boolean = false
)

class CostlyContext(context: Context) : SQLiteOpenHelper(context, "costly.db", null, 2) {

    private val appContext = context.applicationContext

    init {
        val prefs = appContext.getSharedPreferences("costly_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("first_install_wiped", false)) {
            clearTables(writableDatabase)
            prefs.edit().putBoolean("first_install_wiped", true).apply()
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("PRAGMA foreign_keys = ON")

        db.execSQL(
            """
            CREATE TABLE item_names (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL UNIQUE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE store_names (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL UNIQUE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE locations (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL UNIQUE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE items (
                id TEXT PRIMARY KEY,
                item_name_id TEXT NOT NULL,
                price REAL NOT NULL,
                quantity REAL NOT NULL,
                unit TEXT NOT NULL,
                store_name_id TEXT NOT NULL,
                location_id TEXT NOT NULL,
                details TEXT NOT NULL DEFAULT '',
                FOREIGN KEY (item_name_id) REFERENCES item_names(id),
                FOREIGN KEY (store_name_id) REFERENCES store_names(id),
                FOREIGN KEY (location_id) REFERENCES locations(id)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE lists (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL UNIQUE,
                is_favorite INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE list_items (
                list_id TEXT NOT NULL,
                item_id TEXT NOT NULL,
                PRIMARY KEY (list_id, item_id),
                FOREIGN KEY (list_id) REFERENCES lists(id) ON DELETE CASCADE,
                FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE lists ADD COLUMN is_favorite INTEGER NOT NULL DEFAULT 0")
        }
    }

    private fun clearTables(db: SQLiteDatabase) {
        db.execSQL("PRAGMA foreign_keys = ON")
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM list_items")
            db.execSQL("DELETE FROM lists")
            db.execSQL("DELETE FROM items")
            db.execSQL("DELETE FROM item_names")
            db.execSQL("DELETE FROM store_names")
            db.execSQL("DELETE FROM locations")
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun insertItemName(name: String): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("name", name)
        }
        writableDatabase.insertOrThrow("item_names", null, values)
        return id
    }

    fun getAllItemNames(): List<Pair<String, String>> {
        val rows = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT id, name FROM item_names ORDER BY name COLLATE NOCASE ASC",
            null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                rows.add(cursor.getString(idIdx) to cursor.getString(nameIdx))
            }
        }
        return rows
    }

    fun updateItemName(id: String, name: String) {
        val values = ContentValues().apply {
            put("name", name)
        }
        val updated = writableDatabase.update("item_names", values, "id = ?", arrayOf(id))
        if (updated == 0) {
            throw IllegalStateException("No item_names row updated for id=$id")
        }
    }

    fun deleteItemName(id: String) {
        writableDatabase.delete("item_names", "id = ?", arrayOf(id))
    }

    fun insertStoreName(name: String): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("name", name)
        }
        writableDatabase.insertOrThrow("store_names", null, values)
        return id
    }

    fun getAllStoreNames(): List<Pair<String, String>> {
        val rows = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT id, name FROM store_names ORDER BY name COLLATE NOCASE ASC",
            null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                rows.add(cursor.getString(idIdx) to cursor.getString(nameIdx))
            }
        }
        return rows
    }

    fun updateStoreName(id: String, name: String) {
        val values = ContentValues().apply {
            put("name", name)
        }
        val updated = writableDatabase.update("store_names", values, "id = ?", arrayOf(id))
        if (updated == 0) {
            throw IllegalStateException("No store_names row updated for id=$id")
        }
    }

    fun deleteStoreName(id: String) {
        writableDatabase.delete("store_names", "id = ?", arrayOf(id))
    }

    fun insertLocation(name: String): String {
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("name", name)
        }
        writableDatabase.insertOrThrow("locations", null, values)
        return id
    }

    fun getAllLocations(): List<Pair<String, String>> {
        val rows = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT id, name FROM locations ORDER BY name COLLATE NOCASE ASC",
            null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                rows.add(cursor.getString(idIdx) to cursor.getString(nameIdx))
            }
        }
        return rows
    }

    fun updateLocation(id: String, name: String) {
        val values = ContentValues().apply {
            put("name", name)
        }
        val updated = writableDatabase.update("locations", values, "id = ?", arrayOf(id))
        if (updated == 0) {
            throw IllegalStateException("No locations row updated for id=$id")
        }
    }

    fun deleteLocation(id: String) {
        writableDatabase.delete("locations", "id = ?", arrayOf(id))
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
            put("unit", unit)
            put("store_name_id", storeNameId)
            put("location_id", locationId)
            put("details", details)
        }
        writableDatabase.insertOrThrow("items", null, values)
        return id
    }

    fun getAllItems(): List<ItemRecord> {
        val rows = mutableListOf<ItemRecord>()
        val sql = """
            SELECT
                i.id,
                i.item_name_id,
                n.name AS item_name,
                i.price,
                i.quantity,
                i.unit,
                i.store_name_id,
                s.name AS store_name,
                i.location_id,
                l.name AS location_name,
                i.details
            FROM items i
            JOIN item_names n ON i.item_name_id = n.id
            JOIN store_names s ON i.store_name_id = s.id
            JOIN locations l ON i.location_id = l.id
            ORDER BY n.name COLLATE NOCASE ASC
        """.trimIndent()

        readableDatabase.rawQuery(sql, null).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val itemNameIdIdx = cursor.getColumnIndexOrThrow("item_name_id")
            val itemNameIdx = cursor.getColumnIndexOrThrow("item_name")
            val priceIdx = cursor.getColumnIndexOrThrow("price")
            val quantityIdx = cursor.getColumnIndexOrThrow("quantity")
            val unitIdx = cursor.getColumnIndexOrThrow("unit")
            val storeNameIdIdx = cursor.getColumnIndexOrThrow("store_name_id")
            val storeNameIdx = cursor.getColumnIndexOrThrow("store_name")
            val locationIdIdx = cursor.getColumnIndexOrThrow("location_id")
            val locationNameIdx = cursor.getColumnIndexOrThrow("location_name")
            val detailsIdx = cursor.getColumnIndexOrThrow("details")

            while (cursor.moveToNext()) {
                rows.add(
                    ItemRecord(
                        id = cursor.getString(idIdx),
                        itemNameId = cursor.getString(itemNameIdIdx),
                        itemName = cursor.getString(itemNameIdx),
                        price = cursor.getDouble(priceIdx),
                        quantity = cursor.getDouble(quantityIdx),
                        unit = cursor.getString(unitIdx),
                        storeNameId = cursor.getString(storeNameIdIdx),
                        storeName = cursor.getString(storeNameIdx),
                        locationId = cursor.getString(locationIdIdx),
                        locationName = cursor.getString(locationNameIdx),
                        details = cursor.getString(detailsIdx)
                    )
                )
            }
        }
        return rows
    }

    fun updateItem(
        id: String,
        itemNameId: String,
        price: Double,
        quantity: Double,
        unit: String,
        storeNameId: String,
        locationId: String,
        details: String
    ) {
        val values = ContentValues().apply {
            put("item_name_id", itemNameId)
            put("price", price)
            put("quantity", quantity)
            put("unit", unit)
            put("store_name_id", storeNameId)
            put("location_id", locationId)
            put("details", details)
        }
        writableDatabase.update("items", values, "id = ?", arrayOf(id))
    }

    fun deleteItem(id: String) {
        writableDatabase.delete("items", "id = ?", arrayOf(id))
    }

    fun getAllLists(): List<SavedList> {
        val rows = mutableListOf<SavedList>()
        val sql = """
            SELECT
                l.id,
                l.name,
                l.is_favorite,
                COUNT(li.item_id) AS item_count
            FROM lists l
            LEFT JOIN list_items li ON l.id = li.list_id
            GROUP BY l.id, l.name, l.is_favorite
            ORDER BY l.name COLLATE NOCASE ASC
        """.trimIndent()

        readableDatabase.rawQuery(sql, null).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            val favIdx = cursor.getColumnIndexOrThrow("is_favorite")
            val countIdx = cursor.getColumnIndexOrThrow("item_count")
            while (cursor.moveToNext()) {
                rows.add(
                    SavedList(
                        id = cursor.getString(idIdx),
                        name = cursor.getString(nameIdx),
                        itemCount = cursor.getInt(countIdx),
                        isFavorite = cursor.getInt(favIdx) != 0
                    )
                )
            }
        }
        return rows
    }

    fun getFavoriteLists(): List<SavedList> {
        return getAllLists().filter { it.isFavorite }
    }

    fun setListFavorite(listId: String, isFavorite: Boolean) {
        val values = ContentValues().apply {
            put("is_favorite", if (isFavorite) 1 else 0)
        }
        writableDatabase.update("lists", values, "id = ?", arrayOf(listId))
    }

    fun getListItemIds(listId: String): List<String> {
        val ids = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT item_id FROM list_items WHERE list_id = ?",
            arrayOf(listId)
        ).use { cursor ->
            val colIndex = cursor.getColumnIndexOrThrow("item_id")
            while (cursor.moveToNext()) {
                ids.add(cursor.getString(colIndex))
            }
        }
        return ids
    }

    fun insertList(name: String, itemIds: List<String>) {
        val db = writableDatabase
        val listId = UUID.randomUUID().toString()
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("id", listId)
                put("name", name)
                put("is_favorite", 0)
            }
            db.insertOrThrow("lists", null, values)
            for (itemId in itemIds) {
                val itemValues = ContentValues().apply {
                    put("list_id", listId)
                    put("item_id", itemId)
                }
                db.insertOrThrow("list_items", null, itemValues)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun updateList(listId: String, name: String, itemIds: List<String>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("name", name)
            }
            val updated = db.update("lists", values, "id = ?", arrayOf(listId))
            if (updated == 0) {
                throw IllegalStateException("No list updated for id=$listId")
            }
            db.delete("list_items", "list_id = ?", arrayOf(listId))
            for (itemId in itemIds) {
                val itemValues = ContentValues().apply {
                    put("list_id", listId)
                    put("item_id", itemId)
                }
                db.insertOrThrow("list_items", null, itemValues)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun overwriteListByName(editingListId: String, name: String, itemIds: List<String>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            var existingId: String? = null
            db.rawQuery(
                "SELECT id FROM lists WHERE name = ? COLLATE NOCASE",
                arrayOf(name)
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    existingId = cursor.getString(cursor.getColumnIndexOrThrow("id"))
                }
            }

            if (existingId != null && existingId != editingListId) {
                db.delete("lists", "id = ?", arrayOf(existingId))
            }

            val values = ContentValues().apply {
                put("name", name)
            }
            db.update("lists", values, "id = ?", arrayOf(editingListId))
            db.delete("list_items", "list_id = ?", arrayOf(editingListId))
            for (itemId in itemIds) {
                val itemValues = ContentValues().apply {
                    put("list_id", editingListId)
                    put("item_id", itemId)
                }
                db.insertOrThrow("list_items", null, itemValues)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteList(listId: String) {
        val db = writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        db.beginTransaction()
        try {
            db.delete("list_items", "list_id = ?", arrayOf(listId))
            val deleted = db.delete("lists", "id = ?", arrayOf(listId))
            if (deleted == 0) {
                throw IllegalStateException("No list deleted for id=$listId")
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}