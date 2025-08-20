package com.example.githubrepotest2.fragments.aboutFragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.githubrepotest2.R

class AboutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_about, container, false)

        // Email click listeners
        setupEmailClick(view, R.id.abdelmoneim_email, "abdelmoneimmahmoud2005@gmail.com")
        setupEmailClick(view, R.id.peter_email, "derp.gp1@gmail.com")
        setupEmailClick(view, R.id.rahma_email, "atefrahma443@gmail.com")
        setupEmailClick(view, R.id.aya_email, "ayamohamed112003@gmail.com")

        // GitHub click listeners
        setupSocialClick(view, R.id.abdelmoneim_github, "https://github.com/Men3em-2005")
        setupSocialClick(view, R.id.peter_github, "https://github.com/derptf2")
        setupSocialClick(view, R.id.rahma_github, "https://github.com/Rahma-Atef527")
        setupSocialClick(view, R.id.aya_github, "https://github.com/ayamohamed-amg")

        // LinkedIn click listeners
        setupSocialClick(view, R.id.abdelmoneim_linkedin, "https://www.linkedin.com/in/abdelmoneim-mahmoud2005")
        setupSocialClick(view, R.id.peter_linkedin, "https://www.linkedin.com/in/peter-ehab-00a953357/")
        setupSocialClick(view, R.id.rahma_linkedin, "https://www.linkedin.com/in/rahma-atef-50133b32b?utm_source=share&utm_campaign=share_via&utm_content=profile&utm_medium=android_app")
        setupSocialClick(view, R.id.aya_linkedin, "https://www.linkedin.com/in/aya-mohamed-005bb3336?utm_source=share&utm_campaign=share_via&utm_content=profile&utm_medium=android_app")

        return view
    }

    private fun setupEmailClick(view: View, textViewId: Int, email: String) {
        view.findViewById<View>(textViewId).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") // Only email apps should handle this
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, "Regarding ${getString(R.string.app_name)}")
            }
            startActivity(Intent.createChooser(intent, "Send email via"))
        }
    }

    private fun setupSocialClick(view: View, imageViewId: Int, url: String) {
        view.findViewById<View>(imageViewId).setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Couldn't open link", Toast.LENGTH_SHORT).show()
            }
        }
    }
}