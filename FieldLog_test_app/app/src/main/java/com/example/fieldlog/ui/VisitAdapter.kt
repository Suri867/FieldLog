package com.example.fieldlog.ui

import android.content.res.ColorStateList
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.fieldlog.R
import com.example.fieldlog.data.Outcome
import com.example.fieldlog.data.Visit
import com.example.fieldlog.databinding.ItemVisitBinding
import java.util.Date

class VisitAdapter : RecyclerView.Adapter<VisitAdapter.VH>() {

    private var items: List<Visit> = emptyList()

    fun submit(list: List<Visit>) {
        val oldList = items
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = oldList.size
            override fun getNewListSize() = list.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                oldList[oldPos].id == list[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                oldList[oldPos] == list[newPos]
        })
        items = list
        diff.dispatchUpdatesTo(this)
    }

    class VH(val b: ItemVisitBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemVisitBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, position: Int) {
        val v = items[position]
        val ctx = h.b.root.context

        h.b.shopName.text = v.shopName
        h.b.visitTime.text = DateFormat.getTimeFormat(ctx).format(Date(v.createdAt))

        if (v.note.isBlank()) {
            h.b.note.visibility = View.GONE
        } else {
            h.b.note.visibility = View.VISIBLE
            h.b.note.text = v.note
        }

        val (labelRes, fgRes, bgRes) = when (v.outcome) {
            Outcome.SOLD -> OutcomeStyle(
                R.string.outcome_sold,
                R.color.outcome_sold,
                R.color.outcome_sold_bg
            )
            Outcome.FOLLOW_UP -> OutcomeStyle(
                R.string.outcome_follow_up,
                R.color.outcome_follow,
                R.color.outcome_follow_bg
            )
            Outcome.NO_INTEREST -> OutcomeStyle(
                R.string.outcome_no_interest,
                R.color.outcome_no,
                R.color.outcome_no_bg
            )
        }
        val fgColor = ContextCompat.getColor(ctx, fgRes)
        val bgColor = ContextCompat.getColor(ctx, bgRes)

        // Outcome-tinted shop initial avatar
        val initial = v.shopName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "#"
        h.b.shopAvatar.text = initial
        h.b.shopAvatar.setTextColor(fgColor)
        h.b.shopAvatar.background?.mutate()?.setTint(bgColor)

        // Outcome pill
        h.b.outcome.setText(labelRes)
        h.b.outcome.setTextColor(fgColor)
        h.b.outcome.background?.mutate()?.setTint(bgColor)
        TextViewCompat.setCompoundDrawableTintList(h.b.outcome, ColorStateList.valueOf(fgColor))

        // Sync badge
        if (v.synced) {
            val syncColor = ContextCompat.getColor(ctx, R.color.synced)
            h.b.syncStatus.setText(R.string.synced_label)
            h.b.syncStatus.setTextColor(syncColor)
            h.b.syncStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(
                R.drawable.ic_check_circle, 0, 0, 0
            )
            TextViewCompat.setCompoundDrawableTintList(
                h.b.syncStatus,
                ColorStateList.valueOf(syncColor)
            )
        } else {
            val pendingColor = ContextCompat.getColor(ctx, R.color.pending)
            h.b.syncStatus.setText(R.string.pending_label)
            h.b.syncStatus.setTextColor(pendingColor)
            h.b.syncStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(
                R.drawable.ic_schedule, 0, 0, 0
            )
            TextViewCompat.setCompoundDrawableTintList(
                h.b.syncStatus,
                ColorStateList.valueOf(pendingColor)
            )
        }
    }

    override fun getItemCount() = items.size

    private data class OutcomeStyle(
        val labelRes: Int,
        val fgRes: Int,
        val bgRes: Int
    )
}
