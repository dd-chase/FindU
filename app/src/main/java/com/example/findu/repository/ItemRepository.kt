package com.example.findu.repository

import com.example.findu.models.Item
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ItemRepository {

    private val database = FirebaseDatabase.getInstance().reference
    private val itemsRef = database.child("items")
    private val usersRef = database.child("users")
    private val auth = FirebaseAuth.getInstance()

    fun createItem(
        title: String,
        description: String,
        category: String,
        status: String,
        location: String,
        dateReported: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        val user = auth.currentUser ?: return onComplete(false, "User not logged in")
        val newItemRef = itemsRef.push()
        val itemId = newItemRef.key ?: return onComplete(false, "Failed to generate ID")

        usersRef.child(user.uid).child("studentId").get()
            .addOnSuccessListener { snapshot ->
                val studentId = snapshot.getValue(String::class.java) ?: "N/A"
                val item = Item(
                    itemId = itemId,
                    ownerId = user.uid,
                    ownerEmail = user.email ?: "Unknown",
                    ownerStudentId = studentId,
                    title = title,
                    description = description,
                    category = category,
                    status = status,
                    location = location,
                    dateReported = dateReported,
                    isResolved = false,
                    claimedBy = ""
                )
                newItemRef.setValue(item)
                    .addOnSuccessListener { onComplete(true, null) }
                    .addOnFailureListener { e -> onComplete(false, e.message) }
            }
            .addOnFailureListener { e ->
                onComplete(false, e.message)
            }
    }

    fun observeItems(onlyMyItems: Boolean, onResult: (List<Item>) -> Unit) {
        val currentUid = auth.currentUser?.uid
        itemsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Item>()
                for (child in snapshot.children) {
                    val item = child.getValue(Item::class.java)
                    if (item != null) {
                        if (!onlyMyItems || item.ownerId == currentUid) {
                            list.add(item)
                        }
                    }
                }
                onResult(list.reversed())
            }

            override fun onCancelled(error: DatabaseError) {
                onResult(emptyList())
            }
        })
    }

    fun updateItem(item: Item, onComplete: (Boolean, String?) -> Unit) {
        itemsRef.child(item.itemId).setValue(item)
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.message) }
    }

    fun deleteItem(itemId: String, onComplete: (Boolean, String?) -> Unit) {
        itemsRef.child(itemId).removeValue()
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.message) }
    }
}