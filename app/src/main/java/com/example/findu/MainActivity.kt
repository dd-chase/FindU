package com.example.findu

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.findu.adapters.ItemAdapter
import com.example.findu.auth.LoginActivity
import com.example.findu.databinding.ActivityMainBinding
import com.example.findu.models.Item
import com.example.findu.repository.ItemRepository
import com.example.findu.ui.AddEditItemActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val auth = FirebaseAuth.getInstance()
    private val repository = ItemRepository()
    private lateinit var adapter: ItemAdapter
    private var showOnlyMyItems = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (auth.currentUser == null) {
            redirectToLogin()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupFilterButtons()
        loadItems()

        binding.fabAddItem.setOnClickListener {
            startActivity(Intent(this, AddEditItemActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            redirectToLogin()
        }
    }

    private fun setupRecyclerView() {
        adapter = ItemAdapter(
            items = emptyList(),
            onEditClick = { item -> openEditScreen(item) },
            onDeleteClick = { item -> confirmDelete(item) },
            onClaimClick = { item -> confirmClaim(item) }
        )
        binding.recyclerViewItems.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewItems.adapter = adapter
    }

    private fun setupFilterButtons() {
        binding.btnAllItems.setOnClickListener {
            showOnlyMyItems = false
            updateFilterButtonStyles()
            loadItems()
        }

        binding.btnMyReports.setOnClickListener {
            showOnlyMyItems = true
            updateFilterButtonStyles()
            loadItems()
        }
    }

    private fun updateFilterButtonStyles() {
        if (showOnlyMyItems) {
            binding.btnMyReports.setBackgroundColor(Color.parseColor("#2563EB"))
            binding.btnMyReports.setTextColor(Color.WHITE)
            binding.btnAllItems.setBackgroundColor(Color.parseColor("#CBD5E1"))
            binding.btnAllItems.setTextColor(Color.parseColor("#1E293B"))
        } else {
            binding.btnAllItems.setBackgroundColor(Color.parseColor("#2563EB"))
            binding.btnAllItems.setTextColor(Color.WHITE)
            binding.btnMyReports.setBackgroundColor(Color.parseColor("#CBD5E1"))
            binding.btnMyReports.setTextColor(Color.parseColor("#1E293B"))
        }
    }

    private fun loadItems() {
        repository.observeItems(onlyMyItems = showOnlyMyItems) { itemList ->
            adapter.updateList(itemList)
        }
    }

    private fun openEditScreen(item: Item) {
        val intent = Intent(this, AddEditItemActivity::class.java).apply {
            putExtra("ITEM_ID", item.itemId)
            putExtra("OWNER_ID", item.ownerId)
            putExtra("OWNER_EMAIL", item.ownerEmail)
            putExtra("TITLE", item.title)
            putExtra("CATEGORY", item.category)
            putExtra("LOCATION", item.location)
            putExtra("DATE", item.dateReported)
            putExtra("DESCRIPTION", item.description)
            putExtra("STATUS", item.status)
            putExtra("CLAIMED_BY", item.claimedBy)
        }
        startActivity(intent)
    }

    private fun confirmDelete(item: Item) {
        AlertDialog.Builder(this)
            .setTitle("Delete Report")
            .setMessage("Are you sure you want to delete '${item.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                repository.deleteItem(item.itemId) { success, error ->
                    if (success) {
                        Toast.makeText(this, "Report deleted", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Delete failed: $error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmClaim(item: Item) {
        val claimerEmail = auth.currentUser?.email ?: "Unknown User"
        AlertDialog.Builder(this)
            .setTitle("Claim Item")
            .setMessage("Mark '${item.title}' as claimed by $claimerEmail?")
            .setPositiveButton("Confirm Claim") { _, _ ->
                val claimedItem = item.copy(
                    status = "CLAIMED",
                    isResolved = true,
                    claimedBy = claimerEmail
                )
                repository.updateItem(claimedItem) { success, error ->
                    if (success) {
                        Toast.makeText(this, "Item marked as CLAIMED!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Claim failed: $error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}