package com.tourisain.weijian.data.model

import com.tourisain.weijian.data.database.entity.BlockEntity
import com.tourisain.weijian.data.database.entity.NoteCategoryEntity
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.data.database.entity.NotePropertyEntity
import com.tourisain.weijian.data.database.entity.NoteRevisionEntity
import com.tourisain.weijian.data.database.entity.UserEntity

/**
 * 备份文件结构。version 12 起分区层下线（分区名已合并进标签），移除 sections 字段。
 * version 13 起新增 blocks（块级引用的块 id），缺失时块引用会失效。
 * version 14 起新增 properties（笔记属性），缺失时属性会丢失。
 * 旧版本备份文件里的 accountRecords / categories 字段会被 Gson 直接忽略。
 */
data class BackupData(
    val version: Int? = 14,
    val timestamp: Long? = System.currentTimeMillis(),
    val notes: List<NoteEntity>? = null,
    val noteRevisions: List<NoteRevisionEntity>? = null,
    val user: UserEntity? = null,
    val noteCategories: List<NoteCategoryEntity>? = null,
    val blocks: List<BlockEntity>? = null,
    val properties: List<NotePropertyEntity>? = null,
    val appSettings: Map<String, Any>? = null,
    val cardVisibility: Map<String, Boolean>? = null
)
