package com.concertx.app.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.concertx.app.model.User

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
}