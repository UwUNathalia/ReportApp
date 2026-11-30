package com.importantpeople.reportapp.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.importantpeople.reportapp.data.model.Report
import com.importantpeople.reportapp.data.model.Rewards
import com.importantpeople.reportapp.data.remote.FirestoreCollections
import com.importantpeople.reportapp.data.remote.toFirestoreMap
import com.importantpeople.reportapp.data.remote.toReport
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Reportes guardados en Cloud Firestore. Se escuchan los cambios en tiempo real,
 * así el mapa y "Mis reportes" se actualizan solos.
 */
class FirebaseReportRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ReportRepository {

    private val collection = db.collection(FirestoreCollections.REPORTS)

    override fun observeReports(): Flow<List<Report>> = callbackFlow {
        val registration = collection.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                // Por ejemplo sin conexión o sin sesión: se muestra la lista vacía
                trySend(emptyList())
                return@addSnapshotListener
            }
            trySend(snapshot.documents.mapNotNull { it.toReport() })
        }
        awaitClose { registration.remove() }
    }

    override fun observeUserReports(userId: String): Flow<List<Report>> =
        observeReports().map { list ->
            list.filter { it.userId == userId }.sortedByDescending { it.createdAt }
        }

    override suspend fun getReport(id: String): Report? =
        runCatching { collection.document(id).get().await().toReport() }.getOrNull()

    override suspend fun addReport(report: Report): Result<String> = runCatching {
        val doc = collection.document()
        val userRef = db.collection(FirestoreCollections.USERS).document(report.userId)

        // Se guarda el reporte y se suman los puntos del usuario en una sola operación
        db.batch()
            .set(doc, report.copy(id = doc.id).toFirestoreMap())
            .set(
                userRef,
                mapOf(
                    "points" to FieldValue.increment(Rewards.POINTS_PER_REPORT.toLong()),
                    "reportsCount" to FieldValue.increment(1L)
                ),
                SetOptions.merge()
            )
            .commit()
            .await()
        doc.id
    }
}
