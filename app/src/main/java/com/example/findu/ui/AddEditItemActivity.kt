package com.example.findu.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.findu.databinding.ActivityAddEditItemBinding
import com.example.findu.models.Item
import com.example.findu.repository.ItemRepository
import java.util.Calendar
import java.util.Locale

class AddEditItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditItemBinding
    private val repository = ItemRepository()
    private var editingItemId: String? = null
    private var editingOwnerId: String = ""
    private var editingOwnerEmail: String = ""
    private var editingClaimedBy: String = ""

    private val categories = arrayOf(
        "Electronics & Gadgets",
        "ID / Wallet / Cards",
        "Tumbler / Lunchbox",
        "Books & School Supplies",
        "Bags & Clothing",
        "Keys & Accessories",
        "Others"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        setupPickers()
        setupStatusListener()

        editingItemId = intent.getStringExtra("ITEM_ID")
        if (editingItemId != null) {
            // EDIT MODE: Show CLAIMED option and pre-fill fields
            binding.tvFormHeader.text = "Update Item Report"
            binding.btnSaveItem.text = "Save Changes"
            binding.rbClaimed.visibility = View.VISIBLE

            editingOwnerId = intent.getStringExtra("OWNER_ID") ?: ""
            editingOwnerEmail = intent.getStringExtra("OWNER_EMAIL") ?: ""
            editingClaimedBy = intent.getStringExtra("CLAIMED_BY") ?: ""

            binding.etItemTitle.setText(intent.getStringExtra("TITLE"))
            binding.etItemCategory.setText(intent.getStringExtra("CATEGORY"))
            binding.etItemLocation.setText(intent.getStringExtra("LOCATION"))
            binding.etItemDate.setText(intent.getStringExtra("DATE"))
            binding.etItemDescription.setText(intent.getStringExtra("DESCRIPTION"))

            when (intent.getStringExtra("STATUS")) {
                "LOST" -> {
                    binding.rbLost.isChecked = true
                    binding.etItemDate.hint = "Date Lost"
                }
                "FOUND" -> {
                    binding.rbFound.isChecked = true
                    binding.etItemDate.hint = "Date Found"
                }
                "CLAIMED" -> {
                    binding.rbClaimed.isChecked = true
                    binding.etItemDate.hint = "Date Found / Claimed"
                }
            }
        } else {
            // CREATE MODE (+ button): Keep CLAIMED hidden
            binding.rbClaimed.visibility = View.GONE
            binding.etItemDate.hint = "Date Lost"
        }

        binding.btnSaveItem.setOnClickListener {
            saveItem()
        }
    }

    private fun setupStatusListener() {
        binding.rgStatus.setOnCheckedChangeListener { _, checkedId ->
            binding.etItemDate.hint = when (checkedId) {
                binding.rbFound.id -> "Date Found"
                binding.rbClaimed.id -> "Date Found / Claimed"
                else -> "Date Lost"
            }
        }
    }

    private fun setupPickers() {
        // Clickable Category Selector
        binding.etItemCategory.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setItems(categories) { _, which ->
                    binding.etItemCategory.setText(categories[which])
                }
                .show()
        }

        // Clickable Calendar Date Picker
        binding.etItemDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val formattedDate = String.format(
                        Locale.US,
                        "%04d-%02d-%02d",
                        selectedYear,
                        selectedMonth + 1,
                        selectedDay
                    )
                    binding.etItemDate.setText(formattedDate)
                },
                year,
                month,
                day
            )
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }
    }

    private fun saveItem() {
        val title = binding.etItemTitle.text.toString().trim()
        val category = binding.etItemCategory.text.toString().trim()
        val location = binding.etItemLocation.text.toString().trim()
        val date = binding.etItemDate.text.toString().trim()
        val description = binding.etItemDescription.text.toString().trim()

        val status = when {
            binding.rbFound.isChecked -> "FOUND"
            binding.rbClaimed.isChecked -> "CLAIMED"
            else -> "LOST"
        }

        if (title.isEmpty() || category.isEmpty() || location.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill in title, category, location, and date", Toast.LENGTH_SHORT).show()
            return
        }

        if (editingItemId == null) {
            repository.createItem(title, description, category, status, location, date) { success, error ->
                if (success) {
                    Toast.makeText(this, "Report posted!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error: $error", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            val updatedItem = Item(
                itemId = editingItemId!!,
                ownerId = editingOwnerId,
                ownerEmail = editingOwnerEmail,
                title = title,
                description = description,
                category = category,
                status = status,
                location = location,
                dateReported = date,
                isResolved = (status == "CLAIMED"),
                claimedBy = if (status == "CLAIMED") editingClaimedBy else ""
            )
            repository.updateItem(updatedItem) { success, error ->
                if (success) {
                    Toast.makeText(this, "Report updated!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Update failed: $error", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}