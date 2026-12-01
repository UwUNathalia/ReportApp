package com.importantpeople.reportapp

import com.importantpeople.reportapp.data.model.Report
import com.importantpeople.reportapp.data.model.ReportCategory
import com.importantpeople.reportapp.data.model.ReportStatus
import com.importantpeople.reportapp.data.repository.FakeReportRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeReportRepositoryTest {

    @Test
    fun newReport_appearsInUserReports_asPending() = runTest {
        val repository = FakeReportRepository()

        val id = repository.addReport(
            Report(userId = "u1", category = ReportCategory.POTHOLE, comment = "Hueco")
        ).getOrThrow()

        val mine = repository.observeUserReports("u1").first()
        assertEquals(1, mine.size)
        assertEquals(id, mine.first().id)
        assertEquals(ReportStatus.PENDING, mine.first().status)
    }

    @Test
    fun communityReports_areOnTheMap() = runTest {
        val repository = FakeReportRepository()
        assertTrue(repository.observeReports().first().isNotEmpty())
    }
}
