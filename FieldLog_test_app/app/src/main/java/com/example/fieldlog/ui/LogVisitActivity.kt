package com.example.fieldlog.ui

import android.content.res.ColorStateList
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.fieldlog.R
import com.example.fieldlog.data.Outcome
import com.example.fieldlog.data.VisitRepository
import com.example.fieldlog.databinding.ActivityLogVisitBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class LogVisitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogVisitBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogVisitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        styleOutcomeChip(binding.chipSold, R.color.outcome_sold, R.color.outcome_sold_bg)
        styleOutcomeChip(binding.chipFollowUp, R.color.outcome_follow, R.color.outcome_follow_bg)
        styleOutcomeChip(binding.chipNoInterest, R.color.outcome_no, R.color.outcome_no_bg)

        binding.shopNameInput.doAfterTextChanged {
            if (!it.isNullOrBlank() && binding.shopNameLayout.error != null) {
                binding.shopNameLayout.error = null
            }
        }

        binding.saveButton.setOnClickListener {
            val shop = binding.shopNameInput.text?.toString()?.trim().orEmpty()
            if (shop.isEmpty()) {
                binding.shopNameLayout.error = getString(R.string.shop_name_required)
                binding.shopNameInput.requestFocus()
                return@setOnClickListener
            }
            binding.shopNameLayout.error = null

            val outcome = when (binding.outcomeChipGroup.checkedChipId) {
                R.id.chipFollowUp -> Outcome.FOLLOW_UP
                R.id.chipNoInterest -> Outcome.NO_INTEREST
                else -> Outcome.SOLD
            }
            val note = binding.noteInput.text?.toString()?.trim().orEmpty()

            binding.saveButton.isEnabled = false
            binding.saveButton.setText(R.string.saving)

            lifecycleScope.launch {
                VisitRepository(this@LogVisitActivity).logVisit(shop, outcome, note)
                finish()
            }
        }
    }

    private fun styleOutcomeChip(chip: Chip, fgRes: Int, bgRes: Int) {
        val fg = ContextCompat.getColor(this, fgRes)
        val bg = ContextCompat.getColor(this, bgRes)
        val surface = ContextCompat.getColor(this, R.color.card_bg)
        val outline = ContextCompat.getColor(this, R.color.card_stroke)
        val mutedText = ContextCompat.getColor(this, R.color.on_surface_variant)

        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf()
        )
        chip.chipBackgroundColor = ColorStateList(states, intArrayOf(bg, surface))
        chip.chipStrokeColor = ColorStateList(states, intArrayOf(fg, outline))
        chip.setTextColor(ColorStateList(states, intArrayOf(fg, mutedText)))
        chip.checkedIconTint = ColorStateList.valueOf(fg)
    }
}
