package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.VeesRepository

class VeesShopApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: VeesRepository by lazy { VeesRepository(this, database.veesDao()) }
}
