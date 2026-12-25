package com.tourisain.weijian.data.repository

import android.content.Context
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tourisain.weijian.data.database.AppDatabase
import com.tourisain.weijian.data.database.dao.UserDao
import com.tourisain.weijian.data.database.entity.UserEntity
import com.tourisain.weijian.data.preferences.UserPreferences
import com.tourisain.weijian.util.DeviceUtil
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class UserRepository @Inject constructor(
    val userDao: UserDao,
    private val db: AppDatabase,
    private val userPreferences: UserPreferences,
    @ApplicationContext private val context: Context
) {
    private val identityMigrationMutex = Mutex()
    @Volatile private var legacyUnknownDataMigrated = false

    val currentUserId: Flow<String> = combine(
        userPreferences.currentUserId,
        userPreferences.isPrivacyPolicyAccepted,
        userPreferences.isUserAgreementAccepted
    ) { storedUserId, privacyAccepted, agreementAccepted ->
        if (privacyAccepted && agreementAccepted) {
            normalizeUserId(storedUserId)
        } else {
            PRE_CONSENT_USER_ID
        }
    }

    val currentUserState: Flow<UserEntity?> = currentUserId.flatMapLatest { userId ->
        userDao.getUserByIdFlow(userId)
    }

    suspend fun ensureLocalUserId(): String = withContext(Dispatchers.IO) {
        if (!hasAcceptedRequiredPolicies()) {
            return@withContext PRE_CONSENT_USER_ID
        }
        val userId = localDeviceUserId()
        val storedUserId = userPreferences.currentUserId.first()
        if (storedUserId.isNullOrBlank() || storedUserId == LEGACY_UNKNOWN_USER_ID) {
            userPreferences.setCurrentUserId(userId)
        }
        migrateLegacyUnknownUserData(userId)
        userId
    }

    suspend fun createDefaultUser(userId: String): UserEntity {
        val user = UserEntity(
            id = userId,
            username = "User",
            passwordHash = "",
            avatarUri = null,
            avatarFrameId = "frame_1"
        )
        userDao.insertUser(user)
        return user
    }

    suspend fun updateUsername(userId: String, newName: String): UserEntity {
        val cleanName = newName.trim()
        require(cleanName.isNotEmpty()) { "Username cannot be empty" }

        val user = userDao.getUserById(userId) ?: createDefaultUser(userId)
        val updatedUser = user.copy(username = cleanName)
        val changedRows = userDao.updateUsername(user.id, cleanName)
        if (changedRows == 0) {
            userDao.insertUser(updatedUser)
        }
        return updatedUser
    }

    suspend fun updateAvatar(userId: String, avatarUri: String) {
        val user = userDao.getUserById(userId) ?: return
        userDao.updateUser(user.copy(avatarUri = avatarUri))
    }

    private fun normalizeUserId(userId: String?): String {
        return userId
            ?.takeIf { it.isNotBlank() && it != LEGACY_UNKNOWN_USER_ID }
            ?: localDeviceUserId()
    }

    private fun localDeviceUserId(): String {
        return DeviceUtil.getDeviceId(context).ifBlank { LOCAL_DEVICE_FALLBACK_USER_ID }
    }

    private suspend fun hasAcceptedRequiredPolicies(): Boolean {
        return userPreferences.isPrivacyPolicyAccepted.first() &&
            userPreferences.isUserAgreementAccepted.first()
    }

    private suspend fun migrateLegacyUnknownUserData(localUserId: String) {
        if (legacyUnknownDataMigrated || localUserId == LEGACY_UNKNOWN_USER_ID) return
        identityMigrationMutex.withLock {
            if (legacyUnknownDataMigrated) return
            db.withTransaction {
                val writableDb = db.openHelper.writableDatabase
                mergeLegacyUserRow(writableDb, localUserId)
                USER_ID_TABLES.forEach { table ->
                    writableDb.execSQL(
                        "UPDATE $table SET user_id = ? WHERE user_id = ?",
                        arrayOf(localUserId, LEGACY_UNKNOWN_USER_ID)
                    )
                }
            }
            legacyUnknownDataMigrated = true
        }
    }

    private fun mergeLegacyUserRow(db: SupportSQLiteDatabase, localUserId: String) {
        db.execSQL(
            """
            INSERT OR IGNORE INTO users (
                id, username, password_hash, avatar_uri, avatar_frame_id, created_at
            )
            SELECT ?, username, password_hash, avatar_uri, avatar_frame_id, created_at
            FROM users WHERE id = ?
            """.trimIndent(),
            arrayOf(localUserId, LEGACY_UNKNOWN_USER_ID)
        )
        db.execSQL(
            """
            UPDATE users SET
                username = CASE
                    WHEN username = 'User' THEN COALESCE((SELECT username FROM users WHERE id = ? AND username <> ''), username)
                    ELSE username
                END,
                password_hash = CASE
                    WHEN password_hash = '' THEN COALESCE((SELECT password_hash FROM users WHERE id = ?), password_hash)
                    ELSE password_hash
                END,
                avatar_uri = COALESCE(avatar_uri, (SELECT avatar_uri FROM users WHERE id = ?)),
                avatar_frame_id = COALESCE(avatar_frame_id, (SELECT avatar_frame_id FROM users WHERE id = ?)),
                created_at = MIN(created_at, COALESCE((SELECT created_at FROM users WHERE id = ?), created_at))
            WHERE id = ? AND EXISTS (SELECT 1 FROM users WHERE id = ?)
            """.trimIndent(),
            arrayOf(
                LEGACY_UNKNOWN_USER_ID,
                LEGACY_UNKNOWN_USER_ID,
                LEGACY_UNKNOWN_USER_ID,
                LEGACY_UNKNOWN_USER_ID,
                LEGACY_UNKNOWN_USER_ID,
                localUserId,
                LEGACY_UNKNOWN_USER_ID
            )
        )
        db.execSQL(
            "DELETE FROM users WHERE id = ? AND EXISTS (SELECT 1 FROM users WHERE id = ?)",
            arrayOf(LEGACY_UNKNOWN_USER_ID, localUserId)
        )
    }

    private companion object {
        const val LEGACY_UNKNOWN_USER_ID = "unknown"
        const val LOCAL_DEVICE_FALLBACK_USER_ID = "local-device"
        const val PRE_CONSENT_USER_ID = "pre-consent"
        val USER_ID_TABLES = listOf(
            "notes",
            "note_categories"
        )
    }
}
