package com.project71.salecentral.data.local.database

import android.content.Context
import androidx.room.Room

object DataBaseProvider {

    fun createDatabase(context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sale_central_database"
        ).build()
    }
}