package com.example.githubrepotest2.auth.registerfragment

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.model.UserEntity
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var registerButton: Button
    private lateinit var loginText: TextView
    private val userRepo by lazy { UserRepo(AppDatabase.getDatabase(requireContext()).userDao()) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        emailEditText = view.findViewById(R.id.etEmail)
        passwordEditText = view.findViewById(R.id.etPassword)
        registerButton = view.findViewById(R.id.btnRegister)
        loginText = view.findViewById(R.id.tvGoLogin)


        registerButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            when {
                email.isEmpty() || password.isEmpty() -> {
                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    Toast.makeText(requireContext(), "Please enter a valid email", Toast.LENGTH_SHORT).show()
                }
                password.length < 6 -> {
                    Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    userRepo.getUser(email).observe(viewLifecycleOwner, Observer { existingUser ->
                        if (existingUser == null) {
                            lifecycleScope.launch {
                                userRepo.upsertUser(UserEntity(email, password))
                            }
                            Toast.makeText(requireContext(), "Registered successfully!", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
                        } else {
                            Toast.makeText(requireContext(), "Email already exists", Toast.LENGTH_SHORT).show()
                        }
                    })
                }
            }
        }

        loginText.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }
    }
}
