package com.example.codebloom.ui.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.codebloom.R
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.databinding.ItemGalleryCardBinding
import com.example.codebloom.ui.builder.BuilderStageView

class GalleryAdapter(
    private val items: List<ChapterProgressEntity>,
    private val onClick: (ChapterProgressEntity) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemGalleryCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemGalleryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.binding.root.context
        holder.binding.ivThumb.setImageResource(
            BuilderStageView.resolveDrawable(item.chapterNumber, item.highestStage, isFailed = false)
        )
        holder.binding.ivThumb.contentDescription = context.getString(
            when (item.chapterNumber) {
                1 -> R.string.builder_flower
                2 -> R.string.builder_rocket
                else -> R.string.builder_robot
            }
        )
        holder.binding.tvObjectName.text = context.getString(
            when (item.chapterNumber) {
                1 -> R.string.chapter_flower
                2 -> R.string.chapter_rocket
                else -> R.string.chapter_robot
            }
        )
        holder.binding.tvStatus.text = when {
            item.isCompleted -> context.getString(R.string.gallery_status_completed)
            item.isUnlocked -> context.getString(R.string.gallery_status_progress, item.highestStage.coerceIn(1, 5))
            else -> context.getString(R.string.gallery_status_locked)
        }
        holder.binding.badgePerfect.visibility = if (item.isPerfect) View.VISIBLE else View.GONE
        holder.binding.root.alpha = if (item.isUnlocked) 1f else 0.6f
        holder.binding.root.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}
