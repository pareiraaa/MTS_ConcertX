package com.concertx.app.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.concertx.app.model.Concert
import com.concertx.app.model.User
import com.concertx.app.model.Transaction
import com.concertx.app.model.TransactionDetail

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "concertx.db"
        private const val DATABASE_VERSION = 1

        // Tabel Users
        const val TABLE_USERS = "Users"
        const val COL_USER_ID = "UserID"
        const val COL_USER_EMAIL = "Email"
        const val COL_USER_USERNAME = "Username"
        const val COL_USER_PHONE = "PhoneNumber"
        const val COL_USER_PASSWORD = "Password"

        // Tabel Concerts
        const val TABLE_CONCERTS = "Concerts"
        const val COL_CONCERT_ID = "ConcertID"
        const val COL_CONCERT_TITLE = "Title"
        const val COL_CONCERT_ARTIST = "Artist"
        const val COL_CONCERT_VENUE = "Venue"
        const val COL_CONCERT_CITY = "City"
        const val COL_CONCERT_LATITUDE = "Latitude"
        const val COL_CONCERT_LONGITUDE = "Longitude"
        const val COL_CONCERT_DATE = "Date"
        const val COL_CONCERT_PRICE = "Price"
        const val COL_CONCERT_IMAGE = "Image"
        const val COL_CONCERT_DESCRIPTION = "Description"
        const val COL_CONCERT_STOCK = "Stock"

        // Tabel Transactions
        const val TABLE_TRANSACTIONS = "Transactions"
        const val COL_TRANSACTION_ID = "TransactionID"
        const val COL_TRANSACTION_USER_ID = "UserId"
        const val COL_TRANSACTION_CONCERT_ID = "ConcertId"
        const val COL_TRANSACTION_QUANTITY = "Quantity"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_EMAIL TEXT NOT NULL,
                $COL_USER_USERNAME TEXT NOT NULL UNIQUE,
                $COL_USER_PHONE TEXT NOT NULL,
                $COL_USER_PASSWORD TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CONCERTS (
                $COL_CONCERT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CONCERT_TITLE TEXT NOT NULL,
                $COL_CONCERT_ARTIST TEXT NOT NULL,
                $COL_CONCERT_VENUE TEXT NOT NULL,
                $COL_CONCERT_CITY TEXT NOT NULL,
                $COL_CONCERT_LATITUDE REAL NOT NULL,
                $COL_CONCERT_LONGITUDE REAL NOT NULL,
                $COL_CONCERT_DATE TEXT NOT NULL,
                $COL_CONCERT_PRICE INTEGER NOT NULL,
                $COL_CONCERT_IMAGE TEXT,
                $COL_CONCERT_DESCRIPTION TEXT,
                $COL_CONCERT_STOCK INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_TRANSACTION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TRANSACTION_USER_ID INTEGER NOT NULL,
                $COL_TRANSACTION_CONCERT_ID INTEGER NOT NULL,
                $COL_TRANSACTION_QUANTITY INTEGER NOT NULL,
                FOREIGN KEY ($COL_TRANSACTION_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID),
                FOREIGN KEY ($COL_TRANSACTION_CONCERT_ID) REFERENCES $TABLE_CONCERTS($COL_CONCERT_ID)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONCERTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ===== USERS =====

    private fun userToValues(user: User): ContentValues {
        return ContentValues().apply {
            put(COL_USER_EMAIL, user.email)
            put(COL_USER_USERNAME, user.username)
            put(COL_USER_PHONE, user.phoneNumber)
            put(COL_USER_PASSWORD, user.password)
        }
    }

    fun insertUser(user: User): Long {
        return writableDatabase.insert(TABLE_USERS, null, userToValues(user))
    }

    fun checkLogin(username: String, password: String): User? {
        val cursor = readableDatabase.query(
            TABLE_USERS,
            null,
            "$COL_USER_USERNAME = ? AND $COL_USER_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )

        cursor.use {
            if (it.moveToFirst()) {
                return User(
                    id = it.getInt(it.getColumnIndexOrThrow(COL_USER_ID)),
                    email = it.getString(it.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    username = it.getString(it.getColumnIndexOrThrow(COL_USER_USERNAME)),
                    phoneNumber = it.getString(it.getColumnIndexOrThrow(COL_USER_PHONE)),
                    password = it.getString(it.getColumnIndexOrThrow(COL_USER_PASSWORD))
                )
            }
        }
        return null
    }

    fun isUsernameExists(username: String): Boolean {
        val cursor = readableDatabase.query(
            TABLE_USERS,
            arrayOf(COL_USER_ID),
            "$COL_USER_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )

        cursor.use {
            return it.count > 0
        }
    }

    fun getUserById(userId: Int): User? {
        readableDatabase.query(
            TABLE_USERS,
            null,
            "$COL_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, null
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return User(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USERNAME)),
                    phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD))
                )
            }
        }
        return null
    }

    // ===== CONCERTS =====

    private fun concertToValues(concert: Concert): ContentValues {
        return ContentValues().apply {
            put(COL_CONCERT_ID, concert.id)
            put(COL_CONCERT_TITLE, concert.title)
            put(COL_CONCERT_ARTIST, concert.artist)
            put(COL_CONCERT_VENUE, concert.venue)
            put(COL_CONCERT_CITY, concert.city)
            put(COL_CONCERT_LATITUDE, concert.latitude)
            put(COL_CONCERT_LONGITUDE, concert.longitude)
            put(COL_CONCERT_DATE, concert.date)
            put(COL_CONCERT_PRICE, concert.price)
            put(COL_CONCERT_IMAGE, concert.image)
            put(COL_CONCERT_DESCRIPTION, concert.description)
            put(COL_CONCERT_STOCK, concert.stock)
        }
    }

    fun insertConcert(concert: Concert): Long {
        return writableDatabase.insertWithOnConflict(
            TABLE_CONCERTS,
            null,
            concertToValues(concert),
            SQLiteDatabase.CONFLICT_IGNORE
        )
    }

    fun getAllConcerts(): List<Concert> {
        val concerts = mutableListOf<Concert>()

        val cursor = readableDatabase.query(
            TABLE_CONCERTS,
            null,
            null, null,
            null, null,
            "$COL_CONCERT_DATE ASC"
        )

        cursor.use {
            while (it.moveToNext()) {
                concerts.add(cursorToConcert(it))
            }
        }
        return concerts
    }

    fun getConcertById(concertId: Int): Concert? {
        val cursor = readableDatabase.query(
            TABLE_CONCERTS,
            null,
            "$COL_CONCERT_ID = ?",
            arrayOf(concertId.toString()),
            null, null, null
        )

        cursor.use {
            if (it.moveToFirst()) {
                return cursorToConcert(it)
            }
        }
        return null
    }

    private fun cursorToConcert(cursor: Cursor): Concert {
        return Concert(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CONCERT_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_TITLE)),
            artist = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_ARTIST)),
            venue = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_VENUE)),
            city = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_CITY)),
            latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CONCERT_LATITUDE)),
            longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CONCERT_LONGITUDE)),
            date = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_DATE)),
            price = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CONCERT_PRICE)),
            image = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_IMAGE)) ?: "",
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_DESCRIPTION)) ?: "",
            stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CONCERT_STOCK))
        )
    }

    fun searchConcerts(keyword: String): List<Concert> {
        val concerts = mutableListOf<Concert>()
        val pattern = "%$keyword%"

        readableDatabase.query(
            TABLE_CONCERTS,
            null,
            "$COL_CONCERT_TITLE LIKE ? OR $COL_CONCERT_ARTIST LIKE ? OR $COL_CONCERT_CITY LIKE ?",
            arrayOf(pattern, pattern, pattern),
            null, null,
            "$COL_CONCERT_DATE ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                concerts.add(cursorToConcert(cursor))
            }
        }
        return concerts
    }

    // ===== TRANSACTIONS =====

    private fun transactionToValues(transaction: Transaction): ContentValues {
        return ContentValues().apply {
            put(COL_TRANSACTION_USER_ID, transaction.userId)
            put(COL_TRANSACTION_CONCERT_ID, transaction.concertId)
            put(COL_TRANSACTION_QUANTITY, transaction.quantity)
        }
    }

    fun purchaseTicket(transaction: Transaction): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val updatedRows = db.compileStatement(
                """
                UPDATE $TABLE_CONCERTS
                SET $COL_CONCERT_STOCK = $COL_CONCERT_STOCK - ?
                WHERE $COL_CONCERT_ID = ? AND $COL_CONCERT_STOCK >= ?
                """.trimIndent()
            ).use { statement ->
                statement.bindLong(1, transaction.quantity.toLong())
                statement.bindLong(2, transaction.concertId.toLong())
                statement.bindLong(3, transaction.quantity.toLong())
                statement.executeUpdateDelete()
            }

            if (updatedRows != 1) return false

            val newId = db.insert(TABLE_TRANSACTIONS, null, transactionToValues(transaction))
            if (newId == -1L) return false

            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun getTransactionsByUser(userId: Int): List<TransactionDetail> {
        val transactions = mutableListOf<TransactionDetail>()

        val query = """
            SELECT t.$COL_TRANSACTION_ID, t.$COL_TRANSACTION_CONCERT_ID, t.$COL_TRANSACTION_QUANTITY,
                   c.$COL_CONCERT_TITLE, c.$COL_CONCERT_VENUE, c.$COL_CONCERT_DATE, c.$COL_CONCERT_IMAGE
            FROM $TABLE_TRANSACTIONS t
            INNER JOIN $TABLE_CONCERTS c
                ON t.$COL_TRANSACTION_CONCERT_ID = c.$COL_CONCERT_ID
            WHERE t.$COL_TRANSACTION_USER_ID = ?
            ORDER BY t.$COL_TRANSACTION_ID DESC
        """.trimIndent()

        readableDatabase.rawQuery(query, arrayOf(userId.toString())).use { cursor ->
            while (cursor.moveToNext()) {
                transactions.add(
                    TransactionDetail(
                        transactionId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_ID)),
                        concertId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_CONCERT_ID)),
                        quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_QUANTITY)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_TITLE)),
                        venue = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_VENUE)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_DATE)),
                        image = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONCERT_IMAGE)) ?: ""
                    )
                )
            }
        }
        return transactions
    }

    private fun findTransaction(db: SQLiteDatabase, transactionId: Int, userId: Int): Transaction? {
        db.query(
            TABLE_TRANSACTIONS, null,
            "$COL_TRANSACTION_ID = ? AND $COL_TRANSACTION_USER_ID = ?",
            arrayOf(transactionId.toString(), userId.toString()),
            null, null, null
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return Transaction(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_USER_ID)),
                    concertId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_CONCERT_ID)),
                    quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANSACTION_QUANTITY))
                )
            }
        }
        return null
    }

    private fun decreaseStock(db: SQLiteDatabase, concertId: Int, amount: Int): Boolean {
        val updatedRows = db.compileStatement(
            """
            UPDATE $TABLE_CONCERTS
            SET $COL_CONCERT_STOCK = $COL_CONCERT_STOCK - ?
            WHERE $COL_CONCERT_ID = ? AND $COL_CONCERT_STOCK >= ?
            """.trimIndent()
        ).use { statement ->
            statement.bindLong(1, amount.toLong())
            statement.bindLong(2, concertId.toLong())
            statement.bindLong(3, amount.toLong())
            statement.executeUpdateDelete()
        }
        return updatedRows == 1
    }

    private fun increaseStock(db: SQLiteDatabase, concertId: Int, amount: Int) {
        db.execSQL(
            "UPDATE $TABLE_CONCERTS SET $COL_CONCERT_STOCK = $COL_CONCERT_STOCK + ? WHERE $COL_CONCERT_ID = ?",
            arrayOf<Any>(amount, concertId)
        )
    }

    fun updateTransactionQuantity(transactionId: Int, userId: Int, newQuantity: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val oldTransaction = findTransaction(db, transactionId, userId) ?: return false
            val difference = newQuantity - oldTransaction.quantity

            if (difference > 0) {
                if (!decreaseStock(db, oldTransaction.concertId, difference)) return false
            } else if (difference < 0) {
                increaseStock(db, oldTransaction.concertId, -difference)
            }

            val values = ContentValues().apply {
                put(COL_TRANSACTION_QUANTITY, newQuantity)
            }
            val updatedRows = db.update(
                TABLE_TRANSACTIONS, values,
                "$COL_TRANSACTION_ID = ? AND $COL_TRANSACTION_USER_ID = ?",
                arrayOf(transactionId.toString(), userId.toString())
            )
            if (updatedRows != 1) return false

            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun deleteTransaction(transactionId: Int, userId: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val transaction = findTransaction(db, transactionId, userId) ?: return false

            increaseStock(db, transaction.concertId, transaction.quantity)

            val deletedRows = db.delete(
                TABLE_TRANSACTIONS,
                "$COL_TRANSACTION_ID = ? AND $COL_TRANSACTION_USER_ID = ?",
                arrayOf(transactionId.toString(), userId.toString())
            )
            if (deletedRows != 1) return false

            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }
}