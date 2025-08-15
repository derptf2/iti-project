package com.example.githubrepotest2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.githubrepotest2.dataManagement.database.FavouriteDB
import com.example.githubrepotest2.dataManagement.database.UserDB
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import com.example.githubrepotest2.databinding.ActivityAuthBinding

class AuthActivity : AppCompatActivity() {

    private val binding by lazy { ActivityAuthBinding.inflate(layoutInflater) }

    private val userDao by lazy { UserDB.getDatabase(this).getDao() }

    private val userRepo by lazy { UserRepo(userDao) }

    private val favouriteDao by lazy { FavouriteDB.getDatabase(this).getDao() }

    private val favouriteRepo by lazy { FavouriteRepo(favouriteDao) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_auth)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}