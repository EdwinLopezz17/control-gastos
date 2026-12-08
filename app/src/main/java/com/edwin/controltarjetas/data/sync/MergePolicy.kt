package com.edwin.controltarjetas.data.sync

enum class MergeAction { WRITE_REMOTE, KEEP_LOCAL, SKIP }

fun decideMerge(localUpdatedAt: Long?, remoteUpdatedAt: Long, remoteDeleted: Boolean): MergeAction = when {
    localUpdatedAt == null -> if (remoteDeleted) MergeAction.SKIP else MergeAction.WRITE_REMOTE
    remoteUpdatedAt >= localUpdatedAt -> MergeAction.WRITE_REMOTE
    else -> MergeAction.KEEP_LOCAL
}
