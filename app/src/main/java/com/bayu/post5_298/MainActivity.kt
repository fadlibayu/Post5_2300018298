package com.bayu.post5_298

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var dao: PostDao
    private lateinit var adapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)
        dao = db.postDao()

        adapter = PostAdapter(
            onEdit = ::showEditDialog,
            onDelete = ::deletePost
        )

        val rv = findViewById<RecyclerView>(R.id.rvPosts)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // Observing posts safely
        dao.getAllPosts().observe(this) { posts ->
            if (posts != null) {
                adapter.setData(posts)
            }
        }

        findViewById<FloatingActionButton>(R.id.btnAdd)?.setOnClickListener {
            showAddDialog()
        }

        setupStories()
    }

    private fun setupStories() {
        val storyContainer = findViewById<LinearLayout>(R.id.storyContainer) ?: return

        val stories = listOf(
            Pair("Fadli", R.drawable.outline_account_circle_1),
            Pair("Bayu", R.drawable.outline_account_circle_2),
            Pair("Syaputra", R.drawable.outline_account_circle_3),
            Pair("Riska", R.drawable.outline_account_circle_4),
            Pair("Harisma", R.drawable.outline_account_circle_5),
            Pair("Octavia", R.drawable.outline_account_circle_6)
        )

        stories.forEach { (name, imageRes) ->
            val view = layoutInflater.inflate(R.layout.item_story, storyContainer, false)
            val tvName = view.findViewById<TextView>(R.id.tvStoryName)
            val ivStory = view.findViewById<ImageView>(R.id.ivStory)

            tvName.text = name
            ivStory.setImageResource(imageRes)

            storyContainer.addView(view)
        }
    }

    private fun showAddDialog() {
        AddEditPostDialog(
            this,
            { post -> lifecycleScope.launch { dao.insert(post) } },
            null
        ).show()
    }

    private fun showEditDialog(post: Post) {
        AddEditPostDialog(
            this,
            { updated -> lifecycleScope.launch { dao.update(updated) } },
            post
        ).show()
    }

    private fun deletePost(post: Post) {
        lifecycleScope.launch { dao.delete(post) }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                AddEditPostDialogHolder.activeDialog?.setImageUri(uri)
            }
        }
    }
}