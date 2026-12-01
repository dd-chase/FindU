package com.example.findu.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.findu.databinding.ItemRowBinding
import com.example.findu.models.Item
import com.google.firebase.auth.FirebaseAuth

class ItemAdapter(
    private var items: List<Item>,
    private val onEditClick: (Item) -> Unit,
    private val onDeleteClick: (Item) -> Unit,
    private val onClaimClick: (Item) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    private val currentUid = FirebaseAuth.getInstance().currentUser?.uid

    inner class ItemViewHolder(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvItemTitle.text = item.title
            tvItemCategory.text = item.category
            tvItemDate.text = item.dateReported
            tvItemDescription.text = item.description
            tvItemLocation.text = "Location: ${item.location}"

            val idTag = if (item.ownerStudentId.isNotEmpty() && item.ownerStudentId != "N/A") {
                " • ID: ${item.ownerStudentId}"
            } else {
                ""
            }
            val roleLabel = if (item.status == "FOUND") "Found by" else "Posted by"
            tvOwnerEmail.text = "$roleLabel: ${item.ownerEmail}$idTag"

            tvItemStatus.text = item.status
            when (item.status) {
                "LOST" -> tvItemStatus.setBackgroundColor(Color.parseColor("#DC2626"))
                "FOUND" -> tvItemStatus.setBackgroundColor(Color.parseColor("#16A34A"))
                "CLAIMED" -> tvItemStatus.setBackgroundColor(Color.parseColor("#64748B"))
            }

            if (item.status == "CLAIMED" && item.claimedBy.isNotEmpty()) {
                tvClaimedBy.visibility = View.VISIBLE
                tvClaimedBy.text = "Claimed by: ${item.claimedBy}"
            } else {
                tvClaimedBy.visibility = View.GONE
            }

            if (item.ownerId == currentUid) {
                layoutOwnerActions.visibility = View.VISIBLE
                btnClaimItem.visibility = View.GONE
                btnEditItem.setOnClickListener { onEditClick(item) }
                btnDeleteItem.setOnClickListener { onDeleteClick(item) }
            } else {
                layoutOwnerActions.visibility = View.GONE
                if (item.status != "CLAIMED") {
                    btnClaimItem.visibility = View.VISIBLE
                    btnClaimItem.setOnClickListener { onClaimClick(item) }
                } else {
                    btnClaimItem.visibility = View.GONE
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<Item>) {
        items = newItems
        notifyDataSetChanged()
    }
}