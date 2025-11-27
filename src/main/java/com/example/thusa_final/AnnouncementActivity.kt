package com.example.thusa_final


import android.R
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.thusa_final.databinding.ActivityAnnouncementsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import retrofit2.http.Query

class AnnouncementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementsBinding
    private val db = FirebaseFirestore.getInstance()
    private var announcements = mutableListOf<Announcement>()
    private lateinit var adapter: AnnouncementAdapter
    private var filterCategory: String? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Spinner for categories (filter and post)
        val categories = resources.getStringArray(com.example.thusa_final.R.array.categories)
        val adapterSpinner = ArrayAdapter(this, R.layout.simple_spinner_item, categories)
        binding.spCategoryFilter.adapter = adapterSpinner
        binding.spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories.drop(1))

        // RecyclerView
        adapter = AnnouncementAdapter(announcements)
        binding.recyclerAnnouncements.layoutManager = LinearLayoutManager(this)
        binding.recyclerAnnouncements.adapter = adapter

        // Filter spinner listener
        binding.spCategoryFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                filterCategory = if (pos == 0) null else categories[pos]
                loadAnnouncements()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Post announcement logic
        binding.btnPost.setOnClickListener {
            val msg = binding.etAnnouncementMsg.text.toString().trim()
            val category = binding.spCategory.selectedItem.toString()
            if (msg.isEmpty()) {
                binding.etAnnouncementMsg.error = "Message required"
                return@setOnClickListener
            }
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "Anonymous"
            val username = FirebaseAuth.getInstance().currentUser?.displayName ?: "Anonymous"
            val newAnn = Announcement(
                userId = userId,
                username = username,
                message = msg,
                category = category,
                timestamp = System.currentTimeMillis()
            )
            // Add to Firestore
            db.collection("announcements").add(newAnn).addOnSuccessListener {
                binding.etAnnouncementMsg.text.clear()
                loadAnnouncements()
            }
        }

        // Initial load
        loadAnnouncements()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadAnnouncements() {
        var query: Query = db.collection("announcements").orderBy("timestamp", Query.Direction.DESCENDING)
        filterCategory?.let { cat ->
            query = query.whereEqualTo("category", cat)
        }
        query.get().addOnSuccessListener { result ->
            announcements.clear()
            for (doc in result) {
                val ann = doc.toObject(Announcement::class.java).copy(id = doc.id)
                announcements.add(ann)
            }
            adapter.notifyDataSetChanged()
        }
    }
}