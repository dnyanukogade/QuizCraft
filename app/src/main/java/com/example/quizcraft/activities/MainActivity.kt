package com.example.quizcraft.activities

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.quizcraft.adapters.QuizAdapter
import com.example.quizcraft.models.Quiz
import com.example.quizcraft.R
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    lateinit var actionBarDrawerToggle: ActionBarDrawerToggle
    lateinit var adapter: QuizAdapter
    lateinit var recyclerView: RecyclerView
    lateinit var firestore: FirebaseFirestore
    lateinit var shimmerLayout : ShimmerFrameLayout


    val quizList: MutableList<Quiz> = mutableListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_drawer)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES


         shimmerLayout = findViewById<ShimmerFrameLayout>(R.id.shimmerLayout)
        shimmerLayout.startShimmer()




        setUpViews()

    }

    fun setUpViews() {

        setUpDrawerLayout()
        setupRecycleView()
        setUpFirestore()
        setUpFab()
    }

    private fun setUpFab() {
        findViewById<FloatingActionButton>(R.id.btnAddQuiz).setOnClickListener {
            val intent = Intent(this, AddQuiz::class.java)
            startActivity(intent)
        }
    }

    private fun setUpFirestore() {
        firestore = FirebaseFirestore.getInstance()
        val collection = firestore.collection(FirebaseAuth.getInstance().currentUser!!.uid)
//        collection.addSnapshotListener { value, error ->
//            if (value == null || error != null) {
//                return@addSnapshotListener
//            }
//
//          //  Log.d("Data", value.toObjects(Quiz::class.java).toString())
//            quizList.clear()
//            quizList.addAll(value.toObjects(Quiz::class.java))
//            adapter.notifyDataSetChanged()
//        }

        collection.get()
            .addOnSuccessListener { value ->
                if (value != null) {
                    quizList.clear()
                    quizList.addAll(value.toObjects(Quiz::class.java))
                    adapter.notifyDataSetChanged()
                    recyclerView.visibility = RecyclerView.VISIBLE
                    shimmerLayout.stopShimmer()
                    shimmerLayout.visibility = View.GONE
                  //  Log.d("Data", value.toObjects(Quiz::class.java).toString())
                }
            }
            .addOnFailureListener { error ->
                Log.e("Firestore", "Error fetching quiz list", error)
            }

    }

    fun setupRecycleView() {
        recyclerView = findViewById<RecyclerView>(R.id.quizListRecycleView)
        adapter = QuizAdapter(this@MainActivity, quizList)
        recyclerView.layoutManager = GridLayoutManager(this@MainActivity, 2)
        recyclerView.adapter = adapter

    }

    fun setUpDrawerLayout() {

        setSupportActionBar(findViewById(R.id.topAppBar))
        actionBarDrawerToggle = ActionBarDrawerToggle(
            this,
            findViewById(R.id.main_drawer),
            R.string.drawer_open,
            R.string.drawer_close
        )
        actionBarDrawerToggle.syncState()
        actionBarDrawerToggle.drawerArrowDrawable.color = ContextCompat.getColor(
            this,
            getColor(R.color.md_theme_onPrimary_day, R.color.md_theme_onPrimary_night)
        )

        findViewById<NavigationView>(R.id.navigationView).setNavigationItemSelectedListener {
            val itemID = it.itemId
            if (itemID == R.id.btnProfile){
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
            }

            true
        }

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (actionBarDrawerToggle.onOptionsItemSelected(item)) return true
        return super.onOptionsItemSelected(item)
    }

    fun getColor(dayColor: Int, nightColor: Int): Int {
      return  if (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES) {
            nightColor
        } else {
            dayColor
        }
    }

}