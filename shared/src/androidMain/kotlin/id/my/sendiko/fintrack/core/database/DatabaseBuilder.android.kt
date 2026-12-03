package id.my.sendiko.fintrack.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<FinTrackDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath(DATABASE_NAME)
    return Room.databaseBuilder<FinTrackDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
