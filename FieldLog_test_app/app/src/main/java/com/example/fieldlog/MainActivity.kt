package com.example.fieldlog

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fieldlog.data.Outcome
import com.example.fieldlog.data.Visit
import com.example.fieldlog.data.VisitRepository
import com.example.fieldlog.databinding.ActivityMainBinding
import com.example.fieldlog.sync.FakeSyncApi
import com.example.fieldlog.sync.SyncManager
import com.example.fieldlog.ui.LogVisitActivity
import com.example.fieldlog.ui.VisitAdapter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: VisitRepository
    private lateinit var syncManager: SyncManager
    private val adapter = VisitAdapter()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dateFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        binding.toolbar.subtitle = dateFormat.format(Date())

        repo = VisitRepository(this)
        syncManager = SyncManager(repo, FakeSyncApi(), lifecycleScope)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        lifecycleScope.launch {
            repo.visitsToday().collect { visits ->
                adapter.submit(visits)
                updateEmptyState(visits.isEmpty())
                updateSummary(visits)
                updateSyncChip(visits)
                syncManager.trigger()
            }
        }

        binding.fabLogVisit.setOnClickListener {
            startActivity(Intent(this, LogVisitActivity::class.java))
        }
    }

    private fun updateEmptyState(empty: Boolean) {
        binding.emptyState.visibility = if (empty) View.VISIBLE else View.GONE
        binding.recycler.visibility = if (empty) View.GONE else View.VISIBLE
    }

    private fun updateSummary(visits: List<Visit>) {
        binding.statTotal.text = visits.size.toString()
        binding.statSold.text = visits.count { it.outcome == Outcome.SOLD }.toString()
        binding.statFollowUp.text = visits.count { it.outcome == Outcome.FOLLOW_UP }.toString()
    }

    private fun updateSyncChip(visits: List<Visit>) {
        val pending = visits.count { !it.synced }
        val (text, fgRes, bgRes, iconRes) = if (pending == 0) {
            ChipStyle(
                getString(R.string.sync_all_done),
                R.color.synced,
                R.color.synced_bg,
                R.drawable.ic_check_circle
            )
        } else {
            ChipStyle(
                getString(R.string.sync_pending, pending),
                R.color.pending,
                R.color.pending_bg,
                R.drawable.ic_schedule
            )
        }
        val fgColor = ContextCompat.getColor(this, fgRes)
        val bgColor = ContextCompat.getColor(this, bgRes)
        binding.syncChip.text = text
        binding.syncChip.setTextColor(fgColor)
        binding.syncChip.chipBackgroundColor = ColorStateList.valueOf(bgColor)
        binding.syncChip.chipStrokeColor = ColorStateList.valueOf(fgColor)
        binding.syncChip.setChipIconResource(iconRes)
        binding.syncChip.chipIconTint = ColorStateList.valueOf(fgColor)
    }

    private data class ChipStyle(
        val text: String,
        val fgRes: Int,
        val bgRes: Int,
        val iconRes: Int
    )
}
