package com.importantpeople.reportapp.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.importantpeople.reportapp.data.model.Report
import com.importantpeople.reportapp.data.model.ReportCategory
import com.importantpeople.reportapp.data.model.ReportStatus
import com.importantpeople.reportapp.data.model.UserProfile

/** Conversión entre los modelos de la app y los documentos de Firestore. */

fun Report.toFirestoreMap(): Map<String, Any?> = mapOf(
    "userId" to userId,
    "category" to category.name,
    "comment" to comment,
    "latitude" to latitude,
    "longitude" to longitude,
    "address" to address,
    "status" to status.name,
    "createdAt" to createdAt,
    "photoBase64" to photoBase64
)

fun DocumentSnapshot.toReport(): Report? {
    if (!exists()) return null
    return Report(
        id = id,
        userId = getString("userId").orEmpty(),
        category = ReportCategory.fromName(getString("category")),
        comment = getString("comment").orEmpty(),
        latitude = getDouble("latitude") ?: 0.0,
        longitude = getDouble("longitude") ?: 0.0,
        address = getString("address").orEmpty(),
        status = ReportStatus.fromName(getString("status")),
        createdAt = getLong("createdAt") ?: 0L,
        photoBase64 = getString("photoBase64")
    )
}

fun DocumentSnapshot.toUserProfile(email: String = ""): UserProfile = UserProfile(
    id = id,
    name = getString("name").orEmpty(),
    email = email,
    points = getLong("points")?.toInt() ?: 0,
    reportsCount = getLong("reportsCount")?.toInt() ?: 0
)
